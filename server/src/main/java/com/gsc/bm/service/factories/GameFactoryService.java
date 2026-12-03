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

}
