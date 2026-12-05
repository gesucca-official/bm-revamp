package com.gsc.bm.economy;

import com.gsc.bm.economy.EconomyLedger.Movement;

import java.util.List;
import java.util.Map;

/**
 * EC-1b (E10 (1), E12 (2)): the amounts of the rewards of the economy model 1.0 (docs/economia/modello.md §5, §6), the only place in the
 * server that holds them. Regulation 2.6 R06a says when a reward is due and how days, weeks and limits count, and cites the model for these
 * figures; {@code RewardAmountsTest} compares them with tools/economia/parametri-modello-1.0.json.
 */
public final class RewardAmounts {

    private RewardAmounts() {}

    /** Tappi of the first, second, … tenth valid win of a day; from the eleventh nothing. */
    public static final List<Integer> WINS = List.of(300, 200, 100, 50, 50, 50, 50, 50, 50, 50);
    /** Tappi of each of the first {@link #REWARDED_DEFEATS} valid defeats of a day. */
    public static final int DEFEAT = 25;
    public static final int REWARDED_DEFEATS = 10;
    /** Tappi that wins and repeated nodes give at most in a day (modello §6: 950 from the wins). */
    public static final int DAILY_WIN_CAP = 950;
    /** Tappi of a valid win of a node already won (modello §5). */
    public static final int REPEATED_NODE = 10;
    /** Tappi of the daily mission; at most {@link #OPEN_DAILY_MISSIONS} open. */
    public static final int DAILY_MISSION = 300;
    public static final int OPEN_DAILY_MISSIONS = 3;
    /** Valid wins of a week (from Monday) that give the weekly reward once: a pack and teeth. */
    public static final int WEEKLY_WINS = 7;
    public static final int WEEKLY_PACKS = 1;
    public static final int WEEKLY_TEETH = 10;
    /** Earned teeth of a complete set, with a title. */
    public static final int COMPLETE_SET_TEETH = 50;
    /** The cards a node offers at its first win (E7 (6)). */
    public static final int NODE_OFFER = 3;
    /** The pack of the rewards: an ordinary pack whose set is chosen when it is opened (EC-1p, choices). */
    public static final String ORDINARY = "ordinaria";

    /** The five milestones of the careers (CA-0f F5 ids), once per account (modello §5, consegne CA-0f). */
    public static final Map<String, List<Movement>> MILESTONES = Map.of(
            "tutorial", List.of(jolly(1)),
            "pvp", List.of(pack(1), jolly(1)),
            "primo-finale", List.of(pack(1), tappi(500), jolly(1), teeth(20)),
            "cento-per-cento", List.of(jolly(2), teeth(50)),
            "superboss", List.of(teeth(50)));

    static Movement tappi(long n) { return new Movement(Asset.TAPPI, "", "", n); }
    static Movement teeth(long n) { return new Movement(Asset.DENTI_GUADAGNATI, "", "", n); }
    static Movement jolly(long n) { return new Movement(Asset.JOLLY, "", "", n); }
    static Movement pack(long n) { return new Movement(Asset.BUSTA, "", ORDINARY, n); }

    /** Tappi of the {@code n}-th valid win of a day (1-based), before the daily cap. */
    static int win(int n) { return n >= 1 && n <= WINS.size() ? WINS.get(n - 1) : 0; }

    /** Tappi of the {@code n}-th valid defeat of a day (1-based). */
    static int defeat(int n) { return n >= 1 && n <= REWARDED_DEFEATS ? DEFEAT : 0; }
}
