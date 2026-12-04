package com.gsc.bm.economy;

import com.gsc.bm.calendar.RomeCalendar;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * EC-1a (EC-1p §2): the ledger of V008, ECO001_OPERATIONS and ECO002_MOVEMENTS. An operation is written once per account and origin, with
 * its movements; a second write of the same origin writes nothing and is not an error (a restart, a doubled request). The triggers of V008
 * refuse any update, delete or replace, so the check before the insert is the only way to "do nothing": the callers write inside one
 * transaction per operation, which the application database opens IMMEDIATE, so no other writer comes between the check and the insert.
 * Balances and copies are read as sums of the movements, never stored.
 */
@Repository
public class EconomyLedger {

    /** One row of an operation: credits positive, debits negative. */
    public static final class Movement {
        public final Asset asset;
        public final String set, item;
        public final long quantity;

        public Movement(Asset asset, String set, String item, long quantity) {
            if (quantity == 0) throw new IllegalArgumentException("A movement moves something");
            this.asset = Objects.requireNonNull(asset);
            this.set = set == null ? "" : set;
            this.item = item == null ? "" : item;
            this.quantity = quantity;
        }

        @Override public boolean equals(Object o) {
            if (!(o instanceof Movement)) return false;
            Movement m = (Movement) o;
            return asset == m.asset && set.equals(m.set) && item.equals(m.item) && quantity == m.quantity;
        }
        @Override public int hashCode() { return Objects.hash(asset, set, item, quantity); }
        @Override public String toString() { return asset + "/" + set + "/" + item + "=" + quantity; }
    }

    /** An operation to write: who, the origin and its kind, when, and the movements (the same asset, set and item are added together). */
    public static final class Operation {
        public final String username, origin, at, day, week, gameId, result, data;
        public final OperationKind kind;
        public final List<Movement> movements;

        public Operation(String username, OperationKind kind, String origin, Instant at, String gameId, String result, String data,
                         List<Movement> movements) {
            if (!origin.startsWith(kind.id() + ":") || origin.length() == kind.id().length() + 1)
                throw new IllegalArgumentException("The origin " + origin + " is not of the kind " + kind.id());
            this.username = Objects.requireNonNull(username);
            this.kind = kind;
            this.origin = origin;
            this.at = at.toString();
            this.day = RomeCalendar.day(at).toString();
            this.week = RomeCalendar.week(at).toString();
            this.gameId = gameId;
            this.result = result;
            this.data = data == null ? "{}" : data;
            this.movements = merge(movements);
        }

        private static List<Movement> merge(List<Movement> movements) {
            Map<List<Object>, Long> sums = new LinkedHashMap<>();
            for (Movement m : movements) sums.merge(List.of(m.asset, m.set, m.item), m.quantity, Long::sum);
            List<Movement> out = new ArrayList<>();
            sums.forEach((k, q) -> { if (q != 0) out.add(new Movement((Asset) k.get(0), (String) k.get(1), (String) k.get(2), q)); });
            return Collections.unmodifiableList(out);
        }
    }

    /** What an account holds of an asset, set and item: the sum of its movements. */
    public static final class Holding {
        public final Asset asset;
        public final String set, item;
        public final long quantity;

        Holding(Asset asset, String set, String item, long quantity) {
            this.asset = asset;
            this.set = set;
            this.item = item;
            this.quantity = quantity;
        }

        @Override public String toString() { return asset + "/" + set + "/" + item + "=" + quantity; }
    }

    /** One operation as stored, without its movements. */
    public static final class Stored {
        public final long id;
        public final String username, origin, kind, at, day, week, gameId, result, data;

        Stored(long id, String username, String origin, String kind, String at, String day, String week, String gameId, String result,
               String data) {
            this.id = id;
            this.username = username;
            this.origin = origin;
            this.kind = kind;
            this.at = at;
            this.day = day;
            this.week = week;
            this.gameId = gameId;
            this.result = result;
            this.data = data;
        }
    }

    private final JdbcTemplate jdbc;

    public EconomyLedger(@Qualifier("applicationJdbc") JdbcTemplate jdbc) { this.jdbc = jdbc; }

    /** The accounts, existing or created by any path (registration, development accounts, the account tool, a direct insert). */
    public List<String> accounts() {
        return jdbc.queryForList("SELECT C_USERNAME FROM USR001_CREDENTIALS ORDER BY C_USERNAME", String.class);
    }

    public boolean accountExists(String username) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM USR001_CREDENTIALS WHERE C_USERNAME=?", Integer.class, username) > 0;
    }

    public boolean written(String username, String origin) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM ECO001_OPERATIONS WHERE C_USERNAME=? AND C_ORIGIN=?", Integer.class,
                username, origin) > 0;
    }

    /**
     * Writes the operation and its movements if its origin is new for the account; false if it was already there (nothing written). To be
     * called inside a transaction: the operation and its movements are one write.
     */
    public boolean write(Operation op) {
        if (written(op.username, op.origin)) return false;
        jdbc.update("INSERT INTO ECO001_OPERATIONS(C_USERNAME,C_ORIGIN,T_KIND,T_AT,T_DAY,T_WEEK,C_GAME_ID,T_RESULT,J_DATA) " +
                "VALUES (?,?,?,?,?,?,?,?,?)", op.username, op.origin, op.kind.id(), op.at, op.day, op.week, op.gameId, op.result, op.data);
        long id = jdbc.queryForObject("SELECT N_ID FROM ECO001_OPERATIONS WHERE C_USERNAME=? AND C_ORIGIN=?", Long.class,
                op.username, op.origin);
        for (Movement m : op.movements)
            jdbc.update("INSERT INTO ECO002_MOVEMENTS(N_OPERATION,C_USERNAME,T_ASSET,C_SET,C_ITEM,N_QTY) VALUES (?,?,?,?,?,?)",
                    id, op.username, m.asset.name(), m.set, m.item, m.quantity);
        return true;
    }

    /** What the account holds: the sums of its movements by asset, set and item, without those that sum to zero. */
    public List<Holding> holdings(String username) {
        return jdbc.query("SELECT T_ASSET, C_SET, C_ITEM, SUM(N_QTY) AS Q FROM ECO002_MOVEMENTS WHERE C_USERNAME=? " +
                        "GROUP BY T_ASSET, C_SET, C_ITEM HAVING SUM(N_QTY) <> 0 ORDER BY T_ASSET, C_SET, C_ITEM",
                (r, n) -> new Holding(Asset.valueOf(r.getString(1)), r.getString(2), r.getString(3), r.getLong(4)), username);
    }

    /** The balance of an asset over every set and item: the sum of its movements. */
    public long balance(String username, Asset asset) {
        return jdbc.queryForObject("SELECT COALESCE(SUM(N_QTY), 0) FROM ECO002_MOVEMENTS WHERE C_USERNAME=? AND T_ASSET=?", Long.class,
                username, asset.name());
    }

    /** The operations of the account, in the order they were written. */
    public List<Stored> operations(String username) {
        return jdbc.query("SELECT * FROM ECO001_OPERATIONS WHERE C_USERNAME=? ORDER BY N_ID", (r, n) -> new Stored(r.getLong("N_ID"),
                r.getString("C_USERNAME"), r.getString("C_ORIGIN"), r.getString("T_KIND"), r.getString("T_AT"), r.getString("T_DAY"),
                r.getString("T_WEEK"), r.getString("C_GAME_ID"), r.getString("T_RESULT"), r.getString("J_DATA")), username);
    }

    /** The movements of one operation, as written. */
    public List<Movement> movements(long operation) {
        return jdbc.query("SELECT T_ASSET, C_SET, C_ITEM, N_QTY FROM ECO002_MOVEMENTS WHERE N_OPERATION=? ORDER BY rowid",
                (r, n) -> new Movement(Asset.valueOf(r.getString(1)), r.getString(2), r.getString(3), r.getLong(4)), operation);
    }
}
