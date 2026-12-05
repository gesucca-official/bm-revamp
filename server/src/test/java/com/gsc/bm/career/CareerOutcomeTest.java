package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.gsc.bm.model.game.bot.ComLevel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.gsc.bm.career.CareerTestSupport.json;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** CA-0f, F3 (DC12, E12): outcome, player turns and validity of a career match, as pure functions of its archived events. */
class CareerOutcomeTest {

    private static JsonNode outcome(String winner, String forfeits, String reason) {
        return json("{'outcomeReason':" + (reason == null ? "null" : "'" + reason + "'") + ",'forfeits':" + forfeits
                + ",'outcome':{'over':true,'result':'" + (winner == null ? "draw" : "win") + "','winner':"
                + (winner == null ? "null" : "'" + winner + "'") + "}}");
    }

    @Test
    void theOutcomeIsTheHumansAndOnlyAVictoryWinsTheMatchForTheStory() {
        assertEquals("vittoria", CareerOutcome.esito(outcome("alice", "{}", "combat"), "alice"));
        assertEquals("sconfitta", CareerOutcome.esito(outcome("ComPlayer_1", "{}", "combat"), "alice"));
        assertEquals("pareggio", CareerOutcome.esito(outcome(null, "{}", "combat"), "alice"));
        // A leave or a timeout of the human is a forfeit, whoever the engine names as winner.
        assertEquals("forfait", CareerOutcome.esito(outcome("ComPlayer_1", "{'alice':'leave'}", "leave"), "alice"));
        assertEquals("forfait", CareerOutcome.esito(outcome(null, "{'alice':'move timeout'}", "timeout"), "alice"));
        // Another seat's forfeit is not the human's.
        assertEquals("vittoria", CareerOutcome.esito(outcome("alice", "{'ComPlayer_1':'leave'}", "leave"), "alice"));
        // The technical draw at restart (R06, MatchEventRepository.finalizeInterrupted) has no players and gives nothing.
        assertEquals("riavvio", CareerOutcome.esito(json("{'gameId':'g','mode':'career1vCom','outcomeReason':'riavvio server',"
                + "'outcome':{'over':true,'result':'draw','winner':null}}"), "alice"));
        assertEquals(Boolean.TRUE, CareerOutcome.vinta("vittoria"));
        for (String lost : List.of("sconfitta", "pareggio", "forfait")) assertEquals(Boolean.FALSE, CareerOutcome.vinta(lost), lost);
        assertNull(CareerOutcome.vinta("riavvio"));
    }

    private static JsonNode event(String kind, String player) {
        return json("{'kind':'" + kind + "','data':{" + (player == null ? "" : "'playerId':'" + player + "'") + "}}");
    }

    @Test
    void aPlayerTurnIsAMoveOfTheHumanFollowedByAResolvedRound() {
        List<JsonNode> e = new ArrayList<>(List.of(event("INITIAL", null)));
        assertEquals(0, CareerOutcome.turni(e, "alice"));
        for (int i = 0; i < 3; i++) {
            e.add(event("MOVE_ACCEPTED", "alice"));
            e.add(event("ROUND_READY", null));
            e.add(event("ENGINE_REPORT", null));
            e.add(event("ROUND_COMMITTED", null));
            e.add(event("COMMAND_COMMITTED", null));
        }
        assertEquals(3, CareerOutcome.turni(e, "alice"));
        // A round the human did not move in (dead in a free-for-all, the computers go on) does not count.
        e.add(event("ROUND_COMMITTED", null));
        e.add(event("ROUND_COMMITTED", null));
        assertEquals(3, CareerOutcome.turni(e, "alice"));
        // Another player's move does not count; a move never resolved (the match ended by a leave first) does not either.
        e.add(event("MOVE_ACCEPTED", "bob"));
        e.add(event("ROUND_COMMITTED", null));
        e.add(event("MOVE_ACCEPTED", "alice"));
        e.add(event("FORFEIT", "alice"));
        e.add(event("OUTCOME", null));
        assertEquals(3, CareerOutcome.turni(e, "alice"));
        assertEquals(1, CareerOutcome.turni(e, "bob"));
        // The same events give the same count: also when read again after a stop.
        assertEquals(CareerOutcome.turni(new ArrayList<>(e), "alice"), CareerOutcome.turni(e, "alice"));
    }

    @Test
    void aMatchIsValidWithThreePlayerTurnsAtNormaleOrAbove() {
        assertEquals("meno di 3 turni del giocatore", CareerOutcome.nonValida(0, ComLevel.NORMALE));
        assertEquals("meno di 3 turni del giocatore", CareerOutcome.nonValida(2, ComLevel.NORMALE));
        for (ComLevel level : List.of(ComLevel.NORMALE, ComLevel.DIFFICILE, ComLevel.MAESTRO)) {
            assertNull(CareerOutcome.nonValida(3, level), level.name());
            assertNull(CareerOutcome.nonValida(40, level), level.name());
        }
        assertEquals("livello sotto Normale", CareerOutcome.nonValida(3, ComLevel.FACILE));
        assertEquals("livello sotto Normale", CareerOutcome.nonValida(0, ComLevel.FACILE));
        assertTrue(CareerOutcome.TURNI_VALIDI == 3);
        assertFalse(CareerService.premi("prova"));
        assertTrue(CareerService.premi("principale"));
    }

    /** CA-1m (R06a 2.7, DC42, DC43 (6)): the one exception, a tutorial victory at Facile with at least 3 turns. */
    @Test
    void theTutorialVictoryAtFacileIsTheOneException() {
        assertNull(CareerOutcome.nonValida(3, ComLevel.FACILE, true, "vittoria"));
        assertEquals("meno di 3 turni del giocatore", CareerOutcome.nonValida(2, ComLevel.FACILE, true, "vittoria"));
        for (String esito : List.of("sconfitta", "pareggio", "forfait"))
            assertEquals("livello sotto Normale", CareerOutcome.nonValida(5, ComLevel.FACILE, true, esito), esito);
        assertEquals("livello sotto Normale", CareerOutcome.nonValida(5, ComLevel.FACILE, false, "vittoria"));
        assertNull(CareerOutcome.nonValida(3, ComLevel.NORMALE, true, "sconfitta"), "the general rule holds in the tutorial too");
        assertTrue(CareerService.tutorial("tutorial"));
        assertFalse(CareerService.tutorial("principale"));
        assertEquals(ComLevel.FACILE, CareerMatches.livello("tutorial"));
        assertEquals(ComLevel.NORMALE, CareerMatches.livello("principale"));
        assertEquals(ComLevel.NORMALE, CareerMatches.livello("prova"));
    }
}
