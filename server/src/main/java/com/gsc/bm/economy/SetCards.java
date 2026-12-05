package com.gsc.bm.economy;

import com.gsc.bm.repo.internal.CardsGuiRecord;
import com.gsc.bm.repo.internal.CardsGuiRepository;
import com.gsc.bm.service.catalog.LiveSet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

/**
 * EC-1b (EC-1p §4, E11 (5)): the identities of the live set for the rewards.
 * <ul>
 * <li><b>Complete set:</b> one copy of every identity of the set, characters included and the token excluded: the 117 cards and the 7
 * characters of the Set Base, basic and last-resort cards included (choice of EC-1b on E11 (5) and E14 (3)).</li>
 * <li><b>Node offer:</b> {@link #NODE_OFFER} distinct identities of the rarity, characters excluded, from the whole set (basic, bound and
 * last-resort cards included), drawn once.</li>
 * </ul>
 * The rarity is {@code C_RARITY} of cards.sqlite, which scripts/check-rules.py keeps equal to the set file.
 */
@Component
@Profile("!bozza")
public class SetCards {

    private final String set;
    private final Set<String> identities;
    private final Map<String, List<String>> byRarity;

    @Autowired
    public SetCards(LiveSet live, CardsGuiRepository cards) {
        this(live, rarities(cards.findAll()));
    }

    /** From the live set and the rarity of each card (binding → COMMON, UNCOMMON or RARE). */
    SetCards(LiveSet live, Map<String, String> rarity) {
        this.set = EconomyService.setOf(live.set());
        Set<String> all = new TreeSet<>(live.set().cardBindings());
        all.addAll(live.set().characterIds());
        this.identities = Collections.unmodifiableSet(all);
        Map<String, List<String>> pools = new HashMap<>();
        for (String card : new TreeSet<>(live.set().cardBindings())) {
            String r = rarity.get(card);
            if (r == null) throw new IllegalStateException("A card of the live set without rarity in the catalog: " + card);
            pools.computeIfAbsent(r, k -> new ArrayList<>()).add(card);
        }
        pools.replaceAll((k, v) -> Collections.unmodifiableList(v));
        this.byRarity = Collections.unmodifiableMap(pools);
    }

    private static Map<String, String> rarities(List<CardsGuiRecord> rows) {
        Map<String, String> out = new HashMap<>();
        for (CardsGuiRecord r : rows) out.put(r.getClazz(), r.getRarity());
        return out;
    }

    /** The id of the live set (the set of its movements). */
    public String set() { return set; }

    /** Every identity of the set that a complete set needs: cards and characters, no token. */
    public Set<String> identities() { return identities; }

    /** The cards of a rarity, characters excluded, in a fixed order. */
    public List<String> pool(String rarity) { return byRarity.getOrDefault(rarity, List.of()); }

    /** {@code n} distinct cards of the rarity, drawn with {@code random}. */
    List<String> draw(String rarity, int n, Random random) {
        List<String> pool = new ArrayList<>(pool(rarity));
        if (pool.size() < n) throw new IllegalStateException("Not enough cards of rarity " + rarity + " for an offer");
        Collections.shuffle(pool, random);
        return List.copyOf(pool.subList(0, n));
    }

    static final int NODE_OFFER = RewardAmounts.NODE_OFFER;
}
