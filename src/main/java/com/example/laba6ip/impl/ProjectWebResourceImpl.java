package com.example.laba6ip.impl;

import com.example.laba6ip.api.dto.request.ProjectRequest;
import com.example.laba6ip.api.dto.response.PageResponse;
import com.example.laba6ip.api.dto.response.ProjectResponse;
import com.example.laba6ip.api.enums.ProjectStatus;
import com.example.laba6ip.api.resource.ProjectWebResource;
import com.example.laba6ip.service.services.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ProjectWebResourceImpl implements ProjectWebResource {

    private final ProjectService service;

    @Override
    public ResponseEntity<PageResponse<ProjectResponse>> getPage(String search, ProjectStatus status, int page, int size) {
        return ResponseEntity.ok(service.getPage(search, status, page, size));
    }

    public ResponseEntity<ProjectResponse> getProject(String id) {
        return ResponseEntity.ok(service.getProject(id));
    }

    public ResponseEntity<List<ProjectResponse>> getProjects(String search) {
        return ResponseEntity.ok(service.getProjects(search));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProjectResponse> create(ProjectRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProjectResponse> update(ProjectRequest request, String id) {
        return ResponseEntity.ok(service.update(request, id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProjectResponse> delete(String id) {
        return ResponseEntity.ok(service.delete(id));
    }
}
