package com.example.laba6ip.db.repository;

import com.example.laba6ip.api.enums.ProjectStatus;
import com.example.laba6ip.db.table.Project;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ProjectRepositoryTest {

    @Autowired
    private ProjectRepository projectRepository;

    @Test
    void searchFindsProjectsByNameOrDescriptionIgnoringCase() {
        saveProject("Mobile App", "Task management", ProjectStatus.ACTIVE);
        saveProject("Portal", "Internal company website", ProjectStatus.PLANNED);

        var byName = projectRepository
                .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                        "mobile",
                        "mobile");
        var byDescription = projectRepository
                .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                        "COMPANY",
                        "COMPANY");

        assertThat(byName).extracting(Project::getName).containsExactly("Mobile App");
        assertThat(byDescription).extracting(Project::getName).containsExactly("Portal");
    }

    private void saveProject(String name, String description, ProjectStatus status) {
        var project = new Project();
        project.setName(name);
        project.setDescription(description);
        project.setStatus(status);
        projectRepository.save(project);
    }
}
