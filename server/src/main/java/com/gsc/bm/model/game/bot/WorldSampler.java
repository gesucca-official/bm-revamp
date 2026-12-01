package com.gsc.bm.model.game.bot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/**
 * D85 (3), SB-30b B5c (§2.4 of the design): a world consistent with what one player can see, for the Maestro's search. Its
 * only inputs are the view, the public starter lists, the player's {@link PublicMemory} and the Random it is given; with the
 * same three and the same Random state it builds the same world.
 * <ul>
 *   <li><b>Own deck:</b> the own list minus the hand and what the memory saw leave it (played, discarded, items arrived), in a
 *       random order, as long as the view says: not even the own order is known.</li>
 *   <li><b>Opponent's hand:</b> its character's cards (basic and bound), the cards shown face up, its last resort when its
 *       deck is empty, then a draw without replacement from the rest of its list minus what has been seen; never an item (a
 *       drawn item goes in play).</li>
 *   <li><b>Opponent's deck:</b> what is left, in a random order, as long as the view says.</li>
 *   <li><b>Failed searches:</b> a deck that did not hold a card then does not hold it now (decks only lose cards): the copies
 *       left of that card go first into the covered hand, then the rest at random. This is exactly the draw conditioned on the
 *       search (§2.4 proposed a rejection with a fixed number of tries, which could fail); with no room left in the hand the
 *       copies left go to the deck, as the memory then knows less than the table.</li>
 *   <li><b>Custom deck</b> (no regular list): only the cards seen from that seat, as a pool with replacement; a card a search
 *       did not find is not put in its deck.</li>
 * </ul>
 * No inference from what the opponent did not play (§2.4): that is proposed apart, with its own proof.
 */
public final class WorldSampler {

    private final Map<String, BotView.CardSeen> catalog;
    private final Map<String, StarterList> lists;
    /** SB-30b V2: lists by player id, which win over {@link #lists}; empty in the measures. */
    private final Map<String, StarterList> bySeat;

    /** {@code lists} by character binding; {@code catalog} the public text by binding, for the table. */
    public WorldSampler(Map<String, BotView.CardSeen> catalog, Map<String, StarterList> lists) {
        this(catalog, lists, Map.of());
    }

    /**
     * SB-30b V2: with lists by player id too. In open the computer's starter and the human's custom deck may share a character:
     * a list by seat keeps them apart, and a seat without one falls back to the list of its character.
     */
    public WorldSampler(Map<String, BotView.CardSeen> catalog, Map<String, StarterList> lists, Map<String, StarterList> bySeat) {
        this.catalog = Map.copyOf(catalog);
        this.lists = Map.copyOf(lists);
        this.bySeat = Map.copyOf(bySeat);
    }

    /** The hidden part of a world: hands, decks (top last) and last resorts, by seat. */
    public static final class World {
        public final Map<String, List<BotView.CardSeen>> hands = new LinkedHashMap<>();
        public final Map<String, List<BotView.CardSeen>> decks = new LinkedHashMap<>();
        public final Map<String, BotView.CardSeen> lastResorts = new HashMap<>();
    }

    /** A table in world mode for the view's player. */
    public ViewTable table(BotView view, PublicMemory memory, Random random) {
        World w = sample(view, memory, random);
        return ViewTable.world(view, catalog, w.hands, w.decks, w.lastResorts);
    }

    /** The hidden part of one world, own seat first, then the opponents in the view's order. */
    public World sample(BotView view, PublicMemory memory, Random random) {
        World w = new World();
        BotView.Self self = view.getSelf();
        String me = self.getSeat().getPlayerId();
        StarterList own = list(me, self.getSeat().getCharacter());
        w.hands.put(me, new ArrayList<>(self.getHand()));
        List<BotView.CardSeen> pool = pool(own, memory, me, self.getSeat());
        removeEach(pool, self.getHand());
        Collections.shuffle(pool, random);
        w.decks.put(me, take(pool, self.getDeckSize(), random, own));
        if (own != null) w.lastResorts.put(me, own.getLastResort());
        for (BotView.Opponent o : view.getOpponents()) opponent(w, o, memory, random);
        return w;
    }

    private StarterList list(String seat, String character) {
        StarterList bySeatList = bySeat.get(seat);
        return bySeatList != null ? bySeatList : lists.get(character);
    }

    private void opponent(World w, BotView.Opponent o, PublicMemory memory, Random random) {
        String id = o.getSeat().getPlayerId();
        StarterList list = list(id, o.getSeat().getCharacter());
        BotView.CardSeen lastResort = lastResort(list, memory, id);
        List<BotView.CardSeen> known = new ArrayList<>();
        if (list != null) known.addAll(fixed(list, memory, id));
        List<BotView.CardSeen> shown = new ArrayList<>();
        for (BotView.RevealedSeen r : o.getRevealed()) shown.add(r.getCard());
        known.addAll(shown);
        if (list != null && lastResort != null && o.getDeckSize() == 0 && known.size() < o.getHandSize())
            known.add(lastResort);
        List<BotView.CardSeen> pool = pool(list, memory, id, o.getSeat());
        removeEach(pool, shown);
        int hidden = Math.max(0, o.getHandSize() - known.size());
        Set<String> failed = memory.failedSearches(id);
        List<BotView.CardSeen> rest = new ArrayList<>(pool);
        Collections.shuffle(rest, random);
        List<BotView.CardSeen> hand = new ArrayList<>(known), deck;
        if (list == null || list.isCustom()) {
            for (int i = 0; i < hidden && !rest.isEmpty(); i++) hand.add(nonItem(rest, random));
            hand.removeIf(Objects::isNull);
            rest.removeIf(c -> failed.contains(c.getBinding()));
            deck = take(rest, o.getDeckSize(), random, list);
        } else {
            int n = 0;
            // A failed search: the copies left of that card are not in the deck, so they are in the covered hand.
            for (int i = 0; n < hidden && i < rest.size(); )
                if (!rest.get(i).isItem() && failed.contains(rest.get(i).getBinding())) { hand.add(rest.remove(i)); n++; }
                else i++;
            for (int i = 0; n < hidden && i < rest.size(); )
                if (rest.get(i).isItem()) i++;
                else { hand.add(rest.remove(i)); n++; }
            deck = take(rest, o.getDeckSize(), random, list);
        }
        w.hands.put(id, hand);
        w.decks.put(id, deck);
        if (list != null) w.lastResorts.put(id, lastResort);
    }

    /**
     * The cards of the character always in hand. A starter: its list. A custom deck (V2, D232 (6)): the public part of its list
     * (the basic, the bound cards only when the character has exactly two) plus the bound cards seen played from that seat,
     * which stay in hand.
     */
    private List<BotView.CardSeen> fixed(StarterList list, PublicMemory memory, String seat) {
        if (!list.isCustom()) return list.getFixed();
        List<BotView.CardSeen> fixed = new ArrayList<>(list.getFixed());
        for (String name : memory.played(seat).keySet()) {
            BotView.CardSeen c = seen(name, BotView.CardSeen::isCharacterBound);
            if (c != null && fixed.stream().noneMatch(f -> f.getName().equals(name))) fixed.add(c);
        }
        return fixed;
    }

    /** A starter: its last resort. A custom deck (V2, D232 (6)): its own if the list has it, otherwise the one seen played. */
    private BotView.CardSeen lastResort(StarterList list, PublicMemory memory, String seat) {
        if (list == null) return null;
        if (!list.isCustom() || list.getLastResort() != null) return list.getLastResort();
        for (String name : memory.played(seat).keySet()) {
            BotView.CardSeen c = seen(name, BotView.CardSeen::isLastResort);
            if (c != null) return c;
        }
        return null;
    }

    /** The catalog's text of a card seen by name, if it is of the kind asked; the lowest binding wins, for repeatability. */
    private BotView.CardSeen seen(String name, java.util.function.Predicate<BotView.CardSeen> kind) {
        BotView.CardSeen found = null;
        for (BotView.CardSeen c : catalog.values())
            if (c.getName().equals(name) && kind.test(c) && (found == null || c.getBinding().compareTo(found.getBinding()) < 0)) found = c;
        return found;
    }

    /** The seat's list minus what the memory saw leave hand or deck; for a custom deck, the cards seen from that seat. */
    private List<BotView.CardSeen> pool(StarterList list, PublicMemory memory, String seat, BotView.Seat view) {
        List<BotView.CardSeen> pool = new ArrayList<>();
        if (list == null || list.isCustom()) {
            Map<String, BotView.CardSeen> byName = new LinkedHashMap<>();
            for (String name : memory.leftHand(seat).keySet()) addSeen(byName, name, list);
            for (String name : memory.arrived(seat).keySet()) addSeen(byName, name, list);
            for (String name : memory.found(seat).keySet()) addSeen(byName, name, list);
            pool.addAll(byName.values());
            return pool;
        }
        pool.addAll(list.getRegular());
        removeNames(pool, memory.leftHand(seat));
        removeNames(pool, memory.arrived(seat));
        return pool;
    }

    /** A card seen from a custom deck: its text from the catalog, if it is a regular card. */
    private void addSeen(Map<String, BotView.CardSeen> byName, String name, StarterList list) {
        for (BotView.CardSeen c : catalog.values())
            if (c.getName().equals(name) && !c.isCharacterBound() && !c.isBasicAction() && !c.isLastResort()) {
                byName.putIfAbsent(name, c);
                return;
            }
    }

    private static void removeNames(List<BotView.CardSeen> pool, Map<String, Integer> names) {
        for (Map.Entry<String, Integer> e : names.entrySet())
            for (int k = 0; k < e.getValue(); k++)
                for (int i = 0; i < pool.size(); i++)
                    if (pool.get(i).getName().equals(e.getKey())) { pool.remove(i); break; }
    }

    private static void removeEach(List<BotView.CardSeen> pool, List<BotView.CardSeen> cards) {
        for (BotView.CardSeen c : cards)
            for (int i = 0; i < pool.size(); i++)
                if (pool.get(i).getName().equals(c.getName())) { pool.remove(i); break; }
    }

    /** {@code size} cards from the (shuffled) rest; a custom deck repeats its seen cards, as the pool is a guess. */
    private static List<BotView.CardSeen> take(List<BotView.CardSeen> rest, int size, Random random, StarterList list) {
        List<BotView.CardSeen> deck = new ArrayList<>();
        if (list == null || list.isCustom()) {
            for (int i = 0; i < size && !rest.isEmpty(); i++) deck.add(rest.get(random.nextInt(rest.size())));
            return deck;
        }
        for (int i = 0; i < size && i < rest.size(); i++) deck.add(rest.get(i));
        return deck;
    }

    private static BotView.CardSeen nonItem(List<BotView.CardSeen> rest, Random random) {
        List<BotView.CardSeen> cards = new ArrayList<>();
        for (BotView.CardSeen c : rest) if (!c.isItem()) cards.add(c);
        return cards.isEmpty() ? null : cards.get(random.nextInt(cards.size()));
    }

}
