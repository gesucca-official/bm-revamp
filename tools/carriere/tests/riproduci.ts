// CA-0g, G0: come si applica una mossa di una traccia di conformità (tracce/README.md) al motore TypeScript. Chi riscrive il motore
// (CA-0f, lato server) scrive la sua versione di queste due funzioni e rilegge lo stesso file.
import {avanti, entra, nuovoAccount, nuovoGiro, ottieniAchievement, perdi, ritenta, salta, scegli, scegliCatena, scegliGiocatore, vinci, vista,
  type Evento, type Stato} from '../src/gioco/motore.ts';
import type {Carriera} from '../src/formato.ts';

export type Azione =
  | {tipo: 'nuovoGiro' | 'avanti' | 'salta' | 'vinci' | 'perdi' | 'ritenta'}
  | {tipo: 'entra'; nodo: string}
  | {tipo: 'scegli'; indice: number}
  | {tipo: 'scegliGiocatore' | 'scegliCatena'; chi: string}
  | {tipo: 'achievement'; id: string};

export type Schermata = Record<string, unknown> & {tipo: string};
export type Mossa = {azione: Azione} & ({rifiutata: true} | {rifiutata?: undefined; schermata: Schermata; stato: Stato; eventi: Evento[]});
export type Tracce = {tracce: 1; carriera: string; versione: number; casi: {nome: string; mosse: Mossa[]}[]};

/** Lo stato dopo la mossa e gli eventi; un'azione fuori posto lancia. Senza stato precedente vale solo «nuovoGiro», da un account vuoto. */
export function applica(c: Carriera, s: Stato | undefined, a: Azione): {stato: Stato; eventi: Evento[]} {
  if (a.tipo === 'nuovoGiro') return {stato: s ? nuovoGiro(c, s.account, s.giro) : nuovoGiro(c, nuovoAccount()), eventi: []};
  if (!s) throw new Error('la prima mossa di un caso è «nuovoGiro»');
  switch (a.tipo) {
    case 'entra': return entra(c, s, a.nodo);
    case 'avanti': return avanti(c, s);
    case 'salta': return salta(c, s);
    case 'scegli': return scegli(c, s, a.indice);
    case 'scegliGiocatore': return scegliGiocatore(c, s, a.chi);
    case 'scegliCatena': return scegliCatena(c, s, a.chi);
    case 'vinci': return vinci(c, s);
    case 'perdi': return perdi(c, s);
    case 'ritenta': return ritenta(c, s);
    case 'achievement': return ottieniAchievement(c, s, a.id);
  }
}

/** Ciò che di una schermata decide quali mosse sono lecite e quale partita si prepara; il testo si legge dal pacchetto. */
export function schermata(c: Carriera, s: Stato): Schermata {
  const v = vista(c, s);
  switch (v.tipo) {
    case 'scelta': return {tipo: v.tipo, opzioni: v.opzioni.map(o => o.indice)};
    // CA-0f, F0: «aScelta» c'è solo nelle partite a scelta, la catena solo dove c'è una catena: la «prova» non ha né l'una né l'altra.
    case 'partita': return {tipo: v.tipo, modo: v.partita.modo, giocatore: v.giocatore, ...(v.aScelta ? {aScelta: v.aScelta} : {}), avversari: v.avversari, sblocchi: v.sblocchi};
    case 'catena': return {tipo: v.tipo, avversario: v.avversario, giocatori: v.giocatori, fase: v.fase, scelto: v.scelto, sblocchi: v.sblocchi};
    case 'fine': return {tipo: v.tipo, esito: v.esito, finale: v.finale.id};
    default: return {tipo: v.tipo};
  }
}
