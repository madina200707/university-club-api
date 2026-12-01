package edu.university.clubs.dto;

import edu.university.clubs.entity.ClubCategory;
import jakarta.validation.constraints.*;

public record ClubRequest(
        @NotBlank(message = "name is required")
        @Size(min = 3, max = 100, message = "name must be 3-100 characters")
        String name,

        @Size(max = 1000, message = "description must be at most 1000 characters")
        String description,

        @NotNull(message = "category is required (ACADEMIC, SPORTS, ARTS, TECHNOLOGY, VOLUNTEERING, OTHER)")
        ClubCategory category,

        @NotNull(message = "maxMembers is required")
        @Min(value = 2, message = "maxMembers must be at least 2")
        @Max(value = 500, message = "maxMembers must be at most 500")
        Integer maxMembers
) {
}
