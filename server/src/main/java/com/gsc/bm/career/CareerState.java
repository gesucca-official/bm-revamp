package com.gsc.bm.career;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.gsc.bm.career.engine.Evento;
import com.gsc.bm.career.engine.Stato;

import java.util.List;

/**
 * CA-0f, F2: what the server answers about a career: the saved state, its revision and the events of the move. F3: and the last match of
 * the account in this career ({@code partita}, null before the first).
 */
@JsonPropertyOrder({"carriera", "versione", "impronta", "revision", "stato", "eventi", "partita"})
public final class CareerState {

    public final String carriera;
    public final int versione;
    public final String impronta;
    public final int revision;
    public final Stato stato;
    public final List<Evento> eventi;
    public final CareerMatch partita;

    CareerState(String carriera, int versione, String impronta, int revision, Stato stato, List<Evento> eventi, CareerMatch partita) {
        this.carriera = carriera;
        this.versione = versione;
        this.impronta = impronta;
        this.revision = revision;
        this.stato = stato;
        this.eventi = eventi;
        this.partita = partita;
    }
}
