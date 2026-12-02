package edu.uok.service;

import edu.uok.dto.AuthResponse;
import edu.uok.dto.StudentSignUpRequest;
import edu.uok.exception.ApiException;
import edu.uok.model.Student;
import edu.uok.repository.UserRepository;
import edu.uok.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private StudentSignUpRequest sampleRequest(String studentId) {
        return new StudentSignUpRequest(
                "Alice",
                "alice@uok.ac.lk",
                "Password123!",
                "Kelaniya",
                studentId,
                "Computing",
                "SE",
                "BSc",
                "2023",
                List.of("Java"),
                List.of("REMOTE"),
                List.of("Backend"),
                100000.0
        );
    }

    @Test
    void signUpStudentRejectsDuplicateStudentId() {
        when(userRepository.existsByEmail("alice@uok.ac.lk")).thenReturn(false);
        when(userRepository.existsByStudentId("CS/2023/001")).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.signUpStudent(sampleRequest("  CS/2023/001  ")));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(userRepository, never()).save(any());
    }

    @Test
    void signUpStudentSavesWhenEmailAndStudentIdAreFree() {
        when(userRepository.existsByEmail("alice@uok.ac.lk")).thenReturn(false);
        when(userRepository.existsByStudentId("CS/2023/001")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("hashed");
        when(jwtService.generateToken(any(Student.class))).thenReturn("jwt-token");
        when(userRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        AuthResponse response = authService.signUpStudent(sampleRequest("  CS/2023/001  "));

        assertEquals("jwt-token", response.token());
        verify(userRepository).save(any(Student.class));
    }
}
