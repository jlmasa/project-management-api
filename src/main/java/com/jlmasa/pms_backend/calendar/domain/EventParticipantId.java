package com.jlmasa.pms_backend.calendar.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class EventParticipantId implements Serializable {
    @Column(name = "calendar_event_id", nullable = false)
    private UUID calendarEventId;
    @Column(name = "organization_membership_id", nullable = false)
    private UUID organizationMembershipId;

    protected EventParticipantId() {}

    public EventParticipantId(UUID calendarEventId, UUID organizationMembershipId){
        this.calendarEventId = Objects.requireNonNull(calendarEventId);
        this.organizationMembershipId = Objects.requireNonNull(organizationMembershipId);
    }

    public UUID getCalendarEventId() {return calendarEventId;}
    public UUID getOrganizationMembershipId() {return organizationMembershipId;}

    @Override
    public boolean equals(Object o){
        if(this==o) return true;
        if(!(o instanceof EventParticipantId other)) return false;
        return calendarEventId.equals(other.calendarEventId) && organizationMembershipId.equals(other.organizationMembershipId);
    }

    @Override
    public int hashCode() {return Objects.hash(calendarEventId, organizationMembershipId);}

}
