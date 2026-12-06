package vn.edu.it3120.registration.application.rules;

import vn.edu.it3120.registration.domain.model.ValidationContext;
import vn.edu.it3120.registration.domain.model.ValidationResult;

public interface IRegistrationRule {
    String getRuleCode();

    ValidationResult validate(ValidationContext context);
}
