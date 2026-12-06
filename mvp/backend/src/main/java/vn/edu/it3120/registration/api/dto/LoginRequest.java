package vn.edu.it3120.registration.api.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Mã đăng nhập không được để trống")
        String userId,
        @NotBlank(message = "Mật khẩu không được để trống")
        String password
) {
}
