package com.gsc.bm.economy;

import com.gsc.bm.SqliteContextSupport;
import com.gsc.bm.bozza.BozzaDraft;
import com.gsc.bm.service.catalog.LiveSet;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Profiles;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * EC-1a with the profiles test and bozza: the economy runs as in the live game, and the endowment is the composition of the live set, never
 * the draft's. The draft's own decks (those of the measures) do not enter the ledger.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("bozza")
@Tag("context")
class EconomyBozzaContextTest extends SqliteContextSupport {

    @DynamicPropertySource
    static void existingAccount(DynamicPropertyRegistry registry) {
        EconomyContextTest.seed("ec1aBozza");
        registry.add("ec1a.context", () -> "bozza");
    }

    @Autowired ApplicationContext context;
    @Autowired BozzaDraft bozza;
    @Autowired LiveSet live;
    @Autowired EconomyLedger ledger;
    @Autowired EconomyService economy;

    @Test
    void theEndowmentIsTheLiveOneWithTheDraftProfile() throws Exception {
        assertTrue(context.getEnvironment().acceptsProfiles(Profiles.of("bozza")));
        assertEquals(2, ledger.operations("ec1aBozza").size(), "written at startup");
        var copies = economy.copies("ec1aBozza");
        assertEquals(EconomyServiceTest.liveStarterCopies(), copies);
        Set<String> liveItems = new HashSet<>(live.set().cardBindings());
        liveItems.addAll(live.set().characterIds());
        for (String key : copies.keySet()) assertTrue(liveItems.contains(key.substring(key.indexOf('/') + 1)), key);
        // The draft has decks of its own (the prova-* of the measures): none of them is a starter of the ledger.
        Set<String> draftOnly = new HashSet<>(bozza.draft().deckIds());
        draftOnly.removeAll(live.set().deckIds());
        assertFalse(draftOnly.isEmpty(), "the draft has decks that are not in the live set");
        assertEquals(List.of("starter-mara", "starter-spazienzio"), economy.starters("ec1aBozza"));
        // EC-1b: the draft gives no rewards; the settlement is not even a bean of the profile.
        assertEquals(0, context.getBeanNamesForType(EconomyRewards.class).length, "no rewards with the draft profile");
    }
}
