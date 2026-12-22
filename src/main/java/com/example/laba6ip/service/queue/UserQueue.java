package com.example.laba6ip.service.queue;

import com.example.laba6ip.api.dto.response.PageResponse;
import com.example.laba6ip.api.dto.response.UserResponse;
import com.example.laba6ip.db.repository.TeamRepository;
import com.example.laba6ip.db.repository.UserRepository;
import com.example.laba6ip.security.UserPrincipal;
import com.example.laba6ip.service.mappers.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserQueue {
    private final UserRepository repository;
    private final TeamRepository teams;
    private final UserMapper mapper;

    public PageResponse<UserResponse> getMembers(UUID teamId, int page, int size) {
        if (!teams.existsById(teamId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Команда не найдена.");
        }

        return PageResponse.from(repository.findByTeamId(teamId,
                PageRequest.of(page, size, Sort.by("login"))).map(mapper::mapToUserResponse));
    }

    public PageResponse<UserResponse> getAll(int page, int size) {
        return PageResponse.from(repository.findAll(PageRequest.of(page, size, Sort.by("login")))
                .map(mapper::mapToUserResponse));
    }

    public UserResponse get(String login) {
        return mapper.mapToUserResponse(repository.findByLoginIgnoreCase(login)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден.")));
    }

    public UserDetails loadUserByUsername(String username) {
        var user = repository.findByLoginIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Неверный логин или пароль."));

        return new UserPrincipal(user);
    }
}
