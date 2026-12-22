package com.example.laba6ip.impl;

import com.example.laba6ip.api.dto.request.TeamRequest;
import com.example.laba6ip.api.dto.response.PageResponse;
import com.example.laba6ip.api.dto.response.TeamProjectResponse;
import com.example.laba6ip.api.dto.response.TeamResponse;
import com.example.laba6ip.api.resource.TeamWebResource;
import com.example.laba6ip.service.services.TeamService;
import com.example.laba6ip.service.services.UserService;
import com.example.laba6ip.api.dto.response.UserResponse;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class TeamWebResourceImpl implements TeamWebResource {

    private final TeamService service;
    private final UserService users;

    @Override
    public ResponseEntity<PageResponse<UserResponse>> getMembers(UUID teamId, int page, int size) {
        return ResponseEntity.ok(users.getMembers(teamId, page, size));
    }

    @Override
    public ResponseEntity<PageResponse<TeamResponse>> getPage(String search, int page, int size) {
        return ResponseEntity.ok(service.getPage(search, page, size));
    }

    public ResponseEntity<TeamResponse> getTeam(String id) {
        return ResponseEntity.ok(service.getTeam(id));
    }

    public ResponseEntity<List<TeamResponse>> getTeams() {
        return ResponseEntity.ok(service.getTeams());
    }

    public ResponseEntity<List<TeamProjectResponse>> getProjects(String teamName) {
        return ResponseEntity.ok(service.getProjects(teamName));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TeamResponse> create(TeamRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TeamResponse> update(TeamRequest request, String id) {
        return ResponseEntity.ok(service.update(request, id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TeamResponse> delete(String id) {
        return ResponseEntity.ok(service.delete(id));
    }
}
