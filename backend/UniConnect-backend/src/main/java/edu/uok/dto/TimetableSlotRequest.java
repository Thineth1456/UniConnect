package edu.uok.dto;

import edu.uok.model.SlotType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Request payload for creating a timetable slot.
 * LECTURE         -> dayOfWeek, startTime, endTime are required.
 * EXAM or BLOCKED -> startDate is required; endDate is optional (same day if missing);
 *                    startTime and endTime are optional (send both, or neither for a full day).
 */
public record TimetableSlotRequest(
        @NotNull SlotType slotType,
        @NotBlank @Size(max = 100) String title,
        DayOfWeek dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        LocalDate startDate,
        LocalDate endDate) {
}
