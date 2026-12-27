package io.github.veliahmedov.va_auth_server.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {
    private static final Logger LOG = LoggerFactory.getLogger(AuditService.class);
    private final AuditEventRepository auditEventRepository;

    public AuditService(AuditEventRepository auditEventRepository) {
        this.auditEventRepository = auditEventRepository;
    }

    @Transactional
    public void record(String username, AuditEventType eventType, String ip) {
        try {
            // user can submit name that exceeds 50 limit so we crop to 50 for passing check
            String submittedUsername = username.length() > 50 ? username.substring(0, 50) : username;
            AuditEvent auditEvent = new AuditEvent(username, eventType.name(), ip);
            auditEventRepository.save(auditEvent);
        }catch (Exception e) {
            LOG.warn("Could not record audit event {}", eventType, e);
        }

    }
}
