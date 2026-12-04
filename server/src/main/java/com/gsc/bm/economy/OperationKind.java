package com.gsc.bm.economy;

import java.util.Locale;

/**
 * EC-1a (EC-1p §2): the kinds of operation of ECO001_OPERATIONS. The id is {@code T_KIND} and the prefix of the origin, the key written once
 * per account. EC-1a writes only {@link #STARTER}; the others are the keys of the proposal, for EC-1b and EC-2.
 */
public enum OperationKind {
    /** {@code starter:<starter>}: one key for the endowment and the unlock of a starter; the first origin wins. */
    STARTER,
    PARTITA, RIPETIZIONE, GIORNALIERA, SETTIMANALE, FATTO, SCELTA, SET_COMPLETO, ACQUISTO, APERTURA, JOLLY, VENDITA, MAZZO_PROVA;

    /** {@code T_KIND}: the name in lower case, with a hyphen for an underscore ({@code set-completo}). */
    public String id() { return name().toLowerCase(Locale.ROOT).replace('_', '-'); }

    /** The origin of an operation of this kind: the id, then the parts, separated by colons. */
    public String origin(String... parts) {
        if (parts.length == 0) throw new IllegalArgumentException("An origin needs at least one part");
        return id() + ":" + String.join(":", parts);
    }
}
