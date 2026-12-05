package com.gsc.bm.career;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.career.CareerFactRepository.Fact;
import com.gsc.bm.career.CareerFactRepository.Tipo;
import com.gsc.bm.career.engine.Evento;
import com.gsc.bm.career.engine.Motore;
import com.gsc.bm.career.engine.Stato;
import com.gsc.bm.career.model.Nodo;
import com.gsc.bm.career.model.Pacchetto;
import com.gsc.bm.career.model.Passo;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * CA-0f, F5 (DC12, DC27, DC28): the facts of the careers, written once per account in the transaction that saves the run.
 * <ul>
 * <li><b>After a match</b> ({@link #dopoPartita}): if the match completed its node with a win (a chain: its last duel) and every duel of it
 * was valid, {@code vittoria:<carriera>:<nodo>} the first time, otherwise {@code ripetizione:<gameId>}; then the facts of the events of the
 * move. Instant: the end of the match.</li>
 * <li><b>After an action</b> ({@link #dopoAzione}): the facts of the events of the move. Instant: now.</li>
 * </ul>
 * Events: {@code sblocco} → {@code sblocco:<id>} (and {@code tappa:pvp} for the unlock {@code pvp}); {@code tappa} → {@code tappa:<id>};
 * {@code achievement} → {@code achievement:<carriera>:<id>}, or {@code interfaccia:<id>} for the one the client declared. Unlocks,
 * milestones and achievements do not look at validity (DC27 (2)). A career without rewards (the trial career) writes no fact (DC28 (2)).
 * CA-1m (DC43 (6), R06a 2.7): a valid tutorial victory gives only the first-victory fact; a repeated tutorial node writes no repetition.
 */
@Component
public class CareerFacts {

    /** The set of the cards a node offers: the only live set (DC28; a second set will be declared by the career). */
    static final String SET = "base";
    /** The rarity of [Carta: …] as the cards of the set name it (cards.sqlite, ECO003). */
    private static final Map<String, String> RARITA = Map.of("comune", "COMMON", "non-comune", "UNCOMMON", "rara", "RARE");
    /** The unlock that is also the PvP milestone (DC27 (3)). */
    static final String PVP = "pvp";
    private static final String STARTER = "starter-";

    private final CareerFactRepository facts;
    private final CareerMatchRepository matches;
    private final CareerCast cast;
    private final ObjectMapper mapper;

    public CareerFacts(CareerFactRepository facts, CareerMatchRepository matches, CareerCast cast, ObjectMapper mapper) {
        this.facts = facts;
        this.matches = matches;
        this.cast = cast;
        this.mapper = mapper;
    }

    /**
     * After the outcome of {@code row} (closed in this transaction) moved the run from {@code prima} to {@code fatto}. Called only when the
     * run took the outcome.
     */
    void dopoPartita(CareerMatchRepository.Row row, Pacchetto p, Stato prima, Motore.Risultato fatto) {
        if (!row.rewards) return;
        Instant at = Instant.parse(row.endedAt);
        Passo passo = passo(p, row.node, row.step);
        if (CareerOutcome.VITTORIA.equals(row.outcome) && completato(passo, fatto)) {
            // A chain: the duels won before this one, and this one.
            int n = passo instanceof Passo.Catena ? (prima.giro.catena == null ? 0 : prima.giro.catena.vinti.size() + 1) : 1;
            List<CareerMatchRepository.Row> duelli = passo instanceof Passo.Catena ? duelliDellaCatena(row, n) : List.of(row);
            if (tuttiValidi(duelli, n)) vittoria(row, p, passo, duelli, at);
        }
        eventi(row.username, p, row.node, row.gameId, at, fatto.eventi, null);
    }

    /** After an action of the player that moved the run from {@code prima} to {@code fatto}; {@code interfaccia}: the id it declared. */
    void dopoAzione(String username, Pacchetto p, Stato prima, Motore.Risultato fatto, String interfaccia) {
        if (!CareerService.premi(p.id)) return;
        String nodo = prima.giro.nodo != null ? prima.giro.nodo : fatto.stato.giro.nodo;
        eventi(username, p, nodo, null, Instant.now(), fatto.eventi, interfaccia);
    }

    private static Passo passo(Pacchetto p, String node, int step) {
        Nodo n = p.carriera.nodo(node);
        return n == null || step < 0 || step >= n.passi.size() ? null : n.passi.get(step);
    }

    /** A match completes its node when won; a chain when the duel won was the last (the engine leaves the chain). */
    private static boolean completato(Passo passo, Motore.Risultato fatto) {
        if (passo instanceof Passo.Partita) return true;
        return passo instanceof Passo.Catena && fatto.stato.giro.catena == null;
    }

    /**
     * The duels of this passage of the chain: the last {@code n} matches won at this match of the run. A defeat ends a passage and a restart
     * moves nothing, so the passage that just ended with its {@code n}-th win is exactly those.
     */
    private List<CareerMatchRepository.Row> duelliDellaCatena(CareerMatchRepository.Row row, int n) {
        return matches.lastWon(row.username, row.career, row.run, row.node, row.step, n);
    }

    private static boolean tuttiValidi(List<CareerMatchRepository.Row> duelli, int attesi) {
        if (duelli.size() != attesi || attesi == 0) return false;
        for (CareerMatchRepository.Row d : duelli) if (!Boolean.TRUE.equals(d.valid)) return false;
        return true;
    }

    /** The first valid win of the node, or a repetition if the account already has it (never in the tutorial: DC43 (6)). */
    private void vittoria(CareerMatchRepository.Row row, Pacchetto p, Passo passo, List<CareerMatchRepository.Row> duelli, Instant at) {
        List<String> partite = new ArrayList<>();
        for (int i = duelli.size() - 1; i >= 0; i--) partite.add(duelli.get(i).gameId);
        String carta = passo instanceof Passo.Partita ? ((Passo.Partita) passo).carta : ((Passo.Catena) passo).carta;
        Map<String, Object> prima = new LinkedHashMap<>();
        if (carta != null) prima.put("rarita", RARITA.get(carta));
        prima.put("set", SET);
        prima.put("partite", partite);
        if (facts.insert(Fact.of(row.username, Tipo.VITTORIA, Tipo.VITTORIA.chiave(p.id, row.node), p.id, row.version, row.node, row.gameId,
                at, json(prima)))) return;
        if (CareerService.tutorial(p.id)) return;
        facts.insert(Fact.of(row.username, Tipo.RIPETIZIONE, Tipo.RIPETIZIONE.chiave(row.gameId), p.id, row.version, row.node, row.gameId, at,
                json(Map.of("partite", partite))));
    }

    private void eventi(String username, Pacchetto p, String nodo, String gameId, Instant at, List<Evento> eventi, String interfaccia) {
        for (Evento e : eventi) {
            if ("sblocco".equals(e.tipo)) {
                Map<String, Object> data = new LinkedHashMap<>();
                if (e.sblocco.startsWith(STARTER)) cast.starter(e.sblocco.substring(STARTER.length())).ifPresent(s -> data.put("starter", s));
                scrivi(username, Tipo.SBLOCCO, Tipo.SBLOCCO.chiave(e.sblocco), p, nodo, gameId, at, data);
                if (PVP.equals(e.sblocco)) scrivi(username, Tipo.TAPPA, Tipo.TAPPA.chiave(PVP), p, nodo, gameId, at, Map.of());
            } else if ("tappa".equals(e.tipo)) {
                scrivi(username, Tipo.TAPPA, Tipo.TAPPA.chiave(e.tappa), p, nodo, gameId, at, Map.of());
            } else if ("achievement".equals(e.tipo)) {
                if (e.achievement.equals(interfaccia))
                    scrivi(username, Tipo.INTERFACCIA, Tipo.INTERFACCIA.chiave(e.achievement), p, nodo, gameId, at, Map.of());
                else scrivi(username, Tipo.ACHIEVEMENT, Tipo.ACHIEVEMENT.chiave(p.id, e.achievement), p, nodo, gameId, at, Map.of());
            }
        }
    }

    private void scrivi(String username, Tipo tipo, String key, Pacchetto p, String nodo, String gameId, Instant at, Map<String, Object> data) {
        facts.insert(Fact.of(username, tipo, key, p.id, p.versione, nodo, gameId, at, json(data)));
    }

    private String json(Object value) { return CareerMatchRepository.json(mapper, value); }
}
