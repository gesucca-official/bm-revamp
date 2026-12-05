package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gsc.bm.career.engine.Account;
import com.gsc.bm.career.engine.Giro;
import com.gsc.bm.career.engine.Motore;
import com.gsc.bm.career.model.Pacchetto;
import com.gsc.bm.conf.db.ApplicationDatabase;
import com.gsc.bm.repo.external.CareerProgressRecord;
import com.gsc.bm.repo.external.CareerProgressRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.env.MockEnvironment;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static com.gsc.bm.career.CareerTestSupport.JSON;
import static com.gsc.bm.career.CareerTestSupport.bytes;
import static com.gsc.bm.career.CareerTestSupport.json;
import static com.gsc.bm.career.CareerTestSupport.statoJson;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** CA-0f, F2: the saved run on a real SQLite file: revision, visibility, refused actions, version raised. */
class CareerServiceTest {

    private static final Path PROVA = Path.of("..", "tools", "carriere", "pacchetti", "prova.json");

    @TempDir Path directory;
    private Path file;
    private JdbcTemplate jdbc;

    @BeforeEach
    void database() {
        file = directory.resolve("application.sqlite");
        jdbc = new JdbcTemplate(ApplicationDatabase.open(file));
        for (String user : List.of("alice", "bob")) jdbc.update("INSERT INTO USR001_CREDENTIALS VALUES (?,NULL,'synthetic-hash','USER')", user);
    }

    private CareerProgressRepository repository() { return new CareerProgressRepository(jdbc, JSON); }

    private CareerService service(CareerPackages packages, boolean prova) {
        return new CareerService(packages, repository(), matches(), CareerTestSupport.cast(), facts(), prova);
    }

    /** F3: the matches of the careers on the same file; none is played here. */
    private CareerMatchRepository matches() { return new CareerMatchRepository(jdbc); }

    /** F5: the facts of the careers on the same file. */
    private CareerFacts facts() { return new CareerFacts(new CareerFactRepository(jdbc), matches(), CareerTestSupport.cast(), JSON); }

    private CareerService service() { return service(new CareerPackages(), true); }

    private List<Map<String, Object>> rows() { return jdbc.queryForList("SELECT * FROM CAR001_PROGRESS ORDER BY C_USERNAME, C_CAREER"); }

    private static JsonNode azione(String singleQuoted) { return json(singleQuoted); }

    /** Refused with that code, and not one saved byte changes. */
    private void refused(CareerException.Codice codice, Runnable request) {
        var before = rows();
        assertEquals(codice, assertThrows(CareerException.class, request::run).codice);
        assertEquals(before, rows());
    }

    @Test
    void theListHasIdTitleAndVersionAndHidesTheTrialCareerUnlessThePropertyIsOn() {
        CareerService off = service(new CareerPackages(), false);
        assertEquals(List.of("principale", "tutorial"), off.list().stream().map(v -> v.id).collect(Collectors.toList()));
        assertEquals(List.of("principale", "prova", "tutorial"), service().list().stream().map(v -> v.id).collect(Collectors.toList()));
        Pacchetto p = new CareerPackages().get("prova").orElseThrow();
        // F3 (DC17 (5)): and whether it can be played; the trial career can.
        assertEquals(JSON.createObjectNode().put("id", "prova").put("titolo", p.carriera.titolo).put("versione", p.versione).put("giocabile", true),
                JSON.valueToTree(service().list().get(1)));
        // Refused as a career that does not exist, even when it was already saved.
        service().open("alice", "prova");
        for (String id : List.of("prova", "nessuna")) {
            refused(CareerException.Codice.NON_DISPONIBILE, () -> off.open("alice", id));
            refused(CareerException.Codice.NON_DISPONIBILE, () -> off.act("alice", id, 1, azione("{'tipo':'entra','nodo':'nodo-a'}")));
            refused(CareerException.Codice.NON_DISPONIBILE, () -> off.esito("alice", id, 1, true));
        }
        assertEquals(1, off.open("alice", "tutorial").revision);
    }

    @Test
    void onlyTheLocalAndTestProfilesShowTheTrialCareer() {
        String key = "app.careers.prova-visible";
        for (String yml : List.of("application", "application-heroku", "application-bozza")) assertFalse(yaml(yml).containsKey(key), yml);
        for (String yml : List.of("application-local", "application-test")) assertEquals(Boolean.TRUE, yaml(yml).get(key), yml);
        // Without the property the service Spring builds hides it.
        for (boolean on : new boolean[]{false, true}) {
            try (var context = new org.springframework.context.annotation.AnnotationConfigApplicationContext()) {
                var environment = new MockEnvironment();
                if (on) environment.setProperty(key, "true");
                context.setEnvironment(environment);
                context.registerBean(org.springframework.context.support.PropertySourcesPlaceholderConfigurer.class);
                context.registerBean(CareerProgressRepository.class, this::repository);
                context.registerBean(CareerMatchRepository.class, this::matches);
                context.registerBean(CareerCast.class, CareerTestSupport::cast);
                context.registerBean(CareerFacts.class, this::facts);
                context.register(CareerPackages.class, CareerService.class);
                context.refresh();
                assertEquals(on, context.getBean(CareerService.class).list().stream().anyMatch(v -> v.id.equals("prova")));
            }
        }
    }

    private static Properties yaml(String name) {
        var factory = new YamlPropertiesFactoryBean();
        factory.setResources(new ClassPathResource(name + ".yml"));
        return factory.getObject();
    }

    /** CA-1m (R01 2.7, DC39, DC43 (4)): a career that cannot be played is listed with its reason, but not opened and not advanced. */
    @Test
    void aCareerThatCannotBePlayedIsNeitherOpenedNorAdvanced() {
        CareerService s = service();
        CareerService.Voce principale = s.list().stream().filter(v -> v.id.equals("principale")).findFirst().orElseThrow();
        assertFalse(principale.giocabile);
        CareerException opened = assertThrows(CareerException.class, () -> s.open("alice", "principale"));
        assertEquals(CareerException.Codice.RIFIUTATA, opened.codice);
        assertEquals("carriera non giocabile: " + principale.motivo, opened.getMessage());
        assertEquals(List.of(), rows(), "nothing saved");
        // A run saved before (by an older server): it does not advance, and nothing changes.
        Pacchetto p = new CareerPackages().get("principale").orElseThrow();
        assertTrue(repository().create(CareerService.record("alice", p, 1, Motore.nuovoGiro(p.carriera, Account.nuovo(), null))));
        refused(CareerException.Codice.RIFIUTATA, () -> s.act("alice", "principale", 1, azione("{'tipo':'avanti'}")));
        refused(CareerException.Codice.RIFIUTATA, () -> s.open("alice", "principale"));
        // The playable careers open as before.
        assertEquals(1, s.open("alice", "tutorial").revision);
    }

    @Test
    void openCreatesTheRunOnceAndEveryAccountAndCareerHasItsOwn() {
        CareerState first = service().open("alice", "prova");
        assertEquals(List.of(1, "prova", 1), List.of(first.revision, first.carriera, first.stato.giro.numero));
        assertEquals(new CareerPackages().get("prova").orElseThrow().impronta, first.impronta);
        service().act("alice", "prova", 1, azione("{'tipo':'entra','nodo':'nodo-a'}"));
        // A new service on the same file, as after a restart.
        CareerState again = service().open("alice", "prova");
        assertEquals(2, again.revision);
        assertEquals("nodo-a", again.stato.giro.nodo);
        assertEquals(List.of(), again.eventi);
        assertNull(service().open("bob", "prova").stato.giro.nodo);
        assertNull(service().open("alice", "tutorial").stato.giro.nodo);
        assertEquals(3, rows().size());
        // A second creation writes nothing.
        CareerProgressRecord saved = repository().find("alice", "prova").orElseThrow();
        assertFalse(repository().create(new CareerProgressRecord("alice", "prova", 9, "x", 1, saved.getAccount(), saved.getGiro())));
        assertEquals(2, service().open("alice", "prova").revision);
    }

    @Test
    void aStaleOrDoubledRevisionIsAConflictAndChangesNothing() {
        CareerService s = service();
        refused(CareerException.Codice.NON_APERTA, () -> s.act("alice", "prova", 1, azione("{'tipo':'entra','nodo':'nodo-a'}")));
        s.open("alice", "prova");
        JsonNode entra = azione("{'tipo':'entra','nodo':'nodo-a'}"), avanti = azione("{'tipo':'avanti'}");
        assertEquals(2, s.act("alice", "prova", 1, entra).revision);
        refused(CareerException.Codice.CONFLITTO, () -> s.act("alice", "prova", 1, entra)); // doubled
        refused(CareerException.Codice.CONFLITTO, () -> s.act("alice", "prova", 1, avanti)); // legal now, but stale
        refused(CareerException.Codice.CONFLITTO, () -> s.act("alice", "prova", 3, avanti)); // from the future
        refused(CareerException.Codice.CONFLITTO, () -> s.esito("alice", "prova", 1, true));
        CareerState next = s.act("alice", "prova", 2, avanti);
        assertEquals(List.of(3, 2), List.of(next.revision, next.stato.giro.passo));
        // The write itself states the revision: whoever read before the other wrote loses.
        CareerProgressRecord saved = repository().find("alice", "prova").orElseThrow();
        var before = rows();
        assertFalse(repository().replace(new CareerProgressRecord("alice", "prova", 1, saved.getFingerprint(), 3, Account.nuovo(), saved.getGiro())));
        assertEquals(before, rows());
    }

    @Test
    void ofManyEqualRequestsTogetherOneIsAccepted() throws Exception {
        CareerService s = service();
        s.open("alice", "prova");
        s.act("alice", "prova", 1, azione("{'tipo':'entra','nodo':'nodo-a'}"));
        var pool = Executors.newFixedThreadPool(6);
        try {
            var start = new CountDownLatch(1);
            List<Future<Boolean>> all = new ArrayList<>();
            for (int i = 0; i < 6; i++) all.add(pool.submit(() -> {
                start.await();
                try {
                    s.act("alice", "prova", 2, azione("{'tipo':'avanti'}"));
                    return true;
                } catch (CareerException e) {
                    assertEquals(CareerException.Codice.CONFLITTO, e.codice);
                    return false;
                }
            }));
            start.countDown();
            int accepted = 0;
            for (Future<Boolean> f : all) if (f.get()) accepted++;
            assertEquals(1, accepted);
        } finally {
            pool.shutdownNow();
        }
        CareerState end = s.open("alice", "prova");
        assertEquals(List.of(3, 2), List.of(end.revision, end.stato.giro.passo));
    }

    @Test
    void outcomesAndMalformedActionsAreRefusedAndTheServiceAloneMovesAMatch() {
        CareerService s = service();
        s.open("alice", "prova");
        int revision = 1;
        for (String a : List.of("{'tipo':'entra','nodo':'nodo-a'}", "{'tipo':'salta'}", "{'tipo':'scegli','indice':0}",
                "{'tipo':'entra','nodo':'nodo-b'}", "{'tipo':'salta'}"))
            revision = s.act("alice", "prova", revision, azione(a)).revision;
        final int now = revision;
        // On a match, where they would be legal.
        for (String a : List.of("{'tipo':'vinci'}", "{'tipo':'perdi'}", "{'tipo':'restart'}", "{'tipo':'VINCI'}", "{}", "[]", "'vinci'", "null",
                "{'tipo':1}", "{'tipo':'entra'}", "{'tipo':'entra','nodo':null}", "{'tipo':'scegli'}", "{'tipo':'scegli','indice':'0'}",
                "{'tipo':'scegli','indice':0.5}", "{'tipo':'scegliGiocatore'}", "{'tipo':'scegliCatena','chi':[]}", "{'tipo':'achievement'}"))
            refused(CareerException.Codice.RICHIESTA, () -> s.act("alice", "prova", now, azione(a)));
        refused(CareerException.Codice.RICHIESTA, () -> s.act("alice", "prova", now, null));
        for (String a : List.of("{'tipo':'avanti'}", "{'tipo':'ritenta'}", "{'tipo':'scegli','indice':9}", "{'tipo':'entra','nodo':'nodo-z'}",
                "{'tipo':'scegliGiocatore','chi':'piera'}", "{'tipo':'scegliCatena','chi':'mara'}"))
            refused(CareerException.Codice.RIFIUTATA, () -> s.act("alice", "prova", now, azione(a)));
        CareerState lost = s.esito("alice", "prova", now, false);
        assertTrue(lost.stato.giro.sconfitta);
        assertEquals(List.of("nodo-b"), lost.stato.giro.persi);
        CareerState again = s.act("alice", "prova", lost.revision, azione("{'tipo':'ritenta'}"));
        refused(CareerException.Codice.RIFIUTATA, () -> s.esito("alice", "prova", again.revision, true)); // the retry line, not the match
        CareerState match = s.act("alice", "prova", again.revision, azione("{'tipo':'avanti'}"));
        CareerState won = s.esito("alice", "prova", match.revision, true);
        assertEquals(List.of("nodo-b"), won.stato.giro.vinti);
        assertEquals("nodo-d", won.stato.giro.prossimi.get(0).nodo);
        // A new round keeps the account.
        CareerState round = s.act("alice", "prova", won.revision, azione("{'tipo':'nuovoGiro'}"));
        assertEquals(2, round.stato.giro.numero);
        assertEquals(List.of("nodo-a", "nodo-b"), round.stato.account.esplorati);
    }

    @Test
    void onlyTheAchievementsOfTheInterfaceCanBeDeclared() {
        CareerService s = service();
        s.open("alice", "prova");
        for (String id : List.of("fiuto-da-segugio", "due-padroni", "", "AL-SUO-POSTO"))
            refused(CareerException.Codice.RIFIUTATA, () -> s.act("alice", "prova", 1, azione("{'tipo':'achievement','id':'" + id + "'}")));
        CareerState got = s.act("alice", "prova", 1, azione("{'tipo':'achievement','id':'al-suo-posto'}"));
        assertEquals(List.of("al-suo-posto"), got.stato.account.achievement);
        assertEquals(1, got.eventi.size());
        CareerState twice = s.act("alice", "prova", 2, azione("{'tipo':'achievement','id':'al-suo-posto'}"));
        assertEquals(List.of("al-suo-posto"), twice.stato.account.achievement);
        assertEquals(List.of(), twice.eventi);
    }

    // --- version raised

    /** The trial career at version 2, changed. */
    private static CareerPackages versione2(Consumer<ObjectNode> cambio) throws Exception {
        ObjectNode p = (ObjectNode) JSON.readTree(Files.readAllBytes(PROVA));
        p.put("versione", 2);
        cambio.accept((ObjectNode) p.get("carriera"));
        CareerPackages out = CareerPackages.da(Map.of("prova.json", bytes(p)));
        assertEquals(1, out.all().size(), "pacchetto di prova non valido");
        return out;
    }

    private static final Account FATTI = new Account(List.of("nodo-a", "sparito"), List.of("starter-piera", "starter-sparito"),
            List.of("due-padroni", "achievement-sparito"), List.of("grappino-e-tornato", "finale-sparito"), 3);

    /** A run saved with version 1, in a package that had a node and a mark that version 2 does not have. */
    private void salva(String campi) {
        ObjectNode g = (ObjectNode) json("{'numero':4,'nodo':null,'passo':0,'ritento':null,'sconfitta':false,"
                + "'tentativi':{'nodo-b':2,'sparito':1},'segni':{'alleato':'mara','sparito':'x'},'visti':['nodo-a','sparito'],"
                + "'vinti':['sparito','nodo-b'],'persi':['nodo-b','sparito'],'prossimi':[],'fine':null,'finale':null,"
                + "'scena':{'sfondo':'S1','sprite':{'bici-mara':''}},'nuovi':{'sblocchi':['starter-piera'],'achievement':[]}}");
        g.setAll((ObjectNode) json(campi));
        assertTrue(repository().create(new CareerProgressRecord("alice", "prova", 1, "impronta-vecchia", 7, FATTI,
                JSON.convertValue(g, Giro.class))));
    }

    /** Opens with version 2: the facts are untouched, the row is written once, and an action waits for the opening. */
    private CareerState riapri(CareerPackages v2) {
        CareerService s = service(v2, true);
        refused(CareerException.Codice.CONFLITTO, () -> s.act("alice", "prova", 7, azione("{'tipo':'nuovoGiro'}")));
        refused(CareerException.Codice.CONFLITTO, () -> s.esito("alice", "prova", 7, true));
        CareerState now = s.open("alice", "prova");
        assertEquals(List.of(8, 2), List.of(now.revision, now.versione));
        assertEquals(JSON.valueToTree(FATTI), JSON.valueToTree(now.stato.account));
        var saved = repository().find("alice", "prova").orElseThrow();
        assertEquals(List.of(8, 2, v2.get("prova").orElseThrow().impronta),
                List.of(saved.getRevision(), saved.getVersion(), saved.getFingerprint()));
        CareerState again = s.open("alice", "prova");
        assertEquals(8, again.revision);
        assertEquals(statoJson(now.stato), statoJson(again.stato));
        return now;
    }

    private static void filtrato(Giro g) {
        assertEquals(Map.of("alleato", "mara"), g.segni);
        assertEquals(List.of(List.of("nodo-a"), List.of("nodo-b"), List.of("nodo-b")), List.of(g.visti, g.vinti, g.persi));
        assertEquals(Map.of("nodo-b", 2), g.tentativi);
        assertEquals(4, g.numero);
    }

    @Test
    void aRunOfAnotherVersionResumesAtTheStartOfItsNode() throws Exception {
        // Saved on the retry line of the match, with a chosen player and a chain that are no more.
        salva("{'nodo':'nodo-b','passo':5,'ritento':0,'scelto':'piera','catena':{'vinti':['mara'],'scelto':null,'fase':'scelta'}}");
        CareerState s = riapri(versione2(c -> { }));
        filtrato(s.stato.giro);
        assertEquals(List.of("nodo-b", 3), List.of(s.stato.giro.nodo, s.stato.giro.passo), "la prima battuta del nodo");
        assertNull(s.stato.giro.ritento);
        assertNull(s.stato.giro.scelto);
        assertNull(s.stato.giro.catena);
        assertEquals(Map.of("bici-mara", ""), s.stato.giro.scena.sprite);
        assertEquals("battuta", Motore.vista(new CareerPackages().get("prova").orElseThrow().carriera, s.stato).tipo);
        assertEquals(9, service(versione2(c -> { }), true).act("alice", "prova", 8, azione("{'tipo':'avanti'}")).revision);
    }

    @Test
    void aDefeatScreenOfAnotherVersionIsLeftAndTheSceneIsTheOneOfTheStart() throws Exception {
        salva("{'nodo':'nodo-a','passo':5,'sconfitta':true,'scena':{'sfondo':'S2','variante':'disordine','sprite':{'grappino':'russa'}}}");
        CareerState s = riapri(versione2(c -> { }));
        assertFalse(s.stato.giro.sconfitta);
        assertEquals(List.of("nodo-a", 1), List.of(s.stato.giro.nodo, s.stato.giro.passo));
        assertEquals(Map.of(), s.stato.giro.scena.sprite);
        assertEquals("S2", s.stato.giro.scena.sfondo);
        assertNull(s.stato.giro.scena.variante);
    }

    @Test
    void aNodeThatIsGoneGoesBackToTheMapOrStartsANewRound() throws Exception {
        salva("{'nodo':'sparito','passo':2,'prossimi':[{'nodo':'altro-sparito'},{'nodo':'nodo-c'}]}");
        CareerState s = riapri(versione2(c -> { }));
        filtrato(s.stato.giro);
        assertNull(s.stato.giro.nodo);
        assertEquals(0, s.stato.giro.passo);
        assertEquals(1, s.stato.giro.prossimi.size());
        assertEquals("nodo-c", s.stato.giro.prossimi.get(0).nodo);
    }

    @Test
    void withoutAValidDestinationANewRoundStartsOnTheSameAccount() throws Exception {
        // In a node the saved map is empty: nothing to go back to.
        salva("{'nodo':'sparito','passo':2}");
        CareerState s = riapri(versione2(c -> { }));
        assertEquals(5, s.stato.giro.numero);
        assertEquals("nodo-a", s.stato.giro.prossimi.get(0).nodo);
        assertEquals(Map.of(), s.stato.giro.segni);
        assertEquals(List.of(), s.stato.giro.visti);
    }

    @Test
    void aDestinationThatCannotBeEnteredAnyMoreIsNotValid() throws Exception {
        salva("{'prossimi':[{'nodo':'nodo-c'}]}");
        CareerPackages chiuso = versione2(c -> {
            for (JsonNode n : (ArrayNode) c.get("nodi"))
                if (n.get("id").asText().equals("nodo-c")) ((ObjectNode) n).set("condizione", json("{'visto':'nodo-e'}"));
        });
        assertEquals(5, riapri(chiuso).stato.giro.numero);
    }

    @Test
    void theMapStaysTheMapAndAFinishedRoundStaysFinished() throws Exception {
        salva("{'prossimi':[{'nodo':'nodo-d','da':'scelta'}]}");
        CareerState s = riapri(versione2(c -> { }));
        filtrato(s.stato.giro);
        assertEquals("scelta", s.stato.giro.prossimi.get(0).da);
        jdbc.update("DELETE FROM CAR001_PROGRESS");
        salva("{'fine':'completata','finale':'grappino-e-tornato'}");
        s = riapri(versione2(c -> { }));
        filtrato(s.stato.giro);
        assertEquals(List.of("completata", "grappino-e-tornato"), List.of(s.stato.giro.fine, s.stato.giro.finale));
    }
}
