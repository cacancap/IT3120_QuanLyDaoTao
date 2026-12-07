package vn.edu.it3120.registration.api.dto.admin;

import jakarta.validation.constraints.Min;

public record UpdateCapacityRequest(
        @Min(value = 1, message = "newMax phải >= 1")
        int newMax
) {
}
