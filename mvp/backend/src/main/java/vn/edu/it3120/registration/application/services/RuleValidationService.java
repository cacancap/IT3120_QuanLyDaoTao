package vn.edu.it3120.registration.application.services;

import org.springframework.stereotype.Service;
import vn.edu.it3120.registration.application.rules.IRegistrationRule;
import vn.edu.it3120.registration.application.rules.PeriodOpenRule;
import vn.edu.it3120.registration.domain.model.ValidationContext;
import vn.edu.it3120.registration.domain.model.ValidationResult;

import java.util.ArrayList;
import java.util.List;

@Service
public class RuleValidationService {

    private final List<IRegistrationRule> registrationRules;
    private final PeriodOpenRule periodOpenRule;

    public RuleValidationService(List<IRegistrationRule> registrationRules, PeriodOpenRule periodOpenRule) {
        this.registrationRules = new ArrayList<>(registrationRules);
        this.periodOpenRule = periodOpenRule;
    }

    public ValidationResult validateRegistration(ValidationContext context) {
        if (context == null || context.period() == null || context.student() == null || context.targetSection() == null) {
            throw new IllegalArgumentException("ValidationContext thiếu dữ liệu bắt buộc");
        }
        for (IRegistrationRule rule : registrationRules) {
            ValidationResult result = rule.validate(context);
            if (!result.valid()) {
                return result;
            }
        }
        return ValidationResult.ok();
    }

    /**
     * Option (b) for GD04/QT03: When the registration period is OPEN, students are permitted
     * to drop a section even if remaining credits fall below minCredits (soft warning handled in service/UI).
     */
    public ValidationResult validateDrop(ValidationContext context) {
        if (context == null || context.period() == null || context.student() == null) {
            throw new IllegalArgumentException("ValidationContext thiếu dữ liệu bắt buộc cho thao tác hủy lớp");
        }
        return periodOpenRule.validate(context);
    }

    public ValidationResult validateSwitch(ValidationContext context) {
        if (context == null || context.previousSection() == null) {
            throw new IllegalArgumentException("ValidationContext thiếu lớp cũ (previousSection) khi đổi lớp");
        }
        return validateRegistration(context);
    }

    public void registerRule(IRegistrationRule rule) {
        if (rule != null) {
            this.registrationRules.add(rule);
        }
    }
}
