package com.jlmasa.pms_backend.task.repository;

import com.jlmasa.pms_backend.task.domain.TaskDependency;
import com.jlmasa.pms_backend.task.domain.TaskDependencyId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TaskDependencyRepository extends JpaRepository<TaskDependency, TaskDependencyId> {
    List<TaskDependency> findByTaskId(UUID task);
}
