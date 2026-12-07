package com.jlmasa.pms_backend.audit.web;

import com.jlmasa.pms_backend.audit.repository.ActivityLogRepository;
import com.jlmasa.pms_backend.audit.repository.LogSpecs;
import com.jlmasa.pms_backend.common.PageResponse;
import com.jlmasa.pms_backend.notification.domain.ActivityLog;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import com.jlmasa.pms_backend.security.authz.PermissionService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.function.Function;

@RestController
@RequestMapping("/api/v1/activity-logs")
public class ActivityLogController {

    private final ActivityLogRepository activityLogRepository;
    private final PermissionService permissionService;

    public ActivityLogController(ActivityLogRepository activityLogRepository, PermissionService permissionService){
        this.activityLogRepository = activityLogRepository;
        this.permissionService = permissionService;
    }

    @GetMapping
    public PageResponse<ActivityLog> list(PmsPrincipal principal,
                                          @RequestParam(required = false) UUID projectId, @RequestParam(required = false)UUID taskId,
                                          @RequestParam(required = false) UUID actorMembershipId,
                                          @RequestParam(required = false) Instant from, @RequestParam(required = false) Instant to,
                                          @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size){
        permissionService.requirePermission(principal.membershipId(), "AUDIT_VIEW");
        if (from != null && to != null && Duration.between(from,to).toDays() > 90){
            throw new IllegalArgumentException("Date rang capped at 90 days.");
        }
        var pageable = PageRequest.of(Math.max(page,0), Math.min(Math.max(size, 1), 100), Sort.by("happenedAt").descending());
        return PageResponse.from(activityLogRepository.findAll(
                LogSpecs.activity(principal.organizationId(), projectId, taskId, actorMembershipId, from, to), pageable
        ), Function.identity());
    }
}
