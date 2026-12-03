package edu.uok.controller;

import edu.uok.dto.AdminStats;
import edu.uok.dto.AdminUserSummary;
import edu.uok.dto.PageResponse;
import edu.uok.model.AccountStatus;
import edu.uok.model.AdminAction;
import edu.uok.model.Role;
import edu.uok.model.User;
import edu.uok.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public PageResponse<AdminUserSummary> listUsers(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) AccountStatus status,
            @RequestParam(required = false) Boolean verified,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return adminService.listUsers(role, status, verified, search, page, size);
    }

    @GetMapping("/users/{id}")
    public User getUser(@PathVariable String id) {
        return adminService.getUser(id);
    }

    @GetMapping("/users/{id}/actions")
    public List<AdminAction> getActions(@PathVariable String id) {
        return adminService.getActions(id);
    }

    @GetMapping("/stats")
    public AdminStats stats() {
        return adminService.getStats();
    }
}
