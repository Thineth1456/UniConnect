package edu.uok.dto;

import java.util.List;

/** Request body for recommended students: one vacancy and a list of candidate students. */
public record RecommendRequestDto(VacancyInfoDto vacancy, List<StudentProfileDto> students) {}