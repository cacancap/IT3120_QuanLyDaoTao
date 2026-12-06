package vn.edu.it3120.registration.application.rules;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import vn.edu.it3120.registration.domain.entities.ClassSection;
import vn.edu.it3120.registration.domain.model.ValidationContext;
import vn.edu.it3120.registration.domain.model.ValidationResult;

@Component
@Order(6)
public class CapacityRule implements IRegistrationRule {

    @Override
    public String getRuleCode() {
        return "QT05";
    }

    @Override
    public ValidationResult validate(ValidationContext context) {
        ClassSection target = context.targetSection();
        if (!target.hasAvailableSlot()) {
            return ValidationResult.fail(
                    "QT05",
                    String.format("Lớp học phần %s đã đủ sĩ số tối đa (%d/%d) hoặc đã ngừng mở.",
                            target.getSectionId(),
                            target.getEnrolledCount(),
                            target.getMaxSlots())
            );
        }
        return ValidationResult.ok();
    }
}
