package vn.edu.it3120.registration.domain.repositories;

import vn.edu.it3120.registration.domain.model.UserAuthRecord;

import java.util.Optional;

public interface IUserAuthRepository {
    Optional<UserAuthRecord> findByUserId(String userId);
}
