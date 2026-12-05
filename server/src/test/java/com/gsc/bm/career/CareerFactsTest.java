package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gsc.bm.career.CareerFactRepository.Fact;
import com.gsc.bm.career.engine.Evento;
import com.gsc.bm.career.engine.Motore;
import com.gsc.bm.career.engine.Stato;
import com.gsc.bm.career.engine.Vista;
import com.gsc.bm.career.model.Pacchetto;
import com.gsc.bm.conf.db.ApplicationDatabase;
import com.gsc.bm.repo.external.CareerProgressRepository;
import com.gsc.bm.repo.external.MatchEventRepository;
import com.gsc.bm.service.factories.GameFactoryService;
import com.gsc.bm.service.session.GameSessionService;
import com.gsc.bm.service.session.MatchArchiveService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.gsc.bm.career.CareerTestSupport.JSON;
import static com.gsc.bm.career.CareerTestSupport.bytes;
import static com.gsc.bm.career.CareerTestSupport.json;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

/**
 * CA-0f, F5 (DC27, DC28): the facts of the careers on a real SQLite file. The outcome of a match goes through the real settling
 * ({@link CareerMatches#settle}) on archive events written by the test, so the facts are written in the transaction of the outcome and
 * of the run. Careers: «fatti» (the trial career with rewards, [Carta] at matches 1 and 3, the milestone superboss after the unlock and the
 * unlock pvp in node G), «bis» (the same under another id), «catena» (a chain of two duels, lost → node «b» → the chain again) and the
 * trial career, which gives no facts.
 */
class CareerFactsTest {

    private static final String ALICE = "alice";
    private static final Path PROVA = Path.of("..", "tools", "carriere", "pacchetti", "prova.json");

    /** Node «a»: a chain of Mara and Spazienzio against Piera, card «non comune»; a defeat leads to «b», which leads back to «a». */
    private static final String CATENA = "{'pacchetto':2,'formato':'1.0','id':'catena','versione':1,'impronte':{},'modificatori':{},'carriera':"
            + "{'formato':'1.0','id':'catena','titolo':'Catena','fonte':'-','inizio':'a','obbligatori':[],'achievement':[],'nodi':["
            + "{'id':'a','etichetta':'A','titolo':'A','riga':1,'uscita':{'verso':{'fine':'completata'}},'passi':["
            + " {'tipo':'catena','id':'partita-a','riga':2,'avversario':{'personaggio':'piera'},'sconfitta':{'nodo':'b'},'carta':'non-comune',"
            + "  'giocatori':[{'personaggio':'mara'},{'personaggio':'spazienzio'}]}]},"
            + "{'id':'b','etichetta':'B','titolo':'B','riga':3,'uscita':{'verso':{'nodo':'a'}},'passi':[]}]}}";

    @TempDir Path directory;
    private JdbcTemplate jdbc;
    private CareerMatchRepository rows;
    private CareerFactRepository factRows;
    private CareerFacts facts;
    private CareerService careers;
    private CareerMatches matches;
    private MatchEventRepository events;
    private CareerPackages packages;
    private int games;

    @BeforeEach
    void server() throws Exception {
        jdbc = new JdbcTemplate(ApplicationDatabase.open(directory.resolve("application.sqlite")));
        for (String user : List.of(ALICE, "bob")) jdbc.update("INSERT INTO USR001_CREDENTIALS VALUES (?,NULL,'synthetic-hash','USER')", user);
        Map<String, byte[]> files = new LinkedHashMap<>();
        files.put("bis.json", bytes(fatti("bis")));
        files.put("catena.json", bytes(json(CATENA)));
        files.put("fatti.json", bytes(fatti("fatti")));
        files.put("prova.json", Files.readAllBytes(PROVA));
        files.put("tutorial.json", bytes(fatti("tutorial")));
        packages = CareerPackages.da(files);
        assertEquals(List.of("bis", "catena", "fatti", "prova", "tutorial"), new ArrayList<>(packages.all().keySet()));
        rows = new CareerMatchRepository(jdbc);
        factRows = new CareerFactRepository(jdbc);
        facts = new CareerFacts(factRows, rows, CareerTestSupport.cast(), JSON);
        CareerProgressRepository progress = new CareerProgressRepository(jdbc, JSON);
        careers = new CareerService(packages, progress, rows, CareerTestSupport.cast(), facts, true);
        events = new MatchEventRepository(jdbc);
        matches = new CareerMatches(careers, facts, packages, progress, rows, mock(GameFactoryService.class), mock(GameSessionService.class),
                mock(MatchArchiveService.class), events, JSON);
    }

    /** The trial career with another id, cards at matches 1 (rara) and 3 (comune), superboss after starter-piera, the unlock pvp in G. */
    private static JsonNode fatti(String id) throws Exception {
        ObjectNode p = (ObjectNode) JSON.readTree(Files.readAllBytes(PROVA));
        p.put("id", id);
        ObjectNode c = (ObjectNode) p.get("carriera");
        c.put("id", id);
        ArrayNode nodi = (ArrayNode) c.get("nodi");
        ((ObjectNode) passo(nodi, "nodo-b", "partita")).put("carta", "rara");
        ((ObjectNode) passo(nodi, "nodo-d", "partita")).put("carta", "comune");
        ArrayNode d = (ArrayNode) nodo(nodi, "nodo-d").get("passi");
        for (int i = 0; i < d.size(); i++)
            if ("sblocco".equals(d.get(i).path("tipo").asText())) { d.insert(i + 1, json("{'tipo':'tappa','tappa':'superboss','riga':0}")); break; }
        ((ArrayNode) nodo(nodi, "nodo-g").get("passi")).insert(0, json("{'tipo':'sblocco','sblocco':'pvp','riga':0}"));
        return p;
    }

    private static JsonNode nodo(ArrayNode nodi, String id) {
        for (JsonNode n : nodi) if (id.equals(n.path("id").asText())) return n;
        throw new IllegalArgumentException(id);
    }

    private static JsonNode passo(ArrayNode nodi, String id, String tipo) {
        for (JsonNode p : nodo(nodi, id).get("passi")) if (tipo.equals(p.path("tipo").asText())) return p;
        throw new IllegalArgumentException(id + " " + tipo);
    }

    // --- the bench: the saved run, moved by actions and by settled matches

    private Pacchetto p(String career) { return packages.get(career).orElseThrow(); }

    private CareerState open(String career) { return careers.open(ALICE, career); }

    private Vista vista(String career) { return Motore.vista(p(career).carriera, open(career).stato); }

    private CareerState act(String career, String singleQuoted) { return careers.act(ALICE, career, open(career).revision, json(singleQuoted)); }

    /** Moves the run (first options, first map destination) to the next match to play or to the end. */
    private Vista toMatch(String career) {
        for (int i = 0; i < 200; i++) {
            Vista v = vista(career);
            if ("fine".equals(v.tipo)) return v;
            if ("partita".equals(v.tipo) && v.giocatore != null) return v;
            if ("catena".equals(v.tipo) && "duello".equals(v.fase)) return v;
            if ("partita".equals(v.tipo)) act(career, "{'tipo':'scegliGiocatore','chi':'" + v.aScelta.get(0) + "'}");
            else if ("catena".equals(v.tipo))
                act(career, "{'tipo':'scegliCatena','chi':'" + v.giocatori.stream().filter(g -> !g.vinto).findFirst().orElseThrow().chi + "'}");
            else if ("mappa".equals(v.tipo)) act(career, "{'tipo':'entra','nodo':'" + open(career).stato.giro.prossimi.get(0).nodo + "'}");
            else if ("scelta".equals(v.tipo)) act(career, "{'tipo':'scegli','indice':" + v.opzioni.get(0).indice + "}");
            else if ("sconfitta".equals(v.tipo)) act(career, "{'tipo':'ritenta'}");
            else act(career, "{'tipo':'avanti'}");
        }
        throw new AssertionError("no match reached in " + career);
    }

    private void newRun(String career) {
        if (!"fine".equals(toMatch(career).tipo)) throw new AssertionError("the run is not at its end");
        act(career, "{'tipo':'nuovoGiro'}");
    }

    /**
     * Plays the match on screen as the server would see it: the CAR002 row (as «Gioca» writes it), then the archive events of the match
     * ({@code turni} player turns, then the OUTCOME at {@code fine}; {@code esito} null: no OUTCOME, a restart), then the real settling.
     */
    private String gioca(String career, String esito, int turni, Instant fine) { return gioca(career, esito, turni, fine, "NORMALE"); }

    /** As {@link #gioca(String, String, int, Instant)}, with the computers at {@code livello} (the tutorial's: FACILE, R01 2.7). */
    private String gioca(String career, String esito, int turni, Instant fine, String livello) {
        Vista v = toMatch(career);
        Stato s = open(career).stato;
        String gameId = "g" + (++games);
        String ally = "partita".equals(v.tipo) ? v.giocatore : v.scelto;
        rows.insert(CareerMatchRepository.Row.open(gameId, ALICE, career, p(career).versione, s.giro.numero, s.giro.nodo, s.giro.passo,
                games, ally, "starter-mara", "[]", "career1vCom", livello, "[]", fine.minusSeconds(1200).toString(), CareerService.premi(career)));
        List<String> json = new ArrayList<>();
        json.add("{\"kind\":\"INITIAL\",\"recordedAt\":\"" + fine.minusSeconds(1200) + "\",\"data\":{}}");
        for (int t = 0; t < turni; t++) {
            json.add("{\"kind\":\"MOVE_ACCEPTED\",\"recordedAt\":\"" + fine.minusSeconds(600) + "\",\"data\":{\"playerId\":\"" + ALICE + "\"}}");
            json.add("{\"kind\":\"ROUND_COMMITTED\",\"recordedAt\":\"" + fine.minusSeconds(600) + "\",\"data\":{}}");
        }
        if (esito != null) {
            String winner = "vittoria".equals(esito) ? ALICE : "com-1";
            json.add("{\"kind\":\"OUTCOME\",\"recordedAt\":\"" + fine + "\",\"data\":{\"outcome\":{\"winner\":\"" + winner + "\"}}}");
        }
        List<MatchEventRepository.Entry> entries = new ArrayList<>();
        String previous = "";
        for (int i = 0; i < json.size(); i++) {
            entries.add(new MatchEventRepository.Entry(gameId, i, previous, json.get(i)));
            previous = MatchEventRepository.hash(gameId, i, previous, json.get(i));
        }
        events.append(gameId, entries);
        matches.settle(gameId, esito == null);
        return gameId;
    }

    private static final Instant T = Instant.parse("2026-12-03T10:00:00Z");

    private List<Fact> all() { return factRows.all(ALICE); }

    private List<String> keys() { return all().stream().map(f -> f.key).collect(Collectors.toList()); }

    private Fact fact(String key) { return all().stream().filter(f -> f.key.equals(key)).findFirst().orElseThrow(() -> new AssertionError(key)); }

    // --- the facts

    @Test
    void theFirstValidWinOfANodeOnceThenARepetitionForEveryValidWinAndNothingForTheOthers() throws Exception {
        // Run 1, node B: lost (valid), then won with one player turn (not valid): no fact, the right waits.
        gioca("fatti", "sconfitta", 5, T);
        String nonValida = gioca("fatti", "vittoria", 1, T.plusSeconds(3600));
        assertFalse(rows.find(nonValida).orElseThrow().valid);
        assertEquals(List.of(), keys());
        // Node D, won and valid: its first win, with its card; then the unlock and the milestone after the match, from the same match.
        Instant fineD = Instant.parse("2026-12-04T23:10:00Z");   // 00:10 of 5 December in Rome: the match started on the 4th
        String d1 = gioca("fatti", "vittoria", 3, fineD);
        assertEquals(List.of("vittoria:fatti:nodo-d", "sblocco:starter-piera", "tappa:superboss"), keys());
        Fact vittoria = fact("vittoria:fatti:nodo-d");
        assertEquals(List.of("vittoria", "fatti", 1, "nodo-d", d1, fineD.toString(), "2026-12-05", "2026-11-30"),
                List.of(vittoria.kind, vittoria.career, vittoria.version, vittoria.node, vittoria.gameId, vittoria.at, vittoria.day, vittoria.week));
        assertEquals(json("{'rarita':'COMMON','set':'base','partite':['" + d1 + "']}"), JSON.readTree(vittoria.data));
        assertEquals(json("{'starter':'starter-pino'}"), JSON.readTree(fact("sblocco:starter-piera").data));
        assertEquals(d1, fact("tappa:superboss").gameId);
        // Node G by actions: the unlock pvp is also the PvP milestone, without a match.
        assertEquals("fine", toMatch("fatti").tipo);
        assertEquals(List.of("vittoria:fatti:nodo-d", "sblocco:starter-piera", "tappa:superboss", "sblocco:pvp", "tappa:pvp"), keys());
        assertNull(fact("tappa:pvp").gameId);
        assertEquals("nodo-g", fact("tappa:pvp").node);

        // Run 2: node B won and valid for the first time (the invalid win of run 1 did not take it); node D again: a repetition.
        newRun("fatti");
        String b2 = gioca("fatti", "vittoria", 4, Instant.parse("2026-12-06T22:59:59Z"));   // Sunday 23:59:59 in Rome
        Fact b = fact("vittoria:fatti:nodo-b");
        assertEquals(List.of("2026-12-06", "2026-11-30"), List.of(b.day, b.week));
        assertEquals(json("{'rarita':'RARE','set':'base','partite':['" + b2 + "']}"), JSON.readTree(b.data));
        String d2 = gioca("fatti", "vittoria", 3, Instant.parse("2026-12-06T23:00:00Z"));   // Monday 00:00 in Rome
        Fact r = fact("ripetizione:" + d2);
        assertEquals(List.of("ripetizione", "nodo-d", d2, "2026-12-07", "2026-12-07"), List.of(r.kind, r.node, r.gameId, r.day, r.week));
        assertEquals(json("{'partite':['" + d2 + "']}"), JSON.readTree(r.data));
        // The milestone came again from the engine, the unlock did not: one fact each, still.
        // Run 3: node B lost (valid), then won (valid): a repetition; node D won but not valid: nothing.
        newRun("fatti");
        gioca("fatti", "sconfitta", 3, T.plusSeconds(7200));
        String b3 = gioca("fatti", "vittoria", 3, T.plusSeconds(9000));
        gioca("fatti", "vittoria", 2, T.plusSeconds(10800));
        assertEquals(List.of("vittoria:fatti:nodo-d", "sblocco:starter-piera", "tappa:superboss", "sblocco:pvp", "tappa:pvp",
                "vittoria:fatti:nodo-b", "ripetizione:" + d2, "ripetizione:" + b3), keys());
        // Other accounts are untouched.
        assertEquals(List.of(), factRows.all("bob"));
    }

    /**
     * CA-1m (R06a 2.7, DC42, DC43 (6)): in the tutorial, at Facile, a victory with at least 3 player turns is valid and gives the first
     * victory of the node, never a repetition; its defeats and its victories under 3 turns are not valid. Facile anywhere else is not valid.
     */
    @Test
    void theTutorialAtFacileGivesTheFirstVictoryOnlyAndNeverARepetition() throws Exception {
        // Run 1, node B: lost (not valid, for the level), then won in 2 turns (not valid): no fact; node D won in 3 turns: valid.
        String lost = gioca("tutorial", "sconfitta", 5, T, "FACILE");
        assertEquals(List.of(false, "livello sotto Normale"), List.of(rows.find(lost).orElseThrow().valid, rows.find(lost).orElseThrow().validityReason));
        String corta = gioca("tutorial", "vittoria", 2, T.plusSeconds(3600), "FACILE");
        assertEquals(List.of(false, "meno di 3 turni del giocatore"),
                List.of(rows.find(corta).orElseThrow().valid, rows.find(corta).orElseThrow().validityReason));
        assertEquals(List.of(), keys());
        String d1 = gioca("tutorial", "vittoria", 3, T.plusSeconds(7200), "FACILE");
        assertEquals(List.of(true, "valida"), List.of(rows.find(d1).orElseThrow().valid, rows.find(d1).orElseThrow().validityReason));
        assertEquals(List.of("vittoria:tutorial:nodo-d", "sblocco:starter-piera", "tappa:superboss"), keys());
        assertEquals(json("{'rarita':'COMMON','set':'base','partite':['" + d1 + "']}"), JSON.readTree(fact("vittoria:tutorial:nodo-d").data));
        // Run 2: node B won, valid: its first victory; node D won again, valid: no repetition (DC43 (6)).
        newRun("tutorial");
        gioca("tutorial", "vittoria", 3, T.plusSeconds(86_400), "FACILE");
        assertTrue(keys().contains("vittoria:tutorial:nodo-b"), keys().toString());
        String d2 = gioca("tutorial", "vittoria", 4, T.plusSeconds(90_000), "FACILE");
        assertTrue(rows.find(d2).orElseThrow().valid);
        assertTrue(keys().stream().noneMatch(k -> k.startsWith("ripetizione:")), keys().toString());
        // Another career at Facile: never valid, the exception is the tutorial's only.
        String facile = gioca("fatti", "vittoria", 3, T, "FACILE");
        assertEquals(List.of(false, "livello sotto Normale"),
                List.of(rows.find(facile).orElseThrow().valid, rows.find(facile).orElseThrow().validityReason));
        assertTrue(keys().stream().noneMatch(k -> k.startsWith("vittoria:fatti:")), keys().toString());
    }

    @Test
    void aNodeWithoutCardGivesItsFirstWinWithoutRarity() throws Exception {
        // «bis» with the second option of node A: node C, match 2 without [Carta].
        act("bis", "{'tipo':'entra','nodo':'nodo-a'}");
        while (!"scelta".equals(vista("bis").tipo)) act("bis", "{'tipo':'avanti'}");
        act("bis", "{'tipo':'scegli','indice':" + vista("bis").opzioni.get(1).indice + "}");
        String c = gioca("bis", "vittoria", 3, T);
        assertEquals("nodo-c", fact("vittoria:bis:nodo-c").node);
        assertEquals(json("{'set':'base','partite':['" + c + "']}"), JSON.readTree(fact("vittoria:bis:nodo-c").data));
    }

    @Test
    void unlocksAndMilestonesAreOncePerAccountAcrossCareersAndIgnoreValidity() {
        // «fatti», node D won but not valid: no first win, but the unlock and the milestone after it (DC27 (2)).
        gioca("fatti", "vittoria", 3, T);   // node B
        gioca("fatti", "vittoria", 1, T.plusSeconds(60));   // node D, not valid
        assertEquals(List.of("vittoria:fatti:nodo-b", "sblocco:starter-piera", "tappa:superboss"), keys());
        // «bis» gives the same unlock, milestone and pvp: no second fact of the account.
        toMatch("fatti");
        gioca("bis", "vittoria", 3, T.plusSeconds(120));
        gioca("bis", "vittoria", 3, T.plusSeconds(180));
        toMatch("bis");
        assertEquals(List.of("vittoria:fatti:nodo-b", "sblocco:starter-piera", "tappa:superboss", "sblocco:pvp", "tappa:pvp",
                "vittoria:bis:nodo-b", "vittoria:bis:nodo-d"), keys());
        assertEquals("fatti", fact("sblocco:starter-piera").career);
    }

    @Test
    void aChainCountsOnlyIfEveryDuelOfItsPassageIsValid() throws Exception {
        // Passage 1: Mara wins but not valid, Spazienzio loses: to «b», then the chain again.
        gioca("catena", "vittoria", 1, T);
        gioca("catena", "sconfitta", 3, T.plusSeconds(60));
        assertEquals("b", open("catena").stato.giro.prossimi.get(0).nodo);
        // Passage 2, same run, node and step: both valid. The invalid win of passage 1 is not one of its duels.
        String m = gioca("catena", "vittoria", 3, T.plusSeconds(120));
        assertEquals(List.of(), keys(), "a duel won is not the node won");
        String s = gioca("catena", "vittoria", 3, T.plusSeconds(180));
        assertEquals(List.of("vittoria:catena:a"), keys());
        Fact v = fact("vittoria:catena:a");
        assertEquals(List.of(s, T.plusSeconds(180).toString()), List.of(v.gameId, v.at));
        assertEquals(json("{'rarita':'UNCOMMON','set':'base','partite':['" + m + "','" + s + "']}"), JSON.readTree(v.data));
        // Run 2: a duel not valid: the chain is won, no repetition. Run 3: both valid, a repetition, once for the chain.
        newRun("catena");
        gioca("catena", "vittoria", 3, T.plusSeconds(240));
        gioca("catena", "vittoria", 2, T.plusSeconds(300));
        assertEquals("fine", toMatch("catena").tipo);
        assertEquals(1, keys().size());
        newRun("catena");
        String m3 = gioca("catena", "vittoria", 3, T.plusSeconds(360));
        String s3 = gioca("catena", "vittoria", 3, T.plusSeconds(420));
        assertEquals(List.of("vittoria:catena:a", "ripetizione:" + s3), keys());
        assertEquals(json("{'partite':['" + m3 + "','" + s3 + "']}"), JSON.readTree(fact("ripetizione:" + s3).data));
    }

    @Test
    void aRestartAndTheTrialCareerGiveNoFact() {
        gioca("fatti", null, 5, T);   // closed by a restart: no outcome
        assertEquals("riavvio", rows.find("g1").orElseThrow().outcome);
        assertEquals(List.of(), keys());
        // The trial career: valid wins, its unlock, the achievement of the board: nothing (DC28 (2)).
        gioca("prova", "vittoria", 3, T);
        gioca("prova", "vittoria", 3, T.plusSeconds(60));
        act("prova", "{'tipo':'achievement','id':'al-suo-posto'}");
        assertTrue(open("prova").stato.account.sblocchi.contains("starter-piera"));
        assertEquals(List.of(), keys());
    }

    @Test
    void theAchievementOfTheBoardIsAFactOfItsOwnKind() {
        act("fatti", "{'tipo':'achievement','id':'al-suo-posto'}");
        assertEquals(List.of("interfaccia:al-suo-posto"), keys());
        assertEquals("interfaccia", fact("interfaccia:al-suo-posto").kind);
        // Declared again: the engine has it already, nothing new.
        act("fatti", "{'tipo':'achievement','id':'al-suo-posto'}");
        assertEquals(1, keys().size());
    }

    /**
     * Every kind once per key, also if the same events are handled twice (a settling or an action repeated after its transaction): what the
     * engine and the revision do not stop, the unique key does.
     */
    @Test
    void everyKindIsWrittenOncePerKey() {
        gioca("fatti", "vittoria", 3, T);
        gioca("fatti", "vittoria", 3, T.plusSeconds(60));
        CareerMatchRepository.Row again = rows.find("g2").orElseThrow();
        Pacchetto p = p("fatti");
        Stato s = open("fatti").stato;
        List<Evento> tutti = List.of(new Evento("sblocco", null, null, null, null, "starter-mara", null),
                new Evento("sblocco", null, null, null, null, "pvp", null), new Evento("tappa", null, null, null, null, null, null, "tutorial"),
                new Evento("achievement", null, null, null, null, null, "fiuto-da-segugio"),
                new Evento("achievement", null, null, null, null, null, "al-suo-posto"));
        for (int i = 0; i < 2; i++) {
            facts.dopoAzione(ALICE, p, s, new Motore.Risultato(s, tutti), "al-suo-posto");
            // The win of node D settled again (g2 has the first win of D): a repetition of g2, once.
            facts.dopoPartita(again, p, s, new Motore.Risultato(s, List.of()));
        }
        Map<String, Long> count = all().stream().collect(Collectors.groupingBy(f -> f.kind, LinkedHashMap::new, Collectors.counting()));
        assertEquals(Map.of("vittoria", 2L, "ripetizione", 1L, "sblocco", 3L, "tappa", 3L, "achievement", 1L, "interfaccia", 1L), count);
        assertTrue(keys().containsAll(List.of("sblocco:starter-mara", "tappa:tutorial", "tappa:pvp", "achievement:fatti:fiuto-da-segugio",
                "interfaccia:al-suo-posto", "ripetizione:g2")));
    }

    @Test
    void theTableIsAppendOnlyAndTheKeyStartsWithTheKind() {
        gioca("fatti", "vittoria", 3, T);
        assertEquals(List.of("vittoria:fatti:nodo-b"), keys());
        assertThrows(DataAccessException.class, () -> jdbc.update("UPDATE CAR003_FACTS SET J_DATA='{}'"));
        assertThrows(DataAccessException.class, () -> jdbc.update("DELETE FROM CAR003_FACTS"));
        assertThrows(DataAccessException.class, () -> jdbc.update("INSERT INTO CAR003_FACTS(C_USERNAME,C_KEY,T_KIND,C_CAREER,N_VERSION,"
                + "T_AT,T_DAY,T_WEEK) VALUES ('alice','tappa:pvp','sblocco','fatti',1,'t','d','w')"));
        assertThrows(DataAccessException.class, () -> jdbc.update("INSERT INTO CAR003_FACTS(C_USERNAME,C_KEY,T_KIND,C_CAREER,N_VERSION,"
                + "T_AT,T_DAY,T_WEEK) VALUES ('alice','tappa:','tappa','fatti',1,'t','d','w')"));
        assertThrows(DataAccessException.class, () -> jdbc.update("INSERT INTO CAR003_FACTS(C_USERNAME,C_KEY,T_KIND,C_CAREER,N_VERSION,"
                + "T_AT,T_DAY,T_WEEK) VALUES ('nobody','tappa:pvp','tappa','fatti',1,'t','d','w')"));
        assertEquals(1, all().size());
        // A database at V007 without the table is refused at start.
        jdbc.execute("DROP TRIGGER CAR003_NO_DELETE");
        jdbc.execute("DROP TABLE CAR003_FACTS");
        assertThrows(IllegalStateException.class, () -> ApplicationDatabase.open(directory.resolve("application.sqlite")));
    }

    @Test
    void aFactThatCannotBeWrittenLeavesTheRunAndTheOutcomeAsTheyWere() {
        toMatch("fatti");
        CareerState before = open("fatti");
        jdbc.execute("DROP TABLE CAR003_FACTS");
        // The match: the outcome, the run and the fact are one transaction; the row stays open and a later sweep retries it.
        String g = gioca("fatti", "vittoria", 3, T);
        assertTrue(rows.find(g).orElseThrow().isOpen());
        assertEquals(before.revision, open("fatti").revision);
        assertEquals(before.stato.giro.passo, open("fatti").stato.giro.passo);
    }

    @Test
    void anActionWhoseFactCannotBeWrittenSavesNothing() {
        // An action whose fact cannot be written: the run is not saved either.
        gioca("fatti", "vittoria", 3, T);
        toMatch("fatti");
        int revision = open("fatti").revision;
        jdbc.execute("CREATE TRIGGER NO_FACTS BEFORE INSERT ON CAR003_FACTS BEGIN SELECT RAISE(ABORT, 'no facts'); END");
        assertThrows(DataAccessException.class, () -> act("fatti", "{'tipo':'achievement','id':'al-suo-posto'}"));
        assertEquals(revision, open("fatti").revision);
        assertFalse(open("fatti").stato.account.achievement.contains("al-suo-posto"));
    }
}
