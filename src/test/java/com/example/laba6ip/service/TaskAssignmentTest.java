package com.example.laba6ip.service;

import com.example.laba6ip.api.dto.request.TaskRequest;
import com.example.laba6ip.api.enums.TaskStatus;
import com.example.laba6ip.db.repository.ProjectRepository;
import com.example.laba6ip.db.repository.TaskRepository;
import com.example.laba6ip.db.repository.TeamRepository;
import com.example.laba6ip.db.repository.UserRepository;
import com.example.laba6ip.db.table.Task;
import com.example.laba6ip.db.table.Team;
import com.example.laba6ip.db.table.User;
import com.example.laba6ip.service.mappers.TaskMapper;
import com.example.laba6ip.service.persister.TaskRequestPersister;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskAssignmentTest {
    @Mock
    TaskRepository taskRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    ProjectRepository projectRepository;
    @Mock
    TeamRepository teamRepository;
    @Mock
    TaskMapper taskMapper;
    @InjectMocks
    TaskRequestPersister persister;
    Task task;
    User user;

    @BeforeEach
    void prepare() {
        var team = new Team();
        team.setId(UUID.randomUUID());
        user = new User();
        user.setId(UUID.randomUUID());
        user.setLogin("member");
        user.setTeam(team);
        task = new Task();
        task.setId(UUID.randomUUID());
        task.setTeam(team);
        task.setStatus(TaskStatus.TODO);
        when(taskRepository.findForUpdate(task.getId())).thenReturn(Optional.of(task));
    }

    void claim() {
        when(userRepository.findForUpdate("member")).thenReturn(Optional.of(user));
        persister.claim(task.getId(), "member");
    }

    @Test
    void claimSetsCurrentUserAndStartsTask() {
        claim();
        assertThat(task.getAssignee()).isSameAs(user);
        assertThat(task.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
    }

    @Test
    void cannotClaimOtherTeamTask() {
        var other = new Team();
        other.setId(UUID.randomUUID());
        task.setTeam(other);
        assertStatus(403, this::claim);
        assertThat(task.getAssignee()).isNull();
    }

    @Test
    void cannotClaimAlreadyAssignedTask() {
        task.setAssignee(new User());
        assertStatus(409, this::claim);
    }

    @Test
    void cannotClaimDoneOrBlockedTask() {
        task.setStatus(TaskStatus.DONE);
        assertStatus(409, this::claim);
    }

    @Test
    void blockedUserCannotClaimTask() {
        user.setBlocked(true);
        assertStatus(403, this::claim);
    }

    @Test
    void releaseClearsAssigneeAndReturnsTaskToTodo() {
        task.setAssignee(user);
        task.setStatus(TaskStatus.BLOCKED);
        persister.release(task.getId(), "member");
        assertThat(task.getAssignee()).isNull();
        assertThat(task.getStatus()).isEqualTo(TaskStatus.TODO);
    }

    @Test
    void otherUserCannotReleaseOrCompleteTask() {
        task.setAssignee(user);
        task.setStatus(TaskStatus.IN_PROGRESS);
        assertStatus(403, () -> persister.release(task.getId(), "other"));
        assertStatus(403, () -> persister.complete(task.getId(), "other"));
        assertThat(task.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
    }

    @Test
    void completePreservesAssigneeForHistory() {
        task.setAssignee(user);
        task.setStatus(TaskStatus.IN_PROGRESS);
        persister.complete(task.getId(), "member");
        assertThat(task.getStatus()).isEqualTo(TaskStatus.DONE);
        assertThat(task.getAssignee()).isSameAs(user);
        assertStatus(409, () -> persister.release(task.getId(), "member"));
    }

    @Test
    void blockedTaskCannotBeCompleted() {
        task.setAssignee(user);
        task.setStatus(TaskStatus.BLOCKED);
        assertStatus(409, () -> persister.complete(task.getId(), "member"));
    }

    @Test
    void adminCannotMoveAssignedTaskToOtherTeam() {
        task.setAssignee(user);
        var request = TaskRequest.builder().teamId(UUID.randomUUID()).build();
        assertStatus(409, () -> persister.update(request, task.getId().toString()));
        verifyNoInteractions(teamRepository, projectRepository);
    }

    private void assertStatus(int code, org.assertj.core.api.ThrowableAssert.ThrowingCallable operation) {
        assertThatThrownBy(operation).isInstanceOfSatisfying(ResponseStatusException.class,
                failure -> assertThat(failure.getStatusCode().value()).isEqualTo(code));
    }
}
