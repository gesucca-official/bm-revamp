package com.gsc.bm.repo.external;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.career.engine.Account;
import com.gsc.bm.career.engine.Giro;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** CA-0f, F2: CAR001_PROGRESS. Every write is one statement, so it is atomic, and an update states the revision it was computed from. */
@Repository
public class CareerProgressRepository extends JsonJdbcRepository {
    private static final TypeReference<Account> ACCOUNT = new TypeReference<>() { };
    private static final TypeReference<Giro> GIRO = new TypeReference<>() { };
    private final RowMapper<CareerProgressRecord> row = (r, n) -> new CareerProgressRecord(
            r.getString("C_USERNAME"), r.getString("C_CAREER"), r.getInt("N_VERSION"), r.getString("T_FINGERPRINT"),
            r.getInt("N_REVISION"), read(r.getString("J_ACCOUNT"), ACCOUNT), read(r.getString("J_GIRO"), GIRO));

    public CareerProgressRepository(@Qualifier("applicationJdbc") JdbcTemplate jdbc, ObjectMapper mapper) { super(jdbc, mapper); }

    public Optional<CareerProgressRecord> find(String username, String career) {
        return jdbc.query("SELECT * FROM CAR001_PROGRESS WHERE C_USERNAME=? AND C_CAREER=?", row, username, career).stream().findFirst();
    }

    /** False when the account already has this career: nothing is written. */
    public boolean create(CareerProgressRecord r) {
        return jdbc.update("INSERT INTO CAR001_PROGRESS(C_USERNAME,C_CAREER,N_VERSION,T_FINGERPRINT,N_REVISION,J_ACCOUNT,J_GIRO) " +
                        "VALUES (?,?,?,?,?,?,?) ON CONFLICT(C_USERNAME,C_CAREER) DO NOTHING",
                r.getUsername(), r.getCareer(), r.getVersion(), r.getFingerprint(), r.getRevision(), json(r.getAccount()), json(r.getGiro())) == 1;
    }

    /** Replaces the row at the revision before the record's. False when the row is at another revision: nothing is written. */
    public boolean replace(CareerProgressRecord r) {
        return jdbc.update("UPDATE CAR001_PROGRESS SET N_VERSION=?,T_FINGERPRINT=?,N_REVISION=?,J_ACCOUNT=?,J_GIRO=? " +
                        "WHERE C_USERNAME=? AND C_CAREER=? AND N_REVISION=?",
                r.getVersion(), r.getFingerprint(), r.getRevision(), json(r.getAccount()), json(r.getGiro()),
                r.getUsername(), r.getCareer(), r.getRevision() - 1) == 1;
    }
}
