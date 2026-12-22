package com.example.laba6ip.service.mappers;

import com.example.laba6ip.api.dto.request.TaskRequest;
import com.example.laba6ip.api.dto.response.TaskResponse;
import com.example.laba6ip.db.table.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface TaskMapper {

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "teamId", source = "team.id")
    @Mapping(target = "assigneeId", source = "assignee.id")
    @Mapping(target = "assigneeLogin", source = "assignee.login")
    @Mapping(target = "id", source = "id")
    TaskResponse mapToTaskResponse(Task task);

    @Mapping(target = "project", ignore = true)
    @Mapping(target = "assignee", ignore = true)
    @Mapping(target = "team", ignore = true)
    @Mapping(target = "id", ignore = true)
    Task mapToNewTask(TaskRequest request);

    @Mapping(target = "project", ignore = true)
    @Mapping(target = "assignee", ignore = true)
    @Mapping(target = "team", ignore = true)
    @Mapping(target = "id", ignore = true)
    void updateTaskFromRequest(TaskRequest request, @MappingTarget Task task);
}

