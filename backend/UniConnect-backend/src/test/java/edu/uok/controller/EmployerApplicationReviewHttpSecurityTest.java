package edu.uok.controller;

import edu.uok.config.SecurityConfig;
import edu.uok.model.ApplicationStatus;
import edu.uok.model.JobApplication;
import edu.uok.security.JwtAuthenticationFilter;
import edu.uok.service.EmployerApplicationReviewService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployerApplicationReviewController.class)
@Import(SecurityConfig.class)
class EmployerApplicationReviewHttpSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployerApplicationReviewService reviewService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void passThroughJwtFilter() throws Exception {
        doAnswer(invocation -> {
            ServletRequest request = invocation.getArgument(0);
            ServletResponse response = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);

            chain.doFilter(request, response);
            return null;
        }).when(jwtAuthenticationFilter).doFilter(
                any(ServletRequest.class),
                any(ServletResponse.class),
                any(FilterChain.class)
        );
    }

    @Test
    void unauthenticatedUserCannotViewApplications() throws Exception {
        mockMvc.perform(
                get("/api/employer/applications/vacancy/vacancy-1")
        ).andExpect(status().isUnauthorized());

        verifyNoInteractions(reviewService);
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCannotViewEmployerApplications() throws Exception {
        mockMvc.perform(
                get("/api/employer/applications/vacancy/vacancy-1")
        ).andExpect(status().isForbidden());

        verifyNoInteractions(reviewService);
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCannotUpdateApplicationStatus() throws Exception {
        mockMvc.perform(
                patch("/api/employer/applications/app-1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"UNDER_REVIEW\"}")
        ).andExpect(status().isForbidden());

        verifyNoInteractions(reviewService);
    }

    @Test
    @WithMockUser(roles = "EMPLOYER")
    void employerCanViewApplications() throws Exception {
        when(reviewService.getApplicationsForMyVacancy(
                eq("vacancy-1"), any(Authentication.class)
        )).thenReturn(List.of());

        mockMvc.perform(
                get("/api/employer/applications/vacancy/vacancy-1")
        ).andExpect(status().isOk());

        verify(reviewService).getApplicationsForMyVacancy(
                eq("vacancy-1"), any(Authentication.class)
        );
    }

    @Test
    @WithMockUser(roles = "EMPLOYER")
    void employerCanUpdateApplicationStatus() throws Exception {
        JobApplication application = new JobApplication();
        application.setId("app-1");
        application.setStatus("UNDER_REVIEW");

        when(reviewService.reviewApplication(
                eq("app-1"),
                eq(ApplicationStatus.UNDER_REVIEW),
                any(Authentication.class)
        )).thenReturn(application);

        mockMvc.perform(
                patch("/api/employer/applications/app-1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"UNDER_REVIEW\"}")
        ).andExpect(status().isOk());

        verify(reviewService).reviewApplication(
                eq("app-1"),
                eq(ApplicationStatus.UNDER_REVIEW),
                any(Authentication.class)
        );
    }

    @Test
    @WithMockUser(roles = "EMPLOYER")
    void missingApplicationStatusReturns400() throws Exception {
        mockMvc.perform(
                patch("/api/employer/applications/app-1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")
        ).andExpect(status().isBadRequest());

        verifyNoInteractions(reviewService);
    }

    @Test
    @WithMockUser(roles = "EMPLOYER")
    void invalidStatusTransitionReturns409() throws Exception {
        when(reviewService.reviewApplication(
                eq("app-1"),
                eq(ApplicationStatus.HIRED),
                any(Authentication.class)
        )).thenThrow(new IllegalStateException(
                "Invalid application status transition"
        ));

        mockMvc.perform(
                patch("/api/employer/applications/app-1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"HIRED\"}")
        ).andExpect(status().isConflict());
    }
}