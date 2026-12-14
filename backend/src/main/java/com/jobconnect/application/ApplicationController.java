package com.jobconnect.application;

import com.jobconnect.application.dto.ApplyRequest;
import com.jobconnect.application.dto.ApplicationDto;
import com.jobconnect.application.dto.UpdateStatusRequest;
import com.jobconnect.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Application REST Controller
 *
 * POST /api/applications/{jobId}              → Seeker applies to a job
 * GET  /api/applications/my                   → Seeker views their applications
 * GET  /api/jobs/{jobId}/applications         → Employer views applicants
 * PUT  /api/applications/{id}/status          → Employer updates application status
 */
@RestController
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/api/applications/{jobId}")
    @PreAuthorize("hasAuthority('ROLE_SEEKER')")
    public ResponseEntity<ApiResponse<ApplicationDto>> applyToJob(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long jobId,
            @RequestBody ApplyRequest request) {

        ApplicationDto application = applicationService.apply(userDetails.getUsername(), jobId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Application submitted successfully", application));
    }

    @GetMapping("/api/applications/my")
    @PreAuthorize("hasAuthority('ROLE_SEEKER')")
    public ResponseEntity<ApiResponse<List<ApplicationDto>>> getMyApplications(
            @AuthenticationPrincipal UserDetails userDetails) {

        List<ApplicationDto> applications = applicationService.getMyApplications(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Applications fetched", applications));
    }

    @GetMapping("/api/jobs/{jobId}/applications")
    @PreAuthorize("hasAuthority('ROLE_EMPLOYER')")
    public ResponseEntity<ApiResponse<List<ApplicationDto>>> getApplicantsForJob(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long jobId) {

        List<ApplicationDto> applicants = applicationService.getApplicantsForJob(userDetails.getUsername(), jobId);
        return ResponseEntity.ok(ApiResponse.success("Applicants fetched", applicants));
    }

    @PutMapping("/api/applications/{id}/status")
    @PreAuthorize("hasAuthority('ROLE_EMPLOYER')")
    public ResponseEntity<ApiResponse<ApplicationDto>> updateApplicationStatus(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request) {

        ApplicationDto updated = applicationService.updateStatus(userDetails.getUsername(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Application status updated", updated));
    }
}
