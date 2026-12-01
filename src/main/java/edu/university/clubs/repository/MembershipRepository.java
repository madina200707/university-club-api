package edu.university.clubs.repository;

import edu.university.clubs.dto.ClubPopularityResponse;
import edu.university.clubs.entity.Membership;
import edu.university.clubs.entity.MembershipRole;
import edu.university.clubs.entity.MembershipStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MembershipRepository extends JpaRepository<Membership, Long> {

    boolean existsByStudentIdAndClubIdAndStatus(Long studentId, Long clubId, MembershipStatus status);

    long countByClubIdAndStatus(Long clubId, MembershipStatus status);

    Optional<Membership> findFirstByClubIdAndRoleAndStatus(Long clubId, MembershipRole role, MembershipStatus status);

    @Query("""
            select m from Membership m
            join fetch m.student join fetch m.club
            where m.club.id = :clubId and m.status = :status
            order by m.joinedAt
            """)
    List<Membership> findMembersOfClub(@Param("clubId") Long clubId,
                                       @Param("status") MembershipStatus status);

    @Query("""
            select m from Membership m
            join fetch m.student join fetch m.club
            where m.student.id = :studentId
            order by m.joinedAt desc
            """)
    List<Membership> findAllOfStudent(@Param("studentId") Long studentId);

    @Query("""
            select m.role, count(m) from Membership m
            where m.club.id = :clubId and m.status = :status
            group by m.role
            """)
    List<Object[]> countByRole(@Param("clubId") Long clubId,
                               @Param("status") MembershipStatus status);

    @Query("""
            select new edu.university.clubs.dto.ClubPopularityResponse(
                       c.id, c.name, c.category, count(m), c.maxMembers)
            from Membership m join m.club c
            where m.status = :status
            group by c.id, c.name, c.category, c.maxMembers
            order by count(m) desc, c.name asc
            """)
    List<ClubPopularityResponse> findMostPopular(@Param("status") MembershipStatus status, Pageable pageable);
}
