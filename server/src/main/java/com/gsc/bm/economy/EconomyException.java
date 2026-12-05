package com.gsc.bm.economy;

/** EC-1b: a request of the economy refused, with a code and a reason for the player (the API of EC-1c answers {@code {errore:{codice, motivo}}}). */
public class EconomyException extends RuntimeException {

    public enum Code {
        /** The account has no offer with that key. */
        OFFERTA_ASSENTE,
        /** The card is not one of the three offered. */
        CARTA_NON_OFFERTA,
        /** The offer was already chosen with another card: a choice never changes. */
        SCELTA_DIVERSA
    }

    public final Code code;

    public EconomyException(Code code, String reason) {
        super(reason);
        this.code = code;
    }
}
