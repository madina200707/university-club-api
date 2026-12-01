package edu.university.clubs.service;

import edu.university.clubs.dto.StudentRequest;
import edu.university.clubs.dto.StudentResponse;
import edu.university.clubs.entity.Student;
import edu.university.clubs.exception.BusinessRuleException;
import edu.university.clubs.exception.ResourceNotFoundException;
import edu.university.clubs.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    /** List students; "search" matches first name, last name or e-mail, "faculty" is an exact (case-insensitive) match. */
    @Transactional(readOnly = true)
    public List<StudentResponse> findAll(String search, String faculty) {
        boolean hasSearch = search != null && !search.isBlank();
        boolean hasFaculty = faculty != null && !faculty.isBlank();

        List<Student> students;
        if (hasSearch) {
            students = studentRepository.search(search.trim());
            if (hasFaculty) {
                students = students.stream()
                        .filter(s -> s.getFaculty().equalsIgnoreCase(faculty.trim()))
                        .toList();
            }
        } else if (hasFaculty) {
            students = studentRepository.findByFacultyIgnoreCaseOrderByLastNameAscFirstNameAsc(faculty.trim());
        } else {
            students = studentRepository.findAllByOrderByLastNameAscFirstNameAsc();
        }
        return students.stream().map(StudentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse findById(Long id) {
        return StudentResponse.from(getStudent(id));
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        String email = normalizeEmail(request.email());
        if (studentRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessRuleException("A student with email " + email + " already exists");
        }
        if (studentRepository.existsByStudentNumber(request.studentNumber())) {
            throw new BusinessRuleException("A student with number " + request.studentNumber() + " already exists");
        }
        Student student = new Student();
        apply(student, request);
        return StudentResponse.from(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = getStudent(id);
        String email = normalizeEmail(request.email());
        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new BusinessRuleException("A student with email " + email + " already exists");
        }
        if (studentRepository.existsByStudentNumberAndIdNot(request.studentNumber(), id)) {
            throw new BusinessRuleException("A student with number " + request.studentNumber() + " already exists");
        }
        apply(student, request);
        return StudentResponse.from(student);
    }

    /** Deleting a student also deletes his/her memberships (ON DELETE CASCADE in schema.sql). */
    @Transactional
    public void delete(Long id) {
        Student student = getStudent(id);
        studentRepository.delete(student);
    }

    @Transactional(readOnly = true)
    public Student getStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
    }

    private void apply(Student student, StudentRequest request) {
        student.setFirstName(request.firstName().trim());
        student.setLastName(request.lastName().trim());
        student.setEmail(normalizeEmail(request.email()));
        student.setStudentNumber(request.studentNumber());
        student.setFaculty(request.faculty().trim());
        student.setYearOfStudy(request.yearOfStudy());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
