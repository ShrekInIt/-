package com.example.laba6ip.db.repository;

import com.example.laba6ip.api.enums.ProjectStatus;
import com.example.laba6ip.api.enums.TaskPriority;
import com.example.laba6ip.api.enums.TaskStatus;
import com.example.laba6ip.api.enums.UserRole;
import com.example.laba6ip.db.table.Project;
import com.example.laba6ip.db.table.Task;
import com.example.laba6ip.db.table.Team;
import com.example.laba6ip.db.table.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void manyTasksShareProjectTeamAndAssigneeAfterReload() {
        var project = new Project();
        project.setName("Shared project");
        project.setDescription("Several tasks in one project");
        project.setStatus(ProjectStatus.ACTIVE);
        projectRepository.save(project);
        var team = new Team();
        team.setName("Shared team");
        team.setDescription("Several members in one team");
        teamRepository.save(team);
        var member = new User();
        member.setLogin("relation_member");
        member.setPassword("test-hash");
        member.setRole(UserRole.USER);
        member.setTeam(team);
        userRepository.save(member);
        saveTask(project, team, TaskStatus.TODO);
        saveTask(project, team, TaskStatus.IN_PROGRESS);
        taskRepository.findByProjectId(project.getId()).forEach(task -> task.setAssignee(member));
        entityManager.flush();
        entityManager.clear();

        var reloaded = taskRepository.findByProjectId(project.getId());
        assertThat(reloaded).hasSize(2);
        assertThat(reloaded).allSatisfy(task -> {
            assertThat(task.getProject().getId()).isEqualTo(project.getId());
            assertThat(task.getTeam().getId()).isEqualTo(team.getId());
            assertThat(task.getAssignee().getId()).isEqualTo(member.getId());
            assertThat(task.getAssignee().getTeam().getId()).isEqualTo(team.getId());
        });
        assertThat(projectRepository.findById(project.getId()).orElseThrow().getTasks()).hasSize(2);
        assertThat(teamRepository.findById(team.getId()).orElseThrow().getTasks()).hasSize(2);
    }

    @Test
    void statisticsQueriesReturnGroupedProjectionResults() {
        var project = new Project();
        project.setName("Portal");
        project.setDescription("Corporate portal");
        project.setStatus(ProjectStatus.ACTIVE);
        projectRepository.save(project);

        var team = new Team();
        team.setName("Backend");
        team.setDescription("Backend developers");
        teamRepository.save(team);

        saveTask(project, team, TaskStatus.TODO);
        saveTask(project, team, TaskStatus.DONE);

        var byStatus = taskRepository.getStatisticsByStatus();
        var byProject = taskRepository.getStatisticsByProject();

        assertThat(byStatus)
                .extracting(statistic -> statistic.getTaskCount())
                .containsExactly(1L, 1L);
        assertThat(byProject).hasSize(1);
        assertThat(byProject.getFirst().getProjectId()).isEqualTo(project.getId());
        assertThat(byProject.getFirst().getTaskCount()).isEqualTo(2L);

        var byTeam = teamRepository.getProjects("Backend");
        assertThat(byTeam).hasSize(1);
        assertThat(byTeam.getFirst().getTeamName()).isEqualTo("Backend");
        assertThat(byTeam.getFirst().getProjectId()).isEqualTo(project.getId());
        assertThat(byTeam.getFirst().getProjectName()).isEqualTo("Portal");
        assertThat(byTeam.getFirst().getTaskCount()).isEqualTo(2L);
    }

    private void saveTask(Project project, Team team, TaskStatus status) {
        var task = new Task();
        task.setTitle(status.name());
        task.setDescription("Task description");
        task.setStatus(status);
        task.setPriority(TaskPriority.MEDIUM);
        task.setDueDate(LocalDate.now());
        task.setProject(project);
        task.setTeam(team);
        taskRepository.save(task);
    }
}

