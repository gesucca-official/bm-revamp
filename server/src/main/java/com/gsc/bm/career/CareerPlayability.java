package com.gsc.bm.career;

import com.gsc.bm.career.model.Carriera;
import com.gsc.bm.career.model.Nodo;
import com.gsc.bm.career.model.Passo;
import com.gsc.bm.career.model.Rif;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * CA-0f, F3 (DC17 (5), R01 2.5): whether a career can be played, or why not. A career cannot be played if one of its matches has encounter
 * modifiers (R08a: no match applies them before the modifiers block) or if it names, in any match, a character without a live starter.
 * A match names a character directly, as a choice ({@code sceltaFra}), among «the others» ({@code altriFra}), in a chain, or through a mark:
 * then every value the career can write in that mark counts. Read on the whole career, not on the run: a career is offered or not.
 */
final class CareerPlayability {

    private CareerPlayability() {}

    /** Null if the career can be played; otherwise the reason, in Italian, for the player. */
    static String motivo(Carriera c, Map<String, String> starters) {
        Set<String> modificatori = new TreeSet<>(), personaggi = new TreeSet<>();
        Map<String, Set<String>> valori = valoriDeiSegni(c);
        for (Nodo n : c.nodi) {
            for (Passo p : n.passi) {
                if (p instanceof Passo.Partita) {
                    Passo.Partita pa = (Passo.Partita) p;
                    if (pa.modificatori != null) modificatori.addAll(pa.modificatori);
                    personaggi(pa.giocatore, valori, personaggi);
                    if (pa.avversari != null) for (Rif r : pa.avversari) personaggi(r, valori, personaggi);
                    if (pa.altriFra != null) personaggi.addAll(pa.altriFra);
                } else if (p instanceof Passo.Catena) {
                    Passo.Catena ca = (Passo.Catena) p;
                    if (ca.modificatori != null) modificatori.addAll(ca.modificatori);
                    personaggi(ca.avversario, valori, personaggi);
                    for (Passo.GiocatoreCatena g : ca.giocatori) personaggi.add(g.personaggio);
                }
            }
        }
        List<String> motivi = new ArrayList<>();
        if (!modificatori.isEmpty()) motivi.add("modificatori di incontro non ancora applicati: " + String.join(", ", modificatori));
        personaggi.removeIf(starters::containsKey);
        if (!personaggi.isEmpty()) motivi.add("personaggi senza starter nel set: " + String.join(", ", personaggi));
        return motivi.isEmpty() ? null : String.join("; ", motivi);
    }

    /** Every character a match may need to give a starter to: those of the matches, as {@link #motivo} reads them. */
    private static void personaggi(Rif r, Map<String, Set<String>> valori, Set<String> out) {
        if (r == null) return;
        if (r.personaggio != null) out.add(r.personaggio);
        if (r.sceltaFra != null) out.addAll(r.sceltaFra);
        if (r.segno != null) out.addAll(valori.getOrDefault(r.segno, Set.of()));
    }

    /** The values the career can write in each mark: mark steps, the marks of the options, the choices with a mark in front. */
    private static Map<String, Set<String>> valoriDeiSegni(Carriera c) {
        Map<String, Set<String>> out = new java.util.HashMap<>();
        for (Nodo n : c.nodi) {
            for (Passo p : n.passi) {
                if (p instanceof Passo.Segno) {
                    Passo.Segno s = (Passo.Segno) p;
                    out.computeIfAbsent(s.segno, k -> new TreeSet<>()).add(s.valore);
                } else if (p instanceof Passo.Scelta) {
                    for (Passo.Opzione o : ((Passo.Scelta) p).opzioni)
                        if (o.segni != null) o.segni.forEach((k, v) -> out.computeIfAbsent(k, x -> new TreeSet<>()).add(v));
                } else if (p instanceof Passo.Partita) {
                    Rif g = ((Passo.Partita) p).giocatore;
                    if (g != null && g.segno != null && g.sceltaFra != null) out.computeIfAbsent(g.segno, k -> new TreeSet<>()).addAll(g.sceltaFra);
                }
            }
        }
        return out;
    }
}
