package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.gsc.bm.career.model.Pacchetto;
import com.gsc.bm.model.game.bot.BotPolicy;
import com.gsc.bm.model.game.bot.BotView;
import com.gsc.bm.model.game.bot.LegalMove;
import com.gsc.bm.model.game.bot.LivePolicy;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.UnaryOperator;

/**
 * CA-1m2 (R08a, DC44 (1)): the encounter modifier {@code Bersagli}, applied for the tutorial only. In a match of all against all, the computers
 * named by {@code chi} choose their target only among the seats named by {@code verso} when the card allows it, otherwise as always (R03):
 * {@code {"primitiva": "Bersagli", "parametri": {"chi": [...], "verso": [...]}}}. {@code chi} never names the player.
 * <p>
 * Outside {@code model/**}: the computer chooses through its {@link BotPolicy} among the legal moves of its {@link BotView}; {@link BersagliPolicy}
 * wraps the policy of its level and removes, card by card, the moves at an opponent outside {@code verso} when the same card has a move at
 * a seat of {@code verso}. A card with no such move (every seat of {@code verso} down, no item to aim at there) keeps all its moves: the
 * fallback of R08a («altrimenti come sempre»). Moves on oneself or one's own items are never touched. The level's policy then chooses among
 * what is left, with the same view and the same generator. Pure functions, plus the stateless policy.
 */
public final class CareerBersagli {

    static final String BERSAGLI = "Bersagli";
    /** The target of a move on oneself or on one's own item ({@code BotView}). */
    private static final String SELF = "SELF";

    private CareerBersagli() {}

    /**
     * Why the {@code Bersagli} {@code id} cannot be applied as the package resolves it, or null: {@code chi} and {@code verso} non-empty lists
     * of seats, {@code chi} never {@code giocatore}, and only in a match of all against all ({@code ffa}).
     */
    static String forma(Pacchetto p, String id, boolean ffa) {
        JsonNode par = p.modificatori.get(id).path("parametri");
        String q = id + ": ";
        String chi = posti(par.path("chi")), verso = posti(par.path("verso"));
        if (chi != null) return q + "chi, " + chi;
        if (verso != null) return q + "verso, " + verso;
        for (JsonNode s : par.path("chi")) if (CareerDecks.GIOCATORE.equals(s.textValue())) return q + "chi non è mai il giocatore";
        if (!ffa) return q + "solo in tutti contro tutti";
        return null;
    }

    private static String posti(JsonNode posti) {
        if (!posti.isArray() || posti.size() == 0) return "serve almeno un posto";
        for (JsonNode s : posti) if (!s.isTextual() || s.textValue().isEmpty()) return "un posto è un testo";
        return null;
    }

    /**
     * The wrapper of the policy of every computer a {@code Bersagli} of the match names, by seat (0 the player, never there; then the opponents
     * in order); empty without {@code Bersagli}. Two {@code Bersagli} on one seat (R08a (6)), or one in a duel, are an
     * {@link IllegalStateException} (the playability refuses such a career first).
     */
    static Map<Integer, UnaryOperator<BotPolicy>> politiche(Pacchetto p, List<String> modificatori, String alleato, List<String> avversari) {
        Map<Integer, UnaryOperator<BotPolicy>> out = new TreeMap<>();
        int seats = avversari.size() + 1;
        for (String id : modificatori) {
            if (!BERSAGLI.equals(CareerDecks.primitiva(p, id))) continue;
            String motivo = forma(p, id, avversari.size() >= 2);
            if (motivo != null) throw new IllegalStateException(motivo);
            JsonNode par = p.modificatori.get(id).path("parametri");
            Set<Integer> verso = new TreeSet<>();
            for (int seat = 0; seat < seats; seat++)
                if (CareerDecks.siede(par.path("verso"), seat == 0, seat == 0 ? alleato : avversari.get(seat - 1))) verso.add(seat);
            for (int seat = 1; seat < seats; seat++) {
                if (!CareerDecks.siede(par.path("chi"), false, avversari.get(seat - 1))) continue;
                int own = seat;
                List<Integer> v = List.copyOf(verso);
                if (out.put(seat, inner -> new BersagliPolicy(inner, own, v, seats)) != null)
                    throw new IllegalStateException(id + ": due modificatori Bersagli sullo stesso posto (R08a (6))");
            }
        }
        return out;
    }

    /**
     * The legal moves left by {@code verso} (player ids): for each card, if one of its moves aims at a seat of {@code verso}, its moves at the
     * other opponents go; otherwise the card keeps them all. Never empty when {@code legal} is not.
     */
    static List<LegalMove> filtra(List<LegalMove> legal, Set<String> verso) {
        Set<String> carteVerso = new HashSet<>();
        for (LegalMove m : legal)
            if (!SELF.equals(m.getTargetId()) && verso.contains(m.getTargetId())) carteVerso.add(m.getCard().getName());
        List<LegalMove> out = new ArrayList<>(legal.size());
        for (LegalMove m : legal) {
            boolean altrove = !SELF.equals(m.getTargetId()) && !verso.contains(m.getTargetId());
            if (altrove && carteVerso.contains(m.getCard().getName())) continue;
            out.add(m);
        }
        return out;
    }

    /**
     * The policy of a computer under {@code Bersagli}: the moves left by {@link #filtra}, then the policy of its level. {@code seat} is its seat
     * and {@code verso} the seats it aims at, resolved on the view: the opponents of {@link BotView} are the other seats in the order of the
     * match. Stateless and serializable, like every policy. A live Difficile or Maestro ({@link LivePolicy}) is not wrapped: the game attaches
     * those by their type, and the tutorial plays at Facile (R01 2.7).
     */
    public static final class BersagliPolicy implements BotPolicy {
        private static final long serialVersionUID = 1L;
        private final BotPolicy inner;
        private final int seat, seats;
        private final List<Integer> verso;

        BersagliPolicy(BotPolicy inner, int seat, List<Integer> verso, int seats) {
            if (inner instanceof LivePolicy) throw new IllegalArgumentException("Bersagli non avvolge un computer Difficile o Maestro");
            if (inner instanceof BersagliPolicy) throw new IllegalArgumentException("due modificatori Bersagli sullo stesso posto (R08a (6))");
            this.inner = Objects.requireNonNull(inner);
            this.seat = seat;
            this.verso = List.copyOf(verso);
            this.seats = seats;
        }

        @Override
        public LegalMove choose(BotView view, List<LegalMove> legalMoves, Random random) {
            List<BotView.Opponent> opponents = view.getOpponents();
            if (opponents.size() + 1 != seats) throw new IllegalStateException("Bersagli: " + seats + " posti attesi, " + (opponents.size() + 1) + " al tavolo");
            Set<String> ids = new HashSet<>();
            for (int s : verso) {
                if (s == seat) continue;
                ids.add(opponents.get(s < seat ? s : s - 1).getSeat().getPlayerId());
            }
            return inner.choose(view, filtra(legalMoves, ids), random);
        }
    }
}
