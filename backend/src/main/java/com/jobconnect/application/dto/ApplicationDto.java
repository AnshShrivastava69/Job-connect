package com.jobconnect.application.dto;

import com.jobconnect.application.Application;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApplicationDto {
    private Long id;
    private Application.ApplicationStatus status;
    private String coverLetter;
    private LocalDateTime appliedAt;

    // Job info
    private Long jobId;
    private String jobTitle;
    private String companyName;
    private String jobType;

    // Seeker info (shown to employer)
    private Long seekerId;
    private String seekerEmail;
    private String seekerName;
    private String seekerSkills;
    private String seekerResumeLink;
    private boolean seekerHasResumeFile;
}
