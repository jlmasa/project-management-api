package com.jlmasa.pms_backend.calendar.service;

import com.jlmasa.pms_backend.calendar.domain.ActionItemSuggestion;
import com.jlmasa.pms_backend.calendar.repository.ActionItemSuggestionRepository;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import com.jlmasa.pms_backend.task.domain.Task;
import com.jlmasa.pms_backend.task.service.TaskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
public class ActionItemApprovalService {

    private final ActionItemSuggestionRepository suggestionRepository;
    private final TaskService taskService;
    private final Clock clock;

    public ActionItemApprovalService(ActionItemSuggestionRepository suggestionRepository, TaskService taskService, Clock clock){
        this.suggestionRepository = suggestionRepository;
        this.taskService = taskService;
        this.clock = clock;
    }

    @Transactional
    public Task approve(PmsPrincipal principal, UUID suggestionId, UUID projectId){
        ActionItemSuggestion suggestion = suggestionRepository.findById(suggestionId).orElseThrow();

        Task task = taskService.create(principal, projectId, suggestion.getSuggestedTitle(), null, null, null ,null);
        suggestion.approveAndConvert(task.getId(), principal.membershipId(), clock.instant());
        return task;
    }

    @Transactional
    public void reject(PmsPrincipal principal, UUID suggestionId){
        ActionItemSuggestion suggestion = suggestionRepository.findById(suggestionId).orElseThrow();
        suggestion.reject(principal.membershipId(), clock.instant());
    }
}
