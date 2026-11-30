package com.gsc.bm.sim;

import com.gsc.bm.model.game.bot.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SB-30b B6: the ladder's levels read their parameters as declared, and the Maestro's opponent mix chooses the opponents'
 * style on live positions (sets/base.json, Ruleset.LIVE).
 */
class LevelsTest {

    static Draft live;
    static Map<String, BotView.CardSeen> catalog;
    static Map<String, StarterList> lists;

    @BeforeAll static void load() throws Exception {
        live = Draft.load(List.of(LevelLadder.LIVE));
        catalog = PublicCatalog.of(live);
        lists = PublicLists.of(live);
    }

    @Test
    void weightsAreOverridesOfTheLiveOnes() {
        assertEquals(DifficilePolicy.Weights.LIVE.toString(), Levels.weights("").toString());
        assertEquals("health=0.01 poison=0.01 shown=0.03 token=0.02 playable=0.005 holdDamage=0.005 holdOther=0.03 tie=0.03",
                Levels.weights("holdDamage=0.005, holdOther=0.03,tie=0.03").toString());
        assertThrows(IllegalArgumentException.class, () -> Levels.weights("hold=0"));
    }

    @Test
    void theMixChoosesTheOpponentsStyleOnLivePositions() throws Exception {
        List<Sb30bProbeTest.Point> points = Sb30bProbeTest.points(live, 8, 9_200_000L, false);
        int differ = 0, checked = 0;
        for (int i = 0; i < points.size(); i++) {
            BotView view = points.get(i).view;
            List<LegalMove> legal = view.legalMoves();
            if (legal.size() < 2) continue;
            BotPolicy inner = MaestroMeasure.normaleInner(live, points.get(i).myDeck);
            double[] a = maestro(inner, 1, 0, 0).decide(view, legal, 5L + i).means;
            assertArrayEquals(a, maestro(inner, 3, 0, 0).decide(view, legal, 5L + i).means, 0.0, "punto " + i);
            double[] p = maestro(inner, 0, 1, 0).decide(view, legal, 5L + i).means;
            double[] r = maestro(inner, 0, 0, 1).decide(view, legal, 5L + i).means;
            if (!Arrays.equals(a, p) || !Arrays.equals(p, r)) differ++;
            checked++;
        }
        assertTrue(checked >= 5, "checked " + checked);
        assertTrue(differ >= 2, "positions where the opponents' style changes the values: " + differ + " of " + checked);
    }

    static MaestroPolicy maestro(BotPolicy inner, int aggressive, int prudent, int resources) {
        return new MaestroPolicy(inner, catalog, lists, 10, 3, DifficilePolicy.Weights.LIVE, new int[]{aggressive, prudent, resources});
    }
}
