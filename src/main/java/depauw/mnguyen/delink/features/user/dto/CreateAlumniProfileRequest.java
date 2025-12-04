package depauw.mnguyen.delink.features.user.dto;

import depauw.mnguyen.delink.models.enums.RequestType;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public record CreateAlumniProfileRequest(
        @NotNull(message = "Graduation year is required.")
        Integer gradYear,

        @NotNull(message = "Major is required.")
        @Size(min = 2, max = 100)
        String major,

        @Size(max = 200)
        String aboutMe,

        @NotNull
        @Size(max = 100)
        String currentCompany,

        @NotNull
        @Size(max = 100)
        String jobTitle,

        @NotEmpty(message = "At least one field of expertise is required.")
        List<String> fieldOfExpertise,

        @NotEmpty(message = "Please choose at least 1 field to help")
        java.util.List<RequestType> willingnessToHelp,

        @URL(message = "Please provide a valid LinkedIn URL.")
        String linkedinProfile
) {}