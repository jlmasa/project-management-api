package com.jlmasa.pms_backend.audit.service;

import com.jlmasa.pms_backend.audit.repository.ActivityLogRepository;
import com.jlmasa.pms_backend.notification.domain.ActivityLog;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
public class ActivityLogger {

    private final ActivityLogRepository activityLogRepository;
    private final Clock clock;

    public ActivityLogger(ActivityLogRepository activityLogRepository, Clock clock){
        this.activityLogRepository = activityLogRepository;
        this.clock = clock;
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void log(UUID organizationId, String eventType, UUID actorMembershipId, UUID projectId,
                    UUID taskId, UUID taskAssignmentId, UUID workSessionId, UUID targetMembershipId,
                    String oldValuesJson, String newValuesJson, String detailsJson){
        ActivityLog event = new ActivityLog(organizationId, eventType, actorMembershipId, clock.instant());
        event.withProjectAndTask(projectId, taskId);
        event.withAssignmentContext(taskAssignmentId, workSessionId);
        event.withTarget(targetMembershipId);
        event.withValues(oldValuesJson, newValuesJson, detailsJson);
        activityLogRepository.save(event);

    }
}
