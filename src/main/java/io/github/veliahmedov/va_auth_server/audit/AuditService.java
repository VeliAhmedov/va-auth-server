package io.github.veliahmedov.va_auth_server.audit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {
    private final AuditEventRepository auditEventRepository;

    public AuditService(AuditEventRepository auditEventRepository) {
        this.auditEventRepository = auditEventRepository;
    }

    @Transactional
    public void record(String username, String eventType) {
        AuditEvent auditEvent = new AuditEvent(username, eventType);
        auditEventRepository.save(auditEvent);
    }
}
