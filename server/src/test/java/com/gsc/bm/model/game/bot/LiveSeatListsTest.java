package com.gsc.bm.model.game.bot;

import com.gsc.bm.model.Resource;
import com.gsc.bm.model.game.Ruleset;
import org.junit.jupiter.api.Test;

import java.util.*;

import static com.gsc.bm.model.game.bot.DifficilePolicyTest.*;
import static com.gsc.bm.model.game.bot.MaestroPolicyTest.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * SB-30b V2 (V1 report «Per V2», D85 (3), D232 (6)): the Maestro's public lists by seat, on explicit positions. In open the
 * computer's starter and the human's custom deck may share a character: the lists by seat keep them apart. A custom deck shows
 * by itself only its basic (its bound cards only when the character has exactly two), no last resort; then only what is seen.
 */
class LiveSeatListsTest {

    static final BotView.CardSeen BASIC = bound("Basic", 1), SMACK2 = bound("Smack2", 2), SMACK3 = bound("Smack3", 2);
    static final Map<String, BotView.CardSeen> TEXT = Map.of("x.Impact", IMPACT, "x.Blow", BLOW, "Smack", SMACK, "Basic", BASIC,
            "x.Last", LAST, "x.Bottle", BOTTLE, "Stone", STONE);
    /** Both seats play the same character, «Spaz». */
    static final StarterList STARTER = new StarterList("Spaz", List.of(SMACK), LAST, List.of(STONE, STONE, STONE, BLOW, BLOW, IMPACT,
            IMPACT, BOTTLE));
    static final StarterList CUSTOM = ComPolicies.customList("Spaz", BASIC, List.of(SMACK, SMACK2, SMACK3));

    /** A two-seat view of the mirror: «me» (the computer) and «foe» (the human), both Spaz. */
    static BotView mirror(int turn, List<BotView.CardSeen> hand, int deck, int foeHand, int foeDeck, List<BotView.SeenMove> lastRound) {
        BotView.Seat base = seat("me", Map.of(Resource.VIOLENCE, 30), List.of());
        BotView.Seat me = new BotView.Seat("me", "Spaz", false, false, base.getResources(), Set.of(), List.of(), List.of(), 2, List.of());
        BotView.Seat foe = new BotView.Seat("foe", "Spaz", false, false, seat("foe", Map.of(), List.of()).getResources(), Set.of(),
                List.of(), List.of(), 2, List.of());
        return new BotView(turn, new BotView.Self(me, hand, deck, List.of()),
                List.of(new BotView.Opponent(foe, foeHand, foeDeck, List.of())), lastRound, Map.of(), Ruleset.D50);
    }

    @Test
    void aCustomDeckShowsItsBasicItsTwoBoundCardsOnlyWhenTheyAreTwoAndNoLastResort() {
        assertEquals(List.of("Basic"), names(CUSTOM.getFixed()), "three bound cards available: which two is not public");
        assertNull(CUSTOM.getLastResort());
        assertTrue(CUSTOM.isCustom());
        StarterList two = ComPolicies.customList("Spaz", BASIC, List.of(SMACK, SMACK2));
        assertEquals(List.of("Basic", "Smack", "Smack2"), names(two.getFixed()), "exactly two: both are in the deck (R02)");
        assertNull(two.getLastResort());
        assertEquals(List.of("Basic"), names(ComPolicies.customList("Spaz", BASIC, List.of(SMACK)).getFixed()));
    }

    /** The mirror: by character the human would get the computer's starter; by seat it gets the custom list. */
    @Test
    void inTheMirrorTheHumanSeatIsSampledFromTheCustomListAndTheComputerFromItsStarter() {
        BotView view = mirror(2, List.of(SMACK, STONE, BLOW, IMPACT), 5, 4, 16, List.of());
        PublicMemory memory = new PublicMemory();
        memory.observe(view);
        WorldSampler byCharacter = new WorldSampler(TEXT, Map.of("Spaz", STARTER));
        WorldSampler bySeat = new WorldSampler(TEXT, Map.of("Spaz", STARTER), Map.of("me", STARTER, "foe", CUSTOM));
        boolean starterCardsByCharacter = false;
        for (long seed = 0; seed < 100; seed++) {
            WorldSampler.World w = bySeat.sample(view, memory, new Random(seed));
            assertEquals(List.of("Basic"), names(w.hands.get("foe")), "nothing seen yet: only the basic of the custom deck");
            assertTrue(w.decks.get("foe").isEmpty(), "nothing seen yet: no card to guess its deck from");
            assertNull(w.lastResorts.get("foe"), "no last resort until seen");
            // The computer's own deck: its starter minus its hand
            assertEquals(List.of("Blow", "Bottle", "Impact", "Stone", "Stone"), sorted(names(w.decks.get("me"))));
            WorldSampler.World c = byCharacter.sample(view, memory, new Random(seed));
            if (names(c.hands.get("foe")).contains("Smack") && c.hands.get("foe").size() > 1) starterCardsByCharacter = true;
        }
        assertTrue(starterCardsByCharacter, "by character the human would be sampled from the computer's starter");
    }

    /** A bound card seen played stays in hand; the last resort seen played is the one in the world; regular cards seen fill the rest. */
    @Test
    void aCustomDeckGainsOnlyWhatIsSeen() {
        PublicMemory memory = new PublicMemory();
        memory.observe(mirror(1, List.of(SMACK, STONE, BLOW, IMPACT), 4, 4, 16, List.of()));
        memory.observe(mirror(2, List.of(SMACK, STONE, BLOW, IMPACT), 3, 4, 15,
                List.of(move("me", "Stone", null, null, null), move("foe", "Smack", "Blow", null, null))));
        memory.observe(mirror(3, List.of(SMACK, STONE, BLOW, IMPACT), 2, 4, 0,
                List.of(move("me", "Stone", null, null, null), move("foe", "Last", null, null, null))));
        BotView view = mirror(3, List.of(SMACK, STONE, BLOW, IMPACT), 2, 4, 0, List.of());
        WorldSampler sampler = new WorldSampler(TEXT, Map.of("Spaz", STARTER), Map.of("me", STARTER, "foe", CUSTOM));
        for (long seed = 0; seed < 50; seed++) {
            WorldSampler.World w = sampler.sample(view, memory, new Random(seed));
            List<String> hand = names(w.hands.get("foe"));
            assertTrue(hand.containsAll(List.of("Basic", "Smack", "Last")), "seen bound and last resort: " + hand);
            assertEquals(4, hand.size(), "the fourth card from the regular cards seen (Blow, discarded): " + hand);
            assertEquals("Blow", hand.get(3), hand.toString());
            assertEquals("Last", w.lastResorts.get("foe").getName());
        }
    }

    /** With lists by seat equal to the lists by character the Maestro computes the same values: the measures' path is unchanged. */
    @Test
    void listsBySeatEqualToTheListsByCharacterGiveTheSameValues() {
        BotView view = position();
        List<LegalMove> legal = view.legalMoves();
        MaestroPolicy byCharacter = new MaestroPolicy(new AggressivePolicy(), CATALOG, lists(), 12, 2);
        MaestroPolicy bySeat = new MaestroPolicy(new AggressivePolicy(), CATALOG, lists(), lists(), new PublicMemory(), 12, 2, 0);
        MaestroPolicy.Decision a = byCharacter.decide(view, legal, 77L), b = bySeat.decide(view, legal, 77L);
        assertEquals(12, a.worlds);
        assertArrayEquals(a.means, b.means, 0.0);
    }
}
