package com.gsc.bm.service.factories;

import com.gsc.bm.model.game.Game;
import com.gsc.bm.model.game.Player;
import com.gsc.bm.model.game.bot.BotPlayer;
import com.gsc.bm.model.game.bot.ComLevel;
import com.gsc.bm.repo.external.UserDecksRecord;
import com.gsc.bm.repo.external.UserDecksRepository;
import com.gsc.bm.repo.internal.CardKeywordsRecord;
import com.gsc.bm.repo.internal.CardKeywordsRepository;
import com.gsc.bm.service.catalog.LiveSet;
import com.gsc.bm.service.session.model.QueuedPlayer;
import com.gsc.bm.service.view.ViewExtractorService;
import com.gsc.bm.bozza.BozzaDraft;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.mock.env.MockEnvironment;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CA-1m (R08a 2.7, DC43, perimeter widened by the owner on 5 December 2026): the regular deck of a {@code Mazzo} reaches a seat only
 * through the new career overloads. Without a list every path plays {@code set.regularOf} as before, and quick, open and PvP never call
 * the new overloads.
 */
class CareerMazzoFactoryTest {

    private static final String SPAZIENZIO = "starter-spazienzio";
    /** The 8 cards of partita-2 in the proposal: regular cards of the starter, copies within the starter's. */
    private static final List<String> OTTO = List.of("bruiser.SuperImpact", "bruiser.SuperImpact", "bruiser.SeagullFly", "bruiser.SeagullFly",
            "base.com.MattoneDelCantiere", "bruiser.YouStop", "bruiser.Glare", "base.com.DentiStretti");

    private final LiveSet live;
    private final UserDecksRepository decks = mock(UserDecksRepository.class);

    CareerMazzoFactoryTest() throws Exception { live = new LiveSet(); }

    private PlayerFactoryServiceImpl players() {
        CardKeywordsRepository keywords = mock(CardKeywordsRepository.class);
        CardKeywordsRecord keyword = mock(CardKeywordsRecord.class);
        when(keyword.getHtml()).thenReturn("keyword");
        when(keywords.findById(anyString())).thenReturn(Optional.of(keyword));
        return new PlayerFactoryServiceImpl(live, new CharacterFactoryServiceImpl(live, mock(ViewExtractorService.class)), decks,
                new CardFactoryServiceImpl(live, keywords), new Random(3));
    }

    private GameFactoryServiceImpl games(PlayerFactoryService players) {
        return new GameFactoryServiceImpl(new MockEnvironment(), players, new StaticListableBeanFactory().getBeanProvider(BozzaDraft.class));
    }

    private static List<String> sorted(List<String> l) {
        List<String> s = new ArrayList<>(l);
        Collections.sort(s);
        return s;
    }

    private String deckOf(Player p) {
        String character = p.getCharacter().getBindingName();
        return live.starters().stream().filter(d -> live.set().characterOf(d).equals(character)).findFirst().orElseThrow();
    }

    /** The seat plays {@code deck} with {@code regular}, and basic, bound and last resort of the starter. */
    private void plays(Player p, String deck, List<String> regular) {
        assertEquals(live.set().characterOf(deck), p.getCharacter().getBindingName());
        List<String> special = new ArrayList<>(List.of(live.set().basicOf(deck)));
        special.addAll(live.set().boundOf(deck));
        assertEquals(special, p.getInitialSpecialCards());
        assertEquals(live.set().lastResortOf(deck), p.getLastResortCard().getBindingName());
        assertEquals(sorted(regular), sorted(p.getInitialDeckDrawOrder()), deck);
    }

    @Test
    void withoutAListEveryPathPlaysTheWholeStarterAsBefore() {
        PlayerFactoryServiceImpl players = players();
        for (String deck : live.starters()) {
            plays(players.craftCareerAlly("alice", deck, null), deck, live.set().regularOf(deck));
            plays(players.craftCareerComputer(deck, ComLevel.FACILE), deck, live.set().regularOf(deck));
        }
        for (int i = 0; i < 20; i++) {
            Player quick = players.craftRandomPlayer("alice", null), com = players.craftComPlayer(null, ComLevel.NORMALE);
            plays(quick, deckOf(quick), live.set().regularOf(deckOf(quick)));
            plays(com, deckOf(com), live.set().regularOf(deckOf(com)));
        }
        Game career = games(players).craftCareerGame("alice", SPAZIENZIO, null, List.of("starter-pino", "starter-mara"), ComLevel.FACILE);
        for (Player p : career.getPlayers().values()) plays(p, deckOf(p), live.set().regularOf(deckOf(p)));
        Game empty = games(players).craftCareerGame("alice", SPAZIENZIO, null, List.of("starter-pino"), ComLevel.FACILE, Map.of());
        for (Player p : empty.getPlayers().values()) plays(p, deckOf(p), live.set().regularOf(deckOf(p)));
    }

    @Test
    void aMazzoListIsTheRegularDeckOfItsSeatOnly() {
        PlayerFactoryServiceImpl players = players();
        plays(players.craftCareerAlly("alice", SPAZIENZIO, null, OTTO), SPAZIENZIO, OTTO);
        Player com = players.craftCareerComputer(SPAZIENZIO, ComLevel.FACILE, OTTO);
        plays(com, SPAZIENZIO, OTTO);
        assertEquals(ComLevel.FACILE, ((BotPlayer) com).level());
        // The last resort comes after the N cards, as with any deck (R02): the short deck brings it early.
        Player ally = players.craftCareerAlly("alice", SPAZIENZIO, null, OTTO);
        int drawn = 0;
        while (ally.getDeckSize() > 0) {
            assertFalse(ally.getCardsInHand().contains(ally.getLastResortCard()), "not before the deck is over");
            ally.drawCard();
            drawn++;
        }
        assertTrue(drawn <= 8);
        ally.drawCard();
        assertTrue(ally.getCardsInHand().contains(ally.getLastResortCard()), "after the 8 cards");
        assertThrows(IllegalArgumentException.class, () -> players.craftCareerAlly("alice", SPAZIENZIO, "mia", OTTO), "never a saved deck");
        assertThrows(IllegalArgumentException.class, () -> players.craftCareerComputer(SPAZIENZIO, ComLevel.FACILE, List.of()));

        // Seat 0 the human, then the computers in order: only the seats in the map change.
        List<String> pino = List.copyOf(live.set().regularOf("starter-pino")).subList(0, 6);
        Game g = games(players).craftCareerGame("alice", SPAZIENZIO, null, List.of("starter-pino", "starter-mara"), ComLevel.FACILE,
                Map.of(0, OTTO, 1, pino));
        List<Player> seats = new ArrayList<>(g.getPlayers().values());
        plays(seats.get(0), SPAZIENZIO, OTTO);
        plays(seats.get(1), "starter-pino", pino);
        plays(seats.get(2), "starter-mara", live.set().regularOf("starter-mara"));
        assertThrows(IllegalArgumentException.class, () -> games(players).craftCareerGame("alice", SPAZIENZIO, null, List.of("starter-pino"),
                ComLevel.FACILE, Map.of(2, OTTO)), "no seat 2 in a duel");
    }

    @Test
    void quickOpenAndPvpNeverTakeTheNewBranch() {
        PlayerFactoryServiceImpl players = spy(players());
        when(decks.findById(any())).thenReturn(Optional.of(new UserDecksRecord("alice", "mia", new UserDecksRecord.UserStoredDeck(
                live.set().characterOf(SPAZIENZIO), live.set().basicOf(SPAZIENZIO), live.set().lastResortOf(SPAZIENZIO),
                live.set().boundOf(SPAZIENZIO), live.set().regularOf(SPAZIENZIO)))));
        GameFactoryServiceImpl games = games(players);
        for (ComLevel level : List.of(ComLevel.FACILE, ComLevel.NORMALE)) {
            games.craftQuick1vComGame("alice", null, level);
            games.craftOpen1vComGame("alice", "mia", level);
        }
        games.craftQuickMultiPlayerGame(List.of(new QueuedPlayer("alice", true), new QueuedPlayer("bob", true)), "quick1v1");
        games.craftQuickMultiPlayerGame(List.of(new QueuedPlayer("alice", true), new QueuedPlayer("bob", true),
                new QueuedPlayer("c", false)), "quickFfa");
        // A career match without a Mazzo does not either.
        games.craftCareerGame("alice", SPAZIENZIO, null, List.of("starter-pino"), ComLevel.FACILE);
        verify(players, never()).craftCareerAlly(any(), any(), any(), anyList());
        verify(players, never()).craftCareerComputer(any(), any(), anyList());
    }
}
