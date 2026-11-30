package com.gsc.bm.model.game.bot;

import com.gsc.bm.model.Resource;

import java.util.Map;

/**
 * SB-30b B6 step 4, test side only (D211 (2), D220 (2)): a correction of the aggressive style's «unlock» threshold, never in
 * live code. The live {@link AggressivePolicy} scores a quiet move by the best hit in hand its fixed gains unlock
 * ({@code unlockedDamage × 1.5}) without the ALCOHOL decay at the end of the turn (half the ALCOHOL plus one, {@code Character},
 * {@link ViewTable}): «Posto Fisso» gives 5 L and «unlocks» «Scompenso da Ultimo Giro» (cost 5 L), which next turn finds 2 L.
 * <ul>
 *   <li>{@code pf-decay}: the same score, except that the unlocked hit must still be payable after the end-of-turn decay of
 *       the ALCOHOL (unless the seat is immune to it). Every other term of the style is unchanged.</li>
 * </ul>
 */
public final class PostoFissoVariant extends AggressivePolicy {

    public static BotPolicy of(String name) {
        if (name.equals("pf-decay")) return new PostoFissoVariant();
        throw new IllegalArgumentException("variante dello stile sconosciuta: " + name);
    }

    @Override
    public double score(StyleSupport.Situation s, StyleSupport.Plan p) {
        double live = s.unlockedDamage(p.fixedGains);
        double score = super.score(s, p);
        if (live == 0) return score;
        return score - live * 1.5 + afterDecay(s, p.fixedGains) * 1.5;
    }

    /** As {@code Situation.unlockedDamage}, with the resources the seat will have at its next turn: ALCOHOL decayed. */
    static double afterDecay(StyleSupport.Situation s, Map<Resource, Double> gains) {
        double best = 0;
        boolean decays = !s.me.getImmunities().contains(Resource.ALCOHOL);
        for (BotView.CardSeen card : s.view.getSelf().getHand()) {
            double damage = StyleSupport.damageOf(card);
            if (damage <= best || card.getCost().isEmpty()) continue;
            boolean payableNow = true, payableThen = true;
            for (Map.Entry<Resource, Integer> cost : card.getCost().entrySet()) {
                double have = s.me.resource(cost.getKey());
                double then = have + gains.getOrDefault(cost.getKey(), 0.0);
                if (cost.getKey() == Resource.ALCOHOL && decays && then > 0) {
                    int total = (int) Math.floor(then);
                    then = total - (total / 2 + 1);
                }
                if (!pays(s, card, cost.getKey(), have, cost.getValue())) payableNow = false;
                if (!pays(s, card, cost.getKey(), then, cost.getValue())) payableThen = false;
            }
            if (!payableNow && payableThen) best = damage;
        }
        return best;
    }

    /** As the style's private {@code pays}. */
    private static boolean pays(StyleSupport.Situation s, BotView.CardSeen card, Resource resource, double have, int cost) {
        if (resource == Resource.HEALTH && s.view.getRuleset().playground()) return card.isLastBlow() || have > cost;
        return have >= cost;
    }
}
