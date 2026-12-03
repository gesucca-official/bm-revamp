package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gsc.bm.career.engine.Account;
import com.gsc.bm.career.engine.Motore;
import com.gsc.bm.career.engine.Stato;
import com.gsc.bm.career.engine.Vista;
import com.gsc.bm.career.model.Carriera;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** CA-0f, F1: what the career tests share: JSON, the trace actions (tests/riproduci.ts) and the screen of a state. */
final class CareerTestSupport {

    static final ObjectMapper JSON = new ObjectMapper();

    private CareerTestSupport() {}

    /** JSON written with single quotes, for short literals in Java 11 (no text blocks). */
    static JsonNode json(String singleQuoted) {
        try {
            return JSON.readTree(singleQuoted.replace('\'', '"'));
        } catch (IOException e) {
            throw new IllegalArgumentException(e);
        }
    }

    static byte[] bytes(JsonNode n) {
        try {
            return JSON.writeValueAsBytes(n);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** F3: the five live starters of the Set Base 1.0 (sets/base.json). */
    static final List<String> STARTERS = List.of("starter-spazienzio", "starter-mara", "starter-tossico", "starter-pino", "starter-gigi");

    /** F3: the cast of the careers as the jar carries it (career-cast/cast.json), against the live starters. */
    static CareerCast cast() {
        try (InputStream in = new org.springframework.core.io.ClassPathResource(CareerCast.RESOURCE).getInputStream()) {
            return CareerCast.of(in.readAllBytes(), STARTERS);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Classpath resources by file name, sorted by name. */
    static Map<String, byte[]> risorse(String pattern) throws IOException {
        Map<String, byte[]> out = new LinkedHashMap<>();
        List<Resource> found = new ArrayList<>(List.of(new PathMatchingResourcePatternResolver().getResources(pattern)));
        found.sort((a, b) -> String.valueOf(a.getFilename()).compareTo(String.valueOf(b.getFilename())));
        for (Resource r : found) try (InputStream in = r.getInputStream()) {
            out.put(r.getFilename(), in.readAllBytes());
        }
        return out;
    }

    /** {@code applica} of tests/riproduci.ts: the state after the action; without a state only «nuovoGiro» is allowed. */
    static Motore.Risultato applica(Carriera c, Stato s, JsonNode a) {
        String tipo = a.get("tipo").asText();
        if ("nuovoGiro".equals(tipo)) return nuovoGiro(c, s);
        if (s == null) throw new Motore.MossaRifiutata("la prima mossa di un caso è «nuovoGiro»");
        switch (tipo) {
            case "entra": return Motore.entra(c, s, a.get("nodo").asText());
            case "avanti": return Motore.avanti(c, s);
            case "salta": return Motore.salta(c, s);
            case "scegli": return Motore.scegli(c, s, a.get("indice").asInt());
            case "scegliGiocatore": return Motore.scegliGiocatore(c, s, a.get("chi").asText());
            case "scegliCatena": return Motore.scegliCatena(c, s, a.get("chi").asText());
            case "vinci": return Motore.vinci(c, s);
            case "perdi": return Motore.perdi(c, s);
            case "ritenta": return Motore.ritenta(c, s);
            case "achievement": return Motore.ottieniAchievement(c, s, a.get("id").asText());
            default: throw new IllegalArgumentException("azione sconosciuta: " + tipo);
        }
    }

    private static Motore.Risultato nuovoGiro(Carriera c, Stato s) {
        Stato n = s == null ? Motore.nuovoGiro(c, Account.nuovo(), null) : Motore.nuovoGiro(c, s.account, s.giro);
        return risultato(n);
    }

    /** A result with no events (the «nuovoGiro» of the traces is not a move of the engine). */
    static Motore.Risultato risultato(Stato s) { return new Motore.Risultato(s, List.of()); }

    /** {@code schermata} of tests/riproduci.ts: what of a screen decides the legal moves and the match to prepare. */
    static JsonNode schermata(Carriera c, Stato s) {
        Vista v = Motore.vista(c, s);
        ObjectNode o = JSON.createObjectNode();
        o.put("tipo", v.tipo);
        switch (v.tipo) {
            case "scelta": {
                ArrayNode op = o.putArray("opzioni");
                v.opzioni.forEach(x -> op.add(x.indice));
                return o;
            }
            case "partita":
                o.put("modo", v.partita.modo);
                o.put("giocatore", v.giocatore);
                if (v.aScelta != null) o.set("aScelta", JSON.valueToTree(v.aScelta));
                o.set("avversari", JSON.valueToTree(v.avversari));
                o.set("sblocchi", JSON.valueToTree(v.sblocchi));
                return o;
            case "catena": {
                o.put("avversario", v.avversario);
                ArrayNode g = o.putArray("giocatori");
                v.giocatori.forEach(x -> g.addObject().put("chi", x.chi).put("vinto", x.vinto));
                o.put("fase", v.fase);
                o.put("scelto", v.scelto);
                o.set("sblocchi", JSON.valueToTree(v.sblocchi));
                return o;
            }
            case "fine":
                o.put("esito", v.esito);
                o.put("finale", v.finale.id);
                return o;
            default:
                return o;
        }
    }

    /** The state as JSON, with {@code giro.scelto} null taken away: absent and null are the same (tracce/README.md). */
    static JsonNode statoJson(JsonNode stato) {
        JsonNode copia = stato.deepCopy();
        JsonNode giro = copia.get("giro");
        if (giro instanceof ObjectNode && giro.has("scelto") && giro.get("scelto").isNull()) ((ObjectNode) giro).remove("scelto");
        return copia;
    }

    static JsonNode statoJson(Stato s) { return statoJson(JSON.valueToTree(s)); }

    /** {@code canonico} of pacchetto.ts: keys sorted at every level, no spaces. */
    static String canonico(JsonNode n) {
        try {
            return JSON.writeValueAsString(ordina(n));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static JsonNode ordina(JsonNode n) {
        if (n.isArray()) {
            ArrayNode out = JSON.createArrayNode();
            n.forEach(x -> out.add(ordina(x)));
            return out;
        }
        if (!n.isObject()) return n;
        List<String> keys = new ArrayList<>();
        for (Iterator<String> it = n.fieldNames(); it.hasNext(); ) keys.add(it.next());
        keys.sort(null);
        ObjectNode out = JSON.createObjectNode();
        for (String k : keys) out.set(k, ordina(n.get(k)));
        return out;
    }

    static String utf8(byte[] b) { return new String(b, StandardCharsets.UTF_8); }
}
