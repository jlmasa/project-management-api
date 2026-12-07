package com.jlmasa.pms_backend.calendar.service;


import com.jlmasa.pms_backend.calendar.domain.CalendarEvent;
import com.jlmasa.pms_backend.calendar.domain.EventParticipantId;
import com.jlmasa.pms_backend.calendar.domain.MeetingNote;
import com.jlmasa.pms_backend.calendar.repository.CalendarEventRepository;
import com.jlmasa.pms_backend.calendar.repository.EventParticipantRepository;
import com.jlmasa.pms_backend.calendar.repository.MeetingNoteRepository;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import com.jlmasa.pms_backend.security.authz.ProjectAccessService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Service
public class MeetingNoteService {

    private final MeetingNoteRepository meetingNoteRepository;
    private final CalendarEventRepository calendarEventRepository;
    private final EventParticipantRepository eventParticipantRepository;
    private final ProjectAccessService projectAccessService;
    private final Clock clock;

    public MeetingNoteService(MeetingNoteRepository meetingNoteRepository,
                              CalendarEventRepository calendarEventRepository,
                              EventParticipantRepository eventParticipantIdRepository,
                              ProjectAccessService projectAccessService, Clock clock){
        this.meetingNoteRepository = meetingNoteRepository;
        this.calendarEventRepository = calendarEventRepository;
        this.eventParticipantRepository = eventParticipantIdRepository;
        this.projectAccessService = projectAccessService;
        this.clock = clock;
    }

    @Transactional
    public MeetingNote create(PmsPrincipal principal, UUID eventId, String content){
        CalendarEvent event = visibleEvent(principal, eventId);
        return meetingNoteRepository.save(new MeetingNote(event, principal.membershipId(), content, clock.instant()));
    }

    @Transactional(readOnly = true)
    public List<MeetingNote> listForEvent(PmsPrincipal principal, UUID eventId){
        visibleEvent(principal, eventId);
        return meetingNoteRepository.findByCalendarEventIdOrderByCreatedAtDesc(eventId);
    }

    @Transactional(readOnly = true)
    public MeetingNote getVisible(PmsPrincipal principal, UUID noteId){
        MeetingNote note = meetingNoteRepository.findById(noteId)
                .orElseThrow(() -> new AccessDeniedException("Meeting note not found.") );
        visibleEvent(principal, note.getCalendarEvent().getId());
        return note;
    }

    private CalendarEvent visibleEvent(PmsPrincipal principal, UUID eventId){
        CalendarEvent event = calendarEventRepository.findById(eventId)
                .filter(e -> e.getOrganizationId().equals(principal.organizationId()))
                .orElseThrow(() -> new AccessDeniedException("Event not found."));
        UUID me = principal.membershipId();
        boolean participant = eventParticipantRepository.existsById(new EventParticipantId(eventId, me));
        boolean organizer = me.equals(event.getCreatedByMembershipId());
        boolean projectMember = event.getProjectId() != null &&
                projectAccessService.canView(event.getProjectId(), me);
        if(!(participant || organizer || projectMember)){
            throw new AccessDeniedException("Event not found.");
        }
        return event;
    }

}
