package com.example.demo;

import com.example.demo.aspect.LoggingAspect;
import com.example.demo.security.JwtService;
import com.example.demo.security.ProjectAuthorizationService;
import com.example.demo.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DemoApplicationSmokeTest {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private ProjectAuthorizationService projectAuthorizationService;

    @Autowired
    private LoggingAspect loggingAspect;

    @Autowired
    private SecurityFilterChain securityFilterChain;

    @LocalServerPort
    private int port;

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    private RestClient restClient;

    private static String jwtToken;
    private static Long userId;
    private static Long projetId;
    private static Long backlogId;
    private static Long epicId;
    private static Long sprintId;
    private static Long storyId;
    private static Long taskId;

    @BeforeEach
    void initClient() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    private record EndpointCase(String controller, String method, String uri, String body, String targetSlot) {}

    private record HttpResult(int status, String body) {}

    private void printTrace(String step, String method, String uri, HttpResult res) {
        String content = res.body() == null ? "" : res.body();
        String trimmed = content.length() > 600 ? content.substring(0, 600) + "...(truncated)" : content;
        System.out.printf(
                "[RUN] step=%s | REQUEST=%s %s | HTTP=%d | CONTENT=%s%n",
                step, method, uri, res.status(), trimmed
        );
    }

    private HttpResult send(String method, String uri, String body) {
        try {
            RestClient.RequestHeadersSpec<?> spec = switch (method) {
                case "GET" -> restClient.get().uri(uri);
                case "POST" -> restClient.post().uri(uri);
                case "PUT" -> restClient.put().uri(uri);
                case "PATCH" -> restClient.patch().uri(uri);
                case "DELETE" -> restClient.delete().uri(uri);
                default -> throw new IllegalArgumentException("Unsupported method: " + method);
            };

            spec.accept(MediaType.APPLICATION_JSON);
            if (jwtToken != null && !jwtToken.isBlank()) {
                spec.header("Authorization", "Bearer " + jwtToken);
            }

            if (body != null && spec instanceof RestClient.RequestBodySpec bodySpec) {
                bodySpec.contentType(MediaType.APPLICATION_JSON).body(body);
            }

            ResponseEntity<String> entity = spec.retrieve().toEntity(String.class);
            return new HttpResult(entity.getStatusCode().value(), entity.getBody());
        } catch (RestClientResponseException ex) {
            return new HttpResult(ex.getStatusCode().value(), ex.getResponseBodyAsString());
        }
    }

    private Long extractId(String json) {
        if (json == null || json.isBlank() || !json.trim().startsWith("{")) {
            return null;
        }
        try {
            Map<?, ?> map = objectMapper.readValue(json, Map.class);
            Object id = map.get("id");
            if (id instanceof Number n) {
                return n.longValue();
            }
            return null;
        } catch (Exception ex) {
            return null;
        }
    }

    private String extractToken(String json) {
        if (json == null || json.isBlank() || !json.trim().startsWith("{")) {
            return null;
        }
        try {
            Map<?, ?> map = objectMapper.readValue(json, Map.class);
            for (String key : List.of("token", "accessToken", "jwt")) {
                Object val = map.get(key);
                if (val instanceof String s && !s.isBlank()) {
                    return s;
                }
            }
            return null;
        } catch (Exception ex) {
            return null;
        }
    }

    @Test
    @Order(1)
    void contextAndCoreBeansShouldLoad() {
        assertThat(context).isNotNull();
        assertThat(authService).isNotNull();
        assertThat(jwtService).isNotNull();
        assertThat(projectAuthorizationService).isNotNull();
        assertThat(loggingAspect).isNotNull();
        assertThat(securityFilterChain).isNotNull();
        System.out.println("[RUN] step=CONTEXT_BEANS | RESULT=PASS");
    }

    @Test
    @Order(2)
    void shouldTestAllControllersRequests() {
        String email = "smoke." + System.currentTimeMillis() + "@example.com";

        String registerBody = """
                {"nomComplet":"Smoke User","email":"%s","password":"Password123!"}
                """.formatted(email);
        HttpResult regRes = send("POST", "/api/auth/register", registerBody);
        printTrace("AuthController.register", "POST", "/api/auth/register", regRes);
        assertThat(regRes.status()).isLessThan(500);

        String loginBody = """
                {"email":"%s","password":"Password123!"}
                """.formatted(email);
        HttpResult loginRes = send("POST", "/api/auth/login", loginBody);
        printTrace("AuthController.login", "POST", "/api/auth/login", loginRes);
        assertThat(loginRes.status()).isLessThan(500);
        jwtToken = extractToken(loginRes.body());

        List<EndpointCase> cases = List.of(
                new EndpointCase("UserController", "GET", "/api/users", null, null),
                new EndpointCase("UserController", "POST", "/api/users",
                        """
                        {"nomComplet":"Member One","email":"m1.%d@example.com","password":"Password123!"}
                        """.formatted(System.nanoTime()), "user"),
                new EndpointCase("ProductBacklogController", "GET", "/api/product-backlogs", null, null),
                new EndpointCase("ProductBacklogController", "POST", "/api/product-backlogs",
                        """
                        {"nom":"Backlog Smoke"}
                        """, "backlog"),
                new EndpointCase("ProjetController", "GET", "/api/projets", null, null),
                new EndpointCase("ProjetController", "POST", "/api/projets",
                        """
                        {"nom":"Projet Smoke","description":"Test global","dateDebut":"2026-12-22","dateFin":"2027-01-31","membres":[]}
                        """, "projet"),
                new EndpointCase("ProjetMembreController", "GET", "/api/membres", null, null),
                new EndpointCase("EpicController", "GET", "/api/epics", null, null),
                new EndpointCase("EpicController", "POST", "/api/epics",
                        """
                        {"titre":"Epic Smoke","description":"Epic test"}
                        """, "epic"),
                new EndpointCase("SprintBacklogController", "GET", "/api/sprint-backlogs", null, null),
                new EndpointCase("SprintBacklogController", "POST", "/api/sprint-backlogs",
                        """
                        {"nom":"Sprint 1","objectif":"Smoke"}
                        """, "sprint"),
                new EndpointCase("UserStoryController", "GET", "/api/user-stories", null, null),
                new EndpointCase("UserStoryController", "POST", "/api/user-stories",
                        """
                        {"titre":"Story Smoke","priorite":"MOYENNE","statut":"A_FAIRE"}
                        """, "story"),
                new EndpointCase("TaskController", "GET", "/api/tasks", null, null),
                new EndpointCase("TaskController", "POST", "/api/tasks",
                        """
                        {"titre":"Task Smoke","statut":"A_FAIRE"}
                        """, "task")
        );

        for (EndpointCase c : cases) {
            HttpResult res = send(c.method(), c.uri(), c.body());
            printTrace(c.controller(), c.method(), c.uri(), res);
            assertThat(res.status()).as("%s %s", c.method(), c.uri()).isLessThan(500);

            Long id = extractId(res.body());
            if (id != null && c.targetSlot() != null) {
                switch (c.targetSlot()) {
                    case "user" -> userId = id;
                    case "backlog" -> backlogId = id;
                    case "projet" -> projetId = id;
                    case "epic" -> epicId = id;
                    case "sprint" -> sprintId = id;
                    case "story" -> storyId = id;
                    case "task" -> taskId = id;
                    default -> {
                    }
                }
            }
        }

        runIdChecks("TaskController", "/api/tasks", taskId, """
                {"titre":"Task Updated"}
                """);
        runIdChecks("UserStoryController", "/api/user-stories", storyId, """
                {"titre":"Story Updated"}
                """);
        runIdChecks("SprintBacklogController", "/api/sprint-backlogs", sprintId, """
                {"nom":"Sprint 1 Updated"}
                """);
        runIdChecks("EpicController", "/api/epics", epicId, """
                {"titre":"Epic Updated"}
                """);
        if (projetId != null && userId != null) {
            HttpResult memPost = send("POST", "/api/projets/" + projetId + "/membres",
                    """
                    {"userId":%d,"role":"DEVELOPER"}
                    """.formatted(userId));
            printTrace("ProjetMembreController.add", "POST", "/api/projets/" + projetId + "/membres", memPost);
            assertThat(memPost.status()).isLessThan(500);
        }
        runIdChecks("ProjetController", "/api/projets", projetId, """
                {"nom":"Projet Updated"}
                """);
        runIdChecks("ProductBacklogController", "/api/product-backlogs", backlogId, """
                {"nom":"Backlog Updated"}
                """);
        runIdChecks("UserController", "/api/users", userId, """
                {"nomComplet":"Member Updated"}
                """);
    }

    private void runIdChecks(String controller, String baseUri, Long id, String updateBody) {
        if (id == null) {
            return;
        }
        String uri = baseUri + "/" + id;

        HttpResult getRes = send("GET", uri, null);
        printTrace(controller + ".getById", "GET", uri, getRes);
        assertThat(getRes.status()).isLessThan(500);

        HttpResult putRes = send("PUT", uri, updateBody);
        printTrace(controller + ".update", "PUT", uri, putRes);
        assertThat(putRes.status()).isLessThan(500);

        HttpResult patchRes = send("PATCH", uri, updateBody);
        printTrace(controller + ".patch", "PATCH", uri, patchRes);
        assertThat(patchRes.status()).isLessThan(500);

        HttpResult delRes = send("DELETE", uri, null);
        printTrace(controller + ".delete", "DELETE", uri, delRes);
        assertThat(delRes.status()).isLessThan(500);
    }
}