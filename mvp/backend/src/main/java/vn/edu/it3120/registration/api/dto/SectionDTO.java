package vn.edu.it3120.registration.api.dto;

import java.util.List;

public record SectionDTO(
        String sectionId,
        String periodId,
        String courseId,
        String courseName,
        int credits,
        List<String> prerequisiteCourseIds,
        String instructorName,
        int minSlots,
        int maxSlots,
        int enrolledCount,
        int remainingSlots,
        String status,
        List<ScheduleSlotDTO> scheduleSlots,
        boolean periodReadOnly,
        String periodReadOnlyCode,
        boolean sectionOpen,
        boolean full,
        boolean registered,
        String registrationId,
        String registeredSameCourseSectionId,
        List<String> missingPrerequisiteIds,
        boolean canRegister,
        boolean canSwitchFromSameCourse,
        boolean canSwitch,
        boolean canDrop,
        int remainingCreditsIfDropped,
        int periodMinCredits,
        boolean dropBelowMinCredits,
        String dropWarningMessage,
        String blockCode,
        String blockReason
) {
}
