package com.gsc.bm.economy;

import com.fasterxml.jackson.databind.JsonNode;
import com.gsc.bm.conf.db.ApplicationDatabase;
import com.gsc.bm.economy.EconomyLedger.Movement;
import com.gsc.bm.economy.EconomyLedger.Operation;
import com.gsc.bm.repo.external.MatchEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * EC-1b (EC-1p §3–§5, E11 (5), E12 (4), E14): the career facts, the node offers, the complete set and the switch of V009 on real SQLite
 * files. Expected amounts from the model 1.0 and the consegne (docs/economia), not from {@link RewardAmounts}.
 */
class EconomyFactsTest {

    private static final String ALICE = "alice";

    @TempDir Path directory;

    private EconomyRewardsFixture withAlice(long seed) throws Exception {
        EconomyRewardsFixture f = new EconomyRewardsFixture(directory.resolve("application.sqlite"), null, seed);
        f.account(ALICE);
        return f;
    }

    @Test
    void theMilestonesOncePerAccount() throws Exception {
        EconomyRewardsFixture f = withAlice(1);
        Instant t = f.rome(1, "10:00:00");
        for (String id : List.of("tutorial", "pvp", "primo-finale", "cento-per-cento", "superboss"))
            f.fact(ALICE, "tappa:" + id, null, t, "{}");
        f.fact(ALICE, "tappa:sconosciuta", null, t, "{}");
        f.fact(ALICE, "achievement:principale:x", null, t, "{}");
        f.fact(ALICE, "interfaccia:al-suo-posto", null, t, "{}");
        f.rewards.settleAll();
        f.rewards.settleAll();
        assertEquals(List.of("JOLLY//=1"), f.of(ALICE, "fatto:tappa:tutorial"));
        assertEquals(List.of("BUSTA//ordinaria=1", "JOLLY//=1"), f.of(ALICE, "fatto:tappa:pvp"));
        assertEquals(List.of("BUSTA//ordinaria=1", "TAPPI//=500", "JOLLY//=1", "DENTI_GUADAGNATI//=20"), f.of(ALICE, "fatto:tappa:primo-finale"));
        assertEquals(List.of("JOLLY//=2", "DENTI_GUADAGNATI//=50"), f.of(ALICE, "fatto:tappa:cento-per-cento"));
        assertEquals(List.of("DENTI_GUADAGNATI//=50"), f.of(ALICE, "fatto:tappa:superboss"));
        assertNull(f.of(ALICE, "fatto:tappa:sconosciuta"), "an unknown milestone waits");
        assertNull(f.of(ALICE, "fatto:achievement:principale:x"));
        assertNull(f.of(ALICE, "fatto:interfaccia:al-suo-posto"));
        assertEquals(5, f.economy.balance(ALICE, Asset.JOLLY));
        assertEquals(2, f.economy.balance(ALICE, Asset.BUSTA));
        assertEquals(120, f.economy.balance(ALICE, Asset.DENTI_GUADAGNATI));
        assertEquals(500, f.economy.balance(ALICE, Asset.TAPPI), "a milestone is outside the daily cap and gives no mission");
        assertEquals(0, f.economy.balance(ALICE, Asset.APERTURA), "packs stay unopened");
    }

    /** An unlock of a starter gives it with its copies, once per account: nothing if the endowment already gave it. */
    @Test
    void anUnlockedStarterOnceAndNotIfAlreadyOwned() throws Exception {
        EconomyRewardsFixture f = withAlice(1);
        Instant t = f.rome(1, "10:00:00");
        f.fact(ALICE, "sblocco:starter-piera", null, t, "{\"starter\":\"starter-pino\"}");
        f.fact(ALICE, "sblocco:starter-spazienzio", null, t, "{\"starter\":\"starter-spazienzio\"}");
        f.fact(ALICE, "sblocco:pvp", null, t, "{}");
        f.rewards.settleAll();
        assertEquals(List.of("starter-mara", "starter-pino", "starter-spazienzio"), f.economy.starters(ALICE));
        var ops = f.ledger.operations(ALICE);
        assertEquals(3, ops.size());
        var pino = ops.get(2);
        assertEquals("starter:starter-pino", pino.origin);
        assertTrue(pino.data.contains("\"sblocco\"") && pino.data.contains("sblocco:starter-piera"), pino.data);
        // Its copies: the composition of the advanced starter in the set file, read here with Jackson.
        JsonNode set = EconomyRewardsFixture.MAPPER.readTree(new File("src/main/resources/sets/base.json"));
        JsonNode deck = null;
        for (JsonNode d : set.path("decks")) if (d.path("id").asText().equals("starter-pino")) deck = d;
        assertNotNull(deck);
        long copies = 0;
        for (Movement m : f.ledger.movements(pino.id)) if (m.asset == Asset.COPIA) copies += m.quantity;
        assertEquals(25, copies);
        assertTrue(f.ledger.movements(pino.id).contains(new Movement(Asset.COPIA, "base", deck.path("character").asText(), 1)));
        assertEquals(2, f.ledger.operations(ALICE).stream().filter(o -> o.origin.startsWith("starter:starter-spazienzio")
                || o.origin.startsWith("starter:starter-mara")).count(), "the endowment stays as it was");
        assertEquals(0, f.rewards.settleAll());
    }

    /** Facts written before the switch: only the one-off ones (E12 (4)); repetitions from the switch on. */
    @Test
    void factsBeforeTheSwitchOnlyTheOneOffOnes() throws Exception {
        EconomyRewardsFixture f = withAlice(5);
        Instant old = f.on.minusSeconds(86_400 * 3);
        f.fact(ALICE, "tappa:tutorial", null, old, "{}");
        f.fact(ALICE, "sblocco:starter-celestina", null, old, "{\"starter\":\"starter-tossico\"}");
        f.fact(ALICE, "vittoria:principale:i1", null, old, "{\"rarita\":\"COMMON\",\"set\":\"base\",\"partite\":[\"x\"]}");
        f.fact(ALICE, "ripetizione:old-game", null, old, "{}");
        f.fact(ALICE, "ripetizione:new-game", null, f.rome(1, "10:00:00"), "{}");
        f.rewards.settleAll();
        assertEquals(List.of("JOLLY//=1"), f.of(ALICE, "fatto:tappa:tutorial"));
        assertNotNull(f.of(ALICE, "starter:starter-tossico"));
        assertEquals(List.of(), f.of(ALICE, "fatto:vittoria:principale:i1"));
        assertEquals(3, f.rewards.offer(ALICE, "vittoria:principale:i1").size());
        assertNull(f.of(ALICE, "ripetizione:old-game"));
        assertEquals(10, f.tappi(ALICE, "ripetizione:new-game"));
    }

    /** The node offer: three distinct cards of the rarity, never a character, from the whole set; written once, the choice once. */
    @Test
    void theNodeOfferAndTheChoice() throws Exception {
        EconomyRewardsFixture f = withAlice(11);
        Instant t = f.rome(1, "10:00:00");
        String[] rarities = {"COMMON", "UNCOMMON", "RARE"};
        Set<String> characters = new HashSet<>(EconomyRewardsFixture.live().set().characterIds());
        for (int i = 0; i < 30; i++)
            f.fact(ALICE, "vittoria:principale:n" + i, null, t, "{\"rarita\":\"" + rarities[i % 3] + "\",\"set\":\"base\",\"partite\":[]}");
        f.fact(ALICE, "vittoria:principale:senza-carta", null, t, "{\"set\":\"base\",\"partite\":[]}");
        f.rewards.settleAll();
        Set<String> seen = new TreeSet<>();
        for (int i = 0; i < 30; i++) {
            List<String> offer = f.rewards.offer(ALICE, "vittoria:principale:n" + i);
            assertEquals(3, new HashSet<>(offer).size(), "three distinct: " + offer);
            for (String card : offer) {
                assertEquals(rarities[i % 3], EconomyRewardsFixture.rarity().get(card), card);
                assertFalse(characters.contains(card), card);
            }
            seen.addAll(offer);
        }
        assertTrue(seen.size() > 30, "drawn from the whole set, not a fixed few: " + seen.size());
        assertEquals(List.of(), f.rewards.offer(ALICE, "vittoria:principale:senza-carta"), "a node without a card offers nothing");
        assertEquals(List.of(), f.of(ALICE, "fatto:vittoria:principale:senza-carta"));
        // Reading again, settling again or restarting does not draw again.
        List<String> offer = f.rewards.offer(ALICE, "vittoria:principale:n0");
        EconomyRewardsFixture again = new EconomyRewardsFixture(f.file, null, 99);
        again.rewards.start();
        assertEquals(offer, again.rewards.offer(ALICE, "vittoria:principale:n0"));
        assertEquals(30, f.count("ECO003_NODE_OFFERS"));
        // The choice: one copy; the same again does nothing; another card, a card not offered or no offer are refused.
        long before = f.economy.copies(ALICE).getOrDefault("base/" + offer.get(1), 0L);
        assertTrue(f.rewards.choose(ALICE, "vittoria:principale:n0", offer.get(1)));
        assertEquals(before + 1, f.economy.copies(ALICE).get("base/" + offer.get(1)));
        assertFalse(f.rewards.choose(ALICE, "vittoria:principale:n0", offer.get(1)));
        assertEquals(EconomyException.Code.SCELTA_DIVERSA,
                assertThrows(EconomyException.class, () -> f.rewards.choose(ALICE, "vittoria:principale:n0", offer.get(2))).code);
        String other = EconomyRewardsFixture.live().set().cardBindings().stream().filter(c -> !offer.contains(c)).findFirst().orElseThrow();
        assertEquals(EconomyException.Code.CARTA_NON_OFFERTA,
                assertThrows(EconomyException.class, () -> f.rewards.choose(ALICE, "vittoria:principale:n1", other)).code);
        assertEquals(EconomyException.Code.OFFERTA_ASSENTE,
                assertThrows(EconomyException.class, () -> f.rewards.choose(ALICE, "vittoria:principale:nessuno", offer.get(0))).code);
        assertEquals(before + 1, f.economy.copies(ALICE).get("base/" + offer.get(1)));
    }

    /** The complete set: one copy of each of the 124 identities, characters, basic and last-resort cards included (EC-1b choice). */
    @Test
    void theCompleteSetAt124NotAt123() throws Exception {
        EconomyRewardsFixture f = withAlice(3);
        Set<String> all = new TreeSet<>(EconomyRewardsFixture.live().set().cardBindings());
        all.addAll(EconomyRewardsFixture.live().set().characterIds());
        assertEquals(124, all.size());
        assertEquals(all, f.cards.identities());
        f.fact(ALICE, "vittoria:principale:a", null, f.rome(1, "10:00:00"), "{\"rarita\":\"RARE\",\"set\":\"base\",\"partite\":[]}");
        f.fact(ALICE, "vittoria:principale:b", null, f.rome(1, "10:00:00"), "{\"rarita\":\"RARE\",\"set\":\"base\",\"partite\":[]}");
        f.rewards.settleAll();
        List<String> a = f.rewards.offer(ALICE, "vittoria:principale:a"), b = f.rewards.offer(ALICE, "vittoria:principale:b");
        String missingA = a.get(0), missingB = b.stream().filter(c -> !c.equals(missingA)).findFirst().orElseThrow();
        // Everything else, as copies of an operation of EC-2 (a purchase is represented already): 122 identities owned.
        Set<String> owned = new HashSet<>(f.economy.copies(ALICE).keySet());
        List<Movement> grant = new ArrayList<>();
        for (String id : all) if (!id.equals(missingA) && !id.equals(missingB) && !owned.contains("base/" + id))
            grant.add(new Movement(Asset.COPIA, "base", id, 1));
        f.ledger.write(new Operation(ALICE, OperationKind.ACQUISTO, "acquisto:prova", f.rome(1, "11:00:00"), null, null, null, grant));
        assertTrue(f.rewards.choose(ALICE, "vittoria:principale:a", missingA));
        assertNull(f.of(ALICE, "set-completo:base"), "123 of 124");
        assertEquals(0, f.economy.balance(ALICE, Asset.DENTI_GUADAGNATI));
        assertTrue(f.rewards.choose(ALICE, "vittoria:principale:b", missingB));
        assertEquals(List.of("DENTI_GUADAGNATI//=50", "TITOLO/base/set-completo=1"), f.of(ALICE, "set-completo:base"));
        assertEquals(50, f.economy.balance(ALICE, Asset.DENTI_GUADAGNATI));
    }

    /** A character is part of the set: every card but one character is not a complete set; its starter completes it. */
    @Test
    void theCharactersCountAndAStarterCanCompleteTheSet() throws Exception {
        EconomyRewardsFixture f = withAlice(3);
        String pino = EconomyRewardsFixture.live().set().characterOf("starter-pino");
        Set<String> owned = new HashSet<>(f.economy.copies(ALICE).keySet());
        List<Movement> grant = new ArrayList<>();
        for (String id : f.cards.identities()) if (!id.equals(pino) && !owned.contains("base/" + id)) grant.add(new Movement(Asset.COPIA, "base", id, 1));
        f.ledger.write(new Operation(ALICE, OperationKind.ACQUISTO, "acquisto:prova", f.rome(1, "11:00:00"), null, null, null, grant));
        f.fact(ALICE, "tappa:superboss", null, f.rome(1, "12:00:00"), "{}");
        f.rewards.settleAll();
        assertNull(f.of(ALICE, "set-completo:base"));
        f.fact(ALICE, "sblocco:starter-piera", null, f.rome(1, "13:00:00"), "{\"starter\":\"starter-pino\"}");
        f.rewards.settleAll();
        assertNotNull(f.of(ALICE, "set-completo:base"));
    }

    // ---- The switch of V009 ----

    private static final List<String> TO_V008 = List.of("V001__initial", "V002__match_events", "V003__match_registry",
            "V004__set_base_1_0_decks", "V005__careers", "V006__career_match_outcome", "V007__career_facts", "V008__economy_ledger");

    /** A database of before EC-1b (V008), written as the earlier server wrote it. */
    private static JdbcTemplate v008(Path file) throws Exception {
        var source = new DriverManagerDataSource("jdbc:sqlite:" + file);
        JdbcTemplate jdbc = new JdbcTemplate(source);
        jdbc.execute("PRAGMA foreign_keys=ON");
        for (int i = 0; i < TO_V008.size(); i++) {
            var resource = new ClassPathResource("db/application/" + TO_V008.get(i) + ".sql");
            var populator = new ResourceDatabasePopulator(resource);
            if (i >= 1) populator.setSeparator(";;");
            populator.execute(source);
            String sql = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n");
            jdbc.update("INSERT INTO BM_SCHEMA_VERSION VALUES (?,?,'synthetic')", i + 1, MatchEventRepository.sha256(sql.getBytes(StandardCharsets.UTF_8)));
        }
        return jdbc;
    }

    /**
     * V009: the matches concluded before it give nothing; a match recovered from the journal later but ended before the switch neither; a
     * match left open by the stop ends in a restart draw and gives nothing; the first match after the switch gives its reward.
     */
    @Test
    void theSwitchMarksTheConcludedMatchesAndOnlyLaterOnesPay() throws Exception {
        Path file = directory.resolve("v8.sqlite");
        JdbcTemplate old = v008(file);
        old.update("INSERT INTO USR001_CREDENTIALS VALUES (?,NULL,'synthetic-hash','USER')", ALICE);
        // Written with the repository of the archive on the V008 file: one concluded match, one still open at the stop.
        EconomyRewardsFixture.MatchWriter writer = new EconomyRewardsFixture.MatchWriter(new MatchEventRepository(old));
        Instant past = Instant.now().minusSeconds(3_600);
        writer.match("before", "quick1vCom", ALICE, List.of("NORMALE"), 5, "vittoria", past);
        writer.open("interrupted", "quick1vCom", ALICE, List.of("NORMALE"), 5, past.plusSeconds(60));
        assertEquals(8, old.queryForObject("SELECT COUNT(*) FROM BM_SCHEMA_VERSION", Integer.class));

        EconomyRewardsFixture f = new EconomyRewardsFixture(file, null, 1);
        assertEquals(9, f.jdbc.queryForObject("SELECT COUNT(*) FROM BM_SCHEMA_VERSION", Integer.class));
        assertEquals("senza-premio/prima dell'accensione", f.settlement("before"));
        assertNull(f.settlement("interrupted"));
        assertEquals(1, f.count("ECO005_SWITCHES"));
        // The restart closes the open match as a draw (the archive does it at startup), then a match recovered from the journal arrives.
        f.events.finalizeInterrupted("interrupted");
        f.match("journal", "quick1vCom", ALICE, List.of("NORMALE"), 5, "vittoria", f.on.minusSeconds(30));
        f.quick("after", ALICE, "vittoria", f.rome(1, "10:00:00"));
        f.rewards.start();
        assertEquals("senza-premio/draw da riavvio", f.settlement("interrupted"));
        assertEquals("senza-premio/prima dell'accensione", f.settlement("journal"));
        assertEquals(300, f.tappi(ALICE, "partita:after"), "the first valid win after the switch");
        assertNull(f.of(ALICE, "partita:before"));
        assertEquals("ok", f.jdbc.queryForObject("PRAGMA integrity_check", String.class));
        assertEquals(List.of(), f.jdbc.queryForList("PRAGMA foreign_key_check"));
        // Reopened: the switch stays the same and nothing is marked twice.
        JdbcTemplate reopened = new JdbcTemplate(ApplicationDatabase.open(file));
        assertEquals(f.on, Instant.parse(reopened.queryForObject("SELECT T_AT FROM ECO005_SWITCHES", String.class)));
        assertEquals(9, reopened.queryForObject("SELECT COUNT(*) FROM BM_SCHEMA_VERSION", Integer.class));
    }
}
