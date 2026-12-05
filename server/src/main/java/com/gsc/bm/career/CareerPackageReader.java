package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.career.model.Carriera;
import com.gsc.bm.career.model.Condizione;
import com.gsc.bm.career.model.Destinazione;
import com.gsc.bm.career.model.Nodo;
import com.gsc.bm.career.model.Pacchetto;
import com.gsc.bm.career.model.Passo;
import com.gsc.bm.career.model.Rif;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;

/**
 * CA-0f, F1: reads a career package (tools/carriere/pacchetti/*.json, built by the career tool): shape {@value #FORMA}, format
 * {@value #FORMATO}. It checks the shape the engine relies on (known kinds of steps, conditions and references, destinations to nodes
 * that exist) and computes the SHA-256 of the file. Anything else is refused with a message that says where, so the caller can log it
 * and not offer the package. Text fields the engine does not need are not read: the client takes them from the package itself.
 */
public final class CareerPackageReader {

    public static final int FORMA = 2;
    public static final String FORMATO = "1.0";

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Set<String> MOSTRATI = Set.of("battuta", "narrazione", "messaggio");
    /** Format 0.3 (F5): the rarity of the card of a node. */
    public static final Set<String> CARTE = Set.of("comune", "non-comune", "rara");
    /** Format 0.3 (F7): the milestones a story writes; {@code pvp} comes from the unlock {@code pvp} and is not written. */
    public static final Set<String> TAPPE_SCRITTE = Set.of("tutorial", "primo-finale", "superboss", "cento-per-cento");

    /** A package that cannot be offered: the message says where and why. */
    public static final class PacchettoNonValido extends Exception {
        public PacchettoNonValido(String message) { super(message); }
    }

    private CareerPackageReader() {}

    public static String sha256(byte[] bytes) {
        try {
            StringBuilder out = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes)) out.append(String.format("%02x", b));
            return out.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static Pacchetto leggi(byte[] bytes) throws PacchettoNonValido {
        JsonNode root;
        try {
            root = JSON.readTree(bytes);
        } catch (IOException e) {
            throw new PacchettoNonValido("JSON non leggibile: " + e.getMessage());
        }
        try {
            return pacchetto(root, sha256(bytes));
        } catch (Errore e) {
            throw new PacchettoNonValido(e.getMessage());
        }
    }

    /** Internal: unchecked while walking the tree, turned into {@link PacchettoNonValido} at the top. */
    private static final class Errore extends RuntimeException {
        Errore(String path, String message) { super(path + ": " + message); }
    }

    private static Pacchetto pacchetto(JsonNode root, String impronta) {
        oggetto(root, "$");
        int forma = intero(root, "pacchetto", "$");
        if (forma != FORMA) throw new Errore("$.pacchetto", "forma " + forma + " sconosciuta (si legge la " + FORMA + ")");
        String formato = testo(root, "formato", "$", true);
        if (!FORMATO.equals(formato)) throw new Errore("$.formato", "formato " + formato + " sconosciuto (si legge il " + FORMATO + ")");
        String id = testo(root, "id", "$", true);
        if (id.isEmpty()) throw new Errore("$.id", "vuoto");
        int versione = intero(root, "versione", "$");
        if (versione < 1) throw new Errore("$.versione", "deve essere almeno 1");
        JsonNode modificatori = root.get("modificatori");
        if (modificatori != null && !modificatori.isObject()) throw new Errore("$.modificatori", "deve essere un oggetto");
        // CA-1m (R08a 2.7): the shape of every Mazzo; its conformity to the live starters is the playability's (CareerPlayability).
        String mazzo = CareerDecks.forma(modificatori);
        if (mazzo != null) throw new Errore(mazzo.substring(0, mazzo.indexOf(": ")), mazzo.substring(mazzo.indexOf(": ") + 2));
        Carriera c = carriera(oggetto(root.get("carriera"), "$.carriera"), "$.carriera");
        if (!c.id.equals(id)) throw new Errore("$.carriera.id", "«" + c.id + "» diverso dall'id del pacchetto «" + id + "»");
        return new Pacchetto(forma, formato, id, versione, impronta, modificatori, c);
    }

    private static Carriera carriera(JsonNode n, String p) {
        String formato = testo(n, "formato", p, true);
        if (!FORMATO.equals(formato)) throw new Errore(p + ".formato", "formato " + formato + " sconosciuto");
        List<Nodo> nodi = lista(n, "nodi", p, true, CareerPackageReader::nodo);
        Set<String> ids = new HashSet<>();
        for (Nodo x : nodi) if (!ids.add(x.id)) throw new Errore(p + ".nodi", "nodo ripetuto: " + x.id);
        String inizio = testo(n, "inizio", p, true);
        if (!ids.contains(inizio)) throw new Errore(p + ".inizio", "nodo sconosciuto: " + inizio);
        List<Carriera.Achievement> achievement = lista(n, "achievement", p, true, (a, q) -> {
            oggetto(a, q);
            return new Carriera.Achievement(testo(a, "id", q, true), testo(a, "titolo", q, false), vero(a, "nascosto", q),
                    condizione(a.get("quando"), q + ".quando"));
        });
        Carriera c = new Carriera(formato, testo(n, "id", p, true), testo(n, "titolo", p, false), inizio,
                lista(n, "obbligatori", p, true, CareerPackageReader::stringa), nodi, achievement);
        for (int i = 0; i < nodi.size(); i++) destinazioniNote(nodi.get(i), ids, p + ".nodi[" + i + "]");
        return c;
    }

    private static Nodo nodo(JsonNode n, String p) {
        oggetto(n, p);
        String id = testo(n, "id", p, true);
        List<Passo> passi = lista(n, "passi", p, true, CareerPackageReader::passo);
        JsonNode u = oggetto(n.get("uscita"), p + ".uscita");
        String q = p + ".uscita";
        boolean scelta = false;
        List<Nodo.Uscita> uscite = new ArrayList<>();
        if (u.has("verso")) uscite.add(new Nodo.Uscita(null, destinazione(u.get("verso"), q + ".verso")));
        else if (u.has("condizionate")) uscite.addAll(lista(u, "condizionate", q, true, (x, r) -> {
            oggetto(x, r);
            return new Nodo.Uscita(condizione(x.get("se"), r + ".se"), destinazione(x.get("verso"), r + ".verso"));
        }));
        else if (u.has("scelta") && u.get("scelta").asBoolean(false)) scelta = true;
        else throw new Errore(q, "uscita sconosciuta");
        return new Nodo(id, testo(n, "etichetta", p, false), testo(n, "titolo", p, false), vero(n, "segreto", p), vero(n, "tasca", p),
                condizione(n.get("condizione"), p + ".condizione"), passi, scelta, uscite);
    }

    private static Passo passo(JsonNode n, String p) {
        oggetto(n, p);
        String tipo = testo(n, "tipo", p, true);
        if (MOSTRATI.contains(tipo)) return testoMostrato(n, p);
        switch (tipo) {
            case "regia": return new Passo.Regia();
            case "sfondo": return new Passo.Sfondo(testo(n, "sfondo", p, true), testo(n, "variante", p, false));
            case "sprite": {
                String azione = testo(n, "azione", p, true);
                if (!Set.of("entra", "esce", "posa").contains(azione)) throw new Errore(p + ".azione", "azione sconosciuta: " + azione);
                return new Passo.Sprite(testo(n, "sprite", p, true), testo(n, "posa", p, false), azione);
            }
            case "effetto": {
                String effetto = testo(n, "effetto", p, true);
                if (!Set.of("scossa", "sfarfallio").contains(effetto)) throw new Errore(p + ".effetto", "effetto sconosciuto: " + effetto);
                return new Passo.Effetto(effetto, testo(n, "variante", p, false));
            }
            case "suono": return new Passo.Suono(testo(n, "suono", p, true));
            case "segno": return new Passo.Segno(testo(n, "segno", p, true), testo(n, "valore", p, true), condizione(n.get("se"), p + ".se"));
            case "sblocco": return new Passo.Sblocco(testo(n, "sblocco", p, true), condizione(n.get("se"), p + ".se"));
            case "achievement": return new Passo.Achievement(testo(n, "achievement", p, true));
            case "tappa": {
                String tappa = testo(n, "tappa", p, true);
                if (!TAPPE_SCRITTE.contains(tappa)) throw new Errore(p + ".tappa", "tappa sconosciuta: " + tappa);
                return new Passo.Tappa(tappa);
            }
            case "partita": return partita(n, p);
            case "catena": return catena(n, p);
            case "scelta": return scelta(n, p);
            default: throw new Errore(p + ".tipo", "passo sconosciuto: " + tipo);
        }
    }

    private static Passo.Testo testoMostrato(JsonNode n, String p) {
        oggetto(n, p);
        String tipo = testo(n, "tipo", p, true);
        if (!MOSTRATI.contains(tipo)) throw new Errore(p + ".tipo", "atteso un passo da mostrare, trovato " + tipo);
        return new Passo.Testo(tipo, testo(n, "chi", p, "battuta".equals(tipo)), condizione(n.get("se"), p + ".se"));
    }

    private static Passo.Partita partita(JsonNode n, String p) {
        String modo = testo(n, "modo", p, true);
        if (!Set.of("duello", "ffa").contains(modo)) throw new Errore(p + ".modo", "modo sconosciuto: " + modo);
        JsonNode a = n.get("avversari");
        List<Rif> avversari = null;
        List<String> altriFra = null;
        if (a != null && a.isArray()) avversari = lista(n, "avversari", p, true, CareerPackageReader::rif);
        else if (a != null && a.isObject()) altriFra = lista(a, "altriFra", p + ".avversari", true, CareerPackageReader::stringa);
        else throw new Errore(p + ".avversari", "attesi un elenco o {altriFra}");
        return new Passo.Partita(testo(n, "id", p, true), modo, rif(n.get("giocatore"), p + ".giocatore"), avversari, altriFra,
                lista(n, "modificatori", p, false, CareerPackageReader::stringa), lista(n, "ritento", p, false, CareerPackageReader::battuta),
                n.has("sconfitta") ? destinazione(n.get("sconfitta"), p + ".sconfitta") : null, carta(n, p));
    }

    private static String carta(JsonNode n, String p) {
        String carta = testo(n, "carta", p, false);
        if (carta != null && !CARTE.contains(carta)) throw new Errore(p + ".carta", "carta sconosciuta: " + carta);
        return carta;
    }

    private static Passo.Testo battuta(JsonNode n, String p) {
        Passo.Testo t = testoMostrato(n, p);
        if (!"battuta".equals(t.tipo)) throw new Errore(p + ".tipo", "attesa una battuta");
        return t;
    }

    private static Passo.Catena catena(JsonNode n, String p) {
        List<Passo.GiocatoreCatena> giocatori = lista(n, "giocatori", p, true, (g, q) -> {
            oggetto(g, q);
            return new Passo.GiocatoreCatena(testo(g, "personaggio", q, true), testo(g, "sblocco", q, false),
                    g.has("prima") ? battuta(g.get("prima"), q + ".prima") : null);
        });
        return new Passo.Catena(testo(n, "id", p, true), rif(n.get("avversario"), p + ".avversario"), giocatori,
                lista(n, "modificatori", p, false, CareerPackageReader::stringa), destinazione(n.get("sconfitta"), p + ".sconfitta"), carta(n, p));
    }

    private static Passo.Scelta scelta(JsonNode n, String p) {
        String modo = testo(n, "modo", p, true);
        if (!Set.of("muta", "messaggio").contains(modo)) throw new Errore(p + ".modo", "modo sconosciuto: " + modo);
        List<Passo.Opzione> opzioni = lista(n, "opzioni", p, true, (o, q) -> {
            oggetto(o, q);
            Map<String, String> segni = null;
            if (o.has("segni")) {
                segni = new LinkedHashMap<>();
                Iterator<Map.Entry<String, JsonNode>> it = oggetto(o.get("segni"), q + ".segni").fields();
                while (it.hasNext()) {
                    Map.Entry<String, JsonNode> e = it.next();
                    segni.put(e.getKey(), stringa(e.getValue(), q + ".segni." + e.getKey()));
                }
            }
            return new Passo.Opzione(testo(o, "etichetta", q, false), testo(o, "chi", q, false), condizione(o.get("se"), q + ".se"), segni,
                    lista(o, "sblocchi", q, false, CareerPackageReader::stringa), o.has("verso") ? destinazione(o.get("verso"), q + ".verso") : null);
        });
        return new Passo.Scelta(modo, vero(n, "facoltativa", p), opzioni);
    }

    private static Rif rif(JsonNode n, String p) {
        oggetto(n, p);
        if (n.has("personaggio")) return new Rif(testo(n, "personaggio", p, true), null, null);
        if (n.has("sceltaFra")) return new Rif(null, testo(n, "segno", p, false), lista(n, "sceltaFra", p, true, CareerPackageReader::stringa));
        if (n.has("segno")) return new Rif(null, testo(n, "segno", p, true), null);
        throw new Errore(p, "riferimento sconosciuto");
    }

    private static Destinazione destinazione(JsonNode n, String p) {
        oggetto(n, p);
        if (n.has("nodo")) {
            String da = testo(n, "da", p, false);
            if (da != null && !"scelta".equals(da)) throw new Errore(p + ".da", "sconosciuto: " + da);
            return new Destinazione(testo(n, "nodo", p, true), da, null, null);
        }
        String fine = testo(n, "fine", p, true);
        if (!Set.of("completata", "fallita").contains(fine)) throw new Errore(p + ".fine", "esito sconosciuto: " + fine);
        return new Destinazione(null, null, fine, testo(n, "finale", p, false));
    }

    private static final List<String> FOGLIE = List.of("visto", "vinto", "perso", "esplorato", "achievement", "finale");

    private static Condizione condizione(JsonNode n, String p) {
        if (n == null || n.isNull()) return null;
        oggetto(n, p);
        if (n.has("non")) return new Condizione(condizioneRichiesta(n.get("non"), p + ".non"), null, null, null, null, null, null, null, null, null, null);
        if (n.has("tutti")) return new Condizione(null, lista(n, "tutti", p, true, CareerPackageReader::condizioneRichiesta), null,
                null, null, null, null, null, null, null, null);
        if (n.has("uno")) return new Condizione(null, null, lista(n, "uno", p, true, CareerPackageReader::condizioneRichiesta),
                null, null, null, null, null, null, null, null);
        if (n.has("segno")) return new Condizione(null, null, null, testo(n, "segno", p, true), testo(n, "uguale", p, false),
                null, null, null, null, null, null);
        for (String k : FOGLIE) if (n.has(k)) {
            String v = testo(n, k, p, true);
            return new Condizione(null, null, null, null, null, k.equals("visto") ? v : null, k.equals("vinto") ? v : null,
                    k.equals("perso") ? v : null, k.equals("esplorato") ? v : null, k.equals("achievement") ? v : null, k.equals("finale") ? v : null);
        }
        throw new Errore(p, "condizione sconosciuta");
    }

    private static Condizione condizioneRichiesta(JsonNode n, String p) {
        if (n == null || n.isNull()) throw new Errore(p, "condizione mancante");
        return condizione(n, p);
    }

    /** Every destination of the node leads to a node of the career. */
    private static void destinazioniNote(Nodo n, Set<String> ids, String p) {
        List<Destinazione> tutte = new ArrayList<>();
        for (Nodo.Uscita u : n.uscite) tutte.add(u.verso);
        for (Passo s : n.passi) {
            if (s instanceof Passo.Partita) tutte.add(((Passo.Partita) s).sconfitta);
            if (s instanceof Passo.Catena) tutte.add(((Passo.Catena) s).sconfitta);
            if (s instanceof Passo.Scelta) for (Passo.Opzione o : ((Passo.Scelta) s).opzioni) tutte.add(o.verso);
        }
        for (Destinazione d : tutte) if (d != null && d.versoNodo() && !ids.contains(d.nodo))
            throw new Errore(p, "destinazione verso un nodo sconosciuto: " + d.nodo);
    }

    // --- tree helpers

    private static JsonNode oggetto(JsonNode n, String p) {
        if (n == null || !n.isObject()) throw new Errore(p, "atteso un oggetto");
        return n;
    }

    private static String stringa(JsonNode n, String p) {
        if (n == null || !n.isTextual()) throw new Errore(p, "atteso un testo");
        return n.asText();
    }

    private static String testo(JsonNode n, String campo, String p, boolean richiesto) {
        JsonNode v = n.get(campo);
        if (v == null || v.isNull()) {
            if (richiesto) throw new Errore(p + "." + campo, "mancante");
            return null;
        }
        return stringa(v, p + "." + campo);
    }

    private static int intero(JsonNode n, String campo, String p) {
        JsonNode v = n.get(campo);
        if (v == null || !v.isIntegralNumber() || !v.canConvertToInt()) throw new Errore(p + "." + campo, "atteso un intero");
        return v.asInt();
    }

    private static boolean vero(JsonNode n, String campo, String p) {
        JsonNode v = n.get(campo);
        if (v == null || v.isNull()) return false;
        if (!v.isBoolean()) throw new Errore(p + "." + campo, "atteso true o false");
        return v.asBoolean();
    }

    private static <T> List<T> lista(JsonNode n, String campo, String p, boolean richiesta, BiFunction<JsonNode, String, T> elemento) {
        JsonNode v = n.get(campo);
        if (v == null || v.isNull()) {
            if (richiesta) throw new Errore(p + "." + campo, "mancante");
            return null;
        }
        if (!v.isArray()) throw new Errore(p + "." + campo, "atteso un elenco");
        List<T> out = new ArrayList<>();
        for (int i = 0; i < v.size(); i++) out.add(elemento.apply(v.get(i), p + "." + campo + "[" + i + "]"));
        return out;
    }
}
