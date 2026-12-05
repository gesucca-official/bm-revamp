package com.gsc.bm.economy;

import com.gsc.bm.SqliteContextSupport;
import com.gsc.bm.conf.db.ApplicationDatabase;
import com.gsc.bm.repo.external.UserCredentialsRecord;
import com.gsc.bm.repo.external.UserCredentialsRepository;
import com.gsc.bm.repo.external.MatchEventRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * EC-1a on the whole Spring context (profile test): an account already in the database when the server starts has its endowment at
 * startup, before any read; one created while it runs gets it at its first read, once.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Tag("context")
class EconomyContextTest extends SqliteContextSupport {
    static final List<String> BOTH = List.of("starter:starter-spazienzio", "starter:starter-mara");

    /** Before the context starts (and its own context, by this method): an account written in the database directly. */
    @DynamicPropertySource
    static void existingAccount(DynamicPropertyRegistry registry) {
        seed("ec1aExisting");
        registry.add("ec1a.context", () -> "test");
    }

    static void seed(String user) {
        new JdbcTemplate(ApplicationDatabase.open(DATABASE)).update(
                "INSERT INTO USR001_CREDENTIALS VALUES (?,NULL,'synthetic-hash','USER') ON CONFLICT DO NOTHING", user);
    }

    @Autowired EconomyLedger ledger;
    @Autowired EconomyService economy;
    @Autowired UserCredentialsRepository users;
    @Autowired MatchEventRepository events;
    @Autowired org.springframework.context.ApplicationContext context;

    private List<String> origins(String user) {
        List<String> out = new ArrayList<>();
        ledger.operations(user).forEach(o -> out.add(o.origin));
        return out;
    }

    @Test
    void anAccountOfBeforeTheStartHasItsEndowmentAtStartup() throws Exception {
        assertEquals(BOTH, origins("ec1aExisting"));
        assertEquals(EconomyServiceTest.liveStarterCopies(), economy.copies("ec1aExisting"));
        assertEquals(BOTH, origins("ec1aExisting"));
    }

    @Test
    void anAccountCreatedWhileRunningGetsItAtItsFirstRead() throws Exception {
        users.createIfAbsent(new UserCredentialsRecord("ec1aLate", null, "synthetic-hash", "USER"));
        assertEquals(List.of(), origins("ec1aLate"));
        assertEquals(List.of("starter-mara", "starter-spazienzio"), economy.starters("ec1aLate"));
        assertEquals(EconomyServiceTest.liveStarterCopies(), economy.copies("ec1aLate"));
        assertEquals(BOTH, origins("ec1aLate"));
    }

    /** EC-1b: the switch of V009 is on and a valid match ended after it is settled by the sweep of every second, without any read. */
    @Test
    void aValidMatchIsSettledByTheSweep() throws Exception {
        seed("ec1bSweep");
        assertEquals(1, context.getBeanNamesForType(EconomyRewards.class).length);
        JdbcTemplate jdbc = new JdbcTemplate(ApplicationDatabase.open(DATABASE));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM ECO005_SWITCHES WHERE T_NAME='premi'", Integer.class));
        new EconomyRewardsFixture.MatchWriter(events).match("ec1b-sweep", "quick1vCom", "ec1bSweep", List.of("NORMALE"), 3, "vittoria",
                Instant.now());
        long deadline = System.currentTimeMillis() + 15_000;
        while (System.currentTimeMillis() < deadline && !origins("ec1bSweep").contains("partita:ec1b-sweep")) Thread.sleep(100);
        assertTrue(origins("ec1bSweep").contains("partita:ec1b-sweep"), "settled by the sweep");
        assertEquals("accreditata", jdbc.queryForObject("SELECT T_RESULT FROM ECO004_SETTLED_MATCHES WHERE C_GAME_ID='ec1b-sweep'",
                String.class));
    }
}
