package com.jobconnect.job;

import com.jobconnect.common.response.ApiResponse;
import com.jobconnect.job.dto.CreateJobRequest;
import com.jobconnect.job.dto.JobListingDto;
import com.jobconnect.job.dto.UpdateJobRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * Job Listing REST Controller
 *
 * GET  /api/jobs               → public, paginated list of open jobs (with optional ?type=JOB or ?type=INTERNSHIP)
 * GET  /api/jobs/{id}          → public, single job detail
 * GET  /api/jobs/my            → employer's own listings
 * POST /api/jobs               → employer creates a listing
 * PUT  /api/jobs/{id}          → employer updates own listing
 * DELETE /api/jobs/{id}        → employer/admin deletes listing
 */
@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobListingController {

    private final JobListingService jobListingService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<JobListingDto>>> getAllJobs(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) JobListing.ListingType type,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size,
            @AuthenticationPrincipal UserDetails userDetails) {

        Sort order = "oldest".equalsIgnoreCase(sort)
                ? Sort.by("createdAt").ascending()
                : Sort.by("createdAt").descending();
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), order);

        String viewer = userDetails != null ? userDetails.getUsername() : null;
        Page<JobListingDto> jobs = jobListingService.searchOpenListings(q, location, skill, type, viewer, pageable);
        return ResponseEntity.ok(ApiResponse.success("Jobs fetched", jobs));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<JobListingDto>> getJobById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        String viewer = userDetails != null ? userDetails.getUsername() : null;
        return ResponseEntity.ok(ApiResponse.success("Job fetched", jobListingService.getListingById(id, viewer)));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('ROLE_EMPLOYER')")
    public ResponseEntity<ApiResponse<Page<JobListingDto>>> getMyListings(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<JobListingDto> jobs = jobListingService.getMyListings(userDetails.getUsername(), pageable);
        return ResponseEntity.ok(ApiResponse.success("Your listings fetched", jobs));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_EMPLOYER')")
    public ResponseEntity<ApiResponse<JobListingDto>> createJob(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateJobRequest request) {

        JobListingDto created = jobListingService.createListing(userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Job listing created", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_EMPLOYER')")
    public ResponseEntity<ApiResponse<JobListingDto>> updateJob(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @RequestBody UpdateJobRequest request) {

        JobListingDto updated = jobListingService.updateListing(userDetails.getUsername(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Job listing updated", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_EMPLOYER', 'ROLE_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteJob(@PathVariable Long id) {
        jobListingService.deleteListing(id);
        return ResponseEntity.ok(ApiResponse.success("Job listing deleted"));
    }
}
