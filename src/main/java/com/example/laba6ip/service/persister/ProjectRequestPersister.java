package com.example.laba6ip.service.persister;

import com.example.laba6ip.api.dto.request.ProjectRequest;
import com.example.laba6ip.api.dto.response.ProjectResponse;
import com.example.laba6ip.db.repository.ProjectRepository;
import com.example.laba6ip.db.table.Project;
import com.example.laba6ip.service.mappers.ProjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProjectRequestPersister {

    private final ProjectMapper projectMapper;
    private final ProjectRepository projectRepository;

    @Transactional
    public ProjectResponse create(ProjectRequest request) {
        var project = projectMapper.mapToNewProject(request);

        projectRepository.save(project);

        return projectMapper.mapToProjectResponse(project);
    }

    @Transactional
    public ProjectResponse update(ProjectRequest request, String id) {
        var project = getProjectById(id);

        projectMapper.updateProjectFromRequest(request, project);

        projectRepository.save(project);

        return projectMapper.mapToProjectResponse(project);
    }

    @Transactional
    public ProjectResponse delete(String id) {
        var project = getProjectById(id);

        projectRepository.delete(project);

        return projectMapper.mapToProjectResponse(project);
    }

    private Project getProjectById(String id) {
        return projectRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }
}
