package com.gsc.bm.economy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.conf.db.ApplicationDatabase;
import com.gsc.bm.repo.external.MatchEventRepository;
import com.gsc.bm.service.catalog.LiveSet;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import javax.sql.DataSource;
import java.io.File;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * EC-1b: one server's economy on a real SQLite file, and finalized matches and career facts written as the archive and the careers write
 * them (LOG003/LOG004 through {@link MatchEventRepository#commit}, CAR002 opened then closed whole, CAR003 inserted). Instants are taken
 * after the switch of V009, which is «now» when the file is created, so the tests never depend on the date they run.
 */
final class EconomyRewardsFixture {

    static final ZoneId ROME = ZoneId.of("Europe/Rome");
    static final ObjectMapper MAPPER = new ObjectMapper();
    private static LiveSet live;
    private static Map<String, String> rarity;

    static synchronized LiveSet live() throws Exception {
        if (live == null) live = new LiveSet();
        return live;
    }

    /** binding → rarity, read from the live set file with Jackson (independent of cards.sqlite and of the server's loader). */
    static synchronized Map<String, String> rarity() throws Exception {
        if (rarity == null) {
            Map<String, String> out = new HashMap<>();
            for (JsonNode c : MAPPER.readTree(new File("src/main/resources/sets/base.json")).path("cards"))
                out.put(c.path("binding").asText(), c.path("rarity").asText());
            rarity = out;
        }
        return rarity;
    }

    /** A clock that can be moved: the instant of the endowments and of the ECO004 rows. */
    static final class Settable extends Clock {
        Instant now;
        Settable(Instant now) { this.now = now; }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public synchronized Instant instant() { return now; }
    }

    final Path file;
    final JdbcTemplate jdbc;
    final DataSource source;
    final EconomyLedger ledger;
    final EconomyService economy;
    final MatchEventRepository events;
    final SetCards cards;
    final EconomyRewards rewards;
    final Settable clock;
    final Instant on;

    /** A start of the server on {@code file}: migrations, then the economy; the clock at {@code at}, or at the switch plus a minute. */
    EconomyRewardsFixture(Path file, Instant at, long seed) throws Exception {
        this(file, at, seed, null);
    }

    /** As above, with the ledger {@code custom} builds on the connection pool of this start (null: the real one). */
    EconomyRewardsFixture(Path file, Instant at, long seed, java.util.function.Function<JdbcTemplate, EconomyLedger> custom) throws Exception {
        this.file = file;
        this.source = ApplicationDatabase.open(file);
        this.jdbc = new JdbcTemplate(source);
        this.on = Instant.parse(jdbc.queryForObject("SELECT T_AT FROM ECO005_SWITCHES WHERE T_NAME='premi'", String.class));
        this.clock = new Settable(at != null ? at : on.plusSeconds(60));
        this.ledger = custom != null ? custom.apply(jdbc) : new EconomyLedger(jdbc);
        DataSourceTransactionManager tm = new DataSourceTransactionManager(source);
        this.economy = new EconomyService(ledger, live(), tm, clock);
        this.events = new MatchEventRepository(jdbc);
        this.cards = new SetCards(live(), rarity());
        this.rewards = new EconomyRewards(jdbc, ledger, economy, events, cards, tm, clock, MAPPER, new Random(seed));
    }

    /** The day {@code days} after the day of the switch, in Rome, at {@code hh:mm:ss}. */
    Instant rome(int days, String time) {
        LocalDate day = switchDay().plusDays(days);
        return day.atTime(LocalTime.parse(time)).atZone(ROME).toInstant();
    }

    private LocalDate switchDay() { return on.atZone(ROME).toLocalDate(); }

    void account(String user) { jdbc.update("INSERT INTO USR001_CREDENTIALS VALUES (?,NULL,'synthetic-hash','USER')", user); }

    // ---- Matches ----

    static Map<String, Object> fields(Object... kv) {
        Map<String, Object> out = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) out.put((String) kv[i], kv[i + 1]);
        return out;
    }

    private static String json(Object o) {
        try { return MAPPER.writeValueAsString(o); }
        catch (Exception e) { throw new IllegalStateException(e); }
    }

    /** A finalized match (see {@link MatchWriter#match}). */
    void match(String gameId, String mode, String human, List<String> levels, int turns, String outcome, Instant end) {
        new MatchWriter(events).match(gameId, mode, human, levels, turns, outcome, end);
    }

    /** Writes the events of matches as the archive does, through {@link MatchEventRepository#commit}. */
    static final class MatchWriter {
        private final MatchEventRepository repository;

        MatchWriter(MatchEventRepository repository) { this.repository = repository; }

        /**
         * A finalized match of {@code human} against computers at {@code levels} (null for a level the archive writes as null): the human
         * moves and a round follows {@code turns} times. {@code outcome}: vittoria, sconfitta, pareggio, forfait or riavvio.
         */
        void match(String gameId, String mode, String human, List<String> levels, int turns, String outcome, Instant end) {
            List<String> events = start(mode, human, levels, turns, end);
            Map<String, Object> forfeits = new LinkedHashMap<>();
            Object winner = null;
            Map<String, Object> data = new LinkedHashMap<>();
            switch (outcome) {
                case "vittoria": winner = human; break;
                case "sconfitta": winner = "com0"; break;
                case "forfait": forfeits.put(human, "leave"); winner = "com0"; break;
                case "riavvio": data.put("outcomeReason", "riavvio server"); break;
                default: break;
            }
            data.put("forfeits", forfeits);
            data.put("outcome", fields("over", true, "result", winner == null ? "draw" : "win", "winner", winner));
            events.add(json(fields("kind", "OUTCOME", "recordedAt", end.toString(), "data", data)));
            commit(gameId, events);
        }

        /** A match still playing (no OUTCOME), as a stop leaves it. */
        void open(String gameId, String mode, String human, List<String> levels, int turns, Instant end) {
            commit(gameId, start(mode, human, levels, turns, end));
        }

        private static List<String> start(String mode, String human, List<String> levels, int turns, Instant end) {
            List<Map<String, Object>> players = new ArrayList<>();
            players.add(fields("playerId", human, "controller", "human"));
            List<Map<String, Object>> computers = new ArrayList<>();
            for (int i = 0; i < levels.size(); i++) {
                players.add(fields("playerId", "com" + i, "controller", "computer"));
                computers.add(fields("playerId", "com" + i, "level", levels.get(i), "policy", "x"));
            }
            List<String> events = new ArrayList<>();
            Instant start = end.minusSeconds(600);
            events.add(json(fields("kind", "INITIAL", "recordedAt", start.toString(), "data", fields("versions", Map.of(),
                    "configuration", fields("computers", computers), "state", fields("mode", mode, "players", players)))));
            for (int t = 0; t < turns; t++) {
                events.add(json(fields("kind", "MOVE_ACCEPTED", "recordedAt", start.plusSeconds(t * 10L + 1).toString(),
                        "data", fields("playerId", human))));
                events.add(json(fields("kind", "MOVE_ACCEPTED", "recordedAt", start.plusSeconds(t * 10L + 2).toString(),
                        "data", fields("playerId", "com0"))));
                events.add(json(fields("kind", "ROUND_COMMITTED", "recordedAt", start.plusSeconds(t * 10L + 3).toString(), "data", Map.of())));
            }
            return events;
        }

        private void commit(String gameId, List<String> events) {
            List<MatchEventRepository.Entry> entries = new ArrayList<>();
            String previous = "";
            for (int i = 0; i < events.size(); i++) {
                MatchEventRepository.Entry e = new MatchEventRepository.Entry(gameId, i, previous, events.get(i));
                entries.add(e);
                previous = e.getHash();
            }
            repository.commit(gameId, entries);
        }
    }

    /** A valid quick match against a Normale, three turns. */
    void quick(String gameId, String human, String outcome, Instant end) {
        match(gameId, "quick1vCom", human, List.of("NORMALE"), 3, outcome, end);
    }

    /**
     * A career match as F3 writes it: the CAR002 row before the first event, the events, then the row closed whole ({@code close}: false
     * leaves it open, as before the career settled it).
     */
    void career(String gameId, String user, boolean rewards, String outcome, int turns, boolean valid, Instant end, boolean close) {
        jdbc.update("INSERT INTO CAR002_MATCHES(C_GAME_ID,C_USERNAME,C_CAREER,N_VERSION,N_RUN,C_NODE,N_STEP,N_ATTEMPT,C_ALLY,T_DECK," +
                        "J_OPPONENTS,T_MODE,T_LEVEL,J_MODIFIERS,T_STARTED_AT,N_REWARDS) VALUES (?,?,?,1,1,'n',0,1,'a','starter-mara','[]'," +
                        "'career1vCom','NORMALE','[]',?,?)", gameId, user, rewards ? "principale" : "prova", end.minusSeconds(600).toString(),
                rewards ? 1 : 0);
        match(gameId, "career1vCom", user, List.of("NORMALE"), turns, outcome, end);
        if (close) closeCareer(gameId, outcome, turns, valid, end);
    }

    /**
     * CA-1m: a match of the tutorial as the career writes it (R01 2.7): computer at Facile, rewards on, closed with the career's validity
     * (DC42, DC43 (6): a victory with at least 3 turns is valid, the rest is not, for the level).
     */
    void tutorial(String gameId, String user, String outcome, int turns, Instant end) {
        boolean valid = "vittoria".equals(outcome) && turns >= 3;
        jdbc.update("INSERT INTO CAR002_MATCHES(C_GAME_ID,C_USERNAME,C_CAREER,N_VERSION,N_RUN,C_NODE,N_STEP,N_ATTEMPT,C_ALLY,T_DECK," +
                "J_OPPONENTS,T_MODE,T_LEVEL,J_MODIFIERS,T_STARTED_AT,N_REWARDS) VALUES (?,?,'tutorial',1,1,'n',0,1,'a','starter-mara','[]'," +
                "'career1vCom','FACILE','[]',?,1)", gameId, user, end.minusSeconds(600).toString());
        match(gameId, "career1vCom", user, List.of("FACILE"), turns, outcome, end);
        jdbc.update("UPDATE CAR002_MATCHES SET T_ENDED_AT=?, T_OUTCOME=?, N_PLAYER_TURNS=?, N_VALID=?, T_VALIDITY_REASON=? WHERE C_GAME_ID=?",
                end.toString(), outcome, turns, valid ? 1 : 0, valid ? "valida" : "vittoria".equals(outcome) ? "meno di 3 turni del giocatore"
                        : "livello sotto Normale", gameId);
    }

    void closeCareer(String gameId, String outcome, int turns, boolean valid, Instant end) {
        jdbc.update("UPDATE CAR002_MATCHES SET T_ENDED_AT=?, T_OUTCOME=?, N_PLAYER_TURNS=?, N_VALID=?, T_VALIDITY_REASON=? WHERE C_GAME_ID=?",
                end.toString(), outcome, turns, valid ? 1 : 0, valid ? "valida" : "meno di 3 turni del giocatore", gameId);
    }

    /** A fact of CAR003 as F5 writes it. */
    void fact(String user, String key, String gameId, Instant at, String data) {
        String kind = key.substring(0, key.indexOf(':'));
        jdbc.update("INSERT INTO CAR003_FACTS(C_USERNAME,C_KEY,T_KIND,C_CAREER,N_VERSION,C_NODE,C_GAME_ID,T_AT,T_DAY,T_WEEK,J_DATA) " +
                        "VALUES (?,?,?,'principale',1,'n',?,?,?,?,?)", user, key, kind, gameId, at.toString(),
                at.atZone(ROME).toLocalDate().toString(), "w", data == null ? "{}" : data);
    }

    // ---- Reading what was written ----

    /** origin → movements (asset/set/item=qty) of the account, in writing order. */
    Map<String, List<String>> written(String user) {
        Map<String, List<String>> out = new LinkedHashMap<>();
        for (EconomyLedger.Stored op : ledger.operations(user)) {
            List<String> m = new ArrayList<>();
            for (EconomyLedger.Movement x : ledger.movements(op.id)) m.add(x.toString());
            out.put(op.origin, m);
        }
        return out;
    }

    /** The movements of one origin, or null if it was never written. */
    List<String> of(String user, String origin) { return written(user).get(origin); }

    long tappi(String user, String origin) {
        List<String> m = of(user, origin);
        if (m == null) return -1;
        long sum = 0;
        for (String s : m) if (s.startsWith("TAPPI/")) sum += Long.parseLong(s.substring(s.indexOf('=') + 1));
        return sum;
    }

    /** ECO004 for a match: result and reason, or null if not settled. */
    String settlement(String gameId) {
        List<Map<String, Object>> r = jdbc.queryForList("SELECT T_RESULT, T_REASON FROM ECO004_SETTLED_MATCHES WHERE C_GAME_ID=?", gameId);
        return r.isEmpty() ? null : r.get(0).get("T_RESULT") + "/" + r.get(0).get("T_REASON");
    }

    int count(String table) { return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class); }
}
