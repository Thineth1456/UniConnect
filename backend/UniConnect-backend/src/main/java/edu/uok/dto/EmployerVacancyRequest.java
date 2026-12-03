package edu.uok.dto;

import java.time.Instant;
import java.util.List;

public record EmployerVacancyRequest(
        String title,
        String description,
        String employmentType,
        String workMode,
        String location,
        Double salary,
        String salaryPeriod,
        Integer hoursPerWeek,
        List<String> requiredSkills,
        String targetDepartment,
        String targetDegree,
        String targetBatch,
        Instant applicationDeadline
) {
}