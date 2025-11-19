package depauw.mnguyen.delink.features.match.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import depauw.mnguyen.delink.models.enums.RequestType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudentRequestMatchingRequest(
    @NotNull(message = "Request type is required.")
    @JsonProperty("type")
    RequestType requestType,

    @NotBlank(message = "A message to the mentor is required.")
    @Size(max = 1000, message = "Message cannot exceed 1000 characters.")
    String message,
    String resumeS3Key
) {}