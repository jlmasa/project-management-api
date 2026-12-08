// assignment/web/MyAssignmentsController.java (new)
package com.jlmasa.pms_backend.assignment.web;

import com.jlmasa.pms_backend.assignment.dto.AssignmentResponse;
import com.jlmasa.pms_backend.assignment.service.AssignmentService;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/me/assignments")
public class MyAssignmentsController {

    private final AssignmentService assignmentService;

    public MyAssignmentsController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping
    public List<AssignmentResponse> myAssignments(PmsPrincipal principal) {
        return assignmentService.myCurrentAssignments(principal.membershipId()).stream()
                .map(AssignmentController::toResponse)
                .toList();
    }
}