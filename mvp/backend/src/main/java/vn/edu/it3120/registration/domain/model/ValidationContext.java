package vn.edu.it3120.registration.domain.model;

import vn.edu.it3120.registration.domain.entities.ClassSection;
import vn.edu.it3120.registration.domain.entities.Registration;
import vn.edu.it3120.registration.domain.entities.RegistrationPeriod;
import vn.edu.it3120.registration.domain.entities.Student;

import java.time.LocalDateTime;
import java.util.List;

public record ValidationContext(
        Student student,
        RegistrationPeriod period,
        ClassSection targetSection,
        ClassSection previousSection,
        List<Registration> activeRegistrations,
        LocalDateTime requestedAt
) {
    public ValidationContext {
        activeRegistrations = activeRegistrations == null ? List.of() : List.copyOf(activeRegistrations);
        requestedAt = requestedAt == null ? LocalDateTime.now() : requestedAt;
    }
}
