package edu.university.clubs.service;

import edu.university.clubs.dto.ClubPopularityResponse;
import edu.university.clubs.dto.ClubStatsResponse;
import edu.university.clubs.entity.Club;
import edu.university.clubs.entity.MembershipRole;
import edu.university.clubs.entity.MembershipStatus;
import edu.university.clubs.exception.FieldValidationException;
import edu.university.clubs.exception.ResourceNotFoundException;
import edu.university.clubs.repository.ClubRepository;
import edu.university.clubs.repository.EventRepository;
import edu.university.clubs.repository.MembershipRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final ClubRepository clubRepository;
    private final MembershipRepository membershipRepository;
    private final EventRepository eventRepository;

    public ReportService(ClubRepository clubRepository,
                         MembershipRepository membershipRepository,
                         EventRepository eventRepository) {
        this.clubRepository = clubRepository;
        this.membershipRepository = membershipRepository;
        this.eventRepository = eventRepository;
    }

    /** Calculated statistics of one club: members, free places, roles, president, upcoming events. */
    @Transactional(readOnly = true)
    public ClubStatsResponse clubStats(Long clubId) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ResourceNotFoundException("Club", clubId));

        Map<MembershipRole, Long> byRole = new EnumMap<>(MembershipRole.class);
        for (MembershipRole role : MembershipRole.values()) {
            byRole.put(role, 0L);
        }
        for (Object[] row : membershipRepository.countByRole(clubId, MembershipStatus.ACTIVE)) {
            byRole.put((MembershipRole) row[0], (Long) row[1]);
        }
        long active = byRole.values().stream().mapToLong(Long::longValue).sum();
        int max = club.getMaxMembers();

        String president = membershipRepository
                .findFirstByClubIdAndRoleAndStatus(clubId, MembershipRole.PRESIDENT, MembershipStatus.ACTIVE)
                .map(m -> m.getStudent().getFullName())
                .orElse(null);

        long upcoming = eventRepository.countByClubIdAndStartsAtAfter(clubId, LocalDateTime.now());

        return new ClubStatsResponse(club.getId(), club.getName(), active, max,
                Math.max(0, max - active), (int) Math.round(active * 100.0 / max),
                byRole, president, upcoming);
    }

    /** Clubs ordered by number of active members, biggest first. */
    @Transactional(readOnly = true)
    public List<ClubPopularityResponse> mostPopularClubs(int limit) {
        if (limit < 1 || limit > 50) {
            throw new FieldValidationException("limit", "limit must be between 1 and 50");
        }
        return membershipRepository.findMostPopular(MembershipStatus.ACTIVE, PageRequest.of(0, limit));
    }
}
