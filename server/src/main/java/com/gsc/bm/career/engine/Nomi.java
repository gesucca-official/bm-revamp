package com.gsc.bm.career.engine;

import com.gsc.bm.career.model.Destinazione;

import java.text.Normalizer;
import java.util.Locale;

/** CA-0f, F1: the ids made from names (tools/carriere/src/nomi.ts). */
public final class Nomi {

    private Nomi() {}

    /** {@code slug}: no accents, lower case, apostrophes as spaces, every run of other characters as one dash, no dash at the ends. */
    public static String slug(String s) {
        String t = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("[̀-ͯ]", "").toLowerCase(Locale.ROOT);
        return t.replaceAll("['’]", " ").replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    /** {@code idFinale}: the slug of the end's title, or the outcome for an end without a title. */
    public static String idFinale(Destinazione d) {
        return d.finale != null && !d.finale.isEmpty() ? slug(d.finale) : d.fine;
    }
}
