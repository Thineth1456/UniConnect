package edu.uok.service;

import edu.uok.dto.AvailablePostRequest;
import edu.uok.dto.AvailablePostResponse;
import edu.uok.dto.PagedResponse;
import edu.uok.dto.StudentAvailablePostResponse;
import edu.uok.exception.ApiException;
import edu.uok.model.AvailabilityWindow;
import edu.uok.model.AvailablePost;
import edu.uok.model.PostStatus;
import edu.uok.model.Student;
import edu.uok.model.User;
import edu.uok.repository.AvailablePostRepository;
import edu.uok.repository.UserRepository;
import edu.uok.util.InputSanitizer;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Manages student availability posts, employer browse/filtering, and post expiration.
 */
@Service
@RequiredArgsConstructor
public class AvailablePostService {

    static final int MAX_ACTIVE_POSTS = 3;
    static final long POST_LIFETIME_DAYS = 30;
    static final int MAX_SKILLS = 15;
    static final int MAX_CATEGORIES = 10;
    static final int MAX_LOCATIONS = 10;
    static final int MAX_ITEM_LENGTH = 50;
    static final int MAX_AVAILABILITY_WINDOWS = 14;
    static final int MAX_PAGE_SIZE = 50;

    private final AvailablePostRepository postRepository;
    private final UserRepository userRepository;
    private final ProfileService profileService;
    private final MongoTemplate mongoTemplate;

    /**
     * Creates a new active availability post expiring in 30 days.
     */
    public StudentAvailablePostResponse create(String email, AvailablePostRequest req) {
        String studentId = studentId(email);
        Instant now = Instant.now();
        ensureUnderActiveLimit(studentId, now);

        AvailablePost post = new AvailablePost();
        post.setStudentId(studentId);
        applyRequest(post, req);
        post.setStatus(PostStatus.ACTIVE);
        post.setCreatedAt(now);
        post.setUpdatedAt(now);
        post.setExpiresAt(now.plus(POST_LIFETIME_DAYS, ChronoUnit.DAYS));

        return StudentAvailablePostResponse.from(postRepository.save(post), now);
    }

    /**
     * Lists all availability posts owned by the authenticated student with computed expiry status.
     */
    public List<StudentAvailablePostResponse> listMine(String email) {
        String studentId = studentId(email);
        Instant now = Instant.now();
        return postRepository.findByStudentIdOrderByCreatedAtDesc(studentId).stream()
                .map(post -> StudentAvailablePostResponse.from(post, now))
                .toList();
    }

    /**
     * Updates an existing availability post owned by the authenticated student.
     */
    public StudentAvailablePostResponse update(String email, String postId, AvailablePostRequest req) {
        String studentId = studentId(email);
        AvailablePost post = findOwnPost(postId, studentId);
        Instant now = Instant.now();

        applyRequest(post, req);
        post.setUpdatedAt(now);
        return StudentAvailablePostResponse.from(postRepository.save(post), now);
    }

    /**
     * Explicitly closes an availability post owned by the authenticated student.
     */
    public StudentAvailablePostResponse close(String email, String postId) {
        String studentId = studentId(email);
        AvailablePost post = findOwnPost(postId, studentId);
        Instant now = Instant.now();

        post.setStatus(PostStatus.CLOSED);
        post.setUpdatedAt(now);
        return StudentAvailablePostResponse.from(postRepository.save(post), now);
    }

    /**
     * Reopens an availability post, enforcing the active post limit and renewing its 30-day expiry.
     */
    public StudentAvailablePostResponse reopen(String email, String postId) {
        String studentId = studentId(email);
        AvailablePost post = findOwnPost(postId, studentId);
        Instant now = Instant.now();

        boolean alreadyActiveAndUnexpired = post.getStatus() == PostStatus.ACTIVE
                && post.getExpiresAt() != null
                && post.getExpiresAt().isAfter(now);
        if (!alreadyActiveAndUnexpired) {
            ensureUnderActiveLimit(studentId, now);
        }

        post.setStatus(PostStatus.ACTIVE);
        post.setExpiresAt(now.plus(POST_LIFETIME_DAYS, ChronoUnit.DAYS));
        post.setUpdatedAt(now);
        return StudentAvailablePostResponse.from(postRepository.save(post), now);
    }

    /**
     * Deletes an availability post owned by the authenticated student.
     */
    public void delete(String email, String postId) {
        String studentId = studentId(email);
        postRepository.delete(findOwnPost(postId, studentId));
    }

    /**
     * Returns paginated active, unexpired posts filtered by optional criteria using privacy-safe DTOs.
     */
    public PagedResponse<AvailablePostResponse> browseActive(
            String skill,
            String location,
            String category,
            String workMode,
            Double minRate,
            Double maxRate,
            int page,
            int size) {
        validateBrowseParams(minRate, maxRate, page, size);

        Instant now = Instant.now();
        Query query = buildActiveFilterQuery(skill, location, category, workMode, minRate, maxRate, now);

        long total = mongoTemplate.count(query, AvailablePost.class);
        int totalPages = total == 0 ? 0 : (int) Math.ceil((double) total / size);
        if (total == 0) {
            return new PagedResponse<>(List.of(), page, size, 0, 0);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        List<AvailablePost> posts = mongoTemplate.find(query.with(pageable), AvailablePost.class);

        Map<String, Student> studentsById = loadStudentsById(posts);
        List<AvailablePostResponse> content = posts.stream()
                .map(post -> AvailablePostResponse.from(post, studentsById.get(post.getStudentId())))
                .toList();
        return new PagedResponse<>(content, page, size, total, totalPages);
    }

    /**
     * Returns one active, unexpired availability post with limited student fields for job givers.
     */
    public AvailablePostResponse getActiveById(String postId) {
        AvailablePost post = postRepository.findById(postId)
                .orElseThrow(this::notFound);

        Instant now = Instant.now();
        if (post.getStatus() != PostStatus.ACTIVE
                || post.getExpiresAt() == null
                || !post.getExpiresAt().isAfter(now)) {
            throw notFound();
        }

        Student student = userRepository.findById(post.getStudentId())
                .filter(Student.class::isInstance)
                .map(Student.class::cast)
                .orElse(null);
        return AvailablePostResponse.from(post, student);
    }

    /**
     * Marks any active posts whose expiry timestamp has passed as {@link PostStatus#CLOSED}.
     */
    public long closeExpiredPosts() {
        Instant now = Instant.now();
        Query query = new Query(Criteria.where("status").is(PostStatus.ACTIVE)
                .and("expiresAt").lte(now));
        Update update = new Update()
                .set("status", PostStatus.CLOSED)
                .set("updatedAt", now);
        return mongoTemplate.updateMulti(query, update, AvailablePost.class).getModifiedCount();
    }

    private String studentId(String email) {
        return profileService.getStudent(email).getId();
    }

    private AvailablePost findOwnPost(String postId, String studentId) {
        return postRepository.findByIdAndStudentId(postId, studentId)
                .orElseThrow(this::notFound);
    }

    private void ensureUnderActiveLimit(String studentId, Instant now) {
        long activeCount = postRepository.countByStudentIdAndStatusAndExpiresAtAfter(
                studentId, PostStatus.ACTIVE, now);
        if (activeCount >= MAX_ACTIVE_POSTS) {
            throw bad("You can have at most " + MAX_ACTIVE_POSTS + " active availability posts");
        }
    }

    private void applyRequest(AvailablePost post, AvailablePostRequest req) {
        post.setTitle(req.title().trim());
        post.setDescription(req.description() == null || req.description().isBlank()
                ? null
                : req.description().trim());
        post.setSkills(InputSanitizer.cleanList(req.skills(), "skills", MAX_SKILLS, MAX_ITEM_LENGTH));
        post.setPreferredCategories(InputSanitizer.cleanList(
                req.preferredCategories(), "preferredCategories", MAX_CATEGORIES, MAX_ITEM_LENGTH));
        post.setPreferredLocations(InputSanitizer.cleanList(
                req.preferredLocations(), "preferredLocations", MAX_LOCATIONS, MAX_ITEM_LENGTH));

        List<String> modes = InputSanitizer.cleanWorkModes(req.workMode());
        if (modes.isEmpty()) {
            throw bad("At least one valid workMode (ONSITE, REMOTE or HYBRID) is required");
        }
        post.setWorkMode(modes);
        post.setExpectedRate(req.expectedRate());
        post.setRateType(req.rateType());
        post.setAvailableTimes(cleanAvailabilityWindows(req.availableTimes()));
    }

    private List<AvailabilityWindow> cleanAvailabilityWindows(List<AvailabilityWindow> windows) {
        if (windows == null || windows.isEmpty()) {
            return new ArrayList<>();
        }
        if (windows.size() > MAX_AVAILABILITY_WINDOWS) {
            throw bad("You can add at most " + MAX_AVAILABILITY_WINDOWS + " available time windows");
        }

        List<AvailabilityWindow> sorted = new ArrayList<>();
        for (AvailabilityWindow window : windows) {
            if (window == null || window.dayOfWeek() == null
                    || window.startTime() == null || window.endTime() == null) {
                throw bad("Each available time window requires dayOfWeek, startTime and endTime");
            }
            if (!window.startTime().isBefore(window.endTime())) {
                throw bad("Available time startTime must be before endTime");
            }
            sorted.add(window);
        }

        sorted.sort(Comparator.comparing(AvailabilityWindow::dayOfWeek)
                .thenComparing(AvailabilityWindow::startTime)
                .thenComparing(AvailabilityWindow::endTime));

        for (int i = 1; i < sorted.size(); i++) {
            AvailabilityWindow prev = sorted.get(i - 1);
            AvailabilityWindow curr = sorted.get(i);
            if (prev.dayOfWeek() == curr.dayOfWeek() && prev.endTime().isAfter(curr.startTime())) {
                throw bad("Overlapping available times on " + curr.dayOfWeek());
            }
        }
        return sorted;
    }

    private void validateBrowseParams(Double minRate, Double maxRate, int page, int size) {
        if (page < 0) {
            throw bad("page must be 0 or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw bad("size must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (minRate != null && minRate < 0) {
            throw bad("minRate cannot be negative");
        }
        if (maxRate != null && maxRate < 0) {
            throw bad("maxRate cannot be negative");
        }
        if (minRate != null && maxRate != null && minRate > maxRate) {
            throw bad("minRate cannot exceed maxRate");
        }
    }

    private Query buildActiveFilterQuery(
            String skill,
            String location,
            String category,
            String workMode,
            Double minRate,
            Double maxRate,
            Instant now) {
        List<Criteria> criteriaList = new ArrayList<>();
        criteriaList.add(Criteria.where("status").is(PostStatus.ACTIVE));
        criteriaList.add(Criteria.where("expiresAt").gt(now));

        addRegexFilter(criteriaList, "skills", skill);
        addRegexFilter(criteriaList, "preferredLocations", location);
        addRegexFilter(criteriaList, "preferredCategories", category);

        if (workMode != null && !workMode.isBlank()) {
            criteriaList.add(Criteria.where("workMode").is(InputSanitizer.normalizeWorkMode(workMode)));
        }

        if (minRate != null || maxRate != null) {
            Criteria rateCriteria = Criteria.where("expectedRate");
            if (minRate != null) {
                rateCriteria = rateCriteria.gte(minRate);
            }
            if (maxRate != null) {
                rateCriteria = rateCriteria.lte(maxRate);
            }
            criteriaList.add(rateCriteria);
        }

        return new Query(new Criteria().andOperator(criteriaList));
    }

    private void addRegexFilter(List<Criteria> criteriaList, String field, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        Pattern exactCaseInsensitive = Pattern.compile(
                "^" + Pattern.quote(value.trim()) + "$",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        criteriaList.add(Criteria.where(field).regex(exactCaseInsensitive));
    }

    private Map<String, Student> loadStudentsById(List<AvailablePost> posts) {
        Set<String> studentIds = posts.stream()
                .map(AvailablePost::getStudentId)
                .collect(Collectors.toSet());
        Map<String, Student> studentsById = new HashMap<>();
        for (User user : userRepository.findAllById(studentIds)) {
            if (user instanceof Student student) {
                studentsById.put(student.getId(), student);
            }
        }
        return studentsById;
    }

    private ApiException bad(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }

    private ApiException notFound() {
        return new ApiException(HttpStatus.NOT_FOUND, "Availability post not found");
    }
}
