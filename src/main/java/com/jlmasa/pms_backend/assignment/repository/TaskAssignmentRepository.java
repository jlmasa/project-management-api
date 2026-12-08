package com.jlmasa.pms_backend.assignment.repository;

import com.jlmasa.pms_backend.assignment.domain.TaskAssignment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskAssignmentRepository extends JpaRepository<TaskAssignment, UUID> {

    Optional<TaskAssignment> findByTaskIdAndEndedAtIsNull(UUID taskId);

    List<TaskAssignment> findByAssignedToMembershipIdAndEndedAtIsNull(UUID membershipId);

    List<TaskAssignment> findByTaskIdOrderByAssignedAtDesc(UUID taskId);

    List<TaskAssignment> findByAssignedToMembershipIdAndAssignedAtBetween(UUID membershipId, Instant from, Instant to);

    @Query("""
        select a from TaskAssignment a
        where exists (select 1 from Task t join Project  p on p.id = t.projectId
        where t.id = a.taskId and p.organizationId = :organizationId)
        and exists (select 1 from WorkSession s
        where s.taskAssignmentId = a.id
        and s.startedAt < :end and (s.endedAt is null or s.endedAt > :start))
""")
    List<TaskAssignment> findOverlappingInOrganization(@Param("organizationId") UUID organizationId, @Param("start") Instant start, @Param("end") Instant end);

    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select ta from TaskAssignment ta where ta.id = :id")
    Optional<TaskAssignment> findByIdForUpdate(@Param("id") UUID id);
}
