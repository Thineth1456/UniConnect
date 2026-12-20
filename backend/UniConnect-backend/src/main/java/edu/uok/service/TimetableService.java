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
import java.util.Comparator;
import java.util.List;

/**
 * Handles creation, retrieval, update, and validation of student timetable slots.
 */
@Service
@RequiredArgsConstructor
public class TimetableService {

    private static final int MAX_SLOTS_PER_STUDENT = 100;

    private final TimetableSlotRepository slotRepository;
    private final ProfileService profileService;

    /**
     * Returns all timetable slots for the authenticated student, sorted by type, day/date, and start time.
     */
    public List<TimetableSlot> list(String email) {
        String studentId = studentId(email);
        return slotRepository.findByStudentId(studentId).stream()
                .sorted(Comparator.comparing(TimetableSlot::getSlotType)
                        .thenComparing(TimetableSlot::getDayOfWeek, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(TimetableSlot::getStartDate, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(TimetableSlot::getStartTime, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    /**
     * Validates and persists a new timetable slot for the authenticated student.
     */
    public TimetableSlot create(String email, TimetableSlotRequest req) {
        String studentId = studentId(email);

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

    /**
     * Validates and updates an existing timetable slot owned by the authenticated student.
     */
    public TimetableSlot update(String email, String slotId, TimetableSlotRequest req) {
        String studentId = studentId(email);
        TimetableSlot slot = findOwnSlot(slotId, studentId);

        applyRequest(slot, req);
        ensureNoLectureOverlap(studentId, slot);
        return slotRepository.save(slot);
    }

    /**
     * Deletes a single timetable slot owned by the authenticated student.
     */
    public void delete(String email, String slotId) {
        String studentId = studentId(email);
        slotRepository.delete(findOwnSlot(slotId, studentId));
    }

    /**
     * Removes all timetable slots of the given type for the authenticated student.
     */
    public long deleteByType(String email, SlotType type) {
        if (type == null) {
            throw bad("Slot type is required");
        }
        return slotRepository.deleteByStudentIdAndSlotType(studentId(email), type);
    }

    private String studentId(String email) {
        return profileService.getStudent(email).getId();
    }

    private TimetableSlot findOwnSlot(String slotId, String studentId) {
        return slotRepository.findByIdAndStudentId(slotId, studentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Timetable entry not found"));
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
