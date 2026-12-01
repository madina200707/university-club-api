package edu.university.clubs.dto;

import edu.university.clubs.entity.Membership;
import edu.university.clubs.entity.MembershipRole;
import edu.university.clubs.entity.MembershipStatus;

import java.time.LocalDateTime;

public record MembershipResponse(
        Long id,
        Long studentId,
        String studentName,
        Long clubId,
        String clubName,
        MembershipRole role,
        MembershipStatus status,
        LocalDateTime joinedAt,
        LocalDateTime leftAt
) {
    public static MembershipResponse from(Membership m) {
        return new MembershipResponse(m.getId(),
                m.getStudent().getId(), m.getStudent().getFullName(),
                m.getClub().getId(), m.getClub().getName(),
                m.getRole(), m.getStatus(), m.getJoinedAt(), m.getLeftAt());
    }
}
