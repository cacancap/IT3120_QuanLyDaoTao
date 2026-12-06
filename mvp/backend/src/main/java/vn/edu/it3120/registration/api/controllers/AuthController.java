package vn.edu.it3120.registration.api.controllers;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.it3120.registration.api.dto.ActionResult;
import vn.edu.it3120.registration.api.dto.AuthResponse;
import vn.edu.it3120.registration.api.dto.LoginRequest;
import vn.edu.it3120.registration.api.dto.UserInfoDTO;
import vn.edu.it3120.registration.application.services.AuthService;
import vn.edu.it3120.registration.infrastructure.security.AuthenticatedUser;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ActionResult<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse res = authService.login(request.userId(), request.password());
        return ActionResult.ok("Đăng nhập thành công", res);
    }

    @GetMapping("/me")
    public ActionResult<UserInfoDTO> me(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        UserInfoDTO info = authService.getCurrentUser(currentUser.userId());
        return ActionResult.ok("Thông tin người dùng hiện tại", info);
    }
}
