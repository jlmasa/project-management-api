package com.jlmasa.pms_backend.audit.service;

import com.jlmasa.pms_backend.audit.domain.AuditLog;
import com.jlmasa.pms_backend.audit.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
public class AuditLogger {

    private final AuditLogRepository auditLogRepository;
    private final Clock clock;

    public AuditLogger(AuditLogRepository auditLogRepository, Clock clock){
        this.auditLogRepository = auditLogRepository;
        this.clock = clock;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(UUID organizationId, String action, String entityType, UUID entityId,
                    UUID actorMembershipId, UUID targetMembershipId, String ipAddress, String userAgent,
                    String detailsJson){
        AuditLog event = new AuditLog(organizationId, action, entityType, entityId, clock.instant());
        event.withActor(actorMembershipId);
        event.withTarget(targetMembershipId);
        event.withRequestContext(ipAddress, userAgent);
        event.withDetails(detailsJson);
        auditLogRepository.save(event);


    }
}
