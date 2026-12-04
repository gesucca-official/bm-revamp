package com.gsc.bm.career.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static java.util.Collections.unmodifiableMap;

/**
 * CA-0f, F1: a step of a node ({@code Passo} in formato.ts). One subclass per kind of step; {@link #tipo} is the JSON {@code tipo}.
 * The engine reads only what decides the round: the text to show stays in the package, which the client reads by itself.
 */
public abstract class Passo {

    public final String tipo;

    private Passo(String tipo) { this.tipo = tipo; }

    /** Battuta, narrazione, messaggio: the steps that are shown and that «avanti» passes. {@code se}: shown only if it holds. */
    public static final class Testo extends Passo {
        public final String chi;
        public final Condizione se;

        public Testo(String tipo, String chi, Condizione se) {
            super(tipo);
            this.chi = chi;
            this.se = se;
        }
    }

    /** An author's note: it does nothing. */
    public static final class Regia extends Passo {
        public Regia() { super("regia"); }
    }

    public static final class Sfondo extends Passo {
        public final String sfondo, variante;

        public Sfondo(String sfondo, String variante) {
            super("sfondo");
            this.sfondo = sfondo;
            this.variante = variante;
        }
    }

    public static final class Sprite extends Passo {
        public final String sprite, posa, azione;

        public Sprite(String sprite, String posa, String azione) {
            super("sprite");
            this.sprite = sprite;
            this.posa = posa;
            this.azione = azione;
        }
    }

    public static final class Effetto extends Passo {
        public final String effetto, variante;

        public Effetto(String effetto, String variante) {
            super("effetto");
            this.effetto = effetto;
            this.variante = variante;
        }
    }

    public static final class Suono extends Passo {
        public final String suono;

        public Suono(String suono) {
            super("suono");
            this.suono = suono;
        }
    }

    public static final class Segno extends Passo {
        public final String segno, valore;
        public final Condizione se;

        public Segno(String segno, String valore, Condizione se) {
            super("segno");
            this.segno = segno;
            this.valore = valore;
            this.se = se;
        }
    }

    public static final class Sblocco extends Passo {
        public final String sblocco;
        public final Condizione se;

        public Sblocco(String sblocco, Condizione se) {
            super("sblocco");
            this.sblocco = sblocco;
            this.se = se;
        }
    }

    public static final class Achievement extends Passo {
        public final String achievement;

        public Achievement(String achievement) {
            super("achievement");
            this.achievement = achievement;
        }
    }

    /** Format 0.3 (F7): a milestone of the account; the engine announces it every time it passes, the server keeps it once. */
    public static final class Tappa extends Passo {
        public final String tappa;

        public Tappa(String tappa) {
            super("tappa");
            this.tappa = tappa;
        }
    }

    /**
     * A match. {@code avversari} is a list of references or, with {@code altriFra} set, everybody at the table but the player.
     * {@code sconfitta}: null, the player retries; set, the defeat opens a branch. {@code carta} (format 0.3): the rarity of the card of the
     * node ({@code comune}, {@code non-comune}, {@code rara}), null if the node offers none.
     */
    public static final class Partita extends Passo {
        public final String id, modo;
        public final Rif giocatore;
        public final List<Rif> avversari;
        public final List<String> altriFra, modificatori;
        public final List<Testo> ritento;
        public final Destinazione sconfitta;
        public final String carta;

        public Partita(String id, String modo, Rif giocatore, List<Rif> avversari, List<String> altriFra, List<String> modificatori,
                       List<Testo> ritento, Destinazione sconfitta, String carta) {
            super("partita");
            this.id = id;
            this.modo = modo;
            this.giocatore = giocatore;
            this.avversari = avversari == null ? null : List.copyOf(avversari);
            this.altriFra = altriFra == null ? null : List.copyOf(altriFra);
            this.modificatori = modificatori == null ? null : List.copyOf(modificatori);
            this.ritento = ritento == null ? null : List.copyOf(ritento);
            this.sconfitta = sconfitta;
            this.carta = carta;
        }
    }

    /** Who may play in a chain: {@code sblocco} is the starter to have taken in this round (null: always in the chain). */
    public static final class GiocatoreCatena {
        public final String personaggio, sblocco;
        public final Testo prima;

        public GiocatoreCatena(String personaggio, String sblocco, Testo prima) {
            this.personaggio = personaggio;
            this.sblocco = sblocco;
            this.prima = prima;
        }
    }

    /** A chain match: every player in the chain duels the same opponent; the first defeat ends it. {@code carta}: as for a match. */
    public static final class Catena extends Passo {
        public final String id;
        public final Rif avversario;
        public final List<GiocatoreCatena> giocatori;
        public final List<String> modificatori;
        public final Destinazione sconfitta;
        public final String carta;

        public Catena(String id, Rif avversario, List<GiocatoreCatena> giocatori, List<String> modificatori, Destinazione sconfitta,
                      String carta) {
            super("catena");
            this.id = id;
            this.avversario = avversario;
            this.giocatori = List.copyOf(giocatori);
            this.modificatori = modificatori == null ? null : List.copyOf(modificatori);
            this.sconfitta = sconfitta;
            this.carta = carta;
        }
    }

    public static final class Opzione {
        public final String etichetta, chi;
        public final Condizione se;
        public final Map<String, String> segni;
        public final List<String> sblocchi;
        public final Destinazione verso;

        public Opzione(String etichetta, String chi, Condizione se, Map<String, String> segni, List<String> sblocchi, Destinazione verso) {
            this.etichetta = etichetta;
            this.chi = chi;
            this.se = se;
            this.segni = segni == null ? null : unmodifiableMap(new LinkedHashMap<>(segni));
            this.sblocchi = sblocchi == null ? null : List.copyOf(sblocchi);
            this.verso = verso;
        }
    }

    public static final class Scelta extends Passo {
        public final String modo;
        public final boolean facoltativa;
        public final List<Opzione> opzioni;

        public Scelta(String modo, boolean facoltativa, List<Opzione> opzioni) {
            super("scelta");
            this.modo = modo;
            this.facoltativa = facoltativa;
            this.opzioni = List.copyOf(opzioni);
        }
    }
}
