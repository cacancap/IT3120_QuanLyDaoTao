package vn.edu.it3120.registration.api.dto.admin;

import java.time.LocalDateTime;

public record RosterStudentDTO(
        String studentId,
        String fullName,
        String email,
        String major,
        String cohort,
        LocalDateTime registeredAt
) {
}
