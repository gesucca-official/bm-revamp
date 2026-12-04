package com.gsc.bm.career.engine;

import com.gsc.bm.career.model.Carriera;
import com.gsc.bm.career.model.Condizione;
import com.gsc.bm.career.model.Destinazione;
import com.gsc.bm.career.model.Nodo;
import com.gsc.bm.career.model.Passo;
import com.gsc.bm.career.model.Rif;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static com.gsc.bm.career.engine.Lavoro.aggiungi;

/**
 * CA-0f, F1: the round engine, a port of tools/carriere/src/gioco/motore.ts, function by function and with the same names. Pure
 * functions: each move takes the package's career and an immutable {@link Stato} and returns a new state with the move's events, or
 * throws {@link MossaRifiutata} and leaves nothing changed. The conformance traces (tools/carriere/tracce) are the contract and the TS
 * engine the reference: a change of behaviour is made in both, after the decision and the traces, never here alone (CA-0f, §2).
 */
public final class Motore {

    private Motore() {}

    /** A move that is not allowed in this state: the TS engine throws an {@code Error}. */
    public static final class MossaRifiutata extends RuntimeException {
        public MossaRifiutata(String message) { super(message); }
    }

    /** The state after a move and the move's events, in order. */
    public static final class Risultato {
        public final Stato stato;
        public final List<Evento> eventi;

        public Risultato(Stato stato, List<Evento> eventi) {
            this.stato = stato;
            this.eventi = List.copyOf(eventi);
        }
    }

    enum Modo { NORMALE, SALTA, SCELTA }

    private static final Set<String> MOSTRATI = Set.of("battuta", "narrazione", "messaggio");

    // --- state

    /** {@code nuovoGiro}: a new round on the same account; {@code precedente} null for the first. */
    public static Stato nuovoGiro(Carriera c, Account account, Giro precedente) {
        Giro g = new Giro((precedente == null ? 0 : precedente.numero) + 1, null, 0, null, false, Map.of(), Map.of(), List.of(), List.of(),
                List.of(), List.of(Destinazione.aNodo(c.inizio)), null, null, new Giro.Scena(null, null, Map.of()),
                new Giro.Nuovi(List.of(), List.of()), null, null);
        return new Stato(g, account);
    }

    /** {@code completa}: a save from before P2 and P7. Missing lists and maps already read as empty; {@code finale} defaults to the outcome. */
    public static Stato completa(Stato s) {
        if (s.giro.finale != null || s.giro.fine == null) return s;
        Lavoro w = new Lavoro(s);
        w.finale = w.fine;
        return w.stato();
    }

    /** {@code finali}: the career's finales, from the destinations, in order of first appearance. */
    public static List<Vista.Finale> finali(Carriera c) {
        Map<String, Vista.Finale> out = new LinkedHashMap<>();
        for (Nodo n : c.nodi) {
            for (Passo p : n.passi) {
                if (p instanceof Passo.Partita) vedi(out, ((Passo.Partita) p).sconfitta);
                if (p instanceof Passo.Catena) vedi(out, ((Passo.Catena) p).sconfitta);
                if (p instanceof Passo.Scelta) for (Passo.Opzione o : ((Passo.Scelta) p).opzioni) vedi(out, o.verso);
            }
            for (Nodo.Uscita u : n.uscite) vedi(out, u.verso);
        }
        return new ArrayList<>(out.values());
    }

    private static void vedi(Map<String, Vista.Finale> out, Destinazione d) {
        if (d == null || d.fine == null) return;
        String id = Nomi.idFinale(d);
        out.put(id, new Vista.Finale(id, d.finale != null ? d.finale : "completata".equals(d.fine) ? "Completata" : "Fallita", d.fine));
    }

    // --- conditions and references

    /** JS truthiness of a string. */
    private static boolean vero(String s) { return s != null && !s.isEmpty(); }

    public static boolean valuta(Condizione cond, Stato s) { return valuta(cond, new Lavoro(s)); }

    static boolean valuta(Condizione cond, Lavoro s) {
        if (cond == null) return true;
        if (cond.non != null) return !valuta(cond.non, s);
        if (cond.tutti != null) {
            for (Condizione x : cond.tutti) if (!valuta(x, s)) return false;
            return true;
        }
        if (cond.uno != null) {
            for (Condizione x : cond.uno) if (valuta(x, s)) return true;
            return false;
        }
        if (cond.segno != null) return cond.uguale == null ? s.segni.containsKey(cond.segno) : cond.uguale.equals(s.segni.get(cond.segno));
        if (cond.visto != null) return s.visti.contains(cond.visto);
        if (cond.vinto != null) return s.vinti.contains(cond.vinto);
        if (cond.perso != null) return s.persi.contains(cond.perso);
        if (cond.esplorato != null) return s.esplorati.contains(cond.esplorato);
        if (cond.achievement != null) return s.achievement.contains(cond.achievement);
        return s.finali.contains(cond.finale);
    }

    static String risolvi(Rif r, Lavoro s) {
        if (r.personaggio != null) return r.personaggio;
        if (r.sceltaFra != null) {
            String dalSegno = r.segno != null ? s.segni.get(r.segno) : null;
            if (vero(dalSegno)) return dalSegno;
            return vero(s.scelto) ? s.scelto : "?";
        }
        String v = s.segni.get(r.segno);
        return v != null ? v : "?";
    }

    /** Whom the player chooses from, if the match is «a scelta» and the mark in front is not set; null otherwise. */
    private static List<String> daScegliere(Rif r, Lavoro s) {
        return r.sceltaFra != null && !(r.segno != null && vero(s.segni.get(r.segno))) ? r.sceltaFra : null;
    }

    /** {@code giocatoriCatena}: the declared players, less those whose starter was not taken in this round. */
    static List<String> giocatoriCatena(Passo.Catena p, Lavoro s) {
        List<String> out = new ArrayList<>();
        for (Passo.GiocatoreCatena x : p.giocatori) if (x.sblocco == null || s.nuoviSblocchi.contains(x.sblocco)) out.add(x.personaggio);
        return out;
    }

    static List<String> avversari(Passo.Partita p, Lavoro s) {
        List<String> out = new ArrayList<>();
        if (p.avversari != null) {
            for (Rif r : p.avversari) out.add(risolvi(r, s));
            return out;
        }
        String g = risolvi(p.giocatore, s);
        for (String x : p.altriFra) if (!x.equals(g)) out.add(x);
        return out;
    }

    private static boolean visibile(Passo p, Lavoro s) {
        return !(p instanceof Passo.Testo) || valuta(((Passo.Testo) p).se, s);
    }

    private static Passo passoAt(Nodo n, int i) { return i >= 0 && i < n.passi.size() ? n.passi.get(i) : null; }

    // --- the screen

    /** {@code vista}: the screen the state asks to show. */
    public static Vista vista(Carriera c, Stato s) { return vista(c, new Lavoro(s)); }

    static Vista vista(Carriera c, Lavoro g) {
        if (g.fine != null) {
            String id = g.finale != null ? g.finale : g.fine;
            Vista v = new Vista("fine");
            v.esito = g.fine;
            v.finale = finali(c).stream().filter(f -> f.id.equals(id)).findFirst().orElse(new Vista.Finale(id, id, g.fine));
            return v;
        }
        if (!vero(g.nodo)) return new Vista("mappa");
        Passo p = passoAt(c.nodo(g.nodo), g.passo);
        if (p == null) return new Vista("mappa");
        if (p instanceof Passo.Partita) {
            Passo.Partita pa = (Passo.Partita) p;
            if (g.sconfitta) {
                Vista v = new Vista("sconfitta");
                v.partita = pa;
                return v;
            }
            if (g.ritento != null && pa.ritento != null && g.ritento >= 0 && g.ritento < pa.ritento.size()) {
                Vista v = new Vista("ritento");
                v.battuta = pa.ritento.get(g.ritento);
                return v;
            }
            List<String> fra = daScegliere(pa.giocatore, g);
            Vista v = new Vista("partita");
            v.partita = pa;
            v.giocatore = fra != null && !(vero(g.scelto) && fra.contains(g.scelto)) ? null : risolvi(pa.giocatore, g);
            v.aScelta = fra;
            v.avversari = avversari(pa, g);
            v.sblocchi = sblocchiDopo(c, g.nodo, g.passo, g);
            return v;
        }
        if (p instanceof Passo.Catena) {
            Passo.Catena ca = (Passo.Catena) p;
            Lavoro.CatenaM ct = g.catena != null ? g.catena : Lavoro.CatenaM.nuova();
            Passo.Testo prima = null;
            if ("battuta".equals(ct.fase))
                for (Passo.GiocatoreCatena x : ca.giocatori) if (x.personaggio.equals(ct.scelto)) { prima = x.prima; break; }
            if (prima != null) {
                Vista v = new Vista("battuta");
                v.battuta = prima;
                return v;
            }
            Vista v = new Vista("catena");
            v.catena = ca;
            v.avversario = risolvi(ca.avversario, g);
            v.giocatori = new ArrayList<>();
            for (String chi : giocatoriCatena(ca, g)) v.giocatori.add(new Vista.GiocatoreInCatena(chi, ct.vinti.contains(chi)));
            v.fase = "scelta".equals(ct.fase) ? "scelta" : "duello";
            v.scelto = ct.scelto;
            v.sblocchi = sblocchiDopo(c, g.nodo, g.passo, g);
            return v;
        }
        if (p instanceof Passo.Testo) {
            Passo.Testo t = (Passo.Testo) p;
            Vista v = new Vista(t.tipo);
            if ("battuta".equals(t.tipo)) v.battuta = t;
            else v.passo = t;
            return v;
        }
        if (p instanceof Passo.Scelta) {
            Passo.Scelta sc = (Passo.Scelta) p;
            Vista v = new Vista("scelta");
            v.scelta = sc;
            v.opzioni = new ArrayList<>();
            for (int i = 0; i < sc.opzioni.size(); i++) if (valuta(sc.opzioni.get(i).se, g)) v.opzioni.add(new Vista.OpzioneVisibile(i, sc.opzioni.get(i)));
            return v;
        }
        return new Vista("mappa");
    }

    /** {@code sblocchiDopo}: the unlocks after a match, up to the next shown step: they come with the win. */
    public static List<String> sblocchiDopo(Carriera c, String idNodo, int passo, Stato s) {
        return sblocchiDopo(c, idNodo, passo, s == null ? null : new Lavoro(s));
    }

    static List<String> sblocchiDopo(Carriera c, String idNodo, int passo, Lavoro s) {
        List<String> out = new ArrayList<>();
        List<Passo> passi = c.nodo(idNodo).passi;
        for (int i = passo + 1; i < passi.size(); i++) {
            Passo p = passi.get(i);
            if (MOSTRATI.contains(p.tipo) || p instanceof Passo.Partita || p instanceof Passo.Catena || p instanceof Passo.Scelta) break;
            if (p instanceof Passo.Sblocco) {
                Passo.Sblocco sb = (Passo.Sblocco) p;
                if (sb.se == null || (s != null && valuta(sb.se, s))) out.add(sb.sblocco);
            }
        }
        return out;
    }

    // --- steps that are not shown

    private static void applica(Lavoro s, Passo p, List<Evento> eventi, boolean silenzioso) {
        if (p instanceof Passo.Sfondo) {
            Passo.Sfondo x = (Passo.Sfondo) p;
            // Another place empties the stage; a variant of the same background does not.
            if (!Objects.equals(s.sfondo, x.sfondo)) s.sprite = new LinkedHashMap<>();
            s.sfondo = x.sfondo;
            s.variante = vero(x.variante) ? x.variante : null;
        } else if (p instanceof Passo.Sprite) {
            Passo.Sprite x = (Passo.Sprite) p;
            if ("esce".equals(x.azione)) {
                s.sprite.remove(x.sprite);
                if (!silenzioso) eventi.add(Evento.esce(x.sprite, vero(x.posa) ? x.posa : null));
            } else s.sprite.put(x.sprite, x.posa != null ? x.posa : "");
        } else if (p instanceof Passo.Effetto) {
            Passo.Effetto x = (Passo.Effetto) p;
            if (!silenzioso) eventi.add("scossa".equals(x.effetto) ? Evento.scossa() : Evento.sfarfallio(vero(x.variante) ? x.variante : null));
        } else if (p instanceof Passo.Suono) {
            if (!silenzioso) eventi.add(Evento.suono(((Passo.Suono) p).suono));
        } else if (p instanceof Passo.Segno) {
            Passo.Segno x = (Passo.Segno) p;
            if (x.se == null || valuta(x.se, s)) s.segni.put(x.segno, x.valore);
        } else if (p instanceof Passo.Sblocco) {
            Passo.Sblocco x = (Passo.Sblocco) p;
            if (x.se == null || valuta(x.se, s)) sblocca(s, x.sblocco, eventi);
        } else if (p instanceof Passo.Achievement) {
            ottieni(s, ((Passo.Achievement) p).achievement, eventi);
        } else if (p instanceof Passo.Tappa) {
            // Format 0.3: announced at every passage, also when skipping; the account keeps it once (CAR003, F5).
            eventi.add(Evento.tappa(((Passo.Tappa) p).tappa));
        }
    }

    private static void sblocca(Lavoro s, String id, List<Evento> eventi) {
        if (!s.sblocchi.contains(id)) {
            s.sblocchi.add(id);
            eventi.add(Evento.sblocco(id));
        }
        aggiungi(s.nuoviSblocchi, id);
    }

    private static void ottieni(Lavoro s, String id, List<Evento> eventi) {
        if (s.achievement.contains(id)) return;
        s.achievement.add(id);
        aggiungi(s.nuoviAchievement, id);
        eventi.add(Evento.achievement(id));
    }

    /** Achievements with «quando» are checked after every move, until nothing changes. */
    private static void controllaAchievement(Carriera c, Lavoro s, List<Evento> eventi) {
        for (boolean cambiato = true; cambiato; ) {
            cambiato = false;
            for (Carriera.Achievement a : c.achievement)
                if (a.quando != null && !s.achievement.contains(a.id) && valuta(a.quando, s)) {
                    ottieni(s, a.id, eventi);
                    cambiato = true;
                }
        }
    }

    /**
     * {@code assesta}: moves the node on to a screen to show. NORMALE stops at lines, choices and matches; SALTA passes lines,
     * narrations and messages too; SCELTA passes matches as well (already played), for the return to the choice.
     */
    static void assesta(Carriera c, Lavoro s, List<Evento> eventi, Modo modo) {
        while (vero(s.nodo)) {
            Nodo n = c.nodo(s.nodo);
            Passo p = passoAt(n, s.passo);
            if (p == null) {
                // Of the conditional exits the first whose condition holds.
                for (Nodo.Uscita u : n.uscite) if (valuta(u.se, s)) {
                    esci(s, u.verso);
                    return;
                }
                throw new IllegalStateException("il nodo " + n.id + " è finito senza uscita");
            }
            if (MOSTRATI.contains(p.tipo)) {
                if (modo == Modo.NORMALE && visibile(p, s)) return;
                s.passo++;
                continue;
            }
            if (p instanceof Passo.Scelta) {
                // A choice «se c'è» without visible options is passed.
                Passo.Scelta sc = (Passo.Scelta) p;
                if (sc.facoltativa && sc.opzioni.stream().noneMatch(o -> valuta(o.se, s))) {
                    s.passo++;
                    continue;
                }
                return;
            }
            if (p instanceof Passo.Partita || p instanceof Passo.Catena) {
                if (modo == Modo.SCELTA) {
                    s.passo++;
                    continue;
                }
                return;
            }
            applica(s, p, eventi, modo != Modo.NORMALE);
            s.passo++;
        }
    }

    private static void esci(Lavoro s, Destinazione d) {
        s.nodo = null;
        s.passo = 0;
        s.ritento = null;
        s.sconfitta = false;
        s.catena = null;
        if (d.fine != null) {
            s.fine = d.fine;
            s.finale = Nomi.idFinale(d);
            aggiungi(s.finali, s.finale);
            s.prossimi = new ArrayList<>();
            s.giri++;
        } else s.prossimi = new ArrayList<>(List.of(d));
    }

    private static Risultato fatto(Carriera c, Lavoro s, List<Evento> eventi) {
        controllaAchievement(c, s, eventi);
        return new Risultato(s.stato(), eventi);
    }

    // --- moves

    /** {@code ottieniAchievement}: an achievement that does not come from a step of the story (the board). */
    public static Risultato ottieniAchievement(Carriera c, Stato s0, String id) {
        Lavoro s = new Lavoro(s0);
        List<Evento> eventi = new ArrayList<>();
        ottieni(s, id, eventi);
        return new Risultato(s.stato(), eventi);
    }

    /** {@code entra}: entering a node from the map. */
    public static Risultato entra(Carriera c, Stato s0, String id) {
        Destinazione d = null;
        for (Destinazione x : s0.giro.prossimi) if (x.versoNodo() && x.nodo.equals(id)) { d = x; break; }
        if (d == null) throw new MossaRifiutata("il nodo " + id + " non è disponibile");
        if (!entrabile(c, s0, id)) throw new MossaRifiutata("la condizione del nodo " + id + " non vale");
        Lavoro s = new Lavoro(s0);
        List<Evento> eventi = new ArrayList<>();
        s.nodo = id;
        s.passo = 0;
        s.prossimi = new ArrayList<>();
        s.catena = null;
        aggiungi(s.visti, id);
        aggiungi(s.esplorati, id);
        assesta(c, s, eventi, "scelta".equals(d.da) ? Modo.SCELTA : Modo.NORMALE);
        return fatto(c, s, eventi);
    }

    public static boolean entrabile(Carriera c, Stato s, String id) { return valuta(c.nodo(id).condizione, s); }

    /** The line the opponent says to whoever was chosen, before a chain duel: not a step of the node. */
    private static boolean battutaDiCatena(Stato s) { return s.giro.catena != null && "battuta".equals(s.giro.catena.fase); }

    private static boolean testuale(Vista v) {
        return "battuta".equals(v.tipo) || "narrazione".equals(v.tipo) || "messaggio".equals(v.tipo);
    }

    /** {@code avanti}: a tap on a line, a narration, a message or the retry line. */
    public static Risultato avanti(Carriera c, Stato s0) {
        Lavoro s = new Lavoro(s0);
        List<Evento> eventi = new ArrayList<>();
        Vista v = vista(c, s0);
        if ("ritento".equals(v.tipo)) {
            s.ritento = null;
            return fatto(c, s, eventi);
        }
        if (!testuale(v)) throw new MossaRifiutata("avanti non vale su " + v.tipo);
        if (battutaDiCatena(s0)) {
            s.catena.fase = "duello";
            return fatto(c, s, eventi);
        }
        s.passo++;
        assesta(c, s, eventi, Modo.NORMALE);
        return fatto(c, s, eventi);
    }

    /** {@code salta}: on to the next choice or match, or the end of the node; during the retry, straight to the match. */
    public static Risultato salta(Carriera c, Stato s0) {
        Lavoro s = new Lavoro(s0);
        List<Evento> eventi = new ArrayList<>();
        Vista v = vista(c, s0);
        if ("ritento".equals(v.tipo)) {
            s.ritento = null;
            return fatto(c, s, eventi);
        }
        if (!testuale(v)) return new Risultato(s0, List.of());
        if (battutaDiCatena(s0)) {
            s.catena.fase = "duello";
            return fatto(c, s, eventi);
        }
        s.passo++;
        assesta(c, s, eventi, Modo.SALTA);
        return fatto(c, s, eventi);
    }

    public static Risultato scegli(Carriera c, Stato s0, int indice) {
        Vista v = vista(c, s0);
        if (!"scelta".equals(v.tipo) || v.opzioni.stream().noneMatch(o -> o.indice == indice)) throw new MossaRifiutata("opzione non disponibile");
        Lavoro s = new Lavoro(s0);
        List<Evento> eventi = new ArrayList<>();
        Passo.Opzione o = v.scelta.opzioni.get(indice);
        if (o.segni != null) s.segni.putAll(o.segni);
        if (o.sblocchi != null) for (String id : o.sblocchi) sblocca(s, id, eventi);
        if (o.verso != null) esci(s, o.verso);
        else {
            s.passo++;
            assesta(c, s, eventi, Modo.NORMALE);
        }
        return fatto(c, s, eventi);
    }

    /** {@code scegliGiocatore}: before a match «a scelta», who plays for the player. */
    public static Risultato scegliGiocatore(Carriera c, Stato s0, String chi) {
        Vista v = vista(c, s0);
        if (!"partita".equals(v.tipo) || v.aScelta == null || !v.aScelta.contains(chi)) throw new MossaRifiutata(chi + " non si può scegliere qui");
        Lavoro s = new Lavoro(s0);
        s.scelto = chi;
        return new Risultato(s.stato(), List.of());
    }

    /** {@code scegliCatena}: in a chain match, who plays the next duel among those who have not won yet. */
    public static Risultato scegliCatena(Carriera c, Stato s0, String chi) {
        Vista v = vista(c, s0);
        if (!"catena".equals(v.tipo) || !"scelta".equals(v.fase)) throw new MossaRifiutata("nessuna catena in cui scegliere");
        if (v.giocatori.stream().noneMatch(x -> x.chi.equals(chi) && !x.vinto))
            throw new MossaRifiutata(chi + " non si può scegliere: non è in catena o ha già vinto");
        Lavoro s = new Lavoro(s0);
        if (s.catena == null) s.catena = Lavoro.CatenaM.nuova();
        s.catena.scelto = chi;
        boolean prima = false;
        for (Passo.GiocatoreCatena x : v.catena.giocatori) if (x.personaggio.equals(chi)) { prima = x.prima != null; break; }
        s.catena.fase = prima ? "battuta" : "duello";
        return new Risultato(s.stato(), List.of());
    }

    public static Risultato vinci(Carriera c, Stato s0) {
        Vista v0 = vista(c, s0);
        if ("catena".equals(v0.tipo)) {
            // A duel won: the chain goes on. The node is left only when everybody has won.
            if (!"duello".equals(v0.fase)) throw new MossaRifiutata("prima si sceglie chi gioca");
            Lavoro s = new Lavoro(s0);
            List<Evento> eventi = new ArrayList<>();
            Lavoro.CatenaM ct = s.catena;
            ct.vinti.add(ct.scelto);
            ct.scelto = null;
            ct.fase = "scelta";
            if (v0.giocatori.stream().allMatch(x -> ct.vinti.contains(x.chi))) {
                s.catena = null;
                aggiungi(s.vinti, s.nodo);
                s.passo++;
                assesta(c, s, eventi, Modo.NORMALE);
            }
            return fatto(c, s, eventi);
        }
        if (!"partita".equals(v0.tipo)) throw new MossaRifiutata("nessuna partita da vincere");
        if (v0.giocatore == null) throw new MossaRifiutata("prima si sceglie chi gioca");
        Lavoro s = new Lavoro(s0);
        List<Evento> eventi = new ArrayList<>();
        s.scelto = null;
        aggiungi(s.vinti, s.nodo);
        s.passo++;
        assesta(c, s, eventi, Modo.NORMALE);
        return fatto(c, s, eventi);
    }

    /** {@code perdi}: a defeat that opens a branch leads there by itself (P3); the others lead to the retry screen. */
    public static Risultato perdi(Carriera c, Stato s0) {
        Vista v = vista(c, s0);
        if ("catena".equals(v.tipo)) {
            // The first defeat ends the chain, with no retry: on to [Sconfitta: …].
            if (!"duello".equals(v.fase)) throw new MossaRifiutata("prima si sceglie chi gioca");
            Lavoro s = new Lavoro(s0);
            List<Evento> eventi = new ArrayList<>();
            aggiungi(s.persi, s.nodo);
            s.tentativi.merge(s.nodo, 1, Integer::sum);
            esci(s, v.catena.sconfitta);
            eventi.add(Evento.ramo());
            return fatto(c, s, eventi);
        }
        if (!"partita".equals(v.tipo)) throw new MossaRifiutata("nessuna partita da perdere");
        if (v.giocatore == null) throw new MossaRifiutata("prima si sceglie chi gioca");
        Lavoro s = new Lavoro(s0);
        List<Evento> eventi = new ArrayList<>();
        s.scelto = null;
        aggiungi(s.persi, s.nodo);
        s.tentativi.merge(s.nodo, 1, Integer::sum);
        if (v.partita.sconfitta != null) {
            esci(s, v.partita.sconfitta);
            eventi.add(Evento.ramo());
        } else s.sconfitta = true;
        return fatto(c, s, eventi);
    }

    /** {@code ritenta}: after the defeat, a retry line in turn among those written (P2), then the match again. */
    public static Risultato ritenta(Carriera c, Stato s0) {
        Vista v = vista(c, s0);
        if (!"sconfitta".equals(v.tipo)) throw new MossaRifiutata("nessuna sconfitta");
        Lavoro s = new Lavoro(s0);
        int n = v.partita.ritento == null ? 0 : v.partita.ritento.size();
        s.sconfitta = false;
        s.ritento = n > 0 ? (s.tentativi.getOrDefault(s.nodo, 1) - 1) % n : null;
        return fatto(c, s, new ArrayList<>());
    }
}
