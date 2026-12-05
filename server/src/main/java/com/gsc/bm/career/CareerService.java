package com.gsc.bm.career;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.JsonNode;
import com.gsc.bm.career.engine.Account;
import com.gsc.bm.career.engine.Motore;
import com.gsc.bm.career.engine.Ripresa;
import com.gsc.bm.career.engine.Stato;
import com.gsc.bm.career.model.Carriera;
import com.gsc.bm.career.model.Pacchetto;
import com.gsc.bm.repo.external.CareerProgressRecord;
import com.gsc.bm.repo.external.CareerProgressRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

/**
 * CA-0f, F2: the saved run of a career. The server is the authority: the engine decides the move and one conditional write keeps it, so a
 * request with an old revision (stale, doubled, concurrent) is a conflict and changes nothing. F3: the outcome of a match comes only from
 * {@link CareerMatches}, which reads it in the archive when the match ends; while a match is in progress no action moves the run.
 * {@link #esito} stays for the tests of the run alone: no endpoint reaches it.
 */
@Service
public class CareerService {

    /** DC12, DC17: the trial career. Hidden and refused unless {@code app.careers.prova-visible} is on. */
    static final String PROVA = "prova";
    /** CA-1m (R01 2.7, DC41 (3), DC42): the tutorial, recognized by its id like the trial career: computers at Facile, the ally on its starter. */
    public static final String TUTORIAL = "tutorial";
    /** The achievements the interface declares, not the story (DC12); they are never rewarded. */
    private static final Set<String> ACHIEVEMENT_INTERFACCIA = Set.of("al-suo-posto");
    private static final Logger LOG = LoggerFactory.getLogger(CareerService.class);

    private final CareerPackages packages;
    private final CareerProgressRepository progress;
    private final CareerMatchRepository matches;
    private final CareerCast cast;
    private final CareerFacts facts;
    private final boolean provaVisible;

    public CareerService(CareerPackages packages, CareerProgressRepository progress, CareerMatchRepository matches, CareerCast cast,
                         CareerFacts facts, @Value("${app.careers.prova-visible:false}") boolean provaVisible) {
        this.packages = packages;
        this.progress = progress;
        this.matches = matches;
        this.cast = cast;
        this.facts = facts;
        this.provaVisible = provaVisible;
    }

    /** A career of the list; F3 (DC17 (5)): whether it can be played, or why not ({@code motivo}, absent when it can). */
    @JsonPropertyOrder({"id", "titolo", "versione", "giocabile", "motivo"})
    public static final class Voce {
        public final String id, titolo;
        public final int versione;
        public final boolean giocabile;
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public final String motivo;

        Voce(Pacchetto p, String motivo) {
            this.id = p.id;
            this.titolo = p.carriera.titolo;
            this.versione = p.versione;
            this.giocabile = motivo == null;
            this.motivo = motivo;
        }
    }

    public List<Voce> list() {
        return packages.all().values().stream().filter(p -> visible(p.id)).map(p -> new Voce(p, motivo(p))).collect(Collectors.toList());
    }

    /** F3: null if the career can be played (R01 2.5), otherwise why not; CA-1m: {@code Mazzo} checked against the live starters. */
    String motivo(Pacchetto p) { return CareerPlayability.motivo(p, cast.starters(), cast.regular()); }

    /** CA-1m (R01 2.7, DC39, DC43 (4)): a career that cannot be played is not opened, does not advance and starts no match. */
    Pacchetto playable(String id) {
        Pacchetto p = offered(id);
        String motivo = motivo(p);
        if (motivo != null) throw new CareerException(CareerException.Codice.RIFIUTATA, "carriera non giocabile: " + motivo);
        return p;
    }

    /** CA-1m: whether the career is the tutorial (R01 2.7). */
    static boolean tutorial(String id) { return TUTORIAL.equals(id); }

    /** F3: the live starter of a character of the cast, if it has one. */
    java.util.Optional<String> starter(String character) { return cast.starter(character); }

    /** F3: the trial career gives no rewards and no unlocks to the account (DC12, question 4). */
    static boolean premi(String id) { return !PROVA.equals(id); }

    /** The saved run; the first time a new one, and one saved with another version of the package is carried to this one. */
    public CareerState open(String username, String id) {
        Pacchetto p = playable(id);
        Optional<CareerProgressRecord> saved = progress.find(username, id);
        if (saved.isEmpty()) {
            progress.create(record(username, p, 1, Motore.nuovoGiro(p.carriera, Account.nuovo(), null)));
            // Read again: of two first openings only one writes.
            saved = progress.find(username, id);
        }
        CareerProgressRecord r = saved.orElseThrow(() -> new IllegalStateException("career " + id + " not saved"));
        if (current(p, r)) return state(username, p, r.getRevision(), new Motore.Risultato(stato(r), List.of()));
        Ripresa ripresa = Ripresa.di(p.carriera, stato(r));
        CareerState now = write(username, p, r.getRevision(), stato(r), new Motore.Risultato(ripresa.stato, ripresa.eventi), null);
        LOG.info("Career {} of {} carried from version {} ({}) to {} ({}): {}", id, username, r.getVersion(), r.getFingerprint(),
                p.versione, p.impronta, ripresa.come);
        return now;
    }

    /** An action of the player: {@code {tipo, …}} as in the traces, without {@code vinci} and {@code perdi}. */
    public CareerState act(String username, String id, int revision, JsonNode azione) {
        // F3: while a match is in progress only its outcome moves the run (a doubled «gioca» included).
        if (matches.open(username, id).isPresent())
            throw new CareerException(CareerException.Codice.IN_PARTITA, "c'è una partita in corso: la carriera riprende alla sua fine");
        // F5: the achievement the client declares is a fact of its own kind (interfaccia), never rewarded.
        String interfaccia = azione != null && "achievement".equals(azione.path("tipo").asText()) ? azione.path("id").asText(null) : null;
        return move(username, id, revision, (c, s) -> applica(c, s, azione), interfaccia);
    }

    /** The outcome of the match on screen, as the server saw it; never from the client. */
    public CareerState esito(String username, String id, int revision, boolean vinta) {
        return move(username, id, revision, (c, s) -> vinta ? Motore.vinci(c, s) : Motore.perdi(c, s), null);
    }

    private CareerState move(String username, String id, int revision, BiFunction<Carriera, Stato, Motore.Risultato> mossa,
                             String interfaccia) {
        Pacchetto p = playable(id);
        CareerProgressRecord r = progress.find(username, id)
                .orElseThrow(() -> new CareerException(CareerException.Codice.NON_APERTA, "apri prima la carriera"));
        // A run of another version is carried over by open alone: whoever acts has not seen it.
        if (r.getRevision() != revision || !current(p, r)) throw conflict();
        Motore.Risultato fatto;
        Stato prima = stato(r);
        try {
            fatto = mossa.apply(p.carriera, prima);
        } catch (Motore.MossaRifiutata e) {
            throw new CareerException(CareerException.Codice.RIFIUTATA, e.getMessage());
        }
        return write(username, p, revision, prima, fatto, interfaccia);
    }

    /** F5: the run and the facts of its events in one transaction; a conflict writes neither. */
    private CareerState write(String username, Pacchetto p, int from, Stato prima, Motore.Risultato fatto, String interfaccia) {
        matches.inTransaction(() -> {
            if (!progress.replace(record(username, p, from + 1, fatto.stato))) throw conflict();
            facts.dopoAzione(username, p, prima, fatto, interfaccia);
            return null;
        });
        return state(username, p, from + 1, fatto);
    }

    private static Motore.Risultato applica(Carriera c, Stato s, JsonNode a) {
        if (a == null || !a.isObject()) throw richiesta("manca l'azione");
        switch (testo(a, "tipo")) {
            case "nuovoGiro": return new Motore.Risultato(Motore.nuovoGiro(c, s.account, s.giro), List.of());
            case "entra": return Motore.entra(c, s, testo(a, "nodo"));
            case "avanti": return Motore.avanti(c, s);
            case "salta": return Motore.salta(c, s);
            case "scegli": return Motore.scegli(c, s, intero(a, "indice"));
            case "scegliGiocatore": return Motore.scegliGiocatore(c, s, testo(a, "chi"));
            case "scegliCatena": return Motore.scegliCatena(c, s, testo(a, "chi"));
            case "ritenta": return Motore.ritenta(c, s);
            case "achievement": {
                String id = testo(a, "id");
                if (!ACHIEVEMENT_INTERFACCIA.contains(id)) throw new Motore.MossaRifiutata("l'achievement " + id + " non si può dichiarare");
                return Motore.ottieniAchievement(c, s, id);
            }
            default: throw richiesta("azione sconosciuta");
        }
    }

    private static String testo(JsonNode a, String campo) {
        if (!a.path(campo).isTextual()) throw richiesta("manca «" + campo + "»");
        return a.get(campo).textValue();
    }

    private static int intero(JsonNode a, String campo) {
        if (!a.path(campo).isInt()) throw richiesta("manca «" + campo + "»");
        return a.get(campo).intValue();
    }

    private static CareerException richiesta(String motivo) { return new CareerException(CareerException.Codice.RICHIESTA, motivo); }

    static CareerException conflict() {
        return new CareerException(CareerException.Codice.CONFLITTO, "la carriera è andata avanti: va riaperta");
    }

    private boolean visible(String id) { return provaVisible || !PROVA.equals(id); }

    /** A hidden career answers as one that does not exist. */
    Pacchetto offered(String id) {
        return packages.get(id).filter(p -> visible(p.id))
                .orElseThrow(() -> new CareerException(CareerException.Codice.NON_DISPONIBILE, "carriera non disponibile"));
    }

    static boolean current(Pacchetto p, CareerProgressRecord r) {
        return r.getVersion() == p.versione && r.getFingerprint().equals(p.impronta);
    }

    static Stato stato(CareerProgressRecord r) { return new Stato(r.getGiro(), r.getAccount()); }

    static CareerProgressRecord record(String username, Pacchetto p, int revision, Stato s) {
        return new CareerProgressRecord(username, p.id, p.versione, p.impronta, revision, s.account, s.giro);
    }

    CareerState state(String username, Pacchetto p, int revision, Motore.Risultato r) {
        return new CareerState(p.id, p.versione, p.impronta, revision, r.stato, r.eventi,
                matches.last(username, p.id).map(CareerMatch::new).orElse(null));
    }
}
