package vn.edu.it3120.registration.api.dto;

import jakarta.validation.constraints.NotBlank;

public record SwitchRequest(
        @NotBlank(message = "periodId không được để trống")
        String periodId,
        @NotBlank(message = "oldSectionId không được để trống")
        String oldSectionId,
        @NotBlank(message = "newSectionId không được để trống")
        String newSectionId
) {
}
