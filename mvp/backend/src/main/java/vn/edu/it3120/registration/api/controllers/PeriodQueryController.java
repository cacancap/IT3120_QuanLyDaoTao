package vn.edu.it3120.registration.api.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.it3120.registration.api.dto.ActionResult;
import vn.edu.it3120.registration.api.dto.PeriodDTO;
import vn.edu.it3120.registration.application.services.RegistrationService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/periods")
public class PeriodQueryController {

    private final RegistrationService registrationService;

    public PeriodQueryController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/active")
    public ActionResult<PeriodDTO> getActivePeriod() {
        return ActionResult.ok("Đợt đăng ký hiện hành", registrationService.getActivePeriod());
    }

    @GetMapping
    public ActionResult<List<PeriodDTO>> listPeriods() {
        return ActionResult.ok("Danh sách đợt đăng ký", registrationService.listPeriods());
    }
}
