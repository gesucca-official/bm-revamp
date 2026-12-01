package com.gsc.bm.career.engine;

import com.gsc.bm.career.model.Destinazione;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * CA-0f, F1: the mutable copy the engine works on, as {@code structuredClone} in motore.ts: made from a {@link Stato}, changed by one
 * move, then frozen into a new {@link Stato}. The state received is never touched.
 */
final class Lavoro {

    // giro
    int numero;
    String nodo;
    int passo;
    Integer ritento;
    boolean sconfitta;
    final Map<String, Integer> tentativi;
    final Map<String, String> segni;
    final List<String> visti, vinti, persi;
    List<Destinazione> prossimi;
    String fine, finale;
    String sfondo, variante;
    Map<String, String> sprite;
    final List<String> nuoviSblocchi, nuoviAchievement;
    String scelto;
    /** null: no chain in the state (absent in the JSON). */
    CatenaM catena;
    // account
    final List<String> esplorati, sblocchi, achievement, finali;
    int giri;

    static final class CatenaM {
        final List<String> vinti;
        String scelto, fase;

        CatenaM(List<String> vinti, String scelto, String fase) {
            this.vinti = new ArrayList<>(vinti);
            this.scelto = scelto;
            this.fase = fase;
        }

        /** {@code nuovaCatena} in motore.ts. */
        static CatenaM nuova() { return new CatenaM(List.of(), null, "scelta"); }
    }

    Lavoro(Stato s) {
        Giro g = s.giro;
        numero = g.numero;
        nodo = g.nodo;
        passo = g.passo;
        ritento = g.ritento;
        sconfitta = g.sconfitta;
        tentativi = new LinkedHashMap<>(g.tentativi);
        segni = new LinkedHashMap<>(g.segni);
        visti = new ArrayList<>(g.visti);
        vinti = new ArrayList<>(g.vinti);
        persi = new ArrayList<>(g.persi);
        prossimi = new ArrayList<>(g.prossimi);
        fine = g.fine;
        finale = g.finale;
        sfondo = g.scena.sfondo;
        variante = g.scena.variante;
        sprite = new LinkedHashMap<>(g.scena.sprite);
        nuoviSblocchi = new ArrayList<>(g.nuovi.sblocchi);
        nuoviAchievement = new ArrayList<>(g.nuovi.achievement);
        scelto = g.scelto;
        catena = g.catena == null ? null : new CatenaM(g.catena.vinti, g.catena.scelto, g.catena.fase);
        Account a = s.account;
        esplorati = new ArrayList<>(a.esplorati);
        sblocchi = new ArrayList<>(a.sblocchi);
        achievement = new ArrayList<>(a.achievement);
        finali = new ArrayList<>(a.finali);
        giri = a.giri;
    }

    Stato stato() {
        Giro g = new Giro(numero, nodo, passo, ritento, sconfitta, tentativi, segni, visti, vinti, persi, prossimi, fine, finale,
                new Giro.Scena(sfondo, variante, sprite), new Giro.Nuovi(nuoviSblocchi, nuoviAchievement), scelto,
                catena == null ? null : new Giro.Catena(catena.vinti, catena.scelto, catena.fase));
        return new Stato(g, new Account(esplorati, sblocchi, achievement, finali, giri));
    }

    /** {@code aggiungi} in motore.ts: adds once. */
    static void aggiungi(List<String> l, String x) {
        if (!l.contains(x)) l.add(x);
    }
}
