package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.career.engine.Motore;
import com.gsc.bm.career.model.Nodo;
import com.gsc.bm.career.model.Carriera;
import com.gsc.bm.career.engine.Vista;
import com.gsc.bm.conf.db.ApplicationDatabase;
import com.gsc.bm.model.Resource;
import com.gsc.bm.model.game.Game;
import com.gsc.bm.model.game.Move;
import com.gsc.bm.model.game.Player;
import com.gsc.bm.model.game.bot.BotPlayer;
import com.gsc.bm.model.game.bot.BotPolicy;
import com.gsc.bm.model.game.bot.BotView;
import com.gsc.bm.model.game.bot.ComLevel;
import com.gsc.bm.model.game.bot.LegalMove;
import com.gsc.bm.repo.external.CareerProgressRepository;
import com.gsc.bm.repo.external.GameLogRepository;
import com.gsc.bm.repo.external.MatchEventRepository;
import com.gsc.bm.repo.external.UserDecksRecord;
import com.gsc.bm.repo.external.UserDecksRepository;
import com.gsc.bm.repo.internal.CardKeywordsRecord;
import com.gsc.bm.repo.internal.CardKeywordsRepository;
import com.gsc.bm.bozza.BozzaDraft;
import com.gsc.bm.service.catalog.LiveSet;
import com.gsc.bm.service.factories.CardFactoryServiceImpl;
import com.gsc.bm.service.factories.CharacterFactoryServiceImpl;
import com.gsc.bm.service.factories.GameFactoryServiceImpl;
import com.gsc.bm.service.factories.PlayerFactoryServiceImpl;
import com.gsc.bm.service.session.ConnectionsService;
import com.gsc.bm.service.session.GameLoggingServiceImpl;
import com.gsc.bm.service.session.GameSessionServiceImpl;
import com.gsc.bm.service.session.MatchArchiveService;
import com.gsc.bm.service.session.MatchVersions;
import com.gsc.bm.service.view.ViewExtractorService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.env.MockEnvironment;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import static com.gsc.bm.career.CareerTestSupport.json;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * CA-0f, F3 (DC12, E12): real career matches on a real SQLite file, with the real session, archive and factories: «Gioca» creates the
 * match, the server reads its outcome and moves the run, a restart gives no outcome and counts no attempt, CAR002 is written once.
 */
class CareerMatchesTest {

    private static final String ALICE = "alice";
    private static LiveSet live;
    private final ObjectMapper mapper = new ObjectMapper();

    @TempDir Path directory;
    private Path file;

    @BeforeAll
    static void set() throws Exception { live = new LiveSet(); }

    @BeforeEach
    void database() {
        file = directory.resolve("application.sqlite");
        JdbcTemplate jdbc = new JdbcTemplate(ApplicationDatabase.open(file));
        for (String user : List.of(ALICE, "bob")) jdbc.update("INSERT INTO USR001_CREDENTIALS VALUES (?,NULL,'synthetic-hash','USER')", user);
    }

    /** One server: its own connection, archive (closing what a stop left open), sessions, factories and career services. */
    private final class Server {
        final JdbcTemplate jdbc = new JdbcTemplate(ApplicationDatabase.open(file));
        final MatchEventRepository events = new MatchEventRepository(jdbc);
        final MatchArchiveService archive = new MatchArchiveService(events, mapper, new MatchVersions());
        final GameSessionServiceImpl sessions;
        final PlayerFactoryServiceImpl players;
        final CareerMatchRepository rows = new CareerMatchRepository(jdbc);
        final CareerService careers;
        final CareerFacts facts;
        final CareerMatches matches;
        final CareerPackages packages;

        Server() { this(new CareerPackages()); }

        /** CA-1m: a server offering {@code packages} (a package with {@code Mazzo}, for instance). */
        Server(CareerPackages packages) {
            this.packages = packages;
            archive.finalizeInterruptedMatches();
            sessions = new GameSessionServiceImpl(mock(ConnectionsService.class),
                    new GameLoggingServiceImpl(mock(Environment.class), mock(GameLogRepository.class), archive), mock(ViewExtractorService.class));
            CardKeywordsRepository keywords = mock(CardKeywordsRepository.class);
            CardKeywordsRecord keyword = mock(CardKeywordsRecord.class);
            when(keyword.getHtml()).thenReturn("keyword");
            when(keywords.findById(anyString())).thenReturn(Optional.of(keyword));
            players = new PlayerFactoryServiceImpl(live, new CharacterFactoryServiceImpl(live, mock(ViewExtractorService.class)),
                    new UserDecksRepository(jdbc, mapper), new CardFactoryServiceImpl(live, keywords));
            sessions.computers(players);
            GameFactoryServiceImpl games = new GameFactoryServiceImpl(new MockEnvironment(), players,
                    new StaticListableBeanFactory().getBeanProvider(BozzaDraft.class));
            CareerProgressRepository progress = new CareerProgressRepository(jdbc, mapper);
            facts = new CareerFacts(new CareerFactRepository(jdbc), rows, CareerTestSupport.cast(), mapper);
            careers = new CareerService(packages, progress, rows, CareerTestSupport.cast(), facts, true);
            matches = new CareerMatches(careers, facts, packages, progress, rows, games, sessions, archive, events, mapper);
            matches.start();
        }

        CareerState act(int revision, String singleQuoted) { return careers.act(ALICE, "prova", revision, json(singleQuoted)); }

        CareerState play(int revision, String deck) {
            return matches.play(ALICE, "prova", revision, json(deck == null ? "{'tipo':'gioca'}" : "{'tipo':'gioca','mazzo':'" + deck + "'}"));
        }

        Vista vista() {
            CareerState s = careers.open(ALICE, "prova");
            return Motore.vista(new CareerPackages().get("prova").orElseThrow().carriera, s.stato);
        }

        int revision() { return careers.open(ALICE, "prova").revision; }

        /** Until the row of the match is closed: the archive tells the career on its own thread. */
        CareerMatchRepository.Row settled(String gameId) throws InterruptedException {
            for (int i = 0; i < 200; i++) {
                CareerMatchRepository.Row r = rows.find(gameId).orElseThrow();
                if (!r.isOpen()) return r;
                Thread.sleep(25);
            }
            fail("match " + gameId + " not settled");
            return null;
        }

        /** The human plays as a Normale would, on a copy of the match, until it ends or for {@code rounds} rounds. */
        void playHuman(String gameId, int rounds) {
            BotPolicy policy = players.policies().policyFor(ComLevel.NORMALE,
                    sessions.snapshotGame(gameId).getPlayers().get(ALICE).getCharacter().getBindingName());
            Random random = new Random(11);
            for (int i = 0; i < rounds; i++) {
                Game snapshot = sessions.snapshotGame(gameId);
                if (snapshot.isOver() || snapshot.isEliminated(ALICE)) return;
                BotView view = BotView.of(snapshot, ALICE);
                List<LegalMove> legal = view.legalMoves();
                assertFalse(legal.isEmpty(), "the last resort is always playable");
                sessions.submitMoveToGame(move(policy.choose(view, legal, random), gameId), () -> { });
            }
        }
    }

    private static Move move(LegalMove l, String gameId) {
        Map<Move.AdditionalAction, String> choices = new java.util.EnumMap<>(Move.AdditionalAction.class);
        if (l.getDiscard() != null) choices.put(Move.AdditionalAction.DISCARD_ONE, l.getDiscard());
        if (l.getItem() != null) choices.put(Move.AdditionalAction.TARGET_ITEM, l.getItem());
        Move m = new Move(l.getCard().getName(), ALICE, l.getTargetId(), gameId, choices);
        if (l.getSearch() != null) m.setSearchChoice(l.getSearch());
        return m;
    }

    /** From a new run to the screen of partita-1 (Mara against Spazienzio): the trial career's first node, «con Mara», node B. */
    private int toFirstMatch(Server s) {
        CareerState st = s.careers.open(ALICE, "prova");
        int revision = st.revision;
        List<String> nodes = new ArrayList<>(List.of("nodo-a", "nodo-b"));
        for (int i = 0; i < 40; i++) {
            Vista v = s.vista();
            if ("partita".equals(v.tipo)) return revision;
            if ("mappa".equals(v.tipo)) revision = s.act(revision, "{'tipo':'entra','nodo':'" + nodes.remove(0) + "'}").revision;
            else if ("scelta".equals(v.tipo)) revision = s.act(revision, "{'tipo':'scegli','indice':0}").revision;
            else revision = s.act(revision, "{'tipo':'avanti'}").revision;
        }
        throw new AssertionError("partita-1 not reached");
    }

    private static String gameId(CareerState s) { return s.partita.gameId; }

    private List<JsonNode> events(Server s, String gameId) throws Exception {
        List<JsonNode> out = new ArrayList<>();
        for (MatchEventRepository.Entry e : s.events.read(gameId)) out.add(mapper.readTree(e.getJson()));
        return out;
    }

    @Test
    void playCreatesARealMatchAndTheServerReadsItsOutcome() throws Exception {
        Server s = new Server();
        int revision = toFirstMatch(s);
        assertEquals("partita-1", s.vista().partita.id);

        // Attempt 1: «Gioca», then the human leaves at once: a forfeit, no player turn, not valid; the run goes to the defeat.
        CareerState started = s.play(revision, null);
        assertEquals(revision + 1, started.revision);
        CareerMatch m = started.partita;
        assertTrue(m.inCorso);
        assertEquals(List.of(1, "nodo-b", 1, "mara", "starter-mara", "career1vCom", "NORMALE"),
                List.of(m.tentativo, m.nodo, m.giro, m.alleato, m.mazzo, m.modo, m.livello));
        assertNull(m.esito);
        Game game = s.sessions.getGame(m.gameId);
        assertEquals("career1vCom", game.getType());
        List<Player> seats = new ArrayList<>(game.getPlayers().values());
        assertEquals(ALICE, seats.get(0).getPlayerId());
        assertEquals(live.set().characterOf("starter-mara"), seats.get(0).getCharacter().getBindingName());
        BotPlayer com = (BotPlayer) seats.get(1);
        assertEquals(ComLevel.NORMALE, com.level());
        assertEquals(live.set().characterOf("starter-spazienzio"), com.getCharacter().getBindingName());
        // The row exists before the first event, which is the INITIAL with the career and the computer at Normale.
        JsonNode initial = events(s, m.gameId).get(0);
        assertEquals("INITIAL", initial.path("kind").asText());
        JsonNode configuration = initial.path("data").path("configuration");
        assertEquals("career1vCom/careerFfa engine events; no UI telemetry", configuration.path("scope").asText());
        JsonNode career = configuration.path("career");
        assertEquals("prova", career.path("carriera").asText());
        assertEquals("partita-1", career.path("partita").asText());
        assertEquals(1, career.path("tentativo").asInt());
        assertFalse(career.path("premi").asBoolean());
        assertEquals("spazienzio", career.path("avversari").get(0).path("personaggio").asText());
        assertEquals(com.getPlayerId(), career.path("avversari").get(0).path("playerId").asText());
        assertEquals("NORMALE", configuration.path("computers").get(0).path("level").asText());
        assertEquals("career1vCom", s.jdbc.queryForObject("SELECT T_MODE FROM LOG004_MATCH_REGISTRY WHERE C_GAME_ID=?", String.class, m.gameId));
        // During the match no action moves the run, and no second match starts.
        int during = started.revision;
        assertEquals(CareerException.Codice.IN_PARTITA,
                assertThrows(CareerException.class, () -> s.act(during, "{'tipo':'avanti'}")).codice);
        assertEquals(CareerException.Codice.IN_PARTITA, assertThrows(CareerException.class, () -> s.play(during, null)).codice);

        s.sessions.leaveGame(m.gameId, ALICE);
        CareerMatchRepository.Row first = s.settled(m.gameId);
        assertEquals(List.of("forfait", 0, false, "meno di 3 turni del giocatore"),
                List.of(first.outcome, first.playerTurns, first.valid, first.validityReason));
        assertFalse(first.rewards);
        assertEquals("sconfitta", s.vista().tipo);
        CareerState after = s.careers.open(ALICE, "prova");
        assertEquals(during + 1, after.revision);
        assertEquals("forfait", after.partita.esito);
        assertFalse(after.partita.inCorso);

        // Retry: the retry line, then the match again; attempt 2, a new match.
        revision = s.act(after.revision, "{'tipo':'ritenta'}").revision;
        while (!"partita".equals(s.vista().tipo)) revision = s.act(revision, "{'tipo':'avanti'}").revision;
        CareerState second = s.play(revision, null);
        assertEquals(2, second.partita.tentativo);
        assertFalse(m.gameId.equals(second.partita.gameId));

        // Played to the end: the outcome, the player turns and the validity are those of its events; the run takes the right side.
        s.playHuman(gameId(second), 400);
        CareerMatchRepository.Row played = s.settled(gameId(second));
        // As the client does after the outcome: the player leaves the ended match, and only then can play the next.
        s.sessions.leaveGame(gameId(second), ALICE);
        List<JsonNode> ev = events(s, gameId(second));
        JsonNode outcome = ev.get(ev.size() - 1);
        assertEquals("OUTCOME", outcome.path("kind").asText());
        assertEquals(CareerOutcome.esito(outcome.path("data"), ALICE), played.outcome);
        assertEquals(outcome.path("recordedAt").asText(), played.endedAt);
        assertEquals(CareerOutcome.turni(ev, ALICE), played.playerTurns.intValue());
        assertEquals(played.playerTurns >= 3, played.valid);
        assertEquals(played.valid ? "valida" : "meno di 3 turni del giocatore", played.validityReason);
        assertTrue(List.of("vittoria", "sconfitta", "pareggio").contains(played.outcome), played.outcome);
        Vista next = s.vista();
        if ("vittoria".equals(played.outcome)) {
            assertFalse("partita".equals(next.tipo) && "partita-1".equals(next.partita.id), "the win moved the run past partita-1");
            assertTrue(s.careers.open(ALICE, "prova").stato.giro.vinti.contains("nodo-b"));
        } else assertEquals("sconfitta", next.tipo);
    }

    @Test
    void aRestartGivesNoOutcomeAndCountsNoAttempt() throws Exception {
        Server before = new Server();
        int revision = toFirstMatch(before);
        CareerState started = before.play(revision, null);
        String id = gameId(started);
        before.playHuman(id, 1);
        assertTrue(before.rows.find(id).orElseThrow().isOpen());

        // The server stops mid-match: a new one on the same file closes the match as a restart (R06) and the career reads it.
        Server after = new Server();
        CareerMatchRepository.Row closed = after.rows.find(id).orElseThrow();
        assertEquals(List.of("riavvio", false, "riavvio server"), List.of(closed.outcome, closed.valid, closed.validityReason));
        assertNotNull(closed.endedAt);
        CareerState now = after.careers.open(ALICE, "prova");
        assertEquals(started.revision, now.revision, "the run is not moved");
        assertEquals("partita", after.vista().tipo);
        assertEquals("riavvio", now.partita.esito);
        // The next match of the same step is attempt 1 again: the interrupted one is not counted.
        CareerState again = after.play(now.revision, null);
        assertEquals(1, again.partita.tentativo);
        after.sessions.leaveGame(gameId(again), ALICE);
        assertEquals("forfait", after.settled(gameId(again)).outcome);
        assertEquals(1, after.rows.attempts(ALICE, "prova", 1, "nodo-b", started.stato.giro.passo));

        // Attempt 2: the computer is one hit from the end and the human plays to kill it: a win in one turn, not valid, and the story goes on.
        int r = after.act(after.revision(), "{'tipo':'ritenta'}").revision;
        while (!"partita".equals(after.vista().tipo)) r = after.act(r, "{'tipo':'avanti'}").revision;
        CareerState won = after.play(r, null);
        assertEquals(2, won.partita.tentativo);
        for (Player p : after.sessions.getGame(gameId(won)).getPlayers().values())
            if (p instanceof BotPlayer) p.getResources().put(Resource.HEALTH, 1);
        after.playHuman(gameId(won), 5);
        CareerMatchRepository.Row one = after.settled(gameId(won));
        assertEquals(List.of("vittoria", 1, false, "meno di 3 turni del giocatore"),
                List.of(one.outcome, one.playerTurns, one.valid, one.validityReason), "a computer at 1 health against a Normale's choice");
        assertEquals(r + 2, after.revision(), "«gioca» and the outcome");
        assertTrue(after.careers.open(ALICE, "prova").stato.giro.vinti.contains("nodo-b"));
        assertFalse("partita".equals(after.vista().tipo) && "partita-1".equals(after.vista().partita.id));

        // A row written but never started (stopped between the row and the first event) is closed as a restart too.
        after.rows.insert(CareerMatchRepository.Row.open("never", ALICE, "tutorial", 1, 1, "n", 0, 1, "mara", "starter-mara", "[]",
                "career1vCom", "NORMALE", "[]", "2026-12-03T00:00:00Z", true));
        Server third = new Server();
        assertEquals("riavvio", third.rows.find("never").orElseThrow().outcome);
    }

    @Test
    void theDatabaseWritesTheOutcomeOnceAndKeepsTheRest() {
        Server s = new Server();
        CareerMatchRepository.Row open = CareerMatchRepository.Row.open("g1", ALICE, "prova", 1, 1, "nodo-b", 5, 1, "mara", "starter-mara", "[]",
                "career1vCom", "NORMALE", "[]", "2026-12-03T00:00:00Z", false);
        s.rows.insert(open);
        // One open match per account and career.
        assertThrows(RuntimeException.class, () -> s.rows.insert(CareerMatchRepository.Row.open("g2", ALICE, "prova", 1, 1, "nodo-b", 5, 2,
                "mara", "starter-mara", "[]", "career1vCom", "NORMALE", "[]", "2026-12-03T00:00:01Z", false)));
        // The identity of a row never changes, open or closed.
        assertThrows(RuntimeException.class, () -> s.jdbc.update("UPDATE CAR002_MATCHES SET N_ATTEMPT=9 WHERE C_GAME_ID='g1'"));
        // The outcome is whole: no half writes, no unknown outcome, a restart is never valid.
        assertThrows(RuntimeException.class, () -> s.jdbc.update("UPDATE CAR002_MATCHES SET T_OUTCOME='vittoria' WHERE C_GAME_ID='g1'"));
        assertThrows(RuntimeException.class, () -> s.rows.close("g1", "2026-12-03T00:01:00Z", "trionfo", 3, true, "valida"));
        assertThrows(RuntimeException.class, () -> s.rows.close("g1", "2026-12-03T00:01:00Z", "riavvio", 0, true, "valida"));
        assertTrue(s.rows.close("g1", "2026-12-03T00:01:00Z", "vittoria", 4, true, "valida"));
        // Once: the service sees nothing written, the database refuses a direct write and a delete.
        assertFalse(s.rows.close("g1", "2026-12-03T00:02:00Z", "sconfitta", 4, true, "valida"));
        assertThrows(RuntimeException.class, () -> s.jdbc.update("UPDATE CAR002_MATCHES SET T_OUTCOME='sconfitta' WHERE C_GAME_ID='g1'"));
        assertThrows(RuntimeException.class, () -> s.jdbc.update("DELETE FROM CAR002_MATCHES WHERE C_GAME_ID='g1'"));
        assertEquals("vittoria", s.rows.find("g1").orElseThrow().outcome);
        // A row is never written already closed.
        assertThrows(RuntimeException.class, () -> s.jdbc.update("INSERT INTO CAR002_MATCHES(C_GAME_ID,C_USERNAME,C_CAREER,N_VERSION,N_RUN," +
                "C_NODE,N_STEP,N_ATTEMPT,C_ALLY,T_DECK,J_OPPONENTS,T_MODE,T_LEVEL,J_MODIFIERS,T_STARTED_AT,N_REWARDS,T_OUTCOME,T_ENDED_AT," +
                "N_PLAYER_TURNS,N_VALID,T_VALIDITY_REASON) VALUES ('g3','alice','tutorial',1,1,'n',0,1,'mara','starter-mara','[]'," +
                "'career1vCom','NORMALE','[]','x',1,'vittoria','y',3,1,'valida')"));
        // With the first closed, a new open match of the same career is accepted.
        s.rows.insert(CareerMatchRepository.Row.open("g2", ALICE, "prova", 1, 1, "nodo-b", 5, 2, "mara", "starter-mara", "[]", "career1vCom",
                "NORMALE", "[]", "2026-12-03T00:03:00Z", false));
        assertTrue(s.rows.find("g2").orElseThrow().isOpen());
    }

    private void save(Server s, String deckId, String starter) {
        new UserDecksRepository(s.jdbc, mapper).save(new UserDecksRecord(ALICE, deckId, new UserDecksRecord.UserStoredDeck(
                live.set().characterOf(starter), live.set().basicOf(starter), live.set().lastResortOf(starter),
                live.set().boundOf(starter), live.set().regularOf(starter))));
    }

    @Test
    void whatIsRefusedChangesNothingAndASavedDeckOfTheCharacterPlays() throws Exception {
        Server s = new Server();
        // The main career cannot be played yet, and says why.
        CareerException principale = assertThrows(CareerException.class, () -> s.matches.play(ALICE, "principale", 1, json("{'tipo':'gioca'}")));
        assertEquals(CareerException.Codice.RIFIUTATA, principale.codice);
        assertTrue(principale.getMessage().contains("personaggi senza starter nel set: duccio, sergio"), principale.getMessage());
        // Not opened; not on a match screen; a stale revision; a deck that is not a string.
        assertEquals(CareerException.Codice.NON_APERTA, assertThrows(CareerException.class, () -> s.play(1, null)).codice);
        CareerState opened = s.careers.open(ALICE, "prova");
        assertEquals(CareerException.Codice.RIFIUTATA, assertThrows(CareerException.class, () -> s.play(opened.revision, null)).codice);
        int revision = toFirstMatch(s);
        assertEquals(CareerException.Codice.CONFLITTO, assertThrows(CareerException.class, () -> s.play(revision - 1, null)).codice);
        assertEquals(CareerException.Codice.RICHIESTA, assertThrows(CareerException.class,
                () -> s.matches.play(ALICE, "prova", revision, json("{'tipo':'gioca','mazzo':3}"))).codice);
        // A saved deck of another character, or one that does not exist.
        save(s, "spaz", "starter-spazienzio");
        assertEquals(CareerException.Codice.RIFIUTATA, assertThrows(CareerException.class, () -> s.play(revision, "spaz")).codice);
        assertEquals(CareerException.Codice.RIFIUTATA, assertThrows(CareerException.class, () -> s.play(revision, "nessuno")).codice);
        assertEquals(0, s.jdbc.queryForObject("SELECT COUNT(*) FROM CAR002_MATCHES", Integer.class));
        assertEquals(revision, s.revision());
        // A saved deck of Mara, conforming to R02: the match is hers, T_DECK says it.
        save(s, "mia", "starter-mara");
        CareerState started = s.play(revision, "mia");
        assertEquals("salvato:mia", started.partita.mazzo);
        assertEquals("salvato:mia", s.rows.find(gameId(started)).orElseThrow().deck);
        // Another account plays its own career, not alice's match.
        assertEquals(CareerException.Codice.NON_APERTA, assertThrows(CareerException.class,
                () -> s.matches.play("bob", "prova", 1, json("{'tipo':'gioca'}"))).codice);
        s.sessions.leaveGame(gameId(started), ALICE);
        assertEquals("forfait", s.settled(gameId(started)).outcome);
    }

    /** From a new run of {@code career} to its first match screen, entering the first node the map accepts. */
    private int toMatch(Server s, String career) {
        int revision = s.careers.open(ALICE, career).revision;
        Carriera c = s.packages.get(career).orElseThrow().carriera;
        for (int i = 0; i < 200; i++) {
            Vista v = Motore.vista(c, s.careers.open(ALICE, career).stato);
            if ("partita".equals(v.tipo)) return revision;
            String action = "scelta".equals(v.tipo) ? "{'tipo':'scegli','indice':0}" : "{'tipo':'avanti'}";
            if ("mappa".equals(v.tipo)) {
                for (Nodo n : c.nodi)
                    try {
                        revision = s.careers.act(ALICE, career, revision, json("{'tipo':'entra','nodo':'" + n.id + "'}")).revision;
                        break;
                    } catch (CareerException refused) { /* not reachable now */ }
                continue;
            }
            revision = s.careers.act(ALICE, career, revision, json(action)).revision;
        }
        throw new AssertionError("no match screen in " + career);
    }

    /** CA-1m (R01 and R03 2.7, DC41 (3)): in the tutorial the computers are Facili, fixed, and the ally plays only the starter. */
    @Test
    void theTutorialPlaysItsComputersAtFacileAndRefusesASavedDeck() throws Exception {
        Server s = new Server();
        int revision = toMatch(s, "tutorial");
        for (String starter : live.starters()) save(s, "mia-" + starter, starter);
        for (String starter : live.starters()) {
            CareerException refused = assertThrows(CareerException.class,
                    () -> s.matches.play(ALICE, "tutorial", revision, json("{'tipo':'gioca','mazzo':'mia-" + starter + "'}")));
            assertEquals(CareerException.Codice.RIFIUTATA, refused.codice);
            assertTrue(refused.getMessage().contains("nel tutorial l'alleato gioca solo lo starter (R01)"), refused.getMessage());
        }
        assertEquals(0, s.jdbc.queryForObject("SELECT COUNT(*) FROM CAR002_MATCHES", Integer.class));
        assertEquals(revision, s.careers.open(ALICE, "tutorial").revision);

        CareerMatch m = s.matches.play(ALICE, "tutorial", revision, json("{'tipo':'gioca'}")).partita;
        assertEquals(List.of(CareerTestSupport.cast().starters().get(m.alleato), "FACILE"), List.of(m.mazzo, m.livello));
        assertEquals("FACILE", s.rows.find(m.gameId).orElseThrow().level);
        Game game = s.sessions.getGame(m.gameId);
        for (Player seat : game.getPlayers().values())
            if (!ALICE.equals(seat.getPlayerId())) assertEquals(ComLevel.FACILE, ((BotPlayer) seat).level());
        JsonNode computers = events(s, m.gameId).get(0).path("data").path("configuration").path("computers");
        assertTrue(computers.size() >= 1);
        for (JsonNode com : computers) assertEquals("FACILE", com.path("level").asText());
        // A tutorial match that is not a victory is not valid (R06a 2.7): the exception is the victory alone.
        s.sessions.leaveGame(m.gameId, ALICE);
        CareerMatchRepository.Row row = s.settled(m.gameId);
        assertEquals(List.of("forfait", false, "livello sotto Normale"), List.of(row.outcome, row.valid, row.validityReason));
    }

    /**
     * CA-1m (R08a 2.7): «gioca» on a match with {@code Mazzo} gives the seat it names its starter cut to the list (basic, bound and last
     * resort of the starter), the other seats their whole starter; with {@code Mazzo} on the player, a saved deck is refused.
     */
    @Test
    void aMazzoGivesItsSeatTheListAndTheOthersTheirStarter() throws Exception {
        Server s = new Server(CareerPackages.da(Map.of("tutorial.json", CareerTestSupport.bytes(CareerTestSupport.tutorialConMazzo()))));
        int revision = toMatch(s, "tutorial");
        CareerMatch m = s.matches.play(ALICE, "tutorial", revision, json("{'tipo':'gioca'}")).partita;
        assertEquals(List.of("mara", "starter-mara", "FACILE"), List.of(m.alleato, m.mazzo, m.livello));
        List<Player> seats = new ArrayList<>(s.sessions.getGame(m.gameId).getPlayers().values());
        // partita-1: «Il kebab prima di tutto», chi spazienzio: Spazienzio has the 10 cards of m1, Mara her whole starter.
        Player mara = seats.get(0), spazienzio = seats.get(1);
        List<String> kebab = new ArrayList<>();
        s.packages.get("tutorial").orElseThrow().modificatori.get("m1").path("liste").path("starter-spazienzio").fields()
                .forEachRemaining(e -> { for (int i = 0; i < e.getValue().intValue(); i++) kebab.add(e.getKey()); });
        assertEquals(10, kebab.size());
        assertEquals(sorted(kebab), sorted(spazienzio.getInitialDeckDrawOrder()));
        assertEquals(live.set().lastResortOf("starter-spazienzio"), spazienzio.getLastResortCard().getBindingName());
        List<String> special = new ArrayList<>(List.of(live.set().basicOf("starter-spazienzio")));
        special.addAll(live.set().boundOf("starter-spazienzio"));
        assertEquals(special, spazienzio.getInitialSpecialCards());
        assertEquals(ComLevel.FACILE, ((BotPlayer) spazienzio).level());
        assertEquals(sorted(live.set().regularOf("starter-mara")), sorted(mara.getInitialDeckDrawOrder()));
        s.sessions.leaveGame(m.gameId, ALICE);
        s.settled(m.gameId);
    }

    /**
     * CA-1m2 (R08a, DC44 (1)): «gioca» on a tutorial FFA with {@code Bersagli} gives the computers of {@code chi} the wrapped policy, still at
     * Facile, and the archive records it; the player is never wrapped. (The first tutorial match is turned into an FFA for the test.)
     */
    @Test
    void bersagliInTheTutorialFfaWrapsItsComputers() throws Exception {
        com.fasterxml.jackson.databind.node.ObjectNode t = CareerBersagliTest.tutorial("tutorial",
                CareerBersagliTest.bersagli("['computer']", "['computer']"), "partita-1");
        for (JsonNode n : t.get("carriera").get("nodi"))
            for (JsonNode st : n.get("passi"))
                if ("partita-1".equals(st.path("id").asText())) {
                    ((com.fasterxml.jackson.databind.node.ObjectNode) st).put("modo", "ffa");
                    ((com.fasterxml.jackson.databind.node.ArrayNode) st.get("avversari")).add(json("{'personaggio':'piera'}"));
                }
        Server s = new Server(CareerPackages.da(Map.of("tutorial.json", CareerTestSupport.bytes(t))));
        int revision = toMatch(s, "tutorial");
        CareerMatch m = s.matches.play(ALICE, "tutorial", revision, json("{'tipo':'gioca'}")).partita;
        Game game = s.sessions.getGame(m.gameId);
        assertEquals("careerFfa", game.getType());
        List<Player> seats = new ArrayList<>(game.getPlayers().values());
        assertFalse(seats.get(0) instanceof BotPlayer);
        for (Player com : seats.subList(1, 3)) {
            assertEquals("BersagliPolicy", ((BotPlayer) com).policyName());
            assertEquals(ComLevel.FACILE, ((BotPlayer) com).level());
        }
        JsonNode initial = events(s, m.gameId).get(0).path("data");
        for (JsonNode com : initial.path("configuration").path("computers"))
            assertEquals(List.of("FACILE", "BersagliPolicy"), List.of(com.path("level").asText(), com.path("policy").asText()));
        s.sessions.leaveGame(m.gameId, ALICE);
        s.settled(m.gameId);
    }

    private static List<String> sorted(List<String> l) {
        List<String> out = new ArrayList<>(l);
        java.util.Collections.sort(out);
        return out;
    }

    /** QI-3a (QI-R22): «gioca» takes the player out of the quick queues, as the 1vCom do; otherwise the next full queue fails. */
    @Test
    void aCareerMatchTakesThePlayerOutOfTheQuickQueues() throws Exception {
        Server s = new Server();
        com.gsc.bm.service.session.QueueServiceImpl queues = new com.gsc.bm.service.session.QueueServiceImpl(mock(ConnectionsService.class));
        s.matches.queues(queues);
        com.gsc.bm.service.session.model.QueuedPlayer alice = new com.gsc.bm.service.session.model.QueuedPlayer(ALICE, true);
        com.gsc.bm.service.session.model.QueuedPlayer bob = new com.gsc.bm.service.session.model.QueuedPlayer("bob", true);
        queues.joinQueue(alice, com.gsc.bm.service.session.QueueService.GameQueue.Q_FFA);
        queues.joinQueue(bob, com.gsc.bm.service.session.QueueService.GameQueue.Q_FFA);
        int revision = toFirstMatch(s);
        CareerState started = s.play(revision, null);
        assertEquals(List.of(bob), queues.getUsersInQueue(com.gsc.bm.service.session.QueueService.GameQueue.Q_FFA));
        s.sessions.leaveGame(gameId(started), ALICE);
        assertEquals("forfait", s.settled(gameId(started)).outcome);
    }
}
