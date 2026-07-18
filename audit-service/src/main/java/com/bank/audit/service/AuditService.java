package com.bank.audit.service;

import com.bank.audit.model.AuditEvent;
import com.bank.audit.repository.AuditRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditRepository auditRepository;

    @Transactional
    public AuditEvent recordEvent(AuditEvent event) {
        if (event.getId() == null) {
            event.setId(UUID.randomUUID());
        }
        log.info("Recording audit event: {} for {} {}",
                event.getAction(), event.getEntityType(), event.getEntityId());
        return auditRepository.save(event);
    }

    @Transactional(readOnly = true)
    public List<AuditEvent> getAuditTrail(String entityType, String entityId) {
        return auditRepository.findByEntityTypeAndEntityId(entityType, entityId);
    }

    @Transactional(readOnly = true)
    public List<AuditEvent> getAuditByUser(String userId) {
        return auditRepository.findByPerformedBy(userId);
    }
}
