package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gsc.bm.bozza.BozzaDraft;
import com.gsc.bm.career.model.Pacchetto;
import com.gsc.bm.model.Resource;
import com.gsc.bm.model.game.Game;
import com.gsc.bm.model.game.Move;
import com.gsc.bm.model.game.Player;
import com.gsc.bm.model.game.bot.BotPlayer;
import com.gsc.bm.model.game.bot.BotPolicy;
import com.gsc.bm.model.game.bot.BotView;
import com.gsc.bm.model.game.bot.ComLevel;
import com.gsc.bm.model.game.bot.LegalMove;
import com.gsc.bm.repo.external.UserDecksRepository;
import com.gsc.bm.repo.internal.CardKeywordsRecord;
import com.gsc.bm.repo.internal.CardKeywordsRepository;
import com.gsc.bm.service.catalog.LiveSet;
import com.gsc.bm.service.factories.CardFactoryServiceImpl;
import com.gsc.bm.service.factories.CharacterFactoryServiceImpl;
import com.gsc.bm.service.factories.GameFactoryServiceImpl;
import com.gsc.bm.service.factories.PlayerFactoryServiceImpl;
import com.gsc.bm.service.view.ViewExtractorService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.mock.env.MockEnvironment;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.function.UnaryOperator;

import static com.gsc.bm.career.CareerTestSupport.json;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * CA-1m2 (R08a, DC44 (1)): {@code Bersagli} for the tutorial computers only. The playability accepts it in the tutorial, in a match of all
 * against all, with {@code chi} never the player; elsewhere it still makes the career not playable, as every other primitive but
 * {@code Mazzo}. The computers named by {@code chi} aim only at the seats of {@code verso} when the card allows it, otherwise as always.
 */
class CareerBersagliTest {

    private static final String ALICE = "alice";
    private static LiveSet live;

    @BeforeAll
    static void set() throws Exception { live = new LiveSet(); }

    /** A resolved {@code Bersagli} modifier for these seats. */
    static ObjectNode bersagli(String chi, String verso) {
        ObjectNode m = CareerTestSupport.JSON.createObjectNode();
        m.put("id", "b").put("nome", "Bersagli di prova").put("testo", "Si colpiscono fra loro.").put("primitiva", "Bersagli");
        ObjectNode par = m.putObject("parametri");
        par.set("chi", json(chi));
        par.set("verso", json(verso));
        return m;
    }

    /** The tutorial with its three {@code Mazzo}, {@code modificatore} as {@code b} on match {@code partita}, with id {@code id}. */
    static ObjectNode tutorial(String id, ObjectNode modificatore, String partita) {
        ObjectNode p = CareerTestSupport.tutorialConMazzo();
        p.put("id", id);
        ((ObjectNode) p.get("carriera")).put("id", id);
        ((ObjectNode) p.get("modificatori")).set("b", modificatore);
        for (JsonNode n : p.get("carriera").get("nodi"))
            for (JsonNode s : n.get("passi"))
                if (partita.equals(s.path("id").asText())) ((ArrayNode) s.get("modificatori")).add("b");
        return p;
    }

    private static Pacchetto leggi(ObjectNode p) throws Exception { return CareerPackageReader.leggi(CareerTestSupport.bytes(p)); }

    private static String motivo(Pacchetto p) {
        CareerCast cast = CareerTestSupport.cast();
        return CareerPlayability.motivo(p, cast.starters(), cast.regular());
    }

    @Test
    void theTutorialPlaysBersagliInItsFfaAndNowhereElse() throws Exception {
        assertNull(motivo(leggi(tutorial("tutorial", bersagli("['computer']", "['computer']"), "partita-3"))),
                "the tutorial FFA with its computers hitting each other");
        assertNull(motivo(leggi(tutorial("tutorial", bersagli("['piera']", "['mara','spazienzio']"), "partita-3"))));
        // In a duel, with the player in chi, or without verso: the tutorial is not playable.
        assertEquals("Bersagli non conforme a R08a, b: solo in tutti contro tutti",
                motivo(leggi(tutorial("tutorial", bersagli("['computer']", "['giocatore']"), "partita-1"))));
        assertEquals("Bersagli non conforme a R08a, b: chi non è mai il giocatore",
                motivo(leggi(tutorial("tutorial", bersagli("['computer','giocatore']", "['computer']"), "partita-3"))));
        ObjectNode senzaVerso = bersagli("['computer']", "[]");
        assertEquals("Bersagli non conforme a R08a, b: verso, serve almeno un posto", motivo(leggi(tutorial("tutorial", senzaVerso, "partita-3"))));
        // Any other career: not applied, as before.
        assertEquals("modificatori di incontro non ancora applicati: b",
                motivo(leggi(tutorial("tutorial-bis", bersagli("['computer']", "['computer']"), "partita-3"))));
        // The other primitives stay not applied, in the tutorial too.
        for (String primitiva : List.of("Vista", "Pesca", "Recupero", "Protezione")) {
            ObjectNode altra = bersagli("['computer']", "['computer']");
            altra.put("primitiva", primitiva);
            assertEquals("modificatori di incontro non ancora applicati: b", motivo(leggi(tutorial("tutorial", altra, "partita-3"))), primitiva);
        }
    }

    @Test
    void theWrappersGoToTheComputersOfChiAndAimAtTheSeatsOfVerso() throws Exception {
        Pacchetto p = leggi(tutorial("tutorial", bersagli("['computer']", "['computer']"), "partita-3"));
        Map<Integer, UnaryOperator<BotPolicy>> w = CareerBersagli.politiche(p, List.of("m3", "b"), "mara", List.of("spazienzio", "piera"));
        assertEquals(Set.of(1, 2), w.keySet(), "every computer, never the player");
        assertTrue(CareerBersagli.politiche(p, List.of("m3"), "mara", List.of("spazienzio", "piera")).isEmpty(), "no Bersagli, no wrapper");
        Pacchetto piera = leggi(tutorial("tutorial", bersagli("['piera']", "['giocatore']"), "partita-3"));
        assertEquals(Set.of(2), CareerBersagli.politiche(piera, List.of("b"), "mara", List.of("spazienzio", "piera")).keySet());
        assertEquals(Set.of(1), CareerBersagli.politiche(piera, List.of("b"), "spazienzio", List.of("piera", "mara")).keySet());
        // A duel, or two Bersagli on one seat (R08a (6)): refused when the match starts.
        IllegalStateException duel = assertThrows(IllegalStateException.class,
                () -> CareerBersagli.politiche(p, List.of("b"), "mara", List.of("spazienzio")));
        assertEquals("b: solo in tutti contro tutti", duel.getMessage());
        ObjectNode due = tutorial("tutorial", bersagli("['computer']", "['computer']"), "partita-3");
        ((ObjectNode) due.get("modificatori")).set("c", bersagli("['piera']", "['giocatore']").put("id", "c"));
        Pacchetto dueP = leggi(due);
        assertThrows(IllegalStateException.class, () -> CareerBersagli.politiche(dueP, List.of("b", "c"), "mara", List.of("spazienzio", "piera")));
        // The wrapper refuses a live Difficile or Maestro (the game attaches those by type) and a second wrapper.
        PlayerFactoryServiceImpl players = players();
        assertThrows(IllegalArgumentException.class, () -> w.get(1).apply(players.policies().policyFor(ComLevel.DIFFICILE, live.set().characterOf("starter-spazienzio"))));
        assertThrows(IllegalArgumentException.class, () -> w.get(1).apply(w.get(2).apply(players.policies().policyFor(ComLevel.FACILE, "x"))));
    }

    private static PlayerFactoryServiceImpl players() {
        CardKeywordsRepository keywords = mock(CardKeywordsRepository.class);
        CardKeywordsRecord keyword = mock(CardKeywordsRecord.class);
        when(keyword.getHtml()).thenReturn("keyword");
        when(keywords.findById(anyString())).thenReturn(Optional.of(keyword));
        return new PlayerFactoryServiceImpl(live, new CharacterFactoryServiceImpl(live, mock(ViewExtractorService.class)),
                mock(UserDecksRepository.class), new CardFactoryServiceImpl(live, keywords));
    }

    /** The FFA from Mara, Spazienzio and Piera at Facile, with the wrappers of {@code chi} and {@code verso}. */
    private static Game ffa(String chi, String verso) throws Exception {
        Pacchetto p = leggi(tutorial("tutorial", bersagli(chi, verso), "partita-3"));
        Map<Integer, UnaryOperator<BotPolicy>> w = CareerBersagli.politiche(p, List.of("b"), "mara", List.of("spazienzio", "piera"));
        GameFactoryServiceImpl games = new GameFactoryServiceImpl(new MockEnvironment(), players(),
                new StaticListableBeanFactory().getBeanProvider(BozzaDraft.class));
        return games.craftCareerGame(ALICE, "starter-mara", null, List.of("starter-spazienzio", "starter-pino"), ComLevel.FACILE, Map.of(), w);
    }

    /** The FFA of {@code p} with {@code alleato} in the player's seat and {@code avversari} in order, at Facile, with its Bersagli. */
    private static Game ffa(Pacchetto p, List<String> ids, String alleato, List<String> avversari) {
        Map<Integer, UnaryOperator<BotPolicy>> w = CareerBersagli.politiche(p, ids, alleato, avversari);
        GameFactoryServiceImpl games = new GameFactoryServiceImpl(new MockEnvironment(), players(),
                new StaticListableBeanFactory().getBeanProvider(BozzaDraft.class));
        List<String> decks = new ArrayList<>();
        for (String a : avversari) decks.add(TutorialSeats.starter(a));
        return games.craftCareerGame(ALICE, TutorialSeats.starter(alleato), null, decks, ComLevel.FACILE, Map.of(), w);
    }

    @Test
    void perComputerVersoTheOneLeftBehindHitsThePlayerPieraTheOther() throws Exception {
        // DC45 (2): «chi: mara, spazienzio; verso: giocatore» and «chi: piera; verso: mara, spazienzio», on both paths of scene 3.
        ObjectNode t = tutorial("tutorial", bersagli("['mara','spazienzio']", "['giocatore']"), "partita-3");
        ((ObjectNode) t.get("modificatori")).set("c", bersagli("['piera']", "['mara','spazienzio']").put("id", "c"));
        for (JsonNode n : t.get("carriera").get("nodi"))
            for (JsonNode s : n.get("passi"))
                if ("partita-3".equals(s.path("id").asText())) ((ArrayNode) s.get("modificatori")).add("c");
        Pacchetto p = leggi(t);
        assertNull(motivo(p), "two Bersagli on different chi: different points (R08a (6))");
        for (List<String> table : List.of(List.of("mara", "spazienzio", "piera"), List.of("spazienzio", "mara", "piera"))) {
            List<String> avversari = table.subList(1, 3);
            assertEquals(Set.of(1, 2), CareerBersagli.politiche(p, List.of("b", "c"), table.get(0), avversari).keySet(), table.toString());
            Game g = ffa(p, List.of("m3", "b", "c"), table.get(0), avversari);
            List<Player> seats = seats(g);
            BotPlayer left = (BotPlayer) seats.get(1), piera = (BotPlayer) seats.get(2);
            Set<String> daLasciato = targets(g, left, 300), daPiera = targets(g, piera, 300);
            assertTrue(daLasciato.contains(ALICE), table + " " + daLasciato);
            assertFalse(daLasciato.contains(piera.getPlayerId()), table + " " + daLasciato);
            assertTrue(daPiera.contains(left.getPlayerId()), table + " " + daPiera);
            assertFalse(daPiera.contains(ALICE), table + " " + daPiera);
        }
    }

    private static List<Player> seats(Game g) { return new ArrayList<>(g.getPlayers().values()); }

    /** The targets of {@code n} choices of the computer {@code bot}, one generator each. */
    private static Set<String> targets(Game g, BotPlayer bot, int n) {
        Set<String> out = new HashSet<>();
        for (int i = 0; i < n; i++) {
            Move m = bot.chooseMove(g, new Random(i));
            out.add(m.getTargetId());
        }
        return out;
    }

    @Test
    void theComputersHitEachOtherAndTheLastOneTurnsOnThePlayer() throws Exception {
        Game g = ffa("['computer']", "['computer']");
        List<Player> seats = seats(g);
        BotPlayer spazienzio = (BotPlayer) seats.get(1), piera = (BotPlayer) seats.get(2);
        for (BotPlayer b : List.of(spazienzio, piera)) {
            assertEquals("BersagliPolicy", b.policyName());
            assertEquals(ComLevel.FACILE, b.level());
        }
        Set<String> daSpazienzio = targets(g, spazienzio, 300), daPiera = targets(g, piera, 300);
        assertFalse(daSpazienzio.contains(ALICE), daSpazienzio.toString());
        assertTrue(daSpazienzio.contains(piera.getPlayerId()), daSpazienzio.toString());
        assertFalse(daPiera.contains(ALICE), daPiera.toString());
        assertTrue(daPiera.contains(spazienzio.getPlayerId()), daPiera.toString());
        // Piera down: no target in verso for Spazienzio's cards, so as always (R03): he turns on the player.
        piera.getCharacter().getResources().put(Resource.HEALTH, 0);
        assertTrue(targets(g, spazienzio, 300).contains(ALICE));
    }

    @Test
    void cardByCardOnlyTheMovesAtOtherOpponentsGo() throws Exception {
        Game g = ffa("['computer']", "['computer']");
        List<Player> seats = seats(g);
        String spazienzio = seats.get(1).getPlayerId(), piera = seats.get(2).getPlayerId();
        List<LegalMove> legal = BotView.of(g, spazienzio).legalMoves();
        List<LegalMove> left = CareerBersagli.filtra(legal, Set.of(piera));
        assertFalse(left.isEmpty());
        for (LegalMove m : legal) {
            boolean atPiera = legal.stream().anyMatch(o -> o.getCard().getName().equals(m.getCard().getName()) && piera.equals(o.getTargetId()));
            boolean kept = left.contains(m);
            if (ALICE.equals(m.getTargetId())) assertEquals(!atPiera, kept, m.toString());
            else assertTrue(kept, "moves on oneself and at verso stay: " + m);
        }
        // Nobody in verso alive: everything stays.
        assertEquals(legal, CareerBersagli.filtra(legal, Set.of()));
        // verso the player: Spazienzio aims only at Alice when the card allows it.
        Game h = ffa("['spazienzio']", "['giocatore']");
        BotPlayer s = (BotPlayer) seats(h).get(1);
        Set<String> t = targets(h, s, 300);
        assertFalse(t.contains(seats(h).get(2).getPlayerId()), t.toString());
        assertTrue(t.contains(ALICE), t.toString());
        assertEquals("RandomPolicy", ((BotPlayer) seats(h).get(2)).policyName(), "Piera is not in chi");
    }

    @Test
    void theWrapperChecksTheTable() throws Exception {
        Pacchetto p = leggi(tutorial("tutorial", bersagli("['computer']", "['computer']"), "partita-3"));
        // A wrapper for a three-seat match on a two-seat table: refused, never a silent guess.
        BotPolicy wrapped = CareerBersagli.politiche(p, List.of("b"), "mara", List.of("spazienzio", "piera")).get(1)
                .apply(players().policies().policyFor(ComLevel.FACILE, "x"));
        GameFactoryServiceImpl games = new GameFactoryServiceImpl(new MockEnvironment(), players(),
                new StaticListableBeanFactory().getBeanProvider(BozzaDraft.class));
        Game duel = games.craftCareerGame(ALICE, "starter-mara", null, List.of("starter-spazienzio"), ComLevel.FACILE);
        String com = seats(duel).get(1).getPlayerId();
        BotView view = BotView.of(duel, com);
        assertThrows(IllegalStateException.class, () -> wrapped.choose(view, view.legalMoves(), new Random(1)));
    }
}
