package edu.uok.dto;

/** Request body for the demo endpoint: one student and one vacancy. */
public record MatchRequestDto(StudentProfileDto student, VacancyInfoDto vacancy) {}