package com.jlmasa.pms_backend.task.web;

import com.jlmasa.pms_backend.security.PmsPrincipal;
import com.jlmasa.pms_backend.task.service.TaskDependencyService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tasks/{taskId}/dependencies")
public class TaskDependencyController {

    public record AddDependencyRequest(UUID dependsOnTaskId) {
    }
    private final TaskDependencyService dependencyService;
    private final com.jlmasa.pms_backend.task.repository.TaskDependencyRepository dependencyRepository;
    public TaskDependencyController(TaskDependencyService dependencyService,
                                    com.jlmasa.pms_backend.task.repository.TaskDependencyRepository dependencyRepository) {
        this.dependencyService = dependencyService;
        this.dependencyRepository = dependencyRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void add(PmsPrincipal principal, @PathVariable UUID taskId, @RequestBody AddDependencyRequest request){
        dependencyService.addDependency(taskId, request.dependsOnTaskId(), principal.membershipId());
    }

    @DeleteMapping("/{otherTaskId}")
    public void remove(@PathVariable UUID taskId, @PathVariable UUID otherTaskId){
        dependencyRepository.deleteById(new com.jlmasa.pms_backend.task.domain.TaskDependencyId(taskId, otherTaskId));

    }
}
