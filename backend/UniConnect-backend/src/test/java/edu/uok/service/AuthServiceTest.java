package edu.uok.service;

import edu.uok.dto.AuthResponse;
import edu.uok.dto.StudentSignUpRequest;
import edu.uok.exception.ApiException;
import edu.uok.dto.SignInRequest;
import edu.uok.dto.StudentSignUpRequest;
import edu.uok.model.AccountStatus;
import edu.uok.model.Student;
import edu.uok.repository.StudentRepository;
import edu.uok.repository.UserRepository;
import edu.uok.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldCreateNotificationAfterStudentSignup() {
        when(userRepository.existsByEmail("student@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashed-password");
        when(userRepository.save(any(Student.class))).thenAnswer(invocation -> {
            Student student = invocation.getArgument(0);
            student.setId("student-123");
            return student;
        });
        when(jwtService.generateToken(any(Student.class))).thenReturn("token");

        StudentSignUpRequest request = new StudentSignUpRequest(
                "Student",
                "student@example.com",
                "password123",
                null,
                "S123",
                "Engineering",
                "Computer Science",
                "BSc",
                "2026",
                null,
                null,
                null,
                null);

        assertEquals("token", authService.signUpStudent(request).token());

        verify(notificationService).createNotification(
                eq("student-123"),
                eq("Welcome to UniConnect"),
                eq("Your student account has been created successfully."),
                eq(false));
    }

    @Test
    void shouldNotCreateNotificationAfterSuccessfulSignIn() {
        Student student = new Student();
        student.setId("student-123");
        student.setEmail("student@example.com");
        student.setPasswordHash("hashed-password");
        student.setStatus(AccountStatus.ACTIVE);

        when(userRepository.findByEmail("student@example.com")).thenReturn(Optional.of(student));
        when(passwordEncoder.matches("password123", "hashed-password")).thenReturn(true);
        when(jwtService.generateToken(student)).thenReturn("token");

        assertEquals(
                "token",
                authService.signIn(new SignInRequest("student@example.com", "password123")).token());

        verify(notificationService, never()).createNotification(any(), any(), any(), anyBoolean());
    }
}
