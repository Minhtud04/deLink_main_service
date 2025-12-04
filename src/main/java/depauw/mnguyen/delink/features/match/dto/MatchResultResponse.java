package depauw.mnguyen.delink.features.match.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

/**
 * Response DTO containing full match information
 * Includes complete student and alumni profiles
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchResultResponse {

    private UUID matchId;
    private String matchStatus; // ACTIVE, COMPLETED
    private LocalDateTime matchedAt;
    private LocalDateTime completedAt;
    private int compatibilityScore; // From matching algorithm
    private String matchReason; // Why they were matched

    // Full student profile
    private StudentProfileDTO student;

    // Full alumni profile
    private AlumniProfileDTO alumni;

    // Original request details
    private RequestDetailsDTO request;

    /**
     * Student profile information
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentProfileDTO {
        private UUID userId;
        private String fullName;
        private String email;
        private int gradYear;
        private String major;
        private String aboutMe;
        private String linkedinUrl;
        private Set<String> careerInterests;
    }

    /**
     * Alumni profile information
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AlumniProfileDTO {
        private UUID userId;
        private String fullName;
        private String email;
        private int gradYear;
        private String major;
        private String aboutMe;
        private String currentCompany;
        private String jobTitle;
        private String linkedinUrl;
        private Set<String> fieldsOfExpertise;
        private Set<String> willingnessToHelp;
    }

    /**
     * Original mentorship request details
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RequestDetailsDTO {
        private UUID requestId;
        private String requestType; // COFFEE_CHAT, RESUME_REVIEW
        private String message;
        private String resumeS3Key;
        private LocalDateTime createdAt;
    }
}