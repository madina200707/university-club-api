package edu.university.clubs.service;

import edu.university.clubs.dto.ClubRequest;
import edu.university.clubs.dto.ClubResponse;
import edu.university.clubs.entity.Club;
import edu.university.clubs.entity.ClubCategory;
import edu.university.clubs.entity.MembershipStatus;
import edu.university.clubs.exception.BusinessRuleException;
import edu.university.clubs.exception.ResourceNotFoundException;
import edu.university.clubs.repository.ClubRepository;
import edu.university.clubs.repository.MembershipRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClubService {

    private static final Sort BY_NAME = Sort.by("name");

    private final ClubRepository clubRepository;
    private final MembershipRepository membershipRepository;

    public ClubService(ClubRepository clubRepository, MembershipRepository membershipRepository) {
        this.clubRepository = clubRepository;
        this.membershipRepository = membershipRepository;
    }

    /** List all clubs, optionally filtered by category and/or a part of the name. */
    @Transactional(readOnly = true)
    public List<ClubResponse> findAll(ClubCategory category, String name) {
        boolean hasName = name != null && !name.isBlank();
        List<Club> clubs;
        if (category != null && hasName) {
            clubs = clubRepository.findByCategoryAndNameContainingIgnoreCase(category, name.trim(), BY_NAME);
        } else if (category != null) {
            clubs = clubRepository.findByCategory(category, BY_NAME);
        } else if (hasName) {
            clubs = clubRepository.findByNameContainingIgnoreCase(name.trim(), BY_NAME);
        } else {
            clubs = clubRepository.findAll(BY_NAME);
        }
        return clubs.stream().map(ClubResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ClubResponse findById(Long id) {
        return ClubResponse.from(getClub(id));
    }

    @Transactional
    public ClubResponse create(ClubRequest request) {
        String name = request.name().trim();
        if (clubRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessRuleException("A club named '" + name + "' already exists");
        }
        Club club = new Club();
        apply(club, request);
        return ClubResponse.from(clubRepository.save(club));
    }

    @Transactional
    public ClubResponse update(Long id, ClubRequest request) {
        Club club = getClub(id);
        String name = request.name().trim();
        if (clubRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new BusinessRuleException("A club named '" + name + "' already exists");
        }
        // Business rule: capacity cannot be reduced below the number of current members.
        long activeMembers = membershipRepository.countByClubIdAndStatus(id, MembershipStatus.ACTIVE);
        if (request.maxMembers() < activeMembers) {
            throw new BusinessRuleException("Cannot set maxMembers to " + request.maxMembers()
                    + ": the club already has " + activeMembers + " active members");
        }
        apply(club, request);
        return ClubResponse.from(club);
    }

    /** Deleting a club also deletes its memberships and events (ON DELETE CASCADE in schema.sql). */
    @Transactional
    public void delete(Long id) {
        Club club = getClub(id);
        clubRepository.delete(club);
    }

    /** Used by other services: returns the entity or throws 404. */
    @Transactional(readOnly = true)
    public Club getClub(Long id) {
        return clubRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Club", id));
    }

    private void apply(Club club, ClubRequest request) {
        club.setName(request.name().trim());
        club.setDescription(request.description());
        club.setCategory(request.category());
        club.setMaxMembers(request.maxMembers());
    }
}
