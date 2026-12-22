package com.example.laba6ip.api.resource;

import com.example.laba6ip.api.dto.request.UserBlockRequest;
import com.example.laba6ip.api.dto.request.UserPasswordRequest;
import com.example.laba6ip.api.dto.request.UserRequest;
import com.example.laba6ip.api.dto.request.UserTeamRequest;
import com.example.laba6ip.api.dto.response.PageResponse;
import com.example.laba6ip.api.dto.response.UserResponse;
import com.example.laba6ip.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "users", description = "API для управления пользователями")
@RequestMapping("/api/v1/users")
public interface UserWebResource {

    @Operation(summary = "Получить страницу пользователей")
    @GetMapping
    ResponseEntity<PageResponse<UserResponse>> getAll(
            @RequestParam(defaultValue = "0")
            @Min(0)
            int page,
            @RequestParam(defaultValue = "10")
            @Min(1)
            @Max(100)
            int size
    );

    @Operation(summary = "Получить пользователя")
    @GetMapping("/{login}")
    ResponseEntity<UserResponse> get(@PathVariable @NotBlank String login);

    @Operation(summary = "Создать пользователя")
    @PostMapping
    ResponseEntity<UserResponse> create(@RequestBody @Valid UserRequest request);

    @Operation(summary = "Изменить команду участника (только ADMIN)")
    @PutMapping("/{login}/team")
    ResponseEntity<UserResponse> setTeam(
            @PathVariable
            @NotBlank
            String login,
            @RequestBody
            @Valid
            UserTeamRequest request
    );

    @Operation(summary = "Изменить пароль")
    @PutMapping("/{login}")
    ResponseEntity<UserResponse> updatePassword(
            @PathVariable
            @NotBlank
            String login,
            @RequestBody
            @Valid
            UserPasswordRequest request
    );

    @Operation(summary = "Заблокировать или разблокировать пользователя (только ADMIN)")
    @PutMapping(value = "/{login}/block", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<UserResponse> setBlocked(
            @PathVariable
            @NotBlank
            String login,
            @RequestBody
            @Valid
            UserBlockRequest request,
            @Parameter(hidden = true)
            @AuthenticationPrincipal
            UserPrincipal admin
    );

    @Operation(summary = "Удалить пользователя")
    @DeleteMapping("/{login}")
    ResponseEntity<UserResponse> delete(
            @PathVariable
            @NotBlank
            String login
    );
}
