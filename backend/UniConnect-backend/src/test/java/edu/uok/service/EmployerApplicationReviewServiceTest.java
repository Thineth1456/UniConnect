package edu.uok.service;

import edu.uok.model.ApplicationStatus;
import edu.uok.model.JobApplication;
import edu.uok.model.JobGiver;
import edu.uok.model.Vacancy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmployerApplicationReviewServiceTest {

    private EmployerVacancyService employerVacancyService;
    private JobApplicationService applicationService;
    private EmployerApplicationReviewService reviewService;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        employerVacancyService = mock(EmployerVacancyService.class);
        applicationService = mock(JobApplicationService.class);

        reviewService = new EmployerApplicationReviewService(
                employerVacancyService, applicationService
        );

        authentication = new UsernamePasswordAuthenticationToken(
                "employer@example.com", null, List.of()
        );
    }

    private Vacancy ownedVacancy(String status) {
        Vacancy vacancy = new Vacancy();
        vacancy.setId("vacancy-1");
        vacancy.setPostedByUserId("employer-1");
        vacancy.setStatus(status);

        when(employerVacancyService.getMyVacancy(
                "vacancy-1", authentication
        )).thenReturn(vacancy);

        return vacancy;
    }

    private void activeEmployer() {
        JobGiver employer = new JobGiver();
        employer.setId("employer-1");

        when(employerVacancyService.requireActiveEmployer(authentication))
                .thenReturn(employer);
    }

    @Test
    void employerCanViewApplicationsForOwnApprovedVacancy() {
        ownedVacancy("APPROVED");

        when(applicationService.getApplicationsByVacancy("vacancy-1"))
                .thenReturn(List.of(new JobApplication()));

        var result = reviewService.getApplicationsForMyVacancy(
                "vacancy-1", authentication
        );

        assertEquals(1, result.size());
        verify(applicationService).getApplicationsByVacancy("vacancy-1");
    }

    @Test
    void employerCannotViewAnotherEmployersApplications() {
        when(employerVacancyService.getMyVacancy(
                "vacancy-1", authentication
        )).thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> reviewService.getApplicationsForMyVacancy(
                        "vacancy-1", authentication
                )
        );

        verifyNoInteractions(applicationService);
    }

    @Test
    void employerCannotViewDraftVacancyApplications() {
        ownedVacancy("DRAFT");

        assertThrows(
                IllegalStateException.class,
                () -> reviewService.getApplicationsForMyVacancy(
                        "vacancy-1", authentication
                )
        );

        verifyNoInteractions(applicationService);
    }

    @Test
    void employerCanMarkApplicationUnderReview() {
        activeEmployer();
        ownedVacancy("APPROVED");

        JobApplication application = new JobApplication();
        application.setId("app-1");
        application.setVacancyId("vacancy-1");
        application.setStatus("SUBMITTED");

        when(applicationService.getApplicationById("app-1"))
                .thenReturn(application);

        application.setStatus("UNDER_REVIEW");

        when(applicationService.updateApplicationStatus(
                "app-1", ApplicationStatus.UNDER_REVIEW
        )).thenReturn(application);

        JobApplication result = reviewService.reviewApplication(
                "app-1", ApplicationStatus.UNDER_REVIEW, authentication
        );

        assertEquals("UNDER_REVIEW", result.getStatus());
        verify(applicationService).updateApplicationStatus(
                "app-1", ApplicationStatus.UNDER_REVIEW
        );
    }

    @Test
    void employerCanShortlistApplication() {
        activeEmployer();
        ownedVacancy("APPROVED");

        JobApplication application = new JobApplication();
        application.setId("app-1");
        application.setVacancyId("vacancy-1");
        application.setStatus("UNDER_REVIEW");

        when(applicationService.getApplicationById("app-1"))
                .thenReturn(application);

        JobApplication updated = new JobApplication();
        updated.setStatus("SHORTLISTED");

        when(applicationService.updateApplicationStatus(
                "app-1", ApplicationStatus.SHORTLISTED
        )).thenReturn(updated);

        JobApplication result = reviewService.reviewApplication(
                "app-1", ApplicationStatus.SHORTLISTED, authentication
        );

        assertEquals("SHORTLISTED", result.getStatus());
    }

    @Test
    void employerCannotWithdrawStudentApplication() {
        activeEmployer();

        assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.reviewApplication(
                        "app-1", ApplicationStatus.WITHDRAWN, authentication
                )
        );

        verify(applicationService, never()).updateApplicationStatus(
                anyString(), any(ApplicationStatus.class)
        );
    }

    @Test
    void employerCannotReviewAnotherEmployersApplication() {
        activeEmployer();

        JobApplication application = new JobApplication();
        application.setVacancyId("vacancy-1");

        when(applicationService.getApplicationById("app-1"))
                .thenReturn(application);

        when(employerVacancyService.getMyVacancy(
                "vacancy-1", authentication
        )).thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> reviewService.reviewApplication(
                        "app-1", ApplicationStatus.UNDER_REVIEW, authentication
                )
        );

        verify(applicationService, never()).updateApplicationStatus(
                anyString(), any(ApplicationStatus.class)
        );
    }

    @Test
    void blankApplicationIdIsRejected() {
        activeEmployer();

        assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.reviewApplication(
                        " ", ApplicationStatus.UNDER_REVIEW, authentication
                )
        );

        verifyNoInteractions(applicationService);
    }

    @Test
    void employerCannotReviewApplicationForDraftVacancy() {
        activeEmployer();
        ownedVacancy("DRAFT");

        JobApplication application = new JobApplication();
        application.setId("app-1");
        application.setVacancyId("vacancy-1");
        application.setStatus("SUBMITTED");

        when(applicationService.getApplicationById("app-1"))
                .thenReturn(application);

        assertThrows(
                IllegalStateException.class,
                () -> reviewService.reviewApplication(
                        "app-1",
                        ApplicationStatus.UNDER_REVIEW,
                        authentication
                )
        );

        verify(applicationService, never()).updateApplicationStatus(
                anyString(), any(ApplicationStatus.class)
        );
    }

    @Test
    void employerCannotSetSubmittedStatus() {
        activeEmployer();

        assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.reviewApplication(
                        "app-1",
                        ApplicationStatus.SUBMITTED,
                        authentication
                )
        );

        verify(applicationService, never()).updateApplicationStatus(
                anyString(), any(ApplicationStatus.class)
        );
    }

    @Test
    void missingApplicationCannotBeReviewed() {
        activeEmployer();

        when(applicationService.getApplicationById("missing"))
                .thenThrow(new java.util.NoSuchElementException(
                        "Application not found"
                ));

        assertThrows(
                java.util.NoSuchElementException.class,
                () -> reviewService.reviewApplication(
                        "missing",
                        ApplicationStatus.UNDER_REVIEW,
                        authentication
                )
        );

        verify(applicationService, never()).updateApplicationStatus(
                anyString(), any(ApplicationStatus.class)
        );
    }
}