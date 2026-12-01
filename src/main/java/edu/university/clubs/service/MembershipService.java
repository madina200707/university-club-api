package edu.university.clubs.service;

import edu.university.clubs.dto.MembershipRequest;
import edu.university.clubs.dto.MembershipResponse;
import edu.university.clubs.dto.RoleChangeRequest;
import edu.university.clubs.entity.*;
import edu.university.clubs.exception.BusinessRuleException;
import edu.university.clubs.exception.ResourceNotFoundException;
import edu.university.clubs.repository.ClubRepository;
import edu.university.clubs.repository.MembershipRepository;
import edu.university.clubs.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * All membership business rules live here (not in the controller), so every request
 * that creates or changes a membership goes through the same checks:
 *
 *  Rule 1. A student cannot have two ACTIVE memberships in the same club.
 *  Rule 2. A club cannot have more ACTIVE members than its maxMembers.
 *  Rule 3. A club can have only one ACTIVE president.
 *  Rule 4. A membership that has ended (LEFT) cannot be changed or left again.
 *
 * Rules 1 and 3 are also protected by partial unique indexes in schema.sql.
 */
@Service
public class MembershipService {

    private final MembershipRepository membershipRepository;
    private final StudentRepository studentRepository;
    private final ClubRepository clubRepository;

    public MembershipService(MembershipRepository membershipRepository,
                             StudentRepository studentRepository,
                             ClubRepository clubRepository) {
        this.membershipRepository = membershipRepository;
        this.studentRepository = studentRepository;
        this.clubRepository = clubRepository;
    }

    @Transactional
    public MembershipResponse join(MembershipRequest request) {
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", request.studentId()));
        // Row lock: concurrent joins to the same club wait for each other.
        Club club = clubRepository.findByIdForUpdate(request.clubId())
                .orElseThrow(() -> new ResourceNotFoundException("Club", request.clubId()));
        MembershipRole role = request.role() == null ? MembershipRole.MEMBER : request.role();

        // Rule 1
        if (membershipRepository.existsByStudentIdAndClubIdAndStatus(
                student.getId(), club.getId(), MembershipStatus.ACTIVE)) {
            throw new BusinessRuleException(student.getFullName()
                    + " is already an active member of '" + club.getName() + "'");
        }
        // Rule 2
        long activeMembers = membershipRepository.countByClubIdAndStatus(club.getId(), MembershipStatus.ACTIVE);
        if (activeMembers >= club.getMaxMembers()) {
            throw new BusinessRuleException("Club '" + club.getName() + "' is full: "
                    + activeMembers + " of " + club.getMaxMembers() + " places are taken");
        }
        // Rule 3
        if (role == MembershipRole.PRESIDENT) {
            ensureNoOtherPresident(club, null);
        }

        Membership saved = membershipRepository.save(new Membership(student, club, role));
        return MembershipResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public MembershipResponse findById(Long id) {
        return MembershipResponse.from(getMembership(id));
    }

    @Transactional
    public MembershipResponse changeRole(Long id, RoleChangeRequest request) {
        Membership membership = getMembership(id);
        // Rule 4
        if (!membership.isActive()) {
            throw new BusinessRuleException("Membership " + id + " has ended; its role cannot be changed");
        }
        if (request.role() == MembershipRole.PRESIDENT) {
            Club club = clubRepository.findByIdForUpdate(membership.getClub().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Club", membership.getClub().getId()));
            // Rule 3
            ensureNoOtherPresident(club, membership.getId());
        }
        membership.setRole(request.role());
        return MembershipResponse.from(membership);
    }

    /** "Leaving" a club: the row is kept with status LEFT, so history is not lost. */
    @Transactional
    public void leave(Long id) {
        Membership membership = getMembership(id);
        // Rule 4: sending the same DELETE twice is refused the second time.
        if (!membership.isActive()) {
            throw new BusinessRuleException("Membership " + id + " already ended on " + membership.getLeftAt());
        }
        membership.leave();
    }

    @Transactional(readOnly = true)
    public List<MembershipResponse> activeMembersOfClub(Long clubId) {
        if (!clubRepository.existsById(clubId)) {
            throw new ResourceNotFoundException("Club", clubId);
        }
        return membershipRepository.findMembersOfClub(clubId, MembershipStatus.ACTIVE)
                .stream().map(MembershipResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MembershipResponse> membershipsOfStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student", studentId);
        }
        return membershipRepository.findAllOfStudent(studentId)
                .stream().map(MembershipResponse::from).toList();
    }

    private void ensureNoOtherPresident(Club club, Long exceptMembershipId) {
        membershipRepository
                .findFirstByClubIdAndRoleAndStatus(club.getId(), MembershipRole.PRESIDENT, MembershipStatus.ACTIVE)
                .filter(current -> !current.getId().equals(exceptMembershipId))
                .ifPresent(current -> {
                    throw new BusinessRuleException("Club '" + club.getName() + "' already has a president: "
                            + current.getStudent().getFullName());
                });
    }

    private Membership getMembership(Long id) {
        return membershipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Membership", id));
    }
}
