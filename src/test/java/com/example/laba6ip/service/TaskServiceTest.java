package com.example.laba6ip.service;

import com.example.laba6ip.api.dto.response.PageResponse;

import com.example.laba6ip.api.dto.request.TaskRequest;
import com.example.laba6ip.api.dto.response.TaskResponse;
import com.example.laba6ip.api.enums.TaskPriority;
import com.example.laba6ip.api.enums.TaskStatus;
import com.example.laba6ip.db.repository.projection.ProjectTaskStatisticProjection;
import com.example.laba6ip.db.repository.projection.TaskStatusStatisticProjection;
import com.example.laba6ip.service.persister.TaskRequestPersister;
import com.example.laba6ip.service.queue.TaskQueue;
import com.example.laba6ip.service.services.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRequestPersister persister;

    @Mock
    private TaskQueue queue;

    @Mock
    private TaskStatusStatisticProjection statusStatistic;

    @Mock
    private ProjectTaskStatisticProjection projectStatistic;

    @InjectMocks
    private TaskService service;

    @Test
    void getPagePreservesPaginationAndFilters() {
        var expected = new PageResponse<TaskResponse>(List.of(), 1, 10, 0, 0);
        when(queue.getPage("api", null, null, null, null, null, 1, 10)).thenReturn(expected);
        assertThat(service.getPage("api", null, null, null, null, null, 1, 10)).isSameAs(expected);
        verify(queue).getPage("api", null, null, null, null, null, 1, 10);
        verifyNoInteractions(persister);
    }

    @Test
    void getTaskReadsFromQueue() {
        var taskId = UUID.randomUUID().toString();
        var expected = TaskResponse.builder().id(UUID.fromString(taskId)).title("API").build();
        when(queue.getById(taskId)).thenReturn(expected);

        assertThat(service.getTask(taskId)).isSameAs(expected);

        verify(queue).getById(taskId);
        verifyNoInteractions(persister);
    }

    @Test
    void getTasksReadsFromQueue() {
        var expected = List.of(TaskResponse.builder().title("API").build());
        when(queue.getAll()).thenReturn(expected);

        assertThat(service.getTasks()).isEqualTo(expected);

        verify(queue).getAll();
    }

    @Test
    void getTaskStatusStatisticsMapsProjection() {
        when(statusStatistic.getStatus()).thenReturn(TaskStatus.IN_PROGRESS);
        when(statusStatistic.getTaskCount()).thenReturn(3L);
        when(queue.getStatisticsByStatus()).thenReturn(List.of(statusStatistic));

        var result = service.getTaskStatusStatistics();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().status()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(result.getFirst().taskCount()).isEqualTo(3L);
    }

    @Test
    void getProjectTaskStatisticsMapsProjection() {
        var projectId = UUID.randomUUID();
        when(projectStatistic.getProjectId()).thenReturn(projectId);
        when(projectStatistic.getTaskCount()).thenReturn(4L);
        when(queue.getStatisticsByProject()).thenReturn(List.of(projectStatistic));

        var result = service.getProjectTaskStatistics();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().projectId()).isEqualTo(projectId);
        assertThat(result.getFirst().taskCount()).isEqualTo(4L);
    }

    @Test
    void createPersistsTask() {
        var request = validRequest();
        var expected = TaskResponse.builder().title("API").build();
        when(persister.create(request)).thenReturn(expected);

        assertThat(service.create(request)).isSameAs(expected);

        verify(persister).create(request);
    }

    @Test
    void updatePersistsTask() {
        var request = validRequest();
        var taskId = UUID.randomUUID().toString();
        var expected = TaskResponse.builder().title("API").build();
        when(persister.update(request, taskId)).thenReturn(expected);

        assertThat(service.update(request, taskId)).isSameAs(expected);

        verify(persister).update(request, taskId);
    }

    @Test
    void deletePersistsTask() {
        var taskId = UUID.randomUUID().toString();
        var expected = TaskResponse.builder().title("API").build();
        when(persister.delete(taskId)).thenReturn(expected);

        assertThat(service.delete(taskId)).isSameAs(expected);

        verify(persister).delete(taskId);
    }

    private TaskRequest validRequest() {
        return TaskRequest.builder()
                .title("API")
                .description("REST API")
                .status(TaskStatus.TODO)
                .priority(TaskPriority.HIGH)
                .dueDate(LocalDate.now())
                .projectId(UUID.randomUUID())
                .teamId(UUID.randomUUID())
                .build();
    }
}
