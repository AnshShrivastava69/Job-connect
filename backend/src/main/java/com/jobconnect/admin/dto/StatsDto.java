package com.jobconnect.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StatsDto {
    private long totalUsers;
    private long totalSeekers;
    private long totalEmployers;
    private long totalJobListings;
    private long totalApplications;
    private long openListings;
}
