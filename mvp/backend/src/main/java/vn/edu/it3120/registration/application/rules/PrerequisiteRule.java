package vn.edu.it3120.registration.application.rules;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import vn.edu.it3120.registration.domain.entities.Course;
import vn.edu.it3120.registration.domain.model.ValidationContext;
import vn.edu.it3120.registration.domain.model.ValidationResult;

import java.util.List;
import java.util.stream.Collectors;

@Component
@Order(3)
public class PrerequisiteRule implements IRegistrationRule {

    @Override
    public String getRuleCode() {
        return "QT02";
    }

    @Override
    public ValidationResult validate(ValidationContext context) {
        Course targetCourse = context.targetSection().getCourse();
        List<Course> missing = targetCourse.findMissingPrerequisites(context.student().getPassedCourseIds());
        if (!missing.isEmpty()) {
            String missingList = missing.stream()
                    .map(c -> c.getCourseId() + " – " + c.getCourseName())
                    .collect(Collectors.joining(", "));
            return ValidationResult.fail(
                    "QT02",
                    "Chưa đạt học phần tiên quyết: " + missingList + "."
            );
        }
        return ValidationResult.ok();
    }
}
