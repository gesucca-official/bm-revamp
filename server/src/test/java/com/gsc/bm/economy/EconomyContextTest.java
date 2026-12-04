package com.gsc.bm.economy;

import com.gsc.bm.SqliteContextSupport;
import com.gsc.bm.conf.db.ApplicationDatabase;
import com.gsc.bm.repo.external.UserCredentialsRecord;
import com.gsc.bm.repo.external.UserCredentialsRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
