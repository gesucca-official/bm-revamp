// CA-0f, F0: il legame personaggio del cast → starter del set (campo `starter` di cast.json). Un personaggio che in una carriera gioca,
// da giocatore o da avversario, ha bisogno di uno starter vivo perché il server possa preparare la partita; chi non ce l'ha si segnala con un
// avviso, non con un errore (oggi Sergio e Duccio). Funzioni pure: la lettura del set è in serbatoio.ts.
import type {Carriera, Cast, Rif} from './formato.ts';

/** I personaggi che giocano una partita della carriera: da giocatore o da avversario, comunque la partita li nomini. */
export function chiGioca(c: Carriera): string[] {
  // I valori che ogni segno può prendere: un riferimento a un segno porta al tavolo uno di loro.
  const valori = new Map<string, Set<string>>();
  const segna = (segno: string, v: string) => (valori.get(segno) ?? valori.set(segno, new Set()).get(segno)!).add(v);
  for (const n of c.nodi) for (const p of n.passi) {
    if (p.tipo === 'segno') segna(p.segno, p.valore);
    if (p.tipo === 'scelta') for (const o of p.opzioni) for (const [s, v] of Object.entries(o.segni ?? {})) segna(s, v);
  }
  const nomi = (r: Rif): string[] => 'personaggio' in r ? [r.personaggio]
    : [...('sceltaFra' in r ? r.sceltaFra : []), ...(r.segno ? valori.get(r.segno) ?? [] : [])];
  const out = new Set<string>();
  for (const n of c.nodi) for (const p of n.passi) {
    if (p.tipo === 'partita') {
      for (const x of nomi(p.giocatore)) out.add(x);
      for (const x of Array.isArray(p.avversari) ? p.avversari.flatMap(nomi) : p.avversari.altriFra) out.add(x);
    }
    if (p.tipo === 'catena') for (const x of [...p.giocatori.map(g => g.personaggio), ...nomi(p.avversario)]) out.add(x);
  }
  return [...out].sort();
}

export type EsitoStarter = {giocano: string[]; conStarter: string[]; avvisi: string[]};

/** Ogni `starter` del cast contro i mazzi del set, e ogni personaggio che gioca contro il suo starter. `mazzi`: gli id del set. */
export function controllaStarter(carriere: Carriera[], cast: Cast, mazzi: string[]): EsitoStarter {
  const dove = new Map<string, string[]>();
  for (const c of carriere) for (const id of chiGioca(c)) dove.set(id, [...(dove.get(id) ?? []), c.id]);
  const vivo = (id: string) => { const s = cast.personaggi[id]?.starter; return s !== undefined && mazzi.includes(s); };
  const avvisi: string[] = [];
  for (const [id, p] of Object.entries(cast.personaggi)) {
    if (p.starter !== undefined && !mazzi.includes(p.starter)) avvisi.push(`${p.nome}: lo starter «${p.starter}» non è fra i mazzi del set`);
    const carriereDi = dove.get(id);
    if (carriereDi && !vivo(id)) avvisi.push(`${p.nome} gioca (${carriereDi.join(', ')}) ma non ha uno starter vivo`);
  }
  const giocano = [...dove.keys()].sort();
  return {giocano, conStarter: giocano.filter(vivo), avvisi};
}
