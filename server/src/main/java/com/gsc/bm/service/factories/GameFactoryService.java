package com.gsc.bm.service.factories;

import com.gsc.bm.model.game.Game;
import com.gsc.bm.model.game.bot.ComLevel;
import com.gsc.bm.service.session.model.QueuedPlayer;

import java.util.List;

public interface GameFactoryService {

    /**
     * SB-29: the human starter is drawn in {@code category} (null: any), and the computer one in the same category (Q1, D190).
     * SB-30a (R01 2.2): the computer plays at {@code level}.
     */
    Game craftQuick1vComGame(String playerId, String category, ComLevel level);

    /** SB-30a (R01 2.2): the computer plays any starter at {@code level}. */
    Game craftOpen1vComGame(String username, String deckId, ComLevel level);

    /** SB-30a (R01 2.2, D203 (1)): the computers added to the FFA play at Normale. */

    Game craftQuickMultiPlayerGame(List<QueuedPlayer> players, String mode);

    /**
     * CA-0f, F3 (R01 2.5): a career match, {@code career1vCom} with one computer, {@code careerFfa} with two or more. The human plays the
     * starter {@code allyDeck} or the saved deck {@code deckId} of the same character; every computer plays its starter, in this order, at
     * {@code level}. The computers' ids are distinct.
     */
    default Game craftCareerGame(String username, String allyDeck, String deckId, List<String> computerDecks, ComLevel level) {
        throw new UnsupportedOperationException("Career matches are not available with this profile");
    }

    /**
     * CA-1m (R08a 2.7): as {@link #craftCareerGame(String, String, String, List, ComLevel)}, with the regular deck of the seats a
     * {@code Mazzo} names ({@code regular}: seat 0 the human, then the computers in order; a seat absent plays its whole starter). An empty
     * {@code regular} is the match of today. Only career matches come here: quick, open and PvP never do.
     */
    default Game craftCareerGame(String username, String allyDeck, String deckId, List<String> computerDecks, ComLevel level,
                                 java.util.Map<Integer, List<String>> regular) {
        throw new UnsupportedOperationException("Career matches are not available with this profile");
    }

    /**
     * CA-1m2 (R08a, DC44 (1)): as {@link #craftCareerGame(String, String, String, List, ComLevel, java.util.Map)}, with the wrapper of the
     * policy of the computers a {@code Bersagli} names ({@code bersagli}, by seat: 1 the first computer). An empty {@code bersagli} is the
     * match of CA-1m. Only the tutorial comes here with an entry: quick, open, PvP and the other careers never do.
     */
    default Game craftCareerGame(String username, String allyDeck, String deckId, List<String> computerDecks, ComLevel level,
                                 java.util.Map<Integer, List<String>> regular,
                                 java.util.Map<Integer, java.util.function.UnaryOperator<com.gsc.bm.model.game.bot.BotPolicy>> bersagli) {
        throw new UnsupportedOperationException("Career matches are not available with this profile");
    }

}
