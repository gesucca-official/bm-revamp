package com.gsc.bm.sim;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.model.Character;
import com.gsc.bm.model.Resource;
import com.gsc.bm.model.cards.Card;
import com.gsc.bm.model.cards.LoadableCard;
import com.gsc.bm.model.game.ComPlayer;
import com.gsc.bm.model.game.Game;
import com.gsc.bm.model.game.Player;
import com.gsc.bm.model.game.bot.BotPlayer;
import com.gsc.bm.model.game.bot.ComLevel;
import com.gsc.bm.model.game.bot.RandomPolicy;
import com.gsc.bm.service.catalog.CatalogSource;
import com.gsc.bm.service.view.ViewExtractorServiceImpl;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SB-30b V3 (R03 2.4, D234 (5)): the additive field {@code level} of the opponent view. A computer of the live game carries its
 * level, the exact upper-case name of the header; a human and a computer without a level (playground, profile bozza, the plain
 * random {@link ComPlayer}) do not have the field at all, and the own view never has it. Nothing else of the view changes.
 */
class Sb30bViewLevelTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final ViewExtractorServiceImpl VIEWS = new ViewExtractorServiceImpl(new CatalogSource() {
        public List<String> cardBindings() { return List.of(); }
        public List<String> characterBindings() { return List.of(); }
        public boolean hasCard(String binding) { return false; }
        public boolean hasCharacter(String binding) { return true; }
        public Optional<CharacterGui> characterGui(String binding) { return Optional.of(new CharacterGui(binding, null)); }
    });

    private static Card card(String name, String json) {
        try {
            LoadableCard card = DataCards.instantiate(DataCards.definition(JSON.readTree(json.replace('\'', '"'))));
            card.setGuiName(name);
            card.setGuiRole("DAMAGE", "—");
            card.setGuiDamage("—");
            card.setGuiDamageAmount("—");
            return card;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static Card filler() {
        return card("Attesa", "{'binding':'t.Attesa','kind':'ACTION','targets':['SELF'],'self':[{'op':'gain','resource':'VIOLENCE','amount':1}]}");
    }

    private static Card basic() {
        return card("Basic", "{'binding':'t.Basic','kind':'ACTION','basic':true,'priority':-1,'targets':['SELF'],"
                + "'self':[{'op':'gain','resource':'ALERTNESS','amount':1}]}");
    }

    private static Card lastResort() {
        return card("Ultima", "{'binding':'t.Ultima','kind':'ACTION','lastResort':true,'targets':['OPPONENT'],"
                + "'target':[{'op':'damage','type':'HIT','amount':10}]}");
    }

    private static Character character(String id) {
        Map<Resource, Integer> resources = new EnumMap<>(Resource.class);
        resources.put(Resource.HEALTH, 500);
        resources.put(Resource.ALERTNESS, 10);
        return new Draft.DraftCharacter(id, resources, 3, Set.of());
    }

    private static List<Card> deck() {
        List<Card> deck = new ArrayList<>();
        for (int i = 0; i < 14; i++) deck.add(filler());
        return deck;
    }

    private static Player human(String id) {
        return new Player(id, character(id), basic(), List.of(), lastResort(), deck(), new Random(1));
    }

    private static BotPlayer computer(String id, ComLevel level) {
        return new BotPlayer(id, character(id), basic(), List.of(), lastResort(), deck(), new Random(2), new RandomPolicy(), level);
    }

    private static JsonNode viewFor(Game game, String viewer) { return JSON.valueToTree(VIEWS.extractViewFor(game, viewer)); }

    private static Set<String> fieldNames(JsonNode node) {
        Set<String> names = new TreeSet<>();
        node.fieldNames().forEachRemaining(names::add);
        return names;
    }

    @Test
    void eachLevelOfTheLiveComputerIsInTheOpponentViewWithItsExactName() {
        for (ComLevel level : ComLevel.values()) {
            Game game = new Game(List.of(human("u"), computer("ComPlayer_x", level)), "sb-30b-v3-" + level, false);
            JsonNode view = viewFor(game, "u");
            JsonNode com = view.path("players").path("ComPlayer_x");
            assertTrue(com.path("level").isTextual(), level + ": " + com);
            assertEquals(level.name(), com.path("level").asText());
            assertEquals(Set.of("playerId", "character", "cardsInHand", "deck", "level"), fieldNames(com), "only the field added");
            assertFalse(view.path("players").path("u").has("level"), "the own view of a human never has it");
        }
    }

    @Test
    void aHumanOpponentAndAComputerWithoutALevelHaveNoField() {
        Game game = new Game(List.of(human("a"), human("b"), computer("bozza", null), new ComPlayer("ComPlayer_r", character("r"),
                basic(), List.of(), lastResort(), deck(), new Random(3))), "sb-30b-v3-none", false);
        JsonNode view = viewFor(game, "a");
        for (String id : List.of("b", "bozza", "ComPlayer_r"))
            assertEquals(Set.of("playerId", "character", "cardsInHand", "deck"), fieldNames(view.path("players").path(id)), id);
        assertFalse(view.toString().contains("\"level\""), view.toString());
    }

    @Test
    void inAnFfaEveryComputerCarriesItsOwnLevelForEveryHuman() {
        Game game = new Game(List.of(human("a"), human("b"), computer("ComPlayer_1", ComLevel.NORMALE),
                computer("ComPlayer_2", ComLevel.NORMALE)), "sb-30b-v3-ffa", false);
        for (String viewer : List.of("a", "b")) {
            JsonNode players = viewFor(game, viewer).path("players");
            assertEquals("NORMALE", players.path("ComPlayer_1").path("level").asText(), viewer);
            assertEquals("NORMALE", players.path("ComPlayer_2").path("level").asText(), viewer);
            for (String human : List.of("a", "b")) assertFalse(players.path(human).has("level"), viewer + " sees " + human);
        }
    }
}
