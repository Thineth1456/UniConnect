package edu.uok.controller;

import edu.uok.config.SecurityConfig;
import edu.uok.model.Vacancy;
import edu.uok.security.JwtAuthenticationFilter;
import edu.uok.service.AdminVacancyService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminVacancyController.class)
@Import(SecurityConfig.class)
class AdminVacancyHttpSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminVacancyService adminVacancyService;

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
    void unauthenticatedUserCannotViewPendingVacancies() throws Exception {
        mockMvc.perform(get("/api/admin/vacancies/pending"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCannotViewPendingVacancies() throws Exception {
        mockMvc.perform(get("/api/admin/vacancies/pending"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYER")
    void employerCannotApproveVacancy() throws Exception {
        mockMvc.perform(post("/api/admin/vacancies/vacancy-1/approve"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYER")
    void employerCannotRejectVacancy() throws Exception {
        mockMvc.perform(post("/api/admin/vacancies/vacancy-1/reject"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanViewPendingVacancies() throws Exception {
        when(adminVacancyService.getPendingVacancies())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/admin/vacancies/pending"))
                .andExpect(status().isOk());

        verify(adminVacancyService).getPendingVacancies();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanApproveVacancy() throws Exception {
        Vacancy vacancy = new Vacancy();
        vacancy.setId("vacancy-1");
        vacancy.setStatus("APPROVED");

        when(adminVacancyService.approveVacancy("vacancy-1"))
                .thenReturn(vacancy);

        mockMvc.perform(post("/api/admin/vacancies/vacancy-1/approve"))
                .andExpect(status().isOk());

        verify(adminVacancyService).approveVacancy("vacancy-1");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanRejectVacancy() throws Exception {
        Vacancy vacancy = new Vacancy();
        vacancy.setId("vacancy-1");
        vacancy.setStatus("REJECTED");

        when(adminVacancyService.rejectVacancy("vacancy-1"))
                .thenReturn(vacancy);

        mockMvc.perform(post("/api/admin/vacancies/vacancy-1/reject"))
                .andExpect(status().isOk());

        verify(adminVacancyService).rejectVacancy("vacancy-1");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void missingVacancyReturns404() throws Exception {
        when(adminVacancyService.approveVacancy("missing"))
                .thenThrow(new java.util.NoSuchElementException(
                        "Vacancy not found"));

        mockMvc.perform(post("/api/admin/vacancies/missing/approve"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void alreadyApprovedVacancyReturns409() throws Exception {
        when(adminVacancyService.approveVacancy("vacancy-1"))
                .thenThrow(new IllegalStateException(
                        "Only pending vacancies can be reviewed"));

        mockMvc.perform(post("/api/admin/vacancies/vacancy-1/approve"))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void invalidVacancyIdReturns400() throws Exception {
        when(adminVacancyService.rejectVacancy("invalid"))
                .thenThrow(new IllegalArgumentException(
                        "Invalid Vacancy ID"));

        mockMvc.perform(post("/api/admin/vacancies/invalid/reject"))
                .andExpect(status().isBadRequest());
    }
}