package com.gsc.bm.career;

/** CA-0f, F2: a request on a career that the service refuses; the saved state is unchanged. */
public final class CareerException extends RuntimeException {

    /** The codes of docs/api.md, section «Carriere». */
    public enum Codice {
        NON_DISPONIBILE("non-disponibile"), NON_APERTA("non-aperta"), CONFLITTO("conflitto"), RICHIESTA("richiesta"), RIFIUTATA("rifiutata"),
        /** CA-0f, F3: the career has a match in progress; only its outcome moves the run. */
        IN_PARTITA("in-partita");

        public final String codice;

        Codice(String codice) { this.codice = codice; }
    }

    public final Codice codice;

    public CareerException(Codice codice, String motivo) {
        super(motivo);
        this.codice = codice;
    }
}
