# CA-0g, fase G0 — Motore condiviso

30 novembre 2026, passo diretto, dalla [proposta](ca-0g.md) (§1 riga G0, §3, §6) e [DC9](../../ca-plan.md#decisioni).
**Esito: fatta e accettata il 30 novembre 2026 ([DC10](../../ca-plan.md#decisioni)).** Motore del giro, mappa e cast sono in `tools/carriere`; il prototipo li importa da lì e non ne
tiene copie; prove verdi, numeri del controllo identici. Lo spostamento rompeva 6 link in tre documenti di design: STOP, poi i soli
indirizzi aggiornati col sì del proprietario ([i sei link](#i-sei-link)). Una cosa resta fra strumento e prototipo: la storia «prova» è ancora un
file del prototipo, che lo strumento **legge** (non importa): [domanda 1](#domande).

## File spostati

Con `git mv`, quindi la storia dei file resta.

| Da | A | Modifiche |
|---|---|---|
| `prototipi/carriere/src/motore.ts` | `tools/carriere/src/gioco/motore.ts` | solo import e commento di testa (tolto l'import di `slug`, che non usava) |
| `prototipi/carriere/src/mappa.ts` | `tools/carriere/src/gioco/mappa.ts` | solo import |
| `prototipi/carriere/tests/motore.test.ts` | `tools/carriere/tests/motore.test.ts` | import; la prova delle frasi di Piera torna nel prototipo |
| `prototipi/carriere/tests/mappa.test.ts` | `tools/carriere/tests/mappa.test.ts` | solo import |
| `prototipi/carriere/dati/cast.json` | `tools/carriere/cast.json` | nessuna (stesso blob git, `9b9d3b4`) |

## Che cosa cambia

- **`tools/carriere/src/nomi.ts` (nuovo):** `slug` e `idFinale`, tolti da `converti.ts` con il corpo identico. Li importano da qui
  convertitore, grafo, modificatori, validità e motore. Il motore, la mappa e la validità (`comeCarriera`, che il client userà in G1) non
  portano più con sé il convertitore.
- **Lettori del cast:** `serbatoio.ts` (`FILE_CAST`), le prove dello strumento, le prove del prototipo, `ui/dati.ts`,
  `strumenti/prova-bocca.mjs`, i commenti che davano il percorso, `docs/carriere/modificatori.md` (solo il percorso, nessuna versione).
- **Prototipo:** import del motore e della mappa da `tools/carriere/src/gioco/`; `vite.config.ts` ammette `../../tools/carriere` in
  `fs.allow`.
- **Tracce di conformità:** [`tools/carriere/tracce/`](../../../tools/carriere/tracce/README.md) — `prova.json` (JSON, rileggibile dal
  motore server di CA-0f) e il README con la forma; `tests/riproduci.ts` applica le mosse al motore TS, `tests/conformita.test.ts` le
  confronta sul pacchetto committato e controlla la copertura (otto nodi, due finali, tre achievement più quello della bacheca).
- **Tabella delle aree:** riga «Carriere» col nuovo percorso del cast e la regola «da G1» sulle prove del client.

Le funzioni dell'aspetto (`animazione.ts`, `bacheca.ts`, `movimentiBacheca.ts`, `ui/testo.ts`, `ui/maglia.ts`) restano nel prototipo.
`client-web/`, `server/`, storie, formato, `carriere.json` e pacchetti sono invariati.

## Verifiche

Prima (sul commit `12d20ad`) e dopo.

| Verifica | Prima | Dopo |
|---|---|---|
| `tools/carriere/run.ps1 -Task Test` | 36/36 | 52/52 (36, più 10 spostate dal prototipo, più 6 di conformità) |
| `prototipi/carriere/run.ps1 -Task Test` | 117/117 | 107/107 (117 meno le 10 spostate) |
| `-Task Check`, strumento e prototipo | 0 errori | 0 errori, uscita identica byte per byte |
| `prototipi/carriere/run.ps1 -Task Build` (in più: è il solo `tsc` sul motore spostato) | verde | verde |
| `git diff --check` | — | nessuna segnalazione |
| `python scripts/check-links.py` | 22 rotti noti | 22, nessuno nuovo (28 prima di [aggiornare i sei](#i-sei-link)) |
| `python scripts/check-rules.py` | verde | verde |

Numeri del controllo, invariati: tutorial 6 nodi, 12 stati, finali completati 2, 0 avvisi; prova 8 nodi, 15 stati, 4, 0; principale 27
nodi, 665 stati, 104, 49 avvisi; nessun finale «fallita»; catalogo 6 modificatori; 3 pacchetti, 0 errori.

**Prova nel browser (in più):** uno script usa e getta ha aperto il prototipo con Edge senza finestra, dal server di sviluppo (4330) e
dalla build (4331): elenco, ingresso nella «prova», nessun errore in console né risposta fallita; dal server di sviluppo il cast si
carica anche dall'indirizzo che usa `prova-bocca.mjs`.

**Mutazioni sul motore**, rilevate tutte dalle sole tracce: achievement con «quando» mai controllati; `salta` che annuncia gli effetti;
finale non salvato sull'account; scelta nascosta accettata; sconfitta con ramo che non porta al ramo. La seconda al primo giro non era
rilevata: ho allungato il terzo caso con il nodo H attraversato con `salta`.

Non eseguiti: Maven e porte di gioco (non toccati), `Misura`, `Banco`, `Registra` (esclusi dal prompt), `Shots`, `Phone`.

## I sei link

Tutti verso file spostati; il prompt voleva «no NEW broken links» e insieme che i documenti di design che citano il vecchio percorso
restassero come sono, e `docs/design/` non era nel perimetro. Il 30 novembre 2026, alla domanda se aggiornare i soli indirizzi lasciando
il testo com'è, il proprietario ha risposto: «Aggiorna i link». Cambiati i sei bersagli; il testo, compresi i percorsi scritti nelle
etichette, è invariato. La scelta allarga il perimetro per quei soli indirizzi; non ha una riga nel registro delle decisioni, che il
prompt non mi faceva scrivere.

| Documento in `docs/design/carriere/` | Righe | Vecchio bersaglio in `prototipi/carriere/` |
|---|---|---|
| `mockup-principale.md` | 573, 580 | `dati/cast.json`, `tests/motore.test.ts` |
| `prototipo-fase-a.md` | 11, 59 | `dati/cast.json` |
| `prototipo-fase-b.md` | 42, 43 | `src/motore.ts`, `src/mappa.ts` |

## Non verificato

- `prova-bocca.mjs` non è stato lanciato: ha da prima un percorso assoluto dei ritratti di un altro checkout
  (`C:/_simone/claude/bm-revamp-on-laptop/…`). Non l'ho corretto.
- Le prove dello strumento non hanno un controllo dei tipi (come prima): `tsc` vede il motore perché il prototipo lo importa, non
  `riproduci.ts` e `conformita.test.ts`.
- Le tracce non coprono scelta del giocatore, partita a catena e turno delle battute di ritento: la «prova» non li ha. Li coprono le
  prove del tutorial (strumento) e della principale (prototipo).

## Scelte prese

- `converti.ts` non riesporta `slug` e `idFinale`: nessuno li prendeva più da lì.
- La prova «le frasi di Piera si dividono dopo i puntini» riguarda `ui/testo.ts`, che resta nel prototipo: ora è in `testo.test.ts`.
- `principale.test.ts`, `filo.test.ts` e `bacheca.test.ts` restano nel prototipo e importano il motore dallo strumento: guardano storia e
  aspetto. Una modifica al motore fa già girare le prove del prototipo (riga «Carriere»).
- Le tracce tengono lo stato **intero** dopo ogni mossa, una mossa per riga (49 KB), più eventi e un riassunto della schermata. La prima
  scrittura viene dal motore, con uno script non committato, ed è stata riletta contro la storia.
- Nessun comando per riscrivere le tracce: gli attesi cambiano solo con una decisione.

## Domande

1. **La «prova» resta nel prototipo?** `carriere.json`, le prove dello strumento e il pacchetto (`fonte`) puntano a
   `prototipi/carriere/storie/prova.md`; anche il ritratto segnaposto di Grappino che il cast nomina sta in
   `prototipi/carriere/segnaposto/` (la «prova» non lo mostra). Spostare la storia cambia i byte di `pacchetti/prova.json`, che qui è
   protetto. **Raccomando:** lasciare com'è e spostarla in `tools/carriere/` nel primo blocco che alza comunque la versione della «prova»;
   il segnaposto lo decide G2, quando genera gli asset.

## Decisione del proprietario

30 novembre 2026, sulla revisione della regia: «Sì, accetta». La regia ha rifatto le verifiche della riga «Carriere»: strumento 52/52,
prototipo 107/107, `-Task Check` di strumento e prototipo con gli stessi numeri (principale 27 nodi, 665 stati, 49 avvisi; 3 pacchetti,
0 errori), nessun link rotto nuovo. Ratificato l'aggiornamento dei sei indirizzi. Domanda 1 come raccomandato: la «prova» resta nel
prototipo fino al primo blocco che ne alza la versione. Restano annotati, senza lavoro ora: le prove dello strumento senza controllo dei
tipi e il percorso assoluto di `prova-bocca.mjs`.

## Stato del lavoro

- 30 novembre 2026, letture e misure di partenza: piano, rapporto, sorgenti di strumento e prototipo; tutte verdi.
- 30 novembre 2026, spostamento, tracce, mutazioni, prova nel browser, verifiche finali: 6 link nuovi, STOP prima del commit.
- 30 novembre 2026, sì del proprietario sui sei indirizzi; verifiche rifatte e commit locale; poi STOP per la revisione.
