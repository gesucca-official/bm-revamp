package com.gsc.bm.economy;

import com.gsc.bm.conf.db.ApplicationDatabase;
import com.gsc.bm.economy.EconomyLedger.Movement;
import com.gsc.bm.economy.EconomyLedger.Operation;
import com.gsc.bm.repo.external.MatchEventRepository;
import com.gsc.bm.service.catalog.LiveSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * EC-1a: V008 on real SQLite files. It adds the five tables of the economy to a V007 database and changes nothing that was there; the
 * tables are append-only in the database (no UPDATE, DELETE or REPLACE, rows only on the last operation, no balance below zero).
 */
class EconomyLedgerTest {

    private static final List<String> V007 = List.of("V001__initial", "V002__match_events", "V003__match_registry",
            "V004__set_base_1_0_decks", "V005__careers", "V006__career_match_outcome", "V007__career_facts");
    private static final List<String> BEFORE = List.of("USR001_CREDENTIALS", "USR002_DECKS", "LOG001_GAMES", "LOG002_WEB_CLIENT",
            "LOG003_MATCH_EVENTS", "LOG004_MATCH_REGISTRY", "CAR001_PROGRESS", "CAR002_MATCHES", "CAR003_FACTS");
    private static final List<String> ECONOMY = List.of("ECO001_OPERATIONS", "ECO002_MOVEMENTS", "ECO003_NODE_OFFERS",
            "ECO004_SETTLED_MATCHES", "ECO005_SWITCHES");
    private static final Instant T = Instant.parse("2026-12-04T10:00:00Z");

    static LiveSet live;

    @TempDir Path directory;

    @BeforeAll
    static void load() throws Exception { live = new LiveSet(); }

    private static JdbcTemplate v007(Path file) throws Exception {
        var source = new DriverManagerDataSource("jdbc:sqlite:" + file);
        JdbcTemplate jdbc = new JdbcTemplate(source);
        jdbc.execute("PRAGMA foreign_keys=ON");
        for (int i = 0; i < V007.size(); i++) {
            var resource = new ClassPathResource("db/application/" + V007.get(i) + ".sql");
            var populator = new ResourceDatabasePopulator(resource);
            if (i >= 1) populator.setSeparator(";;");
            populator.execute(source);
            String sql = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n");
            jdbc.update("INSERT INTO BM_SCHEMA_VERSION VALUES (?,?,'synthetic')", i + 1,
                    MatchEventRepository.sha256(sql.getBytes(StandardCharsets.UTF_8)));
        }
        return jdbc;
    }

    private static Map<String, List<Map<String, Object>>> rows(JdbcTemplate jdbc) {
        Map<String, List<Map<String, Object>>> out = new LinkedHashMap<>();
        for (String table : BEFORE) out.put(table, jdbc.queryForList("SELECT * FROM " + table + " ORDER BY rowid"));
        out.put("versions", jdbc.queryForList("SELECT * FROM BM_SCHEMA_VERSION WHERE version<=7 ORDER BY version"));
        return out;
    }

    private static int count(JdbcTemplate jdbc, String table) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

    private JdbcTemplate fresh() {
        JdbcTemplate jdbc = new JdbcTemplate(ApplicationDatabase.open(directory.resolve("application.sqlite")));
        jdbc.update("INSERT INTO USR001_CREDENTIALS VALUES ('alice',NULL,'synthetic-hash','USER')");
        jdbc.update("INSERT INTO USR001_CREDENTIALS VALUES ('bob',NULL,'synthetic-hash','USER')");
        return jdbc;
    }

    private static Operation op(String user, String origin, Movement... movements) {
        OperationKind kind = OperationKind.valueOf(origin.substring(0, origin.indexOf(':')).toUpperCase().replace('-', '_'));
        return new Operation(user, kind, origin, T, null, null, null, List.of(movements));
    }

    @Test
    void aV007DatabaseGetsTheEconomyTablesEmptyAndKeepsEverythingElse() throws Exception {
        Path file = directory.resolve("v7.sqlite");
        JdbcTemplate old = v007(file);
        old.update("INSERT INTO USR001_CREDENTIALS VALUES ('fixture',NULL,'synthetic-hash','USER')");
        old.update("INSERT INTO USR002_DECKS VALUES ('fixture','deck','{\"preserve\":true}')");
        old.update("INSERT INTO LOG001_GAMES VALUES ('legacy','fixture','old','date','ENDED','[]')");
        old.update("INSERT INTO LOG002_WEB_CLIENT VALUES ('time','additional','preserve')");
        old.update("INSERT INTO LOG003_MATCH_EVENTS VALUES ('match',0,'','hash','{}')");
        old.update("INSERT INTO LOG004_MATCH_REGISTRY VALUES ('match','quick1v1','[\"fixture\"]','hash',NULL,NULL)");
        old.update("INSERT INTO CAR001_PROGRESS VALUES ('fixture','prova',1,'f',1,'{}','{}')");
        old.update("INSERT INTO CAR002_MATCHES(C_GAME_ID,C_USERNAME,C_CAREER,N_VERSION,N_RUN,C_NODE,N_STEP,N_ATTEMPT,C_ALLY,T_DECK," +
                "J_OPPONENTS,T_MODE,T_LEVEL,J_MODIFIERS,T_STARTED_AT) VALUES ('cg','fixture','prova',1,1,'n',1,1,'','d','[]','1vCom','x','[]','t')");
        old.update("INSERT INTO CAR003_FACTS(C_USERNAME,C_KEY,T_KIND,C_CAREER,N_VERSION,T_AT,T_DAY,T_WEEK) " +
                "VALUES ('fixture','tappa:x','tappa','prova',1,'t','d','w')");
        var before = rows(old);

        DataSource source = ApplicationDatabase.open(file);
        JdbcTemplate migrated = new JdbcTemplate(source);
        assertEquals(before, rows(migrated));
        assertEquals(9, migrated.queryForObject("SELECT COUNT(*) FROM BM_SCHEMA_VERSION", Integer.class)); // EC-1b: V009, E12
        // EC-1b (E12, EC-1p §3): V009 writes the switch «premi»; its match is not concluded, so nothing is marked. The rest stays empty.
        for (String table : ECONOMY) assertEquals(table.equals("ECO005_SWITCHES") ? 1 : 0, count(migrated, table), table);
        assertEquals("ok", migrated.queryForObject("PRAGMA integrity_check", String.class));
        assertEquals(List.of(), migrated.queryForList("PRAGMA foreign_key_check"));

        // The endowment writes only in the economy tables; a restart migrates nothing and keeps everything.
        var economy = new EconomyService(new EconomyLedger(migrated), live, new DataSourceTransactionManager(source),
                Clock.fixed(T, ZoneOffset.UTC));
        economy.ensureAll();
        assertEquals(before, rows(migrated));
        assertEquals(2, count(migrated, "ECO001_OPERATIONS"));
        JdbcTemplate reopened = new JdbcTemplate(ApplicationDatabase.open(file));
        assertEquals(before, rows(reopened));
        assertEquals(9, reopened.queryForObject("SELECT COUNT(*) FROM BM_SCHEMA_VERSION", Integer.class)); // EC-1b: V009, E12
        assertEquals(2, count(reopened, "ECO001_OPERATIONS"));
    }

    @Test
    void aV008DatabaseWithoutTheLedgerIsRefusedAtStart() {
        JdbcTemplate jdbc = fresh();
        jdbc.execute("DROP TABLE ECO002_MOVEMENTS");
        assertThrows(IllegalStateException.class, () -> ApplicationDatabase.open(directory.resolve("application.sqlite")));
    }

    @Test
    void operationsAndMovementsRefuseUpdateDeleteAndReplace() {
        JdbcTemplate jdbc = fresh();
        EconomyLedger ledger = new EconomyLedger(jdbc);
        assertTrue(ledger.write(op("alice", "starter:starter-mara", new Movement(Asset.STARTER, "base", "starter-mara", 1),
                new Movement(Asset.COPIA, "base", "x", 2))));
        var operations = jdbc.queryForList("SELECT * FROM ECO001_OPERATIONS");
        var movements = jdbc.queryForList("SELECT * FROM ECO002_MOVEMENTS ORDER BY rowid");
        long id = (Integer) operations.get(0).get("N_ID");

        assertThrows(DataAccessException.class, () -> jdbc.update("UPDATE ECO001_OPERATIONS SET J_DATA='{}'"));
        assertThrows(DataAccessException.class, () -> jdbc.update("DELETE FROM ECO001_OPERATIONS"));
        assertThrows(DataAccessException.class, () -> jdbc.update("INSERT OR REPLACE INTO ECO001_OPERATIONS(C_USERNAME,C_ORIGIN,T_KIND," +
                "T_AT,T_DAY,T_WEEK) VALUES ('alice','starter:starter-mara','starter','t','d','w')"));
        assertThrows(DataAccessException.class, () -> jdbc.update("REPLACE INTO ECO001_OPERATIONS(N_ID,C_USERNAME,C_ORIGIN,T_KIND," +
                "T_AT,T_DAY,T_WEEK) VALUES (?,'bob','starter:altro','starter','t','d','w')", id));
        assertThrows(DataAccessException.class, () -> jdbc.update("INSERT INTO ECO001_OPERATIONS(C_USERNAME,C_ORIGIN,T_KIND,T_AT,T_DAY," +
                "T_WEEK) VALUES ('alice','starter:starter-mara','starter','t','d','w') ON CONFLICT DO NOTHING"));
        assertThrows(DataAccessException.class, () -> jdbc.update("UPDATE ECO002_MOVEMENTS SET N_QTY=5"));
        assertThrows(DataAccessException.class, () -> jdbc.update("DELETE FROM ECO002_MOVEMENTS"));
        assertThrows(DataAccessException.class, () -> jdbc.update("INSERT OR REPLACE INTO ECO002_MOVEMENTS VALUES (?,'alice','COPIA','base','x',7)", id));
        assertThrows(DataAccessException.class, () -> jdbc.update("REPLACE INTO ECO002_MOVEMENTS VALUES (?,'alice','COPIA','base','x',7)", id));
        // Keys and checks: an origin of another kind, a movement of nothing, an operation of another account, an account that does not exist.
        assertThrows(DataAccessException.class, () -> jdbc.update("INSERT INTO ECO001_OPERATIONS(C_USERNAME,C_ORIGIN,T_KIND,T_AT,T_DAY," +
                "T_WEEK) VALUES ('alice','partita:g','starter','t','d','w')"));
        assertThrows(DataAccessException.class, () -> jdbc.update("INSERT INTO ECO001_OPERATIONS(C_USERNAME,C_ORIGIN,T_KIND,T_AT,T_DAY," +
                "T_WEEK) VALUES ('nobody','starter:starter-mara','starter','t','d','w')"));
        assertThrows(DataAccessException.class, () -> jdbc.update("INSERT INTO ECO002_MOVEMENTS VALUES (?,'alice','TAPPI','','',0)", id));
        assertThrows(DataAccessException.class, () -> jdbc.update("INSERT INTO ECO002_MOVEMENTS VALUES (?,'bob','TAPPI','','',1)", id));

        assertEquals(operations, jdbc.queryForList("SELECT * FROM ECO001_OPERATIONS"));
        assertEquals(movements, jdbc.queryForList("SELECT * FROM ECO002_MOVEMENTS ORDER BY rowid"));
    }

    @Test
    void anOldOperationNeverGrowsAndNoBalanceGoesBelowZero() {
        JdbcTemplate jdbc = fresh();
        EconomyLedger ledger = new EconomyLedger(jdbc);
        assertTrue(ledger.write(op("alice", "giornaliera:2026-12-04", new Movement(Asset.TAPPI, "", "", 300))));
        long first = ledger.operations("alice").get(0).id;
        assertTrue(ledger.write(op("bob", "giornaliera:2026-12-04", new Movement(Asset.TAPPI, "", "", 300))));
        // A row on an operation that is not the last one written is refused.
        assertThrows(DataAccessException.class, () -> jdbc.update("INSERT INTO ECO002_MOVEMENTS VALUES (?,'alice','DENTI_GUADAGNATI','','',1)", first));
        // A debit within the balance is allowed, one beyond it is refused with its whole operation.
        assertTrue(ledger.write(op("alice", "acquisto:r1", new Movement(Asset.TAPPI, "", "", -200))));
        assertEquals(100, ledger.balance("alice", Asset.TAPPI));
        var tx = new org.springframework.transaction.support.TransactionTemplate(new DataSourceTransactionManager(jdbc.getDataSource()));
        assertThrows(DataAccessException.class, () -> tx.execute(s -> ledger.write(op("alice", "acquisto:r2",
                new Movement(Asset.BUSTA, "", "ordinaria", 1), new Movement(Asset.TAPPI, "", "", -101)))));
        assertFalse(ledger.written("alice", "acquisto:r2"));
        assertEquals(0, ledger.balance("alice", Asset.BUSTA));
        assertEquals(100, ledger.balance("alice", Asset.TAPPI));
        assertEquals(300, ledger.balance("bob", Asset.TAPPI));
    }

    @Test
    void theTablesOfEc1bRefuseUpdateDeleteAndReplaceToo() {
        JdbcTemplate jdbc = fresh();
        new EconomyLedger(jdbc).write(op("alice", "fatto:vittoria:c:n"));
        jdbc.update("INSERT INTO LOG004_MATCH_REGISTRY VALUES ('g','quick1vCom','[\"alice\"]','hash',NULL,NULL)");
        jdbc.update("INSERT INTO ECO003_NODE_OFFERS VALUES ('alice','fatto:vittoria:c:n','base','RARE','[\"a\",\"b\",\"c\"]')");
        jdbc.update("INSERT INTO ECO004_SETTLED_MATCHES VALUES ('g','senza-premio','prova','t')");
        // EC-1b: the row «premi» of ECO005 is written by V009.
        Map<String, String> updates = Map.of("ECO003_NODE_OFFERS", "T_RARITY='COMMON'", "ECO004_SETTLED_MATCHES", "T_REASON='x'",
                "ECO005_SWITCHES", "T_AT='x'");
        Map<String, String> replaces = Map.of(
                "ECO003_NODE_OFFERS", "VALUES ('alice','fatto:vittoria:c:n','base','COMMON','[\"d\",\"e\",\"f\"]')",
                "ECO004_SETTLED_MATCHES", "VALUES ('g','accreditata','x','t')",
                "ECO005_SWITCHES", "VALUES ('premi','x')");
        for (String table : List.of("ECO003_NODE_OFFERS", "ECO004_SETTLED_MATCHES", "ECO005_SWITCHES")) {
            var before = jdbc.queryForList("SELECT * FROM " + table);
            assertThrows(DataAccessException.class, () -> jdbc.update("UPDATE " + table + " SET " + updates.get(table)), table);
            assertThrows(DataAccessException.class, () -> jdbc.update("DELETE FROM " + table), table);
            assertThrows(DataAccessException.class, () -> jdbc.update("INSERT OR REPLACE INTO " + table + " " + replaces.get(table)), table);
            assertEquals(before, jdbc.queryForList("SELECT * FROM " + table), table);
        }
        assertThrows(DataAccessException.class,
                () -> jdbc.update("INSERT INTO ECO003_NODE_OFFERS VALUES ('bob','fatto:vittoria:c:n','base','RARE','[\"a\",\"b\",\"c\"]')"));
        assertThrows(DataAccessException.class,
                () -> jdbc.update("INSERT INTO ECO003_NODE_OFFERS VALUES ('alice','fatto:x','base','RARE','[\"a\",\"b\"]')"));
        assertThrows(DataAccessException.class, () -> jdbc.update("INSERT INTO ECO004_SETTLED_MATCHES VALUES ('none','senza-premio','x','t')"));
    }
}
