package com.jlmasa.pms_backend.task.web;

import com.jlmasa.pms_backend.security.PmsPrincipal;
import com.jlmasa.pms_backend.task.domain.TaskStatus;
import com.jlmasa.pms_backend.task.service.TaskStatusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tasks/{taskId}")
public class TaskStatusController {

    private final TaskStatusService taskStatusService;

    public TaskStatusController(TaskStatusService taskStatusService){
        this.taskStatusService = taskStatusService;
    }

    public record TransitionRequest(TaskStatus targetStatus){
    }

//    @PostMapping("/status")
//    public void transition(PmsPrincipal principal, @PathVariable UUID taskId, @RequestBody TransitionRequest request){
//        taskStatusService.transition(principal, taskId, request.targetStatus());
//    }

    @Operation(summary = "Transition a task to a new status", description =
            "Validated against the state machine (Part 4, Step 5.4). Returns 409 INVALID_STATE_TRANSITION for an illegal move.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transition applied"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Caller lacks the required role/permission"),
            @ApiResponse(responseCode = "409", description = "Illegal transition for the task's current status")
    })
    @PostMapping
    public void transition(PmsPrincipal principal, @PathVariable UUID taskId, @RequestBody TransitionRequest request) {
        taskStatusService.transition(principal, taskId, request.targetStatus());
    }

    @PostMapping("/reopen")
    public void reopen(PmsPrincipal principal, @PathVariable UUID taskId){
        taskStatusService.transition(principal, taskId, TaskStatus.TO_DO);
    }

}