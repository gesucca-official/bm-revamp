package com.gsc.bm.service.factories;

import com.gsc.bm.bozza.BozzaDraft;
import com.gsc.bm.model.game.Game;
import com.gsc.bm.model.game.Player;
import com.gsc.bm.model.game.bot.BotPlayer;
import com.gsc.bm.model.game.bot.BotPolicy;
import com.gsc.bm.model.game.bot.ComLevel;
import com.gsc.bm.model.game.bot.LegalMove;
import com.gsc.bm.repo.external.UserDecksRecord;
import com.gsc.bm.repo.external.UserDecksRepository;
import com.gsc.bm.repo.internal.CardKeywordsRecord;
import com.gsc.bm.repo.internal.CardKeywordsRepository;
import com.gsc.bm.service.catalog.LiveSet;
import com.gsc.bm.service.session.model.QueuedPlayer;
import com.gsc.bm.service.view.ViewExtractorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.mock.env.MockEnvironment;

import java.util.*;
import java.util.function.UnaryOperator;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CA-1m2 (R08a, DC44 (1)): the wrapper of {@code Bersagli} reaches a computer only through the new career overload; quick, open, PvP and
 * the career matches without {@code Bersagli} never call it, and their computers keep the policy of their level.
 */
class CareerBersagliFactoryTest {

    private static final String SPAZIENZIO = "starter-spazienzio";
    private static final List<String> OTTO = List.of("bruiser.SuperImpact", "bruiser.SuperImpact", "bruiser.SeagullFly", "bruiser.SeagullFly",
            "base.com.MattoneDelCantiere", "bruiser.YouStop", "bruiser.Glare", "base.com.DentiStretti");

    private final LiveSet live;
    private final UserDecksRepository decks = mock(UserDecksRepository.class);

    CareerBersagliFactoryTest() throws Exception { live = new LiveSet(); }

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

    /** A wrapper that marks the policy it wraps, as {@code Bersagli} would. */
    static final class Marked implements BotPolicy {
        final BotPolicy inner;

        Marked(BotPolicy inner) { this.inner = inner; }

        @Override
        public LegalMove choose(com.gsc.bm.model.game.bot.BotView view, List<LegalMove> legalMoves, Random random) {
            return inner.choose(view, legalMoves, random);
        }
    }

    @Test
    void quickOpenPvpAndCareersWithoutBersagliNeverTakeTheNewBranch() {
        PlayerFactoryServiceImpl players = spy(players());
        when(decks.findById(any())).thenReturn(Optional.of(new UserDecksRecord("alice", "mia", new UserDecksRecord.UserStoredDeck(
                live.set().characterOf(SPAZIENZIO), live.set().basicOf(SPAZIENZIO), live.set().lastResortOf(SPAZIENZIO),
                live.set().boundOf(SPAZIENZIO), live.set().regularOf(SPAZIENZIO)))));
        GameFactoryServiceImpl games = games(players);
        List<Game> made = new ArrayList<>();
        for (ComLevel level : List.of(ComLevel.FACILE, ComLevel.NORMALE)) {
            made.add(games.craftQuick1vComGame("alice", null, level));
            made.add(games.craftOpen1vComGame("alice", "mia", level));
        }
        made.add(games.craftQuickMultiPlayerGame(List.of(new QueuedPlayer("alice", true), new QueuedPlayer("bob", true)), "quick1v1"));
        made.add(games.craftQuickMultiPlayerGame(List.of(new QueuedPlayer("alice", true), new QueuedPlayer("bob", true),
                new QueuedPlayer("c", false)), "quickFfa"));
        made.add(games.craftCareerGame("alice", SPAZIENZIO, null, List.of("starter-pino", "starter-mara"), ComLevel.FACILE));
        made.add(games.craftCareerGame("alice", SPAZIENZIO, null, List.of("starter-pino", "starter-mara"), ComLevel.FACILE, Map.of(1, List.of("base.pino.IlBanconeRegge", "base.pino.IlBanconeRegge", "base.pino.OffroIo", "base.pino.OffroIo", "base.com.Spintone",
                        "base.com.Spintone"))));
        made.add(games.craftCareerGame("alice", SPAZIENZIO, null, List.of("starter-pino", "starter-mara"), ComLevel.FACILE, Map.of(), Map.of()));
        verify(players, never()).craftCareerComputer(any(), any(), any(), any());
        for (Game g : made)
            for (Player p : g.getPlayers().values())
                if (p instanceof BotPlayer) assertNotEquals("Marked", ((BotPlayer) p).policyName());
    }

    @Test
    void theWrapperGoesToItsComputerOnly() {
        PlayerFactoryServiceImpl players = spy(players());
        GameFactoryServiceImpl games = games(players);
        Map<Integer, UnaryOperator<BotPolicy>> w = Map.of(2, Marked::new);
        Game g = games.craftCareerGame("alice", SPAZIENZIO, null, List.of("starter-pino", "starter-mara"), ComLevel.FACILE, Map.of(), w);
        List<Player> seats = new ArrayList<>(g.getPlayers().values());
        assertEquals("RandomPolicy", ((BotPlayer) seats.get(1)).policyName());
        assertEquals("Marked", ((BotPlayer) seats.get(2)).policyName());
        assertEquals(ComLevel.FACILE, ((BotPlayer) seats.get(2)).level());
        assertEquals(live.set().characterOf("starter-mara"), seats.get(2).getCharacter().getBindingName());
        assertEquals(new TreeSet<>(live.set().regularOf("starter-mara")), new TreeSet<>(seats.get(2).getInitialDeckDrawOrder()), "whole starter");
        verify(players, times(1)).craftCareerComputer(eq("starter-mara"), eq(ComLevel.FACILE), isNull(), any());
        // With a Mazzo list on the same seat, both apply.
        Game h = games.craftCareerGame("alice", "starter-pino", null, List.of("starter-mara", SPAZIENZIO), ComLevel.FACILE, Map.of(2, OTTO), w);
        Player s = new ArrayList<>(h.getPlayers().values()).get(2);
        assertEquals("Marked", ((BotPlayer) s).policyName());
        List<String> got = new ArrayList<>(s.getInitialDeckDrawOrder()), want = new ArrayList<>(OTTO);
        Collections.sort(got);
        Collections.sort(want);
        assertEquals(want, got);
        // Never the player: no seat 0, nor a seat beyond the computers.
        assertThrows(IllegalArgumentException.class, () -> games.craftCareerGame("alice", SPAZIENZIO, null, List.of("starter-pino", "starter-mara"),
                ComLevel.FACILE, Map.of(), Map.of(0, Marked::new)));
        assertThrows(IllegalArgumentException.class, () -> games.craftCareerGame("alice", SPAZIENZIO, null, List.of("starter-pino", "starter-mara"),
                ComLevel.FACILE, Map.of(), Map.of(3, Marked::new)));
    }
}
