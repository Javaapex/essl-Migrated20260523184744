package com.example.project.cron;

import com.example.project.controller.AttendanceController;
import com.example.project.service.WeeklyAttendanceReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AttendanceCronPMTest {

    @Mock
    private WeeklyAttendanceReportService weeklyReportService;

    @Mock
    private AttendanceController attendanceController;

    @InjectMocks
    private AttendanceCronPM attendanceCronPM;

    @BeforeEach
    void setUp() {
        // InjectMocks handles initialization
    }

    // ===================== sendDailyEmail tests =====================

    @Test
    void sendDailyEmail_shouldCallAttendanceControllerWithCronSource() throws Exception {
        // Act
        attendanceCronPM.sendDailyEmail();

        // Assert
        verify(attendanceController, times(1))
                .sendAttendanceEmailHtml(null, null, null, "Cron");
    }

    @Test
    void sendDailyEmail_shouldPassNullForFirstThreeParams() throws Exception {
        // Act
        attendanceCronPM.sendDailyEmail();

        // Assert - verify exact arguments
        verify(attendanceController).sendAttendanceEmailHtml(
                isNull(), isNull(), isNull(), eq("Cron")
        );
    }

    @Test
    void sendDailyEmail_shouldNotPropagateException_whenControllerThrows() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Email service unavailable"))
                .when(attendanceController)
                .sendAttendanceEmailHtml(any(), any(), any(), any());

        // Act - should not throw
        attendanceCronPM.sendDailyEmail();

        // Assert - verify the controller was still called
        verify(attendanceController, times(1))
                .sendAttendanceEmailHtml(null, null, null, "Cron");
    }

    @Test
    void sendDailyEmail_shouldNotPropagateException_whenControllerThrowsChecked() throws Exception {
        // Arrange
        doThrow(new IllegalStateException("Unexpected state"))
                .when(attendanceController)
                .sendAttendanceEmailHtml(any(), any(), any(), any());

        // Act - should not throw any exception
        attendanceCronPM.sendDailyEmail();

        // Assert
        verify(attendanceController, times(1))
                .sendAttendanceEmailHtml(null, null, null, "Cron");
    }

    @Test
    void sendDailyEmail_shouldCallControllerExactlyOnce() throws Exception {
        // Act
        attendanceCronPM.sendDailyEmail();

        // Assert
        verify(attendanceController, times(1))
                .sendAttendanceEmailHtml(any(), any(), any(), any());
        verifyNoMoreInteractions(attendanceController);
    }

    // ===================== sendWeeklyEmail tests =====================

    @Test
    void sendWeeklyEmail_shouldCallWeeklyReportServiceToGetWeekStart() {
        // Arrange
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(java.time.DayOfWeek.MONDAY);
        when(weeklyReportService.getWeekStartMonday(any(LocalDate.class))).thenReturn(monday);

        // Act
        attendanceCronPM.sendWeeklyEmail();

        // Assert
        verify(weeklyReportService, times(1)).getWeekStartMonday(any(LocalDate.class));
    }

    @Test
    void sendWeeklyEmail_shouldCallControllerWithPreviousMondayAndCronSource() {
        // Arrange
        LocalDate fixedToday = LocalDate.of(2024, 1, 15); // A Monday
        LocalDate currentMonday = LocalDate.of(2024, 1, 15);
        LocalDate previousMonday = LocalDate.of(2024, 1, 8);

        when(weeklyReportService.getWeekStartMonday(any(LocalDate.class))).thenReturn(currentMonday);

        // Act
        attendanceCronPM.sendWeeklyEmail();

        // Assert - previous Monday should be currentMonday minus 1 week
        verify(attendanceController, times(1))
                .sendWeeklyAttendanceEmailHtml(eq(previousMonday.toString()), eq("Cron"));
    }

    @Test
    void sendWeeklyEmail_shouldComputePreviousMondayCorrectly() {
        // Arrange
        LocalDate currentMonday = LocalDate.of(2024, 3, 11); // A Monday
        LocalDate expectedPreviousMonday = LocalDate.of(2024, 3, 4);

        when(weeklyReportService.getWeekStartMonday(any(LocalDate.class))).thenReturn(currentMonday);

        // Act
        attendanceCronPM.sendWeeklyEmail();

        // Assert
        verify(attendanceController).sendWeeklyAttendanceEmailHtml(
                eq(expectedPreviousMonday.toString()), eq("Cron")
        );
    }

    @Test
    void sendWeeklyEmail_shouldNotPropagateException_whenWeeklyServiceThrows() {
        // Arrange
        when(weeklyReportService.getWeekStartMonday(any(LocalDate.class)))
                .thenThrow(new RuntimeException("Service failure"));