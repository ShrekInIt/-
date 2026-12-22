package com.example.laba6ip.api.resource;

import com.example.laba6ip.api.dto.request.TeamRequest;
import com.example.laba6ip.api.dto.response.PageResponse;
import com.example.laba6ip.api.dto.response.TeamProjectResponse;
import com.example.laba6ip.api.dto.response.TeamResponse;
import com.example.laba6ip.api.dto.response.UserResponse;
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
import java.util.UUID;

@Tag(name = "teams", description = "API для управления командами")
@RequestMapping("/api/v1/teams")
public interface TeamWebResource {

    @Operation(summary = "Получить участников команды")
    @GetMapping("/{teamId}/members")
    ResponseEntity<PageResponse<UserResponse>> getMembers(
            @PathVariable
            UUID teamId,
            @RequestParam(defaultValue = "0")
            @Min(0)
            int page,
            @RequestParam(defaultValue = "10")
            @Min(1)
            @Max(100)
            int size
    );

    @Operation(summary = "Получить страницу записей с поиском и фильтрацией")
    @GetMapping("/page")
    ResponseEntity<PageResponse<TeamResponse>> getPage(
            @RequestParam(defaultValue = "")
            @Size(max = 100)
            String search,
            @RequestParam(defaultValue = "0")
            @Min(0)
            int page,
            @RequestParam(defaultValue = "10")
            @Min(1)
            @Max(100)
            int size
    );

    @Operation(summary = "Получить команду")
    @GetMapping("/{teamId}")
    ResponseEntity<TeamResponse> getTeam(
            @PathVariable("teamId")
            @Size(min = 36, max = 36)
            @Pattern(regexp = "^[0-9a-fA-F-]{36}$")
            String teamId
    );

    @Operation(summary = "Получить список команд")
    @GetMapping
    ResponseEntity<List<TeamResponse>> getTeams();

    @Operation(summary = "Получить проекты команды")
    @GetMapping("/{teamName}/projects")
    ResponseEntity<List<TeamProjectResponse>> getProjects(
            @PathVariable("teamName")
            @Size(min = 1, max = 255)
            String teamName
    );

    @Operation(summary = "Создать команду")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeamResponse> create(@RequestBody @Valid TeamRequest request);

    @Operation(summary = "Обновить команду")
    @PutMapping(value = "/{teamId}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeamResponse> update(
            @RequestBody
            @Valid
            TeamRequest request,
            @PathVariable("teamId")
            @Size(min = 36, max = 36)
            @Pattern(regexp = "^[0-9a-fA-F-]{36}$")
            String teamId
    );

    @Operation(summary = "Удалить команду")
    @DeleteMapping("/{teamId}")
    ResponseEntity<TeamResponse> delete(
            @PathVariable("teamId")
            @Size(min = 36, max = 36)
            @Pattern(regexp = "^[0-9a-fA-F-]{36}$")
            String teamId);
}
