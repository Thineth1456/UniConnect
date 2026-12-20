package edu.uok.controller;

import edu.uok.service.EmployerVacancyService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import static org.mockito.Mockito.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployerVacancyController.class)
@Import(edu.uok.config.SecurityConfig.class)
class EmployerVacancyHttpSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployerVacancyService employerVacancyService;

    @MockitoBean
    private edu.uok.security.JwtAuthenticationFilter jwtAuthenticationFilter;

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
    void unauthenticatedUserCannotSaveDraft() throws Exception {
        mockMvc.perform(post("/api/employer/vacancies/drafts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCannotSaveEmployerDraft() throws Exception {
        mockMvc.perform(post("/api/employer/vacancies/drafts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticatedUserCannotViewEmployerVacancies()
            throws Exception {

        mockMvc.perform(
                org.springframework.test.web.servlet.request
                        .MockMvcRequestBuilders
                        .get("/api/employer/vacancies")
        ).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCannotDeleteEmployerDraft()
            throws Exception {

        mockMvc.perform(
                org.springframework.test.web.servlet.request
                        .MockMvcRequestBuilders
                        .delete("/api/employer/vacancies/vacancy-1/draft")
        ).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYER")
    void employerCanViewVacanciesThroughApi()
            throws Exception {

        org.mockito.Mockito.when(
                employerVacancyService.getMyVacancies(
                        org.mockito.ArgumentMatchers.any(
                                org.springframework.security.core.Authentication.class
                        )
                )
        ).thenReturn(java.util.List.of());

        mockMvc.perform(
                org.springframework.test.web.servlet.request
                        .MockMvcRequestBuilders
                        .get("/api/employer/vacancies")
        ).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "EMPLOYER")
    void employerCanDeleteDraftThroughApi()
            throws Exception {

        mockMvc.perform(
                org.springframework.test.web.servlet.request
                        .MockMvcRequestBuilders
                        .delete("/api/employer/vacancies/vacancy-1/draft")
        ).andExpect(status().isNoContent());

        org.mockito.Mockito.verify(employerVacancyService)
                .deleteMyDraft(
                        org.mockito.ArgumentMatchers.eq("vacancy-1"),
                        org.mockito.ArgumentMatchers.any(
                                org.springframework.security.core.Authentication.class
                        )
                );
    }

    @Test
    @WithMockUser(roles = "EMPLOYER")
    void employerCanViewOwnVacancyThroughApi() throws Exception {
        var vacancy = new edu.uok.model.Vacancy();
        vacancy.setId("vacancy-1");
        vacancy.setStatus("DRAFT");

        when(employerVacancyService.getMyVacancy(
                eq("vacancy-1"),
                any(org.springframework.security.core.Authentication.class)
        )).thenReturn(vacancy);

        mockMvc.perform(
                org.springframework.test.web.servlet.request
                        .MockMvcRequestBuilders
                        .get("/api/employer/vacancies/vacancy-1")
        ).andExpect(status().isOk());

        verify(employerVacancyService).getMyVacancy(
                eq("vacancy-1"),
                any(org.springframework.security.core.Authentication.class)
        );
    }

    @Test
    @WithMockUser(roles = "EMPLOYER")
    void employerCanUpdateDraftThroughApi() throws Exception {
        var vacancy = new edu.uok.model.Vacancy();
        vacancy.setId("vacancy-1");
        vacancy.setStatus("DRAFT");

        when(employerVacancyService.updateMyDraft(
                eq("vacancy-1"),
                any(edu.uok.dto.EmployerVacancyRequest.class),
                any(org.springframework.security.core.Authentication.class)
        )).thenReturn(vacancy);

        mockMvc.perform(
                org.springframework.test.web.servlet.request
                        .MockMvcRequestBuilders
                        .put("/api/employer/vacancies/vacancy-1/draft")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated Internship\"}")
        ).andExpect(status().isOk());

        verify(employerVacancyService).updateMyDraft(
                eq("vacancy-1"),
                any(edu.uok.dto.EmployerVacancyRequest.class),
                any(org.springframework.security.core.Authentication.class)
        );
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void studentCannotUpdateEmployerDraftThroughApi() throws Exception {
        mockMvc.perform(
                org.springframework.test.web.servlet.request
                        .MockMvcRequestBuilders
                        .put("/api/employer/vacancies/vacancy-1/draft")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Unauthorized Update\"}")
        ).andExpect(status().isForbidden());

        verify(employerVacancyService, never()).updateMyDraft(
                anyString(),
                any(edu.uok.dto.EmployerVacancyRequest.class),
                any(org.springframework.security.core.Authentication.class)
        );
    }

    @Test
    @WithMockUser(roles = "EMPLOYER")
    void employerCanSaveDraftThroughApi() throws Exception {
        var vacancy = new edu.uok.model.Vacancy();
        vacancy.setId("vacancy-1");
        vacancy.setStatus("DRAFT");

        when(employerVacancyService.saveDraft(
                any(edu.uok.dto.EmployerVacancyRequest.class),
                any(org.springframework.security.core.Authentication.class)
        )).thenReturn(vacancy);

        mockMvc.perform(
                post("/api/employer/vacancies/drafts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Software Engineering Intern\"}")
        ).andExpect(status().isCreated());

        verify(employerVacancyService).saveDraft(
                any(edu.uok.dto.EmployerVacancyRequest.class),
                any(org.springframework.security.core.Authentication.class)
        );
    }

    @Test
    @WithMockUser(roles = "EMPLOYER")
    void employerCanPublishDraftThroughApi() throws Exception {
        var vacancy = new edu.uok.model.Vacancy();
        vacancy.setId("vacancy-1");
        vacancy.setStatus("PENDING_APPROVAL");

        when(employerVacancyService.publishDraft(
                eq("vacancy-1"),
                any(org.springframework.security.core.Authentication.class)
        )).thenReturn(vacancy);

        mockMvc.perform(
                post("/api/employer/vacancies/vacancy-1/publish")
        ).andExpect(status().isOk());

        verify(employerVacancyService).publishDraft(
                eq("vacancy-1"),
                any(org.springframework.security.core.Authentication.class)
        );
    }
}