package com.gsc.bm.career;

import com.gsc.bm.career.model.Carriera;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.gsc.bm.career.CareerTestSupport.STARTERS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** CA-0f, F3 (DC17 (5), R01 2.5): which careers can be played, and why not; the cast read from the jar. */
class CareerPlayabilityTest {

    private static Carriera carriera(String id) { return new CareerPackages().get(id).orElseThrow().carriera; }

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
        assertNull(CareerPlayability.motivo(carriera("prova"), starters));
        assertNull(CareerPlayability.motivo(carriera("tutorial"), starters));
        assertEquals("modificatori di incontro non ancora applicati: ce-l-hanno-tutti-con-te, ha-comprato-il-mazzo, ha-letto-i-tuoi-messaggi, "
                        + "il-cane-difende-le-sue-cose, la-cantina-e-buia, societa-apri-e-chiudi; personaggi senza starter nel set: duccio, sergio",
                CareerPlayability.motivo(carriera("principale"), starters));
    }

    @Test
    void everyWayAMatchNamesACharacterIsRead() {
        // The trial career names Mara and Spazienzio directly, and Piera's opponent through the mark «alleato».
        for (String missing : List.of("mara", "spazienzio", "piera")) {
            Map<String, String> starters = new LinkedHashMap<>(CareerTestSupport.cast().starters());
            starters.remove(missing);
            assertEquals("personaggi senza starter nel set: " + missing, CareerPlayability.motivo(carriera("prova"), starters), missing);
        }
        // The tutorial's third match is «gli altri fra» Mara, Spazienzio and Piera, with the player from a mark.
        Map<String, String> starters = new LinkedHashMap<>(CareerTestSupport.cast().starters());
        starters.remove("piera");
        assertTrue(CareerPlayability.motivo(carriera("tutorial"), starters).endsWith(": piera"));
        starters = new LinkedHashMap<>(CareerTestSupport.cast().starters());
        starters.remove("celestina");
        assertNull(CareerPlayability.motivo(carriera("tutorial"), starters), "the tutorial never names Celestina");
    }
}
