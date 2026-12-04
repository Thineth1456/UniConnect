package edu.uok.service;

import com.mongodb.client.result.UpdateResult;
import edu.uok.dto.AvailablePostRequest;
import edu.uok.dto.AvailablePostResponse;
import edu.uok.dto.PagedResponse;
import edu.uok.dto.StudentAvailablePostResponse;
import edu.uok.exception.ApiException;
import edu.uok.model.AvailabilityWindow;
import edu.uok.model.AvailablePost;
import edu.uok.model.PostStatus;
import edu.uok.model.RateType;
import edu.uok.model.Student;
import edu.uok.repository.AvailablePostRepository;
import edu.uok.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AvailablePostServiceTest {

    @Mock
    private AvailablePostRepository postRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProfileService profileService;

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private AvailablePostService service;

    private Student student;

    @BeforeEach
    void setUp() {
        student = new Student();
        student.setId("student-1");
        student.setName("Kasun Perera");
        student.setEmail("kasun@uok.ac.lk");
        student.setAddress("123 Main St, Kelaniya");
        student.setCvUrl("https://files.example/cv.pdf");
        student.setDegree("BSc Software Engineering");
        student.setFaculty("Computing & Technology");
        student.setOptedOutOfMatching(false);
        lenient().when(profileService.getStudent("kasun@uok.ac.lk")).thenReturn(student);
    }

    private AvailablePostRequest sampleRequest(List<AvailabilityWindow> windows) {
        return new AvailablePostRequest(
                "  Weekend part-time work  ",
                "Available for Java and Excel tasks",
                List.of("Java", "Excel", "java"),
                List.of("Software", "Data entry"),
                List.of("Kelaniya", "Colombo"),
                List.of("onsite", "HYBRID"),
                1500.0,
                RateType.DAILY,
                windows
        );
    }

    @Test
    void createAllowsOptedOutStudentAndSetsActiveWithThirtyDayExpiry() {
        student.setOptedOutOfMatching(true);
        when(postRepository.countByStudentIdAndStatusAndExpiresAtAfter(
                eq("student-1"), eq(PostStatus.ACTIVE), any(Instant.class))).thenReturn(2L);
        when(postRepository.save(any(AvailablePost.class))).thenAnswer(inv -> {
            AvailablePost p = inv.getArgument(0);
            p.setId("post-1");
            return p;
        });

        List<AvailabilityWindow> windows = List.of(
                new AvailabilityWindow(DayOfWeek.SUNDAY, LocalTime.of(8, 0), LocalTime.of(18, 0)),
                new AvailabilityWindow(DayOfWeek.SATURDAY, LocalTime.of(8, 0), LocalTime.of(18, 0))
        );
        StudentAvailablePostResponse res = service.create("kasun@uok.ac.lk", sampleRequest(windows));

        assertEquals("post-1", res.id());
        assertEquals("Weekend part-time work", res.title());
        assertEquals(List.of("Java", "Excel"), res.skills());
        assertEquals(List.of("ONSITE", "HYBRID"), res.workMode());
        assertEquals(PostStatus.ACTIVE, res.status());
        assertFalse(res.expired());
        assertNotNull(res.expiresAt());
        long daysBetween = ChronoUnit.DAYS.between(res.createdAt(), res.expiresAt());
        assertEquals(30, daysBetween);
    }

    @Test
    void createRejectsWhenStudentAlreadyHasThreeActivePosts() {
        when(postRepository.countByStudentIdAndStatusAndExpiresAtAfter(
                eq("student-1"), eq(PostStatus.ACTIVE), any(Instant.class))).thenReturn(3L);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.create("kasun@uok.ac.lk", sampleRequest(List.of())));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void createRejectsOverlappingAvailableTimesOnSameDay() {
        when(postRepository.countByStudentIdAndStatusAndExpiresAtAfter(
                eq("student-1"), eq(PostStatus.ACTIVE), any(Instant.class))).thenReturn(0L);

        List<AvailabilityWindow> overlapping = List.of(
                new AvailabilityWindow(DayOfWeek.SATURDAY, LocalTime.of(8, 0), LocalTime.of(12, 0)),
                new AvailabilityWindow(DayOfWeek.SATURDAY, LocalTime.of(11, 30), LocalTime.of(15, 0))
        );

        ApiException ex = assertThrows(ApiException.class,
                () -> service.create("kasun@uok.ac.lk", sampleRequest(overlapping)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void listMineComputesClosedEffectiveStatusAndExpiredFlagBeforeSchedulerRuns() {
        AvailablePost expiredActive = new AvailablePost();
        expiredActive.setId("post-old");
        expiredActive.setStudentId("student-1");
        expiredActive.setTitle("Old Post");
        expiredActive.setStatus(PostStatus.ACTIVE);
        expiredActive.setCreatedAt(Instant.now().minus(35, ChronoUnit.DAYS));
        expiredActive.setExpiresAt(Instant.now().minus(5, ChronoUnit.DAYS));

        when(postRepository.findByStudentIdOrderByCreatedAtDesc("student-1"))
                .thenReturn(List.of(expiredActive));

        List<StudentAvailablePostResponse> list = service.listMine("kasun@uok.ac.lk");

        assertEquals(1, list.size());
        assertEquals(PostStatus.CLOSED, list.get(0).status());
        assertTrue(list.get(0).expired());
    }

    @Test
    void closeAndReopenWorkExplicitlyAndReopenRenewsExpiry() {
        AvailablePost post = new AvailablePost();
        post.setId("post-1");
        post.setStudentId("student-1");
        post.setStatus(PostStatus.ACTIVE);
        post.setCreatedAt(Instant.now().minus(40, ChronoUnit.DAYS));
        post.setExpiresAt(Instant.now().minus(10, ChronoUnit.DAYS));

        when(postRepository.findByIdAndStudentId("post-1", "student-1")).thenReturn(Optional.of(post));
        when(postRepository.save(any(AvailablePost.class))).thenAnswer(inv -> inv.getArgument(0));
        when(postRepository.countByStudentIdAndStatusAndExpiresAtAfter(
                eq("student-1"), eq(PostStatus.ACTIVE), any(Instant.class))).thenReturn(1L);

        StudentAvailablePostResponse closed = service.close("kasun@uok.ac.lk", "post-1");
        assertEquals(PostStatus.CLOSED, closed.status());

        StudentAvailablePostResponse reopened = service.reopen("kasun@uok.ac.lk", "post-1");
        assertEquals(PostStatus.ACTIVE, reopened.status());
        assertFalse(reopened.expired());
        assertTrue(reopened.expiresAt().isAfter(Instant.now().plus(29, ChronoUnit.DAYS)));
    }

    @Test
    void updateThrowsNotFoundWhenPostNotOwned() {
        when(postRepository.findByIdAndStudentId("other-post", "student-1")).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class,
                () -> service.update("kasun@uok.ac.lk", "other-post", sampleRequest(List.of())));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void browseActiveEscapesRegexFiltersAndReturnsLimitedStudentFields() {
        AvailablePost post = new AvailablePost();
        post.setId("post-1");
        post.setStudentId("student-1");
        post.setTitle("Weekend Java Help");
        post.setSkills(List.of("Java"));
        post.setPreferredLocations(List.of("Colombo"));
        post.setWorkMode(List.of("ONSITE"));
        post.setExpectedRate(1500.0);
        post.setRateType(RateType.DAILY);
        post.setStatus(PostStatus.ACTIVE);
        post.setCreatedAt(Instant.now());
        post.setExpiresAt(Instant.now().plus(10, ChronoUnit.DAYS));

        when(mongoTemplate.count(any(Query.class), eq(AvailablePost.class))).thenReturn(1L);
        when(mongoTemplate.find(any(Query.class), eq(AvailablePost.class))).thenReturn(List.of(post));
        when(userRepository.findAllById(any())).thenReturn(List.of(student));

        PagedResponse<AvailablePostResponse> page = service.browseActive(
                ".*", "Colombo", null, "onsite", 1000.0, null, 0, 20);

        ArgumentCaptor<Query> queryCaptor = ArgumentCaptor.forClass(Query.class);
        verify(mongoTemplate).count(queryCaptor.capture(), eq(AvailablePost.class));
        String serializedQuery = queryCaptor.getValue().getQueryObject().toString();
        assertTrue(serializedQuery.contains("\\Q.*\\E"), "Regex filter must quote special characters: " + serializedQuery);
        assertTrue(serializedQuery.contains("ONSITE"));

        assertEquals(1, page.totalElements());
        AvailablePostResponse item = page.content().get(0);
        assertEquals("Kasun Perera", item.studentName());
        assertEquals("BSc Software Engineering", item.degree());
        assertEquals("Computing & Technology", item.faculty());
    }

    @Test
    void browseActiveRejectsInvalidPageSizeAndWorkMode() {
        ApiException invalidSize = assertThrows(ApiException.class,
                () -> service.browseActive(null, null, null, null, null, null, 0, 51));
        assertEquals(HttpStatus.BAD_REQUEST, invalidSize.getStatus());

        ApiException invalidMode = assertThrows(ApiException.class,
                () -> service.browseActive(null, null, null, "CONTRACT", null, null, 0, 20));
        assertEquals(HttpStatus.BAD_REQUEST, invalidMode.getStatus());
    }

    @Test
    void getActiveByIdHidesClosedOrExpiredPosts() {
        AvailablePost expired = new AvailablePost();
        expired.setId("post-exp");
        expired.setStudentId("student-1");
        expired.setStatus(PostStatus.ACTIVE);
        expired.setExpiresAt(Instant.now().minus(1, ChronoUnit.HOURS));
        when(postRepository.findById("post-exp")).thenReturn(Optional.of(expired));

        ApiException ex = assertThrows(ApiException.class, () -> service.getActiveById("post-exp"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void closeExpiredPostsRunsBulkUpdate() {
        when(mongoTemplate.updateMulti(any(Query.class), any(Update.class), eq(AvailablePost.class)))
                .thenReturn(UpdateResult.acknowledged(2L, 2L, null));

        long updated = service.closeExpiredPosts();
        assertEquals(2L, updated);
    }
}
