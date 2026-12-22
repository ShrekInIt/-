package com.example.laba6ip.impl;

import com.example.laba6ip.api.dto.request.LoginRequest;
import com.example.laba6ip.api.dto.request.UserRequest;
import com.example.laba6ip.api.dto.response.LoginResponse;
import com.example.laba6ip.api.dto.response.TeamResponse;
import com.example.laba6ip.api.dto.response.UserResponse;
import com.example.laba6ip.api.resource.AuthWebResource;
import com.example.laba6ip.security.JwtProperties;
import com.example.laba6ip.security.UserPrincipal;
import com.example.laba6ip.service.services.AuthService;
import com.example.laba6ip.service.services.TeamService;
import com.example.laba6ip.service.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class AuthWebResourceImpl implements AuthWebResource {

    private final AuthService authService;
    private final UserService userService;
    private final JwtProperties properties;
    private final TeamService teamService;

    @Override
    public ResponseEntity<List<TeamResponse>> teams() {
        return ResponseEntity.ok(teamService.getTeams());
    }

    @Override
    public ResponseEntity<LoginResponse> login(LoginRequest request) {
        var tokens = authService.login(request);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.SET_COOKIE, refreshCookie(tokens.refreshToken(), properties.getRefreshTtl()))
                .body(new LoginResponse(tokens.accessToken(), tokens.expiresIn()));
    }

    @Override
    public ResponseEntity<UserResponse> signup(UserRequest request) {
        return ResponseEntity.ok().body(userService.create(request));
    }

    @Override
    public ResponseEntity<LoginResponse> refresh(String refreshToken) {
        var tokens = authService.refresh(refreshToken);

        var response = ResponseEntity.ok().cacheControl(CacheControl.noStore());

        if (!tokens.refreshToken().equals(refreshToken)) {
            response.header(HttpHeaders.SET_COOKIE, refreshCookie(tokens.refreshToken(), properties.getRefreshTtl()));
        }

        return response.body(new LoginResponse(tokens.accessToken(), tokens.expiresIn()));
    }

    @Override
    public ResponseEntity<Void> logout(String refreshToken) {
        authService.logout(refreshToken);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.SET_COOKIE, refreshCookie("", Duration.ZERO))
                .build();
    }

    @Override
    public ResponseEntity<UserResponse> whoami(UserPrincipal user) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(userService.get(user.getUsername()));
    }

    private String refreshCookie(String token, Duration age) {
        return ResponseCookie.from("refreshToken", token)
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/auth")
                .maxAge(age)
                .build()
                .toString();
    }
}
