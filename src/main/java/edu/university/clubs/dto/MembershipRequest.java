package edu.university.clubs.dto;

import edu.university.clubs.entity.MembershipRole;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MembershipRequest(
        @NotNull(message = "studentId is required")
        @Positive(message = "studentId must be a positive number")
        Long studentId,

        @NotNull(message = "clubId is required")
        @Positive(message = "clubId must be a positive number")
        Long clubId,

        /** Optional. MEMBER when not given. */
        MembershipRole role
) {
}
