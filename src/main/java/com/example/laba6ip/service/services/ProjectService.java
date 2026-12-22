package com.example.laba6ip.service.services;

import com.example.laba6ip.api.dto.request.ProjectRequest;
import com.example.laba6ip.api.dto.response.PageResponse;
import com.example.laba6ip.api.dto.response.ProjectResponse;
import com.example.laba6ip.api.enums.ProjectStatus;
import com.example.laba6ip.service.persister.ProjectRequestPersister;
import com.example.laba6ip.service.queue.ProjectQueue;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRequestPersister persister;
    private final ProjectQueue queue;

    @Transactional(readOnly = true)
    public PageResponse<ProjectResponse> getPage(String search, ProjectStatus status, int page, int size) {
        return queue.getPage(search, status, page, size);
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProject(String id) {
        return queue.getById(id);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjects(String search) {
        return queue.getAll(search);
    }

    @Transactional
    public ProjectResponse create(ProjectRequest request) {
        return persister.create(request);
    }

    @Transactional
    public ProjectResponse update(ProjectRequest request, String id) {
        return persister.update(request, id);
    }

    @Transactional
    public ProjectResponse delete(String id) {
        return persister.delete(id);
    }
}
