package com.circulink.service;

import com.circulink.model.AuditLog;
import com.circulink.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(Long userId, String action, String entityType, Long entityId, String description) {
        AuditLog entry = new AuditLog(userId, action, entityType, entityId, description);
        auditLogRepository.save(entry);
    }
}
