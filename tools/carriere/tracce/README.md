# Tracce di conformità del giro

Le tracce dicono che cosa deve fare il motore di un giro: una sequenza di mosse e, dopo ognuna, lo stato atteso. C'è un file per carriera:
[`prova.json`](prova.json) (la mini-carriera di prova), [`tutorial.json`](tutorial.json) e [`principale.json`](principale.json). Il motore
TypeScript ([`src/gioco/motore.ts`](../src/gioco/motore.ts)) le ripercorre in [`tests/conformita.test.ts`](../tests/conformita.test.ts);
chi lo riscrive lato server (CA-0f) rilegge gli stessi file. Ogni file vale per il pacchetto della sua carriera
([`pacchetti/`](../pacchetti/)), alla `versione` scritta in testa alle tracce.

## Forma

`{tracce: 1, carriera, versione, casi: [{nome, mosse}]}`. Ogni caso parte da un account vuoto e la sua prima mossa è `nuovoGiro`.

| Azione | Campi | Funzione del motore |
|---|---|---|
| `nuovoGiro` | — | `nuovoGiro`: dentro un caso tiene l'account e il numero del giro |
| `entra` | `nodo` | `entra` |
| `avanti`, `salta` | — | `avanti`, `salta` |
| `scegli` | `indice` dell'opzione nel passo | `scegli` |
| `scegliGiocatore`, `scegliCatena` | `chi` | `scegliGiocatore`, `scegliCatena` |
| `vinci`, `perdi`, `ritenta` | — | `vinci`, `perdi`, `ritenta` |
| `achievement` | `id` | `ottieniAchievement` |

L'azione è un oggetto con il nome in `tipo` e i suoi campi. Una mossa è `{azione, rifiutata: true}` oppure
`{azione, schermata, stato, eventi}`.

- **Rifiutata:** il motore dà un errore e lo stato resta quello di prima. Una mossa senza effetto ma lecita (per esempio `salta` su una
  partita) non è rifiutata: ha lo stato invariato.
- **`stato`:** tutto lo stato dopo la mossa, giro e account (tipi `Giro` e `Account` del motore). Gli elenchi hanno un ordine. `passo` è
  l'indice nei passi del nodo del pacchetto. Il campo `scelto` del giro assente e `null` si equivalgono; `catena` c'è solo dentro una
  partita a catena.
- **`eventi`:** gli eventi della mossa, nell'ordine.
- **`schermata`:** il tipo di `vista` dopo la mossa, più:
  - scelta: gli indici delle opzioni visibili;
  - partita: modo, giocatore, avversari e sblocchi; nelle partite a scelta anche `aScelta` (e `giocatore` è `null` finché non si sceglie);
  - catena: avversario, `giocatori` (chi è in catena e chi ha già vinto), `fase`, `scelto` e sblocchi; la battuta dell'avversario prima di un
    duello è una schermata `battuta`;
  - fine: esito e id del finale.

  Il testo da mostrare si legge dal pacchetto.

Il confronto è fra valori JSON: l'ordine delle chiavi di un oggetto non conta.

## Che cosa coprono

- **«prova»** (CA-0g, G0): tutti gli otto nodi, i due finali, i tre achievement della storia e quello della bacheca, sconfitte con ritento e
  con ramo, un effetto di scena che `avanti` annuncia e `salta` tace, mosse rifiutate.
- **tutorial** (CA-0f, F0), un caso di due giri: battute di ritento a turno, chi gioca preso da un segno, avversari «gli altri fra»,
  ritorno alla scelta, achievement dato da un passo, sblocchi già presi in un secondo giro.
- **principale** (CA-0f, F0), tre casi: partite a scelta (anche dopo una sconfitta, e con un segno che toglie la scelta), partita a catena
  vinta e persa, battute di ritento a turno, uscite condizionate (III2b, III5, F1), scelta «se c'è», condizione per entrare in un nodo,
  tutti i nodi (segreti compresi), i tre finali e i nove achievement, quattro dei quali con «quando».

Non coperto, perché nessuna storia lo fa succedere: una catena dove qualcuno manca perché il suo starter non è stato preso nel giro (in III5
ci sono tutti e cinque su ogni percorso); le condizioni `perso`, `achievement` e `uno`. Non coperto dalle tracce nuove: il ramo
«→ F2» dell'uscita di S2 (S2 dopo il torneo), e gli indizi degli achievement, che non stanno nello stato.

## Cambiarle

Gli attesi non si cambiano per tornare al verde: cambiano solo con la decisione che cambia il comportamento del motore o la storia di quella
carriera (e allora anche `versione`). Non c'è un comando che li riscrive.
