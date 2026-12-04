# QI-1 — Ricognizione della qualità della codebase

**Esito: completato.** Censite tutte le aree del prompt (economia e deploy in parte, come chiesto); 18 domande in fondo, le prime due
su possibili scostamenti da regolamento e Set Base. Ricognizione senza correzioni ([D24](../../product-roadmap.md#decisioni-del-proprietario)):
questo rapporto è la proposta, nulla è stato corretto. Il solo percorso scritto è `docs/reports/qi/**`.

- **HEAD censito:** `0f45383115f8f7086c12956ac7e02a9db0ae9780` (main, 4 dicembre 2026). Tutti i `percorso:riga` del rapporto valgono
  su questo commit. Le aree lette dopo la ripresa (client, strumenti, script, deploy, documenti) sono state lette su `b1e72207`: fra i due
  commit il solo codice cambiato è `client-web/tools/career-ending.mjs`, citato qui con le righe del secondo.
- **Mezzi:** sola lettura (`git`, ricerca, lettura dei file, `scripts/check-links.py`). Nessun Maven, nessuna build, nessun server,
  nessuna Playwright: ciò che richiederebbe di eseguire qualcosa è dichiarato in «[Non verificato](#non-verificato)».
  I lettori di area erano agenti in sola lettura; le loro citazioni sono state ricontrollate come detto sotto.
- **Identificativi:** i rilievi si chiamano `QI-Rnn` per non confonderli con le tappe QI-1, QI-2 e QI-3.

## Stato del lavoro e copertura

Lavoro **chiuso**: non resta nulla da riprendere. Il dettaglio di ciò che è stato letto è in testa a ogni sezione dei rilievi.

| Area | Copertura | Limiti | Rilievi |
|---|---|---|---|
| Server: motore e regole | `S/model/**`, `S/sim/**`, fabbriche, catalogo: per intero | `base.json` e test a campione | QI-R41, R60…R72 |
| Server: bot e simulazioni | 21 file dei bot, `bozza`, profili: per intero | `T/sim` a campione (intestazioni, riferimenti) | QI-R01…R12 |
| Server: partita viva, API, configurazione, persistenza, account, archivio | per intero, con `V001`–`V004` e `pom.xml` | — | QI-R20…R35 |
| Server: carriere, calendario | 30 file di `S/career/**`, `V005`–`V007`: per intero | — | QI-R40, R42…R54 |
| Economia (**parziale**) | 4 file e `V008` al commit censito; `tools/economia` solo struttura | area aperta da EC: da riprendere alla sua chiusura | QI-R55, R163 |
| `client-web` (C0–C5) | `src` fuori da `career`: per intero | `style.css` e README a campione | QI-R90…R98 |
| `client-web` carriere, `tools/carriere` | `src/career` e gran parte dello strumento: per intero | `converti.ts`, `grafo.ts`, test a campione; `mappa.ts` non letto | QI-R100…R105 |
| Strumenti di verifica di `client-web` | `run.ps1`, orchestratore, aiuti condivisi: per intero | gli altri strumenti e le sonde a campione; corpi dei test non letti | QI-R120…R130 |
| `client-debug` | manifesto, servizi, `app.component`: per intero | componenti a campione; HTML e CSS non letti | QI-R82, R141, R147 |
| `scripts/`, CI | per intero | corpi di nove `cli-*-test.cjs` a campione | QI-R80, R140…R147 |
| `deploy/` (**parziale**) | script, compose, Caddyfile, Dockerfile: per intero, solo aspetti indipendenti dall'host | `prova.py` solo la testa; scelte di DE non giudicate | QI-R145 |
| `tools/` (stampa, catalogo del set) | per intero | `symbols_pdf.py`, `test_generator.py` a campione | QI-R160…R167 |
| Documentazione contro il codice | sette documenti per intero, una trentina di affermazioni confrontate | quattro documenti storici a campione; i piani dei filoni non confrontati | QI-R35, R72, R81, R93, R162 |
| `prototipi/`, `client-c0/` | configurazione, dipendenze, riferimenti dal resto del repository | sorgenti a campione | QI-R100, R170 |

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
  serve una decisione). Rischio: nullo per il nome. Verifiche: SEM; per la nuova base una misura esclusiva. → domanda 3.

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

**QI-R07 — Il profilo `bozza` costa codice vivo ed è rimasto indietro.** Media · verificata. → domanda 4.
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

**QI-R12 — Test e risorse superati nel banco.** Bassa · verificata col conteggio dei riferimenti. → domanda 6.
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
- Intervento (QI-3, solo con una misura): lucchetto per utente. Rischio: riapre la corsa chiusa in I06. Verifiche: SEM, CTX. → domanda 7.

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
- Intervento (QI-3): togliere, oppure correggere prima di riaccendere. Rischio: pagina di registrazione di `client-web` e i suoi test. → domanda 8.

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
- Intervento (QI-3): `JdbcTemplate` e mappa in memoria. Rischio basso. Verifiche: SEM, CTX. L'aggiornamento di Spring Boot è una decisione a parte. → domanda 9.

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
`CareerController`, `V005`–`V008` e il motore TypeScript (`tools/carriere/src/gioco/**`, `formato.ts`, `valida.ts`). Delle loro citazioni ho riletto **un campione** (QI-R44, R45, R46, R51 e le righe del formato: reggono); le altre vanno rilette aprendo il blocco che le tratta. I due motori, Java e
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
- Intervento (QI-3): togliere `Mappa` coi suoi campi, oppure committare il generatore delle impronte. Verifiche: CAR, SEM. → domanda 11.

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
`docs/domain-model.md`; a campione `base.json` e i test. Citazioni rilette **a campione** (QI-R41, R60, R61, R62, R66, R69, R70, R71: reggono); le altre vanno rilette aprendo i blocchi.

**QI-R60 — Il vocabolario «playground / vivo» è rovesciato dopo SB-28.** Media.
- Evidenza: `S/model/game/Ruleset.java:30,42`: `LIVE = D50` e `playground()` è vero per la partita viva; commenti che chiamano «non vivi»
  quei rami in `Move.java:47-48,91-92`, `Player.java:33,162`, `Character.java:56,136,189`, `Status.java:37`, `Card.java:48-49`,
  `S/api/ws/MoveCommandValidator.java:51`, `application-bozza.yml:12` («1.13 (the live rules)»), e `docs/aree-protette.md:47-48,81-82`.
- Conseguenza: chi legge conclude che il codice del gioco vivo sia morto o di prova; la tabella che sceglie le verifiche chiama playground le regole vive.
- Intervento (QI-3): rinominare `playground()` e ripassare commenti e documenti; 35 punti in `main`, bot compresi. Verifiche: SEM, CTX, IDV, P0.

**QI-R61 — Il lato 1.13 di ogni ramo è irraggiungibile dalle partite vive, e i valori di difetto sono quelli vecchi.** Alta. → domanda 5.
- Evidenza: 35 usi di `playground()` in `main` (`Game.java` 11, `Character.java` 3, `Move.java` 3, bot 11, altri); LEGACY si raggiunge solo dal
  profilo `bozza` (`BozzaDraft.java:94`) e dai test; `Game.java:60` e `S/model/Character.java:37` hanno LEGACY per difetto; `S/sim/Draft.java:672` mette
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

### `client-web`: nucleo (C0–C5)

Letti per intero dal lettore dell'area tutti i `.ts`/`.tsx` di `client-web/src` fuori da `career/`, `package.json`, `vite.config.ts`,
`tsconfig.json`, `index.html`; **a campione** `style.css`, `client-web/README.md`, `docs/architecture.md`; di `symbols.ts` le righe lunghe
dei dati di forma solo in parte. Confrontati `contracts.ts` e le stringhe di rifiuto con i DTO di `S/service/view` e con
`MoveCommandValidator`/`Move`: **combaciano**. Dipendenze di `package.json` tutte usate e fissate; ogni file di `public/` è citato.

**QI-R90 — Una mossa inviata e rimasta senza risposta lascia il giocatore fermo su «Invio in corso».** Alta · **dedotta** (codice verificato, guasto del server non riprodotto).
- Evidenza: `client-web/src/session.ts:285-292` invia senza alcun timer; `src/model.ts:55` mette `phase='sending'`, da cui si esce solo con
  un rifiuto (`:59`), una vista o un turno nuovo. Il server risponde solo a `IllegalMoveException` (`S/api/ws/GameController.java:57-61`):
  ogni altro errore non produce nulla (vedi QI-R70), e dopo l'invio il client non rilegge la vista.
- Conseguenza: contro il computer (nessun orologio) il tavolo resta bloccato fino a ricaricare; fra persone scade l'orologio dei 30 secondi.
- Intervento (QI-2 il test del modello; QI-3 un tempo d'attesa dopo l'invio che rilegge la vista, senza reinvio automatico). Rischio basso.
  Verifiche: CW (`Verify`, `VerifyLifecycle`).

**QI-R91 — Niente battito STOMP e niente riconnessione: una connessione mezza morta non si vede.** Alta · **dedotta**.
- Evidenza: `client-web/src/net/stomp.ts:21` (`reconnectDelay: 0, heartbeatIncoming: 0, heartbeatOutgoing: 0`); nessuna impostazione di battito
  in `S/conf` (`grep heartbeat` vuoto).
- Conseguenza: su telefono (sospensione, cambio di rete) la chiusura può non arrivare mai; «Linea caduta» non compare prima che scada la
  finestra di rientro di R06 e il giocatore abbandona senza saperlo. Pesa quando il servizio sarà esposto (DE).
- Intervento (QI-3, con DE): battito in ingresso sul client e battito del server. Rischio medio: tocca il trasporto, area protetta.
  Verifiche: SEM, CTX, CW (`VerifyLifecycle`, `VerifyModes`).

**QI-R92 — Il server di sviluppo di Vite probabilmente non può leggere `docs/sets/base.md`.** Media · **dedotta**, non eseguita.
- Evidenza: `client-web/vite.config.ts:86` ammette solo `../docs/game-rules.md` e `../docs/rules-catalog.json`; `src/public.tsx:3` importa
  `../../docs/sets/base.md?raw`, aggiunto dopo senza toccare la configurazione.
- Conseguenza: `run.ps1 -Task Dev` potrebbe non caricare l'applicazione; `Build` e `Serve` non ne risentono (per questo nessuna verifica lo vede).
- Intervento (QI-3): aggiungere il percorso. Rischio nullo. Verifiche: CW, più un avvio di `Dev`.

**QI-R93 — `client-web/README.md` descrive comportamenti che il codice non ha più.** Media · verificata dal lettore.
- Evidenza: `README.md:292-297` (editor dei mazzi: legate fino a cinque, «Svuota», «nessun limite di copie, nessun 20+2») contro
  `src/deck.ts:154,275-297` (R02: 20 regolari, due copie, due legate diverse); `:285` (priorità nel catalogo) contro `src/collection.tsx:20`;
  `:353-355` (riga di riepilogo dopo ogni turno) tolta in C4-10 (`src/table.tsx:136-138`).
- Intervento (QI-3, documenti). Verifiche: SEM.

**QI-R94 — La soglia «compatto» e la geometria della cornice sono scritte due volte, e non coincidono.** Media · evidenza verificata, effetto dedotto.
- Evidenza: `h<550` in `src/readability.ts:241,378` e `src/scene.ts:498,549,700`; `@media(max-height:550px)`, inclusivo, in 13 regole di
  `src/style.css` (`:416,759,976`…). `shellBoxes` (`readability.ts:207-208`) riserva 230 px al suggerimento, il CSS lo lascia crescere fino a
  `min(380px,30vw)` (`style.css:187`).
- Conseguenza: a 550 px esatti la cornice è compatta e il tavolo no; un suggerimento lungo esce dal riquadro che il layout gli riserva.
- Intervento (QI-3): una costante sola, col CSS controllato da un test. Rischio basso. Verifiche: CW (`VerifyLayout`).

**QI-R95 — Numeri del regolamento e tabelle delle risorse copiati in più punti del client.** Media · verificata dal lettore.
- Evidenza: i 30 secondi in `session.ts:106,334` e `lifecycle.ts:6-7`; i cinque posti in `session.ts:20` e come letterali in `hub.tsx:13,39,93`;
  i numeri di R02 in `deck.ts:154`. Ordine e nomi delle risorse in `readability.ts:7,9,94`, `resolution.ts:82,202`, `scene.ts:64,271`.
  Tre predicati «regolare» con due significati (`model.ts:7`, `deck.ts:162`, `table.tsx:118`); due `hitAt` diversi (`resolution.ts:699`, `readability.ts:757`).
- Conseguenza: un cambio di regola chiede ritocchi che `check-rules.py` non vede. Intervento (QI-3): una costante per regola, un modulo delle risorse.

**QI-R96 — Le carriere modificano la classe `Session` dall'interno di `session.ts`.** Media · verificata.
- Evidenza: `client-web/src/session.ts:370-393` riscrive `Session.prototype` (anche `leave`) sotto `__BM_CAREERS__`; `link` e `attach` sono
  stati resi pubblici per questo (`:55-56,248`).
- Conseguenza: il comportamento della sessione dipende da un interruttore di build in un blocco in fondo al file.
- Intervento (QI-3, dopo CA): un aggancio esplicito. Rischio medio. Verifiche: CW, CAR (`VerifyCareers`).

**QI-R97 — Ganci di prova e strumenti di debug nel pacchetto di produzione.** Bassa · verificata. → domanda 14.
- Evidenza: `window.__bm` con lo stato intero (`src/table.tsx:71`), `__bmReports` (`main.tsx:28`), `__bmSafe` (`safe.ts:9`), i globali audio
  (`sound.ts:373,390`); «Log JSON» e «Simula disconnessione» offerti al giocatore (`table.tsx:193`).
- Conseguenza: solo dati propri, ma un giocatore può staccarsi per errore. Gli strumenti di verifica dipendono dai ganci.

**QI-R98 — Residui e minori.** Bassa · verificati con `grep` dal lettore.
- Esportazioni morte: `scene.ts:59` `SEATS`, `resolution.ts:686` `decisiveMove`, `art.ts:9` `setAtlas`, `sound.ts:5` `SOUND_FILES`,
  `scene.ts:677` `cue`, `deck.ts:198` `clearBound` (solo test); `readability.ts:418-423` `confirmBox` riserva un'area dove da C4-2 non si disegna nulla.
- `JSON.parse` senza protezione nei gestori STOMP (`session.ts:126,129,130,203,257`).
- Vettori di statistiche della scena senza tetto (`scene.ts:78-96`: `inputMs`, `sequencePlans`, `schedule`, `closeUps`, `impacts`, `darks`).
- Testi di stato «0.1» forse irraggiungibili (`readability.ts:81-92,104`): dipende da QI-R61.
- `docs/architecture.md:1` e `docs/technical-debt.md:1` dicono ancora che il client corrente è `client-debug/`.

Nessuno scostamento dalle regole trovato nel client. Una nota: `model.ts:7` rifiuta un oggetto come scarto di una carta legata, che R02
non vieta; un oggetto pescato va però subito in tavola, quindi il caso non si presenta.

### `client-web`: carriere, `tools/carriere`, `prototipi/carriere`

Letti per intero i 28 `.ts`/`.tsx` di `client-web/src/career` (i due CSS a campione) e, di `tools/carriere`, `run.ps1`, `package.json`,
`carriere.json`, `strumenti/*`, `src/{formato,valida,nomi,pacchetto,pacchetti,serbatoio,starter}.ts`; **a campione** `grafo.ts`, `converti.ts`,
`gioco/motore.ts` (già letto col server), i test dello strumento; **non letto** `gioco/mappa.ts`. Del prototipo: configurazione, strumenti,
import e costanti dei file portati.

**QI-R100 — La storia della carriera pubblicata e i font del client stanno nella cartella che i documenti chiamano «usa e getta».** Media · verificata.
- Evidenza: `tools/carriere/carriere.json:3` prende `prova` da `prototipi/carriere/storie/prova.md`; il percorso entra nel campo `fonte` del
  pacchetto, quindi nell'impronta, e `client-web/tests/career-bundle.test.ts:34` lo asserisce. `client-web/tools/career-assets.mjs:156` e
  `career-assets/inventory.json` prendono i font da `prototipi/carriere/font`. `docs/aree-protette.md:121` dice «Il prototipo non è parte del prodotto».
- Conseguenza: chi toglie o sposta il prototipo rompe pacchetto, impronta del server, asset del client e test dello strumento.
- Intervento (QI-3, da concordare con CA): spostare `prova.md` e i font; chiede nuova versione di `prova`, pacchetti rigenerati, jar rifatto.
  Rischio medio. Verifiche: CAR, CW, SEM. → domanda 12.

**QI-R101 — Gran parte del TypeScript dello strumento non è mai controllata nei tipi, e `run.ps1` dice il contrario.** Media · inclusioni verificate, effetto dedotto.
- Evidenza: `tools/carriere/run.ps1:2` («le sue tipizzazioni le controlla `tsc` del prototipo, che lo importa»); `prototipi/carriere/tsconfig.json`
  include solo `src`, che importa `formato`, `motore`, `mappa`, `modificatori`, `valida`; non esiste `tools/carriere/tsconfig.json`.
  `converti.ts`, `grafo.ts`, `pacchetto.ts`, `pacchetti.ts`, `serbatoio.ts`, `starter.ts`, `strumenti/*` e i test girano con la sola rimozione dei tipi.
- Conseguenza: una deriva di tipo in `Pacchetto` passa inosservata; togliere il prototipo toglie uno dei due controllori del motore condiviso.
- Intervento (QI-2): un `tsconfig.json` e un task `tsc --noEmit` nello strumento. Rischio: può far emergere errori latenti. Verifiche: CAR.

**QI-R102 — La regola dell'id di carriera è diversa fra strumento, client e server.** Media, latente · espressioni verificate, effetto dedotto.
- Evidenza: `tools/carriere/src/valida.ts:7` e `client-web/src/career/route.ts:5` ammettono `-` e `_`;
  `S/conf/ws/DestinationPolicy.java:16` solo `-`.
- Conseguenza: una carriera con `_` nell'id passa lo strumento, viene impacchettata e instradata, e ogni suo comando è rifiutato dal server.
  Gli id di oggi (`tutorial`, `prova`, `principale`) non ne hanno. Intervento (QI-2 il test; QI-3 una regola sola). Verifiche: CAR, CTX.

**QI-R103 — Costanti dell'involucro e elenco dei pacchetti scritti più volte.** Media · verificata dal lettore.
- Evidenza: forma 2 in `tools/carriere/src/pacchetto.ts:9`, `client-web/src/career/package-reader.ts:15,26`, `S/career/CareerPackageReader.java:34`;
  `FORMATO` in `formato.ts:6` e `CareerPackageReader.java:35`; `CARTE`/`TAPPE` in `formato.ts:9,16` e `CareerPackageReader.java:39,41`
  (vedi QI-R47). I pacchetti distribuiti sono elencati in `client-web/src/career/builtin.ts:3,6` e in `packages.ts:3,10`.
- Conseguenza: aggiungere `tutorial` al client chiede due elenchi; se si aggiorna solo `builtin.ts` il pacchetto esce senza il controllo di build.
- Intervento (QI-3): `FORMA_PACCHETTO` in `formato.ts`; un elenco solo di id. Verifiche: CAR, CW.

**QI-R104 — L'achievement della bacheca e il caso speciale di «prova» sono cablati in tre punti del client.** Media · verificata.
- Evidenza: `client-web/src/career/screens.tsx:12` (id, titolo, descrizione di `al-suo-posto`), `:143` (conteggio `+ Number(career.id === 'prova')`),
  `:221` (premio solo se `id === 'prova'`); `board-motion.ts:142` `LETTER_REWARD`, copia morta; lato server `S/career/CareerService.java:37` (QI-R50).
- Intervento: a CA-1, col campo del pacchetto di QI-R50. Non è lavoro di QI, salvo togliere la copia morta.

**QI-R105 — Minori.** Bassa · verificati dal lettore (l'ultima voce da me).
- `client-web/src/career/screens.tsx:178`: la riapertura dopo la partita è tentata una volta e l'errore è ingoiato (`.then(show, () => {})`);
  se l'esito spinto si è perso il pannello resta su «Partita in corso».
- Morti: `board-motion.ts:333` `forgetMemory`; `prototipi/carriere/segnaposto/{beppe,celestina,duccio,sergio}.webp`;
  `tools/carriere/cast.json:81` dà a `grappino` un ritratto che esiste solo nel prototipo.
- Commenti superati: `tools/carriere/tests/converti.test.ts:2`, `src/formato.ts:95`, `src/valida.ts:1` («il JSON Schema arriva in CA-0»: non esiste).
- `tools/carriere/src/pacchetti.ts:28-36` impacchetta senza il controllo del grafo, che fa solo `strumenti/controlla.ts:28`: `-Task Package`
  può scrivere il pacchetto di una storia col grafo rotto (`Check` poi fallisce).
- Le tracce di conformità confrontano una `schermata` ridotta (`tools/carriere/tests/conformita.test.ts:39`), non i campi di `vista` che il
  client legge: i due motori (QI-R47) possono divergere lì senza che nulla lo veda. → QI-2.
- Il client non manda mai `mazzo` in «gioca» e mostra fisso «Mazzo: Starter del personaggio» (`screens.tsx:77`), mentre R01 2.5 e `docs/api.md`
  ammettono un mazzo salvato per l'alleato: opzione mancante, non scostamento.

**Prototipo e client: le copie.** `client-web/src/career` è un porto di `prototipi/carriere/src` (fermo a `e1c48bde`, 30 novembre): `bacheca.ts` →
`board-model.ts`, `movimentiBacheca.ts` → `board-motion.ts`, `ui/maglia.ts` → `mesh.ts`, `animazione.ts` → `motion.ts`, `ui/testo.ts` → `text.ts`,
`ui/Ritratto.tsx` e `Gioco.tsx` → `portrait.tsx` e `scene.tsx` (riscritti), `ui/Bacheca.tsx` e `disegno.tsx` → `board*.tsx`,
`strumenti/banco.mjs` → `client-web/tools/career-bench.mjs`. Le costanti a campione coincidono; il client è andato avanti (G6, G7, F6), il prototipo
simula ancora la partita in locale e non rappresenta più il prodotto.

### `client-web`: strumenti di verifica e test

Letti per intero `client-web/run.ps1`, `package.json`, `docs/verifiche-client.md`, le parti di `client-web/README.md` sulle verifiche,
`verify.mjs`, `verify-all*.mjs`, `verify-processes.mjs`, `controls-checks.mjs`, `heap-probe.mjs`, `space-probe.mjs`, le due sonde audio,
`compare-runs.mjs`, `size.mjs`, `image-size.mjs`, `atlas.mjs`, `career-ending.mjs` (a HEAD: l'albero era pulito), tre test; **a campione**
(testa, avvio del server, uscite, verdetto, filtro degli scenari) tutti gli altri strumenti e le sonde in `tests/*.mjs`; **non letti** i
corpi della maggior parte dei `*.test.ts` e le fixture JSON. Le credenziali negli strumenti sono gli account di sviluppo seminati.

**QI-R120 — `Verify` può uscire verde senza aver esercitato ciò che dichiara di coprire.** Alta · verificata.
- Evidenza: `client-web/tools/verify.mjs:190` gioca fino a 8 partite finché non ha visto scarto legato, bersaglio oggetto, effetto periodico,
  trascinamento, tocco e due personaggi (`want`), ma `:221` scrive `want` nell'evidenza e `:222` asserisce soltanto
  `c2a.turnsChecked>0 && c2a.hover?.raised`. Le mosse sono casuali senza seme.
- Conseguenza: con una pesca sfortunata la verifica di base del client è verde senza aver provato scarto legato, oggetti o effetti periodici.
- Intervento (QI-2): asserire ogni voce di `want` dopo il ciclo, oppure uscire «non conclusiva» (3). Rischio: qualche rosso in più
  finché le partite non sono guidate. Verifiche: STR (`Verify` su base e su nuovo).

**QI-R121 — `VerifyLayout` spegne tutti i suoi controlli se la cartella d'uscita contiene «before».** Alta · verificata.
- Evidenza: `client-web/tools/verify-layout.mjs:41` (`const old=out.includes('before')`); sette controlli sono sotto `!old`.
- Conseguenza: il confronto base contro nuovo chiesto da `docs/aree-protette.md:114` porta naturalmente a una cartella «…before»: quella
  corsa è verde con zero problemi qualunque cosa mostri, e nessuna riga lo dice.
- Intervento (QI-2): una variabile esplicita «solo misura», stampata nel verdetto. Rischio basso. Verifiche: STR.

**QI-R122 — Un nome di scenario sbagliato in `BM_SCENARIOS` dà una corsa verde sul nulla.** Alta · verificata.
- Evidenza: `const run=name=>!only||only.includes(name)` in `verify-ffa.mjs:257`, `verify-layout.mjs:224`, `verify-aim.mjs:363`,
  `verify-resolution.mjs:516`; i nomi non sono mai confrontati con quelli esistenti (li estrae già `verify-all-parallel.mjs:22`).
- Conseguenza: è la trappola «0 su 0 verde» che `docs/verifiche-client.md` nomina, ancora aperta nelle corse singole.
- Intervento (QI-2): rifiutare i nomi sconosciuti e pretendere almeno uno scenario eseguito. Rischio basso. Verifiche: STR.

**QI-R123 — `discard-checks` porta una copia superata della regola di pagabilità.** Media · codice verificato, effetto dedotto.
- Evidenza: `client-web/tools/discard-checks.mjs:17` usa `>=` per ogni risorsa; `client-web/src/readability.ts:17` applica R03 2.0
  (la Salute dev'essere strettamente maggiore del costo), come `tools/verify.mjs:69`.
- Conseguenza: con Salute uguale al costo `VerifyLayout` aspetta una carta piena dove il client la mostra attenuata: rosso falso, raro.
- Intervento (QI-2): importare la regola da `src/readability.ts`. Verifiche: STR.

**QI-R124 — `heap-probe`: uscita 0 con metà misura, e la soglia dei turni non è quella della tabella.** Media · verificata.
- Evidenza: `client-web/tools/heap-probe.mjs:88` esce 0 se un giocatore è OK e l'altro non conclusivo; `:20` ha per difetto 10 turni,
  mentre `docs/aree-protette.md:115` chiede «almeno 15 turni».
- Intervento (QI-2): 3 se non sono OK entrambi; allineare numero e tabella. Verifiche: STR.

**QI-R125 — Gli strumenti lanciati da soli scrivono per difetto dentro le evidenze storiche tracciate.** Media · verificata a campione.
- Evidenza: `BM_OUT` per difetto punta a `docs/reports/…` in `verify.mjs:13`, `verify-modes.mjs:11`, `verify-lifecycle.mjs:17`,
  `verify-ffa.mjs:18`, `verify-decks.mjs:22` e altri sei; `run.ps1` non lo imposta. `heap-probe.mjs:66` scrive una copia modificata di sé in `tools/`.
- Conseguenza: la corsa di blocco prescritta dalla tabella sovrascrive evidenze di fasi chiuse e sporca l'albero (e `VerifyAll` rifiuta l'albero sporco).
- Intervento (QI-2): difetto in `%TEMP%`, come fanno già gli strumenti recenti.

**QI-R126 — `VerifyCareers` è descritta «senza server di gioco» ma avvia il jar vero sulla 8080; solo `VerifyAll` ha un lucchetto di macchina.** Media · verificata (collisioni dedotte).
- Evidenza: `client-web/run.ps1:55` e il README dicono «no game server»; `tests/career-verify.mjs:916` chiama sempre la metà col server
  salvo `BM_CAREER_SERVER=0` (che la salta e resta verde); `tests/career-verify-server.mjs:19` fissa 8080. Il lucchetto è solo in
  `tools/verify-all.mjs:80-98`; otto strumenti fissano 8080 ignorando `BM_SERVER_PORT`.
- Conseguenza: chi organizza le corse esclusive fra sessioni legge una promessa falsa; una corsa singola può girare durante un `VerifyAll` parallelo e falsarne le misure.
- Intervento (QI-2): correggere i due testi, onorare `BM_SERVER_PORT`, lucchetto comune, salto dichiarato nel verdetto.

**QI-R127 — Avvio del server, accesso e gioco sono copiati in una ventina di strumenti.** Media · verificata a campione.
- Evidenza: lo stesso `spawn(java, ['-jar', …, '--app.dev.seed-accounts=true'])` con l'attesa su `sign-in/validate` in 19 file;
  `stompFrames` in 6 strumenti e in `tests/career-verify-server.mjs:47`; il gestore del dialogo di conferma in 8; `playOut` copiato in
  `career-ending.mjs:28`. Il commit `af4817d8` (SB-30a) ha dovuto ritoccare 11 strumenti per un pulsante dell'atrio.
- Intervento (QI-3, dopo QI-2): una libreria `tools/lib` per server e tavolo. Rischio medio: `docs/aree-protette.md` chiede base e nuovo
  per ogni verificatore toccato, cioè molte corse esclusive. Verifiche: STR per ciascuno.

**QI-R128 — `run.ps1 -Task Test -Careers` ignora `-Careers` in silenzio.** Media · verificata.
- Evidenza: `client-web/run.ps1:10` imposta `BM_CAREERS` solo per `Build`, `Serve`, `VerifyCareers`, `CareerBench`; `docs/aree-protette.md:113`
  chiede `Test` con e senza l'interruttore.
- Conseguenza: la metà «accesa» dei test non gira con il comando ovvio. Intervento (QI-2): aggiungere `Test` o rifiutare l'opzione.

**QI-R129 — Script di una volta, col nome di fasi chiuse, ancora in `tools/`.** Bassa · verificata con `git grep`.
- Evidenza: `c4-12-captures.mjs` e `sb31-f3-captures.mjs` sono citati solo da `docs/reports/`; `sb30a-hub.mjs`, `sb30b-hub.mjs`,
  `sb31-f4-captures.mjs`, `draw-probe.mjs`, `guide-captures.mjs`, `space-probe.mjs` solo da piani chiusi o proposte di design.
  `career-ending.mjs` è citato solo da `docs/ca-plan.md` e non ha un task in `run.ps1`.
- Conseguenza: ognuno costa i ritocchi di QI-R127. Intervento (QI-3): toglierli (restano nella storia) o spostarli in una cartella d'archivio. → domanda 13.

**QI-R130 — Minori.** Bassa · verificati dal lettore.
- `docs/verifiche-client.md:38` dà 32 MiB di tetto alle texture, `tools/size.mjs:14` ne usa 48 (D197).
- `tools/verify-audio-probe.mjs:19` fissa l'origine 4320: su un'altra porta la sonda fallisce.
- Sonde Playwright e pilota delle carriere stanno in `client-web/tests/` accanto ai test unitari, gli strumenti gemelli in `tools/`.

### `client-debug`, `scripts/`, CI, `deploy/` (parziale)

Letti per intero dal lettore dell'area: di `scripts/` tutto salvo i corpi di nove `cli-*-test.cjs` (a campione, con l'indice delle funzioni);
`.github/workflows/verify.yml`; di `deploy/` tutto salvo `prove/prova.py` (solo la testa) e `README.md` (solo ricerche); di `client-debug`
manifesto, `server.js`, `Procfile`, servizi e `app.component`; **a campione** `debug-client.component.ts`, accesso, tre spec; **non letti** HTML
e CSS dei componenti, registrazione, editor dei mazzi, collezione. Nessun segreto: solo le password di sviluppo documentate e i segnaposto di `.env.example`.

**QI-R140 — Il controllo dei manifesti delle partite può passare su evidenze vecchie.** Alta · verificata.
- Evidenza: `scripts/verify-match-manifests.py:87-89` confronta le impronte di regole e catalogo, ma di `codeSha256` controlla solo la lunghezza;
  le evidenze in `.build-logs` sono sovrascritte solo quando uno scenario riesce (`T/../ArchiveLifecycleCliTest.java:102`, dopo le asserzioni).
- Conseguenza: dopo un `TestServerContext` fallito o parziale, o dopo un cambio di codice senza quella corsa, il controllo (parte di `CTX`)
  resta verde sulle evidenze di una build precedente.
- Intervento (QI-2): confrontare `codeSha256` col jar corrente, oppure svuotare le evidenze all'inizio di `TestServerContext`. Rischio basso.
  Verifiche: SEM, CTX.

**QI-R141 — `client-debug` regge la CLI e le prove di contesto: non si può togliere né aggiornare senza prima staccarle.** Media (alta il giorno in cui lo si tocca) · verificata. → domanda 10.
- Evidenza: `scripts/bm-cli.cjs:4` carica `sockjs-client` e `stompjs` da `client-debug/node_modules`, installati solo da `build.ps1 -Task Install`
  (`scripts/build.ps1:36-41`); una decina di test Java di contesto fissano `.tools/node-v12.22.12-win-x64/node.exe`; i test unitari della CLI
  stanno in `client-debug/tests/cli-*.spec.ts`; `client-web/tools/verify-public.mjs:61` legge le fonti della home di `client-debug`;
  `tools/set-catalog/set_catalog.py:60` vi scrive una copia del set e `scripts/check-rules.py:29,37-42` la pretende.
  La [checklist di parità](../../client-c0-parity.md) ha 44 righe spuntate e nessuna aperta.
- Conseguenza: completa QI-R82. La domanda «serve ancora il client di debug?» ha un costo preciso: prima va data alla CLI una casa propria.
- Intervento (QI-3): `package.json` e lockfile propri per la CLI, spostare le sue spec; solo dopo decidere di `client-debug`. Rischio medio. Verifiche: SEM, CTX.

**QI-R142 — Script documentati come verifiche che non possono più passare, e script citati solo dai rapporti storici.** Media · percorsi verificati, fallimento dedotto.
- Evidenza: `scripts/i22-candidate.py:59-61` cerca `bm-server/target/…` e `bm-web-client/dist/…`, cartelle che non esistono, ma
  `README.md:56,70`, `docs/setup.md:151` e `docs/publishing.md:41` lo danno come verifica. `scripts/smoke-server.py:75` asserisce versioni di schema
  `[1,2,3]` (oggi V001–V008). Senza citazioni fuori da `docs/history` e `docs/reports`: `check-local-proxy.py`, `smoke-server.py`,
  `smoke-dev-accounts.py`, `smoke.cjs`; `cli-baseline.cjs` serve solo a `measure-cli.ps1`.
- Intervento (QI-3): toglierli o dichiararli storici, correggere i tre documenti. Rischio nullo. Verifiche: SEM.

**QI-R143 — Costanti della catena degli strumenti ripetute in decine di punti.** Media · verificata a campione.
- Evidenza: il percorso di Node 12 nei test Java e in `scripts/measure-cli.ps1:6,10` invece che da `scripts/toolchain.json`; il nome
  `bm-server-0.0.1-SNAPSHOT.jar` in `scripts/dev.ps1:25`, `deploy/server.Dockerfile:21,28`, `deploy/account.sh:16` e 23 volte in `client-web`;
  Node 24.13.0 in `client-web/package.json`, `client-web/run.ps1:5`, `deploy/web.Dockerfile`. La CI prova con Zulu 11.0.29, l'immagine usa
  Temurin 11.0.33 (`deploy/server.Dockerfile:5`): scelta di DE, solo registrata.
- Intervento (QI-3, insieme a QI-R127): un aiuto che legge `toolchain.json`; `finalName` in Maven.

**QI-R144 — Gli script di prova della CLI copiano gli stessi aiuti e lo stesso controllo della catena di impronte.** Media · verificata dal lettore.
- Evidenza: la catena è ricalcolata in 8 script (`cli-quick-duel-test.cjs:60`, `cli-restart-test.cjs:12`, `cli-draft-complete-test.cjs:78`…) e in
  `verify-match-manifests.py:68`; le righe 9–17 di `cli-quick-duel-test.cjs` e `cli-quick-ffa-test.cjs` sono identiche.
- Intervento (QI-3): `scripts/cli-test-lib.cjs`. Verifiche: SEM, CTX.

**QI-R145 — L'elenco dei file che entrano nelle immagini di deploy vive in cinque posti.** Media · verificata dal lettore; tocca DE.
- Evidenza: `deploy/rilascia.sh:98-102`, i due `.dockerignore`, le righe `COPY` dei Dockerfile, `deploy/prove/prova.py:23-26`, le risorse del pom.
  Oggi concordano (controllati gli import di `client-web` fuori dalla sua cartella).
- Conseguenza: un nuovo import fuori da `client-web` (come quello di QI-R92) fallirebbe solo al rilascio, sulla macchina.
- Intervento (a DE, o QI-3 dopo DE): un controllo in `prova.py` che gli elenchi coincidano.

**QI-R146 — La CLI nasconde gli errori.** Bassa · verificata dal lettore.
- Evidenza: `scripts/bm-cli.cjs:225` sostituisce ogni errore con un messaggio generico; `:57` non si iscrive a `/user/queue/game/error`, così un
  ingresso in coda rifiutato esce come «Event timeout»; `:156` dice «FACILE or NORMALE» (i livelli sono quattro).
- Conseguenza: un test di contesto rosso non dice perché. Intervento (QI-2): stampare `error.message`, iscriversi alla destinazione.

**QI-R147 — Debolezze dei controlli a script e minori.** Bassa · verificate dal lettore (`check-links.py:19` da me).
- `scripts/check-links.py:19` non guarda `README.md` di radice, `deploy/README.md`, `client-debug/README.md`.
- `scripts/check-rules.py`: ogni controllo è un `assert` (con `python -O` tacciono tutti); a `:197` il confronto dei mazzi è saltato in silenzio se
  l'espressione sulla tabella non trova nulla.
- `scripts/review-block.py:25-29` classifica `deploy/`, `client-c0/`, `tools/carriere` come «altro»: lì non segnala soglie né righe di test.
- La CI esegue due volte i test unitari (`Test` e `TestServerContext`) e due volte `check-rules.py` (completa QI-R80).
- `scripts/build.ps1:70-72` lancia da `finally` e copre l'errore originale; `scripts/bootstrap.py:20-27` tiene per sempre un archivio scaricato corrotto.
- `client-debug`: `net` mai usato; `express` e `http-proxy-middleware` solo per `server.js` (Heroku) e `smoke.cjs`; `npm run lint` è rotto
  (`angular.json` punta a `e2e/tsconfig.json`, che non esiste); `client-debug/README.md:28` dice «C1 non è iniziata»; `docs/setup.md:5` dice che
  il client corrente è `client-debug/`.

**Deploy:** nei percorsi di backup, rilascio, ritorno e ripristino il lettore non ha trovato casi che distruggano dati vivi a metà guasto (i dati sono
accantonati, non cancellati; i backup sono verificati; il rilascio ha il ritorno). Nomi delle variabili, sonda `/api/ws/v1/info`, porta 8080 e
profilo `online` coincidono fra script, `application-online.yml`, `Caddyfile` e `vite.config.ts`. Un solo minore: `deploy/ripristina.sh:67` dà un
messaggio fuorviante se manca lo schema registrato del rilascio. Il resto dell'area è di DE e non è stato giudicato.

### `tools/` (stampa, catalogo del set, economia parziale) e documenti contro il codice

Letti per intero dal lettore dell'area `tools/set-catalog/` e `tools/print-cards/` (di `symbols_pdf.py` e `test_generator.py` solo struttura e
testa); `tools/economia/` **parziale**, da HEAD: intestazioni, ingressi e uscite, nessuna revisione. Documenti letti per intero e confrontati
col codice su una trentina di affermazioni: `docs/architecture.md`, `setup.md`, `data-model.md`, `technical-debt.md`, `CONTRIBUTING.md`,
`README.md`, `server/README.md`; `docs/cli.md` (8 affermazioni, tutte vere); **a campione** `rules-conformance.md`, `implementation-status.md`,
`feature-inventory.md`, `overview.md`.

**QI-R160 — Il test della stampa passa saltando la sua suite principale se manca `pypdf`.** Alta · verificata.
- Evidenza: `tools/print-cards/test_generator.py:17-20,39` mette `BozzaModeTest` sotto `skipIf(PdfReader is None)`;
  `tools/print-cards/requirements.txt` elenca solo `reportlab`. `docs/aree-protette.md:91` chiede soltanto che il comando sia verde.
- Conseguenza: su una macchina senza `pypdf` la verifica dell'area esce 0 avendo provato solo i simboli: bozza, mazzi, traboccamento e
  segnaposto non girano.
- Intervento (QI-2): `pypdf` nei requisiti e fallimento, non salto, se manca. Rischio nullo. Verifiche: quelle della riga di stampa.

**QI-R161 — `set_catalog.py --out CARTELLA` cancella ogni file della cartella che non ha generato.** Media · codice verificato, danno dedotto.
- Evidenza: `tools/set-catalog/set_catalog.py:895-897` elimina tutto ciò che sta sotto `--out` e non è fra i file generati;
  `CONTRIBUTING.md:33` documenta l'opzione senza avviso.
- Conseguenza: un `--out docs` o `--out .` per errore cancella in silenzio file tracciati e non tracciati.
- Intervento (QI-3): rifiutare una cartella non vuota senza il `manifest.json` del generatore. Rischio basso. Verifiche: SEM (`check-rules.py`
  rigenera e confronta).

**QI-R162 — Le intestazioni «correnti» dei documenti tecnici contraddicono il codice (completa QI-R35 e QI-R72).** Media · verificata a campione.
- Evidenza: `docs/README.md:83-89` dice che hanno in testa una sintesi corrente. Invece: «il client corrente è `client-debug/`» alla riga 1 di
  `architecture.md`, `api.md`, `feature-inventory.md`, `implementation-status.md`, `technical-debt.md` e in `setup.md:5`; regolamento «ora 1.6»
  in `architecture.md:40`, `data-model.md:29`, `implementation-status.md:75`, `overview.md:18` (è 2.5); schema «V001–V003» in `data-model.md:6`
  (sono V001–V008); 37 carte e 2 personaggi in `data-model.md:68-72`; `architecture.md:135` e `technical-debt.md:32` dicono
  `anyMessage().permitAll()` mentre `S/conf/ws/WebSocketAuthorizationSecurityConfig.java:16` ha `denyAll()`; fabbriche che «ritornano null»
  (`architecture.md:137`) mentre lanciano; `rules-conformance.md:1` si ferma al regolamento 1.13.
- Conseguenza: chi parte da quei documenti prende decisioni su uno stato di ottobre. `README.md:38` e `setup.md:49` mandano all'avvio rapido
  sul client di debug (porta 4200), mentre `setup.md:38` dice che si gioca su `client-web`.
- Intervento (QI-3, soli documenti): ridurre ogni testa a un riquadro datato «storico» che rimanda all'indice, oppure aggiornarla. → domanda 15.

**QI-R163 — La verifica documentata dell'economia esegue il modello superato.** Media · **dedotta** (letto solo HEAD; l'area è di EC).
- Evidenza: `CONTRIBUTING.md:72-79` e `docs/aree-protette.md:134` prescrivono `tools/economia/run.py`, che usa `parametri.json` e scrive in
  `docs/reports/ec/ec-0c` (`run.py:15-16`); il modello scelto è l'1.0 (`docs/economia/modello.md:33`), eseguito da `run_modello_10.py`.
- Conseguenza: seguire la riga dell'area riscrive un rapporto storico e non prova il modello 1.0. → domanda 16 (a EC).

**QI-R164 — Dati di rilascio del set cablati nel generatore; copie del catalogo tenute a mano senza controllo.** Media · verificata dal lettore.
- Evidenza: `tools/set-catalog/set_catalog.py:46-49` (versione, data, regole) e `:562-595` (la storia delle revisioni, come codice); l'aiuto a
  `:835` dice ancora «base=1.0». Copie a mano: `server/src/test/resources/rules-card-types.tsv` e `rules-card-roles.tsv` (id del Set Base 0.1:
  `T/CardRulesContractTest.java:22,55` ne asserisce i conteggi, quindi il contratto R07 copre solo carte vecchie);
  `tools/print-cards/bozza.py:455-491` `KEYWORD_RULES`; `tools/economia/dati.py:13-18`; `S/economy/EconomyService.java:42` `BASE_STARTERS`.
- Conseguenza: ogni revisione del set chiede quattro ritocchi nel codice del generatore; le copie a mano derivano in silenzio.
- Intervento (QI-3): un file di dati per versione e revisioni (le uscite devono restare identiche byte per byte); generare o controllare
  le copie. Il test del contratto → QI-2. Verifiche: SEM.

**QI-R165 — La stampa di un'altra bozza prende testi completi e slot di quella del repository.** Media · verificata dal lettore.
- Evidenza: `tools/print-cards/bozza.py:503-506,657` legge sempre `docs/design/set-base/testi/testi-completi.json` e `:186` sempre `slot.json`,
  qualunque file indichi `--bozza`; il README (`:53`) pubblicizza `--bozza altra-bozza.json`.
- Conseguenza: il libretto dei testi completi, che in stampa prevale sul testo breve, descrive un'altra bozza senza che nulla lo segnali.

**QI-R166 — Testo delle parole chiave in inglese ancora generato e servito; tabelle di `cards.sqlite` che nessuno legge.** Bassa · verificata dal lettore.
- Evidenza: `set_catalog.py:91-97` scrive `CRD002_KEYWORDS` («Quick Move (you act first…)»); `S/service/factories/CardFactoryServiceImpl.java:58-68`
  lo antepone all'HTML di ogni carta; `client-web/src/ui.tsx:11` lo scarta tenendo `p:last-child`; `client-debug` lo mostra. `DCK001_STARTERS` e
  `DCK002_STARTERS_CH` sono letti solo da `check-rules.py` e da un test; `T_GUI_IMAGE` e `T_GUI_SPRITE` sono sempre NULL.
- Conseguenza: `client-web` dipende in silenzio dall'ordine dei paragrafi. Intervento (QI-3): toglierli in una revisione del catalogo; cambia
  il testo sul filo, quindi test e i due client insieme.

**QI-R167 — Minori della stampa.** Bassa · verificati dal lettore.
- `tools/print-cards/verify.py:30-90` è fatto di soli `assert`, come `check-rules.py` (QI-R147).
- `tools/print-cards/VERIFICATION.md` è la verifica del 25 ottobre di un generatore che non esiste più; il README dice «regolamento 2.0, Set
  Base 1.0» e «nella radice `E:\bm`».
- I PDF committati in `output/pdf` non sono confrontati col set da nessun controllo (oggi coincidono: Set Base 1.0.6, regolamento 2.5).

**Da dove vengono le copie del catalogo.** Fonte a mano: `server/src/test/resources/set-base/bozza.json`, con `testi/slot.json`,
`tools/set-catalog/nomi-classi.json` e le classi Java. Generati da `set_catalog.py --vivo`, e ricontrollati da `check-rules.py` che rigenera e
confronta: `server/src/main/resources/sets/base.json`, `docs/sets/base.md`, la copia in `client-debug/src/assets`, `docs/rules-catalog.json`,
`cards.sqlite`, `SetBaseIds.java`, `docs/sets/manifest.json`. `client-web` importa `docs/rules-catalog.json` alla build. Copia a mano ma
controllata: `client-debug/src/assets/docs/rules.md`. A mano e **non** controllate: quelle di QI-R164 e i PDF.

### Rilievi trasversali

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
  `start:heroku`), `client-debug/Procfile`, `client-debug/server.js`. Vedi QI-R141. → domanda 10.

### `prototipi/` e `client-c0/`

- **`prototipi/carriere/` (178 file): si svuota, poi va.** Oggi non è «usa e getta»: tiene la storia della sola carriera pubblicata e i font
  del client (QI-R100), e il suo `tsc` è uno dei due controllori del motore condiviso (QI-R101). Spostati quei tre pezzi resta una copia ferma
  del client delle carriere, con la riga di verifica in `docs/aree-protette.md:126` da togliere insieme. → domanda 12.
- **`client-c0/` (50 file): resta finché `client-web` ne dipende, poi va.** **QI-R170** (Media · verificata): `client-web/run.ps1:5-7` usa il
  Node isolato che scarica solo `client-c0/run.ps1 -Task Bootstrap` (con il suo `client-c0/toolchain.json`), e quattro strumenti di `client-web`
  caricano `sharp` da `client-c0/revision/node_modules` (`tools/atlas.mjs:10`, `tools/career-assets.mjs:21`, `tools/career-bench.mjs:54`,
  `tests/career-verify.mjs:203`): `sharp` non è fra le dipendenze di `client-web`. Chi clona e non installa la scena C0 non può rifare atlanti né
  verificare le carriere, e nessun documento lo dice. Intervento (QI-3): `Bootstrap` di Node 24 in `scripts/` accanto a `toolchain.json`, `sharp`
  fra le dipendenze di sviluppo di `client-web`; la scena congelata e il laboratorio Angular restano poi come evidenza del gate C0 o vanno
  nella storia. Verifiche: CW. → domanda 12.

## Elenco per QI-2

Debolezze dei test e delle verifiche, **senza revisione dei test**: sono indizi raccolti in passata, da confermare aprendo ciascun blocco.

- **Verifiche che possono passare senza provare nulla** (le più urgenti): QI-R120, QI-R121, QI-R122, QI-R124, QI-R128, QI-R140, QI-R160;
  `scripts/check-rules.py` e `tools/print-cards/verify.py` fatti di soli `assert` e il salto silenzioso a `check-rules.py:197` (QI-R147);
  `client-web/tests/assets.test.ts:53` passa in silenzio senza `dist` e legge un `dist` vecchio; `tools/verify-resolution.mjs:887,896` registra
  senza asserire i casi non esercitati; `tests/career-board-tap-probe.mjs:43` passa con zero misure; `tools/career-ending.mjs:160-161` calcola
  errori che non toccano l'uscita; `tools/verify-all.mjs:269` esce 0 anche senza risultati (dedotto); `verify.mjs` e `verify-modes.mjs` non
  scrivono evidenza quando falliscono.
- **Sicurezza del filo:** `WebSocketIdentityTest` e `DestinationPolicyTest` solo con SEND e SUBSCRIBE ben formati (`DestinationPolicyTest:57`
  asserisce `ffa/start` per chiunque): servono il frame grezzo di QI-R20, il caso di QI-R21, la regola dell'id di QI-R102.
- **Bot e fedeltà:** `T/sim/BotViewTest.java:141` (legalità solo su LEGACY e 0.1); test di fedeltà etichettati «1.6» su file 1.7 e dipendenti
  da `DECKS` di un test di misura (QI-R05); `T/sim/LiveLevelInputsTest.java:56-65` fissa una discrepanza nota; `MaestroThinkingTest` e
  `MaestroLoadTest` senza esiti «rifiutata» o «errore»; catalogo pubblico costruito tre volte (QI-R67); l'«identità viva» gira con le regole
  1.13 (QI-R03).
- **Motore e catalogo:** `RulesConformanceTest` (22 test) su LEGACY e carte vecchie; `CardRulesContractTest` su id del Set Base 0.1 (QI-R164);
  nessun test che `Game.restoreFrom` copi ogni campo (QI-R70); test che costruiscono i giocatori per una via che la partita viva non prende (QI-R64).
- **Carriere:** tracce senza `tappa`, `carta`, `perso`, `uno` e conformità che non passa da `CareerService.applica` (QI-R47); tracce che
  confrontano una schermata ridotta (QI-R105); `CareerMapTest` non riproducibile (QI-R43); `CareerFactsTest.java:53` legge un percorso relativo
  alla cartella di lavoro; `CareerConformanceTest.java:63` conta 8 casi a mano; `CareerService.esito` usato dai test al posto del vero percorso
  (QI-R49); nessuna prova al confine del giorno (QI-R54); componenti React delle carriere senza test unitari; `mappa.test.ts` copre solo `prova`;
  lo strumento non è controllato nei tipi (QI-R101).
- **Client:** `net/stomp.ts` senza alcun test; nessun test per la mossa senza risposta (QI-R90) né per frame malformati; test che controllano
  il testo dei sorgenti con espressioni regolari (`tests/annex.test.ts:96`, `guide.test.ts:141`, `symbols.test.ts:107`); `hub.tsx`,
  `profile.tsx`, `public.tsx`, `main.tsx` coperti solo dalle Playwright; mosse casuali senza seme in `verify.mjs` e `verify-modes.mjs`;
  `tests/sb16i-client.test.ts` ha il nome di una fase.
- **Server, igiene:** `MatchArchiveTest.java:65-75` usa `append` con JSON che `commit` rifiuterebbe; quattro classi di misura senza asserzioni
  (`BotStylesMeasureTest`, `ListinoMeasureTest`, `PlaygroundMeasureTest`, `SimulationMeasureTest`: da controllare se il giro ordinario le
  esclude); attese con `Thread.sleep` in 12 classi di contesto; la CLI che nasconde il motivo di un rosso (QI-R146).
- **CI:** QI-R80 (`client-web`, `tools/carriere`, `check-links.py` fuori dalla CI; test unitari e `check-rules.py` eseguiti due volte).

## Piano proposto di QI-2 e QI-3

È una proposta: nulla parte senza la decisione del proprietario ([D24](../../product-roadmap.md#decisioni-del-proprietario)). I blocchi sono
piccoli, uno per sessione; ciascuno dice perimetro, verifiche (sigle sopra), con chi confligge e che cosa aspetta. **Regola comune:** un blocco
che tocca uno strumento di verifica lo esegue su base e su nuovo (STR), e le corse Playwright o di banco sono esclusive sulla macchina:
vanno messe in fila con quelle di CA, EC e DE dalla regia.

### QI-2 — test e verifiche

| Ordine | Blocco | Rilievi | Perimetro | Verifiche | Conflitti e attese |
|---|---|---|---|---|---|
| 1 | **QI-2a** Verifiche del client che passano sul nulla | QI-R120, R121, R122, R124, R128; uscite senza evidenza | `client-web/tools/verify*.mjs`, `heap-probe.mjs`, `run.ps1`, `docs/verifiche-client.md`, la riga in `docs/aree-protette.md` | STR per ogni strumento toccato (esclusive) | CA usa `VerifyCareers` e `career-ending.mjs`: non toccarli qui. Può far emergere rossi veri: si registrano, non si correggono |
| 2 | **QI-2b** Controlli a script | QI-R140, R146, R147, R160 | `scripts/verify-match-manifests.py`, `check-rules.py`, `check-links.py`, `review-block.py`, `bm-cli.cjs`, `tools/print-cards/` (test e requisiti) | SEM, CTX; verifiche della stampa | `review-block.py` e `check-links.py` sono usati da tutte le regie: cambiare in un commit solo, annunciato |
| 3 | **QI-2c** Sicurezza del filo: i test che decidono | QI-R20, R21, R102 | soli test in `T/conf/ws`, `T/api/ws` | SEM, CTX | Nessuno. Se un test nasce rosso si ferma e passa a QI-3a (domanda 17) |
| 4 | **QI-2d** Verifiche del client: uscite e porte | QI-R125, R126, R130 | `client-web/tools/*.mjs` (difetto di `BM_OUT`, `BM_SERVER_PORT`, lucchetto comune), `tests/career-verify*.mjs`, README | STR (esclusive) | Tocca `VerifyCareers`: dopo la chiusura di CA-0, o concordato con la regia CA |
| 5 | **QI-2e** Carriere: tracce e tipi | QI-R47, R101, R105, R49; `CareerFactsTest`, `CareerConformanceTest` | `tools/carriere/tests`, `tracce`, `tsconfig.json` nuovo, `T/career` | CAR, SEM | CA (formato e pacchetti) ed EC-1b (`CareerFacts`): aspetta che siano fermi; `CareerMapTest` aspetta la domanda 11 |
| 6 | **QI-2f** Client: test unitari mancanti | QI-R90 (solo il test del modello), `net/stomp.ts`, frame malformati, `assets.test.ts` | `client-web/tests/*.test.ts` | CW (`Test`) | Nessuno |
| 7 | **QI-2g** Bot e fedeltà | QI-R05, R67; `BotViewTest`, test del Maestro | `T/sim` | SEM, FED | Set Base: non toccare attesi di misura. QI-R03 (identità viva sulle regole vive) chiede una misura esclusiva lunga e la domanda 3 |
| 8 | **QI-2h** Motore, catalogo, igiene | QI-R64, R70 (test), R164 (contratto R07), `RulesConformanceTest`, classi di misura, `Thread.sleep` | `T/` fuori da `sim` e `career` | SEM, CTX | I test su LEGACY aspettano la domanda 5 |
| 9 | **QI-2i** CI | QI-R80, R147 (doppie esecuzioni) | `.github/workflows/verify.yml`, `scripts/build.ps1` | la CI stessa | La prima corsa su GitHub non è mai stata verificata (`docs/publishing.md`): forse è lavoro di ST-1 (domanda 18) |

### QI-3 — correzioni

| Ordine | Blocco | Rilievi | Perimetro | Verifiche | Conflitti e attese |
|---|---|---|---|---|---|
| 1 | **QI-3a** Sicurezza del filo | QI-R20, R21, R22 | `S/conf/ws`, `S/api/ws`, `QueueServiceImpl` | SEM, CTX, CW (`VerifyFfa`, `VerifyModes`) | **Prima** che DE esponga il servizio. Dopo QI-2c |
| 2 | **QI-3b** La partita non si blocca | QI-R02, R27, R23, R69, R70 | `S/model/game`, `S/service/session`, `S/service/account` | SEM, CTX, IDV, P0 | IDV è una misura esclusiva lunga: mettere in fila con Set Base ed EC. QI-R23 tocca i file che DE mette nel backup |
| 3 | **QI-3c** Il client non resta fermo | QI-R90, R91, R92 | `client-web/src/session.ts`, `model.ts`, `net/stomp.ts`, `vite.config.ts`; per QI-R91 anche `S/conf/ws` | SEM, CTX, CW (`Verify`, `VerifyLifecycle`, `VerifyModes`) | QI-R91 va concordato con DE (il proxy deve lasciar passare il battito) |
| 4 | **QI-3d** Carriere: partita che non parte o non si chiude | QI-R44, R45, R46, R48, R54 | `S/career` | CAR, CTX, SEM | **Aspetta EC-1b** (stessi file e stessa transazione) e la chiusura di CA-0 |
| 5 | **QI-3e** Documenti | QI-R35, R72, R81, R93, R130, R142 (testi), R162, R167; il resto di R147 | soli documenti e README | SEM | `docs/README.md` e `docs/aree-protette.md` li toccano tutte le regie: un commit breve, in un momento concordato. Dipende dalla domanda 15 |
| 6 | **QI-3f** Strumenti: una casa per ciò che è copiato | QI-R127, R143, R144, R129, R142 (script), R141 (CLI), R170 | `client-web/tools/lib` nuovo, `scripts/`, `client-c0`, poi `client-debug` | STR per ogni verificatore toccato, SEM, CTX | Molte corse esclusive: da spezzare in tre (client, script e CLI, `client-c0`). Dopo QI-2a e QI-2d. Domande 10, 12, 13 |
| 7 | **QI-3g** Carriere: formato e dati | QI-R42, R43, R51, R52, R53, R100, R102, R103 | `tools/carriere`, `S/career`, `client-web/src/career`, `docs/carriere/formato.md` | CAR, CW, SEM | Con CA: QI-R100 cambia la versione di `prova` e il jar. Domande 11 e 12 |
| 8 | **QI-3h** Vocabolario «vivo» e rami 1.13 | QI-R60, R61, R62, R65, R07, R09, R12 | `S/model`, `S/sim`, `S/bozza`, bot, commenti, `docs/aree-protette.md` | SEM, CTX, IDV, P0, FED | **Aspetta le domande 4 e 5** e una finestra senza misure del Set Base. Il blocco più largo: da spezzare (prima i nomi e i commenti, poi i rami) |
| 9 | **QI-3i** Bot: regole riscritte | QI-R01, R04, R06, R11 | `S/model/game/bot` | SEM, IDV, P0, FED, più una misura di forza | QI-R01 cambia come gioca il Maestro: serve una misura esclusiva e l'accordo di chi tiene il bilanciamento |
| 10 | **QI-3l** Server: strati e residui | QI-R08, R10, R24, R25, R26, R28, R29, R30, R31, R32, R33, R34, R63, R64, R71 | `S/` fuori da motore e carriere | SEM, CTX | Domande 7, 8, 9. Da spezzare per servizio |
| 11 | **QI-3m** Catalogo e strumenti del set | QI-R66, R68, R161, R164, R165, R166 | `tools/set-catalog`, `tools/print-cards`, `S/service/catalog`, `S/model/cards` | SEM, FED; le uscite del generatore identiche byte per byte | Set Base: nessuna revisione del set aperta nello stesso momento |
| 12 | **QI-3n** Client: duplicazioni e residui | QI-R94, R95, R96, R97, R98 | `client-web/src` | CW (`VerifyLayout` e le altre toccate) | QI-R96 dopo CA. Domanda 14 |

**Non sono lavoro di QI, restano al loro filone:** QI-R50 e QI-R104 (premio di «prova»: CA-1); QI-R55 e QI-R163 (economia: EC); QI-R145 e la scelta
del JDK dell'immagine (DE); QI-R40 e QI-R41 (regolamento e Set Base: proprietario).

**Che cosa deve aspettare:** tutto ciò che tocca `S/economy`, `S/career/CareerFacts` e la transazione delle carriere aspetta EC-1b; i blocchi sulle
carriere aspettano CA-0; nulla di `deploy/` si tocca finché DE è aperto; QI-3h e QI-3i aspettano decisioni e macchina libera. **Che cosa non
aspetta:** QI-2a, QI-2b, QI-2c, QI-2f e QI-3e non toccano percorsi di altri filoni; QI-3a conviene prima dell'esposizione.

## Domande

1. **QI-R40 (regolamento, R01 2.5).** «Una carriera che nomina un personaggio senza starter nel set, o una partita con modificatori di
   incontro che il gioco non applica ancora, non si può giocare»: (a) riguarda la **carriera intera**, e allora il server deve rifiutare anche
   l'apertura e l'avanzamento, non solo l'avvio della partita; oppure (b) riguarda la **sola partita**, e allora il codice è conforme e conviene
   precisare la frase del regolamento. Quale lettura vale?
2. **QI-R41 (Set Base, carta dei riflessi).** La verifica (un test o uno scenario che gira) spetta a un blocco a parte dell'area Set Base, non
   a QI-1. Si apre quel blocco?
3. **QI-R03.** La verifica chiamata «identità viva» gira con le regole 1.13. Si rinomina soltanto, o si fonda una nuova base sulle regole vive
   (una misura esclusiva lunga)?
4. **QI-R07.** Il profilo `bozza` serve ancora? Se sì va riallineato, se no si toglie con il suo codice.
5. **QI-R61.** Le regole 1.13 (`LEGACY`) devono sopravvivere nel codice? Da qui dipendono i rami doppi di motore e bot, il vecchio set di carte
   dei test e una decina di classi di test.
6. **QI-R12.** I test e le risorse storiche del banco si tolgono o si conservano come archivio?
7. **QI-R26.** Il lucchetto unico dei comandi: si misura prima di decidere se passare a un lucchetto per utente, o resta com'è?
8. **QI-R30.** La registrazione per email, spenta ovunque: si toglie dal codice o si tiene per riaccenderla (e allora va corretta prima)?
9. **QI-R33.** L'aggiornamento di Spring Boot 2.7 è fuori da QI: va messo in roadmap?
10. **QI-R82, QI-R141.** Il client di debug serve ancora? La parità è completa (44 righe su 44). Toglierlo chiede prima una casa propria per la
    CLI (QI-3f); tenerlo vuol dire restare su Node 12 e Angular 11.
11. **QI-R43.** `Mappa` in Java non ha consumatori: si toglie, o si tiene committando il generatore delle impronte del suo test?
12. **QI-R100, QI-R170.** `prototipi/carriere` e `client-c0`: va bene svuotarli di ciò che il prodotto usa (storia di `prova`, font, `sharp`,
    avvio di Node 24) e poi toglierli dall'albero, lasciandoli nella storia di git?
13. **QI-R129, QI-R142.** Gli script di una volta (catture di fasi chiuse, `i22-candidate.py`, gli `smoke*`): si tolgono, o si vuole una cartella d'archivio?
14. **QI-R97.** I ganci di prova e i comandi «Log JSON» e «Simula disconnessione» devono restare nel pacchetto che va ai giocatori?
15. **QI-R162.** I documenti tecnici di ottobre (`architecture.md`, `data-model.md`, `technical-debt.md`, `implementation-status.md`,
    `feature-inventory.md`, `overview.md`, `rules-conformance.md`): si dichiarano storici con un riquadro, o si riscrivono sullo stato di oggi?
16. **QI-R163 (a EC).** Qual è oggi la verifica dell'economia: `run.py` sul modello 0.1 o `run_modello_10.py`?
17. **Metodo.** Un test che dimostra un difetto nasce rosso. Per i rilievi alti dedotti (QI-R20, QI-R90) si preferisce un blocco unico con test
    e correzione, o il test in QI-2 e la correzione in QI-3 con il test tenuto fuori dal giro nel frattempo?
18. **QI-R80.** Portare `client-web` e le carriere nella CI è lavoro di QI-2 o di ST-1?

## Non verificato

- **Nulla è stato eseguito.** Ogni rilievo «dedotto» è una lettura del codice: l'effetto va provato dal blocco che lo tratta. In particolare
  QI-R20, QI-R90, QI-R91, QI-R92, QI-R41.
- **Citazioni.** Rilette da me su HEAD: i rilievi alti, QI-R40, QI-R41, QI-R80…R82, QI-R170 e un campione degli altri (per QI-R42…R72 una
  ventina di punti: reggono). Le restanti vengono dai lettori e vanno rilette aprendo ciascun blocco.
- **Non letto:** i corpi della maggior parte dei test (server e client), `tools/carriere/src/gioco/mappa.ts`, HTML e CSS di `client-debug`,
  `deploy/prove/prova.py` oltre la testa, `tools/economia` oltre la struttura, le fixture JSON. L'economia e il deploy sono censiti solo in
  parte per scelta del prompt.
- **Conteggi** («19 file», «una decina», «23 volte») sono ricerche testuali, non misure esatte.

## Revisione della regia

Letta il 4 dicembre 2026 sul commit `0dbadcfc`. **Consegna accettata** come ricognizione: il commit tocca il solo `docs/reports/qi/qi-1.md`,
nessuna verifica eseguita, come chiedeva il prompt ([D24](../../product-roadmap.md#decisioni-del-proprietario)).

- **Conteggio:** 102 rilievi intestati, 16 di priorità alta.
- **Citazioni ricontrollate dalla regia su HEAD:**
  - `AuthChannelInterceptorAdapter.java:33,66` e `DestinationPolicy.java:49` (QI-R20, QI-R21);
  - `UserAccountServiceImpl.java:145-153` (QI-R27);
  - `CareerMatchRepository.java:83` (QI-R46);
  - `SpeedBoostedReflexes.java:31` (QI-R41).

  Reggono. L'effetto di QI-R20 e QI-R41 resta dedotto, come dichiara il rapporto.
- **Domande, divise dalla regia:**
  - Al proprietario ora vanno le domande 1 (QI-R40) e 2 (QI-R41), più una che il rapporto pone solo implicitamente: se anticipare
    rispetto a D23 la sicurezza del filo, cioè QI-2c e QI-3a (QI-R20, QI-R21, QI-R22), che il rapporto vuole prima dell'esposizione di DE.
  - Le domande 3–18 aspettano l'apertura di QI-2 e QI-3: nessuna blocca un filone oggi.
  - La domanda 16 (verifica dell'economia) va alla regia EC all'avvio di EC-1b.
- **Seguito:** i rilievi che il rapporto lascia ai filoni (QI-R50 e R104 a CA-1, QI-R55 e R163 a EC, QI-R145 a DE) si leggono all'avvio di
  quei blocchi. Il piano di QI-2 e QI-3 resta una proposta finché il proprietario non decide.

## Decisione del proprietario

[D25](../../product-roadmap.md#decisioni-del-proprietario), 4 dicembre 2026:
- **QI-R41:** segnato come lavoro da fare del Set Base, nessun blocco ora.
- **QI-3a (sicurezza del filo, QI-R20, QI-R21, QI-R22):** anticipato, con i test di QI-2c, prima dell'esposizione di DE.
- **Domanda 1 (QI-R40):** «(a) Rifiuta anche l'apertura», registrata come [DC39](../../ca-plan.md#decisioni): da attuare nel prossimo blocco sul server delle carriere, regolamento prima.
- **Domande 3–18:** aspettano l'apertura di QI-2 e QI-3.
