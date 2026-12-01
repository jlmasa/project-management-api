package com.jlmasa.pms_backend.assignment.service;

import com.jlmasa.pms_backend.assignment.domain.SessionStatus;
import com.jlmasa.pms_backend.assignment.domain.WorkSession;
import com.jlmasa.pms_backend.assignment.dto.ManHoursReportRow;
import com.jlmasa.pms_backend.assignment.repository.TaskAssignmentRepository;
import com.jlmasa.pms_backend.assignment.repository.WorkSessionRepository;
import com.jlmasa.pms_backend.identity.repository.OrganizationMembershipRepository;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import com.jlmasa.pms_backend.security.authz.PermissionService;
import com.jlmasa.pms_backend.security.authz.ProjectAccessService;
import com.jlmasa.pms_backend.task.repository.TaskRepository;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.List;
import java.util.UUID;

@Service
public class ManHoursReportService {

    private static final ZoneId MANILA = ZoneId.of("Asia/Manila");

    private final TaskAssignmentRepository taskAssignmentRepository;
    private final WorkSessionRepository workSessionRepository;
    private final TimeAdjustmentService timeAdjustmentService;
    private final PermissionService permissionService;
    private final TaskRepository taskRepository;
    private final ProjectAccessService projectAccessService;
    private final OrganizationMembershipRepository membershipRepository;
    private final Clock clock;

    public ManHoursReportService(TaskAssignmentRepository taskAssignmentRepository, WorkSessionRepository workSessionRepository,
                                 TimeAdjustmentService timeAdjustmentService, PermissionService permissionService, Clock clock,
                                 TaskRepository taskRepository, ProjectAccessService projectAccessService, OrganizationMembershipRepository membershipRepository){
        this.taskAssignmentRepository = taskAssignmentRepository;
        this.workSessionRepository = workSessionRepository;
        this.timeAdjustmentService = timeAdjustmentService;
        this.permissionService = permissionService;
        this.clock = clock;
        this.taskRepository = taskRepository;
        this.projectAccessService = projectAccessService;
        this.membershipRepository = membershipRepository;
    }

    public Instant[] toUtcRange(LocalDate from, LocalDate to){
        Instant start = from.atStartOfDay(MANILA).toInstant();
        Instant endExclusive = to.plusDays(1).atStartOfDay(MANILA).toInstant();
        return new Instant[] {start, endExclusive};
    }

    @Transactional(readOnly = true)
    public List<ManHoursReportRow> report (PmsPrincipal principal, UUID employeeMembershipId, UUID departmentId,
                                           UUID projectId, LocalDate from, LocalDate to){
        applyScope(principal, employeeMembershipId, departmentId, projectId);
        Instant[] range = toUtcRange(from, to);

        List<com.jlmasa.pms_backend.assignment.domain.TaskAssignment> assignments =
                taskAssignmentRepository.findByAssignedAToMembershipIdAndAssignedAtBetween(employeeMembershipId, range[0], range[1]);

        return assignments.stream().map(assignment -> {
            long clippedSeconds = clippedSecondsForAssignment(assignment.getId(), range[0], range[1]);
            return new ManHoursReportRow(assignment.getId(), assignment.getAssignedToMembershipId(),
                    assignment.getDepartmentIdAtAssignment(), null, assignment.getTaskId(),
                    assignment.getAssignedAt(), assignment.getFirstStartedAt(), assignment.getCompletedAt(),
                    clippedSeconds, round2(clippedSeconds / 3600.0), from + " to " +to+ "(Asia/Manila)");
        }).toList();
    }

    long clippedSecondsForAssignment(UUID assignmentId, Instant rangeStart, Instant rangeEndExclusive){
        List<WorkSession> sessions =
                workSessionRepository.findByTaskAssignmentIdOrderByStartedAtAsc(assignmentId);
        long total = 0;
        for( WorkSession session : sessions){
            Instant sessionStart = session.getStartedAt();
            Instant sessionEnd = session.getSessionStatus() == SessionStatus.ACTIVE ? clock.instant() : session.getEndedAt();
            Instant overlapStart = sessionStart.isAfter(rangeStart) ? sessionStart : rangeStart;
            Instant overlapEnd = sessionEnd.isBefore(rangeEndExclusive) ? sessionEnd : rangeEndExclusive;
            if(overlapEnd.isAfter(overlapStart)){
                long sessionSeconds = Duration.between(overlapStart, overlapEnd).getSeconds();
                total += sessionSeconds;
            }
        }
        return total;
    }

    private void applyScope(PmsPrincipal principal, UUID employeeMembershipId, UUID departmentId, UUID projectId){
        UUID me = principal.membershipId();
        if (permissionService.hasPermission(me, "REPORT_VIEW_ORG")){
            return;
        }
        if (employeeMembershipId != null && employeeMembershipId.equals(me) && permissionService.hasPermission(me,"REPORT_VIEW_OWN")){
            return;
        }
        if(departmentId != null && permissionService.hasPermission(me,"REPORT_VIEW_DEPARTMENT")){
            var caller = membershipRepository.findByIdAndOrganizationId(me,
                    principal.organizationId()).orElse(null);
            if (caller != null && caller.getDepartment() != null &&
                    caller.getDepartment().getId().equals(departmentId)) {
                return;
            }
            if (projectId != null && projectAccessService.canManage(projectId, me)){
                return;
            }
            throw new org.springframework.security.access.AccessDeniedException("No report scope permits this query.");
        }
    }

    @Transactional(readOnly = true)
    public java.util.Map<String, Long> grouped(PmsPrincipal principal, String groupBy, LocalDate from, LocalDate to){
        if(!permissionService.hasPermission(principal.membershipId(),"REPORT_VIEW_ORG")){
            throw new org.springframework.security.access.AccessDeniedException("Organization-wide report requires REPORT_VIEW_ORG.");
        }
        Instant[] range = toUtcRange(from, to);
        var assignments = taskAssignmentRepository.findOverlappingInOrganization(
                principal.organizationId(), range[0], range[1]);
        java.util.Map<UUID, UUID> projectByTask = new java.util.HashMap<>();
        if (groupBy.equals("project")) {
            taskRepository.findAllById(assignments.stream().map(a -> a.getTaskId()).distinct().toList())
                    .forEach(t -> projectByTask.put(t.getId(), t.getProjectId()));
        }
        java.util.Map<String, Long> totals = new java.util.LinkedHashMap<>();
        for (var assignment : assignments){
            long seconds = clippedSecondsForAssignment(assignment.getId(), range[0], range[1]);
            Object key = switch (groupBy) {
                case "employee" -> assignment.getAssignedToMembershipId();
                case "department" -> assignment.getDepartmentIdAtAssignment();
                case "project" -> projectByTask.get(assignment.getTaskId());
                case "task" -> assignment.getTaskId();
                default -> throw new IllegalArgumentException("Unsupported groupBy.");
            };
            totals.merge(String.valueOf(key), seconds, Long::sum);
        }
        return totals;
    }

    private static double round2(double value){
        return Math.round(value *100.0)/100.0;
    }
}
