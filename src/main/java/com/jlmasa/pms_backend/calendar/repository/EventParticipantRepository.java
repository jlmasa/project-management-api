package com.jlmasa.pms_backend.calendar.repository;

import com.jlmasa.pms_backend.calendar.domain.EventParticipant;
import com.jlmasa.pms_backend.calendar.domain.EventParticipantId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EventParticipantRepository extends JpaRepository<EventParticipant, EventParticipantId> {
    List<EventParticipant> findByCalendarEventId(UUID calendarEventId);
}
