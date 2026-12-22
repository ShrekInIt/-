package com.example.laba6ip.service.queue;

import com.example.laba6ip.api.dto.response.PageResponse;
import com.example.laba6ip.api.dto.response.ProjectResponse;
import com.example.laba6ip.api.enums.ProjectStatus;
import com.example.laba6ip.db.repository.EntityFilters;
import com.example.laba6ip.db.repository.ProjectRepository;
import com.example.laba6ip.db.table.Project;
import com.example.laba6ip.service.mappers.ProjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjectQueue {

    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;

    public PageResponse<ProjectResponse> getPage(String search, ProjectStatus status, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by("name").and(Sort.by("id")));

        return PageResponse.from(projectRepository.findAll(

                        EntityFilters.matching(search, "name", status, null, null, null), pageable)
                .map(projectMapper::mapToProjectResponse));
    }

    public ProjectResponse getById(String id) {
        return projectMapper.mapToProjectResponse(projectRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found")));
    }

    public List<ProjectResponse> getAll(String search) {
        var normalizedSearch = search == null ? "" : search.trim();

        var projects = normalizedSearch.isEmpty()
                ? projectRepository.findAll()
                : projectRepository
                .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                        normalizedSearch,
                        normalizedSearch);

        return projects.stream()
                .sorted(Comparator.comparing(Project::getName).thenComparing(Project::getId))
                .map(projectMapper::mapToProjectResponse).toList();
    }
}
