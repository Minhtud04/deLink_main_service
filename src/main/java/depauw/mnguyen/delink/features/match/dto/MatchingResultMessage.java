package depauw.mnguyen.delink.features.match.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Message sent back from matching service containing calculated matches
 * This is the output from the matching algorithm
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchingResultMessage {

    private String batchId; // Same batchId from request for tracking
    private LocalDateTime timestamp; // When matching was completed
    private List<MatchDTO> matches; // All successful matches
    private List<UnmatchedRequestDTO> unmatchedRequests; // Requests that couldn't be matched

    /**
     * DTO representing a successful match
     * Will be persisted as a Match entity in the database
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MatchDTO {
        private UUID requestId; // From MentorshipRequest
        private UUID studentId; // From User (student)
        private UUID alumniId; // From User (alumnus)
        private int compatibilityScore; // Calculated score from algorithm
        private String matchReason; // Brief explanation (e.g., "Same major, overlapping interests")
        private LocalDateTime matchedAt; // When the match was created
    }

    /**
     * DTO for requests that couldn't be matched in this batch
     * These will remain in PENDING status and be retried in next batch
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UnmatchedRequestDTO {
        private UUID requestId;
        private String reason; // Why no match was found (e.g., "No available alumni")
    }
}