package vn.edu.it3120.registration.api.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.it3120.registration.api.dto.ActionResult;
import vn.edu.it3120.registration.api.dto.PeriodDTO;
import vn.edu.it3120.registration.api.dto.SectionDTO;
import vn.edu.it3120.registration.api.dto.admin.CourseOptionDTO;
import vn.edu.it3120.registration.api.dto.admin.FinalizePeriodResultDTO;
import vn.edu.it3120.registration.api.dto.admin.PeriodConfigRequest;
import vn.edu.it3120.registration.api.dto.admin.PeriodStatisticsDTO;
import vn.edu.it3120.registration.api.dto.admin.PeriodStatusRequest;
import vn.edu.it3120.registration.api.dto.admin.SectionDecisionRequest;
import vn.edu.it3120.registration.api.dto.admin.SectionDecisionResultDTO;
import vn.edu.it3120.registration.api.dto.admin.SectionStatDTO;
import vn.edu.it3120.registration.api.dto.admin.SectionUpsertRequest;
import vn.edu.it3120.registration.api.dto.admin.UpdateCapacityRequest;
import vn.edu.it3120.registration.application.services.AdminRegistrationService;
import vn.edu.it3120.registration.infrastructure.security.AuthenticatedUser;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
public class TrainingAdminController {

    private final AdminRegistrationService adminService;

    public TrainingAdminController(AdminRegistrationService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/ping")
    public ActionResult<String> ping() {
        return ActionResult.ok("Admin API sẵn sàng", "pong");
    }

    @GetMapping("/courses")
    public ActionResult<List<CourseOptionDTO>> listCourses() {
        return ActionResult.ok("Danh mục học phần", adminService.listCourses());
    }

    @PutMapping("/periods/{periodId}")
    public ActionResult<PeriodDTO> upsertPeriod(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable String periodId,
            @Valid @RequestBody PeriodConfigRequest req) {
        PeriodDTO dto = adminService.upsertPeriod(user.userId(), periodId, req);
        return ActionResult.ok("Lưu cấu hình đợt đăng ký thành công", dto);
    }

    @PatchMapping("/periods/{periodId}/status")
    public ActionResult<PeriodDTO> updatePeriodStatus(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable String periodId,
            @Valid @RequestBody PeriodStatusRequest req) {
        PeriodDTO dto = adminService.updatePeriodStatus(user.userId(), periodId, req.status());
        return ActionResult.ok("Cập nhật trạng thái đợt thành công", dto);
    }

    @PostMapping("/sections")
    public ResponseEntity<ActionResult<SectionDTO>> createSection(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody SectionUpsertRequest req) {
        SectionDTO created = adminService.createSection(user.userId(), req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ActionResult.ok("Tạo lớp học phần thành công", created));
    }

    @PutMapping("/sections/{sectionId}")
    public ActionResult<SectionDTO> updateSection(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable String sectionId,
            @Valid @RequestBody SectionUpsertRequest req) {
        SectionDTO updated = adminService.updateSection(user.userId(), sectionId, req);
        return ActionResult.ok("Cập nhật lớp học phần thành công", updated);
    }

    @PatchMapping("/sections/{sectionId}/capacity")
    public ActionResult<SectionDTO> updateSectionCapacity(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable String sectionId,
            @Valid @RequestBody UpdateCapacityRequest req) {
        SectionDTO updated = adminService.updateSectionCapacity(user.userId(), sectionId, req.newMax());
        return ActionResult.ok("Điều chỉnh sĩ số tối đa thành công", updated);
    }

    @GetMapping("/periods/{periodId}/statistics")
    public ActionResult<PeriodStatisticsDTO> getPeriodStatistics(@PathVariable String periodId) {
        return ActionResult.ok("Thống kê sĩ số đợt đăng ký", adminService.getPeriodStatistics(periodId));
    }

    @GetMapping("/periods/{periodId}/under-enrolled")
    public ActionResult<List<SectionStatDTO>> getUnderEnrolledSections(@PathVariable String periodId) {
        return ActionResult.ok("Danh sách lớp thiếu sĩ số tối thiểu", adminService.getUnderEnrolledSections(periodId));
    }

    @PatchMapping("/sections/{sectionId}/decision")
    public ActionResult<SectionDecisionResultDTO> decideUnderEnrolledSection(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable String sectionId,
            @RequestBody SectionDecisionRequest req) {
        SectionDecisionResultDTO res = adminService.decideUnderEnrolledSection(user.userId(), sectionId, req.keepOpen());
        String msg = req.keepOpen()
                ? "Đã xác nhận giữ mở lớp " + sectionId
                : "Đã đóng lớp " + sectionId + " và hủy các phiếu đăng ký liên quan";
        return ActionResult.ok(msg, res);
    }

    @PostMapping("/periods/{periodId}/finalize")
    public ActionResult<FinalizePeriodResultDTO> finalizePeriod(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable String periodId) {
        FinalizePeriodResultDTO res = adminService.finalizePeriod(user.userId(), periodId);
        return ActionResult.ok("Chốt đợt đăng ký chính thức thành công", res);
    }

    @GetMapping("/periods/{periodId}/roster.csv")
    public ResponseEntity<byte[]> exportPeriodRosterCsv(@PathVariable String periodId) {
        String csv = adminService.exportPeriodRosterCsv(periodId);
        return csvResponse(csv, "danh-sach-lop-" + sanitizeFilename(periodId) + ".csv");
    }

    @GetMapping("/sections/{sectionId}/roster.csv")
    public ResponseEntity<byte[]> exportSectionRosterCsv(@PathVariable String sectionId) {
        String csv = adminService.exportSectionRosterCsv(sectionId);
        return csvResponse(csv, "danh-sach-lop-" + sanitizeFilename(sectionId) + ".csv");
    }

    private ResponseEntity<byte[]> csvResponse(String csvContent, String filename) {
        byte[] bytes = csvContent.getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(bytes);
    }

    private String sanitizeFilename(String raw) {
        return raw.replaceAll("[^A-Za-z0-9_-]", "_");
    }
}
