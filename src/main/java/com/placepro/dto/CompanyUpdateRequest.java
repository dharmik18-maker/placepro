package com.placepro.dto;

import lombok.Data;

@Data
public class CompanyUpdateRequest {
    private String companyName;
    private String industry;
    private String website;
    private String description;
}