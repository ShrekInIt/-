package com.example.laba6ip.service;

import com.example.laba6ip.api.dto.response.PageResponse;

import com.example.laba6ip.api.dto.request.TeamRequest;
import com.example.laba6ip.api.dto.response.TeamProjectResponse;
import com.example.laba6ip.api.dto.response.TeamResponse;
import com.example.laba6ip.service.persister.TeamRequestPersister;
import com.example.laba6ip.service.queue.TeamQueue;
import com.example.laba6ip.service.services.TeamService;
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
class TeamServiceTest {

    @Mock
    private TeamRequestPersister persister;

    @Mock
    private TeamQueue queue;

    @InjectMocks
    private TeamService service;

    @Test
    void getPagePreservesPaginationAndFilters() {
        var expected = new PageResponse<TeamResponse>(List.of(), 1, 6, 0, 0);
        when(queue.getPage("backend", 1, 6)).thenReturn(expected);
        assertThat(service.getPage("backend", 1, 6)).isSameAs(expected);
        verify(queue).getPage("backend", 1, 6);
        verifyNoInteractions(persister);
    }

    @Test
    void getTeamReadsFromQueue() {
        var teamId = UUID.randomUUID().toString();
        var expected = TeamResponse.builder().id(UUID.fromString(teamId)).name("Backend").build();
        when(queue.getById(teamId)).thenReturn(expected);

        assertThat(service.getTeam(teamId)).isSameAs(expected);

        verify(queue).getById(teamId);
        verifyNoInteractions(persister);
    }

    @Test
    void getTeamsReadsFromQueue() {
        var expected = List.of(TeamResponse.builder().name("Backend").build());
        when(queue.getAll()).thenReturn(expected);

        assertThat(service.getTeams()).isEqualTo(expected);

        verify(queue).getAll();
    }

    @Test
    void getProjectsReadsFromQueue() {
        var expected = List.of(TeamProjectResponse.builder()
                .teamName("Backend")
                .projectName("Portal")
                .taskCount(2)
                .build());
        when(queue.getProjects("Backend")).thenReturn(expected);

        assertThat(service.getProjects("Backend")).isEqualTo(expected);

        verify(queue).getProjects("Backend");
        verifyNoInteractions(persister);
    }

    @Test
    void createPersistsTeam() {
        var request = TeamRequest.builder()
                .name("Backend")
                .description("Backend developers")
                .build();
        var expected = TeamResponse.builder().name("Backend").build();
        when(persister.create(request)).thenReturn(expected);

        assertThat(service.create(request)).isSameAs(expected);

        verify(persister).create(request);
    }

    @Test
    void updatePersistsTeam() {
        var request = TeamRequest.builder()
                .name("Backend")
                .description("Backend developers")
                .build();
        var teamId = UUID.randomUUID().toString();
        var expected = TeamResponse.builder().name("Backend").build();
        when(persister.update(request, teamId)).thenReturn(expected);

        assertThat(service.update(request, teamId)).isSameAs(expected);

        verify(persister).update(request, teamId);
    }

    @Test
    void deletePersistsTeam() {
        var teamId = UUID.randomUUID().toString();
        var expected = TeamResponse.builder().name("Backend").build();
        when(persister.delete(teamId)).thenReturn(expected);

        assertThat(service.delete(teamId)).isSameAs(expected);

        verify(persister).delete(teamId);
    }
}
