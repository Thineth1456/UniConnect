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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students/me")
@PreAuthorize("hasRole('STUDENT')")
@RequiredArgsConstructor
public class TimetableController {

    private final TimetableService timetableService;

    @PostMapping("/timetable")
    public ResponseEntity<TimetableSlot> create(@AuthenticationPrincipal UserDetails principal,
                                                @Valid @RequestBody TimetableSlotRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(timetableService.create(principal.getUsername(), request));
    }
}
