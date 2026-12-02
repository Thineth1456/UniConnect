package edu.uok.controller;

import edu.uok.model.JobApplication;
import edu.uok.model.Role;
import edu.uok.model.User;
import edu.uok.repository.UserRepository;
import edu.uok.service.JobApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class JobApplicationController {

    private final JobApplicationService applicationService;
    private final UserRepository userRepository;

    public record SubmitApplicationRequest(
            String vacancyId,
            String cvUrl,
            String coverLetter
    ) {}

    private User currentStudent(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Authentication required"
            );
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new NoSuchElementException(
                        "Authenticated user not found"
                ));

        if (user.getRole() != Role.STUDENT) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Only students can access this endpoint"
            );
        }

        return user;
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<JobApplication> submit(
            @RequestBody SubmitApplicationRequest request,
            Authentication authentication
    ) {
        User student = currentStudent(authentication);

        JobApplication application = applicationService.submitApplication(
                request.vacancyId(),
                student.getId(),
                request.cvUrl(),
                request.coverLetter()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(application);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public List<JobApplication> myApplications(
            Authentication authentication
    ) {
        User student = currentStudent(authentication);

        return applicationService.getApplicationsByStudent(student.getId());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('STUDENT')")
    public JobApplication getMyApplication(
            @PathVariable String id,
            Authentication authentication
    ) {
        User student = currentStudent(authentication);
        JobApplication application = applicationService.getApplicationById(id);

        if (!student.getId().equals(application.getStudentId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You cannot access another student's application"
            );
        }

        return application;
    }
}
