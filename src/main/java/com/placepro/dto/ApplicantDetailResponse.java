package com.placepro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplicantDetailResponse {
    private Long applicationId;
    private String status;
    private LocalDateTime appliedAt;

    private Long studentId;
    private String fullName;
    private String email;
    private String phone;
    private BigDecimal cgpa;
    private String branch;
    private Integer graduationYear;
    private List<String> skills;
}