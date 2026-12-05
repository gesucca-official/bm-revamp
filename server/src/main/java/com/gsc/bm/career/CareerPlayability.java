package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.gsc.bm.career.model.Carriera;
import com.gsc.bm.career.model.Nodo;
import com.gsc.bm.career.model.Pacchetto;
import com.gsc.bm.career.model.Passo;
import com.gsc.bm.career.model.Rif;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * CA-0f, F3 (DC17 (5), R01 2.5): whether a career can be played, or why not. A career cannot be played if one of its matches has encounter
 * modifiers the game does not apply, or if it names, in any match, a character without a live starter. A match names a character directly,
 * as a choice ({@code sceltaFra}), among «the others» ({@code altriFra}), in a chain, or through a mark: then every value the career can write
 * in that mark counts. Read on the whole career, not on the run: a career is offered or not.
 * <p>
 * CA-1m (R08a 2.7, DC40): {@code Mazzo} is the only modifier applied. A career whose {@code Mazzo} breaks R08a against the live set (a card
 * that is not a regular card of the starter, too many copies, a list missing for a starter that can sit in {@code chi}) is not valid, so it
 * cannot be played either ({@link CareerDecks#conformita}). Any other primitive still makes the career not playable.
 * <p>
 * CA-1m2 (DC44 (1)): {@code Bersagli} is applied in the tutorial only, for its computers; there it must have the shape of R08a and stand in
 * a match of all against all ({@link CareerBersagli#forma}), elsewhere it still makes the career not playable.
 */
final class CareerPlayability {

    private CareerPlayability() {}

    /** Null if the career can be played; otherwise the reason, in Italian, for the player. */
    static String motivo(Pacchetto pk, Map<String, String> starters, Map<String, List<String>> regular) {
        Carriera c = pk.carriera;
        Set<String> nonApplicati = new TreeSet<>(), personaggi = new TreeSet<>(), bersagli = new TreeSet<>();
        Map<String, Set<String>> possibili = new TreeMap<>();
        Map<String, Set<String>> valori = valoriDeiSegni(c);
        for (Nodo n : c.nodi) {
            for (Passo p : n.passi) {
                Set<String> giocatori = new TreeSet<>(), avversari = new TreeSet<>();
                List<String> modificatori;
                boolean ffa = false;
                if (p instanceof Passo.Partita) {
                    Passo.Partita pa = (Passo.Partita) p;
                    modificatori = pa.modificatori;
                    ffa = "ffa".equals(pa.modo);
                    personaggi(pa.giocatore, valori, giocatori);
                    if (pa.avversari != null) for (Rif r : pa.avversari) personaggi(r, valori, avversari);
                    if (pa.altriFra != null) avversari.addAll(pa.altriFra);
                } else if (p instanceof Passo.Catena) {
                    Passo.Catena ca = (Passo.Catena) p;
                    modificatori = ca.modificatori;
                    personaggi(ca.avversario, valori, avversari);
                    for (Passo.GiocatoreCatena g : ca.giocatori) giocatori.add(g.personaggio);
                } else continue;
                personaggi.addAll(giocatori);
                personaggi.addAll(avversari);
                if (modificatori != null) for (String id : modificatori) {
                    String primitiva = CareerDecks.primitiva(pk, id);
                    if (CareerBersagli.BERSAGLI.equals(primitiva) && CareerService.tutorial(pk.id)) {
                        // CA-1m2 (DC44 (1)): Bersagli is applied for the tutorial computers only, in a match of all against all.
                        String r = CareerBersagli.forma(pk, id, ffa);
                        if (r != null) bersagli.add(r);
                        continue;
                    }
                    if (!CareerDecks.MAZZO.equals(primitiva)) { nonApplicati.add(id); continue; }
                    // The starters that can sit in chi at this match: a list each (R08a 2.7).
                    Set<String> qui = possibili.computeIfAbsent(id, k -> new TreeSet<>());
                    JsonNode chi = pk.modificatori.get(id).path("parametri").path("chi");
                    for (String g : giocatori) if (CareerDecks.siede(chi, true, g) && starters.containsKey(g)) qui.add(starters.get(g));
                    for (String a : avversari) if (CareerDecks.siede(chi, false, a) && starters.containsKey(a)) qui.add(starters.get(a));
                }
            }
        }
        List<String> motivi = new ArrayList<>();
        if (!nonApplicati.isEmpty()) motivi.add("modificatori di incontro non ancora applicati: " + String.join(", ", nonApplicati));
        for (String r : bersagli) motivi.add("Bersagli non conforme a R08a, " + r);
        for (Map.Entry<String, Set<String>> m : possibili.entrySet()) {
            String r = CareerDecks.conformita(pk, m.getKey(), m.getValue(), regular.keySet(), s -> regular.getOrDefault(s, List.of()));
            if (r != null) motivi.add("Mazzo non conforme a R08a, " + r);
        }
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
