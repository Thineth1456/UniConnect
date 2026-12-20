package edu.uok.service;

import edu.uok.model.Vacancy;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmployerVacancyValidatorTest {

    @Test
    void vacancyWithoutTitleCannotBePublished() {
        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            Validator validator = factory.getValidator();

            EmployerVacancyValidator publishValidator =
                    new EmployerVacancyValidator(validator);

            Vacancy vacancy = new Vacancy();
            vacancy.setTitle("");
            vacancy.setDescription("Software Engineering Internship");
            vacancy.setCompanyName("Example Company");
            vacancy.setSalary(50000.0);
            vacancy.setHoursPerWeek(40);
            vacancy.setEmploymentType("INTERNSHIP");
            vacancy.setWorkMode("HYBRID");
            vacancy.setPostedByUserId("employer-1");
            vacancy.setApplicationDeadline(
                    java.time.Instant.now().plusSeconds(86400)
            );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> publishValidator.validateForPublishing(vacancy)
            );
        }
    }

    private Vacancy validVacancy() {
        Vacancy vacancy = new Vacancy();
        vacancy.setTitle("Software Engineering Intern");
        vacancy.setDescription("Backend development internship");
        vacancy.setCompanyName("Example Company");
        vacancy.setSalary(50000.0);
        vacancy.setHoursPerWeek(40);
        vacancy.setEmploymentType("INTERNSHIP");
        vacancy.setWorkMode("HYBRID");
        vacancy.setPostedByUserId("employer-1");
        vacancy.setApplicationDeadline(
                java.time.Instant.now().plusSeconds(86400)
        );
        return vacancy;
    }

    @Test
    void vacancyWithoutDeadlineCannotBePublished() {
        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            EmployerVacancyValidator publishValidator =
                    new EmployerVacancyValidator(factory.getValidator());

            Vacancy vacancy = validVacancy();
            vacancy.setApplicationDeadline(null);

            assertThrows(
                    IllegalArgumentException.class,
                    () -> publishValidator.validateForPublishing(vacancy)
            );
        }
    }

    @Test
    void invalidEmploymentTypeCannotBePublished() {
        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            EmployerVacancyValidator publishValidator =
                    new EmployerVacancyValidator(factory.getValidator());

            Vacancy vacancy = validVacancy();
            vacancy.setEmploymentType("UNKNOWN");

            assertThrows(
                    IllegalArgumentException.class,
                    () -> publishValidator.validateForPublishing(vacancy)
            );
        }
    }

    @Test
    void invalidWorkModeCannotBePublished() {
        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            EmployerVacancyValidator publishValidator =
                    new EmployerVacancyValidator(factory.getValidator());

            Vacancy vacancy = validVacancy();
            vacancy.setWorkMode("UNKNOWN");

            assertThrows(
                    IllegalArgumentException.class,
                    () -> publishValidator.validateForPublishing(vacancy)
            );
        }
    }
}