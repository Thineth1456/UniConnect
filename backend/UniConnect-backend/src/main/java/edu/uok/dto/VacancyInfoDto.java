package edu.uok.dto;

import java.util.List;

/** Only the vacancy data the matching module needs. */
public record VacancyInfoDto(
        String id,
        String title,
        String type,                 // PART_TIME / INTERNSHIP / FULL_TIME
        List<String> requiredSkills,
        List<String> preferredSkills,
        String workingHours,         // e.g. "Mon-Fri 14:00-18:00"
        String location,
        double rate) {}