package edu.university.clubs.dto;

import edu.university.clubs.entity.Club;
import edu.university.clubs.entity.ClubCategory;

import java.time.LocalDateTime;

public record ClubResponse(
        Long id,
        String name,
        String description,
        ClubCategory category,
        Integer maxMembers,
        LocalDateTime createdAt
) {
    public static ClubResponse from(Club club) {
        return new ClubResponse(club.getId(), club.getName(), club.getDescription(),
                club.getCategory(), club.getMaxMembers(), club.getCreatedAt());
    }
}
