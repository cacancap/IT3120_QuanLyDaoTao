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
import vn.edu.it3120.registration.api.dto.SectionDTO;
import vn.edu.it3120.registration.api.dto.SwitchRequest;
import vn.edu.it3120.registration.api.dto.TimetableView;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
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
        jdbcTemplate.update("DELETE FROM audit_logs WHERE target_id LIKE 'TEST_%' OR actor_id IN ('20235059', '20235060')");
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

    @Test
    void sameStudentConcurrency_duplicateCourseScheduleConflictAndDoubleDropAreSerialized() throws InterruptedException {
        jdbcTemplate.update("""
                INSERT INTO class_sections (section_id, period_id, course_id, approved_by, instructor_name, min_slots, max_slots, enrolled_count, status)
                VALUES
                  ('TEST_DUP_A', '20261_D1', 'IT3120', NULL, 'GV A', 15, 60, 10, 'OPEN'),
                  ('TEST_DUP_B', '20261_D1', 'IT3120', NULL, 'GV B', 15, 60, 10, 'OPEN'),
                  ('TEST_CONF_A', '20261_D1', 'IT4409', NULL, 'GV C', 15, 60, 10, 'OPEN'),
                  ('TEST_CONF_B', '20261_D1', 'IT3190', NULL, 'GV D', 15, 60, 10, 'OPEN')
                """);
        jdbcTemplate.update("""
                INSERT INTO schedule_slots (section_id, day_of_week, start_period, end_period, week_pattern, room)
                VALUES
                  ('TEST_DUP_A', 8, 1, 3, '25-32', 'D9-101'),
                  ('TEST_DUP_B', 8, 4, 6, '25-32', 'D9-102'),
                  ('TEST_CONF_A', 8, 7, 9, '25-32', 'D9-103'),
                  ('TEST_CONF_B', 8, 7, 9, '25-32', 'D9-104')
                """);

        // 1. Concurrent same-student QT06 (two sections of IT3120)
        ExecutorService exec = Executors.newFixedThreadPool(2);
        CountDownLatch ready1 = new CountDownLatch(2);
        CountDownLatch go1 = new CountDownLatch(1);
        CountDownLatch done1 = new CountDownLatch(2);
        AtomicInteger dupOk = new AtomicInteger(0);
        AtomicInteger dupQt06 = new AtomicInteger(0);
        for (String sec : List.of("TEST_DUP_A", "TEST_DUP_B")) {
            exec.submit(() -> {
                ready1.countDown();
                try {
                    go1.await();
                    registrationService.registerSection("20235060", sec, "20261_D1");
                    dupOk.incrementAndGet();
                } catch (BusinessRuleException ex) {
                    if ("QT06".equals(ex.getErrorCode())) dupQt06.incrementAndGet();
                } catch (InterruptedException ignored) {
                } finally {
                    done1.countDown();
                }
            });
        }
        assertTrue(ready1.await(10, TimeUnit.SECONDS));
        go1.countDown();
        assertTrue(done1.await(15, TimeUnit.SECONDS));
        assertEquals(1, dupOk.get(), "Only 1 section of same course may succeed");
        assertEquals(1, dupQt06.get(), "Second concurrent section of same course must fail QT06");

        // 2. Concurrent same-student QT04 (two conflicting sections)
        CountDownLatch ready2 = new CountDownLatch(2);
        CountDownLatch go2 = new CountDownLatch(1);
        CountDownLatch done2 = new CountDownLatch(2);
        AtomicInteger confOk = new AtomicInteger(0);
        AtomicInteger confQt04 = new AtomicInteger(0);
        for (String sec : List.of("TEST_CONF_A", "TEST_CONF_B")) {
            exec.submit(() -> {
                ready2.countDown();
                try {
                    go2.await();
                    registrationService.registerSection("20235059", sec, "20261_D1");
                    confOk.incrementAndGet();
                } catch (BusinessRuleException ex) {
                    if ("QT04".equals(ex.getErrorCode())) confQt04.incrementAndGet();
                } catch (InterruptedException ignored) {
                } finally {
                    done2.countDown();
                }
            });
        }
        assertTrue(ready2.await(10, TimeUnit.SECONDS));
        go2.countDown();
        assertTrue(done2.await(15, TimeUnit.SECONDS));
        assertEquals(1, confOk.get(), "Only 1 conflicting section may succeed");
        assertEquals(1, confQt04.get(), "Second concurrent conflicting section must fail QT04");

        // 3. Concurrent double drop on the same section must decrement enrolled_count only ONCE
        String enrolledSection = Boolean.TRUE.equals(
                jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) > 0 FROM registrations WHERE student_id = '20235059' AND section_id = 'TEST_CONF_A' AND status = 'REGISTERED'",
                        Boolean.class)) ? "TEST_CONF_A" : "TEST_CONF_B";
        CountDownLatch ready3 = new CountDownLatch(2);
        CountDownLatch go3 = new CountDownLatch(1);
        CountDownLatch done3 = new CountDownLatch(2);
        AtomicInteger dropOk = new AtomicInteger(0);
        AtomicInteger dropNotFound = new AtomicInteger(0);
        for (int i = 0; i < 2; i++) {
            exec.submit(() -> {
                ready3.countDown();
                try {
                    go3.await();
                    registrationService.dropSection("20235059", enrolledSection, "20261_D1");
                    dropOk.incrementAndGet();
                } catch (BusinessRuleException ex) {
                    if ("ERR_NOT_FOUND".equals(ex.getErrorCode())) dropNotFound.incrementAndGet();
                } catch (InterruptedException ignored) {
                } finally {
                    done3.countDown();
                }
            });
        }
        assertTrue(ready3.await(10, TimeUnit.SECONDS));
        go3.countDown();
        assertTrue(done3.await(15, TimeUnit.SECONDS));
        exec.shutdownNow();

        assertEquals(1, dropOk.get(), "Only 1 drop may succeed");
        assertEquals(1, dropNotFound.get(), "Duplicate concurrent drop must return ERR_NOT_FOUND");
        Integer enrolledAfterDrop = jdbcTemplate.queryForObject(
                "SELECT enrolled_count FROM class_sections WHERE section_id = ?", Integer.class, enrolledSection);
        assertEquals(10, enrolledAfterDrop, "enrolled_count must return cleanly to 10 (not 9)");
    }

    @Test
    void trimmedIdsAndPeriodPrecedenceInSwitch_workCorrectly() {
        jdbcTemplate.update("""
                INSERT INTO class_sections (section_id, period_id, course_id, approved_by, instructor_name, min_slots, max_slots, enrolled_count, status)
                VALUES ('TEST_TRIM_01', '20261_D1', 'IT3120', NULL, 'GV Trim', 15, 60, 10, 'OPEN')
                """);
        jdbcTemplate.update("""
                INSERT INTO schedule_slots (section_id, day_of_week, start_period, end_period, week_pattern, room)
                VALUES ('TEST_TRIM_01', 8, 10, 12, '25-32', 'D9-109')
                """);

        String token = loginAndGetToken("20235060", "123456");
        HttpHeaders headers = bearerHeaders(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<ActionResult<RegistrationDTO>> regRes = restTemplate.exchange(
                "/api/v1/registrations",
                HttpMethod.POST,
                new HttpEntity<>(new RegisterRequest(" 20261_D1 ", " TEST_TRIM_01 "), headers),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.CREATED, regRes.getStatusCode());
        assertEquals("TEST_TRIM_01", regRes.getBody().data().sectionId());

        // Switching across different courses in a FINALIZED period must report QT08 (403), not QT07 (422)
        String token01 = loginAndGetToken("20235001", "123456");
        HttpHeaders headers01 = bearerHeaders(token01);
        headers01.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<ActionResult<Void>> finSwitchRes = restTemplate.exchange(
                "/api/v1/registrations/switch",
                HttpMethod.PUT,
                new HttpEntity<>(new SwitchRequest("20252_D1", "141001", "141002"), headers01),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.FORBIDDEN, finSwitchRes.getStatusCode());
        assertEquals("QT08", finSwitchRes.getBody().code());
    }

    @Test
    void apiCommunicatesAuthoritativeEligibilityAndSwitchCandidates() {
        // 1. Student 20235001: section 172889 (IT3120) must report missing IT3100 + blockCode QT02
        String token01 = loginAndGetToken("20235001", "123456");
        HttpHeaders headers01 = bearerHeaders(token01);
        ResponseEntity<ActionResult<List<SectionDTO>>> sec01Res = restTemplate.exchange(
                "/api/v1/sections?periodId=20261_D1&keyword=172889",
                HttpMethod.GET,
                new HttpEntity<>(headers01),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, sec01Res.getStatusCode());
        SectionDTO sec172889 = sec01Res.getBody().data().get(0);
        assertFalse(sec172889.canRegister());
        assertEquals("QT02", sec172889.blockCode());
        assertTrue(sec172889.missingPrerequisiteIds().contains("IT3100"));

        // 2. Student 20235099 (22 TC): 173105 reports QT03; timetable items report drop preview; switch candidates report QT04/QT05
        String token99 = loginAndGetToken("20235099", "123456");
        HttpHeaders headers99 = bearerHeaders(token99);
        ResponseEntity<ActionResult<List<SectionDTO>>> sec99Res = restTemplate.exchange(
                "/api/v1/sections?periodId=20261_D1&keyword=173105",
                HttpMethod.GET,
                new HttpEntity<>(headers99),
                new ParameterizedTypeReference<>() {}
        );
        SectionDTO sec173105 = sec99Res.getBody().data().get(0);
        assertFalse(sec173105.canRegister());
        assertEquals("QT03", sec173105.blockCode());

        ResponseEntity<ActionResult<TimetableView>> tt99Res = restTemplate.exchange(
                "/api/v1/registrations/timetable?periodId=20261_D1",
                HttpMethod.GET,
                new HttpEntity<>(headers99),
                new ParameterizedTypeReference<>() {}
        );
        TimetableView tt99 = tt99Res.getBody().data();
        assertEquals(22, tt99.totalCredits());
        RegistrationDTO reg172866 = tt99.items().stream()
                .filter(r -> "172866".equals(r.sectionId()))
                .findFirst()
                .orElseThrow();
        assertTrue(reg172866.canDrop());
        assertEquals(20, reg172866.remainingCreditsIfDropped());
        assertFalse(reg172866.dropBelowMinCredits());

        // Switch candidates for 172866 (IT3100): 172863 is full (QT05), 172864 is open & non-conflicting
        ResponseEntity<ActionResult<List<SectionDTO>>> switchCandRes = restTemplate.exchange(
                "/api/v1/sections?periodId=20261_D1&switchFromSectionId=172866",
                HttpMethod.GET,
                new HttpEntity<>(headers99),
                new ParameterizedTypeReference<>() {}
        );
        assertEquals(HttpStatus.OK, switchCandRes.getStatusCode());
        List<SectionDTO> candidates = switchCandRes.getBody().data();
        assertTrue(candidates.stream().allMatch(s -> "IT3100".equals(s.courseId()) && !"172866".equals(s.sectionId())));
        SectionDTO fullCand = candidates.stream().filter(s -> "172863".equals(s.sectionId())).findFirst().orElseThrow();
        assertFalse(fullCand.canSwitchFromSameCourse());
        assertEquals("QT05", fullCand.blockCode());
        SectionDTO okCand = candidates.stream().filter(s -> "172864".equals(s.sectionId())).findFirst().orElseThrow();
        assertTrue(okCand.canSwitchFromSameCourse());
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
