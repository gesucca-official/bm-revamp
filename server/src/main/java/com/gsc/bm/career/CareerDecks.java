package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.gsc.bm.career.model.Pacchetto;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;

/**
 * CA-1m (R08a 2.7, DC40, DC43): the encounter modifier {@code Mazzo}, the only one the server applies. A seat named by {@code chi} starts
 * with a regular deck of N cards listed by the modifier, one list per starter that can sit there, in the resolved modifiers of the package:
 * {@code {"primitiva": "Mazzo", "parametri": {"chi": [...]}, "liste": {"<starter>": {"<binding>": copies}}}}. Basic, bound and last resort
 * stay those of the starter; the deck is shuffled as always (R02); never a saved deck. Pure functions.
 * <ul>
 * <li>{@link #forma}: the shape, when the package is read (a package that breaks it is not offered).</li>
 * <li>{@link #conformita}: against the starters of the live set, for the playability (a list that breaks it makes the career not playable).</li>
 * <li>{@link #mazzi}: the regular deck of every seat of a match, when it starts.</li>
 * </ul>
 */
final class CareerDecks {

    static final String MAZZO = "Mazzo";
    /** Catalog 0.2, M2: the limits of N, the cards of a list. */
    static final int N_MIN = 6, N_MAX = 19;
    /** Seats of {@code chi} (R08a): the player, every computer; any other value names an opponent by character. */
    static final String GIOCATORE = "giocatore", COMPUTER = "computer";

    private CareerDecks() {}

    /** The primitive of the modifier {@code id} as the package resolves it, or null if the package does not resolve it. */
    static String primitiva(Pacchetto p, String id) {
        JsonNode m = p.modificatori == null ? null : p.modificatori.get(id);
        return m != null && m.path("primitiva").isTextual() ? m.get("primitiva").textValue() : null;
    }

    /**
     * The shape of every {@code Mazzo} among the resolved modifiers: {@code chi} a non-empty list of seats; {@code liste} a non-empty object
     * of starter → non-empty object of binding → copies (at least 1), with N between {@link #N_MIN} and {@link #N_MAX}. Null if right,
     * otherwise where and why.
     */
    static String forma(JsonNode modificatori) {
        if (modificatori == null) return null;
        for (Iterator<Map.Entry<String, JsonNode>> it = modificatori.fields(); it.hasNext(); ) {
            Map.Entry<String, JsonNode> e = it.next();
            JsonNode m = e.getValue();
            if (!MAZZO.equals(m.path("primitiva").asText(null))) continue;
            String p = "$.modificatori." + e.getKey();
            JsonNode chi = m.path("parametri").path("chi");
            if (!chi.isArray() || chi.size() == 0) return p + ".parametri.chi: serve almeno un posto";
            for (JsonNode s : chi) if (!s.isTextual() || s.textValue().isEmpty()) return p + ".parametri.chi: un posto è un testo";
            JsonNode liste = m.get("liste");
            if (liste == null || !liste.isObject() || liste.size() == 0) return p + ".liste: serve almeno una lista";
            for (Iterator<Map.Entry<String, JsonNode>> l = liste.fields(); l.hasNext(); ) {
                Map.Entry<String, JsonNode> lista = l.next();
                String q = p + ".liste." + lista.getKey();
                if (!lista.getValue().isObject() || lista.getValue().size() == 0) return q + ": una lista è un oggetto carta → copie";
                int n = 0;
                for (Iterator<Map.Entry<String, JsonNode>> c = lista.getValue().fields(); c.hasNext(); ) {
                    Map.Entry<String, JsonNode> carta = c.next();
                    if (!carta.getValue().isInt() || carta.getValue().intValue() < 1) return q + "." + carta.getKey() + ": copie, almeno 1";
                    n += carta.getValue().intValue();
                }
                if (n < N_MIN || n > N_MAX) return q + ": " + n + " carte, fuori dai limiti (da " + N_MIN + " a " + N_MAX + ")";
            }
        }
        return null;
    }

    /** The list of {@code starter} as copies by binding, in the order of the package; null if the modifier has none. */
    private static Map<String, Integer> lista(JsonNode m, String starter) {
        JsonNode l = m.path("liste").get(starter);
        if (l == null || !l.isObject()) return null;
        Map<String, Integer> out = new LinkedHashMap<>();
        l.fields().forEachRemaining(c -> out.put(c.getKey(), c.getValue().intValue()));
        return out;
    }

    /**
     * Why the {@code Mazzo} {@code id} breaks R08a against the live set, or null: every list is of a live starter, its cards among the
     * regular cards of that starter, each with at most the starter's copies; {@code possibili} are the starters that can sit in {@code chi}
     * in the career, and each needs a list.
     */
    static String conformita(Pacchetto p, String id, Collection<String> possibili, Collection<String> live,
                             Function<String, List<String>> regularOf) {
        JsonNode m = p.modificatori.get(id);
        List<String> motivi = new ArrayList<>();
        for (Iterator<String> it = m.path("liste").fieldNames(); it.hasNext(); ) {
            String starter = it.next();
            if (!live.contains(starter)) { motivi.add("lista di uno starter che non è nel set, " + starter); continue; }
            Map<String, Integer> copie = new TreeMap<>();
            for (String b : regularOf.apply(starter)) copie.merge(b, 1, Integer::sum);
            lista(m, starter).forEach((carta, n) -> {
                Integer ammesse = copie.get(carta);
                if (ammesse == null) motivi.add(carta + " non è una carta regolare di " + starter);
                else if (n > ammesse) motivi.add(carta + " ha " + n + " copie, " + starter + " ne ha " + ammesse);
            });
        }
        Set<String> mancanti = new TreeSet<>();
        for (String s : possibili) if (!m.path("liste").has(s)) mancanti.add(s);
        if (!mancanti.isEmpty()) motivi.add("manca la lista per " + String.join(", ", mancanti));
        return motivi.isEmpty() ? null : id + ": " + String.join("; ", motivi);
    }

    /** Whether {@code chi} names the seat of {@code character}: the player's, or a computer's (every computer, or this one by name). */
    static boolean siede(JsonNode chi, boolean giocatore, String character) {
        for (JsonNode s : chi) {
            String v = s.asText();
            if (giocatore ? GIOCATORE.equals(v) : COMPUTER.equals(v) || v.equals(character)) return true;
        }
        return false;
    }

    /**
     * The regular deck of every seat of a match that a {@code Mazzo} names: seat 0 the player ({@code alleato}), then the opponents in order;
     * a seat without one is absent (its starter). Each deck is the list of its starter, one binding per copy, in the order of the package.
     * Two {@code Mazzo} on one seat, or a missing list, are an {@link IllegalStateException} (the playability refuses such a career first).
     */
    static Map<Integer, List<String>> mazzi(Pacchetto p, List<String> modificatori, String alleato, List<String> avversari,
                                            Function<String, String> starterOf) {
        Map<Integer, List<String>> out = new TreeMap<>();
        for (String id : modificatori) {
            if (!MAZZO.equals(primitiva(p, id))) continue;
            JsonNode m = p.modificatori.get(id);
            JsonNode chi = m.path("parametri").path("chi");
            for (int seat = 0; seat <= avversari.size(); seat++) {
                String character = seat == 0 ? alleato : avversari.get(seat - 1);
                if (!siede(chi, seat == 0, character)) continue;
                String starter = starterOf.apply(character);
                Map<String, Integer> l = lista(m, starter);
                if (l == null) throw new IllegalStateException(id + ": manca la lista per " + starter);
                List<String> deck = new ArrayList<>();
                l.forEach((carta, n) -> { for (int i = 0; i < n; i++) deck.add(carta); });
                if (out.put(seat, deck) != null) throw new IllegalStateException(id + ": due modificatori Mazzo sullo stesso posto (R08a (6))");
            }
        }
        return out;
    }
}
