package com.example.laba6ip.service.mappers;

import com.example.laba6ip.api.dto.request.TeamRequest;
import com.example.laba6ip.api.dto.response.TeamResponse;
import com.example.laba6ip.db.table.Team;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface TeamMapper {

    @Mapping(target = "id", source = "id")
    TeamResponse mapToTeamResponse(Team team);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    Team mapToNewTeam(TeamRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    void updateTeamFromRequest(TeamRequest request, @MappingTarget Team team);
}

