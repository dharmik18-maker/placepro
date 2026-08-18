package com.placepro.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StudentUpdateRequest {
    private String fullName;
    private String phone;
    private BigDecimal cgpa;
    private String branch;
    private Integer graduationYear;
}