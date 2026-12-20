package edu.uok.service;

import edu.uok.model.ApplicationStatus;
import edu.uok.model.JobApplication;
import edu.uok.model.JobGiver;
import edu.uok.model.Vacancy;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployerApplicationReviewService {

    private final EmployerVacancyService employerVacancyService;
    private final JobApplicationService applicationService;

    public List<JobApplication> getApplicationsForMyVacancy(
            String vacancyId,
            Authentication authentication
    ) {
        Vacancy vacancy = employerVacancyService.getMyVacancy(
                vacancyId, authentication
        );

        if (!"APPROVED".equals(vacancy.getStatus())
                && !"CLOSED".equals(vacancy.getStatus())) {
            throw new IllegalStateException(
                    "Vacancy is not available for application review"
            );
        }

        return applicationService.getApplicationsByVacancy(vacancyId);
    }

    public JobApplication reviewApplication(
            String applicationId,
            ApplicationStatus newStatus,
            Authentication authentication
    ) {
        JobGiver employer =
                employerVacancyService.requireActiveEmployer(authentication);

        if (applicationId == null || applicationId.isBlank()) {
            throw new IllegalArgumentException(
                    "Application ID is required"
            );
        }

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Application status is required"
            );
        }

        if (newStatus != ApplicationStatus.UNDER_REVIEW
                && newStatus != ApplicationStatus.SHORTLISTED
                && newStatus != ApplicationStatus.REJECTED
                && newStatus != ApplicationStatus.HIRED) {
            throw new IllegalArgumentException(
                    "Employer cannot set this application status"
            );
        }

        JobApplication application =
                applicationService.getApplicationById(applicationId);

        Vacancy vacancy = employerVacancyService.getMyVacancy(
                application.getVacancyId(), authentication
        );

        if (!employer.getId().equals(vacancy.getPostedByUserId())) {
            throw new AccessDeniedException(
                    "You cannot review another employer's application"
            );
        }

        if (!"APPROVED".equals(vacancy.getStatus())
                && !"CLOSED".equals(vacancy.getStatus())) {
            throw new IllegalStateException(
                    "Vacancy is not available for application review"
            );
        }

        return applicationService.updateApplicationStatus(
                applicationId, newStatus
        );
    }
}