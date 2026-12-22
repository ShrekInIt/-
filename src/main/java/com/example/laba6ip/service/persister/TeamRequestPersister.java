package com.example.laba6ip.service.persister;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.laba6ip.api.dto.request.TeamRequest;
import com.example.laba6ip.api.dto.response.TeamResponse;
import com.example.laba6ip.db.repository.TeamRepository;
import com.example.laba6ip.db.table.Team;
import com.example.laba6ip.service.mappers.TeamMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TeamRequestPersister {

    private final TeamMapper teamMapper;
    private final TeamRepository teamRepository;

    @Transactional
    public TeamResponse create(TeamRequest request) {
        var team = teamMapper.mapToNewTeam(request);

        teamRepository.save(team);

        return teamMapper.mapToTeamResponse(team);
    }

    @Transactional
    public TeamResponse update(TeamRequest request, String id) {
        var team = getTeamById(id);

        teamMapper.updateTeamFromRequest(request, team);

        teamRepository.save(team);

        return teamMapper.mapToTeamResponse(team);
    }

    @Transactional
    public TeamResponse delete(String id) {
        var team = getTeamById(id);

        teamRepository.delete(team);

        return teamMapper.mapToTeamResponse(team);
    }

    private Team getTeamById(String id) {
        return teamRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Team not found"));
    }
}
