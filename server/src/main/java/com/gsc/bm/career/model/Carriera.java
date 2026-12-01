package com.gsc.bm.career.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static java.util.Collections.unmodifiableMap;

/** CA-0f, F1: a converted career ({@code Carriera} in formato.ts), as the package carries it. */
public final class Carriera {

    /** An achievement: {@code quando} null, a step gives it; set, the engine checks it after every move. */
    public static final class Achievement {
        public final String id, titolo;
        public final boolean nascosto;
        public final Condizione quando;

        public Achievement(String id, String titolo, boolean nascosto, Condizione quando) {
            this.id = id;
            this.titolo = titolo;
            this.nascosto = nascosto;
            this.quando = quando;
        }
    }

    public final String formato, id, titolo, inizio;
    public final List<String> obbligatori;
    public final List<Nodo> nodi;
    public final List<Achievement> achievement;
    private final Map<String, Nodo> perId;

    public Carriera(String formato, String id, String titolo, String inizio, List<String> obbligatori, List<Nodo> nodi,
                    List<Achievement> achievement) {
        this.formato = formato;
        this.id = id;
        this.titolo = titolo;
        this.inizio = inizio;
        this.obbligatori = List.copyOf(obbligatori);
        this.nodi = List.copyOf(nodi);
        this.achievement = List.copyOf(achievement);
        Map<String, Nodo> m = new LinkedHashMap<>();
        for (Nodo n : nodi) m.putIfAbsent(n.id, n);
        this.perId = unmodifiableMap(m);
    }

    /** {@code nodo(c, id)} in motore.ts: the node, or an error. */
    public Nodo nodo(String id) {
        Nodo n = perId.get(id);
        if (n == null) throw new NoSuchElementException("nodo sconosciuto: " + id);
        return n;
    }

    public boolean haNodo(String id) { return perId.containsKey(id); }
}
