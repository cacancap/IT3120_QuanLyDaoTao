package vn.edu.it3120.registration.application;

import org.junit.jupiter.api.Test;
import vn.edu.it3120.registration.application.rules.CapacityRule;
import vn.edu.it3120.registration.application.rules.CreditLimitRule;
import vn.edu.it3120.registration.application.rules.DuplicateCourseRule;
import vn.edu.it3120.registration.application.rules.PeriodOpenRule;
import vn.edu.it3120.registration.application.rules.PrerequisiteRule;
import vn.edu.it3120.registration.application.rules.ScheduleConflictRule;
import vn.edu.it3120.registration.application.services.RuleValidationService;
import vn.edu.it3120.registration.domain.entities.AcademicRecord;
import vn.edu.it3120.registration.domain.entities.ClassSection;
import vn.edu.it3120.registration.domain.entities.Course;
import vn.edu.it3120.registration.domain.entities.Registration;
import vn.edu.it3120.registration.domain.entities.RegistrationPeriod;
import vn.edu.it3120.registration.domain.entities.ScheduleSlot;
import vn.edu.it3120.registration.domain.entities.Student;
import vn.edu.it3120.registration.domain.enums.PeriodStatus;
import vn.edu.it3120.registration.domain.enums.RegistrationStatus;
import vn.edu.it3120.registration.domain.enums.SectionStatus;
import vn.edu.it3120.registration.domain.model.ValidationContext;
import vn.edu.it3120.registration.domain.model.ValidationResult;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistrationRulesUnitTest {

    private final PeriodOpenRule periodOpenRule = new PeriodOpenRule();
    private final DuplicateCourseRule duplicateCourseRule = new DuplicateCourseRule();
    private final PrerequisiteRule prerequisiteRule = new PrerequisiteRule();
    private final CreditLimitRule creditLimitRule = new CreditLimitRule();
    private final ScheduleConflictRule scheduleConflictRule = new ScheduleConflictRule();
    private final CapacityRule capacityRule = new CapacityRule();
    private final RuleValidationService ruleValidationService = new RuleValidationService(
            List.of(periodOpenRule, duplicateCourseRule, prerequisiteRule, creditLimitRule, scheduleConflictRule, capacityRule),
            periodOpenRule
    );

    private RegistrationPeriod openPeriod() {
        LocalDateTime now = LocalDateTime.now();
        return new RegistrationPeriod("20261_D1", "staff01", "20261",
                now.minusDays(1), now.plusDays(10), 12, 24, PeriodStatus.OPEN);
    }

    @Test
    void periodOpenRule_blocksClosedAndFinalizedPeriods() {
        LocalDateTime now = LocalDateTime.now();
        Student s = new Student("20235001", "An", "an@edu.vn", "IT", "K68", List.of());
        Course c = new Course("IT3120", "OOAD", 3, List.of());

        RegistrationPeriod closed = new RegistrationPeriod("P_CLOSED", "staff01", "20261",
                now.minusDays(2), now.plusDays(2), 12, 24, PeriodStatus.CLOSED);
        ClassSection secClosed = new ClassSection("S1", closed, c, null, "GV", 15, 60, 10, SectionStatus.OPEN, List.of());
        ValidationResult resClosed = periodOpenRule.validate(new ValidationContext(s, closed, secClosed, null, List.of(), now));
        assertFalse(resClosed.valid());
        assertEquals("QT01", resClosed.errorCode());

        RegistrationPeriod outOfWindow = new RegistrationPeriod("P_OUT", "staff01", "20261",
                now.minusDays(5), now.minusDays(1), 12, 24, PeriodStatus.OPEN);
        ValidationResult resOut = periodOpenRule.validate(new ValidationContext(s, outOfWindow, secClosed, null, List.of(), now));
        assertFalse(resOut.valid());
        assertEquals("QT01", resOut.errorCode());

        RegistrationPeriod finalized = new RegistrationPeriod("P_FIN", "staff01", "20252",
                now.minusDays(10), now.minusDays(2), 12, 24, PeriodStatus.FINALIZED);
        ValidationResult resFin = periodOpenRule.validate(new ValidationContext(s, finalized, secClosed, null, List.of(), now));
        assertFalse(resFin.valid());
        assertEquals("QT08", resFin.errorCode());
    }

    @Test
    void duplicateCourseRule_blocksDuplicateAndAllowsSwitchSameCourse() {
        RegistrationPeriod period = openPeriod();
        Student student = new Student("20235001", "An", "an@edu.vn", "IT", "K68", List.of());
        Course ooad = new Course("IT3120", "OOAD", 3, List.of());
        ClassSection secOld = new ClassSection("152304", period, ooad, null, "GV A", 15, 60, 20, SectionStatus.OPEN, List.of());
        ClassSection secNew = new ClassSection("152305", period, ooad, null, "GV B", 15, 60, 20, SectionStatus.OPEN, List.of());
        Registration existing = new Registration("REG1", student, secOld, LocalDateTime.now(), LocalDateTime.now(), RegistrationStatus.REGISTERED);

        ValidationResult dupRes = duplicateCourseRule.validate(
                new ValidationContext(student, period, secNew, null, List.of(existing), LocalDateTime.now()));
        assertFalse(dupRes.valid());
        assertEquals("QT06", dupRes.errorCode());

        ValidationResult switchRes = duplicateCourseRule.validate(
                new ValidationContext(student, period, secNew, secOld, List.of(existing), LocalDateTime.now()));
        assertTrue(switchRes.valid());
    }

    @Test
    void prerequisiteRule_blocksWhenPrerequisiteMissingOrFailed() {
        RegistrationPeriod period = openPeriod();
        Course dsa = new Course("IT3011", "DSA", 3, List.of());
        Course web = new Course("IT4409", "Web", 3, List.of(dsa));
        Student student = new Student("20235001", "An", "an@edu.vn", "IT", "K68",
                List.of(new AcademicRecord("R1", dsa, "20251", 3.5, false)));
        ClassSection secWeb = new ClassSection("152401", period, web, null, "GV", 15, 60, 10, SectionStatus.OPEN, List.of());

        ValidationResult res = prerequisiteRule.validate(
                new ValidationContext(student, period, secWeb, null, List.of(), LocalDateTime.now()));
        assertFalse(res.valid());
        assertEquals("QT02", res.errorCode());
    }

    @Test
    void creditLimitRule_blocksAboveMaxCreditsAndAllowsDropBelowMin() {
        RegistrationPeriod period = openPeriod();
        Student student = new Student("20235001", "An", "an@edu.vn", "IT", "K68", List.of());
        Course bigCourse = new Course("BIG", "Big Course", 22, List.of());
        Course extraCourse = new Course("EXT", "Extra", 3, List.of());
        ClassSection secBig = new ClassSection("SBIG", period, bigCourse, null, "GV", 10, 60, 10, SectionStatus.OPEN, List.of());
        ClassSection secExt = new ClassSection("SEXT", period, extraCourse, null, "GV", 10, 60, 10, SectionStatus.OPEN, List.of());
        Registration regBig = new Registration("R1", student, secBig, LocalDateTime.now(), LocalDateTime.now(), RegistrationStatus.REGISTERED);

        ValidationResult overMax = creditLimitRule.validate(
                new ValidationContext(student, period, secExt, null, List.of(regBig), LocalDateTime.now()));
        assertFalse(overMax.valid());
        assertEquals("QT03", overMax.errorCode());

        // Drop validation only checks PeriodOpenRule (Option b: allows remaining credits < 12 while OPEN)
        ValidationResult dropRes = ruleValidationService.validateDrop(
                new ValidationContext(student, period, secExt, secExt, List.of(), LocalDateTime.now()));
        assertTrue(dropRes.valid());
    }

    @Test
    void scheduleConflictRule_and_capacityRule_workAsExpected() {
        RegistrationPeriod period = openPeriod();
        Student student = new Student("20235001", "An", "an@edu.vn", "IT", "K68", List.of());
        Course c1 = new Course("IT3120", "OOAD", 3, List.of());
        Course c2 = new Course("IT3080", "Network", 4, List.of());

        ClassSection sec1 = new ClassSection("152304", period, c1, null, "GV", 15, 60, 20, SectionStatus.OPEN,
                List.of(new ScheduleSlot(4, 1, 3, "25-32", "D9-301")));
        ClassSection secConflict = new ClassSection("152102", period, c2, null, "GV", 15, 60, 20, SectionStatus.OPEN,
                List.of(new ScheduleSlot(4, 1, 3, "25-32", "TC-201")));
        ClassSection secFull = new ClassSection("152306", period, c2, null, "GV", 15, 60, 60, SectionStatus.OPEN,
                List.of(new ScheduleSlot(6, 1, 3, "25-32", "D9-303")));

        Registration existing = new Registration("R1", student, sec1, LocalDateTime.now(), LocalDateTime.now(), RegistrationStatus.REGISTERED);

        ValidationResult conflictRes = scheduleConflictRule.validate(
                new ValidationContext(student, period, secConflict, null, List.of(existing), LocalDateTime.now()));
        assertFalse(conflictRes.valid());
        assertEquals("QT04", conflictRes.errorCode());

        ValidationResult fullRes = capacityRule.validate(
                new ValidationContext(student, period, secFull, null, List.of(), LocalDateTime.now()));
        assertFalse(fullRes.valid());
        assertEquals("QT05", fullRes.errorCode());
    }
}
