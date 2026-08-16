package com.placepro.controller;

import com.placepro.dto.LoginRequest;
import com.placepro.dto.LoginResponse;
import com.placepro.dto.StudentRegisterRequest;
import com.placepro.dto.StudentResponse;
import com.placepro.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register/student")
    public ResponseEntity<StudentResponse> registerStudent(@Valid @RequestBody StudentRegisterRequest request) {
        StudentResponse response = authService.registerStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}