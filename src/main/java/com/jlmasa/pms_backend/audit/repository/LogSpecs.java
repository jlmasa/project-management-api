package com.jlmasa.pms_backend.audit.repository;

import com.jlmasa.pms_backend.notification.domain.ActivityLog;
import com.jlmasa.pms_backend.notification.domain.AuditLog;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


public final class LogSpecs {

    private LogSpecs() {
    }

    public static Specification<AuditLog> audit(UUID organizationId, UUID actorMembershipId, String entityType, Instant from, Instant to){
        return (root, query,cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(cb.equal(root.get("organizationId"), organizationId));
            if(actorMembershipId != null) p.add(cb.equal(root.get("actorMembershipId"), actorMembershipId));
            if (entityType != null && !entityType.isBlank()) p.add(cb.equal(root.get("entityType"),
                    entityType));
            if(from != null) p.add(cb.greaterThanOrEqualTo(root.get("happenedAt"), from));
            if(to != null) p.add(cb.lessThan(root.get("happenedAt"), to));
            return cb.and(p.toArray(new Predicate[0]));
        };

    }
    public static Specification<ActivityLog> activity(UUID organizationId, UUID projectId, UUID taskId, UUID actorMembershipId, Instant from, Instant to){
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(cb.equal(root.get("organizationId"), organizationId));
            if (projectId != null) p.add(cb.equal(root.get("projectId"), projectId));
            if (taskId != null) p.add(cb.equal(root.get("taskId"), taskId));
            if (actorMembershipId != null) p.add(cb.equal(root.get("actorMembershipId"), actorMembershipId));
            if (from != null) p.add(cb.greaterThanOrEqualTo(root.get("happenedAt"),from));
            if (to != null) p.add(cb.lessThan(root.get("happenedAt"),to));
            return cb.and(p.toArray(new Predicate[0]));
        };
    }
}
