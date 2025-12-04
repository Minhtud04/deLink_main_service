package depauw.mnguyen.delink.features.match.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Message sent to matching service containing all pending requests and available alumni
 * This is the input for the matching algorithm
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchingRequestMessage {

    private String batchId; // Unique ID for this batch processing (for tracking)
    private LocalDateTime timestamp; // When this batch was created
    private List<RequestDTO> pendingRequests; // All pending mentorship requests
    private List<AlumniDTO> availableAlumni; // All available alumni

    /**
     * DTO representing a mentorship request for matching
     * Contains student info and request details
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RequestDTO {
        private UUID requestId; // ID from MentorshipRequest
        private UUID studentId; // ID from User (student)
        private String studentName; // For logging/debugging
        private String studentEmail; // For notifications
        private String requestType; // COFFEE_CHAT or RESUME_REVIEW
        private String message; // Student's personalized message
        private String resumeS3Key; // S3 key if resume uploaded (optional)
        private LocalDateTime createdAt; // When request was created (for queue ordering)

        // Student profile data for matching algorithm
        private String studentMajor;
        private int studentGradYear;
        private Set<String> studentCareerInterests; // Career field names
    }

    /**
     * DTO representing an available alumnus for matching
     * Contains alumni profile data needed by matching algorithm
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AlumniDTO {
        private UUID alumniId; // ID from User (alumnus)
        private String name; // Full name
        private String email; // For notifications
        private String major; // Alumni's major at DePauw
        private int gradYear; // Graduation year
        private String aboutMe; // Bio
        private String currentCompany;
        private String jobTitle;
        private String linkedinUrl;
        private Set<String> fieldsOfExpertise; // Career field names
        private Set<String> willingnessToHelp; // COFFEE_CHAT, RESUME_REVIEW
    }
}