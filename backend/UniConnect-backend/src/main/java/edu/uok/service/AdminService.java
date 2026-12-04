package edu.uok.service;

import edu.uok.dto.AdminStats;
import edu.uok.dto.AdminUserSummary;
import edu.uok.dto.PageResponse;
import edu.uok.exception.ApiException;
import edu.uok.model.AccountStatus;
import edu.uok.model.Admin;
import edu.uok.model.AdminAction;
import edu.uok.model.AdminActionType;
import edu.uok.model.JobGiver;
import edu.uok.model.Role;
import edu.uok.model.Student;
import edu.uok.model.User;
import edu.uok.repository.AdminActionRepository;
import edu.uok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AdminService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final List<Role> JOB_GIVER_ROLES = List.of(Role.EMPLOYER, Role.LECTURER, Role.ALUMNUS);

    private final UserRepository userRepository;
    private final AdminActionRepository actionRepository;
    private final MongoTemplate mongoTemplate;

    public PageResponse<AdminUserSummary> listUsers(Role role, AccountStatus status, Boolean verified,
                                                    String search, int page, int size) {
        int pageIndex = Math.max(page, 0);
        int pageSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        List<Criteria> filters = new ArrayList<>();
        if (role != null) filters.add(Criteria.where("role").is(role));
        if (status != null) filters.add(Criteria.where("status").is(status));
        if (verified != null) filters.add(Criteria.where("verified").is(verified));
        if (search != null && !search.isBlank()) {
            // Pattern.quote makes the text literal, so users cannot inject their own regex
            Pattern pattern = Pattern.compile(Pattern.quote(search.trim()), Pattern.CASE_INSENSITIVE);
            filters.add(new Criteria().orOperator(
                    Criteria.where("name").regex(pattern),
                    Criteria.where("email").regex(pattern)));
        }

        Query filter = filters.isEmpty()
                ? new Query()
                : new Query(new Criteria().andOperator(filters.toArray(new Criteria[0])));

        long total = mongoTemplate.count(filter, User.class);
        Query pageQuery = Query.of(filter)
                .with(PageRequest.of(pageIndex, pageSize, Sort.by(Sort.Direction.DESC, "createdAt")));

        List<AdminUserSummary> content = mongoTemplate.find(pageQuery, User.class).stream()
                .map(this::toSummary)
                .toList();

        int totalPages = (int) Math.ceil(total / (double) pageSize);
        return new PageResponse<>(content, pageIndex, pageSize, total, totalPages);
    }

    public User getUser(String userId) {
        return findUser(userId);
    }

    public List<AdminAction> getActions(String userId) {
        findUser(userId); // 404 if the user does not exist
        return actionRepository.findByTargetUserIdOrderByCreatedAtDesc(userId);
    }

    public AdminStats getStats() {
        Map<Role, Long> byRole = new EnumMap<>(Role.class);
        for (Role r : Role.values()) {
            byRole.put(r, countWhere("role", r));
        }
        Map<AccountStatus, Long> byStatus = new EnumMap<>(AccountStatus.class);
        for (AccountStatus s : AccountStatus.values()) {
            byStatus.put(s, countWhere("status", s));
        }
        long pendingJobGivers = mongoTemplate.count(
                new Query(Criteria.where("role").in(JOB_GIVER_ROLES).and("status").is(AccountStatus.PENDING)),
                User.class);

        long total = mongoTemplate.count(new Query(), User.class);
        return new AdminStats(total, byRole, byStatus, pendingJobGivers);
    }

    // ---------- status changes ----------
    public AdminUserSummary approve(String adminEmail, String userId) {
        return changeStatus(adminEmail, userId, AccountStatus.PENDING, AccountStatus.ACTIVE,
                AdminActionType.APPROVE, null);
    }

    public AdminUserSummary reject(String adminEmail, String userId, String reason) {
        // there is no REJECTED status yet, so a rejected account is kept as SUSPENDED
        return changeStatus(adminEmail, userId, AccountStatus.PENDING, AccountStatus.SUSPENDED,
                AdminActionType.REJECT, reason);
    }

    public AdminUserSummary suspend(String adminEmail, String userId, String reason) {
        return changeStatus(adminEmail, userId, AccountStatus.ACTIVE, AccountStatus.SUSPENDED,
                AdminActionType.SUSPEND, reason);
    }

    public AdminUserSummary reactivate(String adminEmail, String userId) {
        return changeStatus(adminEmail, userId, AccountStatus.SUSPENDED, AccountStatus.ACTIVE,
                AdminActionType.REACTIVATE, null);
    }

    public AdminUserSummary setVerified(String adminEmail, String userId, boolean verified) {
        Admin admin = findAdmin(adminEmail);
        User target = findUser(userId);
        guardTarget(target);

        target.setVerified(verified);
        userRepository.save(target);
        record(admin, target, verified ? AdminActionType.VERIFY : AdminActionType.UNVERIFY, null);
        return toSummary(target);
    }

    // ---------- helpers ----------
    private AdminUserSummary changeStatus(String adminEmail, String userId, AccountStatus from,
                                          AccountStatus to, AdminActionType action, String reason) {
        Admin admin = findAdmin(adminEmail);
        User target = findUser(userId);
        guardTarget(target);

        if (target.getStatus() != from) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This action needs an account with status " + from + ", but this account is " + target.getStatus());
        }

        target.setStatus(to);
        userRepository.save(target);
        record(admin, target, action, reason);
        return toSummary(target);
    }

    /** Admin accounts (including your own) cannot be changed through these endpoints. */
    private void guardTarget(User target) {
        if (target.getRole() == Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Administrator accounts cannot be changed here");
        }
    }

    private void record(Admin admin, User target, AdminActionType action, String reason) {
        AdminAction entry = new AdminAction();
        entry.setAdminId(admin.getId());
        entry.setTargetUserId(target.getId());
        entry.setAction(action);
        entry.setReason(reason == null ? null : reason.trim());
        actionRepository.save(entry);
    }

    private Admin findAdmin(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        if (user instanceof Admin admin) {
            return admin;
        }
        throw new ApiException(HttpStatus.FORBIDDEN, "Only administrators can do this");
    }

    private User findUser(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private long countWhere(String field, Object value) {
        return mongoTemplate.count(new Query(Criteria.where(field).is(value)), User.class);
    }

    private AdminUserSummary toSummary(User user) {
        String studentId = null;
        String faculty = null;
        String degree = null;
        String organization = null;
        String position = null;

        if (user instanceof Student s) {
            studentId = s.getStudentId();
            faculty = s.getFaculty();
            degree = s.getDegree();
        } else if (user instanceof JobGiver g) {
            organization = g.getOrganization();
            position = g.getPosition();
        }

        return new AdminUserSummary(user.getId(), user.getName(), user.getEmail(), user.getRole(),
                user.getStatus(), user.isVerified(), user.getCreatedAt(),
                studentId, faculty, degree, organization, position);
    }
}
