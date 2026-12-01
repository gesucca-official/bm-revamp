package com.gsc.bm.career.engine;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.gsc.bm.career.model.Carriera;
import com.gsc.bm.career.model.Destinazione;
import com.gsc.bm.career.model.Nodo;
import com.gsc.bm.career.model.Passo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * CA-0f, F1: the map of the branches, a port of tools/carriere/src/gioco/mappa.ts: arcs, layout in columns and the state of every box
 * for the current round and account. The boxes are the nodes and the finales («fine:&lt;id&gt;»). The JSON of these classes is the
 * one of the TS types, so the client can compare.
 */
public final class Mappa {

    private Mappa() {}

    @JsonPropertyOrder({"da", "a", "tipo", "indietro"})
    public static final class Arco {
        public final String da, a, tipo;
        public final boolean indietro;

        Arco(String da, String a, String tipo, boolean indietro) {
            this.da = da;
            this.a = a;
            this.tipo = tipo;
            this.indietro = indietro;
        }
    }

    @JsonPropertyOrder({"id", "etichetta", "titolo", "segreto", "fine"})
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static final class Casella {
        public final String id, etichetta, titolo;
        /** true or absent, as in the TS type. */
        public final Boolean segreto, fine;

        Casella(String id, String etichetta, String titolo, boolean segreto, boolean fine) {
            this.id = id;
            this.etichetta = etichetta;
            this.titolo = titolo;
            this.segreto = segreto ? Boolean.TRUE : null;
            this.fine = fine ? Boolean.TRUE : null;
        }
    }

    @JsonPropertyOrder({"colonna", "riga"})
    public static final class Posizione {
        public final int colonna, riga;

        Posizione(int colonna, int riga) {
            this.colonna = colonna;
            this.riga = riga;
        }
    }

    @JsonPropertyOrder({"posizione", "colonne", "righe"})
    public static final class Disposizione {
        public final Map<String, Posizione> posizione;
        public final int colonne, righe;

        Disposizione(Map<String, Posizione> posizione, int colonne, int righe) {
            this.posizione = Collections.unmodifiableMap(posizione);
            this.colonne = colonne;
            this.righe = righe;
        }
    }

    /**
     * corrente, disponibile, bloccato, fatto (for a finale: the one reached), aperto (still reachable in this round), escluso (a choice
     * closed it), nascosto (a secret never seen: not drawn). {@code noto}: the title shows (seen in any round), otherwise «???».
     */
    @JsonPropertyOrder({"stato", "noto"})
    public static final class NodoMappa {
        public final String stato;
        public final boolean noto;

        NodoMappa(String stato, boolean noto) {
            this.stato = stato;
            this.noto = noto;
        }
    }

    public static String idCasellaFine(String id) { return "fine:" + id; }

    public static List<Casella> caselle(Carriera c) {
        List<Casella> out = new ArrayList<>();
        for (Nodo n : c.nodi)
            out.add(new Casella(n.id, n.etichetta, n.titolo != null && !n.titolo.isEmpty() ? n.titolo : n.etichetta, n.segreto, false));
        for (Vista.Finale f : Motore.finali(c))
            out.add(new Casella(idCasellaFine(f.id), "completata".equals(f.esito) ? "Fine" : "Fine (fallita)", f.titolo, false, true));
        return out;
    }

    private static final class ArcoGrezzo {
        final String da, a, tipo;

        ArcoGrezzo(String da, String a, String tipo) {
            this.da = da;
            this.a = a;
            this.tipo = tipo;
        }
    }

    /** Arcs between boxes: nodes and finales; {@code indietro} marks those that go back to an open node in a depth-first visit. */
    public static List<Arco> archi(Carriera c) {
        List<ArcoGrezzo> out = new ArrayList<>();
        for (Nodo n : c.nodi) {
            for (Passo p : n.passi) {
                if (p instanceof Passo.Partita) verso(out, n.id, ((Passo.Partita) p).sconfitta, "sconfitta");
                if (p instanceof Passo.Catena) verso(out, n.id, ((Passo.Catena) p).sconfitta, "sconfitta");
                if (p instanceof Passo.Scelta) for (Passo.Opzione o : ((Passo.Scelta) p).opzioni) verso(out, n.id, o.verso, "scelta");
            }
            for (Nodo.Uscita u : n.uscite) verso(out, n.id, u.verso, "uscita");
        }
        Set<String> indietro = new HashSet<>();
        Map<String, Boolean> aperto = new HashMap<>();  // true: open, false: closed
        visita(c.inizio, out, aperto, indietro);
        List<Arco> archi = new ArrayList<>();
        for (ArcoGrezzo a : out) archi.add(new Arco(a.da, a.a, a.tipo, indietro.contains(a.da + ">" + a.a)));
        return archi;
    }

    private static void verso(List<ArcoGrezzo> out, String da, Destinazione d, String tipo) {
        if (d == null) return;
        out.add(new ArcoGrezzo(da, d.versoNodo() ? d.nodo : idCasellaFine(Nomi.idFinale(d)), tipo));
    }

    private static void visita(String id, List<ArcoGrezzo> out, Map<String, Boolean> aperto, Set<String> indietro) {
        aperto.put(id, true);
        for (ArcoGrezzo a : out) {
            if (!a.da.equals(id)) continue;
            if (Boolean.TRUE.equals(aperto.get(a.a))) indietro.add(a.da + ">" + a.a);
            else if (!aperto.containsKey(a.a)) visita(a.a, out, aperto, indietro);
        }
        aperto.put(id, false);
    }

    /** Column = the longest path from the start without back arcs; row = the predecessor's, if free. Pockets hang from the lost node. */
    public static Disposizione disposizione(Carriera c) {
        Set<String> tasche = new LinkedHashSet<>();
        for (Nodo n : c.nodi) if (n.tasca) tasche.add(n.id);
        List<Arco> tutti = archi(c);
        List<Arco> avanti = new ArrayList<>();
        for (Arco a : tutti) if (!a.indietro && !tasche.contains(a.da) && !tasche.contains(a.a)) avanti.add(a);
        List<Casella> tutte = caselle(c);
        Map<String, Integer> colonna = new LinkedHashMap<>();
        colonna.put(c.inizio, 0);
        boolean cambiato = true;
        for (int giri = 0; cambiato && giri < tutte.size() + 1; giri++) {
            cambiato = false;
            for (Arco a : avanti) {
                Integer da = colonna.get(a.da);
                if (da != null && colonna.getOrDefault(a.a, -1) < da + 1) {
                    colonna.put(a.a, da + 1);
                    cambiato = true;
                }
            }
        }
        for (String t : tasche) {
            int max = 0;
            boolean qualcuno = false;
            for (Arco a : tutti) if (a.a.equals(t) && !tasche.contains(a.da)) {
                int col = colonna.getOrDefault(a.da, 0);
                max = qualcuno ? Math.max(max, col) : col;
                qualcuno = true;
            }
            colonna.put(t, qualcuno ? max : 0);
        }
        Map<String, Posizione> posizione = new LinkedHashMap<>();
        Map<Integer, Set<Integer>> occupate = new HashMap<>();
        List<Casella> ordine = new ArrayList<>(tutte);
        ordine.sort(Comparator.comparingInt(x -> colonna.getOrDefault(x.id, 0)));
        for (Casella n : ordine) {
            int col = colonna.getOrDefault(n.id, 0);
            Set<Integer> usate = occupate.computeIfAbsent(col, k -> new HashSet<>());
            Integer voluta = null;
            for (Arco a : avanti) if (a.a.equals(n.id) && posizione.containsKey(a.da)) {
                int r = posizione.get(a.da).riga;
                voluta = voluta == null ? r : Math.min(voluta, r);
            }
            int v = voluta == null ? 0 : voluta;
            List<Integer> candidate = new ArrayList<>();
            candidate.add(v);
            for (int d = 1; d <= tutte.size(); d++) {
                candidate.add(v + d);
                if (v - d >= 0) candidate.add(v - d);
            }
            int riga = candidate.stream().filter(r -> !usate.contains(r)).findFirst().orElseThrow();
            usate.add(riga);
            posizione.put(n.id, new Posizione(col, riga));
        }
        int righe = posizione.values().stream().mapToInt(p -> p.riga).max().orElseThrow() + 1;
        int colonne = colonna.values().stream().mapToInt(Integer::intValue).max().orElseThrow() + 1;
        return new Disposizione(posizione, colonne, righe);
    }

    /** {@code statiMappa}: the state of every box for this round and account. */
    public static Map<String, NodoMappa> statiMappa(Carriera c, Stato s) {
        Giro g = s.giro;
        List<Arco> tutti = archi(c);
        Set<String> raggiungibili = new HashSet<>();
        if (g.fine == null) {
            Deque<String> coda = new ArrayDeque<>();
            if (g.nodo != null && !g.nodo.isEmpty()) coda.add(g.nodo);
            for (Destinazione d : g.prossimi) if (d.versoNodo()) coda.add(d.nodo);
            raggiungibili.addAll(coda);
            while (!coda.isEmpty()) {
                String x = coda.removeFirst();
                for (Arco a : tutti) if (a.da.equals(x) && raggiungibili.add(a.a)) coda.add(a.a);
            }
        }
        Map<String, NodoMappa> out = new LinkedHashMap<>();
        for (Vista.Finale f : Motore.finali(c)) {
            String id = idCasellaFine(f.id);
            String stato = g.fine != null && f.id.equals(g.finale) ? "fatto" : raggiungibili.contains(id) ? "aperto" : "escluso";
            out.put(id, new NodoMappa(stato, s.account.finali.contains(f.id)));
        }
        for (Nodo n : c.nodi) {
            boolean noto = s.account.esplorati.contains(n.id);
            boolean prossimo = g.prossimi.stream().anyMatch(d -> d.versoNodo() && d.nodo.equals(n.id));
            String stato;
            // A secret never seen is not drawn until the round leads right there, or its condition holds.
            if (n.segreto && !noto && !prossimo && !n.id.equals(g.nodo) && !(n.condizione != null && Motore.valuta(n.condizione, s))) stato = "nascosto";
            else if (n.id.equals(g.nodo)) stato = "corrente";
            else if (prossimo) stato = Motore.entrabile(c, s, n.id) ? "disponibile" : "bloccato";
            else if (g.visti.contains(n.id)) stato = "fatto";
            else stato = raggiungibili.contains(n.id) ? "aperto" : "escluso";
            out.put(n.id, new NodoMappa(stato, noto));
        }
        return out;
    }
}
