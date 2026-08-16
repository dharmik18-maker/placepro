package com.placepro.service;

import com.placepro.dto.CompanyResponse;
import com.placepro.dto.CompanyUpdateRequest;
import com.placepro.entity.Company;
import com.placepro.exception.ResourceNotFoundException;
import com.placepro.repository.CompanyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public CompanyResponse getProfile(Long userId) {
        Company company = companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Company profile not found"));
        return mapToResponse(company);
    }

    @Transactional
    public CompanyResponse updateProfile(Long userId, CompanyUpdateRequest request) {
        Company company = companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Company profile not found"));

        if (request.getCompanyName() != null) {
            company.setCompanyName(request.getCompanyName());
        }
        if (request.getIndustry() != null) {
            company.setIndustry(request.getIndustry());
        }
        if (request.getWebsite() != null) {
            company.setWebsite(request.getWebsite());
        }
        if (request.getDescription() != null) {
            company.setDescription(request.getDescription());
        }

        Company updated = companyRepository.save(company);
        return mapToResponse(updated);
    }

    private CompanyResponse mapToResponse(Company company) {
        return new CompanyResponse(
                company.getId(),
                company.getUser().getEmail(),
                company.getCompanyName(),
                company.getIndustry(),
                company.getWebsite(),
                company.getDescription()
        );
    }
}