package edu.uok.controller;

import edu.uok.config.SecurityConfig;
import edu.uok.model.Role;
import edu.uok.model.Student;
import edu.uok.repository.UserRepository;
import edu.uok.security.CustomUserDetailsService;
import edu.uok.security.JwtService;
import edu.uok.service.JobApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JobApplicationController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class JobApplicationHttpSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JobApplicationService applicationService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {
        mockMvc.perform(get("/api/applications/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "employer@example.com", roles = "EMPLOYER")
    void shouldRejectEmployerRequest() throws Exception {
        mockMvc.perform(get("/api/applications/me"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "student@example.com", roles = "STUDENT")
    void shouldAllowStudentToViewOwnApplications() throws Exception {
        Student student = new Student();
        student.setId("student-123");
        student.setEmail("student@example.com");
        student.setRole(Role.STUDENT);

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(student));

        when(applicationService.getApplicationsByStudent("student-123"))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/applications/me"))
                .andExpect(status().isOk());
    }
}
