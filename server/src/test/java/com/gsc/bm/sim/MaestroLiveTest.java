package com.gsc.bm.sim;

import com.gsc.bm.model.game.Ruleset;
import com.gsc.bm.model.game.bot.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.*;

import static com.gsc.bm.sim.StarterBalanceMeasureTest.DECKS;
import static org.junit.jupiter.api.Assertions.*;

/**
 * SB-30b B5c: the Maestro on the live set (sets/base.json, Ruleset.LIVE), with a small N so that it stays in the ordinary run.
 * It plays whole games against the Normale choosing only legal moves (the engine's {@link BotPlayer} refuses any other), and on
 * real positions two copies of the same move get the same value (common random numbers). Cost and matches: {@link MaestroMeasure}.
 */
class MaestroLiveTest {

    static Draft live;
    static Map<String, BotView.CardSeen> catalog;
    static Map<String, StarterList> lists;

    @BeforeAll static void load() throws Exception {
        live = Draft.load(List.of(MaestroMeasure.LIVE));
        catalog = PublicCatalog.of(live);
        lists = PublicLists.of(live);
    }

    @Test
    void theListsAreTheLiveStarters() {
        assertEquals(5, lists.size());
        for (StarterList l : lists.values()) {
            assertFalse(l.isCustom());
            assertFalse(l.getFixed().isEmpty(), l.getCharacter());
            assertNotNull(l.getLastResort(), l.getCharacter());
            assertTrue(l.getRegular().size() >= 10, l.getCharacter() + " " + l.getRegular().size());
            assertTrue(l.getRegular().stream().noneMatch(c -> c.isCharacterBound() || c.isBasicAction() || c.isLastResort()));
        }
    }

    @Test
    void theMaestroPlaysWholeLiveGamesWithLegalMoves() throws Exception {
        SimulationRunner runner = new SimulationRunner(live, Ruleset.LIVE);
        int decisions = 0;
        for (int k = 0; k < 5; k++) {
            String a = DECKS[k], b = DECKS[(k + 2) % 5];
            int[] count = {0};
            MaestroPolicy maestro = new MaestroPolicy(MaestroMeasure.normaleInner(live, a), catalog, lists, 8, 3);
            BotPolicy counted = (view, legal, random) -> { count[0]++; return maestro.choose(view, legal, random); };
            SimulationRunner.Result r = runner.run(9_100_000L + k, new SimulationRunner.Contender(a, counted),
                    new SimulationRunner.Contender(b, MaestroMeasure.normale(live, b)));
            assertNotEquals(SimulationRunner.Outcome.TURN_LIMIT, r.outcome);
            assertTrue(count[0] > 0);
            assertTrue(maestro.memory().lastTurn() > 0);
            decisions += count[0];
        }
        assertTrue(decisions >= 20, "decisions " + decisions);
    }

    @Test
    void twoCopiesOfAMoveGetTheSameValueOnLivePositions() throws Exception {
        List<Sb30bProbeTest.Point> points = Sb30bProbeTest.points(live, 8, 9_200_000L, false);
        int checked = 0;
        for (int i = 0; i < points.size(); i++) {
            BotView view = points.get(i).view;
            List<LegalMove> legal = new ArrayList<>(view.legalMoves());
            if (legal.size() < 2) continue;
            legal.add(legal.get(0));
            legal.add(legal.get(1));
            MaestroPolicy maestro = new MaestroPolicy(MaestroMeasure.normaleInner(live, points.get(i).myDeck), catalog, lists, 20, 3);
            MaestroPolicy.Decision d = maestro.decide(view, legal, 77L + i);
            int n = legal.size();
            assertEquals(d.means[0], d.means[n - 2], 0.0, "punto " + i + " " + Arrays.toString(d.means));
            assertEquals(d.means[1], d.means[n - 1], 0.0, "punto " + i + " " + Arrays.toString(d.means));
            checked++;
        }
        assertTrue(checked >= 5, "checked " + checked);
    }
}
