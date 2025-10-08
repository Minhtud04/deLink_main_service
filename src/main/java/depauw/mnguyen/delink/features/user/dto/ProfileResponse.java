package depauw.mnguyen.delink.features.user.dto;

import depauw.mnguyen.delink.models.*;
import depauw.mnguyen.delink.models.enums.RequestType;

import java.util.*;
import java.util.stream.Collectors;

public record ProfileResponse(
        UUID userId,
        String email,
        String role,

        // ---- Student-facing ----
        Integer gradYear,
        String major,
        String aboutMe,
        String resumeS3Key,
        String linkedinProfile,          // use student/alumni value depending on role
        List<String> careerInterests,    // CareerField names

        // ---- Alumni-facing ----
        String currentCompany,
        String jobTitle,
        List<String> fieldOfExpertise,   // names if you store as CareerField; or enum names
        List<String> willingnessToHelp   // RequestType names: COFFEE_CHAT, RESUME_REVIEW
) {

    // ----- Factories -----

    public static ProfileResponse fromStudent(User user, StudentProfile sp) {
        List<String> interests = Optional.ofNullable(sp.getCareerInterests())
                .orElseGet(Set::of).stream()
                .map(CareerField::getName)
                .filter(Objects::nonNull)
                .toList();

        return new ProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getRole().name(),

                // student
                sp.getGradYear(),
                sp.getMajor(),
                sp.getAboutMe(),
                sp.getResumeS3Key(),
                sp.getLinkedinUrl(),
                interests,

                // alumni (not applicable)
                null,
                null,
                List.of(),
                List.of()
        );
    }

    public static ProfileResponse fromAlumni(User user, AlumniProfile ap) {
        List<String> expertise = Optional.ofNullable(ap.getExpertiseFields())
                .orElseGet(Set::of).stream()
                .map(cf -> {
                    return cf.getName();
                })
                .toList();

        List<String> helps = Optional.ofNullable(ap.getWillingnessToHelp())
                .orElseGet(Set::of).stream()
                .map(RequestType::name)
                .toList();

        return new ProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getRole().name(),

                // student (not applicable)
                null,
                null,
                null,
                null,
                ap.getLinkedinUrl(),
                List.of(),

                // alumni
                ap.getCurrentCompany(),
                ap.getJobTitle(),
                expertise,
                helps
        );
    }
}
