package edu.uok.dto;

import java.time.DayOfWeek;
import java.util.List;

/**
 * Free time intervals for a weekday based on recurring lectures.
 */
public record WeeklyAvailability(DayOfWeek dayOfWeek, List<TimeInterval> freeIntervals) {
}
