package com.jlmasa.pms_backend.calendar.service;

import com.jlmasa.pms_backend.calendar.domain.CalendarEvent;
import com.jlmasa.pms_backend.calendar.domain.EventParticipant;
import com.jlmasa.pms_backend.calendar.repository.CalendarEventRepository;
import com.jlmasa.pms_backend.calendar.repository.EventParticipantRepository;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import com.jlmasa.pms_backend.security.authz.ProjectAccessService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class CalendarEventService {

    private final CalendarEventRepository calendarEventRepository;
    private final EventParticipantRepository eventParticipantRepository;
    private final ProjectAccessService projectAccessService;
    private final Clock clock;

    public CalendarEventService(CalendarEventRepository calendarEventRepository, EventParticipantRepository eventParticipantRepository,
                                ProjectAccessService projectAccessService, Clock clock){
        this.calendarEventRepository = calendarEventRepository;
        this.eventParticipantRepository = eventParticipantRepository;
        this.projectAccessService = projectAccessService;
        this.clock = clock;
    }

    @Transactional
    public CalendarEvent create(PmsPrincipal principal, String title, Instant startsAt, UUID projectId,
                                UUID taskId, List<UUID> participantMembershipIds){
        if (projectId != null && !projectAccessService.canView(projectId, principal.membershipId())){
            throw new AccessDeniedException("Project not visible");
        }
        CalendarEvent event = calendarEventRepository.save(
                new CalendarEvent(principal.organizationId(), principal.membershipId(), title, startsAt,
                        clock.instant()));
        if(projectId != null || taskId != null){
            event.linkToProjectAndTask(projectId, taskId);
        }
        participantMembershipIds.forEach(membershipId -> eventParticipantRepository.save(new EventParticipant(event, membershipId)));
        return event;
    }

    @Transactional(readOnly = true)
    public CalendarEvent getVisible(PmsPrincipal principal, UUID eventId){
        CalendarEvent event = calendarEventRepository.findById(eventId).orElseThrow(CalendarEventNotFound::new);
        boolean isParticipant = eventParticipantRepository.findById(
                new com.jlmasa.pms_backend.calendar.domain.EventParticipantId(eventId, principal.membershipId())
        ).isPresent();
        boolean isOrganizer = event.getCreatedByMembershipId().equals(principal.membershipId());
        boolean isProjectMember = event.getProjectId() != null &&
                projectAccessService.canView(event.getProjectId(), principal.membershipId());
        if (!isParticipant && !isProjectMember){
            throw new CalendarEventNotFound();
        }
        return event;
    }
    public static final class CalendarEventNotFound extends RuntimeException{}
}
