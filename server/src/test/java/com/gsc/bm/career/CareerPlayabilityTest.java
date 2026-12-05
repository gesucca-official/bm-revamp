package com.gsc.bm.career;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gsc.bm.career.model.Pacchetto;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.gsc.bm.career.CareerTestSupport.STARTERS;
import static com.gsc.bm.career.CareerTestSupport.json;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** CA-0f, F3 (DC17 (5), R01 2.5): which careers can be played, and why not; the cast read from the jar. */
class CareerPlayabilityTest {

    private static Pacchetto carriera(String id) { return new CareerPackages().get(id).orElseThrow(); }

    private static String motivo(Pacchetto p, Map<String, String> starters) {
        return CareerPlayability.motivo(p, starters, CareerTestSupport.cast().regular());
    }

    @Test
    void theCastGivesTheFiveCharactersWithAStarterAndNoneToTheOthers() {
        Map<String, String> expected = new LinkedHashMap<>();
        expected.put("mara", "starter-mara");
        expected.put("spazienzio", "starter-spazienzio");
        expected.put("piera", "starter-pino");
        expected.put("celestina", "starter-tossico");
        expected.put("beppe", "starter-gigi");
        assertEquals(expected, CareerTestSupport.cast().starters());
        // A starter that is not live is dropped (and logged): its character has none.
        CareerCast odd = CareerCast.of("{'personaggi':{'mara':{'starter':'starter-mara'},'sergio':{'starter':'starter-sergio'},'x':{}}}"
                .replace('\'', '"').getBytes(StandardCharsets.UTF_8), STARTERS);
        assertEquals(Map.of("mara", "starter-mara"), odd.starters());
        // A cast that cannot be read leaves every character without one; the server starts anyway.
        assertEquals(Map.of(), CareerCast.of("not json".getBytes(StandardCharsets.UTF_8), STARTERS).starters());
        assertEquals(Map.of(), CareerCast.of(null, STARTERS).starters());
    }

    @Test
    void theTrialAndTheTutorialCanBePlayedTheMainCareerSaysWhyNot() {
        Map<String, String> starters = CareerTestSupport.cast().starters();
        assertNull(motivo(carriera("prova"), starters));
        assertNull(motivo(carriera("tutorial"), starters));
        assertEquals("modificatori di incontro non ancora applicati: ce-l-hanno-tutti-con-te, ha-comprato-il-mazzo, ha-letto-i-tuoi-messaggi, "
                        + "il-cane-difende-le-sue-cose, la-cantina-e-buia, societa-apri-e-chiudi; personaggi senza starter nel set: duccio, sergio",
                motivo(carriera("principale"), starters));
    }

    /** CA-1m (R08a 2.7): Mazzo is applied; another primitive is not; a Mazzo that breaks R08a against the live starters is not valid. */
    @Test
    void mazzoIsAppliedAndChecked() throws Exception {
        Map<String, String> starters = CareerTestSupport.cast().starters();
        assertNull(motivo(conMazzo(m -> { }), starters), "the tutorial with its three Mazzo can be played");
        // Mixed: a Vista on partita-3 makes the career not playable, and only it is named (CA-1m2, DC44 (1): Bersagli, the example of
        // CA-1m, is now applied in the tutorial; CareerBersagliTest).
        assertEquals("modificatori di incontro non ancora applicati: vista", motivo(conMazzo(m -> {
            ObjectNode b = CareerTestSupport.mazzo("['computer']", "{}");
            b.put("primitiva", "Vista");
            b.remove("liste");
            m.set("vista", b);
        }, "vista"), starters));
        // A card that is not a regular card of the starter, more copies than the starter has, a list of no live starter.
        assertEquals("Mazzo non conforme a R08a, m1: bruiser.SuperImpact ha 3 copie, starter-spazienzio ne ha 2; "
                + "base.mara.Slalom non è una carta regolare di starter-spazienzio; lista di uno starter che non è nel set, starter-sergio",
                motivo(conMazzo(m -> {
                    ObjectNode l = (ObjectNode) m.get("m1").get("liste");
                    ((ObjectNode) l.get("starter-spazienzio")).put("base.mara.Slalom", 1).put("bruiser.SuperImpact", 3);
                    l.set("starter-sergio", json("{'x':6}"));
                }), starters));
        // A list missing for a starter that can sit in chi: in the FFA any of the three can be a computer; in partita-2 Piera by name.
        assertEquals("Mazzo non conforme a R08a, m3: manca la lista per starter-mara",
                motivo(conMazzo(m -> ((ObjectNode) m.get("m3").get("liste")).remove("starter-mara")), starters));
        assertEquals("Mazzo non conforme a R08a, m2: manca la lista per starter-pino",
                motivo(conMazzo(m -> ((ObjectNode) m.get("m2").get("liste")).remove("starter-pino")), starters));
        // A list for a starter that cannot sit there is not required, and not refused.
        assertNull(motivo(conMazzo(m -> ((ObjectNode) m.get("m1").get("liste")).set("starter-mara",
                m.get("m3").get("liste").get("starter-mara"))), starters));
    }

    /** The tutorial with its three Mazzo, changed; {@code extra} modifiers are added to partita-3. */
    private static Pacchetto conMazzo(java.util.function.Consumer<ObjectNode> cambio, String... extra) throws Exception {
        ObjectNode p = CareerTestSupport.tutorialConMazzo();
        cambio.accept((ObjectNode) p.get("modificatori"));
        for (com.fasterxml.jackson.databind.JsonNode n : p.get("carriera").get("nodi"))
            for (com.fasterxml.jackson.databind.JsonNode s : n.get("passi"))
                if ("partita-3".equals(s.path("id").asText()))
                    for (String e : extra) ((com.fasterxml.jackson.databind.node.ArrayNode) s.get("modificatori")).add(e);
        return CareerPackageReader.leggi(CareerTestSupport.bytes(p));
    }

    @Test
    void everyWayAMatchNamesACharacterIsRead() {
        // The trial career names Mara and Spazienzio directly, and Piera's opponent through the mark «alleato».
        for (String missing : List.of("mara", "spazienzio", "piera")) {
            Map<String, String> starters = new LinkedHashMap<>(CareerTestSupport.cast().starters());
            starters.remove(missing);
            assertEquals("personaggi senza starter nel set: " + missing, motivo(carriera("prova"), starters), missing);
        }
        // The tutorial's third match is «gli altri fra» Mara, Spazienzio and Piera, with the player from a mark.
        Map<String, String> starters = new LinkedHashMap<>(CareerTestSupport.cast().starters());
        starters.remove("piera");
        assertTrue(motivo(carriera("tutorial"), starters).endsWith(": piera"));
        starters = new LinkedHashMap<>(CareerTestSupport.cast().starters());
        starters.remove("celestina");
        assertNull(motivo(carriera("tutorial"), starters), "the tutorial never names Celestina");
    }
}
