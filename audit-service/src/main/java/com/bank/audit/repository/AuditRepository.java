package com.bank.audit.repository;

import com.bank.audit.model.AuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AuditRepository extends JpaRepository<AuditEvent, UUID> {

    List<AuditEvent> findByEntityTypeAndEntityId(String entityType, String entityId);

    List<AuditEvent> findByPerformedBy(String performedBy);
}
