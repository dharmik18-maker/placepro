package com.placepro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlacementStatisticsResponse {
    private long totalStudents;
    private long totalCompanies;
    private long totalJobs;
    private long totalApplications;
    private long totalSelected;
    private long totalRejected;
    private long totalShortlisted;
    private long totalApplied;
}