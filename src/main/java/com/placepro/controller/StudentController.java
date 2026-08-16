package com.placepro.controller;

import com.placepro.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    @GetMapping("/profile")
    public Map<String, Object> getProfile(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Map<String, Object> response = new HashMap<>();
        response.put("email", userDetails.getUser().getEmail());
        response.put("role", userDetails.getUser().getRole().name());
        response.put("message", "This is a protected endpoint — you are authenticated!");
        return response;
    }
}