package edu.uok.dto;

import edu.uok.model.AccountStatus;
import edu.uok.model.Role;

import java.time.Instant;

/** Short view of an account for the admin user list. Fields that do not apply are null. */
public record AdminUserSummary(
        String id,
        String name,
        String email,
        Role role,
        AccountStatus status,
        boolean verified,
        Instant createdAt,
        // students
        String studentId,
        String faculty,
        String degree,
        // job givers
        String organization,
        String position) {
}
