// CA-0g, G0: le tracce di conformità della «prova» (tracce/prova.json) contro il motore, sulla carriera del pacchetto committato.
// Gli attesi sono scritti nel file e non si rigenerano per tornare al verde.
import {test} from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import {comeCarriera} from '../src/valida.ts';
import {finali, type Stato} from '../src/gioco/motore.ts';
import {applica, schermata, type Tracce} from './riproduci.ts';
import {cast} from './aiuto.ts';

const leggi = (p: string) => JSON.parse(fs.readFileSync(new URL(p, import.meta.url), 'utf8'));
const pacchetto = leggi('../pacchetti/prova.json');
const c = comeCarriera(pacchetto.carriera, cast);
const tracce = leggi('../tracce/prova.json') as Tracce;
const json = (v: unknown) => JSON.parse(JSON.stringify(v));

test('le tracce sono di questa versione del pacchetto della «prova»', () => {
  assert.deepEqual([tracce.tracce, tracce.carriera, tracce.versione], [1, pacchetto.id, pacchetto.versione]);
});

for (const caso of tracce.casi) {
  test(`conformità: ${caso.nome}`, () => {
    let s: Stato | undefined;
    caso.mosse.forEach((m, i) => {
      const dove = `mossa ${i + 1} (${JSON.stringify(m.azione)})`;
      const prima = json(s ?? null);
      if (m.rifiutata) assert.throws(() => applica(c, s, m.azione), Error, `${dove}: doveva essere rifiutata`);
      const r = m.rifiutata ? undefined : applica(c, s, m.azione);
      // Il motore non tocca lo stato che riceve, che accetti la mossa o la rifiuti.
      assert.deepEqual(json(s ?? null), prima, `${dove}: stato di partenza modificato`);
      if (m.rifiutata || !r) return;
      assert.deepEqual(json(r.stato), m.stato, `${dove}: stato`);
      assert.deepEqual(json(r.eventi), m.eventi, `${dove}: eventi`);
      assert.deepEqual(json(schermata(c, r.stato)), m.schermata, `${dove}: schermata`);
      s = r.stato;
    });
  });
}

test('le tracce coprono nodi, finali, achievement e mosse della «prova»', () => {
  const mosse = tracce.casi.flatMap(x => x.mosse);
  const fatte = mosse.flatMap(m => m.rifiutata ? [] : [m]);
  const insieme = (l: string[]) => [...new Set(l)].sort();
  assert.deepEqual(insieme(fatte.flatMap(m => m.stato.giro.visti)), insieme(c.nodi.map(n => n.id)), 'ogni nodo visitato');
  assert.deepEqual(insieme(fatte.flatMap(m => m.stato.account.finali)), insieme(finali(c).map(f => f.id)), 'ogni finale raggiunto');
  // «al-suo-posto» è l'achievement che non viene dalla storia (la bacheca): arriva con la mossa «achievement».
  assert.deepEqual(insieme(fatte.flatMap(m => m.stato.account.achievement)), insieme([...c.achievement.map(a => a.id), 'al-suo-posto']), 'ogni achievement');
  assert.deepEqual(insieme(fatte.flatMap(m => m.stato.account.sblocchi)), ['starter-piera']);
  // La «prova» non ha partite «a scelta» né a catena: scegliGiocatore e scegliCatena ci sono solo come mosse rifiutate.
  assert.deepEqual(insieme(fatte.map(m => m.azione.tipo)), ['achievement', 'avanti', 'entra', 'nuovoGiro', 'perdi', 'ritenta', 'salta', 'scegli', 'vinci']);
  assert.deepEqual(insieme(mosse.filter(m => m.rifiutata).map(m => m.azione.tipo)),
    ['avanti', 'entra', 'ritenta', 'scegli', 'scegliCatena', 'scegliGiocatore', 'vinci']);
  assert.deepEqual(insieme(fatte.map(m => m.schermata.tipo)), ['battuta', 'fine', 'mappa', 'narrazione', 'partita', 'ritento', 'scelta', 'sconfitta']);
  assert.deepEqual(insieme(fatte.flatMap(m => m.eventi.map(e => e.tipo))), ['achievement', 'esce', 'ramo', 'sblocco']);
});
