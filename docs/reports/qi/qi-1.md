# QI-1 — Ricognizione della qualità della codebase

**Esito: in corso.** Ricognizione senza correzioni ([D24](../../product-roadmap.md#decisioni-del-proprietario)): questo rapporto è la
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
| Server: motore e regole | letto, rilievi da scrivere (QI-R41 già registrato) |
| Server: bot e simulazioni | **fatto** (QI-R01…R12) |
| Server: partita viva, API, configurazione, persistenza, account, archivio | **fatto** (QI-R20…R35) |
| Server: carriere, calendario; economia (parziale) | letto, rilievi da scrivere (QI-R40 già registrato) |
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

Gli altri rilievi dell'area seguono; questo è registrato per primo perché tocca il regolamento.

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
