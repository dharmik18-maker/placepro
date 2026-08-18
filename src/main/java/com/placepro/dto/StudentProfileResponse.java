package com.placepro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfileResponse {
    private Long id;
    private String email;
    private String fullName;
    private String phone;
    private BigDecimal cgpa;
    private String branch;
    private Integer graduationYear;
    private String resumeUrl;
    private List<String> skills;
}