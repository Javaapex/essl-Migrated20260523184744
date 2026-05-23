# Test Plan: Migrated Java Spring Boot Attendance Project

---

## 1. Unit Test Inventory

### 1.1 `ProjectApplication`

| Method | Assert |
|---|---|
| `main(String[] args)` | Application context loads without exceptions |
| Spring context initialization | `@EnableScheduling` bean is registered; scheduling infrastructure is present |

```java
@SpringBootTest
class ProjectApplicationTest {
    @Test
    void contextLoads() { }

    @Test
    void schedulingIsEnabled() {
        // Assert ScheduledTaskHolder bean exists in context
    }
}
```

---

### 1.2 `AttendanceController`

| Method | Assert |
|---|---|
| `buildSummary(1, "Manual")` | Returns `"1 Employee (Manual)"` |
| `buildSummary(5, "Manual")` | Returns `"5 Employees (Manual)"` |
| `buildSummary(0, "Auto")` | Returns `"0 Employees"` (non-manual path) |
| `buildSummary(1, "AUTO")` | Case-insensitive source check works correctly |
| `sendAttendanceEmailHtml(null, null, null, "Cron")` | Calls `emailService.send*` once; returns `200 OK` |
| `sendAttendanceEmailHtml(date, date, empId, "Manual")` | Validates date range; calls `attendanceService` with correct params |
| SOAP error path | Returns `500` or appropriate error response when `SoapClient` throws |
| Empty attendance result | Returns `200` with empty/zero summary body |

```java
@ExtendWith(MockitoExtension.class)
class AttendanceControllerTest {

    @Mock AttendanceService attendanceService;
    @Mock SoapClient soapClient;
    @Mock EmailService emailService;
    @Mock WeeklyAttendanceReportService weeklyReportService;
    @Mock AttendanceReportLogService reportLogService;

    @InjectMocks AttendanceController controller;

    @Test
    void buildSummary_singular_manual() { /* assert "1 Employee (Manual)" */ }

    @Test
    void buildSummary_plural_manual() { /* assert "5 Employees (Manual)" */ }

    @Test
    void buildSummary_nonManualSource_noLabel() { /* assert no "(Manual)" suffix */ }

    @Test
    void sendEmail_cronSource_invokesEmailService() { /* verify emailService called once */ }
}
```

---

### 1.3 `AttendanceCronPM`

| Method | Assert |
|---|---|
| `sendDailyEmail()` | Calls `attendanceController.sendAttendanceEmailHtml(null, null, null, "Cron")` exactly once |
| `sendDailyEmail()` on exception | Exception is caught; does **not** propagate; error is logged |
| Cron expression `"0 0 21 * * *"` | Annotation is present and parseable by Spring's cron parser |

```java
@ExtendWith(MockitoExtension.class)
class AttendanceCronPMTest {

    @Mock WeeklyAttendanceReportService weeklyReportService;
    @Mock AttendanceController attendanceController;

    @InjectMocks AttendanceCronPM cron;

    @Test
    void sendDailyEmail_delegatesToController() {
        cron.sendDailyEmail();
        verify(attendanceController).sendAttendanceEmailHtml(null, null, null, "Cron");
    }

    @Test
    void sendDailyEmail_exceptionIsSuppressed() {
        doThrow(new RuntimeException("SOAP failure"))
            .when(attendanceController).sendAttendanceEmailHtml(any(), any(), any(), any());
        assertDoesNotThrow(() -> cron.sendDailyEmail());
    }

    @Test
    void cronAnnotation_isCorrectExpression() {
        var method = AttendanceCronPM.class.getMethod("sendDailyEmail");
        var scheduled = method.getAnnotation(Scheduled.class);
        assertEquals("0 0 21 * * *", scheduled.cron());
    }
}
```

---

### 1.4 Supporting Classes (Inferred)

| Class | Key Assertions |
|---|---|
| `AttendanceService` | Returns correct `List<AttendanceRecord>` for a given date range; handles empty result |
| `SoapClient` | Sends well-formed SOAP request; parses `SOAPMessage` response without NPE |
| `SoapParser` | Correctly maps `AttendanceSoapData` fields from XML nodes |
| `EmailService` | Constructs HTML body; does not throw on null attendance list |
| `WeeklyAttendanceReportService` | Aggregates records by week correctly; boundary dates (Mon/Sun) handled |
| `AttendanceReportLogService` | Persists `AttendanceReportLog`; duplicate log entries are handled |
| `AttendanceRecord` (model) | Getters/setters; `equals`/`hashCode` if used in collections |

---

## 2. Automated Test Plan

### 2.1 Integration Tests

```
Framework: Spring Boot Test + MockMvc + H2 (in-memory) or Testcontainers (PostgreSQL/MySQL)
```

| Test ID | Endpoint / Flow | Assertions |
|---|---|---|
| `IT-01` | `POST /api/attendance` (manual trigger) | HTTP 200; DB record created; email mock called |
| `IT-02` | `GET /api/attendance?from=&to=` | HTTP 200; JSON array returned; correct date filtering |
| `IT-03` | `GET /api/attendance` with no params | HTTP 200 or 400 depending on contract; no NPE |
| `IT-04` | SOAP client mock → controller flow | `AttendanceSoapData` correctly persisted via `AttendanceService` |
| `IT-05` | Report log persistence |