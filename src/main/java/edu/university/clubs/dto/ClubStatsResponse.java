package edu.university.clubs.dto;

import edu.university.clubs.entity.MembershipRole;

import java.util.Map;

public record ClubStatsResponse(
        Long clubId,
        String clubName,
        long activeMembers,
        int maxMembers,
        long freeSpots,
        int fillPercent,
        Map<MembershipRole, Long> membersByRole,
        String president,
        long upcomingEvents
) {
}
