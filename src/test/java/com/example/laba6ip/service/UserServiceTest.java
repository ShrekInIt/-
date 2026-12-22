package com.example.laba6ip.service;

import com.example.laba6ip.api.dto.request.UserPasswordRequest;
import com.example.laba6ip.api.dto.request.UserRequest;
import com.example.laba6ip.api.enums.TaskStatus;
import com.example.laba6ip.api.enums.UserRole;
import com.example.laba6ip.db.repository.TaskRepository;
import com.example.laba6ip.db.repository.TeamRepository;
import com.example.laba6ip.db.repository.UserRepository;
import com.example.laba6ip.db.table.Team;
import com.example.laba6ip.db.table.User;
import com.example.laba6ip.service.mappers.UserMapper;
import com.example.laba6ip.service.persister.UserRequestPersister;
import com.example.laba6ip.service.queue.UserQueue;
import com.example.laba6ip.service.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    UserRepository repository;
    @Mock
    TeamRepository teams;
    @Mock
    TaskRepository tasks;
    @Mock
    PasswordEncoder passwordEncoder;
    UserService service;
    User user;
    Team team;

    @BeforeEach
    void prepare() {
        var mapper = Mappers.getMapper(UserMapper.class);
        service = new UserService(new UserQueue(repository, teams, mapper),
                new UserRequestPersister(repository, teams, tasks, passwordEncoder, mapper));
        team = new Team();
        team.setId(UUID.randomUUID());
        team.setName("Alpha");
        user = new User();
        user.setId(UUID.randomUUID());
        user.setLogin("member");
        user.setRole(UserRole.USER);
        user.setTeam(team);
    }

    @Test
    void registrationBindsUserToExistingTeamAndHashesPassword() {
        when(teams.findById(team.getId())).thenReturn(Optional.of(team));
        when(passwordEncoder.encode("secret")).thenReturn("hash");
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
        var response = service.create(new UserRequest("Member", "secret", "secret", team.getId()));
        var captor = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getPassword()).isEqualTo("hash");
        assertThat(response.login()).isEqualTo("member");
        assertThat(response.teamId()).isEqualTo(team.getId());
        assertThat(response.roles()).containsExactly("USER");
    }

    @Test
    void registrationRejectsMissingTeam() {
        assertThatThrownBy(() -> service.create(new UserRequest("member", "secret", "secret", UUID.randomUUID())))
                .isInstanceOfSatisfying(ResponseStatusException.class, ex -> assertThat(ex.getStatusCode().value()).isEqualTo(404));
        verify(repository, never()).save(any());
    }

    @Test
    void cannotMoveMemberWithUnfinishedWork() {
        when(repository.findForUpdate("member")).thenReturn(Optional.of(user));
        var other = new Team();
        other.setId(UUID.randomUUID());
        when(teams.findById(other.getId())).thenReturn(Optional.of(other));
        when(tasks.existsByAssigneeIdAndStatusNot(user.getId(), TaskStatus.DONE)).thenReturn(true);
        assertThatThrownBy(() -> service.setTeam("member", other.getId()))
                .isInstanceOfSatisfying(ResponseStatusException.class, ex -> assertThat(ex.getStatusCode().value()).isEqualTo(409));
        assertThat(user.getTeam()).isSameAs(team);
    }

    @Test
    void completedWorkDoesNotPreventMovingToNewTeam() {
        when(repository.findForUpdate("member")).thenReturn(Optional.of(user));
        var other = new Team();
        other.setId(UUID.randomUUID());
        other.setName("Beta");
        when(teams.findById(other.getId())).thenReturn(Optional.of(other));
        when(repository.save(user)).thenReturn(user);
        assertThat(service.setTeam("member", other.getId()).teamName()).isEqualTo("Beta");
    }

    @Test
    void cannotDeleteAssigneeAndLoseTaskHistory() {
        when(repository.findForUpdate("member")).thenReturn(Optional.of(user));
        when(tasks.existsByAssigneeId(user.getId())).thenReturn(true);
        assertThatThrownBy(() -> service.delete("member"))
                .isInstanceOfSatisfying(ResponseStatusException.class, ex -> assertThat(ex.getStatusCode().value()).isEqualTo(409));
        verify(repository, never()).delete(any());
    }

    @Test
    void membersOfUnknownTeamReturnNotFound() {
        assertThatThrownBy(() -> service.getMembers(UUID.randomUUID(), 0, 10))
                .isInstanceOfSatisfying(ResponseStatusException.class, ex -> assertThat(ex.getStatusCode().value()).isEqualTo(404));
    }

    @Test
    void securityLookupKeepsCredentialsRoleAndBlockState() {
        user.setPassword("hash");
        user.setBlocked(true);
        when(repository.findByLoginIgnoreCase("member")).thenReturn(Optional.of(user));
        var principal = service.loadUserByUsername("member");
        assertThat(principal.getUsername()).isEqualTo("member");
        assertThat(principal.getPassword()).isEqualTo("hash");
        assertThat(principal.isAccountNonLocked()).isFalse();
        assertThat(principal.getAuthorities()).extracting("authority").containsExactly("ROLE_USER");
        verify(repository, never()).save(any());
    }

    @Test
    void absentAccountHasDifferentErrorsForLoginAndApiLookup() {
        assertThatThrownBy(() -> service.loadUserByUsername("missing"))
                .isInstanceOf(UsernameNotFoundException.class);
        assertThatThrownBy(() -> service.get("missing"))
                .isInstanceOfSatisfying(ResponseStatusException.class, ex -> assertThat(ex.getStatusCode().value()).isEqualTo(404));
    }

    @Test
    void invalidCurrentPasswordCannotChangeCredentials() {
        user.setPassword("existing-hash");
        when(repository.findForUpdate("member")).thenReturn(Optional.of(user));
        assertThatThrownBy(() -> service.updatePassword("member",
                new UserPasswordRequest("wrong", "new-secret", "new-secret")))
                .isInstanceOfSatisfying(ResponseStatusException.class, ex -> assertThat(ex.getStatusCode().value()).isEqualTo(400));
        assertThat(user.getPassword()).isEqualTo("existing-hash");
        verify(repository, never()).save(any());
    }
}
