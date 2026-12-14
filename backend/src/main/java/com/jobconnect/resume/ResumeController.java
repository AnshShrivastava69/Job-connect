package com.jobconnect.resume;

import com.jobconnect.application.Application;
import com.jobconnect.application.ApplicationRepository;
import com.jobconnect.common.exception.BadRequestException;
import com.jobconnect.common.exception.ResourceNotFoundException;
import com.jobconnect.common.response.ApiResponse;
import com.jobconnect.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeStorageService storage;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    /** Seeker uploads (or replaces) their resume. */
    @PostMapping(value = "/users/me/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('ROLE_SEEKER')")
    public ResponseEntity<ApiResponse<Void>> upload(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam("file") MultipartFile file) {
        storage.store(user.getUsername(), file);
        return ResponseEntity.ok(ApiResponse.success("Resume uploaded"));
    }

    /** Seeker downloads their own resume. */
    @GetMapping("/users/me/resume")
    @PreAuthorize("hasAuthority('ROLE_SEEKER')")
    public ResponseEntity<?> downloadOwn(@AuthenticationPrincipal UserDetails user) {
        return toResponse(storage.loadByEmail(user.getUsername()));
    }

    /** Seeker removes their resume. */
    @DeleteMapping("/users/me/resume")
    @PreAuthorize("hasAuthority('ROLE_SEEKER')")
    public ResponseEntity<ApiResponse<Void>> deleteOwn(@AuthenticationPrincipal UserDetails user) {
        storage.delete(user.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Resume removed"));
    }

    /** Employer downloads the resume of an applicant to one of THEIR job listings. */
    @GetMapping("/applications/{applicationId}/resume")
    @PreAuthorize("hasAuthority('ROLE_EMPLOYER')")
    public ResponseEntity<?> downloadForEmployer(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long applicationId) {

        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        Long employerId = userRepository.findByEmail(user.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found")).getId();
        if (!app.getJobListing().getEmployer().getId().equals(employerId)) {
            throw new BadRequestException("You can only view resumes for applications to your own listings");
        }
        return toResponse(storage.loadByUserId(app.getSeeker().getId()));
    }

    private ResponseEntity<?> toResponse(ResumeStorageService.StoredResume r) {
        String name = r.originalName() == null ? "resume" : r.originalName();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(r.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(name, StandardCharsets.UTF_8).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(r.resource());
    }
}
