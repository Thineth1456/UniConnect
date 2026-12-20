package edu.uok.service;

import edu.uok.model.Vacancy;
import org.springframework.stereotype.Component;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.time.Instant;
import java.util.Set;

@Component
public class EmployerVacancyValidator {

    private final Validator validator;

    public EmployerVacancyValidator(Validator validator) {
        this.validator = validator;
    }

    public void validateForPublishing(Vacancy vacancy) {
        if (vacancy == null) {
            throw new IllegalArgumentException("Vacancy is required");
        }

        Set<ConstraintViolation<Vacancy>> violations =
                validator.validate(vacancy);

        if (!violations.isEmpty()) {
            String message = violations.iterator().next().getMessage();
            throw new IllegalArgumentException(message);
        }

        if (vacancy.getApplicationDeadline() == null ||
                !vacancy.getApplicationDeadline().isAfter(Instant.now())) {
            throw new IllegalArgumentException(
                    "A future application deadline is required");
        }

        if (vacancy.getEmploymentType() == null ||
                !Set.of("PART_TIME", "INTERNSHIP")
                        .contains(vacancy.getEmploymentType())) {
            throw new IllegalArgumentException(
                    "Invalid employment type");
        }

        if (vacancy.getWorkMode() == null ||
                !Set.of("ONSITE", "REMOTE", "HYBRID")
                        .contains(vacancy.getWorkMode())) {
            throw new IllegalArgumentException(
                    "Invalid work mode");
        }

        if (vacancy.getPostedByUserId() == null ||
                vacancy.getPostedByUserId().isBlank()) {
            throw new IllegalArgumentException(
                    "Vacancy owner is required");
        }
    }
}