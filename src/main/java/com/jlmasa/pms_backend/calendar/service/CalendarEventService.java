package com.jlmasa.pms_backend.calendar.service;

import com.jlmasa.pms_backend.calendar.domain.CalendarEvent;
import com.jlmasa.pms_backend.calendar.repository.CalendarEventRepository;
import com.jlmasa.pms_backend.calendar.repository.EventParticipantRepository;
import com.jlmasa.pms_backend.security.authz.ProjectAccessService;
import org.springframework.stereotype.Service;

import java.time.Clock;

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

}
