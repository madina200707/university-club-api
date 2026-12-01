package edu.university.clubs.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Link between a student and a club. A membership is never physically deleted when a
 * student leaves: its status becomes LEFT, so the club keeps its history.
 */
@Entity
@Table(name = "memberships")
public class Membership {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false, updatable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "club_id", nullable = false, updatable = false)
    private Club club;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MembershipRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MembershipStatus status;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;

    @Column(name = "left_at")
    private LocalDateTime leftAt;

    protected Membership() {
        // for JPA
    }

    public Membership(Student student, Club club, MembershipRole role) {
        this.student = student;
        this.club = club;
        this.role = role;
        this.status = MembershipStatus.ACTIVE;
        this.joinedAt = LocalDateTime.now();
    }

    public boolean isActive() {
        return status == MembershipStatus.ACTIVE;
    }

    public void leave() {
        this.status = MembershipStatus.LEFT;
        this.leftAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public Club getClub() { return club; }
    public MembershipRole getRole() { return role; }
    public void setRole(MembershipRole role) { this.role = role; }
    public MembershipStatus getStatus() { return status; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
    public LocalDateTime getLeftAt() { return leftAt; }
}
