package com.placepro.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CompanyUpdateRequest {

    @Size(min = 2, max = 150, message = "Company name must be between 2 and 150 characters")
    private String companyName;

    private String industry;

    private String website;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;
}