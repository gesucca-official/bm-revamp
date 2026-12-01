package com.gsc.bm.career.model;

import java.util.List;

/**
 * CA-0f, F1: a stop of the map ({@code Nodo} in formato.ts). The exit is held as in the TS {@code usciteDi}: {@link #uscite} is one
 * unconditional exit, the conditional ones in order, or empty when the node ends with a choice ({@link #uscitaScelta}).
 */
public final class Nodo {

    /** An exit of the node; {@code se} null: always. */
    public static final class Uscita {
        public final Condizione se;
        public final Destinazione verso;

        public Uscita(Condizione se, Destinazione verso) {
            this.se = se;
            this.verso = verso;
        }
    }

    public final String id, etichetta, titolo;
    public final boolean segreto, tasca, uscitaScelta;
    public final Condizione condizione;
    public final List<Passo> passi;
    public final List<Uscita> uscite;

    public Nodo(String id, String etichetta, String titolo, boolean segreto, boolean tasca, Condizione condizione, List<Passo> passi,
                boolean uscitaScelta, List<Uscita> uscite) {
        this.id = id;
        this.etichetta = etichetta;
        this.titolo = titolo;
        this.segreto = segreto;
        this.tasca = tasca;
        this.condizione = condizione;
        this.passi = List.copyOf(passi);
        this.uscitaScelta = uscitaScelta;
        this.uscite = List.copyOf(uscite);
    }
}
