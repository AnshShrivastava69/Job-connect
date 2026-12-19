package com.jobconnect.application;

import com.jobconnect.application.dto.ApplyRequest;
import com.jobconnect.application.dto.ApplicationDto;
import com.jobconnect.application.dto.UpdateStatusRequest;
import com.jobconnect.common.exception.BadRequestException;
import com.jobconnect.common.exception.ResourceNotFoundException;
import com.jobconnect.job.JobListing;
import com.jobconnect.job.JobListingRepository;
import com.jobconnect.user.SeekerProfile;
import com.jobconnect.user.SeekerProfileRepository;
import com.jobconnect.user.User;
import com.jobconnect.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final JobListingRepository jobListingRepository;
    private final SeekerProfileRepository seekerProfileRepository;

    // Seeker applies to a job
    @Transactional
    public ApplicationDto apply(String seekerEmail, Long jobId, ApplyRequest request) {
        User seeker = getUserByEmail(seekerEmail);
        JobListing job = jobListingRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));

        if (job.getExternalUrl() != null) {
            throw new BadRequestException("This job is listed on " + job.getSource() + ". Please apply on the original site.");
        }

        if (job.getStatus() == JobListing.ListingStatus.CLOSED) {
            throw new BadRequestException("This job listing is closed and no longer accepting applications");
        }

        if (applicationRepository.existsBySeekerAndJobListingId(seeker, jobId)) {
            throw new BadRequestException("You have already applied to this job");
        }

        SeekerProfile profile = seekerProfileRepository.findByUserId(seeker.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Seeker profile not found"));
        boolean hasResume = profile.getResumeFileName() != null
                || (profile.getResumeLink() != null && !profile.getResumeLink().isBlank());
        if (!hasResume) {
            throw new BadRequestException("Please upload your resume (or add a resume link) in your profile before applying");
        }

        Application application = Application.builder()
                .seeker(seeker)
                .jobListing(job)
                .coverLetter(request.getCoverLetter())
                .status(Application.ApplicationStatus.PENDING)
                .build();

        return toDto(applicationRepository.save(application));
    }

    // Seeker views their own applications
    public List<ApplicationDto> getMyApplications(String seekerEmail) {
        User seeker = getUserByEmail(seekerEmail);
        return applicationRepository.findBySeeker(seeker)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    // Employer views applicants for a specific job
    public List<ApplicationDto> getApplicantsForJob(String employerEmail, Long jobId) {
        JobListing job = jobListingRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        User employer = getUserByEmail(employerEmail);
        if (!job.getEmployer().getId().equals(employer.getId())) {
            throw new BadRequestException("You can only view applicants for your own listings");
        }

        return applicationRepository.findByJobListingId(jobId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    // Employer updates application status
    @Transactional
    public ApplicationDto updateStatus(String employerEmail, Long applicationId, UpdateStatusRequest request) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        User employer = getUserByEmail(employerEmail);
        if (!application.getJobListing().getEmployer().getId().equals(employer.getId())) {
            throw new BadRequestException("You can only update applications for your own job listings");
        }

        application.setStatus(request.getStatus());
        return toDto(applicationRepository.save(application));
    }

    // ---- Helpers ----

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private ApplicationDto toDto(Application application) {
        ApplicationDto dto = new ApplicationDto();
        dto.setId(application.getId());
        dto.setStatus(application.getStatus());
        dto.setCoverLetter(application.getCoverLetter());
        dto.setAppliedAt(application.getAppliedAt());

        // Job info
        dto.setJobId(application.getJobListing().getId());
        dto.setJobTitle(application.getJobListing().getTitle());
        dto.setCompanyName(application.getJobListing().getEmployer().getCompanyName());
        dto.setJobType(application.getJobListing().getType().name());

        // Seeker info
        dto.setSeekerId(application.getSeeker().getId());
        dto.setSeekerEmail(application.getSeeker().getEmail());

        seekerProfileRepository.findByUserId(application.getSeeker().getId())
                .ifPresent(profile -> {
                    dto.setSeekerName(profile.getFullName());
                    dto.setSeekerSkills(profile.getSkills());
                    dto.setSeekerResumeLink(profile.getResumeLink());
                    dto.setSeekerHasResumeFile(profile.getResumeFileName() != null);
                });

        return dto;
    }
}
