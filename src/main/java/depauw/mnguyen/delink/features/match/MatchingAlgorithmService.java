package depauw.mnguyen.delink.features.match;

import depauw.mnguyen.delink.features.match.Queue.QueueService.QueueService;
import depauw.mnguyen.delink.features.match.dto.MatchingRequestMessage;
import depauw.mnguyen.delink.features.match.dto.MatchingResultMessage;
import depauw.mnguyen.delink.features.match.dto.mapper.MatchingMessageMapper;

import depauw.mnguyen.delink.models.AlumniProfile;
import depauw.mnguyen.delink.models.CareerField;
import depauw.mnguyen.delink.models.MentorshipRequest;
import depauw.mnguyen.delink.models.StudentProfile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class MatchingAlgorithmService {
    private final MatchingMessageMapper messageMapper;
    private final QueueService queueService;

    public MatchingAlgorithmService(MatchingMessageMapper messageMapper, QueueService queueService) {
        this.messageMapper = messageMapper;
        this.queueService = queueService;
    }
    // =====================================================
    // CONFIGURATION - Tune these weights
    // =====================================================
    private static final int WEIGHT_MAJOR_MATCH = 50;
    private static final int WEIGHT_CAREER_INTEREST_OVERLAP = 30;
    private static final int WEIGHT_REQUEST_TYPE_MATCH = 20;
    private static final int WEIGHT_COMPANY_TIER_BONUS = 10;
    private static final int MINIMUM_THRESHOLD = 40;

    // FAANG+ companies for bonus scoring
    private static final Set<String> TOP_TIER_COMPANIES = Set.of(
            "Google", "Meta", "Amazon", "Apple", "Microsoft",
            "Netflix", "Tesla", "OpenAI", "Anthropic"
    );

    public void ExternalMatchingProcess(
            String batchId,
            List<MentorshipRequest> requests,
            List<AlumniProfile> alumni) {

        log.info("Using EXTERNAL matching process (via queue)");
        //Create Message
        List<MatchingRequestMessage.RequestDTO> requestDTOs = requests.stream()
                .map(messageMapper::toRequestDTO)
                .collect(Collectors.toList());

        List<MatchingRequestMessage.AlumniDTO> alumniDTOs = alumni.stream()
                .map(messageMapper::toAlumniDTO)
                .collect(Collectors.toList());

        MatchingRequestMessage message = new MatchingRequestMessage(
                batchId,
                LocalDateTime.now(),
                requestDTOs,
                alumniDTOs
        );
        //Send to queue - that's it
        queueService.sendMatchingRequest(message);
        log.info("Sent matching request to queue. BatchId: {}", batchId);
    }


    public MatchingResultMessage InternalMatchingProcess(
            String batchId,
            List<MentorshipRequest> requests,
            List<AlumniProfile> alumni) {

        log.info("=== Starting INTERNAL matching algorithm ===");
        log.info("BatchId: {}, Requests: {}, Alumni: {}", batchId, requests.size(), alumni.size());

        List<MatchingResultMessage.MatchDTO> matches = new ArrayList<>();
        List<MatchingResultMessage.UnmatchedRequestDTO> unmatchedRequests = new ArrayList<>();

        // Create a mutable copy of available alumni (will be removed as they're matched)
        Set<UUID> availableAlumniIds = alumni.stream()
                .map(AlumniProfile::getUserId)
                .collect(Collectors.toSet());

        // Process requests in FIFO order (oldest first)
        List<MentorshipRequest> sortedRequests = requests.stream()
                .sorted(Comparator.comparing(MentorshipRequest::getCreatedAt))
                .collect(Collectors.toList());

        // Main matching loop
        for (MentorshipRequest request : sortedRequests) {
            log.debug("Processing request {} from student {}",
                    request.getId(), request.getStudent().getFullName());

            // Find best match for this request
            MatchResult bestMatch = findBestMatch(request, alumni, availableAlumniIds);

            if (bestMatch != null && bestMatch.score >= MINIMUM_THRESHOLD) {
                // Create match
                MatchingResultMessage.MatchDTO match = new MatchingResultMessage.MatchDTO(
                        request.getId(),
                        request.getStudent().getId(),
                        bestMatch.alumnus.getUserId(),
                        bestMatch.score,
                        bestMatch.reason,
                        LocalDateTime.now()
                );
                matches.add(match);

                // Remove alumnus from available pool
                availableAlumniIds.remove(bestMatch.alumnus.getUserId());

                log.info("✓ Match created: Request {} -> Alumnus {} (Score: {}, Reason: {})",
                        request.getId(),
                        bestMatch.alumnus.getUser().getFullName(),
                        bestMatch.score,
                        bestMatch.reason);

            } else {
                // No suitable match found
                String reason = bestMatch == null
                        ? "No available alumni"
                        : String.format("Best score (%d) below threshold (%d)", bestMatch.score, MINIMUM_THRESHOLD);

                unmatchedRequests.add(new MatchingResultMessage.UnmatchedRequestDTO(
                        request.getId(),
                        reason
                ));

                log.warn("✗ No match for request {}: {}", request.getId(), reason);
            }
        }

        log.info("=== Matching algorithm completed ===");
        log.info("Matches created: {}", matches.size());
        log.info("Unmatched requests: {}", unmatchedRequests.size());

        return new MatchingResultMessage(
                batchId,
                LocalDateTime.now(),
                matches,
                unmatchedRequests
        );
    }

    /**
     * Find the best matching alumnus for a given request
     * Returns null if no alumni available
     */
    private MatchResult findBestMatch(
            MentorshipRequest request,
            List<AlumniProfile> allAlumni,
            Set<UUID> availableAlumniIds) {

        MatchResult bestMatch = null;
        int highestScore = 0;

        StudentProfile studentProfile = request.getStudent().getStudentProfile();

        // Evaluate each available alumnus
        for (AlumniProfile alumnus : allAlumni) {
            // Skip if already matched
            if (!availableAlumniIds.contains(alumnus.getUserId())) {
                continue;
            }

            // Calculate compatibility score
            ScoringResult scoringResult = calculateCompatibilityScore(request, studentProfile, alumnus);

            log.debug("  Alumnus {}: Score = {} ({})",
                    alumnus.getUser().getFullName(),
                    scoringResult.totalScore,
                    scoringResult.breakdown);

            // Track best match
            if (scoringResult.totalScore > highestScore) {
                highestScore = scoringResult.totalScore;
                bestMatch = new MatchResult(
                        alumnus,
                        scoringResult.totalScore,
                        scoringResult.reason
                );
            }
        }
        return bestMatch;
    }

    /**
     * Calculate compatibility score between student request and alumnus
     * Returns total score and detailed breakdown
     */
    private ScoringResult calculateCompatibilityScore(
            MentorshipRequest request,
            StudentProfile studentProfile,
            AlumniProfile alumnus) {

        int totalScore = 0;
        List<String> reasonParts = new ArrayList<>();
        Map<String, Integer> breakdown = new HashMap<>();

        // 1. MAJOR MATCH (50 points)
        if (studentProfile.getMajor().equalsIgnoreCase(alumnus.getMajor())) {
            totalScore += WEIGHT_MAJOR_MATCH;
            breakdown.put("major_match", WEIGHT_MAJOR_MATCH);
            reasonParts.add("Same major (" + alumnus.getMajor() + ")");
        }

        // 2. CAREER INTEREST OVERLAP (30 points per overlap)
        Set<String> studentInterests = studentProfile.getCareerInterests().stream()
                .map(CareerField::getName)
                .collect(Collectors.toSet());

        Set<String> alumniExpertise = alumnus.getExpertiseFields().stream()
                .map(CareerField::getName)
                .collect(Collectors.toSet());

        Set<String> overlappingInterests = new HashSet<>(studentInterests);
        overlappingInterests.retainAll(alumniExpertise);

        int interestScore = overlappingInterests.size() * WEIGHT_CAREER_INTEREST_OVERLAP;
        if (interestScore > 0) {
            totalScore += interestScore;
            breakdown.put("interest_overlap", interestScore);
            reasonParts.add("Shared interests: " + String.join(", ", overlappingInterests));
        }

        // 3. REQUEST TYPE MATCH (20 points)
        if (alumnus.getWillingnessToHelp().contains(request.getRequestType())) {
            totalScore += WEIGHT_REQUEST_TYPE_MATCH;
            breakdown.put("request_type_match", WEIGHT_REQUEST_TYPE_MATCH);
            reasonParts.add("Offers " + request.getRequestType().name().toLowerCase().replace("_", " "));
        }

        // 4. COMPANY TIER BONUS (10 points)
        if (TOP_TIER_COMPANIES.stream().anyMatch(company ->
                alumnus.getCurrentCompany().equalsIgnoreCase(company))) {
            totalScore += WEIGHT_COMPANY_TIER_BONUS;
            breakdown.put("top_company", WEIGHT_COMPANY_TIER_BONUS);
            reasonParts.add("Works at " + alumnus.getCurrentCompany());
        }

        // Build human-readable reason
        String reason = reasonParts.isEmpty()
                ? "No strong connections"
                : String.join("; ", reasonParts);

        return new ScoringResult(totalScore, reason, breakdown);
    }

    // =====================================================
    // HELPER CLASSES
    // =====================================================

    /**
     * Holds the result of finding a match
     */
    private static class MatchResult {
        AlumniProfile alumnus;
        int score;
        String reason;

        MatchResult(AlumniProfile alumnus, int score, String reason) {
            this.alumnus = alumnus;
            this.score = score;
            this.reason = reason;
        }
    }

    /**
     * Holds the scoring result with breakdown
     */
    private static class ScoringResult {
        int totalScore;
        String reason;
        Map<String, Integer> breakdown;

        ScoringResult(int totalScore, String reason, Map<String, Integer> breakdown) {
            this.totalScore = totalScore;
            this.reason = reason;
            this.breakdown = breakdown;
        }
    }
}