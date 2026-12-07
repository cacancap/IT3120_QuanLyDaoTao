package vn.edu.it3120.registration.api.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.it3120.registration.api.dto.ActionResult;
import vn.edu.it3120.registration.api.dto.DropResultDTO;
import vn.edu.it3120.registration.api.dto.RegisterRequest;
import vn.edu.it3120.registration.api.dto.RegistrationDTO;
import vn.edu.it3120.registration.api.dto.SectionDTO;
import vn.edu.it3120.registration.api.dto.SwitchRequest;
import vn.edu.it3120.registration.api.dto.TimetableView;
import vn.edu.it3120.registration.application.services.RegistrationService;
import vn.edu.it3120.registration.infrastructure.security.AuthenticatedUser;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/sections")
    public ActionResult<List<SectionDTO>> searchOpenSections(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam String periodId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "false") boolean onlyAvailable,
            @RequestParam(required = false) String switchFromSectionId) {
        List<SectionDTO> sections = registrationService.searchOpenSections(
                user != null ? user.userId() : null,
                user != null ? user.role() : null,
                periodId,
                keyword,
                onlyAvailable,
                switchFromSectionId);
        return ActionResult.ok("Danh sách lớp học phần mở", sections);
    }

    @PostMapping("/registrations")
    public ResponseEntity<ActionResult<RegistrationDTO>> registerSection(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody RegisterRequest req) {
        RegistrationDTO result = registrationService.registerSection(
                user.userId(), req.sectionId(), req.periodId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ActionResult.ok("Đăng ký lớp học phần thành công", result));
    }

    @DeleteMapping("/registrations/{sectionId}")
    public ActionResult<DropResultDTO> dropSection(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable String sectionId,
            @RequestParam String periodId) {
        DropResultDTO result = registrationService.dropSection(user.userId(), sectionId, periodId);
        return ActionResult.ok("Hủy lớp học phần thành công", result);
    }

    @PutMapping("/registrations/switch")
    public ActionResult<RegistrationDTO> switchSection(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody SwitchRequest req) {
        RegistrationDTO result = registrationService.switchSection(
                user.userId(), req.oldSectionId(), req.newSectionId(), req.periodId());
        return ActionResult.ok("Đổi lớp học phần thành công", result);
    }

    @GetMapping("/registrations/timetable")
    public ActionResult<TimetableView> getTimetable(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam String periodId) {
        TimetableView view = registrationService.getStudentTimetable(user.userId(), periodId);
        return ActionResult.ok("Thời khóa biểu cá nhân", view);
    }
}
