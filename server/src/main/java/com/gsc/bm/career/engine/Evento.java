package com.gsc.bm.career.engine;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

/**
 * CA-0f, F1: an event of a move ({@code Evento} in motore.ts): {@code scossa}, {@code sfarfallio} (variante), {@code suono},
 * {@code esce} (sprite, posa), {@code sblocco}, {@code achievement}, {@code ramo}, {@code tappa} (format 0.3). Only the fields of its kind are written.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"tipo", "variante", "suono", "sprite", "posa", "sblocco", "achievement", "tappa"})
public final class Evento {

    public final String tipo, variante, suono, sprite, posa, sblocco, achievement, tappa;

    @JsonCreator
    public Evento(@JsonProperty("tipo") String tipo, @JsonProperty("variante") String variante, @JsonProperty("suono") String suono,
                  @JsonProperty("sprite") String sprite, @JsonProperty("posa") String posa, @JsonProperty("sblocco") String sblocco,
                  @JsonProperty("achievement") String achievement, @JsonProperty("tappa") String tappa) {
        this.tipo = tipo;
        this.variante = variante;
        this.suono = suono;
        this.sprite = sprite;
        this.posa = posa;
        this.sblocco = sblocco;
        this.achievement = achievement;
        this.tappa = tappa;
    }

    /** The kinds before format 0.3, without a milestone. */
    public Evento(String tipo, String variante, String suono, String sprite, String posa, String sblocco, String achievement) {
        this(tipo, variante, suono, sprite, posa, sblocco, achievement, null);
    }

    static Evento scossa() { return new Evento("scossa", null, null, null, null, null, null); }

    static Evento sfarfallio(String variante) { return new Evento("sfarfallio", variante, null, null, null, null, null); }

    static Evento suono(String suono) { return new Evento("suono", null, suono, null, null, null, null); }

    static Evento esce(String sprite, String posa) { return new Evento("esce", null, null, sprite, posa, null, null); }

    static Evento sblocco(String id) { return new Evento("sblocco", null, null, null, null, id, null); }

    static Evento achievement(String id) { return new Evento("achievement", null, null, null, null, null, id); }

    static Evento ramo() { return new Evento("ramo", null, null, null, null, null, null); }

    static Evento tappa(String id) { return new Evento("tappa", null, null, null, null, null, null, id); }
}
