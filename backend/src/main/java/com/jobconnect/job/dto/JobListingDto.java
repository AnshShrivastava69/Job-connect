package com.jobconnect.job.dto;

import com.jobconnect.job.JobListing;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class JobListingDto {
    private Long id;
    private String title;
    private String description;
    private JobListing.ListingType type;
    private String location;
    private String salaryRange;
    private String skillsRequired;
    private String experienceRequired;
    private LocalDate deadline;
    private JobListing.ListingStatus status;
    private LocalDateTime createdAt;

    // Employer info (denormalized for convenience)
    private Long employerId;
    private String companyName;
    private String companyLocation;
    private String industry;

    // Set only for jobs imported from external job sites
    private String source;
    private String externalUrl;

    // Skill match (only filled in for logged-in seekers when the job lists required skills)
    private Integer matchScore;
    private List<String> matchedSkills;
    private List<String> missingSkills;
}
