package vn.edu.it3120.registration.api.dto.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record SectionUpsertRequest(
        String sectionId,
        @NotBlank(message = "periodId không được để trống")
        String periodId,
        @NotBlank(message = "courseId không được để trống")
        String courseId,
        @NotBlank(message = "Tên giảng viên không được để trống")
        String instructorName,
        @Min(value = 0, message = "minSlots phải >= 0")
        int minSlots,
        @Min(value = 1, message = "maxSlots phải >= 1")
        int maxSlots,
        @NotEmpty(message = "Cần ít nhất 1 khung lịch học")
        @Valid
        List<ScheduleSlotInput> scheduleSlots
) {
}
