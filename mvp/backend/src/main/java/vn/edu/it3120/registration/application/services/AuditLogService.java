package vn.edu.it3120.registration.application.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.it3120.registration.domain.repositories.IAuditLogRepository;

@Service
public class AuditLogService {

    private final IAuditLogRepository auditLogRepository;

    public AuditLogService(IAuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void record(String actorId, String actorRole, String action, String targetId, String resultCode, String detail) {
        auditLogRepository.save(actorId, actorRole, action, targetId, resultCode, detail);
    }
}
