package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gsc.bm.career.model.Pacchetto;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static com.gsc.bm.career.CareerTestSupport.JSON;
import static com.gsc.bm.career.CareerTestSupport.bytes;
import static com.gsc.bm.career.CareerTestSupport.json;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * CA-0f, F1: the package reader. The jar carries the packages of tools/carriere/pacchetti byte for byte, with their SHA-256; a package
 * of an unknown shape or format, or broken, is not offered and the others still are.
 */
class CareerPackageReaderTest {

    private static final Path SORGENTE = Path.of("..", "tools", "carriere", "pacchetti");

    @Test
    void theJarOffersTheCommittedPackagesWithTheirSha256() throws Exception {
        Map<String, Pacchetto> offerti = new CareerPackages().all();
        assertEquals(List.of("principale", "prova", "tutorial"), new ArrayList<>(offerti.keySet()));
        for (Pacchetto p : offerti.values()) {
            byte[] file = Files.readAllBytes(SORGENTE.resolve(p.id + ".json"));
            assertEquals(CareerPackageReader.sha256(file), p.impronta, p.id + ": impronta del file");
            assertEquals(2, p.forma);
            assertEquals("1.0", p.formato); // CA-0f F6: formato 1.0 (F13)
            assertEquals(JSON.readTree(file).get("versione").asInt(), p.versione);
            assertEquals(p.id, p.carriera.id);
        }
        // The SHA-256 is the plain one of the bytes («abc» is the FIPS 180-2 example).
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                CareerPackageReader.sha256("abc".getBytes(StandardCharsets.US_ASCII)));
    }

    private static JsonNode prova() throws Exception {
        return JSON.readTree(Files.readAllBytes(SORGENTE.resolve("prova.json")));
    }

    private static byte[] cambiato(Consumer<ObjectNode> cambio) throws Exception {
        ObjectNode p = (ObjectNode) prova();
        cambio.accept(p);
        return bytes(p);
    }

    private static ObjectNode primoPasso(ObjectNode p) {
        return (ObjectNode) p.get("carriera").get("nodi").get(0).get("passi").get(0);
    }

    @Test
    void anInvalidPackageIsNotOfferedAndTheOthersAre() throws Exception {
        Map<String, byte[]> files = new LinkedHashMap<>();
        files.put("a-rotto.json", "{\"pacchetto\": 2,".getBytes(StandardCharsets.UTF_8));
        files.put("b-forma.json", cambiato(p -> p.put("pacchetto", 3)));
        files.put("c-formato.json", cambiato(p -> p.put("formato", "0.3"))); // CA-0f F6: the format before 1.0 is not read
        files.put("d-passo.json", cambiato(p -> primoPasso(p).put("tipo", "danza")));
        files.put("e-nodo.json", cambiato(p -> ((ObjectNode) p.get("carriera")).put("inizio", "nodo-z")));
        files.put("f-buono.json", bytes(prova()));
        files.put("g-doppio.json", cambiato(p -> p.put("versione", 9)));
        CareerPackages packages = CareerPackages.da(files);
        assertEquals(List.of("prova"), new ArrayList<>(packages.all().keySet()));
        assertEquals(1, packages.get("prova").orElseThrow().versione, "il primo con quell'id resta");
    }

    @Test
    void theReaderSaysWhereThePackageIsWrong() throws Exception {
        assertMessaggio("$.pacchetto: forma 3 sconosciuta", cambiato(p -> p.put("pacchetto", 3)));
        assertMessaggio("$.formato: formato 0.4 sconosciuto", cambiato(p -> p.put("formato", "0.4")));
        // F5: rarity and milestone outside their lists.
        assertMessaggio("$.carriera.nodi[1].passi[5].carta: carta sconosciuta: epica", cambiato(p -> ((ObjectNode) p.get("carriera").get("nodi").get(1).get("passi").get(5)).put("carta", "epica")));
        assertMessaggio("passi[0].tappa: tappa sconosciuta: pvp", cambiato(p -> ((ArrayNode) p.get("carriera").get("nodi").get(0).get("passi")).insert(0, json("{'tipo':'tappa','tappa':'pvp','riga':1}"))));
        assertMessaggio("$.carriera.formato: formato 0.1 sconosciuto", cambiato(p -> ((ObjectNode) p.get("carriera")).put("formato", "0.1")));
        assertMessaggio("$.carriera.id: «altra» diverso", cambiato(p -> ((ObjectNode) p.get("carriera")).put("id", "altra")));
        assertMessaggio("$.carriera.nodi[0].passi[0].tipo: passo sconosciuto: danza", cambiato(p -> primoPasso(p).put("tipo", "danza")));
        assertMessaggio("$.carriera.inizio: nodo sconosciuto: nodo-z", cambiato(p -> ((ObjectNode) p.get("carriera")).put("inizio", "nodo-z")));
        assertMessaggio("destinazione verso un nodo sconosciuto: nodo-z", cambiato(p ->
                ((ObjectNode) p.get("carriera").get("nodi").get(0).get("uscita")).set("verso", json("{'nodo':'nodo-z'}"))));
        assertMessaggio("condizione sconosciuta", cambiato(p ->
                ((ArrayNode) p.get("carriera").get("nodi").get(0).get("passi")).insert(0, json("{'tipo':'narrazione','testo':'t','riga':1,'se':{'forse':'x'}}"))));
        assertMessaggio("$.versione: atteso un intero", cambiato(p -> p.put("versione", "1")));
        assertMessaggio("JSON non leggibile", "[".getBytes(StandardCharsets.UTF_8));
    }

    /** CA-1m (R08a 2.7): the shape of a Mazzo is read with the package; one that breaks it makes the package not offered. */
    @Test
    void theShapeOfAMazzoIsReadWithThePackage() throws Exception {
        CareerPackageReader.leggi(bytes(CareerTestSupport.tutorialConMazzo()));
        assertMessaggio("$.modificatori.m1.liste.starter-spazienzio: 5 carte, fuori dai limiti (da 6 a 19)", conMazzo(m ->
                ((ObjectNode) m.get("m1").get("liste")).set("starter-spazienzio",
                        json("{'bruiser.Glare':2,'bruiser.SuperImpact':2,'bruiser.SeagullFly':1}"))));
        assertMessaggio("$.modificatori.m3.liste.starter-mara: 20 carte, fuori dai limiti (da 6 a 19)", conMazzo(m ->
                ((ObjectNode) m.get("m3").get("liste").get("starter-mara")).put("base.mara.Slalom", 10)));
        assertMessaggio("$.modificatori.m2.liste.starter-pino.base.com.Spintone: copie, almeno 1", conMazzo(m ->
                ((ObjectNode) m.get("m2").get("liste").get("starter-pino")).put("base.com.Spintone", 0)));
        assertMessaggio("$.modificatori.m1.parametri.chi: serve almeno un posto", conMazzo(m ->
                ((ObjectNode) m.get("m1").get("parametri")).putArray("chi")));
        assertMessaggio("$.modificatori.m1.liste: serve almeno una lista", conMazzo(m -> ((ObjectNode) m.get("m1")).remove("liste")));
    }

    private static byte[] conMazzo(Consumer<ObjectNode> cambio) {
        ObjectNode p = CareerTestSupport.tutorialConMazzo();
        cambio.accept((ObjectNode) p.get("modificatori"));
        return bytes(p);
    }

    private static void assertMessaggio(String atteso, byte[] pacchetto) {
        CareerPackageReader.PacchettoNonValido e = assertThrows(CareerPackageReader.PacchettoNonValido.class, () -> CareerPackageReader.leggi(pacchetto));
        assertTrue(e.getMessage().contains(atteso), e.getMessage());
    }
}
