package edu.uok.dto;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;


public record DayAvailability(LocalDate date, DayOfWeek dayOfWeek, List<TimeInterval> freeIntervals) {
}
