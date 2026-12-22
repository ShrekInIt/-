package com.example.laba6ip.service.queue;

import com.example.laba6ip.api.dto.response.PageResponse;
import com.example.laba6ip.api.dto.response.TaskResponse;
import com.example.laba6ip.api.enums.TaskPriority;
import com.example.laba6ip.api.enums.TaskStatus;
import com.example.laba6ip.db.repository.EntityFilters;
import com.example.laba6ip.db.repository.TaskRepository;
import com.example.laba6ip.db.repository.projection.ProjectTaskStatisticProjection;
import com.example.laba6ip.db.repository.projection.TaskStatusStatisticProjection;
import com.example.laba6ip.service.mappers.TaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaskQueue {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public PageResponse<TaskResponse> getPage(String search, TaskStatus status,
                                              TaskPriority priority, UUID projectId, UUID teamId, UUID assigneeId, int page, int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("title").and(Sort.by("id")));

        var filter = EntityFilters.<com.example.laba6ip.db.table.Task>matching(
                search, "title", status, priority, projectId, teamId);

        if (assigneeId != null) {
            filter = filter.and((root, query, cb) -> cb.equal(root.get("assignee").get("id"), assigneeId));
        }

        return PageResponse.from(taskRepository.findAll(
                        filter, pageable)
                .map(taskMapper::mapToTaskResponse));
    }

    public TaskResponse getById(String id) {
        return taskMapper.mapToTaskResponse(taskRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found")));
    }

    public List<TaskResponse> getAll() {
        return taskRepository.findAll().stream()
                .map(taskMapper::mapToTaskResponse)
                .toList();
    }

    public List<TaskStatusStatisticProjection> getStatisticsByStatus() {
        return taskRepository.getStatisticsByStatus();
    }

    public List<ProjectTaskStatisticProjection> getStatisticsByProject() {
        return taskRepository.getStatisticsByProject();
    }
}
