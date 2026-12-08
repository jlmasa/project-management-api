package com.jlmasa.pms_backend.task.web;

import com.jlmasa.pms_backend.security.PmsPrincipal;
import com.jlmasa.pms_backend.task.repository.TaskChecklistItemRepository;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/checklist-items/{itemId}")
public class ChecklistItemController {

    public record UpdateItemRequest(Boolean isCompleted, String title){}

    private final TaskChecklistItemRepository itemRepository;
    private final com.jlmasa.pms_backend.task.service.TaskChecklistService checklistService;

    public ChecklistItemController(TaskChecklistItemRepository itemRepository,
                                   com.jlmasa.pms_backend.task.service.TaskChecklistService checklistService) {
        this.itemRepository = itemRepository;
        this.checklistService = checklistService;

    }

    @PatchMapping
    public void update(PmsPrincipal principal,
                       @PathVariable UUID itemId,
                       @RequestBody UpdateItemRequest request){
        if (Boolean.TRUE.equals(request.isCompleted())) {
            checklistService.completeItem(itemId, principal.membershipId());
        }
    }
}
