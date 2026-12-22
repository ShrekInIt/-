package com.example.laba6ip.service.queue;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.example.laba6ip.api.dto.response.PageResponse;
import com.example.laba6ip.db.repository.EntityFilters;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.example.laba6ip.api.dto.response.TeamProjectResponse;
import com.example.laba6ip.api.dto.response.TeamResponse;
import com.example.laba6ip.db.repository.TeamRepository;
import com.example.laba6ip.service.mappers.TeamMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TeamQueue {

    private final TeamRepository teamRepository;
    private final TeamMapper teamMapper;

    public PageResponse<TeamResponse> getPage(String search, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by("name").and(Sort.by("id")));

        return PageResponse.from(teamRepository.findAll(
                        EntityFilters.matching(search, "name", null, null, null, null), pageable)
                .map(teamMapper::mapToTeamResponse));
    }

    public TeamResponse getById(String id) {
        return teamMapper.mapToTeamResponse(teamRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Team not found")));
    }

    public List<TeamResponse> getAll() {
        return teamRepository.findAll().stream().map(teamMapper::mapToTeamResponse).toList();
    }

    public List<TeamProjectResponse> getProjects(String teamName) {
        return teamRepository.getProjects(teamName).stream()
                .map(project -> TeamProjectResponse.builder()
                        .teamName(project.getTeamName())
                        .projectId(project.getProjectId())
                        .projectName(project.getProjectName())
                        .taskCount(project.getTaskCount())
                        .build())
                .toList();
    }
}
