package vn.edu.it3120.registration.api.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.it3120.registration.api.dto.ActionResult;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminPlaceholderController {

    @GetMapping("/ping")
    public ActionResult<String> ping() {
        return ActionResult.ok("Admin API sẵn sàng", "pong");
    }
}
