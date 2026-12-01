package edu.uok.service;

import edu.uok.dto.TimetableSlotRequest;
import edu.uok.exception.ApiException;
import edu.uok.model.SlotType;
import edu.uok.model.TimetableSlot;
import edu.uok.repository.TimetableSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Handles creation and validation of student timetable slots.
 */
@Service
@RequiredArgsConstructor
public class TimetableService {

    private static final int MAX_SLOTS_PER_STUDENT = 100;

    private final TimetableSlotRepository slotRepository;
    private final ProfileService profileService;

    /**
     * Validates and persists a new timetable slot for the authenticated student.
     */
    public TimetableSlot create(String email, TimetableSlotRequest req) {
        String studentId = profileService.getStudent(email).getId();

        if (slotRepository.countByStudentId(studentId) >= MAX_SLOTS_PER_STUDENT) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "You can add at most " + MAX_SLOTS_PER_STUDENT + " timetable entries");
        }

        TimetableSlot slot = new TimetableSlot();
        slot.setStudentId(studentId);
        applyRequest(slot, req);
        ensureNoLectureOverlap(studentId, slot);
        return slotRepository.save(slot);
    }

    private void applyRequest(TimetableSlot slot, TimetableSlotRequest req) {
        slot.setSlotType(req.slotType());
        slot.setTitle(req.title().trim());

        if (req.slotType() == SlotType.LECTURE) {
            if (req.dayOfWeek() == null || req.startTime() == null || req.endTime() == null) {
                throw bad("A lecture needs dayOfWeek, startTime and endTime");
            }
            requireStartBeforeEnd(req.startTime(), req.endTime());

            slot.setDayOfWeek(req.dayOfWeek());
            slot.setStartTime(req.startTime());
            slot.setEndTime(req.endTime());
            slot.setStartDate(null);
            slot.setEndDate(null);
            return;
        }

        if (req.startDate() == null) {
            throw bad("EXAM and BLOCKED entries need a startDate");
        }
        LocalDate endDate = req.endDate() != null ? req.endDate() : req.startDate();
        if (endDate.isBefore(req.startDate())) {
            throw bad("endDate cannot be before startDate");
        }
        if ((req.startTime() == null) != (req.endTime() == null)) {
            throw bad("Send both startTime and endTime, or neither to block the whole day");
        }
        if (req.startTime() != null) {
            requireStartBeforeEnd(req.startTime(), req.endTime());
        }

        slot.setDayOfWeek(null);
        slot.setStartDate(req.startDate());
        slot.setEndDate(endDate);
        slot.setStartTime(req.startTime());
        slot.setEndTime(req.endTime());
    }

    private void ensureNoLectureOverlap(String studentId, TimetableSlot candidate) {
        if (candidate.getSlotType() != SlotType.LECTURE) {
            return;
        }
        for (TimetableSlot other : slotRepository.findByStudentIdAndSlotType(studentId, SlotType.LECTURE)) {
            boolean sameSlot = other.getId() != null && other.getId().equals(candidate.getId());
            if (sameSlot) continue;

            boolean sameDay = other.getDayOfWeek() == candidate.getDayOfWeek();
            boolean overlaps = other.getStartTime().isBefore(candidate.getEndTime())
                    && candidate.getStartTime().isBefore(other.getEndTime());
            if (sameDay && overlaps) {
                throw new ApiException(HttpStatus.CONFLICT,
                        "This lecture overlaps with \"" + other.getTitle() + "\"");
            }
        }
    }

    private void requireStartBeforeEnd(LocalTime start, LocalTime end) {
        if (!start.isBefore(end)) {
            throw bad("startTime must be before endTime");
        }
    }

    private ApiException bad(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }
}
