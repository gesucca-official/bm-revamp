package com.gsc.bm.career.engine;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.gsc.bm.career.model.Destinazione;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static java.util.Collections.unmodifiableMap;

/**
 * CA-0f, F1: the story of one round ({@code Giro} in motore.ts), with the same JSON shape, so a saved state reads the same in Java and
 * in TypeScript. Immutable: the engine works on a copy ({@link Lavoro}) and returns a new state. {@code scelto} is written only when
 * set (absent and null are the same, tracce/README.md); {@code catena} only inside a chain match.
 */
@JsonPropertyOrder({"numero", "nodo", "passo", "ritento", "sconfitta", "tentativi", "segni", "visti", "vinti", "persi", "prossimi", "fine",
        "finale", "scena", "nuovi", "scelto", "catena"})
public final class Giro {

    /** The scene: background, its variant and the sprites on stage (id → pose, "" = the first). */
    @JsonPropertyOrder({"sfondo", "variante", "sprite"})
    public static final class Scena {
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public final String sfondo;
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public final String variante;
        public final Map<String, String> sprite;

        @JsonCreator
        public Scena(@JsonProperty("sfondo") String sfondo, @JsonProperty("variante") String variante,
                     @JsonProperty("sprite") Map<String, String> sprite) {
            this.sfondo = sfondo;
            this.variante = variante;
            this.sprite = mappa(sprite);
        }
    }

    /** Unlocks and achievements taken in this round, for the summary (and for who is in a chain). */
    @JsonPropertyOrder({"sblocchi", "achievement"})
    public static final class Nuovi {
        public final List<String> sblocchi, achievement;

        @JsonCreator
        public Nuovi(@JsonProperty("sblocchi") List<String> sblocchi, @JsonProperty("achievement") List<String> achievement) {
            this.sblocchi = lista(sblocchi);
            this.achievement = lista(achievement);
        }
    }

    /** The chain match in progress: who already won, who plays now, and the phase ({@code scelta}, {@code battuta}, {@code duello}). */
    @JsonPropertyOrder({"vinti", "scelto", "fase"})
    public static final class Catena {
        public final List<String> vinti;
        @JsonInclude(JsonInclude.Include.ALWAYS)
        public final String scelto;
        public final String fase;

        @JsonCreator
        public Catena(@JsonProperty("vinti") List<String> vinti, @JsonProperty("scelto") String scelto, @JsonProperty("fase") String fase) {
            this.vinti = lista(vinti);
            this.scelto = scelto;
            this.fase = fase;
        }
    }

    public final int numero;
    public final String nodo;
    public final int passo;
    public final Integer ritento;
    public final boolean sconfitta;
    public final Map<String, Integer> tentativi;
    public final Map<String, String> segni;
    public final List<String> visti, vinti, persi;
    public final List<Destinazione> prossimi;
    public final String fine, finale;
    public final Scena scena;
    public final Nuovi nuovi;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public final String scelto;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public final Catena catena;

    @JsonCreator
    public Giro(@JsonProperty("numero") int numero, @JsonProperty("nodo") String nodo, @JsonProperty("passo") int passo,
                @JsonProperty("ritento") Integer ritento, @JsonProperty("sconfitta") boolean sconfitta,
                @JsonProperty("tentativi") Map<String, Integer> tentativi, @JsonProperty("segni") Map<String, String> segni,
                @JsonProperty("visti") List<String> visti, @JsonProperty("vinti") List<String> vinti, @JsonProperty("persi") List<String> persi,
                @JsonProperty("prossimi") List<Destinazione> prossimi, @JsonProperty("fine") String fine, @JsonProperty("finale") String finale,
                @JsonProperty("scena") Scena scena, @JsonProperty("nuovi") Nuovi nuovi, @JsonProperty("scelto") String scelto,
                @JsonProperty("catena") Catena catena) {
        this.numero = numero;
        this.nodo = nodo;
        this.passo = passo;
        this.ritento = ritento;
        this.sconfitta = sconfitta;
        this.tentativi = mappa(tentativi);
        this.segni = mappa(segni);
        this.visti = lista(visti);
        this.vinti = lista(vinti);
        this.persi = lista(persi);
        this.prossimi = lista(prossimi);
        this.fine = fine;
        this.finale = finale;
        this.scena = scena == null ? new Scena(null, null, null) : scena;
        this.nuovi = nuovi == null ? new Nuovi(null, null) : nuovi;
        this.scelto = scelto;
        this.catena = catena;
    }

    static <T> List<T> lista(List<T> l) { return l == null ? List.of() : List.copyOf(l); }

    static <V> Map<String, V> mappa(Map<String, V> m) { return m == null ? Map.of() : unmodifiableMap(new LinkedHashMap<>(m)); }
}
