package com.gsc.bm.career.engine;

import com.gsc.bm.career.model.Carriera;
import com.gsc.bm.career.model.Nodo;
import com.gsc.bm.career.model.Passo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

/**
 * CA-0f, F2 (DC12 (7), proposal §3): a state saved with another version of the package, carried to this one. Only the server does it, so
 * it is not in motore.ts. The facts of the account stay as they are, by id, even when the id is gone. The round in progress takes the
 * current node up again from its start, with marks and nodes filtered to the ids that still exist; without the node it goes back to the
 * map with the destinations that still exist, and without one that can be entered a new round starts. A finished round stays finished.
 */
public final class Ripresa {

    public enum Come { NODO, MAPPA, GIRO_NUOVO, FINITO }

    public final Come come;
    public final Stato stato;
    /** What the steps before the first screen of the node taken up again announce. */
    public final List<Evento> eventi;

    private Ripresa(Come come, Stato stato, List<Evento> eventi) {
        this.come = come;
        this.stato = stato;
        this.eventi = List.copyOf(eventi);
    }

    public static Ripresa di(Carriera c, Stato s0) {
        Lavoro s = new Lavoro(s0);
        s.segni.keySet().retainAll(segni(c));
        for (List<String> nodi : List.of(s.visti, s.vinti, s.persi)) nodi.removeIf(id -> !c.haNodo(id));
        s.tentativi.keySet().removeIf(id -> !c.haNodo(id));
        s.prossimi.removeIf(d -> !d.versoNodo() || !c.haNodo(d.nodo));
        if (s.fine != null) return new Ripresa(Come.FINITO, s.stato(), List.of());
        s.passo = 0;
        s.ritento = null;
        s.sconfitta = false;
        s.scelto = null;
        s.catena = null;
        s.sprite = new LinkedHashMap<>();
        if (s.nodo != null && c.haNodo(s.nodo)) {
            List<Evento> eventi = new ArrayList<>();
            Motore.assesta(c, s, eventi, Motore.Modo.NORMALE);
            return new Ripresa(Come.NODO, s.stato(), eventi);
        }
        s.nodo = null;
        Stato mappa = s.stato();
        if (s.prossimi.stream().anyMatch(d -> Motore.entrabile(c, mappa, d.nodo))) return new Ripresa(Come.MAPPA, mappa, List.of());
        return new Ripresa(Come.GIRO_NUOVO, Motore.nuovoGiro(c, s0.account, s0.giro), List.of());
    }

    /** The marks the career can set: by a step or by an option. */
    private static Set<String> segni(Carriera c) {
        Set<String> out = new HashSet<>();
        for (Nodo n : c.nodi) for (Passo p : n.passi) {
            if (p instanceof Passo.Segno) out.add(((Passo.Segno) p).segno);
            if (p instanceof Passo.Scelta)
                for (Passo.Opzione o : ((Passo.Scelta) p).opzioni) if (o.segni != null) out.addAll(o.segni.keySet());
        }
        return out;
    }
}
