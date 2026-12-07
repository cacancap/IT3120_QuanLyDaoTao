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
import vn.edu.it3120.registration.domain.enums.SectionStatus;
import vn.edu.it3120.registration.domain.exception.BusinessRuleException;
import vn.edu.it3120.registration.domain.model.ValidationContext;
import vn.edu.it3120.registration.domain.model.ValidationResult;
import vn.edu.it3120.registration.domain.repositories.IPeriodRepository;
import vn.edu.it3120.registration.domain.repositories.IRegistrationRepository;
import vn.edu.it3120.registration.domain.repositories.ISectionRepository;
import vn.edu.it3120.registration.domain.repositories.IStudentRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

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
        return searchOpenSections(null, null, periodId, keyword, onlyAvailable, null);
    }

    public List<SectionDTO> searchOpenSections(
            String actorId,
            String actorRole,
            String periodId,
            String keyword,
            boolean onlyAvailable,
            String switchFromSectionId) {
        String cleanPeriodId = trimOrEmpty(periodId);
        String cleanSwitchFromId = trimOrEmpty(switchFromSectionId);
        RegistrationPeriod period = periodRepository.findById(cleanPeriodId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy đợt đăng ký " + cleanPeriodId));

        if (!"STUDENT".equals(actorRole) || actorId == null || actorId.isBlank()) {
            return sectionRepository.searchOpenSections(cleanPeriodId, keyword, onlyAvailable).stream()
                    .map(this::toBasicSectionDTO)
                    .toList();
        }

        Student student = studentRepository.findById(actorId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy sinh viên " + actorId));
        List<Registration> activeRegs = registrationRepository.findActiveByStudentAndPeriod(actorId, cleanPeriodId);
        LocalDateTime now = LocalDateTime.now();

        if (!cleanSwitchFromId.isEmpty()) {
            Registration oldReg = activeRegs.stream()
                    .filter(r -> r.getSection().getSectionId().equals(cleanSwitchFromId))
                    .findFirst()
                    .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404,
                            "Không tìm thấy đăng ký hiệu lực cho lớp " + cleanSwitchFromId + " trong đợt " + cleanPeriodId));
            String courseId = oldReg.getSection().getCourse().getCourseId();
            return sectionRepository.searchOpenSections(cleanPeriodId, courseId, onlyAvailable).stream()
                    .filter(s -> s.getCourse().getCourseId().equals(courseId)
                            && !s.getSectionId().equals(cleanSwitchFromId)
                            && s.getStatus() == SectionStatus.OPEN)
                    .filter(s -> matchesKeyword(s, keyword))
                    .map(s -> toSwitchCandidateSectionDTO(s, student, period, oldReg.getSection(), activeRegs, now))
                    .toList();
        }

        Set<String> passedIds = student.getPassedCourseIds();
        Map<String, Registration> regBySection = activeRegs.stream()
                .collect(Collectors.toMap(r -> r.getSection().getSectionId(), Function.identity(), (a, b) -> a));
        Map<String, Registration> regByCourse = activeRegs.stream()
                .collect(Collectors.toMap(r -> r.getSection().getCourse().getCourseId(), Function.identity(), (a, b) -> a));

        return sectionRepository.searchOpenSections(cleanPeriodId, keyword, onlyAvailable).stream()
                .map(s -> toStudentSectionDTO(s, student, period, activeRegs, passedIds, regBySection, regByCourse, now))
                .toList();
    }

    public RegistrationDTO registerSection(String studentId, String sectionId, String periodId) {
        String cleanSectionId = trimOrEmpty(sectionId);
        String cleanPeriodId = trimOrEmpty(periodId);
        return executeWithAudit(
                studentId,
                "REGISTER_SECTION",
                cleanSectionId,
                () -> doRegisterSection(studentId, cleanSectionId, cleanPeriodId),
                res -> "Đăng ký thành công phiếu " + res.registrationId()
        );
    }

    private RegistrationDTO doRegisterSection(String studentId, String sectionId, String periodId) {
        RegistrationPeriod period = periodRepository.findByIdForShare(periodId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy đợt đăng ký " + periodId));
        // Lock the student row to serialize concurrent registration/drop/switch mutations for the same student (QT03/QT04/QT06)
        Student student = studentRepository.findByIdForUpdate(studentId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy sinh viên " + studentId));
        ClassSection targetSection = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy lớp học phần " + sectionId));

        if (!targetSection.getPeriod().getPeriodId().equals(periodId)) {
            throw new BusinessRuleException("ERR_NOT_FOUND", 404,
                    "Lớp học phần " + sectionId + " không thuộc đợt đăng ký " + periodId);
        }

        List<Registration> activeRegs = registrationRepository.findActiveByStudentAndPeriod(studentId, periodId);
        LocalDateTime now = LocalDateTime.now();
        ValidationContext ctx = new ValidationContext(student, period, targetSection, null, activeRegs, now);
        ValidationResult validation = ruleValidationService.validateRegistration(ctx);
        if (!validation.valid()) {
            throw new BusinessRuleException(validation.errorCode(), mapRuleToHttpStatus(validation.errorCode()), validation.message());
        }

        boolean incremented = sectionRepository.atomicIncrementEnrollment(sectionId);
        if (!incremented) {
            throw new BusinessRuleException("QT05", 409, "Lớp học phần " + sectionId + " đã đủ sĩ số tối đa.");
        }
        targetSection.incrementEnrollment();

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
            int totalCredits = sumCredits(activeRegs) + targetSection.getCourse().getCredits();
            return toRegistrationDTO(saved, period, totalCredits, now);
        } catch (DuplicateKeyException ex) {
            throw new BusinessRuleException("QT06", 409, "Bạn đã đăng ký lớp học phần " + sectionId + " rồi.");
        }
    }

    public DropResultDTO dropSection(String studentId, String sectionId, String periodId) {
        String cleanSectionId = trimOrEmpty(sectionId);
        String cleanPeriodId = trimOrEmpty(periodId);
        return executeWithAudit(
                studentId,
                "DROP_SECTION",
                cleanSectionId,
                () -> doDropSection(studentId, cleanSectionId, cleanPeriodId),
                res -> "Hủy lớp thành công, tín chỉ còn lại: " + res.remainingCredits()
        );
    }

    private DropResultDTO doDropSection(String studentId, String sectionId, String periodId) {
        RegistrationPeriod period = periodRepository.findByIdForShare(periodId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy đợt đăng ký " + periodId));
        Student student = studentRepository.findByIdForUpdate(studentId)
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
        if (!registrationRepository.markAsDroppedIfActive(activeReg.getRegistrationId(), activeReg.getUpdatedAt())) {
            throw new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy đăng ký hiệu lực cho lớp " + sectionId);
        }
        if (!sectionRepository.atomicDecrementEnrollment(sectionId)) {
            throw new IllegalStateException("Không thể hoàn trả sĩ số cho lớp " + sectionId + " vì enrolled_count đã bằng 0");
        }

        ClassSection updatedSection = sectionRepository.findById(sectionId).orElse(activeReg.getSection());
        int remainingCredits = sumCredits(registrationRepository.findActiveByStudentAndPeriod(studentId, periodId));
        boolean belowMin = !period.isWithinMinCredits(remainingCredits);
        String warning = buildDropWarningMessage(remainingCredits, period.getMinCredits());

        return new DropResultDTO(
                sectionId,
                remainingCredits,
                period.getMinCredits(),
                belowMin,
                warning,
                updatedSection.getEnrolledCount(),
                updatedSection.getRemainingSlots()
        );
    }

    public RegistrationDTO switchSection(String studentId, String oldSectionId, String newSectionId, String periodId) {
        String cleanOldId = trimOrEmpty(oldSectionId);
        String cleanNewId = trimOrEmpty(newSectionId);
        String cleanPeriodId = trimOrEmpty(periodId);
        return executeWithAudit(
                studentId,
                "SWITCH_SECTION",
                cleanOldId + "->" + cleanNewId,
                () -> doSwitchSection(studentId, cleanOldId, cleanNewId, cleanPeriodId),
                res -> "Đổi lớp thành công sang phiếu " + res.registrationId()
        );
    }

    private RegistrationDTO doSwitchSection(String studentId, String oldSectionId, String newSectionId, String periodId) {
        RegistrationPeriod period = periodRepository.findByIdForShare(periodId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy đợt đăng ký " + periodId));
        Student student = studentRepository.findByIdForUpdate(studentId)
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

        LocalDateTime now = LocalDateTime.now();
        ValidationResult periodCheck = ruleValidationService.validateDrop(
                new ValidationContext(student, period, newSection, oldReg.getSection(), List.of(), now));
        if (!periodCheck.valid()) {
            throw new BusinessRuleException(periodCheck.errorCode(), mapRuleToHttpStatus(periodCheck.errorCode()), periodCheck.message());
        }

        if (oldSectionId.equals(newSectionId)) {
            throw new BusinessRuleException("QT06", 409, "Lớp mới phải khác lớp học phần hiện tại (" + oldSectionId + ").");
        }

        String oldCourseId = oldReg.getSection().getCourse().getCourseId();
        String newCourseId = newSection.getCourse().getCourseId();
        if (!oldCourseId.equals(newCourseId)) {
            throw new BusinessRuleException("QT07", 422,
                    String.format("Đổi lớp chỉ áp dụng cho cùng học phần (%s != %s).", oldCourseId, newCourseId));
        }

        List<Registration> activeRegs = registrationRepository.findActiveByStudentAndPeriod(studentId, periodId);
        ValidationContext ctx = new ValidationContext(student, period, newSection, oldReg.getSection(), activeRegs, now);
        ValidationResult validation = ruleValidationService.validateSwitch(ctx);
        if (!validation.valid()) {
            throw new BusinessRuleException(validation.errorCode(), mapRuleToHttpStatus(validation.errorCode()), validation.message());
        }

        // Lock both sections in deterministic order before mutating to prevent A->B / B->A deadlocks
        sectionRepository.lockSectionsInOrder(List.of(oldSectionId, newSectionId));

        // Step 1: Reserve slot on new section atomically first (QT05 & QT07)
        boolean reservedNew = sectionRepository.atomicIncrementEnrollment(newSectionId);
        if (!reservedNew) {
            throw new BusinessRuleException("QT05", 409,
                    "Lớp mới " + newSectionId + " vừa hết chỗ; lớp cũ " + oldSectionId + " vẫn được giữ nguyên.");
        }
        newSection.incrementEnrollment();

        // Step 2: Drop old registration and release its slot
        oldReg.markAsDropped();
        if (!registrationRepository.markAsDroppedIfActive(oldReg.getRegistrationId(), oldReg.getUpdatedAt())) {
            throw new BusinessRuleException("ERR_NOT_FOUND", 404, "Bạn chưa đăng ký lớp cũ " + oldSectionId + ".");
        }
        if (!sectionRepository.atomicDecrementEnrollment(oldSectionId)) {
            throw new IllegalStateException("Không thể hoàn trả sĩ số cho lớp cũ " + oldSectionId);
        }

        // Step 3: Persist new registration in the same ACID transaction
        LocalDateTime regTime = LocalDateTime.now();
        Registration newReg = new Registration(
                generateRegistrationId(),
                student,
                newSection,
                regTime,
                regTime,
                RegistrationStatus.REGISTERED
        );
        Registration saved = registrationRepository.save(newReg);
        int totalCredits = sumCredits(registrationRepository.findActiveByStudentAndPeriod(studentId, periodId));
        return toRegistrationDTO(saved, period, totalCredits, regTime);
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
        String cleanPeriodId = trimOrEmpty(periodId);
        RegistrationPeriod period = periodRepository.findById(cleanPeriodId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404, "Không tìm thấy đợt đăng ký " + cleanPeriodId));
        List<Registration> activeRegs = registrationRepository.findActiveByStudentAndPeriod(studentId, cleanPeriodId);
        LocalDateTime now = LocalDateTime.now();

        int totalCredits = sumCredits(activeRegs);
        List<RegistrationDTO> items = activeRegs.stream()
                .map(r -> toRegistrationDTO(r, period, totalCredits, now))
                .toList();
        boolean readOnly = !period.isOpen(now);
        String readOnlyCode = resolveReadOnlyCode(period, now);
        boolean belowMin = totalCredits > 0 && !period.isWithinMinCredits(totalCredits);
        String creditWarningMessage = (!readOnly && belowMin)
                ? String.format("Tổng tín chỉ hiện tại (%d TC) đang thấp hơn mức tối thiểu của đợt (%d TC). Bạn nên đăng ký bổ sung trước khi đợt kết thúc.",
                        totalCredits, period.getMinCredits())
                : null;

        return new TimetableView(
                period.getPeriodId(),
                period.getSemesterId(),
                period.getStatus().name(),
                period.getOpenAt(),
                period.getCloseAt(),
                readOnly,
                readOnlyCode,
                totalCredits,
                period.getMinCredits(),
                period.getMaxCredits(),
                belowMin,
                creditWarningMessage,
                items
        );
    }

    private String resolveReadOnlyCode(RegistrationPeriod period, LocalDateTime now) {
        if (period.isFinalized()) {
            return "QT08";
        }
        return period.isOpen(now) ? null : "QT01";
    }

    private int sumCredits(List<Registration> regs) {
        return regs.stream()
                .mapToInt(r -> r.getSection().getCourse().getCredits())
                .sum();
    }

    private String buildDropWarningMessage(int remainingCredits, int minCredits) {
        if (remainingCredits >= minCredits) {
            return null;
        }
        return String.format("Lưu ý (QT03): Tổng tín chỉ còn lại (%d TC) đang thấp hơn mức tối thiểu (%d TC). Vui lòng đăng ký bổ sung trước khi đóng đợt.",
                remainingCredits, minCredits);
    }

    private boolean matchesKeyword(ClassSection section, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        String kw = keyword.trim().toLowerCase();
        return section.getSectionId().toLowerCase().contains(kw)
                || section.getCourse().getCourseId().toLowerCase().contains(kw)
                || section.getCourse().getCourseName().toLowerCase().contains(kw)
                || section.getInstructorName().toLowerCase().contains(kw);
    }

    private int mapRuleToHttpStatus(String code) {
        return switch (code) {
            case "QT08" -> 403;
            case "QT02", "QT03" -> 422;
            case "QT01", "QT04", "QT05", "QT06" -> 409;
            default -> 400;
        };
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private String generateRegistrationId() {
        return "REG_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    private PeriodDTO toPeriodDTO(RegistrationPeriod p) {
        boolean openNow = p.isOpen(LocalDateTime.now());
        return new PeriodDTO(
                p.getPeriodId(),
                p.getSemesterId(),
                p.getOpenAt(),
                p.getCloseAt(),
                p.getMinCredits(),
                p.getMaxCredits(),
                p.getStatus().name(),
                openNow,
                !openNow
        );
    }

    private SectionDTO toBasicSectionDTO(ClassSection s) {
        Course c = s.getCourse();
        RegistrationPeriod period = s.getPeriod();
        LocalDateTime now = LocalDateTime.now();
        boolean periodReadOnly = !period.isOpen(now);
        boolean sectionOpen = s.getStatus() == SectionStatus.OPEN;
        boolean full = s.getEnrolledCount() >= s.getMaxSlots();
        List<String> prereqs = c.getPrerequisites().stream()
                .map(Course::getCourseId)
                .toList();
        return new SectionDTO(
                s.getSectionId(),
                period.getPeriodId(),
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
                s.getScheduleSlots().stream().map(this::toSlotDTO).toList(),
                periodReadOnly,
                resolveReadOnlyCode(period, now),
                sectionOpen,
                full,
                false,
                null,
                null,
                List.of(),
                false,
                false,
                false,
                false,
                0,
                period.getMinCredits(),
                false,
                null,
                null,
                null
        );
    }

    private SectionDTO toStudentSectionDTO(
            ClassSection s,
            Student student,
            RegistrationPeriod period,
            List<Registration> activeRegs,
            Set<String> passedIds,
            Map<String, Registration> regBySection,
            Map<String, Registration> regByCourse,
            LocalDateTime now) {
        Course c = s.getCourse();
        List<String> prereqs = c.getPrerequisites().stream().map(Course::getCourseId).toList();
        List<String> missingPrereqs = c.findMissingPrerequisites(passedIds).stream().map(Course::getCourseId).toList();

        boolean periodOpen = period.isOpen(now);
        boolean periodReadOnly = !periodOpen;
        String periodReadOnlyCode = resolveReadOnlyCode(period, now);
        boolean sectionOpen = s.getStatus() == SectionStatus.OPEN;
        boolean full = s.getEnrolledCount() >= s.getMaxSlots();

        Registration exactReg = regBySection.get(s.getSectionId());
        Registration sameCourseReg = regByCourse.get(c.getCourseId());
        boolean isRegistered = exactReg != null;
        String sameCourseOtherSectionId = (!isRegistered && sameCourseReg != null) ? sameCourseReg.getSection().getSectionId() : null;

        boolean canDrop = isRegistered && ruleValidationService.validateDrop(
                new ValidationContext(student, period, s, s, activeRegs, now)).valid();
        boolean canSwitch = isRegistered && periodOpen;
        int totalCredits = sumCredits(activeRegs);
        int remainingIfDropped = isRegistered ? Math.max(0, totalCredits - c.getCredits()) : 0;
        boolean dropBelowMin = isRegistered && !period.isWithinMinCredits(remainingIfDropped);
        String dropWarning = isRegistered ? buildDropWarningMessage(remainingIfDropped, period.getMinCredits()) : null;

        boolean canRegister = false;
        boolean canSwitchFromSameCourse = false;
        String blockCode = null;
        String blockReason = null;

        if (!isRegistered) {
            if (sameCourseReg != null) {
                ValidationResult switchRes = ruleValidationService.validateSwitch(
                        new ValidationContext(student, period, s, sameCourseReg.getSection(), activeRegs, now));
                canSwitchFromSameCourse = switchRes.valid();
                if (!switchRes.valid()) {
                    blockCode = switchRes.errorCode();
                    blockReason = switchRes.message();
                }
            } else {
                ValidationResult regRes = ruleValidationService.validateRegistration(
                        new ValidationContext(student, period, s, null, activeRegs, now));
                canRegister = regRes.valid();
                if (!regRes.valid()) {
                    blockCode = regRes.errorCode();
                    blockReason = regRes.message();
                }
            }
        }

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
                s.getScheduleSlots().stream().map(this::toSlotDTO).toList(),
                periodReadOnly,
                periodReadOnlyCode,
                sectionOpen,
                full,
                isRegistered,
                exactReg != null ? exactReg.getRegistrationId() : null,
                sameCourseOtherSectionId,
                missingPrereqs,
                canRegister,
                canSwitchFromSameCourse,
                canSwitch,
                canDrop,
                remainingIfDropped,
                period.getMinCredits(),
                dropBelowMin,
                dropWarning,
                blockCode,
                blockReason
        );
    }

    private SectionDTO toSwitchCandidateSectionDTO(
            ClassSection s,
            Student student,
            RegistrationPeriod period,
            ClassSection oldSection,
            List<Registration> activeRegs,
            LocalDateTime now) {
        Course c = s.getCourse();
        List<String> prereqs = c.getPrerequisites().stream().map(Course::getCourseId).toList();
        List<String> missingPrereqs = c.findMissingPrerequisites(student.getPassedCourseIds()).stream().map(Course::getCourseId).toList();
        ValidationResult switchRes = ruleValidationService.validateSwitch(
                new ValidationContext(student, period, s, oldSection, activeRegs, now));
        boolean periodReadOnly = !period.isOpen(now);
        boolean sectionOpen = s.getStatus() == SectionStatus.OPEN;
        boolean full = s.getEnrolledCount() >= s.getMaxSlots();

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
                s.getScheduleSlots().stream().map(this::toSlotDTO).toList(),
                periodReadOnly,
                resolveReadOnlyCode(period, now),
                sectionOpen,
                full,
                false,
                null,
                oldSection.getSectionId(),
                missingPrereqs,
                false,
                switchRes.valid(),
                false,
                false,
                0,
                period.getMinCredits(),
                false,
                null,
                switchRes.valid() ? null : switchRes.errorCode(),
                switchRes.valid() ? null : switchRes.message()
        );
    }

    private RegistrationDTO toRegistrationDTO(
            Registration r,
            RegistrationPeriod period,
            int totalCreditsInPeriod,
            LocalDateTime now) {
        ClassSection s = r.getSection();
        Course c = s.getCourse();
        boolean periodOpen = period.isOpen(now);
        int remainingIfDropped = Math.max(0, totalCreditsInPeriod - c.getCredits());
        boolean belowMinIfDropped = !period.isWithinMinCredits(remainingIfDropped);
        return new RegistrationDTO(
                r.getRegistrationId(),
                s.getSectionId(),
                c.getCourseId(),
                c.getCourseName(),
                c.getCredits(),
                s.getInstructorName(),
                r.getStatus().name(),
                r.getRegisteredAt(),
                s.getScheduleSlots().stream().map(this::toSlotDTO).toList(),
                s.getEnrolledCount(),
                s.getRemainingSlots(),
                totalCreditsInPeriod,
                periodOpen,
                periodOpen,
                remainingIfDropped,
                belowMinIfDropped,
                buildDropWarningMessage(remainingIfDropped, period.getMinCredits())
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
