package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.gsc.bm.model.game.bot.ComLevel;

import java.util.List;
import java.util.Set;

/**
 * CA-0f, F3 (DC12, E12): what a career match gave, read from the events of its archive (docs/match-archive.md). Pure functions: the same
 * events give the same answer, also after a stop.
 */
final class CareerOutcome {

    static final String VITTORIA = "vittoria", SCONFITTA = "sconfitta", PAREGGIO = "pareggio", FORFAIT = "forfait", RIAVVIO = "riavvio";
    /** The outcome reason of the technical draw at restart (R06, MatchEventRepository.finalizeInterrupted). */
    static final String RIAVVIO_SERVER = "riavvio server";
    /** E12: a match is valid with at least this many player turns, at Normale or above. */
    static final int TURNI_VALIDI = 3;
    static final String VALIDA = "valida";
    private static final Set<ComLevel> LIVELLI_VALIDI = Set.of(ComLevel.NORMALE, ComLevel.DIFFICILE, ComLevel.MAESTRO);

    private CareerOutcome() {}

    /**
     * The outcome for {@code human} from the data of the OUTCOME event: {@code riavvio} for the technical draw at restart; {@code forfait}
     * if the human left or ran out of time; {@code vittoria} if the human is the winner; {@code pareggio} without a winner;
     * {@code sconfitta} otherwise.
     */
    static String esito(JsonNode outcome, String human) {
        if (RIAVVIO_SERVER.equals(outcome.path("outcomeReason").asText(null))) return RIAVVIO;
        if (outcome.path("forfeits").has(human)) return FORFAIT;
        JsonNode winner = outcome.path("outcome").path("winner");
        if (winner.isTextual()) return human.equals(winner.textValue()) ? VITTORIA : SCONFITTA;
        return PAREGGIO;
    }

    /** Only a victory wins the match for the story; defeat, draw, leave and forfeit lose it (DC12); a restart gives nothing (null). */
    static Boolean vinta(String esito) { return RIAVVIO.equals(esito) ? null : VITTORIA.equals(esito); }

    /**
     * E12: the player turns, a pure function of the events: a MOVE_ACCEPTED of {@code human} followed by a ROUND_COMMITTED counts one,
     * also if the move was then voided by a card. A move with no round after it (the match ended by a leave first) does not count.
     */
    static int turni(List<JsonNode> events, String human) {
        int turni = 0;
        boolean mossa = false;
        for (JsonNode e : events) {
            String kind = e.path("kind").asText();
            if ("MOVE_ACCEPTED".equals(kind) && human.equals(e.path("data").path("playerId").asText(null))) mossa = true;
            else if ("ROUND_COMMITTED".equals(kind) && mossa) {
                turni++;
                mossa = false;
            }
        }
        return turni;
    }

    /** E12: null if valid; otherwise why not. The level comes first: a match below Normale is never valid. */
    static String nonValida(int turni, ComLevel livello) {
        if (!LIVELLI_VALIDI.contains(livello)) return "livello sotto Normale";
        if (turni < TURNI_VALIDI) return "meno di " + TURNI_VALIDI + " turni del giocatore";
        return null;
    }
}
