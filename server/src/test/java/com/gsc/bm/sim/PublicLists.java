package com.gsc.bm.sim;

import com.gsc.bm.model.cards.Card;
import com.gsc.bm.model.game.Player;
import com.gsc.bm.model.game.bot.BotView;
import com.gsc.bm.model.game.bot.StarterList;

import java.util.*;

import static com.gsc.bm.sim.StarterBalanceMeasureTest.DECKS;

/**
 * SB-30b B5c (D85 (3)): the public lists of the five starters, by character binding, as the Maestro reads them: basic and bound
 * cards, last resort, regular cards with their copies (items included). Built as {@link PublicCatalog}: card text only, from a
 * fresh player of each deck; no game or hand enters a policy.
 */
final class PublicLists {

    private PublicLists() { }

    static Map<String, StarterList> of(PlayerSource draft) throws Exception {
        Map<String, BotView.CardSeen> catalog = PublicCatalog.of(draft);
        Map<String, StarterList> lists = new LinkedHashMap<>();
        for (String deck : DECKS) {
            Player p = draft.player(deck, "list", new Random(0), null);
            List<BotView.CardSeen> fixed = new ArrayList<>(), regular = new ArrayList<>();
            for (Card c : p.getCardsInHand())
                (c.isCharacterBound() || c.isBasicAction() ? fixed : regular).add(text(catalog, c));
            for (Card c : p.getDeck()) regular.add(text(catalog, c));
            for (Card c : p.getCharacter().getItems()) regular.add(text(catalog, c));
            regular.sort(Comparator.comparing(BotView.CardSeen::getName));
            String character = p.getCharacter().getBindingName();
            lists.put(character, new StarterList(character, fixed, text(catalog, p.getLastResortCard()), regular));
        }
        return Collections.unmodifiableMap(lists);
    }

    /** The catalog's text of the card (items with their consumed text), as the table reads it. */
    private static BotView.CardSeen text(Map<String, BotView.CardSeen> catalog, Card c) {
        return catalog.getOrDefault(c.getBindingName(), BotView.publicText(c));
    }
}
