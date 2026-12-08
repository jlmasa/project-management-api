package com.jlmasa.pms_backend.project.web;

import com.jlmasa.pms_backend.project.domain.Milestone;
import com.jlmasa.pms_backend.project.domain.Project;
import com.jlmasa.pms_backend.project.repository.MilestoneRepository;
import com.jlmasa.pms_backend.project.repository.ProjectRepository;
import com.jlmasa.pms_backend.project.service.MilestoneService;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import com.jlmasa.pms_backend.security.authz.ProjectAccessService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
public class MilestoneController {

    public record CreateMilestoneRequest(@NotBlank String name, String description, Instant dueAt){}
    public record MilestoneResponse(UUID id, String name, String status, Instant dueAt, Instant completedAt){}

    private final MilestoneService milestoneService;
    private final MilestoneRepository milestoneRepository;
    private final ProjectRepository projectRepository;
    private final ProjectAccessService projectAccessService;

    public MilestoneController(MilestoneService milestoneService, MilestoneRepository milestoneRepository,
                               ProjectRepository projectRepository, ProjectAccessService projectAccessService){
        this.milestoneService = milestoneService;
        this.milestoneRepository = milestoneRepository;
        this.projectRepository = projectRepository;
        this.projectAccessService = projectAccessService;
    }

    @GetMapping("/api/v1/projects/{projectId}/milestones")
    public List<MilestoneResponse> list (PmsPrincipal principal, @PathVariable UUID projectId){
        if (!projectAccessService.canView(projectId, principal.membershipId())){
            throw new AccessDeniedException("project not visible");
        }
        return milestoneRepository.findByProjectId(projectId).stream().map(MilestoneController::toResponse).toList();
    }

    @PostMapping("/api/v1/projects/{projectId}/milestones")
    @ResponseStatus(HttpStatus.CREATED)
    public MilestoneResponse create(PmsPrincipal principal, @PathVariable UUID projectId,
                                    @jakarta.validation.Valid @RequestBody CreateMilestoneRequest request){
        if(!projectAccessService.canManage(projectId, principal.membershipId())){
            throw new AccessDeniedException("Only the project OWNER/MANAGER may create milestones.");
        }
        Project project = projectRepository.findById(projectId).orElseThrow();
        Milestone milestone = milestoneService.create(project, request.name(), principal.membershipId());
        return toResponse(milestone);
    }

    @PatchMapping("/api/v1/milestones/{milestoneId}")
    public MilestoneResponse update(PmsPrincipal principal, @PathVariable UUID milestoneId,
                                    @RequestParam(required = false) String status){
        Milestone milestone = milestoneRepository.findById(milestoneId).orElseThrow();
        if (!projectAccessService.canManage(milestone.getProject().getId(), principal.membershipId())){
            throw new AccessDeniedException("Only the project OWNER/MANAGER may update milestones.");
        }
        if("COMPLETED".equals(status)){
            milestoneService.complete(milestoneId);
        }
        return toResponse(milestoneRepository.findById(milestoneId).orElseThrow());
    }

    private static MilestoneResponse toResponse(Milestone m){
        return new MilestoneResponse(m.getId(), m.getName(), m.getMilestoneStatus().name(), m.getDueAt(), m.getCompletedAt());
    }
}
