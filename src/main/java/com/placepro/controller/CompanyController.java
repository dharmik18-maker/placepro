package com.placepro.controller;

import com.placepro.dto.CompanyResponse;
import com.placepro.dto.CompanyUpdateRequest;
import com.placepro.security.CustomUserDetails;
import com.placepro.service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/company")
public class CompanyController {

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping("/profile")
    public ResponseEntity<CompanyResponse> getProfile(@AuthenticationPrincipal CustomUserDetails userDetails) {
        CompanyResponse response = companyService.getProfile(userDetails.getUserId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<CompanyResponse> updateProfile(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                            @Valid @RequestBody CompanyUpdateRequest request) {
        CompanyResponse response = companyService.updateProfile(userDetails.getUserId(), request);
        return ResponseEntity.ok(response);
    }
}