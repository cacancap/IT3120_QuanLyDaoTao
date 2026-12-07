package vn.edu.it3120.registration.api.dto.admin;

import jakarta.validation.constraints.NotBlank;

public record PeriodStatusRequest(
        @NotBlank(message = "status không được để trống")
        String status
) {
}
