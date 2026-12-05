package com.gsc.bm.sim;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gsc.bm.model.cards.Card;
import com.gsc.bm.model.game.Game;
import com.gsc.bm.model.game.Move;
import com.gsc.bm.model.game.Player;
import com.gsc.bm.model.game.Ruleset;
import com.gsc.bm.model.game.bot.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static com.gsc.bm.model.cards.base.SetBaseIds.*;

/**
 * CA-1m0 (DC40): measurements of the three tutorial matches as R01 2.5 plays them (each seat its starter, computers at
 * Normale), plus test-side «short deck» variants (N declared regular cards per starter; basic, bound and last resort kept).
 * Opt-in measurement, never in the ordinary run and never used by the application.
 * <p>
 * Usage (from {@code server}): {@code mvn -o test -Dtest=TutorialMeasureTest -Dsim.ca1m0=<out-dir>} with optional
 * {@code -Dsim.ca1m0Games=1000 -Dsim.ca1m0Seed=1 -Dsim.ca1m0Threads=4 -Dsim.ca1m0Only=<config prefix>}. Game k of a
 * configuration uses seed firstSeed + k, the same seeds in every configuration. The human seat is seat-1 (first in
 * insertion order); its level is N (Normale) or F (Facile, the stand-in for a naive player). Each game depends only on its seed.
 */
class TutorialMeasureTest {

    static final String LIVE = "classpath:/sets/base.json";
    static final ObjectMapper JSON = new ObjectMapper();

    /** The declared short lists, by N and starter (binding → copies). Only regular cards; at most 2 copies (R02). */
    static final Map<Integer, Map<String, Map<String, Integer>>> SHORT = new TreeMap<>();

    static {
        for (int n : new int[]{6, 7, 8, 10, 12}) SHORT.put(n, new LinkedHashMap<>());
        list(6, STARTER_MARA, "base.mara.Sgommata", 2, "base.mara.CinghiataDiTraverso", 1, "base.mara.SorpassoInCurva", 1,
                "base.mara.TraDueParaurti", 1, "base.com.Spintone", 1);
        list(7, STARTER_MARA, "base.mara.Sgommata", 2, "base.mara.CinghiataDiTraverso", 1, "base.mara.SorpassoInCurva", 2,
                "base.mara.TraDueParaurti", 1, "base.com.Spintone", 1);
        list(6, STARTER_SPAZIENZIO, "bruiser.SuperImpact", 2, "bruiser.SeagullFly", 1, "bruiser.YouStop", 1, "bruiser.Glare", 1,
                "base.com.DentiStretti", 1);
        list(7, STARTER_SPAZIENZIO, "bruiser.SuperImpact", 2, "bruiser.SeagullFly", 2, "bruiser.YouStop", 1, "bruiser.Glare", 1,
                "base.com.DentiStretti", 1);
        list(6, STARTER_PIERA, "base.pino.TestataDaUltimoGiro", 2, "base.pino.GoingBerserk", 1, "base.pino.IlBanconeRegge", 2,
                "base.com.Spintone", 1);
        list(7, STARTER_PIERA, "base.pino.TestataDaUltimoGiro", 2, "base.pino.GoingBerserk", 2, "base.pino.IlBanconeRegge", 2,
                "base.com.Spintone", 1);
        // Mara (match 1): costs and A precedence, CUT, defence of the turn; bounds are fixed parts.
        list(8, STARTER_MARA, "base.mara.Sgommata", 2, "base.mara.CinghiataDiTraverso", 1, "base.mara.SorpassoInCurva", 2,
                "base.mara.TraDueParaurti", 2, "base.com.Spintone", 1);
        list(10, STARTER_MARA, "base.mara.Sgommata", 2, "base.mara.CinghiataDiTraverso", 1, "base.mara.SorpassoInCurva", 2,
                "base.mara.TraDueParaurti", 2, "base.com.Spintone", 1, "base.mara.Slalom", 1, "base.com.TartarugaSulMarciapiede", 1);
        list(12, STARTER_MARA, "base.mara.Sgommata", 2, "base.mara.CinghiataDiTraverso", 1, "base.mara.SorpassoInCurva", 2,
                "base.mara.TraDueParaurti", 2, "base.com.Spintone", 1, "base.mara.Slalom", 2, "base.com.TartarugaSulMarciapiede", 1,
                "base.items.EspressoDelDistributore", 1);
        // Spazienzio (match 2): V, big hit (P0) vs quick hit (P1), cancellation; the charging parry is the bound LIEVE FASTIDIO.
        list(8, STARTER_SPAZIENZIO, "bruiser.SuperImpact", 2, "bruiser.SeagullFly", 2, "bruiser.YouStop", 2, "bruiser.Glare", 1,
                "base.com.DentiStretti", 1);
        list(10, STARTER_SPAZIENZIO, "bruiser.SuperImpact", 2, "bruiser.SeagullFly", 2, "bruiser.YouStop", 2, "bruiser.Glare", 1,
                "base.com.DentiStretti", 1, "bruiser.ExtremelyViolentBlow", 1, "base.com.TartarugaSulMarciapiede", 1);
        list(12, STARTER_SPAZIENZIO, "bruiser.SuperImpact", 2, "bruiser.SeagullFly", 2, "bruiser.YouStop", 2, "bruiser.Glare", 2,
                "base.com.DentiStretti", 1, "bruiser.ExtremelyViolentBlow", 1, "base.com.TartarugaSulMarciapiede", 1,
                "base.com.MattoneDelCantiere", 1);
        // Piera (opponent of match 2): simple hits and one defence, her L stays readable.
        list(8, STARTER_PIERA, "base.pino.TestataDaUltimoGiro", 2, "base.pino.GoingBerserk", 2, "base.pino.IlBanconeRegge", 2,
                "base.com.Spintone", 2);
        list(10, STARTER_PIERA, "base.pino.TestataDaUltimoGiro", 2, "base.pino.GoingBerserk", 2, "base.pino.IlBanconeRegge", 2,
                "base.com.Spintone", 2, "base.pino.OffroIo", 1, "base.com.FasciaturaColFazzolettaccio", 1);
        list(12, STARTER_PIERA, "base.pino.TestataDaUltimoGiro", 2, "base.pino.GoingBerserk", 2, "base.pino.IlBanconeRegge", 2,
                "base.com.Spintone", 2, "base.pino.OffroIo", 1, "base.com.FasciaturaColFazzolettaccio", 1,
                "base.pino.RuttoADistanzaSociale", 1, "base.items.AmaroNelBicchiereDiPlastica", 1);
    }

    /** Variant 108 (N = 8, «soft»): Spazienzio with more hits, Piera without her 35 HIT «Scompenso»; the lever of choice 4. */
    static final int SOFT8 = 108;

    static {
        SHORT.put(SOFT8, new LinkedHashMap<>());
        list(SOFT8, STARTER_SPAZIENZIO, "bruiser.SuperImpact", 2, "bruiser.SeagullFly", 2, "base.com.MattoneDelCantiere", 1,
                "bruiser.YouStop", 1, "bruiser.Glare", 1, "base.com.DentiStretti", 1);
        list(SOFT8, STARTER_PIERA, "base.pino.GoingBerserk", 2, "base.pino.IlBanconeRegge", 2, "base.com.Spintone", 2,
                "base.com.FasciaturaColFazzolettaccio", 1, "base.pino.OffroIo", 1);
        list(SOFT8, STARTER_MARA, "base.mara.Sgommata", 2, "base.mara.CinghiataDiTraverso", 1, "base.mara.SorpassoInCurva", 2,
                "base.mara.TraDueParaurti", 2, "base.com.Spintone", 1);
    }

    private static void list(int n, String deck, Object... pairs) {
        Map<String, Integer> cards = new LinkedHashMap<>();
        int total = 0;
        for (int i = 0; i < pairs.length; i += 2) {
            cards.put((String) pairs[i], (Integer) pairs[i + 1]);
            total += (Integer) pairs[i + 1];
        }
        if (total != n % 100) throw new IllegalStateException(deck + " N=" + n + ": " + total + " cards");
        SHORT.get(n).put(deck, cards);
    }

    /** The live set with every tutorial starter cut to its declared N-card list (other starters removed). Test-side only. */
    static Draft shortDraft(Draft live, int n) {
        ObjectNode root = (ObjectNode) live.json();
        ((ObjectNode) root.get("rules")).put("deckSize", n % 100);
        ArrayNode decks = JSON.createArrayNode();
        for (JsonNode deck : root.path("decks")) {
            Map<String, Integer> cards = SHORT.get(n).get(deck.path("id").asText());
            if (cards == null) continue;
            ObjectNode copy = deck.deepCopy();
            copy.set("cards", JSON.valueToTree(cards));
            decks.add(copy);
        }
        root.set("decks", decks);
        return Draft.parse(LIVE + " + ca-1m0 short " + n, root);
    }

    static final class Config {
        final String id;
        final Draft draft;
        final String[] decks; // seat order; seat 0 is the human seat
        final String humanLevel;
        String oppLevel = "N";
        /** CA-1m: the draft of each seat, when the seats differ (a {@code Mazzo} list per seat); null, every seat from {@link #draft}. */
        Draft[] seatDrafts;
        /** CA-1m2: the wrapper of the policy of each seat under {@code Bersagli} (CareerBersagli), by seat; null or absent, none. */
        java.util.Map<Integer, java.util.function.UnaryOperator<BotPolicy>> seatWrappers;

        Config opp(String level) { oppLevel = level; return this; }

        Config(String id, Draft draft, String humanLevel, String... decks) {
            this.id = id;
            this.draft = draft;
            this.humanLevel = humanLevel;
            this.decks = decks;
        }
    }

    static final class SeatObs {
        int entry = -1, lrPlays, lrFirstPlay = -1, exhausted = -1;
        final Set<String> seen = new TreeSet<>(), played = new TreeSet<>();
        Card chosen;
    }

    static final class GameObs {
        int turns, winner; // winner: seat index, -1 draw, -2 turn limit
        SeatObs[] seats;
        int firstDeath = -1;
    }

    static BotPolicy policy(Draft draft, String level, String deck) {
        if (level.equals("F")) return new RandomPolicy();
        String style = draft.characterBotStyle(draft.characterOf(deck));
        return new LethalAwarePolicy(new SoughtHitPolicy(ComPolicies.STYLES.get(style).get(), SoughtHitPolicy.Timing.ALWAYS));
    }

    static GameObs play(Config c, long seed) {
        Random source = new Random(seed);
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < c.decks.length; i++) {
            BotPolicy p = policy(c.draft, i == 0 ? c.humanLevel : c.oppLevel, c.decks[i]);
            if (c.seatWrappers != null && c.seatWrappers.containsKey(i)) p = c.seatWrappers.get(i).apply(p);
            players.add((c.seatDrafts == null ? c.draft : c.seatDrafts[i]).player(c.decks[i], "seat-" + (i + 1), new Random(source.nextLong()), p));
        }
        Game game = new Game(players, "ca-1m0", false);
        game.useRuleset(Ruleset.LIVE);
        GameObs o = new GameObs();
        o.seats = new SeatObs[c.decks.length];
        for (int i = 0; i < o.seats.length; i++) o.seats[i] = new SeatObs();
        SimulationRunner runner = new SimulationRunner(c.draft, Ruleset.LIVE);
        SimulationRunner.Result r = runner.continueGame(game, seed, false, g -> {}, (stage, g) -> {
            if (stage.equals("ROUND_READY")) {
                int turn = g.getTurn() + 1;
                for (int i = 0; i < o.seats.length; i++) {
                    SeatObs s = o.seats[i];
                    Player p = g.getPlayers().get("seat-" + (i + 1));
                    s.chosen = null;
                    if (g.isEliminated(p.getPlayerId())) continue;
                    for (Card card : p.getCardsInHand()) {
                        s.seen.add(card.getBindingName());
                        if (card.isLastResort() && s.entry < 0) s.entry = turn;
                    }
                    if (s.exhausted < 0 && p.getDeckSize() == 0) s.exhausted = turn;
                    for (Move m : g.getPendingMoves())
                        if (m.getPlayerId().equals(p.getPlayerId()) && !m.isVoid())
                            s.chosen = g.getCardFromHand(p.getPlayerId(), m.getPlayedCardName());
                }
            } else {
                for (Move m : g.getResolvedMoves()) {
                    int i = Integer.parseInt(m.getPlayerId().substring(5)) - 1;
                    SeatObs s = o.seats[i];
                    if (s.chosen == null || m.isVoid()) continue;
                    s.played.add(s.chosen.getBindingName());
                    if (s.chosen.isLastResort()) {
                        s.lrPlays++;
                        if (s.lrFirstPlay < 0) s.lrFirstPlay = g.getTurn();
                    }
                }
                if (o.firstDeath < 0)
                    for (Player p : g.getPlayers().values()) if (g.isEliminated(p.getPlayerId())) { o.firstDeath = g.getTurn(); break; }
            }
        });
        o.turns = r.turns;
        if (r.outcome == SimulationRunner.Outcome.TURN_LIMIT) o.winner = -2;
        else o.winner = game.getWinner().map(id -> Integer.parseInt(id.substring(5)) - 1).orElse(-1);
        return o;
    }

    // ---- statistics ----

    static double quantile(List<Integer> v, double q) {
        if (v.isEmpty()) return Double.NaN;
        List<Integer> s = new ArrayList<>(v);
        Collections.sort(s);
        double pos = q * (s.size() - 1);
        int lo = (int) Math.floor(pos), hi = (int) Math.ceil(pos);
        return s.get(lo) + (pos - lo) * (s.get(hi) - s.get(lo));
    }

    static Map<String, Object> dist(List<Integer> v) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("n", v.size());
        m.put("q1", quantile(v, .25));
        m.put("median", quantile(v, .5));
        m.put("q3", quantile(v, .75));
        m.put("p10", quantile(v, .10));
        m.put("p90", quantile(v, .90));
        m.put("mean", v.stream().mapToInt(Integer::intValue).average().orElse(Double.NaN));
        return m;
    }

    /** Share with its Wilson 95% interval. */
    static Map<String, Object> share(int k, int n) {
        Map<String, Object> m = new LinkedHashMap<>();
        double p = n == 0 ? Double.NaN : (double) k / n, z = 1.96;
        double d = 1 + z * z / n, centre = (p + z * z / (2.0 * n)) / d;
        double half = z * Math.sqrt(p * (1 - p) / n + z * z / (4.0 * n * n)) / d;
        m.put("k", k);
        m.put("n", n);
        m.put("p", round(p));
        m.put("ci95", List.of(round(centre - half), round(centre + half)));
        return m;
    }

    static double round(double x) { return Math.round(x * 10000) / 10000.0; }

    static Map<String, Object> summary(Config c, List<GameObs> games, long first) {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("config", c.id);
        s.put("source", c.draft.source);
        s.put("seats", Arrays.asList(c.decks));
        s.put("humanLevel", c.humanLevel);
        s.put("opponentLevel", c.oppLevel);
        s.put("games", games.size());
        s.put("seeds", first + "-" + (first + games.size() - 1));
        List<Integer> turns = new ArrayList<>(), firstDeath = new ArrayList<>(), anyEntry = new ArrayList<>();
        int[] wins = new int[c.decks.length];
        int draws = 0, limit = 0, anyLrEntered = 0, anyLrPlayed = 0;
        for (GameObs g : games) {
            turns.add(g.turns);
            if (g.firstDeath >= 0) firstDeath.add(g.firstDeath);
            if (g.winner >= 0) wins[g.winner]++; else if (g.winner == -1) draws++; else limit++;
            int e = Integer.MAX_VALUE;
            boolean played = false;
            for (SeatObs so : g.seats) {
                if (so.entry >= 0) e = Math.min(e, so.entry);
                played |= so.lrPlays > 0;
            }
            if (e != Integer.MAX_VALUE) { anyLrEntered++; anyEntry.add(e); }
            if (played) anyLrPlayed++;
        }
        int n = games.size();
        s.put("turns", dist(turns));
        if (c.decks.length > 2) s.put("firstDeathTurn", dist(firstDeath));
        s.put("humanWins", share(wins[0], n));
        List<Object> opp = new ArrayList<>();
        for (int i = 1; i < wins.length; i++) opp.add(Map.of("seat", c.decks[i], "wins", share(wins[i], n)));
        s.put("opponentWins", opp);
        s.put("draws", draws);
        s.put("turnLimit", limit);
        s.put("anyLastResortEntered", share(anyLrEntered, n));
        s.put("anyLastResortEntryTurn", dist(anyEntry));
        s.put("anyLastResortPlayed", share(anyLrPlayed, n));
        List<Object> seats = new ArrayList<>();
        for (int i = 0; i < c.decks.length; i++) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("seat", c.decks[i]);
            m.put("level", i == 0 ? c.humanLevel : c.oppLevel);
            List<Integer> entry = new ArrayList<>(), plays = new ArrayList<>(), firstPlay = new ArrayList<>();
            List<Double> ratio = new ArrayList<>();
            int entered = 0, playedLr = 0;
            Map<String, Integer> seen = new TreeMap<>(), played = new TreeMap<>();
            for (GameObs g : games) {
                SeatObs so = g.seats[i];
                if (so.entry >= 0) { entered++; entry.add(so.entry); ratio.add((double) so.entry / g.turns); }
                if (so.lrPlays > 0) { playedLr++; plays.add(so.lrPlays); firstPlay.add(so.lrFirstPlay); }
                so.seen.forEach(b -> seen.merge(b, 1, Integer::sum));
                so.played.forEach(b -> played.merge(b, 1, Integer::sum));
            }
            m.put("lastResortEntered", share(entered, n));
            m.put("lastResortEntryTurn", dist(entry));
            Collections.sort(ratio);
            m.put("entryOverLengthMedian", ratio.isEmpty() ? Double.NaN : round(ratio.get(ratio.size() / 2)));
            m.put("lastResortPlayed", share(playedLr, n));
            m.put("lastResortPlaysWhenPlayed", dist(plays));
            m.put("lastResortFirstPlayTurn", dist(firstPlay));
            Map<String, Object> cards = new TreeMap<>();
            for (String b : seen.keySet())
                cards.put(b, round((double) seen.get(b) / n) + " seen, " + round((double) played.getOrDefault(b, 0) / n) + " played");
            m.put("cardsGameShare", cards);
            seats.add(m);
        }
        s.put("bySeat", seats);
        return s;
    }

    @Test
    @EnabledIfSystemProperty(named = "sim.ca1m0", matches = ".+")
    void measure() throws Exception {
        Path out = Path.of(System.getProperty("sim.ca1m0"));
        Files.createDirectories(out);
        int games = Integer.getInteger("sim.ca1m0Games", 1000);
        long first = Long.getLong("sim.ca1m0Seed", 1L);
        int threads = Integer.getInteger("sim.ca1m0Threads", 4);
        String only = System.getProperty("sim.ca1m0Only", "");
        Draft live = Draft.load(List.of(LIVE));
        Map<Integer, Draft> shorts = new TreeMap<>();
        for (int n : SHORT.keySet()) shorts.put(n, shortDraft(live, n));
        List<Config> configs = new ArrayList<>();
        for (String lvl : new String[]{"N", "F"}) {
            configs.add(new Config("m1-full-" + lvl, live, lvl, STARTER_MARA, STARTER_SPAZIENZIO));
            configs.add(new Config("m2-full-" + lvl, live, lvl, STARTER_SPAZIENZIO, STARTER_PIERA));
            configs.add(new Config("m3-mara-full-" + lvl, live, lvl, STARTER_MARA, STARTER_SPAZIENZIO, STARTER_PIERA));
            configs.add(new Config("m3-spaz-full-" + lvl, live, lvl, STARTER_SPAZIENZIO, STARTER_MARA, STARTER_PIERA));
            for (int n : shorts.keySet()) {
                configs.add(new Config("m2-short" + n + "-" + lvl, shorts.get(n), lvl, STARTER_SPAZIENZIO, STARTER_PIERA));
                configs.add(new Config("m1-short" + n + "-" + lvl, shorts.get(n), lvl, STARTER_MARA, STARTER_SPAZIENZIO));
            }
        }
        // The «Facile in one match» lever: naive human seat against computers at Facile.
        configs.add(new Config("m1-full-F-oppF", live, "F", STARTER_MARA, STARTER_SPAZIENZIO).opp("F"));
        configs.add(new Config("m2-full-F-oppF", live, "F", STARTER_SPAZIENZIO, STARTER_PIERA).opp("F"));
        configs.add(new Config("m3-mara-full-F-oppF", live, "F", STARTER_MARA, STARTER_SPAZIENZIO, STARTER_PIERA).opp("F"));
        configs.add(new Config("m3-spaz-full-F-oppF", live, "F", STARTER_SPAZIENZIO, STARTER_MARA, STARTER_PIERA).opp("F"));
        for (int n : shorts.keySet())
            configs.add(new Config("m2-short" + n + "-F-oppF", shorts.get(n), "F", STARTER_SPAZIENZIO, STARTER_PIERA).opp("F"));
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            Map<String, Object> all = new LinkedHashMap<>();
            for (Config c : configs) {
                if (!only.isEmpty() && Arrays.stream(only.split(",")).noneMatch(c.id::startsWith)) continue;
                long t0 = System.nanoTime();
                List<Future<GameObs>> futures = new ArrayList<>();
                for (long seed = first; seed < first + games; seed++) {
                    long sd = seed;
                    futures.add(pool.submit(() -> play(c, sd)));
                }
                List<GameObs> played = new ArrayList<>();
                for (Future<GameObs> f : futures) played.add(f.get());
                Map<String, Object> s = summary(c, played, first);
                s.put("seconds", round((System.nanoTime() - t0) / 1e9));
                Files.writeString(out.resolve(c.id + ".json"), JSON.writeValueAsString(s));
                all.put(c.id, s);
                System.out.println("CA1M0 " + c.id + " turns=" + s.get("turns") + " human=" + s.get("humanWins"));
            }
            Map<String, Object> lists = new LinkedHashMap<>();
            SHORT.forEach((n, m) -> lists.put(String.valueOf(n), m));
            all.put("shortLists", lists);
            Files.writeString(out.resolve("all" + (only.isEmpty() ? "" : "-" + only.replace(',', '_')) + ".json"),
                    JSON.writeValueAsString(all));
        } finally {
            pool.shutdown();
        }
    }
}
