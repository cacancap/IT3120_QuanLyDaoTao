package vn.edu.it3120.registration.api.dto.admin;

import vn.edu.it3120.registration.api.dto.ScheduleSlotDTO;

import java.util.List;

public record SectionStatDTO(
        String sectionId,
        String courseId,
        String courseName,
        int credits,
        String instructorName,
        int minSlots,
        int maxSlots,
        int enrolledCount,
        double fillRatePercent,
        String status,
        boolean underEnrolled,
        boolean full,
        boolean canEdit,
        boolean canUpdateCapacity,
        List<ScheduleSlotDTO> scheduleSlots
) {
}
