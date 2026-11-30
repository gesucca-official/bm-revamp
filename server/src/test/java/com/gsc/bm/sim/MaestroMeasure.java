package com.gsc.bm.sim;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.model.game.Ruleset;
import com.gsc.bm.model.game.bot.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static com.gsc.bm.sim.StarterBalanceMeasureTest.DECKS;

/**
 * SB-30b B5c: the Maestro's cost per decision and its short match on the live set (sets/base.json, Ruleset.LIVE), never in the
 * ordinary run and never with a balance measure (D85 (8), D91 (2)). Not a ladder: tuning is B6.
 * <p>
 * Usage (from {@code server}, test classpath): {@code java ... com.gsc.bm.sim.MaestroMeasure <out-dir> <file> <opponent:
 * normale|difficile> <games> <firstSeed> <threads> <worlds> <horizon>}. Game k = seed − firstSeed plays DECKS[k % 5] in seat 1
 * against DECKS[(k / 5) % 5], the Maestro in seat 1 when (k / 25) is even: 50 games cover the 25 ordered pairs from both seats.
 * Both levels play the style of the character's sheet. Every game depends only on its seed (no time limit, D91 (5)), so the
 * threads change the wall time and not the results; the cost per decision of D85 (4) is read from a run with one thread.
 */
public final class MaestroMeasure {

    static final String LIVE = "classpath:/sets/base.json";
    static final ObjectMapper JSON = new ObjectMapper();

    private MaestroMeasure() { }

    static BotPolicy normaleInner(Draft live, String deck) {
        BotPolicy style = ComPolicies.STYLES.get(live.characterBotStyle(live.characterOf(deck))).get();
        return new SoughtHitPolicy(style, SoughtHitPolicy.Timing.ALWAYS);
    }

    static BotPolicy normale(Draft live, String deck) { return new LethalAwarePolicy(normaleInner(live, deck)); }

    /** Times every choice of the wrapped policy; {@code searched}: only the choices with two legal moves or more. */
    static final class Timed implements BotPolicy {
        final BotPolicy inner;
        final List<Long> all = new ArrayList<>(), searched = new ArrayList<>();
        final List<Integer> legalSizes = new ArrayList<>();

        Timed(BotPolicy inner) { this.inner = inner; }

        @Override public LegalMove choose(BotView view, List<LegalMove> legal, Random random) {
            long t = System.nanoTime();
            LegalMove m = inner.choose(view, legal, random);
            long d = System.nanoTime() - t;
            all.add(d);
            if (legal.size() > 1) { searched.add(d); legalSizes.add(legal.size()); }
            return m;
        }
    }

    static final class Game {
        String maestroDeck, otherDeck;
        int result; // 1 Maestro wins, -1 loses, 0 draw, 2 turn limit
        int turns;
        Timed maestro, other;
    }

    public static void main(String[] args) throws Exception {
        Path out = Path.of(args[0]);
        Files.createDirectories(out);
        String file = args[1], opponent = args[2];
        int games = Integer.parseInt(args[3]);
        long first = Long.parseLong(args[4]);
        int threads = Integer.parseInt(args[5]), worlds = Integer.parseInt(args[6]), horizon = Integer.parseInt(args[7]);
        long t0 = System.nanoTime();
        Draft live = Draft.load(List.of(LIVE));
        Map<String, BotView.CardSeen> catalog = PublicCatalog.of(live);
        Map<String, StarterList> lists = PublicLists.of(live);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<Game>> futures = new ArrayList<>();
        for (long seed = first; seed < first + games; seed++) {
            long s = seed;
            futures.add(pool.submit(() -> play(live, catalog, lists, opponent, s, (int) (s - first), worlds, horizon)));
        }
        List<Game> played = new ArrayList<>();
        for (Future<Game> f : futures) played.add(f.get());
        pool.shutdown();
        Map<String, Object> summary = summary(played, opponent, first, games, threads, worlds, horizon);
        summary.put("seconds", (System.nanoTime() - t0) / 1e9);
        Files.writeString(out.resolve(file), JSON.writeValueAsString(summary));
        System.out.println(JSON.writerWithDefaultPrettyPrinter().writeValueAsString(summary));
    }

    static Game play(Draft live, Map<String, BotView.CardSeen> catalog, Map<String, StarterList> lists, String opponent, long seed,
                     int k, int worlds, int horizon) throws Exception {
        String a = DECKS[k % 5], b = DECKS[(k / 5) % 5];
        boolean maestroFirst = (k / 25) % 2 == 0;
        Game g = new Game();
        g.maestroDeck = maestroFirst ? a : b;
        g.otherDeck = maestroFirst ? b : a;
        g.maestro = new Timed(new MaestroPolicy(normaleInner(live, g.maestroDeck), catalog, lists, worlds, horizon));
        g.other = new Timed(opponent.equals("difficile") ? new DifficilePolicy(normaleInner(live, g.otherDeck), catalog)
                : normale(live, g.otherDeck));
        SimulationRunner.Result r = new SimulationRunner(live, Ruleset.LIVE).run(seed,
                new SimulationRunner.Contender(a, maestroFirst ? g.maestro : g.other),
                new SimulationRunner.Contender(b, maestroFirst ? g.other : g.maestro));
        g.turns = r.turns;
        switch (r.outcome) {
            case FIRST_WIN: g.result = maestroFirst ? 1 : -1; break;
            case SECOND_WIN: g.result = maestroFirst ? -1 : 1; break;
            case DRAW: g.result = 0; break;
            default: g.result = 2;
        }
        return g;
    }

    static Map<String, Object> summary(List<Game> games, String opponent, long first, int n, int threads, int worlds, int horizon) {
        int[] total = new int[4];
        Map<String, int[]> byStarter = new TreeMap<>(), byPair = new TreeMap<>();
        List<Long> searched = new ArrayList<>(), all = new ArrayList<>(), other = new ArrayList<>();
        List<Integer> sizes = new ArrayList<>();
        long turns = 0;
        for (Game g : games) {
            int idx = g.result == 1 ? 0 : g.result == -1 ? 1 : g.result == 0 ? 2 : 3;
            total[idx]++;
            byStarter.computeIfAbsent(g.maestroDeck, x -> new int[4])[idx]++;
            byPair.computeIfAbsent(g.maestroDeck + " vs " + g.otherDeck, x -> new int[4])[idx]++;
            searched.addAll(g.maestro.searched); all.addAll(g.maestro.all); other.addAll(g.other.all);
            sizes.addAll(g.maestro.legalSizes);
            turns += g.turns;
        }
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("source", LIVE);
        s.put("ruleset", Ruleset.LIVE.id());
        s.put("opponent", opponent.equals("difficile") ? "DifficilePolicy (sheet style)" : "Normale (sheet style)");
        s.put("worlds", worlds);
        s.put("horizon", horizon);
        s.put("timeLimit", "off (D91 (5))");
        s.put("threads", threads);
        s.put("games", n);
        s.put("seeds", first + "-" + (first + n - 1));
        s.put("maestroWins", total[0]); s.put("opponentWins", total[1]); s.put("draws", total[2]); s.put("turnLimit", total[3]);
        s.put("maestroShareOfDecided", total[0] + total[1] == 0 ? 0 : (double) total[0] / (total[0] + total[1]));
        s.put("meanTurns", games.isEmpty() ? 0 : (double) turns / games.size());
        Map<String, Object> starters = new LinkedHashMap<>();
        byStarter.forEach((k, v) -> starters.put(k, v[0] + "-" + v[1] + "-" + v[2] + (v[3] > 0 ? " limit " + v[3] : "")));
        s.put("byMaestroStarterWinLossDraw", starters);
        Map<String, Object> pairs = new LinkedHashMap<>();
        byPair.forEach((k, v) -> pairs.put(k, v[0] + "-" + v[1] + "-" + v[2]));
        s.put("byPairWinLossDraw", pairs);
        s.put("maestroCostSearched", Sb30bProbeTest.stats(searched));
        s.put("maestroCostAll", Sb30bProbeTest.stats(all));
        Collections.sort(sizes);
        s.put("legalMovesMedianMax", sizes.isEmpty() ? "-" : sizes.get(sizes.size() / 2) + "/" + sizes.get(sizes.size() - 1));
        s.put("opponentCost", Sb30bProbeTest.stats(other));
        return s;
    }
}
