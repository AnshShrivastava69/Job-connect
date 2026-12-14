package com.jobconnect.job.dto;

import com.jobconnect.job.JobListing;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateJobRequest {

    @NotBlank(message = "Job title is required")
    private String title;

    @NotBlank(message = "Job description is required")
    private String description;

    @NotNull(message = "Listing type is required (JOB or INTERNSHIP)")
    private JobListing.ListingType type;

    private String location;
    private String salaryRange;
    private String skillsRequired;
    private String experienceRequired;
    private LocalDate deadline;
}
