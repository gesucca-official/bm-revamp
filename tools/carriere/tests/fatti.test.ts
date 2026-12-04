// CA-0f F5 (DC27, DC28): formato 0.3, `[Carta: …]` dopo una partita e il passo `[Tappa: …]`; il motore emette l'evento `tappa`.
// Le storie non le usano ancora (DC28 (1)): le prove scrivono i comandi in una copia della «prova».
import {test} from 'node:test';
import assert from 'node:assert/strict';
import {converti} from '../src/converti.ts';
import {avanti, entra, nuovoAccount, nuovoGiro, scegli, vinci, vista, type Evento, type Stato} from '../src/gioco/motore.ts';
import {valida} from '../src/valida.ts';
import type {Carriera, Partita} from '../src/formato.ts';
import {cast, mdProva} from './aiuto.ts';

const PARTITA_1 = '→ Partita 1: Mara (giocatore) contro Spazienzio\n';
const PARTITA_3 = '→ Partita 3: Piera (giocatore) contro {alleato}\n';
const SBLOCCO = '[Sblocca: starter-piera]\n';

/** La «prova» con la carta rara alla partita 1, non comune alla 3 e la tappa del superboss dopo lo sblocco. */
const conFatti = mdProva.replace(PARTITA_1, PARTITA_1 + '\n[Carta: rara]\n').replace(PARTITA_3, PARTITA_3 + '\n[Carta: non comune]\n')
  .replace(SBLOCCO, SBLOCCO + '\n[Tappa: superboss]\n');

const converte = (md: string) => converti(md, cast, 'prova');
const errori = (md: string) => converte(md).problemi.filter(p => p.livello === 'errore').map(p => p.messaggio);
const partite = (c: Carriera) => c.nodi.flatMap(n => n.passi.filter((p): p is Partita => p.tipo === 'partita'));

test('formato 0.3: [Carta: …] dà la rarità della partita, [Tappa: …] è un passo; il pacchetto è valido', () => {
  assert.notEqual(conFatti, mdProva);
  const {carriera, problemi} = converte(conFatti);
  assert.deepEqual(problemi.filter(p => p.livello === 'errore'), []);
  // Nessun avviso nuovo: gli stessi della «prova» senza i comandi.
  assert.equal(problemi.filter(p => p.livello === 'avviso').length, converte(mdProva).problemi.filter(p => p.livello === 'avviso').length);
  assert.deepEqual(partite(carriera).map(p => [p.id, p.carta]), [['partita-1', 'rara'], ['partita-2', undefined], ['partita-3', 'non-comune']]);
  const d = carriera.nodi.find(n => n.id === 'nodo-d')!;
  assert.deepEqual(d.passi.filter(p => p.tipo === 'sblocco' || p.tipo === 'tappa').map(p => p.tipo), ['sblocco', 'tappa']);
  assert.ok(d.passi.some(p => p.tipo === 'tappa' && p.tappa === 'superboss'));
  assert.equal(carriera.formato, '1.0');  // CA-0f F6: formato 1.0 (F13)
  assert.deepEqual(valida(JSON.parse(JSON.stringify(carriera)), cast), []);
});

test('formato 0.3, errori di carte e tappe (F12)', () => {
  const casi: [string, RegExp][] = [
    [conFatti.replace('[Carta: rara]', '[Carta: epica]'), /carta sconosciuta: «epica»/],
    [conFatti.replace('[Carta: rara]', '[Carta: rara]\n\n[Carta: comune]'), /due \[Carta: …\] sulla stessa partita/],
    [mdProva.replace('## Nodo A — Il bancone vuoto\n', '## Nodo A — Il bancone vuoto\n\n[Carta: rara]\n'), /\[Carta: …\] senza una partita prima/],
    [conFatti.replace('[Tappa: superboss]', '[Tappa: campione]'), /tappa sconosciuta: «campione»/],
    [conFatti.replace('[Tappa: superboss]', '[Tappa: pvp]'), /\[Tappa: pvp\] non si scrive/],
    [conFatti.replace('[Tappa: superboss]', '[Tappa: tutorial]'), /la tappa tutorial vale solo nella carriera tutorial/],
    [conFatti.replace('[Tappa: superboss]', '[Tappa: primo finale]'), /la tappa primo-finale vale solo nella carriera principale/],
    [mdProva.replace(PARTITA_1, PARTITA_1 + '\n→ Partita 9: Mara (giocatore) contro Spazienzio\n'), /il nodo «Nodo B» ha due partite/],
  ];
  for (const [md, atteso] of casi) {
    assert.notEqual(md, conFatti);
    assert.ok(errori(md).some(m => atteso.test(m)), `manca ${atteso}: ${errori(md).join(' | ')}`);
  }
  // Nella sua carriera la tappa si scrive.
  assert.deepEqual(errori(conFatti.replace('[Carriera: prova;', '[Carriera: tutorial;').replace('[Tappa: superboss]', '[Tappa: tutorial]')), []);
});

test('il controllo dei pacchetti rifiuta rarità e tappe fuori elenco', () => {
  const c = JSON.parse(JSON.stringify(converte(conFatti).carriera));
  const p1 = c.nodi.find((n: {id: string}) => n.id === 'nodo-b').passi.find((p: {tipo: string}) => p.tipo === 'partita');
  p1.carta = 'epica';
  const t = c.nodi.find((n: {id: string}) => n.id === 'nodo-d').passi.find((p: {tipo: string}) => p.tipo === 'tappa');
  t.tappa = 'pvp';
  const e = valida(c, cast);
  assert.ok(e.some(m => m.includes('.carta') && m.includes('atteso uno fra comune, non-comune, rara')), e.join(' | '));
  assert.ok(e.some(m => m.includes('.tappa') && m.includes('atteso uno fra')), e.join(' | '));
});

/** Gioca la carriera vincendo ogni partita e prendendo la prima opzione, fino all'evento cercato o alla fine. */
function finoA(c: Carriera, s: Stato, cerca: (e: Evento) => boolean): {stato: Stato; eventi: Evento[]} {
  const eventi: Evento[] = [];
  for (let i = 0; i < 300; i++) {
    const v = vista(c, s);
    let r;
    if (v.tipo === 'fine') break;
    if (v.tipo === 'mappa') r = entra(c, s, (s.giro.prossimi[0] as {nodo: string}).nodo);
    else if (v.tipo === 'scelta') r = scegli(c, s, v.opzioni[0].indice);
    else if (v.tipo === 'partita') r = vinci(c, s);
    else r = avanti(c, s);
    s = r.stato;
    eventi.push(...r.eventi);
    if (r.eventi.some(cerca)) break;
  }
  return {stato: s, eventi};
}

test('il motore emette l\'evento tappa a ogni passaggio, lo sblocco una volta per account', () => {
  const c = JSON.parse(JSON.stringify(converte(conFatti).carriera)) as Carriera;
  const tappa = (e: Evento) => e.tipo === 'tappa';
  const primo = finoA(c, nuovoGiro(c, nuovoAccount()), tappa);
  assert.deepEqual(primo.eventi.filter(e => e.tipo === 'sblocco' || e.tipo === 'tappa'),
    [{tipo: 'sblocco', sblocco: 'starter-piera'}, {tipo: 'tappa', tappa: 'superboss'}]);
  // Un giro nuovo sullo stesso account: la tappa torna (la registra una volta il server), lo sblocco no.
  const secondo = finoA(c, nuovoGiro(c, primo.stato.account, primo.stato.giro), tappa);
  assert.deepEqual(secondo.eventi.filter(e => e.tipo === 'sblocco' || e.tipo === 'tappa'), [{tipo: 'tappa', tappa: 'superboss'}]);
});
