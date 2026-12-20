package edu.uok.service;

import edu.uok.dto.TimetableSlotRequest;
import edu.uok.exception.ApiException;
import edu.uok.model.SlotType;
import edu.uok.model.Student;
import edu.uok.model.TimetableSlot;
import edu.uok.repository.TimetableSlotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TimetableServiceTest {

    @Mock
    private TimetableSlotRepository slotRepository;

    @Mock
    private ProfileService profileService;

    @InjectMocks
    private TimetableService timetableService;

    private Student student;

    @BeforeEach
    void setUp() {
        student = new Student();
        student.setId("student-1");
        student.setEmail("student@uok.ac.lk");
        when(profileService.getStudent("student@uok.ac.lk")).thenReturn(student);
    }

    @Test
    void listReturnsSlotsSortedByTypeDayDateAndStartTime() {
        TimetableSlot exam = new TimetableSlot();
        exam.setId("e1");
        exam.setStudentId("student-1");
        exam.setSlotType(SlotType.EXAM);
        exam.setTitle("Algorithms Exam");
        exam.setStartDate(LocalDate.of(2026, 12, 10));
        exam.setEndDate(LocalDate.of(2026, 12, 10));
        exam.setStartTime(LocalTime.of(9, 0));
        exam.setEndTime(LocalTime.of(12, 0));

        TimetableSlot wedLecture = new TimetableSlot();
        wedLecture.setId("l2");
        wedLecture.setStudentId("student-1");
        wedLecture.setSlotType(SlotType.LECTURE);
        wedLecture.setTitle("Wednesday Lecture");
        wedLecture.setDayOfWeek(DayOfWeek.WEDNESDAY);
        wedLecture.setStartTime(LocalTime.of(10, 0));
        wedLecture.setEndTime(LocalTime.of(12, 0));

        TimetableSlot monLecture = new TimetableSlot();
        monLecture.setId("l1");
        monLecture.setStudentId("student-1");
        monLecture.setSlotType(SlotType.LECTURE);
        monLecture.setTitle("Monday Lecture");
        monLecture.setDayOfWeek(DayOfWeek.MONDAY);
        monLecture.setStartTime(LocalTime.of(8, 0));
        monLecture.setEndTime(LocalTime.of(10, 0));

        when(slotRepository.findByStudentId("student-1")).thenReturn(List.of(exam, wedLecture, monLecture));

        List<TimetableSlot> result = timetableService.list("student@uok.ac.lk");

        assertEquals(List.of(monLecture, wedLecture, exam), result);
    }

    @Test
    void updateLectureUpdatesOwnedSlotAndAllowsUpdatingSameTime() {
        TimetableSlot existing = new TimetableSlot();
        existing.setId("slot-1");
        existing.setStudentId("student-1");
        existing.setSlotType(SlotType.LECTURE);
        existing.setTitle("Old Title");
        existing.setDayOfWeek(DayOfWeek.MONDAY);
        existing.setStartTime(LocalTime.of(9, 0));
        existing.setEndTime(LocalTime.of(11, 0));

        when(slotRepository.findByIdAndStudentId("slot-1", "student-1")).thenReturn(Optional.of(existing));
        when(slotRepository.findByStudentIdAndSlotType("student-1", SlotType.LECTURE)).thenReturn(List.of(existing));
        when(slotRepository.save(any(TimetableSlot.class))).thenAnswer(inv -> inv.getArgument(0));

        TimetableSlotRequest request = new TimetableSlotRequest(
                SlotType.LECTURE,
                "  Updated Title  ",
                DayOfWeek.MONDAY,
                LocalTime.of(9, 30),
                LocalTime.of(11, 30),
                null,
                null
        );

        TimetableSlot updated = timetableService.update("student@uok.ac.lk", "slot-1", request);

        assertEquals("Updated Title", updated.getTitle());
        assertEquals(DayOfWeek.MONDAY, updated.getDayOfWeek());
        assertEquals(LocalTime.of(9, 30), updated.getStartTime());
        assertEquals(LocalTime.of(11, 30), updated.getEndTime());
        assertNull(updated.getStartDate());
        assertNull(updated.getEndDate());
        verify(slotRepository).save(existing);
    }

    @Test
    void updateThrowsNotFoundWhenSlotMissingOrNotOwned() {
        when(slotRepository.findByIdAndStudentId("missing-slot", "student-1")).thenReturn(Optional.empty());

        TimetableSlotRequest request = new TimetableSlotRequest(
                SlotType.BLOCKED,
                "Personal",
                null,
                null,
                null,
                LocalDate.of(2026, 12, 5),
                null
        );

        ApiException ex = assertThrows(ApiException.class,
                () -> timetableService.update("student@uok.ac.lk", "missing-slot", request));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void updateThrowsConflictWhenLectureOverlapsAnotherLecture() {
        TimetableSlot existing = new TimetableSlot();
        existing.setId("slot-1");
        existing.setStudentId("student-1");
        existing.setSlotType(SlotType.LECTURE);
        existing.setTitle("Slot 1");
        existing.setDayOfWeek(DayOfWeek.TUESDAY);
        existing.setStartTime(LocalTime.of(8, 0));
        existing.setEndTime(LocalTime.of(10, 0));

        TimetableSlot other = new TimetableSlot();
        other.setId("slot-2");
        other.setStudentId("student-1");
        other.setSlotType(SlotType.LECTURE);
        other.setTitle("Physics");
        other.setDayOfWeek(DayOfWeek.TUESDAY);
        other.setStartTime(LocalTime.of(11, 0));
        other.setEndTime(LocalTime.of(13, 0));

        when(slotRepository.findByIdAndStudentId("slot-1", "student-1")).thenReturn(Optional.of(existing));
        when(slotRepository.findByStudentIdAndSlotType("student-1", SlotType.LECTURE)).thenReturn(List.of(existing, other));

        TimetableSlotRequest request = new TimetableSlotRequest(
                SlotType.LECTURE,
                "Slot 1",
                DayOfWeek.TUESDAY,
                LocalTime.of(10, 30),
                LocalTime.of(12, 0),
                null,
                null
        );

        ApiException ex = assertThrows(ApiException.class,
                () -> timetableService.update("student@uok.ac.lk", "slot-1", request));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void deleteRemovesOwnedSlot() {
        TimetableSlot existing = new TimetableSlot();
        existing.setId("slot-1");
        existing.setStudentId("student-1");

        when(slotRepository.findByIdAndStudentId("slot-1", "student-1")).thenReturn(Optional.of(existing));

        timetableService.delete("student@uok.ac.lk", "slot-1");

        verify(slotRepository).delete(existing);
    }

    @Test
    void deleteThrowsNotFoundWhenSlotMissingOrNotOwned() {
        when(slotRepository.findByIdAndStudentId("missing-slot", "student-1")).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class,
                () -> timetableService.delete("student@uok.ac.lk", "missing-slot"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        verify(slotRepository, never()).delete(any());
    }

    @Test
    void deleteByTypeDeletesMatchingSlotsAndReturnsCount() {
        when(slotRepository.deleteByStudentIdAndSlotType("student-1", SlotType.LECTURE)).thenReturn(4L);

        long deleted = timetableService.deleteByType("student@uok.ac.lk", SlotType.LECTURE);

        assertEquals(4L, deleted);
        verify(slotRepository).deleteByStudentIdAndSlotType("student-1", SlotType.LECTURE);
    }
}
