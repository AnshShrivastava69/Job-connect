package com.jobconnect.user;

import com.jobconnect.common.response.ApiResponse;
import com.jobconnect.user.dto.EmployerProfileDto;
import com.jobconnect.user.dto.SeekerProfileDto;
import com.jobconnect.user.dto.UpdateEmployerProfileRequest;
import com.jobconnect.user.dto.UpdateSeekerProfileRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * UserController — profile endpoints for both seekers and employers.
 *
 * @AuthenticationPrincipal UserDetails — injects the currently logged-in user
 * from the JWT token (set by JwtAuthFilter).
 *
 * @PreAuthorize — method-level security. Only users with the specified role can call the method.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // ========== SEEKER ENDPOINTS ==========

    @GetMapping("/users/me")
    @PreAuthorize("hasAuthority('ROLE_SEEKER')")
    public ResponseEntity<ApiResponse<SeekerProfileDto>> getSeekerProfile(
            @AuthenticationPrincipal UserDetails userDetails) {

        SeekerProfileDto profile = userService.getSeekerProfile(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Profile fetched", profile));
    }

    @PutMapping("/users/me")
    @PreAuthorize("hasAuthority('ROLE_SEEKER')")
    public ResponseEntity<ApiResponse<SeekerProfileDto>> updateSeekerProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UpdateSeekerProfileRequest request) {

        SeekerProfileDto profile = userService.updateSeekerProfile(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated", profile));
    }

    // ========== EMPLOYER ENDPOINTS ==========

    @GetMapping("/employers/me")
    @PreAuthorize("hasAuthority('ROLE_EMPLOYER')")
    public ResponseEntity<ApiResponse<EmployerProfileDto>> getEmployerProfile(
            @AuthenticationPrincipal UserDetails userDetails) {

        EmployerProfileDto profile = userService.getEmployerProfile(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Employer profile fetched", profile));
    }

    @PutMapping("/employers/me")
    @PreAuthorize("hasAuthority('ROLE_EMPLOYER')")
    public ResponseEntity<ApiResponse<EmployerProfileDto>> updateEmployerProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UpdateEmployerProfileRequest request) {

        EmployerProfileDto profile = userService.updateEmployerProfile(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Employer profile updated", profile));
    }
}
