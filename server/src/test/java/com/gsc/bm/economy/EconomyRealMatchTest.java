package com.gsc.bm.economy;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.bozza.BozzaDraft;
import com.gsc.bm.model.game.Game;
import com.gsc.bm.model.game.Move;
import com.gsc.bm.model.game.bot.BotPolicy;
import com.gsc.bm.model.game.bot.BotView;
import com.gsc.bm.model.game.bot.ComLevel;
import com.gsc.bm.model.game.bot.LegalMove;
import com.gsc.bm.repo.external.GameLogRepository;
import com.gsc.bm.repo.external.UserDecksRepository;
import com.gsc.bm.repo.internal.CardKeywordsRecord;
import com.gsc.bm.repo.internal.CardKeywordsRepository;
import com.gsc.bm.service.factories.CardFactoryServiceImpl;
import com.gsc.bm.service.factories.CharacterFactoryServiceImpl;
import com.gsc.bm.service.factories.GameFactoryServiceImpl;
import com.gsc.bm.service.factories.PlayerFactoryServiceImpl;
import com.gsc.bm.service.session.ConnectionsService;
import com.gsc.bm.service.session.GameLoggingServiceImpl;
import com.gsc.bm.service.session.GameSessionServiceImpl;
import com.gsc.bm.service.session.MatchArchiveService;
import com.gsc.bm.service.session.MatchVersions;
import com.gsc.bm.service.view.ViewExtractorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.core.env.Environment;
import org.springframework.mock.env.MockEnvironment;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * EC-1b: real quick matches against the computer, played to the end through the real session service, archive and factories on a real
 * SQLite file, then settled: at Normale the movements of the model 1.0 (ladder and daily mission), at Facile nothing.
 */
class EconomyRealMatchTest {

    private static final String ALICE = "alice";
    private final ObjectMapper mapper = new ObjectMapper();

    @TempDir Path directory;

    private GameSessionServiceImpl sessions;
    private PlayerFactoryServiceImpl players;
    private GameFactoryServiceImpl games;

    private void server(EconomyRewardsFixture f) throws Exception {
        MatchArchiveService archive = new MatchArchiveService(f.events, mapper, new MatchVersions());
        archive.finalizeInterruptedMatches();
        sessions = new GameSessionServiceImpl(mock(ConnectionsService.class),
                new GameLoggingServiceImpl(mock(Environment.class), mock(GameLogRepository.class), archive), mock(ViewExtractorService.class));
        CardKeywordsRepository keywords = mock(CardKeywordsRepository.class);
        CardKeywordsRecord keyword = mock(CardKeywordsRecord.class);
        when(keyword.getHtml()).thenReturn("keyword");
        when(keywords.findById(anyString())).thenReturn(Optional.of(keyword));
        players = new PlayerFactoryServiceImpl(EconomyRewardsFixture.live(),
                new CharacterFactoryServiceImpl(EconomyRewardsFixture.live(), mock(ViewExtractorService.class)),
                new UserDecksRepository(f.jdbc, mapper), new CardFactoryServiceImpl(EconomyRewardsFixture.live(), keywords));
        sessions.computers(players);
        games = new GameFactoryServiceImpl(new MockEnvironment(), players, new StaticListableBeanFactory().getBeanProvider(BozzaDraft.class));
    }

    /** Plays a quick match against a computer at {@code level}; the human plays as a Normale would. The final snapshot. */
    private Game play(ComLevel level, long seed) throws Exception {
        Game game = games.craftQuick1vComGame(ALICE, null, level);
        String id = sessions.newGame(game);
        BotPolicy policy = players.policies().policyFor(ComLevel.NORMALE, game.getPlayers().get(ALICE).getCharacter().getBindingName());
        Random random = new Random(seed);
        for (int i = 0; i < 2_000; i++) {
            Game now = sessions.snapshotGame(id);
            if (now.isOver()) { sessions.leaveGame(id, ALICE); return now; }
            if (now.getPendingMoves().stream().anyMatch(m -> m.getPlayerId().equals(ALICE))) { Thread.sleep(5); continue; }
            BotView view = BotView.of(now, ALICE);
            List<LegalMove> legal = view.legalMoves();
            assertFalse(legal.isEmpty());
            LegalMove l = policy.choose(view, legal, random);
            Map<Move.AdditionalAction, String> choices = new java.util.EnumMap<>(Move.AdditionalAction.class);
            if (l.getDiscard() != null) choices.put(Move.AdditionalAction.DISCARD_ONE, l.getDiscard());
            if (l.getItem() != null) choices.put(Move.AdditionalAction.TARGET_ITEM, l.getItem());
            Move m = new Move(l.getCard().getName(), ALICE, l.getTargetId(), id, choices);
            if (l.getSearch() != null) m.setSearchChoice(l.getSearch());
            sessions.submitMoveToGame(m, () -> { });
        }
        throw new AssertionError("match not over");
    }

    @Test
    void aRealQuickMatchAtNormaleGivesTheModelRewardsAndAtFacileNothing() throws Exception {
        EconomyRewardsFixture f = new EconomyRewardsFixture(directory.resolve("application.sqlite"), null, 1);
        f.account(ALICE);
        server(f);
        Game normale = play(ComLevel.NORMALE, 3);
        f.rewards.settleAll();
        String origin = "partita:" + normale.getGameId();
        // The human moved in every round: its turns are the rounds committed in the archive.
        int turns = 0;
        for (var e : f.events.read(normale.getGameId()))
            if (mapper.readTree(e.getJson()).path("kind").asText().equals("ROUND_COMMITTED")) turns++;
        if (turns >= 3) {
            String winner = normale.getWinner().orElse(null);
            long expected = ALICE.equals(winner) ? 300 : 25;
            assertEquals(expected, f.tappi(ALICE, origin), "winner " + winner + ", " + turns + " turns");
            assertEquals(1, f.ledger.operations(ALICE).stream().filter(o -> o.kind.equals("giornaliera")).count());
            assertEquals(300 + expected, f.economy.balance(ALICE, Asset.TAPPI));
            assertEquals("accreditata/valida", f.settlement(normale.getGameId()));
        } else {
            assertNull(f.of(ALICE, origin));
            assertEquals("senza-premio/meno di 3 turni del giocatore", f.settlement(normale.getGameId()));
        }
        Game facile = play(ComLevel.FACILE, 5);
        f.rewards.settleAll();
        assertNull(f.of(ALICE, "partita:" + facile.getGameId()));
        assertEquals("senza-premio/livello sotto Normale", f.settlement(facile.getGameId()));
        assertTrue(f.count("ECO004_SETTLED_MATCHES") >= 2);
    }
}
