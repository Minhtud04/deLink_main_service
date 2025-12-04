package depauw.mnguyen.delink.features.auth;


import depauw.mnguyen.delink.features.auth.dto.*;
import depauw.mnguyen.delink.config.security.UserPrincipal;
import depauw.mnguyen.delink.dto.ApiResponse;
import depauw.mnguyen.delink.features.auth.dto.AuthResponse;
import depauw.mnguyen.delink.features.auth.dto.RegisterRequest;
import depauw.mnguyen.delink.models.User;
import depauw.mnguyen.delink.models.enums.UserRole;
import depauw.mnguyen.delink.utils.ErrorHandler.ErrorException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;
    private final Logger log = LoggerFactory.getLogger(AuthController.class);;
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<@NonNull ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        log.info("auth controller reached");
        User newUser = authService.registerNewUser(request);

        ApiResponse response = new ApiResponse(
                "OK",
                HttpStatus.CREATED.value(),
                new AuthResponse(newUser.getId(),
                        newUser.getEmail(),
                        newUser.getRole()
                ),
                "Registration successful"
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }


    //delete session in Redis
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest request) {
        // Invalidate the session
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        // Clear the security context
        SecurityContextHolder.clearContext();

        ApiResponse<Void> response = new ApiResponse<>(
                "OK",
                HttpStatus.OK.value(),
                null,
                "Logout successful."
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<@NonNull ApiResponse<AuthResponse>> getSessionUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ErrorException.ResourceNotFound("Unauthorized");
        }

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        UserRole role = "STUDENT".equalsIgnoreCase(principal.getRole()) ? UserRole.STUDENT : UserRole.ALUMNI;
        AuthResponse authResponse = new AuthResponse(
                principal.getId(),
                principal.getUsername(),
                role
        );

        ApiResponse<AuthResponse> apiResponse = new ApiResponse<>(
                "OK",
                HttpStatus.OK.value(),
                authResponse,
                "User session data retrieved successfully"
        );

        return ResponseEntity.ok(apiResponse);
    }
}
