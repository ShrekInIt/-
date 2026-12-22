package com.example.laba6ip.service.persister;

import com.example.laba6ip.api.dto.request.TaskRequest;
import com.example.laba6ip.api.dto.response.TaskResponse;
import com.example.laba6ip.api.enums.TaskStatus;
import com.example.laba6ip.db.repository.ProjectRepository;
import com.example.laba6ip.db.repository.TaskRepository;
import com.example.laba6ip.db.repository.TeamRepository;
import com.example.laba6ip.db.repository.UserRepository;
import com.example.laba6ip.db.table.Task;
import com.example.laba6ip.service.mappers.TaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TaskRequestPersister {

    private final TaskMapper taskMapper;
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    @Transactional
    public TaskResponse create(TaskRequest request) {
        var task = taskMapper.mapToNewTask(request);

        applyRelations(request, task);

        taskRepository.save(task);

        return taskMapper.mapToTaskResponse(task);
    }

    @Transactional
    public TaskResponse update(TaskRequest request, String id) {
        var task = getTaskById(UUID.fromString(id));

        taskMapper.updateTaskFromRequest(request, task);

        applyRelations(request, task);

        taskRepository.save(task);

        return taskMapper.mapToTaskResponse(task);
    }

    @Transactional
    public TaskResponse delete(String id) {
        var task = getTaskById(UUID.fromString(id));

        taskRepository.delete(task);

        return taskMapper.mapToTaskResponse(task);
    }

    @Transactional
    public TaskResponse claim(UUID id, String login) {
        var user = userRepository.findForUpdate(login)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден."));

        var task = getTaskById(id);

        if (user.isBlocked()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Пользователь заблокирован.");
        }

        if (!user.getTeam().getId().equals(task.getTeam().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Можно брать задачи только своей команды.");
        }

        if (task.getAssignee() != null || task.getStatus() != TaskStatus.TODO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Задача уже занята или недоступна для выбора.");
        }

        task.setAssignee(user);
        task.setStatus(TaskStatus.IN_PROGRESS);

        return taskMapper.mapToTaskResponse(task);
    }

    @Transactional
    public TaskResponse release(UUID id, String login) {
        var task = getOwnTask(id, login);

        if (task.getStatus() == TaskStatus.DONE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Завершённую задачу нельзя освободить.");
        }

        task.setAssignee(null);
        task.setStatus(TaskStatus.TODO);

        return taskMapper.mapToTaskResponse(task);
    }

    @Transactional
    public TaskResponse complete(UUID id, String login) {
        var task = getOwnTask(id, login);

        if (task.getStatus() != TaskStatus.IN_PROGRESS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Завершить можно только задачу в работе.");
        }

        task.setStatus(TaskStatus.DONE);

        return taskMapper.mapToTaskResponse(task);
    }

    private Task getOwnTask(UUID id, String login) {
        var task = getTaskById(id);

        if (task.getAssignee() == null || !task.getAssignee().getLogin().equalsIgnoreCase(login)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Действие доступно только исполнителю задачи.");
        }

        return task;
    }

    private Task getTaskById(UUID id) {
        return taskRepository.findForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
    }

    private void applyRelations(TaskRequest request, Task task) {
        if (task.getAssignee() != null && !task.getTeam().getId().equals(request.teamId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Нельзя передать назначенную задачу другой команде. Сначала освободите её.");
        }

        if (task.getAssignee() != null && request.status() != TaskStatus.DONE
                && !task.getAssignee().getTeam().getId().equals(request.teamId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Исполнитель уже в другой команде. Нельзя возобновить эту задачу.");
        }

        task.setProject(projectRepository.findById(request.projectId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found")));
        task.setTeam(teamRepository.findById(request.teamId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Team not found")));
    }
}
