package edu.university.clubs.dto;

import edu.university.clubs.entity.MembershipRole;
import jakarta.validation.constraints.NotNull;

public record RoleChangeRequest(
        @NotNull(message = "role is required (MEMBER, ORGANIZER, PRESIDENT)")
        MembershipRole role
) {
}
