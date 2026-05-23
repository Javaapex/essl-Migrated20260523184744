package com.example.project.service;

import com.example.project.model.AttendanceRecord;
import com.example.project.model.AttendanceSoapData;
import com.example.project.soap.SoapClient;
import com.example.project.soap.SoapParser;
import jakarta.xml.soap.SOAPMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WeeklyAttendanceReportServiceTest {

    @Mock
    private AttendanceService attendanceService;

    @Mock
    private SoapClient soapClient;

    @Mock
    private EmailService emailService;

    @Mock
    private SOAPMessage soapMessage;

    private WeeklyAttendanceReportService service;

    @BeforeEach
    void setUp() {
        service = new WeeklyAttendanceReportService(attendanceService, soapClient, emailService);
    }

    // -----------------------------------------------------------------------
    // buildWeeklyReportHtml – empty records
    // -----------------------------------------------------------------------

    @Test
    void buildWeeklyReportHtml_emptyRecords_returnsHtmlWithZeroEmployees() throws Exception {
        LocalDate monday = LocalDate.of(2024, 1, 1);
        LocalDate sunday = LocalDate.of(2024, 1, 7);

        when(soapClient.callSoap(monday.toString(), sunday.toString())).thenReturn(soapMessage);

        try (MockedStatic<SoapParser> parserMock = mockStatic(SoapParser.class)) {
            parserMock.when(() -> SoapParser.parse(soapMessage)).thenReturn(Collections.emptyList());
            when(attendanceService.processSoapData(Collections.emptyList())).thenReturn(Collections.emptyList());

            String html = service.buildWeeklyReportHtml(monday, sunday);

            assertNotNull(html);
            assertTrue(html.contains("Total Employees: 0"));
            assertTrue(html.contains("Dear Team"));
            assertTrue(html.contains("01/01/2024 - 07/01/2024"));
            assertTrue(html.contains("Weekly Attendance Report"));
        }
    }

    @Test
    void buildWeeklyReportHtml_containsTableStructure() throws Exception {
        LocalDate monday = LocalDate.of(2024, 1, 1);
        LocalDate sunday = LocalDate.of(2024, 1, 7);

        when(soapClient.callSoap(monday.toString(), sunday.toString())).thenReturn(soapMessage);

        try (MockedStatic<SoapParser> parserMock = mockStatic(SoapParser.class)) {
            parserMock.when(() -> SoapParser.parse(soapMessage)).thenReturn(Collections.emptyList());
            when(attendanceService.processSoapData(anyList())).thenReturn(Collections.emptyList());

            String html = service.buildWeeklyReportHtml(monday, sunday);

            assertTrue(html.contains("<table"));
            assertTrue(html.contains("</table>"));
            assertTrue(html.contains("<th"));
            assertTrue(html.contains("Total Hours"));
            assertTrue(html.contains("ID"));
            assertTrue(html.contains("Name"));
        }
    }

    @Test
    void buildWeeklyReportHtml_containsSummaryLegend() throws Exception {
        LocalDate monday = LocalDate.of(2024, 1, 1);
        LocalDate sunday = LocalDate.of(2024, 1, 7);

        when(soapClient.callSoap(monday.toString(), sunday.toString())).thenReturn(soapMessage);

        try (MockedStatic<SoapParser> parserMock = mockStatic(SoapParser.class)) {
            parserMock.when(() -> SoapParser.parse(soapMessage)).thenReturn(Collections.emptyList());
            when(attendanceService.processSoapData(anyList())).thenReturn(Collections.emptyList());

            String html = service.buildWeeklyReportHtml(monday, sunday);

            assertTrue(html.contains("Less than 25 hrs"));
            assertTrue(html.contains("between 25 to 35 hrs"));
            assertTrue(html.contains("Worked on weekend"));
            assertTrue(html.contains("automated scheduled email"));
        }
    }

    // -----------------------------------------------------------------------
    // buildWeeklyReportHtml – single user with low hours (red)
    // -----------------------------------------------------------------------

    @Test
    void buildWeeklyReportHtml_userWithLessThan25Hours_showsRedBackground() throws Exception {
        LocalDate monday = LocalDate.of(2024, 1, 1);
        LocalDate sunday = LocalDate.of(2024, 1, 7);

        AttendanceRecord rec = new AttendanceRecord();
        rec.setUserId("1");
        rec.setUserName("Alice");
        rec.setDate(monday);
        rec.setDuration("4hr 0m"); // 4 hours per day

        when(soapClient.callSoap(monday.toString(), sunday.toString())).thenReturn(soapMessage);

        try (MockedStatic<SoapParser> parserMock = mockStatic(SoapParser.class)) {
            parserMock.when(() -> SoapParser.parse(soapMessage)).thenReturn(Collections.emptyList());
            when(attendance