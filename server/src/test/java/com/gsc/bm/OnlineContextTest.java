package com.gsc.bm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.conf.DevelopmentAccounts;
import com.gsc.bm.repo.external.UserCredentialsRecord;
import com.gsc.bm.repo.external.UserCredentialsRepository;
import com.gsc.bm.repo.external.WebClientLogRepository;
import com.gsc.bm.service.session.AuthService;
import com.gsc.bm.service.session.LoginThrottle;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

/** DE-1b: a whole server with the profile online, on a temporary database; only the address is the test machine's. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"server.address=127.0.0.1", "app.client-log.max-rows=" + OnlineContextTest.MAX_ROWS})
@ActiveProfiles("online")
@DirtiesContext
@Tag("context")
class OnlineContextTest {
    private static final String ORIGIN = "https://amici.example.invalid";
    static final int MAX_ROWS = 3;
    private static final Path directory = temporary();
    private static WebSocketStompClient client;
    @Autowired ConfigurableApplicationContext context;
    @LocalServerPort int port;
    private static final List<StompSession> SESSIONS = new ArrayList<>();
    /** As SqliteContextSupport: the context may outlive the class, so the file stays under target. */
    private static Path temporary() {
        try {
            return Files.createTempDirectory(Files.createDirectories(Path.of("target", "test-databases")), "online-").toAbsolutePath();
        } catch (IOException e) { throw new IllegalStateException(e); }
    }

    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();

    /** As environment variables: the dynamic properties of Spring Test arrive after the guard of the profile. */
    @BeforeAll
    static void environment() {
        System.setProperty("BM_PUBLIC_ORIGIN", ORIGIN);
        System.setProperty("BM_DATABASE_PATH", directory.resolve("application.sqlite").toString());
    }

    @BeforeEach
    void client() {
        if (client != null) return;
        var scheduler = new org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler();
        scheduler.setDaemon(true);
        scheduler.initialize();
        client = new WebSocketStompClient(new StandardWebSocketClient());
        client.setTaskScheduler(scheduler);
    }

    @AfterAll
    static void stop() {
        System.clearProperty("BM_PUBLIC_ORIGIN");
        System.clearProperty("BM_DATABASE_PATH");
        for (StompSession s : SESSIONS) if (s.isConnected()) s.disconnect();
        if (client != null) client.stop();
    }

    private void account(String name) {
        context.getBean(UserCredentialsRepository.class).createIfAbsent(
                new UserCredentialsRecord(name, null, context.getBean(PasswordEncoder.class).encode("synthetic"), "USER"));
    }

    private HttpResponse<String> send(String method, String path, HttpRequest.BodyPublisher body, String... headers) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api" + path)).method(method, body);
        if (headers.length > 0) request.headers(headers);
        return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private boolean validate(String name, String password) throws Exception {
        var answer = send("POST", "/rest/v1/sign-in/validate", HttpRequest.BodyPublishers.ofString(
                json.createObjectNode().put("username", name).put("password", password).toString()), "Content-Type", "application/json");
        assertEquals(200, answer.statusCode());
        return Boolean.parseBoolean(answer.body());
    }

    private StompSession connect(String name, String password, String origin) throws Exception {
        StompHeaders login = new StompHeaders();
        login.setLogin(name);
        login.setPasscode(password);
        WebSocketHttpHeaders handshake = new WebSocketHttpHeaders();
        handshake.setOrigin(origin);
        StompSession s = client.connect("ws://127.0.0.1:" + port + "/api/ws/v1/websocket", handshake, login, new StompSessionHandlerAdapter() { })
                .get(6, TimeUnit.SECONDS);
        SESSIONS.add(s);
        return s;
    }

    private boolean connects(String name, String password) throws Exception {
        try {
            connect(name, password, ORIGIN).disconnect();
            return true;
        } catch (ExecutionException refused) {
            return false;
        }
    }

    private static BlockingQueue<byte[]> subscribe(StompSession session, String destination) throws Exception {
        BlockingQueue<byte[]> queue = new LinkedBlockingQueue<>();
        StompHeaders headers = new StompHeaders();
        headers.setDestination(destination);
        headers.setReceipt("subscribed-" + UUID.randomUUID());
        CountDownLatch confirmed = new CountDownLatch(1);
        session.subscribe(headers, new StompFrameHandler() {
            @Override public Type getPayloadType(StompHeaders h) { return byte[].class; }
            @Override public void handleFrame(StompHeaders h, Object payload) { queue.add((byte[]) payload); }
        }).addReceiptTask(confirmed::countDown);
        assertTrue(confirmed.await(4, TimeUnit.SECONDS));
        return queue;
    }

    @Test
    void theTrialCareerIsNotListedAndCannotBeOpened() throws Exception {
        account("careers");
        StompSession session = connect("careers", "synthetic", ORIGIN);
        var lists = subscribe(session, "/user/queue/career/list");
        var states = subscribe(session, "/user/queue/career/state");
        session.send("/app/career/list", new byte[0]);
        JsonNode list = json.readTree(Objects.requireNonNull(lists.poll(4, TimeUnit.SECONDS)));
        Set<String> ids = new HashSet<>();
        list.forEach(c -> ids.add(c.get("id").asText()));
        assertFalse(ids.contains("prova"), ids.toString());
        assertTrue(ids.contains("tutorial"), "the list is a real one: " + ids);
        session.send("/app/career/prova/open", new byte[0]);
        assertEquals("non-disponibile", json.readTree(Objects.requireNonNull(states.poll(4, TimeUnit.SECONDS))).at("/errore/codice").asText());
        session.send("/app/career/prova/act", "{\"revision\":1,\"azione\":{\"tipo\":\"entra\",\"nodo\":\"nodo-a\"}}".getBytes(StandardCharsets.UTF_8));
        assertEquals("non-disponibile", json.readTree(Objects.requireNonNull(states.poll(4, TimeUnit.SECONDS))).at("/errore/codice").asText());
        session.send("/app/career/tutorial/open", new byte[0]);
        assertEquals(1, json.readTree(Objects.requireNonNull(states.poll(4, TimeUnit.SECONDS))).path("revision").asInt(), "the others open");
        session.disconnect();
    }

    @Test
    void everyRegistrationRouteIsNotFoundAndTheServiceHasNoOtherCaller() throws Exception {
        String[][] routes = {{"GET", "/users/nobody/available"}, {"GET", "/mail/a@b.example/available"}, {"POST", "/verify"}, {"POST", "/register"},
                {"GET", ""}, {"GET", "/"}, {"POST", "/other"}, {"PUT", "/register"}, {"DELETE", "/register"}, {"PATCH", "/verify"}, {"OPTIONS", "/register"},
                {"GET", "/users/nobody/available/"}};
        for (String[] r : routes) {
            for (String type : List.of("application/json", "text/plain")) {
                var body = r[0].equals("GET") ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString("{\"username\":\"x\"}");
                assertEquals(404, send(r[0], "/rest/v1/sign-up" + r[1], body, "Content-Type", type).statusCode(), r[0] + " " + r[1]);
            }
        }
        // Nobody else holds the service that creates accounts: only the login and the CONNECT, which call getAuthTokenOrFail alone.
        String[] services = context.getBeanNamesForType(AuthService.class);
        assertEquals(1, services.length);
        assertEquals(Set.of("userLogInController", "authChannelInterceptorAdapter"), Set.of(context.getBeanFactory().getDependentBeans(services[0])));
        for (var mapping : context.getBeansOfType(RequestMappingHandlerMapping.class).values())
            mapping.getHandlerMethods().keySet().forEach(route -> assertFalse(route.toString().contains("sign-up"), route.toString()));
        assertTrue(context.getBeansOfType(DevelopmentAccounts.class).isEmpty());
    }

    @Test
    void wrongPasswordsOverRestBlockTheConnect() throws Exception {
        account("throttleRest");
        for (int i = 0; i < LoginThrottle.FREE; i++) assertFalse(validate("throttleRest", "wrong"));
        assertFalse(connects("throttleRest", "synthetic"), "the CONNECT shares the wait");
        assertFalse(validate("throttleRest", "synthetic"));
    }

    @Test
    void wrongPasswordsOverConnectBlockTheRest() throws Exception {
        account("throttleStomp");
        for (int i = 0; i < LoginThrottle.FREE; i++) assertFalse(connects("throttleStomp", "wrong"));
        assertFalse(validate("throttleStomp", "synthetic"), "the REST shares the wait");
        assertFalse(connects("throttleStomp", "synthetic"));
        long deadline = System.nanoTime() + LoginThrottle.FIRST_WAIT.plusSeconds(5).toNanos();
        boolean in = false;
        while (!in && System.nanoTime() < deadline) { Thread.sleep(250); in = validate("throttleStomp", "synthetic"); }
        assertTrue(in, "after the wait");
        assertTrue(connects("throttleStomp", "synthetic"));
    }

    @Test
    void aLoginWithTyposIsNotBlockedAndClearsTheCount() throws Exception {
        account("throttleTypos");
        for (int round = 0; round < 3; round++) {
            for (int i = 0; i < 2; i++) assertFalse(validate("throttleTypos", "typo"));
            assertTrue(validate("throttleTypos", "synthetic"));
            assertTrue(connects("throttleTypos", "synthetic"));
            // The server forgets the session when it has handled the disconnection.
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (context.getBean(com.gsc.bm.service.session.ConnectionsService.class).getAllConnectedUsers().contains("throttleTypos")
                    && System.nanoTime() < deadline) Thread.sleep(20);
        }
    }

    @Test
    void onlyThePublicOriginConnects() throws Exception {
        account("origins");
        for (String foreign : List.of("https://evil.example", "http://amici.example.invalid", "http://localhost:4200", "null"))
            assertThrows(ExecutionException.class, () -> connect("origins", "synthetic", foreign), foreign);
        assertTrue(connects("origins", "synthetic"));
        assertEquals(403, send("GET", "/ws/v1/info", HttpRequest.BodyPublishers.noBody(), "Origin", "https://evil.example").statusCode());
        assertEquals(200, send("GET", "/ws/v1/info", HttpRequest.BodyPublishers.noBody(), "Origin", ORIGIN).statusCode());
    }

    @Test
    void theForwardedHeadersOfTheProxyAreRead() throws Exception {
        // An origin equal to the forwarded address is the server's own; the same one without the headers is foreign.
        String own = "https://proxy.example.invalid";
        assertEquals(403, send("GET", "/ws/v1/info", HttpRequest.BodyPublishers.noBody(), "Origin", own).statusCode());
        assertEquals(200, send("GET", "/ws/v1/info", HttpRequest.BodyPublishers.noBody(), "Origin", own, "X-Forwarded-For", "203.0.113.7",
                "X-Forwarded-Proto", "https", "X-Forwarded-Host", "proxy.example.invalid").statusCode());
    }

    @Test
    void theOtherRoutesStayClosedAndThereIsNoAdministrator() throws Exception {
        String basic = "Basic " + Base64.getEncoder().encodeToString("admin:admin".getBytes(StandardCharsets.UTF_8));
        for (String path : List.of("/rest/v1/logs/client/web/qty", "/rest/v1/logs/client/web/drain", "/rest/v1/logs/back/games/qty",
                "/rest/v1/logs/back/games/open", "/rest/v1/other", "/", "/actuator")) {
            assertEquals(401, send("GET", path, HttpRequest.BodyPublishers.noBody()).statusCode(), path);
            assertEquals(401, send("GET", path, HttpRequest.BodyPublishers.noBody(), "Authorization", basic).statusCode(), path);
        }
        assertEquals(401, send("DELETE", "/rest/v1/logs/client/web/delete", HttpRequest.BodyPublishers.noBody()).statusCode());
    }

    private int log(byte[] body) throws Exception {
        return send("POST", "/rest/v1/logs/client/web/", HttpRequest.BodyPublishers.ofByteArray(body), "Content-Type", "application/json").statusCode();
    }

    private static byte[] report(String timestamp, int bytes) {
        String head = "{\"timestamp\":\"" + timestamp + "\",\"additional\":[\"client-web\"],\"message\":\"", tail = "\"}";
        return (head + "x".repeat(bytes - head.length() - tail.length()) + tail).getBytes(StandardCharsets.US_ASCII);
    }

    @Test
    void clientLogsAreLimitedInSizeAndRows() throws Exception {
        WebClientLogRepository rows = context.getBean(WebClientLogRepository.class);
        assertEquals(0, rows.count());
        assertEquals(200, log(report("a", 2048)), "the limit itself");
        assertEquals(413, log(report("b", 2049)));
        assertEquals(413, log(report("b", 500_000)));
        // Chunked: no Content-Length to look at.
        var chunked = send("POST", "/rest/v1/logs/client/web/", HttpRequest.BodyPublishers.ofInputStream(() -> new ByteArrayInputStream(report("b", 5000))),
                "Content-Type", "application/json");
        assertEquals(413, chunked.statusCode());
        // A small JSON followed by spaces is still too long, and an endless body is cut at the limit.
        assertEquals(413, log((new String(report("b", 200), StandardCharsets.US_ASCII) + " ".repeat(3000)).getBytes(StandardCharsets.US_ASCII)));
        try (Socket socket = new Socket("127.0.0.1", port)) {
            socket.setSoTimeout(5000);
            OutputStream o = socket.getOutputStream();
            o.write(("POST /api/rest/v1/logs/client/web/ HTTP/1.1\r\nHost: 127.0.0.1\r\nContent-Type: application/json\r\nTransfer-Encoding: chunked\r\n\r\n"
                    + "1000\r\n" + " ".repeat(4096) + "\r\n").getBytes(StandardCharsets.US_ASCII));
            o.flush();
            byte[] answer = new byte[12];
            assertEquals(12, socket.getInputStream().readNBytes(answer, 0, 12));
            assertEquals("HTTP/1.1 413", new String(answer, StandardCharsets.US_ASCII), "answered before the body ends");
        }
        assertEquals(1, rows.count(), "nothing refused is stored");
        assertEquals(400, log("{bad".getBytes(StandardCharsets.US_ASCII)));
        assertEquals(415, send("POST", "/rest/v1/logs/client/web/", HttpRequest.BodyPublishers.ofString("x"), "Content-Type", "text/plain").statusCode());

        for (int i = 1; i < MAX_ROWS; i++) assertEquals(200, log(report("row" + i, 200)));
        assertEquals(507, log(report("over", 200)));
        assertEquals(MAX_ROWS, rows.count());
        assertEquals(200, log(report("row1", 300)), "a row that is there is still replaced, as before");
        assertEquals(MAX_ROWS, rows.count());
        assertTrue(rows.findAll().stream().anyMatch(r -> r.getTimestamp().equals("row1") && r.getAdditional().equals("client-web")
                && r.getMessage().length() > 200));
    }

    @Test
    void aRefusedStartTouchesNoDatabase() {
        Path never = directory.resolve("never").resolve("application.sqlite");
        for (String[] args : new String[][]{{"--spring.profiles.active=online,local", "--BM_PUBLIC_ORIGIN=" + ORIGIN}, {"--spring.profiles.active=online", "--BM_PUBLIC_ORIGIN= "},
                {"--spring.profiles.active=online", "--BM_PUBLIC_ORIGIN=*"}}) {
            List<String> all = new ArrayList<>(List.of(args));
            all.addAll(List.of("--server.port=0", "--server.address=127.0.0.1", "--BM_DATABASE_PATH=" + never));
            assertThrows(IllegalStateException.class, () -> new SpringApplicationBuilder(BmServerApplication.class).run(all.toArray(new String[0])).close());
            assertFalse(Files.exists(never.getParent()));
        }
    }
}
