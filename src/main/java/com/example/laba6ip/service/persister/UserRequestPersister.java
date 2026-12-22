package com.example.laba6ip.service.persister;

import com.example.laba6ip.api.dto.request.UserPasswordRequest;
import com.example.laba6ip.api.dto.request.UserRequest;
import com.example.laba6ip.api.dto.response.UserResponse;
import com.example.laba6ip.api.enums.TaskStatus;
import com.example.laba6ip.api.enums.UserRole;
import com.example.laba6ip.db.repository.TaskRepository;
import com.example.laba6ip.db.repository.TeamRepository;
import com.example.laba6ip.db.repository.UserRepository;
import com.example.laba6ip.db.table.User;
import com.example.laba6ip.service.mappers.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
public class UserRequestPersister {
    private final UserRepository repository;
    private final TeamRepository teams;
    private final TaskRepository tasks;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper mapper;

    public UserResponse create(UserRequest request) {
        var login = request.login().toLowerCase(Locale.ROOT);

        if (repository.findByLoginIgnoreCase(login).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Логин уже занят.");
        }

        validatePassword(request.password(), request.passwordConfirm());

        var team = teams.findById(request.teamId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Команда не найдена."));
        var user = new User();

        user.setLogin(login);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(UserRole.USER);
        user.setTeam(team);

        return mapper.mapToUserResponse(repository.save(user));
    }

    public UserResponse updatePassword(String login, UserPasswordRequest request) {
        var user = getUserForUpdate(login);

        if (!passwordEncoder.matches(request.oldPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Неверный текущий пароль.");
        }

        validatePassword(request.newPassword(), request.newPasswordConfirm());
        user.setPassword(passwordEncoder.encode(request.newPassword()));

        return mapper.mapToUserResponse(repository.save(user));
    }

    public UserResponse setBlocked(String login, boolean blocked, String currentLogin) {
        if (blocked && login.equalsIgnoreCase(currentLogin)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Нельзя заблокировать самого себя.");
        }

        var user = getUserForUpdate(login);

        user.setBlocked(blocked);

        return mapper.mapToUserResponse(repository.save(user));
    }

    public UserResponse delete(String login) {
        var user = getUserForUpdate(login);

        if (tasks.existsByAssigneeId(user.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Нельзя удалить участника, на которого назначены задачи.");
        }

        var response = mapper.mapToUserResponse(user);

        repository.delete(user);

        return response;
    }

    public UserResponse setTeam(String login, UUID teamId) {
        var user = getUserForUpdate(login);

        if (user.getTeam().getId().equals(teamId)) return mapper.mapToUserResponse(user);

        var team = teams.findById(teamId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Команда не найдена."));

        if (tasks.existsByAssigneeIdAndStatusNot(user.getId(), TaskStatus.DONE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Сначала завершите или освободите задачи участника.");
        }

        user.setTeam(team);

        return mapper.mapToUserResponse(repository.save(user));
    }

    private User getUserForUpdate(String login) {
        return repository.findForUpdate(login)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден."));
    }

    private void validatePassword(String password, String confirmation) {
        if (!Objects.equals(password, confirmation)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Пароли не совпадают.");
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Пароль превышает 72 байта.");
        }
    }
}
