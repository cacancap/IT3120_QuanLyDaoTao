package vn.edu.it3120.registration.api.dto;

import java.time.LocalDateTime;
import java.util.List;

public record RegistrationDTO(
        String registrationId,
        String sectionId,
        String courseId,
        String courseName,
        int credits,
        String instructorName,
        String status,
        LocalDateTime registeredAt,
        List<ScheduleSlotDTO> scheduleSlots,
        int enrolledCount,
        int remainingSlots,
        int totalCreditsInPeriod,
        boolean canDrop,
        boolean canSwitch,
        int remainingCreditsIfDropped,
        boolean dropBelowMinCredits,
        String dropWarningMessage
) {
}
