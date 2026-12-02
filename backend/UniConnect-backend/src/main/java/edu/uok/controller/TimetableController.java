package edu.uok.controller;

import edu.uok.dto.TimetableSlotRequest;
import edu.uok.model.TimetableSlot;
import edu.uok.service.TimetableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/students/me")
@PreAuthorize("hasRole('STUDENT')")
@RequiredArgsConstructor
public class TimetableController {

    private final TimetableService timetableService;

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
}
