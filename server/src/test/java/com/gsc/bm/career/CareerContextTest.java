package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gsc.bm.BmServerApplication;
import com.gsc.bm.career.engine.Motore;
import com.gsc.bm.repo.external.UserCredentialsRecord;
import com.gsc.bm.repo.external.UserCredentialsRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static com.gsc.bm.career.CareerTestSupport.JSON;
import static com.gsc.bm.career.CareerTestSupport.json;
import static com.gsc.bm.career.CareerTestSupport.statoJson;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * CA-0f, F2: the trial career over the real endpoints, up to a finale, move by move as its first trace; the outcomes of the matches are
 * injected through the service, which no endpoint reaches. The server is restarted on the same database in the middle and at the end.
 */
@Tag("context")
class CareerContextTest {

    @TempDir Path directory;

    /** A server on the test's database, and an account's connection to it. */
    private final class Server implements AutoCloseable {
        private final ConfigurableApplicationContext context;
        private final WebSocketStompClient client;
        private final List<StompSession> sessions = new ArrayList<>();

        Server(String... more) {
            List<String> args = new ArrayList<>(List.of("--server.port=0", "--app.database.path=" + directory.resolve("application.sqlite")));
            args.addAll(List.of(more));
            context = new SpringApplicationBuilder(BmServerApplication.class).profiles("test").run(args.toArray(new String[0]));
            var users = context.getBean(UserCredentialsRepository.class);
            for (String name : List.of("careerAlice", "careerBob"))
                users.createIfAbsent(new UserCredentialsRecord(name, null, context.getBean(PasswordEncoder.class).encode("synthetic"), "USER"));
            var container = javax.websocket.ContainerProvider.getWebSocketContainer();
            container.setDefaultMaxTextMessageBufferSize(1024 * 1024);
            client = new WebSocketStompClient(new StandardWebSocketClient(container));
            var scheduler = new org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler();
            scheduler.setDaemon(true);
            scheduler.initialize();
            client.setTaskScheduler(scheduler);
        }

        CareerService careers() { return context.getBean(CareerService.class); }

        Player player(String name) throws Exception {
            StompHeaders login = new StompHeaders();
            login.setLogin(name);
            login.setPasscode("synthetic");
            StompSession s = client.connect("ws://127.0.0.1:" + context.getEnvironment().getProperty("local.server.port") + "/api/ws/v1/websocket",
                    (WebSocketHttpHeaders) null, login, new StompSessionHandlerAdapter() { }).get(4, TimeUnit.SECONDS);
            sessions.add(s);
            return new Player(s);
        }

        @Override
        public void close() {
            for (StompSession s : sessions) if (s.isConnected()) s.disconnect();
            client.stop();
            context.close();
        }
    }

    private static final class Player {
        private final StompSession session;
        private final BlockingQueue<byte[]> lists = new LinkedBlockingQueue<>(), states = new LinkedBlockingQueue<>();

        Player(StompSession session) throws Exception {
            this.session = session;
            subscribe("/user/queue/career/list", lists);
            subscribe("/user/queue/career/state", states);
        }

        private void subscribe(String destination, BlockingQueue<byte[]> queue) throws Exception {
            StompHeaders headers = new StompHeaders();
            headers.setDestination(destination);
            headers.setReceipt("subscribed-" + java.util.UUID.randomUUID());
            var confirmed = new CountDownLatch(1);
            session.subscribe(headers, new StompFrameHandler() {
                public Type getPayloadType(StompHeaders h) { return byte[].class; }
                public void handleFrame(StompHeaders h, Object payload) { queue.add((byte[]) payload); }
            }).addReceiptTask(confirmed::countDown);
            assertTrue(confirmed.await(4, TimeUnit.SECONDS), "Subscription not confirmed: " + destination);
        }

        private static JsonNode answer(BlockingQueue<byte[]> queue) throws Exception {
            byte[] message = queue.poll(4, TimeUnit.SECONDS);
            assertNotNull(message, "no answer");
            return JSON.readTree(message);
        }

        JsonNode list() throws Exception {
            session.send("/app/career/list", new byte[0]);
            return answer(lists);
        }

        JsonNode open(String id) throws Exception {
            session.send("/app/career/" + id + "/open", new byte[0]);
            return answer(states);
        }

        JsonNode raw(String id, String body) throws Exception {
            session.send("/app/career/" + id + "/act", body.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return answer(states);
        }

        JsonNode act(String id, int revision, JsonNode azione) throws Exception {
            ObjectNode request = JSON.createObjectNode().put("revision", revision);
            request.set("azione", azione);
            return raw(id, request.toString());
        }
    }

    private static String code(JsonNode answer) { return answer.path("errore").path("codice").asText(); }

    @Test
    void theTrialCareerIsPlayedToAFinaleAndFoundAgainAfterARestart() throws Exception {
        JsonNode moves = JSON.readTree(CareerTestSupport.risorse("classpath*:career-traces/prova.json").get("prova.json"))
                .get("casi").get(0).get("mosse");
        int half = moves.size() / 2, revision;
        JsonNode state;
        try (Server server = new Server()) {
            Player alice = server.player("careerAlice");
            JsonNode opened = alice.open("prova");
            assertEquals(1, opened.get("revision").asInt());
            assertEquals(statoJson(moves.get(0).get("stato")), statoJson(opened.get("stato")), "the first open is the trace's «nuovoGiro»");
            revision = play(server, alice, moves, 1, half, 1);
            state = alice.open("prova").get("stato");
        }
        try (Server server = new Server()) {
            Player alice = server.player("careerAlice");
            JsonNode opened = alice.open("prova");
            assertEquals(revision, opened.get("revision").asInt());
            assertEquals(state, opened.get("stato"), "mid-run, after the restart");
            assertEquals(JSON.createArrayNode(), opened.get("eventi"));
            revision = play(server, alice, moves, half, moves.size(), revision);
            state = alice.open("prova").get("stato");
            assertEquals("grappino-e-tornato", state.get("giro").get("finale").asText());
            // The run is of the account that is connected, whatever the body says.
            Player bob = server.player("careerBob");
            assertEquals(1, bob.open("prova").get("revision").asInt());
            JsonNode own = bob.raw("prova", "{\"revision\":1,\"username\":\"careerAlice\",\"azione\":{\"tipo\":\"entra\",\"nodo\":\"nodo-a\"}}");
            assertEquals(List.of(2, "nodo-a"), List.of(own.get("revision").asInt(), own.get("stato").get("giro").get("nodo").asText()));
            assertEquals(state, alice.open("prova").get("stato"));
        }
        try (Server server = new Server()) {
            JsonNode opened = server.player("careerAlice").open("prova");
            assertEquals(revision, opened.get("revision").asInt());
            assertEquals(state, opened.get("stato"), "the finale, after the restart");
        }
    }

    /** Plays the moves of the trace: the outcomes through the service, everything else over the wire. Returns the revision. */
    private static int play(Server server, Player player, JsonNode moves, int from, int to, int revision) throws Exception {
        for (int i = from; i < to; i++) {
            JsonNode m = moves.get(i), azione = m.get("azione");
            String where = "mossa " + (i + 1) + " " + azione, tipo = azione.get("tipo").asText();
            boolean refused = m.path("rifiutata").asBoolean(false);
            JsonNode answer;
            if (tipo.equals("vinci") || tipo.equals("perdi")) {
                // The client cannot say it, whether or not there is a match.
                assertEquals("richiesta", code(player.act("prova", revision, azione)), where);
                final int now = revision;
                if (refused) {
                    assertEquals(CareerException.Codice.RIFIUTATA, assertThrows(CareerException.class,
                            () -> server.careers().esito("careerAlice", "prova", now, tipo.equals("vinci"))).codice, where);
                    continue;
                }
                answer = JSON.valueToTree(server.careers().esito("careerAlice", "prova", now, tipo.equals("vinci")));
            } else answer = player.act("prova", revision, azione);
            if (refused) {
                assertEquals("rifiutata", code(answer), where);
                continue;
            }
            assertEquals(revision + 1, answer.path("revision").asInt(), where + ": " + answer);
            assertEquals(statoJson(m.get("stato")), statoJson(answer.get("stato")), where);
            assertEquals(m.get("eventi"), answer.get("eventi"), where);
            assertEquals("conflitto", code(player.act("prova", revision, azione)), where + ": doubled");
            revision++;
        }
        JsonNode opened = player.open("prova");
        assertEquals(revision, opened.get("revision").asInt(), "the refused and doubled requests saved nothing");
        return revision;
    }

    @Test
    void theTrialCareerIsHiddenAndRefusedWithThePropertyOffAndBadRequestsAreAnswered() throws Exception {
        try (Server server = new Server("--app.careers.prova-visible=false")) {
            Player alice = server.player("careerAlice");
            JsonNode list = alice.list();
            assertEquals(2, list.size());
            for (JsonNode c : list) {
                List<String> fields = new ArrayList<>();
                c.fieldNames().forEachRemaining(fields::add);
                assertEquals(List.of("id", "titolo", "versione"), fields);
                assertTrue(List.of("principale", "tutorial").contains(c.get("id").asText()), c.toString());
            }
            for (String id : List.of("prova", "nessuna")) {
                assertEquals("non-disponibile", code(alice.open(id)));
                assertEquals("non-disponibile", code(alice.act(id, 1, json("{'tipo':'entra','nodo':'nodo-a'}"))));
            }
            JsonNode refused = alice.act("tutorial", 1, json("{'tipo':'avanti'}"));
            assertEquals("tutorial", refused.get("carriera").asText());
            assertEquals("non-aperta", code(refused));
            assertEquals(1, alice.open("tutorial").get("revision").asInt());
            for (String body : List.of("", "x", "null", "[]", "{}", "{\"revision\":\"1\"}", "{\"revision\":1}", "{\"revision\":1,\"azione\":\"avanti\"}"))
                assertEquals("richiesta", code(alice.raw("tutorial", body)), body);
            assertEquals(1, alice.open("tutorial").get("revision").asInt());
        }
        try (Server server = new Server()) {
            JsonNode list = server.player("careerAlice").list();
            assertEquals(3, list.size());
            assertEquals("prova", list.get(1).get("id").asText());
        }
    }
}
