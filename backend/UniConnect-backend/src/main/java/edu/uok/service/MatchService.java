package edu.uok.service;

import edu.uok.dto.*;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Calculates how well a student fits a vacancy (0-100) and ranks students for a vacancy.
 * Works on plain DTOs, so it can be tested without a database or other members' code.
 */
@Service
public class MatchService {

    // weights - total 100. Change here if the team agrees on different values.
    static final double W_SKILL = 40, W_SCHEDULE = 25, W_LOCATION = 10, W_PREF = 10, W_SALARY = 15;

    private static final List<String> WORK_DAYS =
            List.of("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY");
    private static final Pattern TIME_RANGE =
            Pattern.compile("(\\d{1,2}:\\d{2})\\s*-\\s*(\\d{1,2}:\\d{2})");

    /** Score one student against one vacancy. */
    public MatchResultDto calculate(StudentProfileDto s, VacancyInfoDto v) {
        return MatchResultDto.of(
                skillScore(s, v),
                scheduleScore(s, v),
                locationScore(s),
                preferenceScore(s, v),
                salaryScore(s, v));
    }

    /** Score all students (skipping opted-out ones), best first, limited to the top N. */
    public List<RecommendedStudentDto> recommend(VacancyInfoDto v, List<StudentProfileDto> students, int limit) {
        return students.stream()
                .filter(s -> !s.optedOutOfMatching())
                .map(s -> new RecommendedStudentDto(s.id(), calculate(s, v)))
                .sorted(Comparator.comparingDouble((RecommendedStudentDto r) -> r.match().totalScore()).reversed())
                .limit(limit)
                .toList();
    }

    // ---------- the five parts ----------

    /** Required skills = 75% of the points, preferred skills = 25%. */
    double skillScore(StudentProfileDto s, VacancyInfoDto v) {
        Set<String> have = norm(s.skills());
        double required = coverage(have, norm(v.requiredSkills()));
        double preferred = coverage(have, norm(v.preferredSkills()));
        return W_SKILL * (0.75 * required + 0.25 * preferred);
    }

    /** Fraction of working days (Mon-Fri) on which no busy slot overlaps the vacancy's hours. */
    double scheduleScore(StudentProfileDto s, VacancyInfoDto v) {
        if (v.workingHours() == null) return W_SCHEDULE / 2;
        Matcher m = TIME_RANGE.matcher(v.workingHours());
        if (!m.find()) return W_SCHEDULE / 2; // hours not readable -> neutral score
        LocalTime start = LocalTime.parse(pad(m.group(1)));
        LocalTime end = LocalTime.parse(pad(m.group(2)));
        List<SlotDto> busy = s.busySlots() == null ? List.of() : s.busySlots();

        long freeDays = WORK_DAYS.stream()
                .filter(day -> busy.stream().noneMatch(b ->
                        b.dayOfWeek().equalsIgnoreCase(day)
                                && b.startTime().isBefore(end)
                                && b.endTime().isAfter(start)))
                .count();
        return W_SCHEDULE * freeDays / WORK_DAYS.size();
    }

    /** Remote-friendly students get full points, others half (TODO: real location comparison). */
    double locationScore(StudentProfileDto s) {
        return norm(s.workMode()).contains("remote") ? W_LOCATION : W_LOCATION * 0.5;
    }

    double preferenceScore(StudentProfileDto s, VacancyInfoDto v) {
        if (v.type() == null) return 0;
        return norm(s.preferredCategories()).contains(v.type().trim().toLowerCase()) ? W_PREF : 0;
    }

    /** Full points when the pay meets the expectation, otherwise proportional. */
    double salaryScore(StudentProfileDto s, VacancyInfoDto v) {
        if (s.expectedSalary() <= 0) return W_SALARY;
        return W_SALARY * Math.min(1.0, v.rate() / s.expectedSalary());
    }

    // ---------- helpers ----------

    private double coverage(Set<String> have, Set<String> wanted) {
        if (wanted.isEmpty()) return 1.0; // nothing required -> fully satisfied
        long hit = wanted.stream().filter(have::contains).count();
        return (double) hit / wanted.size();
    }

    private Set<String> norm(Collection<String> in) {
        if (in == null) return Set.of();
        return in.stream().map(x -> x.trim().toLowerCase()).collect(Collectors.toSet());
    }

    private String pad(String t) { return t.length() == 4 ? "0" + t : t; }
}