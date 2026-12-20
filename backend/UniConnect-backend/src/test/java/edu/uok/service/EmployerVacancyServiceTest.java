package edu.uok.service;

import edu.uok.model.Role;
import edu.uok.model.JobGiver;
import edu.uok.model.Vacancy;
import edu.uok.model.AccountStatus;
import edu.uok.model.Student;
import edu.uok.repository.UserRepository;
import edu.uok.repository.VacancyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class EmployerVacancyServiceTest {

    private UserRepository userRepository;
    private EmployerVacancyService service;
    private VacancyService vacancyService;
    private VacancyRepository vacancyRepository;
    private EmployerVacancyValidator vacancyValidator;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);

        vacancyService = mock(VacancyService.class);
        vacancyRepository = mock(VacancyRepository.class);
        vacancyValidator = mock(EmployerVacancyValidator.class);
        service = new EmployerVacancyService(
                userRepository,
                vacancyService,
                vacancyRepository,
                vacancyValidator
        );
    }

    @Test
    void studentCannotUseEmployerVacancyService() {
        Student student = new Student();
        student.setId("student-1");
        student.setEmail("student@example.com");
        student.setRole(Role.STUDENT);

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(student));

        var authentication =
                new UsernamePasswordAuthenticationToken(
                        "student@example.com",
                        null,
                        java.util.List.of()
                );

        assertThrows(
                AccessDeniedException.class,
                () -> service.requireActiveEmployer(authentication)
        );
    }

    @Test
    void activeEmployerCanAccessService() {
        JobGiver employer = new JobGiver();
        employer.setId("employer-1");
        employer.setEmail("employer@example.com");
        employer.setRole(Role.EMPLOYER);
        employer.setStatus(AccountStatus.ACTIVE);

        when(userRepository.findByEmail("employer@example.com"))
                .thenReturn(Optional.of(employer));

        var authentication = new UsernamePasswordAuthenticationToken(
                "employer@example.com", null, java.util.List.of()
        );

        org.junit.jupiter.api.Assertions.assertSame(
                employer,
                service.requireActiveEmployer(authentication)
        );
    }

    @Test
    void suspendedEmployerCannotAccessService() {
        JobGiver employer = new JobGiver();
        employer.setId("employer-2");
        employer.setEmail("suspended@example.com");
        employer.setRole(Role.EMPLOYER);
        employer.setStatus(AccountStatus.SUSPENDED);

        when(userRepository.findByEmail("suspended@example.com"))
                .thenReturn(Optional.of(employer));

        var authentication = new UsernamePasswordAuthenticationToken(
                "suspended@example.com", null, java.util.List.of()
        );

        assertThrows(
                AccessDeniedException.class,
                () -> service.requireActiveEmployer(authentication)
        );
    }

    @Test
    void employerCannotPublishAnotherEmployersVacancy() {
        JobGiver employer = new JobGiver();
        employer.setId("employer-1");
        employer.setEmail("owner@example.com");
        employer.setRole(Role.EMPLOYER);
        employer.setStatus(AccountStatus.ACTIVE);

        when(userRepository.findByEmail("owner@example.com"))
                .thenReturn(Optional.of(employer));

        Vacancy vacancy = new Vacancy();
        vacancy.setId("vacancy-1");
        vacancy.setPostedByUserId("employer-2");
        vacancy.setStatus("DRAFT");

        when(vacancyService.getVacancyById("vacancy-1"))
                .thenReturn(vacancy);

        var authentication = new UsernamePasswordAuthenticationToken(
                "owner@example.com",
                null,
                java.util.List.of()
        );

        assertThrows(
                AccessDeniedException.class,
                () -> service.publishDraft("vacancy-1", authentication)
        );

        verify(vacancyService).getVacancyById("vacancy-1");
    }

    @Test
    void employerCanPublishOwnValidDraft() {
        JobGiver employer = new JobGiver();
        employer.setId("employer-1");
        employer.setEmail("employer@example.com");
        employer.setRole(Role.EMPLOYER);
        employer.setStatus(AccountStatus.ACTIVE);

        when(userRepository.findByEmail("employer@example.com"))
                .thenReturn(Optional.of(employer));

        Vacancy vacancy = new Vacancy();
        vacancy.setId("vacancy-1");
        vacancy.setPostedByUserId("employer-1");
        vacancy.setStatus("DRAFT");

        when(vacancyService.getVacancyById("vacancy-1"))
                .thenReturn(vacancy);
        when(vacancyRepository.save(vacancy))
                .thenReturn(vacancy);

        var authentication = new UsernamePasswordAuthenticationToken(
                "employer@example.com",
                null,
                java.util.List.of()
        );

        Vacancy result = service.publishDraft(
                "vacancy-1", authentication
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                "PENDING_APPROVAL", result.getStatus()
        );

        verify(vacancyValidator).validateForPublishing(vacancy);
        verify(vacancyRepository).save(vacancy);
    }

    @Test
    void employerCannotPublishAlreadySubmittedVacancy() {
        JobGiver employer = new JobGiver();
        employer.setId("employer-1");
        employer.setEmail("employer@example.com");
        employer.setRole(Role.EMPLOYER);
        employer.setStatus(AccountStatus.ACTIVE);

        when(userRepository.findByEmail("employer@example.com"))
                .thenReturn(Optional.of(employer));

        Vacancy vacancy = new Vacancy();
        vacancy.setId("vacancy-1");
        vacancy.setPostedByUserId("employer-1");
        vacancy.setStatus("PENDING_APPROVAL");

        when(vacancyService.getVacancyById("vacancy-1"))
                .thenReturn(vacancy);

        var authentication = new UsernamePasswordAuthenticationToken(
                "employer@example.com",
                null,
                java.util.List.of()
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.publishDraft("vacancy-1", authentication)
        );

        verify(vacancyRepository, never()).save(any(Vacancy.class));
        verifyNoInteractions(vacancyValidator);
    }

    private org.springframework.security.core.Authentication employerAuth() {
        JobGiver employer = new JobGiver();
        employer.setId("employer-1");
        employer.setEmail("employer@example.com");
        employer.setRole(Role.EMPLOYER);
        employer.setStatus(AccountStatus.ACTIVE);

        when(userRepository.findByEmail("employer@example.com"))
                .thenReturn(Optional.of(employer));

        return new UsernamePasswordAuthenticationToken(
                "employer@example.com", null, java.util.List.of()
        );
    }

    private Vacancy ownedVacancy(String status) {
        Vacancy vacancy = new Vacancy();
        vacancy.setId("vacancy-1");
        vacancy.setPostedByUserId("employer-1");
        vacancy.setStatus(status);

        when(vacancyService.getVacancyById("vacancy-1"))
                .thenReturn(vacancy);

        return vacancy;
    }

    @Test
    void employerCanGetOwnVacancies() {
        var authentication = employerAuth();
        Vacancy vacancy = new Vacancy();

        when(vacancyService.getVacanciesByUser("employer-1"))
                .thenReturn(java.util.List.of(vacancy));

        var result = service.getMyVacancies(authentication);

        org.junit.jupiter.api.Assertions.assertEquals(1, result.size());
        verify(vacancyService).getVacanciesByUser("employer-1");
    }

    @Test
    void employerCanGetOwnVacancy() {
        var authentication = employerAuth();
        Vacancy vacancy = ownedVacancy("DRAFT");

        org.junit.jupiter.api.Assertions.assertSame(
                vacancy,
                service.getMyVacancy("vacancy-1", authentication)
        );
    }

    @Test
    void employerCannotGetAnotherEmployersVacancy() {
        var authentication = employerAuth();

        Vacancy vacancy = ownedVacancy("DRAFT");
        vacancy.setPostedByUserId("employer-2");

        assertThrows(
                AccessDeniedException.class,
                () -> service.getMyVacancy("vacancy-1", authentication)
        );
    }

    @Test
    void employerCanDeleteOwnDraft() {
        var authentication = employerAuth();
        Vacancy vacancy = ownedVacancy("DRAFT");

        service.deleteMyDraft("vacancy-1", authentication);

        verify(vacancyRepository).delete(vacancy);
    }

    @Test
    void employerCannotDeletePublishedVacancy() {
        var authentication = employerAuth();
        ownedVacancy("APPROVED");

        assertThrows(
                IllegalStateException.class,
                () -> service.deleteMyDraft("vacancy-1", authentication)
        );

        verify(vacancyRepository, never()).delete(any(Vacancy.class));
    }

    @Test
    void employerCannotDeleteAnotherEmployersDraft() {
        var authentication = employerAuth();

        Vacancy vacancy = ownedVacancy("DRAFT");
        vacancy.setPostedByUserId("employer-2");

        assertThrows(
                AccessDeniedException.class,
                () -> service.deleteMyDraft("vacancy-1", authentication)
        );

        verify(vacancyRepository, never()).delete(any(Vacancy.class));
    }

    @Test
    void employerCannotUpdatePublishedVacancy() {
        var authentication = employerAuth();
        ownedVacancy("PENDING_APPROVAL");

        assertThrows(
                IllegalStateException.class,
                () -> service.updateMyDraft(
                        "vacancy-1", null, authentication
                )
        );

        verify(vacancyRepository, never()).save(any(Vacancy.class));
    }

    @Test
    void employerCanUpdateOwnDraft() {
        var authentication = employerAuth();
        Vacancy vacancy = ownedVacancy("DRAFT");
        vacancy.setCompanyName("Original Company");

        var request = new edu.uok.dto.EmployerVacancyRequest(
                "Updated Internship",
                "Updated description",
                "INTERNSHIP",
                "HYBRID",
                "Colombo",
                50000.0,
                "MONTHLY",
                40,
                java.util.List.of("Java", "Spring Boot"),
                "Computing",
                "Software Engineering",
                "2027",
                java.time.Instant.now().plusSeconds(86400)
        );

        when(vacancyRepository.save(vacancy)).thenReturn(vacancy);

        Vacancy result = service.updateMyDraft(
                "vacancy-1", request, authentication
        );

        org.junit.jupiter.api.Assertions.assertEquals(
                "Updated Internship", result.getTitle()
        );
        org.junit.jupiter.api.Assertions.assertEquals(
                "Original Company", result.getCompanyName()
        );
        org.junit.jupiter.api.Assertions.assertEquals(
                "employer-1", result.getPostedByUserId()
        );
        org.junit.jupiter.api.Assertions.assertEquals(
                "DRAFT", result.getStatus()
        );

        verify(vacancyRepository).save(vacancy);
    }

    @Test
    void employerCannotUpdateAnotherEmployersDraft() {
        var authentication = employerAuth();

        Vacancy vacancy = ownedVacancy("DRAFT");
        vacancy.setPostedByUserId("employer-2");

        assertThrows(
                AccessDeniedException.class,
                () -> service.updateMyDraft(
                        "vacancy-1", null, authentication
                )
        );

        verify(vacancyRepository, never()).save(any(Vacancy.class));
    }

    @Test
    void draftUsesAuthenticatedEmployerIdentity() {
        var authentication = employerAuth();

        JobGiver employer = new JobGiver();
        employer.setId("employer-1");
        employer.setEmail("employer@example.com");
        employer.setRole(Role.EMPLOYER);
        employer.setStatus(AccountStatus.ACTIVE);
        employer.setOrganization("Verified Company");

        when(userRepository.findByEmail("employer@example.com"))
                .thenReturn(Optional.of(employer));

        var request = new edu.uok.dto.EmployerVacancyRequest(
                "Backend Internship",
                "Java development",
                "INTERNSHIP",
                "HYBRID",
                "Colombo",
                50000.0,
                "MONTHLY",
                40,
                java.util.List.of("Java"),
                null,
                null,
                null,
                java.time.Instant.now().plusSeconds(86400)
        );

        when(vacancyService.createVacancy(any(Vacancy.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Vacancy result = service.saveDraft(request, authentication);

        org.junit.jupiter.api.Assertions.assertEquals(
                "employer-1", result.getPostedByUserId()
        );
        org.junit.jupiter.api.Assertions.assertEquals(
                "Verified Company", result.getCompanyName()
        );

        verify(vacancyService).createVacancy(any(Vacancy.class));
    }

    @Test
    void employerCanSaveIncompleteDraft() {
        var authentication = employerAuth();

        var request = new edu.uok.dto.EmployerVacancyRequest(
                "My Draft",
                null, null, null, null,
                null, null, null, null,
                null, null, null, null
        );

        when(vacancyService.createVacancy(any(Vacancy.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Vacancy result = service.saveDraft(request, authentication);

        org.junit.jupiter.api.Assertions.assertEquals(
                "My Draft", result.getTitle()
        );
        org.junit.jupiter.api.Assertions.assertNull(
                result.getDescription()
        );
        org.junit.jupiter.api.Assertions.assertEquals(
                "employer-1", result.getPostedByUserId()
        );
    }

    @Test
    void nullDraftRequestIsRejected() {
        var authentication = employerAuth();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.saveDraft(null, authentication)
        );

        verify(vacancyService, never()).createVacancy(any(Vacancy.class));
    }
}