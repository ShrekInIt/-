package com.example.laba6ip.db.repository;

import com.example.laba6ip.api.dto.request.ProjectRequest;
import com.example.laba6ip.api.enums.ProjectStatus;
import com.example.laba6ip.db.table.Project;
import com.example.laba6ip.service.mappers.ProjectMapperImpl;
import com.example.laba6ip.service.persister.ProjectRequestPersister;
import com.example.laba6ip.service.queue.ProjectQueue;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Проверяет сохранение изменений проекта после очистки JPA-кэша.
@DataJpaTest
@Import({ProjectRequestPersister.class, ProjectMapperImpl.class, ProjectQueue.class})
class ProjectPersistenceTest {
    @Autowired
    private ProjectRepository repository;
    @Autowired
    private ProjectRequestPersister persister;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private ProjectQueue queue;

    @Test
    void projectUpdateSurvivesReload() {
        var project = new Project();
        project.setName("Portal");
        project.setDescription("Team workspace");
        project.setStatus(ProjectStatus.ACTIVE);
        var id = repository.saveAndFlush(project).getId();

        persister.update(ProjectRequest.builder().name("Updated portal")
                .description("Updated description").status(ProjectStatus.PLANNED).build(), id.toString());
        entityManager.flush();
        entityManager.clear();
        var updated = repository.findById(id).orElseThrow();
        assertThat(updated.getName()).isEqualTo("Updated portal");
        assertThat(updated.getDescription()).isEqualTo("Updated description");
        assertThat(updated.getStatus()).isEqualTo(ProjectStatus.PLANNED);
    }

    @Test
    void unknownProjectReturnsNotFound() {
        assertThatThrownBy(() -> persister.delete(UUID.randomUUID().toString()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404");
    }

    @Test
    void listOrderDoesNotChangeAfterUpdatingDescription() {
        for (var name : java.util.List.of("Zulu", "Alpha")) {
            var project = new Project();
            project.setName(name);
            project.setDescription("Team workspace");
            project.setStatus(ProjectStatus.ACTIVE);
            repository.saveAndFlush(project);
        }
        var before = queue.getAll("");
        assertThat(before).extracting(com.example.laba6ip.api.dto.response.ProjectResponse::name)
                .containsExactly("Alpha", "Zulu");
        persister.update(ProjectRequest.builder().name("Alpha")
                        .description("Updated description").status(ProjectStatus.ACTIVE).build(),
                before.getFirst().id().toString());
        entityManager.flush();
        entityManager.clear();
        assertThat(queue.getAll(" "))
                .extracting(com.example.laba6ip.api.dto.response.ProjectResponse::id)
                .containsExactlyElementsOf(before.stream().map(com.example.laba6ip.api.dto.response.ProjectResponse::id).toList());
    }
}
