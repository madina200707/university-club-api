package edu.university.clubs.repository;

import edu.university.clubs.entity.Club;
import edu.university.clubs.entity.ClubCategory;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClubRepository extends JpaRepository<Club, Long> {

    List<Club> findByCategory(ClubCategory category, Sort sort);

    List<Club> findByNameContainingIgnoreCase(String name, Sort sort);

    List<Club> findByCategoryAndNameContainingIgnoreCase(ClubCategory category, String name, Sort sort);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    /**
     * Loads the club and locks its row until the transaction ends (SELECT ... FOR UPDATE).
     * Two parallel "join club" requests are processed one after another, so the
     * capacity rule cannot be bypassed by sending requests at the same moment.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Club c where c.id = :id")
    Optional<Club> findByIdForUpdate(@Param("id") Long id);
}
