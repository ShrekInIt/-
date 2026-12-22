package com.example.laba6ip.service.services;

import com.example.laba6ip.api.dto.response.PageResponse;

import java.util.UUID;

import com.example.laba6ip.api.enums.TaskStatus;
import com.example.laba6ip.api.enums.TaskPriority;

import com.example.laba6ip.api.dto.request.TaskRequest;
import com.example.laba6ip.api.dto.response.ProjectTaskStatisticResponse;
import com.example.laba6ip.api.dto.response.TaskResponse;
import com.example.laba6ip.api.dto.response.TaskStatusStatisticResponse;
import com.example.laba6ip.service.persister.TaskRequestPersister;
import com.example.laba6ip.service.queue.TaskQueue;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRequestPersister persister;
    private final TaskQueue queue;

    @Transactional
    public TaskResponse claim(UUID id, String login) {
        return persister.claim(id, login);
    }

    @Transactional
    public TaskResponse release(UUID id, String login) {
        return persister.release(id, login);
    }

    @Transactional
    public TaskResponse complete(UUID id, String login) {
        return persister.complete(id, login);
    }

    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> getPage(String search, TaskStatus status, TaskPriority priority, UUID projectId, UUID teamId, UUID assigneeId, int page, int size) {
        return queue.getPage(search, status, priority, projectId, teamId, assigneeId, page, size);
    }

    @Transactional(readOnly = true)
    public TaskResponse getTask(String id) {
        return queue.getById(id);
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getTasks() {
        return queue.getAll();
    }

    @Transactional(readOnly = true)
    public List<TaskStatusStatisticResponse> getTaskStatusStatistics() {
        return queue.getStatisticsByStatus().stream()
                .map(statistic -> TaskStatusStatisticResponse.builder()
                        .status(statistic.getStatus())
                        .taskCount(statistic.getTaskCount())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectTaskStatisticResponse> getProjectTaskStatistics() {
        return queue.getStatisticsByProject().stream()
                .map(statistic -> ProjectTaskStatisticResponse.builder()
                        .projectId(statistic.getProjectId())
                        .taskCount(statistic.getTaskCount())
                        .build())
                .toList();
    }

    @Transactional
    public TaskResponse create(TaskRequest request) {
        return persister.create(request);
    }

    @Transactional
    public TaskResponse update(TaskRequest request, String id) {
        return persister.update(request, id);
    }

    @Transactional
    public TaskResponse delete(String id) {
        return persister.delete(id);
    }
}
