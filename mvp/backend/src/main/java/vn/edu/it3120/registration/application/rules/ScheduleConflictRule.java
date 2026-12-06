package vn.edu.it3120.registration.application.rules;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import vn.edu.it3120.registration.domain.entities.ClassSection;
import vn.edu.it3120.registration.domain.entities.Registration;
import vn.edu.it3120.registration.domain.entities.ScheduleSlot;
import vn.edu.it3120.registration.domain.model.ValidationContext;
import vn.edu.it3120.registration.domain.model.ValidationResult;

import java.util.Optional;

@Component
@Order(5)
public class ScheduleConflictRule implements IRegistrationRule {

    @Override
    public String getRuleCode() {
        return "QT04";
    }

    @Override
    public ValidationResult validate(ValidationContext context) {
        ClassSection target = context.targetSection();
        ClassSection previous = context.previousSection();

        for (Registration reg : context.activeRegistrations()) {
            if (!reg.isActive()) {
                continue;
            }
            ClassSection existing = reg.getSection();
            if (previous != null && existing.getSectionId().equals(previous.getSectionId())) {
                continue;
            }
            Optional<ScheduleSlot> conflict = target.findConflictSlot(existing);
            if (conflict.isPresent()) {
                ScheduleSlot slot = conflict.get();
                String dayLabel = slot.dayOfWeek() == 8 ? "Chủ nhật" : "Thứ " + slot.dayOfWeek();
                return ValidationResult.fail(
                        "QT04",
                        String.format("Trùng lịch %s (Tiết %d-%d, tuần %s) với lớp %s – %s.",
                                dayLabel,
                                slot.startPeriod(),
                                slot.endPeriod(),
                                slot.weekPattern(),
                                existing.getSectionId(),
                                existing.getCourse().getCourseName())
                );
            }
        }
        return ValidationResult.ok();
    }
}
