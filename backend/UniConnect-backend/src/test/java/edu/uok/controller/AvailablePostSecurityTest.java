package edu.uok.controller;

import edu.uok.config.SecurityConfig;
import edu.uok.dto.AvailablePostResponse;
import edu.uok.dto.PagedResponse;
import edu.uok.dto.StudentAvailablePostResponse;
import edu.uok.exception.GlobalExceptionHandler;
import edu.uok.model.PostStatus;
import edu.uok.model.RateType;
import edu.uok.security.CustomUserDetailsService;
import edu.uok.security.JwtAuthenticationFilter;
import edu.uok.security.JwtService;
import edu.uok.service.AvailablePostService;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AvailablePostController.class)
@EnableWebSecurity
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, GlobalExceptionHandler.class})
class AvailablePostSecurityTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    @Qualifier("springSecurityFilterChain")
    private Filter springSecurityFilterChain;

    private MockMvc mockMvc;

    @MockitoBean
    private AvailablePostService availablePostService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @BeforeEach
    void setUpTokens() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(springSecurityFilterChain)
                .build();
        UserDetails student = User.withUsername("student@uok.ac.lk")
                .password("ignored")
                .roles("STUDENT")
                .build();
        UserDetails employer = User.withUsername("employer@company.lk")
                .password("ignored")
                .roles("EMPLOYER")
                .build();

        when(jwtService.isTokenValid("student-token")).thenReturn(true);
        when(jwtService.extractEmail("student-token")).thenReturn("student@uok.ac.lk");
        when(customUserDetailsService.loadUserByUsername("student@uok.ac.lk")).thenReturn(student);

        when(jwtService.isTokenValid("employer-token")).thenReturn(true);
        when(jwtService.extractEmail("employer-token")).thenReturn("employer@company.lk");
        when(customUserDetailsService.loadUserByUsername("employer@company.lk")).thenReturn(employer);
    }

    @Test
    void unauthenticatedRequestsReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/api/available-posts"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void employerCannotCreatePost() throws Exception {
        String body = """
                {
                  "title": "Weekend work",
                  "workMode": ["ONSITE"],
                  "expectedRate": 1500,
                  "rateType": "DAILY"
                }
                """;

        mockMvc.perform(post("/api/available-posts")
                        .header("Authorization", "Bearer employer-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void studentCannotBrowseOrViewJobGiverEndpoints() throws Exception {
        mockMvc.perform(get("/api/available-posts")
                        .header("Authorization", "Bearer student-token"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/available-posts/post-1")
                        .header("Authorization", "Bearer student-token"))
                .andExpect(status().isForbidden());
    }

    @Test
    void studentCanCreateAndReopenPost() throws Exception {
        StudentAvailablePostResponse created = new StudentAvailablePostResponse(
                "post-1", "student-1", "Weekend work", null,
                List.of("Java"), List.of(), List.of("Kelaniya"), List.of("ONSITE"),
                1500.0, RateType.DAILY, List.of(), PostStatus.ACTIVE, false,
                Instant.now(), Instant.now(), Instant.now().plusSeconds(3600));
        when(availablePostService.create(eq("student@uok.ac.lk"), any())).thenReturn(created);
        when(availablePostService.reopen("student@uok.ac.lk", "post-1")).thenReturn(created);

        String body = """
                {
                  "title": "Weekend work",
                  "skills": ["Java"],
                  "preferredLocations": ["Kelaniya"],
                  "workMode": ["ONSITE"],
                  "expectedRate": 1500,
                  "rateType": "DAILY"
                }
                """;

        mockMvc.perform(post("/api/available-posts")
                        .header("Authorization", "Bearer student-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("post-1"));

        mockMvc.perform(patch("/api/available-posts/post-1/reopen")
                        .header("Authorization", "Bearer student-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void employerCanBrowseActivePostsWithPagination() throws Exception {
        AvailablePostResponse item = new AvailablePostResponse(
                "post-1", "Weekend work", null, List.of("Java"), List.of(),
                List.of("Colombo"), List.of("ONSITE"), 1500.0, RateType.DAILY,
                List.of(), PostStatus.ACTIVE, Instant.now(), Instant.now().plusSeconds(3600),
                "Kasun", "BSc SE", "Computing");
        when(availablePostService.browseActive("java", "colombo", null, "ONSITE", 1000.0, null, 0, 10))
                .thenReturn(new PagedResponse<>(List.of(item), 0, 10, 1, 1));

        mockMvc.perform(get("/api/available-posts")
                        .header("Authorization", "Bearer employer-token")
                        .param("skill", "java")
                        .param("location", "colombo")
                        .param("workMode", "ONSITE")
                        .param("minRate", "1000")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].studentName").value("Kasun"))
                .andExpect(jsonPath("$.content[0].studentId").doesNotExist())
                .andExpect(jsonPath("$.totalElements").value(1));
    }
}
