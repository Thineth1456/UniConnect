package edu.uok.service;

import edu.uok.dto.DayAvailability;
import edu.uok.dto.TimeInterval;
import edu.uok.dto.WeeklyAvailability;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AvailabilityServiceTest {

    @Mock
    private TimetableSlotRepository slotRepository;

    @Mock
    private ProfileService profileService;

    @InjectMocks
    private AvailabilityService availabilityService;

    @BeforeEach
    void setUp() {
        Student student = new Student();
        student.setId("student-1");
        student.setEmail("student@uok.ac.lk");
        lenient().when(profileService.getStudent("student@uok.ac.lk")).thenReturn(student);
    }

    @Test
    void getAvailabilitySubtractsLecturesExamsAndFullDayBlockedSlots() {
        // 2026-12-07 is a MONDAY, 2026-12-08 is a TUESDAY
        TimetableSlot mondayLecture = new TimetableSlot();
        mondayLecture.setSlotType(SlotType.LECTURE);
        mondayLecture.setDayOfWeek(DayOfWeek.MONDAY);
        mondayLecture.setStartTime(LocalTime.of(8, 0));
        mondayLecture.setEndTime(LocalTime.of(10, 0));

        TimetableSlot mondayExam = new TimetableSlot();
        mondayExam.setSlotType(SlotType.EXAM);
        mondayExam.setStartDate(LocalDate.of(2026, 12, 7));
        mondayExam.setEndDate(LocalDate.of(2026, 12, 7));
        mondayExam.setStartTime(LocalTime.of(13, 0));
        mondayExam.setEndTime(LocalTime.of(15, 0));

        TimetableSlot tuesdayFullDayBlocked = new TimetableSlot();
        tuesdayFullDayBlocked.setSlotType(SlotType.BLOCKED);
        tuesdayFullDayBlocked.setStartDate(LocalDate.of(2026, 12, 8));
        tuesdayFullDayBlocked.setEndDate(LocalDate.of(2026, 12, 8));

        when(slotRepository.findByStudentId("student-1"))
                .thenReturn(List.of(mondayLecture, mondayExam, tuesdayFullDayBlocked));

        List<DayAvailability> availability = availabilityService.getAvailability(
                "student@uok.ac.lk",
                LocalDate.of(2026, 12, 7),
                LocalDate.of(2026, 12, 8));

        assertEquals(2, availability.size());
        assertEquals(
                List.of(
                        new TimeInterval(LocalTime.of(6, 0), LocalTime.of(8, 0)),
                        new TimeInterval(LocalTime.of(10, 0), LocalTime.of(13, 0)),
                        new TimeInterval(LocalTime.of(15, 0), LocalTime.of(22, 0))
                ),
                availability.get(0).freeIntervals());
        assertTrue(availability.get(1).freeIntervals().isEmpty());
    }

    @Test
    void getAvailabilityRejectsInvalidDateRanges() {
        ApiException reversed = assertThrows(ApiException.class,
                () -> availabilityService.getAvailability(
                        "student@uok.ac.lk",
                        LocalDate.of(2026, 12, 10),
                        LocalDate.of(2026, 12, 9)));
        assertEquals(HttpStatus.BAD_REQUEST, reversed.getStatus());

        ApiException tooLong = assertThrows(ApiException.class,
                () -> availabilityService.getAvailability(
                        "student@uok.ac.lk",
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2027, 1, 2)));
        assertEquals(HttpStatus.BAD_REQUEST, tooLong.getStatus());
    }

    @Test
    void getWeeklyUsesLecturesOnlyAcrossAllSevenDays() {
        TimetableSlot wedLecture = new TimetableSlot();
        wedLecture.setSlotType(SlotType.LECTURE);
        wedLecture.setDayOfWeek(DayOfWeek.WEDNESDAY);
        wedLecture.setStartTime(LocalTime.of(9, 0));
        wedLecture.setEndTime(LocalTime.of(11, 0));

        when(slotRepository.findByStudentIdAndSlotType("student-1", SlotType.LECTURE))
                .thenReturn(List.of(wedLecture));

        List<WeeklyAvailability> weekly = availabilityService.getWeekly("student@uok.ac.lk");

        assertEquals(7, weekly.size());
        WeeklyAvailability wednesday = weekly.stream()
                .filter(w -> w.dayOfWeek() == DayOfWeek.WEDNESDAY)
                .findFirst()
                .orElseThrow();
        assertEquals(
                List.of(
                        new TimeInterval(LocalTime.of(6, 0), LocalTime.of(9, 0)),
                        new TimeInterval(LocalTime.of(11, 0), LocalTime.of(22, 0))
                ),
                wednesday.freeIntervals());

        WeeklyAvailability monday = weekly.stream()
                .filter(w -> w.dayOfWeek() == DayOfWeek.MONDAY)
                .findFirst()
                .orElseThrow();
        assertEquals(List.of(new TimeInterval(LocalTime.of(6, 0), LocalTime.of(22, 0))), monday.freeIntervals());
    }

    @Test
    void isFreeChecksContinuousContainmentInsideFreeIntervals() {
        TimetableSlot lecture = new TimetableSlot();
        lecture.setSlotType(SlotType.LECTURE);
        lecture.setDayOfWeek(DayOfWeek.MONDAY);
        lecture.setStartTime(LocalTime.of(10, 0));
        lecture.setEndTime(LocalTime.of(12, 0));

        when(slotRepository.findByStudentId("student-1")).thenReturn(List.of(lecture));

        LocalDate monday = LocalDate.of(2026, 12, 7);
        assertTrue(availabilityService.isFree("student-1", monday, LocalTime.of(12, 0), LocalTime.of(14, 0)));
        assertFalse(availabilityService.isFree("student-1", monday, LocalTime.of(9, 30), LocalTime.of(11, 0)));
    }
}
