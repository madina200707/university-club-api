package edu.university.clubs.dto;

import edu.university.clubs.entity.Student;

import java.time.LocalDateTime;

public record StudentResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String studentNumber,
        String faculty,
        Integer yearOfStudy,
        LocalDateTime createdAt
) {
    public static StudentResponse from(Student s) {
        return new StudentResponse(s.getId(), s.getFirstName(), s.getLastName(), s.getEmail(),
                s.getStudentNumber(), s.getFaculty(), s.getYearOfStudy(), s.getCreatedAt());
    }
}
