// Il controllo delle carriere (CA-0c): converte e controlla ogni storia del serbatoio (docs/design/carriere/*-dialoghi.md e la storia di
// prova del prototipo) contro il cast, come check-rules.py per le carte. Per storia stampa nodi, stati, finali, errori e avvisi.
//   node --experimental-strip-types strumenti/controlla.ts      (dalla cartella dello strumento; con ./run.ps1 -Task Check)
// Esce con 1 se c'è un errore di conversione, di validità o di grafo, o un pacchetto (CA-0d) fuori data. Gli avvisi (CA-0f: personaggi
// senza uno starter vivo, nodi tolti da una versione nuova) si stampano e non cambiano l'uscita.
import {CARRIERE, convertiCarriera, leggiCast, leggiCatalogoDisco, leggiMazziSet, riepilogoConversione, riepilogoGrafo, FILE_CATALOGO, FILE_SET} from '../src/serbatoio.ts';
import {controllaStarter} from '../src/starter.ts';
import type {Carriera} from '../src/formato.ts';
import {controllaGrafo} from '../src/grafo.ts';
import {esaminaPacchetti} from '../src/pacchetti.ts';
import {fontiDisco} from './fonti.ts';
import {leggiManifest} from '../src/serbatoio.ts';

const cast = leggiCast();
let rosso = false;
// CA-0e: il catalogo dei modificatori (F11), letto e controllato contro il cast prima delle storie.
const {catalogo, errori: erroriCatalogo} = leggiCatalogoDisco(cast);
for (const e of erroriCatalogo) console.log(`  ERRORE ${e}`);
console.log(`catalogo dei modificatori ${catalogo.versione} (${FILE_CATALOGO}): ${Object.keys(catalogo.voci).length} modificatori, ${erroriCatalogo.length} errori`);
if (erroriCatalogo.length) rosso = true;
const convertite: Carriera[] = [];
for (const v of CARRIERE) {
  const {carriera, problemi, validita} = convertiCarriera(v, cast, catalogo);
  const conv = riepilogoConversione(carriera, problemi, validita);
  console.log(conv.righe.join('\n'));
  if (conv.errori) { rosso = true; continue; }
  convertite.push(carriera);
  const r = controllaGrafo(carriera, undefined, catalogo);
  console.log(riepilogoGrafo(carriera, r).join('\n'));
  if (r.errori.length) rosso = true;
}
// I pacchetti committati contro le storie e il cast (sola lettura): fuori data, mancanti, in più, o versione non alzata.
const {errori: erroriPacchetti, avvisi: avvisiPacchetti} = esaminaPacchetti(fontiDisco(leggiManifest(), cast));
for (const a of avvisiPacchetti) console.log(`  avviso pacchetto ${a}`);
for (const e of erroriPacchetti) console.log(`  ERRORE pacchetto ${e}`);
console.log(`pacchetti: ${CARRIERE.length} nel manifest, ${erroriPacchetti.length} errori${avvisiPacchetti.length ? `, ${avvisiPacchetti.length} avvisi` : ''}`);
if (erroriPacchetti.length) rosso = true;
// CA-0f, F0: chi gioca nelle carriere ha uno starter vivo del set (cast.json, `starter`).
const starter = controllaStarter(convertite, cast, leggiMazziSet().map(m => m.id));
for (const a of starter.avvisi) console.log(`  avviso starter ${a}`);
console.log(`starter (${FILE_SET}): ${starter.giocano.length} personaggi giocano, ${starter.conStarter.length} con uno starter vivo, ${starter.avvisi.length} avvisi`);
process.exit(rosso ? 1 : 0);
