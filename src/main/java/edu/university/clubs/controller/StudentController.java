package edu.university.clubs.controller;

import edu.university.clubs.dto.MembershipResponse;
import edu.university.clubs.dto.StudentRequest;
import edu.university.clubs.dto.StudentResponse;
import edu.university.clubs.service.MembershipService;
import edu.university.clubs.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final MembershipService membershipService;

    public StudentController(StudentService studentService, MembershipService membershipService) {
        this.studentService = studentService;
        this.membershipService = membershipService;
    }

    @GetMapping
    public List<StudentResponse> getAll(@RequestParam(name = "search", required = false) String search,
                                        @RequestParam(name = "faculty", required = false) String faculty) {
        return studentService.findAll(search, faculty);
    }

    @GetMapping("/{id}")
    public StudentResponse getById(@PathVariable("id") Long id) {
        return studentService.findById(id);
    }

    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        StudentResponse created = studentService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/students/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable("id") Long id, @Valid @RequestBody StudentRequest request) {
        return studentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/memberships")
    public List<MembershipResponse> getMemberships(@PathVariable("id") Long id) {
        return membershipService.membershipsOfStudent(id);
    }
}
