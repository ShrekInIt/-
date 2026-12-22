package com.example.laba6ip.impl;

import com.example.laba6ip.api.dto.request.TaskRequest;
import com.example.laba6ip.api.dto.response.PageResponse;
import com.example.laba6ip.api.dto.response.ProjectTaskStatisticResponse;
import com.example.laba6ip.api.dto.response.TaskResponse;
import com.example.laba6ip.api.dto.response.TaskStatusStatisticResponse;
import com.example.laba6ip.api.enums.TaskPriority;
import com.example.laba6ip.api.enums.TaskStatus;
import com.example.laba6ip.api.resource.TaskWebResource;
import com.example.laba6ip.security.UserPrincipal;
import com.example.laba6ip.service.services.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class TaskWebResourceImpl implements TaskWebResource {

    private final TaskService service;

    @Override
    public ResponseEntity<TaskResponse> claim(UUID taskId, UserPrincipal user) {
        return ResponseEntity.ok(service.claim(taskId, user.getUsername()));
    }

    @Override
    public ResponseEntity<TaskResponse> release(UUID taskId, UserPrincipal user) {
        return ResponseEntity.ok(service.release(taskId, user.getUsername()));
    }

    @Override
    public ResponseEntity<TaskResponse> complete(UUID taskId, UserPrincipal user) {
        return ResponseEntity.ok(service.complete(taskId, user.getUsername()));
    }

    @Override
    public ResponseEntity<PageResponse<TaskResponse>> getPage(String search, TaskStatus status,
                                                              TaskPriority priority, UUID projectId, UUID teamId, UUID assigneeId, int page, int size
    ) {
        return ResponseEntity.ok(service.getPage(search, status, priority, projectId, teamId, assigneeId, page, size));
    }

    @Override
    public ResponseEntity<TaskResponse> getTask(String id) {
        return ResponseEntity.ok(service.getTask(id));
    }

    @Override
    public ResponseEntity<List<TaskResponse>> getTasks() {
        return ResponseEntity.ok(service.getTasks());
    }

    @Override
    public ResponseEntity<List<TaskStatusStatisticResponse>> getTaskStatusStatistics() {
        return ResponseEntity.ok(service.getTaskStatusStatistics());
    }

    @Override
    public ResponseEntity<List<ProjectTaskStatisticResponse>> getProjectTaskStatistics() {
        return ResponseEntity.ok(service.getProjectTaskStatistics());
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TaskResponse> create(TaskRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TaskResponse> update(TaskRequest request, String id) {
        return ResponseEntity.ok(service.update(request, id));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TaskResponse> delete(String id) {
        return ResponseEntity.ok(service.delete(id));
    }
}
