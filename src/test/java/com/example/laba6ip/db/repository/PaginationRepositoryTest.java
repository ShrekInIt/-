package com.example.laba6ip.db.repository;

import com.example.laba6ip.api.enums.ProjectStatus;
import com.example.laba6ip.api.enums.TaskPriority;
import com.example.laba6ip.api.enums.TaskStatus;
import com.example.laba6ip.db.table.Project;
import com.example.laba6ip.db.table.Team;
import com.example.laba6ip.db.table.Task;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PaginationRepositoryTest {
    @Autowired
    ProjectRepository projects;
    @Autowired
    TeamRepository teams;
    @Autowired
    TaskRepository tasks;

    @Test
    void projectsAreFilteredBeforePaginationAndSearchEscapesWildcards() {
        project("Alpha 100%", ProjectStatus.ACTIVE);
        project("Alpha Beta", ProjectStatus.ACTIVE);
        project("Alpha Gamma", ProjectStatus.PLANNED);

        var result = projects.findAll(EntityFilters.matching("alpha", "name",
                ProjectStatus.ACTIVE, null, null, null), PageRequest.of(1, 1, Sort.by("name")));
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getTotalPages()).isEqualTo(2);
        assertThat(result.getContent()).extracting(Project::getName).containsExactly("Alpha Beta");
        var literal = projects.findAll(EntityFilters.matching("%", "name", null, null, null, null),
                PageRequest.of(0, 10));
        assertThat(literal.getContent()).extracting(Project::getName).containsExactly("Alpha 100%");
    }

    @Test
    void teamsAreSearchedAndPaginated() {
        for (var name : new String[]{"Design Alpha", "Design Beta", "Backend"}) {
            var team = new Team();
            team.setName(name);
            team.setDescription("Description");
            teams.save(team);
        }
        var result = teams.findAll(EntityFilters.matching("design", "name", null, null, null, null),
                PageRequest.of(0, 1, Sort.by("name")));
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent()).extracting(Team::getName).containsExactly("Design Alpha");
    }

    @Test
    void taskPageCombinesStatusPriorityAndRelations() {
        var project = project("Alpha", ProjectStatus.ACTIVE);
        var team = new Team();
        team.setName("Backend");
        team.setDescription("Description");
        teams.save(team);
        for (var status : new TaskStatus[]{TaskStatus.TODO, TaskStatus.DONE}) {
            var task = new Task();
            task.setTitle("API " + status);
            task.setDescription("Description");
            task.setStatus(status);
            task.setPriority(TaskPriority.HIGH);
            task.setDueDate(LocalDate.now());
            task.setProject(project);
            task.setTeam(team);
            tasks.save(task);
        }
        var result = tasks.findAll(EntityFilters.matching("api", "title", TaskStatus.TODO,
                TaskPriority.HIGH, project.getId(), team.getId()), PageRequest.of(0, 1));
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).extracting(Task::getTitle).containsExactly("API TODO");
    }

    private Project project(String name, ProjectStatus status) {
        var project = new Project();
        project.setName(name);
        project.setDescription("Description");
        project.setStatus(status);
        return projects.save(project);
    }
}
