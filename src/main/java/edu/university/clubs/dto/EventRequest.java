package edu.university.clubs.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record EventRequest(
        @NotBlank(message = "title is required")
        @Size(max = 150, message = "title must be at most 150 characters")
        String title,

        @Size(max = 2000, message = "description must be at most 2000 characters")
        String description,

        @NotBlank(message = "location is required")
        @Size(max = 150, message = "location must be at most 150 characters")
        String location,

        @NotNull(message = "startsAt is required, format yyyy-MM-ddTHH:mm:ss")
        @Future(message = "startsAt must be in the future")
        LocalDateTime startsAt,

        @NotNull(message = "endsAt is required, format yyyy-MM-ddTHH:mm:ss")
        @Future(message = "endsAt must be in the future")
        LocalDateTime endsAt,

        /** Optional. Null means unlimited. */
        @Positive(message = "capacity must be a positive number")
        Integer capacity
) {
}
