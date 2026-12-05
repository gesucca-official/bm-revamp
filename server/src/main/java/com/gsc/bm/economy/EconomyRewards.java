package com.gsc.bm.economy;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.calendar.RomeCalendar;
import com.gsc.bm.economy.EconomyLedger.Movement;
import com.gsc.bm.economy.EconomyLedger.Operation;
import com.gsc.bm.repo.external.MatchEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * EC-1b (EC-1p §3–§4, R06a 2.6, E11, E12, E14): turns the concluded matches and the career facts into movements of the ledger, once.
 * <p>
 * <b>What it reads.</b> The matches finalized in LOG004 (OUTCOME durable in LOG003) that ECO004 does not hold yet, in order of end; for a
 * career match also its CAR002 row, closed by the career, and its CAR003 facts; the facts of the careers not yet credited. It never writes
 * the archive, the careers or their facts.
 * <p>
 * <b>When.</b> At startup after the archive closed the interrupted matches ({@code @DependsOn}), every second like the archive's
 * {@code retryPending}, and before every read of the economy ({@link EconomyService}). One IMMEDIATE transaction per match, after and
 * separate from the transaction of its outcome: the operations of the match, its daily and weekly missions, the facts of the match and its
 * ECO004 row. A failure writes nothing of that match and is retried; an error never stops the archive or the start. A career match whose
 * row is still open waits, and so do the later matches of the same player, so the ladder is settled in order of end.
 * <p>
 * <b>Rewards</b> (amounts in {@link RewardAmounts}): a valid match ({@link MatchValidity}; for a career match its CAR002 validity) of a
 * rewarded mode writes {@code partita:<gameId>} with its ladder tappi (even none) and its result, closes the oldest open daily mission and,
 * at the seventh win of the week, the weekly mission. Facts: {@code ripetizione:<gameId>} (tappi within the daily cap; only from the switch),
 * {@code fatto:vittoria:…} (the node offer of three cards), {@code fatto:tappa:<id>} (the milestone), {@code sblocco:starter-…} → the
 * operation {@code starter:<starter>}, nothing if the account already owns it. Facts written before the switch: only the one-off ones (E12).
 * After every copy written the complete set is checked. The trial career and the profile {@code bozza} give nothing.
 * <p>
 * CA-1m (DC43 (6), R06a 2.7): a valid row of the tutorial writes no {@code partita:} (no ladder, mission or weekly win): its ECO004 row says
 * {@value #TUTORIAL_FACTS}, and only the facts of the match are applied (the career writes no repetition for the tutorial).
 */
@Service
@Profile("!bozza")
@DependsOn("matchArchiveService")
public class EconomyRewards {

    /** The switch of V009 (ECO005). */
    static final String SWITCH = "premi";
    static final String CREDITED = "accreditata", NO_REWARD = "senza-premio";
    static final String BEFORE = "prima dell'accensione", MODE = "modalità senza premi", RESTART = "draw da riavvio",
            TRIAL = "carriera senza premi", TUTORIAL_FACTS = "tutorial: solo i fatti di prima vittoria", NO_ACCOUNT = "account inesistente", NO_ROW = "partita di carriera senza riga",
            NOT_ONE_HUMAN = "non un solo giocatore", VALID = "valida";
    /** CA-1m (DC43 (6), R06a 2.7): the career whose valid victories give only the facts of the first victory of the node. */
    static final String TUTORIAL = com.gsc.bm.career.CareerService.TUTORIAL;
    /** The fact kinds that can give a reward; {@code achievement} and {@code interfaccia} never do (modello 1.0 §5, open). */
    private static final List<String> REWARDED_FACTS = List.of("vittoria", "tappa", "sblocco", "ripetizione");

    private static final Logger LOG = LoggerFactory.getLogger(EconomyRewards.class);

    /** A finalized match not yet settled. */
    static final class Pending {
        final String gameId, mode;
        final List<String> humans;
        final JsonNode outcome;
        final Instant end;

        Pending(String gameId, String mode, List<String> humans, JsonNode outcome) {
            this.gameId = gameId;
            this.mode = mode;
            this.humans = humans;
            this.outcome = outcome;
            this.end = Instant.parse(outcome.path("recordedAt").asText());
        }
    }

    /** A fact of CAR003. */
    static final class Fact {
        final long id;
        final String username, key, kind, gameId;
        final Instant at;
        final JsonNode data;

        Fact(long id, String username, String key, String kind, String gameId, Instant at, JsonNode data) {
            this.id = id;
            this.username = username;
            this.key = key;
            this.kind = kind;
            this.gameId = gameId;
            this.at = at;
            this.data = data;
        }
    }

    private final JdbcTemplate jdbc;
    private final EconomyLedger ledger;
    private final EconomyService economy;
    private final MatchEventRepository events;
    private final SetCards cards;
    private final TransactionTemplate transactions;
    private final Clock clock;
    private final ObjectMapper mapper;
    private final Random random;
    /** What was already logged as failing or waiting, so a retry every second does not log again. */
    private final Set<String> logged = Collections.synchronizedSet(new HashSet<>());

    @Autowired
    public EconomyRewards(@Qualifier("applicationJdbc") JdbcTemplate jdbc, EconomyLedger ledger, EconomyService economy,
                          MatchEventRepository events, SetCards cards,
                          @Qualifier("externalDbTransactionManager") PlatformTransactionManager transactions, Clock clock,
                          ObjectMapper mapper) {
        this(jdbc, ledger, economy, events, cards, transactions, clock, mapper, new SecureRandom());
    }

    EconomyRewards(JdbcTemplate jdbc, EconomyLedger ledger, EconomyService economy, MatchEventRepository events, SetCards cards,
                   PlatformTransactionManager transactions, Clock clock, ObjectMapper mapper, Random random) {
        this.jdbc = jdbc;
        this.ledger = ledger;
        this.economy = economy;
        this.events = events;
        this.cards = cards;
        this.transactions = new TransactionTemplate(transactions);
        this.clock = clock;
        this.mapper = mapper;
        this.random = random;
    }

    /** At startup, after the archive closed the interrupted matches: what is due is settled (a stop between outcome and credit too). */
    @PostConstruct
    public void start() {
        try {
            int n = settleAll();
            LOG.info("EC-1b: rewards settled at startup, {} matches and facts", n);
        } catch (RuntimeException e) {
            LOG.error("EC-1b: rewards not settled at startup; retried every second", e);
        }
    }

    /** Every second, like the archive's retry: a match finalized meanwhile, a career row closed later, a fact of an action. */
    @Scheduled(fixedDelayString = "${app.economy.settle-ms:1000}")
    public void sweep() {
        try { settleAll(); }
        catch (RuntimeException e) { if (logged.add("sweep")) LOG.error("EC-1b: rewards sweep failed; retried", e); }
    }

    /** The instant of the switch «premi» (V009), or null before it. */
    Instant switchedOn() {
        List<String> at = jdbc.queryForList("SELECT T_AT FROM ECO005_SWITCHES WHERE T_NAME=?", String.class, SWITCH);
        return at.isEmpty() ? null : Instant.parse(at.get(0));
    }

    /** Settles every match and fact due, in order of end; the number of matches and facts settled. Idempotent. */
    public synchronized int settleAll() {
        Instant on = switchedOn();
        if (on == null) return 0;
        int settled = 0;
        Set<String> waiting = new HashSet<>();
        for (Pending p : pendingMatches()) {
            if (!Collections.disjoint(p.humans, waiting)) continue;
            try {
                Boolean done = settle(p, on);
                if (done == null) {
                    waiting.addAll(p.humans);
                    if (logged.add("wait:" + p.gameId)) LOG.info("EC-1b: match {} waits for its career row", p.gameId);
                } else {
                    if (done) settled++;
                    logged.remove("fail:" + p.gameId);
                }
            } catch (RuntimeException | IOException e) {
                waiting.addAll(p.humans);
                if (logged.add("fail:" + p.gameId)) LOG.error("EC-1b: match {} not settled; retried every second", p.gameId, e);
            }
        }
        for (Fact f : pendingFacts()) {
            try {
                if (settle(f, on)) settled++;
                logged.remove("fail:" + f.username + ":" + f.key);
            } catch (RuntimeException e) {
                if (logged.add("fail:" + f.username + ":" + f.key))
                    LOG.error("EC-1b: fact {} of {} not settled; retried every second", f.key, f.username, e);
            }
        }
        return settled;
    }

    // ---- Matches ----

    private List<Pending> pendingMatches() {
        List<Pending> out = jdbc.query("SELECT r.C_GAME_ID, r.T_MODE, r.J_HUMANS, e.J_EVENT FROM LOG004_MATCH_REGISTRY r " +
                "JOIN LOG003_MATCH_EVENTS e ON e.C_GAME_ID = r.C_GAME_ID AND e.N_SEQUENCE = r.N_OUTCOME_SEQUENCE " +
                "WHERE r.N_OUTCOME_SEQUENCE IS NOT NULL " +
                "AND NOT EXISTS (SELECT 1 FROM ECO004_SETTLED_MATCHES s WHERE s.C_GAME_ID = r.C_GAME_ID)", (r, n) -> {
            try {
                List<String> humans = new ArrayList<>();
                for (JsonNode h : mapper.readTree(r.getString(3))) humans.add(h.asText());
                return new Pending(r.getString(1), r.getString(2), humans, mapper.readTree(r.getString(4)));
            } catch (IOException e) {
                throw new IllegalStateException("Invalid finalized match " + r.getString(1), e);
            }
        });
        out.sort(Comparator.comparing((Pending p) -> p.end).thenComparing(p -> p.gameId));
        return out;
    }

    /**
     * Settles one match: true if this call settled it, false if it was already settled, null if it must wait (a career match whose row is
     * still open).
     */
    Boolean settle(Pending p, Instant on) throws IOException {
        String human = p.humans.size() == 1 ? p.humans.get(0) : null;
        JsonNode data = p.outcome.path("data");
        String reason = null, outcome = null;
        int turns = 0;
        if (p.end.isBefore(on)) reason = BEFORE;
        else if (!MatchValidity.REWARDED_MODES.contains(p.mode)) reason = MODE;
        else if (human == null) reason = NOT_ONE_HUMAN;
        else if (MatchValidity.RESTART.equals(data.path("outcomeReason").asText(null))) reason = RESTART;
        else if (MatchValidity.career(p.mode)) {
            List<Map<String, Object>> rows = jdbc.queryForList("SELECT C_USERNAME, C_CAREER, N_REWARDS, T_OUTCOME, N_PLAYER_TURNS, N_VALID, " +
                    "T_VALIDITY_REASON FROM CAR002_MATCHES WHERE C_GAME_ID=?", p.gameId);
            if (rows.isEmpty()) reason = NO_ROW;
            else {
                Map<String, Object> row = rows.get(0);
                if (row.get("T_OUTCOME") == null) return null;
                human = (String) row.get("C_USERNAME");
                outcome = (String) row.get("T_OUTCOME");
                turns = ((Number) row.get("N_PLAYER_TURNS")).intValue();
                if (((Number) row.get("N_REWARDS")).intValue() != 1) reason = TRIAL;
                else if (MatchValidity.RIAVVIO.equals(outcome)) reason = RESTART;
                else if (((Number) row.get("N_VALID")).intValue() != 1) reason = (String) row.get("T_VALIDITY_REASON");
                else if (TUTORIAL.equals(row.get("C_CAREER"))) reason = TUTORIAL_FACTS;
            }
        } else {
            List<JsonNode> read = new ArrayList<>();
            for (MatchEventRepository.Entry e : events.read(p.gameId)) read.add(mapper.readTree(e.getJson()));
            outcome = MatchValidity.outcome(data, human);
            turns = MatchValidity.turns(read, human);
            reason = MatchValidity.notValid(turns, MatchValidity.levels(read.get(0)));
        }
        boolean exists = human != null && ledger.accountExists(human);
        if (reason == null && !exists) reason = NO_ACCOUNT;
        if (exists) economy.ensure(human);
        final String who = human, why = reason, result = outcome;
        final int n = turns;
        return transactions.execute(status -> {
            if (settled(p.gameId)) return false;
            if (why == null) credit(who, p, result, n);
            for (Fact f : facts("C_GAME_ID=?", p.gameId)) if (due(f, on)) apply(f, on);
            jdbc.update("INSERT INTO ECO004_SETTLED_MATCHES VALUES (?,?,?,?)", p.gameId, why == null ? CREDITED : NO_REWARD,
                    why == null ? VALID : why, clock.instant().toString());
            return true;
        });
    }

    private boolean settled(String gameId) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM ECO004_SETTLED_MATCHES WHERE C_GAME_ID=?", Integer.class, gameId) > 0;
    }

    /** The ladder of a valid match, its daily mission and the weekly one; inside the transaction of the match. */
    private void credit(String user, Pending p, String outcome, int turns) {
        String day = RomeCalendar.day(p.end).toString(), week = RomeCalendar.week(p.end).toString();
        String result = MatchValidity.result(outcome);
        int n;
        long tappi;
        if (MatchValidity.VITTORIA.equals(result)) {
            n = count(user, day, "T_RESULT='vittoria'") + 1;
            tappi = Math.max(0, Math.min(RewardAmounts.win(n), RewardAmounts.DAILY_WIN_CAP - winTappi(user, day)));
        } else {
            n = count(user, day, "T_RESULT IN ('sconfitta','pareggio')") + 1;
            tappi = RewardAmounts.defeat(n);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("modo", p.mode);
        data.put("esito", outcome);
        data.put("turni", turns);
        data.put("n", n);
        ledger.write(new Operation(user, OperationKind.PARTITA, OperationKind.PARTITA.origin(p.gameId), p.end, p.gameId, result,
                json(data), tappi > 0 ? List.of(RewardAmounts.tappi(tappi)) : List.of()));
        LocalDate mission = oldestOpenMission(user, p.end);
        if (mission != null)
            ledger.write(new Operation(user, OperationKind.GIORNALIERA, OperationKind.GIORNALIERA.origin(mission.toString()), p.end, p.gameId,
                    null, json(Map.of("partita", p.gameId)), List.of(RewardAmounts.tappi(RewardAmounts.DAILY_MISSION))));
        if (MatchValidity.VITTORIA.equals(result) && weekWins(user, week) >= RewardAmounts.WEEKLY_WINS)
            ledger.write(new Operation(user, OperationKind.SETTIMANALE, OperationKind.SETTIMANALE.origin(week), p.end, p.gameId, null,
                    json(Map.of("partita", p.gameId)), List.of(RewardAmounts.pack(RewardAmounts.WEEKLY_PACKS),
                    RewardAmounts.teeth(RewardAmounts.WEEKLY_TEETH))));
    }

    private int count(String user, String day, String result) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM ECO001_OPERATIONS WHERE C_USERNAME=? AND T_KIND='partita' AND T_DAY=? AND " + result,
                Integer.class, user, day);
    }

    private int weekWins(String user, String week) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM ECO001_OPERATIONS WHERE C_USERNAME=? AND T_KIND='partita' AND T_WEEK=? " +
                "AND T_RESULT='vittoria'", Integer.class, user, week);
    }

    /** The tappi the wins and the repeated nodes already gave in the day: the daily cap of 950 counts them. */
    private long winTappi(String user, String day) {
        return jdbc.queryForObject("SELECT COALESCE(SUM(m.N_QTY), 0) FROM ECO002_MOVEMENTS m JOIN ECO001_OPERATIONS o ON o.N_ID = m.N_OPERATION " +
                "WHERE o.C_USERNAME=? AND o.T_DAY=? AND m.T_ASSET='TAPPI' AND m.N_QTY > 0 " +
                "AND ((o.T_KIND='partita' AND o.T_RESULT='vittoria') OR o.T_KIND='ripetizione')", Long.class, user, day);
    }

    /**
     * The oldest daily mission still open at {@code end}: one per day from the later of the switch and the account's first operation (its
     * endowment), open for the last {@link RewardAmounts#OPEN_DAILY_MISSIONS} days; null if none (E12 (1)).
     */
    private LocalDate oldestOpenMission(String user, Instant end) {
        Instant start = switchedOn();
        String first = jdbc.queryForObject("SELECT MIN(T_AT) FROM ECO001_OPERATIONS WHERE C_USERNAME=?", String.class, user);
        if (first != null && Instant.parse(first).isAfter(start)) start = Instant.parse(first);
        LocalDate today = RomeCalendar.day(end), from = RomeCalendar.day(start);
        LocalDate window = today.minusDays(RewardAmounts.OPEN_DAILY_MISSIONS - 1L);
        if (window.isAfter(from)) from = window;
        for (LocalDate d = from; !d.isAfter(today); d = d.plusDays(1))
            if (!ledger.written(user, OperationKind.GIORNALIERA.origin(d.toString()))) return d;
        return null;
    }

    // ---- Facts ----

    private List<Fact> facts(String where, Object... args) {
        return jdbc.query("SELECT N_ID, C_USERNAME, C_KEY, T_KIND, C_GAME_ID, T_AT, J_DATA FROM CAR003_FACTS f WHERE " + where +
                " ORDER BY N_ID", (r, n) -> {
            try {
                return new Fact(r.getLong(1), r.getString(2), r.getString(3), r.getString(4), r.getString(5), Instant.parse(r.getString(6)),
                        mapper.readTree(r.getString(7)));
            } catch (IOException e) {
                throw new IllegalStateException("Invalid career fact " + r.getString(3), e);
            }
        }, args);
    }

    /** The facts that may give a reward and are not part of a match still to settle (those are settled with their match). */
    private List<Fact> pendingFacts() {
        Instant on = switchedOn();
        List<Fact> out = new ArrayList<>();
        for (Fact f : facts("T_KIND IN ('vittoria','tappa','sblocco','ripetizione') AND (f.C_GAME_ID IS NULL " +
                "OR EXISTS (SELECT 1 FROM ECO004_SETTLED_MATCHES s WHERE s.C_GAME_ID = f.C_GAME_ID) " +
                "OR NOT EXISTS (SELECT 1 FROM LOG004_MATCH_REGISTRY r WHERE r.C_GAME_ID = f.C_GAME_ID AND r.N_OUTCOME_SEQUENCE IS NOT NULL))"))
            if (due(f, on)) out.add(f);
        return out;
    }

    /** The origin a fact is credited with. */
    static String origin(Fact f) {
        switch (f.kind) {
            case "ripetizione": return f.key;
            case "sblocco": return f.data.path("starter").isTextual() ? OperationKind.STARTER.origin(f.data.path("starter").asText()) : null;
            default: return OperationKind.FATTO.origin(f.key);
        }
    }

    /**
     * Whether the fact still gives something: a rewarded kind, not credited yet; a repetition only from the switch (E12 (4)); a milestone
     * with a known id; an unlock of a starter of the live set. An unknown fact waits.
     */
    boolean due(Fact f, Instant on) {
        if (!REWARDED_FACTS.contains(f.kind)) return false;
        if ("ripetizione".equals(f.kind) && f.at.isBefore(on)) return false;
        if ("tappa".equals(f.kind) && !RewardAmounts.MILESTONES.containsKey(f.key.substring("tappa:".length()))) {
            if (logged.add("unknown:" + f.key)) LOG.warn("EC-1b: milestone {} has no reward in the model; it waits", f.key);
            return false;
        }
        if ("sblocco".equals(f.kind)) {
            String starter = f.data.path("starter").asText(null);
            if (starter == null || economy.starter(starter) == null) return false;
        }
        String origin = origin(f);
        return origin != null && !ledger.written(f.username, origin);
    }

    /** One fact outside a match, in its own transaction. */
    boolean settle(Fact f, Instant on) {
        economy.ensure(f.username);
        Boolean done = transactions.execute(status -> due(f, on) && apply(f, on));
        return Boolean.TRUE.equals(done);
    }

    /** Writes what the fact gives; inside a transaction. */
    private boolean apply(Fact f, Instant on) {
        switch (f.kind) {
            case "ripetizione": {
                String day = RomeCalendar.day(f.at).toString();
                long tappi = Math.max(0, Math.min(RewardAmounts.REPEATED_NODE, RewardAmounts.DAILY_WIN_CAP - winTappi(f.username, day)));
                return ledger.write(new Operation(f.username, OperationKind.RIPETIZIONE, f.key, f.at, f.gameId, null,
                        json(Map.of("fatto", f.key)), tappi > 0 ? List.of(RewardAmounts.tappi(tappi)) : List.of()));
            }
            case "vittoria": {
                String rarity = f.data.path("rarita").asText(null);
                String set = f.data.path("set").asText(cards.set());
                Map<String, Object> data = new LinkedHashMap<>();
                data.put("fatto", f.key);
                if (rarity != null) data.put("rarita", rarity);
                data.put("set", set);
                String origin = OperationKind.FATTO.origin(f.key);
                if (!ledger.write(new Operation(f.username, OperationKind.FATTO, origin, f.at, f.gameId, null, json(data), List.of())))
                    return false;
                if (rarity != null) {
                    if (!cards.set().equals(set)) throw new IllegalStateException("A node offer of a set that is not live: " + set);
                    jdbc.update("INSERT INTO ECO003_NODE_OFFERS VALUES (?,?,?,?,?)", f.username, origin, set, rarity,
                            json(cards.draw(rarity, RewardAmounts.NODE_OFFER, random)));
                }
                return true;
            }
            case "tappa":
                return ledger.write(new Operation(f.username, OperationKind.FATTO, OperationKind.FATTO.origin(f.key), f.at, f.gameId, null,
                        json(Map.of("fatto", f.key)), RewardAmounts.MILESTONES.get(f.key.substring("tappa:".length()))));
            case "sblocco": {
                String starter = f.data.path("starter").asText();
                Map<String, Object> data = new LinkedHashMap<>();
                data.put("origine", "sblocco");
                data.put("fatto", f.key);
                if (!ledger.write(new Operation(f.username, OperationKind.STARTER, OperationKind.STARTER.origin(starter), f.at, f.gameId, null,
                        json(data), economy.starter(starter)))) return false;
                completeSet(f.username, f.at);
                return true;
            }
            default:
                return false;
        }
    }

    // ---- Node offers and the complete set ----

    /** The three cards offered by the first win {@code factKey} of a node, or an empty list without an offer. */
    public List<String> offer(String user, String factKey) {
        List<String> json = jdbc.queryForList("SELECT J_CARDS FROM ECO003_NODE_OFFERS WHERE C_USERNAME=? AND C_ORIGIN=?", String.class, user,
                OperationKind.FATTO.origin(factKey));
        if (json.isEmpty()) return List.of();
        List<String> out = new ArrayList<>();
        try {
            for (JsonNode c : mapper.readTree(json.get(0))) out.add(c.asText());
        } catch (IOException e) {
            throw new IllegalStateException("Invalid node offer", e);
        }
        return out;
    }

    /**
     * The player chooses {@code card} among the cards offered by {@code factKey}: one copy, once. The choice never expires; the same choice
     * again does nothing (false); another card is refused. EC-1c exposes it.
     */
    public synchronized boolean choose(String user, String factKey, String card) {
        settleAll();
        economy.ensure(user);
        Boolean done = transactions.execute(status -> {
            List<String> offered = offer(user, factKey);
            if (offered.isEmpty()) throw new EconomyException(EconomyException.Code.OFFERTA_ASSENTE, "nessuna carta da scegliere per " + factKey);
            if (!offered.contains(card)) throw new EconomyException(EconomyException.Code.CARTA_NON_OFFERTA, card + " non è fra le carte offerte");
            String origin = OperationKind.SCELTA.origin(factKey);
            List<String> chosen = jdbc.queryForList("SELECT J_DATA FROM ECO001_OPERATIONS WHERE C_USERNAME=? AND C_ORIGIN=?", String.class,
                    user, origin);
            if (!chosen.isEmpty()) {
                String before;
                try { before = mapper.readTree(chosen.get(0)).path("carta").asText(); }
                catch (IOException e) { throw new IllegalStateException("Invalid choice", e); }
                if (before.equals(card)) return false;
                throw new EconomyException(EconomyException.Code.SCELTA_DIVERSA, "la carta di questo nodo è già stata scelta: " + before);
            }
            Instant at = clock.instant();
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("offerta", OperationKind.FATTO.origin(factKey));
            data.put("carta", card);
            ledger.write(new Operation(user, OperationKind.SCELTA, origin, at, null, null, json(data),
                    List.of(new Movement(Asset.COPIA, cards.set(), card, 1))));
            completeSet(user, at);
            return true;
        });
        return Boolean.TRUE.equals(done);
    }

    /** After a copy: one copy of every identity of the set gives the complete set, once (E11 (5)); inside the transaction of the copy. */
    private void completeSet(String user, Instant at) {
        String set = cards.set();
        Set<String> owned = new HashSet<>(jdbc.queryForList("SELECT C_ITEM FROM ECO002_MOVEMENTS WHERE C_USERNAME=? AND T_ASSET='COPIA' " +
                "AND C_SET=? GROUP BY C_ITEM HAVING SUM(N_QTY) > 0", String.class, user, set));
        if (!owned.containsAll(cards.identities())) return;
        ledger.write(new Operation(user, OperationKind.SET_COMPLETO, OperationKind.SET_COMPLETO.origin(set), at, null, null,
                json(Map.of("identita", cards.identities().size())), List.of(RewardAmounts.teeth(RewardAmounts.COMPLETE_SET_TEETH),
                new Movement(Asset.TITOLO, set, "set-completo", 1))));
    }

    private String json(Object value) {
        try { return mapper.writeValueAsString(value); }
        catch (JsonProcessingException e) { throw new IllegalStateException(e); }
    }
}
