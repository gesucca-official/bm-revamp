# Tracce di conformità del giro

[`prova.json`](prova.json) dice che cosa deve fare il motore di un giro sulla mini-carriera «prova»: una sequenza di mosse e, dopo
ognuna, lo stato atteso. Il motore TypeScript ([`src/gioco/motore.ts`](../src/gioco/motore.ts)) le ripercorre in
[`tests/conformita.test.ts`](../tests/conformita.test.ts); chi lo riscrive lato server (CA-0f) rilegge lo stesso file. La carriera è
quella del pacchetto [`pacchetti/prova.json`](../pacchetti/prova.json), alla `versione` scritta in testa alle tracce.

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

Una mossa è `{azione, rifiutata: true}` oppure `{azione, schermata, stato, eventi}`.

- **Rifiutata:** il motore dà un errore e lo stato resta quello di prima. Una mossa senza effetto ma lecita (per esempio `salta` su una
  partita) non è rifiutata: ha lo stato invariato.
- **`stato`:** tutto lo stato dopo la mossa, giro e account (tipi `Giro` e `Account` del motore). Gli elenchi hanno un ordine. `passo` è
  l'indice nei passi del nodo del pacchetto. Il campo `scelto` assente e `null` si equivalgono.
- **`eventi`:** gli eventi della mossa, nell'ordine.
- **`schermata`:** il tipo di `vista` dopo la mossa; per una scelta gli indici delle opzioni visibili, per una partita modo, giocatore,
  avversari e sblocchi, per una fine esito e id del finale. Il testo da mostrare si legge dal pacchetto.

Il confronto è fra valori JSON: l'ordine delle chiavi di un oggetto non conta.

## Che cosa coprono

Tutti gli otto nodi, i due finali, i tre achievement della storia e quello della bacheca, sconfitte con ritento e con ramo, un effetto
di scena che `avanti` annuncia e `salta` tace, mosse rifiutate. La «prova» non ha partite «a scelta» né a catena e le sue partite hanno al più una battuta di ritento: scelta del giocatore,
catena e turno delle battute di ritento **non** sono coperti qui (li coprono le prove sulle altre storie, qui e nel prototipo).

## Cambiarle

Gli attesi non si cambiano per tornare al verde: cambiano solo con la decisione che cambia il comportamento del motore o la storia della
«prova» (e allora anche `versione`). Non c'è un comando che li riscrive.
