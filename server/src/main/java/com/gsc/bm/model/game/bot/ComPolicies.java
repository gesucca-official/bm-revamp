package com.gsc.bm.model.game.bot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * SB-30a (R03 2.2, D203): the policy of each computer player of the live game, a new instance per player. Facile is
 * {@link RandomPolicy}; Normale is {@link LethalAwarePolicy} around {@link SoughtHitPolicy} (ALWAYS) around the style of the
 * character's sheet ({@code botStyle} of the set file), the same chain as the measures of the Set Base (D74, D76, D77). Every
 * policy decides from {@link BotView} only: no engine type is imported here.
 * <p>
 * SB-30b V2 (R03 2.4, D229 (4), D231 (1)): Difficile and Maestro, with the parameters of B6 and the same wrapping of the style as
 * the ladder ({@code SoughtHitPolicy} ALWAYS around the sheet style): Difficile with {@link DifficilePolicy.Weights#LIVE},
 * Maestro with {@link MaestroPolicy#WORLDS}, {@link MaestroPolicy#HORIZON}, the live weights and the equal mix. Both hold the
 * public card text, which is not Serializable: the computer carries a {@link LivePolicy} and {@link #attach} recreates the policy
 * after every copy of the game, from the public text and lists given at the start.
 */
public final class ComPolicies {

    /** The styles of the set file's {@code botStyle} (docs/formato-file-set.md). */
    public static final Map<String, Supplier<BotPolicy>> STYLES;

    static {
        Map<String, Supplier<BotPolicy>> styles = new LinkedHashMap<>();
        styles.put("aggressivo", AggressivePolicy::new);
        styles.put("prudente", PrudentPolicy::new);
        styles.put("risorse", ResourceAwarePolicy::new);
        STYLES = Collections.unmodifiableMap(styles);
    }

    private final Map<String, String> styleByCharacter;
    /** V2: the public text of every card of the live set, by binding; null without the set (Facile and Normale only). */
    private final Map<String, BotView.CardSeen> catalog;
    /** V2: the public lists of the starters, by character binding. */
    private final Map<String, StarterList> starters;
    /** V2: the public part of a custom deck, by character binding (D232 (6)). */
    private final Map<String, StarterList> custom;

    /** The style of each character the computer may play; a missing or unknown style stops the start. Facile and Normale only. */
    public ComPolicies(Map<String, String> styleByCharacter) {
        this(styleByCharacter, null, Map.of(), Map.of());
    }

    /**
     * V2: with the public text of the live set's cards and its public lists, for Difficile and Maestro. {@code starters} and
     * {@code custom} by character binding; {@code custom} holds what a custom deck of that character shows by itself
     * ({@link #customList}).
     */
    public ComPolicies(Map<String, String> styleByCharacter, Map<String, BotView.CardSeen> catalog, Map<String, StarterList> starters,
                       Map<String, StarterList> custom) {
        for (Map.Entry<String, String> entry : styleByCharacter.entrySet())
            if (entry.getValue() == null || !STYLES.containsKey(entry.getValue()))
                throw new IllegalStateException("Stile del computer mancante o sconosciuto per " + entry.getKey() + ": "
                        + entry.getValue() + " (noti: " + STYLES.keySet() + ")");
        this.styleByCharacter = Collections.unmodifiableMap(new LinkedHashMap<>(styleByCharacter));
        this.catalog = catalog == null ? null : Map.copyOf(catalog);
        this.starters = Map.copyOf(starters);
        this.custom = Map.copyOf(custom);
    }

    /** The style of the character's sheet. */
    public String styleOf(String character) {
        String style = styleByCharacter.get(character);
        if (style == null) throw new IllegalArgumentException("Il personaggio non ha uno stile del computer: " + character);
        return style;
    }

    /** V2: the public text of the live set's cards, by binding (empty without the set). */
    public Map<String, BotView.CardSeen> catalog() { return catalog == null ? Map.of() : catalog; }

    /** V2: the public lists of the starters, by character binding. */
    public Map<String, StarterList> starters() { return starters; }

    /** V2: the public part of a custom deck, by character binding. */
    public Map<String, StarterList> custom() { return custom; }

    /**
     * A new policy for one computer player of the character at the level. Difficile: a {@link LivePolicy} already attached.
     * Maestro: a {@link LivePolicy} with a new memory, attached by {@link #attach} once the game knows its seats.
     */
    public BotPolicy policyFor(ComLevel level, String character) {
        switch (level) {
            case FACILE:
                return new RandomPolicy();
            case NORMALE:
                return new LethalAwarePolicy(new SoughtHitPolicy(STYLES.get(styleOf(character)).get(), SoughtHitPolicy.Timing.ALWAYS));
            case DIFFICILE: {
                requireSet(level);
                BotPolicy inner = sought(character);
                LivePolicy live = new LivePolicy(level, character, "DifficilePolicy(" + ((SoughtHitPolicy) inner).archiveName() + ")", null);
                live.attach(new DifficilePolicy(inner, catalog, DifficilePolicy.Weights.LIVE));
                return live;
            }
            case MAESTRO:
                requireSet(level);
                return new LivePolicy(level, character, MaestroPolicy.archiveName(sought(character), MaestroPolicy.WORLDS,
                        MaestroPolicy.HORIZON), new PublicMemory());
            default:
                throw new IllegalArgumentException("Livello sconosciuto: " + level);
        }
    }

    /**
     * V2: recreates the decision policy of a {@link LivePolicy} (after a copy of the game, or for the first time). For the
     * Maestro: {@code seat} is its player id, {@code characters} the character of every seat by player id, {@code customSeats}
     * the seats that play a custom deck (public: the mode says it), {@code limitNanos} its time limit (0: none). Each seat gets
     * its own public list, so a starter and a custom deck of the same character stay apart.
     */
    public void attach(LivePolicy live, String seat, Map<String, String> characters, Set<String> customSeats, long limitNanos) {
        BotPolicy inner = sought(live.character());
        switch (live.level()) {
            case DIFFICILE:
                live.attach(new DifficilePolicy(inner, catalog, DifficilePolicy.Weights.LIVE));
                return;
            case MAESTRO: {
                if (!characters.containsKey(seat)) throw new IllegalArgumentException("Posto sconosciuto: " + seat);
                live.attach(new MaestroPolicy(inner, catalog, starters, seatLists(characters, customSeats), live.memory(),
                        MaestroPolicy.WORLDS, MaestroPolicy.HORIZON, limitNanos));
                return;
            }
            default:
                throw new IllegalArgumentException("Solo Difficile e Maestro si agganciano: " + live.level());
        }
    }

    /**
     * V2: the public list of every seat, by player id: a custom seat the public part of a custom deck of its character, any other
     * seat the starter of its character (a character without a starter: as a custom deck). Two seats of the same character stay
     * apart.
     */
    public Map<String, StarterList> seatLists(Map<String, String> characters, Set<String> customSeats) {
        Map<String, StarterList> bySeat = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : characters.entrySet()) {
            StarterList list = customSeats.contains(e.getKey()) ? custom.get(e.getValue()) : starters.get(e.getValue());
            if (list == null) list = custom.get(e.getValue());
            if (list == null) list = StarterList.custom(e.getValue(), List.of(), null);
            bySeat.put(e.getKey(), list);
        }
        return bySeat;
    }

    /**
     * D85 (3), D232 (6): what a custom deck of a character shows by itself: its basic; its bound cards only when the character has
     * exactly two available (otherwise which two is not public); no last resort until one is seen.
     */
    public static StarterList customList(String character, BotView.CardSeen basic, List<BotView.CardSeen> availableBound) {
        List<BotView.CardSeen> fixed = new ArrayList<>();
        fixed.add(basic);
        if (availableBound.size() == 2) fixed.addAll(availableBound);
        return StarterList.custom(character, fixed, null);
    }

    private BotPolicy sought(String character) {
        return new SoughtHitPolicy(STYLES.get(styleOf(character)).get(), SoughtHitPolicy.Timing.ALWAYS);
    }

    private void requireSet(ComLevel level) {
        if (catalog == null) throw new IllegalStateException("Il livello " + level + " richiede il testo del set vivo");
    }
}
