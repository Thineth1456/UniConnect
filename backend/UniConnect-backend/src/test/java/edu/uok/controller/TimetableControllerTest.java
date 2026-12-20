package edu.uok.controller;

import edu.uok.dto.DayAvailability;
import edu.uok.dto.TimeInterval;
import edu.uok.dto.WeeklyAvailability;
import edu.uok.exception.ApiException;
import edu.uok.exception.GlobalExceptionHandler;
import edu.uok.model.SlotType;
import edu.uok.service.AvailabilityService;
import edu.uok.service.TimetableService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TimetableControllerTest {

    @Mock
    private TimetableService timetableService;

    @Mock
    private AvailabilityService availabilityService;

    @InjectMocks
    private TimetableController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        UserDetails principal = User.withUsername("student@uok.ac.lk")
                .password("ignored")
                .roles("STUDENT")
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deleteSlotReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/students/me/timetable/slot-1"))
                .andExpect(status().isNoContent());

        verify(timetableService).delete("student@uok.ac.lk", "slot-1");
    }

    @Test
    void deleteMissingSlotMapsApiExceptionToNotFound() throws Exception {
        doThrow(new ApiException(HttpStatus.NOT_FOUND, "Timetable entry not found"))
                .when(timetableService).delete("student@uok.ac.lk", "missing");

        mockMvc.perform(delete("/api/students/me/timetable/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Timetable entry not found"));
    }

    @Test
    void deleteByTypeReturnsDeletedCount() throws Exception {
        when(timetableService.deleteByType("student@uok.ac.lk", SlotType.LECTURE)).thenReturn(3L);

        mockMvc.perform(delete("/api/students/me/timetable").param("type", "LECTURE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deleted").value(3));
    }

    @Test
    void availabilityPassesIsoDateParams() throws Exception {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 2);
        when(availabilityService.getAvailability("student@uok.ac.lk", from, to))
                .thenReturn(List.of(new DayAvailability(
                        from,
                        from.getDayOfWeek(),
                        List.of(new TimeInterval(LocalTime.of(6, 0), LocalTime.of(22, 0))))));

        mockMvc.perform(get("/api/students/me/availability")
                        .param("from", "2026-12-01")
                        .param("to", "2026-12-02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].date").value("2026-12-01"))
                .andExpect(jsonPath("$[0].freeIntervals[0].start").value("06:00:00"));
    }

    @Test
    void weeklyAvailabilityReturnsDays() throws Exception {
        when(availabilityService.getWeekly("student@uok.ac.lk"))
                .thenReturn(List.of(new WeeklyAvailability(
                        DayOfWeek.MONDAY,
                        List.of(new TimeInterval(LocalTime.of(6, 0), LocalTime.of(22, 0))))));

        mockMvc.perform(get("/api/students/me/availability/weekly"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].dayOfWeek").value("MONDAY"));
    }
}
