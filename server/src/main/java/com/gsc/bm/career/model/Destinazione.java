package com.gsc.bm.career.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * CA-0f, F1: where the end of a node, an option or a defeat leads ({@code Destinazione} in formato.ts): a node ({@code nodo}, with
 * {@code da = "scelta"} for the return to the node's choice) or an end ({@code fine}, the outcome, and {@code finale}, the title of a
 * named end). The round keeps the destinations the map offers ({@code prossimi}), so the class is also part of the saved state.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class Destinazione {

    public final String nodo, da, fine, finale;

    @JsonCreator
    public Destinazione(@JsonProperty("nodo") String nodo, @JsonProperty("da") String da, @JsonProperty("fine") String fine,
                        @JsonProperty("finale") String finale) {
        this.nodo = nodo;
        this.da = da;
        this.fine = fine;
        this.finale = finale;
    }

    public static Destinazione aNodo(String nodo) { return new Destinazione(nodo, null, null, null); }

    /** {@code 'nodo' in d} in the TS engine. */
    public boolean versoNodo() { return nodo != null; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Destinazione)) return false;
        Destinazione d = (Destinazione) o;
        return Objects.equals(nodo, d.nodo) && Objects.equals(da, d.da) && Objects.equals(fine, d.fine) && Objects.equals(finale, d.finale);
    }

    @Override
    public int hashCode() { return Objects.hash(nodo, da, fine, finale); }

    @Override
    public String toString() { return nodo != null ? "→" + nodo + (da != null ? " (" + da + ")" : "") : "fine " + fine + (finale != null ? " " + finale : ""); }
}
