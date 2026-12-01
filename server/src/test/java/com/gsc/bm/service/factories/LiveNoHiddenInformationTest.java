package com.gsc.bm.service.factories;

import com.gsc.bm.bozza.BozzaDraft;
import com.gsc.bm.model.cards.Card;
import com.gsc.bm.model.game.ComPlayer;
import com.gsc.bm.model.game.Game;
import com.gsc.bm.model.game.Move;
import com.gsc.bm.model.game.Player;
import com.gsc.bm.model.game.Ruleset;
import com.gsc.bm.model.game.bot.BotPlayer;
import com.gsc.bm.model.game.bot.BotView;
import com.gsc.bm.model.game.bot.ComLevel;
import com.gsc.bm.model.game.bot.ComPolicies;
import com.gsc.bm.repo.external.UserDecksRepository;
import com.gsc.bm.repo.internal.CardKeywordsRecord;
import com.gsc.bm.repo.internal.CardKeywordsRepository;
import com.gsc.bm.service.catalog.LiveSet;
import com.gsc.bm.service.session.model.QueuedPlayer;
import com.gsc.bm.service.view.ViewExtractorService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.mock.env.MockEnvironment;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * SB-30a B2 (proposal §5, R03 and R08 2.2), always on: «no hidden information» on the live path. Positions from real games of the
 * live set with {@link Ruleset#LIVE}, played by computers that the live factory ({@link PlayerFactoryServiceImpl#craftComPlayer})
 * creates over the five starters: 60 positions of two seats (mixed levels) and 20 of three seats, created by the live FFA path
 * ({@link GameFactoryServiceImpl#craftQuickMultiPlayerGame}). For each, a copy of the game where only what a player cannot see
 * changes: the covered hand of every opponent (cards swapped with deck cards of another name), the order of every deck, a move an
 * opponent has already sent, the generators of the opponents. The views of the deciding computer must be equal, and the
 * {@link Move} of {@link BotPlayer#chooseMove(Game)} must be the same on both copies: for the computer the factory created, and
 * for a computer of the same seat at every level with every style of the live factory's policies.
 * <p>
 * SB-30b V2 (R03 and R08 2.4): the same proof for the live Difficile (in line, its policy recreated by the factory on each copy)
 * and for the live Maestro, on positions taken from matches played through the session service, where it decides on copies and
 * its memory lives in the game: the copies carry the memory of the turns before, and after the decision the two memories are
 * equal byte by byte. The Maestro decides here without its time limit (0), so that the choice depends only on the seed.
 */
class LiveNoHiddenInformationTest {

    static LiveSet live;
    static final List<String> STYLES = List.copyOf(ComPolicies.STYLES.keySet());

    /** The policies of the live factory, with the styles of the set file. */
    static ComPolicies livePolicies;

    /** V2: the live factory that recreates the Difficile and Maestro policies on each copy. */
    static PlayerFactoryServiceImpl attacher;

    @BeforeAll static void load() throws Exception {
        attacher = players(0);
        livePolicies = attacher.policies();
    }

    /** The live factory with a seeded generator (also for {@link ComLevelFactoryTest}). */
    static PlayerFactoryServiceImpl players(long seed) {
        if (live == null) {
            try { live = new LiveSet(); } catch (Exception e) { throw new IllegalStateException(e); }
        }
        CardKeywordsRepository keywords = mock(CardKeywordsRepository.class);
        CardKeywordsRecord keyword = mock(CardKeywordsRecord.class);
        when(keyword.getHtml()).thenReturn("keyword");
        when(keywords.findById(anyString())).thenReturn(Optional.of(keyword));
        return new PlayerFactoryServiceImpl(live, new CharacterFactoryServiceImpl(live, mock(ViewExtractorService.class)),
                mock(UserDecksRepository.class), new CardFactoryServiceImpl(live, keywords), new Random(seed));
    }

    static GameFactoryServiceImpl games(PlayerFactoryServiceImpl players) {
        return new GameFactoryServiceImpl(new MockEnvironment(), players,
                new StaticListableBeanFactory().getBeanProvider(BozzaDraft.class));
    }

    /** A position: the game as bytes, and the computer that decides next. */
    static final class Point {
        final byte[] game;
        final String decider;

        Point(byte[] game, String decider) {
            this.game = game;
            this.decider = decider;
        }
    }

    private static final class TurnLimit extends RuntimeException { }

    /** Plays the game to the end, all computers, and keeps a position every third turn, deciding seat in turn. */
    static void play(Game game, List<Point> points, int wanted) {
        try {
            game.resolveMoves(g -> {}, (turn, events) -> events.clear(), (stage, g) -> {
                if (!stage.equals("ROUND_COMMITTED")) return;
                if (g.getTurn() > 200) throw new TurnLimit();
                if (g.isOver() || g.getTurn() % 3 != 1 || points.size() >= wanted) return;
                List<String> alive = g.getPlayers().keySet().stream().filter(id -> !g.isEliminated(id)).collect(Collectors.toList());
                points.add(new Point(bytes(g), alive.get(points.size() % alive.size())));
            });
        } catch (TurnLimit ignored) { /* the positions taken stay */ }
    }

    /** Two seats: two computers of the live factory, any starter, levels mixed across games. */
    static List<Point> duelPoints(int wanted, long seed) { return duelPoints(wanted, seed, false); }

    /** V2: with {@code difficile}, the first seat is always a live Difficile (in line), the second Normale or Facile. */
    static List<Point> duelPoints(int wanted, long seed, boolean difficile) {
        PlayerFactoryServiceImpl players = players(seed);
        List<Point> points = new ArrayList<>();
        for (int g = 0; points.size() < wanted; g++) {
            ComLevel a = difficile ? ComLevel.DIFFICILE : g % 2 == 0 ? ComLevel.NORMALE : ComLevel.FACILE,
                    b = (g / 2) % 2 == 0 ? ComLevel.NORMALE : ComLevel.FACILE;
            Game game = new Game(List.of(players.craftComPlayer(null, a), players.craftComPlayer(null, b)), "quick1vCom", false);
            if (game.getPlayers().size() < 2) continue; // two equal ids: the factory draws them like the old ComPlayer
            game.useRuleset(Ruleset.LIVE);
            play(game, points, Math.min(wanted, points.size() + 4)); // at most four positions per game: many games
        }
        return points;
    }

    /** Three seats, by the live FFA path: three computers added to the queue, at Normale. */
    static List<Point> ffaPoints(int wanted, long seed) {
        PlayerFactoryServiceImpl players = players(seed);
        GameFactoryServiceImpl games = games(players);
        List<Point> points = new ArrayList<>();
        while (points.size() < wanted) {
            List<QueuedPlayer> queue = List.of(new QueuedPlayer("QueuedComPlayer", false), new QueuedPlayer("QueuedComPlayer", false),
                    new QueuedPlayer("QueuedComPlayer", false));
            Game game = games.craftQuickMultiPlayerGame(queue, "quickFFA");
            if (game.getPlayers().size() < 3) continue;
            play(game, points, Math.min(wanted, points.size() + 3));
        }
        return points;
    }

    static final class Counts {
        int checked, handChanged, everyOpponentChanged, pendingSent, withShown, choices, severalMoves;
        final Set<String> characters = new TreeSet<>();
        final Set<String> levels = new TreeSet<>();
    }

    @Test
    void duelsHiddenChangesLeaveViewAndMoveUnchanged() {
        Counts c = check(duelPoints(60, 30_100_000L), 1_000);
        System.out.println("sb30a hidden, two seats: checked " + c.checked + ", covered hand changed " + c.handChanged
                + ", opponent move already sent " + c.pendingSent + ", with shown cards " + c.withShown + ", with two legal moves or more "
                + c.severalMoves + ", moves compared "
                + c.choices + ", characters " + c.characters + ", levels " + c.levels);
        assertEquals(60, c.checked);
        assertTrue(c.handChanged >= 50, "covered hand changed: " + c.handChanged);
        assertEquals(60, c.pendingSent);
        assertTrue(c.withShown >= 5, "positions with a shown card: " + c.withShown);
        assertTrue(c.severalMoves >= 50, "positions with a choice: " + c.severalMoves);
        assertEquals(live.starters().stream().map(live.set()::characterOf).collect(Collectors.toCollection(TreeSet::new)),
                c.characters, "the deciding computers play all five starters");
        assertEquals(Set.of("FACILE", "NORMALE"), c.levels);
    }

    @Test
    void difficileDuelsHiddenChangesLeaveViewAndMoveUnchanged() {
        Counts c = check(duelPoints(40, 30_300_000L, true), 3_000);
        System.out.println("sb30b v2 hidden, Difficile: checked " + c.checked + ", covered hand changed " + c.handChanged
                + ", with shown cards " + c.withShown + ", with two legal moves or more " + c.severalMoves + ", moves compared "
                + c.choices + ", characters " + c.characters + ", levels " + c.levels);
        assertEquals(40, c.checked);
        assertTrue(c.handChanged >= 32, "covered hand changed: " + c.handChanged);
        assertTrue(c.severalMoves >= 32, "positions with a choice: " + c.severalMoves);
        assertTrue(c.levels.contains("DIFFICILE"), c.levels.toString());
        assertEquals(live.starters().stream().map(live.set()::characterOf).collect(Collectors.toCollection(TreeSet::new)),
                c.characters, "the deciding computers play all five starters");
    }

    /**
     * V2: positions where a live Maestro decides, from matches played through the session service (quick and open, the open
     * mirror included), against a human seat played by a Normale. The game of each position carries the Maestro's memory of the
     * turns before, through every copy the service made.
     */
    static List<Point> maestroPoints(int wanted, long seed) {
        List<Point> points = new ArrayList<>();
        for (int g = 0; points.size() < wanted; g++) {
            // A Maestro that never hands its decision to the executor gives no position: stop instead of playing forever
            assertTrue(g < 40, "positions of the live Maestro after " + g + " matches: " + points.size());
            PlayerFactoryServiceImpl players = players(seed + g);
            MaestroThinkingTest.Manual exec = new MaestroThinkingTest.Manual();
            var s = new com.gsc.bm.service.session.GameSessionServiceImpl(mock(com.gsc.bm.service.session.ConnectionsService.class),
                    mock(com.gsc.bm.service.session.GameLoggingService.class), mock(ViewExtractorService.class));
            s.computers(players);
            s.thinkingExecutor(exec);
            Game game = g % 3 == 0 ? games(players).craftQuick1vComGame("umano", null, ComLevel.MAESTRO)
                    : MaestroThinkingTest.open(players, ComLevel.MAESTRO, g % 3 == 2);
            String id = s.newGame(game), com = MaestroThinkingTest.computer(game);
            int taken = 0;
            for (int step = 0; step < 600; step++) {
                Game now = s.snapshotGame(id);
                if (now.isOver()) break;
                if (!exec.tasks.isEmpty()) {
                    if (taken < 4 && now.getTurn() % 2 == 1 && points.size() < wanted) { points.add(new Point(bytes(now), com)); taken++; }
                    exec.runOne();
                    continue;
                }
                if (!MaestroThinkingTest.hasMove(now, "umano"))
                    s.submitMoveToGame(MaestroThinkingTest.humanMove(now, "umano", 17L * step + g), () -> {});
            }
        }
        return points;
    }

    @Test
    void maestroOnTheLivePathWithItsMemoryAcrossCopies() throws Exception {
        List<Point> points = maestroPoints(24, 30_400_000L);
        int checked = 0, handChanged = 0, pendingSent = 0, severalMoves = 0, withMemory = 0, open = 0, mirror = 0;
        Set<String> characters = new TreeSet<>();
        for (int i = 0; i < points.size(); i++) {
            Point p = points.get(i);
            Game same = game(p.game), other = game(p.game);
            attacher.attachComputers(same, 0);
            attacher.attachComputers(other, 0);
            Random random = new Random(4_000 + i);
            Player foe = other.getOpponents(p.decider).get(0);
            List<String> before = names(foe.getCardsInHand());
            swapCoveredHand(foe, random);
            if (!before.equals(names(foe.getCardsInHand()))) handChanged++;
            for (Player player : other.getPlayers().values()) Collections.shuffle(player.getDeck(), random);
            // The human has already sent its move in one copy only
            if (other.getPendingMoves().stream().noneMatch(m -> m.getPlayerId().equals(foe.getPlayerId()))) {
                other.submitMove(seat(other, foe.getPlayerId(), livePolicies, ComLevel.NORMALE, i).chooseMove(other));
                pendingSent++;
            }
            for (int k = random.nextInt(50) + 1; k > 0; k--) foe.random().nextInt();

            BotView v1 = BotView.of(same, p.decider), v2 = BotView.of(other, p.decider);
            assertEquals(v1, v2, "la vista pubblica deve restare la stessa, punto " + i);
            if (v1.legalMoves().size() >= 2) severalMoves++;
            BotPlayer m1 = (BotPlayer) same.getPlayers().get(p.decider), m2 = (BotPlayer) other.getPlayers().get(p.decider);
            assertEquals(ComLevel.MAESTRO, m1.level());
            if (m1.livePolicy().memory().lastTurn() >= 0) withMemory++;
            if (same.getType().equals("open1vCom")) {
                open++;
                if (foe.getCharacter().getBindingName().equals(m1.getCharacter().getBindingName())) mirror++;
            }
            characters.add(m1.getCharacter().getBindingName());
            assertEquals(key(m1.chooseMove(same, new Random(9_000 + i))), key(m2.chooseMove(other, new Random(9_000 + i))),
                    "Maestro, punto " + i);
            assertArrayEquals(MaestroThinkingTest.bytes(m1.livePolicy().memory()), MaestroThinkingTest.bytes(m2.livePolicy().memory()),
                    "la memoria resta la stessa, punto " + i);
            checked++;
        }
        System.out.println("sb30b v2 hidden, Maestro: checked " + checked + ", covered hand changed " + handChanged
                + ", human move already sent " + pendingSent + ", with two legal moves or more " + severalMoves
                + ", with a memory of earlier turns " + withMemory + ", open " + open + " (mirror " + mirror + "), characters " + characters);
        assertEquals(24, checked);
        assertTrue(handChanged >= 18, "covered hand changed: " + handChanged);
        assertTrue(pendingSent >= 12, "human move already sent: " + pendingSent);
        assertTrue(severalMoves >= 18, "positions with a choice: " + severalMoves);
        assertEquals(24, withMemory, "every position after turn 1 carries the memory of the turns before");
        assertTrue(open >= 8 && mirror >= 1, "open " + open + ", mirror " + mirror);
    }

    @Test
    void ffaHiddenChangesLeaveViewAndMoveUnchanged() {
        Counts c = check(ffaPoints(20, 30_200_000L), 2_000);
        System.out.println("sb30a hidden, three seats: checked " + c.checked + ", covered hand changed " + c.handChanged
                + ", every opponent changed " + c.everyOpponentChanged + ", opponent move already sent " + c.pendingSent
                + ", with two legal moves or more " + c.severalMoves
                + ", moves compared " + c.choices + ", characters " + c.characters + ", levels " + c.levels);
        assertEquals(20, c.checked);
        assertTrue(c.everyOpponentChanged >= 12, "both opponents' covered hands changed: " + c.everyOpponentChanged);
        assertEquals(20, c.pendingSent);
        assertTrue(c.severalMoves >= 15, "positions with a choice: " + c.severalMoves);
        assertEquals(Set.of("NORMALE"), c.levels, "the FFA computers play at Normale");
    }

    static Counts check(List<Point> points, long salt) {
        Counts c = new Counts();
        for (int i = 0; i < points.size(); i++) {
            Point p = points.get(i);
            Game same = game(p.game), other = game(p.game);
            attacher.attachComputers(same, 0); // V2: the live Difficile's policy is recreated on each copy
            attacher.attachComputers(other, 0);
            Random random = new Random(salt + i);
            List<Player> foes = other.getOpponents(p.decider).stream().filter(f -> !other.isEliminated(f.getPlayerId()))
                    .collect(Collectors.toList());
            assertFalse(foes.isEmpty(), "punto " + i);
            int changed = 0;
            for (Player foe : foes) {
                List<String> before = names(foe.getCardsInHand());
                swapCoveredHand(foe, random);
                if (!before.equals(names(foe.getCardsInHand()))) changed++;
            }
            if (changed > 0) c.handChanged++;
            if (changed == foes.size()) c.everyOpponentChanged++;
            for (Player player : other.getPlayers().values()) Collections.shuffle(player.getDeck(), random);
            // A move an opponent has already sent (a human can send before the computer), then the generators moved on.
            Player first = foes.get(0);
            assertTrue(first instanceof ComPlayer);
            other.submitMove(((ComPlayer) first).chooseMove(other));
            c.pendingSent++;
            for (Player foe : foes) for (int k = random.nextInt(50) + 1; k > 0; k--) foe.random().nextInt();

            BotView v1 = BotView.of(same, p.decider), v2 = BotView.of(other, p.decider);
            assertEquals(v1, v2, "la vista pubblica deve restare la stessa, punto " + i);
            if (v1.getOpponents().stream().anyMatch(o -> !o.getRevealed().isEmpty())) c.withShown++;
            if (v1.legalMoves().size() >= 2) c.severalMoves++;

            // The computer the live factory created, with its own generator (equal in both copies).
            BotPlayer created = (BotPlayer) same.getPlayers().get(p.decider);
            c.characters.add(created.getCharacter().getBindingName());
            c.levels.add(created.level().name());
            assertEquals(key(created.chooseMove(same)), key(other.getPlayers().get(p.decider) instanceof BotPlayer
                    ? ((BotPlayer) other.getPlayers().get(p.decider)).chooseMove(other) : null), "computer creato, punto " + i);
            c.choices++;
            // The same seat at every level, with every style of the live factory's policies.
            String character = created.getCharacter().getBindingName();
            for (ComLevel level : List.of(ComLevel.FACILE, ComLevel.NORMALE, ComLevel.DIFFICILE)) {
                for (String style : level == ComLevel.FACILE ? List.of("-") : STYLES) {
                    ComPolicies policies = level == ComLevel.FACILE ? livePolicies : level == ComLevel.NORMALE
                            ? new ComPolicies(Map.of(character, style))
                            : new ComPolicies(Map.of(character, style), livePolicies.catalog(), livePolicies.starters(), livePolicies.custom());
                    long seed = 42L * i + STYLES.indexOf(style) + 7L * level.ordinal();
                    Move m1 = seat(same, p.decider, policies, level, seed).chooseMove(same);
                    Move m2 = seat(other, p.decider, policies, level, seed).chooseMove(other);
                    assertEquals(key(m1), key(m2), level + " " + style + ", punto " + i);
                    c.choices++;
                }
            }
            c.checked++;
        }
        return c;
    }

    /**
     * A computer of the live policies in the seat of {@code id}: same id, so it decides from the view of that seat. Its own cards
     * are placeholders (it is not in the game): the decision reads hand and table from the game.
     */
    static BotPlayer seat(Game game, String id, ComPolicies policies, ComLevel level, long seed) {
        Player in = game.getPlayers().get(id);
        return new BotPlayer(id, in.getCharacter(), in.getLastResortCard(), List.of(), in.getLastResortCard(), List.of(),
                new Random(seed), policies.policyFor(level, in.getCharacter().getBindingName()), level);
    }

    /** Covered cards of the hand swapped with deck cards of another name: shown, bound, basic and last resort stay. */
    static void swapCoveredHand(Player foe, Random random) {
        List<Card> shown = new ArrayList<>();
        foe.getShownRevealed().forEach(r -> shown.add(r.getCard()));
        for (int h = 0; h < foe.getCardsInHand().size(); h++) {
            Card card = foe.getCardsInHand().get(h);
            if (card.isCharacterBound() || card.isBasicAction() || card.isLastResort() || shown.stream().anyMatch(x -> x == card)) continue;
            List<Integer> swappable = new ArrayList<>();
            for (int d = 0; d < foe.getDeck().size(); d++)
                if (!foe.getDeck().get(d).isItem() && !foe.getDeck().get(d).getName().equals(card.getName())) swappable.add(d);
            if (swappable.isEmpty()) continue;
            int d = swappable.get(random.nextInt(swappable.size()));
            Card fromDeck = foe.getDeck().get(d);
            foe.getDeck().set(d, card);
            foe.getCardsInHand().set(h, fromDeck);
        }
    }

    /** What a move says: card, author, target, game, discard and item, void, the name chosen for «Annuncia X o Y». */
    static List<Object> key(Move m) {
        if (m == null) return null;
        return Arrays.asList(m.getPlayedCardName(), m.getPlayerId(), m.getTargetId(), m.getGameId(), m.getChoices(), m.isVoid(),
                m.getSearchChoice());
    }

    private static List<String> names(List<Card> cards) {
        return cards.stream().map(Card::getName).sorted().collect(Collectors.toList());
    }

    static byte[] bytes(Game g) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (ObjectOutputStream o = new ObjectOutputStream(out)) { o.writeObject(g); }
            return out.toByteArray();
        } catch (IOException e) { throw new UncheckedIOException(e); }
    }

    static Game game(byte[] bytes) {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes))) { return (Game) in.readObject(); }
        catch (Exception e) { throw new IllegalStateException(e); }
    }
}
