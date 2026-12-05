package com.gsc.bm.economy;

import com.gsc.bm.economy.EconomyLedger.Holding;
import com.gsc.bm.economy.EconomyLedger.Movement;
import com.gsc.bm.economy.EconomyLedger.Operation;
import com.gsc.bm.service.catalog.LiveSet;
import com.gsc.bm.sim.DraftSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * EC-1a (EC-1p §5, E11 point 4, modello 1.0 §1): the collection of every account and its starter endowment. No reward in EC-1a.
 * <p>
 * {@link #ensure} gives an account the two base starters, Spazienzio and Mara, with the operation {@code starter:<starter>}: the starter
 * and one copy of every card of its composition in the live set (character, basic, the two bound, the last resort and the 20 regulars).
 * The key makes it once per account, whatever comes first, so existing accounts and new ones are the same case, and no account-creation
 * path changes: it runs at startup for every account (after the application runners, so the development accounts too) and before every
 * read of the collection; an account created by any path while the server runs gets it at its first read or at the next start.
 * <p>
 * The compositions come from {@link LiveSet}, the set of the live game, in every profile: the draft of the profile {@code bozza} never
 * enters the ledger. Copies add up: two starters with the same card give two copies (EC-0, the third copy is already a surplus).
 * The visible collection and the decks do not read this yet (EC-1c, EC-1d).
 * <p>
 * EC-1b: every read first settles the rewards still due ({@link EconomyRewards}, absent in the profile {@code bozza}), so a read never
 * shows a balance without a match already concluded.
 */
@Service
public class EconomyService {

    /** The base starters every account gets (modello 1.0 §1, E7 point 5, E11 point 4), ids of the set file. */
    public static final List<String> BASE_STARTERS = List.of("starter-spazienzio", "starter-mara");
    /** The origin of an endowment, in J_DATA: the unlock of a career (EC-1b) uses the same key with another origin. */
    static final String ENDOWMENT = "{\"origine\":\"dotazione\"}";

    private static final Logger LOG = LoggerFactory.getLogger(EconomyService.class);

    private final EconomyLedger ledger;
    private final TransactionTemplate transactions;
    private final Clock clock;
    private final Map<String, List<Movement>> endowments;
    /** EC-1b: the movements of every starter of the live set, base and advanced, for the unlocks of the careers. */
    private final Map<String, List<Movement>> starters;
    private final ObjectProvider<EconomyRewards> rewards;

    public EconomyService(EconomyLedger ledger, LiveSet live, PlatformTransactionManager transactions, Clock clock) {
        this(ledger, live, transactions, clock, null);
    }

    @Autowired
    public EconomyService(EconomyLedger ledger, LiveSet live,
                          @Qualifier("externalDbTransactionManager") PlatformTransactionManager transactions, Clock clock,
                          ObjectProvider<EconomyRewards> rewards) {
        this.ledger = ledger;
        this.transactions = new TransactionTemplate(transactions);
        this.clock = clock;
        this.rewards = rewards;
        Map<String, List<Movement>> out = new LinkedHashMap<>();
        for (String starter : BASE_STARTERS) out.put(starter, composition(live.set(), starter));
        this.endowments = Collections.unmodifiableMap(out);
        Map<String, List<Movement>> all = new LinkedHashMap<>();
        for (String starter : live.set().starters()) all.put(starter, starterMovements(live.set(), starter));
        this.starters = Collections.unmodifiableMap(all);
    }

    /** The set of the live set file, where its cards and starters belong. */
    static String setOf(DraftSource set) {
        if (set.sets().size() != 1) throw new IllegalStateException("The live set file must hold exactly one set: " + set.sets().keySet());
        return set.sets().keySet().iterator().next();
    }

    /** The movements of a base starter: the starter and one copy per card of its composition, copies of the same card added. */
    static List<Movement> composition(DraftSource set, String starter) {
        if (!set.starters().contains(starter) || !"base".equals(set.deckCategory(starter)))
            throw new IllegalStateException("Not a base starter of the live set: " + starter);
        return starterMovements(set, starter);
    }

    /** EC-1b: the movements of any starter of the live set, base or advanced, composed as {@link #composition}. */
    static List<Movement> starterMovements(DraftSource set, String starter) {
        if (!set.starters().contains(starter)) throw new IllegalStateException("Not a starter of the live set: " + starter);
        String id = setOf(set);
        List<String> cards = new ArrayList<>();
        cards.add(set.characterOf(starter));
        cards.add(set.basicOf(starter) != null ? set.basicOf(starter) : set.characterBasic(set.characterOf(starter)));
        cards.addAll(set.boundOf(starter));
        cards.add(set.lastResortOf(starter));
        cards.addAll(set.regularOf(starter));
        Map<String, Long> copies = new TreeMap<>();
        for (String card : cards) {
            if (card == null) throw new IllegalStateException("Incomplete starter " + starter);
            copies.merge(card, 1L, Long::sum);
        }
        List<Movement> out = new ArrayList<>();
        out.add(new Movement(Asset.STARTER, id, starter, 1));
        copies.forEach((card, n) -> out.add(new Movement(Asset.COPIA, id, card, n)));
        return Collections.unmodifiableList(out);
    }

    /** The movements of each base starter, by starter. */
    public Map<String, List<Movement>> endowments() { return endowments; }

    /** EC-1b: the movements of a starter of the live set (the starter and its copies), or null if the live set has no such starter. */
    public List<Movement> starter(String starter) { return starters.get(starter); }

    /** EC-1b: the rewards still due are settled before a read; never inside {@link #ensure}, which the settlement calls. */
    private void settle() {
        EconomyRewards r = rewards == null ? null : rewards.getIfAvailable();
        if (r != null) r.settleAll();
    }

    /**
     * Gives the account the base starters it does not have yet, one transaction per starter; the number written (0 when it had them, or
     * when the account does not exist). Synchronized with the key: two calls together write once.
     */
    public synchronized int ensure(String username) {
        if (!ledger.accountExists(username)) return 0;
        int written = 0;
        for (Map.Entry<String, List<Movement>> e : endowments.entrySet()) {
            Operation op = new Operation(username, OperationKind.STARTER, OperationKind.STARTER.origin(e.getKey()), clock.instant(), null,
                    null, ENDOWMENT, e.getValue());
            Boolean done = transactions.execute(status -> ledger.write(op));
            if (Boolean.TRUE.equals(done)) written++;
        }
        return written;
    }

    /**
     * At startup, after the application runners: every account gets its endowment. An error of the economy does not stop the start: one
     * log per account, and the next read or start retries.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void ensureAll() {
        int accounts = 0, written = 0;
        for (String username : ledger.accounts()) {
            try {
                written += ensure(username);
                accounts++;
            } catch (RuntimeException e) {
                LOG.error("EC-1a: starter endowment of {} not written, retried at its next read or start", username, e);
            }
        }
        LOG.info("EC-1a: starter endowment checked for {} accounts, {} starters written", accounts, written);
    }

    /** What the account holds, after its endowment: sums of the movements. */
    public List<Holding> holdings(String username) {
        settle();
        ensure(username);
        return ledger.holdings(username);
    }

    /** The copies the account owns, by set and card ({@code set/card}), after its endowment: sums of the movements. */
    public Map<String, Long> copies(String username) {
        Map<String, Long> out = new TreeMap<>();
        for (Holding h : holdings(username)) if (h.asset == Asset.COPIA) out.put(h.set + "/" + h.item, h.quantity);
        return out;
    }

    /** The starters the account owns, after its endowment, by id. */
    public List<String> starters(String username) {
        List<String> out = new ArrayList<>();
        for (Holding h : holdings(username)) if (h.asset == Asset.STARTER && h.quantity > 0) out.add(h.item);
        return out;
    }

    /** The balance of an asset, after the endowment: a sum of the movements. */
    public long balance(String username, Asset asset) {
        settle();
        ensure(username);
        return ledger.balance(username, asset);
    }
}
