package edu.uok.controller;

import edu.uok.dto.AvailablePostRequest;
import edu.uok.dto.AvailablePostResponse;
import edu.uok.dto.PagedResponse;
import edu.uok.dto.StudentAvailablePostResponse;
import edu.uok.service.AvailablePostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for student availability posts and job-giver browsing.
 */
@RestController
@RequestMapping("/api/available-posts")
@RequiredArgsConstructor
public class AvailablePostController {

    private final AvailablePostService availablePostService;

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentAvailablePostResponse> create(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody AvailablePostRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(availablePostService.create(principal.getUsername(), request));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('STUDENT')")
    public List<StudentAvailablePostResponse> listMine(@AuthenticationPrincipal UserDetails principal) {
        return availablePostService.listMine(principal.getUsername());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('STUDENT')")
    public StudentAvailablePostResponse update(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable String id,
            @Valid @RequestBody AvailablePostRequest request) {
        return availablePostService.update(principal.getUsername(), id, request);
    }

    @PatchMapping("/{id}/close")
    @PreAuthorize("hasRole('STUDENT')")
    public StudentAvailablePostResponse close(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable String id) {
        return availablePostService.close(principal.getUsername(), id);
    }

    @PatchMapping("/{id}/reopen")
    @PreAuthorize("hasRole('STUDENT')")
    public StudentAvailablePostResponse reopen(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable String id) {
        return availablePostService.reopen(principal.getUsername(), id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable String id) {
        availablePostService.delete(principal.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('EMPLOYER', 'LECTURER', 'ALUMNUS')")
    public PagedResponse<AvailablePostResponse> browse(
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String workMode,
            @RequestParam(required = false) Double minRate,
            @RequestParam(required = false) Double maxRate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return availablePostService.browseActive(
                skill, location, category, workMode, minRate, maxRate, page, size);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'LECTURER', 'ALUMNUS')")
    public AvailablePostResponse getById(@PathVariable String id) {
        return availablePostService.getActiveById(id);
    }
}
