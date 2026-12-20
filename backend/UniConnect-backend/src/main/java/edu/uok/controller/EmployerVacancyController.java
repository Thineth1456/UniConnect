package edu.uok.controller;

import edu.uok.dto.EmployerVacancyRequest;
import edu.uok.model.Vacancy;
import edu.uok.service.EmployerVacancyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employer/vacancies")
@RequiredArgsConstructor
@PreAuthorize("hasRole('EMPLOYER')")
public class EmployerVacancyController {

    private final EmployerVacancyService employerVacancyService;

    @PostMapping("/drafts")
    public ResponseEntity<Vacancy> saveDraft(
            @RequestBody EmployerVacancyRequest request,
            Authentication authentication
    ) {
        Vacancy draft = employerVacancyService.saveDraft(
                request, authentication
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(draft);
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<Vacancy> publishDraft(
            @PathVariable String id,
            Authentication authentication
    ) {
        Vacancy published = employerVacancyService.publishDraft(
                id, authentication
        );

        return ResponseEntity.ok(published);
    }

    @org.springframework.web.bind.annotation.GetMapping
    public java.util.List<edu.uok.model.Vacancy> getMyVacancies(
            org.springframework.security.core.Authentication authentication
    ) {
        return employerVacancyService.getMyVacancies(authentication);
    }

    @org.springframework.web.bind.annotation.GetMapping("/{id}")
    public edu.uok.model.Vacancy getMyVacancy(
            @org.springframework.web.bind.annotation.PathVariable String id,
            org.springframework.security.core.Authentication authentication
    ) {
        return employerVacancyService.getMyVacancy(id, authentication);
    }

    @org.springframework.web.bind.annotation.PutMapping("/{id}/draft")
    public edu.uok.model.Vacancy updateMyDraft(
            @org.springframework.web.bind.annotation.PathVariable String id,
            @org.springframework.web.bind.annotation.RequestBody
                    edu.uok.dto.EmployerVacancyRequest request,
            org.springframework.security.core.Authentication authentication
    ) {
        return employerVacancyService.updateMyDraft(
                id, request, authentication
        );
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/{id}/draft")
    public org.springframework.http.ResponseEntity<Void> deleteMyDraft(
            @org.springframework.web.bind.annotation.PathVariable String id,
            org.springframework.security.core.Authentication authentication
    ) {
        employerVacancyService.deleteMyDraft(id, authentication);

        return org.springframework.http.ResponseEntity.noContent().build();
    }
}