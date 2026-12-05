package com.gsc.bm.economy;

import com.fasterxml.jackson.databind.JsonNode;
import com.gsc.bm.model.game.bot.ComLevel;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * EC-1b (R06a 2.6, E11 (3), E12): which matches give rewards and what a quick or open match gave, read from the events of its archive
 * (docs/match-archive.md). Pure functions: the same events give the same answer, also after a stop.
 * <p>
 * <b>Validity, in one place for the economy.</b> A quick or open match against the computer is valid with at least {@link #VALID_TURNS}
 * player turns and every computer at Normale or above ({@link #notValid}). A career match is not judged here: the career already wrote its
 * validity on CAR002 with the same rule (CareerOutcome, R06a), and its facts follow that row, so the economy reads {@code N_VALID} and the
 * ladder never disagrees with the facts. The tutorial exception of DC42 (wins against Facile valid) is a career rule: CA-1m adds it where
 * the career judges its rows, and this class needs no change, because quick and open have no tutorial.
 */
final class MatchValidity {

    static final String VITTORIA = "vittoria", SCONFITTA = "sconfitta", PAREGGIO = "pareggio", FORFAIT = "forfait", RIAVVIO = "riavvio";
    /** The outcome reason of the technical draw at restart (R06, MatchEventRepository.finalizeInterrupted). */
    static final String RESTART = "riavvio server";
    /** R06a: valid with at least this many player turns. */
    static final int VALID_TURNS = 3;
    private static final Set<ComLevel> VALID_LEVELS = Set.of(ComLevel.NORMALE, ComLevel.DIFFICILE, ComLevel.MAESTRO);
    /** E11 (3): the modes that give rewards for now; 1v1 and FFA quick with PV-1. */
    static final Set<String> REWARDED_MODES = Set.of("quick1vCom", "open1vCom", "career1vCom", "careerFfa");

    private MatchValidity() {}

    static boolean career(String mode) { return mode.startsWith("career"); }

    /**
     * The outcome for {@code human} from the data of the OUTCOME event: {@code riavvio} for the technical draw at restart; {@code forfait}
     * if the human left or ran out of time; {@code vittoria} if the human is the winner; {@code pareggio} without a winner;
     * {@code sconfitta} otherwise.
     */
    static String outcome(JsonNode outcome, String human) {
        if (RESTART.equals(outcome.path("outcomeReason").asText(null))) return RIAVVIO;
        if (outcome.path("forfeits").has(human)) return FORFAIT;
        JsonNode winner = outcome.path("outcome").path("winner");
        if (winner.isTextual()) return human.equals(winner.textValue()) ? VITTORIA : SCONFITTA;
        return PAREGGIO;
    }

    /** The ladder result of an outcome (ECO001.T_RESULT): draw and forfeit count as defeats (R06a), the draw kept as such. */
    static String result(String outcome) {
        if (VITTORIA.equals(outcome)) return VITTORIA;
        if (PAREGGIO.equals(outcome)) return PAREGGIO;
        return SCONFITTA;
    }

    /**
     * The player turns: a MOVE_ACCEPTED of {@code human} followed by a ROUND_COMMITTED counts one, also if the move was then voided by a
     * card. A move with no round after it (the match ended by a leave first) does not count.
     */
    static int turns(List<JsonNode> events, String human) {
        int turns = 0;
        boolean move = false;
        for (JsonNode e : events) {
            String kind = e.path("kind").asText();
            if ("MOVE_ACCEPTED".equals(kind) && human.equals(e.path("data").path("playerId").asText(null))) move = true;
            else if ("ROUND_COMMITTED".equals(kind) && move) {
                turns++;
                move = false;
            }
        }
        return turns;
    }

    /** The level of every computer, from {@code configuration.computers} of the INITIAL (null outside the live game). */
    static List<String> levels(JsonNode initial) {
        List<String> out = new ArrayList<>();
        for (JsonNode c : initial.path("data").path("configuration").path("computers"))
            out.add(c.path("level").isTextual() ? c.path("level").textValue() : null);
        return out;
    }

    /** R06a: null if valid; otherwise why not. The level comes first: a match below Normale is never valid. */
    static String notValid(int turns, List<String> levels) {
        if (levels.isEmpty()) return "nessun computer";
        for (String level : levels) {
            ComLevel l;
            try { l = level == null ? null : ComLevel.valueOf(level); }
            catch (IllegalArgumentException e) { l = null; }
            if (l == null || !VALID_LEVELS.contains(l)) return "livello sotto Normale";
        }
        if (turns < VALID_TURNS) return "meno di " + VALID_TURNS + " turni del giocatore";
        return null;
    }
}
