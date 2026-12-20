package edu.uok.dto;

import java.time.LocalTime;

/** A time when the student is BUSY (lecture, exam or blocked). Comes from Member 1's timetable. */
public record SlotDto(String dayOfWeek, LocalTime startTime, LocalTime endTime) {}