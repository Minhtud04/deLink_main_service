package depauw.mnguyen.delink.models;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;
import java.util.UUID;
import depauw.mnguyen.delink.models.enums.MatchStatus;

@Entity
@Table(name = "matches")
@Data
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", unique = true, nullable = false)
    private MentorshipRequest request;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alumnus_id", nullable = false)
    private User alumnus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MatchStatus status = MatchStatus.ACTIVE;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime completedAt;

    // NEW FIELDS from MatchingResultMessage.MatchDTO

    /**
     * Compatibility score calculated by matching algorithm
     * Range: 0-100+ (based on weighted scoring)
     */
    @Column(name = "compatibility_score")
    private Integer compatibilityScore;

    /**
     * Human-readable explanation of why this match was made
     * Example: "Same major (Computer Science); Shared interests: Software Engineering; Works at Google"
     */
    @Column(name = "match_reason", columnDefinition = "TEXT")
    private String matchReason;
}