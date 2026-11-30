package com.gsc.bm.model.game.bot;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * D85 (3), D91 (4), SB-30b B5c (§2.4–§2.5 of the design): what one player has seen of the match, built only from the views it
 * receives, one instance per player and per match, never shared. Each view is read once per turn ({@link #observe}): the moves
 * of the last round (the card each seat played, its discard, the card a search found or the search that failed, public by
 * D50 (6)), the items each seat has in play (an item that arrives came from its deck) and the own hand (the own draws).
 * <p>
 * It holds names, bindings and counts only, in sorted maps: it is Serializable and its serialized form depends only on the
 * sequence of views, so the engine can copy it with the game (the live wiring, V2) and a test can compare two memories byte by
 * byte (§4, part 3). A turn the player does not decide (no view) is not seen: the memory then knows less, never more.
 */
public final class PublicMemory implements Serializable {

    private static final long serialVersionUID = 1L;
    /** The key of a discard in {@link BotView.SeenMove#getChoices()}. */
    static final String DISCARD = "DISCARD_ONE";

    private String owner;
    private int lastTurn = Integer.MIN_VALUE;
    /** By seat: the names of the cards played (voided too: the card leaves the hand all the same). */
    private final TreeMap<String, TreeMap<String, Integer>> played = new TreeMap<>();
    /** By seat: the names of the cards discarded by a bound card. */
    private final TreeMap<String, TreeMap<String, Integer>> discarded = new TreeMap<>();
    /** By seat: the names of the cards a search found (shown face up, D58). */
    private final TreeMap<String, TreeMap<String, Integer>> found = new TreeMap<>();
    /** By seat: the bindings a search did not find: when it failed, that deck held no copy, and decks only lose cards. */
    private final TreeMap<String, TreeSet<String>> failedSearches = new TreeMap<>();
    /** By seat: the items seen arriving in play (each came from that seat's deck). */
    private final TreeMap<String, TreeMap<String, Integer>> arrived = new TreeMap<>();
    /** By seat: the items in play at the last view, to see the next arrivals. */
    private final TreeMap<String, TreeMap<String, Integer>> itemsInPlay = new TreeMap<>();
    /** The own cards seen arriving in hand (draws and finds). */
    private final TreeMap<String, Integer> drawn = new TreeMap<>();
    private TreeMap<String, Integer> lastHand = new TreeMap<>();

    /** Reads the view, once per turn; a second view of the same turn changes nothing. */
    public void observe(BotView view) {
        String me = view.getSelf().getSeat().getPlayerId();
        if (owner == null) owner = me.intern();
        else if (!owner.equals(me)) throw new IllegalStateException("una memoria per giocatore: " + owner + ", non " + me);
        if (view.getTurn() <= lastTurn) return;
        lastTurn = view.getTurn();
        TreeMap<String, Integer> leftOwnHand = new TreeMap<>();
        for (BotView.SeenMove m : view.getLastRound()) {
            String seat = m.getPlayerId();
            add(played, seat, m.getCardName());
            if (seat.equals(me)) leftOwnHand.merge(key(m.getCardName()), 1, Integer::sum);
            if (m.isVoided()) continue;
            String discard = m.getChoices().get(DISCARD);
            if (discard != null) {
                add(discarded, seat, discard);
                if (seat.equals(me)) leftOwnHand.merge(key(discard), 1, Integer::sum);
            }
            if (m.getSearchedFor() != null) {
                if (m.getSearchFound() != null) add(found, seat, m.getSearchFound().getName());
                else failedSearches.computeIfAbsent(key(seat), k -> new TreeSet<>()).add(key(m.getSearchedFor()));
            }
        }
        items(view.getSelf().getSeat());
        for (BotView.Opponent o : view.getOpponents()) items(o.getSeat());
        TreeMap<String, Integer> hand = counts(view.getSelf().getHand());
        for (Map.Entry<String, Integer> e : hand.entrySet()) {
            int kept = Math.max(0, lastHand.getOrDefault(e.getKey(), 0) - leftOwnHand.getOrDefault(e.getKey(), 0));
            if (e.getValue() > kept) drawn.merge(e.getKey(), e.getValue() - kept, Integer::sum);
        }
        lastHand = hand;
    }

    private void items(BotView.Seat seat) {
        TreeMap<String, Integer> now = counts(seat.getItems());
        TreeMap<String, Integer> before = itemsInPlay.getOrDefault(seat.getPlayerId(), new TreeMap<>());
        for (Map.Entry<String, Integer> e : now.entrySet()) {
            int more = e.getValue() - before.getOrDefault(e.getKey(), 0);
            if (more > 0) arrived.computeIfAbsent(key(seat.getPlayerId()), k -> new TreeMap<>()).merge(e.getKey(), more, Integer::sum);
        }
        itemsInPlay.put(key(seat.getPlayerId()), now);
    }

    private static TreeMap<String, Integer> counts(List<BotView.CardSeen> cards) {
        TreeMap<String, Integer> counts = new TreeMap<>();
        for (BotView.CardSeen c : cards) counts.merge(key(c.getName()), 1, Integer::sum);
        return counts;
    }

    private static void add(TreeMap<String, TreeMap<String, Integer>> map, String seat, String name) {
        if (name != null) map.computeIfAbsent(key(seat), k -> new TreeMap<>()).merge(key(name), 1, Integer::sum);
    }

    /**
     * Names and ids are interned: Java serialization writes a string once and then refers to it, so without this two memories
     * with equal content could serialize differently (strings shared in one view, copied in the other).
     */
    private static String key(String s) { return s.intern(); }

    private static Map<String, Integer> of(TreeMap<String, TreeMap<String, Integer>> map, String seat) {
        TreeMap<String, Integer> m = map.get(seat);
        return m == null ? Map.of() : Collections.unmodifiableMap(m);
    }

    /** The cards that left this seat's hand in sight, by name: played and discarded. */
    public Map<String, Integer> leftHand(String seat) {
        TreeMap<String, Integer> left = new TreeMap<>(of(played, seat));
        of(discarded, seat).forEach((k, v) -> left.merge(k, v, Integer::sum));
        return Collections.unmodifiableMap(left);
    }

    public Map<String, Integer> played(String seat) { return of(played, seat); }

    public Map<String, Integer> found(String seat) { return of(found, seat); }

    /** The items seen arriving in play on this seat, by name. */
    public Map<String, Integer> arrived(String seat) { return of(arrived, seat); }

    /** The bindings this seat searched for without finding them. */
    public Set<String> failedSearches(String seat) {
        TreeSet<String> s = failedSearches.get(seat);
        return s == null ? Set.of() : Collections.unmodifiableSet(s);
    }

    /** The own cards seen arriving in hand, by name. */
    public Map<String, Integer> drawn() { return Collections.unmodifiableMap(drawn); }

    /** The last turn read, or {@link Integer#MIN_VALUE} before the first view. */
    public int lastTurn() { return lastTurn; }
}
