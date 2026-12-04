package com.gsc.bm.career;

import com.fasterxml.jackson.databind.JsonNode;
import com.gsc.bm.career.engine.Account;
import com.gsc.bm.career.engine.Evento;
import com.gsc.bm.career.engine.Motore;
import com.gsc.bm.career.engine.Stato;
import com.gsc.bm.career.engine.Vista;
import com.gsc.bm.career.model.Carriera;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static com.gsc.bm.career.CareerTestSupport.JSON;
import static com.gsc.bm.career.CareerTestSupport.json;
import static com.gsc.bm.career.CareerTestSupport.schermata;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * CA-0f, F1: what the traces cannot prove, because no story makes it happen (ca-0f-f0.md, «Non verificato»), on a small fake career:
 * a chain without the players who did not take their starter in this round (even if the account has it from an earlier round), and the
 * conditions {@code perso}, {@code achievement} and {@code uno}. The expected values follow motore.ts, the reference.
 */
class CareerEngineTest {

    /**
     * Node «a»: a choice that may give starter-b, a match of Mara (retry with no lines), then a choice whose options depend on the
     * match lost («perso»). Node «c»: a chain of Mara (always), B (starter-b, with a line before) and D (starter-d, never taken),
     * then two conditional exits: «Con onore» if one of the board achievement or the mark «rivincita» holds («uno»).
     * The achievement «tenace» comes by itself when the match of «a» was both lost and won.
     */
    private static final String CARRIERA = "{'formato':'1.0','id':'finta','titolo':'Finta','fonte':'-','inizio':'a','obbligatori':[],"
            + "'nodi':["
            + "{'id':'a','etichetta':'A','titolo':'A','riga':1,'uscita':{'verso':{'nodo':'c'}},'passi':["
            + " {'tipo':'scelta','modo':'muta','riga':2,'opzioni':[{'etichetta':'con B','sblocchi':['starter-b']},{'etichetta':'da soli'}]},"
            + " {'tipo':'partita','id':'partita-a','modo':'duello','riga':3,'giocatore':{'personaggio':'mara'},'avversari':[{'personaggio':'x'}]},"
            + " {'tipo':'scelta','modo':'muta','riga':4,'opzioni':[{'etichetta':'rivincita','se':{'perso':'a'},'segni':{'rivincita':'si'}},"
            + "   {'etichetta':'avanti','se':{'non':{'perso':'a'}}}]}]},"
            + "{'id':'c','etichetta':'C','titolo':'C','riga':5,'uscita':{'condizionate':["
            + "   {'se':{'uno':[{'achievement':'bacheca'},{'segno':'rivincita'}]},'verso':{'fine':'completata','finale':'Con onore'}},"
            + "   {'verso':{'fine':'completata'}}]},'passi':["
            + " {'tipo':'catena','id':'partita-c','riga':6,'avversario':{'personaggio':'x'},'sconfitta':{'fine':'fallita'},'giocatori':["
            + "   {'personaggio':'mara'},"
            + "   {'personaggio':'b','sblocco':'starter-b','prima':{'tipo':'battuta','chi':'x','espressione':'e','testo':'Tu?','riga':7}},"
            + "   {'personaggio':'d','sblocco':'starter-d'}]}]}],"
            + "'achievement':[{'id':'tenace','titolo':'Tenace','descrizione':'-','indizi':[],'quando':{'tutti':[{'perso':'a'},{'vinto':'a'}]}},"
            + "  {'id':'bacheca','titolo':'Bacheca','descrizione':'-','indizi':[]}]}";

    private static final Carriera C = carriera();

    private static Carriera carriera() {
        JsonNode p = json("{'pacchetto':2,'formato':'1.0','id':'finta','versione':1,'impronte':{},'modificatori':{},'carriera':" + CARRIERA + "}");
        try {
            return CareerPackageReader.leggi(CareerTestSupport.bytes(p)).carriera;
        } catch (CareerPackageReader.PacchettoNonValido e) {
            throw new IllegalStateException(e);
        }
    }

    private static Stato s;
    private static List<Evento> eventi;

    private static void fai(Motore.Risultato r) {
        s = r.stato;
        eventi = r.eventi;
    }

    private static String tipi() { return eventi.stream().map(e -> e.tipo + ":" + (e.sblocco != null ? e.sblocco : e.achievement)).collect(Collectors.joining(",")); }

    private static JsonNode schermo() { return schermata(C, s); }

    private static List<String> inCatena() {
        Vista v = Motore.vista(C, s);
        assertEquals("catena", v.tipo);
        return v.giocatori.stream().map(x -> x.chi + (x.vinto ? "+" : "")).collect(Collectors.toList());
    }

    /** From the start of a round to the chain, choosing the first option (0: with B) or the second (1: alone), winning the match. */
    private static void finoAllaCatena(int scelta) {
        fai(Motore.entra(C, s, "a"));
        fai(Motore.scegli(C, s, scelta));
        fai(Motore.vinci(C, s));
        assertEquals(json("{'tipo':'scelta','opzioni':[1]}"), schermo(), "senza sconfitta solo «avanti» (non perso)");
        fai(Motore.scegli(C, s, 1));
        fai(Motore.entra(C, s, "c"));
    }

    @Test
    void theChainHoldsOnlyWhoTookTheStarterInThisRound() {
        s = Motore.nuovoGiro(C, Account.nuovo(), null);
        fai(Motore.entra(C, s, "a"));
        fai(Motore.scegli(C, s, 0));
        assertEquals("sblocco:starter-b", tipi());
        fai(Motore.vinci(C, s));
        fai(Motore.scegli(C, s, 1));
        fai(Motore.entra(C, s, "c"));
        assertEquals(List.of("mara", "b"), inCatena(), "D non ha preso lo starter: non è in catena");
        assertThrows(Motore.MossaRifiutata.class, () -> Motore.scegliCatena(C, s, "d"));
        assertThrows(Motore.MossaRifiutata.class, () -> Motore.vinci(C, s), "prima si sceglie");
        fai(Motore.scegliCatena(C, s, "b"));
        assertEquals("battuta", schermo().get("tipo").asText(), "la battuta dell'avversario prima del duello");
        assertThrows(Motore.MossaRifiutata.class, () -> Motore.vinci(C, s));
        fai(Motore.avanti(C, s));
        assertEquals(json("{'tipo':'catena','avversario':'x','giocatori':[{'chi':'mara','vinto':false},{'chi':'b','vinto':false}],"
                + "'fase':'duello','scelto':'b','sblocchi':[]}"), schermo());
        fai(Motore.vinci(C, s));
        assertEquals(List.of("mara", "b+"), inCatena());
        assertThrows(Motore.MossaRifiutata.class, () -> Motore.scegliCatena(C, s, "b"), "ha già vinto");
        fai(Motore.scegliCatena(C, s, "mara"));
        assertEquals("duello", s.giro.catena.fase, "Mara non ha battuta prima: subito il duello");
        fai(Motore.vinci(C, s));
        assertEquals(json("{'tipo':'fine','esito':'completata','finale':'completata'}"), schermo(), "nessuna condizione di «uno» vale");
        assertTrue(s.giro.vinti.contains("c"));

        // Second round: starter-b stays on the account, but this round nobody gave it, so B is not in the chain.
        s = Motore.nuovoGiro(C, s.account, s.giro);
        finoAllaCatena(1);
        assertTrue(s.account.sblocchi.contains("starter-b"));
        assertEquals(List.of(), s.giro.nuovi.sblocchi);
        assertEquals(List.of("mara"), inCatena());
        assertThrows(Motore.MossaRifiutata.class, () -> Motore.scegliCatena(C, s, "b"));

        // Third round: taken again, B is back; no second «sblocco» event, the account has it already.
        s = Motore.nuovoGiro(C, s.account, s.giro);
        fai(Motore.entra(C, s, "a"));
        fai(Motore.scegli(C, s, 0));
        assertEquals("", tipi());
        assertEquals(List.of("starter-b"), s.giro.nuovi.sblocchi);
        fai(Motore.vinci(C, s));
        fai(Motore.scegli(C, s, 1));
        fai(Motore.entra(C, s, "c"));
        assertEquals(List.of("mara", "b"), inCatena());
        // The first defeat ends the chain on its branch.
        fai(Motore.scegliCatena(C, s, "mara"));
        fai(Motore.perdi(C, s));
        assertEquals("ramo:null", tipi());
        assertEquals(json("{'tipo':'fine','esito':'fallita','finale':'fallita'}"), schermo());
        assertEquals(List.of("c"), s.giro.persi);
        assertEquals(Integer.valueOf(1), s.giro.tentativi.get("c"));
        assertEquals(2, s.account.giri, "il secondo giro non è finito");
        assertEquals(List.of("completata", "fallita"), s.account.finali);
    }

    @Test
    void persoAndTuttiOpenTheOptionAndTheAchievement() {
        s = Motore.nuovoGiro(C, Account.nuovo(), null);
        fai(Motore.entra(C, s, "a"));
        fai(Motore.scegli(C, s, 1));
        fai(Motore.perdi(C, s));
        assertEquals("sconfitta", schermo().get("tipo").asText());
        assertEquals("", tipi(), "perso da solo non basta a «tenace»");
        fai(Motore.ritenta(C, s));
        assertEquals(null, s.giro.ritento, "nessuna battuta di ritento: dritto alla partita");
        assertEquals("partita", schermo().get("tipo").asText());
        fai(Motore.vinci(C, s));
        assertEquals("achievement:tenace", tipi(), "perso e vinto: «tutti» vale");
        assertEquals(List.of("tenace"), s.giro.nuovi.achievement);
        assertEquals(json("{'tipo':'scelta','opzioni':[0]}"), schermo(), "dopo una sconfitta solo «rivincita» (perso)");
        assertThrows(Motore.MossaRifiutata.class, () -> Motore.scegli(C, s, 1));
        fai(Motore.scegli(C, s, 0));
        assertEquals("si", s.giro.segni.get("rivincita"));
        fai(Motore.entra(C, s, "c"));
        assertEquals(List.of("mara"), inCatena());
        fai(Motore.scegliCatena(C, s, "mara"));
        fai(Motore.vinci(C, s));
        assertEquals(json("{'tipo':'fine','esito':'completata','finale':'con-onore'}"), schermo(), "«uno»: vale il segno");
    }

    @Test
    void achievementAndUnoChooseTheConditionalExit() {
        s = Motore.nuovoGiro(C, Account.nuovo(), null);
        finoAllaCatena(1);
        fai(Motore.ottieniAchievement(C, s, "bacheca"));
        assertEquals("achievement:bacheca", tipi());
        assertTrue(Motore.valuta(json2cond("{'achievement':'bacheca'}"), s));
        assertFalse(Motore.valuta(json2cond("{'achievement':'tenace'}"), s));
        assertFalse(s.giro.segni.containsKey("rivincita"));
        fai(Motore.scegliCatena(C, s, "mara"));
        fai(Motore.vinci(C, s));
        assertEquals(json("{'tipo':'fine','esito':'completata','finale':'con-onore'}"), schermo(), "«uno»: vale l'achievement");
        assertEquals(List.of("con-onore"), s.account.finali);
        // The board achievement is not given twice.
        fai(Motore.ottieniAchievement(C, s, "bacheca"));
        assertEquals("", tipi());
    }

    @Test
    void unoIsFalseOnlyWhenNoneHoldsAndTuttiOnlyWhenAllHold() {
        s = Motore.nuovoGiro(C, Account.nuovo(), null);
        assertFalse(Motore.valuta(json2cond("{'uno':[{'perso':'a'},{'achievement':'bacheca'}]}"), s));
        assertFalse(Motore.valuta(json2cond("{'uno':[]}"), s), "«uno» vuoto non vale");
        assertTrue(Motore.valuta(json2cond("{'tutti':[]}"), s), "«tutti» vuoto vale");
        assertTrue(Motore.valuta(json2cond("{'non':{'perso':'a'}}"), s));
        fai(Motore.entra(C, s, "a"));
        fai(Motore.scegli(C, s, 1));
        fai(Motore.perdi(C, s));
        assertTrue(Motore.valuta(json2cond("{'perso':'a'}"), s));
        assertFalse(Motore.valuta(json2cond("{'vinto':'a'}"), s));
        assertTrue(Motore.valuta(json2cond("{'uno':[{'achievement':'bacheca'},{'perso':'a'}]}"), s));
        assertFalse(Motore.valuta(json2cond("{'tutti':[{'perso':'a'},{'achievement':'bacheca'}]}"), s));
    }

    @Test
    void theEngineNeverChangesTheStateItReceives() throws Exception {
        Stato s0 = Motore.nuovoGiro(C, Account.nuovo(), null);
        String prima = JSON.writeValueAsString(s0);
        Stato s1 = Motore.entra(C, s0, "a").stato;
        assertEquals(prima, JSON.writeValueAsString(s0));
        assertThrows(UnsupportedOperationException.class, () -> s1.giro.visti.add("x"), "lo stato è immutabile");
        assertThrows(UnsupportedOperationException.class, () -> s1.giro.segni.put("x", "y"));
        // salta on a choice is not rejected and changes nothing: the same state comes back.
        assertTrue(Motore.salta(C, s1).stato == s1);
    }

    @Test
    void theSavedStateHasTheJsonShapeOfTheTsEngine() throws Exception {
        Stato s0 = Motore.nuovoGiro(C, Account.nuovo(), null);
        assertEquals(json("{'giro':{'numero':1,'nodo':null,'passo':0,'ritento':null,'sconfitta':false,'tentativi':{},'segni':{},'visti':[],"
                + "'vinti':[],'persi':[],'prossimi':[{'nodo':'a'}],'fine':null,'finale':null,'scena':{'sprite':{}},"
                + "'nuovi':{'sblocchi':[],'achievement':[]}},'account':{'esplorati':[],'sblocchi':[],'achievement':[],'finali':[],'giri':0}}"),
                JSON.valueToTree(s0), "scelto e catena assenti finché non servono");
        Stato letto = JSON.readValue(JSON.writeValueAsBytes(s0), Stato.class);
        assertEquals(JSON.valueToTree(s0), JSON.valueToTree(letto));
        // A save from before P2 and P7: no tentativi, no finali, no finale; completa fills them.
        Stato vecchio = JSON.treeToValue(json("{'giro':{'numero':1,'nodo':null,'passo':0,'ritento':null,'sconfitta':false,'segni':{},"
                + "'visti':['a'],'vinti':[],'persi':[],'prossimi':[],'fine':'completata','scena':{'sprite':{}},"
                + "'nuovi':{'sblocchi':[],'achievement':[]}},'account':{'esplorati':['a'],'sblocchi':[],'achievement':[],'giri':1}}"), Stato.class);
        Stato completo = Motore.completa(vecchio);
        assertEquals("completata", completo.giro.finale);
        assertEquals(List.of(), completo.account.finali);
        assertEquals(json("{}"), JSON.valueToTree(completo.giro.tentativi));
    }

    private static com.gsc.bm.career.model.Condizione json2cond(String quando) {
        String carriera = CARRIERA.replace("'achievement':[{'id':'tenace'", "'achievement':[{'id':'prova','titolo':'P','descrizione':'-','indizi':[],'quando':"
                + quando + "},{'id':'tenace'");
        JsonNode p = json("{'pacchetto':2,'formato':'1.0','id':'finta','versione':1,'modificatori':{},'carriera':" + carriera + "}");
        try {
            return CareerPackageReader.leggi(CareerTestSupport.bytes(p)).carriera.achievement.get(0).quando;
        } catch (CareerPackageReader.PacchettoNonValido e) {
            throw new IllegalStateException(e);
        }
    }
}
