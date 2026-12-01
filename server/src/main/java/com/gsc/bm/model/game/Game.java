package com.gsc.bm.model.game;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.gsc.bm.model.Resource;
import com.gsc.bm.model.Character;
import com.gsc.bm.model.cards.Card;
import com.gsc.bm.model.game.status.Vulnerability;
import lombok.Getter;
import lombok.ToString;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.codec.binary.Hex;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Log4j2
@Getter
@ToString
public class Game implements Serializable {

    // TODO move this in its own file?
    public static class LoggingList extends ArrayList<String> implements Serializable {

        private final boolean printLogs;

        public LoggingList(boolean printLogs) {
            this.printLogs = printLogs;
        }

        @Override
        public boolean add(String s) {
            if (printLogs)
                log.info(s);
            return super.add(s);
        }
    }

    private String gameId;
    private final Map<String, Player> players;

    private final List<Move> pendingMoves = new ArrayList<>();

    private final List<Move> resolvedMoves = new ArrayList<>();
    private final Map<String, List<String>> timeBasedEffects = new HashMap<>();

    private final Map<String, String> forfeits = new LinkedHashMap<>();
    private final Map<String, Long> moveDeadlines = new LinkedHashMap<>();
    private final Map<String, Long> reconnectDeadlines = new LinkedHashMap<>();
    private String outcomeReason;
    /** SB-28: {@link Ruleset#LEGACY} (regulation 1.13) by default, for the tests and measurements before SB-28; the live factory always sets {@link Ruleset#LIVE}. */
    @JsonIgnore
    @ToString.Exclude
    private Ruleset ruleset = Ruleset.LEGACY;
    /** SB-16g 2a, playground only: the last id given to a vulnerability token or to a card found by a search (D58, D69). */
    @JsonIgnore
    @ToString.Exclude
    private int revealSerial = 0;

    /** Chooses the rules of this match, before its first turn; every character follows them too. */
    public void useRuleset(Ruleset ruleset) {
        if (turn != 0 || !resolvedMoves.isEmpty()) throw new IllegalStateException("rules are chosen before the first turn");
        this.ruleset = Objects.requireNonNull(ruleset);
        for (Player p : players.values()) p.getCharacter().useRuleset(ruleset);
    }

    public boolean isEliminated(String playerId) {
        return forfeits.containsKey(playerId) || players.get(playerId).getCharacter().isDead();
    }

    public void forfeit(String playerId, String reason) {
        if (!isEliminated(playerId)) {
            forfeits.putIfAbsent(playerId, reason);
            pendingMoves.removeIf(m -> playerId.equals(m.getPlayerId()));
            // SB-16g 2a: an eliminated player keeps no face-up card and no vulnerability token.
            dropRevealed(players.get(playerId));
            if (isOver()) for (Player p : players.values()) dropRevealed(p);
        }
    }

    public void noteOutcome(String reason) { if (outcomeReason == null) { outcomeReason = reason; } }

    private int turn = 0; // why keeping it here? client could use it
    @JsonIgnore
    private final String type;
    @JsonIgnore
    private final LoggingList loggedTurnEvents;

    @JsonProperty
    public boolean isOver() {
        int dead = 0;
        for (String playerId : players.keySet())
            if (isEliminated(playerId))
                dead++;
        return dead >= players.size() - 1;
    }

    @JsonProperty
    public Optional<String> getWinner() {
        if (isOver())
            for (String playerId : players.keySet())
                if (!isEliminated(playerId))
                    return Optional.of(players.get(playerId).getPlayerId());
        return Optional.empty();
    }

    public Game(List<Player> players, String type, boolean printLogs) {
        generateGameId(players);
        this.type = type;
        // rearrange players in a map
        this.players = new LinkedHashMap<>(players.size());
        for (Player p : players)
            this.players.put(p.getPlayerId(), p);

        loggedTurnEvents = new LoggingList(printLogs);
    }

    /** Restore a coherent object graph after a failed service transaction. */
    public void restoreFrom(Game snapshot) {
        players.clear(); players.putAll(snapshot.players);
        pendingMoves.clear(); pendingMoves.addAll(snapshot.pendingMoves);
        resolvedMoves.clear(); resolvedMoves.addAll(snapshot.resolvedMoves);
        timeBasedEffects.clear(); timeBasedEffects.putAll(snapshot.timeBasedEffects);
        loggedTurnEvents.clear(); loggedTurnEvents.addAll(snapshot.loggedTurnEvents);
        turn = snapshot.turn;
        forfeits.clear(); forfeits.putAll(snapshot.forfeits);
        moveDeadlines.clear(); moveDeadlines.putAll(snapshot.moveDeadlines);
        reconnectDeadlines.clear(); reconnectDeadlines.putAll(snapshot.reconnectDeadlines);
        outcomeReason = snapshot.outcomeReason;
        ruleset = snapshot.ruleset;
        revealSerial = snapshot.revealSerial;
    }

    public void submitMove(Move move) throws IllegalMoveException {
        Move.MoveCheckResult moveCheckResult = move.isValidFor(this);
        if (moveCheckResult.isValid()) {
            if (ruleset.playground() && !move.isVoid()) move.setSearchAvailable(available(move));
            pendingMoves.add(move);
        } else {
            loggedTurnEvents.add("An Invalid Move has been Submitted: " + move);
            throw new IllegalMoveException(move.getPlayerId(), moveCheckResult.getComment());
        }
    }

    @JsonIgnore
    public boolean isReadyToResolveMoves() {
        autoSubmitDeadPlayersMove();
        autoSubmitComPlayersMove();
        return !isOver() && pendingMoves.size() == players.size();
    }

    public void resolveMoves(Consumer<Game> endChainCallback, BiConsumer<Integer, List<String>> turnEventsLogDrain) {
        resolveMoves(endChainCallback, turnEventsLogDrain, (stage, game) -> {});
    }

    /** Observes complete round boundaries; does not affect ordering or decisions. */
    public void resolveMoves(Consumer<Game> endChainCallback, BiConsumer<Integer, List<String>> turnEventsLogDrain,
                             BiConsumer<String, Game> observer) {
        if (!isReadyToResolveMoves())
            throw new RuntimeException("Trying to Resolve Moves when Game is not Ready!");

        observer.accept("ROUND_READY", this);

        pendingMoves.removeAll(
                pendingMoves.stream().filter(Move::isVoid).collect(Collectors.toList())
        );

        for (Move m : pendingMoves)
            m.applyCostTo(this);

        pendingMoves.sort(
                Comparator.comparingInt(
                        m -> {
                            Move move = (Move) m; // I am not sure why I have to downcast here
                            return -getCardFromHand(move.getPlayerId(), move.getPlayedCardName()).getPriority();
                        }
                ).thenComparingInt(
                        m -> -getSelf((Move) m).getCharacter().getResources().get(Resource.ALERTNESS)
                ).thenComparingInt(m -> new ArrayList<>(players.keySet()).indexOf(((Move)m).getPlayerId())));

        // D50, point 1 (playground only): speed group = same priority and same ALERTNESS after costs, fixed with the order.
        Map<Move, Long> speed = new IdentityHashMap<>();
        if (ruleset.playground())
            for (Move m : pendingMoves)
                speed.put(m, ((long) getCardFromHand(m.getPlayerId(), m.getPlayedCardName()).getPriority() << 32)
                        + (getSelf(m).getCharacter().getResources().get(Resource.ALERTNESS) & 0xffffffffL));
        Long group = null;
        Set<String> downAtGroupStart = new HashSet<>();
        // D71/M3: the preexisting marks satisfied by this turn, kept active through periodic effects.
        Set<Player.Revealed> satisfied = Collections.newSetFromMap(new IdentityHashMap<>());

        for (Move m : pendingMoves) {
            if (ruleset.playground()) {
                if (!speed.get(m).equals(group)) {
                    group = speed.get(m);
                    downAtGroupStart.clear();
                    for (Player p : players.values()) if (p.getCharacter().isDead()) downAtGroupStart.add(p.getPlayerId());
                }
                voidIfDown(m, downAtGroupStart);
            }
            // D71/M3: only marks that existed before this move can be satisfied by its play.
            if (ruleset.playground()) {
                Player owner = getSelf(m);
                Card announced = getCardFromHand(m.getPlayerId(), m.getPlayedCardName());
                if (announced instanceof com.gsc.bm.model.cards.AbstractCard)
                    m.setPlayedRole(((com.gsc.bm.model.cards.AbstractCard) announced).getRole());
                // SB-17 (D106 (3)): a move voided by a counter printed with «il suo gettone resta» satisfies no token.
                if (!m.isKeepsToken()) {
                    boolean activeTokenSatisfied = false;
                    for (Player.Revealed r : owner.getRevealed()) {
                        if (satisfied.contains(r) || !r.getCard().getName().equalsIgnoreCase(m.getPlayedCardName())) continue;
                        boolean hasToken = owner.getCharacter().getStatuses().stream()
                                .anyMatch(status -> Objects.equals(status.getExposure(), r.getId()));
                        // D180: close reminders without tokens as well as the oldest active token, all at end of turn.
                        if (hasToken && activeTokenSatisfied) continue;
                        satisfied.add(r);
                        activeTokenSatisfied |= hasToken;
                    }
                }
            }
            // SB-16i («Gioca d'anticipo»), playground only: decided when the move resolves, from the order already fixed.
            Card played = getCardFromHand(m.getPlayerId(), m.getPlayedCardName());
            boolean keywordAhead = ruleset.playground() && com.gsc.bm.model.cards.PrintedEffects.hasAhead(played);
            boolean ahead = keywordAhead && !m.isVoid() && aheadOfTarget(m, speed);
            if (keywordAhead) getSelf(m).getCharacter().setAhead(ahead);
            m.applyEffectTo(this);
            Player self = getSelf(m);
            self.getCharacter().setAhead(false);
            if (keywordAhead) {
                m.setAhead(ahead);
                m.note("Gioca d'anticipo: " + (ahead ? "sì" : "no"));
            }
            // SB-16i («Rincara»), playground only: every play counts, voided too; the move shows the earlier plays.
            if (ruleset.playground()) {
                if (com.gsc.bm.model.cards.PrintedEffects.hasPerPlay(played)) m.setPlays(self.getCharacter().playsOf(m.getPlayedCardName()));
                self.getCharacter().countPlay(m.getPlayedCardName());
            }
            // A search step runs only if the move resolved; a voided move draws normally.
            List<String> searches = self.getCharacter().takeRequestedSearches();
            String search = searches == null ? null : chosen(m, self, searches);
            Vulnerability vulnerability = self.getCharacter().takeRequestedVulnerability();
            Card card = getCardFromHand(m.getPlayerId(), m.getPlayedCardName());
            self.discardCard(card);
            Card found = null;
            boolean searched = false;
            if (self.getCardsInHand().size() < Player.CARDS_IN_HAND) {
                if (ruleset.playground() && searches != null && !m.isVoid()) {
                    // D97: with no announced card left in the deck the search fails and the player draws normally.
                    if (search != null) found = self.searchCard(search);
                    else self.drawCard();
                    searched = true;
                    if (searches.size() < 2)
                        loggedTurnEvents.add("Player " + m.getPlayerId() + " searched the deck for " + searches.get(0) + ": "
                                + (found != null ? "found " + found.getName() : "not in the deck, normal draw"));
                    else loggedTurnEvents.add("Player " + m.getPlayerId() + " searched the deck for " + String.join(" or ", searches)
                            + ": " + (found != null ? "chose and found " + found.getName() : "none in the deck, normal draw"));
                    // D97: after every search, found or not, the deck is shuffled (a setting of the draft).
                    if (self.getCharacter().searchShuffle()) Collections.shuffle(self.getDeck(), self.random());
                } else self.drawCard();
            }
            // SB-16g 2a (D69): the card found goes to the hand (an object found goes to the field and leaves no mark).
            Card inHand = found != null && self.holds(found) ? found : null;
            Map<Resource, Integer> searchGains = self.getCharacter().takeSearchGains(found != null);
            if (ruleset.playground() && searched)
                searchGains.forEach((resource, amount) -> m.recordSearchGain(self.getCharacter().gainResource(resource, amount)));
            // D72/M6: failed or unexecuted searches never leave a token.
            Integer copy = ruleset.playground() && !m.isVoid() && inHand != null
                    ? mark(self, inHand, vulnerability) : null;
            if (searched) m.recordSearch(searches, search != null ? search : searches.get(0), found, copy);
        }
        if (ruleset.playground()) prepareEndOfTurn(satisfied);

        resolvedMoves.clear();
        resolvedMoves.addAll(pendingMoves);
        pendingMoves.clear();

        timeBasedEffects.clear();
        for (String playerId : players.keySet())
            if (!isEliminated(playerId))
                timeBasedEffects.put(playerId, players.get(playerId).getCharacter().resolveTimeBasedEffects());
        if (ruleset.playground())
            for (Player p : players.values())
                p.getRevealed().removeIf(r -> satisfied.contains(r) || (!p.holds(r.getCard())
                        && p.getCharacter().getStatuses().stream().noneMatch(s -> Objects.equals(s.getExposure(), r.getId()))));
        // SB-16g 2a: at the end of the match, and for an eliminated player, no card stays face up and no token is left.
        for (Player p : players.values())
            if (isOver() || isEliminated(p.getPlayerId())) dropRevealed(p);

        loggedTurnEvents.add("Turn " + turn + " has been Resolved.");
        turnEventsLogDrain.accept(turn, loggedTurnEvents);
        turn++;
        observer.accept("ROUND_COMMITTED", this);

        if (!isOver() && isReadyToResolveMoves())
            resolveMoves(endChainCallback, turnEventsLogDrain, observer);
        else endChainCallback.accept(this);
    }

    /** SB-16i (D97): the printed names of the move's search with a copy in its author's deck now; null if the card does not search. */
    private List<String> available(Move move) {
        List<String> names = com.gsc.bm.model.cards.PrintedEffects.searchedNames(getCardFromHand(move.getPlayerId(), move.getPlayedCardName()));
        if (names.isEmpty()) return null;
        Player p = players.get(move.getPlayerId());
        List<String> available = new ArrayList<>();
        for (String name : names) if (p.getDeck().stream().anyMatch(c -> c.getBindingName().equals(name))) available.add(name);
        return available;
    }

    /**
     * SB-16i (D97): the card searched among the announced ones: the player's choice, made when the move was sent among the names
     * with a copy in the deck, or else the first printed name with a copy; null if none has one (the search fails). Nothing can
     * change a deck between the play and the search (no card touches another player's deck, and the author draws only after its
     * own search); the engine checks it, so a future card that did would stop the match instead of searching another deck.
     */
    private String chosen(Move m, Player self, List<String> names) {
        List<String> now = new ArrayList<>();
        for (String name : names) if (self.getDeck().stream().anyMatch(c -> c.getBindingName().equals(name))) now.add(name);
        if (m.getSearchAvailable() != null && !m.getSearchAvailable().equals(now))
            throw new IllegalStateException("SB-16i: the deck of " + m.getPlayerId() + " changed between the play and the search: "
                    + m.getSearchAvailable() + " then " + now);
        if (m.getSearchChoice() != null && now.contains(m.getSearchChoice())) return m.getSearchChoice();
        return now.isEmpty() ? null : now.get(0);
    }

    /**
     * SB-16i («Gioca d'anticipo», D97): the move resolves in a speed group before the move of its target. Not when the target is
     * the author, has no move (no move sent, an empty move, eliminated) or plays in the same group; yes when the target's move is
     * in a later group, even if it will be voided later. Pending moves are already sorted by speed group.
     */
    private boolean aheadOfTarget(Move m, Map<Move, Long> speed) {
        String target = m.getTargetId();
        if (target == null || "SELF".equalsIgnoreCase(target) || target.equals(m.getPlayerId())) return false;
        int mine = pendingMoves.indexOf(m);
        for (int i = mine + 1; i < pendingMoves.size(); i++) {
            Move other = pendingMoves.get(i);
            if (target.equals(other.getPlayerId()) && !speed.get(other).equals(speed.get(m))) return true;
        }
        return false;
    }

    /**
     * D50, point 1: the move of an author already down when its speed group starts is voided, unless it targets the author or
     * one of its near items, or its card has «Ultimo colpo». Within a group moves stay simultaneous (D48's save stays).
     */
    private void voidIfDown(Move m, Set<String> downAtGroupStart) {
        if (m.isVoid() || !downAtGroupStart.contains(m.getPlayerId())) return;
        Card card = getCardFromHand(m.getPlayerId(), m.getPlayedCardName());
        boolean onSelf = "SELF".equalsIgnoreCase(m.getTargetId()) || m.getPlayerId().equals(m.getTargetId());
        if (onSelf || card.isLastBlow()) return;
        m.setVoid(true);
        m.setVoidReason(Move.DOWN);
        loggedTurnEvents.add("Player " + m.getPlayerId() + "'s Move " + m.getPlayedCardName() + " is voided: " + Move.DOWN);
    }

    @JsonIgnore
    public List<Player> getOpponents(String playerId) {
        List<Player> opponents = new ArrayList<>(players.size());
        players.values().forEach(p -> {
            if (!p.getPlayerId().equals(playerId) && !p.getCharacter().isDead())
                opponents.add(p);
        });
        return opponents;
    }

    /**
     * SB-16g 2a (D58, D69): what a resolved charge leaves on its author, with a new id. A card found by the search and gone to the
     * hand becomes a mark bound to its name, shown face up while it is in hand, and the vulnerability token, if any, is bound to
     * that name with no timer initially (D71). Called only after a successful search to hand (D72). Returns the mark id.
     */
    private Integer mark(Player self, Card found, Vulnerability vulnerability) {
        int id = ++revealSerial;
        if (vulnerability != null) {
            self.getCharacter().getStatuses().addAll(vulnerability.statuses(id, found != null ? found.getName() : null));
            loggedTurnEvents.add("Player " + self.getPlayerId() + " is vulnerable: x" + vulnerability.factor + " " + vulnerability.damage
                    + (found != null ? " until " + found.getName() + " is played" : " for " + vulnerability.turnsIfNotFound + " turns"));
        }
        if (found == null) return null;
        self.getRevealed().add(new Player.Revealed(id, found, turn));
        return id;
    }

    /**
     * D71: keep satisfied tokens active until after periodic effects. With no named copy in hand or deck, start a one-turn
     * exit countdown, without treating the discard as a play. A newly created self-search mark was never added to satisfied.
     */
    private void prepareEndOfTurn(Set<Player.Revealed> satisfied) {
        for (Player p : players.values()) for (Player.Revealed r : p.getRevealed()) {
            boolean absent = java.util.stream.Stream.concat(p.getCardsInHand().stream(), p.getDeck().stream())
                    .noneMatch(c -> c.getName().equalsIgnoreCase(r.getCard().getName()));
            boolean wasAbsent = r.getAbsentSince() != null;
            r.observeAbsence(absent, turn);
            p.getCharacter().getStatuses().stream().filter(s -> Objects.equals(s.getExposure(), r.getId())).forEach(s -> {
                if (satisfied.contains(r)) s.expended();
                else if (absent && !wasAbsent) s.lastCopyGone();
                else if (!absent && wasAbsent) s.copyAvailableAgain();
            });
        }
    }

    /** SB-16g 2a: no face-up card and no vulnerability token left (end of the match, eliminated player). */
    private void dropRevealed(Player p) {
        if (p == null) return;
        p.getRevealed().clear();
        p.getCharacter().getStatuses().removeIf(s -> s.getExposure() != null);
    }

    @JsonIgnore
    public Card getCardFromHand(String playerId, String cardName) {
        // getting this card also checks if it is in that player's hand adn throws exception accordingly
        return players.get(playerId).getCardsInHand().stream()
                .filter(c -> c.getName().equalsIgnoreCase(cardName))
                .findAny()
                .orElseThrow(() -> {
                    loggedTurnEvents.add("Player " + playerId + " is trying to get an Illegal Card from Hand: " + cardName);
                    return new IllegalMoveException(playerId, "don't have that card in hand");
                });
    }

    @JsonIgnore
    public Card getItem(String playerId, String itemCardName) {
        if (!players.containsKey(playerId))
            throw new IllegalMoveException(playerId, "there's no such player");
        for (Card item : players.get(playerId).getCharacter().getItems())
            if (item.getName().equals(itemCardName))
                return item;
        loggedTurnEvents.add("Someone is trying to get an Illegal Item Card from " + playerId + " Items: " + itemCardName);
        throw new IllegalMoveException(playerId, "don't have that item");
    }

    @JsonIgnore
    public Player getSelf(Move move) {
        return players.get(move.getPlayerId());
    }

    @JsonIgnore
    public Player getTarget(Move move) {
        if (move.getTargetId().equalsIgnoreCase("SELF"))
            return players.get(move.getPlayerId());
        else
            return players.get(move.getTargetId());
    }

    @JsonIgnore
    public Optional<Move> getPendingMoveOfTargetIfMovesAfterPlayer(String playerId, String targetId) {
        loggedTurnEvents.add("Player " + playerId + "'s Move has queried for the Successive Move of " + targetId);
        // this is called by cards when they resolves, so pending moves are already sorted in resolution order
        for (int i = 0; i < pendingMoves.size(); i++) {
            if (pendingMoves.get(i).getPlayerId().equals(playerId))
                for (int j = i + 1; j < pendingMoves.size(); j++)
                    if (pendingMoves.get(j).getPlayerId().equals(targetId)) {
                        loggedTurnEvents.add("Successive Move found: " + pendingMoves.get(j));
                        return Optional.of(pendingMoves.get(j));
                    }
            // those nested cycles, those indexes... god that smells bad
        }
        loggedTurnEvents.add("Found nothing! This should not have happened.");
        loggedTurnEvents.add(pendingMoves.toString());
        return Optional.empty();
    }

    private void generateGameId(List<Player> players) {
        try {
            final MessageDigest digest = MessageDigest.getInstance("SHA3-256");
            final byte[] hashBytes = digest.digest(
                    (players.toString() + System.currentTimeMillis())
                            .getBytes(StandardCharsets.UTF_8));
            this.gameId = Hex.encodeHexString(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            this.gameId = players.toString() + System.currentTimeMillis();
        }
    }

    private void autoSubmitComPlayersMove() {
        // is a player is an AI player, automatically submit its move
        // SB-30b V2: except the live Maestro, whose move the session service submits after it decided outside the lock
        for (Player p : getPlayers().values())
            if (p instanceof ComPlayer && ((ComPlayer) p).choosesInline() && !isEliminated(p.getPlayerId()) && pendingMoves.stream().noneMatch(m -> m.getPlayerId().equals(p.getPlayerId()))) {
                Move comMove = ((ComPlayer) p).chooseMove(this);
                loggedTurnEvents.add("Player " + p.getPlayerId() + " auto submit Move: " + comMove);
                submitMove(comMove);
            }
    }

    private void autoSubmitDeadPlayersMove() {
        // dead players do nothing by default
        players.values().forEach(p -> {
            if (isEliminated(p.getPlayerId()) && pendingMoves.stream().noneMatch(m -> m.getPlayerId().equals(p.getPlayerId()))) {
                loggedTurnEvents.add("Player " + p.getPlayerId() + " is dead and is auto submitting an Empty Move");
                submitMove(Move.voidMove(p.getPlayerId()));
            }
        });
    }
}
