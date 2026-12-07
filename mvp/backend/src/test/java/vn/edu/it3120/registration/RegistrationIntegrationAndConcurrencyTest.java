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
import vn.edu.it3120.registration.api.dto.DropResultDTO;
import vn.edu.it3120.registration.api.dto.LoginRequest;
import vn.edu.it3120.registration.api.dto.RegisterRequest;
import vn.edu.it3120.registration.api.dto.RegistrationDTO;
import vn.edu.it3120.registration.api.dto.SwitchRequest;
import vn.edu.it3120.registration.application.services.RegistrationService;
import vn.edu.it3120.registration.domain.exception.BusinessRuleException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RegistrationIntegrationAndConcurrencyTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void cleanupTestRows() {
        jdbcTemplate.update("DELETE FROM registrations WHERE section_id LIKE 'TEST_%'");
        jdbcTemplate.update("DELETE FROM audit_logs WHERE target_id LIKE 'TEST_%' OR actor_id = '20235060'");
        jdbcTemplate.update("DELETE FROM schedule_slots WHERE section_id LIKE 'TEST_%'");
        jdbcTemplate.update("DELETE FROM class_sections WHERE section_id LIKE 'TEST_%'");
    }

    @Test
    void authAndRbac_studentAndStaffRolesEnforced() {
        String studentToken = loginAndGetToken("20235001", "123456");
        assertNotNull(studentToken);

        ResponseEntity<ActionResult<AuthResponse>> badLogin = restTemplate.exchange(
                "/api/v1/auth/login",
                HttpMethod.POST,
                new HttpEntity<>(new LoginRequest("20235001", "wrong-pass")),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.UNAUTHORIZED, badLogin.getStatusCode());
        assertNotNull(badLogin.getBody());
        assertEquals("ERR_AUTH", badLogin.getBody().code());

        HttpHeaders studentHeaders = bearerHeaders(studentToken);
        ResponseEntity<ActionResult<String>> forbiddenRes = restTemplate.exchange(
                "/api/v1/admin/ping",
                HttpMethod.GET,
                new HttpEntity<>(studentHeaders),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.FORBIDDEN, forbiddenRes.getStatusCode());
        assertNotNull(forbiddenRes.getBody());
        assertEquals("ERR_AUTH", forbiddenRes.getBody().code());

        String staffToken = loginAndGetToken("staff01", "123456");
        HttpHeaders staffHeaders = bearerHeaders(staffToken);
        ResponseEntity<ActionResult<String>> staffPing = restTemplate.exchange(
                "/api/v1/admin/ping",
                HttpMethod.GET,
                new HttpEntity<>(staffHeaders),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, staffPing.getStatusCode());
        assertNotNull(staffPing.getBody());
        assertTrue(staffPing.getBody().success());
    }

    @Test
    void qt08_registerInFinalizedPeriod_returns403Qt08() {
        String token = loginAndGetToken("20235060", "123456");
        HttpHeaders headers = bearerHeaders(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<ActionResult<Void>> res = restTemplate.exchange(
                "/api/v1/registrations",
                HttpMethod.POST,
                new HttpEntity<>(new RegisterRequest("20252_D1", "141001"), headers),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.FORBIDDEN, res.getStatusCode());
        assertNotNull(res.getBody());
        assertEquals("QT08", res.getBody().code());
    }

    @Test
    void qt05_fiftyConcurrentThreadsCompeteForLastSlot_onlyOneSucceeds() throws InterruptedException {
        jdbcTemplate.update("""
                INSERT INTO class_sections (section_id, period_id, course_id, approved_by, instructor_name, min_slots, max_slots, enrolled_count, status)
                VALUES ('TEST_RACE_01', '20261_D1', 'IT3120', NULL, 'GV Concurrency', 15, 60, 59, 'OPEN')
                """);
        jdbcTemplate.update("""
                INSERT INTO schedule_slots (section_id, day_of_week, start_period, end_period, week_pattern, room)
                VALUES ('TEST_RACE_01', 8, 1, 3, '25-32', 'TC-999')
                """);

        int threadCount = 50;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger qt05FailCount = new AtomicInteger(0);
        List<Throwable> unexpectedErrors = Collections.synchronizedList(new ArrayList<>());

        for (int i = 3; i < 3 + threadCount; i++) {
            final String studentId = String.format("20235%03d", i);
            executor.submit(() -> {
                readyLatch.countDown();
                try {
                    startLatch.await();
                    registrationService.registerSection(studentId, "TEST_RACE_01", "20261_D1");
                    successCount.incrementAndGet();
                } catch (BusinessRuleException ex) {
                    if ("QT05".equals(ex.getErrorCode())) {
                        qt05FailCount.incrementAndGet();
                    } else {
                        unexpectedErrors.add(ex);
                    }
                } catch (Throwable t) {
                    unexpectedErrors.add(t);
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        assertTrue(readyLatch.await(15, TimeUnit.SECONDS), "Threads did not become ready in time");
        startLatch.countDown();
        assertTrue(doneLatch.await(30, TimeUnit.SECONDS), "Concurrency tasks did not finish in time");
        executor.shutdownNow();

        assertTrue(unexpectedErrors.isEmpty(), "Unexpected errors: " + unexpectedErrors);
        assertEquals(1, successCount.get(), "Exactly 1 student must win the last slot");
        assertEquals(49, qt05FailCount.get(), "49 students must receive QT05");

        Integer enrolledCount = jdbcTemplate.queryForObject(
                "SELECT enrolled_count FROM class_sections WHERE section_id = 'TEST_RACE_01'", Integer.class);
        Integer activeRegs = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM registrations WHERE section_id = 'TEST_RACE_01' AND status = 'REGISTERED'", Integer.class);
        assertEquals(60, enrolledCount);
        assertEquals(1, activeRegs);
    }

    @Test
    void qt07AndQt03OptionB_switchRollbackOnFull_thenAtomicSuccess_thenDropWithSoftWarning() {
        jdbcTemplate.update("""
                INSERT INTO class_sections (section_id, period_id, course_id, approved_by, instructor_name, min_slots, max_slots, enrolled_count, status)
                VALUES
                  ('TEST_SW_OLD', '20261_D1', 'IT3120', NULL, 'GV Old', 15, 60, 10, 'OPEN'),
                  ('TEST_SW_NEW', '20261_D1', 'IT3120', NULL, 'GV New', 15, 60, 20, 'OPEN')
                """);
        jdbcTemplate.update("""
                INSERT INTO schedule_slots (section_id, day_of_week, start_period, end_period, week_pattern, room)
                VALUES
                  ('TEST_SW_OLD', 2, 7, 9, '25-32', 'D9-101'),
                  ('TEST_SW_NEW', 7, 7, 9, '25-32', 'D9-102')
                """);

        String token = loginAndGetToken("20235060", "123456");
        HttpHeaders headers = bearerHeaders(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 1. Register into TEST_SW_OLD (3 credits)
        ResponseEntity<ActionResult<RegistrationDTO>> regRes = restTemplate.exchange(
                "/api/v1/registrations",
                HttpMethod.POST,
                new HttpEntity<>(new RegisterRequest("20261_D1", "TEST_SW_OLD"), headers),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CREATED, regRes.getStatusCode());

        // 2. Attempt switch to full section 172888 (100/100) -> fails QT05, old section intact
        ResponseEntity<ActionResult<RegistrationDTO>> fullSwitchRes = restTemplate.exchange(
                "/api/v1/registrations/switch",
                HttpMethod.PUT,
                new HttpEntity<>(new SwitchRequest("20261_D1", "TEST_SW_OLD", "172888"), headers),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CONFLICT, fullSwitchRes.getStatusCode());
        assertNotNull(fullSwitchRes.getBody());
        assertEquals("QT05", fullSwitchRes.getBody().code());

        Integer oldEnrolledAfterRollback = jdbcTemplate.queryForObject(
                "SELECT enrolled_count FROM class_sections WHERE section_id = 'TEST_SW_OLD'", Integer.class);
        Integer oldActiveRegs = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM registrations WHERE student_id = '20235060' AND section_id = 'TEST_SW_OLD' AND status = 'REGISTERED'",
                Integer.class);
        assertEquals(11, oldEnrolledAfterRollback);
        assertEquals(1, oldActiveRegs);

        // 3. Switch atomically to open TEST_SW_NEW -> succeeds, old DROPPED & decremented, new REGISTERED & incremented
        ResponseEntity<ActionResult<RegistrationDTO>> okSwitchRes = restTemplate.exchange(
                "/api/v1/registrations/switch",
                HttpMethod.PUT,
                new HttpEntity<>(new SwitchRequest("20261_D1", "TEST_SW_OLD", "TEST_SW_NEW"), headers),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, okSwitchRes.getStatusCode());
        assertNotNull(okSwitchRes.getBody());
        assertEquals("TEST_SW_NEW", okSwitchRes.getBody().data().sectionId());

        Integer oldEnrolledAfterSwitch = jdbcTemplate.queryForObject(
                "SELECT enrolled_count FROM class_sections WHERE section_id = 'TEST_SW_OLD'", Integer.class);
        Integer newEnrolledAfterSwitch = jdbcTemplate.queryForObject(
                "SELECT enrolled_count FROM class_sections WHERE section_id = 'TEST_SW_NEW'", Integer.class);
        Integer oldDroppedCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM registrations WHERE student_id = '20235060' AND section_id = 'TEST_SW_OLD' AND status = 'DROPPED'",
                Integer.class);
        Integer newActiveCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM registrations WHERE student_id = '20235060' AND section_id = 'TEST_SW_NEW' AND status = 'REGISTERED'",
                Integer.class);
        assertEquals(10, oldEnrolledAfterSwitch);
        assertEquals(21, newEnrolledAfterSwitch);
        assertEquals(1, oldDroppedCount);
        assertEquals(1, newActiveCount);

        // 4. Drop TEST_SW_NEW (Option b: remainingCredits = 0 < 12 allowed with soft warning QT03)
        ResponseEntity<ActionResult<DropResultDTO>> dropRes = restTemplate.exchange(
                "/api/v1/registrations/TEST_SW_NEW?periodId=20261_D1",
                HttpMethod.DELETE,
                new HttpEntity<>(headers),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, dropRes.getStatusCode());
        assertNotNull(dropRes.getBody());
        DropResultDTO dropData = dropRes.getBody().data();
        assertEquals(0, dropData.remainingCredits());
        assertTrue(dropData.belowMinCredits());
        assertNotNull(dropData.warningMessage());
        assertTrue(dropData.warningMessage().contains("QT03"));

        // Verify direct service exception throws on QT08 too
        BusinessRuleException qt08 = assertThrows(BusinessRuleException.class,
                () -> registrationService.registerSection("20235060", "141001", "20252_D1"));
        assertEquals("QT08", qt08.getErrorCode());
    }

    private String loginAndGetToken(String userId, String password) {
        ResponseEntity<ActionResult<AuthResponse>> loginRes = restTemplate.exchange(
                "/api/v1/auth/login",
                HttpMethod.POST,
                new HttpEntity<>(new LoginRequest(userId, password)),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, loginRes.getStatusCode());
        assertNotNull(loginRes.getBody());
        assertTrue(loginRes.getBody().success());
        return loginRes.getBody().data().token();
    }

    private HttpHeaders bearerHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }
}
