package com.bettoni.av1;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.jpa.repository.JpaRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.bettoni.av1.models.Usuario;
import com.bettoni.av1.repository.UsuarioRepository;
import com.bettoni.av1.repository.AbrigoRepository;
import com.bettoni.av1.projection.AbrigoSummary;
import com.bettoni.av1.repository.AlertaRepository;
import com.bettoni.av1.repository.EnderecoRepository;
import com.bettoni.av1.repository.LeituraSensorRepository;
import com.bettoni.av1.repository.PontoMonitoradoRepository;
import com.bettoni.av1.repository.SensorRepository;
import com.bettoni.av1.security.ProfileEnum;
import com.bettoni.av1.security.util.JWTUtil;
import com.bettoni.av1.security.UsuarioPrincipal;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EndpointsIntegrationTests {
    @LocalServerPort int port;
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final List<String> createdPaths = new ArrayList<>();
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private AbrigoRepository abrigoRepository;
    @Autowired private AlertaRepository alertaRepository;
    @Autowired private EnderecoRepository enderecoRepository;
    @Autowired private LeituraSensorRepository leituraSensorRepository;
    @Autowired private PontoMonitoradoRepository pontoMonitoradoRepository;
    @Autowired private SensorRepository sensorRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JWTUtil jwtUtil;
    private UUID adminId;
    private String adminEmail;
    private String adminToken;

    @BeforeEach
    void createAdministrator() {
        Usuario admin = new Usuario();
        admin.setNome("Administrador de teste");
        adminEmail = UUID.randomUUID() + "@hydrosys.test";
        admin.setEmail(adminEmail);
        admin.setSenhaHash(passwordEncoder.encode("Admin123!"));
        admin.setProfiles(Set.of(ProfileEnum.ROLE_ADMIN));
        admin = usuarioRepository.save(admin);
        adminId = admin.getId();
        adminToken = jwtUtil.generateToken(new UsuarioPrincipal(admin));
    }

    @AfterEach
    void removeOnlyTestRecords() throws Exception {
        for (String path : createdPaths.reversed()) {
            String[] segments = path.split("/");
            UUID id = UUID.fromString(segments[2]);
            switch (segments[1]) {
                case "abrigo" -> deleteIfPresent(abrigoRepository, id);
                case "alerta" -> deleteIfPresent(alertaRepository, id);
                case "endereco" -> deleteIfPresent(enderecoRepository, id);
                case "leiturasensor" -> deleteIfPresent(leituraSensorRepository, id);
                case "pontomonitorado" -> deleteIfPresent(pontoMonitoradoRepository, id);
                case "sensor" -> deleteIfPresent(sensorRepository, id);
                case "usuario" -> deleteIfPresent(usuarioRepository, id);
                default -> throw new IllegalStateException("Recurso de teste não reconhecido: " + segments[1]);
            }
        }
        usuarioRepository.deleteById(adminId);
    }

    private <T> void deleteIfPresent(JpaRepository<T, UUID> repository, UUID id) {
        repository.findById(id).ifPresent(repository::delete);
    }

    private JsonNode request(String method, String path, Object body, int expected) throws Exception {
        return requestWithToken(method, path, body, expected, adminToken);
    }

    private JsonNode requestWithoutAuth(String method, String path, Object body, int expected) throws Exception {
        return requestWithToken(method, path, body, expected, null);
    }

    private JsonNode requestAs(
            String method, String path, Object body, int expected, String token) throws Exception {
        return requestWithToken(method, path, body, expected, token);
    }

    private JsonNode requestWithToken(
            String method, String path, Object body, int expected, String token) throws Exception {
        var response = send(method, path, body, token);
        assertEquals(expected, response.statusCode(), method + " " + path + ": " + response.body());
        if (expected == 204) assertTrue(response.body().isEmpty());
        return response.body().isEmpty() ? null : mapper.readTree(response.body());
    }

    private HttpResponse<String> send(String method, String path, Object body, String token) throws Exception {
        var publisher = body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body));
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json");
        if (token != null) builder.header("Authorization", "Bearer " + token);
        return client.send(builder.method(method, publisher).build(), HttpResponse.BodyHandlers.ofString());
    }

    private String create(String resource, Map<String, Object> body) throws Exception {
        String id = request("POST", "/" + resource, body, 201).get("id").asText();
        createdPaths.add("/" + resource + "/" + id);
        return id;
    }

    private String createAs(String resource, Map<String, Object> body, String token) throws Exception {
        String id = requestAs("POST", "/" + resource, body, 201, token).get("id").asText();
        createdPaths.add("/" + resource + "/" + id);
        return id;
    }

    private String login(String email, String password) throws Exception {
        var response = send("POST", "/login", Map.of("email", email, "senha", password), null);
        assertEquals(200, response.statusCode(), response.body());
        String authorization = response.headers().firstValue("Authorization").orElseThrow();
        assertTrue(authorization.startsWith("Bearer "));
        JsonNode loginBody = mapper.readTree(response.body());
        assertTrue(loginBody.hasNonNull("id"));
        assertTrue(loginBody.hasNonNull("nome"));
        assertEquals(email, loginBody.get("email").asText());
        assertTrue(loginBody.hasNonNull("perfil"));
        return authorization.substring(7);
    }

    private void assertErrorResponse(JsonNode body, int status, String path) {
        assertTrue(body.hasNonNull("timestamp"));
        assertDoesNotThrow(() -> LocalDateTime.parse(body.get("timestamp").asText()));
        assertEquals(status, body.get("status").asInt());
        assertTrue(body.hasNonNull("message"));
        assertFalse(body.has("error"));
        assertEquals(path, body.get("path").asText());
        assertTrue(body.has("details"));
    }

    private Map<String, String> fixture() throws Exception {
        var ids = new LinkedHashMap<String, String>();
        ids.put("usuario", create("usuario", Map.of("nome", "Teste", "email", UUID.randomUUID() + "@example.com",
                "senhaHash", "Teste123!", "perfil", "ADMIN")));
        ids.put("endereco", create("endereco", Map.of("bairro", "Centro", "rua", "Rua A", "latitude", -27.6, "longitude", -48.6)));
        ids.put("sensor", create("sensor", Map.of("identificado", UUID.randomUUID().toString())));
        ids.put("abrigo", create("abrigo", Map.of("nome", "Abrigo", "bairro", "Centro", "capacidadeTotal", 100,
                "enderecoId", ids.get("endereco"), "usuarioId", ids.get("usuario"))));
        ids.put("pontomonitorado", create("pontomonitorado", Map.of("nome", "Ponte", "bairro", "Centro", "latitude", -27.6,
                "longitude", -48.6, "enderecoId", ids.get("endereco"), "sensorId", ids.get("sensor"))));
        ids.put("leiturasensor", create("leiturasensor", Map.of("valorDistanciaCm", 150.5, "nivelAguaCm", 49.5, "sensorId", ids.get("sensor"))));
        ids.put("alerta", create("alerta", Map.of("origem", "SENSOR", "dataInicio", "2025-09-08T10:00:00", "pontoMonitoradoId", ids.get("pontomonitorado"))));
        return ids;
    }

    @Test
    void corsAllowsFrontendOriginsAndCrudMethods() throws Exception {
        for (String origin : List.of(
                "http://localhost:5500",
                "http://127.0.0.1:5500",
                "http://localhost:3000",
                "http://localhost:8080")) {
            var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/abrigo"))
                    .header("Origin", origin)
                    .header("Access-Control-Request-Method", "POST")
                    .header("Access-Control-Request-Headers", "authorization,content-type")
                    .method("OPTIONS", HttpRequest.BodyPublishers.noBody())
                    .build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());

            assertEquals(200, response.statusCode());
            assertEquals(origin, response.headers().firstValue("Access-Control-Allow-Origin").orElse(null));
            String allowedMethods = response.headers().firstValue("Access-Control-Allow-Methods").orElse("");
            for (String method : List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")) {
                assertTrue(allowedMethods.contains(method), "Método CORS ausente: " + method);
            }
            assertTrue(response.headers().firstValue("Access-Control-Allow-Headers").orElse("")
                    .toLowerCase().contains("authorization"));

            var login = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/login"))
                    .header("Origin", origin)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(
                            Map.of("email", adminEmail, "senha", "Admin123!"))))
                    .build();
            var loginResponse = client.send(login, HttpResponse.BodyHandlers.ofString());
            assertEquals(200, loginResponse.statusCode());
            assertTrue(loginResponse.headers().firstValue("Access-Control-Allow-Origin").orElse("")
                    .equals(origin));
            assertTrue(loginResponse.headers().firstValue("Access-Control-Expose-Headers").orElse("")
                    .toLowerCase().contains("authorization"));
        }
    }

    @Test
    void loginHashesPasswordsAndProtectsUserData() throws Exception {
        String email = UUID.randomUUID() + "@example.com";
        String userId = create("usuario", Map.of(
                "nome", "Cidadão", "email", email, "senha", "Teste123!", "perfil", "ROLE_ADMIN"));
        Usuario saved = usuarioRepository.findById(UUID.fromString(userId)).orElseThrow();
        assertEquals(Set.of(ProfileEnum.ROLE_CIDADAO), saved.getProfiles());
        assertNotEquals("Teste123!", saved.getSenhaHash());
        assertTrue(passwordEncoder.matches("Teste123!", saved.getSenhaHash()));
        JsonNode userResponse = request("GET", "/usuario/" + userId, null, 200);
        assertNull(userResponse.get("senhaHash"));
        assertEquals("CIDADAO", userResponse.get("perfil").asText());

        String token = login(email, "Teste123!");
        assertEquals(userId, requestAs("GET", "/usuario/" + userId, null, 200, token).get("id").asText());
        requestWithoutAuth("GET", "/abrigo", null, 401);
        requestAs("GET", "/abrigo", null, 401, "invalid-token");
    }

    @Test
    void userCanChangeOwnPasswordOnlyWithCorrectCurrentPassword() throws Exception {
        String email = UUID.randomUUID() + "@example.com";
        String userId = create("usuario", Map.of(
                "nome", "Cidadão", "email", email, "senha", "Senha123!"));
        String token = login(email, "Senha123!");
        String originalPasswordHash = usuarioRepository.findById(UUID.fromString(userId))
                .orElseThrow().getSenhaHash();

        requestAs("PUT", "/usuario/" + userId, Map.of(
                "senhaAtual", "senha-incorreta", "senha", "NovaSenha123!"), 403, token);
        requestAs("PUT", "/usuario/" + userId, Map.of(
                "senhaAtual", "Senha123!", "senha", "Senha123!"), 204, token);
        assertEquals(originalPasswordHash, usuarioRepository.findById(UUID.fromString(userId))
                .orElseThrow().getSenhaHash());
        requestAs("PUT", "/usuario/" + userId, Map.of(
                "senhaAtual", "Senha123!", "senha", "NovaSenha123!"), 204, token);
        assertNotEquals(originalPasswordHash, usuarioRepository.findById(UUID.fromString(userId))
                .orElseThrow().getSenhaHash());
        assertTrue(passwordEncoder.matches("NovaSenha123!", usuarioRepository.findById(UUID.fromString(userId))
                .orElseThrow().getSenhaHash()));

        var invalidLogin = send("POST", "/login", Map.of(
                "email", email, "senha", "Senha123!"), null);
        assertEquals(401, invalidLogin.statusCode());
        JsonNode invalidLoginError = mapper.readTree(invalidLogin.body());
        assertErrorResponse(invalidLoginError, 401, "/login");
        assertTrue(invalidLoginError.get("message").asText().contains("Credenciais"));
        var newLogin = send("POST", "/login", Map.of(
                "email", email, "senha", "NovaSenha123!"), null);
        assertEquals(200, newLogin.statusCode(), newLogin.body());
        assertTrue(newLogin.body().contains(userId));
    }

    @Test
    void errorsUseTheStandardResponseShape() throws Exception {
        JsonNode validation = requestWithoutAuth("POST", "/usuario", Map.of(), 400);
        assertErrorResponse(validation, 400, "/usuario");
        assertTrue(validation.get("details").has("nome"));
        assertTrue(validation.get("details").has("email"));
        assertTrue(validation.get("details").has("senha"));

        String missingPath = "/sensor/" + UUID.randomUUID();
        JsonNode missing = request("GET", missingPath, null, 404);
        assertErrorResponse(missing, 404, missingPath);
        assertEquals("Sensor não encontrado", missing.get("message").asText());

        JsonNode missingEndpoint = request("GET", "/erro", null, 404);
        assertErrorResponse(missingEndpoint, 404, "/erro");
        assertEquals("Endpoint não encontrado.", missingEndpoint.get("message").asText());

        String email = UUID.randomUUID() + "@example.com";
        create("usuario", Map.of("nome", "Duplicado", "email", email, "senha", "Teste123!"));
        JsonNode conflict = requestWithoutAuth("POST", "/usuario", Map.of(
                "nome", "Outro", "email", email, "senha", "Teste123!"), 409);
        assertErrorResponse(conflict, 409, "/usuario");
        assertTrue(conflict.get("message").asText().contains("e-mail"));
    }

    @Test
    void rolesRestrictProfilesAndShelterOwnership() throws Exception {
        String managerEmail = UUID.randomUUID() + "@example.com";
        String managerId = create("usuario", Map.of(
                "nome", "Gestor", "email", managerEmail, "senha", "Teste123!", "perfil", "CIDADAO"));
        request("PUT", "/usuario/" + managerId, Map.of("perfil", "GESTOR_ABRIGO"), 204);
        String managerToken = login(managerEmail, "Teste123!");

        String citizenEmail = UUID.randomUUID() + "@example.com";
        String citizenId = create("usuario", Map.of(
                "nome", "Cidadão", "email", citizenEmail, "senha", "Teste123!", "perfil", "ADMIN"));
        String citizenToken = login(citizenEmail, "Teste123!");

        JsonNode forbidden = requestAs("GET", "/usuario/" + citizenId, null, 403, managerToken);
        assertErrorResponse(forbidden, 403, "/usuario/" + citizenId);
        requestAs("PUT", "/usuario/" + managerId, Map.of("perfil", "ADMIN"), 403, managerToken);
        requestAs("GET", "/pontomonitorado", null, 200, citizenToken);
        requestAs("POST", "/sensor", Map.of("identificado", UUID.randomUUID().toString()), 403, citizenToken);

        String addressId = create("endereco", Map.of(
                "bairro", "Centro", "rua", "Rua de teste", "latitude", -27.6, "longitude", -48.6));
        requestAs("POST", "/abrigo", Map.of(
                "nome", "Abrigo indevido", "bairro", "Centro", "capacidadeTotal", 30,
                "enderecoId", addressId, "usuarioId", citizenId), 403, managerToken);
        String shelterId = createAs("abrigo", Map.of(
                "nome", "Abrigo do gestor", "bairro", "Centro", "capacidadeTotal", 30,
                "enderecoId", addressId), managerToken);
        assertEquals(managerId, request("GET", "/abrigo/" + shelterId, null, 200)
                .get("usuarioId").asText());
    }

    @Test
    void userAndShelterEndpointsReturnResponseDtos() throws Exception {
        String userId = create("usuario", Map.of(
                "nome", "Cidadão DTO",
                "email", UUID.randomUUID() + "@example.com",
                "senha", "Teste123!"));
        JsonNode createdUser = request("GET", "/usuario/" + userId, null, 200);
        assertFalse(createdUser.has("senhaHash"));
        assertFalse(createdUser.has("abrigos"));

        String addressId = create("endereco", Map.of(
                "bairro", "Centro",
                "rua", "Rua DTO",
                "latitude", -27.6,
                "longitude", -48.6));
        String shelterId = create("abrigo", Map.of(
                "nome", "Abrigo DTO",
                "bairro", "Centro",
                "capacidadeTotal", 40,
                "enderecoId", addressId,
                "usuarioId", userId));

        JsonNode shelter = request("GET", "/abrigo/" + shelterId, null, 200);
        assertTrue(shelter.has("enderecoId"));
        assertTrue(shelter.has("enderecoBairro"));
        assertTrue(shelter.has("enderecoRua"));
        assertTrue(shelter.has("usuarioId"));
        assertFalse(shelter.has("endereco"));
        assertFalse(shelter.has("usuario"));

        JsonNode userShelters = request("GET", "/usuario/" + userId + "/abrigos", null, 200);
        assertEquals(shelterId, userShelters.get(0).get("id").asText());
        assertTrue(userShelters.get(0).has("enderecoId"));
        assertFalse(userShelters.get(0).has("endereco"));

        JsonNode address = request("GET", "/abrigo/" + shelterId + "/endereco", null, 200);
        assertEquals(addressId, address.get("id").asText());
        assertFalse(address.has("abrigos"));
    }

    @Test
    void remainingEntityAndRelationshipReadsReturnDtos() throws Exception {
        var ids = fixture();

        JsonNode point = request("GET", "/pontomonitorado/" + ids.get("pontomonitorado"), null, 200);
        assertTrue(point.has("enderecoId"));
        assertTrue(point.has("sensorId"));
        assertFalse(point.has("endereco"));
        assertFalse(point.has("sensor"));

        JsonNode reading = request("GET", "/leiturasensor/" + ids.get("leiturasensor"), null, 200);
        assertEquals(ids.get("sensor"), reading.get("sensorId").asText());
        assertFalse(reading.has("sensor"));

        JsonNode alert = request("GET", "/alerta/" + ids.get("alerta"), null, 200);
        assertEquals(ids.get("pontomonitorado"), alert.get("pontoMonitoradoId").asText());
        assertFalse(alert.has("pontoMonitorado"));

        JsonNode sensorReadings = request("GET", "/sensor/" + ids.get("sensor") + "/leituras", null, 200);
        assertEquals(ids.get("sensor"), sensorReadings.get(0).get("sensorId").asText());
        assertFalse(sensorReadings.get(0).has("sensor"));

        JsonNode pointSensor = request("GET", "/pontomonitorado/" + ids.get("pontomonitorado") + "/sensor", null, 200);
        assertEquals(ids.get("sensor"), pointSensor.get("id").asText());

        JsonNode pointAlerts = request("GET", "/pontomonitorado/" + ids.get("pontomonitorado") + "/alertas", null, 200);
        assertEquals(ids.get("pontomonitorado"), pointAlerts.get(0).get("pontoMonitoradoId").asText());
        assertFalse(pointAlerts.get(0).has("pontoMonitorado"));
    }

    @Test
    void managerCannotChangeAnotherManagersShelter() throws Exception {
        String managerAId = create("usuario", Map.of(
                "nome", "Gestor A",
                "email", UUID.randomUUID() + "@example.com",
                "senha", "Teste123!"));
        String managerBId = create("usuario", Map.of(
                "nome", "Gestor B",
                "email", UUID.randomUUID() + "@example.com",
                "senha", "Teste123!"));
        request("PUT", "/usuario/" + managerAId, Map.of("perfil", "GESTOR_ABRIGO"), 204);
        request("PUT", "/usuario/" + managerBId, Map.of("perfil", "GESTOR_ABRIGO"), 204);
        String managerAToken = login(
                request("GET", "/usuario/" + managerAId, null, 200).get("email").asText(), "Teste123!");
        String managerBToken = login(
                request("GET", "/usuario/" + managerBId, null, 200).get("email").asText(), "Teste123!");

        String addressId = create("endereco", Map.of(
                "bairro", "Centro",
                "rua", "Rua de acesso cruzado",
                "latitude", -27.6,
                "longitude", -48.6));
        String managerAAddressId = create("endereco", Map.of(
                "bairro", "Centro",
                "rua", "Rua do Gestor A",
                "latitude", -27.61,
                "longitude", -48.61));
        String managerAShelterId = createAs("abrigo", Map.of(
                "nome", "Abrigo do Gestor A",
                "bairro", "Centro",
                "capacidadeTotal", 30,
                "enderecoId", managerAAddressId), managerAToken);
        String shelterId = createAs("abrigo", Map.of(
                "nome", "Abrigo do Gestor B",
                "bairro", "Centro",
                "capacidadeTotal", 40,
                "enderecoId", addressId), managerBToken);

        JsonNode managerAShelters = requestAs("GET", "/abrigo", null, 200, managerAToken);
        assertEquals(1, managerAShelters.size());
        assertEquals(managerAShelterId, managerAShelters.get(0).get("id").asText());
        JsonNode managerBShelters = requestAs("GET", "/abrigo", null, 200, managerBToken);
        assertEquals(1, managerBShelters.size());
        assertEquals(shelterId, managerBShelters.get(0).get("id").asText());

        JsonNode forbidden = requestAs("PUT", "/abrigo/" + shelterId,
                Map.of("bairro", "Alteração indevida"), 403, managerAToken);
        assertEquals(
                "Acesso negado: você não possui permissão para alterar este abrigo.",
                forbidden.get("message").asText());
        requestAs("DELETE", "/abrigo/" + shelterId, null, 403, managerAToken);
        assertEquals(shelterId, request("GET", "/abrigo/" + shelterId, null, 200).get("id").asText());
    }

    @Test
    void abrigoRepositoryReturnsTheLightweightProjection() throws Exception {
        var ids = fixture();

        AbrigoSummary summary = abrigoRepository.findAllProjectedBy().stream()
                .filter(abrigo -> abrigo.getId().toString().equals(ids.get("abrigo")))
                .findFirst()
                .orElseThrow();

        assertEquals(UUID.fromString(ids.get("abrigo")), summary.getId());
        assertEquals("Abrigo", summary.getNome());
    }

    @Test
    void crudAndAllRelationshipsMatchAssessment() throws Exception {
        var ids = fixture();
        Map<String, Map<String, Object>> updates = Map.of(
                "usuario", Map.of("perfil", "GESTOR_ABRIGO"), "endereco", Map.of("bairro", "Centro Norte"),
                "sensor", Map.of("intervaloColeta", 10), "abrigo", Map.of("ocupacaoAtual", 50),
                "pontomonitorado", Map.of("statusAtual", "ATENCAO"), "leiturasensor", Map.of("valida", false),
                "alerta", Map.of("status", "ENCERRADO", "dataEncerramento", "2025-09-08T12:00:00"));
        for (var entry : ids.entrySet()) {
            String path = "/" + entry.getKey() + "/" + entry.getValue();
            assertEquals(entry.getValue(), request("GET", path, null, 200).get("id").asText());
            assertTrue(request("GET", "/" + entry.getKey(), null, 200).isArray());
            request("PUT", path, updates.get(entry.getKey()), 204);
            JsonNode saved = request("GET", path, null, 200);
            for (var field : updates.get(entry.getKey()).entrySet()) {
                String actual = saved.get(field.getKey()).asText();
                if (field.getKey().equals("dataEncerramento")) assertTrue(actual.startsWith("2025-09-08T12:00"));
                else assertEquals(field.getValue().toString(), actual);
            }
        }
        String[][] relationships = {{"usuario", "abrigos", "abrigo"}, {"abrigo", "endereco", "endereco"},
                {"pontomonitorado", "sensor", "sensor"}, {"sensor", "leituras", "leiturasensor"},
                {"pontomonitorado", "alertas", "alerta"}, {"pontomonitorado", "endereco", "endereco"}};
        for (var relation : relationships) {
            var result = request("GET", "/" + relation[0] + "/" + ids.get(relation[0]) + "/" + relation[1], null, 200);
            if (result.isArray()) { assertEquals(1, result.size()); result = result.get(0); }
            assertEquals(ids.get(relation[2]), result.get("id").asText());
        }
        assertNotNull(request("GET", "/leiturasensor/" + ids.get("leiturasensor"), null, 200).get("dataHora"));
        for (String resource : new String[]{"alerta", "leiturasensor", "pontomonitorado", "abrigo", "sensor", "endereco", "usuario"}) {
            request("DELETE", "/" + resource + "/" + ids.get(resource), null, 204);
            request("GET", "/" + resource + "/" + ids.get(resource), null, 404);
        }
    }

    @Test
    void invalidInputAndConflictsAreRejectedWithoutChangingSavedData() throws Exception {
        var ids = fixture();
        for (String resource : ids.keySet()) request("POST", "/" + resource, Map.of(), 400);
        String abrigo = "/abrigo/" + ids.get("abrigo");
        request("PUT", abrigo, Map.of("ocupacaoAtual", 101), 400);
        assertEquals(0, request("GET", abrigo, null, 200).get("ocupacaoAtual").asInt());
        request("PUT", abrigo, Map.of("ocupacaoAtual", 50), 204);
        request("PUT", abrigo, Map.of("capacidadeTotal", 49), 400);
        assertEquals(100, request("GET", abrigo, null, 200).get("capacidadeTotal").asInt());
        request("PUT", "/sensor/" + ids.get("sensor"), Map.of("intervaloColeta", 0), 400);
        request("PUT", "/sensor/" + ids.get("sensor"), Map.of("status", "INVALIDO"), 400);
        request("PUT", "/usuario/" + ids.get("usuario"), Map.of("nome", " ", "email", "invalido"), 400);
        var sensor = request("GET", "/sensor/" + ids.get("sensor"), null, 200);
        JsonNode duplicateSensor = request("POST", "/sensor",
                Map.of("identificado", sensor.get("identificado").asText()), 409);
        assertTrue(duplicateSensor.get("message").asText().contains("identificador"));
        var usuario = request("GET", "/usuario/" + ids.get("usuario"), null, 200);
        request("POST", "/usuario", Map.of("nome", "Outro", "email", usuario.get("email").asText(), "senhaHash", "Teste123!", "perfil", "ADMIN"), 409);
        JsonNode duplicateAddress = request("POST", "/abrigo", Map.of(
                "nome", "Outro", "bairro", "Centro", "capacidadeTotal", 10,
                "enderecoId", ids.get("endereco")), 409);
        assertTrue(duplicateAddress.get("message").asText().contains("endereço"));
        request("POST", "/leiturasensor", Map.of("valorDistanciaCm", 1, "nivelAguaCm", 1, "sensorId", UUID.randomUUID()), 404);
        request("GET", "/sensor/nao-e-uuid", null, 400);
        request("GET", "/sensor/" + UUID.randomUUID(), null, 404);
    }

    @Test
    void deletingSensorCascadesToReadingsPointAndAlerts() throws Exception {
        var ids = fixture();
        request("DELETE", "/sensor/" + ids.get("sensor"), null, 204);
        for (String resource : new String[]{"sensor", "leiturasensor", "pontomonitorado", "alerta"})
            request("GET", "/" + resource + "/" + ids.get(resource), null, 404);
        request("GET", "/endereco/" + ids.get("endereco"), null, 200);
    }

    @Test
    void deletingAddressCascadesToShelterPointAndAlertsButPreservesSensor() throws Exception {
        var ids = fixture();
        request("DELETE", "/endereco/" + ids.get("endereco"), null, 204);
        for (String resource : new String[]{"endereco", "abrigo", "pontomonitorado", "alerta"})
            request("GET", "/" + resource + "/" + ids.get(resource), null, 404);
        request("GET", "/sensor/" + ids.get("sensor"), null, 200);
        request("GET", "/leiturasensor/" + ids.get("leiturasensor"), null, 200);
    }

    @Test
    void deletingManagerPreservesShelterAndClearsAssociation() throws Exception {
        var ids = fixture();
        request("DELETE", "/usuario/" + ids.get("usuario"), null, 204);
        assertTrue(request("GET", "/abrigo/" + ids.get("abrigo"), null, 200).get("usuarioId").isNull());
    }
}
