package com.gsc.bm.model.game.bot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * D85 (3), SB-30b B5c: the public list of a starter as the Maestro reads it: the character's own cards (basic and bound, always
 * in hand), its last resort and the regular cards with their copies. The starter lists are public; with a custom deck only the
 * character's cards are known and {@link #getRegular()} is null: the Maestro then samples from the cards already seen.
 * Card text only, no engine object. Not Serializable, like the catalog (card text is not).
 */
public final class StarterList {

    private final String character;
    private final List<BotView.CardSeen> fixed;
    private final BotView.CardSeen lastResort;
    private final List<BotView.CardSeen> regular;

    public StarterList(String character, List<BotView.CardSeen> fixed, BotView.CardSeen lastResort, List<BotView.CardSeen> regular) {
        this.character = Objects.requireNonNull(character);
        this.fixed = List.copyOf(fixed);
        this.lastResort = lastResort;
        this.regular = regular == null ? null : Collections.unmodifiableList(new ArrayList<>(regular));
    }

    /** A custom deck (D85 (3)): only the character's cards are public. */
    public static StarterList custom(String character, List<BotView.CardSeen> fixed, BotView.CardSeen lastResort) {
        return new StarterList(character, fixed, lastResort, null);
    }

    /** The character's binding, as {@link BotView.Seat#getCharacter()} shows it. */
    public String getCharacter() { return character; }

    /** Basic and bound cards: they never leave the hand. */
    public List<BotView.CardSeen> getFixed() { return fixed; }

    public BotView.CardSeen getLastResort() { return lastResort; }

    /** The regular cards with their copies, or null for a custom deck. */
    public List<BotView.CardSeen> getRegular() { return regular; }

    public boolean isCustom() { return regular == null; }
}
