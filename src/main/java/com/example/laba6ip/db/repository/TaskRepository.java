package com.example.laba6ip.db.repository;

import com.example.laba6ip.api.enums.TaskStatus;
import com.example.laba6ip.db.repository.projection.ProjectTaskStatisticProjection;
import com.example.laba6ip.db.repository.projection.TaskStatusStatisticProjection;
import com.example.laba6ip.db.table.Task;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID>, JpaSpecificationExecutor<Task> {

    List<Task> findByProjectId(UUID projectId);

    boolean existsByAssigneeId(UUID assigneeId);

    boolean existsByAssigneeIdAndStatusNot(UUID assigneeId, TaskStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Task t where t.id = :id")
    Optional<Task> findForUpdate(UUID id);

    @Query("""
            select t.status as status, count(t) as taskCount
            from Task t
            group by t.status
            order by t.status
            """)
    List<TaskStatusStatisticProjection> getStatisticsByStatus();

    @Query("""
            select t.project.id as projectId, count(t) as taskCount
            from Task t
            group by t.project.id
            order by count(t) desc
            """)
    List<ProjectTaskStatisticProjection> getStatisticsByProject();
}
