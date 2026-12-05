// CA-0e: il catalogo dei modificatori di incontro (docs/carriere/modificatori.md, formato 0.2, F11 e F12) e i suoi controlli. Funzioni
// pure: il file lo legge serbatoio.ts. La tabella di M3 è la fonte unica; i limiti dei parametri sono quelli di M2.
// CA-1m (regolamento 2.7, catalogo 0.2, DC43 (5)): la sesta primitiva, Mazzo, con le liste di M4 controllate contro i mazzi del set.
import {slug} from './nomi.ts';
import type {Carriera, Cast, Catena, Partita, Rif} from './formato.ts';

/** Le sei primitive del regolamento 2.7 (R08a (4)): Mazzo dal 2.7 (DC40, supera DC5 (5)). */
export const PRIMITIVE = ['Vista', 'Pesca', 'Recupero', 'Bersagli', 'Protezione', 'Mazzo'] as const;
export type Primitiva = typeof PRIMITIVE[number];
export const GIOCATORE = 'giocatore';
export const COMPUTER = 'computer';

/**
 * Un modificatore risolto. Per Mazzo `liste` porta le liste di M4 che il parametro `liste` nomina, per starter: carta → copie. È la forma
 * che il server legge nel pacchetto (CareerDecks).
 */
export type Modificatore = {id: string; nome: string; testo: string; primitiva: Primitiva; parametri: Record<string, string[]>;
  liste?: Record<string, Record<string, number>>};
/** Una lista di M4: lo starter, N e le carte (carta → copie), nell'ordine del catalogo. */
export type Lista = {id: string; starter: string; n: number; carte: Record<string, number>};
export type Catalogo = {versione: string; voci: Record<string, Modificatore>; liste?: Record<string, Lista>};
/** Le carte regolari di ogni mazzo del set (sets/base.json, `decks[].cards`): starter → carta → copie. */
export type MazziSet = Record<string, Record<string, number>>;

/** Catalogo 0.2, M2: i limiti di N, le carte di una lista di Mazzo. */
export const N_MAZZO = {da: 6, a: 19};

type Regola = {posti: 'uno' | 'molti'} | {valori: string[]} | {da: number; a: number} | {liste: true};
/** I parametri di ogni primitiva e i loro limiti (modificatori.md, M2). */
export const SCHEMA: Record<Primitiva, Record<string, Regola>> = {
  Vista: {chi: {posti: 'uno'}, di: {posti: 'uno'}, cosa: {valori: ['mano', 'tavolo']}},
  Pesca: {chi: {posti: 'uno'}, volte: {da: 2, a: 3}},
  Recupero: {chi: {posti: 'uno'}, ogni: {da: 2, a: 5}},
  Bersagli: {chi: {posti: 'molti'}, verso: {posti: 'molti'}},
  Protezione: {chi: {posti: 'uno'}},
  Mazzo: {chi: {posti: 'molti'}, liste: {liste: true}},
};

export const INTESTAZIONE = '| Id | Nome | Testo | Primitiva | Parametri |';
export const INTESTAZIONE_LISTE = '| Lista | Starter | N | Carte |';
const senzaCodice = (s: string) => s.trim().replace(/^`(.*)`$/, '$1').trim();

/**
 * Le liste di M4 (CA-1m): id, starter, N e carte `carta: copie` separate da `,`. Con `mazzi`, ogni lista contro le carte regolari del suo
 * starter (R08a 2.7: carte dello starter, copie al più quelle dello starter); N è la somma delle copie, nei limiti di M2.
 */
function leggiListe(righe: string[], mazzi: MazziSet | undefined, errori: string[]): Record<string, Lista> {
  const liste: Record<string, Lista> = {};
  const inizio = righe.findIndex(r => r.trim() === INTESTAZIONE_LISTE);
  if (inizio < 0) return liste;
  if (!mazzi) { errori.push('catalogo: le liste di Mazzo si controllano solo coi mazzi del set'); return liste; }
  for (let i = inizio + 2; i < righe.length && righe[i].trim().startsWith('|'); i++) {
    const celle = righe[i].trim().replace(/^\||\|$/g, '').split('|').map(c => senzaCodice(c));
    const dove = `catalogo, riga ${i + 1}`;
    if (celle.length !== 4) { errori.push(`${dove}: servono 4 colonne, ce ne sono ${celle.length}`); continue; }
    const [id, starter, nTesto, carteTesto] = celle;
    if (!/^[a-z0-9]+(-[a-z0-9]+)*$/.test(id)) errori.push(`${dove}: l'id della lista «${id}» non è un nome ridotto`);
    if (id in liste) errori.push(`${dove}: lista doppia ${id}`);
    const carte: Record<string, number> = {};
    for (const pezzo of carteTesto.split(',').map(s => s.trim()).filter(Boolean)) {
      const m = /^([A-Za-z0-9_.]+):\s*([0-9]+)$/.exec(pezzo);
      if (!m) { errori.push(`${dove} (${id}): carta illeggibile «${pezzo}»`); continue; }
      if (m[1] in carte) errori.push(`${dove} (${id}): carta doppia ${m[1]}`);
      carte[m[1]] = Number(m[2]);
    }
    const n = Object.values(carte).reduce((s, x) => s + x, 0);
    if (String(n) !== nTesto) errori.push(`${dove} (${id}): N dice ${nTesto}, le copie sono ${n}`);
    if (n < N_MAZZO.da || n > N_MAZZO.a) errori.push(`${dove} (${id}): ${n} carte, fuori dai limiti (da ${N_MAZZO.da} a ${N_MAZZO.a})`);
    const mazzo = mazzi[starter];
    if (!mazzo) errori.push(`${dove} (${id}): lo starter ${starter} non è fra i mazzi del set`);
    else for (const [carta, copie] of Object.entries(carte)) {
      if (copie < 1) errori.push(`${dove} (${id}): ${carta} con ${copie} copie`);
      else if (!(carta in mazzo)) errori.push(`${dove} (${id}): ${carta} non è una carta regolare di ${starter}`);
      else if (copie > mazzo[carta]) errori.push(`${dove} (${id}): ${carta} ha ${copie} copie, ${starter} ne ha ${mazzo[carta]}`);
    }
    liste[id] = {id, starter, n, carte};
  }
  return liste;
}

/** Legge il catalogo dal markdown e lo controlla contro il cast (e, per le liste di Mazzo, contro i mazzi del set). Gli errori dicono la riga. */
export function leggiCatalogo(md: string, cast: Cast, mazzi?: MazziSet): {catalogo: Catalogo; errori: string[]} {
  const errori: string[] = [];
  const righe = md.replace(/^﻿/, '').split(/\r?\n/);
  const versione = /^Versione \*\*([0-9.]+) —/m.exec(righe.join('\n'))?.[1] ?? '';
  if (!versione) errori.push('catalogo: manca la riga «Versione **x.y — …**»');
  const voci: Record<string, Modificatore> = {};
  const righeMazzo: {id: string; dove: string}[] = [];
  const inizio = righe.findIndex(r => r.trim() === INTESTAZIONE);
  if (inizio < 0) return {catalogo: {versione, voci}, errori: [...errori, `catalogo: manca la tabella «${INTESTAZIONE}»`]};
  for (let i = inizio + 2; i < righe.length && righe[i].trim().startsWith('|'); i++) {
    const celle = righe[i].trim().replace(/^\||\|$/g, '').split('|').map(c => c.trim());
    const dove = `catalogo, riga ${i + 1}`;
    if (celle.length !== 5) { errori.push(`${dove}: servono 5 colonne, ce ne sono ${celle.length}`); continue; }
    const [id, nome, testo, primitiva, parametriTesto] = [senzaCodice(celle[0]), celle[1], celle[2], celle[3], senzaCodice(celle[4])];
    if (!nome || !testo) errori.push(`${dove}: nome e testo non possono essere vuoti`);
    if (id !== slug(nome)) errori.push(`${dove}: l'id ${id} non è il nome ridotto (${slug(nome)})`);
    if (id in voci) errori.push(`${dove}: id doppio ${id}`);
    if (!(PRIMITIVE as readonly string[]).includes(primitiva)) { errori.push(`${dove}: primitiva sconosciuta «${primitiva}» (R08a: ${PRIMITIVE.join(', ')})`); continue; }
    const parametri: Record<string, string[]> = {};
    for (const pezzo of parametriTesto.split(';').map(s => s.trim()).filter(Boolean)) {
      const m = /^([a-z]+):\s*(.+)$/.exec(pezzo);
      if (!m) { errori.push(`${dove}: parametro illeggibile «${pezzo}»`); continue; }
      if (m[1] in parametri) errori.push(`${dove}: parametro doppio ${m[1]}`);
      parametri[m[1]] = m[2].split(',').map(s => s.trim()).filter(Boolean);
    }
    const p = primitiva as Primitiva;
    errori.push(...controllaParametri(p, parametri, cast).map(e => `${dove} (${id}): ${e}`));
    voci[id] = {id, nome, testo, primitiva: p, parametri};
    if (p === 'Mazzo') righeMazzo.push({id, dove});
  }
  if (!Object.keys(voci).length) errori.push('catalogo: nessun modificatore nella tabella');
  const liste = leggiListe(righe, mazzi, errori);
  for (const {id, dove} of righeMazzo) {
    const v = voci[id];
    const risolte: Record<string, Record<string, number>> = {};
    for (const l of v.parametri.liste ?? []) {
      const lista = liste[l];
      if (!lista) { errori.push(`${dove} (${id}): lista sconosciuta ${l} (non è in M4)`); continue; }
      if (lista.starter in risolte) errori.push(`${dove} (${id}): due liste per ${lista.starter}`);
      risolte[lista.starter] = lista.carte;
    }
    // R08a 2.7: un avversario nominato da chi ha la lista del suo starter (giocatore e computer dipendono dalla carriera: F12).
    for (const s of v.parametri.chi ?? []) {
      if (s === GIOCATORE || s === COMPUTER) continue;
      const starter = cast.personaggi[s]?.starter;
      if (starter && !(starter in risolte)) errori.push(`${dove} (${id}): manca la lista per ${starter} (${s})`);
    }
    v.liste = risolte;
  }
  return {catalogo: {versione, voci, ...(Object.keys(liste).length ? {liste} : {})}, errori};
}

/** I parametri di una riga contro M2: presenti tutti e solo quelli della primitiva, posti noti, numeri nei limiti. */
export function controllaParametri(p: Primitiva, parametri: Record<string, string[]>, cast: Cast): string[] {
  const errori: string[] = [];
  const schema = SCHEMA[p];
  for (const k of Object.keys(parametri)) if (!(k in schema)) errori.push(`parametro ${k} in più per ${p}`);
  for (const [k, regola] of Object.entries(schema)) {
    const v = parametri[k];
    if (!v?.length) { errori.push(`manca il parametro ${k}`); continue; }
    if ('posti' in regola) {
      if (regola.posti === 'uno' && v.length !== 1) errori.push(`${k} vuole un posto solo`);
      for (const s of v) if (s !== GIOCATORE && s !== COMPUTER && !(s in cast.personaggi && !cast.personaggi[s].ombra)) errori.push(`${k}: posto sconosciuto ${s}`);
    } else if ('liste' in regola) {
      // Gli id delle liste di M4: si risolvono dopo, con la sezione delle liste.
    } else if ('valori' in regola) {
      if (v.length !== 1 || !regola.valori.includes(v[0])) errori.push(`${k} vale ${regola.valori.join(' o ')}, non ${v.join(', ')}`);
    } else {
      const n = Number(v[0]);
      if (v.length !== 1 || !Number.isInteger(n) || n < regola.da || n > regola.a) errori.push(`${k} fuori dai limiti (da ${regola.da} a ${regola.a}): ${v.join(', ')}`);
    }
  }
  if (p === 'Vista' && parametri.chi?.[0] !== undefined && parametri.chi[0] === parametri.di?.[0]) errori.push('Vista: chi e di sono lo stesso posto');
  if (p === 'Bersagli' && parametri.chi?.includes(GIOCATORE)) errori.push('Bersagli: chi sono computer, mai il giocatore');
  return errori;
}

/** Due posti si sovrappongono se sono lo stesso, o se uno è «computer» e l'altro un avversario (M2). */
export const sovrapposti = (a: string, b: string): boolean =>
  a === b || (a === COMPUTER && b !== GIOCATORE) || (b === COMPUTER && a !== GIOCATORE);

/** Il punto a cui un modificatore deroga (R08a (6), M2): la primitiva per ogni posto `chi` (per Vista la coppia chi e di). */
function stessoPunto(a: Modificatore, b: Modificatore): boolean {
  if (a.primitiva !== b.primitiva) return false;
  const chi = a.parametri.chi.some(x => b.parametri.chi.some(y => sovrapposti(x, y)));
  return a.primitiva === 'Vista' ? chi && sovrapposti(a.parametri.di[0], b.parametri.di[0]) : chi;
}

/** Gli avversari nominati per nome dai modificatori di una partita (non `giocatore` né `computer`). */
export function nominati(ids: string[], cat: Catalogo): {modificatore: string; posto: string}[] {
  const fuori = new Set([GIOCATORE, COMPUTER]);
  return ids.flatMap(id => {
    const m = cat.voci[id];
    if (!m) return [];
    const posti = Object.entries(SCHEMA[m.primitiva]).filter(([, r]) => 'posti' in r).flatMap(([k]) => m.parametri[k] ?? []);
    return [...new Set(posti)].filter(s => !fuori.has(s)).map(posto => ({modificatore: id, posto}));
  });
}

type ConModificatori = (Partita | Catena) & {modificatori: string[]};
const partite = (c: Carriera): {nodo: string; p: ConModificatori}[] =>
  c.nodi.flatMap(n => n.passi.filter((p): p is ConModificatori => (p.tipo === 'partita' || p.tipo === 'catena') && !!p.modificatori?.length)
    .map(p => ({nodo: n.id, p})));

/** I valori che ogni segno della carriera può prendere (come chiGioca di starter.ts). */
function valoriDeiSegni(c: Carriera): Map<string, Set<string>> {
  const valori = new Map<string, Set<string>>();
  const segna = (segno: string, v: string) => (valori.get(segno) ?? valori.set(segno, new Set()).get(segno)!).add(v);
  for (const n of c.nodi) for (const p of n.passi) {
    if (p.tipo === 'segno') segna(p.segno, p.valore);
    if (p.tipo === 'scelta') for (const o of p.opzioni) for (const [s, v] of Object.entries(o.segni ?? {})) segna(s, v);
  }
  return valori;
}

/**
 * CA-1m (R08a 2.7): gli starter che possono sedere nei posti `chi` di un Mazzo in questa partita, su ogni percorso: il giocatore (ogni
 * personaggio che può prenderne le parti), ogni computer (`computer`: ogni avversario possibile), un avversario per nome.
 */
function startersDiMazzo(p: ConModificatori, m: Modificatore, valori: Map<string, Set<string>>, cast: Cast): string[] {
  const nomi = (r: Rif): string[] => 'personaggio' in r ? [r.personaggio]
    : [...('sceltaFra' in r ? r.sceltaFra : []), ...(r.segno ? valori.get(r.segno) ?? [] : [])];
  const giocatori = p.tipo === 'catena' ? p.giocatori.map(g => g.personaggio) : nomi(p.giocatore);
  const avversari = p.tipo === 'catena' ? nomi(p.avversario) : Array.isArray(p.avversari) ? p.avversari.flatMap(nomi) : p.avversari.altriFra;
  const chi = m.parametri.chi ?? [];
  const seduti = [...(chi.includes(GIOCATORE) ? giocatori : []), ...avversari.filter(a => chi.includes(COMPUTER) || chi.includes(a))];
  return [...new Set(seduti.map(s => cast.personaggi[s]?.starter).filter((s): s is string => !!s))].sort();
}

/**
 * I controlli che non dipendono dal percorso (F12): nome sconosciuto, Bersagli in un duello, due modificatori sullo stesso punto; con il
 * cast, per Mazzo, una lista per ogni starter che può sedere nei posti `chi` (R08a 2.7).
 */
export function controllaModificatori(c: Carriera, cat: Catalogo, cast?: Cast): string[] {
  const errori: string[] = [];
  const valori = valoriDeiSegni(c);
  for (const {nodo, p} of partite(c)) {
    const dove = `partita al nodo ${nodo}`;
    const noti: Modificatore[] = [];
    for (const id of p.modificatori) {
      const m = cat.voci[id];
      if (!m) { errori.push(`${dove}: modificatore sconosciuto ${id} (non è nel catalogo dei modificatori)`); continue; }
      if (m.primitiva === 'Bersagli' && (p.tipo === 'catena' || p.modo === 'duello')) errori.push(`${dove}: ${id} è Bersagli, che vale solo in tutti contro tutti, e la partita è un duello`);
      for (const prima of noti) if (stessoPunto(prima, m)) errori.push(`${dove}: ${prima.id} e ${id} derogano allo stesso punto (${m.primitiva}) per lo stesso posto`);
      if (m.primitiva === 'Mazzo' && cast) {
        const mancano = startersDiMazzo(p, m, valori, cast).filter(s => !(s in (m.liste ?? {})));
        if (mancano.length) errori.push(`${dove}: ${id} è Mazzo e manca la lista per ${mancano.join(', ')} (R08a: una per ogni starter che può sedere nel posto)`);
      }
      noti.push(m);
    }
  }
  return errori;
}

const risolvi = (r: Rif, segni: Record<string, string>): string[] =>
  'personaggio' in r ? [r.personaggio]
    : 'sceltaFra' in r ? (r.segno && r.segno in segni ? [segni[r.segno]] : r.sceltaFra)
    : r.segno in segni ? [segni[r.segno]] : [];

/**
 * Il controllo che dipende dal percorso (F12), dal grafo: con i segni di questo stato, ogni avversario nominato da un modificatore
 * siede al tavolo come avversario, per ogni personaggio che può prendere le parti del giocatore. Per Bersagli (catalogo 0.3, DC45 (2))
 * un avversario nominato può mancare da un tavolo, se su quel tavolo siedono almeno un posto di `chi` e uno di `verso`: il computer
 * lasciato in scena dipende dal percorso. Altrimenti l'errore nomina gli avversari di quel parametro.
 */
export function assentiDalTavolo(p: Partita | Catena, segni: Record<string, string>, cat: Catalogo): {modificatore: string; posto: string}[] {
  const ids = p.modificatori ?? [];
  const bersagli = ids.filter(id => cat.voci[id]?.primitiva === 'Bersagli');
  const chiesti = nominati(ids.filter(id => !bersagli.includes(id)), cat);
  if (!chiesti.length && !bersagli.length) return [];
  const tavoli: {giocatore: string; avversari: string[]}[] = p.tipo === 'catena'
    ? p.giocatori.map(g => ({giocatore: g.personaggio, avversari: risolvi(p.avversario, segni)}))
    : risolvi(p.giocatore, segni).map(g => ({giocatore: g,
      avversari: Array.isArray(p.avversari) ? p.avversari.flatMap(r => risolvi(r, segni)) : p.avversari.altriFra.filter(x => x !== g)}));
  // Chi gioca non è mai fra gli avversari risolti («gli altri fra» lo toglie): nominarlo è un errore come nominare un assente.
  const assenti = chiesti.filter(({posto}) => tavoli.some(t => !t.avversari.includes(posto)));
  // Bersagli: su ogni tavolo almeno un posto di chi (un avversario) e uno di verso (anche il giocatore); un nominato che non siede non conta.
  const siede = (posti: string[], t: {avversari: string[]}, giocatore: boolean) => (giocatore && posti.includes(GIOCATORE))
    || (posti.includes(COMPUTER) && t.avversari.length > 0) || posti.some(x => t.avversari.includes(x));
  for (const id of bersagli) for (const [k, giocatore] of [['chi', false], ['verso', true]] as const) {
    const posti = cat.voci[id].parametri[k] ?? [];
    if (tavoli.some(t => !siede(posti, t, giocatore)))
      assenti.push({modificatore: id, posto: posti.filter(x => x !== GIOCATORE && x !== COMPUTER).join(', ') || posti.join(', ')});
  }
  return assenti;
}

/** I modificatori del catalogo che la carriera usa, per id in ordine: vanno nel pacchetto con la loro impronta (F13). */
export function modificatoriUsati(c: Carriera, cat: Catalogo): Record<string, Modificatore> {
  const ids = [...new Set(partite(c).flatMap(x => x.p.modificatori))].filter(id => id in cat.voci).sort();
  return Object.fromEntries(ids.map(id => [id, cat.voci[id]]));
}
