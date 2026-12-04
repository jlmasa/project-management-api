package com.jlmasa.pms_backend.audit.web;

import com.jlmasa.pms_backend.audit.domain.AuditLog;
import com.jlmasa.pms_backend.audit.repository.AuditLogRepository;
import com.jlmasa.pms_backend.common.PageResponse;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import com.jlmasa.pms_backend.security.authz.PermissionService;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/audit-logs")
public class AuditLogController {

    private final AuditLogRepository auditLogRepository;
    private final PermissionService permissionService;

    public AuditLogController(AuditLogRepository auditLogRepository, PermissionService permissionService){
        this.auditLogRepository = auditLogRepository;
        this.permissionService = permissionService;
    }

    @GetMapping
    public PageResponse<AuditLog> list(PmsPrincipal principal,
                                       @RequestParam(required = false) UUID actorMembershipId, @RequestParam(required = false) String entityType,
                                       @RequestParam(required = false) Instant from, @RequestParam(required = false) Instant to,
                                       @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size){
        permissionService.requirePermission(principal.membershipId(), "AUDIT_VIEW");

        return PageResponse.from(
                org.springframework.data.domain.Page.empty(PageRequest.of(page, size)), java.util.function.Function.identity());
    }
}
