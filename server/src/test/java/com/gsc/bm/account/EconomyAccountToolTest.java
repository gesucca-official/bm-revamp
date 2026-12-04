package com.gsc.bm.account;

import com.gsc.bm.conf.db.ApplicationDatabase;
import com.gsc.bm.economy.EconomyLedger;
import com.gsc.bm.economy.EconomyService;
import com.gsc.bm.service.catalog.LiveSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import javax.sql.DataSource;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * EC-1a: the account tool of DE-1b does not change and writes nothing of the economy; an account it creates, with the server stopped or
 * running, gets the starter endowment once, at the next start or at its first read.
 */
class EconomyAccountToolTest {
    @TempDir Path directory;

    private static int crea(Path file, String name) {
        var out = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        return AccountTool.run(new String[]{"crea", name}, file.toString(), out, out);
    }

    private static List<String> origins(JdbcTemplate jdbc, String user) {
        return jdbc.queryForList("SELECT C_ORIGIN FROM ECO001_OPERATIONS WHERE C_USERNAME=? ORDER BY N_ID", String.class, user);
    }

    @Test
    void anAccountOfTheToolGetsTheEndowmentOnce() throws Exception {
        Path file = directory.resolve("application.sqlite");
        ApplicationDatabase.open(file);
        assertEquals(0, crea(file, "stopped"));
        JdbcTemplate jdbc = new JdbcTemplate(ApplicationDatabase.open(file));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM ECO001_OPERATIONS", Integer.class), "the tool writes no economy");

        DataSource source = ApplicationDatabase.open(file);
        var economy = new EconomyService(new EconomyLedger(new JdbcTemplate(source)), new LiveSet(), new DataSourceTransactionManager(source),
                Clock.systemUTC());
        economy.ensureAll();
        List<String> both = List.of("starter:starter-spazienzio", "starter:starter-mara");
        assertEquals(both, origins(jdbc, "stopped"));
        // With the server running: at its first read.
        assertEquals(0, crea(file, "running"));
        assertEquals(List.of(), origins(jdbc, "running"));
        assertEquals(List.of("starter-mara", "starter-spazienzio"), economy.starters("running"));
        economy.ensureAll();
        assertEquals(both, origins(jdbc, "running"));
        assertEquals(both, origins(jdbc, "stopped"));
    }
}
