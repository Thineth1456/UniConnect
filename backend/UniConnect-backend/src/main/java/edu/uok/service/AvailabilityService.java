package edu.uok.service;

import edu.uok.dto.DayAvailability;
import edu.uok.dto.TimeInterval;
import edu.uok.dto.WeeklyAvailability;
import edu.uok.exception.ApiException;
import edu.uok.model.SlotType;
import edu.uok.model.TimetableSlot;
import edu.uok.repository.TimetableSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Computes when a student is free inside the 06:00-22:00 working window by subtracting
 * lectures, exams, and blocked slots from the student's timetable.
 */
@Service
@RequiredArgsConstructor
public class AvailabilityService {

    public static final LocalTime DAY_START = LocalTime.of(6, 0);
    public static final LocalTime DAY_END = LocalTime.of(22, 0);
    private static final int MAX_DAYS = 31;

    private final TimetableSlotRepository slotRepository;
    private final ProfileService profileService;

    /**
     * Returns daily free intervals from {@code from} to {@code to} (defaults to today + 6 days),
     * accounting for weekly lectures, exams, and blocked dates.
     */
    public List<DayAvailability> getAvailability(String email, LocalDate from, LocalDate to) {
        LocalDate start = from != null ? from : LocalDate.now();
        LocalDate end = to != null ? to : start.plusDays(6);

        if (end.isBefore(start)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "'to' cannot be before 'from'");
        }
        if (start.plusDays(MAX_DAYS).isBefore(end)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You can ask for at most " + MAX_DAYS + " days at a time");
        }

        List<TimetableSlot> slots = slotRepository.findByStudentId(studentId(email));

        List<DayAvailability> result = new ArrayList<>();
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            result.add(new DayAvailability(date, date.getDayOfWeek(), freeForDate(slots, date)));
        }
        return result;
    }

    /**
     * Returns a student's recurring weekly free intervals using lecture slots only.
     */
    public List<WeeklyAvailability> getWeekly(String email) {
        List<TimetableSlot> lectures = slotRepository
                .findByStudentIdAndSlotType(studentId(email), SlotType.LECTURE);

        List<WeeklyAvailability> result = new ArrayList<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            result.add(new WeeklyAvailability(day, freeForWeekday(lectures, day)));
        }
        return result;
    }

    /**
     * Returns free intervals for a student on a specific calendar date.
     */
    public List<TimeInterval> freeIntervals(String studentId, LocalDate date) {
        return freeForDate(slotRepository.findByStudentId(studentId), date);
    }

    /**
     * Returns free intervals for a student on a recurring weekday (lectures only).
     */
    public List<TimeInterval> weeklyFreeIntervals(String studentId, DayOfWeek day) {
        return freeForWeekday(slotRepository.findByStudentIdAndSlotType(studentId, SlotType.LECTURE), day);
    }

    /**
     * Checks whether the student is continuously free from {@code start} to {@code end} on {@code date}.
     */
    public boolean isFree(String studentId, LocalDate date, LocalTime start, LocalTime end) {
        return freeIntervals(studentId, date).stream()
                .anyMatch(i -> !start.isBefore(i.start()) && !end.isAfter(i.end()));
    }

    private List<TimeInterval> freeForDate(List<TimetableSlot> slots, LocalDate date) {
        List<TimeInterval> busy = new ArrayList<>();

        for (TimetableSlot slot : slots) {
            if (slot.getSlotType() == SlotType.LECTURE) {
                if (slot.getDayOfWeek() == date.getDayOfWeek()
                        && slot.getStartTime() != null && slot.getEndTime() != null) {
                    busy.add(new TimeInterval(slot.getStartTime(), slot.getEndTime()));
                }
                continue;
            }

            if (slot.getStartDate() == null) {
                continue;
            }
            LocalDate slotEnd = slot.getEndDate() != null ? slot.getEndDate() : slot.getStartDate();
            boolean insidePeriod = !date.isBefore(slot.getStartDate()) && !date.isAfter(slotEnd);
            if (!insidePeriod) {
                continue;
            }

            if (slot.getStartTime() == null || slot.getEndTime() == null) {
                busy.add(new TimeInterval(DAY_START, DAY_END));
            } else {
                busy.add(new TimeInterval(slot.getStartTime(), slot.getEndTime()));
            }
        }
        return subtract(busy);
    }

    private List<TimeInterval> freeForWeekday(List<TimetableSlot> lectures, DayOfWeek day) {
        List<TimeInterval> busy = new ArrayList<>();
        for (TimetableSlot lecture : lectures) {
            if (lecture.getDayOfWeek() == day
                    && lecture.getStartTime() != null && lecture.getEndTime() != null) {
                busy.add(new TimeInterval(lecture.getStartTime(), lecture.getEndTime()));
            }
        }
        return subtract(busy);
    }

    private List<TimeInterval> subtract(List<TimeInterval> busy) {
        List<TimeInterval> sorted = new ArrayList<>(busy);
        sorted.sort(Comparator.comparing(TimeInterval::start));

        List<TimeInterval> free = new ArrayList<>();
        LocalTime cursor = DAY_START;

        for (TimeInterval b : sorted) {
            LocalTime busyStart = b.start().isBefore(DAY_START) ? DAY_START : b.start();
            LocalTime busyEnd = b.end().isAfter(DAY_END) ? DAY_END : b.end();

            if (!busyEnd.isAfter(busyStart)) {
                continue;
            }
            if (busyStart.isAfter(cursor)) {
                free.add(new TimeInterval(cursor, busyStart));
            }
            if (busyEnd.isAfter(cursor)) {
                cursor = busyEnd;
            }
        }
        if (cursor.isBefore(DAY_END)) {
            free.add(new TimeInterval(cursor, DAY_END));
        }
        return free;
    }

    private String studentId(String email) {
        return profileService.getStudent(email).getId();
    }
}
