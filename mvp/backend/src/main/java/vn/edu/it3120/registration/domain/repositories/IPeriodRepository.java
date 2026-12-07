package vn.edu.it3120.registration.domain.repositories;

import vn.edu.it3120.registration.domain.entities.RegistrationPeriod;

import java.util.List;
import java.util.Optional;

public interface IPeriodRepository {
    Optional<RegistrationPeriod> findById(String periodId);

    Optional<RegistrationPeriod> findByIdForUpdate(String periodId);

    Optional<RegistrationPeriod> findByIdForShare(String periodId);

    Optional<RegistrationPeriod> findActivePeriod();

    List<RegistrationPeriod> findAll();

    RegistrationPeriod save(RegistrationPeriod period);
}
