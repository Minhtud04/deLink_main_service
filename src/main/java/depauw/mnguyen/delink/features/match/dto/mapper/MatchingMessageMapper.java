package depauw.mnguyen.delink.features.match.dto.mapper;

import depauw.mnguyen.delink.models.AlumniProfile;
import depauw.mnguyen.delink.models.CareerField;
import depauw.mnguyen.delink.models.MentorshipRequest;
import depauw.mnguyen.delink.models.StudentProfile;
import depauw.mnguyen.delink.models.enums.RequestType;
import depauw.mnguyen.delink.features.match.dto.MatchingRequestMessage;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Maps entities to queue DTOs
 * Converts database entities to lightweight DTOs for queue messages
 */
@Component
public class MatchingMessageMapper {

    public MatchingRequestMessage.RequestDTO toRequestDTO(MentorshipRequest request) {
        StudentProfile studentProfile = request.getStudent().getStudentProfile();

        return new MatchingRequestMessage.RequestDTO(
                request.getId(),
                request.getStudent().getId(),
                request.getStudent().getFullName(),
                request.getStudent().getEmail(),
                request.getRequestType().name(),
                request.getMessage(),
                request.getResumeS3Key(),
                request.getCreatedAt(),
                // Student profile data
                studentProfile.getMajor(),
                studentProfile.getGradYear(),
                extractCareerFieldNames(studentProfile.getCareerInterests())
        );
    }

    /**
     * Convert AlumniProfile entity to AlumniDTO
     */
    public MatchingRequestMessage.AlumniDTO toAlumniDTO(AlumniProfile alumniProfile) {
        return new MatchingRequestMessage.AlumniDTO(
                alumniProfile.getUserId(),
                alumniProfile.getUser().getFullName(),
                alumniProfile.getUser().getEmail(),
                alumniProfile.getMajor(),
                alumniProfile.getGradYear(),
                alumniProfile.getAboutMe(),
                alumniProfile.getCurrentCompany(),
                alumniProfile.getJobTitle(),
                alumniProfile.getLinkedinUrl(),
                extractCareerFieldNames(alumniProfile.getExpertiseFields()),
                extractRequestTypeNames(alumniProfile.getWillingnessToHelp())
        );
    }

    /**
     * Extract career field names from CareerField entities
     */
    private Set<String> extractCareerFieldNames(Set<CareerField> careerFields) {
        if (careerFields == null) {
            return Set.of();
        }
        return careerFields.stream()
                .map(CareerField::getName)
                .collect(Collectors.toSet());
    }

    /**
     * Extract request type names from RequestType enums
     */
    private Set<String> extractRequestTypeNames(Set<RequestType> requestTypes) {
        if (requestTypes == null) {
            return Set.of();
        }
        return requestTypes.stream()
                .map(RequestType::name)
                .collect(Collectors.toSet());
    }
}