package com.example.laba6ip.impl;

import com.example.laba6ip.api.dto.request.UserBlockRequest;
import com.example.laba6ip.api.dto.request.UserPasswordRequest;
import com.example.laba6ip.api.dto.request.UserRequest;
import com.example.laba6ip.api.dto.request.UserTeamRequest;
import com.example.laba6ip.api.dto.response.PageResponse;
import com.example.laba6ip.api.dto.response.UserResponse;
import com.example.laba6ip.api.resource.UserWebResource;
import com.example.laba6ip.security.UserPrincipal;
import com.example.laba6ip.service.services.AuthService;
import com.example.laba6ip.service.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserWebResourceImpl implements UserWebResource {

    private final UserService service;
    private final AuthService authService;

    @Override
    public ResponseEntity<UserResponse> setTeam(String login, UserTeamRequest request) {
        return ResponseEntity.ok(service.setTeam(login, request.teamId()));
    }

    @Override
    public ResponseEntity<PageResponse<UserResponse>> getAll(int page, int size) {
        return ResponseEntity.ok(service.getAll(page, size));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN') or #login.equalsIgnoreCase(authentication.name)")
    public ResponseEntity<UserResponse> get(String login) {
        return ResponseEntity.ok(service.get(login));
    }

    @Override
    public ResponseEntity<UserResponse> create(UserRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN') or #login.equalsIgnoreCase(authentication.name)")
    public ResponseEntity<UserResponse> updatePassword(String login, UserPasswordRequest request) {
        return ResponseEntity.ok(service.updatePassword(login, request));
    }

    @Override
    public ResponseEntity<UserResponse> setBlocked(String login, UserBlockRequest request, UserPrincipal admin) {
        var user = service.setBlocked(login, request.blocked(), admin.getUsername());

        if (user.blocked()) {
            authService.revokeUserTokens(user.login());
        }

        return ResponseEntity.ok(user);
    }

    @Override
    public ResponseEntity<UserResponse> delete(String login) {
        return ResponseEntity.ok(service.delete(login));
    }
}
