package com.example.laba6ip.api.resource;

import com.example.laba6ip.api.dto.request.LoginRequest;
import com.example.laba6ip.api.dto.request.UserRequest;
import com.example.laba6ip.api.dto.response.LoginResponse;
import com.example.laba6ip.api.dto.response.TeamResponse;
import com.example.laba6ip.api.dto.response.UserResponse;
import com.example.laba6ip.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "auth", description = "Вход и регистрация пользователей")
@RequestMapping("/auth")
public interface AuthWebResource {

    @Operation(summary = "Команды для выбора при регистрации")
    @GetMapping("/teams")
    ResponseEntity<List<TeamResponse>> teams();

    @Operation(summary = "Войти в приложение")
    @PostMapping("/login")
    ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request);

    @Operation(summary = "Зарегистрироваться")
    @PostMapping("/signup")
    ResponseEntity<UserResponse> signup(@RequestBody @Valid UserRequest request);

    @Operation(summary = "Обновить токены")
    @PostMapping("/refresh")
    ResponseEntity<LoginResponse> refresh(
            @Parameter(hidden = true)
            @CookieValue(name = "refreshToken", required = false)
            String refreshToken
    );

    @Operation(summary = "Выйти из приложения")
    @PostMapping("/logout")
    ResponseEntity<Void> logout(
            @Parameter(hidden = true)
            @CookieValue(name = "refreshToken", required = false)
            String refreshToken);

    @Operation(summary = "Получить текущего пользователя")
    @GetMapping("/whoami")
    ResponseEntity<UserResponse> whoami(@AuthenticationPrincipal UserPrincipal user);
}
