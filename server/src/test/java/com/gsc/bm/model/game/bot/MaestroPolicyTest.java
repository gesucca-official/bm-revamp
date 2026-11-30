package com.gsc.bm.model.game.bot;

import com.gsc.bm.model.Resource;
import com.gsc.bm.model.cards.Card;
import com.gsc.bm.model.game.Ruleset;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.*;
import java.util.stream.Collectors;

import static com.gsc.bm.model.game.bot.DifficilePolicyTest.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * SB-30b B5c: the Maestro's new parts on explicit positions: the memory reads only what the views show, the sampler leaves
 * out what has been seen and respects failed searches, the moves are compared on common random numbers, the time limit stops
 * between worlds. The live set, the anti-cheat proof and the cost are in the sim tests.
 */
class MaestroPolicyTest {

    static final BotView.CardSeen STONE = stone(), SMACK = bound("Smack", 2), GLARE = glare();
    static final BotView.CardSeen BOTTLE = new BotView.CardSeen("Bottle", "x.Bottle", true, false, false, false, 0,
            Set.of(Card.CardTarget.SELF), Map.of(), "", "", "", "", false, null);
    static final BotView.CardSeen LAST = new BotView.CardSeen("Last", "x.Last", false, false, true, false, 0,
            Set.of(Card.CardTarget.OPPONENT), Map.of(), "", "", "", "", false, null);

    /** «me» and «foe» play characters of the same names (the seat helper gives the id as character). */
    static Map<String, StarterList> lists() {
        StarterList me = new StarterList("me", List.of(SMACK), LAST, List.of(STONE, STONE, STONE, BLOW, BLOW, IMPACT));
        StarterList foe = new StarterList("foe", List.of(SMACK), LAST,
                List.of(BLOW, BLOW, IMPACT, IMPACT, STONE, STONE, STONE, STONE, BOTTLE));
        return Map.of("me", me, "foe", foe);
    }

    static BotView.SeenMove move(String seat, String card, String discard, String searchedFor, BotView.CardSeen found) {
        return new BotView.SeenMove(seat, card, "SELF", false, discard == null ? Map.of() : Map.of(PublicMemory.DISCARD, discard),
                Map.of(), null, searchedFor, found, "");
    }

    static BotView turn(int turn, List<BotView.CardSeen> hand, int deck, List<BotView.CardSeen> foeItems, int foeHand, int foeDeck,
                        List<BotView.SeenMove> lastRound) {
        BotView.Seat me = seat("me", Map.of(Resource.VIOLENCE, 30), List.of());
        BotView.Seat base = seat("foe", Map.of(), List.of());
        BotView.Seat foe = new BotView.Seat("foe", "foe", false, false, base.getResources(), Set.of(), List.of(), List.of(), 2,
                foeItems);
        return new BotView(turn, new BotView.Self(me, hand, deck, List.of()),
                List.of(new BotView.Opponent(foe, foeHand, foeDeck, List.of())), lastRound, Map.of(), Ruleset.D50);
    }

    static byte[] bytes(Object o) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ObjectOutputStream s = new ObjectOutputStream(out)) { s.writeObject(o); }
        return out.toByteArray();
    }

    @Test
    void theMemoryReadsOnlyWhatTheViewsShow() throws Exception {
        PublicMemory memory = new PublicMemory();
        memory.observe(turn(4, List.of(SMACK, BLOW, STONE), 5, List.of(), 5, 6,
                List.of(move("me", "Glare", null, "x.Impact", null), move("foe", "Smack", "Blow", null, null))));
        BotView five = turn(5, List.of(SMACK, BLOW, STONE, IMPACT), 4, List.of(BOTTLE), 5, 4,
                List.of(move("me", "Stone", null, null, null), move("foe", "Glare", null, "x.Blow", BLOW)));
        memory.observe(five);
        assertEquals(Map.of("Smack", 1, "Blow", 1, "Glare", 1), memory.leftHand("foe"));
        assertEquals(Map.of("Smack", 1, "Glare", 1), memory.played("foe"));
        assertEquals(Map.of("Blow", 1), memory.found("foe"));
        assertEquals(Map.of("Bottle", 1), memory.arrived("foe"));
        assertEquals(Set.of("x.Impact"), memory.failedSearches("me"));
        assertEquals(Set.of(), memory.failedSearches("foe"));
        assertEquals(Map.of("Smack", 1, "Blow", 1, "Stone", 2, "Impact", 1), memory.drawn());
        byte[] before = bytes(memory);
        memory.observe(five);
        assertArrayEquals(before, bytes(memory), "a second view of the same turn changes nothing");
        assertEquals(5, memory.lastTurn());
        BotView.Seat other = seat("foe", Map.of(), List.of());
        BotView foeView = new BotView(6, new BotView.Self(other, List.of(), 0, List.of()), List.of(), List.of(), Map.of(), Ruleset.D50);
        assertThrows(IllegalStateException.class, () -> memory.observe(foeView), "one memory per player");
    }

    /** The opponent played both Blows and failed a search of Impact: no Blow anywhere, both Impacts in its hand. */
    @Test
    void theSamplerLeavesOutTheSeenCardsAndRespectsAFailedSearch() {
        PublicMemory memory = new PublicMemory();
        memory.observe(turn(3, List.of(SMACK, STONE), 4, List.of(), 5, 4, List.of(move("foe", "Blow", null, null, null))));
        memory.observe(turn(4, List.of(SMACK, STONE, BLOW), 3, List.of(), 5, 3,
                List.of(move("me", "Stone", null, null, null), move("foe", "Glare", null, "x.Impact", null),
                        move("foe", "Blow", null, null, null))));
        BotView view = turn(4, List.of(SMACK, STONE, BLOW), 3, List.of(), 5, 3, List.of());
        WorldSampler sampler = new WorldSampler(CATALOG, lists());
        for (long seed = 0; seed < 200; seed++) {
            WorldSampler.World w = sampler.sample(view, memory, new Random(seed));
            List<String> hand = names(w.hands.get("foe")), deck = names(w.decks.get("foe"));
            assertEquals(5, hand.size(), "hand " + hand);
            assertEquals(3, deck.size(), "deck " + deck);
            assertFalse(hand.contains("Blow") || deck.contains("Blow"), "seen Blows " + hand + deck);
            assertFalse(hand.contains("Bottle"), "an item is never in hand");
            assertFalse(deck.contains("Impact"), "a failed search: " + deck);
            assertEquals(List.of("Impact", "Impact", "Smack", "Stone", "Stone"), sorted(hand));
            assertEquals(List.of("Bottle", "Stone", "Stone"), sorted(deck));
            // Own deck: the list minus the hand and the Stone played: Stone, Blow, Impact in some order.
            assertEquals(List.of("Blow", "Impact", "Stone"), sorted(names(w.decks.get("me"))));
            assertEquals(names(w.hands.get("foe")), names(sampler.sample(view, memory, new Random(seed)).hands.get("foe")),
                    "same seed, same world");
        }
    }

    static List<String> names(List<BotView.CardSeen> cards) {
        return cards.stream().map(BotView.CardSeen::getName).collect(Collectors.toList());
    }

    static List<String> sorted(List<String> names) {
        List<String> s = new ArrayList<>(names);
        Collections.sort(s);
        return s;
    }

    static BotView position() {
        return turn(4, List.of(SMACK, BLOW, STONE, IMPACT), 3, List.of(), 5, 4, List.of());
    }

    /** The same move twice in the list: on common random numbers its two values are equal to the last bit. */
    @Test
    void movesAreComparedOnCommonRandomNumbers() {
        BotView view = position();
        List<LegalMove> legal = new ArrayList<>(view.legalMoves());
        assertTrue(legal.size() >= 3, legal.toString());
        legal.add(legal.get(0));
        legal.add(legal.get(1));
        MaestroPolicy maestro = new MaestroPolicy(new Prefer("Stone"), CATALOG, lists(), 40, 3);
        MaestroPolicy.Decision d = maestro.decide(view, legal, 11L);
        int n = legal.size();
        assertEquals(d.means[0], d.means[n - 2], 0.0, Arrays.toString(d.means));
        assertEquals(d.means[1], d.means[n - 1], 0.0, Arrays.toString(d.means));
        assertEquals(40, d.worlds);
        MaestroPolicy.Decision again = new MaestroPolicy(new Prefer("Stone"), CATALOG, lists(), 40, 3).decide(view, legal, 11L);
        assertArrayEquals(d.means, again.means, 0.0, "same seed, same values");
    }

    /** A clock that moves one unit at each reading. */
    static final class Ticks implements java.util.function.LongSupplier {
        long now;
        @Override public long getAsLong() { return ++now; }
    }

    @Test
    void theTimeLimitStopsBetweenWorlds() {
        BotView view = position();
        List<LegalMove> legal = view.legalMoves();
        // Start at 1; before world w the clock reads w + 2: worlds 0 and 1 start (1 and 2 units elapsed), world 2 does not.
        MaestroPolicy limited = new MaestroPolicy(new Prefer("Stone"), CATALOG, lists(), 50, 3, 3, new Ticks());
        assertEquals(2, limited.decide(view, legal, 5L).worlds);
        MaestroPolicy off = new MaestroPolicy(new Prefer("Stone"), CATALOG, lists(), 50, 3, 0, new Ticks());
        assertEquals(50, off.decide(view, legal, 5L).worlds, "no limit: every world");
        // Expired before the first world: the Normale's choice (the style prefers Stone, nothing lethal is shown).
        Prefer style = new Prefer("Stone");
        MaestroPolicy expired = new MaestroPolicy(style, CATALOG, lists(), 50, 3, 1, new Ticks());
        assertEquals(0, expired.decide(view, legal, 5L).worlds);
        LegalMove chosen = new MaestroPolicy(style, CATALOG, lists(), 50, 3, 1, new Ticks()).choose(view, legal, new Random(5));
        assertEquals("Stone", chosen.getCard().getName());
        assertEquals(legal, style.offered, "the Normale offered the style every move");
    }

    @Test
    void theMaestroChoosesALegalMoveAndPassesTiesToTheStyle() {
        BotView view = position();
        List<LegalMove> legal = view.legalMoves();
        Prefer style = new Prefer("Stone");
        MaestroPolicy maestro = new MaestroPolicy(style, CATALOG, lists(), 20, 3);
        LegalMove chosen = maestro.choose(view, legal, new Random(3));
        List<LegalMove> offered = style.offered;
        assertTrue(legal.contains(chosen));
        MaestroPolicy.Decision d = new MaestroPolicy(new Prefer("Stone"), CATALOG, lists(), 20, 3)
                .decide(view, legal, new Random(3).nextLong());
        List<LegalMove> best = d.best();
        assertTrue(best.contains(chosen), best + " " + chosen);
        if (best.size() > 1) assertEquals(best, offered, "the style breaks the tie among the best");
        // The archived 1.13 rules: the style alone.
        BotView archived = new BotView(view.getTurn(), view.getSelf(), view.getOpponents(), view.getLastRound(), Map.of(),
                Ruleset.LEGACY);
        assertEquals("Stone", new MaestroPolicy(new Prefer("Stone"), CATALOG, lists(), 20, 3)
                .choose(archived, archived.legalMoves(), new Random(3)).getCard().getName());
    }
}
