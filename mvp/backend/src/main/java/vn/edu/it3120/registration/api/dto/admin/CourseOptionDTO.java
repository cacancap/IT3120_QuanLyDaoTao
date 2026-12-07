package vn.edu.it3120.registration.api.dto.admin;

import java.util.List;

public record CourseOptionDTO(
        String courseId,
        String courseName,
        int credits,
        List<String> prerequisiteCourseIds
) {
}
