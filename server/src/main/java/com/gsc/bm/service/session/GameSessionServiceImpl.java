package com.gsc.bm.service.session;

import com.gsc.bm.model.game.*;
import com.gsc.bm.model.game.bot.BotPlayer;
import com.gsc.bm.model.game.bot.MaestroPolicy;
import com.gsc.bm.model.game.bot.PublicMemory;
import com.gsc.bm.service.factories.PlayerFactoryService;
import com.gsc.bm.service.session.model.ActionLog;
import com.gsc.bm.service.view.ViewExtractorService;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * The live matches. SB-30b V2 (R03 2.4, D229 (4)): the live Maestro decides outside this service's lock. When a state commits
 * and a Maestro of a running match has no move for the turn, a seed is drawn from its generator, the match is copied and the
 * decision runs on the copy in {@link #THINKING_THREADS} threads; its move then comes back through the same validated submit
 * path as a human's, if the match still waits for it (same turn, not over, not removed, no move of that player). Its time limit
 * counts from that moment, queue included. The other computers choose in line, as before.
 */
@Service
@Log4j2
public class GameSessionServiceImpl implements GameSessionService, org.springframework.beans.factory.DisposableBean {

    /** V2: the threads of the Maestro's decisions: half the processors, between 1 and 8. */
    public static final int THINKING_THREADS = Math.max(1, Math.min(8, Runtime.getRuntime().availableProcessors() / 2));

    /** V2: one decision of a live Maestro in progress, from the moment the match asked for it. */
    public static final class Thinking {
        public final String gameId, playerId;
        public final int turn;
        public final long seed, openedNanos;

        Thinking(String gameId, String playerId, int turn, long seed, long openedNanos) {
            this.gameId = gameId;
            this.playerId = playerId;
            this.turn = turn;
            this.seed = seed;
            this.openedNanos = openedNanos;
        }
    }

    /** V2, for the tests and the measure: how a decision ended (submitted, over, removed, stale, refused, error) and when. */
    public interface ThinkingListener {
        void done(Thinking thinking, String outcome, long endedNanos);
    }

    private final Map<Game, Set<String>> _GAMES = new ConcurrentHashMap<>();

    private final ConnectionsService connectionsService;
    private final GameLoggingService gameLoggingService;
    private final ViewExtractorService viewExtractorService;
    private final java.time.Clock clock;
    private final Map<String, String> current = new java.util.HashMap<>();
    // One latest receipt per account, in memory only. Logs have their own durable lifecycle.
    private final Map<String, Game> receipts = new java.util.HashMap<>();
    private final Set<String> awaitingOutcome = new java.util.HashSet<>();
    private final Set<String> finalized = new java.util.HashSet<>();
    private final Set<String> multiplayer = new java.util.HashSet<>();
    private java.util.function.Consumer<String> updates = id -> {};
    /** V2: the live factory, which recreates the policies of Difficile and Maestro after a copy; null in some unit tests. */
    private PlayerFactoryService computers;
    /** V2: the decisions of the live Maestro in progress, one per match and player. */
    private final Map<String, Thinking> thinkingNow = new java.util.HashMap<>();
    private Executor thinking;
    private ExecutorService ownThinking;
    private ThinkingListener thinkingListener = (t, outcome, ended) -> {};

    public GameSessionServiceImpl(ConnectionsService connections, GameLoggingService logging, ViewExtractorService views) {
        this(connections, logging, views, java.time.Clock.systemUTC());
    }

    @Autowired
    public void notifications(org.springframework.messaging.simp.SimpMessagingTemplate transport) {
        updates = id -> transport.convertAndSend("/topic/game/" + id + "/update", id);
    }

    /** V2: the live factory, to recreate the policies of Difficile and Maestro after a copy of the match. */
    @Autowired(required = false)
    public void computers(PlayerFactoryService players) { this.computers = players; }

    /** V2, for the tests: the executor of the Maestro's decisions (by default {@link #THINKING_THREADS} daemon threads). */
    public synchronized void thinkingExecutor(Executor executor) { this.thinking = executor; }

    /** V2, for the tests and the measure: told of every Maestro decision that ends. */
    public synchronized void thinkingListener(ThinkingListener listener) { this.thinkingListener = listener; }

    @Override
    public void destroy() {
        ExecutorService own;
        synchronized (this) { own = ownThinking; }
        if (own != null) own.shutdownNow();
    }

    @Autowired
    public GameSessionServiceImpl(ConnectionsService connectionsService,
                                  GameLoggingService gameLoggingService,
                                  ViewExtractorService viewExtractorService, java.time.Clock clock) {
        this.connectionsService = connectionsService;
        this.gameLoggingService = gameLoggingService;
        this.viewExtractorService = viewExtractorService;
        this.clock = clock;
    }

    @Override
    public synchronized String newGame(Game game) {
        for (Player player : game.getPlayers().values()) {
            if (!(player instanceof ComPlayer)) { checkAvailable(player.getPlayerId()); }
        }
        Set<String> usersSubscribed = game.getPlayers().values()
                .stream()
                .filter(p -> !(p instanceof ComPlayer))
                .map(Player::getPlayerId)
                .peek(p -> connectionsService.userActivityChanged(
                        p, "Playing against "
                                + game.getOpponents(p).stream().map(Player::getPlayerId).collect(Collectors.joining(","))))
                .collect(Collectors.toSet());

        _GAMES.put(game, usersSubscribed);
        for (String user : usersSubscribed) { current.put(user, game.getGameId()); receipts.remove(user); awaitingOutcome.remove(user); }
        if (usersSubscribed.size() >= 2) { multiplayer.add(game.getGameId()); }
        startMoveClocks(game);
        attach(game);
        log.info("Created Game " + game.getGameId() + " with users subscribed: " + usersSubscribed);
        gameLoggingService.log(
                game, GameLoggingService.STARTED,
                new ActionLog("Created Game", viewExtractorService.extractGlobalSlimView(game)));
        scheduleComputers(game);

        return game.getGameId(); // return the id just for convenience
    }

    @Override
    public synchronized Game getGame(String gameId) {
        for (Game g : _GAMES.keySet())
            if (g.getGameId().equals(gameId))
                return g;
        throw new IllegalArgumentException(gameId);
    }

    @Override
    public synchronized void leaveGame(String gameId, String playerId) {
        Game game;
        try { game = getGame(gameId); }
        catch (IllegalArgumentException missing) {
            if (canLeave(gameId, playerId)) { awaitingOutcome.remove(playerId); return; }
            throw missing;
        }
        if (!game.getPlayers().containsKey(playerId) || game.getPlayers().get(playerId) instanceof ComPlayer) {
            throw new IllegalArgumentException("Not a participant");
        }
        expireDue();
        if (!_GAMES.containsKey(game)) { awaitingOutcome.remove(playerId); return; }
        boolean subscribed = _GAMES.get(game).remove(playerId);
        if (!subscribed && !gameId.equals(current.get(playerId))) { return; }
        game.getReconnectDeadlines().remove(playerId);
        if (!game.isOver() && !game.isEliminated(playerId)) {
            game.forfeit(playerId, "leave");
            game.getMoveDeadlines().remove(playerId);
            lifecycle(game, "FORFEIT", MatchSnapshot.fields("playerId", playerId, "reason", "leave"));
            advanceAfterForfeit(game, "leave");
        }
        receipts.put(playerId, copy(game));
        awaitingOutcome.remove(playerId);
        current.remove(playerId, gameId);
        connectionsService.userActivityChanged(playerId, "Free");
        notifyUpdate(game);
        cleanup(game);
    }

    @Override
    public synchronized void checkAvailable(String user) {
        String id = current.get(user);
        if (id != null) { throw new IllegalArgumentException("Leave or resume the current game first"); }
    }

    @Override
    public synchronized boolean canLeave(String gameId, String user) {
        try { return getGame(gameId).getPlayers().containsKey(user); }
        catch (IllegalArgumentException e) {
            return receipts.containsKey(user) && receipts.get(user).getGameId().equals(gameId);
        }
    }

    @Override
    public synchronized void logout(String user) {
        String id = current.get(user);
        if (id != null) { leaveGame(id, user); }
        awaitingOutcome.remove(user);
    }

    @Override
    public synchronized void disconnected(String user) {
        String id = current.get(user);
        if (id == null) { return; }
        Game game = getGame(id);
        if (!game.isOver() && !game.isEliminated(user) && !game.getReconnectDeadlines().containsKey(user)) {
            game.getReconnectDeadlines().put(user, clock.millis() + 30_000);
            lifecycle(game, "DISCONNECTED", MatchSnapshot.fields("playerId", user, "deadline", game.getReconnectDeadlines().get(user)));
            notifyUpdate(game);
        }
        _GAMES.get(game).remove(user);
        cleanup(game);
    }

    @Override
    public synchronized Object resume(String user) {
        expireDue();
        String id = current.get(user);
        Game game = id == null ? (awaitingOutcome.contains(user) ? receipts.get(user) : null) : getGame(id);
        if (game == null) { return MatchSnapshot.fields("status", "none"); }
        boolean terminal = game.isOver() || game.isEliminated(user);
        if (id != null && !terminal) {
            if (game.getReconnectDeadlines().remove(user) != null) {
                lifecycle(game, "RECONNECTED", MatchSnapshot.fields("playerId", user));
            }
            _GAMES.get(game).add(user);
            connectionsService.userActivityChanged(user, "Playing");
            notifyUpdate(game);
        }
        return MatchSnapshot.fields("status", terminal ? "finished" : "resumed", "gameId", game.getGameId(),
                "view", viewExtractorService.extractViewFor(copy(game), user));
    }

    private void startMoveClocks(Game game) {
        game.getMoveDeadlines().clear();
        game.getReconnectDeadlines().keySet().removeIf(game::isEliminated);
        if (multiplayer.contains(game.getGameId()) && !game.isOver()) {
            long deadline = clock.millis() + 30_000;
            game.getPlayers().values().stream().filter(p -> !(p instanceof ComPlayer) && !game.isEliminated(p.getPlayerId()))
                    .forEach(p -> game.getMoveDeadlines().put(p.getPlayerId(), deadline));
        }
    }

    @Override
    public synchronized void expireDue() {
        long now = clock.millis();
        for (Game game : new java.util.ArrayList<>(_GAMES.keySet())) {
            while (!game.isOver()) {
                long deadline = java.util.stream.Stream.concat(game.getMoveDeadlines().values().stream(),
                        game.getReconnectDeadlines().values().stream()).mapToLong(Long::longValue).min().orElse(Long.MAX_VALUE);
                if (deadline > now) { break; }
                Map<String, String> due = new java.util.LinkedHashMap<>();
                game.getPlayers().keySet().forEach(user -> {
                    if (java.util.Objects.equals(game.getMoveDeadlines().get(user), deadline)) { due.put(user, "move timeout"); }
                    if (java.util.Objects.equals(game.getReconnectDeadlines().get(user), deadline)) { due.putIfAbsent(user, "reconnect timeout"); }
                });
                // Batch the same absolute deadline before counting survivors.
                due.forEach((user, reason) -> {
                    game.getMoveDeadlines().remove(user); game.getReconnectDeadlines().remove(user);
                    if (!game.isEliminated(user)) { game.forfeit(user, reason); }
                });
                lifecycle(game, "FORFEIT", MatchSnapshot.fields("deadline", deadline, "players", due));
                advanceAfterForfeit(game, "timeout");
                notifyUpdate(game);
            }
            cleanup(game);
        }
    }

    private void advanceAfterForfeit(Game game, String reason) {
        // O20: the forfeit reason holds only if the forfeits themselves ended the match, before any resolution.
        if (!game.isOver()) { reason = "combat"; }
        Game beforeResolution = copy(game);
        java.util.List<ActionLog> eventsToRecord = new java.util.ArrayList<>();
        try {
            if (!game.isOver() && game.isReadyToResolveMoves()) {
                game.resolveMoves(g -> {}, (turn, events) -> {
                    eventsToRecord.add(new ActionLog("ENGINE_REPORT", new java.util.ArrayList<>(events))); events.clear();
                }, (stage, snapshot) -> eventsToRecord.add(new ActionLog(stage, copy(snapshot))));
                startMoveClocks(game);
            }
        } catch (RuntimeException failure) {
            game.restoreFrom(beforeResolution);
            attach(game);
            eventsToRecord.clear();
            log.error("Lifecycle round failed; forfeits retained, round restored for {}", game.getGameId(), failure);
        }
        for (ActionLog event : eventsToRecord) { lifecycle(game, event.getWhat(), event.getData()); }
        finalizeOnce(game, reason);
        lifecycle(game, "LIFECYCLE_COMMITTED", game);
        if (game.isOver()) { recordOutcome(game); }
        scheduleComputers(game);
    }

    private void finalizeOnce(Game game, String reason) {
        if (!game.isOver() || !finalized.add(game.getGameId())) { return; }
        game.noteOutcome(reason);
        game.getMoveDeadlines().clear(); game.getReconnectDeadlines().clear();
    }

    private final Set<String> outcomesRecorded = new java.util.HashSet<>();
    private void recordOutcome(Game game) {
        if (outcomesRecorded.add(game.getGameId())) { lifecycle(game, "OUTCOME", game); }
    }

    private void lifecycle(Game game, String kind, Object data) {
        try { gameLoggingService.committed(game, java.util.List.of(new ActionLog(kind, data))); }
        catch (RuntimeException failure) { log.error("Post-commit lifecycle recording failed for game {}", game.getGameId(), failure); }
    }

    private void notifyUpdate(Game game) {
        try { updates.accept(game.getGameId()); }
        catch (RuntimeException failure) { log.error("Post-commit notification failed for game {}", game.getGameId(), failure); }
    }

    private void cleanup(Game game) {
        if (!game.isOver() || !_GAMES.getOrDefault(game, java.util.Set.of()).isEmpty()) { return; }
        for (Player p : game.getPlayers().values()) {
            String user = p.getPlayerId();
            if (!(p instanceof ComPlayer) && game.getGameId().equals(current.get(user))) {
                receipts.put(user, copy(game)); current.remove(user);
                awaitingOutcome.add(user);
            }
        }
        gameLoggingService.flush(game);
        _GAMES.remove(game); multiplayer.remove(game.getGameId());
        finalized.remove(game.getGameId()); outcomesRecorded.remove(game.getGameId());
    }

    @Override
    public synchronized Game snapshotGame(String gameId) {
        expireDue();
        return copy(getGame(gameId));
    }

    private Game copy(Game game) {
        return (Game) org.springframework.util.SerializationUtils.deserialize(
                org.springframework.util.SerializationUtils.serialize(game));
    }

    @Override
    public synchronized void submitMoveToGame(Move move, Runnable callback) throws IllegalMoveException {
        submit(move, callback, true);
    }

    /** The submit path of every move that is not chosen in line: a human's, or a live Maestro's ({@code human} false). */
    private void submit(Move move, Runnable callback, boolean human) throws IllegalMoveException {
        expireDue();
        Game game = getGame(move.getGameId());
        if (game.isOver() || game.isEliminated(move.getPlayerId())) {
            throw new IllegalMoveException(move.getPlayerId(), "Game is over or player eliminated");
        }
        Game before = copy(game);
        java.util.List<ActionLog> completedTurns = new java.util.ArrayList<>();
        java.util.List<ActionLog> archiveEvents = new java.util.ArrayList<>();
        boolean archive = (game.getType().startsWith("quick") || game.getType().equals("open1vCom"));
        boolean resolved;
        try {
            // V2: the line the engine writes for a computer it asks in line (Game.autoSubmitComPlayersMove)
            if (!human) { game.getLoggedTurnEvents().add("Player " + move.getPlayerId() + " auto submit Move: " + move); }
            game.submitMove(move);
            game.getMoveDeadlines().remove(move.getPlayerId());
            // MOVE_ACCEPTED is the human choice (docs/match-archive.md); the Maestro's move is in ROUND_READY, as the others' are
            if (archive && human) { archiveEvents.add(new ActionLog("MOVE_ACCEPTED", move)); }
            resolved = game.isReadyToResolveMoves();
            if (resolved) {
                game.resolveMoves(g -> {}, (turn, events) -> {
                    completedTurns.add(new ActionLog("Turn " + turn + " internal Game Logs", new java.util.ArrayList<>(events)));
                    if (archive) { archiveEvents.add(new ActionLog("ENGINE_REPORT", new java.util.ArrayList<>(events))); }
                    events.clear();
                }, (stage, snapshot) -> {
                    if (archive) { archiveEvents.add(new ActionLog(stage, snapshot)); }
                });
            }
        } catch (RuntimeException failure) {
            game.restoreFrom(before);
            attach(game);
            scheduleComputers(game);
            if (failure instanceof IllegalMoveException) { throw failure; }
            log.error("Round resolution failed for game {}", game.getGameId(), failure);
            throw new IllegalMoveException(move.getPlayerId(), "Round resolution failed; state restored, please retry");
        }
        if (resolved) { startMoveClocks(game); }
        finalizeOnce(game, "combat");
        // State has committed. Diagnostics failures must not roll back an already completed round.
        try {
            if (archive) {
                archiveEvents.add(new ActionLog("COMMAND_COMMITTED", game));
                if (game.isOver() && outcomesRecorded.add(game.getGameId())) { archiveEvents.add(new ActionLog("OUTCOME", game)); }
                gameLoggingService.committed(game, archiveEvents);
            }
            gameLoggingService.log(game, GameLoggingService.IN_PROGRESS,
                    new ActionLog((human ? "Human" : "Computer") + " Player " + move.getPlayerId() + " submitted a Move", move));
            for (ActionLog event : completedTurns) { gameLoggingService.log(game, GameLoggingService.IN_PROGRESS, event); }
            if (resolved) {
                gameLoggingService.log(game, GameLoggingService.IN_PROGRESS,
                        new ActionLog("Game Updated after Moves Resolutions Chain", viewExtractorService.extractGlobalSlimView(game)));
            }
        } catch (RuntimeException failure) { log.error("Post-commit logging failed for game {}", game.getGameId(), failure); }
        if (resolved) {
            try { callback.run(); }
            catch (RuntimeException failure) { log.error("Post-commit notification failed for game {}", game.getGameId(), failure); }
        }
        scheduleComputers(game);
    }

    /** V2: recreates the policies of the live Difficile and Maestro of the match (at the start and after a restore). */
    private void attach(Game game) {
        if (computers != null) { computers.attachComputers(game, MaestroPolicy.LIVE_LIMIT_NANOS); }
    }

    private static String thinkingKey(String gameId, String playerId) { return gameId + "\u0000" + playerId; }

    private static boolean hasMove(Game game, String playerId) {
        return game.getPendingMoves().stream().anyMatch(m -> m.getPlayerId().equals(playerId));
    }

    /**
     * V2: under the lock, after a state committed. For every live Maestro of a running match without a move for the turn and
     * without a decision in progress: a seed from its generator, a copy of the match, a decision on the executor.
     */
    private void scheduleComputers(Game game) {
        if (game.isOver() || !_GAMES.containsKey(game)) { return; }
        for (Player p : game.getPlayers().values()) {
            if (!(p instanceof BotPlayer) || ((BotPlayer) p).choosesInline()) { continue; }
            String id = p.getPlayerId();
            String key = thinkingKey(game.getGameId(), id);
            if (game.isEliminated(id) || hasMove(game, id) || thinkingNow.containsKey(key)) { continue; }
            Thinking t = new Thinking(game.getGameId(), id, game.getTurn(), p.random().nextLong(), System.nanoTime());
            Game snapshot = copy(game);
            thinkingNow.put(key, t);
            try { thinkingExecutor().execute(() -> think(t, snapshot)); }
            catch (RejectedExecutionException stopped) {
                thinkingNow.remove(key);
                log.error("Maestro decision not started for game {} (executor stopped)", game.getGameId(), stopped);
            }
        }
    }

    private Executor thinkingExecutor() {
        if (thinking == null) {
            AtomicInteger n = new AtomicInteger();
            ownThinking = Executors.newFixedThreadPool(THINKING_THREADS, r -> {
                Thread thread = new Thread(r, "maestro-thinking-" + n.incrementAndGet());
                thread.setDaemon(true);
                return thread;
            });
            thinking = ownThinking;
        }
        return thinking;
    }

    /**
     * V2: the Maestro's time limit for a decision the match asked for at {@code openedNanos}: the live limit minus the time already
     * spent in the queue and in the copy, at least 1 ns (0 would mean no limit): with nothing left it plays the Normale's choice.
     */
    public static long thinkingLimit(long openedNanos, long nowNanos) {
        return Math.max(1, MaestroPolicy.LIVE_LIMIT_NANOS - (nowNanos - openedNanos));
    }

    /** V2: outside the lock, on the copy: the policy recreated, the time left from the moment the match asked, the choice. */
    private void think(Thinking t, Game snapshot) {
        Move move = null;
        PublicMemory memory = null;
        try {
            computers.attachComputers(snapshot, thinkingLimit(t.openedNanos, System.nanoTime()));
            BotPlayer bot = (BotPlayer) snapshot.getPlayers().get(t.playerId);
            move = bot.chooseMove(snapshot, new Random(t.seed));
            memory = bot.livePolicy().memory();
        } catch (RuntimeException failure) {
            log.error("Maestro decision failed for game {}, player {}: empty move", t.gameId, t.playerId, failure);
        }
        commitThinking(t, move, memory);
    }

    /**
     * V2: under the lock, the decision comes back. It is submitted only if it is still the one in progress and the match still
     * waits for it; otherwise it is dropped (match over, expired or removed, or another turn). The live game keeps the memory of
     * the copy, which read the turn's view.
     */
    synchronized void commitThinking(Thinking t, Move move, PublicMemory memory) {
        String outcome = "error";
        try {
            String key = thinkingKey(t.gameId, t.playerId);
            if (thinkingNow.get(key) != t) { outcome = "stale"; return; }
            thinkingNow.remove(key);
            Game game = _GAMES.keySet().stream().filter(g -> g.getGameId().equals(t.gameId)).findFirst().orElse(null);
            if (game == null) { outcome = "removed"; return; }
            expireDue();
            if (game.isOver() || game.isEliminated(t.playerId)) { outcome = "over"; return; }
            if (game.getTurn() != t.turn || hasMove(game, t.playerId)) { outcome = "stale"; scheduleComputers(game); return; }
            BotPlayer live = (BotPlayer) game.getPlayers().get(t.playerId);
            if (move == null) { move = Move.voidMove(t.playerId); }
            else if (memory != null) { live.livePolicy().adoptMemory(memory); attach(game); }
            submit(move, () -> notifyUpdate(game), false);
            outcome = "submitted";
        } catch (IllegalMoveException refused) {
            outcome = "refused";
            log.error("Maestro move refused for game {}, player {}", t.gameId, t.playerId, refused);
        } finally {
            thinkingListener.done(t, outcome, System.nanoTime());
        }
    }

}
