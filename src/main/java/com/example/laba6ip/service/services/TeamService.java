package com.example.laba6ip.service.services;

import com.example.laba6ip.api.dto.response.PageResponse;

import java.util.UUID;

import com.example.laba6ip.api.dto.request.TeamRequest;
import com.example.laba6ip.api.dto.response.TeamProjectResponse;
import com.example.laba6ip.api.dto.response.TeamResponse;
import com.example.laba6ip.service.persister.TeamRequestPersister;
import com.example.laba6ip.service.queue.TeamQueue;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRequestPersister persister;
    private final TeamQueue queue;

    @Transactional(readOnly = true)
    public PageResponse<TeamResponse> getPage(String search, int page, int size) {
        return queue.getPage(search, page, size);
    }

    @Transactional(readOnly = true)
    public TeamResponse getTeam(String id) {
        return queue.getById(id);
    }

    @Transactional(readOnly = true)
    public List<TeamResponse> getTeams() {
        return queue.getAll();
    }

    @Transactional(readOnly = true)
    public List<TeamProjectResponse> getProjects(String teamName) {
        return queue.getProjects(teamName);
    }

    @Transactional
    public TeamResponse create(TeamRequest request) {
        return persister.create(request);
    }

    @Transactional
    public TeamResponse update(TeamRequest request, String id) {
        return persister.update(request, id);
    }

    @Transactional
    public TeamResponse delete(String id) {
        return persister.delete(id);
    }
}
