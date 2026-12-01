package com.gsc.bm.model.game.bot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.function.LongSupplier;

/**
 * D85 (2)–(5), D91 (4)–(5), D220, SB-30b B5c (§2.3–§2.7 of the design): the Maestro, a search by determinization over worlds
 * consistent with the public view.
 * <ol>
 *   <li>It reads the view into its {@link PublicMemory} (one per player and per match), then samples {@code worlds} worlds with
 *       {@link WorldSampler}, each from its own seed derived from one draw of the given Random.</li>
 *   <li><b>Common random numbers:</b> in each world every legal move is played from the same copy of the world with the same
 *       generator, against the same first move of each opponent (simultaneous: chosen from its own view of that world, which
 *       does not see the candidate move). Moves are compared on the same worlds, draws and replies.</li>
 *   <li>For {@code horizon} turns: the candidate move at turn 1, then the own Normale (the sheet style) and, for each opponent,
 *       the Normale of one of the three styles, in rotation over the worlds (equal weights, §2.3; B6 tunes the mix).</li>
 *   <li>The value at the horizon is the Difficile's ({@link DifficilePolicy#evaluate}, B5b2, D222 (4)), averaged over the worlds;
 *       the best mean wins, and the style breaks exact ties.</li>
 *   <li><b>Time limit</b> (live game only, D91 (5)): checked before each world; on expiry it chooses on the worlds done, and with
 *       none done it plays the Normale's choice. In measures it is off ({@code limitNanos} 0) and the choice depends only on the
 *       seed.</li>
 * </ol>
 * With the archived 1.13 rules it is the wrapped style, like the Normale and the Difficile. Its inputs are the view, the legal
 * moves, the Random, the public card text and the public starter lists (D85 (3)): no engine type. It holds the catalog's card
 * text, which is not Serializable: like {@link DifficilePolicy} the live game (V2) recreates it from the live set after every
 * copy ({@link LivePolicy}, {@link ComPolicies#attach}).
 */
public final class MaestroPolicy implements BotPolicy {

    /**
     * Worlds per decision and horizon in turns. D220 (section 4 of the restart) had N = 100; B6 measured the same strength with
     * N = 50 (Difficile-Maestro 69.4% against 70.5%, Normale-Maestro 84.9% against 83.3%, 750 games each) at half the cost.
     */
    public static final int WORLDS = 50, HORIZON = 3;
    /** §2.7: the live game's time limit, under the 2 s cap of D85 (4) with a margin. */
    public static final long LIVE_LIMIT_NANOS = 800_000_000L;
    private static final long WORLD_STEP = 0x9E3779B97F4A7C15L, ROLLOUT_SALT = 0x5DEECE66DL, FIRST_SALT = 0x2545F4914F6CDD1DL;
    /** Means closer than this are a tie, left to the style. */
    static final double TIE = 1e-9;
    /** B6: the opponents' rotation over the aggressive, prudent and resources styles, one slot each (§2.3: equal weights). */
    static final int[] MIX = {1, 1, 1};

    private final BotPolicy inner;
    private final BotPolicy normale;
    private final List<BotPolicy> opponentModels;
    private final WorldSampler sampler;
    private final PublicMemory memory;
    private final int worlds, horizon;
    private final long limitNanos;
    private final LongSupplier clock;
    private final DifficilePolicy.Weights weights;

    /** For the measures: fixed {@code worlds}, no time limit. */
    public MaestroPolicy(BotPolicy inner, Map<String, BotView.CardSeen> catalog, Map<String, StarterList> lists, int worlds, int horizon) {
        this(inner, catalog, lists, worlds, horizon, 0, System::nanoTime);
    }

    /** {@code limitNanos} 0: no time limit; the live game passes {@link #LIVE_LIMIT_NANOS}. */
    public MaestroPolicy(BotPolicy inner, Map<String, BotView.CardSeen> catalog, Map<String, StarterList> lists, int worlds, int horizon,
                         long limitNanos) {
        this(inner, catalog, lists, worlds, horizon, limitNanos, System::nanoTime);
    }

    MaestroPolicy(BotPolicy inner, Map<String, BotView.CardSeen> catalog, Map<String, StarterList> lists, int worlds, int horizon,
                  long limitNanos, LongSupplier clock) {
        this(inner, catalog, lists, worlds, horizon, limitNanos, clock, DifficilePolicy.Weights.LIVE, MIX);
    }

    /**
     * B6, for the ladder's tuning: fixed {@code worlds}, no time limit, the given weights of the value at the horizon and
     * {@code mix}, how many slots of the opponents' rotation go to the aggressive, prudent and resources styles (live: {@link #MIX}).
     */
    public MaestroPolicy(BotPolicy inner, Map<String, BotView.CardSeen> catalog, Map<String, StarterList> lists, int worlds, int horizon,
                         DifficilePolicy.Weights weights, int[] mix) {
        this(inner, catalog, lists, worlds, horizon, 0, System::nanoTime, weights, mix);
    }

    /**
     * SB-30b V2, the live game (D229 (4), D231 (1)): {@code bySeat} are the public lists by player id, which win over the lists
     * by character (in open the computer's starter and the human's custom deck may share a character); {@code memory} is the
     * one the game carries for this player ({@link LivePolicy}); the weights are {@link DifficilePolicy.Weights#LIVE} and the
     * mix {@link #MIX}.
     */
    public MaestroPolicy(BotPolicy inner, Map<String, BotView.CardSeen> catalog, Map<String, StarterList> lists,
                         Map<String, StarterList> bySeat, PublicMemory memory, int worlds, int horizon, long limitNanos) {
        this(inner, catalog, lists, bySeat, memory, worlds, horizon, limitNanos, System::nanoTime, DifficilePolicy.Weights.LIVE, MIX);
    }

    private MaestroPolicy(BotPolicy inner, Map<String, BotView.CardSeen> catalog, Map<String, StarterList> lists, int worlds,
                          int horizon, long limitNanos, LongSupplier clock, DifficilePolicy.Weights weights, int[] mix) {
        this(inner, catalog, lists, Map.of(), new PublicMemory(), worlds, horizon, limitNanos, clock, weights, mix);
    }

    MaestroPolicy(BotPolicy inner, Map<String, BotView.CardSeen> catalog, Map<String, StarterList> lists,
                  Map<String, StarterList> bySeat, PublicMemory memory, int worlds, int horizon, long limitNanos,
                  LongSupplier clock, DifficilePolicy.Weights weights, int[] mix) {
        if (worlds < 1 || horizon < 1) throw new IllegalArgumentException("mondi e orizzonte almeno 1: " + worlds + ", " + horizon);
        this.inner = Objects.requireNonNull(inner);
        this.normale = new LethalAwarePolicy(inner);
        this.weights = Objects.requireNonNull(weights);
        List<BotPolicy> models = new ArrayList<>();
        for (int i = 0; i < mix.length && i < 3; i++)
            for (int c = 0; c < mix[i]; c++) {
                BotPolicy style = i == 0 ? new AggressivePolicy() : i == 1 ? new PrudentPolicy() : new ResourceAwarePolicy();
                models.add(new LethalAwarePolicy(new SoughtHitPolicy(style, SoughtHitPolicy.Timing.ALWAYS)));
            }
        if (mix.length != 3 || models.isEmpty())
            throw new IllegalArgumentException("miscela: tre pesi non negativi, almeno uno positivo (" + mix.length + " pesi)");
        this.opponentModels = Collections.unmodifiableList(models);
        this.sampler = new WorldSampler(catalog, lists, bySeat);
        this.memory = Objects.requireNonNull(memory);
        this.worlds = worlds;
        this.horizon = horizon;
        this.limitNanos = limitNanos;
        this.clock = clock;
    }

    public BotPolicy inner() { return inner; }

    /** The player's memory, read only by tests and by the archive. */
    public PublicMemory memory() { return memory; }

    /** For the match archive: the wrapped policy's name, worlds and horizon. */
    public String archiveName() { return archiveName(inner, worlds, horizon); }

    /** V2: the archive name of a Maestro wrapping {@code inner}, without building it. */
    public static String archiveName(BotPolicy inner, int worlds, int horizon) {
        String name = inner instanceof SoughtHitPolicy ? ((SoughtHitPolicy) inner).archiveName() : inner.getClass().getSimpleName();
        return "MaestroPolicy(" + name + ", N=" + worlds + ", H=" + horizon + ")";
    }

    @Override
    public LegalMove choose(BotView view, List<LegalMove> legalMoves, Random random) {
        if (!view.getRuleset().playground()) return inner.choose(view, legalMoves, random);
        memory.observe(view);
        if (legalMoves.size() == 1) return legalMoves.get(0);
        Decision d = decide(view, legalMoves, random.nextLong());
        if (d.worlds == 0) return normale.choose(view, legalMoves, random);
        List<LegalMove> best = d.best();
        return best.size() == 1 ? best.get(0) : inner.choose(view, best, random);
    }

    /** One decision's numbers: the mean value of each legal move (same order), the worlds completed and the time. */
    public static final class Decision {
        public final List<LegalMove> moves;
        public final double[] means;
        public final int worlds;
        public final long nanos;

        Decision(List<LegalMove> moves, double[] means, int worlds, long nanos) {
            this.moves = moves;
            this.means = means;
            this.worlds = worlds;
            this.nanos = nanos;
        }

        /** The moves within {@link #TIE} of the best mean, in the given order. */
        public List<LegalMove> best() {
            double top = Double.NEGATIVE_INFINITY;
            for (double m : means) top = Math.max(top, m);
            List<LegalMove> best = new ArrayList<>();
            for (int i = 0; i < means.length; i++) if (means[i] >= top - TIE) best.add(moves.get(i));
            return best;
        }
    }

    /**
     * Reads the view into the memory (once per turn) and values every given move with the worlds of {@code seed}. Public so that
     * a test can compare two decisions value by value; {@link #choose} draws the seed from its Random.
     */
    public Decision decide(BotView view, List<LegalMove> legalMoves, long seed) {
        memory.observe(view);
        long started = clock.getAsLong();
        String me = view.getSelf().getSeat().getPlayerId();
        int k = legalMoves.size();
        double[] sums = new double[k];
        int done = 0;
        for (int w = 0; w < worlds; w++) {
            if (limitNanos > 0 && clock.getAsLong() - started >= limitNanos) break;
            long worldSeed = seed + WORLD_STEP * (w + 1);
            ViewTable base = sampler.table(view, memory, new Random(worldSeed));
            List<ViewTable.Play> theirFirst = new ArrayList<>();
            Random first = new Random(worldSeed ^ FIRST_SALT);
            int o = 0;
            for (String seat : base.sides.keySet()) {
                if (seat.equals(me)) continue;
                theirFirst.add(play(opponentModels.get((w + o++) % opponentModels.size()), base, seat, first));
            }
            for (int m = 0; m < k; m++) {
                ViewTable table = base.copy();
                Random rollout = new Random(worldSeed ^ ROLLOUT_SALT);
                List<ViewTable.Play> plays = new ArrayList<>();
                plays.add(ViewTable.Play.of(me, legalMoves.get(m)));
                plays.addAll(theirFirst);
                table.playTurn(plays, null);
                for (int t = 1; t < horizon && !table.over(); t++) {
                    plays = new ArrayList<>();
                    o = 0;
                    for (String seat : table.sides.keySet())
                        plays.add(seat.equals(me) ? play(normale, table, me, rollout)
                                : play(opponentModels.get((w + o++) % opponentModels.size()), table, seat, rollout));
                    table.playTurn(plays, null);
                }
                sums[m] += DifficilePolicy.evaluate(table, me, weights);
            }
            done++;
        }
        double[] means = new double[k];
        for (int m = 0; m < k; m++) means[m] = done == 0 ? 0 : sums[m] / done;
        return new Decision(List.copyOf(legalMoves), means, done, clock.getAsLong() - started);
    }

    /** The move a policy chooses for a seat from its view of the table; null when it has none or is down. */
    private static ViewTable.Play play(BotPolicy policy, ViewTable table, String seat, Random random) {
        if (table.sides.get(seat).down()) return null;
        BotView view = table.view(seat);
        List<LegalMove> legal = view.legalMoves();
        if (legal.isEmpty()) return null;
        return ViewTable.Play.of(seat, policy.choose(view, legal, random));
    }
}
