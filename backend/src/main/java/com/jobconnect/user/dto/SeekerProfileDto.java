package com.jobconnect.user.dto;

import lombok.Data;

@Data
public class SeekerProfileDto {
    private Long id;
    private String email;
    private String fullName;
    private String bio;
    private String skills;
    private String resumeLink;
    private boolean hasResumeFile;
    private String resumeOriginalName;
    private String location;
    private String phoneNumber;
}
