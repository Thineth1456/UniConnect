package edu.uok.controller;

import edu.uok.dto.DayAvailability;
import edu.uok.dto.TimetableSlotRequest;
import edu.uok.dto.WeeklyAvailability;
import edu.uok.model.SlotType;
import edu.uok.model.TimetableSlot;
import edu.uok.service.AvailabilityService;
import edu.uok.service.TimetableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students/me")
@PreAuthorize("hasRole('STUDENT')")
@RequiredArgsConstructor
public class TimetableController {

    private final TimetableService timetableService;
    private final AvailabilityService availabilityService;

    @GetMapping("/timetable")
    public List<TimetableSlot> list(@AuthenticationPrincipal UserDetails principal) {
        return timetableService.list(principal.getUsername());
    }

    @PostMapping("/timetable")
    public ResponseEntity<TimetableSlot> create(@AuthenticationPrincipal UserDetails principal,
                                                @Valid @RequestBody TimetableSlotRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(timetableService.create(principal.getUsername(), request));
    }

    @PutMapping("/timetable/{slotId}")
    public TimetableSlot update(@AuthenticationPrincipal UserDetails principal,
                                @PathVariable String slotId,
                                @Valid @RequestBody TimetableSlotRequest request) {
        return timetableService.update(principal.getUsername(), slotId, request);
    }

    @DeleteMapping("/timetable/{slotId}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserDetails principal,
                                       @PathVariable String slotId) {
        timetableService.delete(principal.getUsername(), slotId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/timetable")
    public Map<String, Long> deleteByType(@AuthenticationPrincipal UserDetails principal,
                                          @RequestParam SlotType type) {
        return Map.of("deleted", timetableService.deleteByType(principal.getUsername(), type));
    }

    @GetMapping("/availability")
    public List<DayAvailability> availability(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return availabilityService.getAvailability(principal.getUsername(), from, to);
    }

    @GetMapping("/availability/weekly")
    public List<WeeklyAvailability> weeklyAvailability(@AuthenticationPrincipal UserDetails principal) {
        return availabilityService.getWeekly(principal.getUsername());
    }
}
