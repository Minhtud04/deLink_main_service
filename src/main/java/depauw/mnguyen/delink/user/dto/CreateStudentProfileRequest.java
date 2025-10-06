package depauw.mnguyen.delink.user.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public record CreateStudentProfileRequest(

        String role,

        @NotNull(message = "Graduation year is required.")
        Integer gradYear,

        @NotNull(message = "Major is required.")
        @Size(min = 2, max = 100)
        String major,

        @Size(max = 200)
        String aboutMe,

        List<String> careerInterest,

        String fiveYearImagination,

        @URL(message = "Please provide a valid LinkedIn URL.")
        String linkedinProfile,

        @URL(message = "Please upload a resume")
        @Nullable
        String resumeUrl
) {}