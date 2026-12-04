package com.gsc.bm.career;

import com.gsc.bm.calendar.RomeCalendar;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * CA-0f, F5 (DC27, DC28): CAR003_FACTS (V007). A fact is written once per account and key: a second write of the same key writes nothing
 * and is not an error (a new run, a retry, a doubled request). The triggers of V007 refuse any update or delete. The callers write inside the
 * transaction of the saved run ({@link CareerMatchRepository#inTransaction}), so a fact and the progress it comes from change together.
 */
@Repository
public class CareerFactRepository {

    /** The kinds of fact: the name is {@code T_KIND} and the prefix of the key. */
    public enum Tipo {
        VITTORIA, RIPETIZIONE, TAPPA, SBLOCCO, ACHIEVEMENT, INTERFACCIA;

        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }

        /** The key of a fact of this kind: the kind, then the parts, separated by colons. */
        public String chiave(String... parti) { return id() + ":" + String.join(":", parti); }
    }

    /** One fact as stored. */
    public static final class Fact {
        public final String username, key, kind, career, node, gameId, at, day, week, data;
        public final int version;

        Fact(String username, String key, String kind, String career, int version, String node, String gameId, String at, String day,
             String week, String data) {
            this.username = username;
            this.key = key;
            this.kind = kind;
            this.career = career;
            this.version = version;
            this.node = node;
            this.gameId = gameId;
            this.at = at;
            this.day = day;
            this.week = week;
            this.data = data;
        }

        /** A new fact at {@code at}: day and week are those of Rome at that instant (RomeCalendar). */
        static Fact of(String username, Tipo tipo, String key, String career, int version, String node, String gameId, Instant at,
                       String data) {
            return new Fact(username, key, tipo.id(), career, version, node, gameId, at.toString(), RomeCalendar.day(at).toString(),
                    RomeCalendar.week(at).toString(), data);
        }
    }

    private static final RowMapper<Fact> FACT = (r, n) -> new Fact(r.getString("C_USERNAME"), r.getString("C_KEY"), r.getString("T_KIND"),
            r.getString("C_CAREER"), r.getInt("N_VERSION"), r.getString("C_NODE"), r.getString("C_GAME_ID"), r.getString("T_AT"),
            r.getString("T_DAY"), r.getString("T_WEEK"), r.getString("J_DATA"));

    private final JdbcTemplate jdbc;

    public CareerFactRepository(@Qualifier("applicationJdbc") JdbcTemplate jdbc) { this.jdbc = jdbc; }

    /** Writes the fact if its key is new for the account; false if it was already there (nothing written). */
    public boolean insert(Fact f) {
        return jdbc.update("INSERT INTO CAR003_FACTS(C_USERNAME,C_KEY,T_KIND,C_CAREER,N_VERSION,C_NODE,C_GAME_ID,T_AT,T_DAY,T_WEEK,J_DATA) " +
                        "VALUES (?,?,?,?,?,?,?,?,?,?,?) ON CONFLICT (C_USERNAME, C_KEY) DO NOTHING",
                f.username, f.key, f.kind, f.career, f.version, f.node, f.gameId, f.at, f.day, f.week, f.data) == 1;
    }

    /** The facts of the account, in the order they were written. */
    public List<Fact> all(String username) {
        return jdbc.query("SELECT * FROM CAR003_FACTS WHERE C_USERNAME=? ORDER BY N_ID", FACT, username);
    }
}
