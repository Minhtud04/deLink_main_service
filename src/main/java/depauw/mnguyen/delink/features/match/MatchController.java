package depauw.mnguyen.delink.features.match;

import depauw.mnguyen.delink.config.security.UserPrincipal;
import depauw.mnguyen.delink.dto.ApiResponse;
import depauw.mnguyen.delink.features.match.dto.MatchResultResponse;
import depauw.mnguyen.delink.features.match.dto.StudentRequestMatchingRequest;
import jakarta.validation.Valid;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/match")
public class MatchController {

    private final MatchService matchService;

    // Use constructor injection for the service dependency
    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping("student/match-request")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<@NonNull ApiResponse<Void>> createMentorshipRequest(@Valid @RequestBody StudentRequestMatchingRequest request, Authentication authentication) {

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        matchService.CreateMentorshipRequest(request, userPrincipal);

        ApiResponse<Void> apiResponse = new ApiResponse<>(
                "success",
                HttpStatus.CREATED.value(),
                null,
                "Request created successfully."
        );

        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    @GetMapping("/match-result")
    public ResponseEntity<@NonNull ApiResponse<MatchResultResponse>> getMatchResult(Authentication authentication){
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        var userId = userPrincipal.getId();

        MatchResultResponse matchResult = matchService.getMatchInfo(userId);

        if (matchResult != null) {
            ApiResponse<MatchResultResponse> apiResponse = new ApiResponse<>(
                    "success",
                    HttpStatus.OK.value(),
                    matchResult,
                    "Match found successfully."
            );
            return ResponseEntity.ok(apiResponse);
        }

        ApiResponse<MatchResultResponse> apiResponse = new ApiResponse<>(
                "success",
                HttpStatus.OK.value(),
                null,
                "No active match found. Your request is still pending."
        );
        return ResponseEntity.ok(apiResponse);
    }


    @PostMapping("/admin/trigger")
    public ResponseEntity<String> triggerMatching() {
        try {
            matchService.HandleMatching();
            return ResponseEntity.ok("Matching completed successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Matching failed: " + e.getMessage());
        }
    }
}