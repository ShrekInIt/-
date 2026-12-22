package com.example.laba6ip.security;

import com.example.laba6ip.api.enums.ProjectStatus;
import com.example.laba6ip.api.enums.UserRole;
import com.example.laba6ip.db.repository.ProjectRepository;
import com.example.laba6ip.db.repository.UserRepository;
import com.example.laba6ip.db.table.Project;
import com.example.laba6ip.db.table.Team;
import com.example.laba6ip.db.repository.TeamRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.jayway.jsonpath.JsonPath.read;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository users;
    @Autowired
    private ProjectRepository projects;
    @Autowired
    private TeamRepository teams;
    private UUID teamId;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtProperties jwtProperties;
    @MockitoBean
    private Clock clock;

    private Instant now;

    @BeforeEach
    void setUp() {
        users.deleteAll();
        var team = new Team();
        team.setName("Auth test team");
        team.setDescription("Registration team");
        teamId = teams.saveAndFlush(team).getId();
        now = Instant.parse("2030-01-01T00:00:00Z");
        when(clock.instant()).thenAnswer(invocation -> now);
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);
    }

    @Test
    void signupStoresHashedPasswordAndAssignsUserRole() throws Exception {
        signup("Artem");
        var user = users.findByLoginIgnoreCase("artem").orElseThrow();
        assertThat(user.getLogin()).isEqualTo("artem");
        assertThat(user.getRole()).isEqualTo(UserRole.USER);
        assertThat(user.getPassword()).isNotEqualTo("secret123");
        assertThat(passwordEncoder.matches("secret123", user.getPassword())).isTrue();

        mvc.perform(post("/auth/signup").contentType(MediaType.APPLICATION_JSON)
                        .content(signupBody("ARTEM")))
                .andExpect(status().isConflict());
    }

    @Test
    void signupValidatesFieldsAndPasswordConfirmation() throws Exception {
        mvc.perform(post("/auth/signup").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login":"artem","password":"secret123","passwordConfirm":"different","teamId":"%s"}
                                """.formatted(teamId)))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/auth/signup").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login":"a","password":"x","passwordConfirm":"x"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.login").exists());
        assertThat(users.count()).isZero();
    }

    @Test
    void loginSetsProtectedCookieAndReturnsOnlyAccessToken() throws Exception {
        signup("artem");
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("ARTEM", "secret123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andExpect(jsonPath("$.refreshToken").doesNotExist())
                .andExpect(cookie().httpOnly("refreshToken", true))
                .andExpect(cookie().secure("refreshToken", true))
                .andExpect(cookie().path("refreshToken", "/auth"))
                .andExpect(header().string(HttpHeaders.SET_COOKIE,
                        org.hamcrest.Matchers.containsString("SameSite=Strict")))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-store"));
    }

    @Test
    void badCredentialsAndUnauthenticatedRequestsReturnUnauthorized() throws Exception {
        signup("artem");
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("artem", "wrong")))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("unknown", "wrong")))
                .andExpect(status().isUnauthorized());
        for (var path : new String[]{"/api/v1/projects", "/api/v1/teams", "/api/v1/tasks", "/auth/whoami"}) {
            mvc.perform(get(path)).andExpect(status().isUnauthorized());
        }
        mvc.perform(get("/api/v1/projects").header(HttpHeaders.AUTHORIZATION, "Bearer invalid"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenOpensApiAndWhoamiReturnsCurrentRoles() throws Exception {
        signup("artem");
        var access = accessToken(login("artem"));
        mvc.perform(get("/auth/whoami").header(HttpHeaders.AUTHORIZATION, bearer(access)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("artem"))
                .andExpect(jsonPath("$.roles[0]").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
        mvc.perform(get("/api/v1/projects").header(HttpHeaders.AUTHORIZATION, bearer(access)))
                .andExpect(status().isOk());
    }

    @Test
    void userCanReadOwnProfileButCannotManageOtherUsers() throws Exception {
        signup("artem");
        signup("anna");
        var access = accessToken(login("artem"));
        mvc.perform(get("/api/v1/users/ARTEM").header(HttpHeaders.AUTHORIZATION, bearer(access)))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/users/anna").header(HttpHeaders.AUTHORIZATION, bearer(access)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/users").header(HttpHeaders.AUTHORIZATION, bearer(access)))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/v1/users/anna").header(HttpHeaders.AUTHORIZATION, bearer(access)))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/users").header(HttpHeaders.AUTHORIZATION, bearer(access))
                        .contentType(MediaType.APPLICATION_JSON).content(signupBody("other")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanListAndDeleteUsersAndRoleChangesApplyImmediately() throws Exception {
        signup("admin");
        signup("artem");
        var access = accessToken(login("admin"));
        var user = users.findByLoginIgnoreCase("admin").orElseThrow();
        user.setRole(UserRole.ADMIN);
        users.saveAndFlush(user);

        mvc.perform(get("/api/v1/users").header(HttpHeaders.AUTHORIZATION, bearer(access)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));
        mvc.perform(delete("/api/v1/users/artem").header(HttpHeaders.AUTHORIZATION, bearer(access)))
                .andExpect(status().isOk());
        user.setRole(UserRole.USER);
        users.saveAndFlush(user);
        mvc.perform(get("/api/v1/users").header(HttpHeaders.AUTHORIZATION, bearer(access)))
                .andExpect(status().isForbidden());
    }

    @Test
    void userCanReadButOnlyAdminCanModifyProjectsTeamsAndTasks() throws Exception {
        signup("admin");
        signup("artem");
        makeAdmin("admin");
        var userAccess = accessToken(login("artem"));
        var adminAccess = accessToken(login("admin"));
        var id = saveProject();

        mvc.perform(get("/api/v1/projects/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(userAccess)))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/projects").header(HttpHeaders.AUTHORIZATION, bearer(userAccess))
                        .contentType(MediaType.APPLICATION_JSON).content(projectBody()))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/projects/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(userAccess))
                        .contentType(MediaType.APPLICATION_JSON).content(projectBody()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/teams").header(HttpHeaders.AUTHORIZATION, bearer(userAccess))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"name":"Backend","description":"API team"}
                                """))
                .andExpect(status().isForbidden());
        for (var path : new String[]{"/api/v1/projects/{id}", "/api/v1/teams/{id}", "/api/v1/tasks/{id}"}) {
            mvc.perform(delete(path, id).header(HttpHeaders.AUTHORIZATION, bearer(userAccess)))
                    .andExpect(status().isForbidden());
        }
        assertThat(projects.existsById(id)).isTrue();

        mvc.perform(delete("/api/v1/projects/{id}", id).header(HttpHeaders.AUTHORIZATION, bearer(adminAccess)))
                .andExpect(status().isOk());
        assertThat(projects.existsById(id)).isFalse();
    }

    @Test
    void adminCanBlockAndUnblockUser() throws Exception {
        signup("admin");
        signup("artem");
        makeAdmin("admin");
        var adminAccess = accessToken(login("admin"));
        var firstSession = login("artem");
        var secondSession = login("artem");
        var userAccess = accessToken(firstSession);

        block("artem", true, adminAccess)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("artem"))
                .andExpect(jsonPath("$.blocked").value(true));
        assertThat(users.findByLoginIgnoreCase("artem").orElseThrow().isBlocked()).isTrue();
        mvc.perform(get("/api/v1/users/artem").header(HttpHeaders.AUTHORIZATION, bearer(adminAccess)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blocked").value(true));

        mvc.perform(get("/auth/whoami").header(HttpHeaders.AUTHORIZATION, bearer(userAccess)))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/projects").header(HttpHeaders.AUTHORIZATION, bearer(userAccess)))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/refresh").cookie(refreshCookie(firstSession)))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("artem", "secret123")))
                .andExpect(status().isUnauthorized());

        block("artem", false, adminAccess)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blocked").value(false));
        mvc.perform(post("/auth/refresh").cookie(refreshCookie(secondSession)))
                .andExpect(status().isUnauthorized());
        var access = accessToken(login("artem"));
        mvc.perform(get("/auth/whoami").header(HttpHeaders.AUTHORIZATION, bearer(access)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blocked").value(false));
    }

    @Test
    void onlyAdminCanBlockAndAdminCannotBlockHimself() throws Exception {
        signup("admin");
        signup("artem");
        makeAdmin("admin");
        var userAccess = accessToken(login("artem"));
        var adminAccess = accessToken(login("admin"));

        block("admin", true, userAccess).andExpect(status().isForbidden());
        block("ADMIN", true, adminAccess).andExpect(status().isBadRequest());
        block("unknown", true, adminAccess).andExpect(status().isNotFound());
        mvc.perform(put("/api/v1/users/artem/block").header(HttpHeaders.AUTHORIZATION, bearer(adminAccess))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        assertThat(users.findAll()).allMatch(user -> !user.isBlocked());
    }

    @Test
    void passwordChangeChecksOwnerAndOldPassword() throws Exception {
        signup("artem");
        var access = accessToken(login("artem"));
        mvc.perform(put("/api/v1/users/artem").header(HttpHeaders.AUTHORIZATION, bearer(access))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"oldPassword":"wrong","newPassword":"changed123","newPasswordConfirm":"changed123"}
                                """))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/v1/users/artem").header(HttpHeaders.AUTHORIZATION, bearer(access))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"oldPassword":"secret123","newPassword":"changed123","newPasswordConfirm":"changed123"}
                                """))
                .andExpect(status().isOk());
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("artem", "secret123")))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("artem", "changed123")))
                .andExpect(status().isOk());
    }

    @Test
    void refreshRotatesTokenAndRejectsReusedFamilyAfterGracePeriod() throws Exception {
        signup("artem");
        var oldCookie = refreshCookie(login("artem"));
        var refreshed = mvc.perform(post("/auth/refresh").cookie(oldCookie))
                .andExpect(status().isOk()).andReturn();
        var nextCookie = refreshCookie(refreshed);
        assertThat(nextCookie.getValue()).isNotEqualTo(oldCookie.getValue());

        mvc.perform(post("/auth/refresh").cookie(oldCookie))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));
        now = now.plus(jwtProperties.getRefreshGracePeriod()).plusSeconds(1);
        mvc.perform(post("/auth/refresh").cookie(oldCookie))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/refresh").cookie(nextCookie))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void parallelRefreshRequestsDoNotInvalidateTheNewToken() throws Exception {
        signup("artem");
        var oldCookie = refreshCookie(login("artem"));
        var first = CompletableFuture.supplyAsync(() -> refreshRequest(oldCookie));
        var second = CompletableFuture.supplyAsync(() -> refreshRequest(oldCookie));
        var firstResult = first.join();
        var secondResult = second.join();
        assertThat(firstResult.getResponse().getStatus()).isEqualTo(200);
        assertThat(secondResult.getResponse().getStatus()).isEqualTo(200);
        var rotated = firstResult.getResponse().getCookie("refreshToken");
        if (rotated == null) {
            rotated = secondResult.getResponse().getCookie("refreshToken");
        }
        assertThat(rotated).isNotNull();
        now = now.plus(jwtProperties.getRefreshGracePeriod()).plusSeconds(1);
        mvc.perform(post("/auth/refresh").cookie(new Cookie("refreshToken", rotated.getValue())))
                .andExpect(status().isOk());
    }

    @Test
    void logoutRevokesFamilyAndClearsCookie() throws Exception {
        signup("artem");
        var oldCookie = refreshCookie(login("artem"));
        var nextCookie = refreshCookie(mvc.perform(post("/auth/refresh").cookie(oldCookie))
                .andExpect(status().isOk()).andReturn());
        mvc.perform(post("/auth/logout").cookie(oldCookie))
                .andExpect(status().isOk())
                .andExpect(cookie().maxAge("refreshToken", 0));
        mvc.perform(post("/auth/refresh").cookie(nextCookie))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/refresh")).andExpect(status().isUnauthorized());
    }

    @Test
    void expiredAccessAndRefreshTokensAreRejected() throws Exception {
        signup("artem");
        var login = login("artem");
        now = now.plusSeconds(901);
        mvc.perform(get("/api/v1/projects").header(HttpHeaders.AUTHORIZATION, bearer(accessToken(login))))
                .andExpect(status().isUnauthorized());
        now = now.plusSeconds(14 * 24 * 60 * 60);
        mvc.perform(post("/auth/refresh").cookie(refreshCookie(login)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deletedAndRecreatedUserCannotUsePreviousTokens() throws Exception {
        signup("artem");
        var previous = login("artem");
        users.deleteAll();
        signup("artem");
        mvc.perform(get("/auth/whoami").header(HttpHeaders.AUTHORIZATION, bearer(accessToken(previous))))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/refresh").cookie(refreshCookie(previous)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedUserCanReadProjectDetails() throws Exception {
        signup("artem");
        var access = accessToken(login("artem"));
        var project = new Project();
        project.setName("Portal");
        project.setDescription("Team workspace");
        project.setStatus(ProjectStatus.ACTIVE);
        var id = projects.saveAndFlush(project).getId();

        mvc.perform(get("/api/v1/projects/{id}", id)
                        .header(HttpHeaders.AUTHORIZATION, bearer(access)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Portal"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void swaggerAndCorsPreflightRemainAccessible() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/auth/login'].post.security").doesNotExist());
        mvc.perform(options("/api/v1/projects")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));
    }

    private void makeAdmin(String login) {
        var user = users.findByLoginIgnoreCase(login).orElseThrow();
        user.setRole(UserRole.ADMIN);
        users.saveAndFlush(user);
    }

    private ResultActions block(String login, boolean blocked, String access) throws Exception {
        return mvc.perform(put("/api/v1/users/{login}/block", login)
                .header(HttpHeaders.AUTHORIZATION, bearer(access))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"blocked\":%s}".formatted(blocked)));
    }

    private UUID saveProject() {
        var project = new Project();
        project.setName("Portal");
        project.setDescription("Team workspace");
        project.setStatus(ProjectStatus.ACTIVE);
        return projects.saveAndFlush(project).getId();
    }

    private String projectBody() {
        return """
                {"name":"Portal","description":"Team workspace","status":"ACTIVE"}
                """;
    }

    private void signup(String login) throws Exception {
        mvc.perform(post("/auth/signup").contentType(MediaType.APPLICATION_JSON).content(signupBody(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles[0]").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    private MvcResult login(String username) throws Exception {
        return mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(username, "secret123")))
                .andExpect(status().isOk()).andReturn();
    }

    private MvcResult refreshRequest(Cookie cookie) {
        try {
            return mvc.perform(post("/auth/refresh").cookie(cookie)).andReturn();
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }

    private String accessToken(MvcResult result) throws Exception {
        return read(result.getResponse().getContentAsString(), "$.accessToken");
    }

    private Cookie refreshCookie(MvcResult result) {
        var cookie = result.getResponse().getCookie("refreshToken");
        assertThat(cookie).isNotNull();
        return new Cookie("refreshToken", cookie.getValue());
    }

    private String bearer(String access) {
        return "Bearer " + access;
    }

    private String signupBody(String login) {
        return """
                {"login":"%s","password":"secret123","passwordConfirm":"secret123","teamId":"%s"}
                """.formatted(login, teamId);
    }

    private String loginBody(String login, String password) {
        return """
                {"login":"%s","password":"%s"}
                """.formatted(login, password);
    }
}
