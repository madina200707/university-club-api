package edu.university.clubs.dto;

import jakarta.validation.constraints.*;

public record StudentRequest(
        @NotBlank(message = "firstName is required")
        @Size(max = 50, message = "firstName must be at most 50 characters")
        String firstName,

        @NotBlank(message = "lastName is required")
        @Size(max = 50, message = "lastName must be at most 50 characters")
        String lastName,

        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid e-mail address")
        @Size(max = 120, message = "email must be at most 120 characters")
        String email,

        @NotBlank(message = "studentNumber is required")
        @Pattern(regexp = "\\d{6,10}", message = "studentNumber must contain 6-10 digits")
        String studentNumber,

        @NotBlank(message = "faculty is required")
        @Size(max = 100, message = "faculty must be at most 100 characters")
        String faculty,

        @NotNull(message = "yearOfStudy is required")
        @Min(value = 1, message = "yearOfStudy must be between 1 and 6")
        @Max(value = 6, message = "yearOfStudy must be between 1 and 6")
        Integer yearOfStudy
) {
}
