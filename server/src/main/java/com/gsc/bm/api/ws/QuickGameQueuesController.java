package com.gsc.bm.api.ws;

import com.gsc.bm.model.game.bot.ComLevel;
import com.gsc.bm.service.factories.GameFactoryService;
import com.gsc.bm.service.factories.PlayerFactoryService;
import com.gsc.bm.service.session.GameSessionService;
import com.gsc.bm.service.session.QueueService;
import com.gsc.bm.service.session.model.QueuedPlayer;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class QuickGameQueuesController {

    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(QuickGameQueuesController.class);

    /**
     * SB-29 (R01 2.1, D190): optional STOMP header of the quick joins with the starter category the human chose. Missing or empty
     * means any starter; an unknown value is refused on {@code /user/queue/game/error}. The body stays the playerId.
     */
    static final String CATEGORY = "category";

    private final SimpMessagingTemplate messagingTemplate;
    private final GameFactoryService gameFactoryService;
    private final GameSessionService gameSessionService;
    private final QueueService queueService;
    private final PlayerFactoryService playerFactoryService;

    public QuickGameQueuesController(SimpMessagingTemplate messagingTemplate,
                                     GameFactoryService gameFactoryService,
                                     PlayerFactoryService playerFactoryService,
                                     GameSessionService gameSessionService,
                                     QueueService queueService) {
        this.messagingTemplate = messagingTemplate;
        this.gameFactoryService = gameFactoryService;
        this.gameSessionService = gameSessionService;
        this.queueService = queueService;
        this.playerFactoryService = playerFactoryService;
    }


    @org.springframework.messaging.handler.annotation.MessageExceptionHandler(IllegalArgumentException.class)
    @SendToUser("/queue/game/error")
    public String unavailable(IllegalArgumentException error) { return error.getMessage(); }

    @MessageMapping("/game/quick/1vCom/join")
    @SendToUser("/queue/game/quick/1vCom/ready")
    public synchronized String queueForQuick1vCom(String playerId, @Header(name = CATEGORY, required = false) String category,
                                                  @Header(name = ComLevel.HEADER, required = false) String level,
                                                  Principal principal) {
        Caller.require(principal, playerId); // QI-3a (QI-R20): only for oneself
        String chosen = playerFactoryService.checkCategory(category); // SB-29: before anything is queued or created
        // SB-30a (R03 2.2, D203 (2)): missing level = Facile; an unknown one is refused on /user/queue/game/error, like the category
        ComLevel computer = ComLevel.parse(level);
        gameSessionService.checkAvailable(playerId);
        queueService.leaveAllQueues(new QueuedPlayer(playerId, true));
        return gameSessionService.newGame(
                gameFactoryService.craftQuick1vComGame(playerId, chosen, computer));
    }

    @MessageMapping("/game/quick/1v1/join")
    public synchronized void queueForQuick1v1(String playerId, @Header(name = CATEGORY, required = false) String category,
                                              Principal principal) {
        Caller.require(principal, playerId);
        String game = queueFor(QueueService.GameQueue.Q_1V1, playerId, true, playerFactoryService.checkCategory(category));
        if (game != null) {
            for (String participant : gameSessionService.getGame(game).getPlayers().keySet()) {
                messagingTemplate.convertAndSendToUser(participant, "/queue/game/quick/1v1/ready", game);
            }
        }
    }

    @MessageMapping("/game/quick/ffa/join")
    @SendTo("/topic/game/quick/ffa/joined")
    public synchronized List<QueuedPlayer> queueForQuickFfa(String playerId, @Header(name = CATEGORY, required = false) String category,
                                                            Principal principal) {
        Caller.require(principal, playerId);
        String game = queueFor(QueueService.GameQueue.Q_FFA, playerId, true, playerFactoryService.checkCategory(category));
        if (game != null)
            sendFfaReady(game);
        return queueService.getUsersInQueue(QueueService.GameQueue.Q_FFA);
    }

    /** QI-3a (QI-R21): only a human waiting in the FFA queue adds a computer; from anyone else the command does nothing. */
    @MessageMapping("/game/quick/ffa/join/com")
    @SendTo("/topic/game/quick/ffa/joined")
    public synchronized List<QueuedPlayer> addComPlayerToFfaQueue(Principal principal) {
        if (!waitingForFfa(principal)) return null; // no answer: the queue did not change
        String game = queueFor(QueueService.GameQueue.Q_FFA, "QueuedComPlayer", false, null);
        if (game != null)
            sendFfaReady(game);
        return queueService.getUsersInQueue(QueueService.GameQueue.Q_FFA);
    }

    /** QI-3a (QI-R21): only a human waiting in the FFA queue starts it; from anyone else the command does nothing. */
    @MessageMapping("/game/quick/ffa/start")
    public synchronized void forceStartFfaGame(Principal principal) {
        if (!waitingForFfa(principal)) return;
        Optional<List<QueuedPlayer>> queuedPlayers = queueService.flushQueue(QueueService.GameQueue.Q_FFA);
        if (queuedPlayers.isPresent()) {
            messagingTemplate.convertAndSend("/topic/game/quick/ffa/joined", queueService.getUsersInQueue(QueueService.GameQueue.Q_FFA));
            String game = newGameOrRequeue(QueueService.GameQueue.Q_FFA, queuedPlayers.get());
            if (game != null) sendFfaReady(game);
        }
    }

    private boolean waitingForFfa(Principal principal) {
        return principal != null && queueService.getUsersInQueue(QueueService.GameQueue.Q_FFA)
                .contains(new QueuedPlayer(principal.getName(), true));
    }

    private void sendFfaReady(String gameId) {
        gameSessionService.getGame(gameId).getPlayers().values().stream()
                .filter(p -> !(p instanceof com.gsc.bm.model.game.ComPlayer))
                .forEach(p -> messagingTemplate.convertAndSendToUser(p.getPlayerId(), "/queue/game/quick/ffa/ready", gameId));
    }

    private String queueFor(QueueService.GameQueue queue, String playerId, boolean human, String category) {
        if (human) { gameSessionService.checkAvailable(playerId); }
        Optional<List<QueuedPlayer>> queuedPlayers = queueService.joinQueue(
                new QueuedPlayer(playerId, human, category), queue);
        return queuedPlayers.map(players -> newGameOrRequeue(queue, players)).orElse(null);
    }

    /**
     * QI-3a (QI-R22): the queue is emptied before the match is created. If the creation fails because a human of the queue is no
     * longer available (in a match started by another way), the others wait again in the queue, humans first, and nothing is
     * answered. Any other failure goes on as before (the queue stays empty): the same players would fail again.
     */
    private String newGameOrRequeue(QueueService.GameQueue queue, List<QueuedPlayer> players) {
        try {
            return gameSessionService.newGame(gameFactoryService.craftQuickMultiPlayerGame(players,
                    queue == QueueService.GameQueue.Q_FFA ? "quickFFA" : "quick1v1"));
        } catch (RuntimeException failure) {
            List<QueuedPlayer> humans = new ArrayList<>(), computers = new ArrayList<>();
            for (QueuedPlayer p : players) {
                if (!p.isHuman()) { computers.add(p); continue; }
                try {
                    gameSessionService.checkAvailable(p.getPlayerId());
                    humans.add(p);
                } catch (IllegalArgumentException busy) {
                    LOG.warn("{} queue: {} is no longer available, left out", queue, p.getPlayerId());
                }
            }
            if (humans.size() + computers.size() == players.size()) throw failure;
            for (QueuedPlayer p : humans) queueService.joinQueue(p, queue);
            for (QueuedPlayer p : computers) queueService.joinQueue(p, queue); // refused if no human is back (QueueServiceImpl)
            LOG.warn("{} queue: match not created ({}), back in the queue: {}", queue, failure.getMessage(), queueService.getUsersInQueue(queue));
            if (queue == QueueService.GameQueue.Q_FFA)
                messagingTemplate.convertAndSend("/topic/game/quick/ffa/joined", queueService.getUsersInQueue(queue));
            return null;
        }
    }
}
