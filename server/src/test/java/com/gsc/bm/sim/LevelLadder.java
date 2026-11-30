package com.gsc.bm.sim;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.model.cards.Card;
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
 * SB-30b B6: one pair of the four-level ladder (Facile, Normale, Difficile, Maestro) on the live set (sets/base.json,
 * Ruleset.LIVE), never in the ordinary run and never with a balance measure (D85 (8), D91 (2)).
 * <p>
 * Usage (from {@code server}, test classpath): {@code java ... com.gsc.bm.sim.LevelLadder <out-dir> <file> <weaker> <stronger>
 * <games> <firstSeed> <threads>}, levels {@code F N D M}. Game k = seed − firstSeed plays DECKS[k % 5] in seat 1 against
 * DECKS[(k / 5) % 5], the stronger level in seat 1 when (k / 25) is even (as {@link MaestroMeasure}): 50 games cover the 25
 * ordered pairs from both seats, and every pair of levels plays the same seeds. Every player has the style of its character's
 * sheet; the Maestro has a fixed number of worlds and no time limit (D91 (5)), so every game depends only on its seed and the
 * threads change the wall time, not the results.
 * <p>
 * Levels are built by {@link Levels}; the system properties it reads choose the parameters of the Difficile and the Maestro
 * for tuning (all absent: the live defaults).
 */
public final class LevelLadder {

    static final String LIVE = "classpath:/sets/base.json";
    static final ObjectMapper JSON = new ObjectMapper();
    static final String POSTO_FISSO = "Posto Fisso", SCOMPENSO = "Scompenso da Ultimo Giro";

    private LevelLadder() { }

    /** Times every choice and counts Piera's «Posto Fisso» (D211 (2), D220 (2)); confined to one game's thread. */
    static final class Probe implements BotPolicy {
        final BotPolicy inner;
        final boolean piera;
        final List<Long> searched = new ArrayList<>();
        int decisions, available, played, playedNoHit, playedHoldingScompenso;
        final Map<String, Integer> discards = new TreeMap<>(), cards = new TreeMap<>();

        Probe(BotPolicy inner, boolean piera) { this.inner = inner; this.piera = piera; }

        @Override public LegalMove choose(BotView view, List<LegalMove> legal, Random random) {
            long t = System.nanoTime();
            LegalMove m = inner.choose(view, legal, random);
            long d = System.nanoTime() - t;
            if (legal.size() > 1) searched.add(d);
            cards.merge(m.getCard().getName(), 1, Integer::sum);
            if (piera) {
                decisions++;
                if (legal.stream().anyMatch(x -> x.getCard().getName().equals(POSTO_FISSO))) available++;
                if (m.getCard().getName().equals(POSTO_FISSO)) {
                    played++;
                    if (legal.stream().noneMatch(x -> regularHit(x.getCard()))) playedNoHit++;
                    if (view.getSelf().getHand().stream().anyMatch(c -> c.getName().equals(SCOMPENSO))) playedHoldingScompenso++;
                    if (m.getDiscard() != null) discards.merge(m.getDiscard(), 1, Integer::sum);
                }
            }
            return m;
        }
    }

    static boolean regularHit(BotView.CardSeen c) {
        return !c.isCharacterBound() && !c.isBasicAction() && !c.isLastResort()
                && c.getCanTarget().contains(Card.CardTarget.OPPONENT) && c.nominalDamage() > 0;
    }

    static final class Game {
        String strongDeck, weakDeck;
        int result; // 1 stronger wins, -1 loses, 0 draw, 2 turn limit
        int turns;
        Probe strong, weak;
    }

    public static void main(String[] args) throws Exception {
        Path out = Path.of(args[0]);
        Files.createDirectories(out);
        String file = args[1], weaker = args[2], stronger = args[3];
        int games = Integer.parseInt(args[4]);
        long first = Long.parseLong(args[5]);
        int threads = Integer.parseInt(args[6]);
        long t0 = System.nanoTime();
        Levels levels = Levels.fromProperties(Draft.load(List.of(LIVE)));
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<Game>> futures = new ArrayList<>();
        for (long seed = first; seed < first + games; seed++) {
            long s = seed;
            futures.add(pool.submit(() -> play(levels, weaker, stronger, s, (int) (s - first))));
        }
        List<Game> played = new ArrayList<>();
        for (Future<Game> f : futures) played.add(f.get());
        pool.shutdown();
        Map<String, Object> summary = summary(levels, played, weaker, stronger, first, games, threads);
        summary.put("seconds", (System.nanoTime() - t0) / 1e9);
        Files.writeString(out.resolve(file), JSON.writeValueAsString(summary));
        Map<String, Object> brief = new LinkedHashMap<>(summary);
        brief.remove("outcomes");
        brief.remove("byCell");
        brief.remove("cardsStronger");
        brief.remove("cardsWeaker");
        System.out.println(JSON.writerWithDefaultPrettyPrinter().writeValueAsString(brief));
    }

    static Game play(Levels levels, String weaker, String stronger, long seed, int k) throws Exception {
        String a = DECKS[k % 5], b = DECKS[(k / 5) % 5];
        boolean strongFirst = (k / 25) % 2 == 0;
        Game g = new Game();
        g.strongDeck = strongFirst ? a : b;
        g.weakDeck = strongFirst ? b : a;
        g.strong = new Probe(levels.policy(stronger, g.strongDeck), levels.isPiera(g.strongDeck));
        g.weak = new Probe(levels.policy(weaker, g.weakDeck), levels.isPiera(g.weakDeck));
        SimulationRunner.Result r = new SimulationRunner(levels.live, Ruleset.LIVE).run(seed,
                new SimulationRunner.Contender(a, strongFirst ? g.strong : g.weak),
                new SimulationRunner.Contender(b, strongFirst ? g.weak : g.strong));
        g.turns = r.turns;
        switch (r.outcome) {
            case FIRST_WIN: g.result = strongFirst ? 1 : -1; break;
            case SECOND_WIN: g.result = strongFirst ? -1 : 1; break;
            case DRAW: g.result = 0; break;
            default: g.result = 2;
        }
        return g;
    }

    static String shortName(String deck) { return deck.replace("starter-", ""); }

    static Map<String, Object> summary(Levels levels, List<Game> games, String weaker, String stronger, long first, int n, int threads) {
        int[] total = new int[4];
        Map<String, int[]> byStrong = new TreeMap<>(), byWeak = new TreeMap<>(), byCell = new TreeMap<>();
        List<Long> strongCost = new ArrayList<>(), weakCost = new ArrayList<>();
        StringBuilder outcomes = new StringBuilder();
        long turns = 0;
        int[] pfStrong = new int[5], pfWeak = new int[5];
        Map<String, Integer> discStrong = new TreeMap<>(), discWeak = new TreeMap<>();
        Map<String, Map<String, Integer>> cardsStrong = new TreeMap<>(), cardsWeak = new TreeMap<>();
        for (Game g : games) {
            int idx = g.result == 1 ? 0 : g.result == -1 ? 1 : g.result == 0 ? 2 : 3;
            total[idx]++;
            outcomes.append("WLDT".charAt(idx));
            byStrong.computeIfAbsent(shortName(g.strongDeck), x -> new int[4])[idx]++;
            byWeak.computeIfAbsent(shortName(g.weakDeck), x -> new int[4])[idx]++;
            byCell.computeIfAbsent(shortName(g.strongDeck) + " vs " + shortName(g.weakDeck), x -> new int[4])[idx]++;
            strongCost.addAll(g.strong.searched);
            weakCost.addAll(g.weak.searched);
            turns += g.turns;
            g.strong.cards.forEach((c, v) -> cardsStrong.computeIfAbsent(shortName(g.strongDeck), x -> new TreeMap<>()).merge(c, v, Integer::sum));
            g.weak.cards.forEach((c, v) -> cardsWeak.computeIfAbsent(shortName(g.weakDeck), x -> new TreeMap<>()).merge(c, v, Integer::sum));
            add(pfStrong, discStrong, g.strong);
            add(pfWeak, discWeak, g.weak);
        }
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("source", LIVE);
        s.put("ruleset", Ruleset.LIVE.id());
        s.put("weaker", weaker);
        s.put("stronger", stronger);
        s.put("parameters", levels.describe());
        s.put("threads", threads);
        s.put("games", n);
        s.put("seeds", first + "-" + (first + n - 1));
        s.put("strongerWins", total[0]); s.put("weakerWins", total[1]); s.put("draws", total[2]); s.put("turnLimit", total[3]);
        s.put("strongerShareOfDecided", total[0] + total[1] == 0 ? 0 : (double) total[0] / (total[0] + total[1]));
        s.put("meanTurns", games.isEmpty() ? 0 : (double) turns / games.size());
        s.put("byStrongerStarter", wld(byStrong));
        s.put("byWeakerStarter", wld(byWeak));
        s.put("byCell", wld(byCell));
        s.put("strongerCost", Sb30bProbeTest.stats(strongCost));
        s.put("weakerCost", Sb30bProbeTest.stats(weakCost));
        s.put("postoFissoStronger", posto(pfStrong, discStrong));
        s.put("postoFissoWeaker", posto(pfWeak, discWeak));
        s.put("cardsStronger", cardsStrong);
        s.put("cardsWeaker", cardsWeak);
        s.put("outcomes", outcomes.toString());
        return s;
    }

    private static void add(int[] pf, Map<String, Integer> disc, Probe p) {
        if (!p.piera) return;
        pf[0] += p.decisions; pf[1] += p.available; pf[2] += p.played; pf[3] += p.playedNoHit; pf[4] += p.playedHoldingScompenso;
        p.discards.forEach((k, v) -> disc.merge(k, v, Integer::sum));
    }

    private static Map<String, Object> posto(int[] pf, Map<String, Integer> disc) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("pieraDecisions", pf[0]);
        m.put("available", pf[1]);
        m.put("played", pf[2]);
        m.put("playedShareOfDecisions", pf[0] == 0 ? 0 : (double) pf[2] / pf[0]);
        m.put("playedWithoutRegularHit", pf[3]);
        m.put("playedHoldingScompenso", pf[4]);
        m.put("discards", disc);
        return m;
    }

    private static Map<String, String> wld(Map<String, int[]> m) {
        Map<String, String> r = new LinkedHashMap<>();
        m.forEach((k, v) -> r.put(k, v[0] + "-" + v[1] + "-" + v[2] + (v[3] > 0 ? " limit " + v[3] : "")));
        return r;
    }
}
