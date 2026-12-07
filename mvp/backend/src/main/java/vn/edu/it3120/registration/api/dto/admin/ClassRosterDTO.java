package vn.edu.it3120.registration.api.dto.admin;

import java.util.List;

public record ClassRosterDTO(
        String periodId,
        String sectionId,
        String courseId,
        String courseName,
        int credits,
        String instructorName,
        String status,
        int enrolledCount,
        int maxSlots,
        List<RosterStudentDTO> students
) {
}
