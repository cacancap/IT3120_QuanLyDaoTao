package vn.edu.it3120.registration.api.dto;

import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
        @NotBlank(message = "periodId không được để trống")
        String periodId,
        @NotBlank(message = "sectionId không được để trống")
        String sectionId
) {
}
