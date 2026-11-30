package com.gsc.bm.model.game.bot;

import com.gsc.bm.model.Resource;
import com.gsc.bm.model.cards.Card;
import com.gsc.bm.model.cards.PrintedEffects;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/**
 * D85/D91, SB-30b B5b and B5b2 (D220), playground rules, which are the live rules since D50: the Difficile. It sees what the
 * Normale sees (no covered hand, no draw, no pending move, D77 point 4) and looks two turns ahead on a {@link ViewTable} in
 * forecast mode.
 * <ol>
 *   <li>First the Normale's restriction of the current turn, unchanged ({@link TurnForecast#prefer}): safe first, a surely lethal
 *       hit if there is one, a draw rather than a loss (D77).</li>
 *   <li>Among the moves left, the value of an own move m1 is the worst case over the public threats of turn 1 (each hit an
 *       opponent shows face up and can pay, plus «no known move») and over the variants (order in a tied speed group, searches
 *       found or not; B5b2: an own search whose announced card the own view knows in the deck is found), of the best own
 *       reply m2 from the hand left (plus the card found, when the variant says so), itself valued at its worst case over the
 *       threats shown at turn 2 and their variants.</li>
 *   <li>The value at the end of the horizon is {@link #evaluate}: simple, with declared weights ({@link Weights}), tuned in
 *       B6. B5b2 gave the own known hand a value there; B6 set its weights to zero (D222 (1)).</li>
 *   <li>The wrapped style breaks ties among the moves within {@link #TIE} of the best, so the personality stays.</li>
 * </ol>
 * It draws nothing from the Random itself; the wrapped style does, as with the Normale. With the archived 1.13 rules
 * ({@link com.gsc.bm.model.game.Ruleset#LEGACY}, archived matches) it is the wrapped policy, like {@link LethalAwarePolicy}.
 * <p>
 * The catalog is the public text of the set's cards by binding: what a searched card does once found, the item a consumed one
 * creates. It is not hidden information. It is not Serializable (card text is not), so a game holding this policy cannot be
 * copied with Java serialization: the live wiring (SB-30a/SB-28) will pass it from a factory.
 */
public final class DifficilePolicy implements BotPolicy {

    /** Weight of one point of health difference at the horizon (§2.6 of the design: difference / 100). */
    static final double W_HEALTH = 0.01;
    /** Weight of one point of POISON that the TOXICITY held will deal at the next end of turn: worth a point of health. */
    static final double W_POISON = 0.01;
    /** Weight of each payable hit shown face up at the horizon, against the bot (negative) or by the bot (positive). */
    static final double W_SHOWN = 0.03;
    /** Weight of each vulnerability token at the horizon, on the bot (negative) or on an opponent (positive). */
    static final double W_TOKEN = 0.02;
    /** Weight of each distinct own card the bot will be able to pay at the next turn. */
    static final double W_PLAYABLE = 0.005;
    /**
     * B5b2 (D220 (1)): each own known card in hand at the horizon, per point of nominal damage of a hit
     * ({@link StyleSupport#damageOf}); bound, basic and last resort cards never leave the hand and are not counted. B5b2 had
     * half a point of health; B6 (D222 (1), "anche a zero") sets it to zero: on 5,250 paired games against the Normale the
     * Difficile scores 2.2 points more without the hand's value (sb-30b-b6-report).
     */
    static final double W_HOLD_DAMAGE = 0;
    /** B5b2 (D220 (1)): each own known card in hand at the horizon that deals no damage; B5b2 three points of health, B6 zero. */
    static final double W_HOLD_OTHER = 0;
    /** A position not over is worth at most this much, below a win (+1) and above a loss (−1). */
    static final double CLIP = 0.95;
    /** Moves valued within this of the best (one and a half points of health) are left to the style. */
    static final double TIE = 0.015;

    /**
     * SB-30b B6: the weights of {@link #evaluate} and the tie band, as one declared set. {@link #LIVE} holds the constants above,
     * the ones the levels play with; the ladder's tuning builds others (D85, D222 (1)).
     */
    public static final class Weights {
        /** The constants above: the weights of the live Difficile and Maestro. */
        public static final Weights LIVE = new Weights(W_HEALTH, W_POISON, W_SHOWN, W_TOKEN, W_PLAYABLE, W_HOLD_DAMAGE, W_HOLD_OTHER, TIE);

        final double health, poison, shown, token, playable, holdDamage, holdOther, tie;

        public Weights(double health, double poison, double shown, double token, double playable, double holdDamage,
                       double holdOther, double tie) {
            this.health = health;
            this.poison = poison;
            this.shown = shown;
            this.token = token;
            this.playable = playable;
            this.holdDamage = holdDamage;
            this.holdOther = holdOther;
            this.tie = tie;
        }

        @Override public String toString() {
            return "health=" + health + " poison=" + poison + " shown=" + shown + " token=" + token + " playable=" + playable
                    + " holdDamage=" + holdDamage + " holdOther=" + holdOther + " tie=" + tie;
        }
    }

    private final BotPolicy inner;
    private final Map<String, BotView.CardSeen> catalog;
    private final Weights weights;

    public DifficilePolicy(BotPolicy inner, Map<String, BotView.CardSeen> catalog) {
        this(inner, catalog, Weights.LIVE);
    }

    /** B6: with the given weights; the live game uses {@link Weights#LIVE}. */
    public DifficilePolicy(BotPolicy inner, Map<String, BotView.CardSeen> catalog, Weights weights) {
        this.inner = Objects.requireNonNull(inner);
        this.catalog = Map.copyOf(catalog);
        this.weights = Objects.requireNonNull(weights);
    }

    public BotPolicy inner() { return inner; }

    /** For the match archive: the wrapped policy's name inside this one's. */
    public String archiveName() {
        String name = inner instanceof SoughtHitPolicy ? ((SoughtHitPolicy) inner).archiveName() : inner.getClass().getSimpleName();
        return "DifficilePolicy(" + name + ")";
    }

    @Override
    public LegalMove choose(BotView view, List<LegalMove> legalMoves, Random random) {
        if (archivedRules(view)) return inner.choose(view, legalMoves, random);
        return inner.choose(view, kept(values(view, legalMoves), weights.tie), random);
    }

    /** The archived 1.13 rules ({@link com.gsc.bm.model.game.Ruleset#LEGACY}): the Difficile passes the hand to the style. */
    private static boolean archivedRules(BotView view) { return !view.getRuleset().playground(); }

    /**
     * The value of every move left by the Normale's restriction, in the order given; the moves the restriction drops are absent.
     * Public so that a test can compare two decisions value by value.
     */
    public Map<LegalMove, Double> values(BotView view, List<LegalMove> legalMoves) {
        List<LegalMove> pool = TurnForecast.prefer(view, legalMoves);
        Map<LegalMove, Double> values = new LinkedHashMap<>();
        if (pool.size() == 1) { values.put(pool.get(0), 0.0); return values; }
        String me = view.getSelf().getSeat().getPlayerId();
        ViewTable base = ViewTable.forecast(view, catalog);
        List<ViewTable.Play> threats = threats(view);
        for (LegalMove m1 : pool) values.put(m1, worstOverThreats(base, ViewTable.Play.of(me, m1), threats, me, true));
        return values;
    }

    /** The moves left to the style: those within {@code tie} ({@link #TIE} live) of the best value. */
    static List<LegalMove> kept(Map<LegalMove, Double> values, double tie) {
        double best = Collections.max(values.values());
        List<LegalMove> kept = new ArrayList<>();
        values.forEach((m, v) -> { if (v >= best - tie) kept.add(m); });
        return kept;
    }

    /**
     * The worst case over the public threats (and «no known move») and the variants of one turn played from {@code table}. At
     * turn 1 each outcome still standing is valued by the best own reply; at turn 2 by {@link #evaluate}.
     */
    private double worstOverThreats(ViewTable table, ViewTable.Play mine, List<ViewTable.Play> threats, String me, boolean first) {
        double worst = Double.POSITIVE_INFINITY;
        List<ViewTable.Play> cases = new ArrayList<>(threats);
        cases.add(null);
        for (ViewTable.Play threat : cases) {
            List<ViewTable.Play> plays = Arrays.asList(mine, threat);
            for (ViewTable.Flags flags : variants(table, plays)) {
                ViewTable next = table.copy();
                next.playTurn(plays, flags);
                double value = first && !next.over() ? bestReply(next, me) : evaluate(next, me, weights);
                if (value < worst) worst = value;
            }
        }
        return worst;
    }

    /** Turn 2: the best own reply from the hand known after turn 1, each at its worst case; a void move if none is legal. */
    private double bestReply(ViewTable table, String me) {
        BotView view = table.view(me);
        List<ViewTable.Play> threats = threats(view);
        List<LegalMove> replies = view.legalMoves();
        if (replies.isEmpty()) return worstOverThreats(table, null, threats, me, false);
        double best = Double.NEGATIVE_INFINITY;
        for (LegalMove m2 : replies) {
            double value = worstOverThreats(table, ViewTable.Play.of(me, m2), threats, me, false);
            if (value > best) best = value;
        }
        return best;
    }

    /** The hits shown face up and payable now, aimed at the bot: the Normale's threats ({@link TurnForecast#threats}). */
    private static List<ViewTable.Play> threats(BotView view) {
        List<ViewTable.Play> plays = new ArrayList<>();
        for (TurnForecast.Threat t : TurnForecast.threats(view))
            plays.add(new ViewTable.Play(t.author.getPlayerId(), t.card, t.target, null, t.item));
        return plays;
    }

    /**
     * The variants of one turn worth playing: the order inside a tied speed group always, a search found or not only for a seat
     * whose move searches for a card the catalog describes (otherwise «found» would change nothing, or have no text to play).
     * B5b2: when the seat's own view knows a copy of an announced card in its deck ({@link #announcedInDeck}), only «found».
     */
    private List<ViewTable.Flags> variants(ViewTable table, List<ViewTable.Play> plays) {
        String first = table.sides.keySet().iterator().next();
        boolean[] firstFinds = {false}, secondFinds = {false};
        for (ViewTable.Play p : plays) {
            if (p == null || !searchesKnown(p.card)) continue;
            boolean[] finds = announcedInDeck(table.sides.get(p.seat), p.card) ? new boolean[]{true} : new boolean[]{false, true};
            if (p.seat.equals(first)) firstFinds = finds; else secondFinds = finds;
        }
        List<ViewTable.Flags> variants = new ArrayList<>();
        for (boolean order : new boolean[]{true, false})
            for (boolean f1 : firstFinds)
                for (boolean f2 : secondFinds)
                    variants.add(new ViewTable.Flags(order, f1, f2));
        return variants;
    }

    /**
     * B5b2 (D220 (1)): the seat's own view says that a copy of a card its move announces is in its deck
     * ({@code BotView.Self.searchable}, the announced cards of the two-name searches in hand). Only the bot's own side
     * carries it; an opponent's search stays «found or not». Public to the seat: its own deck list, never the order.
     */
    static boolean announcedInDeck(ViewTable.Side side, BotView.CardSeen card) {
        if (side == null || side.searchable.isEmpty()) return false;
        for (String binding : sought(card)) if (side.searchable.containsKey(binding)) return true;
        return false;
    }

    private boolean searchesKnown(BotView.CardSeen card) {
        List<String> sought = sought(card);
        if (sought.isEmpty()) return false;
        for (String binding : sought) if (!catalog.containsKey(binding)) return false;
        return true;
    }

    /**
     * D94: the one place that reads what a card's search looks for, as bindings. Today a search names one card; the «Annuncia» of
     * the 1.6 proposal will name up to two, and this returns them all. The rest of the policy never assumes a single name.
     */
    static List<String> sought(BotView.CardSeen card) {
        if (card.getEffects() == null) return List.of();
        List<String> sought = new ArrayList<>();
        for (PrintedEffects.Step step : card.getEffects().getSteps())
            if (step.getKind() == PrintedEffects.Kind.SEARCH) sought.addAll(step.searchedNames());
        return sought;
    }

    /**
     * §2.6, kept simple, for the bot {@code me}: +1 if every opponent is down and the bot is not, −1 if the bot is down and some
     * opponent is not, 0 if all are down. Otherwise, clipped to ±{@link #CLIP}: health difference against the healthiest opponent
     * still up, the POISON due at the next end of turn, payable hits shown face up, vulnerability tokens, own cards payable
     * at the next turn and (B5b2) the own known hand, with the weights above. ALCOHOL is played by the table within the horizon
     * (armour, ALERTNESS) and not valued beyond it.
     */
    static double evaluate(ViewTable table, String me) { return evaluate(table, me, Weights.LIVE); }

    /** B6: {@link #evaluate(ViewTable, String)} with the given weights. */
    static double evaluate(ViewTable table, String me, Weights w) {
        ViewTable.Side self = table.sides.get(me);
        boolean anyFoeUp = false, anyFoe = false;
        ViewTable.Side strongest = null;
        for (ViewTable.Side s : table.sides.values()) {
            if (s == self) continue;
            anyFoe = true;
            if (!s.down()) {
                anyFoeUp = true;
                if (strongest == null || s.get(Resource.HEALTH) > strongest.get(Resource.HEALTH)) strongest = s;
            }
        }
        if (self.down()) return anyFoeUp ? -1 : 0;
        if (anyFoe && !anyFoeUp) return 1;
        if (strongest == null) return CLIP;
        double value = w.health * (self.get(Resource.HEALTH) - strongest.get(Resource.HEALTH))
                - w.poison * poisonDue(self) + w.poison * poisonDue(strongest)
                - w.shown * shownHits(strongest) + w.shown * shownHits(self)
                - w.token * tokens(self) + w.token * tokens(strongest)
                + w.playable * playable(self) + held(self, w);
        return Math.max(-CLIP, Math.min(CLIP, value));
    }

    private static int poisonDue(ViewTable.Side s) {
        return s.immunities.contains(Resource.TOXICITY) ? 0 : s.get(Resource.TOXICITY) / 2;
    }

    /** Hits shown face up in this seat's hand (its found copies) that it can pay. */
    private static int shownHits(ViewTable.Side s) {
        int n = 0;
        BotView.Seat seat = null;
        for (ViewTable.Mark m : s.marks) {
            if (m.card == null || !s.holds(m.card) || !m.card.getCanTarget().contains(Card.CardTarget.OPPONENT) || !hits(m.card)) continue;
            if (seat == null) seat = s.seat();
            if (TurnForecast.payable(seat, m.card)) n++;
        }
        return n;
    }

    private static boolean hits(BotView.CardSeen card) {
        if (card.getEffects() == null) return card.nominalDamage() > 0;
        for (PrintedEffects.Step s : card.getEffects().getSteps())
            if (s.getKind() == PrintedEffects.Kind.DAMAGE && s.isOnTarget()) return true;
        return false;
    }

    private static int tokens(ViewTable.Side s) {
        Set<Integer> ids = new HashSet<>();
        for (ViewTable.Stat t : s.statuses) if (t.exposure != null) ids.add(t.exposure);
        return ids.size();
    }

    /**
     * B5b2: the value of the own known hand at the horizon, {@link #W_HOLD_DAMAGE} per point of nominal damage of a hit and
     * {@link #W_HOLD_OTHER} for a card without damage; bound, basic and last resort cards are not counted. The cards drawn
     * within the horizon are unknown and count nothing, the same for every move.
     */
    static double held(ViewTable.Side s) { return held(s, Weights.LIVE); }

    static double held(ViewTable.Side s, Weights w) {
        if (!s.handKnown) return 0;
        double value = 0;
        for (BotView.CardSeen c : s.hand) {
            if (c.isCharacterBound() || c.isBasicAction() || c.isLastResort()) continue;
            double damage = StyleSupport.damageOf(c);
            value += damage > 0 ? w.holdDamage * damage : w.holdOther;
        }
        return value;
    }

    /** Distinct own known cards payable now, as {@link TurnForecast#payable} decides. */
    private static int playable(ViewTable.Side s) {
        if (!s.handKnown || s.hand.isEmpty()) return 0;
        BotView.Seat seat = s.seat();
        Set<String> names = new HashSet<>();
        for (BotView.CardSeen c : s.hand) if (TurnForecast.payable(seat, c)) names.add(c.getName());
        return names.size();
    }
}
