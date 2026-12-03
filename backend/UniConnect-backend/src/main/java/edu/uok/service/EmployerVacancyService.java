package edu.uok.service;

import edu.uok.model.AccountStatus;
import edu.uok.model.JobGiver;
import edu.uok.model.Role;
import edu.uok.model.User;
import edu.uok.model.Vacancy;
import edu.uok.dto.EmployerVacancyRequest;
import edu.uok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployerVacancyService {

    private final UserRepository userRepository;
    private final VacancyService vacancyService;

    public JobGiver requireActiveEmployer(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new AccessDeniedException("Account not found"));

        if (user.getRole() != Role.EMPLOYER) {
            throw new AccessDeniedException("Employer role required");
        }

        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new AccessDeniedException("Employer account is not active");
        }

        if (!(user instanceof JobGiver employer)) {
            throw new AccessDeniedException("Invalid employer account");
        }

        return employer;
    }

    public Vacancy saveDraft(
            EmployerVacancyRequest request,
            Authentication authentication
    ) {
        JobGiver employer = requireActiveEmployer(authentication);

        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        Vacancy vacancy = new Vacancy();

        vacancy.setTitle(request.title());
        vacancy.setDescription(request.description());
        vacancy.setCompanyName(employer.getOrganization());
        vacancy.setEmploymentType(request.employmentType());
        vacancy.setWorkMode(request.workMode());
        vacancy.setLocation(request.location());
        vacancy.setSalary(request.salary());
        vacancy.setSalaryPeriod(request.salaryPeriod());
        vacancy.setHoursPerWeek(request.hoursPerWeek());
        vacancy.setRequiredSkills(request.requiredSkills() == null
                ? new java.util.ArrayList<>()
                : new java.util.ArrayList<>(request.requiredSkills()));
        vacancy.setTargetDepartment(request.targetDepartment());
        vacancy.setTargetDegree(request.targetDegree());
        vacancy.setTargetBatch(request.targetBatch());
        vacancy.setApplicationDeadline(request.applicationDeadline());

        vacancy.setPostedByUserId(employer.getId());

        return vacancyService.createVacancy(vacancy);
    }
}