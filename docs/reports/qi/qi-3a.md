# QI-3a — Sicurezza del filo

**Esito: completato e accettato** ([D26](../../product-roadmap.md#decisioni-del-proprietario)). I tre difetti di QI-1 (QI-R20, QI-R21, QI-R22) sono provati da test
rossi sul codice di partenza e chiusi; nessuna destinazione pubblica cambiata, nessun client toccato, nessun atteso esistente cambiato.
**QI-R20 era vero:** un frame `MESSAGE` scritto a mano da un giocatore arrivava al controller e gli restituiva la mano
dell'avversario (QI-1 lo dava per dedotto). Blocco anticipato da [D25](../../product-roadmap.md#decisioni-del-proprietario), con i
test di QI-2c (domanda 17 di [QI-1](qi-1.md#domande)).

- **Base:** `e19ea5b0` (main, 4 dicembre 2026). Perimetro: `S/conf/ws`, `S/api/ws`, `QueueServiceImpl`, una chiamata in
  `S/career/CareerMatches.java`, i test, `docs/api.md`, questo rapporto.
- **Commit:** `54226cdb` (codice, test, `docs/api.md`); questo rapporto nel commit successivo. Nessun push.

## Stato (per la ripartenza)

- **Diagnosi (22:10):** un frame `MESSAGE` ha il tipo `MESSAGE` come un `SEND`: passa `simpDestMatchers("/app/**")` e
  l'intercettore, che controllava solo `SEND`/`SUBSCRIBE`; atteso che arrivi ai `@MessageMapping`.
- **Test (22:25):** rossi sul codice di partenza (`%TEMP%\qi3a-red-*.log`); QI-R20 provato.
- **Correzione (22:40):** verde; 8 mutazioni su 8 uccise.
- **Verifiche (5 dicembre, 00:20):** tutte verdi o noto R17 (vedi la tabella). In attesa: revisione della regia, domande 1–2.

## Cosa cambia

| File | Cambio |
|---|---|
| `S/conf/ws/AuthChannelInterceptorAdapter.java` | `preSend` accetta dal client solo CONNECT, SEND, SUBSCRIBE, UNSUBSCRIBE, DISCONNECT e i heartbeat (comando nullo con tipo `HEARTBEAT`); ogni altro comando è rifiutato (`AccessDeniedException`, frame ERROR) prima di Spring Security e dei controller |
| `S/conf/ws/WebSocketAuthorizationSecurityConfig.java` | `/app/**` con `simpMessageDestMatchers`: solo il tipo di messaggio di un SEND (prima ogni tipo; un SUBSCRIBE su `/app` era poi negato dalla policy) |
| `S/api/ws/Caller.java` (nuovo) | `Caller.require(principal, player)`: rifiuta un comando per un altro account |
| `S/api/ws/GameController.java`, `UserController.java`, `OpenGameQueuesController.java`, `QuickGameQueuesController.java` | i metodi con il giocatore nel percorso o nel corpo (vista, abbandono, account, mazzi, i tre join quick, join open) ricevono il `Principal` e chiamano `Caller.require`. `makeYourMove`, carriere, export e sessione usavano già il `Principal` |
| `S/api/ws/QuickGameQueuesController.java` | QI-R21: `ffa/join/com` e `ffa/start` agiscono solo se il mittente è un umano nella coda FFA, altrimenti non fanno nulla e non rispondono. QI-R22: `newGameOrRequeue` crea la partita della coda; se fallisce perché un umano non è più libero, quell'umano resta fuori e gli altri tornano in coda (prima gli umani, poi i computer), con la lista `joined` aggiornata per la FFA; un fallimento con tutti liberi va come prima |
| `S/service/session/QueueServiceImpl.java` | QI-R21: un computer entra in una coda solo se c'è un umano; con l'uscita dell'ultimo umano i computer già uscivano (`cleanQueuesFromCom`): una coda non si svuota mai in una partita di soli computer |
| `S/career/CareerMatches.java` | QI-R22: setter facoltativo `queues(QueueService)` e, a partita di carriera avviata, `leaveAllQueues` del giocatore (come le 1vCom). Nient'altro in `S/career` |
| `docs/api.md` | sezione «Sicurezza del filo QI-3a», righe di `ffa/join/com` e `ffa/start`, nota storica nelle divergenze |

Test nuovi o estesi:

| Test | Dove gira | Cosa prova |
|---|---|---|
| `T/conf/ws/InboundCommandsTest` (nuovo, 2) | `Test` | i 10 comandi che un client non manda sono rifiutati senza chiamare la policy; UNSUBSCRIBE, DISCONNECT, heartbeat e SEND passano |
| `T/service/session/QueueServiceImplTest` (nuovo, 3) | `Test` | computer soli: né coda né partita; accanto a un umano sì (avvio a due, avvio da sé a cinque); uscito l'umano, nulla resta |
| `T/career/CareerMatchesTest.aCareerMatchTakesThePlayerOutOfTheQuickQueues` (aggiunto) | `Test` | dopo «gioca» alice non è più in coda FFA, bob sì |
| `T/WireSecurityContextTest` (nuovo, 7, `@Tag("context")`) | `TestServerContext` | frame STOMP scritti a mano su trasporto vero; comandi consegnati direttamente al gestore dei `@MessageMapping` (dietro l'intercettore); code FFA e 1v1 su trasporto vero |

## Prove: rosso sul codice di partenza, verde dopo

**Come.** I test sono stati scritti prima di toccare il codice e lanciati sul codice di partenza (working tree = `e19ea5b0` più i
soli test e, per il test della carriera, il solo setter `queues(...)` di `CareerMatches`, senza la chiamata: serve a compilare il
test). Comando: Maven offline con `-Dtest=…` (e `-Pcontext-tests` per il contesto), script in TEMP. Poi la correzione e lo stesso
comando. Log: `%TEMP%\qi3a-red-unit.log`, `%TEMP%\qi3a-red-context.log` (rapporto surefire in `qi3a-red-context-report.txt`),
`%TEMP%\qi3a-green-new.log`.

| Rilievo | Test | Rosso sul codice di partenza | Verde |
|---|---|---|---|
| QI-R20 | `aForgedMessageFrameCannotReadTheHandOfTheOpponent` | rawBob, avversario in partita, manda `MESSAGE` con `destination:/app/game/{id}/rawAlice/view`: riceve la vista di rawAlice con `cardsInHand` come **array** delle sue carte («GARGANTUESCO IMPATTO SUL TU», «Afferrare») | nessuna vista, frame ERROR |
| QI-R20 | `noForeignCommandQueuesSomeoneElse` (MESSAGE, ACK, NACK, BEGIN, COMMIT, ABORT, RECEIPT, CONNECTED, ERROR, STOMP verso `/app/game/quick/1v1/join` con corpo `rawVictim`) | «MESSAGE frame reached /app/game/quick/1v1/join and queued rawVictim»; gli altri comandi non arrivavano al controller (tipo diverso da `MESSAGE`) | tutti rifiutati con ERROR, nessuno in coda |
| QI-R20 | `InboundCommandsTest.commandsAClientDoesNotSendNeverReachTheHandlers` | «STOMP ==> Expected AccessDeniedException» (e così MESSAGE) | verde |
| QI-R20 (difesa in profondità) | `behindTheInboundCheckTheHandlersActOnlyForTheConnectedAccount`: comandi di deepIntruder per deepVictim consegnati al gestore dei `@MessageMapping` | «loadUserAccountInfo("deepVictim")» eseguito (e così mazzi, vista, abbandono, code, 1vCom, open) | nulla eseguito; il controllo per il proprio account passa |
| QI-R21 | `computersAndStartOfTheFfaQueueComeOnlyFromAHumanWaitingInIt` | un estraneo con due `join/com` e uno `start` crea una partita di soli computer («Wanted at most 0 times but was 1») | nessuna partita; poi nella coda di ffaAlice l'estraneo non aggiunge computer né la avvia; ffaAlice la avvia e riceve `ready` |
| QI-R21 | `QueueServiceImplTest.computersAloneNeitherQueueNorStartAMatch` | cinque computer soli riempiono la coda e la svuotano in una partita | verde |
| QI-R22 | `aFailedFfaStartPutsTheAvailablePlayersBackInTheQueue` | r22Alice in coda entra in un'altra partita; r22Bob avvia: coda svuotata e persa («[]») | coda `[r22Bob]` |
| QI-R22 | `aFailed1v1PairingKeepsTheOtherPlayerWaiting` | come sopra in 1v1: r22Dave perso | r22Dave in coda |
| QI-R22 | `CareerMatchesTest.aCareerMatchTakesThePlayerOutOfTheQuickQueues` | alice resta in coda FFA dopo «gioca» | solo bob in coda |
| guardia | `aFailureNotDueToABusyPlayerDoesNotRefillTheQueue` | nato dopo la correzione (guardia del nuovo ramo, verde anche sulla base) | verde |

**Mutazioni** (8, tutte uccise; log `%TEMP%\qi3a-mut-M*.log`, riepilogo base verde `qi3a-mut-M0.log`):

| | Mutazione | Fallisce |
|---|---|---|
| M1 | intercettore: nessun filtro dei comandi | `InboundCommandsTest` |
| M2 | intercettore: heartbeat rifiutati | `InboundCommandsTest` |
| M3 | `Caller.require` sempre vero | `behindTheInboundCheck…` |
| M4 | `waitingForFfa` sempre vero | `computersAndStartOfTheFfaQueue…` |
| M5 | `QueueServiceImpl`: computer accodati senza umano | `QueueServiceImplTest` |
| M6 | ripristino della coda anche senza giocatori occupati | `aFailureNotDueToABusyPlayer…` |
| M7 | `CareerMatches` senza `leaveAllQueues` | `CareerMatchesTest.aCareerMatchTakes…` |
| M8 | `OpenGameQueuesController` senza `Caller.require` | `behindTheInboundCheck…` |

Durante il lavoro ho tolto due guardie che avevo messo nello svuotamento (`withHuman` in `flushQueue` e nella coda piena): con la
regola d'ingresso dei computer erano irraggiungibili e una mutazione lì sarebbe sopravvissuta.

## Verifiche

Sul working tree finale (codice di questo blocco, non ancora committato al momento delle corse; nessun altro processo java o node
sulla macchina). Log in `%TEMP%`.

| Verifica | Esito | Log |
|---|---|---|
| `git diff --check` | nessuna segnalazione | — |
| `python scripts/check-links.py` | 567 file, 0 link rotti | — |
| `python scripts/check-rules.py` | verde | — |
| `./scripts/build.ps1 -Task Test -Offline` | verde: server 1673 test, 0 falliti, 23 saltati; client di debug 62/62 | `qi3a-test.log` |
| `./scripts/build.ps1 -Task TestServerContext -Offline` (esclusiva) | verde: 1905 test, 0 falliti, 23 saltati (`WireSecurityContextTest` 7, `CareerContextTest` 3, `WebSocketIdentityTest` 9, `ComLevelContextTest` 4, `OnlineContextTest` 10) | `qi3a-context.log` |
| `python scripts/verify-match-manifests.py` | `allChecks: PASS` | `qi3a-manifests.log` |
| mutazioni M1–M8 | 8 su 8 uccise | `qi3a-mut-M*.log` |
| `client-web` `VerifyAll -Parallel 4 -Split 'ffa' -Only 'test,build,size,verify,modes,lifecycle,ffa,decks'` (jar rifatto, misure ufficiali) | 9 su 14 verdi: `verify` (1366×768, 844×390, 1920×1080), `modes` (1366×768, 844×390), `decks` 1366×768, build, test, size; rossi `lifecycle` (entrambe), `decks` 844×390, `ffa` (entrambe): quasi tutti «server did not start in 90 s», più due timeout in `lifecycle` → **noto, voce R17** (vedi sotto) | `qi3a-client.log`, evidenze `%TEMP%m-verify-all-2026-12-04T22-19-00-499Z-zXBa8w` |
| stessa build in serie, `-ReuseJar -Only 'test,build,size,lifecycle'` | 5 su 5 verdi: `lifecycle` 1366×768 e 844×390 | `qi3a-client-lifecycle.log`, `bm-verify-all-2026-12-04T22-48-47-533Z-ANl3ak` |
| stessa build in serie, `-ReuseJar -Only 'test,build,size,decks,ffa'` | 7 su 7 verdi: `ffa` (tutti gli scenari, compresi `queue`, `five`, `start`) e `decks` a 1366×768 e 844×390 | `qi3a-client-ffa.log`, `bm-verify-all-2026-12-04T22-56-16-241Z-cjoetC` |

Le Playwright scelte coprono le destinazioni toccate: `VerifyFfa` (join, computer, «Inizia ora», coda), `VerifyModes` (1v1, viste private,
abbandono, socket STOMP grezzo dello stesso account), `Verify` (1vCom, vista, rientro), `VerifyDecks` (account, mazzi, open 1vCom),
`VerifyLifecycle` (uscita dalla coda, abbandono, logout). Avviso «VACUOUS?» su `verify` 844×390 e 1920×1080
(`unpayableSeen = 0`): contatore a zero per le mani pescate, non una soglia.

Una prima corsa di `TestServerContext` (lanciata con `*>` dentro PowerShell 5.1) si è fermata dopo un minuto: con
`ErrorActionPreference = 'Stop'` di `build.ps1` la prima riga di stderr di Maven (il rumore «Stale session» di un test esistente)
diventa un errore che termina lo script. Rilanciata con il reindirizzamento fatto dalla shell chiamante: verde. È un'insidia dello
strumento, non un rosso.

## Rossi

- **R17** (`VerifyAll -Parallel 4`, carico): nel giro in parallelo 5 rossi, quasi tutti «server did not start in 90 s»; `lifecycle`
  1366×768 «A: timeout table» e 844×390 «A: no playable card». Rilanciati da soli sulla stessa build, in serie e a macchina ferma
  (regola di attribuzione del [README del client](../../../client-web/README.md)): tutti verdi. Firma della voce R17 (stessa famiglia
  vista in SB-33). Nessun rilancio per tornare al verde oltre a quello prescritto per attribuire.
- **R36** e **R37** non sono comparsi.
- Nessun rosso nuovo.

## Non verificato e limiti

- **Altri comandi STOMP sul codice di partenza:** solo `MESSAGE` arrivava ai controller; ACK, NACK, transazioni e frame del server
  hanno un tipo (`OTHER`, `CONNECT`) che i `@MessageMapping` non accettano. Ora sono comunque rifiutati all'ingresso.
- **Il rifiuto dell'identità nei controller** non risponde al client e lascia nel log un «Unhandled exception» di Spring con
  l'`AccessDeniedException`: dietro l'intercettore non è raggiungibile da un client, quindi il log segnala un tentativo o un guasto.
- **Ripristino della coda (QI-R22):** l'umano occupato esce dalla coda senza messaggio; il suo client non viene avvisato (lo era già
  male prima: la coda spariva per tutti). Con la chiamata in `CareerMatches` il caso resta per una finestra stretta fra l'avvio
  della partita di carriera e l'uscita dalle code.
- `VerifyCareers` non eseguita: il cambio in `CareerMatches` è l'uscita dalle code dopo l'avvio, provata da `CareerMatchesTest` e da
  `CareerContextTest` (dentro `TestServerContext`); nessuna destinazione delle carriere è cambiata.
- Rumore nel log dei test di contesto: «Post-commit lifecycle recording failed … Missing match recording» all'abbandono delle partite
  di prova create con `games.newGame` senza registrazione (succede anche con le partite di prova di `WebSocketIdentityTest`); non è un
  esito.

## Scelte prese

1. **Rifiuto all'ingresso per elenco ammesso**, non per elenco vietato: un comando nuovo o raro non passa per sbaglio. STOMP (sinonimo
   di CONNECT) è rifiutato: nessun client lo usa (`@stomp/stompjs` 7, `stompjs` 2.3.3 e `bm-cli.cjs` mandano CONNECT) e non era mai
   autenticato.
2. **Identità nei controller con un'eccezione**, non prendendo l'id dal `Principal`: le destinazioni restano quelle pubbliche e un
   comando incoerente non fa nulla invece di agire per il mittente.
3. **`ffa/join/com` e `ffa/start` da chi non è in coda: nessun effetto e nessuna risposta**, invece di un errore su
   `/user/queue/game/error`: un client legittimo può arrivarci solo in una corsa (la coda appena piena e partita) e un messaggio
   d'errore lì sarebbe fuorviante. La `DestinationPolicy` resta invariata (`DestinationPolicyTest:57` non cambia): il controllo sta
   nel controller, dentro il suo `synchronized`.
4. **Ripristino della coda solo se un umano risulta occupato**; un altro fallimento propaga come prima e la coda resta vuota, per non
   ricreare all'infinito una coda piena che fallirebbe di nuovo. I computer tornano dopo gli umani (l'ordine dei posti può cambiare).
5. **`CareerMatches` riceve le code con un setter facoltativo**, come `transport`, per non cambiare il costruttore usato da
   `CareerMatchesTest` e dal lavoro di EC-1b.

## Proposta per la tabella delle aree

Lascio qualcosa che i prossimi non devono rompere: i comandi ammessi dal client, l'identità nei controller e le regole delle code.
Lo provano `InboundCommandsTest`, `QueueServiceImplTest` (in `Test`) e `WireSecurityContextTest` (in `TestServerContext`), già dentro
i comandi della riga «partita viva»: nessuna verifica nuova. Propongo solo di nominarli in quella riga; non l'ho toccata.

## Domande

1. La regia aggiorna stato e Ripartenza del filone QI (fuori dal mio perimetro)?
2. Va bene che il rifiuto di `ffa/join/com`/`ffa/start` da chi non è in coda sia silenzioso (scelta 3) invece di un errore privato?

## Revisione della regia

Letta il 5 dicembre 2026 sui commit `54226cdb` e `2def7412`. Esito: nessun rilievo bloccante.

- **Perimetro:** il diff tocca solo `S/conf/ws`, `S/api/ws`, `QueueServiceImpl`, la chiamata in `CareerMatches`, i test e `docs/api.md`.
  Nessuna destinazione pubblica, nessun client, nessun atteso esistente cambiati.
- **Elenco ammesso:** controllato nel codice. `preSend` lascia passare solo CONNECT, SEND, SUBSCRIBE, UNSUBSCRIBE, DISCONNECT e i
  heartbeat; il controllo `Caller.require` confronta il `Principal` con il giocatore della destinazione.
- **QI-R20 era vero e grave:** un giocatore poteva leggere la mano dell'avversario con un frame `MESSAGE`. Senza questo blocco DE avrebbe
  esposto il difetto. Le prove rosso-poi-verde e le 8 mutazioni su 8 uccise rendono credibile la chiusura.
- **R17:** il giro in parallelo è stato attribuito con la regola del README del client (rilancio in serie a macchina ferma, tutto verde).
  L'attribuzione è accettata.
- **Osservazione non bloccante:** `CareerMatches.queues(...)` è `@Autowired(required = false)`. In produzione il bean `QueueService`
  esiste sempre, quindi la chiamata avviene; se un giorno mancasse, l'uscita dalle code smetterebbe in silenzio. Da rendere
  obbligatoria quando EC-1b o CA-1a toccano il costruttore.
- **Domande dell'esecutore, decise dalla regia:**
  1. Stato e Ripartenza li aggiorna la regia (fatto).
  2. Il rifiuto silenzioso di `ffa/join/com` e `ffa/start` da chi non è in coda va bene: un client legittimo ci arriva solo in una corsa,
     e un errore lì sarebbe fuorviante.
- **Proposta per la tabella delle aree:** accolta. La regia ha nominato i tre test nella riga «servizi» della partita viva.

## Decisione del proprietario

5 dicembre 2026, «Accetto» ([D26](../../product-roadmap.md#decisioni-del-proprietario)): QI-3a accettato con la revisione della regia.
