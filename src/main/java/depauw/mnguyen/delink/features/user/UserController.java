package depauw.mnguyen.delink.features.user;

import depauw.mnguyen.delink.dto.ApiResponse;
import depauw.mnguyen.delink.features.user.dto.CreateAlumniProfileRequest;
import depauw.mnguyen.delink.features.user.dto.CreateStudentProfileRequest;
import depauw.mnguyen.delink.features.user.dto.ProfileResponse;
import depauw.mnguyen.delink.config.security.UserPrincipal;
import jakarta.validation.Valid;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Handles student and alumni profile creation & retrieval.
 */
@RestController
@RequestMapping("/profile")
public class UserController {

    private final UserService userService;
    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Create or update a Student profile.
     */
    @PostMapping("/student")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<@NonNull ApiResponse<Void>> createOrUpdateStudentProfile(
            @Valid @RequestBody CreateStudentProfileRequest request,
            Authentication authentication) {

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        UUID userId = principal.getId();

        log.info("Student [{}] is creating/updating profile", userId);

        boolean created = userService.upsertStudentProfile(userId, request);

        ApiResponse<Void> response = new ApiResponse<>(
                "OK",
                created ? HttpStatus.CREATED.value() : HttpStatus.OK.value(),
                null,
                created ? "Student profile created successfully."
                        : "Student profile updated successfully."
        );

        return new ResponseEntity<>(response, created ? HttpStatus.CREATED : HttpStatus.OK);
    }

    /**
     * Create or update an Alumni profile.
     */
    @PostMapping("/alumni")
    @PreAuthorize("hasRole('ALUMNI')")
    public ResponseEntity<@NonNull ApiResponse<Void>> createOrUpdateAlumniProfile(
            @Valid @RequestBody CreateAlumniProfileRequest request,
            Authentication authentication) {

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        UUID userId = principal.getId();
        log.info("Alumni [{}] is creating/updating profile", principal.getUsername());

        boolean created = userService.upsertAlumniProfile(userId, request);

        ApiResponse<Void> response = new ApiResponse<>(
                "OK",
                created ? HttpStatus.CREATED.value() : HttpStatus.OK.value(),
                null,
                created ? "Alumni profile created successfully."
                        : "Alumni profile updated successfully."
        );

        return new ResponseEntity<>(response, created ? HttpStatus.CREATED : HttpStatus.OK);
    }

    /**
     * Retrieve the authenticated user's own profile.
     */
    @GetMapping("/me")
    public ResponseEntity<@NonNull ApiResponse<ProfileResponse>> getMyProfile(Authentication authentication) {
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        UUID userId = principal.getId();
        log.info("Fetching profile for user [{}]", principal.getUsername());

        ProfileResponse profile = userService.getProfileForUser(userId);
        ApiResponse<ProfileResponse> response = new ApiResponse<>(
                "OK",
                HttpStatus.OK.value(),
                profile,
                "Profile retrieved successfully."
        );
        return ResponseEntity.ok(response);
    }
}