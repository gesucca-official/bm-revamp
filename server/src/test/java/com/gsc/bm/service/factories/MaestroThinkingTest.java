package com.gsc.bm.service.factories;

import com.gsc.bm.model.game.*;
import com.gsc.bm.model.game.bot.*;
import com.gsc.bm.service.session.ConnectionsService;
import com.gsc.bm.service.session.GameLoggingService;
import com.gsc.bm.service.session.GameSessionServiceImpl;
import com.gsc.bm.service.session.model.ActionLog;
import com.gsc.bm.service.session.model.QueuedPlayer;
import com.gsc.bm.service.view.ViewExtractorService;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.*;
import java.util.concurrent.Executor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * SB-30b V2 (R01 and R03 2.4, D229 (4)): the live Difficile and Maestro through the session service, with a manual executor so
 * that the Maestro's decisions run exactly when the test says. Joins at every level in quick and open, FFA at Normale; the
 * human's submit returns before the Maestro decides, and its move comes back through the validated path; never twice; a match
 * that ends or expires while it thinks drops the move; its memory lives in the game across copies; the open mirror and a
 * custom deck get their own public lists.
 */
class MaestroThinkingTest {

    static final class Manual implements Executor {
        final Deque<Runnable> tasks = new ArrayDeque<>();
        public void execute(Runnable task) { tasks.add(task); }
        void runOne() { tasks.poll().run(); }
        void runAll() { while (!tasks.isEmpty()) tasks.poll().run(); }
    }

    static final class Time extends Clock {
        long now = 1_000_000;
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return this; }
        public Instant instant() { return Instant.ofEpochMilli(now); }
        public long millis() { return now; }
    }

    final Manual exec = new Manual();
    final Time time = new Time();
    final GameLoggingService logs = mock(GameLoggingService.class);
    final SimpMessagingTemplate transport = mock(SimpMessagingTemplate.class);
    final List<String> outcomes = new ArrayList<>();
    final List<GameSessionServiceImpl.Thinking> decided = new ArrayList<>();

    GameSessionServiceImpl service(PlayerFactoryServiceImpl players) {
        GameSessionServiceImpl s = new GameSessionServiceImpl(mock(ConnectionsService.class), logs, mock(ViewExtractorService.class), time);
        s.notifications(transport);
        s.computers(players);
        s.thinkingExecutor(exec);
        s.thinkingListener((t, outcome, ended) -> { outcomes.add(outcome); decided.add(t); });
        return s;
    }

    /** The policies the human seat plays with (a Normale of its sheet style). */
    static final ComPolicies HUMAN = LiveNoHiddenInformationTest.players(0).policies();

    static String computer(Game g) {
        return g.getPlayers().values().stream().filter(p -> p instanceof ComPlayer).findFirst().orElseThrow().getPlayerId();
    }

    static boolean hasMove(Game g, String id) { return g.getPendingMoves().stream().anyMatch(m -> m.getPlayerId().equals(id)); }

    /** The human's move, chosen by a Normale in its seat from its own view. */
    static Move humanMove(Game g, String human, long seed) {
        return LiveNoHiddenInformationTest.seat(g, human, HUMAN, ComLevel.NORMALE, seed).chooseMove(g);
    }

    /** Plays the match to its end: the Maestro's decisions as they come, the human when it has no move. Returns the human moves. */
    static int playOut(GameSessionServiceImpl s, Manual exec, String gameId, String human) {
        int moves = 0;
        for (int step = 0; step < 600; step++) {
            exec.runAll();
            Game g = s.snapshotGame(gameId);
            if (g.isOver()) return moves;
            if (!hasMove(g, human)) { s.submitMoveToGame(humanMove(g, human, 31L * step), () -> {}); moves++; }
        }
        throw new AssertionError("the match did not end");
    }

    long archived(String kind) {
        return mockingDetails(logs).getInvocations().stream().filter(i -> i.getMethod().getName().equals("committed"))
                .flatMap(i -> ((List<ActionLog>) i.getArgument(1)).stream()).filter(a -> a.getWhat().equals(kind)).count();
    }

    @Test
    void aQuickJoinAtEachLevelPlaysAtThatLevelAndOnlyTheMaestroDecidesApart() {
        for (ComLevel level : ComLevel.values()) {
            clearInvocations(logs, transport);
            outcomes.clear();
            PlayerFactoryServiceImpl players = LiveNoHiddenInformationTest.players(70 + level.ordinal());
            GameSessionServiceImpl s = service(players);
            Game game = LiveNoHiddenInformationTest.games(players).craftQuick1vComGame("umano", null, level);
            String id = s.newGame(game), com = computer(game);
            assertEquals(level, ((BotPlayer) game.getPlayers().get(com)).level());
            assertEquals(level == ComLevel.MAESTRO ? 1 : 0, exec.tasks.size(), level.name());
            int[] updates = {0};
            s.submitMoveToGame(humanMove(game, "umano", 1), () -> updates[0]++);
            if (level != ComLevel.MAESTRO) {
                assertEquals(1, s.getGame(id).getTurn(), "in line: the human's submit resolves the turn, " + level);
                assertEquals(1, updates[0]);
            } else {
                // The human's submit returns at once: the turn waits for the Maestro
                assertEquals(0, s.getGame(id).getTurn());
                assertEquals(0, updates[0]);
                assertFalse(hasMove(s.getGame(id), com));
                exec.runOne();
                assertEquals(List.of("submitted"), outcomes);
                assertEquals(1, s.getGame(id).getTurn(), "the Maestro's move resolved the turn");
                verify(transport).convertAndSend("/topic/game/" + id + "/update", id);
                assertEquals(1, exec.tasks.size(), "the next turn's decision");
            }
            int human = 1 + playOut(s, exec, id, "umano");
            assertTrue(s.getGame(id).isOver(), level.name());
            assertEquals(human, archived("MOVE_ACCEPTED"), "MOVE_ACCEPTED only for the human's moves, " + level);
            assertTrue(archived("ROUND_READY") >= 1, level.name());
            if (level == ComLevel.MAESTRO) assertTrue(outcomes.stream().allMatch("submitted"::equals), outcomes.toString());
        }
    }

    @Test
    void anOpenMatchAtEachLevelPlaysToItsEnd() {
        for (ComLevel level : ComLevel.values()) {
            PlayerFactoryServiceImpl players = LiveNoHiddenInformationTest.players(80 + level.ordinal());
            GameSessionServiceImpl s = service(players);
            Game game = open(players, level, false);
            String id = s.newGame(game);
            playOut(s, exec, id, "umano");
            assertTrue(s.getGame(id).isOver(), level.name());
        }
    }

    @Test
    void ffaComputersStayNormaleAndChooseInLine() {
        PlayerFactoryServiceImpl players = LiveNoHiddenInformationTest.players(90);
        GameSessionServiceImpl s = service(players);
        Game game = LiveNoHiddenInformationTest.games(players).craftQuickMultiPlayerGame(List.of(new QueuedPlayer("umano", true),
                new QueuedPlayer("QueuedComPlayer", false), new QueuedPlayer("QueuedComPlayer", false)), "quickFFA");
        s.newGame(game);
        for (Player p : game.getPlayers().values())
            if (p instanceof BotPlayer) assertEquals(ComLevel.NORMALE, ((BotPlayer) p).level());
        assertTrue(exec.tasks.isEmpty());
    }

    @Test
    void noMoveIsSubmittedTwice() {
        PlayerFactoryServiceImpl players = LiveNoHiddenInformationTest.players(91);
        GameSessionServiceImpl s = service(players);
        Game game = LiveNoHiddenInformationTest.games(players).craftQuick1vComGame("umano", null, ComLevel.MAESTRO);
        String id = s.newGame(game), com = computer(game);
        // Turn 0: the human's submit is a commit point that asks again: still one decision in progress
        s.submitMoveToGame(humanMove(game, "umano", 2), () -> {});
        s.snapshotGame(id);
        s.resume("umano");
        assertEquals(1, exec.tasks.size());
        exec.runOne();
        assertEquals(List.of("submitted"), outcomes);
        assertEquals(1, s.getGame(id).getTurn());
        // Turn 1: the Maestro decides first
        assertEquals(1, exec.tasks.size());
        Runnable task = exec.tasks.peek();
        exec.runOne();
        assertEquals(1, s.getGame(id).getPendingMoves().size());
        assertTrue(exec.tasks.isEmpty(), "the Maestro has its move: nothing more to decide this turn");
        task.run(); // the same decision again
        assertEquals(List.of("submitted", "submitted", "stale"), outcomes);
        assertEquals(1, s.getGame(id).getPendingMoves().stream().filter(m -> m.getPlayerId().equals(com)).count());
        // And the engine refuses a second move of the same player anyway (R03)
        Move again = s.getGame(id).getPendingMoves().get(0);
        assertThrows(IllegalMoveException.class, () -> s.submitMoveToGame(new Move(again.getPlayedCardName(), com,
                again.getTargetId(), id, again.getChoices()), () -> {}));
        int[] updates = {0};
        s.submitMoveToGame(humanMove(s.snapshotGame(id), "umano", 3), () -> updates[0]++);
        assertEquals(1, updates[0], "the human's submit resolves at once: the Maestro had already decided");
        assertEquals(2, s.getGame(id).getTurn());
        assertEquals(1, exec.tasks.size());
        // An old decision arriving while the next one is in progress is dropped and leaves the one in progress alone:
        // no second decision is opened for turn 2
        task.run();
        assertEquals(List.of("submitted", "submitted", "stale", "stale"), outcomes);
        assertEquals(1, exec.tasks.size());
        exec.runOne();
        assertEquals(List.of("submitted", "submitted", "stale", "stale", "submitted"), outcomes);
        assertTrue(exec.tasks.isEmpty(), "the Maestro waits for the human of turn 2");
    }

    @Test
    void theTimeLimitCountsFromTheMomentTheMatchAsks() {
        assertEquals(800_000_000L, GameSessionServiceImpl.thinkingLimit(5_000, 5_000));
        assertEquals(500_000_000L, GameSessionServiceImpl.thinkingLimit(5_000, 300_005_000L), "300 ms in the queue");
        assertEquals(1L, GameSessionServiceImpl.thinkingLimit(5_000, 800_005_000L), "nothing left: 1 ns, never 0 (no limit)");
        assertEquals(1L, GameSessionServiceImpl.thinkingLimit(5_000, 2_000_000_000L));
    }

    @Test
    void aMatchThatEndsWhileTheMaestroThinksDropsItsMove() {
        PlayerFactoryServiceImpl players = LiveNoHiddenInformationTest.players(92);
        GameSessionServiceImpl s = service(players);
        Game game = LiveNoHiddenInformationTest.games(players).craftQuick1vComGame("umano", null, ComLevel.MAESTRO);
        String id = s.newGame(game);
        s.leaveGame(id, "umano");
        assertThrows(IllegalArgumentException.class, () -> s.getGame(id), "removed");
        clearInvocations(transport);
        exec.runOne();
        assertEquals(List.of("removed"), outcomes);
        assertTrue(game.isOver());
        verifyNoInteractions(transport);
    }

    @Test
    void aMatchThatExpiresWhileTheMaestroThinksDropsItsMove() {
        PlayerFactoryServiceImpl players = LiveNoHiddenInformationTest.players(93);
        GameSessionServiceImpl s = service(players);
        Game game = LiveNoHiddenInformationTest.games(players).craftQuick1vComGame("umano", null, ComLevel.MAESTRO);
        String id = s.newGame(game), com = computer(game);
        s.disconnected("umano");
        time.now += 30_001;
        exec.runOne();
        assertEquals(List.of("over"), outcomes);
        assertTrue(game.isOver());
        assertTrue(game.isEliminated("umano"));
        assertFalse(hasMove(game, com), "the move is dropped");
        assertTrue(exec.tasks.isEmpty());
    }

    @Test
    void theMaestroMemoryLivesInTheGameAcrossItsCopies() throws Exception {
        PlayerFactoryServiceImpl players = LiveNoHiddenInformationTest.players(94);
        GameSessionServiceImpl s = service(players);
        Game game = LiveNoHiddenInformationTest.games(players).craftQuick1vComGame("umano", null, ComLevel.MAESTRO);
        String id = s.newGame(game), com = computer(game);
        int checked = 0;
        for (int step = 0; step < 600 && !s.getGame(id).isOver(); step++) {
            if (!exec.tasks.isEmpty()) {
                exec.runOne();
                GameSessionServiceImpl.Thinking t = decided.get(decided.size() - 1);
                assertEquals("submitted", outcomes.get(outcomes.size() - 1));
                LivePolicy live = ((BotPlayer) s.getGame(id).getPlayers().get(com)).livePolicy();
                assertEquals(t.turn, live.memory().lastTurn(), "the live game keeps the memory that read the turn");
                assertTrue(live.isAttached(), "attached again in the live game");
                assertEquals(t.turn, live.memory().played("umano").values().stream().mapToInt(Integer::intValue).sum(),
                        "one card of the human per round seen");
                Game copy = s.snapshotGame(id);
                LivePolicy copied = ((BotPlayer) copy.getPlayers().get(com)).livePolicy();
                assertArrayEquals(bytes(live.memory()), bytes(copied.memory()), "the copy carries the same memory");
                assertNotSame(live.memory(), copied.memory());
                assertFalse(copied.isAttached(), "the decision policy is not copied");
                players.attachComputers(copy, 0);
                assertTrue(copied.isAttached());
                checked++;
                continue;
            }
            Game g = s.snapshotGame(id);
            if (!hasMove(g, "umano")) s.submitMoveToGame(humanMove(g, "umano", step), () -> {});
        }
        assertTrue(s.getGame(id).isOver());
        assertTrue(checked >= 4, "decisions checked: " + checked);
    }

    @Test
    void theOpenMirrorKeepsTheComputerStarterAndTheHumanCustomDeckApart() {
        PlayerFactoryServiceImpl players = LiveNoHiddenInformationTest.players(95);
        Game game = open(players, ComLevel.MAESTRO, true);
        String com = computer(game);
        assertEquals(game.getPlayers().get(com).getCharacter().getBindingName(), game.getPlayers().get("umano").getCharacter().getBindingName());
        Map<String, StarterList> lists = players.policies().seatLists(PlayerFactoryServiceImpl.characters(game),
                PlayerFactoryServiceImpl.customSeats(game));
        assertFalse(lists.get(com).isCustom(), "the computer plays its starter");
        assertSame(players.policies().starters().get(game.getPlayers().get(com).getCharacter().getBindingName()), lists.get(com));
        assertTrue(lists.get("umano").isCustom(), "the human plays a custom deck, though of the same character");
        String basic = game.getPlayers().get("umano").getCardsInHand().stream().filter(c -> c.isBasicAction()).findFirst().orElseThrow().getName();
        assertEquals(List.of(basic),
                names(lists.get("umano").getFixed()), "only its basic: every character of the Set Base has three bound cards or more");
        assertNull(lists.get("umano").getLastResort());
        GameSessionServiceImpl s = service(players);
        String id = s.newGame(game);
        playOut(s, exec, id, "umano");
        assertTrue(s.getGame(id).isOver());
        assertFalse(outcomes.isEmpty());
        assertTrue(outcomes.stream().allMatch("submitted"::equals), outcomes.toString());
    }

    static final CardFactoryService CARDS = cards();

    static CardFactoryService cards() {
        LiveNoHiddenInformationTest.players(0);
        com.gsc.bm.repo.internal.CardKeywordsRepository keywords = mock(com.gsc.bm.repo.internal.CardKeywordsRepository.class);
        com.gsc.bm.repo.internal.CardKeywordsRecord keyword = mock(com.gsc.bm.repo.internal.CardKeywordsRecord.class);
        when(keyword.getHtml()).thenReturn("keyword");
        when(keywords.findById(anyString())).thenReturn(Optional.of(keyword));
        return new CardFactoryServiceImpl(LiveNoHiddenInformationTest.live, keywords);
    }

    @Test
    void aCustomDeckShowsOnlyItsPublicCards() {
        PlayerFactoryServiceImpl players = LiveNoHiddenInformationTest.players(96);
        var set = LiveNoHiddenInformationTest.live.set();
        Map<String, StarterList> custom = players.policies().custom();
        assertEquals(new TreeSet<>(set.characterIds()), new TreeSet<>(custom.keySet()), "every character of the set");
        for (String id : set.characterIds()) {
            StarterList list = custom.get(id);
            assertTrue(list.isCustom());
            assertNull(list.getLastResort(), id);
            assertEquals(1, list.getFixed().size(), id + ": its basic only");
            assertTrue(list.getFixed().get(0).isBasicAction(), id);
            long bound = set.cardBindings().stream().map(CARDS::craftCard).filter(c -> c.isCharacterBound() && id.equals(c.getBoundToCharacter())).count();
            assertTrue(bound >= 3, id + " has " + bound + " bound cards: which two a deck holds is not public");
        }
        // A quick match: no custom seat
        Game quick = LiveNoHiddenInformationTest.games(players).craftQuick1vComGame("umano", null, ComLevel.MAESTRO);
        assertTrue(PlayerFactoryServiceImpl.customSeats(quick).isEmpty());
        // An open match against a different character
        Game game = open(players, ComLevel.MAESTRO, false);
        assertEquals(Set.of("umano"), PlayerFactoryServiceImpl.customSeats(game));
        GameSessionServiceImpl s = service(players);
        String id = s.newGame(game);
        playOut(s, exec, id, "umano");
        assertTrue(s.getGame(id).isOver());
    }

    /** An open match: the human's saved deck (a starter, saved as it is: custom by the mode) against a computer at the level. */
    static Game open(PlayerFactoryServiceImpl players, ComLevel level, boolean mirror) {
        for (int i = 0; i < 200; i++) {
            Player com = players.craftComPlayer(null, level);
            Player human = players.craftRandomPlayer("umano", null);
            boolean same = com.getCharacter().getBindingName().equals(human.getCharacter().getBindingName());
            if (same != mirror) continue;
            Game game = new Game(List.of(human, com), "open1vCom", false);
            game.useRuleset(Ruleset.LIVE);
            return game;
        }
        throw new AssertionError("no open match found");
    }

    static List<String> names(List<BotView.CardSeen> cards) {
        List<String> out = new ArrayList<>();
        for (BotView.CardSeen c : cards) out.add(c.getName());
        return out;
    }

    static byte[] bytes(Object o) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ObjectOutputStream s = new ObjectOutputStream(out)) { s.writeObject(o); }
        return out.toByteArray();
    }
}
