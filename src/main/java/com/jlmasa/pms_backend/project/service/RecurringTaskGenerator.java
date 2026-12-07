package com.jlmasa.pms_backend.project.service;

import com.jlmasa.pms_backend.project.domain.RecurringTaskRule;
import com.jlmasa.pms_backend.project.repository.RecurringTaskRuleRepository;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import com.jlmasa.pms_backend.task.service.TaskService;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Component
public class RecurringTaskGenerator {

    private final RecurringTaskRuleRepository ruleRepository;
    private final TaskService taskService;
    private final Clock clock;

    public RecurringTaskGenerator(RecurringTaskRuleRepository ruleRepository, TaskService taskService,
                                  Clock clock){
        this.ruleRepository = ruleRepository;
        this.taskService = taskService;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "PT5M")
    public void generateDueTasks() {
        Instant now = clock.instant();

        List<RecurringTaskRule> dueRules = ruleRepository.findByActiveTrueAndNextRunAtBefore(now);
        for (RecurringTaskRule rule : dueRules){
            generateOne(rule, now);
        }
    }

    @Transactional
    void generateOne(RecurringTaskRule rule, Instant now){
        RecurringTaskRule locked = ruleRepository.findByIdForUpdate(rule.getId()).orElseThrow();
        if (locked.getNextRunAt() == null || locked.getNextRunAt().isAfter(now)){
            return;
        }

        PmsPrincipal systemActingAsCreator = new PmsPrincipal(
                null, null, locked.getCreatedByMembershipId());

        taskService.create(systemActingAsCreator, locked.getProject().getId(), locked.getTitle(), null, null,
                null, null);

        Instant nextRun = computeNextRun(locked.getRecurrenceRule(),now);
        locked.recordGeneration(now, nextRun);
    }
    private Instant computeNextRun(String recurrenceRule, Instant from){
        return from.plus(java.time.Duration.ofDays(1));
    }
}
