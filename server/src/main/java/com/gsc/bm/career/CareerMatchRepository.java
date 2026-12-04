package com.gsc.bm.career;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * CA-0f, F3: CAR002_MATCHES (V005, V006). A row is written open, before the first event of its match, and closed once, with the whole
 * outcome; the triggers of V006 refuse any other change. {@link #inTransaction} shares the connection with the other repositories of the
 * application database, so a row and the saved run change together or not at all.
 */
@Repository
public class CareerMatchRepository {

    /** One row; outcome fields null while the match is open. */
    public static final class Row {
        public final String gameId, username, career;
        public final int version, run, step, attempt;
        public final String node, ally, deck, opponents, mode, level, modifiers, startedAt;
        public final boolean rewards;
        public final String endedAt, outcome, validityReason;
        public final Integer playerTurns;
        public final Boolean valid;

        Row(String gameId, String username, String career, int version, int run, String node, int step, int attempt, String ally, String deck,
            String opponents, String mode, String level, String modifiers, String startedAt, boolean rewards, String endedAt, String outcome,
            Integer playerTurns, Boolean valid, String validityReason) {
            this.gameId = gameId;
            this.username = username;
            this.career = career;
            this.version = version;
            this.run = run;
            this.node = node;
            this.step = step;
            this.attempt = attempt;
            this.ally = ally;
            this.deck = deck;
            this.opponents = opponents;
            this.mode = mode;
            this.level = level;
            this.modifiers = modifiers;
            this.startedAt = startedAt;
            this.rewards = rewards;
            this.endedAt = endedAt;
            this.outcome = outcome;
            this.playerTurns = playerTurns;
            this.valid = valid;
            this.validityReason = validityReason;
        }

        /** A new open row. */
        static Row open(String gameId, String username, String career, int version, int run, String node, int step, int attempt, String ally,
                        String deck, String opponents, String mode, String level, String modifiers, String startedAt, boolean rewards) {
            return new Row(gameId, username, career, version, run, node, step, attempt, ally, deck, opponents, mode, level, modifiers, startedAt,
                    rewards, null, null, null, null, null);
        }

        public boolean isOpen() { return outcome == null; }
    }

    private static final RowMapper<Row> ROW = (r, n) -> new Row(r.getString("C_GAME_ID"), r.getString("C_USERNAME"), r.getString("C_CAREER"),
            r.getInt("N_VERSION"), r.getInt("N_RUN"), r.getString("C_NODE"), r.getInt("N_STEP"), r.getInt("N_ATTEMPT"), r.getString("C_ALLY"),
            r.getString("T_DECK"), r.getString("J_OPPONENTS"), r.getString("T_MODE"), r.getString("T_LEVEL"), r.getString("J_MODIFIERS"),
            r.getString("T_STARTED_AT"), r.getInt("N_REWARDS") == 1, r.getString("T_ENDED_AT"), r.getString("T_OUTCOME"),
            r.getObject("N_PLAYER_TURNS") == null ? null : r.getInt("N_PLAYER_TURNS"),r.getObject("N_VALID") == null ? null : r.getInt("N_VALID") == 1,
            r.getString("T_VALIDITY_REASON"));

    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaction;

    public CareerMatchRepository(@Qualifier("applicationJdbc") JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.transaction = new TransactionTemplate(new DataSourceTransactionManager(Objects.requireNonNull(jdbc.getDataSource())));
    }

    /** One IMMEDIATE transaction (ApplicationDatabase) on the application database; an exception rolls it back. */
    public <T> T inTransaction(Supplier<T> work) { return transaction.execute(status -> work.get()); }

    public Optional<Row> find(String gameId) {
        return jdbc.query("SELECT * FROM CAR002_MATCHES WHERE C_GAME_ID=?", ROW, gameId).stream().findFirst();
    }

    /** The open match of the account in this career, if any (at most one, UX_CAR002_OPEN). */
    public Optional<Row> open(String username, String career) {
        return jdbc.query("SELECT * FROM CAR002_MATCHES WHERE C_USERNAME=? AND C_CAREER=? AND T_OUTCOME IS NULL", ROW, username, career)
                .stream().findFirst();
    }

    /** The last match the account started in this career. */
    public Optional<Row> last(String username, String career) {
        return jdbc.query("SELECT * FROM CAR002_MATCHES WHERE C_USERNAME=? AND C_CAREER=? ORDER BY T_STARTED_AT DESC, rowid DESC LIMIT 1",
                ROW, username, career).stream().findFirst();
    }

    /** Every open match, oldest first. */
    public List<Row> allOpen() {
        return jdbc.query("SELECT * FROM CAR002_MATCHES WHERE T_OUTCOME IS NULL ORDER BY rowid", ROW);
    }

    /** The attempts already counted at this match of the run: every closed match but those closed by a restart. */
    public int attempts(String username, String career, int run, String node, int step) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM CAR002_MATCHES WHERE C_USERNAME=? AND C_CAREER=? AND N_RUN=? AND C_NODE=? " +
                "AND N_STEP=? AND T_OUTCOME IS NOT NULL AND T_OUTCOME<>?", Integer.class, username, career, run, node, step, CareerOutcome.RIAVVIO);
        return n == null ? 0 : n;
    }

    /** F5: the last {@code n} matches won at this match of the run, the latest first. */
    public List<Row> lastWon(String username, String career, int run, String node, int step, int n) {
        return jdbc.query("SELECT * FROM CAR002_MATCHES WHERE C_USERNAME=? AND C_CAREER=? AND N_RUN=? AND C_NODE=? AND N_STEP=? " +
                "AND T_OUTCOME=? ORDER BY rowid DESC LIMIT ?", ROW, username, career, run, node, step, CareerOutcome.VITTORIA, n);
    }

    /** Writes an open row; refused by the database if the account already has an open match in this career. */
    public void insert(Row r) {
        jdbc.update("INSERT INTO CAR002_MATCHES(C_GAME_ID,C_USERNAME,C_CAREER,N_VERSION,N_RUN,C_NODE,N_STEP,N_ATTEMPT,C_ALLY,T_DECK,J_OPPONENTS," +
                        "T_MODE,T_LEVEL,J_MODIFIERS,T_STARTED_AT,N_REWARDS) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                r.gameId, r.username, r.career, r.version, r.run, r.node, r.step, r.attempt, r.ally, r.deck, r.opponents, r.mode, r.level,
                r.modifiers, r.startedAt, r.rewards ? 1 : 0);
    }

    /** Deletes an open row whose match never started; a closed row is kept by the database. */
    public void deleteOpen(String gameId) {
        jdbc.update("DELETE FROM CAR002_MATCHES WHERE C_GAME_ID=? AND T_OUTCOME IS NULL", gameId);
    }

    /** Writes the outcome once; false if the row was already closed (nothing written). */
    public boolean close(String gameId, String endedAt, String outcome, int playerTurns, boolean valid, String reason) {
        return jdbc.update("UPDATE CAR002_MATCHES SET T_ENDED_AT=?,T_OUTCOME=?,N_PLAYER_TURNS=?,N_VALID=?,T_VALIDITY_REASON=? " +
                "WHERE C_GAME_ID=? AND T_OUTCOME IS NULL", endedAt, outcome, playerTurns, valid ? 1 : 0, reason, gameId) == 1;
    }

    static String json(ObjectMapper mapper, Object value) {
        try {
            return mapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }
}
