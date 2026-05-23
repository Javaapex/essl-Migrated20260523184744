package com.example.project.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class AttendanceRecordTest {

    private AttendanceRecord record;

    @BeforeEach
    void setUp() {
        record = new AttendanceRecord();
    }

    @Test
    void testSetAndGetUserId() {
        record.setUserId("user123");
        assertEquals("user123", record.getUserId());
    }

    @Test
    void testSetUserIdNull() {
        record.setUserId(null);
        assertNull(record.getUserId());
    }

    @Test
    void testSetUserIdOverwrite() {
        record.setUserId("first");
        record.setUserId("second");
        assertEquals("second", record.getUserId());
    }

    @Test
    void testSetAndGetUserName() {
        record.setUserName("John Doe");
        assertEquals("John Doe", record.getUserName());
    }

    @Test
    void testSetUserNameNull() {
        record.setUserName(null);
        assertNull(record.getUserName());
    }

    @Test
    void testSetUserNameEmpty() {
        record.setUserName("");
        assertEquals("", record.getUserName());
    }

    @Test
    void testSetAndGetDate() {
        LocalDate date = LocalDate.of(2024, 6, 15);
        record.setDate(date);
        assertEquals(LocalDate.of(2024, 6, 15), record.getDate());
    }

    @Test
    void testSetDateNull() {
        record.setDate(null);
        assertNull(record.getDate());
    }

    @Test
    void testSetDateOverwrite() {
        record.setDate(LocalDate.of(2023, 1, 1));
        record.setDate(LocalDate.of(2024, 12, 31));
        assertEquals(LocalDate.of(2024, 12, 31), record.getDate());
    }

    @Test
    void testSetInTimeWithoutOutTime_DurationNotCalculated() {
        LocalDateTime inTime = LocalDateTime.of(2024, 6, 15, 9, 0);
        record.setInTime(inTime);
        assertEquals(inTime, record.getInTime());
        assertNull(record.getDuration());
    }

    @Test
    void testSetOutTimeWithoutInTime_DurationNotCalculated() {
        LocalDateTime outTime = LocalDateTime.of(2024, 6, 15, 17, 0);
        record.setOutTime(outTime);
        assertEquals(outTime, record.getOutTime());
        assertNull(record.getDuration());
    }

    @Test
    void testSetInTimeNull_DurationNotCalculated() {
        record.setInTime(null);
        assertNull(record.getInTime());
        assertNull(record.getDuration());
    }

    @Test
    void testSetOutTimeNull_DurationNotCalculated() {
        record.setOutTime(null);
        assertNull(record.getOutTime());
        assertNull(record.getDuration());
    }

    @Test
    void testDurationCalculated_WhenBothInAndOutTimeSet() {
        LocalDateTime inTime = LocalDateTime.of(2024, 6, 15, 9, 0);
        LocalDateTime outTime = LocalDateTime.of(2024, 6, 15, 15, 30);
        record.setInTime(inTime);
        record.setOutTime(outTime);
        assertEquals("6h 30m", record.getDuration());
    }

    @Test
    void testDurationCalculated_ExactHours() {
        LocalDateTime inTime = LocalDateTime.of(2024, 6, 15, 8, 0);
        LocalDateTime outTime = LocalDateTime.of(2024, 6, 15, 16, 0);
        record.setInTime(inTime);
        record.setOutTime(outTime);
        assertEquals("8h 0m", record.getDuration());
    }

    @Test
    void testDurationCalculated_MinutesOnly() {
        LocalDateTime inTime = LocalDateTime.of(2024, 6, 15, 9, 0);
        LocalDateTime outTime = LocalDateTime.of(2024, 6, 15, 9, 45);
        record.setInTime(inTime);
        record.setOutTime(outTime);
        assertEquals("0h 45m", record.getDuration());
    }

    @Test
    void testDurationCalculated_SixHoursFourMinutes() {
        LocalDateTime inTime = LocalDateTime.of(2024, 6, 15, 9, 0);
        LocalDateTime outTime = LocalDateTime.of(2024, 6, 15, 15, 4);
        record.setInTime(inTime);
        record.setOutTime(outTime);
        assertEquals("6h 4m", record.getDuration());
    }

    @Test
    void testDurationUpdated_WhenOutTimeSetAfterInTime() {
        LocalDateTime inTime = LocalDateTime.of(2024, 6, 15, 9, 0);
        LocalDateTime outTime1 = LocalDateTime.of(2024, 6, 15, 15, 0);
        LocalDateTime outTime2 = LocalDateTime.of(2024, 6, 15, 17, 30);

        record.setInTime(inTime);
        record.setOutTime(outTime1);
        assertEquals("6h 0m", record.getDuration());

        record.setOutTime(outTime2);
        assertEquals("8h 30m", record.getDuration());
    }

    @Test
    void testDurationUpdated_WhenInTimeSetAfterOutTime() {
        LocalDateTime inTime1 = LocalDateTime.of(2