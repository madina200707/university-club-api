package edu.university.clubs.repository;

import edu.university.clubs.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @Query("""
            select s from Student s
            where lower(s.firstName) like lower(concat('%', :text, '%'))
               or lower(s.lastName)  like lower(concat('%', :text, '%'))
               or lower(s.email)     like lower(concat('%', :text, '%'))
            order by s.lastName, s.firstName
            """)
    List<Student> search(@Param("text") String text);

    List<Student> findByFacultyIgnoreCaseOrderByLastNameAscFirstNameAsc(String faculty);

    List<Student> findAllByOrderByLastNameAscFirstNameAsc();

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByStudentNumber(String studentNumber);

    boolean existsByStudentNumberAndIdNot(String studentNumber, Long id);
}
