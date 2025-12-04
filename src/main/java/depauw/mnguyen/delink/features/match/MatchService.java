package depauw.mnguyen.delink.features.match;

import depauw.mnguyen.delink.config.security.UserPrincipal;
import depauw.mnguyen.delink.features.match.Queue.QueueService.QueueService;
import depauw.mnguyen.delink.features.match.dto.MatchResultResponse;
import depauw.mnguyen.delink.features.match.dto.MatchingResultMessage;
import depauw.mnguyen.delink.features.match.dto.MatchingRequestMessage;

import depauw.mnguyen.delink.features.match.dto.StudentRequestMatchingRequest;
import depauw.mnguyen.delink.features.match.dto.mapper.MatchingMessageMapper;
import depauw.mnguyen.delink.features.match.repository.MatchResultRepository;
import depauw.mnguyen.delink.features.match.repository.MatchingRequestRepository;
import depauw.mnguyen.delink.features.user.repository.AlumniProfileRepository;
import depauw.mnguyen.delink.features.user.repository.StudentProfileRepository;
import depauw.mnguyen.delink.features.user.repository.UserRepository;
import depauw.mnguyen.delink.models.*;
import depauw.mnguyen.delink.models.enums.AlumniAvailability;
import depauw.mnguyen.delink.models.enums.MatchStatus;
import depauw.mnguyen.delink.models.enums.RequestStatus;
import depauw.mnguyen.delink.models.enums.RequestType;
import depauw.mnguyen.delink.utils.ErrorHandler.ErrorException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class MatchService {

    private final MatchingRequestRepository requestRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final UserRepository userRepository; // Added missing dependency
    private final AlumniProfileRepository alumniProfileRepository;
    private final MatchResultRepository matchResultRepository;
    private final MatchingAlgorithmService matchingAlgorithmService;


    public MatchService(MatchResultRepository matchResultRepository, MatchingRequestRepository requestRepository, StudentProfileRepository studentProfileRepository, UserRepository userRepository, AlumniProfileRepository alumniProfileRepository, MatchingAlgorithmService matchingAlgorithmService)
    {
        this.requestRepository = requestRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.userRepository = userRepository;
        this.alumniProfileRepository = alumniProfileRepository;
        this.matchResultRepository = matchResultRepository;

        this.matchingAlgorithmService = matchingAlgorithmService;
    }

    @Transactional
    public MentorshipRequest CreateMentorshipRequest(StudentRequestMatchingRequest request, UserPrincipal principal) {
        if (request.requestType() == RequestType.RESUME_REVIEW && (request.resumeS3Key() == null || request.resumeS3Key().isBlank())) {
            throw new ErrorException.BadRequest("A resume is required for a resume review request.");
        }

        User student = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ErrorException.ResourceNotFound("Authenticated user could not be found."));
        studentProfileRepository.findById(principal.getId())
                .orElseThrow(() -> new ErrorException.ResourceNotFound("You must create a profile before sending a matching request."));
        if (requestRepository.existsByStudentIdAndStatus(principal.getId(), RequestStatus.PENDING)) {
            throw new ErrorException.BadRequest("You already have a pending mentorship request. Please wait for it to be matched.");
        }
        MentorshipRequest newRequest = new MentorshipRequest();
        MentorshipRequestMapper(newRequest, request, student);
        MentorshipRequest savedRequest = requestRepository.save(newRequest);
        return savedRequest;
    }

    @Transactional(readOnly = true)
    public MatchResultResponse getMatchInfo(UUID userId) {
        log.info("Fetching match info for user: {}", userId);
        // Try to find match where user is either student or alumnus
        Optional<Match> matchOpt = matchResultRepository.findActiveMatchByUserId(userId);
        if (matchOpt.isEmpty()) {
            log.info("No active match found for user: {}", userId);
            return null;
        }
        Match match = matchOpt.get();
        log.info("Found match {} for user {}", match.getId(), userId);
        return buildMatchResultResponse(match);
    }


    /* In the future -> CronJob schedule -> process accroding to batch */
    @Transactional
    public void HandleMatching(){
        var batchId = UUID.randomUUID().toString();
        List<MentorshipRequest> pendingRequests = requestRepository.findByStatusOrderByCreatedAtAsc(RequestStatus.PENDING);
        List<AlumniProfile> availableAlumni = alumniProfileRepository.findByAvailabilityStatus(AlumniAvailability.AVAILABLE);
        if (pendingRequests.isEmpty()) {
            log.info("No pending requests. Skipping matching.");
            return;
        }
        if (availableAlumni.isEmpty()) {
            log.warn("No available alumni. {} requests remain pending.", pendingRequests.size());
            return;
        }
        //Extenal Matching - send to queue
        matchingAlgorithmService.ExternalMatchingProcess(batchId, pendingRequests, availableAlumni);

        //Internal matching - using InternalProcess
//        var messageResult = matchingAlgorithmService.InternalMatchingProcess(batchId, pendingRequests, availableAlumni);
//        persistMatches(messageResult);
    }


    @Transactional
    public void persistMatches(MatchingResultMessage result) {
        log.info("Persisting {} matches to database", result.getMatches().size());

        for (MatchingResultMessage.MatchDTO matchDTO : result.getMatches()) {
            try {
                // Fetch entities
                MentorshipRequest request = requestRepository.findById(matchDTO.getRequestId())
                        .orElseThrow(() -> new RuntimeException("Request not found: " + matchDTO.getRequestId()));

                User student = userRepository.findById(matchDTO.getStudentId())
                        .orElseThrow(() -> new RuntimeException("Student not found: " + matchDTO.getStudentId()));

                User alumnus = userRepository.findById(matchDTO.getAlumniId())
                        .orElseThrow(() -> new RuntimeException("Alumnus not found: " + matchDTO.getAlumniId()));

                // Create match entity
                Match match = new Match();
                match.setRequest(request);
                match.setStudent(student);
                match.setAlumnus(alumnus);
                match.setStatus(MatchStatus.ACTIVE);
                match.setCreatedAt(matchDTO.getMatchedAt());

                // ✅ Store algorithm results
                match.setCompatibilityScore(matchDTO.getCompatibilityScore());
                match.setMatchReason(matchDTO.getMatchReason());

                matchResultRepository.save(match);

                // Update request status
                request.setStatus(RequestStatus.MATCHED);
                requestRepository.save(request);

                // Update alumni availability
                AlumniProfile alumniProfile = alumniProfileRepository.findById(matchDTO.getAlumniId())
                        .orElseThrow(() -> new RuntimeException("Alumni profile not found"));
                alumniProfile.setAvailabilityStatus(AlumniAvailability.ASSIGNED);
                alumniProfileRepository.save(alumniProfile);

                log.info("✓ Persisted match: Request {} -> {} & {} (Score: {}, Reason: {})",
                        matchDTO.getRequestId(),
                        student.getFullName(),
                        alumnus.getFullName(),
                        matchDTO.getCompatibilityScore(),
                        matchDTO.getMatchReason());

            } catch (Exception e) {
                log.error("Failed to persist match for request: {}", matchDTO.getRequestId(), e);
            }
        }

        // Log unmatched requests
        if (!result.getUnmatchedRequests().isEmpty()) {
            log.warn("=== {} requests remain unmatched ===", result.getUnmatchedRequests().size());
            result.getUnmatchedRequests().forEach(unmatched ->
                    log.warn("  Request {}: {}", unmatched.getRequestId(), unmatched.getReason())
            );
        }
    }


    /**
     * Build complete MatchResultResponse from Match entity
     */
    private MatchResultResponse buildMatchResultResponse(Match match) {
        User student = match.getStudent();
        User alumnus = match.getAlumnus();
        MentorshipRequest request = match.getRequest();
        StudentProfile studentProfile = student.getStudentProfile();
        AlumniProfile alumniProfile = alumnus.getAlumniProfile();

        // Build student profile DTO
        MatchResultResponse.StudentProfileDTO studentDTO = new MatchResultResponse.StudentProfileDTO(
                student.getId(),
                student.getFullName(),
                student.getEmail(),
                studentProfile.getGradYear(),
                studentProfile.getMajor(),
                studentProfile.getAboutMe(),
                studentProfile.getLinkedinUrl(),
                studentProfile.getCareerInterests().stream()
                        .map(CareerField::getName)
                        .collect(Collectors.toSet())
        );

        // Build alumni profile DTO
        MatchResultResponse.AlumniProfileDTO alumniDTO = new MatchResultResponse.AlumniProfileDTO(
                alumnus.getId(),
                alumnus.getFullName(),
                alumnus.getEmail(),
                alumniProfile.getGradYear(),
                alumniProfile.getMajor(),
                alumniProfile.getAboutMe(),
                alumniProfile.getCurrentCompany(),
                alumniProfile.getJobTitle(),
                alumniProfile.getLinkedinUrl(),
                alumniProfile.getExpertiseFields().stream()
                        .map(CareerField::getName)
                        .collect(Collectors.toSet()),
                alumniProfile.getWillingnessToHelp().stream()
                        .map(Enum::name)
                        .collect(Collectors.toSet())
        );

        // Build request details DTO
        MatchResultResponse.RequestDetailsDTO requestDTO = new MatchResultResponse.RequestDetailsDTO(
                request.getId(),
                request.getRequestType().name(),
                request.getMessage(),
                request.getResumeS3Key(),
                request.getCreatedAt()
        );

        // Build complete response
        return new MatchResultResponse(
                match.getId(),
                match.getStatus().name(),
                match.getCreatedAt(),
                match.getCompletedAt(),
                // ✅ Now pulling from database instead of hardcoded
                match.getCompatibilityScore() != null ? match.getCompatibilityScore() : 0,
                match.getMatchReason() != null ? match.getMatchReason() : "Matched by algorithm",
                studentDTO,
                alumniDTO,
                requestDTO
        );
    }
    private void MentorshipRequestMapper(MentorshipRequest newRequest, StudentRequestMatchingRequest request, User student) {
        newRequest.setStudent(student);
        newRequest.setRequestType(request.requestType());
        newRequest.setMessage(request.message());
        newRequest.setStatus(RequestStatus.PENDING); // All new requests start as PENDING.

        if (request.requestType() == RequestType.RESUME_REVIEW) {
            newRequest.setResumeS3Key(request.resumeS3Key());
        }
    }
}