
package edu.uok.controller;

import edu.uok.dto.ComplaintRequest;
import edu.uok.dto.ComplaintStatusUpdateRequest;
import edu.uok.model.Complaint;
import edu.uok.service.ComplaintService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    // Create a complaint
    @PostMapping
    public ResponseEntity<Complaint> createComplaint(
            @Valid @RequestBody ComplaintRequest request,
            Authentication authentication) {

        Complaint complaint = complaintService.createComplaint(
                authentication.getName(),
                request
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(complaint);
    }

    // Get complaints submitted by logged-in user
    @GetMapping("/my")
    public ResponseEntity<List<Complaint>> getMyComplaints(
            Authentication authentication) {

        List<Complaint> complaints = complaintService
                .getMyComplaints(authentication.getName());

        return ResponseEntity.ok(complaints);
    }

    // Admin: Get all complaints
    @GetMapping("/admin/all")
    public ResponseEntity<List<Complaint>> getAllComplaints(
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                complaintService.getAllComplaints()
        );
    }

    // Admin: Update complaint status
    @PatchMapping("/admin/{complaintId}/status")
    public ResponseEntity<Complaint> updateComplaintStatus(
            @PathVariable String complaintId,
            @Valid @RequestBody ComplaintStatusUpdateRequest request,
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                complaintService.updateComplaintStatus(
                        complaintId, request)
        );
    }

    // Check whether logged-in user is admin
    private boolean isAdmin(Authentication authentication) {

        return authentication != null &&
                authentication.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
