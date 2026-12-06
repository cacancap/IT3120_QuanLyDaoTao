package vn.edu.it3120.registration.api.dto;

import java.util.List;

public record UserInfoDTO(
        String userId,
        String fullName,
        String email,
        String role,
        String major,
        String cohort,
        String department,
        List<String> passedCourseIds
) {
}
