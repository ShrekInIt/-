package com.example.laba6ip.service.mappers;

import com.example.laba6ip.api.dto.response.UserResponse;
import com.example.laba6ip.db.table.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    @Mapping(target = "teamId", source = "team.id")
    @Mapping(target = "teamName", source = "team.name")
    @Mapping(target = "roles", expression = "java(java.util.List.of(user.getRole().name()))")
    UserResponse mapToUserResponse(User user);
}
