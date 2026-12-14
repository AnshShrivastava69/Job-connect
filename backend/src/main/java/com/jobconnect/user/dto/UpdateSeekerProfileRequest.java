package com.jobconnect.user.dto;

import lombok.Data;

@Data
public class UpdateSeekerProfileRequest {
    private String fullName;
    private String bio;
    private String skills;
    private String resumeLink;
    private String location;
    private String phoneNumber;
}
