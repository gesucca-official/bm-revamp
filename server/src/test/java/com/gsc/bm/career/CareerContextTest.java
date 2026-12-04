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

        /** F3: the state the server sends by itself when a match of the career ends. */
        JsonNode pushed() throws Exception {
            byte[] message = states.poll(20, TimeUnit.SECONDS);
            assertNotNull(message, "no state after the match");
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
            // F5: the trial career gives no reward, so no fact, not even its unlock (DC28 (2)).
            assertEquals(List.of(), server.context.getBean(CareerFactRepository.class).all("careerAlice"));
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

    /** F3: from a new run to the first match of the trace, over the wire. Returns the revision. */
    private static int toFirstMatch(Player player, JsonNode moves, int revision) throws Exception {
        for (int i = 1; i < moves.size(); i++) {
            JsonNode m = moves.get(i), azione = m.get("azione");
            if (m.path("rifiutata").asBoolean(false)) continue;
            String tipo = azione.get("tipo").asText();
            if (tipo.equals("vinci") || tipo.equals("perdi")) return revision;
            JsonNode answer = player.act("prova", revision, azione);
            assertEquals(revision + 1, answer.path("revision").asInt(), "mossa " + (i + 1) + ": " + answer);
            revision++;
        }
        throw new AssertionError("no match in the trace");
    }

    /** F3: the human plays as a Normale would, on a copy of the match, through the session service (the match channels are docs/api.md's). */
    private static void playHuman(Server server, String user, String gameId, int rounds) {
        var sessions = server.context.getBean(com.gsc.bm.service.session.GameSessionService.class);
        var players = server.context.getBean(com.gsc.bm.service.factories.PlayerFactoryServiceImpl.class);
        var policy = players.policies().policyFor(com.gsc.bm.model.game.bot.ComLevel.NORMALE,
                sessions.snapshotGame(gameId).getPlayers().get(user).getCharacter().getBindingName());
        var random = new java.util.Random(11);
        for (int i = 0; i < rounds; i++) {
            var snapshot = sessions.snapshotGame(gameId);
            if (snapshot.isOver() || snapshot.isEliminated(user)) return;
            var view = com.gsc.bm.model.game.bot.BotView.of(snapshot, user);
            var legal = view.legalMoves();
            var l = policy.choose(view, legal, random);
            var choices = new java.util.EnumMap<com.gsc.bm.model.game.Move.AdditionalAction, String>(com.gsc.bm.model.game.Move.AdditionalAction.class);
            if (l.getDiscard() != null) choices.put(com.gsc.bm.model.game.Move.AdditionalAction.DISCARD_ONE, l.getDiscard());
            if (l.getItem() != null) choices.put(com.gsc.bm.model.game.Move.AdditionalAction.TARGET_ITEM, l.getItem());
            var move = new com.gsc.bm.model.game.Move(l.getCard().getName(), user, l.getTargetId(), gameId, choices);
            if (l.getSearch() != null) move.setSearchChoice(l.getSearch());
            sessions.submitMoveToGame(move, () -> { });
        }
    }

    /**
     * CA-0f, F3 (DC12, E12): «Gioca» over the wire creates a real match; played to the end, the server reads the outcome, moves the run on
     * the right side and sends the new state. A restart in the middle of a match gives no outcome and counts no attempt.
     */
    @Test
    void aMatchOfTheTrialCareerIsPlayedOnTheServerAndARestartGivesNoOutcome() throws Exception {
        JsonNode moves = JSON.readTree(CareerTestSupport.risorse("classpath*:career-traces/prova.json").get("prova.json"))
                .get("casi").get(0).get("mosse");
        int bobRevision;
        try (Server server = new Server()) {
            Player alice = server.player("careerAlice");
            JsonNode list = alice.list();
            assertEquals(List.of(false, true, true), List.of(list.get(0).get("giocabile").asBoolean(), list.get(1).get("giocabile").asBoolean(),
                    list.get(2).get("giocabile").asBoolean()));
            assertTrue(list.get(0).get("motivo").asText().contains("duccio, sergio"), list.toString());
            int revision = toFirstMatch(alice, moves, alice.open("prova").get("revision").asInt());
            JsonNode started = alice.act("prova", revision, json("{'tipo':'gioca'}"));
            assertEquals(revision + 1, started.get("revision").asInt(), started.toString());
            JsonNode partita = started.get("partita");
            assertEquals(List.of(true, 1, "career1vCom", "NORMALE", "mara", "starter-mara"), List.of(partita.get("inCorso").asBoolean(),
                    partita.get("tentativo").asInt(), partita.get("modo").asText(), partita.get("livello").asText(), partita.get("alleato").asText(),
                    partita.get("mazzo").asText()));
            String id = partita.get("gameId").asText();
            assertEquals("in-partita", code(alice.act("prova", revision + 1, json("{'tipo':'avanti'}"))));
            assertEquals("in-partita", code(alice.act("prova", revision + 1, json("{'tipo':'gioca'}"))));
            // The client never says the outcome: during the match even «vinci» is in-partita, as docs/api.md says (CA-0f F3, question 4).
            assertEquals("in-partita", code(alice.act("prova", revision + 1, json("{'tipo':'vinci'}"))));

            playHuman(server, "careerAlice", id, 400);
            JsonNode ended = alice.pushed();
            assertEquals(revision + 2, ended.get("revision").asInt(), ended.toString());
            JsonNode outcome = ended.get("partita");
            assertEquals(id, outcome.get("gameId").asText());
            assertEquals(false, outcome.get("inCorso").asBoolean());
            String esito = outcome.get("esito").asText();
            assertTrue(List.of("vittoria", "sconfitta", "pareggio").contains(esito), esito);
            assertEquals(outcome.get("turni").asInt() >= 3, outcome.get("valida").asBoolean());
            JsonNode giro = ended.get("stato").get("giro");
            if (esito.equals("vittoria")) assertTrue(giro.get("vinti").toString().contains("nodo-b"), giro.toString());
            else assertTrue(giro.get("sconfitta").asBoolean(), giro.toString());
            System.out.println("CA-0f F3 scenario: match " + id + " " + esito + ", " + outcome.get("turni").asInt() + " player turns, valida "
                    + outcome.get("valida").asBoolean() + ", revision " + ended.get("revision").asInt());
            JsonNode reopened = alice.open("prova");
            assertEquals(List.of(ended.get("revision"), ended.get("stato"), ended.get("partita")),
                    List.of(reopened.get("revision"), reopened.get("stato"), reopened.get("partita")), "the same state, read again");
            server.context.getBean(com.gsc.bm.service.session.GameSessionService.class).leaveGame(id, "careerAlice");

            // Bob starts the same match and the server stops after his first turn.
            Player bob = server.player("careerBob");
            bobRevision = toFirstMatch(bob, moves, bob.open("prova").get("revision").asInt());
            JsonNode bobs = bob.act("prova", bobRevision, json("{'tipo':'gioca'}"));
            bobRevision++;
            assertEquals(bobRevision, bobs.get("revision").asInt(), bobs.toString());
            playHuman(server, "careerBob", bobs.get("partita").get("gameId").asText(), 1);
        }
        try (Server server = new Server()) {
            Player bob = server.player("careerBob");
            JsonNode after = bob.open("prova");
            assertEquals(bobRevision, after.get("revision").asInt(), "the restart did not move the run");
            assertEquals(List.of("riavvio", false, "riavvio server"), List.of(after.get("partita").get("esito").asText(),
                    after.get("partita").get("valida").asBoolean(), after.get("partita").get("motivo").asText()));
            JsonNode again = bob.act("prova", bobRevision, json("{'tipo':'gioca'}"));
            assertEquals(1, again.get("partita").get("tentativo").asInt(), "the interrupted match is not an attempt");
            System.out.println("CA-0f F3 scenario: restart closed bob's match as riavvio at revision " + bobRevision + "; the next is attempt 1");
        }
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
                assertTrue(List.of("principale", "tutorial").contains(c.get("id").asText()), c.toString());
                // F3 (DC17 (5)): whether it can be played, and why not when it cannot.
                boolean principale = c.get("id").asText().equals("principale");
                assertEquals(principale ? List.of("id", "titolo", "versione", "giocabile", "motivo") : List.of("id", "titolo", "versione", "giocabile"),
                        fields);
                assertEquals(!principale, c.get("giocabile").asBoolean(), c.toString());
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
