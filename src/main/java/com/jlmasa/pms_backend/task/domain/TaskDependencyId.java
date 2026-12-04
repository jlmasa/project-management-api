package com.jlmasa.pms_backend.task.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class TaskDependencyId implements Serializable {

    @Column(name = "task_id", nullable = false)
    private UUID taskId;
    @Column(name = "depends_on_task_id", nullable = false)
    private UUID dependsOnTaskId;

    protected TaskDependencyId(){}

    public TaskDependencyId(UUID taskId, UUID dependsOnTaskId){
        this.taskId = Objects.requireNonNull(taskId);
        this.dependsOnTaskId = Objects.requireNonNull(dependsOnTaskId);
    }
    public UUID getTaskId(){return taskId;}
    public UUID getDependsOnTaskId() {return dependsOnTaskId;}

    @Override
    public boolean equals(Object o){
        if(this==o)return true;
        if(!(o instanceof TaskDependencyId other)) return false;
        return taskId.equals(other.taskId) && dependsOnTaskId.equals(other.dependsOnTaskId);
    }
    @Override
    public int hashCode() {return Objects.hash(taskId, dependsOnTaskId);}
}
