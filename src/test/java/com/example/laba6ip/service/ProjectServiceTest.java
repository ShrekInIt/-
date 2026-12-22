package com.example.laba6ip.service;

import com.example.laba6ip.api.dto.response.PageResponse;

import com.example.laba6ip.api.dto.request.ProjectRequest;
import com.example.laba6ip.api.dto.response.ProjectResponse;
import com.example.laba6ip.api.enums.ProjectStatus;
import com.example.laba6ip.service.persister.ProjectRequestPersister;
import com.example.laba6ip.service.queue.ProjectQueue;
import com.example.laba6ip.service.services.ProjectService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRequestPersister persister;

    @Mock
    private ProjectQueue queue;

    @InjectMocks
    private ProjectService service;

    @Test
    void getPagePreservesPaginationAndFilters() {
        var expected = new PageResponse<ProjectResponse>(List.of(), 1, 6, 0, 0);
        when(queue.getPage("alpha", null, 1, 6)).thenReturn(expected);
        assertThat(service.getPage("alpha", null, 1, 6)).isSameAs(expected);
        verify(queue).getPage("alpha", null, 1, 6);
        verifyNoInteractions(persister);
    }

    @Test
    void getProjectReadsFromQueue() {
        var projectId = UUID.randomUUID().toString();
        var expected = ProjectResponse.builder().id(UUID.fromString(projectId)).name("Portal").build();
        when(queue.getById(projectId)).thenReturn(expected);

        assertThat(service.getProject(projectId)).isSameAs(expected);

        verify(queue).getById(projectId);
        verifyNoInteractions(persister);
    }

    @Test
    void getProjectsReadsFromQueue() {
        var search = "portal";
        var expected = List.of(ProjectResponse.builder().name("Portal").build());
        when(queue.getAll(search)).thenReturn(expected);

        assertThat(service.getProjects(search)).isEqualTo(expected);

        verify(queue).getAll(search);
    }

    @Test
    void createPersistsProject() {
        var request = ProjectRequest.builder()
                .name("Portal")
                .description("Corporate portal")
                .status(ProjectStatus.ACTIVE)
                .build();
        var expected = ProjectResponse.builder().name("Portal").build();
        when(persister.create(request)).thenReturn(expected);

        assertThat(service.create(request)).isSameAs(expected);

        verify(persister).create(request);
    }

    @Test
    void updatePersistsProject() {
        var request = ProjectRequest.builder()
                .name("Portal")
                .description("Corporate portal")
                .status(ProjectStatus.ACTIVE)
                .build();
        var projectId = UUID.randomUUID().toString();
        var expected = ProjectResponse.builder().name("Portal").build();
        when(persister.update(request, projectId)).thenReturn(expected);

        assertThat(service.update(request, projectId)).isSameAs(expected);

        verify(persister).update(request, projectId);
    }

    @Test
    void deletePersistsProject() {
        var projectId = UUID.randomUUID().toString();
        var expected = ProjectResponse.builder().name("Portal").build();
        when(persister.delete(projectId)).thenReturn(expected);

        assertThat(service.delete(projectId)).isSameAs(expected);

        verify(persister).delete(projectId);
    }
}
