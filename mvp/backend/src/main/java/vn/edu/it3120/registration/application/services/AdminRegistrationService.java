package vn.edu.it3120.registration.application.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import vn.edu.it3120.registration.api.dto.PeriodDTO;
import vn.edu.it3120.registration.api.dto.ScheduleSlotDTO;
import vn.edu.it3120.registration.api.dto.SectionDTO;
import vn.edu.it3120.registration.api.dto.admin.ClassRosterDTO;
import vn.edu.it3120.registration.api.dto.admin.CourseOptionDTO;
import vn.edu.it3120.registration.api.dto.admin.FinalizePeriodResultDTO;
import vn.edu.it3120.registration.api.dto.admin.PeriodConfigRequest;
import vn.edu.it3120.registration.api.dto.admin.PeriodStatisticsDTO;
import vn.edu.it3120.registration.api.dto.admin.RosterStudentDTO;
import vn.edu.it3120.registration.api.dto.admin.ScheduleSlotInput;
import vn.edu.it3120.registration.api.dto.admin.SectionDecisionResultDTO;
import vn.edu.it3120.registration.api.dto.admin.SectionStatDTO;
import vn.edu.it3120.registration.api.dto.admin.SectionUpsertRequest;
import vn.edu.it3120.registration.domain.entities.ClassSection;
import vn.edu.it3120.registration.domain.entities.Course;
import vn.edu.it3120.registration.domain.entities.Registration;
import vn.edu.it3120.registration.domain.entities.RegistrationPeriod;
import vn.edu.it3120.registration.domain.entities.ScheduleSlot;
import vn.edu.it3120.registration.domain.entities.Student;
import vn.edu.it3120.registration.domain.enums.PeriodStatus;
import vn.edu.it3120.registration.domain.enums.RegistrationStatus;
import vn.edu.it3120.registration.domain.enums.SectionStatus;
import vn.edu.it3120.registration.domain.exception.BusinessRuleException;
import vn.edu.it3120.registration.domain.exception.InvalidScheduleFormatException;
import vn.edu.it3120.registration.domain.repositories.ICourseRepository;
import vn.edu.it3120.registration.domain.repositories.IPeriodRepository;
import vn.edu.it3120.registration.domain.repositories.IRegistrationRepository;
import vn.edu.it3120.registration.domain.repositories.ISectionRepository;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

@Service
public class AdminRegistrationService {

    private static final DateTimeFormatter CSV_DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ICourseRepository courseRepository;
    private final IPeriodRepository periodRepository;
    private final ISectionRepository sectionRepository;
    private final IRegistrationRepository registrationRepository;
    private final AuditLogService auditLogService;
    private final TransactionTemplate transactionTemplate;

    public AdminRegistrationService(
            ICourseRepository courseRepository,
            IPeriodRepository periodRepository,
            ISectionRepository sectionRepository,
            IRegistrationRepository registrationRepository,
            AuditLogService auditLogService,
            TransactionTemplate transactionTemplate) {
        this.courseRepository = courseRepository;
        this.periodRepository = periodRepository;
        this.sectionRepository = sectionRepository;
        this.registrationRepository = registrationRepository;
        this.auditLogService = auditLogService;
        this.transactionTemplate = transactionTemplate;
    }

    public List<CourseOptionDTO> listCourses() {
        return courseRepository.findAll().stream()
                .map(c -> new CourseOptionDTO(
                        c.getCourseId(),
                        c.getCourseName(),
                        c.getCredits(),
                        c.getPrerequisites().stream().map(Course::getCourseId).toList()
                ))
                .toList();
    }

    public PeriodDTO upsertPeriod(String staffId, String periodId, PeriodConfigRequest req) {
        if (!req.openAt().isBefore(req.closeAt())) {
            throw new BusinessRuleException("ERR_VALIDATION", 400, "Thời điểm mở cổng phải trước thời điểm đóng cổng.");
        }
        if (req.minCredits() > req.maxCredits()) {
            throw new BusinessRuleException("ERR_VALIDATION", 400, "Số tín chỉ tối thiểu không được vượt quá tối đa.");
        }

        return executeAdminWithAudit(
                staffId,
                "UPSERT_PERIOD",
                periodId,
                () -> {
                    Optional<RegistrationPeriod> existingOpt = periodRepository.findById(periodId);
                    RegistrationPeriod period;
                    if (existingOpt.isPresent()) {
                        period = existingOpt.get();
                        if (period.isFinalized()) {
                            throw new BusinessRuleException("QT08", 403,
                                    "Đợt đăng ký " + periodId + " đã chốt chính thức (FINALIZED), không thể chỉnh sửa.");
                        }
                        period.updateConfig(req.openAt(), req.closeAt(), req.minCredits(), req.maxCredits());
                        if (req.status() != null && !req.status().isBlank()) {
                            applyPeriodStatus(period, req.status());
                        }
                    } else {
                        PeriodStatus initialStatus = parseNonFinalizedStatus(req.status(), PeriodStatus.DRAFT);
                        period = new RegistrationPeriod(
                                periodId.trim(),
                                staffId,
                                req.semesterId().trim(),
                                req.openAt(),
                                req.closeAt(),
                                req.minCredits(),
                                req.maxCredits(),
                                initialStatus
                        );
                    }
                    RegistrationPeriod saved = periodRepository.save(period);
                    return toPeriodDTO(saved);
                },
                dto -> "Lưu cấu hình đợt " + dto.periodId() + " (" + dto.status() + ")"
        );
    }

    public PeriodDTO updatePeriodStatus(String staffId, String periodId, String rawStatus) {
        return executeAdminWithAudit(
                staffId,
                "UPDATE_PERIOD_STATUS",
                periodId,
                () -> {
                    RegistrationPeriod period = periodRepository.findById(periodId)
                            .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404,
                                    "Không tìm thấy đợt đăng ký " + periodId));
                    if (period.isFinalized()) {
                        throw new BusinessRuleException("QT08", 403,
                                "Đợt đăng ký " + periodId + " đã chốt chính thức (FINALIZED), không thể đổi trạng thái.");
                    }
                    applyPeriodStatus(period, rawStatus);
                    return toPeriodDTO(periodRepository.save(period));
                },
                dto -> "Chuyển trạng thái đợt sang " + dto.status()
        );
    }

    public SectionDTO createSection(String staffId, SectionUpsertRequest req) {
        String sectionId = req.sectionId() == null ? "" : req.sectionId().trim();
        if (sectionId.isEmpty()) {
            throw new BusinessRuleException("ERR_VALIDATION", 400, "Mã lớp học phần (sectionId) không được để trống.");
        }
        if (req.minSlots() > req.maxSlots()) {
            throw new BusinessRuleException("ERR_VALIDATION", 422, "Sĩ số tối thiểu không được vượt quá sĩ số tối đa.");
        }
        List<ScheduleSlot> slots = buildScheduleSlots(req.scheduleSlots());

        return executeAdminWithAudit(
                staffId,
                "CREATE_SECTION",
                sectionId,
                () -> {
                    RegistrationPeriod period = periodRepository.findById(req.periodId())
                            .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404,
                                    "Không tìm thấy đợt đăng ký " + req.periodId()));
                    if (period.isFinalized()) {
                        throw new BusinessRuleException("QT08", 403,
                                "Đợt " + period.getPeriodId() + " đã chốt FINALIZED, không thể mở thêm lớp mới.");
                    }
                    if (sectionRepository.findById(sectionId).isPresent()) {
                        throw new BusinessRuleException("QT06", 409,
                                "Mã lớp học phần " + sectionId + " đã tồn tại trong hệ thống.");
                    }
                    Course course = courseRepository.findById(req.courseId())
                            .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404,
                                    "Không tìm thấy học phần " + req.courseId()));

                    ClassSection created = new ClassSection(
                            sectionId,
                            period,
                            course,
                            null,
                            req.instructorName().trim(),
                            req.minSlots(),
                            req.maxSlots(),
                            0,
                            SectionStatus.OPEN,
                            slots
                    );
                    return toSectionDTO(sectionRepository.save(created));
                },
                dto -> "Tạo mới lớp " + dto.sectionId() + " (" + dto.courseId() + ")"
        );
    }

    public SectionDTO updateSection(String staffId, String sectionId, SectionUpsertRequest req) {
        if (req.minSlots() > req.maxSlots()) {
            throw new BusinessRuleException("ERR_VALIDATION", 422, "Sĩ số tối thiểu không được vượt quá sĩ số tối đa.");
        }
        List<ScheduleSlot> slots = buildScheduleSlots(req.scheduleSlots());

        return executeAdminWithAudit(
                staffId,
                "UPDATE_SECTION",
                sectionId,
                () -> {
                    ClassSection section = sectionRepository.findById(sectionId)
                            .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404,
                                    "Không tìm thấy lớp học phần " + sectionId));
                    if (section.getPeriod().isFinalized()) {
                        throw new BusinessRuleException("QT08", 403,
                                "Đợt " + section.getPeriod().getPeriodId() + " đã chốt FINALIZED, không thể chỉnh sửa lớp.");
                    }
                    if (section.getStatus() == SectionStatus.CANCELLED) {
                        throw new BusinessRuleException("QT01", 409,
                                "Lớp học phần " + sectionId + " đã bị hủy, không thể cập nhật.");
                    }
                    if (req.maxSlots() < section.getEnrolledCount()) {
                        throw new BusinessRuleException("ERR_VALIDATION", 422,
                                String.format("Sĩ số tối đa (%d) không thể nhỏ hơn số sinh viên đã đăng ký (%d).",
                                        req.maxSlots(), section.getEnrolledCount()));
                    }
                    section.updateDetails(req.instructorName().trim(), req.minSlots(), req.maxSlots(), slots);
                    return toSectionDTO(sectionRepository.save(section));
                },
                dto -> "Cập nhật thông tin lớp " + dto.sectionId()
        );
    }

    public SectionDTO updateSectionCapacity(String staffId, String sectionId, int newMax) {
        return executeAdminWithAudit(
                staffId,
                "UPDATE_CAPACITY",
                sectionId,
                () -> {
                    ClassSection section = sectionRepository.findById(sectionId)
                            .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404,
                                    "Không tìm thấy lớp học phần " + sectionId));
                    if (section.getPeriod().isFinalized()) {
                        throw new BusinessRuleException("QT08", 403,
                                "Đợt " + section.getPeriod().getPeriodId() + " đã chốt FINALIZED, không thể điều chỉnh sĩ số.");
                    }
                    if (section.getStatus() == SectionStatus.CANCELLED) {
                        throw new BusinessRuleException("QT01", 409,
                                "Lớp học phần " + sectionId + " đã bị hủy.");
                    }
                    if (newMax < section.getEnrolledCount()) {
                        throw new BusinessRuleException("ERR_VALIDATION", 422,
                                String.format("Sĩ số tối đa mới (%d) phải lớn hơn hoặc bằng sĩ số hiện tại (%d).",
                                        newMax, section.getEnrolledCount()));
                    }
                    section.updateMaxCapacity(newMax);
                    return toSectionDTO(sectionRepository.save(section));
                },
                dto -> "Điều chỉnh maxSlots=" + dto.maxSlots()
        );
    }

    public PeriodStatisticsDTO getPeriodStatistics(String periodId) {
        RegistrationPeriod period = periodRepository.findById(periodId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404,
                        "Không tìm thấy đợt đăng ký " + periodId));
        List<ClassSection> sections = sectionRepository.findAllByPeriod(periodId);
        List<SectionStatDTO> stats = sections.stream().map(this::toSectionStatDTO).toList();

        int openCount = 0;
        int confirmedCount = 0;
        int cancelledCount = 0;
        int fullCount = 0;
        int underEnrolledCount = 0;
        int totalEnrollments = 0;

        for (ClassSection s : sections) {
            if (s.getStatus() == SectionStatus.OPEN) openCount++;
            if (s.getStatus() == SectionStatus.CONFIRMED) confirmedCount++;
            if (s.getStatus() == SectionStatus.CANCELLED) cancelledCount++;
            if (s.getStatus() != SectionStatus.CANCELLED && s.getEnrolledCount() >= s.getMaxSlots()) fullCount++;
            if (s.getStatus() == SectionStatus.OPEN && s.isUnderEnrolled()) underEnrolledCount++;
            if (s.getStatus() != SectionStatus.CANCELLED) totalEnrollments += s.getEnrolledCount();
        }

        return new PeriodStatisticsDTO(
                toPeriodDTO(period),
                sections.size(),
                openCount,
                confirmedCount,
                cancelledCount,
                fullCount,
                underEnrolledCount,
                totalEnrollments,
                stats
        );
    }

    public List<SectionStatDTO> getUnderEnrolledSections(String periodId) {
        periodRepository.findById(periodId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404,
                        "Không tìm thấy đợt đăng ký " + periodId));
        return sectionRepository.findUnderEnrolledByPeriod(periodId).stream()
                .map(this::toSectionStatDTO)
                .toList();
    }

    public SectionDecisionResultDTO decideUnderEnrolledSection(String staffId, String sectionId, boolean keepOpen) {
        String action = keepOpen ? "CONFIRM_SECTION" : "CANCEL_UNDER_ENROLLED_SECTION";
        return executeAdminWithAudit(
                staffId,
                action,
                sectionId,
                () -> {
                    ClassSection section = sectionRepository.findById(sectionId)
                            .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404,
                                    "Không tìm thấy lớp học phần " + sectionId));
                    if (section.getPeriod().isFinalized()) {
                        throw new BusinessRuleException("QT08", 403,
                                "Đợt " + section.getPeriod().getPeriodId() + " đã chốt FINALIZED, không thể thay đổi trạng thái lớp.");
                    }
                    if (section.getStatus() == SectionStatus.CANCELLED) {
                        throw new BusinessRuleException("QT01", 409,
                                "Lớp học phần " + sectionId + " đã bị hủy trước đó.");
                    }

                    int affected = 0;
                    if (keepOpen) {
                        section.confirmOpen(staffId);
                        sectionRepository.save(section);
                    } else {
                        section.cancelSection(staffId);
                        sectionRepository.save(section);
                        affected = registrationRepository.batchUpdateStatusBySection(
                                sectionId, RegistrationStatus.CANCELLED);
                    }
                    return new SectionDecisionResultDTO(sectionId, section.getStatus().name(), affected);
                },
                res -> keepOpen
                        ? "Giữ mở lớp (CONFIRMED)"
                        : "Hủy lớp thiếu sĩ số (CANCELLED), ảnh hưởng " + res.affectedRegistrations() + " phiếu ĐK"
        );
    }

    public FinalizePeriodResultDTO finalizePeriod(String staffId, String periodId) {
        return executeAdminWithAudit(
                staffId,
                "FINALIZE_PERIOD",
                periodId,
                () -> {
                    RegistrationPeriod period = periodRepository.findById(periodId)
                            .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404,
                                    "Không tìm thấy đợt đăng ký " + periodId));
                    if (period.isFinalized()) {
                        throw new BusinessRuleException("QT08", 403,
                                "Đợt đăng ký " + periodId + " đã chốt FINALIZED trước đó.");
                    }
                    if (period.getStatus() != PeriodStatus.CLOSED) {
                        throw new BusinessRuleException("QT01", 409,
                                "Cần đóng đợt đăng ký (CLOSED) trước khi chốt chính thức (FINALIZED).");
                    }

                    List<ClassSection> sections = sectionRepository.findAllByPeriod(periodId);
                    int confirmedCount = 0;
                    int cancelledCount = 0;
                    for (ClassSection s : sections) {
                        if (s.getStatus() == SectionStatus.OPEN) {
                            s.confirmOpen(staffId);
                            sectionRepository.save(s);
                        }
                        if (s.getStatus() == SectionStatus.CONFIRMED) {
                            confirmedCount++;
                        } else if (s.getStatus() == SectionStatus.CANCELLED) {
                            cancelledCount++;
                        }
                    }

                    period.finalizePeriod();
                    periodRepository.save(period);

                    List<ClassRosterDTO> rosters = sections.stream()
                            .filter(s -> s.getStatus() == SectionStatus.CONFIRMED)
                            .map(this::buildRosterDTO)
                            .toList();
                    int totalStudents = rosters.stream()
                            .mapToInt(r -> r.students().size())
                            .sum();

                    return new FinalizePeriodResultDTO(
                            periodId,
                            period.getStatus().name(),
                            confirmedCount,
                            cancelledCount,
                            totalStudents,
                            rosters
                    );
                },
                res -> String.format("Chốt chính thức đợt %s: %d lớp CONFIRMED, %d lớp CANCELLED",
                        res.periodId(), res.confirmedSections(), res.cancelledSections())
        );
    }

    public String exportPeriodRosterCsv(String periodId) {
        periodRepository.findById(periodId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404,
                        "Không tìm thấy đợt đăng ký " + periodId));
        List<ClassRosterDTO> rosters = sectionRepository.findAllByPeriod(periodId).stream()
                .filter(s -> s.getStatus() != SectionStatus.CANCELLED)
                .map(this::buildRosterDTO)
                .toList();
        return renderRostersToCsv(rosters);
    }

    public String exportSectionRosterCsv(String sectionId) {
        ClassSection section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new BusinessRuleException("ERR_NOT_FOUND", 404,
                        "Không tìm thấy lớp học phần " + sectionId));
        return renderRostersToCsv(List.of(buildRosterDTO(section)));
    }

    private ClassRosterDTO buildRosterDTO(ClassSection section) {
        List<Registration> regs = registrationRepository.findActiveBySection(section.getSectionId());
        List<RosterStudentDTO> students = regs.stream()
                .map(reg -> {
                    Student st = reg.getStudent();
                    return new RosterStudentDTO(
                            st.getUserId(),
                            st.getFullName(),
                            st.getEmail(),
                            st.getMajor(),
                            st.getCohort(),
                            reg.getRegisteredAt()
                    );
                })
                .toList();

        return new ClassRosterDTO(
                section.getPeriod().getPeriodId(),
                section.getSectionId(),
                section.getCourse().getCourseId(),
                section.getCourse().getCourseName(),
                section.getCourse().getCredits(),
                section.getInstructorName(),
                section.getStatus().name(),
                section.getEnrolledCount(),
                section.getMaxSlots(),
                students
        );
    }

    private String renderRostersToCsv(List<ClassRosterDTO> rosters) {
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF'); // UTF-8 BOM for clean Vietnamese display in Excel
        sb.append("MaDot,MaLop,MaHP,TenHocPhan,SoTC,GiangVien,TrangThaiLop,MSSV,HoTen,Nganh,Khoa,Email,ThoiDiemDangKy\r\n");

        for (ClassRosterDTO roster : rosters) {
            for (RosterStudentDTO st : roster.students()) {
                sb.append(csvCell(roster.periodId())).append(',')
                        .append(csvCell(roster.sectionId())).append(',')
                        .append(csvCell(roster.courseId())).append(',')
                        .append(csvCell(roster.courseName())).append(',')
                        .append(roster.credits()).append(',')
                        .append(csvCell(roster.instructorName())).append(',')
                        .append(csvCell(roster.status())).append(',')
                        .append(csvCell(st.studentId())).append(',')
                        .append(csvCell(st.fullName())).append(',')
                        .append(csvCell(st.major())).append(',')
                        .append(csvCell(st.cohort())).append(',')
                        .append(csvCell(st.email())).append(',')
                        .append(csvCell(st.registeredAt() == null ? "" : CSV_DT_FMT.format(st.registeredAt())))
                        .append("\r\n");
            }
        }
        return sb.toString();
    }

    private String csvCell(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n") || escaped.contains("\r")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }

    private void applyPeriodStatus(RegistrationPeriod period, String rawStatus) {
        PeriodStatus target = parseNonFinalizedStatus(rawStatus, null);
        if (target == PeriodStatus.OPEN) {
            period.openPeriod();
        } else if (target == PeriodStatus.CLOSED) {
            period.closePeriod();
        } else if (target == PeriodStatus.DRAFT) {
            throw new BusinessRuleException("ERR_VALIDATION", 400,
                    "Không thể đưa đợt đã tồn tại quay về trạng thái DRAFT; chỉ hỗ trợ OPEN hoặc CLOSED.");
        }
    }

    private PeriodStatus parseNonFinalizedStatus(String rawStatus, PeriodStatus fallback) {
        if (rawStatus == null || rawStatus.isBlank()) {
            return fallback;
        }
        try {
            PeriodStatus parsed = PeriodStatus.valueOf(rawStatus.trim().toUpperCase());
            if (parsed == PeriodStatus.FINALIZED) {
                throw new BusinessRuleException("QT08", 400,
                        "Không thể đặt trực tiếp trạng thái FINALIZED; vui lòng dùng thao tác Chốt đợt chính thức.");
            }
            return parsed;
        } catch (IllegalArgumentException ex) {
            throw new BusinessRuleException("ERR_VALIDATION", 400, "Trạng thái đợt không hợp lệ: " + rawStatus);
        }
    }

    private List<ScheduleSlot> buildScheduleSlots(List<ScheduleSlotInput> inputs) {
        try {
            return inputs.stream()
                    .map(in -> new ScheduleSlot(
                            in.dayOfWeek(),
                            in.startPeriod(),
                            in.endPeriod(),
                            in.weekPattern(),
                            in.room()
                    ))
                    .toList();
        } catch (InvalidScheduleFormatException ex) {
            throw new BusinessRuleException("ERR_VALIDATION", 400, ex.getMessage());
        }
    }

    private <T> T executeAdminWithAudit(
            String staffId,
            String action,
            String targetId,
            Supplier<T> txAction,
            Function<T, String> successDetailFn) {
        try {
            T result = transactionTemplate.execute(status -> txAction.get());
            auditLogService.record(staffId, "ACADEMIC_STAFF", action, targetId, "SUCCESS",
                    successDetailFn.apply(result));
            return result;
        } catch (BusinessRuleException ex) {
            auditLogService.record(staffId, "ACADEMIC_STAFF", action, targetId, ex.getErrorCode(), ex.getMessage());
            throw ex;
        }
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
        List<String> prereqs = c.getPrerequisites().stream().map(Course::getCourseId).toList();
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

    private SectionStatDTO toSectionStatDTO(ClassSection s) {
        Course c = s.getCourse();
        double fillRate = s.getMaxSlots() > 0
                ? Math.round((s.getEnrolledCount() * 1000.0) / s.getMaxSlots()) / 10.0
                : 0.0;
        boolean underEnrolled = s.getStatus() == SectionStatus.OPEN && s.isUnderEnrolled();
        boolean full = s.getStatus() != SectionStatus.CANCELLED && s.getEnrolledCount() >= s.getMaxSlots();
        return new SectionStatDTO(
                s.getSectionId(),
                c.getCourseId(),
                c.getCourseName(),
                c.getCredits(),
                s.getInstructorName(),
                s.getMinSlots(),
                s.getMaxSlots(),
                s.getEnrolledCount(),
                fillRate,
                s.getStatus().name(),
                underEnrolled,
                full,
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
