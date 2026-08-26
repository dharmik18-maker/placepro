package com.placepro.service;

import com.placepro.dto.ApplicationResponse;
import com.placepro.dto.EligibilityResponse;
import com.placepro.entity.Application;
import com.placepro.entity.Company;
import com.placepro.entity.Job;
import com.placepro.entity.Student;
import com.placepro.entity.User;
import com.placepro.enums.ApplicationStatus;
import com.placepro.exception.DuplicateResourceException;
import com.placepro.exception.UnauthorizedException;
import com.placepro.repository.ApplicationRepository;
import com.placepro.repository.JobRepository;
import com.placepro.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private EligibilityService eligibilityService;

    @InjectMocks
    private ApplicationService applicationService;

    private Student student;
    private Job job;
    private User companyUser;
    private Company company;

    @BeforeEach
    void setUp() {
        User studentUser = new User();
        studentUser.setId(1L);

        student = new Student();
        student.setId(1L);
        student.setUser(studentUser);

        companyUser = new User();
        companyUser.setId(2L);

        company = new Company();
        company.setId(1L);
        company.setUser(companyUser);

        job = new Job();
        job.setId(1L);
        job.setTitle("Software Engineer");
        job.setCompany(company);
        job.setDeadline(LocalDate.now().plusDays(10));
    }

    @Test
    void shouldApplySuccessfully_whenStudentIsEligibleAndHasNotAppliedBefore() {
        when(studentRepository.findByUserId(1L)).thenReturn(Optional.of(student));
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));
        when(applicationRepository.existsByStudentIdAndJobId(1L, 1L)).thenReturn(false);
        when(eligibilityService.checkEligibility(1L, 1L))
                .thenReturn(new EligibilityResponse(true, Collections.emptyList()));

        Application savedApplication = new Application();
        savedApplication.setId(1L);
        savedApplication.setStudent(student);
        savedApplication.setJob(job);
        savedApplication.setStatus(ApplicationStatus.APPLIED);

        when(applicationRepository.save(any(Application.class))).thenReturn(savedApplication);

        ApplicationResponse response = applicationService.applyForJob(1L, 1L);

        assertEquals("APPLIED", response.getStatus());
        assertEquals("Software Engineer", response.getJobTitle());
    }

    @Test
    void shouldThrowException_whenStudentAlreadyApplied() {
        when(studentRepository.findByUserId(1L)).thenReturn(Optional.of(student));
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));
        when(applicationRepository.existsByStudentIdAndJobId(1L, 1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> applicationService.applyForJob(1L, 1L));
    }

    @Test
    void shouldThrowException_whenDeadlineHasPassed() {
        job.setDeadline(LocalDate.now().minusDays(1));

        when(studentRepository.findByUserId(1L)).thenReturn(Optional.of(student));
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));
        when(applicationRepository.existsByStudentIdAndJobId(1L, 1L)).thenReturn(false);

        assertThrows(IllegalStateException.class,
                () -> applicationService.applyForJob(1L, 1L));
    }

    @Test
    void shouldThrowException_whenStudentIsNotEligible() {
        when(studentRepository.findByUserId(1L)).thenReturn(Optional.of(student));
        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));
        when(applicationRepository.existsByStudentIdAndJobId(1L, 1L)).thenReturn(false);
        when(eligibilityService.checkEligibility(1L, 1L))
                .thenReturn(new EligibilityResponse(false, List.of("CGPA too low")));

        assertThrows(IllegalStateException.class,
                () -> applicationService.applyForJob(1L, 1L));
    }

    @Test
    void shouldAllowStatusTransition_fromAppliedToShortlisted() {
        Application application = new Application();
        application.setId(1L);
        application.setStudent(student);
        application.setJob(job);
        application.setStatus(ApplicationStatus.APPLIED);

        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(any(Application.class))).thenReturn(application);

        ApplicationResponse response = applicationService.updateStatus(2L, 1L, ApplicationStatus.SHORTLISTED);

        assertEquals("SHORTLISTED", response.getStatus());
    }

    @Test
    void shouldRejectStatusTransition_fromShortlistedBackToApplied() {
        Application application = new Application();
        application.setId(1L);
        application.setStudent(student);
        application.setJob(job);
        application.setStatus(ApplicationStatus.SHORTLISTED);

        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        assertThrows(IllegalStateException.class,
                () -> applicationService.updateStatus(2L, 1L, ApplicationStatus.APPLIED));
    }

    @Test
    void shouldRejectStatusTransition_fromSelectedToAnything() {
        Application application = new Application();
        application.setId(1L);
        application.setStudent(student);
        application.setJob(job);
        application.setStatus(ApplicationStatus.SELECTED);

        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        assertThrows(IllegalStateException.class,
                () -> applicationService.updateStatus(2L, 1L, ApplicationStatus.REJECTED));
    }

    @Test
    void shouldThrowUnauthorized_whenNonOwnerTriesToUpdateStatus() {
        Application application = new Application();
        application.setId(1L);
        application.setStudent(student);
        application.setJob(job);
        application.setStatus(ApplicationStatus.APPLIED);

        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        Long wrongCompanyUserId = 999L;

        assertThrows(UnauthorizedException.class,
                () -> applicationService.updateStatus(wrongCompanyUserId, 1L, ApplicationStatus.SHORTLISTED));
    }
}