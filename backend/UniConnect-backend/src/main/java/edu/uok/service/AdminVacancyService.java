package edu.uok.service;

import edu.uok.model.Vacancy;
import edu.uok.repository.VacancyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class AdminVacancyService {

    private final VacancyRepository vacancyRepository;

    public List<Vacancy> getPendingVacancies() {
        return vacancyRepository.findByStatus("PENDING_APPROVAL");
    }

    public Vacancy approveVacancy(String vacancyId) {
        return reviewVacancy(vacancyId, "APPROVED");
    }

    public Vacancy rejectVacancy(String vacancyId) {
        return reviewVacancy(vacancyId, "REJECTED");
    }

    private Vacancy reviewVacancy(String vacancyId, String newStatus) {
        if (vacancyId == null || vacancyId.isBlank()) {
            throw new IllegalArgumentException("Vacancy ID is required");
        }

        Vacancy vacancy = vacancyRepository.findById(vacancyId)
                .orElseThrow(() ->
                        new NoSuchElementException("Vacancy not found"));

        if (!"PENDING_APPROVAL".equals(vacancy.getStatus())) {
            throw new IllegalStateException(
                    "Only pending vacancies can be reviewed");
        }

        vacancy.setStatus(newStatus);
        vacancy.setUpdatedAt(Instant.now());

        return vacancyRepository.save(vacancy);
    }
}