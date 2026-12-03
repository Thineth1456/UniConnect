package edu.uok.service;

import edu.uok.model.Vacancy;
import edu.uok.repository.VacancyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminVacancyServiceTest {

    private VacancyRepository vacancyRepository;
    private AdminVacancyService service;

    @BeforeEach
    void setUp() {
        vacancyRepository = mock(VacancyRepository.class);
        service = new AdminVacancyService(vacancyRepository);
    }

    private Vacancy vacancyWithStatus(String status) {
        Vacancy vacancy = new Vacancy();
        vacancy.setId("vacancy-1");
        vacancy.setStatus(status);

        when(vacancyRepository.findById("vacancy-1"))
                .thenReturn(Optional.of(vacancy));

        when(vacancyRepository.save(vacancy))
                .thenReturn(vacancy);

        return vacancy;
    }

    @Test
    void adminCanGetPendingVacancies() {
        Vacancy vacancy = new Vacancy();
        vacancy.setStatus("PENDING_APPROVAL");

        when(vacancyRepository.findByStatus("PENDING_APPROVAL"))
                .thenReturn(List.of(vacancy));

        List<Vacancy> result = service.getPendingVacancies();

        assertEquals(1, result.size());
        verify(vacancyRepository).findByStatus("PENDING_APPROVAL");
    }

    @Test
    void adminCanApprovePendingVacancy() {
        Vacancy vacancy = vacancyWithStatus("PENDING_APPROVAL");

        Vacancy result = service.approveVacancy("vacancy-1");

        assertEquals("APPROVED", result.getStatus());
        assertNotNull(result.getUpdatedAt());
        verify(vacancyRepository).save(vacancy);
    }

    @Test
    void adminCanRejectPendingVacancy() {
        Vacancy vacancy = vacancyWithStatus("PENDING_APPROVAL");

        Vacancy result = service.rejectVacancy("vacancy-1");

        assertEquals("REJECTED", result.getStatus());
        assertNotNull(result.getUpdatedAt());
        verify(vacancyRepository).save(vacancy);
    }

    @Test
    void approvedVacancyCannotBeApprovedAgain() {
        vacancyWithStatus("APPROVED");

        assertThrows(
                IllegalStateException.class,
                () -> service.approveVacancy("vacancy-1")
        );

        verify(vacancyRepository, never()).save(any(Vacancy.class));
    }

    @Test
    void rejectedVacancyCannotBeRejectedAgain() {
        vacancyWithStatus("REJECTED");

        assertThrows(
                IllegalStateException.class,
                () -> service.rejectVacancy("vacancy-1")
        );

        verify(vacancyRepository, never()).save(any(Vacancy.class));
    }

    @Test
    void draftVacancyCannotBeApproved() {
        vacancyWithStatus("DRAFT");

        assertThrows(
                IllegalStateException.class,
                () -> service.approveVacancy("vacancy-1")
        );

        verify(vacancyRepository, never()).save(any(Vacancy.class));
    }

    @Test
    void missingVacancyCannotBeApproved() {
        when(vacancyRepository.findById("missing"))
                .thenReturn(Optional.empty());

        assertThrows(
                NoSuchElementException.class,
                () -> service.approveVacancy("missing")
        );
    }

    @Test
    void blankVacancyIdIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.approveVacancy(" ")
        );

        verifyNoInteractions(vacancyRepository);
    }
}