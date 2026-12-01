package com.gsc.bm.career.engine;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.List;

import static com.gsc.bm.career.engine.Giro.lista;

/**
 * CA-0f, F1: what stays on the account between rounds ({@code Account} in motore.ts), with the same JSON shape. Immutable; a missing
 * list (a save from before P7 has no {@code finali}) reads as empty, as {@code completa} does.
 */
@JsonPropertyOrder({"esplorati", "sblocchi", "achievement", "finali", "giri"})
public final class Account {

    public final List<String> esplorati, sblocchi, achievement, finali;
    public final int giri;

    @JsonCreator
    public Account(@JsonProperty("esplorati") List<String> esplorati, @JsonProperty("sblocchi") List<String> sblocchi,
                   @JsonProperty("achievement") List<String> achievement, @JsonProperty("finali") List<String> finali,
                   @JsonProperty("giri") int giri) {
        this.esplorati = lista(esplorati);
        this.sblocchi = lista(sblocchi);
        this.achievement = lista(achievement);
        this.finali = lista(finali);
        this.giri = giri;
    }

    /** {@code nuovoAccount} in motore.ts. */
    public static Account nuovo() { return new Account(List.of(), List.of(), List.of(), List.of(), 0); }
}
