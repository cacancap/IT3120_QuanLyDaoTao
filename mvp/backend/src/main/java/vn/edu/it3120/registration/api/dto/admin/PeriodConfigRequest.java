package vn.edu.it3120.registration.api.dto.admin;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record PeriodConfigRequest(
        @NotBlank(message = "semesterId không được để trống")
        String semesterId,
        @NotNull(message = "openAt không được để trống")
        LocalDateTime openAt,
        @NotNull(message = "closeAt không được để trống")
        LocalDateTime closeAt,
        @Min(value = 0, message = "minCredits phải >= 0")
        int minCredits,
        @Min(value = 1, message = "maxCredits phải >= 1")
        int maxCredits,
        String status
) {
}
