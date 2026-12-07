package vn.edu.it3120.registration.domain.repositories;

import vn.edu.it3120.registration.domain.entities.Registration;
import vn.edu.it3120.registration.domain.enums.RegistrationStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface IRegistrationRepository {
    List<Registration> findActiveByStudentAndPeriod(String studentId, String periodId);

    List<Registration> findActiveBySection(String sectionId);

    Optional<Registration> findActiveByStudentAndSection(String studentId, String sectionId);

    Registration save(Registration registration);

    boolean markAsDroppedIfActive(String registrationId, LocalDateTime updatedAt);

    int batchUpdateStatusBySection(String sectionId, RegistrationStatus status);
}
