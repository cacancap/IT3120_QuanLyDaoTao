package vn.edu.it3120.registration.application.rules;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import vn.edu.it3120.registration.domain.entities.ClassSection;
import vn.edu.it3120.registration.domain.entities.Registration;
import vn.edu.it3120.registration.domain.entities.RegistrationPeriod;
import vn.edu.it3120.registration.domain.model.ValidationContext;
import vn.edu.it3120.registration.domain.model.ValidationResult;

@Component
@Order(4)
public class CreditLimitRule implements IRegistrationRule {

    @Override
    public String getRuleCode() {
        return "QT03";
    }

    @Override
    public ValidationResult validate(ValidationContext context) {
        RegistrationPeriod period = context.period();
        ClassSection previous = context.previousSection();

        int currentCredits = context.activeRegistrations().stream()
                .filter(Registration::isActive)
                .filter(reg -> previous == null || !reg.getSection().getSectionId().equals(previous.getSectionId()))
                .mapToInt(reg -> reg.getSection().getCourse().getCredits())
                .sum();

        int projectedCredits = currentCredits + context.targetSection().getCourse().getCredits();
        if (!period.isWithinMaxCredits(projectedCredits)) {
            return ValidationResult.fail(
                    "QT03",
                    String.format("Tổng tín chỉ dự kiến (%d TC) vượt giới hạn tối đa của đợt (%d TC).",
                            projectedCredits,
                            period.getMaxCredits())
            );
        }
        return ValidationResult.ok();
    }
}
