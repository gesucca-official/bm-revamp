package com.gsc.bm.career;

import com.gsc.bm.conf.db.ApplicationDatabase;
import com.gsc.bm.repo.external.MatchEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** CA-0f, F2: V005 adds the two career tables to a V004 database and changes nothing that was there. */
class CareerMigrationTest {

    private static final List<String> V004 = List.of("V001__initial", "V002__match_events", "V003__match_registry", "V004__set_base_1_0_decks");

    @TempDir Path directory;

    private JdbcTemplate v004(Path file) throws Exception {
        var source = new DriverManagerDataSource("jdbc:sqlite:" + file);
        JdbcTemplate jdbc = new JdbcTemplate(source);
        for (int i = 0; i < V004.size(); i++) {
            var resource = new ClassPathResource("db/application/" + V004.get(i) + ".sql");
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
        for (String table : List.of("USR001_CREDENTIALS", "USR002_DECKS", "LOG001_GAMES", "LOG002_WEB_CLIENT", "LOG003_MATCH_EVENTS",
                "LOG004_MATCH_REGISTRY"))
            out.put(table, jdbc.queryForList("SELECT * FROM " + table));
        out.put("versions", jdbc.queryForList("SELECT * FROM BM_SCHEMA_VERSION WHERE version<=4"));
        return out;
    }

    @Test
    void aV004DatabaseGetsTheCareerTablesAndKeepsEverythingElse() throws Exception {
        Path file = directory.resolve("v4.sqlite");
        JdbcTemplate old = v004(file);
        old.update("INSERT INTO USR001_CREDENTIALS VALUES ('fixture',NULL,'synthetic-hash','USER')");
        old.update("INSERT INTO USR002_DECKS VALUES ('fixture','deck','{\"preserve\":true}')");
        old.update("INSERT INTO LOG001_GAMES VALUES ('legacy','fixture','old','date','ENDED','[]')");
        old.update("INSERT INTO LOG002_WEB_CLIENT VALUES ('time','additional','preserve')");
        old.update("INSERT INTO LOG003_MATCH_EVENTS VALUES ('match',0,'','hash','{}')");
        old.update("INSERT INTO LOG004_MATCH_REGISTRY VALUES ('match','quick1v1','[\"fixture\"]','hash',NULL,NULL)");
        var before = rows(old);

        JdbcTemplate migrated = new JdbcTemplate(ApplicationDatabase.open(file));
        assertEquals(before, rows(migrated));
        assertEquals(9, migrated.queryForObject("SELECT COUNT(*) FROM BM_SCHEMA_VERSION", Integer.class)); // EC-1b: V009, E12 (V008 in EC-1a, E13; V007 in CA-0f F5, DC28 (3); V006 in F3, V005 in F2, DC17 (3))
        for (String table : List.of("CAR001_PROGRESS", "CAR002_MATCHES"))
            assertEquals(0, migrated.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class), table);
        assertEquals("ok", migrated.queryForObject("PRAGMA integrity_check", String.class));
        assertEquals(List.of(), migrated.queryForList("PRAGMA foreign_key_check"));
        // The progress belongs to an account that exists.
        assertThrows(DataAccessException.class,
                () -> migrated.update("INSERT INTO CAR001_PROGRESS VALUES ('nobody','prova',1,'f',1,'{}','{}')"));
        migrated.update("INSERT INTO CAR001_PROGRESS VALUES ('fixture','prova',1,'f',1,'{}','{}')");

        // Reopening applies nothing again; a managed database without the tables is refused.
        JdbcTemplate reopened = new JdbcTemplate(ApplicationDatabase.open(file));
        assertEquals(1, reopened.queryForObject("SELECT COUNT(*) FROM CAR001_PROGRESS", Integer.class));
        reopened.execute("DROP TABLE CAR002_MATCHES");
        assertThrows(IllegalStateException.class, () -> ApplicationDatabase.open(file));
    }
}
