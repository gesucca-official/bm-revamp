package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.career.engine.Motore;
import com.gsc.bm.career.engine.Stato;
import com.gsc.bm.career.engine.Vista;
import com.gsc.bm.career.model.Pacchetto;
import com.gsc.bm.model.game.Game;
import com.gsc.bm.model.game.Player;
import com.gsc.bm.model.game.bot.BotPolicy;
import com.gsc.bm.model.game.bot.ComLevel;
import com.gsc.bm.repo.external.CareerProgressRecord;
import com.gsc.bm.repo.external.CareerProgressRepository;
import com.gsc.bm.repo.external.MatchEventRepository;
import com.gsc.bm.service.account.InvalidDeckException;
import com.gsc.bm.service.factories.GameFactoryService;
import com.gsc.bm.service.factories.ValueNotFoundException;
import com.gsc.bm.service.session.GameSessionService;
import com.gsc.bm.service.session.MatchArchiveService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.UnaryOperator;

/**
 * CA-0f, F3 (DC12, E12): the real matches of the careers.
 * <p>
 * <b>Start.</b> «Gioca» on the {@code partita} screen (or a duel of a chain) of the saved run creates a match: the player plays the
 * character the engine resolves, with its starter or a saved deck of the account for that character (R01 2.5); every opponent is a
 * computer with its own starter, at Normale (DC12 q3). CA-1m (R01 2.7, R08a 2.7): in the tutorial the computers are at Facile and the ally
 * plays its starter only; a seat named by a {@code Mazzo} modifier plays the regular deck of its list ({@link CareerDecks}). One
 * transaction raises the revision and writes the CAR002 row, before the match
 * writes its first event; from then on no action moves the run until the match ends.
 * <p>
 * <b>End.</b> When the OUTCOME of the match is in SQLite the archive tells this service, which reads the events of the match and writes,
 * once, the outcome, the player turns and the validity, and moves the run (vinci or perdi) in the same transaction. A match closed by a
 * restart gives no outcome: the row is closed as {@code riavvio}, the run stays at the match and no attempt is counted. At start, after the
 * archive closed the interrupted matches, every open row is settled; a periodic sweep catches a missed notification.
 */
@Service
public class CareerMatches {

    private static final Logger LOG = LoggerFactory.getLogger(CareerMatches.class);
    /** DC12 q3, DC41 (3): the level of every career match, Facile in the tutorial (R01 2.7). */
    static ComLevel livello(String career) { return CareerService.tutorial(career) ? ComLevel.FACILE : ComLevel.NORMALE; }
    /** T_DECK of a match played with a saved deck: this prefix and the deck id; otherwise the id of the starter. */
    static final String MAZZO_SALVATO = "salvato:";

    private final CareerService careers;
    private final CareerFacts facts;
    private final CareerPackages packages;
    private final CareerProgressRepository progress;
    private final CareerMatchRepository matches;
    private final GameFactoryService games;
    private final GameSessionService sessions;
    private final MatchArchiveService archive;
    private final MatchEventRepository events;
    private final ObjectMapper mapper;
    private final ExecutorService settling = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "career-outcomes");
        t.setDaemon(true);
        return t;
    });
    private SimpMessagingTemplate transport;

    public CareerMatches(CareerService careers, CareerFacts facts, CareerPackages packages, CareerProgressRepository progress,
                         CareerMatchRepository matches, GameFactoryService games, GameSessionService sessions, MatchArchiveService archive,
                         MatchEventRepository events, ObjectMapper mapper) {
        this.careers = careers;
        this.facts = facts;
        this.packages = packages;
        this.progress = progress;
        this.matches = matches;
        this.games = games;
        this.sessions = sessions;
        this.archive = archive;
        this.events = events;
        this.mapper = mapper;
    }

    /** The new state of a settled career goes to its player on {@code /user/queue/career/state}, if there is a broker. */
    @Autowired(required = false)
    public void transport(SimpMessagingTemplate transport) { this.transport = transport; }

    private com.gsc.bm.service.session.QueueService queues;

    /** QI-3a (QI-R22): the quick queues, left by the player when a career match starts. */
    @Autowired(required = false)
    public void queues(com.gsc.bm.service.session.QueueService queues) { this.queues = queues; }

    /** After the archive closed the interrupted matches (it is built first): every open row is settled, and the archive tells the next. */
    @PostConstruct
    public void start() {
        archive.onDurableOutcome(gameId -> settling.execute(() -> settle(gameId, false)));
        for (CareerMatchRepository.Row r : matches.allOpen()) settle(r.gameId, true);
    }

    @PreDestroy
    public void stop() { settling.shutdownNow(); }

    /** A notification the archive could not deliver (a failed write retried later) is caught here. */
    @Scheduled(fixedDelayString = "${app.careers.sweep-ms:5000}")
    public void sweep() {
        for (CareerMatchRepository.Row r : matches.allOpen()) settle(r.gameId, false);
    }

    /** What the screen asks to play: who plays for the player, against whom, with which modifiers. */
    private static final class Incontro {
        final String alleato, partita;
        final List<String> avversari, modificatori;

        Incontro(String alleato, List<String> avversari, List<String> modificatori, String partita) {
            this.alleato = alleato;
            this.avversari = avversari;
            this.modificatori = modificatori == null ? List.of() : modificatori;
            this.partita = partita;
        }
    }

    /** As the engine resolves it (segno, «a scelta», «gli altri fra», chain): {@link Motore#vista}. */
    private static Incontro incontro(Vista v) {
        if ("partita".equals(v.tipo)) {
            if (v.giocatore == null) throw rifiutata("prima si sceglie chi gioca");
            return new Incontro(v.giocatore, v.avversari, v.partita.modificatori, v.partita.id);
        }
        if ("catena".equals(v.tipo)) {
            if (!"duello".equals(v.fase) || v.scelto == null) throw rifiutata("prima si sceglie chi gioca");
            return new Incontro(v.scelto, List.of(v.avversario), v.catena.modificatori, v.catena.id);
        }
        throw rifiutata("nessuna partita da giocare qui");
    }

    /**
     * «Gioca»: {@code {tipo: "gioca", mazzo?}}, with the revision read. Answers the state with the match in progress ({@code partita}); the
     * match is then played on the channels of the matches (docs/api.md).
     */
    public CareerState play(String username, String id, int revision, JsonNode azione) {
        Pacchetto p = careers.playable(id);
        JsonNode mazzo = azione == null ? null : azione.get("mazzo");
        if (mazzo != null && !mazzo.isNull() && !(mazzo.isTextual() && !mazzo.textValue().isBlank()))
            throw new CareerException(CareerException.Codice.RICHIESTA, "«mazzo» è l'id di un mazzo salvato");
        String deckId = mazzo == null || mazzo.isNull() ? null : mazzo.textValue();
        if (deckId != null && CareerService.tutorial(id)) throw rifiutata("nel tutorial l'alleato gioca solo lo starter (R01)");
        CareerProgressRecord r = progress.find(username, id)
                .orElseThrow(() -> new CareerException(CareerException.Codice.NON_APERTA, "apri prima la carriera"));
        if (matches.open(username, id).isPresent()) throw inPartita();
        if (r.getRevision() != revision || !CareerService.current(p, r)) throw CareerService.conflict();
        Stato s = CareerService.stato(r);
        Incontro i = incontro(Motore.vista(p.carriera, s));
        List<String> nonApplicati = new ArrayList<>();
        for (String m : i.modificatori) {
            String primitiva = CareerDecks.primitiva(p, m);
            // CA-1m2 (DC44 (1)): Bersagli only for the tutorial computers; elsewhere, as every primitive but Mazzo, not applied.
            if (!CareerDecks.MAZZO.equals(primitiva) && !(CareerBersagli.BERSAGLI.equals(primitiva) && CareerService.tutorial(id))) nonApplicati.add(m);
        }
        if (!nonApplicati.isEmpty()) throw rifiutata("modificatori di incontro non ancora applicati: " + String.join(", ", nonApplicati));
        String allyDeck = starter(i.alleato);
        List<String> decks = new ArrayList<>();
        for (String a : i.avversari) decks.add(starter(a));
        Map<Integer, List<String>> regular;
        try {
            regular = CareerDecks.mazzi(p, i.modificatori, i.alleato, i.avversari, this::starter);
        } catch (IllegalStateException e) {
            throw rifiutata("Mazzo non applicabile: " + e.getMessage());
        }
        Map<Integer, UnaryOperator<BotPolicy>> bersagli;
        try {
            bersagli = CareerBersagli.politiche(p, i.modificatori, i.alleato, i.avversari);
        } catch (IllegalStateException e) {
            throw rifiutata("Bersagli non applicabile: " + e.getMessage());
        }
        // R08a 2.7: a seat with a Mazzo plays the starter so shortened, never a saved deck.
        if (deckId != null && regular.containsKey(0)) throw rifiutata("con il modificatore Mazzo l'alleato gioca lo starter (R08a)");
        ComLevel livello = livello(id);
        try {
            sessions.checkAvailable(username);
        } catch (IllegalArgumentException e) {
            throw rifiutata("prima si chiude la partita in corso");
        }
        Game game;
        try {
            game = games.craftCareerGame(username, allyDeck, deckId, decks, livello, regular, bersagli);
        } catch (InvalidDeckException e) {
            throw rifiutata("mazzo non conforme a R02: " + e.getMessage());
        } catch (ValueNotFoundException e) {
            throw rifiutata("mazzo non disponibile");
        } catch (IllegalArgumentException e) {
            throw rifiutata(e.getMessage());
        }
        List<Map<String, Object>> avversari = new ArrayList<>();
        List<Player> seats = new ArrayList<>(game.getPlayers().values());
        for (int k = 0; k < i.avversari.size(); k++) {
            Map<String, Object> a = new LinkedHashMap<>();
            a.put("personaggio", i.avversari.get(k));
            a.put("starter", decks.get(k));
            a.put("playerId", seats.get(k + 1).getPlayerId());
            avversari.add(a);
        }
        String deck = deckId == null ? allyDeck : MAZZO_SALVATO + deckId;
        int attempt = matches.attempts(username, id, s.giro.numero, s.giro.nodo, s.giro.passo) + 1;
        CareerMatchRepository.Row row = CareerMatchRepository.Row.open(game.getGameId(), username, id, p.versione, s.giro.numero, s.giro.nodo,
                s.giro.passo, attempt, i.alleato, deck, CareerMatchRepository.json(mapper, avversari), game.getType(), livello.name(),
                CareerMatchRepository.json(mapper, i.modificatori), Instant.now().toString(), CareerService.premi(id));
        try {
            matches.inTransaction(() -> {
                if (!progress.replace(CareerService.record(username, p, revision + 1, s))) throw CareerService.conflict();
                matches.insert(row);
                return null;
            });
        } catch (DataAccessException e) {
            if (matches.open(username, id).isPresent()) throw inPartita(); // another «gioca» of the same account won the race
            throw e;
        }
        Map<String, Object> context = new LinkedHashMap<>();
        context.put("carriera", p.id);
        context.put("versione", p.versione);
        context.put("impronta", p.impronta);
        context.put("giro", s.giro.numero);
        context.put("nodo", s.giro.nodo);
        context.put("passo", s.giro.passo);
        context.put("partita", i.partita);
        context.put("tentativo", attempt);
        context.put("alleato", i.alleato);
        context.put("mazzo", deck);
        context.put("avversari", avversari);
        context.put("livello", livello.name());
        context.put("modificatori", i.modificatori);
        context.put("premi", row.rewards);
        archive.careerContext(game.getGameId(), context);
        try {
            sessions.newGame(game);
        } catch (RuntimeException e) {
            archive.forgetCareerContext(game.getGameId());
            matches.deleteOpen(game.getGameId());
            LOG.warn("Career {} of {}: match {} not started", id, username, game.getGameId(), e);
            throw rifiutata("partita non avviata: " + e.getMessage());
        }
        // QI-3a (QI-R22): the player leaves the quick queues, as the 1vCom do; otherwise the next full queue fails on a busy player
        if (queues != null) queues.leaveAllQueues(new com.gsc.bm.service.session.model.QueuedPlayer(username, true));
        LOG.info("Career {} of {}: match {} started, run {} node {} step {} attempt {}, {} with {} against {}", id, username,
                game.getGameId(), s.giro.numero, s.giro.nodo, s.giro.passo, attempt, game.getType(), deck, decks);
        return careers.state(username, p, revision + 1, new Motore.Risultato(s, List.of()));
    }

    private String starter(String character) {
        return careers.starter(character).orElseThrow(() -> rifiutata(character + " non ha uno starter nel set"));
    }

    /**
     * Settles the match {@code gameId} if its row is open and its OUTCOME is durable. At {@code startup} nothing is still playing: a match
     * without OUTCOME (never started, or not archived before the stop) is closed as a restart. Idempotent: a closed row is never written again.
     */
    synchronized void settle(String gameId, boolean startup) {
        try {
            CareerMatchRepository.Row row = matches.find(gameId).orElse(null);
            if (row == null || !row.isOpen()) return;
            List<JsonNode> read = new ArrayList<>();
            for (MatchEventRepository.Entry e : events.read(gameId)) read.add(mapper.readTree(e.getJson()));
            JsonNode last = read.isEmpty() ? null : read.get(read.size() - 1);
            boolean terminal = last != null && "OUTCOME".equals(last.path("kind").asText());
            if (!terminal && !startup) return;
            String esito = terminal ? CareerOutcome.esito(last.path("data"), row.username) : CareerOutcome.RIAVVIO;
            String fine = terminal ? last.path("recordedAt").asText() : Instant.now().toString();
            int turni = CareerOutcome.turni(read, row.username);
            String nonValida = CareerOutcome.RIAVVIO.equals(esito) ? CareerOutcome.RIAVVIO_SERVER
                    : CareerOutcome.nonValida(turni, ComLevel.valueOf(row.level), CareerService.tutorial(row.career), esito);
            CareerState now = matches.inTransaction(() -> {
                if (!matches.close(gameId, fine, esito, turni, nonValida == null, nonValida == null ? CareerOutcome.VALIDA : nonValida)) return null;
                Boolean vinta = CareerOutcome.vinta(esito);
                return vinta == null ? null : advance(row, vinta);
            });
            LOG.info("Career {} of {}: match {} ended, {}, {} player turns, {}", row.career, row.username, gameId, esito, turni,
                    nonValida == null ? CareerOutcome.VALIDA : "not valid: " + nonValida);
            if (now != null && transport != null) {
                try { transport.convertAndSendToUser(row.username, "/queue/career/state", now); }
                catch (RuntimeException e) { LOG.warn("Career {} of {}: state not sent", row.career, row.username, e); }
            }
        } catch (IOException | RuntimeException e) {
            LOG.error("Career match {} not settled; retried by the next sweep", gameId, e);
        }
    }

    /**
     * The run takes the outcome only where the match was started: same version, run, node and step. Elsewhere (it cannot happen while
     * actions are refused during the match) the outcome stays on the row and the run is not touched.
     */
    private CareerState advance(CareerMatchRepository.Row row, boolean vinta) {
        Pacchetto p = packages.get(row.career).orElse(null);
        CareerProgressRecord r = progress.find(row.username, row.career).orElse(null);
        if (p == null || r == null || !CareerService.current(p, r) || p.versione != row.version || r.getGiro().numero != row.run
                || !row.node.equals(r.getGiro().nodo) || r.getGiro().passo != row.step) {
            LOG.warn("Career {} of {}: match {} not at the saved run any more; outcome kept, run unchanged", row.career, row.username, row.gameId);
            return null;
        }
        Stato s = CareerService.stato(r);
        Motore.Risultato fatto;
        try {
            fatto = vinta ? Motore.vinci(p.carriera, s) : Motore.perdi(p.carriera, s);
        } catch (Motore.MossaRifiutata e) {
            LOG.warn("Career {} of {}: outcome of match {} refused by the engine ({}); run unchanged", row.career, row.username, row.gameId,
                    e.getMessage());
            return null;
        }
        if (!progress.replace(CareerService.record(row.username, p, r.getRevision() + 1, fatto.stato)))
            throw new IllegalStateException("career run changed while settling " + row.gameId);
        // F5: the facts of the match, in the same transaction as the outcome and the run; the row is read again, closed.
        facts.dopoPartita(matches.find(row.gameId).orElseThrow(), p, s, fatto);
        return careers.state(row.username, p, r.getRevision() + 1, fatto);
    }

    private static CareerException rifiutata(String motivo) { return new CareerException(CareerException.Codice.RIFIUTATA, motivo); }

    private static CareerException inPartita() {
        return new CareerException(CareerException.Codice.IN_PARTITA, "c'è una partita in corso: la carriera riprende alla sua fine");
    }
}
