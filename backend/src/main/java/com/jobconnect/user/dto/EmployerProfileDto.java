package com.jobconnect.user.dto;

import lombok.Data;

@Data
public class EmployerProfileDto {
    private Long id;
    private String email;
    private String companyName;
    private String description;
    private String website;
    private String location;
    private String industry;
}
