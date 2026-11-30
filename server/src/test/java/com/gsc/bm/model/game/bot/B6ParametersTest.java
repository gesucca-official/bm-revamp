package com.gsc.bm.model.game.bot;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static com.gsc.bm.model.game.bot.DifficilePolicyTest.*;
import static com.gsc.bm.model.game.bot.MaestroPolicyTest.lists;
import static com.gsc.bm.model.game.bot.MaestroPolicyTest.position;
import static org.junit.jupiter.api.Assertions.*;

/**
 * SB-30b B6: the declared parameters of the Difficile and the Maestro (weights of the value at the horizon, tie band, the
 * Maestro's N and opponent mix) reach the decisions, and the live ones are the constants the report names.
 */
class B6ParametersTest {

    static DifficilePolicy.Weights withTie(double tie) {
        return new DifficilePolicy.Weights(DifficilePolicy.W_HEALTH, DifficilePolicy.W_POISON, DifficilePolicy.W_SHOWN,
                DifficilePolicy.W_TOKEN, DifficilePolicy.W_PLAYABLE, DifficilePolicy.W_HOLD_DAMAGE, DifficilePolicy.W_HOLD_OTHER, tie);
    }

    @Test
    void theLiveParametersAreTheChosenOnes() {
        assertEquals("health=0.01 poison=0.01 shown=0.03 token=0.02 playable=0.005 holdDamage=0.0 holdOther=0.0 tie=0.015",
                DifficilePolicy.Weights.LIVE.toString());
        assertEquals(50, MaestroPolicy.WORLDS);
        assertEquals(3, MaestroPolicy.HORIZON);
        assertArrayEquals(new int[]{1, 1, 1}, MaestroPolicy.MIX);
    }

    /** The tie band is the weights' one: with a band of 1 every move left by the restriction goes to the style. */
    @Test
    void theTieBandIsTheWeights() {
        BotView v = spazienzio(Map.of("x.Impact", IMPACT, "x.Blow", BLOW));
        Prefer narrow = new Prefer("Smack"), wide = new Prefer("Smack");
        assertEquals("Glare", new DifficilePolicy(narrow, CATALOG).choose(v, v.legalMoves(), new Random(1)).getCard().getName());
        assertEquals(List.of("Glare"), Run.names(narrow.offered));
        LegalMove m = new DifficilePolicy(wide, CATALOG, withTie(1)).choose(v, v.legalMoves(), new Random(1));
        assertEquals("Smack", m.getCard().getName());
        assertTrue(wide.offered.size() > 2, Run.names(wide.offered).toString());
    }

    /** The Maestro values the horizon with its own weights and rotates the opponents over the mix it is given. */
    @Test
    void theMaestroReadsItsWeightsAndMix() {
        BotView view = position();
        List<LegalMove> legal = view.legalMoves();
        double[] live = new MaestroPolicy(new Prefer("Stone"), CATALOG, lists(), 20, 3).decide(view, legal, 11L).means;
        assertArrayEquals(live, maestro(DifficilePolicy.Weights.LIVE, 1, 1, 1).decide(view, legal, 11L).means, 0.0);
        double[] hand = maestro(B5B2, 1, 1, 1).decide(view, legal, 11L).means;
        assertFalse(Arrays.equals(live, hand), "the weights of the hand reach the value at the horizon");
        // The mix on live positions, where the opponents' styles differ: sim.LevelsTest.
        assertThrows(IllegalArgumentException.class, () -> maestro(DifficilePolicy.Weights.LIVE, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new MaestroPolicy(new Prefer("Stone"), CATALOG, lists(), 20, 3,
                DifficilePolicy.Weights.LIVE, new int[]{1, 1}));
    }

    static MaestroPolicy maestro(DifficilePolicy.Weights w, int aggressive, int prudent, int resources) {
        return new MaestroPolicy(new Prefer("Stone"), CATALOG, lists(), 20, 3, w, new int[]{aggressive, prudent, resources});
    }
}
