package vn.edu.it3120.registration.application.rules;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import vn.edu.it3120.registration.domain.entities.ClassSection;
import vn.edu.it3120.registration.domain.entities.Registration;
import vn.edu.it3120.registration.domain.model.ValidationContext;
import vn.edu.it3120.registration.domain.model.ValidationResult;

@Component
@Order(2)
public class DuplicateCourseRule implements IRegistrationRule {

    @Override
    public String getRuleCode() {
        return "QT06";
    }

    @Override
    public ValidationResult validate(ValidationContext context) {
        ClassSection target = context.targetSection();
        ClassSection previous = context.previousSection();
        String targetCourseId = target.getCourse().getCourseId();

        for (Registration reg : context.activeRegistrations()) {
            if (!reg.isActive()) {
                continue;
            }
            ClassSection existing = reg.getSection();
            if (previous != null && existing.getSectionId().equals(previous.getSectionId())) {
                continue;
            }
            if (existing.getSectionId().equals(target.getSectionId())) {
                return ValidationResult.fail(
                        "QT06",
                        "Bạn đã đăng ký lớp học phần " + target.getSectionId() + " trong đợt này."
                );
            }
            if (existing.getCourse().getCourseId().equals(targetCourseId)) {
                return ValidationResult.fail(
                        "QT06",
                        String.format("Đã đăng ký học phần %s (%s) tại lớp %s; không thể đăng ký trùng học phần.",
                                targetCourseId,
                                target.getCourse().getCourseName(),
                                existing.getSectionId())
                );
            }
        }
        return ValidationResult.ok();
    }
}
