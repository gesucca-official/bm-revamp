package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gsc.bm.career.engine.Mappa;
import com.gsc.bm.career.engine.Stato;
import com.gsc.bm.career.model.Carriera;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static com.gsc.bm.career.CareerTestSupport.JSON;
import static com.gsc.bm.career.CareerTestSupport.canonico;
import static com.gsc.bm.career.CareerTestSupport.json;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * CA-0f, F1: the port of mappa.ts. The expected values are the SHA-256 of the canonical JSON (pacchetto.ts, {@code canonico}) that
 * the TS functions give on the committed packages: boxes, arcs and layout of each career, and the state of every box after each
 * accepted move of its traces. They were computed once with the TS engine (Node 24, the career tool's) on the packages and traces
 * of 1 December 2026; a new package version or new traces change them, a Java change must not. The layout of the «prova» is also
 * written out, to read.
 */
class CareerMapTest {

    private static final CareerPackages PACCHETTI = new CareerPackages();

    private static final Map<String, String[]> ATTESI = Map.of(
            "prova", new String[]{"f2931e60d441b35f84debbe5c05fabbdff32833a2439c5fd4d305b440e820e4f",
                    "98ab638a8d6eaa47d21bcf907df618cc3493a913029afa40910ab954460f1e88"},
            "tutorial", new String[]{"586cc53132ca10d029054665a39d0c0b1500e08542f6759b8c02f63314c6f0ed",
                    "ab55f6febadbc6ad04b697f2a8b62a2126589644c71046ef63ca50aa75a493fd"},
            "principale", new String[]{"df43573e838b95fbc8ca2aa7582facc8286ae9e4ff005026f74ab0422c97f3b8",
                    "20eca48389804b3f9b9c3cbc7e8c30fee2fd55ff589be4d8d1a18ebed07229d9"});

    private static String sha(String s) { return CareerPackageReader.sha256(s.getBytes(StandardCharsets.UTF_8)); }

    @Test
    void theMapIsTheOneOfTheTsEngine() throws Exception {
        Map<String, byte[]> tracce = CareerTestSupport.risorse("classpath*:career-traces/*.json");
        for (Map.Entry<String, String[]> e : ATTESI.entrySet()) {
            Carriera c = PACCHETTI.get(e.getKey()).orElseThrow().carriera;
            ObjectNode grafo = JSON.createObjectNode();
            grafo.set("caselle", JSON.valueToTree(Mappa.caselle(c)));
            grafo.set("archi", JSON.valueToTree(Mappa.archi(c)));
            grafo.set("disposizione", JSON.valueToTree(Mappa.disposizione(c)));
            assertEquals(e.getValue()[0], sha(canonico(grafo)), e.getKey() + ": caselle, archi e disposizione\n" + canonico(grafo));
            ArrayNode stati = JSON.createArrayNode();
            for (JsonNode caso : JSON.readTree(tracce.get(e.getKey() + ".json")).get("casi"))
                for (JsonNode m : caso.get("mosse"))
                    if (!m.path("rifiutata").asBoolean(false)) stati.add(JSON.valueToTree(Mappa.statiMappa(c, JSON.convertValue(m.get("stato"), Stato.class))));
            assertEquals(e.getValue()[1], sha(canonico(stati)), e.getKey() + ": stati della mappa lungo le tracce");
        }
    }

    @Test
    void theLayoutOfTheProva() {
        Carriera c = PACCHETTI.get("prova").orElseThrow().carriera;
        assertEquals(json("{'colonne':7,'posizione':{'fine:grappino-e-tornato':{'colonna':6,'riga':0},"
                + "'fine:grappino-scappa-di-nuovo':{'colonna':5,'riga':1},'nodo-a':{'colonna':0,'riga':0},'nodo-b':{'colonna':1,'riga':0},"
                + "'nodo-c':{'colonna':1,'riga':1},'nodo-d':{'colonna':3,'riga':0},'nodo-e':{'colonna':2,'riga':1},'nodo-f':{'colonna':4,'riga':0},"
                + "'nodo-g':{'colonna':5,'riga':0},'nodo-h':{'colonna':4,'riga':1}},'righe':2}"), JSON.valueToTree(Mappa.disposizione(c)));
    }
}
