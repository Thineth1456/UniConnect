package edu.uok.dto;

import edu.uok.model.AccountStatus;
import edu.uok.model.Role;

import java.util.Map;

public record AdminStats(
        long totalUsers,
        Map<Role, Long> usersByRole,
        Map<AccountStatus, Long> usersByStatus,
        long pendingJobGivers) {
}
