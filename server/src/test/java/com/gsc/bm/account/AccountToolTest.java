package com.gsc.bm.account;

import com.gsc.bm.conf.db.ApplicationDatabase;
import com.gsc.bm.repo.external.UserCredentialsRecord;
import com.gsc.bm.repo.external.UserCredentialsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/** DE-1b: the account tool, on real SQLite files. */
class AccountToolTest {
    @TempDir Path directory;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private String out, err;

    private int run(Path database, String... args) {
        var o = new ByteArrayOutputStream();
        var e = new ByteArrayOutputStream();
        int code = AccountTool.run(args, database == null ? null : database.toString(),
                new PrintStream(o, true, StandardCharsets.UTF_8), new PrintStream(e, true, StandardCharsets.UTF_8));
        out = o.toString(StandardCharsets.UTF_8);
        err = e.toString(StandardCharsets.UTF_8);
        return code;
    }

    private Path database() {
        Path file = directory.resolve("application.sqlite");
        ApplicationDatabase.open(file);
        return file;
    }

    private static UserCredentialsRepository users(Path file) { return new UserCredentialsRepository(new JdbcTemplate(ApplicationDatabase.open(file))); }

    private static JdbcTemplate jdbc(Path file) { return new JdbcTemplate(ApplicationDatabase.open(file)); }

    private String password() {
        Matcher m = Pattern.compile("^Password, mostrata solo ora: ([A-Za-z0-9]{20})$", Pattern.MULTILINE).matcher(out);
        assertTrue(m.find(), out);
        String password = m.group(1);
        assertEquals(out.indexOf(password), out.lastIndexOf(password), "printed once");
        assertFalse(err.contains(password));
        return password;
    }

    @Test
    void createsAnAccountThatTheServerAccepts() {
        Path file = database();
        assertEquals(0, run(file, "crea", "Amico1"), err);
        UserCredentialsRecord made = users(file).findById("Amico1").orElseThrow();
        assertTrue(encoder.matches(password(), made.getSaltedHash()));
        assertEquals("USER", made.getRole());
        assertNull(made.getEmail());
        assertEquals("", err);
    }

    @Test
    void everyPasswordIsDifferent() {
        Path file = database();
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 5; i++) {
            assertEquals(0, run(file, "crea", "amico" + i));
            seen.add(password());
        }
        assertEquals(5, seen.size());
    }

    @Test
    void refusesToOverwriteAndChangesOnlyThePasswordWhenAsked() {
        Path file = database();
        users(file).save(new UserCredentialsRecord("amico", "a@example.invalid", encoder.encode("old"), "CUSTOM"));
        assertEquals(1, run(file, "crea", "amico"));
        assertEquals("", out);
        assertTrue(encoder.matches("old", users(file).findById("amico").orElseThrow().getSaltedHash()));
        assertEquals(0, run(file, "password", "amico"));
        UserCredentialsRecord changed = users(file).findById("amico").orElseThrow();
        assertTrue(encoder.matches(password(), changed.getSaltedHash()));
        assertFalse(encoder.matches("old", changed.getSaltedHash()));
        assertEquals("a@example.invalid", changed.getEmail());
        assertEquals("CUSTOM", changed.getRole());
        assertEquals(1, run(file, "password", "nessuno"));
        assertEquals("", out);
        assertTrue(users(file).findById("nessuno").isEmpty());
    }

    @Test
    void validatesTheNameAndTheUseAndEchoesNothing() {
        Path file = database();
        for (String name : new String[]{"", " ", "a b", "a/b", "a\n", "è", "a_b", "a".repeat(33), "a'; DROP"}) {
            assertEquals(1, run(file, "crea", name), name);
            assertEquals("", out);
            if (!name.isBlank() && name.length() > 2) assertFalse(err.contains(name), name);
        }
        assertEquals(0, run(file, "crea", "a".repeat(32)));
        for (String[] args : new String[][]{{}, {"crea"}, {"crea", "amico", "secretpass"}, {"boh", "amico"}}) {
            assertEquals(2, run(file, args));
            assertFalse(err.contains("secretpass"));
        }
        assertEquals(2, run(null, "crea", "amico"));
        assertEquals(1L, jdbc(file).queryForObject("SELECT COUNT(*) FROM USR001_CREDENTIALS", Long.class));
    }

    @Test
    void refusesAMissingDatabaseWithoutCreatingIt() throws Exception {
        Path missing = directory.resolve("none").resolve("application.sqlite");
        assertEquals(1, run(missing, "crea", "amico"));
        assertFalse(Files.exists(missing.getParent()));
        Path empty = Files.createFile(directory.resolve("empty.sqlite"));
        assertEquals(1, run(empty, "crea", "amico"));
        assertEquals(0, Files.size(empty));
        // The driver keeps a file it cannot read open: not in the directory that is deleted after the test.
        Path other = Files.writeString(Files.createTempFile(Files.createDirectories(Path.of("target", "test-databases")), "other-", ".sqlite"), "not a database, only a text long enough to be read as a header");
        assertEquals(1, run(other, "crea", "amico"));
        assertEquals("", out);
    }

    @Test
    void refusesAnotherSchemaVersionAndNeverMigrates() {
        Path file = database();
        JdbcTemplate jdbc = jdbc(file);
        int expected = jdbc.queryForObject("SELECT MAX(version) FROM BM_SCHEMA_VERSION", Integer.class);
        // EC-1b: V009, E12 (V008 in EC-1a, E13; V007 in CA-0f F5, DC28 (3); V006 in F3, DC24 (1))
        assertEquals(9, expected);
        jdbc.update("DELETE FROM BM_SCHEMA_VERSION WHERE version=?", expected);
        assertEquals(1, run(file, "crea", "amico"));
        assertEquals(expected - 1, jdbc.queryForObject("SELECT MAX(version) FROM BM_SCHEMA_VERSION", Integer.class), "not migrated");
        jdbc.update("INSERT INTO BM_SCHEMA_VERSION VALUES (9,'modified','now')");
        assertEquals(1, run(file, "crea", "amico"));
        jdbc.update("INSERT INTO BM_SCHEMA_VERSION VALUES (10,'future','now')");
        assertEquals(1, run(file, "crea", "amico"));
        assertEquals("", out);
        assertEquals(0L, jdbc.queryForObject("SELECT COUNT(*) FROM USR001_CREDENTIALS", Long.class));
    }

    @Test
    void waitsForAWriterThatIsUsingTheDatabase() throws Exception {
        Path file = database();
        CountDownLatch locked = new CountDownLatch(1);
        Thread server = new Thread(() -> {
            try (var connection = ApplicationDatabase.open(file).getConnection()) {
                connection.setAutoCommit(false);
                try (var s = connection.createStatement()) {
                    s.executeUpdate("INSERT INTO LOG002_WEB_CLIENT VALUES ('t','a','m')");
                    locked.countDown();
                    Thread.sleep(800);
                }
                connection.commit();
            } catch (Exception e) { throw new IllegalStateException(e); }
        });
        server.start();
        assertTrue(locked.await(10, TimeUnit.SECONDS));
        assertEquals(0, run(file, "crea", "amico"), err);
        server.join(10_000);
        assertTrue(users(file).findById("amico").isPresent());
        assertEquals(1L, jdbc(file).queryForObject("SELECT COUNT(*) FROM LOG002_WEB_CLIENT", Long.class), "the writer's row is there");
    }
}
