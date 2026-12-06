package vn.edu.it3120.registration.application.services;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import vn.edu.it3120.registration.api.dto.DropResultDTO;
import vn.edu.it3120.registration.api.dto.PeriodDTO;
import vn.edu.it3120.registration.api.dto.RegistrationDTO;
import vn.edu.it3120.registration.api.dto.ScheduleSlotDTO;
import vn.edu.it3120.registration.api.dto.SectionDTO;
import vn.edu.it3120.registration.api.dto.TimetableView;
import vn.edu.it3120.registration.domain.entities.ClassSection;
import vn.edu.it3120.registration.domain.entities.Course;
import vn.edu.it3120.registration.domain.entities.Registration;
import vn.edu.it3120.registration.domain.entities.RegistrationPeriod;
import vn.edu.it3120.registration.domain.entities.ScheduleSlot;
import vn.edu.it3120.registration.domain.entities.Student;
import vn.edu.it3120.registration.domain.enums.RegistrationStatus;
import vn.edu.it3120.registration.domain.exception.BusinessRuleException;
import vn.edu.it3120.registration.domain.model.ValidationContext;
import vn.edu.it3120.registration.domain.model.ValidationResult;
import vn.edu.it3120.registration.domain.repositories.IPeriodRepository;
import vn.edu.it3120.registration.domain.repositories.IRegistrationRepository;
import vn.edu.it3120.registration.domain.repositories.ISectionRepository;
import vn.edu.it3120.registration.domain.repositories.IStudentRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

@Service
public class RegistrationService {

    private final RuleValidationService ruleValidationService;
    private final IStudentRepository studentRepository;
    private final IPeriodRepository periodRepository;
    private final ISectionRepository sectionRepository;
    private final IRegistrationRepository registrationRepository;
    private final AuditLogService auditLogService;
    private final TransactionTemplate transactionTemplate;

    public RegistrationService(
            RuleValidationService ruleValidationService,
            IStudentRepository studentRepository,
            IPeriodRepository periodRepository,
            ISectionRepository sectionRepository,
            IRegistrationRepository registrationRepository,
            AuditLogService auditLogService,
            TransactionTemplate transactionTemplate) {
        this.ruleValidationService = ruleValidationService;
        this.studentRepository = studentRepository;
        this.periodRepository = periodRepository;
        this.sectionRepository = sectionRepository;
        this.registrationRepository = registrationRepository;
        this.auditLogService = auditLogService;
        this.transactionTemplate = transactionTemplate;
    }

    public PeriodDTO getActivePeriod() {
        RegistrationPeriod period = periodRepository.findActivePeriod()
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Chưa có đợt đăng ký nào."));
        return toPeriodDTO(period);
    }

    public List<PeriodDTO> listPeriods() {
        return periodRepository.findAll().stream()
                .map(this::toPeriodDTO)
                .toList();
    }

    public List<SectionDTO> searchOpenSections(String periodId, String keyword, boolean onlyAvailable) {
        periodRepository.findById(periodId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy đợt đăng ký " + periodId));
        return sectionRepository.searchOpenSections(periodId, keyword, onlyAvailable).stream()
                .map(this::toSectionDTO)
                .toList();
    }

    public RegistrationDTO registerSection(String studentId, String sectionId, String periodId) {
        return executeWithAudit(
                studentId,
                "REGISTER_SECTION",
                sectionId,
                () -> doRegisterSection(studentId, sectionId, periodId),
                res -> "Đăng ký thành công phiếu " + res.registrationId()
        );
    }

    private RegistrationDTO doRegisterSection(String studentId, String sectionId, String periodId) {
        RegistrationPeriod period = periodRepository.findById(periodId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy đợt đăng ký " + periodId));
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy sinh viên " + studentId));
        ClassSection targetSection = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy lớp học phần " + sectionId));

        if (!targetSection.getPeriod().getPeriodId().equals(periodId)) {
            throw new BusinessRuleException("ERR_NOT_FOUND", 404,
                    "Lớp học phần " + sectionId + " không thuộc đợt đăng ký " + periodId);
        }

        List<Registration> activeRegs = registrationRepository.findActiveByStudentAndPeriod(studentId, periodId);
        ValidationContext ctx = new ValidationContext(student, period, targetSection, null, activeRegs, LocalDateTime.now());
        ValidationResult validation = ruleValidationService.validateRegistration(ctx);
        if (!validation.valid()) {
            throw new BusinessRuleException(validation.errorCode(), mapRuleToHttpStatus(validation.errorCode()), validation.message());
        }

        boolean incremented = sectionRepository.atomicIncrementEnrollment(sectionId);
        if (!incremented) {
            throw new BusinessRuleException("QT05", 409, "Lớp học phần " + sectionId + " đã đủ sĩ số tối đa.");
        }

        LocalDateTime now = LocalDateTime.now();
        Registration newReg = new Registration(
                generateRegistrationId(),
                student,
                targetSection,
                now,
                now,
                RegistrationStatus.REGISTERED
        );

        try {
            Registration saved = registrationRepository.save(newReg);
            return toRegistrationDTO(saved);
        } catch (DuplicateKeyException ex) {
            throw new BusinessRuleException("QT06", 409, "Bạn đã đăng ký lớp học phần " + sectionId + " rồi.");
        }
    }

    public DropResultDTO dropSection(String studentId, String sectionId, String periodId) {
        return executeWithAudit(
                studentId,
                "DROP_SECTION",
                sectionId,
                () -> doDropSection(studentId, sectionId, periodId),
                res -> "Hủy lớp thành công, tín chỉ còn lại: " + res.remainingCredits()
        );
    }

    private DropResultDTO doDropSection(String studentId, String sectionId, String periodId) {
        RegistrationPeriod period = periodRepository.findById(periodId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy đợt đăng ký " + periodId));
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy sinh viên " + studentId));
        Registration activeReg = registrationRepository.findActiveByStudentAndSection(studentId, sectionId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404,
                        "Không tìm thấy đăng ký hiệu lực cho lớp " + sectionId));

        if (!activeReg.getSection().getPeriod().getPeriodId().equals(periodId)) {
            throw new BusinessRuleException("ERR_NOT_FOUND", 404, "Phiếu đăng ký không thuộc đợt " + periodId);
        }

        List<Registration> activeRegs = registrationRepository.findActiveByStudentAndPeriod(studentId, periodId);
        ValidationContext ctx = new ValidationContext(student, period, activeReg.getSection(), activeReg.getSection(), activeRegs, LocalDateTime.now());
        ValidationResult validation = ruleValidationService.validateDrop(ctx);
        if (!validation.valid()) {
            throw new BusinessRuleException(validation.errorCode(), mapRuleToHttpStatus(validation.errorCode()), validation.message());
        }

        activeReg.markAsDropped();
        registrationRepository.save(activeReg);
        sectionRepository.atomicDecrementEnrollment(sectionId);

        int remainingCredits = activeRegs.stream()
                .filter(r -> !r.getSection().getSectionId().equals(sectionId))
                .mapToInt(r -> r.getSection().getCourse().getCredits())
                .sum();
        boolean belowMin = !period.isWithinMinCredits(remainingCredits);
        String warning = belowMin
                ? String.format("Lưu ý (QT03): Tổng tín chỉ còn lại (%d TC) đang thấp hơn mức tối thiểu (%d TC). Vui lòng đăng ký bổ sung trước khi đóng đợt.",
                        remainingCredits, period.getMinCredits())
                : null;

        return new DropResultDTO(sectionId, remainingCredits, period.getMinCredits(), belowMin, warning);
    }

    public RegistrationDTO switchSection(String studentId, String oldSectionId, String newSectionId, String periodId) {
        if (oldSectionId.equals(newSectionId)) {
            throw new BusinessRuleException("QT06", 409, "Lớp mới phải khác lớp học phần hiện tại (" + oldSectionId + ").");
        }
        return executeWithAudit(
                studentId,
                "SWITCH_SECTION",
                oldSectionId + "->" + newSectionId,
                () -> doSwitchSection(studentId, oldSectionId, newSectionId, periodId),
                res -> "Đổi lớp thành công sang phiếu " + res.registrationId()
        );
    }

    private RegistrationDTO doSwitchSection(String studentId, String oldSectionId, String newSectionId, String periodId) {
        RegistrationPeriod period = periodRepository.findById(periodId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy đợt đăng ký " + periodId));
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy sinh viên " + studentId));
        Registration oldReg = registrationRepository.findActiveByStudentAndSection(studentId, oldSectionId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404,
                        "Bạn chưa đăng ký lớp cũ " + oldSectionId + "."));
        ClassSection newSection = sectionRepository.findById(newSectionId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404,
                        "Không tìm thấy lớp mới " + newSectionId + "."));

        if (!newSection.getPeriod().getPeriodId().equals(periodId)
                || !oldReg.getSection().getPeriod().getPeriodId().equals(periodId)) {
            throw new BusinessRuleException("ERR_NOT_FOUND", 404, "Lớp cũ hoặc lớp mới không thuộc đợt " + periodId);
        }

        String oldCourseId = oldReg.getSection().getCourse().getCourseId();
        String newCourseId = newSection.getCourse().getCourseId();
        if (!oldCourseId.equals(newCourseId)) {
            throw new BusinessRuleException("QT07", 422,
                    String.format("Đổi lớp chỉ áp dụng cho cùng học phần (%s != %s).", oldCourseId, newCourseId));
        }

        List<Registration> activeRegs = registrationRepository.findActiveByStudentAndPeriod(studentId, periodId);
        ValidationContext ctx = new ValidationContext(student, period, newSection, oldReg.getSection(), activeRegs, LocalDateTime.now());
        ValidationResult validation = ruleValidationService.validateSwitch(ctx);
        if (!validation.valid()) {
            throw new BusinessRuleException(validation.errorCode(), mapRuleToHttpStatus(validation.errorCode()), validation.message());
        }

        // Step 1: Reserve slot on new section atomically first (QT05 & QT07)
        boolean reservedNew = sectionRepository.atomicIncrementEnrollment(newSectionId);
        if (!reservedNew) {
            throw new BusinessRuleException("QT05", 409,
                    "Lớp mới " + newSectionId + " vừa hết chỗ; lớp cũ " + oldSectionId + " vẫn được giữ nguyên.");
        }

        // Step 2: Drop old registration and release its slot
        oldReg.markAsDropped();
        registrationRepository.save(oldReg);
        sectionRepository.atomicDecrementEnrollment(oldSectionId);

        // Step 3: Persist new registration in the same ACID transaction
        LocalDateTime now = LocalDateTime.now();
        Registration newReg = new Registration(
                generateRegistrationId(),
                student,
                newSection,
                now,
                now,
                RegistrationStatus.REGISTERED
        );
        Registration saved = registrationRepository.save(newReg);
        return toRegistrationDTO(saved);
    }

    private <T> T executeWithAudit(
            String studentId,
            String action,
            String targetId,
            Supplier<T> txAction,
            Function<T, String> successDetailFn) {
        try {
            T result = transactionTemplate.execute(status -> txAction.get());
            auditLogService.record(studentId, "STUDENT", action, targetId, "SUCCESS", successDetailFn.apply(result));
            return result;
        } catch (BusinessRuleException ex) {
            auditLogService.record(studentId, "STUDENT", action, targetId, ex.getErrorCode(), ex.getMessage());
            throw ex;
        }
    }

    public TimetableView getStudentTimetable(String studentId, String periodId) {
        RegistrationPeriod period = periodRepository.findById(periodId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy đợt đăng ký " + periodId));
        List<Registration> activeRegs = registrationRepository.findActiveByStudentAndPeriod(studentId, periodId);

        List<RegistrationDTO> items = activeRegs.stream()
                .map(this::toRegistrationDTO)
                .toList();
        int totalCredits = activeRegs.stream()
                .mapToInt(r -> r.getSection().getCourse().getCredits())
                .sum();
        boolean readOnly = !period.isOpen(LocalDateTime.now());
        boolean belowMin = totalCredits > 0 && !period.isWithinMinCredits(totalCredits);

        return new TimetableView(
                period.getPeriodId(),
                period.getSemesterId(),
                period.getStatus().name(),
                period.getOpenAt(),
                period.getCloseAt(),
                readOnly,
                totalCredits,
                period.getMinCredits(),
                period.getMaxCredits(),
                belowMin,
                items
        );
    }

    private int mapRuleToHttpStatus(String code) {
        return switch (code) {
            case "QT08" -> 403;
            case "QT02", "QT03" -> 422;
            case "QT01", "QT04", "QT05", "QT06" -> 409;
            default -> 400;
        };
    }

    private String generateRegistrationId() {
        return "REG_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    private PeriodDTO toPeriodDTO(RegistrationPeriod p) {
        return new PeriodDTO(
                p.getPeriodId(),
                p.getSemesterId(),
                p.getOpenAt(),
                p.getCloseAt(),
                p.getMinCredits(),
                p.getMaxCredits(),
                p.getStatus().name()
        );
    }

    private SectionDTO toSectionDTO(ClassSection s) {
        Course c = s.getCourse();
        List<String> prereqs = c.getPrerequisites().stream()
                .map(Course::getCourseId)
                .toList();
        return new SectionDTO(
                s.getSectionId(),
                s.getPeriod().getPeriodId(),
                c.getCourseId(),
                c.getCourseName(),
                c.getCredits(),
                prereqs,
                s.getInstructorName(),
                s.getMinSlots(),
                s.getMaxSlots(),
                s.getEnrolledCount(),
                s.getRemainingSlots(),
                s.getStatus().name(),
                s.getScheduleSlots().stream().map(this::toSlotDTO).toList()
        );
    }

    private RegistrationDTO toRegistrationDTO(Registration r) {
        ClassSection s = r.getSection();
        Course c = s.getCourse();
        return new RegistrationDTO(
                r.getRegistrationId(),
                s.getSectionId(),
                c.getCourseId(),
                c.getCourseName(),
                c.getCredits(),
                s.getInstructorName(),
                r.getStatus().name(),
                r.getRegisteredAt(),
                s.getScheduleSlots().stream().map(this::toSlotDTO).toList()
        );
    }

    private ScheduleSlotDTO toSlotDTO(ScheduleSlot slot) {
        return new ScheduleSlotDTO(
                slot.dayOfWeek(),
                slot.startPeriod(),
                slot.endPeriod(),
                slot.weekPattern(),
                slot.room(),
                slot.toDisplayString()
        );
    }
}
