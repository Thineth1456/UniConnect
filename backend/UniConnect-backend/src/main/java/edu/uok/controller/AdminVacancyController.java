package edu.uok.controller;

import edu.uok.model.Vacancy;
import edu.uok.service.AdminVacancyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/vacancies")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminVacancyController {

    private final AdminVacancyService adminVacancyService;

    @GetMapping("/pending")
    public ResponseEntity<List<Vacancy>> getPendingVacancies() {
        return ResponseEntity.ok(
                adminVacancyService.getPendingVacancies()
        );
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Vacancy> approveVacancy(
            @PathVariable String id
    ) {
        return ResponseEntity.ok(
                adminVacancyService.approveVacancy(id)
        );
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<Vacancy> rejectVacancy(
            @PathVariable String id
    ) {
        return ResponseEntity.ok(
                adminVacancyService.rejectVacancy(id)
        );
    }
}