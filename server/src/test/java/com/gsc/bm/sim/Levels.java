package com.gsc.bm.sim;

import com.gsc.bm.model.game.bot.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * SB-30b B6: the four levels of the computer for {@link LevelLadder}, as the live game builds them (D203, D85 (5)), with the
 * parameters of the Difficile and the Maestro read from system properties for tuning. Every property absent: the live
 * defaults.
 * <ul>
 *   <li>{@code ladder.d}: the Difficile's weights, as overrides of {@link DifficilePolicy.Weights#LIVE}, e.g.
 *       {@code tie=0.005,holdDamage=0} (keys: health, poison, shown, token, playable, holdDamage, holdOther, tie).</li>
 *   <li>{@code ladder.mw}: the Maestro's weights of the value at the horizon, the same way.</li>
 *   <li>{@code ladder.mMix}: the Maestro's opponent rotation over the aggressive, prudent, resources styles, e.g. {@code 1,1,1}.</li>
 *   <li>{@code ladder.mWorlds}, {@code ladder.mHorizon}: the Maestro's N and H (default 100 and 3, D220).</li>
 *   <li>{@code ladder.style}: a test-side variant of the aggressive style for every player whose sheet says aggressivo
 *       (Spazienzio, Piera) at every level: {@code live} (default) or a {@link PostoFissoVariant} name. Never live code (B6 step 4).</li>
 * </ul>
 */
final class Levels {

    final Draft live;
    final Map<String, BotView.CardSeen> catalog;
    final Map<String, StarterList> lists;
    final DifficilePolicy.Weights dWeights, mWeights;
    final int[] mix;
    final int worlds, horizon;
    final String style;

    Levels(Draft live, DifficilePolicy.Weights dWeights, DifficilePolicy.Weights mWeights, int[] mix, int worlds, int horizon,
           String style) throws Exception {
        this.live = live;
        this.catalog = PublicCatalog.of(live);
        this.lists = PublicLists.of(live);
        this.dWeights = dWeights;
        this.mWeights = mWeights;
        this.mix = mix;
        this.worlds = worlds;
        this.horizon = horizon;
        this.style = style;
        if (!style.equals("live")) PostoFissoVariant.of(style);
    }

    static Levels fromProperties(Draft live) throws Exception {
        String[] m = System.getProperty("ladder.mMix", "1,1,1").split(",");
        int[] mix = {Integer.parseInt(m[0].trim()), Integer.parseInt(m[1].trim()), Integer.parseInt(m[2].trim())};
        return new Levels(live, weights(System.getProperty("ladder.d", "")), weights(System.getProperty("ladder.mw", "")), mix,
                Integer.getInteger("ladder.mWorlds", MaestroPolicy.WORLDS), Integer.getInteger("ladder.mHorizon", MaestroPolicy.HORIZON),
                System.getProperty("ladder.style", "live"));
    }

    /** Overrides of the live weights, {@code key=value} separated by commas. */
    static DifficilePolicy.Weights weights(String spec) {
        Map<String, Double> w = new LinkedHashMap<>();
        String[] live = DifficilePolicy.Weights.LIVE.toString().split(" ");
        for (String kv : live) w.put(kv.split("=")[0], Double.parseDouble(kv.split("=")[1]));
        if (!spec.isBlank())
            for (String kv : spec.split(",")) {
                String key = kv.split("=")[0].trim();
                if (!w.containsKey(key)) throw new IllegalArgumentException("peso sconosciuto: " + key);
                w.put(key, Double.parseDouble(kv.split("=")[1].trim()));
            }
        return new DifficilePolicy.Weights(w.get("health"), w.get("poison"), w.get("shown"), w.get("token"), w.get("playable"),
                w.get("holdDamage"), w.get("holdOther"), w.get("tie"));
    }

    /** DECKS[3] is Piera's starter (StarterBalanceMeasureTest). */
    boolean isPiera(String deck) { return deck.equals(StarterBalanceMeasureTest.DECKS[3]); }

    /** The sheet style wrapped as the Normale wraps it (SoughtHitPolicy ALWAYS); the aggressive one swapped by ladder.style. */
    BotPolicy styleOf(String deck) {
        String name = live.characterBotStyle(live.characterOf(deck));
        Supplier<BotPolicy> base = ComPolicies.STYLES.get(name);
        BotPolicy style = name.equals("aggressivo") && !this.style.equals("live") ? PostoFissoVariant.of(this.style) : base.get();
        return new SoughtHitPolicy(style, SoughtHitPolicy.Timing.ALWAYS);
    }

    /** A new policy for one player (the Maestro's memory is per player). */
    BotPolicy policy(String level, String deck) {
        switch (level) {
            case "F": return new RandomPolicy();
            case "N": return new LethalAwarePolicy(styleOf(deck));
            case "D": return new DifficilePolicy(styleOf(deck), catalog, dWeights);
            case "M": return new MaestroPolicy(styleOf(deck), catalog, lists, worlds, horizon, mWeights, mix);
            default: throw new IllegalArgumentException("livello: " + level);
        }
    }

    Map<String, Object> describe() {
        Map<String, Object> d = new LinkedHashMap<>();
        d.put("difficileWeights", dWeights.toString());
        d.put("maestroWeights", mWeights.toString());
        d.put("maestroMix", mix[0] + "," + mix[1] + "," + mix[2]);
        d.put("maestroWorlds", worlds);
        d.put("maestroHorizon", horizon);
        d.put("maestroTimeLimit", "off (D91 (5))");
        d.put("aggressiveStyle", style);
        return d;
    }
}
