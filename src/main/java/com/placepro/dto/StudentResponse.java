package com.placepro.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentResponse {
    private Long id;
    private String email;
    private String fullName;
    private String phone;
    private BigDecimal cgpa;
    private String branch;
    private Integer graduationYear;
}