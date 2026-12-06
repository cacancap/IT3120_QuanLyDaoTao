package vn.edu.it3120.registration.domain.repositories;

public interface IAuditLogRepository {
    void save(String actorId, String actorRole, String action, String targetId, String resultCode, String detail);
}
