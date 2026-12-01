# CA-0f, fase F0 — Contratto

1 dicembre 2026, passo diretto, dalla [proposta](ca-0f.md) (§1 riga F0, §2–§4) e dalla sua
[decisione](ca-0f.md#decisione-del-proprietario). **Esito: fatta e accettata il 1 dicembre 2026 ([DC14](../../ca-plan.md#decisioni)).** Ci sono le tracce di tutorial e principale, il
legame personaggio → starter in `cast.json` con il suo controllo, e l'avviso sui nodi tolti da una versione nuova. Tutte le verifiche sono
verdi; il controllo delle carriere dà gli stessi numeri più tre righe sugli starter. Il piano non è toccato.

## Che cosa cambia

Solo in `tools/carriere/`.

- **Tracce:** [`tutorial.json`](../../../tools/carriere/tracce/tutorial.json) e
  [`principale.json`](../../../tools/carriere/tracce/principale.json), stessa forma di `prova.json`;
  [README](../../../tools/carriere/tracce/README.md) aggiornato; `conformita.test.ts` ripercorre i tre file e controlla che cosa coprono.
- **`schermata` (`tests/riproduci.ts`):** la catena porta avversario, chi è in catena e chi ha vinto, fase, scelto e sblocchi; la partita a
  scelta porta `aScelta`. Prima la catena diceva solo il suo tipo: F1 non avrebbe confrontato ciò che decide le mosse lecite. La «prova»
  non ha né l'una né l'altra, quindi le sue tracce non cambiano.
- **Starter:** campo `starter` in `cast.json` (tipo in `formato.ts`), [`src/starter.ts`](../../../tools/carriere/src/starter.ts), lettura di
  sola lettura di `sets/base.json` in `serbatoio.ts`, stampa in `controlla.ts`. Resta fuori da `castUsato`: nessuna impronta cambia.
- **Nodi tolti:** `nodiTolti` in `pacchetto.ts`; `esaminaPacchetti` restituisce anche gli avvisi, che `Check` e `Package` stampano senza
  cambiare l'uscita.

Attesi cambiati: nessuno. Storie, formato, pacchetti, `carriere.json` e `tracce/prova.json` sono identici.

## Legame personaggio → starter

Preso dai mazzi del set: ogni mazzo di `base.json` porta il nome del personaggio (una prova lo richiede).

| Personaggio | `starter` | Nome del mazzo |
|---|---|---|
| Mara | `starter-mara` | Mara |
| Spazienzio | `starter-spazienzio` | Spazienzio |
| Celestina | `starter-tossico` | Celestina |
| Piera | `starter-pino` | Piera |
| Beppe | `starter-gigi` | Beppe |
| Sergio, Duccio | — | nessun mazzo nel set |

Grappino, il padrone e la combriccola non giocano in nessuna carriera. Nessun personaggio ha un legame dubbio.

## Tracce nuove

| Caso | Mosse (rifiutate) | Che cosa copre |
|---|---|---|
| tutorial: «ritento a turno, scelta di chi gioca la rissa, epilogo…» | 67 (14) | battute di ritento prima, seconda, di nuovo prima, e il turno che riparte per nodo; chi gioca preso da un segno; «gli altri fra»; epilogo del fallimento, achievement da un passo, ritorno alla scelta, finale completata; secondo giro con sblocchi già presi e l'altro compagno |
| principale 1: «torneo… «Il Serraglio è di tutti»» | 97 (14) | partite a scelta (II1, III1, III3a), cambio di idea, scelta azzerata dopo la sconfitta; II2a vinta; III2a persa → III3c (segreto); **Lasciatela finire** («quando»); catena III5 vinta, con le battute prima del duello e le mosse rifiutate; scelta «se c'è» saltata; F2 e F1 |
| principale 2: «sgombero… «Disco pub»» | 66 (1) | I1s (segreto, ritorno alla scelta) e III1s (segreto, Rientro abusivo); il segno davanti a «o a scelta» toglie la scelta; **Lo diceva Celestina** («quando»); tre sconfitte in III3b con le due battute a turno; catena persa al secondo duello; F3 e Sedici euro |
| principale 3: «tre giri…» | 221 (3) | III2b → III3b con la chiave e → III4 senza (uscite condizionate); II2s, S2 (condizione d'ingresso, rifiutata prima) e S1, segreti; II2b a due battute; scelta «se c'è» con le due opzioni; Superboss, Il cane sa; **Tre vie** e **Ve l'avevo detto** («quando», dall'account) |

Fra tutorial e principale: tutti i 6 e i 27 nodi, il finale del tutorial e i tre della principale, tutti gli achievement (1 e 9).

### Come ho controllato ogni caso

1. Ho scritto i percorsi **e gli attesi a mano dal markdown** delle storie (righe `→`, `[Se …]`, `[Segno]`, `[Sblocca]`,
   `[Achievement]`, `[Sconfitta]`, `[Quando]`, righe «Ritento»), prima di far girare il motore.
2. Un generatore usa e getta eseguiva ogni mossa col motore TS e la confrontava, in modo severo: ogni sblocco, achievement e ramo non
   dichiarato fermava tutto; per ogni partita dovevano coincidere giocatore, avversari ed elenco «a scelta»; per ogni catena fase, scelto,
   chi c'è e chi ha vinto; per scelte, mappa, finali e ritento le opzioni, le destinazioni, il finale e l'indice. Per le battute di
   ritento e per le righe condizionate il confronto era su chi parla e sull'inizio del testo della storia.
3. Poi ho riletto il riassunto delle mosse contro le storie.

Un solo scarto, ed era un mio atteso: al secondo giro avevo dimenticato `pvp` (I4) fra gli sblocchi del giro. Il motore faceva come dice
la storia. Il caso del tutorial è passato dalla stessa procedura. Il generatore e gli attesi a mano non sono committati (non deve esistere
un comando che riscrive le tracce): `%TEMP%\claude\c7e14e356868f5b7\e4b8a0af-dd32-4099-9738-6fa0e40b5a60\scratchpad\`
(`genera.mjs`, `casi.mjs`), cartella di sessione che può sparire.

## Verifiche

Prima sul commit `fa7d58d`, dopo sul checkout con le modifiche.

| Verifica | Prima | Dopo |
|---|---|---|
| `tools/carriere/run.ps1 -Task Test` | 52/52 | 67/67 (+8 conformità e coperture, +6 starter, +1 nodi tolti) |
| `tools/carriere/run.ps1 -Task Check` | 0 errori | 0 errori; **uniche differenze** le tre righe sotto |
| `prototipi/carriere/run.ps1 -Task Test` | 107/107 | 107/107 |
| `prototipi/carriere/run.ps1 -Task Check` | 0 errori | 0 errori; le stesse tre righe (è lo stesso comando) |
| `git diff --check` | — | nessuna segnalazione |
| `python scripts/check-links.py` | 22 rotti noti | 22, nessuno nuovo |
| `python scripts/check-rules.py` | — | verde |

Righe nuove di `Check`:

- `avviso starter Sergio gioca (principale) ma non ha uno starter vivo`
- `avviso starter Duccio gioca (principale) ma non ha uno starter vivo`
- `starter (…/sets/base.json): 7 personaggi giocano, 5 con uno starter vivo, 2 avvisi`

Sono il punto 2 del blocco: il set non ha ancora i loro mazzi. Numeri del controllo invariati: tutorial 6 nodi, 12 stati, 2 completate,
0 avvisi; prova 8 nodi, 15 stati, 4, 0; principale 27 nodi, 665 stati, 104, 49 avvisi; 3 pacchetti, 0 errori; catalogo 6 modificatori.

**In più, per la riga [Carriere](../../aree-protette.md#carriere) della tabella** (da G1 il client importa lo strumento; il prompt non le
elencava): `client-web/run.ps1 -Task Test` 433/433; al posto di `-Task Build`, per non scrivere in `client-web/` mentre ci lavora un
altro, `tsc --noEmit` verde e `vite build` verso lo scratchpad, a interruttore spento e acceso. `client-web/` non cambia. Anche
`tsc --noEmit` del prototipo è verde.

**Avviso sui nodi tolti, da capo a fondo** (su una copia dello strumento): con un nodo in più nel pacchetto committato e la versione
alzata, `Check` e `Package` stampano l'avviso, `Package` scrive lo stesso. `Package` sulla copia non modificata dice «invariato» tre volte.

**Mutazioni** (13, su una copia): 12 rilevate. Starter 3/3 e nodi tolti 2/2 dalle prove nuove. Nel motore, 7 su 8: sei che la «prova»
non vede (ritento a turno, uscite condizionate, battuta di catena, chiusura della catena, ritorno alla scelta, segno che toglie la scelta)
più la scelta non azzerata dopo la sconfitta, vista anche da lei. **Non rilevata:** la catena che non filtra chi non ha lo starter del giro
(vedi sotto).

Non eseguiti: Maven, porte di gioco, `Size`, verifiche Playwright del client, `Build` del prototipo.

## Rossi

Nessuno.

## Non verificato

- **Per F1:** le tracce non provano che in catena manchi chi non ha preso il suo starter nel giro: in III5 ci sono tutti su ogni percorso.
  Il motore Java ha bisogno di una prova sua su una carriera finta.
- Nessuna storia usa le condizioni `perso`, `achievement` e `uno`: stessa cosa.
- Non coperti: «→ F2» dall'uscita di S2 (S2 dopo il torneo) e gli indizi degli achievement (non stanno nello stato).
- Le prove dello strumento restano senza controllo dei tipi, come prima.

## Scelte prese

- Tracce in due file, uno per carriera, perché `carriera` e `versione` stanno in testa al file.
- Quasi tutto con `salta`, per tenere le tracce corte (principale 328 KB): `avanti` è già coperto dalla «prova».
- `schermata` allargata per catena e `aScelta` (sopra).
- Un `starter` che il set non ha è un **avviso**, come chi non ne ha; un errore di battitura nel cast fa però fallire `-Task Test`.
- Chi non gioca e non ha starter non è segnalato.
- «Pacchetto committato precedente» è il file in `pacchetti/`, come per il controllo delle versioni. L'avviso sui nodi esce quindi finché
  la versione nuova non è scritta: `Package` lo stampa prima di scrivere, un `Check` successivo non lo ripete.

## Che cosa giudica il proprietario

Niente da guardare o giocare. Resta da decidere solo quanto sta nelle domande.

## Domande

1. **Riga della tabella delle aree.** `Check` e `Test` delle carriere ora leggono i mazzi di `server/src/main/resources/sets/base.json`, ma
   un cambio del set non li fa partire. **Raccomando:** aggiungere alla riga «Carriere» (fuori dal mio perimetro) «i mazzi del set → anche
   `Check` e `Test` delle carriere».
2. **Avviso dopo `Package`.** Basta che esca quando si genera la versione nuova, o lo si vuole confrontato con l'ultimo commit?
   **Raccomando:** basta così; leggere git renderebbe lo strumento dipendente dallo stato del checkout.

## Decisione del proprietario

1 dicembre 2026, sulla revisione della regia: «Sì, accetta». La regia ha rifatto strumento `Test` (67/67) e `Check` (stessi numeri,
più i due avvisi attesi su Sergio e Duccio), prototipo `Test` (107/107) e client `Test` (433/433), e controllato che pacchetti,
`carriere.json`, storie e `tracce/prova.json` non siano cambiati. Domande 1 e 2 come raccomandato; la riga della tabella delle aree la
scrive la regia. Per F1: la prova propria della catena senza lo starter del giro, e le condizioni `perso`, `achievement` e `uno`.

## Stato del lavoro

- 1 dicembre 2026, letture e misure di partenza: tutte verdi. All'avvio c'erano file di G1 in attesa di commit, poi committati
  (`fa7d58d`) prima delle misure; `origin/main` non è avanti.
- 1 dicembre 2026, tracce, starter e avviso; mutazioni e verifiche finali; commit locale, nessun push.
