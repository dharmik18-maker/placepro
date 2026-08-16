package com.placepro.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class JobRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    private String location;

    @DecimalMin(value = "0.0", message = "Salary cannot be negative")
    private BigDecimal salary;

    @DecimalMin(value = "0.0", message = "CGPA cannot be negative")
    @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10")
    private BigDecimal minimumCgpa;

    private String branch;

    private Integer graduationYear;

    @Future(message = "Deadline must be in the future")
    private LocalDate deadline;
}