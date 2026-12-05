package com.gsc.bm.service.factories;

import com.gsc.bm.model.game.Game;
import com.gsc.bm.model.game.Player;
import com.gsc.bm.model.game.bot.ComLevel;

public interface PlayerFactoryService {

    /**
     * SB-30a (R01 and R03 2.2, D203): a computer at {@code level} with a random starter of the category (any category when
     * {@code category} is null). The id keeps the prefix {@code ComPlayer_} (client-web/src/session.ts relies on it).
     */
    Player craftComPlayer(String category, ComLevel level);

    /** SB-29 (R01 2.1): a random starter of the category, or of any category when {@code category} is null. */
    Player craftRandomPlayer(String playerId, String category);

    /**
     * SB-29 (D190): the category a client asked for. Null or blank means no choice (null, any starter); a category with at
     * least one starter in the live set is returned as it is; any other value is an {@link IllegalArgumentException}.
     */
    String checkCategory(String category);

    Player craftOpenPlayer(String username, String deckId);

    /**
     * SB-30b V2 (D229 (4)): recreates the policy of every live Difficile and Maestro of the game from the live set, after a copy
     * or for the first time; the Maestro keeps the memory the game carries and gets {@code maestroLimitNanos} as its time limit
     * (0: none). Nothing to do for the other computers, nor for a factory without these levels (profile bozza).
     */
    default void attachComputers(Game game, long maestroLimitNanos) { }

    /**
     * CA-0f, F3 (R01 2.5): the human of a career match, playing the character of the starter {@code deck}: that starter of the live set,
     * lent by the story even if the account does not own it (D14), or, with {@code deckId}, a deck the account saved for the same character,
     * conforming to R02. A saved deck of another character is an {@link IllegalArgumentException}.
     */
    default Player craftCareerAlly(String username, String deck, String deckId) {
        throw new UnsupportedOperationException("Career matches are not available with this profile");
    }

    /** CA-0f, F3 (R01 2.5): a computer of a career match, playing the starter {@code deck} of its own character, at {@code level}. */
    default Player craftCareerComputer(String deck, ComLevel level) {
        throw new UnsupportedOperationException("Career matches are not available with this profile");
    }

    /**
     * CA-1m (R08a 2.7): the human of a career match with a {@code Mazzo}: the starter {@code deck} whose regular deck is {@code regular}
     * (basic, bound and last resort of the starter), never a saved deck ({@code deckId} must be null).
     */
    default Player craftCareerAlly(String username, String deck, String deckId, java.util.List<String> regular) {
        throw new UnsupportedOperationException("Career matches are not available with this profile");
    }

    /** CA-1m (R08a 2.7): a computer of a career match with a {@code Mazzo}: its starter {@code deck} with the regular deck {@code regular}. */
    default Player craftCareerComputer(String deck, ComLevel level, java.util.List<String> regular) {
        throw new UnsupportedOperationException("Career matches are not available with this profile");
    }

    /**
     * CA-1m2 (R08a, DC44 (1)): a computer of a career match under {@code Bersagli}: its starter {@code deck}, with the regular deck
     * {@code regular} of a {@code Mazzo} or, if null, the whole starter, and the policy of {@code level} wrapped by {@code bersagli}.
     */
    default Player craftCareerComputer(String deck, ComLevel level, java.util.List<String> regular,
                                       java.util.function.UnaryOperator<com.gsc.bm.model.game.bot.BotPolicy> bersagli) {
        throw new UnsupportedOperationException("Career matches are not available with this profile");
    }
}
