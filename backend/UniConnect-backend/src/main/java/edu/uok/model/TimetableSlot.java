package edu.uok.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * A time when the student is NOT free.
 *  - LECTURE: dayOfWeek + startTime + endTime (repeats weekly)
 *  - EXAM / BLOCKED: startDate + endDate (inclusive). startTime and endTime are optional;
 *    if they are missing the whole day is blocked.
 */
@Getter
@Setter
@Document(collection = "timetable_slots")
public class TimetableSlot {

    @Id
    private String id;

    @Indexed
    private String studentId;

    private SlotType slotType;
    private String title;

    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;

    private LocalDate startDate;
    private LocalDate endDate;

    private Instant createdAt = Instant.now();
}
