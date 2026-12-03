package com.gsc.bm.career;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * CA-0f, F3: a career match as the client sees it ({@code partita} in the state, docs/api.md): where in the run it was played, who played
 * and, once it ended, the outcome the server read, the player turns and the validity. The outcome fields are absent while it is in progress.
 */
@JsonPropertyOrder({"gameId", "inCorso", "giro", "nodo", "passo", "tentativo", "alleato", "mazzo", "modo", "livello", "esito", "turni",
        "valida", "motivo"})
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class CareerMatch {

    public final String gameId;
    public final boolean inCorso;
    public final int giro, passo, tentativo;
    public final String nodo, alleato, mazzo, modo, livello, esito;
    public final Integer turni;
    public final Boolean valida;
    public final String motivo;

    CareerMatch(CareerMatchRepository.Row r) {
        this.gameId = r.gameId;
        this.inCorso = r.isOpen();
        this.giro = r.run;
        this.nodo = r.node;
        this.passo = r.step;
        this.tentativo = r.attempt;
        this.alleato = r.ally;
        this.mazzo = r.deck;
        this.modo = r.mode;
        this.livello = r.level;
        this.esito = r.outcome;
        this.turni = r.playerTurns;
        this.valida = r.valid;
        this.motivo = r.validityReason;
    }
}
