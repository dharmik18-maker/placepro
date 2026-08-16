package com.placepro.service;

import com.placepro.dto.LoginRequest;
import com.placepro.dto.StudentRegisterRequest;
import com.placepro.dto.StudentResponse;
import com.placepro.entity.Student;
import com.placepro.entity.User;
import com.placepro.enums.Role;
import com.placepro.exception.DuplicateResourceException;
import com.placepro.exception.InvalidCredentialsException;
import com.placepro.repository.StudentRepository;
import com.placepro.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, StudentRepository studentRepository,
                        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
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

    public StudentResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        Student student = studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new InvalidCredentialsException("Student profile not found"));

        return mapToResponse(student);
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