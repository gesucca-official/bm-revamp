package com.gsc.bm.service.factories;

import com.gsc.bm.bozza.BozzaDraft;
import com.gsc.bm.model.game.Game;
import com.gsc.bm.model.game.Player;
import com.gsc.bm.model.game.Ruleset;
import com.gsc.bm.model.game.bot.ComLevel;
import com.gsc.bm.service.session.model.QueuedPlayer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class GameFactoryServiceImpl implements GameFactoryService {

    private final Environment env;
    private final PlayerFactoryService playerFactoryService;
    /** The rules of the matches: SB-28, {@link Ruleset#LIVE} (regulation 2.0), or those the profile bozza chooses (SB-16c). */
    private final Ruleset ruleset;

    @Autowired
    public GameFactoryServiceImpl(Environment env,
                                  PlayerFactoryService playerFactoryService,
                                  ObjectProvider<BozzaDraft> bozza) {
        this.env = env;
        this.playerFactoryService = playerFactoryService;
        BozzaDraft draft = bozza.getIfAvailable();
        this.ruleset = draft == null ? Ruleset.LIVE : draft.ruleset();
    }

    private Game withRules(Game game) {
        game.useRuleset(ruleset); // SB-28: always explicit, the engine's default is the legacy 1.13 of the old tests
        return game;
    }

    @Override
    public Game craftQuick1vComGame(String playerId, String category, ComLevel level) {
        return withRules(new Game(List.of(
                playerFactoryService.craftRandomPlayer(playerId, category),
                playerFactoryService.craftComPlayer(category, level)
        ), "quick1vCom", Objects.equals(env.getProperty("log.db"), "N")));
    }

    @Override
    public Game craftOpen1vComGame(String username, String deckId, ComLevel level) {
        return withRules(new Game(List.of(
                playerFactoryService.craftOpenPlayer(username, deckId),
                playerFactoryService.craftComPlayer(null, level)
        ), "open1vCom", Objects.equals(env.getProperty("log.db"), "N")));
    }

    /** CA-0f, F3: the modes of the career matches (docs/match-archive.md). */
    public static final String CAREER_1V_COM = "career1vCom", CAREER_FFA = "careerFfa";

    @Override
    public Game craftCareerGame(String username, String allyDeck, String deckId, List<String> computerDecks, ComLevel level) {
        return craftCareerGame(username, allyDeck, deckId, computerDecks, level, java.util.Map.of());
    }

    /** CA-1m (R08a 2.7): a seat with an entry in {@code regular} plays its starter with that regular deck; the others as before. */
    @Override
    public Game craftCareerGame(String username, String allyDeck, String deckId, List<String> computerDecks, ComLevel level,
                                java.util.Map<Integer, List<String>> regular) {
        if (computerDecks.isEmpty()) throw new IllegalArgumentException("A career match needs at least one computer");
        for (Integer seat : regular.keySet())
            if (seat < 0 || seat > computerDecks.size()) throw new IllegalArgumentException("No seat " + seat + " in this match");
        List<Player> players = new ArrayList<>(computerDecks.size() + 1);
        players.add(regular.containsKey(0) ? playerFactoryService.craftCareerAlly(username, allyDeck, deckId, regular.get(0))
                : playerFactoryService.craftCareerAlly(username, allyDeck, deckId));
        java.util.Set<String> ids = new java.util.HashSet<>(java.util.List.of(username));
        for (int k = 0; k < computerDecks.size(); k++) {
            String deck = computerDecks.get(k);
            List<String> list = regular.get(k + 1);
            Player computer = list == null ? playerFactoryService.craftCareerComputer(deck, level)
                    : playerFactoryService.craftCareerComputer(deck, level, list);
            // The ids are drawn: two computers of one match never share one.
            for (int i = 0; !ids.add(computer.getPlayerId()); i++) {
                if (i == 100) throw new IllegalStateException("No distinct computer id");
                computer = list == null ? playerFactoryService.craftCareerComputer(deck, level)
                        : playerFactoryService.craftCareerComputer(deck, level, list);
            }
            players.add(computer);
        }
        String mode = computerDecks.size() == 1 ? CAREER_1V_COM : CAREER_FFA;
        return withRules(new Game(players, mode, Objects.equals(env.getProperty("log.db"), "N")));
    }

    @Override
    public Game craftQuickMultiPlayerGame(List<QueuedPlayer> queuedPlayers, String type) {
        List<Player> players = new ArrayList<>(queuedPlayers.size());
        for (QueuedPlayer qp : queuedPlayers)
            players.add(
                    qp.isHuman()
                            ? playerFactoryService.craftRandomPlayer(qp.getPlayerId(), qp.getCategory())
                            // FFA computers: any starter (Q1, D190), at Normale (R01 2.2, D203 (1))
                            : playerFactoryService.craftComPlayer(null, ComLevel.NORMALE)
            );
        return withRules(new Game(players, type, Objects.equals(env.getProperty("log.db"), "N")));
    }

}
