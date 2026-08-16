package com.placepro.service;

import com.placepro.dto.LoginRequest;
import com.placepro.dto.LoginResponse;
import com.placepro.dto.StudentRegisterRequest;
import com.placepro.dto.StudentResponse;
import com.placepro.entity.Student;
import com.placepro.entity.User;
import com.placepro.enums.Role;
import com.placepro.exception.DuplicateResourceException;
import com.placepro.exception.InvalidCredentialsException;
import com.placepro.repository.StudentRepository;
import com.placepro.repository.UserRepository;
import com.placepro.security.CustomUserDetails;
import com.placepro.security.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, StudentRepository studentRepository,
                        PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
                        JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public StudentResponse registerStudent(StudentRegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);
        User savedUser = userRepository.save(user);

        Student student = new Student();
        student.setUser(savedUser);
        student.setFullName(request.getFullName());
        student.setPhone(request.getPhone());
        student.setCgpa(request.getCgpa());
        student.setBranch(request.getBranch());
        student.setGraduationYear(request.getGraduationYear());
        Student savedStudent = studentRepository.save(student);

        return mapToResponse(savedStudent);
    }

    public LoginResponse login(LoginRequest request) {

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (BadCredentialsException e) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userDetails.getUser();

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        return new LoginResponse(token, "Login successful", user.getRole().name(), user.getEmail());
    }

    private StudentResponse mapToResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getUser().getEmail(),
                student.getFullName(),
                student.getPhone(),
                student.getCgpa(),
                student.getBranch(),
                student.getGraduationYear()
        );
    }
}