package com.gsc.bm.service.view.model.client;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.gsc.bm.model.game.bot.ComLevel;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Builder
@Getter
public class ClientOpponentView extends AbstractClientPlayerView {
    private final String playerId;
    private final ClientCharacterView character;
    private final int cardsInHand;
    /** SB-16g 2a (D58), playground rules only: the copies found by a search, face up in this hand; absent when there are none. */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private final List<RevealedCardView> revealed;
    private final int deck;
    /**
     * SB-30b V3 (R03 2.4, D234 (5)): the level of a computer of the live game, fixed at the start, so that a client resuming from
     * another device knows it; absent for a human and for a computer without a level (playground, profile bozza).
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private final ComLevel level;
}
