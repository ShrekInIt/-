package com.example.laba6ip.api.resource;

import com.example.laba6ip.api.dto.request.ProjectRequest;
import com.example.laba6ip.api.dto.response.PageResponse;
import com.example.laba6ip.api.dto.response.ProjectResponse;
import com.example.laba6ip.api.enums.ProjectStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "projects", description = "API для управления проектами")
@RequestMapping("/api/v1/projects")
public interface ProjectWebResource {

    @Operation(summary = "Получить страницу записей с поиском и фильтрацией")
    @GetMapping("/page")
    ResponseEntity<PageResponse<ProjectResponse>> getPage(
            @RequestParam(defaultValue = "")
            @Size(max = 100)
            String search,
            @RequestParam(required = false)
            ProjectStatus status,
            @RequestParam(defaultValue = "0")
            @Min(0)
            int page,
            @RequestParam(defaultValue = "10")
            @Min(1)
            @Max(100)
            int size
    );

    @Operation(summary = "Получить проект")
    @GetMapping("/{projectId}")
    ResponseEntity<ProjectResponse> getProject(
            @PathVariable("projectId")
            @Size(min = 36, max = 36)
            @Pattern(regexp = "^[0-9a-fA-F-]{36}$")
            String projectId);

    @Operation(summary = "Получить список проектов")
    @GetMapping
    ResponseEntity<List<ProjectResponse>> getProjects(
            @RequestParam(name = "search", defaultValue = "")
            @Size(max = 100)
            String search);

    @Operation(summary = "Создать проект")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ProjectResponse> create(@RequestBody @Valid ProjectRequest request);

    @Operation(summary = "Обновить проект")
    @PutMapping(value = "/{projectId}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ProjectResponse> update(
            @RequestBody @Valid ProjectRequest request,
            @PathVariable("projectId")
            @Size(min = 36, max = 36) @Pattern(regexp = "^[0-9a-fA-F-]{36}$")
            String projectId);

    @Operation(summary = "Удалить проект")
    @DeleteMapping("/{projectId}")
    ResponseEntity<ProjectResponse> delete(
            @PathVariable("projectId")
            @Size(min = 36, max = 36)
            @Pattern(regexp = "^[0-9a-fA-F-]{36}$")
            String projectId);
}
