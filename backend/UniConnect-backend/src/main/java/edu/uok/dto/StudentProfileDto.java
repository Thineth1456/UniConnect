package edu.uok.dto;

import java.util.List;

/** Only the student data the matching module needs. */
public record StudentProfileDto(
        String id,
        List<String> skills,
        List<String> workMode,            // e.g. ["REMOTE", "ONSITE"]
        List<String> preferredCategories, // e.g. ["PART_TIME", "INTERNSHIP"]
        double expectedSalary,
        boolean optedOutOfMatching,
        List<SlotDto> busySlots) {}