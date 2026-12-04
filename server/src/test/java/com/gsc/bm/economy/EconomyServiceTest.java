package com.gsc.bm.economy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.conf.DevelopmentAccounts;
import com.gsc.bm.conf.db.ApplicationDatabase;
import com.gsc.bm.economy.EconomyLedger.Movement;
import com.gsc.bm.repo.external.UserCredentialsRecord;
import com.gsc.bm.repo.external.UserCredentialsRepository;
import com.gsc.bm.service.catalog.LiveSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;

import javax.sql.DataSource;
import java.io.File;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

/**
 * EC-1a (EC-1p §5): the starter endowment on real SQLite files. Every account, existing or created by any path, gets Spazienzio and Mara
 * exactly once: at startup, before every read, after a doubled or concurrent call and after a restart. The copies are the compositions of
 * the live set file, read here independently of the server's loader, and every balance is a sum of movements.
 */
class EconomyServiceTest {

    private static final Instant T = Instant.parse("2026-12-06T23:30:00Z");

    static LiveSet live;
    /** set/card → copies of the two base starters, read from the set file with Jackson, not with the server's loader. */
    static Map<String, Long> expected;

    @TempDir Path directory;

    @BeforeAll
    static void load() throws Exception {
        live = new LiveSet();
        expected = liveStarterCopies();
    }

    /** set/card → copies of the two base starters, from the live set file read with Jackson. */
    static Map<String, Long> liveStarterCopies() throws Exception {
        JsonNode set = new ObjectMapper().readTree(new File("src/main/resources/sets/base.json"));
        String id = set.path("set").path("id").asText();
        Map<String, String> basics = new TreeMap<>();
        set.path("characters").forEach(c -> basics.put(c.path("id").asText(), c.path("basic").asText()));
        Map<String, Long> out = new TreeMap<>();
        for (JsonNode deck : set.path("decks")) {
            if (!EconomyService.BASE_STARTERS.contains(deck.path("id").asText())) continue;
            List<String> cards = new ArrayList<>(List.of(deck.path("character").asText(), basics.get(deck.path("character").asText()),
                    deck.path("lastResort").asText()));
            deck.path("bound").forEach(b -> cards.add(b.asText()));
            for (String card : cards) out.merge(id + "/" + card, 1L, Long::sum);
            deck.path("cards").fields().forEachRemaining(e -> out.merge(id + "/" + e.getKey(), e.getValue().asLong(), Long::sum));
        }
        return out;
    }

    /** A clock that moves a minute at every reading: a key that depended on the instant would be written again. */
    static final class Moving extends Clock {
        private Instant now = T;
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public synchronized Instant instant() { Instant at = now; now = now.plusSeconds(60); return at; }
    }

    private final Clock clock = new Moving();

    private Path file() { return directory.resolve("application.sqlite"); }

    /** A start of the server on the file: the migrations, then the service. */
    private EconomyService start() {
        DataSource source = ApplicationDatabase.open(file());
        return new EconomyService(new EconomyLedger(new JdbcTemplate(source)), live, new DataSourceTransactionManager(source), clock);
    }

    private JdbcTemplate jdbc() { return new JdbcTemplate(ApplicationDatabase.open(file())); }

    private EconomyLedger ledger() { return new EconomyLedger(jdbc()); }

    private static void account(JdbcTemplate jdbc, String name) {
        jdbc.update("INSERT INTO USR001_CREDENTIALS VALUES (?,NULL,'synthetic-hash','USER')", name);
    }

    private List<String> origins(String user) {
        List<String> out = new ArrayList<>();
        ledger().operations(user).forEach(o -> out.add(o.origin));
        return out;
    }

    private static final List<String> BOTH = List.of("starter:starter-spazienzio", "starter:starter-mara");

    @Test
    void theEndowmentIsTheTwoBaseStartersOfTheLiveSet() {
        EconomyService economy = start();
        account(jdbc(), "alice");
        assertEquals(expected, economy.copies("alice"));
        assertEquals(List.of("starter-mara", "starter-spazienzio"), economy.starters("alice"));
        // 25 cards each (character, basic, two bound, last resort, 20 regulars); shared cards add up, a starter is one copy of each.
        assertEquals(50, economy.balance("alice", Asset.COPIA));
        assertEquals(2, economy.balance("alice", Asset.STARTER));
        assertEquals(2L, expected.get("base/com.last.Struggle"));
        assertEquals(3L, expected.get("base/base.com.TartarugaSulMarciapiede"));
        for (Asset asset : List.of(Asset.TAPPI, Asset.DENTI_GUADAGNATI, Asset.DENTI_COMPRATI, Asset.JOLLY, Asset.BUSTA, Asset.APERTURA))
            assertEquals(0, economy.balance("alice", asset), asset.name());
        // One operation per starter, with its composition only.
        var operations = ledger().operations("alice");
        assertEquals(BOTH, origins("alice"));
        for (var op : operations) {
            assertEquals("starter", op.kind);
            assertEquals(EconomyService.ENDOWMENT, op.data);
            assertNull(op.gameId);
            assertNull(op.result);
            String starter = op.origin.substring("starter:".length());
            assertEquals(economy.endowments().get(starter), ledger().movements(op.id));
            assertEquals(25, ledger().movements(op.id).stream().filter(m -> m.asset == Asset.COPIA).mapToLong(m -> m.quantity).sum());
        }
        // Day and week of Rome: 23:30 UTC of Sunday 6 December is Monday 7 in Rome, the first day of its week.
        assertEquals("2026-12-07", operations.get(0).day);
        assertEquals("2026-12-07", operations.get(0).week);
    }

    @Test
    void theBalancesAreSumsOfTheMovements() {
        EconomyService economy = start();
        JdbcTemplate jdbc = jdbc();
        account(jdbc, "alice");
        economy.ensure("alice");
        EconomyLedger ledger = ledger();
        assertTrue(ledger.write(new EconomyLedger.Operation("alice", OperationKind.VENDITA, "vendita:r1", T, null, null, null,
                List.of(new Movement(Asset.COPIA, "base", "base.com.TartarugaSulMarciapiede", -1), new Movement(Asset.TAPPI, "", "", 40)))));
        assertTrue(ledger.write(new EconomyLedger.Operation("alice", OperationKind.VENDITA, "vendita:r2", T, null, null, null,
                List.of(new Movement(Asset.COPIA, "base", "com.last.Struggle", -2), new Movement(Asset.TAPPI, "", "", 25)))));
        Map<String, Long> copies = economy.copies("alice");
        assertEquals(2L, copies.get("base/base.com.TartarugaSulMarciapiede"));
        assertFalse(copies.containsKey("base/com.last.Struggle"), "a card sold to zero is not held");
        assertEquals(65, economy.balance("alice", Asset.TAPPI));
        assertEquals(47, economy.balance("alice", Asset.COPIA));
        // The same as recomputing every holding from the rows.
        for (var h : economy.holdings("alice"))
            assertEquals(h.quantity, jdbc.queryForObject("SELECT SUM(N_QTY) FROM ECO002_MOVEMENTS WHERE C_USERNAME='alice' AND T_ASSET=? " +
                    "AND C_SET=? AND C_ITEM=?", Long.class, h.asset.name(), h.set, h.item), h.toString());
        // A movement of the same item twice in one operation is one row with the sum.
        var merged = new EconomyLedger.Operation("alice", OperationKind.GIORNALIERA, "giornaliera:x", T, null, null, null,
                List.of(new Movement(Asset.TAPPI, "", "", 100), new Movement(Asset.TAPPI, "", "", 200)));
        assertEquals(List.of(new Movement(Asset.TAPPI, "", "", 300)), merged.movements);
    }

    @Test
    void aDoubleOrConcurrentEnsureWritesOnce() throws Exception {
        EconomyService economy = start();
        account(jdbc(), "alice");
        assertEquals(2, economy.ensure("alice"));
        assertEquals(0, economy.ensure("alice"));
        economy.ensureAll();
        assertEquals(BOTH, origins("alice"));
        // Another service on the same file (another start) and many calls together: still once.
        account(jdbc(), "bob");
        EconomyService other = start();
        ExecutorService pool = Executors.newFixedThreadPool(6);
        try {
            List<Callable<Integer>> calls = new ArrayList<>();
            for (int i = 0; i < 6; i++) {
                EconomyService service = i % 2 == 0 ? economy : other;
                calls.add(() -> service.ensure("bob"));
            }
            // The check and the insert are in one IMMEDIATE transaction: nobody fails, one call writes each starter.
            int written = 0;
            for (Future<Integer> f : pool.invokeAll(calls)) written += f.get();
            assertEquals(2, written);
        } finally {
            pool.shutdown();
        }
        assertEquals(BOTH, origins("bob"));
        assertEquals(expected, economy.copies("bob"));
    }

    @Test
    void aRestartKeepsTheEndowmentAsWritten() {
        EconomyService first = start();
        JdbcTemplate jdbc = jdbc();
        account(jdbc, "alice");
        first.ensureAll();
        var before = jdbc.queryForList("SELECT * FROM ECO001_OPERATIONS ORDER BY N_ID");
        var movements = jdbc.queryForList("SELECT * FROM ECO002_MOVEMENTS ORDER BY rowid");
        // The server stops and starts again on the same file, later.
        EconomyService second = start();
        second.ensureAll();
        assertEquals(expected, second.copies("alice"));
        assertEquals(before, jdbc().queryForList("SELECT * FROM ECO001_OPERATIONS ORDER BY N_ID"));
        assertEquals(movements, jdbc().queryForList("SELECT * FROM ECO002_MOVEMENTS ORDER BY rowid"));
    }

    @Test
    void everyPathOfAccountCreationGetsTheEndowmentOnce() {
        EconomyService economy = start();
        JdbcTemplate jdbc = jdbc();
        UserCredentialsRepository users = new UserCredentialsRepository(jdbc);
        // Existing before the start: a direct insert.
        account(jdbc, "existing");
        // The development accounts of the profile local, as their runner writes them.
        new DevelopmentAccounts(users, NoOpPasswordEncoder.getInstance(), "127.0.0.1").run(null);
        // The registration (AuthServiceImpl.completeRegistration saves the record).
        users.save(new UserCredentialsRecord("registered", "r@example.invalid", "synthetic-hash", "USER"));
        // At startup, after the runners: everybody.
        economy.ensureAll();
        List<String> all = List.of("devAlice", "devBob", "devCarol", "devDave", "devErin", "existing", "registered");
        assertEquals(all, ledger().accounts());
        for (String user : all) assertEquals(BOTH, origins(user), user);
        // Created while the server runs: nothing until its first read, then once.
        users.createIfAbsent(new UserCredentialsRecord("late", null, "synthetic-hash", "USER"));
        assertEquals(List.of(), origins("late"));
        assertEquals(expected, economy.copies("late"));
        assertEquals(BOTH, origins("late"));
        // The development accounts again at the next start: preserved, nothing new.
        new DevelopmentAccounts(users, NoOpPasswordEncoder.getInstance(), "127.0.0.1").run(null);
        start().ensureAll();
        for (String user : all) assertEquals(BOTH, origins(user), user);
        assertEquals(16, jdbc.queryForObject("SELECT COUNT(*) FROM ECO001_OPERATIONS", Integer.class));
    }

    @Test
    void anAccountThatDoesNotExistGetsNothing() {
        EconomyService economy = start();
        assertEquals(0, economy.ensure("nobody"));
        assertEquals(Map.of(), economy.copies("nobody"));
        assertEquals(0, jdbc().queryForObject("SELECT COUNT(*) FROM ECO001_OPERATIONS", Integer.class));
    }

    @Test
    void theOriginKeysAreTheProposalOnes() {
        assertEquals("starter:starter-mara", OperationKind.STARTER.origin("starter-mara"));
        assertEquals("set-completo:base", OperationKind.SET_COMPLETO.origin("base"));
        assertEquals("mazzo-prova:x", OperationKind.MAZZO_PROVA.origin("x"));
        assertThrows(IllegalArgumentException.class, () -> new EconomyLedger.Operation("a", OperationKind.STARTER, "partita:g", T, null,
                null, null, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new EconomyLedger.Operation("a", OperationKind.STARTER, "starter:", T, null,
                null, null, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Movement(Asset.TAPPI, "", "", 0));
    }
}
