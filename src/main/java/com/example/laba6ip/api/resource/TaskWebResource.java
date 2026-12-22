package com.example.laba6ip.api.resource;

import com.example.laba6ip.api.dto.request.TaskRequest;
import com.example.laba6ip.api.dto.response.PageResponse;
import com.example.laba6ip.api.dto.response.ProjectTaskStatisticResponse;
import com.example.laba6ip.api.dto.response.TaskResponse;
import com.example.laba6ip.api.dto.response.TaskStatusStatisticResponse;
import com.example.laba6ip.api.enums.TaskPriority;
import com.example.laba6ip.api.enums.TaskStatus;
import com.example.laba6ip.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "tasks", description = "API для управления задачами")
@RequestMapping("/api/v1/tasks")
public interface TaskWebResource {

    @Operation(summary = "Взять свободную задачу своей команды в работу")
    @PutMapping("/{taskId}/claim")
    ResponseEntity<TaskResponse> claim(
            @PathVariable
            UUID taskId,
            @Parameter(hidden = true)
            @AuthenticationPrincipal
            UserPrincipal user
    );

    @Operation(summary = "Освободить свою незавершённую задачу")
    @PutMapping("/{taskId}/release")
    ResponseEntity<TaskResponse> release(
            @PathVariable
            UUID taskId,
            @Parameter(hidden = true)
            @AuthenticationPrincipal
            UserPrincipal user
    );

    @Operation(summary = "Завершить свою задачу в работе")
    @PutMapping("/{taskId}/complete")
    ResponseEntity<TaskResponse> complete(
            @PathVariable
            UUID taskId,
            @Parameter(hidden = true)
            @AuthenticationPrincipal
            UserPrincipal user
    );

    @Operation(summary = "Получить страницу записей с поиском и фильтрацией")
    @GetMapping("/page")
    ResponseEntity<PageResponse<TaskResponse>> getPage(
            @RequestParam(defaultValue = "")
            @Size(max = 100)
            String search,
            @RequestParam(required = false)
            TaskStatus status,
            @RequestParam(required = false)
            TaskPriority priority,
            @RequestParam(required = false)
            UUID projectId,
            @RequestParam(required = false)
            UUID teamId,
            @RequestParam(required = false)
            UUID assigneeId,
            @RequestParam(defaultValue = "0")
            @Min(0)
            int page,
            @RequestParam(defaultValue = "10")
            @Min(1)
            @Max(100)
            int size
    );

    @Operation(summary = "Получить задачу")
    @GetMapping("/{taskId}")
    ResponseEntity<TaskResponse> getTask(
            @PathVariable("taskId")
            @Size(min = 36, max = 36)
            @Pattern(regexp = "^[0-9a-fA-F-]{36}$")
            String taskId
    );

    @Operation(summary = "Получить список задач")
    @GetMapping
    ResponseEntity<List<TaskResponse>> getTasks();

    @Operation(summary = "Получить статистику задач по статусам")
    @GetMapping("/statistics/status")
    ResponseEntity<List<TaskStatusStatisticResponse>> getTaskStatusStatistics();

    @Operation(summary = "Получить статистику задач по проектам")
    @GetMapping("/statistics/project")
    ResponseEntity<List<ProjectTaskStatisticResponse>> getProjectTaskStatistics();

    @Operation(summary = "Создать задачу")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TaskResponse> create(@RequestBody @Valid TaskRequest request);

    @Operation(summary = "Обновить задачу")
    @PutMapping(value = "/{taskId}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TaskResponse> update(
            @RequestBody @Valid TaskRequest request,
            @PathVariable("taskId")
            @Size(min = 36, max = 36)
            @Pattern(regexp = "^[0-9a-fA-F-]{36}$")
            String taskId
    );

    @Operation(summary = "Удалить задачу")
    @DeleteMapping("/{taskId}")
    ResponseEntity<TaskResponse> delete(
            @PathVariable("taskId")
            @Size(min = 36, max = 36)
            @Pattern(regexp = "^[0-9a-fA-F-]{36}$")
            String taskId
    );
}
