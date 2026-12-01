// CA-0f, F0: il legame personaggio del cast → starter del set (src/starter.ts, cast.json, sets/base.json di sola lettura).
import test from 'node:test';
import assert from 'node:assert/strict';
import {cast, catalogo, mdPrincipale, mdProva, mdTutorial, carriera} from './aiuto.ts';
import {chiGioca, controllaStarter} from '../src/starter.ts';
import {impronte} from '../src/pacchetto.ts';
import {leggiMazziSet} from '../src/serbatoio.ts';
import type {Carriera, Cast, Passo} from '../src/formato.ts';

const mazzi = leggiMazziSet();
const tre = () => [carriera(mdTutorial), carriera(mdProva), carriera(mdPrincipale)];
const senza = (c: Cast): Cast => { const x = structuredClone(c); for (const p of Object.values(x.personaggi)) delete p.starter; return x; };

test('ogni starter del cast è un mazzo del set, con il nome del personaggio', () => {
  const legati = Object.values(cast.personaggi).filter(p => p.starter !== undefined);
  for (const p of legati) assert.equal(mazzi.find(m => m.id === p.starter)?.name, p.nome, `${p.nome}: ${p.starter}`);
  assert.equal(new Set(legati.map(p => p.starter)).size, legati.length, 'due personaggi sullo stesso starter');
});

test('nelle tre carriere solo Sergio e Duccio giocano senza uno starter vivo, e sono avvisi', () => {
  const r = controllaStarter(tre(), cast, mazzi.map(m => m.id));
  assert.deepEqual(r.giocano, ['beppe', 'celestina', 'duccio', 'mara', 'piera', 'sergio', 'spazienzio']);
  assert.deepEqual(r.conStarter, ['beppe', 'celestina', 'mara', 'piera', 'spazienzio']);
  assert.deepEqual(r.avvisi, ['Sergio gioca (principale) ma non ha uno starter vivo', 'Duccio gioca (principale) ma non ha uno starter vivo']);
});

test('uno sblocco «starter-<personaggio>» delle storie porta a un personaggio con uno starter', () => {
  // La proposta di CA-0f (§4): il server traduce lo sblocco nello starter del set passando dal cast.
  const sblocchi = new Set(tre().flatMap(c => c.nodi.flatMap(n => n.passi.flatMap(p => p.tipo === 'sblocco' ? [p.sblocco]
    : p.tipo === 'scelta' ? p.opzioni.flatMap(o => o.sblocchi ?? []) : []))).filter(s => s.startsWith('starter-')));
  assert.ok(sblocchi.size > 0);
  for (const s of sblocchi) assert.ok(cast.personaggi[s.slice('starter-'.length)]?.starter, s);
});

test('chi gioca: giocatore e avversari, comunque la partita li nomini', () => {
  const passi = [
    {tipo: 'segno', segno: 'x', valore: 'da-un-passo', riga: 1},
    {tipo: 'segno', segno: 'non-al-tavolo', valore: 'si', riga: 1},
    {tipo: 'scelta', modo: 'muta', opzioni: [{etichetta: 'a', segni: {y: 'da-una-scelta'}}], riga: 1},
    {tipo: 'partita', id: 'p1', modo: 'duello', giocatore: {personaggio: 'fisso'}, avversari: [{segno: 'x'}], riga: 1},
    {tipo: 'partita', id: 'p2', modo: 'ffa', giocatore: {segno: 'y', sceltaFra: ['a-scelta']}, avversari: {altriFra: ['fra-gli-altri']}, riga: 1},
    {tipo: 'catena', id: 'p3', avversario: {personaggio: 'boss'}, giocatori: [{personaggio: 'in-catena'}], sconfitta: {fine: 'fallita'}, riga: 1},
  ] as Passo[];
  const c = {id: 'finta', nodi: [{id: 'n', passi}]} as unknown as Carriera;
  assert.deepEqual(chiGioca(c), ['a-scelta', 'boss', 'da-un-passo', 'da-una-scelta', 'fisso', 'fra-gli-altri', 'in-catena']);
});

test('un id che il set non ha si avvisa, giochi o no il personaggio; chi non gioca e non ha starter tace', () => {
  const c = structuredClone(cast);
  c.personaggi.piera.starter = 'starter-nessuno';
  c.personaggi.grappino.starter = 'starter-cane';
  const r = controllaStarter([carriera(mdTutorial)], c, mazzi.map(m => m.id));
  assert.deepEqual(r.avvisi, ['Piera: lo starter «starter-nessuno» non è fra i mazzi del set', 'Piera gioca (tutorial) ma non ha uno starter vivo',
    'Grappino: lo starter «starter-cane» non è fra i mazzi del set']);
  assert.deepEqual(r.conStarter, ['mara', 'spazienzio']);
});

test('il campo starter non entra nell\'impronta del cast: nessun pacchetto cambia', () => {
  for (const md of [mdTutorial, mdProva, mdPrincipale]) {
    const c = carriera(md);
    assert.deepEqual(impronte(md, c, cast, catalogo), impronte(md, c, senza(cast), catalogo));
  }
});
