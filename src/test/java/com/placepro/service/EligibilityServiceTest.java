package com.placepro.service;

import com.placepro.dto.EligibilityResponse;
import com.placepro.entity.Company;
import com.placepro.entity.Job;
import com.placepro.entity.Skill;
import com.placepro.entity.Student;
import com.placepro.entity.User;
import com.placepro.repository.JobRepository;
import com.placepro.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EligibilityServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private JobRepository jobRepository;

    @InjectMocks
    private EligibilityService eligibilityService;

    private Student student;
    private Job job;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        student = new Student();
        student.setId(1L);
        student.setUser(user);
        student.setCgpa(new BigDecimal("8.5"));
        student.setBranch("CSE");
        student.setGraduationYear(2027);
        student.setSkills(new HashSet<>());

        Company company = new Company();
        company.setId(1L);

        job = new Job();
        job.setId(1L);
        job.setCompany(company);
        job.setMinimumCgpa(new BigDecimal("7.0"));
        job.setBranch("CSE");
        job.setGraduationYear(2027);
        job.setRequiredSkills(new HashSet<>());
        job.setDeadline(LocalDate.now().plusDays(10));
    }

    @Test
    void shouldBeEligible_whenAllCriteriaMatch() {
        when(studentRepository.findByUserId(1L)).thenReturn(Optional.of(student));
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));

        EligibilityResponse response = eligibilityService.checkEligibility(1L, 1L);

        assertTrue(response.isEligible());
        assertTrue(response.getReasons().isEmpty());
    }

    @Test
    void shouldNotBeEligible_whenCgpaIsBelowMinimum() {
        student.setCgpa(new BigDecimal("6.0"));

        when(studentRepository.findByUserId(1L)).thenReturn(Optional.of(student));
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));

        EligibilityResponse response = eligibilityService.checkEligibility(1L, 1L);

        assertFalse(response.isEligible());
        assertEquals(1, response.getReasons().size());
        assertTrue(response.getReasons().get(0).contains("CGPA"));
    }

    @Test
    void shouldNotBeEligible_whenBranchDoesNotMatch() {
        student.setBranch("ECE");

        when(studentRepository.findByUserId(1L)).thenReturn(Optional.of(student));
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));

        EligibilityResponse response = eligibilityService.checkEligibility(1L, 1L);

        assertFalse(response.isEligible());
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("Branch")));
    }

    @Test
    void shouldNotBeEligible_whenRequiredSkillIsMissing() {
        Skill javaSkill = new Skill();
        javaSkill.setId(1L);
        javaSkill.setName("Java");

        Set<Skill> requiredSkills = new HashSet<>();
        requiredSkills.add(javaSkill);
        job.setRequiredSkills(requiredSkills);

        when(studentRepository.findByUserId(1L)).thenReturn(Optional.of(student));
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));

        EligibilityResponse response = eligibilityService.checkEligibility(1L, 1L);

        assertFalse(response.isEligible());
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("Java")));
    }

    @Test
    void shouldNotBeEligible_whenDeadlineHasPassed() {
        job.setDeadline(LocalDate.now().minusDays(1));

        when(studentRepository.findByUserId(1L)).thenReturn(Optional.of(student));
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));

        EligibilityResponse response = eligibilityService.checkEligibility(1L, 1L);

        assertFalse(response.isEligible());
        assertTrue(response.getReasons().stream().anyMatch(r -> r.contains("deadline")));
    }
}l