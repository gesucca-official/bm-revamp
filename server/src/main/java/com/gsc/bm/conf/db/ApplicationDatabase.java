package com.gsc.bm.conf.db;

import org.apache.commons.codec.binary.Hex;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.transaction.support.TransactionTemplate;
import org.sqlite.SQLiteConfig;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

public final class ApplicationDatabase {
    private static final List<String> MIGRATIONS = List.of("db/application/V001__initial.sql", "db/application/V002__match_events.sql",
            "db/application/V003__match_registry.sql", "db/application/V004__set_base_1_0_decks.sql",
            "db/application/V005__careers.sql", "db/application/V006__career_match_outcome.sql",
            "db/application/V007__career_facts.sql", "db/application/V008__economy_ledger.sql",
            "db/application/V009__economy_rewards.sql");
    /** SB-28 (D182 (3)): the migration that deletes the saved decks with cards that left the set; its count is logged. */
    static final int SET_BASE_DECKS = 4;
    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(ApplicationDatabase.class);
    private ApplicationDatabase() { }

    public static DataSource open(Path file) {
        Path absolute = file.toAbsolutePath().normalize();
        try {
            Files.createDirectories(absolute.getParent());
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create application database directory", e);
        }
        DataSource source = source(absolute, config());
        initialize(source);
        return source;
    }

    /** DE-1b: an existing database at exactly this schema; it is never created, migrated or changed. */
    public static DataSource openCurrent(Path file) {
        Path absolute = file.toAbsolutePath().normalize();
        if (!Files.isRegularFile(absolute)) { throw new IllegalStateException("Application database not found"); }
        SQLiteConfig config = config();
        config.resetOpenMode(org.sqlite.SQLiteOpenMode.CREATE);
        DataSource source = source(absolute, config);
        if (installed(new JdbcTemplate(source)) != MIGRATIONS.size()) {
            throw new IllegalStateException("Application schema is not the expected version " + MIGRATIONS.size());
        }
        return source;
    }

    private static SQLiteConfig config() {
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        config.setBusyTimeout(5000);
        config.setSynchronous(SQLiteConfig.SynchronousMode.FULL);
        // Explicit application transactions are write scopes (migration/archive append).
        // Reserve the writer before reading the journal head: concurrent web logging must
        // wait rather than invalidate a deferred read snapshot during reconnect.
        config.setTransactionMode(SQLiteConfig.TransactionMode.IMMEDIATE);
        return config;
    }

    private static DataSource source(Path absolute, SQLiteConfig config) {
        DriverManagerDataSource source = new DriverManagerDataSource();
        source.setDriverClassName("org.sqlite.JDBC");
        source.setUrl("jdbc:sqlite:" + absolute);
        source.setConnectionProperties(config.toProperties());
        return source;
    }

    /** The installed version, 0 for an empty file; refuses a file of something else or a schema that is not one of ours. */
    private static int installed(JdbcTemplate jdbc) {
        List<String> tables = jdbc.queryForList(
                "SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'", String.class);
        boolean fresh = tables.isEmpty();
        // Refuse existing catalogs/unmanaged files before any persistent changes.
        if (!fresh && !tables.contains("BM_SCHEMA_VERSION")) {
            throw new IllegalStateException("Not a managed BM application database; refusing to modify it");
        }
        List<String> checksums = checksums();
        int installed = 0;
        if (!fresh) {
            List<String> versions = jdbc.query("SELECT version, checksum FROM BM_SCHEMA_VERSION ORDER BY version",
                    (rs, row) -> rs.getInt(1) + ":" + rs.getString(2));
            installed = versions.size();
            if (installed == 0 || installed > MIGRATIONS.size()) {
                throw new IllegalStateException("Unsupported application schema version");
            }
            for (int i = 0; i < installed; i++) {
                if (!versions.get(i).equals((i + 1) + ":" + checksums.get(i))) {
                    throw new IllegalStateException("Unsupported or modified application schema version");
                }
            }
            for (String expected : List.of("USR001_CREDENTIALS", "USR002_DECKS", "LOG001_GAMES", "LOG002_WEB_CLIENT")) {
                if (!tables.contains(expected)) { throw new IllegalStateException("Missing application table: " + expected); }
            }
            if (installed >= 2 && !tables.contains("LOG003_MATCH_EVENTS")) {
                throw new IllegalStateException("Missing match events table");
            }
            if (installed >= 3 && !tables.contains("LOG004_MATCH_REGISTRY")) {
                throw new IllegalStateException("Missing match registry table");
            }
            if (installed >= 5 && !(tables.contains("CAR001_PROGRESS") && tables.contains("CAR002_MATCHES"))) {
                throw new IllegalStateException("Missing career tables");
            }
            if (installed >= 7 && !tables.contains("CAR003_FACTS")) {
                throw new IllegalStateException("Missing career facts table");
            }
            if (installed >= 8 && !(tables.contains("ECO001_OPERATIONS") && tables.contains("ECO002_MOVEMENTS"))) {
                throw new IllegalStateException("Missing economy tables");
            }
        }
        return installed;
    }

    private static List<String> checksums() {
        return MIGRATIONS.stream().map(ApplicationDatabase::checksum).collect(java.util.stream.Collectors.toList());
    }

    private static void initialize(DataSource source) {
        JdbcTemplate jdbc = new JdbcTemplate(source);
        final int previous = installed(jdbc);
        List<String> checksums = checksums();
        String mode = jdbc.queryForObject("PRAGMA journal_mode=WAL", String.class);
        if (!"wal".equalsIgnoreCase(mode)) {
            throw new IllegalStateException("Application database requires WAL on a local writable filesystem");
        }
        new TransactionTemplate(new DataSourceTransactionManager(source)).execute(status -> {
            for (int i = previous; i < MIGRATIONS.size(); i++) {
                ResourceDatabasePopulator populator = new ResourceDatabasePopulator(new ClassPathResource(MIGRATIONS.get(i)));
                if (i >= 1) { populator.setSeparator(";;"); }
                Integer decksBefore = i + 1 == SET_BASE_DECKS ? jdbc.queryForObject("SELECT COUNT(*) FROM USR002_DECKS", Integer.class) : null;
                populator.execute(source);
                if (decksBefore != null) {
                    int deleted = decksBefore - jdbc.queryForObject("SELECT COUNT(*) FROM USR002_DECKS", Integer.class);
                    LOG.info("SB-28 (D182 (3)): {} saved decks with cards of the Set Base 0.1 that left the set deleted, {} kept",
                            deleted, decksBefore - deleted);
                }
                jdbc.update("INSERT INTO BM_SCHEMA_VERSION(version,checksum,applied_at) VALUES (?,?,CURRENT_TIMESTAMP)", i + 1, checksums.get(i));
            }
            return null;
        });
    }

    private static String checksum(String path) {
        try (java.io.InputStream in = new ClassPathResource(path).getInputStream()) {
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n");
            return Hex.encodeHexString(MessageDigest.getInstance("SHA-256").digest(sql.getBytes(StandardCharsets.UTF_8)));
        } catch (IOException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("Cannot read schema migration", e);
        }
    }
}
