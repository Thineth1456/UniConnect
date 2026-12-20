package edu.uok.controller;

import edu.uok.model.JobApplication;
import edu.uok.model.Role;
import edu.uok.model.Student;
import edu.uok.repository.UserRepository;
import edu.uok.service.JobApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobApplicationControllerTest {

    @Mock
    private JobApplicationService applicationService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private JobApplicationController controller;

    private Student student;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        student = new Student();
        student.setId("student-123");
        student.setEmail("student@example.com");
        student.setRole(Role.STUDENT);

        authentication = new UsernamePasswordAuthenticationToken(
                "student@example.com", null, List.of()
        );
    }

    @Test
    void shouldReturnOwnApplications() {
        JobApplication application = new JobApplication();
        application.setStudentId("student-123");

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(student));

        when(applicationService.getApplicationsByStudent("student-123"))
                .thenReturn(List.of(application));

        List<JobApplication> result =
                controller.myApplications(authentication);

        assertEquals(1, result.size());
        verify(applicationService)
                .getApplicationsByStudent("student-123");
    }

    @Test
    void shouldRejectAnotherStudentsApplication() {
        JobApplication application = new JobApplication();
        application.setStudentId("another-student");

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(student));

        when(applicationService.getApplicationById("app-123"))
                .thenReturn(application);

        assertThrows(
                AccessDeniedException.class,
                () -> controller.getMyApplication(
                        "app-123", authentication
                )
        );
    }

    @Test
    void shouldRejectNonStudentSubmission() {
        student.setRole(Role.EMPLOYER);

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(student));

        var request =
                new JobApplicationController.SubmitApplicationRequest(
                        "vacancy-123", null, null
                );

        assertThrows(
                AccessDeniedException.class,
                () -> controller.submit(request, authentication)
        );

        verifyNoInteractions(applicationService);
    }

    @Test
    void shouldUseAuthenticatedStudentIdWhenSubmitting() {
        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(student));

        JobApplication application = new JobApplication();
        application.setStudentId("student-123");

        when(applicationService.submitApplication(
                "vacancy-123",
                "student-123",
                "https://example.com/cv.pdf",
                "My cover letter"
        )).thenReturn(application);

        var request =
                new JobApplicationController.SubmitApplicationRequest(
                        "vacancy-123",
                        "https://example.com/cv.pdf",
                        "My cover letter"
                );

        var response = controller.submit(request, authentication);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("student-123", response.getBody().getStudentId());

        verify(applicationService).submitApplication(
                "vacancy-123",
                "student-123",
                "https://example.com/cv.pdf",
                "My cover letter"
        );
    }
}
