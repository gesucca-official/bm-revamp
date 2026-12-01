package com.gsc.bm.career.engine;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/** CA-0f, F1: the state of a career for an account ({@code Stato} in motore.ts): the round and the account. */
@JsonPropertyOrder({"giro", "account"})
public final class Stato {

    public final Giro giro;
    public final Account account;

    @JsonCreator
    public Stato(@JsonProperty("giro") Giro giro, @JsonProperty("account") Account account) {
        if (giro == null || account == null) throw new IllegalArgumentException("stato senza giro o account");
        this.giro = giro;
        this.account = account;
    }
}
