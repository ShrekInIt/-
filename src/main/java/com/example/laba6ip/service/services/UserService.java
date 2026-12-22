package com.example.laba6ip.service.services;

import com.example.laba6ip.api.dto.request.UserPasswordRequest;
import com.example.laba6ip.api.dto.request.UserRequest;
import com.example.laba6ip.api.dto.response.PageResponse;
import com.example.laba6ip.api.dto.response.UserResponse;
import com.example.laba6ip.service.persister.UserRequestPersister;
import com.example.laba6ip.service.queue.UserQueue;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {
    private final UserQueue queue;
    private final UserRequestPersister persister;

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getMembers(UUID teamId, int page, int size) {
        return queue.getMembers(teamId, page, size);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAll(int page, int size) {
        return queue.getAll(page, size);
    }

    @Transactional(readOnly = true)
    public UserResponse get(String login) {
        return queue.get(login);
    }

    @Transactional
    public UserResponse create(UserRequest request) {
        return persister.create(request);
    }

    @Transactional
    public UserResponse updatePassword(String login, UserPasswordRequest request) {
        return persister.updatePassword(login, request);
    }

    @Transactional
    public UserResponse setBlocked(String login, boolean blocked, String currentLogin) {
        return persister.setBlocked(login, blocked, currentLogin);
    }

    @Transactional
    public UserResponse delete(String login) {
        return persister.delete(login);
    }

    @Transactional
    public UserResponse setTeam(String login, UUID teamId) {
        return persister.setTeam(login, teamId);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(@NonNull String username) {
        return queue.loadUserByUsername(username);
    }
}
