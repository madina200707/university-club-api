package edu.university.clubs.dto;

import edu.university.clubs.entity.ClubCategory;

/** One row of the "most popular clubs" report. Built directly by a JPQL constructor expression. */
public record ClubPopularityResponse(
        Long clubId,
        String clubName,
        ClubCategory category,
        Long activeMembers,
        Integer maxMembers
) {
}
