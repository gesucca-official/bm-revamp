package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gsc.bm.career.model.Pacchetto;

import java.util.List;
import java.util.Map;

/**
 * CA-1m (DC43 (1)–(2)): the seat decks of the three tutorial matches as the server builds them, for the lists under measurement. The
 * committed tutorial package gets the three {@code Mazzo} of catalog 0.2 (m1 {@code chi: spazienzio}, m2 {@code chi: giocatore, piera},
 * m3 {@code chi: computer}) with the given lists, is read by {@link CareerPackageReader} (shape), checked by {@link CareerPlayability}
 * (conformity to R08a 2.7) and cut by {@link CareerDecks#mazzi}, the code {@code CareerMatches.play} uses. Test-side only.
 */
public final class TutorialSeats {

    private TutorialSeats() { }

    /** The {@code chi} of the three tutorial modifiers, as in catalog 0.2. */
    static final Map<String, String> CHI = Map.of("1", "['spazienzio']", "2", "['giocatore','piera']", "3", "['computer']");

    /** The starter of a tutorial character, from the cast. */
    public static String starter(String character) { return CareerTestSupport.cast().starters().get(character); }

    /**
     * The regular decks by seat (0 the player, then {@code avversari} in order) of tutorial match {@code partita} (1, 2 or 3); a seat absent
     * plays its whole starter. {@code lists} maps "1", "2", "3" to {starter: {binding: copies}}.
     */
    public static Map<Integer, List<String>> seats(Map<String, Map<String, Map<String, Integer>>> lists, int partita, String giocatore,
                                                   List<String> avversari) throws Exception {
        ObjectNode p = CareerTestSupport.tutorialConMazzo();
        ObjectNode m = (ObjectNode) p.get("modificatori");
        for (String k : List.of("1", "2", "3")) {
            if (!lists.containsKey(k)) throw new IllegalArgumentException("no lists for partita-" + k);
            m.set("m" + k, CareerTestSupport.mazzo(CHI.get(k), CareerTestSupport.JSON.writeValueAsString(lists.get(k)).replace('"', '\'')));
        }
        Pacchetto read = CareerPackageReader.leggi(CareerTestSupport.bytes(p));
        CareerCast cast = CareerTestSupport.cast();
        String motivo = CareerPlayability.motivo(read, cast.starters(), cast.regular());
        if (motivo != null) throw new IllegalArgumentException("lists not conforming: " + motivo);
        return CareerDecks.mazzi(read, List.of("m" + partita), giocatore, avversari, cast.starters()::get);
    }

    /** The lists of a JSON object {"1": {...}, "2": {...}, "3": {...}}. */
    @SuppressWarnings("unchecked")
    public static Map<String, Map<String, Map<String, Integer>>> lists(JsonNode node) {
        return CareerTestSupport.JSON.convertValue(node, Map.class);
    }
}
