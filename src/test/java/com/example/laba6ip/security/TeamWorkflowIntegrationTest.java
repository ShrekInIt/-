package com.example.laba6ip.security;

import com.example.laba6ip.api.enums.ProjectStatus;
import com.example.laba6ip.api.enums.TaskPriority;
import com.example.laba6ip.api.enums.TaskStatus;
import com.example.laba6ip.api.enums.UserRole;
import com.example.laba6ip.db.repository.ProjectRepository;
import com.example.laba6ip.db.repository.TaskRepository;
import com.example.laba6ip.db.repository.TeamRepository;
import com.example.laba6ip.db.repository.UserRepository;
import com.example.laba6ip.db.table.Project;
import com.example.laba6ip.db.table.Task;
import com.example.laba6ip.db.table.Team;
import com.example.laba6ip.db.table.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;

import static com.jayway.jsonpath.JsonPath.read;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:team_workflow;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class TeamWorkflowIntegrationTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    UserRepository users;
    @Autowired
    TeamRepository teams;
    @Autowired
    TaskRepository tasks;
    @Autowired
    ProjectRepository projects;
    @Autowired
    PasswordEncoder passwords;
    UUID teamId, otherTeamId, taskId, firstId;
    String firstToken, secondToken, outsiderToken, adminToken;

    @BeforeEach
    void prepare() throws Exception {
        tasks.deleteAll();
        users.deleteAll();
        projects.deleteAll();
        teams.deleteAll();
        var team = team("Alpha");
        teamId = team.getId();
        var other = team("Beta");
        otherTeamId = other.getId();
        firstId = user("first", team, UserRole.USER).getId();
        user("second", team, UserRole.USER);
        user("outsider", other, UserRole.USER);
        user("admin", team, UserRole.ADMIN);
        var project = new Project();
        project.setName("Portal");
        project.setDescription("Client portal");
        project.setStatus(ProjectStatus.ACTIVE);
        projects.saveAndFlush(project);
        var task = new Task();
        task.setTitle("Profile");
        task.setDescription("Profile page");
        task.setTeam(team);
        task.setProject(project);
        task.setStatus(TaskStatus.TODO);
        task.setPriority(TaskPriority.HIGH);
        task.setDueDate(LocalDate.now().plusDays(30));
        taskId = tasks.saveAndFlush(task).getId();
        firstToken = login("first");
        secondToken = login("second");
        outsiderToken = login("outsider");
        adminToken = login("admin");
    }

    @Test
    void fullClaimReleaseAndCompleteWorkflowPersistsAndFilters() throws Exception {
        action("claim", firstToken).andExpect(status().isOk())
                .andExpect(jsonPath("$.assigneeLogin").value("first"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        mvc.perform(get("/api/v1/tasks/page").param("assigneeId", firstId.toString())
                        .header("Authorization", firstToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1));
        action("release", firstToken).andExpect(status().isOk())
                .andExpect(jsonPath("$.assigneeId").isEmpty()).andExpect(jsonPath("$.status").value("TODO"));
        action("claim", secondToken).andExpect(status().isOk());
        action("complete", secondToken).andExpect(status().isOk())
                .andExpect(jsonPath("$.assigneeLogin").value("second"))
                .andExpect(jsonPath("$.status").value("DONE"));
        assertThat(tasks.findById(taskId).orElseThrow().getStatus()).isEqualTo(TaskStatus.DONE);
    }

    @Test
    void otherTeamCannotClaimEvenWithAdminRole() throws Exception {
        action("claim", outsiderToken).andExpect(status().isForbidden());
        var outsider = users.findByLoginIgnoreCase("outsider").orElseThrow();
        outsider.setRole(UserRole.ADMIN);
        users.saveAndFlush(outsider);
        action("claim", outsiderToken).andExpect(status().isForbidden());
    }

    @Test
    void onlyAssigneeMayReleaseOrComplete() throws Exception {
        action("claim", firstToken).andExpect(status().isOk());
        action("claim", secondToken).andExpect(status().isConflict());
        action("release", secondToken).andExpect(status().isForbidden());
        action("complete", adminToken).andExpect(status().isForbidden());
        action("complete", firstToken).andExpect(status().isOk());
        action("claim", secondToken).andExpect(status().isConflict());
    }

    @Test
    void parallelClaimsHaveExactlyOneWinner() throws Exception {
        var start = new CountDownLatch(1);
        var first = CompletableFuture.supplyAsync(() -> concurrentClaim(start, firstToken));
        var second = CompletableFuture.supplyAsync(() -> concurrentClaim(start, secondToken));
        start.countDown();
        assertThat(java.util.List.of(first.join(), second.join())).containsExactlyInAnyOrder(200, 409);
        mvc.perform(get("/api/v1/tasks/{id}", taskId).header("Authorization", firstToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.assigneeId").isNotEmpty());
    }

    @Test
    void adminChangesTeamButCannotMoveActiveAssignee() throws Exception {
        move("first", otherTeamId, firstToken).andExpect(status().isForbidden());
        move("first", null, adminToken).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.teamId").exists());
        action("claim", firstToken).andExpect(status().isOk());
        move("first", otherTeamId, adminToken).andExpect(status().isConflict());
        action("complete", firstToken).andExpect(status().isOk());
        move("first", otherTeamId, adminToken).andExpect(status().isOk())
                .andExpect(jsonPath("$.teamId").value(otherTeamId.toString()));
        mvc.perform(get("/auth/whoami").header("Authorization", firstToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.teamName").value("Beta"));
    }

    @Test
    void membersEndpointPaginatesAndDoesNotExposePasswords() throws Exception {
        mvc.perform(get("/api/v1/teams/{id}/members", teamId).header("Authorization", firstToken)
                        .param("page", "0").param("size", "2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].password").doesNotExist());
        mvc.perform(get("/api/v1/teams/{id}/members", UUID.randomUUID()).header("Authorization", firstToken))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/teams/{id}/members", teamId)).andExpect(status().isUnauthorized());
    }

    @Test
    void signupRequiresRealTeamAndPublicSelectorWorks() throws Exception {
        mvc.perform(get("/auth/teams")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(post("/auth/signup").contentType(MediaType.APPLICATION_JSON).content("""
                {"login":"newuser","password":"secret","passwordConfirm":"secret"}
                """)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors.teamId").exists());
        mvc.perform(post("/auth/signup").contentType(MediaType.APPLICATION_JSON).content("""
                {"login":"newuser","password":"secret","passwordConfirm":"secret","teamId":"%s"}
                """.formatted(UUID.randomUUID()))).andExpect(status().isNotFound());
    }

    @Test
    void blockedOrAnonymousUserCannotClaim() throws Exception {
        mvc.perform(put("/api/v1/tasks/{id}/claim", taskId)).andExpect(status().isUnauthorized());
        var user = users.findByLoginIgnoreCase("first").orElseThrow();
        user.setBlocked(true);
        users.saveAndFlush(user);
        action("claim", firstToken).andExpect(status().isUnauthorized());
    }

    @Test
    void cannotDeleteParticipantWithAssignedTaskOrTeamWithMembers() throws Exception {
        action("claim", firstToken).andExpect(status().isOk());
        mvc.perform(delete("/api/v1/users/first").header("Authorization", adminToken)).andExpect(status().isConflict());
        mvc.perform(delete("/api/v1/teams/{id}", otherTeamId).header("Authorization", adminToken))
                .andExpect(status().isConflict());
    }

    private Team team(String name) {
        var team = new Team();
        team.setName(name);
        team.setDescription("Team " + name);
        return teams.saveAndFlush(team);
    }

    private User user(String login, Team team, UserRole role) {
        var user = new User();
        user.setLogin(login);
        user.setPassword(passwords.encode("secret"));
        user.setRole(role);
        user.setTeam(team);
        return users.saveAndFlush(user);
    }

    private String login(String name) throws Exception {
        var response = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"login":"%s","password":"secret"}
                """.formatted(name))).andExpect(status().isOk()).andReturn();
        return "Bearer " + read(response.getResponse().getContentAsString(), "$.accessToken");
    }

    private ResultActions action(String action, String token) throws Exception {
        return mvc.perform(put("/api/v1/tasks/{id}/{action}", taskId, action).header("Authorization", token));
    }

    private ResultActions move(String login, UUID id, String token) throws Exception {
        return mvc.perform(put("/api/v1/users/{login}/team", login).header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(id == null ? "{}" : "{\"teamId\":\"" + id + "\"}"));
    }

    private int concurrentClaim(CountDownLatch start, String token) {
        try {
            start.await();
            return action("claim", token).andReturn().getResponse().getStatus();
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}
