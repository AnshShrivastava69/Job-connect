package com.jobconnect.job.dto;

import com.jobconnect.job.JobListing;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateJobRequest {
    private String title;
    private String description;
    private JobListing.ListingType type;
    private String location;
    private String salaryRange;
    private String skillsRequired;
    private String experienceRequired;
    private LocalDate deadline;
    private JobListing.ListingStatus status;
}
