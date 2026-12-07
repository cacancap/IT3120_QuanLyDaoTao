package vn.edu.it3120.registration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import vn.edu.it3120.registration.api.dto.ActionResult;
import vn.edu.it3120.registration.api.dto.AuthResponse;
import vn.edu.it3120.registration.api.dto.LoginRequest;
import vn.edu.it3120.registration.api.dto.PeriodDTO;
import vn.edu.it3120.registration.api.dto.RegisterRequest;
import vn.edu.it3120.registration.api.dto.RegistrationDTO;
import vn.edu.it3120.registration.api.dto.SectionDTO;
import vn.edu.it3120.registration.api.dto.admin.FinalizePeriodResultDTO;
import vn.edu.it3120.registration.api.dto.admin.PeriodConfigRequest;
import vn.edu.it3120.registration.api.dto.admin.PeriodStatisticsDTO;
import vn.edu.it3120.registration.api.dto.admin.PeriodStatusRequest;
import vn.edu.it3120.registration.api.dto.admin.ScheduleSlotInput;
import vn.edu.it3120.registration.api.dto.admin.SectionDecisionRequest;
import vn.edu.it3120.registration.api.dto.admin.SectionDecisionResultDTO;
import vn.edu.it3120.registration.api.dto.admin.SectionStatDTO;
import vn.edu.it3120.registration.api.dto.admin.SectionUpsertRequest;
import vn.edu.it3120.registration.api.dto.admin.UpdateCapacityRequest;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AdminWorkflowIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void cleanupTestRows() {
        jdbcTemplate.update("DELETE FROM registrations WHERE section_id LIKE 'TEST_%' OR period_id LIKE 'TEST_%'");
        jdbcTemplate.update("DELETE FROM audit_logs WHERE target_id LIKE 'TEST_%' OR actor_id = '20235099'");
        jdbcTemplate.update("DELETE FROM schedule_slots WHERE section_id LIKE 'TEST_%'");
        jdbcTemplate.update("DELETE FROM class_sections WHERE section_id LIKE 'TEST_%' OR period_id LIKE 'TEST_%'");
        jdbcTemplate.update("DELETE FROM registration_periods WHERE period_id LIKE 'TEST_%'");
    }

    @Test
    void v3SeedData_student20235099At22Credits_triggersQt03WhenExceeding24Credits() {
        String token = loginAndGetToken("20235099", "123456");
        HttpHeaders headers = jsonHeaders(token);

        ResponseEntity<ActionResult<Void>> overLimitRes = restTemplate.exchange(
                "/api/v1/registrations",
                HttpMethod.POST,
                new HttpEntity<>(new RegisterRequest("20261_D1", "173105"), headers),
                new ParameterizedTypeReference<>() {}
        );

        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, overLimitRes.getStatusCode());
        assertNotNull(overLimitRes.getBody());
        assertFalse(overLimitRes.getBody().success());
        assertEquals("QT03", overLimitRes.getBody().code());
        assertTrue(overLimitRes.getBody().message().contains("25 TC"));
    }

    @Test
    void uc06ToUc09_fullAdminLifecycleAndCsvExport() {
        String staffToken = loginAndGetToken("staff01", "123456");
        HttpHeaders staffHeaders = jsonHeaders(staffToken);

        LocalDateTime now = LocalDateTime.now();

        // 1. UC06: Create DRAFT period TEST_P_M2, then open it
        PeriodConfigRequest periodReq = new PeriodConfigRequest(
                "20261",
                now.minusHours(2),
                now.plusDays(7),
                12,
                24,
                "DRAFT"
        );
        ResponseEntity<ActionResult<PeriodDTO>> createPeriodRes = restTemplate.exchange(
                "/api/v1/admin/periods/TEST_P_M2",
                HttpMethod.PUT,
                new HttpEntity<>(periodReq, staffHeaders),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, createPeriodRes.getStatusCode());
        assertEquals("DRAFT", createPeriodRes.getBody().data().status());

        ResponseEntity<ActionResult<PeriodDTO>> openPeriodRes = restTemplate.exchange(
                "/api/v1/admin/periods/TEST_P_M2/status",
                HttpMethod.PATCH,
                new HttpEntity<>(new PeriodStatusRequest("OPEN"), staffHeaders),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, openPeriodRes.getStatusCode());
        assertEquals("OPEN", openPeriodRes.getBody().data().status());

        // 2. UC07: Create 2 sections (TEST_M2_OK min=0, TEST_M2_LOW min=15) & test capacity guard
        SectionUpsertRequest secOkReq = new SectionUpsertRequest(
                "TEST_M2_OK",
                "TEST_P_M2",
                "IT3120",
                "TS. Admin Test A",
                0,
                40,
                List.of(new ScheduleSlotInput(2, 1, 3, "2-9,11-18", "D9-101"))
        );
        ResponseEntity<ActionResult<SectionDTO>> createOkRes = restTemplate.exchange(
                "/api/v1/admin/sections",
                HttpMethod.POST,
                new HttpEntity<>(secOkReq, staffHeaders),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CREATED, createOkRes.getStatusCode());

        SectionUpsertRequest secLowReq = new SectionUpsertRequest(
                "TEST_M2_LOW",
                "TEST_P_M2",
                "IT4409",
                "TS. Admin Test B",
                15,
                40,
                List.of(new ScheduleSlotInput(4, 1, 3, "2-9,11-18", "D9-102"))
        );
        ResponseEntity<ActionResult<SectionDTO>> createLowRes = restTemplate.exchange(
                "/api/v1/admin/sections",
                HttpMethod.POST,
                new HttpEntity<>(secLowReq, staffHeaders),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CREATED, createLowRes.getStatusCode());

        // Register 20235002 into both sections while OPEN
        String studentToken = loginAndGetToken("20235002", "123456");
        HttpHeaders studentHeaders = jsonHeaders(studentToken);
        ResponseEntity<ActionResult<RegistrationDTO>> reg1 = restTemplate.exchange(
                "/api/v1/registrations",
                HttpMethod.POST,
                new HttpEntity<>(new RegisterRequest("TEST_P_M2", "TEST_M2_OK"), studentHeaders),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CREATED, reg1.getStatusCode());

        ResponseEntity<ActionResult<RegistrationDTO>> reg2 = restTemplate.exchange(
                "/api/v1/registrations",
                HttpMethod.POST,
                new HttpEntity<>(new RegisterRequest("TEST_P_M2", "TEST_M2_LOW"), studentHeaders),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CREATED, reg2.getStatusCode());

        // Invalid capacity (0 < enrolled=1) blocked with 422, valid capacity (50) succeeds
        ResponseEntity<ActionResult<Void>> badCapRes = restTemplate.exchange(
                "/api/v1/admin/sections/TEST_M2_OK/capacity",
                HttpMethod.PATCH,
                new HttpEntity<>(new UpdateCapacityRequest(0), staffHeaders),
                new ParameterizedTypeReference<>() {}
        );
        assertTrue(badCapRes.getStatusCode().is4xxClientError());

        ResponseEntity<ActionResult<SectionDTO>> okCapRes = restTemplate.exchange(
                "/api/v1/admin/sections/TEST_M2_OK/capacity",
                HttpMethod.PATCH,
                new HttpEntity<>(new UpdateCapacityRequest(50), staffHeaders),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, okCapRes.getStatusCode());
        assertEquals(50, okCapRes.getBody().data().maxSlots());

        // 3. UC08: Close period, inspect statistics & under-enrolled list
        ResponseEntity<ActionResult<PeriodDTO>> closeRes = restTemplate.exchange(
                "/api/v1/admin/periods/TEST_P_M2/status",
                HttpMethod.PATCH,
                new HttpEntity<>(new PeriodStatusRequest("CLOSED"), staffHeaders),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, closeRes.getStatusCode());
        assertEquals("CLOSED", closeRes.getBody().data().status());

        ResponseEntity<ActionResult<PeriodStatisticsDTO>> statsRes = restTemplate.exchange(
                "/api/v1/admin/periods/TEST_P_M2/statistics",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, statsRes.getStatusCode());
        assertEquals(2, statsRes.getBody().data().totalSections());
        assertEquals(1, statsRes.getBody().data().underEnrolledSections());

        ResponseEntity<ActionResult<List<SectionStatDTO>>> underRes = restTemplate.exchange(
                "/api/v1/admin/periods/TEST_P_M2/under-enrolled",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(1, underRes.getBody().data().size());
        assertEquals("TEST_M2_LOW", underRes.getBody().data().get(0).sectionId());

        // 4. UC09: Cancel under-enrolled TEST_M2_LOW -> student's registration becomes CANCELLED
        ResponseEntity<ActionResult<SectionDecisionResultDTO>> cancelRes = restTemplate.exchange(
                "/api/v1/admin/sections/TEST_M2_LOW/decision",
                HttpMethod.PATCH,
                new HttpEntity<>(new SectionDecisionRequest(false), staffHeaders),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, cancelRes.getStatusCode());
        assertEquals("CANCELLED", cancelRes.getBody().data().newStatus());
        assertEquals(1, cancelRes.getBody().data().affectedRegistrations());

        String regLowStatus = jdbcTemplate.queryForObject(
                "SELECT status FROM registrations WHERE section_id = 'TEST_M2_LOW' AND student_id = '20235002'",
                String.class
        );
        assertEquals("CANCELLED", regLowStatus);

        // 5. UC09: Finalize period -> TEST_M2_OK CONFIRMED, period FINALIZED, edits blocked QT08
        ResponseEntity<ActionResult<FinalizePeriodResultDTO>> finalizeRes = restTemplate.exchange(
                "/api/v1/admin/periods/TEST_P_M2/finalize",
                HttpMethod.POST,
                new HttpEntity<>(staffHeaders),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, finalizeRes.getStatusCode());
        FinalizePeriodResultDTO finData = finalizeRes.getBody().data();
        assertEquals("FINALIZED", finData.status());
        assertEquals(1, finData.confirmedSections());
        assertEquals(1, finData.cancelledSections());
        assertEquals(1, finData.totalStudents());

        ResponseEntity<ActionResult<Void>> qt08Block = restTemplate.exchange(
                "/api/v1/admin/sections/TEST_M2_OK/capacity",
                HttpMethod.PATCH,
                new HttpEntity<>(new UpdateCapacityRequest(55), staffHeaders),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.FORBIDDEN, qt08Block.getStatusCode());
        assertEquals("QT08", qt08Block.getBody().code());

        // 6. UC09: Export CSV roster -> UTF-8 BOM + student 20235002 row
        ResponseEntity<byte[]> csvRes = restTemplate.exchange(
                "/api/v1/admin/periods/TEST_P_M2/roster.csv",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                byte[].class
        );
        assertEquals(HttpStatus.OK, csvRes.getStatusCode());
        assertNotNull(csvRes.getBody());
        String csvText = new String(csvRes.getBody(), StandardCharsets.UTF_8);
        assertTrue(csvText.startsWith("\uFEFFMaDot,MaLop"));
        assertTrue(csvText.contains("TEST_M2_OK"));
        assertTrue(csvText.contains("20235002"));
        assertFalse(csvText.contains("TEST_M2_LOW"));
    }

    private String loginAndGetToken(String userId, String password) {
        ResponseEntity<ActionResult<AuthResponse>> loginRes = restTemplate.exchange(
                "/api/v1/auth/login",
                HttpMethod.POST,
                new HttpEntity<>(new LoginRequest(userId, password)),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, loginRes.getStatusCode());
        return loginRes.getBody().data().token();
    }

    private HttpHeaders jsonHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }
}
