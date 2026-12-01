package com.gsc.bm.career.engine;

import com.gsc.bm.career.model.Passo;

import java.util.List;

/**
 * CA-0f, F1: the screen the state asks to show ({@code Vista} in motore.ts). One class for every {@link #tipo}; only the fields of that
 * kind are set: {@code fine} (esito, finale), {@code battuta}/{@code ritento} (battuta), {@code narrazione}/{@code messaggio} (passo),
 * {@code scelta} (scelta, opzioni), {@code partita} (partita, giocatore, aScelta, avversari, sblocchi), {@code catena} (catena,
 * avversario, giocatori, fase, scelto, sblocchi), {@code sconfitta} (partita), {@code mappa} (nothing).
 */
public final class Vista {

    /** A finale of the career: id, title and outcome ({@code Finale} in motore.ts). */
    public static final class Finale {
        public final String id, titolo, esito;

        public Finale(String id, String titolo, String esito) {
            this.id = id;
            this.titolo = titolo;
            this.esito = esito;
        }
    }

    public static final class OpzioneVisibile {
        public final int indice;
        public final Passo.Opzione opzione;

        OpzioneVisibile(int indice, Passo.Opzione opzione) {
            this.indice = indice;
            this.opzione = opzione;
        }
    }

    public static final class GiocatoreInCatena {
        public final String chi;
        public final boolean vinto;

        GiocatoreInCatena(String chi, boolean vinto) {
            this.chi = chi;
            this.vinto = vinto;
        }
    }

    public final String tipo;
    public String esito;
    public Finale finale;
    public Passo.Testo battuta;
    public Passo.Testo passo;
    public Passo.Scelta scelta;
    public List<OpzioneVisibile> opzioni;
    public Passo.Partita partita;
    /** In a match: null while the player has still to choose among {@link #aScelta}. */
    public String giocatore;
    /** In a match «a scelta»: whom to choose from; null otherwise. */
    public List<String> aScelta;
    public List<String> avversari, sblocchi;
    public Passo.Catena catena;
    public String avversario;
    public List<GiocatoreInCatena> giocatori;
    /** In a chain: {@code scelta} or {@code duello}. */
    public String fase;
    public String scelto;

    Vista(String tipo) { this.tipo = tipo; }
}
