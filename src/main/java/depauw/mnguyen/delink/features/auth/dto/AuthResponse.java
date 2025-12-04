package depauw.mnguyen.delink.features.auth.dto;

import depauw.mnguyen.delink.models.enums.UserRole;

import java.util.UUID;

public record AuthResponse(
        UUID userId,
        String email,
        UserRole role
){}