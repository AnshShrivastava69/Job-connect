package com.jobconnect.user.dto;

import lombok.Data;

@Data
public class UpdateEmployerProfileRequest {
    private String companyName;
    private String description;
    private String website;
    private String location;
    private String industry;
}
