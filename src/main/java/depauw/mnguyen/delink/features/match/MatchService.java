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
    private final MatchingMessageMapper messageMapper;
    private final QueueService queueService;

    private final MatchingAlgorithmService matchingAlgorithmService;


    public MatchService(QueueService queueService, MatchingMessageMapper messageMapper, MatchResultRepository matchResultRepository, MatchingRequestRepository requestRepository, StudentProfileRepository studentProfileRepository, UserRepository userRepository, AlumniProfileRepository alumniProfileRepository, MatchingAlgorithmService matchingAlgorithmService)
    {
        this.requestRepository = requestRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.userRepository = userRepository;
        this.alumniProfileRepository = alumniProfileRepository;
        this.matchResultRepository = matchResultRepository;

        this.messageMapper = messageMapper;
        this.queueService = queueService;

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

        //ExternalMatchingProcess(batchId, pendingRequests, availableAlumni);
        var messageResult = matchingAlgorithmService.InternalMatchingProcess(batchId, pendingRequests, availableAlumni);
        persistMatches(messageResult);
    }

    private void ExternalMatchingProcess(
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

                Match match = new Match();
                match.setRequest(request);
                match.setStudent(student);
                match.setAlumnus(alumnus);
                match.setStatus(MatchStatus.ACTIVE);
                match.setCreatedAt(matchDTO.getMatchedAt());

                matchResultRepository.save(match);

                // Update request status
                request.setStatus(RequestStatus.MATCHED);
                requestRepository.save(request);

                // Update alumni availability
                AlumniProfile alumniProfile = alumniProfileRepository.findById(matchDTO.getAlumniId())
                        .orElseThrow(() -> new RuntimeException("Alumni profile not found"));
                alumniProfile.setAvailabilityStatus(AlumniAvailability.ASSIGNED);
                alumniProfileRepository.save(alumniProfile);

                log.info("Persisted match: Request {} -> Student {} & Alumni {} (Score: {})",
                        matchDTO.getRequestId(), matchDTO.getStudentId(),
                        matchDTO.getAlumniId(), matchDTO.getCompatibilityScore());

            } catch (Exception e) {
                log.error("Failed to persist match for request: {}", matchDTO.getRequestId(), e);
            }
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
                0, // TODO: Store compatibility score in Match entity if needed
                "Match created by algorithm", // TODO: Store match reason in Match entity if needed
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