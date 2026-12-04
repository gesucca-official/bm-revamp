# QI-1 — Ricognizione della qualità della codebase

**Esito: parziale, interrotto dal limite d'uso.** Censito il server (motore, bot, partita viva, carriere; economia parziale); client, strumenti, script, deploy e documenti restano da fare ([cosa resta](#cosa-resta-sessione-interrotta-dal-limite-duso-delle-5-ore)). Ricognizione senza correzioni ([D24](../../product-roadmap.md#decisioni-del-proprietario)): questo rapporto è la
proposta, nulla è stato corretto. Il solo percorso scritto è `docs/reports/qi/**`.

- **HEAD censito:** `0f45383115f8f7086c12956ac7e02a9db0ae9780` (main, 4 dicembre 2026). Tutti i `percorso:riga` del rapporto valgono
  su questo commit.
- **Mezzi:** sola lettura (`git`, ricerca, lettura dei file, `scripts/check-links.py`). Nessun Maven, nessuna build, nessun server,
  nessuna Playwright: ciò che richiederebbe di eseguire qualcosa è dichiarato in «Non verificato».
- **Identificativi:** i rilievi si chiamano `QI-Rnn` per non confonderli con le tappe QI-1, QI-2 e QI-3.

## Stato del lavoro

Aggiornato a ogni commit del rapporto: dice da dove ripartire se la sessione si interrompe.

| Area | Stato |
|---|---|
| Server: motore e regole | **fatto** (QI-R41, QI-R60…R72; citazioni da rileggere) |
| Server: bot e simulazioni | **fatto** (QI-R01…R12) |
| Server: partita viva, API, configurazione, persistenza, account, archivio | **fatto** (QI-R20…R35) |
| Server: carriere, calendario; economia (parziale) | **fatto** (QI-R40, QI-R42…R55; citazioni da rileggere) |
| `client-web` (C0–C5) | da fare |
| `client-web` carriere e `tools/carriere` | da fare |
| Strumenti di verifica di `client-web` (`tools`, `tests`, `run.ps1`) | da fare |
| `client-debug` | da fare |
| `scripts/` | da fare |
| `tools/` (economia, stampa, catalogo del set) | da fare |
| `deploy/` (parziale) | da fare |
| Documentazione contro il codice | da fare |
| `prototipi/`, `client-c0/` | da fare |
| Elenco per QI-2, piano di QI-2 e QI-3, domande | da fare |

## Possibili scostamenti dalle regole

Registrati e **non approfonditi**, priorità da decidere; la regia li porta al proprietario (indicazione del 4 dicembre 2026).

- **QI-R40** — R01 2.5: una carriera «non giocabile» si può aprire e far avanzare fino alla prima partita (lettura del regolamento: domanda 1).
- **QI-R41** — Set Base: la carta dei riflessi non annullerebbe la mossa di un avversario caduto nello stesso gruppo di velocità (dedotto; la verifica spetta a un blocco dell'area Set Base: domanda 2).

## Criterio di priorità

- **Alta:** può rompere o bloccare una partita o un account, espone dati o comandi altrui, oppure rende cieca una verifica su cui
  il metodo fa affidamento. Da trattare prima di esporre il servizio (DE) o prima della prossima modifica dell'area.
- **Media:** costringe a cambiare la stessa cosa in più punti, o inganna chi legge codice e documenti in modo da produrre errori
  alla prossima modifica; nessun danno oggi.
- **Bassa:** residuo morto o superato che costa solo lettura, build o confusione.

Ogni rilievo dice se l'evidenza è **verificata** (righe rilette su HEAD) o **dedotta** (il codice è verificato, l'effetto no,
perché servirebbe eseguire). I rilievi vengono da lettori in sola lettura, uno per area; le citazioni dei rilievi alti e un campione
delle altre sono state rilette prima di scriverle. Percorsi abbreviati: `S/` = `server/src/main/java/com/gsc/bm/`,
`T/` = `server/src/test/java/com/gsc/bm/`.

**Verifiche (dalla [tabella delle aree](../../aree-protette.md)), citate per sigla nei rilievi:**
`SEM` = righe «Sempre» (`git diff --check`, `check-links.py`, `check-rules.py`, `build.ps1 -Task Test -Offline`);
`CTX` = `-Task TestServerContext -Offline` poi `verify-match-manifests.py`;
`IDV` = identità viva (banco vivo di 480.000 partite, byte per byte);
`P0` = passo 0 d'identità del playground; `FED` = `TurnForecastFidelityTest` e `ViewTableFidelityTest`;
`CW` = `client-web/run.ps1 -Task Test`, `Build`, `Size` più le Playwright pertinenti, col jar rifatto;
`CAR` = `tools/carriere/run.ps1 -Task Check` e `Test`, `Career*Test`, `VerifyCareers`;
`STR` = strumento condiviso: stesso strumento su base e su nuovo, stessi casi e stessi esiti.

## Rilievi

### Server: bot e simulazioni

Letti per intero i 21 file di `S/model/game/bot/`, `ComPlayer`, `S/bozza/`, i profili, le fabbriche e i due test di fedeltà;
a campione `T/sim/` (114 file, circa 27.100 righe: intestazioni e conteggio dei riferimenti).

**QI-R01 — Il modello del Maestro ordina i pari di velocità in modo diverso dal motore.** Alta · verificata (effetto in partita dedotto).
Non è una regola violata: il motore applica R05 correttamente; sbaglia la previsione del bot.
- Evidenza: `S/model/game/bot/ViewTable.java:238-244` dichiara «the engine breaks ties inside a speed group by it» e poi fa
  `ids.sort(String::compareTo)`; il motore usa l'ordine d'inserimento (`S/model/game/Game.java:185`, come `docs/game-rules.md:124`).
  In partita l'umano è inserito per primo e il computer si chiama `ComPlayer_NNNN` (`S/service/factories/GameFactoryServiceImpl.java:42-46`,
  `PlayerFactoryServiceImpl.java:170`): come stringa precede ogni nome utente minuscolo. I rollout usano quell'ordine (`MaestroPolicy.java:200-207`).
- Conseguenza: contro quasi tutti gli utenti il Maestro simula i gruppi di pari nell'ordine inverso a quello vero e decide peggio di
  quanto misurato. Il banco non lo vede: i suoi id `seat-1`/`seat-2` hanno lo stesso ordine nei due modi (`T/sim/SimulationRunner.java:83-84`).
- Intervento (QI-2 un test con id nell'ordine «sbagliato»; QI-3 portare in `BotView` l'ordine d'inserimento). Rischio: cambia il
  comportamento misurato del Maestro, la scala dei livelli va rimisurata. Verifiche: SEM, CTX, IDV, P0, FED.

**QI-R02 — Un bot «in linea» che fallisce blocca la partita, e un ramo non lascia traccia.** Alta · codice verificato, blocco dedotto.
- Evidenza: un'eccezione di una politica dentro `Game.autoSubmitComPlayersMove` (`S/model/game/Game.java:477-487`) arriva a
  `S/service/session/GameSessionServiceImpl.java:377-383`, che ripristina lo stato (compreso il generatore del bot) e chiede di riprovare:
  il nuovo tentativo fallisce allo stesso modo. Se è il motore a rifiutare la mossa del bot (`IllegalMoveException`), la riga 381 la rilancia
  senza `log.error` e `S/api/ws/GameController.java:56-60` la mostra all'umano come se fosse sua. Il Maestro si comporta diversamente
  (mossa vuota silenziosa, o nuovo «pensiero» senza tetto). Nessun test cita «Round resolution failed».
- Conseguenza: una 1vCom o una partita di carriera (Normale in linea, senza orologio) può finire solo per abbandono; chi diagnostica non ha log.
- Intervento (QI-2 il test; QI-3 una sola politica di errore: log, ripiego su una mossa legale, tetto ai tentativi). Rischio basso. Verifiche: SEM, CTX, IDV, P0.

**QI-R03 — La verifica chiamata «identità viva» gira con le regole 1.13.** Alta · verificata.
- Evidenza: `docs/aree-protette.md:53` la prescrive per ogni modifica a `model/**`; il banco è
  `T/sim/ChargeMeasureTest.java:335-337`, che asserisce `Ruleset.LEGACY`. Sotto LEGACY `LethalAwarePolicy`, `SoughtHitPolicy`,
  `DifficilePolicy` e `MaestroPolicy` passano la mano allo stile.
- Conseguenza: il cancello più costoso del metodo non esercita né le regole 2.x né i bot della partita viva: li coprono solo il passo 0 e i
  test di fedeltà. Il nome fa credere il contrario a regia ed esecutori.
- Intervento (QI-2): rinominarla «identità storica» nella tabella, oppure aggiungere un'identità sul set vivo con `Ruleset.LIVE` (nuova base,
  serve una decisione). Rischio: nullo per il nome. Verifiche: SEM; per la nuova base una misura esclusiva. → domanda 1.

**QI-R04 — Le regole del motore sono riscritte due volte nei bot (tre con i test).** Media · verificata.
- Evidenza: `S/model/game/bot/TurnForecast.java:322-513` e `ViewTable.java:408-736` hanno copie parallele di risoluzione, consumo,
  scambio, danno e ciclo dei gruppi; `T/sim/Sb30bWorld.java` è un terzo porting. Costanti copiate (limite della mano, veleno, alcol).
  Le copie sono già diverse: il segnalino della ricerca vale per ogni tipo di danno in `TurnForecast.java:447-448` e solo per `search.damage`
  in `ViewTable.java:451`; oggi coincidono perché tutte le vulnerabilità vive coprono tutti i tipi.
- Conseguenza: ogni cambio di regola chiede due o tre modifiche; l'unica rete sono i test di fedeltà (QI-R05).
- Intervento (QI-3, tardi): nucleo comune di risoluzione e costanti lette dal motore. Rischio medio: P0 e IDV byte per byte. Verifiche: SEM, CTX, IDV, P0, FED.

**QI-R05 — I test di fedeltà non coprono ciò che usa il Maestro.** Media · verificata. → QI-2.
- Evidenza: `ViewTableFidelityTest` copre solo il modo previsione, non il modo «mondo»; campioni a 2 giocatori; esclusi i turni con timer
  (`T/sim/TurnForecastFidelityTest.java:74`) e alcune finestre (`ViewTableFidelityTest.java:201-202`). `BotView.legalMoves()`
  (`S/model/game/bot/BotView.java:245-336`) riscrive `Move.isValidFor` e il solo confronto gira su LEGACY e Set Base 0.1 (`T/sim/BotViewTest.java:45,141`).
- Conseguenza: modello del Maestro, FFA e legalità 2.x possono divergere senza che nulla fallisca.

**QI-R06 — Il controllo «può pagare» è scritto quattro volte e una copia è diversa.** Media · verificata (effetto dedotto).
- Evidenza: `TurnForecast.java:197-202`, `BotView.java:293-298`, `StyleSupport.java:106-109`; `StyleSupport.affordableAfter`
  (`:111-114`) accetta `>=` anche per HEALTH, dove le regole 2.x chiedono `>`.
- Conseguenza: gli stili possono ritenere pagabile un costo che li ucciderebbe; il filtro delle mosse legali protegge la legalità, non la scelta.
- Intervento (QI-3): un solo aiutante. Rischio: cambia l'identità del banco. Verifiche: SEM, IDV, P0, FED.

**QI-R07 — Il profilo `bozza` costa codice vivo ed è rimasto indietro.** Media · verificata. → domanda 2.
- Evidenza: la fabbrica viva lo importa (`GameFactoryServiceImpl.java:3,29-33`); ganci in `MatchVersions`, `UserAccountServiceImpl.java:135`,
  `OnlineProfile.java:15`, `MatchArchiveService.java:110`; legge a runtime una risorsa di test (`application-bozza.yml:8`); 6 classi di test e
  `scripts/cli-draft-complete-test.cjs`. Ignora il livello, non ha Difficile né Maestro, la carriera lancia eccezione, usa casualità senza seme.
- Conseguenza: ogni modifica alle fabbriche o all'archivio deve tenere vivo un secondo percorso che, a set chiuso, nessuna procedura corrente usa.
- Intervento (QI-3): ritirarlo o dichiararlo banco per le espansioni. Rischio: è l'unico percorso con `regole=1.13`. Verifiche: SEM, CTX (`BozzaProfileOffContextTest`).

**QI-R08 — `com.gsc.bm.sim` in `main` mescola il caricatore del set vivo con pezzi del simulatore; i commenti dicono che vive nei test.** Media · verificata.
- Evidenza: `S/sim/Draft.java:44` e `DataCards.java:39` «Vive nei sorgenti di test: la partita viva non la conosce»; `Draft.java:67` e
  `DataCards.java:43` puntano a risorse che esistono solo sotto `src/test/resources`; `Draft.java:252-255` legge `-Dsim.draft`.
- Conseguenza: chi legge crede che il pacchetto sia fuori dalla partita viva (la tabella delle aree dice il contrario); nel jar restano percorsi morti.
- Intervento (QI-3): rinominare il pacchetto o spostare nei test ciò che è del simulatore; correggere i commenti. Rischio basso-medio. Verifiche: SEM, CTX, IDV, P0.

**QI-R09 — Commenti che dicono ancora «solo playground, la partita viva è 1.13».** Bassa · verificata a campione.
- Evidenza: `LethalAwarePolicy.java:8,11`, `BotView.java:44,379`, `StyleSupport.java:152-162`, `BozzaDraft.java:37-38`, `ComPlayer.java:11`,
  `Game.java:187` («D50, point 1 (playground only)»), `docs/setup.md:88`.
- Intervento (QI-3, solo testo). Verifiche: SEM.

**QI-R10 — Bracci del banco e membri morti in `main`.** Bassa · verificata con ricerca.
- Evidenza: `SoughtHitPolicy.Timing.HOLD_IF_DEFENDED` e `RANDOM` usati solo dai test (`SoughtHitPolicy.java:8`); `DifficilePolicy.java:59,61`
  pesi a zero; senza chiamanti `DifficilePolicy.evaluate(ViewTable,String)` (`:250`), `held` (`:310`), il costruttore a 6 argomenti di `MaestroPolicy` (`:64-67`).
- Intervento (QI-3): togliere i morti, spostare i bracci nei test. Verifiche: SEM, IDV, P0.

**QI-R11 — Dipendenza latente dall'ordine di hash.** Bassa · codice verificato, nessun effetto oggi.
- Evidenza: `WorldSampler.java:180-186` prende il primo da un `Map.copyOf`; `DataCards.java:713` passa `Set.copyOf` iterato in `ViewTable.java:451`.
- Conseguenza: una misura «byte per byte» può cambiare fra JVM senza che cambi il codice. Intervento (QI-3): ordinare. Verifiche: SEM, P0.

**QI-R12 — Test e risorse superati nel banco.** Bassa · verificata col conteggio dei riferimenti. → domanda 3.
- Evidenza: `T/sim/Sb30bWorld.java` e `Sb30bProbeTest.java` (1.317 righe, prototipo sostituito da `ViewTable`, tutto dietro `sim.sb30b`);
  `server/src/test/resources/set-base/sb-21z/candidata-z2.json` (88 KB) non è citata da codice né script; circa 40 test «storici»
  (`Bozza16Test`, `Correzione15Test`, `Sb17`–`Sb23*`…) girano a ogni build su bozze congelate e sono citati solo dai rapporti; circa 18 misure
  dietro proprietà di sistema (circa 55 proprietà `sim.*`).
- Conseguenza: 587 dei circa 1.000 `@Test` del server stanno in `T/sim`: tempo di ogni `Test` e rumore per chi cerca i test che proteggono il gioco di oggi.

### Server: partita viva, API, configurazione, persistenza, account, archivio

Letti per intero `S/service/session`, `service/account`, `service/view`, `api`, `conf`, `repo`, `account`, i profili, `V001`–`V004`,
`server/pom.xml`, `docs/api.md`, `docs/match-archive.md`, `docs/data-model.md`; a campione `docs/architecture.md`, `docs/setup.md`.
Nessun segreto trovato: le password di `S/conf/DevelopmentAccounts.java` sono sintetiche e documentate.

**QI-R20 — L'autorizzazione STOMP guarda il comando del frame; i controller si fidano dell'identità nel percorso.** Alta · **dedotta** (codice verificato, effetto da provare).
- Evidenza: `S/conf/ws/AuthChannelInterceptorAdapter.java:66` (e `:33`) applica `DestinationPolicy` solo a SEND e SUBSCRIBE;
  `WebSocketAuthorizationSecurityConfig.java:14` ammette qualunque tipo di messaggio autenticato verso `/app/**`; nessun `Principal` in
  `S/api/ws/GameController.java:45,51` né in `UserController.java:25,31,38` (nome utente e giocatore vengono dal percorso). I test mandano solo SEND.
- Conseguenza, se un frame con un altro comando raggiunge i `@MessageMapping`: un utente autenticato legge la mano di un altro, ne
  cambia i mazzi o lo fa abbandonare. È il vecchio P0 del [debito tecnico](../../technical-debt.md), chiuso per SEND e SUBSCRIBE.
- Intervento: prima un test con un frame grezzo (QI-2, o DE prima dell'esposizione); poi rifiutare in `preSend` ogni comando non previsto e
  usare `Principal` nei controller (QI-3). Rischio basso. Verifiche: SEM, CTX, CW.

**QI-R21 — `ffa/join/com` e `ffa/start` non sono legati a chi è in coda.** Alta · verificata alla lettura.
- Evidenza: `S/conf/ws/DestinationPolicy.java:49` li concede a chiunque; `S/api/ws/QuickGameQueuesController.java:83-100`;
  `S/service/session/QueueServiceImpl.java:56-66` svuota la coda con due voci di qualunque tipo.
- Conseguenza: due `join/com` e uno `start` creano una partita di soli computer che non avanza mai, resta in memoria e scrive registro e
  journal non cancellabili, quante volte si vuole; un estraneo può anche far partire la coda di altri.
- Intervento (QI-2 il test; QI-3 chiedere che chi comanda sia in coda e rifiutare lo svuotamento senza umani). Rischio: l'ordine
  «aggiungi computer» del client di debug. Verifiche: SEM, CTX, CW (`VerifyFfa`).

**QI-R22 — Lo svuotamento della coda non è atomico con la creazione della partita; la carriera non esce dalle code.** Media · verificata alla lettura.
- Evidenza: `QueueServiceImpl.java:45-50` svuota prima che `QuickGameQueuesController.java:112` crei la partita; `GameSessionServiceImpl.java:118-120`
  lancia se un umano in coda è occupato; `S/career/CareerMatches.java` non chiama mai `leaveAllQueues` (le 1vCom sì: `QuickGameQueuesController.java:59`).
- Conseguenza: chi è in coda e avvia una partita di carriera fa fallire la prossima coda piena; gli altri restano ad aspettare un `ready` che non arriva.
- Intervento (QI-3): uscire dalle code in `CareerMatches.play`, ripristinare la coda se la creazione fallisce. Verifiche: SEM, CTX, CAR.

**QI-R23 — Journal di recupero e flussi in memoria non si riducono mai; un file guasto ferma l'avvio senza dire quale.** Alta · verificata alla lettura (misura dedotta).
- Evidenza: `S/service/session/MatchArchiveService.java:27` (`streams`: nessuna rimozione; `:59-68` carica ogni partita mai registrata;
  `:81-83` rifiuta l'avvio); `MatchRecoveryJournal.java:44-77` legge tutti i file e l'errore `:51` non nomina file né partita.
- Conseguenza: memoria (1 GB in `deploy/server.Dockerfile:28`) e tempo d'avvio crescono con la storia; sull'istanza online un vecchio file
  rovinato ferma il server con un messaggio anonimo. `docs/match-archive.md:101` ammette la crescita, non il costo all'avvio.
- Intervento (QI-3, vicino a DE-1e): scartare i flussi conclusi e persistiti, saltare all'avvio i journal delle partite
  finalizzate, mettere percorso e partita negli errori. Rischio: area protetta e ben provata. Verifiche: SEM, CTX (`MatchArchiveTest`, `MatchRestartTest`).

**QI-R24 — Ogni comando archiviato rilegge e riverifica tutta la partita; ogni accesso scorre tutto il registro.** Media · verificata alla lettura.
- Evidenza: `S/repo/external/MatchEventRepository.java:55,70-79`; `MatchArchiveService.java:138-147,206`.
- Conseguenza: costo quadratico per partita, dentro la sezione sincronizzata della mossa; l'accesso rallenta con l'archivio.
- Intervento (QI-3): fidarsi della testa in memoria, indicizzare gli umani. Rischio: indebolisce «verifica a ogni scrittura». Verifiche: SEM, CTX.

**QI-R25 — Il vecchio percorso LOG001 è morto per ogni modalità viva ma si calcola e si espone ancora; `log.db` ha tre significati.** Media · verificata.
- Evidenza: `MatchArchiveService.java:37-39` copre ogni tipo di partita, quindi `GameLoggingServiceImpl.java:43-45,65-66` è irraggiungibile;
  `GameSessionServiceImpl.java:136-138,394-400` costruiscono comunque la vista globale (un clone a round) e la buttano; restano
  `S/api/rest/panel/GameLogsController`, `GameLogRepository`, `S/service/view/model/logging/*`. `log.db` vale «salva se Y», «log del client
  salvo N» e «righe del motore in console se N» (`WebClientLogsController.java:40`, `GameFactoryServiceImpl.java:46`).
- Conseguenza: lavoro sprecato a ogni round, un interruttore che inganna (`docs/setup.md:112-113`), endpoint di amministrazione su una tabella che nessuno scrive.
- Intervento (QI-3): togliere il percorso, tenere la tabella. Rischio: i pannelli admin dei due client li chiamano. Verifiche: SEM, CTX, CW.

**QI-R26 — Tutti i comandi STOMP del server passano da un solo lucchetto.** Media · verificata (impatto dedotto).
- Evidenza: `S/conf/ws/ActiveSessions.java:33-37` torna tenendo `gate`, rilasciato in `AuthChannelInterceptorAdapter.java:47`; sopra, servizio e controller `synchronized`.
- Conseguenza: un gestore lento (attesa di SQLite fino a 5 s, esportazione di una partita lunga) ferma comandi e connessioni di tutti mentre corrono gli orologi di 30 s.
- Intervento (QI-3, solo con una misura): lucchetto per utente. Rischio: riapre la corsa chiusa in I06. Verifiche: SEM, CTX. → domanda 4.

**QI-R27 — Un mazzo salvato con una carta uscita dal set fa fallire il caricamento di tutto l'account.** Alta · verificata alla lettura.
- Evidenza: `S/service/account/UserAccountServiceImpl.java:145-153` costruisce ogni carta senza protezione;
  `S/service/factories/CardFactoryServiceImpl.java:48-49` lancia; `S/api/ws/UserController.java:42-46` risponde «Invalid deck» a una semplice
  richiesta dell'account. L'unico caso passato fu risolto a mano con `V004`.
- Conseguenza: al prossimo cambio di set (espansioni, EC) gli account toccati restano senza profilo, mazzi e collezione finché qualcuno non scrive un'altra migrazione.
- Intervento (QI-2 il test; QI-3 restituire quei mazzi marcati non validi). Rischio: contratto di `UserGuiDeck` verso i client. Verifiche: SEM, CTX, CW (`VerifyDecks`).

**QI-R28 — La chiusura del round è scritta due volte.** Media · verificata.
- Evidenza: `GameSessionServiceImpl.java:272-295` e `:355-407` (istantanea, risoluzione, ripristino, orologi, registrazione), già diverse nei dettagli.
- Intervento (QI-3): un solo «risolvi e registra». Rischio: area protetta. Verifiche: SEM, CTX.

**QI-R29 — Lo schema degli eventi d'archivio è noto a due strati.** Bassa · verificata.
- Evidenza: «umani da INITIAL» in `MatchArchiveService.java:174-176,241-245` e `MatchEventRepository.java:80-84`; il repository costruisce
  l'OUTCOME del riavvio con un tipo del servizio e un `ObjectMapper` proprio (`:16,126-131`).
- Intervento (QI-3): un tipo «busta dell'evento» dell'archivio; il JSON deve restare identico byte per byte. Verifiche: SEM, CTX.

**QI-R30 — La registrazione per email è spenta ovunque ma resta nel codice con le sue debolezze.** Media · verificata.
- Evidenza: posta disattivata in ogni profilo (`application.yml:27-28`, `application-online.yml:17-20`); restano
  `S/service/session/AuthServiceImpl.java:26,53,65-69` (mappa non sincronizzata, `new Random()`, nessuna scadenza né limite, codice non legato
  all'indirizzo), `@CrossOrigin` sui due controller REST, `spring-boot-starter-mail` e le chiavi SMTP.
- Conseguenza: un flusso insicuro a una proprietà di distanza dall'esposizione; dipendenza e configurazione morte.
- Intervento (QI-3): togliere, oppure correggere prima di riaccendere. Rischio: pagina di registrazione di `client-web` e i suoi test. → domanda 5.

**QI-R31 — Residui Heroku; l'identità di amministratore non è configurabile in nessun profilo vivo.** Bassa · verificata.
- Evidenza: `heroku` compare solo in `server/Procfile`, `server/system.properties`, `application-heroku.yml` e nelle guardie
  `S/conf/OnlineProfile.java:15`, `S/bozza/BozzaDraft.java:121`; `http-auth.*` è definito solo lì, quindi fuori da Heroku non esiste alcun ADMIN.
- Intervento (QI-3): togliere i file e le guardie. Rischio: test che nominano il profilo. Verifiche: SEM, CTX.

**QI-R32 — Log del client: l'ora del client è la chiave, tetto fisso senza svuotamento in produzione.** Media · verificata.
- Evidenza: `S/repo/external/WebClientLogRepository.java:22-27`; `S/api/rest/panel/WebClientLogsController.java:49,53` (507 a 10.000 righe);
  svuotare richiede l'ADMIN che non c'è (QI-R31) ed è chiuso da `deploy/Caddyfile:96-100`.
- Conseguenza: dopo 10.000 righe ogni segnalazione d'errore del client è rifiutata per sempre; chiunque sovrascrive una riga.
- Intervento (QI-3, con DE): chiave surrogata e rotazione; è una migrazione. Verifiche: SEM, CTX.

**QI-R33 — Hibernate/JPA per tre letture del catalogo; entità morte; dipendenze per un'inezia.** Bassa · verificata.
- Evidenza: `server/pom.xml:50-54,61-70` (dialetto SQLite di terzi), usati solo da `S/service/catalog/SqliteCatalogSource.java:29-45` e
  `CardFactoryServiceImpl.java:75`; `S/repo/internal/StarterDeck*` (4 file) senza riferimenti; `pom.xml:99-103` commons-collections4 per una
  sola coda; `ViewExtractorServiceImpl.java:41-45` interroga il catalogo per giocatore a ogni vista. Spring Boot 2.7.18 (`pom.xml:8`) è l'ultima della linea 2.7.
- Intervento (QI-3): `JdbcTemplate` e mappa in memoria. Rischio basso. Verifiche: SEM, CTX. L'aggiornamento di Spring Boot è una decisione a parte. → domanda 6.

**QI-R34 — L'estrazione delle viste clona più volte; i computer di una FFA non hanno id garantiti distinti.** Bassa · verificata.
- Evidenza: i chiamanti passano già una copia (`GameSessionServiceImpl.java:233,335`), poi `ViewExtractorServiceImpl.java:99-100,128-129,191-192`
  (con «TODO duplicate code», `:188`). `GameFactoryServiceImpl.java:80-89` non controlla gli id dei computer (`ComPlayer_` più un numero fino a 10.000),
  a differenza di `:65-73`; la creazione del computer è scritta due volte (`PlayerFactoryServiceImpl.java:167-172` e `213-218`).
- Intervento (QI-3): proiettare dalla copia ricevuta; una sola fabbrica con la guardia. Verifiche: SEM, CTX, CW.

**QI-R35 — Documenti presentati come correnti che contraddicono il codice.** Media · verificata.
- Evidenza: `docs/data-model.md:6` «schema V001–V003» contro otto migrazioni, senza tabelle CAR ed ECO; `docs/api.md:116-124` dà
  `isAuthenticated()` dove il codice ha `hasRole('ADMIN')` (`GameLogsController.java:35`); `docs/api.md:245` «Non c'è un confronto» contro
  `S/api/ws/MoveCommandValidator.java`; `:252` «non ha dead» contro `ClientCharacterView`. Stanno in tabelle aggiornate sul posto per SB e DE-1b:
  righe correnti e righe superate non si distinguono.
- Conseguenza: chi scrive un client o una regia legge un contratto in parte falso.
- Intervento (QI-3, soli documenti): correggere le sintesi, separare le tabelle storiche. Verifiche: SEM.

Indizi storici verificati e **non più veri**: doppio accesso controllato solo in REST (ora `ActiveSessions.claim` al CONNECT); coda senza
deduplica (corretta per gli umani); JPA e JDBC sulle stesse tabelle (no); `saveLogs` senza limiti (ora 2 KB e 10.000 righe).

### Server: carriere, calendario; economia (parziale)

I primi due sono registrati per primi perché toccano regolamento e set.

**QI-R40 — Possibile scostamento da R01 2.5: una carriera «non giocabile» si può aprire e far avanzare fino alla prima partita.** Priorità da
decidere · verificata alla lettura, **non approfondita** (STOP del prompt: segnalata alla regia).
- Norma: `docs/game-rules.md:23`, ultima frase: «Una carriera che nomina un personaggio senza starter nel set, o una partita con modificatori
  di incontro che il gioco non applica ancora, non si può giocare».
- Evidenza: il solo controllo è all'avvio della partita (`S/career/CareerMatches.java:145-146`, `careers.motivo(p)`); l'unico altro uso di
  `motivo` è l'elenco (`S/career/CareerService.java:76,80`). Aprire la carriera e muoversi nei nodi non lo guardano. Oggi il solo pacchetto non
  giocabile è `principale` (`docs/api.md:166-167`); se è offerto a un account dipende dalla visibilità, non controllata qui.
- Dubbio: se «non si può giocare» riguarda la carriera intera (allora il server dovrebbe rifiutare anche l'apertura) o solo la partita
  (allora il codice è conforme e basta precisare il regolamento). Decide il proprietario.

**QI-R41 — Possibile scostamento dal Set Base: la carta dei riflessi non annulla la mossa di un avversario caduto nello stesso gruppo di velocità.**
Priorità da decidere · **dedotta** alla lettura, non eseguita, **non approfondita** (STOP del prompt: segnalata alla regia).
- Norma: `docs/sets/base.md:504` (annulla la mossa di ogni avversario giocata contro di te che deve ancora risolversi);
  `docs/game-rules.md:129` (un autore portato a terra da una mossa del suo stesso gruppo risolve comunque la propria).
- Evidenza: `S/model/cards/base/celestina/SpeedBoostedReflexes.java:31` scorre `g.getOpponents(...)`, e `S/model/game/Game.java:362-366`
  esclude da quell'elenco chi ha il personaggio a terra.
- Caso: tutti contro tutti, tre mosse nello stesso gruppo di velocità; un avversario va a terra prima che i riflessi si risolvano e la sua
  mossa contro chi li ha giocati, che per R04 si risolve comunque, non verrebbe annullata. Molto raro.

I rilievi che seguono (QI-R42…R55) vengono dal lettore dell'area, che ha letto per intero i 30 file di `S/career/**`, `S/calendar`,
`CareerController`, `V005`–`V008` e il motore TypeScript (`tools/carriere/src/gioco/**`, `formato.ts`, `valida.ts`). **Le loro citazioni non
sono state rilette da me** (la finestra d'uso era al limite): vanno rilette prima di aprire il blocco che le tratta. I due motori, Java e
TypeScript, confrontati a mano risultano oggi fedeli.

**QI-R42 — Il formato normativo dice che alcuni costrutti sono rifiutati; ogni strato li accetta.** Media.
- Evidenza: `docs/carriere/formato.md:201,327-328` («restano fuori e lo strumento li rifiuta»: `Fine: fallita`, «(fuori campo)», condizioni
  `perso` e `achievement`, operatore «o», `Torna a` senza «scelta»); accettati in `tools/carriere/src/converti.ts:23,95,155-168,409,512-523`,
  `valida.ts:68-78`, `gioco/motore.ts:105-111`, `S/career/CareerPackageReader.java:246-258`, `S/career/engine/Motore.java:84,101-110`.
  `formato.md:230` «valutata a fine nodo e a fine giro» contro i due motori che controllano a ogni mossa.
- Conseguenza: un autore può pubblicare un costrutto vietato dalla norma, eseguito da due motori senza traccia di conformità.
- Intervento (QI-3): decidere costrutto per costrutto (documentarlo o rifiutarlo). Verifiche: CAR, SEM.

**QI-R43 — `Mappa` in Java (247 righe) non ha consumatori in produzione; il suo test fissa impronte che dal repository non si rigenerano.** Media.
- Evidenza: nessun uso di `Mappa.` in `server/src/main`; il client disegna col TS (`client-web/src/career/board-model.ts:4`);
  `T/career/CareerMapTest.java:22-23` («computed once with the TS engine»), lo script stava in `%TEMP%`.
- Conseguenza: una modifica a `mappa.ts` non è vista da nulla; una a `Mappa.java` fa fallire un test che non si può ribasare.
- Intervento (QI-3): togliere `Mappa` coi suoi campi, oppure committare il generatore delle impronte. Verifiche: CAR, SEM. → domanda 9.

**QI-R44 — Una partita di carriera che non parte lascia la revisione avanzata pur rispondendo `rifiutata`.** Media.
- Evidenza: `S/career/CareerMatches.java:191-195` committa giro e riga, la compensazione `:216-223` cancella solo la riga; `docs/api.md:201`
  dice «lo stato salvato non cambia». Un messaggio inglese del servizio arriva nel `motivo` italiano.
- Intervento (QI-3): creare la partita prima del commit, o ripristinare lo stato nella compensazione. Rischio medio. Verifiche: CAR, CTX.

**QI-R45 — Una partita di carriera che non si riesce a chiudere blocca la carriera per sempre e si riprova ogni 5 secondi.** Alta.
- Evidenza: `CareerMatches.java:108-111` (giro di controllo), `:262-264` (cattura, log, riprova senza tetto); una riga aperta fa rispondere
  `in-partita` a ogni azione (`S/career/CareerService.java:109-110`); ogni giro rilegge tutti gli eventi della partita.
- Conseguenza: una riga guasta significa un account fermo per sempre e log e letture senza fine.
- Intervento (QI-2 il test; QI-3 tentativi limitati, poi chiusura con un esito di guasto visibile). Rischio medio (semantica di `V006`). Verifiche: CAR, CTX.

**QI-R46 — L'unità di lavoro delle carriere vive su un gestore di transazioni privato, dentro un repository.** Media. Tocca EC-1b.
- Evidenza: `S/career/CareerMatchRepository.java:83,87` crea il proprio `DataSourceTransactionManager`; esiste il bean
  `externalDbTransactionManager` (`S/conf/db/ExternalDbConfig.java:24`), usato da `EconomyService`; `MatchEventRepository.java:32` ne crea un terzo.
- Conseguenza: EC-1b deve scrivere i movimenti nella transazione dei fatti; funziona solo perché tutti i gestori usano la stessa sorgente dati,
  cosa che nulla dichiara né prova.
- Intervento (QI-3, da concordare con EC): un solo gestore iniettato, transazione del servizio. Verifiche: CAR, CTX, prove dell'economia.

**QI-R47 — Deriva fra Java e TypeScript: le tracce non coprono i percorsi che danno premi.** Media. → QI-2.
- Evidenza: nessun pacchetto committato ha un passo `tappa` o un campo `carta`; le tracce non contengono `tappa`, `scossa`, `suono`;
  `perso`, `achievement`, `uno` sono provati solo in Java con attesi scritti a mano (`T/career/CareerEngineTest.java:26-50`). Tre smistatori
  portano le azioni al motore (`tools/carriere/tests/riproduci.ts:19,37`, `CareerTestSupport.java:72,100`, e quello vero `CareerService.applica`
  `:148-166`, che le tracce non esercitano). Costanti copiate a mano: `FORMATO`, forma 2, `CARTE`, `TAPPE`, `al-suo-posto`. Il lettore Java
  ignora i campi sconosciuti, quello TS li rifiuta.
- Intervento (QI-2): un pacchetto di traccia con tappa, carta, perso, uno; conformità Java attraverso `applica`.

**QI-R48 — I casi speciali della carriera nei servizi generali sono per stringa del tipo, e un punto è stato dimenticato.** Media.
- Evidenza: `MatchArchiveService.java:29,38,42-45,149-153`; `PlayerFactoryServiceImpl.customSeats` (`:159-164`) tratta solo `open1vCom` benché
  l'alleato di carriera possa giocare un mazzo salvato. Inerte finché il livello è Normale.
- Conseguenza: la prima carriera a un livello più alto si comporterà in modo diverso dalla 1vCom senza che nulla lo segnali (CA-1).
- Intervento (QI-3): un tipo di partita tipizzato. Rischio medio. Verifiche: CTX, CAR.

**QI-R49 — `CareerService.esito` è un metodo pubblico, che cambia stato, usato solo dai test.** Bassa.
- Evidenza: `CareerService.java:29,117-119`; lo usano `CareerContextTest.java:202-205` e `CareerServiceTest`.
- Conseguenza: i test che lo usano saltano il vero percorso di chiusura. Intervento (QI-2/QI-3): spostarlo nel supporto dei test.

**QI-R50 — La «prova» è nel jar di produzione e il suo id è cablato.** Bassa (voluto fino a CA-1: DC12, DC16, DC17).
- Evidenza: `server/pom.xml:126-129`; `CareerService.java:35,86,184`; `S/career/CareerFacts.java:74` («ha premi» è un confronto di id).
- Intervento: a CA-1, un campo del pacchetto. Non è lavoro di QI.

**QI-R51 — «Chi gioca» è calcolato due volte in modo diverso.** Media.
- Evidenza: `S/career/CareerPlayability.java:70-73` aggiunge i valori di `sceltaFra`; `tools/carriere/src/starter.ts:11-16` no.
- Conseguenza: strumento e server possono non essere d'accordo sulla giocabilità di un pacchetto (tocca QI-R40).
- Intervento (QI-3): una definizione nel formato, provata dai due lati. Verifiche: CAR.

**QI-R52 — Nomi che ingannano nello stesso messaggio.** Bassa. Tocca EC-1b.
- Evidenza: `giro.tentativi[nodo]` conta le sconfitte (`Motore.java:526,537`) mentre `N_ATTEMPT`/`partita.tentativo` è un ordinale
  (`CareerMatchRepository.java:110-115`); `motivo` ha tre significati; `starter-piera` contro lo starter del set `starter-pino` (`tools/carriere/cast.json:33`).
- Intervento (QI-3, documenti): precisarli in `docs/api.md`; rinominare a un cambio di formato.

**QI-R53 — Membri morti e commenti con una versione di formato superata.** Bassa.
- Evidenza: `Motore.completa` (`:60`), `Nodo.uscitaScelta`, `Carriera.obbligatori`, `Pacchetto.modificatori`, `CareerFactRepository.all` (solo test);
  `S/career/model/Pacchetto.java:6` «shape 2, format 0.2»; `tools/carriere/src/formato.ts:1` «abbozzo… Fase A»; `valida.ts:1`.

**QI-R54 — L'orologio di sistema è letto direttamente.** Bassa.
- Evidenza: `Instant.now()` in `CareerFacts.java:76`, `CareerMatches.java:189,247`, mentre `EconomyService` inietta un `Clock` (`:102`).
- Conseguenza: i fatti «per giorno di Roma» non si provano al confine del giorno. → QI-2.

**QI-R55 — Economia (censimento parziale, 4 file e `V008` al commit censito; da riprendere alla chiusura di EC).** Bassa, attesa a metà blocco.
- `ensure()` gira a ogni lettura con due transazioni IMMEDIATE (`S/economy/EconomyService.java:98-108,129-152`); validità ed esito stanno nel
  privato `career.CareerOutcome`, che servirà anche alle partite non di carriera; l'id del set ha due fonti (`CareerFacts.SET`,
  `EconomyService.setOf` `:64-67`, più un CHECK in `V008:50`); `V008` crea ECO003–005 e valori di `Asset`/`OperationKind` che nessun codice usa ancora.

### Server: motore e regole

Letti per intero dal lettore dell'area `S/model/**` (bot esclusi), `S/sim/**`, `S/service/factories`, `S/service/catalog`,
`docs/domain-model.md`; a campione `base.json` e i test. **Citazioni non rilette da me**, salvo QI-R41 (sopra) e le righe di `Game.java` già
citate. Da rileggere prima dei blocchi.

**QI-R60 — Il vocabolario «playground / vivo» è rovesciato dopo SB-28.** Media.
- Evidenza: `S/model/game/Ruleset.java:30,42`: `LIVE = D50` e `playground()` è vero per la partita viva; commenti che chiamano «non vivi»
  quei rami in `Move.java:47-48,91-92`, `Player.java:33,162`, `Character.java:56,136,189`, `Status.java:37`, `Card.java:48-49`,
  `S/api/ws/MoveCommandValidator.java:51`, `application-bozza.yml:12` («1.13 (the live rules)»), e `docs/aree-protette.md:47-48,81-82`.
- Conseguenza: chi legge conclude che il codice del gioco vivo sia morto o di prova; la tabella che sceglie le verifiche chiama playground le regole vive.
- Intervento (QI-3): rinominare `playground()` e ripassare commenti e documenti; 34 punti in `main`, bot compresi. Verifiche: SEM, CTX, IDV, P0.

**QI-R61 — Il lato 1.13 di ogni ramo è irraggiungibile dalle partite vive, e i valori di difetto sono quelli vecchi.** Alta. → domanda 7.
- Evidenza: 34 usi di `playground()` in `main` (`Game.java` 11, `Character.java` 3, `Move.java` 3, bot 11, altri); LEGACY si raggiunge solo dal
  profilo `bozza` (`BozzaDraft.java:94`) e dai test; `Game.java:60` e `Character.java:37` hanno LEGACY per difetto; `S/sim/Draft.java:672` mette
  `searchShuffle` falso per difetto benché R02a lo imponga (`base.json` lo mette vero, `LiveSet` non lo asserisce).
- Conseguenza: doppia manutenzione in motore e bot; un percorso di costruzione che dimentica `setRuleset` gioca in silenzio le regole 1.13.
- Intervento (QI-3): decidere se la 1.13 sopravvive; se sì, difetto a LIVE e asserzione in `LiveSet`. Rischio: una decina di classi di test
  e il vecchio set di carte dei test dipendono da LEGACY. Verifiche: SEM, CTX, IDV, P0, FED.

**QI-R62 — «Ultimo colpo» è una meccanica superata ancora cablata in motore e bot.** Media.
- Evidenza: `S/service/catalog/LiveSet.java:33-37` la rifiuta e nessun JSON la usa; restano rami in `Card.java:52`, `Move.java:267,290`,
  `Game.java:355`, `DataCards.java:100,120,758,818`, `BotView`, `StyleSupport.java:107`, `TurnForecast.java:199-201,347`, `ViewTable.java:328,429`.
  Morti anche `Vulnerability.turnsIfNotFound` e i rami `found == null` in `Game.java:379-383`.
- Intervento (QI-3, dopo una decisione). Rischio: tocca i test di fedeltà. Verifiche: SEM, CTX, IDV, P0, FED.

**QI-R63 — Strati rovesciati e API del banco in `main` (completa QI-R08).** Media.
- Evidenza: senza chiamanti in `main` `Draft.selected()`, `fromProperty`, `parseLenient`, `derive`, `player()` (`Draft.java:640-655`),
  `DataCards.load/parse/create` (`:43-76`); `S/model/cards/CardClasses.java:4,19` importa un servizio per una costante; `Move.java:9` importa un
  tipo di vista; `PrintedEffects.java:7-8` importa due carte concrete; `GameFactoryServiceImpl.java:3` importa `bozza`.
- Intervento (QI-3): separare il caricatore dagli aiuti del banco. Rischio: circa 30 file di test usano quell'API. Verifiche: SEM, CTX, IDV, P0.

**QI-R64 — `DeckFactoryService` non ha chiamanti in produzione.** Media.
- Evidenza: in `server/src/main` compare solo nei suoi due file; 13 file di test lo iniettano; il percorso vivo è `PlayerFactoryServiceImpl.Starter` (`:249-261`).
- Conseguenza: test come `T/QuickCompleteCliTest.java:48-52` costruiscono i giocatori per una via che la partita viva non prende. → QI-2.

**QI-R65 — L'IA casuale di `ComPlayer.chooseMove` è morta nella partita viva.** Bassa.
- Evidenza: `S/model/game/ComPlayer.java:25-105`; i computer vivi sono `BotPlayer`; `new ComPlayer(` solo in `BozzaPlayerFactory.java:59` e `Draft.java:654`.

**QI-R66 — Le carte Java portano valori vestigiali; ciò che i bot credono dipende da un testo.** Media.
- Evidenza: fonte unica dei numeri è `server/src/main/resources/sets/base.json` (117 carte, 19 Java), che sovrascrive per riflessione
  (`Draft.java:775-785,944-948`); restano valori mai usati (`PointBlankBurp.java:41`, `JobWellDone.java:39`, `LethalMix.java:20-26`…);
  `WarmBlonde66.java:18,25` ha +5 mentre la carta viva è a dati con +10; `S/model/cards/PrintedEffects.java:291-307` ricava la quantità con
  un'espressione regolare sul testo mostrato (`\+(\d+) L`).
- Conseguenza: riformulare un testo cambia in silenzio ciò che i bot credono; i valori nel Java ingannano chi legge.
- Intervento (QI-3): togliere gli inizializzatori morti, leggere il parametro. Verifiche: SEM, IDV, P0, FED, `check-rules.py`.

**QI-R67 — Il catalogo pubblico dei bot è costruito tre volte.** Media. → QI-2.
- Evidenza: `PlayerFactoryServiceImpl.java:83-97` (vivo), `T/sim/PublicCatalog.java:21-37`, `T/sim/ViewTableFidelityTest.java:102-105`.
- Conseguenza: il banco può misurare un catalogo diverso da quello vivo.

**QI-R68 — Due cataloghi nel jar senza confronto all'avvio; i numeri dei mazzi in due posti.** Media.
- Evidenza: collezione e personaggi da SQLite (`SqliteCatalogSource.java:28-46`), carte da `base.json`; li confronta solo `scripts/check-rules.py`;
  regole dei mazzi in `base.json` e in `S/service/account/DeckRules.java:19`.
- Conseguenza: un disallineamento esce come errore al caricamento di un account (QI-R27), non all'avvio.
- Intervento (QI-3): asserzione in `LiveSet`, `DeckRules` derivato dal set. Verifiche: SEM, CTX.

**QI-R69 — La validazione della mossa è divisa fra filo e motore.** Media.
- Evidenza: `Move.isValidFor` (`Move.java:224-285`) non controlla esistenza, categoria ed eliminazione del bersaglio; lo fa solo
  `MoveCommandValidator.java:27-34` (non l'eliminazione); un bersaglio nullo arriva alla risoluzione come NPE (`Game.java:442-447`), salvato dal ripristino.
- Intervento (QI-3): portare i controlli nel motore. Rischio: bot e test che sottomettono in modo lasco. Verifiche: SEM, CTX, IDV, P0.

**QI-R70 — Gestione degli errori nel motore.** Media.
- Evidenza: `IllegalMoveException` serve anche per i guasti di risoluzione (`Game.java:414-434`), vedi QI-R02; `Game.java:462-463` scrive
  «This should not have happened» per un esito normale; `Game.restoreFrom` (`:125-138`) copia i campi a mano: un campo nuovo dimenticato rompe il ripristino.
- Intervento (QI-2: un test che il ripristino copra ogni campo; QI-3: eccezione distinta).

**QI-R71 — `AbstractCard.equals` per nome senza `hashCode`; ramo morto in `Status.invertViewPoint`; istanze di carta con stato.** Bassa.
- Evidenza: `S/model/cards/AbstractCard.java:138-145` con `Collectors.toSet()` in `UserAccountServiceImpl.java:125`; `Status.java:69-77` torna
  sempre ALL (oggi è la norma, `docs/game-rules.md:145`: va semplificato); `ThatsEnough.java:18` e `SpeedBoostedReflexes.java:20` non azzerano il proprio stato.

**QI-R72 — `docs/domain-model.md` afferma come verificati fatti non più veri.** Bassa.
- Evidenza: righe 52-55, 61, 73 (due soli personaggi, HEALTH 100, «Non esiste un interprete generico», rarità non rappresentata).

**Il vecchio set di carte nei test** (32 classi in `T/model/cards/{bitch,bruiser,com,junkie,mini}`) è ancora usato: 11 file di test lo importano
e 9 bozze JSON lo citano. Esistono solo per lui in `main`: il ripiego `CardClasses.byRule`/`idOf` (`CardClasses.java:25,66-72`),
`Character(int,int,int)`, il formato `sb-6a/1` di `Draft` e LEGACY. Indizi storici **non più veri**: `Status` statici condivisi, `resolveMoves`
senza ripristino, fabbriche che tornano `null`.

## Elenco per QI-2 (provvisorio)

Debolezze dei test notate in passata, senza revisione: `T/sim/BotViewTest.java:141` (legalità solo su LEGACY e 0.1);
i test di fedeltà etichettati «1.6» su file 1.7 e dipendenti da `DECKS` di un test di misura; `T/sim/LiveLevelInputsTest.java:56-65` fissa
una discrepanza nota; `MaestroThinkingTest`/`MaestroLoadTest` senza esiti «rifiutata» o «errore»; `WebSocketIdentityTest` e
`DestinationPolicyTest` solo con SEND/SUBSCRIBE ben formati (`:57` asserisce `ffa/start` per chiunque); `MatchArchiveTest.java:65-75` usa
`append` con JSON che `commit` rifiuterebbe; `RulesConformanceTest` (22 test) su LEGACY e vecchie carte; `CareerMapTest` non riproducibile;
`CareerFactsTest.java:53` legge un percorso relativo alla cartella di lavoro; `CareerConformanceTest.java:63` conta 8 casi a mano;
4 classi di misura senza asserzioni nel giro ordinario (`BotStylesMeasureTest`, `ListinoMeasureTest`, `PlaygroundMeasureTest`,
`SimulationMeasureTest`: da controllare se sono escluse); attese con `Thread.sleep` in 12 classi di contesto.

## Rilievi trasversali già verificati da me

**QI-R80 — La CI copre solo server e client di debug.** Media · verificata.
- Evidenza: `.github/workflows/verify.yml` esegue solo `scripts/build.ps1` (`All`, `Test`, `TestServerContext`), `check-rules.py` e
  `verify-match-manifests.py`; in `scripts/build.ps1:36-64` «Client» è `client-debug`. Restano fuori `client-web` (`Test`, `Build`, `Size`),
  `tools/carriere`, `tools/economia`, `tools/print-cards`, `deploy/prove`, `check-links.py`.
- Conseguenza: un push può rompere il client vero o le carriere con la CI verde. Intervento (QI-2 o ST-1): aggiungere i passi non esclusivi.

**QI-R81 — L'indice e il README di radice descrivono uno stato superato.** Bassa · verificata.
- Evidenza: `docs/README.md:37` chiama «Set Base 0.1» il link a `sets/base.md` (1.0.6); `:75` dà il piano del Set Base «In corso»;
  `:71` «C0–C4 chiuse»; `:39,70` «decisioni D1–D22» (sono D24). `README.md` (tabella delle cartelle) non nomina `deploy/`, `prototipi/`,
  `tools/carriere`, `tools/economia`, `tools/set-catalog`, e l'avvio rapido porta al solo client di debug. `docs/aree-protette.md:15` chiama
  «non classificate» `tools/` e `prototipi/`, che più sotto hanno righe proprie.
- Intervento (QI-3, soli documenti). Verifiche: SEM.

**QI-R82 — `client-debug` è fermo a Node 12 e Angular 11 con residui Heroku.** Bassa · verificata sul manifesto (codice non letto).
- Evidenza: `client-debug/package.json` (`engines` Node 12.22.12, `protractor`, `tslint`, `codelyzer`, `net`, `express`,
  `start:heroku`), `client-debug/Procfile`, `client-debug/server.js`. → domanda 8.

## Domande

1. **QI-R40 (regolamento, R01 2.5).** «Una carriera che nomina un personaggio senza starter nel set, o una partita con modificatori di
   incontro che il gioco non applica ancora, non si può giocare»: (a) riguarda la **carriera intera**, e allora il server deve rifiutare anche
   l'apertura e l'avanzamento, non solo l'avvio della partita; oppure (b) riguarda la **sola partita**, e allora il codice è conforme e conviene
   precisare la frase del regolamento. Quale lettura vale?
2. **QI-R41 (Set Base, carta dei riflessi).** La verifica (un test o uno scenario che gira) spetta a un blocco a parte dell'area Set Base, non
   a QI-1. Si apre quel blocco?

Le altre domande (profilo `bozza`, regole 1.13, nome dell'«identità viva», test storici del banco, registrazione per email, Spring Boot 2.7,
client di debug, `Mappa` Java) saranno scritte e numerate col piano di QI-2 e QI-3: i rimandi «→ domanda n» nei rilievi sono provvisori.

## Cosa resta (sessione interrotta dal limite d'uso delle 5 ore)

Non letti: `client-web` (C0–C5 e carriere), gli strumenti di verifica di `client-web`, il codice di `client-debug`, `scripts/`, `tools/`
(carriere fuori dal motore, economia, stampa, catalogo del set), `deploy/`, il resto dei documenti contro il codice, `prototipi/`, `client-c0/`.
Non scritti: tabella di copertura completa, piano di QI-2 e QI-3, domande definitive. Non riletti da me: QI-R42…R55 e QI-R60…R72.
