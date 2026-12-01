package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.gsc.bm.career.engine.Motore;
import com.gsc.bm.career.engine.Stato;
import com.gsc.bm.career.model.Pacchetto;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static com.gsc.bm.career.CareerTestSupport.JSON;
import static com.gsc.bm.career.CareerTestSupport.applica;
import static com.gsc.bm.career.CareerTestSupport.schermata;
import static com.gsc.bm.career.CareerTestSupport.statoJson;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * CA-0f, F1: the Java engine replays every case of the conformance traces (tools/carriere/tracce/*.json, copied by pom.xml under
 * career-traces/) on the packages of the jar (careers/): after each move the same full state, the same events in order and the same
 * screen; a rejected move throws {@link Motore.MossaRifiutata} and changes nothing. The expected values are in the trace files and are
 * never rewritten here (tracce/README.md, «Cambiarle»). Run alone: see CONTRIBUTING.md.
 */
class CareerConformanceTest {

    /** The traces of each career, by file name. */
    private static Map<String, JsonNode> tracce() throws IOException {
        Map<String, JsonNode> out = new TreeMap<>();
        for (Map.Entry<String, byte[]> f : CareerTestSupport.risorse("classpath*:career-traces/*.json").entrySet())
            out.put(f.getKey(), JSON.readTree(f.getValue()));
        return out;
    }

    private static final CareerPackages PACCHETTI = new CareerPackages();

    @Test
    void theTracesAreOfThePackagesInTheJar() throws IOException {
        Map<String, JsonNode> tracce = tracce();
        assertEquals(List.of("principale.json", "prova.json", "tutorial.json"), new ArrayList<>(tracce.keySet()), "tracce lette");
        for (JsonNode t : tracce.values()) {
            Pacchetto p = PACCHETTI.get(t.get("carriera").asText()).orElse(null);
            assertNotNull(p, "pacchetto della traccia " + t.get("carriera"));
            assertEquals(List.of(1, p.id, p.versione), List.of(t.get("tracce").asInt(), t.get("carriera").asText(), t.get("versione").asInt()));
        }
    }

    @TestFactory
    List<DynamicTest> everyMoveOfEveryTrace() throws IOException {
        List<DynamicTest> out = new ArrayList<>();
        for (JsonNode t : tracce().values()) {
            String id = t.get("carriera").asText();
            for (JsonNode caso : t.get("casi"))
                out.add(DynamicTest.dynamicTest(id + ": " + caso.get("nome").asText(), () -> ripeti(id, caso)));
        }
        assertEquals(8, out.size(), "casi: 4 della prova, 1 del tutorial, 3 della principale");
        return out;
    }

    private static void ripeti(String id, JsonNode caso) {
        Pacchetto p = PACCHETTI.get(id).orElseThrow();
        Stato s = null;
        int i = 0;
        for (JsonNode m : caso.get("mosse")) {
            i++;
            JsonNode azione = m.get("azione");
            String dove = "mossa " + i + " (" + azione + ")";
            JsonNode prima = s == null ? null : JSON.valueToTree(s);
            final Stato s0 = s;
            if (m.path("rifiutata").asBoolean(false)) {
                assertThrows(Motore.MossaRifiutata.class, () -> applica(p.carriera, s0, azione), dove + ": doveva essere rifiutata");
                assertEquals(prima, s == null ? null : JSON.valueToTree(s), dove + ": stato di partenza modificato");
                continue;
            }
            Motore.Risultato r = applica(p.carriera, s, azione);
            assertEquals(prima, s == null ? null : JSON.valueToTree(s), dove + ": stato di partenza modificato");
            assertEquals(statoJson(m.get("stato")), statoJson(r.stato), dove + ": stato");
            assertEquals(m.get("eventi"), JSON.valueToTree(r.eventi), dove + ": eventi");
            assertEquals(m.get("schermata"), schermata(p.carriera, r.stato), dove + ": schermata");
            // The state saved by the server reads back the same, and so does the one the TS engine wrote.
            assertEquals(statoJson(r.stato), statoJson(JSON.convertValue(m.get("stato"), Stato.class)), dove + ": stato riletto");
            s = r.stato;
        }
        assertTrue(i > 0, "caso vuoto");
    }
}
