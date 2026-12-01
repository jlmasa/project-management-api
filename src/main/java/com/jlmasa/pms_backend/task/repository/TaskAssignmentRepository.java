package com.jlmasa.pms_backend.task.repository;

import com.jlmasa.pms_backend.assignment.domain.TaskAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskAssignmentRepository extends JpaRepository<TaskAssignment, UUID> {

    Optional<TaskAssignment> findByTaskIdAndEndedAtIsNull(UUID taskId);

    List<TaskAssignment> findByTaskIdOrderByAssignmentAtDesc(UUID taskId);

    List<TaskAssignment> findByAssignedAToMembershipIdAndAssignedAtBetween(UUID membershipId, Instant from, Instant to);

    @Query("""
        select a from TaskAssignment a
        where exists (select 1 from Task t join Project  p on p.id = t.projectId
        where t.id = a.taskId and p.organizationId = :organizationId)
        and exists (select 1 from WorkSession s
        where s.taskAssignmentId = a.id
        and s.startedAt < :end and (s.endedAt is null or s.endedAt > :start))
""")
    List<TaskAssignment> findOverlappingInOrganization(@Param("organizationId") UUID organizationId, @Param("start") Instant start, @Param("end") Instant end);

}
