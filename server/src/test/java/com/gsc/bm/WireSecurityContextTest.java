package com.gsc.bm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.model.cards.base.SetBaseIds;
import com.gsc.bm.model.game.Game;
import com.gsc.bm.model.game.Player;
import com.gsc.bm.repo.external.UserCredentialsRecord;
import com.gsc.bm.repo.external.UserCredentialsRepository;
import com.gsc.bm.service.account.UserAccountService;
import com.gsc.bm.service.factories.CardFactoryService;
import com.gsc.bm.service.factories.DeckFactoryService;
import com.gsc.bm.service.factories.GameFactoryService;
import com.gsc.bm.service.session.GameSessionService;
import com.gsc.bm.service.session.QueueService;
import com.gsc.bm.service.session.model.QueuedPlayer;
import com.gsc.bm.service.view.ViewExtractorService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.annotation.support.SimpAnnotationMethodMessageHandler;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

import static com.gsc.bm.model.cards.base.SetBaseIds.GARGANTUAN_IMPACT_ON_YOU;
import static com.gsc.bm.service.session.QueueService.GameQueue.Q_1V1;
import static com.gsc.bm.service.session.QueueService.GameQueue.Q_FFA;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * QI-3a: the wire security of QI-1 (QI-R20, QI-R21, QI-R22), each defect first proven on the starting code
 * ({@code docs/reports/qi/qi-3a.md}).
 * <ul>
 * <li>QI-R20: a frame with a command a client does not send (here {@code MESSAGE}) must not reach the {@code @MessageMapping}
 * handlers; behind the inbound check, the handlers act only for the account of the connection.</li>
 * <li>QI-R21: computers join the FFA queue and the queue starts only by a human waiting in it; never a match of computers alone.</li>
 * <li>QI-R22: when the match of a full or started queue cannot be created, the players still available wait in the queue again.</li>
 * </ul>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Tag("context")
class WireSecurityContextTest extends SqliteContextSupport {
    private static final String PASSWORD = "synthetic";

    @LocalServerPort int port;
    @Autowired UserCredentialsRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired GameSessionService games;
    @Autowired QueueService queues;
    @Autowired CardFactoryService cards;
    @Autowired DeckFactoryService decks;
    @Autowired ObjectMapper mapper;
    @Autowired SimpAnnotationMethodMessageHandler handlers;
    @SpyBean GameFactoryService gameFactory;
    @SpyBean UserAccountService accounts;
    @SpyBean ViewExtractorService views;

    // ---------------------------------------------------------------- QI-R20: commands a client does not send

    @Test
    void aForgedMessageFrameCannotReadTheHandOfTheOpponent() throws Exception {
        user("rawAlice"); user("rawBob");
        Game game = new Game(List.of(player("rawAlice"), player("rawBob")), "raw-fixture", false);
        String id = games.newGame(game);
        try (Raw bob = new Raw("rawBob")) {
            bob.subscribe("/user/queue/game/" + id + "/view");
            // Control: his own view comes on the subscription, with his hand and only the size of the other one.
            bob.frame("SEND", Map.of("destination", "/app/game/" + id + "/rawBob/view"), "");
            JsonNode own = mapper.readTree(body(bob.await(f -> f.startsWith("MESSAGE\n"), 4000)));
            assertTrue(own.path("players").path("rawBob").path("cardsInHand").isArray());
            assertTrue(own.path("players").path("rawAlice").path("cardsInHand").isInt());
            bob.frame("MESSAGE", Map.of("destination", "/app/game/" + id + "/rawAlice/view",
                    "subscription", "forged", "message-id", "forged-1"), "");
            String leak = bob.await(f -> f.startsWith("MESSAGE\n"), 1500);
            assertNull(leak, () -> "a MESSAGE frame reached the handler and returned the hand of rawAlice: " + body(leak));
            assertNotNull(bob.seen("ERROR\n"), "the forged frame is refused with an ERROR frame: " + bob.log);
        } finally {
            quietly(() -> games.leaveGame(id, "rawAlice"));
            quietly(() -> games.leaveGame(id, "rawBob"));
        }
    }

    @Test
    void noForeignCommandQueuesSomeoneElse() throws Exception {
        QueuedPlayer victim = new QueuedPlayer("rawVictim", true);
        int n = 0;
        try {
            for (String command : List.of("MESSAGE", "ACK", "NACK", "BEGIN", "COMMIT", "ABORT", "RECEIPT", "CONNECTED", "ERROR", "STOMP")) {
                String intruder = "rawIntruder" + n++;
                user(intruder);
                try (Raw raw = new Raw(intruder)) {
                    raw.frame(command, Map.of("destination", "/app/game/quick/1v1/join", "subscription", "forged",
                            "message-id", "forged-" + n, "transaction", "t-" + n, "id", "a-" + n), "rawVictim");
                    raw.await(f -> f.startsWith("ERROR\n"), 1000);
                    boolean queued = eventually(() -> queues.getUsersInQueue(Q_1V1).contains(victim), 300);
                    assertFalse(queued, command + " frame reached /app/game/quick/1v1/join and queued rawVictim");
                    assertNotNull(raw.seen("ERROR\n"), command + " is refused with an ERROR frame: " + raw.log);
                }
            }
        } finally {
            queues.leaveAllQueues(victim);
        }
    }

    @Test
    void behindTheInboundCheckTheHandlersActOnlyForTheConnectedAccount() throws Exception {
        user("deepIntruder"); user("deepVictim");
        Principal intruder = new UsernamePasswordAuthenticationToken("deepIntruder", null, List.of());
        Game game = new Game(List.of(player("deepVictim"), player("deepIntruder")), "deep-fixture", false);
        String id = games.newGame(game);
        try {
            // Control: a command for the account of the connection reaches the handler this way.
            dispatch(intruder, "/app/user/deepIntruder/account", "");
            verify(accounts).loadUserAccountInfo("deepIntruder");
            dispatch(intruder, "/app/user/deepVictim/account", "");
            dispatch(intruder, "/app/user/deepVictim/deck", "{}");
            dispatch(intruder, "/app/user/deepVictim/deck/delete", "{}");
            verify(accounts, never()).loadUserAccountInfo("deepVictim");
            verify(accounts, never()).addUserDeck(eq("deepVictim"), any());
            verify(accounts, never()).deleteUserDeck(eq("deepVictim"), any());
            clearInvocations(views);
            dispatch(intruder, "/app/game/" + id + "/deepVictim/view", "");
            verify(views, never()).extractViewFor(any(), eq("deepVictim"));
            dispatch(intruder, "/app/game/" + id + "/deepVictim/leave", "");
            assertFalse(game.isEliminated("deepVictim"), "deepVictim made to leave by another account");
            quietly(() -> games.leaveGame(id, "deepVictim")); // from here deepVictim is free to be queued or matched
            QueuedPlayer victim = new QueuedPlayer("deepVictim", true);
            dispatch(intruder, "/app/game/quick/1v1/join", "deepVictim");
            assertFalse(queues.getUsersInQueue(Q_1V1).contains(victim), "deepVictim queued for 1v1");
            queues.leaveAllQueues(victim);
            dispatch(intruder, "/app/game/quick/ffa/join", "deepVictim");
            assertFalse(queues.getUsersInQueue(Q_FFA).contains(victim), "deepVictim queued for FFA");
            queues.leaveAllQueues(victim);
            dispatch(intruder, "/app/game/quick/1vCom/join", "deepVictim");
            dispatch(intruder, "/app/game/open/1vCom/join/deepVictim/deck-1", "");
            verify(gameFactory, never()).craftQuick1vComGame(eq("deepVictim"), any(), any());
            verify(gameFactory, never()).craftOpen1vComGame(eq("deepVictim"), any(), any());
        } finally {
            queues.leaveAllQueues(new QueuedPlayer("deepVictim", true));
            quietly(() -> games.logout("deepVictim"));
            quietly(() -> games.leaveGame(id, "deepIntruder"));
        }
    }

    // ---------------------------------------------------------------- QI-R21: computers and «start» of the FFA queue

    @Test
    void computersAndStartOfTheFfaQueueComeOnlyFromAHumanWaitingInIt() throws Exception {
        user("ffaStranger"); user("ffaAlice");
        WebSocketStompClient client = newClient();
        StompSession stranger = null, alice = null;
        QueuedPlayer queuedAlice = new QueuedPlayer("ffaAlice", true);
        String started = null;
        try {
            stranger = connect(client, "ffaStranger");
            stranger.send("/app/game/quick/ffa/join/com", new byte[0]);
            stranger.send("/app/game/quick/ffa/join/com", new byte[0]);
            stranger.send("/app/game/quick/ffa/start", new byte[0]);
            verify(gameFactory, after(1000).never()).craftQuickMultiPlayerGame(any(), any());
            assertEquals(List.of(), queues.getUsersInQueue(Q_FFA), "computers queued without a human");

            alice = connect(client, "ffaAlice");
            BlockingQueue<byte[]> ready = new LinkedBlockingQueue<>();
            subscribeConfirmed(alice, "/user/queue/game/quick/ffa/ready", collect(ready));
            alice.send("/app/game/quick/ffa/join", bytes("ffaAlice"));
            assertTrue(eventually(() -> queues.getUsersInQueue(Q_FFA).contains(queuedAlice), 4000));
            alice.send("/app/game/quick/ffa/join/com", new byte[0]);
            assertTrue(eventually(() -> queues.getUsersInQueue(Q_FFA).size() == 2, 4000), "ffaAlice adds a computer");
            for (int i = 0; i < 3; i++) stranger.send("/app/game/quick/ffa/join/com", new byte[0]);
            stranger.send("/app/game/quick/ffa/start", new byte[0]);
            verify(gameFactory, after(1000).never()).craftQuickMultiPlayerGame(any(), any());
            assertEquals(2, queues.getUsersInQueue(Q_FFA).size(), "the queue of ffaAlice changed by another account");

            alice.send("/app/game/quick/ffa/start", new byte[0]);
            byte[] game = ready.poll(4, TimeUnit.SECONDS);
            assertNotNull(game, "ffaAlice starts her own queue");
            started = new String(game, StandardCharsets.UTF_8);
            assertEquals(2, games.getGame(started).getPlayers().size());
            assertEquals(List.of(), queues.getUsersInQueue(Q_FFA));
        } finally {
            close(stranger); close(alice); client.stop();
            queues.leaveAllQueues(queuedAlice);
            if (started != null) { String g = started; quietly(() -> games.leaveGame(g, "ffaAlice")); }
        }
    }

    // ---------------------------------------------------------------- QI-R22: a failed creation gives the queue back

    @Test
    void aFailedFfaStartPutsTheAvailablePlayersBackInTheQueue() throws Exception {
        user("r22Alice"); user("r22Bob");
        WebSocketStompClient client = newClient();
        StompSession alice = null, bob = null;
        QueuedPlayer queuedAlice = new QueuedPlayer("r22Alice", true), queuedBob = new QueuedPlayer("r22Bob", true);
        String busy = null;
        try {
            alice = connect(client, "r22Alice");
            bob = connect(client, "r22Bob");
            alice.send("/app/game/quick/ffa/join", bytes("r22Alice"));
            assertTrue(eventually(() -> queues.getUsersInQueue(Q_FFA).contains(queuedAlice), 4000));
            // While waiting, r22Alice enters a match by another way (on the starting code, a career match): she is busy.
            busy = games.newGame(new Game(List.of(player("r22Alice"), player("r22Elsewhere")), "r22-busy", false));
            bob.send("/app/game/quick/ffa/join", bytes("r22Bob"));
            assertTrue(eventually(() -> queues.getUsersInQueue(Q_FFA).contains(queuedBob), 4000));
            bob.send("/app/game/quick/ffa/start", new byte[0]);
            verify(gameFactory, timeout(4000)).craftQuickMultiPlayerGame(any(), eq("quickFFA"));
            assertTrue(eventually(() -> queues.getUsersInQueue(Q_FFA).equals(List.of(queuedBob)), 1000),
                    "r22Bob back in the queue alone, r22Alice (busy) out: " + queues.getUsersInQueue(Q_FFA));
        } finally {
            close(alice); close(bob); client.stop();
            queues.leaveAllQueues(queuedAlice); queues.leaveAllQueues(queuedBob);
            if (busy != null) { String b = busy; quietly(() -> games.leaveGame(b, "r22Alice")); quietly(() -> games.leaveGame(b, "r22Elsewhere")); }
        }
    }

    /** Guard of the QI-R22 fix: a failure with every player available is not the queue's; it is not retried with the same players. */
    @Test
    void aFailureNotDueToABusyPlayerDoesNotRefillTheQueue() throws Exception {
        user("r22Erin");
        WebSocketStompClient client = newClient();
        StompSession erin = null;
        QueuedPlayer queuedErin = new QueuedPlayer("r22Erin", true);
        try {
            erin = connect(client, "r22Erin");
            erin.send("/app/game/quick/ffa/join", bytes("r22Erin"));
            assertTrue(eventually(() -> queues.getUsersInQueue(Q_FFA).contains(queuedErin), 4000));
            erin.send("/app/game/quick/ffa/join/com", new byte[0]);
            assertTrue(eventually(() -> queues.getUsersInQueue(Q_FFA).size() == 2, 4000));
            doThrow(new IllegalStateException("synthetic factory failure")).when(gameFactory).craftQuickMultiPlayerGame(any(), eq("quickFFA"));
            erin.send("/app/game/quick/ffa/start", new byte[0]);
            verify(gameFactory, timeout(4000)).craftQuickMultiPlayerGame(any(), eq("quickFFA"));
            assertFalse(eventually(() -> !queues.getUsersInQueue(Q_FFA).isEmpty(), 500),
                    "queue refilled after a failure with every player available: " + queues.getUsersInQueue(Q_FFA));
        } finally {
            close(erin); client.stop();
            queues.leaveAllQueues(queuedErin);
        }
    }

    @Test
    void aFailed1v1PairingKeepsTheOtherPlayerWaiting() throws Exception {
        user("r22Carol"); user("r22Dave");
        WebSocketStompClient client = newClient();
        StompSession carol = null, dave = null;
        QueuedPlayer queuedCarol = new QueuedPlayer("r22Carol", true), queuedDave = new QueuedPlayer("r22Dave", true);
        String busy = null;
        try {
            carol = connect(client, "r22Carol");
            dave = connect(client, "r22Dave");
            carol.send("/app/game/quick/1v1/join", bytes("r22Carol"));
            assertTrue(eventually(() -> queues.getUsersInQueue(Q_1V1).contains(queuedCarol), 4000));
            busy = games.newGame(new Game(List.of(player("r22Carol"), player("r22Faraway")), "r22-busy", false));
            dave.send("/app/game/quick/1v1/join", bytes("r22Dave"));
            verify(gameFactory, timeout(4000)).craftQuickMultiPlayerGame(any(), eq("quick1v1"));
            assertTrue(eventually(() -> queues.getUsersInQueue(Q_1V1).equals(List.of(queuedDave)), 1000),
                    "r22Dave still waiting, r22Carol (busy) out: " + queues.getUsersInQueue(Q_1V1));
        } finally {
            close(carol); close(dave); client.stop();
            queues.leaveAllQueues(queuedCarol); queues.leaveAllQueues(queuedDave);
            if (busy != null) { String b = busy; quietly(() -> games.leaveGame(b, "r22Carol")); quietly(() -> games.leaveGame(b, "r22Faraway")); }
        }
    }

    // ---------------------------------------------------------------- support

    private void user(String name) {
        users.createIfAbsent(new UserCredentialsRecord(name, null, encoder.encode(PASSWORD), "USER"));
    }

    private Player player(String id) {
        var character = new com.gsc.bm.model.cards.bruiser.character.BigBadBruiser();
        var p = new Player(id, character, decks.craftBasicActionStarterCard(character), decks.craftCharacterBoundStarterCards(character),
                decks.craftLastResortStarterCard(character), decks.craftCharacterStarterDeck(character.getBindingName()));
        p.getCardsInHand().clear();
        p.getCardsInHand().add(cards.craftCard(GARGANTUAN_IMPACT_ON_YOU));
        p.getCardsInHand().add(cards.craftCard(SetBaseIds.GRAB));
        return p;
    }

    /** The command as the inbound channel would hand it to the handlers after its checks, for the given account. */
    private void dispatch(Principal user, String destination, String body) {
        SimpMessageHeaderAccessor headers = SimpMessageHeaderAccessor.create(SimpMessageType.MESSAGE);
        headers.setDestination(destination);
        headers.setSessionId("direct-" + user.getName());
        headers.setSessionAttributes(new HashMap<>());
        headers.setUser(user);
        handlers.handleMessage(MessageBuilder.createMessage(bytes(body), headers.getMessageHeaders()));
    }

    private static byte[] bytes(String s) { return s.getBytes(StandardCharsets.UTF_8); }

    /** Cleanup that may find the match already closed (on the starting code the forged commands changed it). */
    private static void quietly(Runnable cleanup) {
        try { cleanup.run(); } catch (IllegalArgumentException ignored) { /* nothing left to close */ }
    }

    private static String body(String frame) {
        if (frame == null) return null;
        int start = frame.indexOf("\n\n");
        return start < 0 ? "" : frame.substring(start + 2);
    }

    private static boolean eventually(BooleanSupplier condition, long ms) throws InterruptedException {
        long end = System.currentTimeMillis() + ms;
        while (true) {
            if (condition.getAsBoolean()) return true;
            if (System.currentTimeMillis() >= end) return false;
            Thread.sleep(20);
        }
    }

    /** A STOMP connection written by hand: frames with any command, as a hostile client can send them. */
    private final class Raw implements AutoCloseable {
        final BlockingQueue<String> frames = new LinkedBlockingQueue<>();
        final List<String> log = Collections.synchronizedList(new ArrayList<>());
        final WebSocketSession ws;
        private int receipts;

        Raw(String user) throws Exception {
            var container = javax.websocket.ContainerProvider.getWebSocketContainer();
            container.setDefaultMaxTextMessageBufferSize(1024 * 1024);
            ws = new StandardWebSocketClient(container).doHandshake(new TextWebSocketHandler() {
                @Override
                protected void handleTextMessage(WebSocketSession session, TextMessage message) {
                    for (String f : message.getPayload().split("\u0000")) {
                        String frame = f.replaceFirst("^[\r\n]+", "");
                        if (!frame.isEmpty()) frames.add(frame);
                    }
                }

                @Override
                public void afterConnectionClosed(WebSocketSession session, CloseStatus status) { frames.add("CLOSED\n\n" + status); }
            }, "ws://127.0.0.1:" + port + "/api/ws/v1/websocket").get(4, TimeUnit.SECONDS);
            frame("CONNECT", Map.of("accept-version", "1.2", "host", "localhost", "login", user, "passcode", PASSWORD,
                    "heart-beat", "0,0"), "");
            assertNotNull(await(f -> f.startsWith("CONNECTED\n"), 4000), () -> "CONNECT of " + user + ": " + log);
        }

        void frame(String command, Map<String, String> headers, String body) throws java.io.IOException {
            StringBuilder b = new StringBuilder(command).append('\n');
            headers.forEach((k, v) -> b.append(k).append(':').append(v).append('\n'));
            ws.sendMessage(new TextMessage(b.append('\n').append(body).append('\u0000').toString()));
        }

        void subscribe(String destination) throws Exception {
            String receipt = "r-" + receipts++;
            frame("SUBSCRIBE", Map.of("id", "sub-" + receipts, "destination", destination, "receipt", receipt), "");
            assertNotNull(await(f -> f.startsWith("RECEIPT\n") && f.contains("receipt-id:" + receipt + "\n"), 4000),
                    () -> "subscription to " + destination + ": " + log);
        }

        /** The first frame that matches, within the time; the others go to the log. */
        String await(Predicate<String> wanted, long ms) throws InterruptedException {
            long end = System.currentTimeMillis() + ms;
            for (long left = ms; left > 0; left = end - System.currentTimeMillis()) {
                String f = frames.poll(left, TimeUnit.MILLISECONDS);
                if (f == null) return null;
                log.add(f);
                if (wanted.test(f)) return f;
            }
            return null;
        }

        String seen(String prefix) {
            synchronized (log) { return log.stream().filter(f -> f.startsWith(prefix)).findFirst().orElse(null); }
        }

        @Override
        public void close() throws Exception { if (ws.isOpen()) ws.close(); }
    }

    private StompFrameHandler collect(BlockingQueue<byte[]> queue) {
        return new StompFrameHandler() {
            public Type getPayloadType(StompHeaders headers) { return byte[].class; }
            public void handleFrame(StompHeaders headers, Object payload) { queue.add((byte[]) payload); }
        };
    }

    private WebSocketStompClient newClient() {
        var container = javax.websocket.ContainerProvider.getWebSocketContainer();
        container.setDefaultMaxTextMessageBufferSize(1024 * 1024);
        var client = new WebSocketStompClient(new StandardWebSocketClient(container));
        var scheduler = new org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler(); // needed to track receipts
        scheduler.setDaemon(true); scheduler.initialize(); client.setTaskScheduler(scheduler);
        return client;
    }

    private void subscribeConfirmed(StompSession session, String destination, StompFrameHandler handler) throws Exception {
        StompHeaders headers = new StompHeaders(); headers.setDestination(destination);
        headers.setReceipt("subscribed-" + UUID.randomUUID());
        var confirmed = new CountDownLatch(1);
        session.subscribe(headers, handler).addReceiptTask(confirmed::countDown);
        assertTrue(confirmed.await(4, TimeUnit.SECONDS), "Subscription not confirmed: " + destination);
    }

    private void close(StompSession session) {
        try { if (session != null && session.isConnected()) { session.disconnect(); } }
        catch (org.springframework.messaging.MessageDeliveryException ignored) { /* transport already closed */ }
    }

    private StompSession connect(WebSocketStompClient client, String name) throws Exception {
        StompHeaders headers = new StompHeaders(); headers.setLogin(name); headers.setPasscode(PASSWORD);
        return client.connect("ws://127.0.0.1:" + port + "/api/ws/v1/websocket", (WebSocketHttpHeaders) null, headers,
                new StompSessionHandlerAdapter() {}).get(4, TimeUnit.SECONDS);
    }
}
