// CA-0g, G0 e CA-0f, F0: le tracce di conformità (tracce/*.json) contro il motore, sulle carriere dei pacchetti committati.
// Gli attesi sono scritti nei file e non si rigenerano per tornare al verde.
import {test} from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import {comeCarriera} from '../src/valida.ts';
import {finali, type Stato} from '../src/gioco/motore.ts';
import {applica, schermata, type Tracce} from './riproduci.ts';
import {cast} from './aiuto.ts';

const leggi = (p: string) => JSON.parse(fs.readFileSync(new URL(p, import.meta.url), 'utf8'));
const json = (v: unknown) => JSON.parse(JSON.stringify(v));
const carica = (id: string) => {
  const pacchetto = leggi(`../pacchetti/${id}.json`);
  return {pacchetto, c: comeCarriera(pacchetto.carriera, cast), tracce: leggi(`../tracce/${id}.json`) as Tracce};
};
const [prova, tutorial, principale] = ['prova', 'tutorial', 'principale'].map(carica);
const {c, tracce} = prova;

for (const x of [prova, tutorial, principale]) {
  const id: string = x.pacchetto.id;
  test(`le tracce sono di questa versione del pacchetto «${id}»`, () => {
    assert.deepEqual([x.tracce.tracce, x.tracce.carriera, x.tracce.versione], [1, id, x.pacchetto.versione]);
  });

  for (const caso of x.tracce.casi) {
    test(`conformità, ${id}: ${caso.nome}`, () => {
      let s: Stato | undefined;
      caso.mosse.forEach((m, i) => {
        const dove = `mossa ${i + 1} (${JSON.stringify(m.azione)})`;
        const prima = json(s ?? null);
        if (m.rifiutata) assert.throws(() => applica(x.c, s, m.azione), Error, `${dove}: doveva essere rifiutata`);
        const r = m.rifiutata ? undefined : applica(x.c, s, m.azione);
        // Il motore non tocca lo stato che riceve, che accetti la mossa o la rifiuti.
        assert.deepEqual(json(s ?? null), prima, `${dove}: stato di partenza modificato`);
        if (m.rifiutata || !r) return;
        assert.deepEqual(json(r.stato), m.stato, `${dove}: stato`);
        assert.deepEqual(json(r.eventi), m.eventi, `${dove}: eventi`);
        assert.deepEqual(json(schermata(x.c, r.stato)), m.schermata, `${dove}: schermata`);
        s = r.stato;
      });
    });
  }
}

const insieme = (l: string[]) => [...new Set(l)].sort();
const fatte = (t: Tracce) => t.casi.flatMap(x => x.mosse).flatMap(m => m.rifiutata ? [] : [m]);
const rifiutate = (t: Tracce) => insieme(t.casi.flatMap(x => x.mosse).filter(m => m.rifiutata).map(m => m.azione.tipo));

test('le tracce coprono nodi, finali, achievement e mosse della «prova»', () => {
  const mosse = tracce.casi.flatMap(x => x.mosse);
  const f = fatte(tracce);
  assert.deepEqual(insieme(f.flatMap(m => m.stato.giro.visti)), insieme(c.nodi.map(n => n.id)), 'ogni nodo visitato');
  assert.deepEqual(insieme(f.flatMap(m => m.stato.account.finali)), insieme(finali(c).map(x => x.id)), 'ogni finale raggiunto');
  // «al-suo-posto» è l'achievement che non viene dalla storia (la bacheca): arriva con la mossa «achievement».
  assert.deepEqual(insieme(f.flatMap(m => m.stato.account.achievement)), insieme([...c.achievement.map(a => a.id), 'al-suo-posto']), 'ogni achievement');
  assert.deepEqual(insieme(f.flatMap(m => m.stato.account.sblocchi)), ['starter-piera']);
  // La «prova» non ha partite «a scelta» né a catena: scegliGiocatore e scegliCatena ci sono solo come mosse rifiutate.
  assert.deepEqual(insieme(f.map(m => m.azione.tipo)), ['achievement', 'avanti', 'entra', 'nuovoGiro', 'perdi', 'ritenta', 'salta', 'scegli', 'vinci']);
  assert.deepEqual(insieme(mosse.filter(m => m.rifiutata).map(m => m.azione.tipo)),
    ['avanti', 'entra', 'ritenta', 'scegli', 'scegliCatena', 'scegliGiocatore', 'vinci']);
  assert.deepEqual(insieme(f.map(m => m.schermata.tipo)), ['battuta', 'fine', 'mappa', 'narrazione', 'partita', 'ritento', 'scelta', 'sconfitta']);
  assert.deepEqual(insieme(f.flatMap(m => m.eventi.map(e => e.tipo))), ['achievement', 'esce', 'ramo', 'sblocco']);
});

// CA-0f, F0: ciò che la «prova» non ha. Se un caso si accorcia e perde una di queste parti, lo dicono le prove qui sotto.

/** Dove si va uscendo da un nodo, in tutte le mosse delle tracce: il nodo offerto dalla mappa o il finale raggiunto. */
const dopo = (t: Tracce, nodo: string) => insieme(t.casi.flatMap(x => {
  let prima: string | null = null;
  return x.mosse.flatMap(m => {
    if (m.rifiutata) return [];
    const g = m.stato.giro, era = prima;
    prima = g.nodo;
    if (era !== nodo || g.nodo !== null) return [];
    return [g.finale ?? g.prossimi.map(d => 'nodo' in d ? d.nodo : '').join()];
  });
}));

test('le tracce di tutorial e principale coprono nodi, finali, achievement e sblocchi', () => {
  for (const x of [tutorial, principale]) {
    const f = fatte(x.tracce);
    assert.deepEqual(insieme(f.flatMap(m => m.stato.giro.visti)), insieme(x.c.nodi.map(n => n.id)), `${x.c.id}: ogni nodo, segreti compresi`);
    assert.deepEqual(insieme(f.flatMap(m => m.stato.account.finali)), insieme(finali(x.c).map(k => k.id)), `${x.c.id}: ogni finale`);
    assert.deepEqual(insieme(f.flatMap(m => m.stato.account.achievement)), insieme(x.c.achievement.map(a => a.id)), `${x.c.id}: ogni achievement`);
  }
  // Gli achievement con «quando», che il motore controlla da sé: li ha solo la principale.
  assert.deepEqual(insieme(principale.c.achievement.filter(a => a.quando).map(a => a.id)),
    ['lasciatela-finire', 'lo-diceva-celestina', 'tre-vie', 've-l-avevo-detto']);
  assert.deepEqual(insieme(fatte(principale.tracce).flatMap(m => m.stato.account.sblocchi)), ['pvp', 'starter-beppe', 'starter-celestina', 'starter-piera']);
  assert.deepEqual(insieme(fatte(tutorial.tracce).flatMap(m => m.stato.account.sblocchi)), ['carriera-principale', 'starter-mara', 'starter-spazienzio']);
});

test('le tracce nuove coprono scelta del giocatore, catena, ritento a turno e uscite condizionate', () => {
  const f = fatte(principale.tracce);
  // scelta del giocatore: prima senza nessuno, poi con chi è stato scelto; rifiutata fuori elenco
  assert.ok(f.some(m => m.schermata.tipo === 'partita' && m.schermata.aScelta && m.schermata.giocatore === null));
  assert.ok(f.some(m => m.azione.tipo === 'scegliGiocatore'));
  assert.ok(rifiutate(principale.tracce).includes('scegliGiocatore') && rifiutate(principale.tracce).includes('scegliCatena'));
  // catena: scelta, battuta prima del duello, duello; vinta da tutti e persa
  const catena = f.filter(m => m.stato.giro.catena);
  assert.deepEqual(insieme(catena.map(m => m.stato.giro.catena!.fase)), ['battuta', 'duello', 'scelta']);
  assert.deepEqual(insieme(catena.map(m => m.schermata.tipo)), ['battuta', 'catena']);
  assert.ok(f.some(m => m.stato.giro.vinti.includes('iii5')) && f.some(m => m.stato.giro.persi.includes('iii5')));
  // ritento a turno: in tutte e due le carriere nuove c'è un nodo dove le battute fanno prima, seconda, di nuovo prima
  for (const x of [tutorial, principale]) {
    const turni = x.tracce.casi.map(k => k.mosse.flatMap(m => !m.rifiutata && m.azione.tipo === 'ritenta' ? [`${m.stato.giro.nodo}:${m.stato.giro.ritento}`] : []).join(' '));
    assert.ok(turni.some(t => /(\S+):0 \1:1 \1:0/.test(t)), `${x.c.id}: ${turni.join(' | ')}`);
  }
  // uscite condizionate, da una parte e dall'altra
  assert.deepEqual(dopo(principale.tracce, 'iii2b'), ['iii3b', 'iii4']);
  assert.deepEqual(dopo(principale.tracce, 'iii5'), ['f1', 'f2', 'f3', 's2']);
  assert.deepEqual(dopo(principale.tracce, 'f1'), ['il-serraglio-e-di-tutti', 'il-serraglio-resta']);
  // il ritorno alla scelta, in tutte e due le carriere
  for (const x of [tutorial, principale]) assert.ok(fatte(x.tracce).some(m => m.stato.giro.prossimi.some(d => 'nodo' in d && d.da === 'scelta')), x.c.id);
});
