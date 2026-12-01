package com.gsc.bm.career.model;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * CA-0f, F1: a career package (tools/carriere/src/pacchetto.ts): shape 2, format 0.2. {@code impronta} is the SHA-256 of the file as
 * read, in hex; {@code modificatori} are the resolved encounter modifiers, kept as JSON until the modifiers block reads them.
 */
public final class Pacchetto {

    public final int forma;
    public final String formato, id, impronta;
    public final int versione;
    public final JsonNode modificatori;
    public final Carriera carriera;

    public Pacchetto(int forma, String formato, String id, int versione, String impronta, JsonNode modificatori, Carriera carriera) {
        this.forma = forma;
        this.formato = formato;
        this.id = id;
        this.versione = versione;
        this.impronta = impronta;
        this.modificatori = modificatori == null ? null : modificatori.deepCopy();
        this.carriera = carriera;
    }
}
