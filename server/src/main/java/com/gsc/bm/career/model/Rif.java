package com.gsc.bm.career.model;

import java.util.List;

/**
 * CA-0f, F1: a fixed character ({@code personaggio}), the one written in a mark ({@code segno}) or a player's choice ({@code sceltaFra},
 * with an optional mark in front): {@code Rif} in formato.ts. Kinds are checked in the order of {@code risolvi} in motore.ts.
 */
public final class Rif {

    public final String personaggio, segno;
    public final List<String> sceltaFra;

    public Rif(String personaggio, String segno, List<String> sceltaFra) {
        this.personaggio = personaggio;
        this.segno = segno;
        this.sceltaFra = sceltaFra == null ? null : List.copyOf(sceltaFra);
    }
}
