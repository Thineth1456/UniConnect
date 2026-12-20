package edu.uok.controller;

import edu.uok.model.ApplicationStatus;
import edu.uok.model.JobApplication;
import edu.uok.service.EmployerApplicationReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employer/applications")
@RequiredArgsConstructor
@PreAuthorize("hasRole('EMPLOYER')")
public class EmployerApplicationReviewController {

    private final EmployerApplicationReviewService reviewService;

    public record UpdateStatusRequest(
            ApplicationStatus status
    ) {}

    @GetMapping("/vacancy/{vacancyId}")
    public ResponseEntity<List<JobApplication>> getApplications(
            @PathVariable String vacancyId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                reviewService.getApplicationsForMyVacancy(
                        vacancyId, authentication
                )
        );
    }

    @PatchMapping("/{applicationId}/status")
    public ResponseEntity<JobApplication> updateStatus(
            @PathVariable String applicationId,
            @RequestBody UpdateStatusRequest request,
            Authentication authentication
    ) {
        if (request == null || request.status() == null) {
            throw new IllegalArgumentException(
                    "Application status is required"
            );
        }

        return ResponseEntity.ok(
                reviewService.reviewApplication(
                        applicationId,
                        request.status(),
                        authentication
                )
        );
    }
}