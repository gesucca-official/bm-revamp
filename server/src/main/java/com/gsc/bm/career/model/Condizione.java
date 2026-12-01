package com.gsc.bm.career.model;

import java.util.List;

/**
 * CA-0f, F1: a condition of the career format (tools/carriere/src/formato.ts, {@code Condizione}). It mirrors the JSON object: exactly
 * one kind is set, and the engine checks the kinds in the order of {@code valuta} in motore.ts. {@code uguale} goes with {@code segno}.
 */
public final class Condizione {

    public final Condizione non;
    public final List<Condizione> tutti, uno;
    public final String segno, uguale, visto, vinto, perso, esplorato, achievement, finale;

    public Condizione(Condizione non, List<Condizione> tutti, List<Condizione> uno, String segno, String uguale, String visto, String vinto,
                      String perso, String esplorato, String achievement, String finale) {
        this.non = non;
        this.tutti = tutti == null ? null : List.copyOf(tutti);
        this.uno = uno == null ? null : List.copyOf(uno);
        this.segno = segno;
        this.uguale = uguale;
        this.visto = visto;
        this.vinto = vinto;
        this.perso = perso;
        this.esplorato = esplorato;
        this.achievement = achievement;
        this.finale = finale;
    }
}
