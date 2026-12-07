package vn.edu.it3120.registration.api.dto.admin;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ScheduleSlotInput(
        @Min(value = 2, message = "Thứ phải từ 2 đến 8")
        @Max(value = 8, message = "Thứ phải từ 2 đến 8")
        int dayOfWeek,
        @Min(value = 1, message = "Tiết bắt đầu từ 1 đến 12")
        @Max(value = 12, message = "Tiết bắt đầu từ 1 đến 12")
        int startPeriod,
        @Min(value = 1, message = "Tiết kết thúc từ 1 đến 12")
        @Max(value = 12, message = "Tiết kết thúc từ 1 đến 12")
        int endPeriod,
        @NotBlank(message = "weekPattern không được để trống")
        String weekPattern,
        @NotBlank(message = "Phòng học không được để trống")
        String room
) {
}
