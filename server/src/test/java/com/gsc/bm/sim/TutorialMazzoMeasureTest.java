package com.gsc.bm.sim;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gsc.bm.career.TutorialSeats;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * CA-1m (DC43 (1)–(3)): the measurement of the three tutorial matches with {@code Mazzo} applied as the server applies it. Opt-in, never
 * in the ordinary run and never used by the application.
 * <p>
 * The seats come from {@link TutorialSeats}: the committed tutorial package with the three {@code Mazzo} and the lists under measurement,
 * read and checked by the career code and cut by {@code CareerDecks.mazzi}; each seat with a list plays a draft of its starter cut to that
 * list (so the two seats of match 2 can have different N, DC43 (2)), the others the live set. Computers at Facile (R01 2.7); the human seat
 * is the Normale (guided, G) or the Facile (naive, I). Four matches: 1 (Mara against Spazienzio), 2 (Spazienzio against Piera), the FFA
 * from Mara (3M) and from Spazienzio (3S).
 * <p>
 * Usage (from {@code server}): {@code mvn -o test -Dtest=TutorialMazzoMeasureTest -Dsim.ca1m=<out-dir> -Dsim.ca1mLists=<file>} with
 * optional {@code -Dsim.ca1mGames=2000 -Dsim.ca1mSeed=1 -Dsim.ca1mThreads=4}. The file is
 * {@code {"sets": {"<set>": {"matches": ["1","2","3M","3S"], "1": {starter: {binding: copies}}, "2": {...}, "3": {...}}}}}; game k of a
 * configuration uses seed first + k, the same seeds in every configuration. Each configuration is judged against the thresholds of
 * DC43 (1): win shares on the lower Wilson bound, draw shares (maxima) on the upper one.
 * <p>
 * CA-1m2 (DC44): a set may carry {@code "bersagli": {"chi": "['computer']", "verso": "['computer']"}}, or a list of such pairs (DC45 (2):
 * {@code verso} per computer): in the FFA the computers then play with the {@code Bersagli} wrappers the server gives them
 * ({@code TutorialSeats.bersagli}); in match 1 the naive draw cap is 13% (DC44 (2), raised by DC46 (3)).
 */
class TutorialMazzoMeasureTest {

    static final ObjectMapper JSON = new ObjectMapper();

    /** The four matches: player character, then the opponents in the order of the package (the FFA: {@code altriFra}). */
    static final Map<String, List<String>> MATCHES = new LinkedHashMap<>();

    static {
        MATCHES.put("1", List.of("mara", "spazienzio"));
        MATCHES.put("2", List.of("spazienzio", "piera"));
        MATCHES.put("3M", List.of("mara", "spazienzio", "piera"));
        MATCHES.put("3S", List.of("spazienzio", "mara", "piera"));
    }

    /** A draft of the live set with the one deck {@code starter}, whose regular cards are {@code regular}. */
    static Draft seatDraft(Draft live, String starter, List<String> regular) {
        ObjectNode root = (ObjectNode) live.json();
        ((ObjectNode) root.get("rules")).put("deckSize", regular.size());
        Map<String, Integer> cards = new LinkedHashMap<>();
        for (String b : regular) cards.merge(b, 1, Integer::sum);
        ArrayNode decks = JSON.createArrayNode();
        for (JsonNode deck : root.path("decks")) {
            if (!deck.path("id").asText().equals(starter)) continue;
            ObjectNode copy = deck.deepCopy();
            copy.set("cards", JSON.valueToTree(cards));
            decks.add(copy);
        }
        root.set("decks", decks);
        return Draft.parse(TutorialMeasureTest.LIVE + " + ca-1m Mazzo " + starter + " " + regular.size(), root);
    }

    static final class Judged {
        final Map<String, Object> summary;
        final Map<String, Object> checks = new LinkedHashMap<>();
        boolean pass = true;

        Judged(Map<String, Object> summary) { this.summary = summary; }

        void check(String name, double value, String op, double threshold) {
            boolean ok = op.equals(">=") ? value >= threshold : value <= threshold;
            checks.put(name, Map.of("value", value, "op", op, "threshold", threshold, "pass", ok));
            pass &= ok;
        }
    }

    @SuppressWarnings("unchecked")
    static double lo(Object share) { return ((List<Double>) ((Map<String, Object>) share).get("ci95")).get(0); }

    @SuppressWarnings("unchecked")
    static double hi(Object share) { return ((List<Double>) ((Map<String, Object>) share).get("ci95")).get(1); }

    @SuppressWarnings("unchecked")
    static Judged judge(String match, String level, TutorialMeasureTest.Config c, List<TutorialMeasureTest.GameObs> games, long first,
                        List<String> playerList) {
        Map<String, Object> s = TutorialMeasureTest.summary(c, games, first);
        int n = games.size(), wins = 0, wins3 = 0, draws = 0;
        for (TutorialMeasureTest.GameObs g : games) {
            if (g.winner == 0) { wins++; if (g.turns >= 3) wins3++; }
            if (g.winner == -1 || g.winner == -2) draws++;
        }
        s.put("drawsOrLimit", TutorialMeasureTest.share(draws, n));
        s.put("winsWithThreeTurns", TutorialMeasureTest.share(wins3, wins));
        Judged j = new Judged(s);
        boolean ffa = match.startsWith("3"), guided = level.equals("G");
        if (guided) {
            j.check("humanWins.lo", lo(s.get("humanWins")), ">=", 0.95);
            j.check("draws.hi", hi(s.get("drawsOrLimit")), "<=", 0.02);
        } else {
            j.check("humanWins.lo", lo(s.get("humanWins")), ">=", ffa ? 0.60 : 0.70);
            // CA-1m2 (DC44 (2), DC46 (3)): in match 1 alone the draw cap of the naive player rises to 13%.
            j.check("draws.hi", hi(s.get("drawsOrLimit")), "<=", match.equals("1") ? 0.13 : 0.05);
        }
        j.check("winsWithThreeTurns.lo", lo(s.get("winsWithThreeTurns")), ">=", 0.99);
        double median = (Double) ((Map<String, Object>) s.get("turns")).get("median");
        if (match.equals("1")) j.check("turns.median", median, ">=", 5);
        if (ffa) j.check("turns.median", median, ">=", 7);
        if (match.equals("2")) {
            Map<String, Object> seat0 = (Map<String, Object>) ((List<Object>) s.get("bySeat")).get(0);
            j.check("playerLastResortEntered.lo", lo(seat0.get("lastResortEntered")), ">=", 0.75);
            double entry = (Double) ((Map<String, Object>) seat0.get("lastResortEntryTurn")).get("median");
            j.check("playerLastResortEntryTurn.median>=", entry, ">=", 6);
            j.check("playerLastResortEntryTurn.median<=", entry, "<=", 8);
            if (guided) j.check("playerLastResortPlayed.lo", lo(seat0.get("lastResortPlayed")), ">=", 0.60);
            // The cards to teach: every card of the player's list passes in hand.
            Map<String, Integer> seen = new TreeMap<>();
            for (TutorialMeasureTest.GameObs g : games) for (String b : g.seats[0].seen) seen.merge(b, 1, Integer::sum);
            double worst = 1;
            String worstCard = null;
            for (String b : new TreeSet<>(playerList)) {
                Map<String, Object> sh = TutorialMeasureTest.share(seen.getOrDefault(b, 0), n);
                if (lo(sh) < worst) { worst = lo(sh); worstCard = b; }
            }
            s.put("playerListSeenWorst", Map.of("card", String.valueOf(worstCard), "lo", worst));
            j.check("playerListSeen.lo", worst, ">=", 0.95);
        }
        s.put("checks", j.checks);
        s.put("pass", j.pass);
        return j;
    }

    @Test
    @EnabledIfSystemProperty(named = "sim.ca1m", matches = ".+")
    void measure() throws Exception {
        Path out = Path.of(System.getProperty("sim.ca1m"));
        Files.createDirectories(out);
        JsonNode file = JSON.readTree(Path.of(System.getProperty("sim.ca1mLists")).toFile());
        int games = Integer.getInteger("sim.ca1mGames", 2000);
        long first = Long.getLong("sim.ca1mSeed", 1L);
        int threads = Integer.getInteger("sim.ca1mThreads", 4);
        Draft live = Draft.load(List.of(TutorialMeasureTest.LIVE));
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        Map<String, Object> all = new LinkedHashMap<>();
        int configurations = 0;
        try {
            for (Iterator<Map.Entry<String, JsonNode>> it = file.path("sets").fields(); it.hasNext(); ) {
                Map.Entry<String, JsonNode> set = it.next();
                Map<String, Map<String, Map<String, Integer>>> lists = TutorialSeats.lists(set.getValue());
                lists.keySet().retainAll(Set.of("1", "2", "3"));
                for (JsonNode m : set.getValue().path("matches")) {
                    String match = m.asText();
                    List<String> cast = MATCHES.get(match);
                    Map<Integer, List<String>> seats = TutorialSeats.seats(lists, Integer.parseInt(match.substring(0, 1)), cast.get(0),
                            cast.subList(1, cast.size()));
                    String[] decks = new String[cast.size()];
                    Draft[] drafts = new Draft[cast.size()];
                    for (int i = 0; i < cast.size(); i++) {
                        decks[i] = TutorialSeats.starter(cast.get(i));
                        drafts[i] = seats.containsKey(i) ? seatDraft(live, decks[i], seats.get(i)) : live;
                    }
                    for (String level : new String[]{"G", "I"}) {
                        String id = set.getKey() + "-" + match + "-" + level;
                        TutorialMeasureTest.Config c = new TutorialMeasureTest.Config(id, live, level.equals("G") ? "N" : "F", decks).opp("F");
                        c.seatDrafts = drafts;
                        // CA-1m2 (DC44 (1)): in the FFA, the computers' policies wrapped by Bersagli as the server wraps them.
                        JsonNode b = set.getValue().get("bersagli");
                        List<List<String>> chiVerso = new ArrayList<>();
                        if (b != null) for (JsonNode x : b.isArray() ? b : JSON.createArrayNode().add(b))
                            chiVerso.add(List.of(x.path("chi").asText(), x.path("verso").asText()));
                        if (!chiVerso.isEmpty() && match.startsWith("3"))
                            c.seatWrappers = TutorialSeats.bersagli(lists, chiVerso, cast.get(0), cast.subList(1, cast.size()));
                        long t0 = System.nanoTime();
                        List<Future<TutorialMeasureTest.GameObs>> futures = new ArrayList<>();
                        for (long seed = first; seed < first + games; seed++) {
                            long sd = seed;
                            futures.add(pool.submit(() -> TutorialMeasureTest.play(c, sd)));
                        }
                        List<TutorialMeasureTest.GameObs> played = new ArrayList<>();
                        for (Future<TutorialMeasureTest.GameObs> f : futures) played.add(f.get());
                        Judged j = judge(match, level, c, played, first, seats.getOrDefault(0, List.of()));
                        Map<String, Object> s = j.summary;
                        Map<String, Object> seatLists = new LinkedHashMap<>();
                        for (int i = 0; i < decks.length; i++) seatLists.put(decks[i], seats.containsKey(i) ? seats.get(i).size() : "starter");
                        s.put("seatDecks", seatLists);
                        s.put("bersagli", c.seatWrappers == null ? null : Map.of("seats", new TreeSet<>(c.seatWrappers.keySet()),
                                "chiVerso", chiVerso));
                        s.put("seconds", TutorialMeasureTest.round((System.nanoTime() - t0) / 1e9));
                        Files.writeString(out.resolve(id + ".json"), JSON.writeValueAsString(s));
                        all.put(id, s);
                        configurations++;
                        System.out.println("CA1M " + id + " pass=" + j.pass + " human=" + s.get("humanWins") + " draws=" + s.get("drawsOrLimit")
                                + " turns=" + ((Map<?, ?>) s.get("turns")).get("median") + " checks=" + j.checks);
                    }
                }
            }
            all.put("lists", JSON.convertValue(file, Map.class));
            all.put("configurations", configurations);
            all.put("gamesPerConfiguration", games);
            all.put("seeds", first + "-" + (first + games - 1));
            Files.writeString(out.resolve("all.json"), JSON.writeValueAsString(all));
        } finally {
            pool.shutdown();
        }
    }
}
