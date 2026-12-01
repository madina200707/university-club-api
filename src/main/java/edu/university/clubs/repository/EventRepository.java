package edu.university.clubs.repository;

import edu.university.clubs.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Query("select e from Event e join fetch e.club where e.club.id = :clubId order by e.startsAt")
    List<Event> findByClub(@Param("clubId") Long clubId);

    @Query("""
            select e from Event e join fetch e.club
            where e.startsAt >= :from and e.startsAt <= :to
            order by e.startsAt
            """)
    List<Event> findStartingBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    long countByClubIdAndStartsAtAfter(Long clubId, LocalDateTime moment);

    boolean existsByClubIdAndTitleIgnoreCaseAndStartsAt(Long clubId, String title, LocalDateTime startsAt);

    boolean existsByClubIdAndTitleIgnoreCaseAndStartsAtAndIdNot(Long clubId, String title,
                                                                 LocalDateTime startsAt, Long id);
}
