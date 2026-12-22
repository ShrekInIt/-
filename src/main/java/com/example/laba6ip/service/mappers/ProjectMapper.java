package com.example.laba6ip.service.mappers;

import com.example.laba6ip.api.dto.request.ProjectRequest;
import com.example.laba6ip.api.dto.response.ProjectResponse;
import com.example.laba6ip.db.table.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface ProjectMapper {

    @Mapping(target = "id", source = "id")
    ProjectResponse mapToProjectResponse(Project project);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    Project mapToNewProject(ProjectRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    void updateProjectFromRequest(ProjectRequest request, @MappingTarget Project project);
}

