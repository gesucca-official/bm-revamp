package com.gsc.bm.service.factories;

import com.gsc.bm.model.game.Game;
import com.gsc.bm.model.game.bot.ComLevel;
import com.gsc.bm.service.session.ConnectionsService;
import com.gsc.bm.service.session.GameLoggingService;
import com.gsc.bm.service.session.GameSessionServiceImpl;
import com.gsc.bm.service.view.ViewExtractorService;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * SB-30b V2 (R03 2.4: no choice of the Maestro takes more than 2 seconds): {@value #GAMES} live matches against the Maestro at
 * the same time on one session service, with its real executor ({@link GameSessionServiceImpl#THINKING_THREADS} threads) and
 * the time limit on. Each human seat is a thread that answers as soon as it may, so the Maestro is always the one waited for.
 * A decision is timed from the moment the match asks for it to its move committed (queue, copy, decision and lock included).
 * With {@code -Dsb30b.v2.timing=<file>} (and {@code -Dsb30b.v2.games=<n>}) the numbers are written as JSON.
 */
class MaestroLoadTest {

    static final int GAMES = 8;

    @Test
    void theMaestroStaysUnderTwoSecondsWithSeveralMatchesAtOnce() throws Exception {
        int games = Integer.getInteger("sb30b.v2.games", GAMES);
        GameSessionServiceImpl s = new GameSessionServiceImpl(mock(ConnectionsService.class), mock(GameLoggingService.class),
                mock(ViewExtractorService.class));
        PlayerFactoryServiceImpl players = LiveNoHiddenInformationTest.players(41_500_000L);
        s.computers(players);
        List<Long> nanos = Collections.synchronizedList(new ArrayList<>());
        List<String> outcomes = Collections.synchronizedList(new ArrayList<>());
        s.thinkingListener((t, outcome, ended) -> {
            outcomes.add(outcome);
            if (outcome.equals("submitted")) nanos.add(ended - t.openedNanos);
        });
        ExecutorService humans = Executors.newFixedThreadPool(games);
        List<Future<Integer>> done = new ArrayList<>();
        long started = System.nanoTime();
        try {
            List<String> ids = new ArrayList<>();
            for (int g = 0; g < games; g++) {
                Game game = g % 2 == 0 ? LiveNoHiddenInformationTest.games(players).craftQuick1vComGame("umano" + g, null, ComLevel.MAESTRO)
                        : open(players, "umano" + g);
                ids.add(s.newGame(game));
            }
            for (int g = 0; g < games; g++) {
                String id = ids.get(g), human = "umano" + g;
                long salt = g;
                done.add(humans.submit(() -> {
                    int moves = 0;
                    for (int step = 0; step < 100_000; step++) {
                        Game now = s.snapshotGame(id);
                        if (now.isOver()) return moves;
                        if (!MaestroThinkingTest.hasMove(now, human)) {
                            s.submitMoveToGame(MaestroThinkingTest.humanMove(now, human, 13L * step + salt), () -> {});
                            moves++;
                        } else Thread.sleep(5);
                    }
                    throw new AssertionError("match " + id + " did not end");
                }));
            }
            for (Future<Integer> f : done) assertTrue(f.get(5, TimeUnit.MINUTES) > 0);
        } finally {
            humans.shutdownNow();
            s.destroy();
        }
        double wall = (System.nanoTime() - started) / 1e9;
        List<Long> sorted = new ArrayList<>(nanos);
        Collections.sort(sorted);
        assertFalse(sorted.isEmpty());
        double p50 = ms(sorted, 0.50), p90 = ms(sorted, 0.90), max = sorted.get(sorted.size() - 1) / 1e6;
        String summary = String.format(Locale.ROOT, "{\"games\":%d,\"threads\":%d,\"processors\":%d,\"decisions\":%d,\"p50Ms\":%.1f,"
                        + "\"p90Ms\":%.1f,\"maxMs\":%.1f,\"overLimit800Ms\":%d,\"over1sMs\":%d,\"wallSeconds\":%.1f,\"outcomes\":%s}",
                games, GameSessionServiceImpl.THINKING_THREADS, Runtime.getRuntime().availableProcessors(), sorted.size(), p50, p90, max,
                sorted.stream().filter(n -> n > 800_000_000L).count(), sorted.stream().filter(n -> n > 1_000_000_000L).count(), wall,
                count(outcomes));
        System.out.println("sb30b v2 load: " + summary);
        String out = System.getProperty("sb30b.v2.timing");
        if (out != null) Files.writeString(Path.of(out), summary + "\n", StandardCharsets.UTF_8);
        assertTrue(outcomes.stream().allMatch("submitted"::equals), outcomes.toString());
        assertTrue(max < 2_000, "R03 2.4: no choice of the Maestro over 2 s; max " + max + " ms");
    }

    static Game open(PlayerFactoryServiceImpl players, String human) {
        Game base = MaestroThinkingTest.open(players, ComLevel.MAESTRO, false);
        var computer = base.getPlayers().values().stream().filter(p -> !p.getPlayerId().equals("umano")).findFirst().orElseThrow();
        var player = players.craftRandomPlayer(human, null);
        Game game = new Game(List.of(player, computer), "open1vCom", false);
        game.useRuleset(com.gsc.bm.model.game.Ruleset.LIVE);
        return game;
    }

    static double ms(List<Long> sorted, double q) {
        return sorted.get((int) Math.min(sorted.size() - 1, Math.floor(q * (sorted.size() - 1) + 0.5))) / 1e6;
    }

    static String count(List<String> outcomes) {
        Map<String, Integer> c = new TreeMap<>();
        for (String o : outcomes) c.merge(o, 1, Integer::sum);
        StringBuilder b = new StringBuilder("{");
        for (Map.Entry<String, Integer> e : c.entrySet()) b.append(b.length() > 1 ? "," : "").append('"').append(e.getKey()).append("\":").append(e.getValue());
        return b.append('}').toString();
    }
}
