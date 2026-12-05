> **Aggiornamento client — 26 ottobre 2026:** il client corrente è `client-debug/`,
> con il solo percorso di gioco debug. Prototipo Phaser, route `/phaser`, selettore
> grafico/debug e dipendenze dedicate sono stati rimossi. Le descrizioni Phaser
> nelle ricognizioni precedenti restano storiche. Regole e protocollo invariati.

> **Stato documentale:** lo stato corrente del progetto (base I22 approvata,
> client animato con C0 chiusa e C1 non iniziata) è nell'[indice della
> documentazione](README.md#stato-corrente). Le indicazioni datate di incrementi
> prossimi/aperti e priorità della base restano storico, non attività correnti.

> Riferimento corrente I22: regolamento 1.6; contratto delle quattro modalità,
> identità/sessione unica, mazzi, export, clock/forfait/reconnect e ricevuta restart
> consolidato nelle sezioni I24/I14/I23/I19b qui sotto e in [cli.md](cli.md).
> Nessuna nuova API in I22. Le ricognizioni legacy datate non sostituiscono questi
> contratti. [Accettazione e limiti della base](reports/i22-report.md).

> Aggiornamento I24, 26 ottobre 2026: regolamento 1.6/R06, draw persistente dopo restart pulito o crash. Contratto esteso qui sotto; i censimenti datati successivi restano storici. Nessun restore giocabile o Elo.

## Ricevuta di riavvio I24

L'avvio recupera prima i batch durevoli, poi chiude gli attivi del registro in draw una sola volta; errori di persistenza impediscono l'avvio operativo. Conclusi, dati precedenti e hash restano invariati. `resume` mantiene le risposte I14/I23 per le partite del processo vivo. Quando queste mancano, consulta l'ultima ammissione dell'account nel registro: se è conclusa per restart, sul medesimo canale privato restituisce:

```json
{"status":"finished","gameId":"ID","archived":true,"outcome":{"over":true,"result":"draw","winner":null,"reason":"riavvio server"}}
```

Questa risposta non ha `view`: non richiedere watch/view/leave e non inviare mosse al vecchio gameId. Il debug presenta «Pareggio — riavvio server» e Continue lascia l'hub disponibile. Estranei ricevono `none`, una nuova partita supera la vecchia ricevuta; senza una nuova ammissione il risultato rimane consultabile nei login successivi. L'export autenticato per ID resta disponibile indipendentemente dalla ricevuta automatica, con OUTCOME tecnico e riferimento all'ultimo prefisso osservato. Nessuna cronologia, presa visione persistente o checkpoint introdotti. [Formato e limiti](match-archive.md#chiusura-al-riavvio-i24).

## Sicurezza del filo QI-3a

Dal 4 dicembre 2026 ([QI-3a](reports/qi/qi-3a.md), [D25](product-roadmap.md#decisioni-del-proprietario)). Destinazioni, corpi e header invariati: nessun client legittimo cambia ciò che manda.

- **Comandi STOMP accettati da un client (QI-R20):** CONNECT, SEND, SUBSCRIBE, UNSUBSCRIBE, DISCONNECT e i heartbeat. Ogni altro comando (MESSAGE, ACK, NACK, BEGIN, COMMIT, ABORT, STOMP, i frame propri del server) è rifiutato prima dei controller con un frame ERROR. Fino a QI-3a un frame MESSAGE scritto a mano verso `/app/...` arrivava ai controller senza passare dalla policy delle destinazioni (provato: leggeva la mano dell'avversario). STOMP, sinonimo di CONNECT, non era mai autenticato e ora è rifiutato esplicitamente. In Spring Security `/app/**` ammette solo il tipo di messaggio di un SEND.
- **Identità nei controller (QI-R20):** i comandi con il giocatore nel percorso o nel corpo (`/user/{username}/account`, `/deck`, `/deck/delete`; i tre join quick; `/game/open/1vCom/join/{username}/{deckId}`; `/game/{gameId}/{playerId}/view` e `/leave`) agiscono solo se quel giocatore è l'account della connessione; altrimenti nessun effetto e nessuna risposta. È un secondo controllo: il primo resta la policy delle destinazioni (I06).
- **Computer e avvio della FFA (QI-R21):** `/game/quick/ffa/join/com` e `/game/quick/ffa/start` agiscono solo se il mittente è un umano in attesa nella coda FFA; da chiunque altro nessun effetto e nessuna risposta. La policy continua a concederli a ogni account autenticato. Un computer entra in una coda solo accanto a un umano ed esce con l'ultimo umano: una coda non diventa mai una partita di soli computer.
- **Coda e creazione della partita (QI-R22):** se la partita di una coda piena o avviata non si crea perché un umano della coda non è più libero (è in un'altra partita), quell'umano esce dalla coda e gli altri tornano ad aspettare (prima gli umani, poi i computer se è rimasto un umano), senza risposta d'errore; la FFA riceve la lista `joined` aggiornata. Un fallimento con tutti i giocatori liberi va come prima (errore al mittente se previsto, coda vuota). Il «gioca» di una carriera fa uscire il giocatore da tutte le code, come le 1vCom.

## Ciclo di vita I14/I23

Le richieste sono STOMP autenticate; sottoscrizioni private con prefisso `/user/queue`. Una sola connessione per account. Il server ricontrolla la proprietà della sessione quando esegue il comando, mantenendola valida per tutta l'esecuzione; frame accodati della connessione sostituita non possono agire.

| SEND | Risposta privata | Semantica |
|---|---|---|
| `/app/session/resume` | `/user/queue/session/resume` | `{status: none}` oppure `{status: resumed/finished, gameId, view}` della stessa partita del processo vivo. Non crea match e non reinvia mosse. `finished` comprende il forfait personale in FFA ancora attiva |
| `/app/session/logout` | `/user/queue/session/logout` | `true` dopo rimozione dalle code e leave/forfait del match, poi il client chiude il trasporto |
| `/app/session/queue/leave` | `/user/queue/session/queue/leave` | `true` dopo uscita da tutte le code; elimina i bot rimasti senza umani |
| `/app/game/{gameId}/{playerId}/leave` | `/user/queue/game/{gameId}/leave` | `true` dopo leave; duplicati del partecipante innocui anche dopo cleanup, nessun nuovo esito |

La vista aggiunge `turn`, `pendingMove` del solo titolare (null se assente), `forfeits` (player→motivo), `moveDeadlines` e `reconnectDeadlines` (player→millisecondi epoch server), `outcomeReason` (`combat`, `leave`, `timeout`, null prima della conclusione): è il motivo per cui la partita è finita, non l'ultimo evento avvenuto. `leave` e `timeout` valgono solo se a chiuderla sono stati i forfait stessi (abbandono o scadenza), cioè se subito dopo il forfait restavano al più un superstite e nessun round da risolvere; `combat` vale in ogni altro caso, compresa una partita rimasta aperta dopo il forfait e chiusa dal round risolto subito dopo (per esempio fra soli computer, o perché il forfait completa le mosse del round e quel round uccide l'ultimo avversario). I `forfeits` per giocatore restano elencati a parte con il loro motivo (O20, [domande aperte](open-questions.md#o20--motivo-dellesito-dopo-un-forfait)). HEALTH/dead continuano a descrivere la morte fisica: chi è in `forfeits` è eliminato anche con HEALTH positivo. Gli avversari eliminati non sono nuovi bersagli nel debug. Nessun ordine di mazzo o mossa pendente altrui è esposto.

Il server applica i termini assoluti anche sui comandi, oltre al controllo periodico: la frequenza del controllo non estende i 30 s. Termini identici sono applicati insieme, termini diversi in ordine; poi superstiti ed eventuale risoluzione. Un submit già accettato ferma il solo clock mossa del mittente; il drop apre un clock distinto che i tentativi di connessione senza resume non azzerano. `resume` ripetuto dopo scadenza ripropone il risultato, senza spostare il termine. Leave/logout confermano la presa visione: al successivo accesso si torna all'hub; l'ultima ricevuta resta soltanto per idempotenza dei leave. L'export persistito resta disponibile.

**Categoria della quick (SB-29, regolamento 2.1, D190).** I tre join quick accettano l'header STOMP `category` con una categoria del documento del set (oggi `base` e `avanzato`, minuscolo, confronto esatto): lo starter dell'umano esce a caso in quella categoria e, nella quick contro computer, anche quello del computer; i computer della FFA e dell'open restano fra tutti gli starter. Header assente o vuoto: uno starter qualunque dei cinque. Valore sconosciuto: rifiuto su `/user/queue/game/error` prima di accodare o creare la partita. Il corpo resta il solo playerId. La coda non tiene conto delle categorie e la lista pubblica FFA non le mostra.

**Livello del computer (SB-30a e SB-30b V2, regolamento 2.4, R01 e R03, D203, D233).** I join quick 1vCom e open 1vCom accettano l'header STOMP `level`: `FACILE`, `NORMALE`, `DIFFICILE` o `MAESTRO` (maiuscolo, confronto esatto). Facile sceglie a caso fra le mosse valide, Normale secondo lo stile del personaggio scritto nella scheda (`botStyle` del file del set) e la previsione del turno, Difficile prevedendo due turni, il corrente e il successivo, dalle sole informazioni pubbliche, Maestro campionando le carte che non vede (50 mondi, 3 turni) e ricordando ciò che ha visto nella partita; tutti decidono dalla sola vista pubblica (R03, R08). Header assente o vuoto: Facile. Valore diverso: rifiuto su `/user/queue/game/error` prima di creare la partita (anche nell'open, prima di leggere il mazzo). Il Maestro pensa senza fermare il server, al massimo circa un secondo (tetto del regolamento: 2 s): l'invio dell'umano è accettato subito e, se il Maestro non ha ancora presentato la sua mossa, il turno si risolve e parte `/topic/game/{id}/update` quando la presenta. Nessun evento nuovo: finché l'aggiornamento non arriva, la vista ha `pendingMove` e lo stesso turno («sta pensando»). I computer aggiunti alla FFA (`/game/quick/ffa/join/com`) giocano a Normale; il join non ha header di livello. Il computer ha sempre un id col prefisso `ComPlayer_`. L'archivio registra il livello in `INITIAL.configuration.computers` ([archivio](match-archive.md)). **Livello nella vista (SB-30b V3, D234 (5)).** Nella vista di ogni umano il giocatore del computer ha in più `level`, il nome esatto del livello (`FACILE`, `NORMALE`, `DIFFICILE`, `MAESTRO`; in FFA sempre `NORMALE`), fissato all'avvio: così lo sa anche un client che rientra con `resume` da un altro dispositivo. Il campo manca per gli umani, nella propria vista e per un computer senza livello (playground, profilo `bozza`). È solo additivo: gli altri campi della vista non cambiano.

Un join mentre esiste una partita da riprendere/lasciare è rifiutato, senza crearne un'altra; gli errori quick arrivano su `/user/queue/game/error`, gli errori open mantengono il canale precedente. La coda non duplica lo stesso umano e aggiorna i presenti dopo un'uscita. Violazioni di identità/destinazione restano errori di trasporto. Dettagli normativi dei due clock in [R06](game-rules.md), prove in [report I14/I23](reports/i14-i23-report.md).

> Stato corrente 24 ottobre 2026: CLI I26 implementato ([guida](cli.md)); I19a aggiunge l'export autenticato del match quick concluso. Le sezioni di pianificazione e i censimenti datati sotto rimangono storici.

## Export I19a

SEND `/app/archive/{gameId}/export`; SUBSCRIBE `/user/queue/archive/{gameId}/export`. Entrambi richiedono identità umana partecipante ed esito raggiunto. Risposta JSON descritta in [match-archive.md](match-archive.md), disponibile anche dopo la rimozione della sessione di gioco, da dati persistiti. Le viste di gioco restano private e non mostrano l'ordine dei mazzi. Non esiste endpoint anonimo o bypass fixture; l'export non dipende dal pannello admin. Gli errori del controller sono generici su `/user/queue/account/error`; le violazioni della policy possono chiudere il trasporto. Le API amministrative legacy LOG001 restano separate: non esportano né eliminano LOG003.

> La base I22 è completata e approvata. **I26/F39 è completato**: la CLI è disponibile per gli scenari applicativi automatici non UX; unit e integrazioni mirate restano diretti, browser/debug per UX. [Guida CLI](cli.md), [report I26](reports/i26-report.md), [roadmap archiviata](history/roadmap-base-i22.md).

## Contratto pianificato del CLI I26 (non implementato)

Il CLI consumerà REST di autenticazione e STOMP/SockJS con le stesse autorizzazioni e viste private del debug; niente endpoint che aggirino il server. Terminale e modalità non interattiva avranno output strutturato, diagnostica separata, exit code e timeout di attesa espliciti. Sintassi e comandi effettivi saranno documentati in I26; oggi non esistono. Reconnect/timeout/restart saranno estesi in I14/I23/I24; nessun contratto Elo nel perimetro base.

## Contratto I09

Vista runtime: players[me].cardsInHand e un array, players[other].cardsInHand un numero; deck e numerico; character include dead, bindingName e itemsSize. Comando SEND /app/game/{gameId}/move: soli playedCardName/playerId/targetId/gameId/choices, più `searchChoice` facoltativo da SB-16i (sotto, «Modelli di messaggio»); choices null o oggetto DISCARD_ONE/TARGET_ITEM secondo carta. SELF resta il bersaglio convenzionale per se stessi e proprietario di oggetti vicini; targetId avversario per FAR_ITEM. Stato interno void/moveReport non ammesso. Validazione R03 prima del motore; rifiuti mossa sul privato /user/queue/illegalMove, violazioni di sicurezza possono chiudere il trasporto. [Prove e limiti](reports/i09-report.md).

## Aggiornamento I07

Broadcast presenza `/topic/connections/users`: snapshot di userLogin e activity, senza sessionId. Nuova risposta privata `/user/queue/account/error` per indisponibilita del profilo, testo generico senza dettagli DB. Il client termina il caricamento del login solo dopo il profilo; timeout tecnico 10 secondi. [Report](reports/i07-i08-report.md).

## Contratto I06 - destinazioni private e autorizzazioni

Client e server devono essere aggiornati insieme: SUBSCRIBE privati ora su `/user/queue/account/data`, `/user/queue/illegalMove`, `/user/queue/game/{gameId}/view` e `/user/queue/game/{quick|open}/1vCom/ready`. I vecchi `/user/{username}/...` sono rifiutati. SEND `/app/...` invariati ma identita path/body deve coincidere col principal. View/leave/move e topic di match richiedono partecipazione umana; gameId path/body della mossa devono coincidere. CONNECT autentica senza dipendere dal preflight REST; seconda sessione account rifiutata. Deny per destinazioni non previste e scritture al broker. Log REST leggibili/cancellabili solo da ADMIN; ingestione browser POST resta pubblica. [Contratto, test e limiti I06](reports/i06-report.md). Segue lo storico.

## Aggiornamento I05 - accesso locale verificato

Nessun nuovo endpoint di provisioning: account sintetici creati all'avvio locale con flag esplicito. REST POST `/api/rest/v1/sign-in/validate` ritorna true per credenziali valide, false per errate/sconosciute nelle prove; CONNECT STOMP login/passcode riuscito dal client per due account e dati profilo ricevuti. Questo non certifica autorizzazioni delle destinazioni o sessione unica, previste in I06. [Report I05](reports/i05-report.md).

> Aggiornamento normativo 23 ottobre 2026: il [Regolamento ufficiale](game-rules.md) (1.0 a quella data, ora 1.6) prevale su questo documento per le regole di gioco. Le indicazioni precedenti «codice come riferimento provvisorio», le questioni sulle regole già risolte da R01–R07 e i risultati di test qui riportati sono storici; le richieste non implementate restano roadmap. Verifiche attuali: [conformità](rules-conformance.md).

# API e comunicazione client-server

**Requisiti aggiornati, non contratti implementati:** reconnect/sessione unica, timeout/forfait, comunicazione restart-draw richiederanno contratti nuovi o estesi. Le route/DTO sotto restano il contratto legacy osservato; non attestano queste nuove capacità. Debug corrente, Phaser e client finali successivi. Fonte: [decisioni del proprietario](open-questions.md); [roadmap aggiornata](roadmap.md).

Contratti **verificati staticamente**, non con richieste reali. Non sono presenti specifiche OpenAPI/AsyncAPI né test di contratto nelle copie censite. Le forme JSON descritte derivano da DTO, getter Lombok e chiamate client; serializzazione e routing effettivi restano da verificare.

## Trasporto e prefissi

**V:** il server ha context path `/api`, REST sotto `/rest/v1`, handshake SockJS sotto `/ws/v1`. Il browser usa `/rest` e `/ws`; il proxy li riscrive rispettivamente in `/api/rest/v1` e `/api/ws/v1`. Fonti: [application.yml](../server/src/main/resources/application.yml), [WebSocketConfig](../server/src/main/java/com/gsc/bm/conf/ws/WebSocketConfig.java), [proxy.config.json](../client-debug/proxy.config.json), [server.js](../client-debug/server.js).

**V:** STOMP sopra SockJS. CONNECT invia header `login` e `passcode`, con credenziali account; il server associa il token al principal. Prefisso dei comandi `/app`; broker semplice `/user`, `/topic`, `/queue`. Non si usa un bearer token ottenuto dal login REST. [AuthChannelInterceptorAdapter.preSend](../server/src/main/java/com/gsc/bm/conf/ws/AuthChannelInterceptorAdapter.java), [WebsocketService.connect](../client-debug/src/app/service/websocket.service.ts).

## REST account

Le route in tabella sono relative a `/api/rest/v1` sul server, o `/rest` dal browser tramite proxy.

| Metodo e route | Input | Risposta/errore applicativo | Fonte |
|---|---|---|---|
| POST `/sign-in/validate` | `{username,password}` | boolean; false anche se username già connesso, e durante l'attesa per troppi errori (DE-1b, sotto); non crea sessione | [UserLogInController.validateCredentials](../server/src/main/java/com/gsc/bm/api/rest/users/UserLogInController.java) |
| GET `/sign-up/users/{username}/available` | username nel path | boolean | [UserSignUpController.isUsernameValid](../server/src/main/java/com/gsc/bm/api/rest/users/UserSignUpController.java) |
| GET `/sign-up/mail/{mail}/available` | email nel path | boolean | stesso controller, `isEmailValid` |
| POST `/sign-up/verify` | `{username,email}` | corpo vuoto; AuthenticationException → 409 | stesso controller, `sendVerificationMail` |
| POST `/sign-up/register` | `{username,password,email,code}` | corpo vuoto; AuthenticationException → 409 | stesso controller, `completeRegistration` |

**V:** il client [SignUpComponent.checkUsernameAvailability/checkEmailAvailability](../client-debug/src/app/connection/sign-up/sign-up.component.ts) chiama `/sign-up/...`, omettendo `/rest`. Questi URL non corrispondono alle regole del proxy incluso. Invio verifica e registrazione usano invece `/rest/sign-up/...`.

**DE-1b.** Con `app.registration.enabled=false` (profilo `online`) ogni rotta sotto `/sign-up` risponde 404; il preflight CORS risponde 403.
Con `app.login-throttle.enabled=true` (profilo `online`) dopo 5 password sbagliate di fila un account registrato aspetta 5 s, poi il doppio a ogni
errore, fino a 5 minuti; REST e CONNECT contano insieme e un accesso riuscito azzera. Durante l'attesa la risposta è quella di una password
sbagliata (`false`; frame ERROR del CONNECT identico) e la password non si controlla. Soglie: [rapporto](reports/de/de-1b.md).

## REST log

| Metodo e route | Payload/risposta | Protezione esplicita nel controller |
|---|---|---|
| GET `/logs/back/games/qty` | numero record | Nessuna annotazione metodo |
| GET `/logs/back/games/open` | lista GameLogRecord STARTED/IN_PROGRESS | `isAuthenticated()` |
| GET `/logs/back/games/drain` | byte di JSON, `application/octet-stream` | `isAuthenticated()` |
| DELETE `/logs/back/games/delete` | cancella tutti i record, restituisce true | `isAuthenticated()` |
| POST `/logs/client/web/` | `{timestamp,additional:[...],message}`; nessun corpo risposta; 413 oltre 2 KB di corpo, 507 se è una riga nuova oltre 10.000 (DE-1b, `app.client-log.*`) | Nessuna: limiti al posto dell'autenticazione |
| GET `/logs/client/web/qty` | numero record | Nessuna annotazione metodo |
| GET `/logs/client/web/drain` | byte di JSON, `application/octet-stream` | `isAuthenticated()` |
| DELETE `/logs/client/web/delete` | cancella tutti i record, true | `isAuthenticated()` |

Fonti: [GameLogsController](../server/src/main/java/com/gsc/bm/api/rest/panel/GameLogsController.java), [WebClientLogsController](../server/src/main/java/com/gsc/bm/api/rest/panel/WebClientLogsController.java). `drain` esporta e **non elimina**. L'ingestione client non salva se `log.db=N`. HTTP Basic usa un account in memoria configurato separatamente; non c'è `hasRole('ADMIN')` sui metodi. [HttpSecurityConfig](../server/src/main/java/com/gsc/bm/conf/http/HttpSecurityConfig.java). Il comportamento effettivo dei filtri e gli status HTTP del framework non sono stati misurati.

## STOMP: comandi e risposte

Tutti i comandi sotto riportati richiedono il prefisso `/app`. Le destinazioni `@SendToUser` sono riportate come dichiarate nel server; il client si sottoscrive usando `/user/{username}` seguito dalla destinazione. Questa particolare convenzione e la risoluzione delle variabili nei `@SendToUser` devono essere provate con il runtime, senza assumere che la semplice corrispondenza testuale basti.

| Comando | Corpo | Risposta/notifica | Fonte |
|---|---|---|---|
| `/connections/users/tell/me` | vuoto | broadcast `/topic/connections/users`: insieme UserSessionInfo | [PresenceEventListener](../server/src/main/java/com/gsc/bm/api/ws/PresenceEventListener.java) |
| `/user/{username}/account` | vuoto | user `/account/data`: UserAccountInfo o null | [UserController](../server/src/main/java/com/gsc/bm/api/ws/UserController.java) |
| `/user/{username}/deck` | UserGuiDeck JSON | salva/sovrascrive, restituisce account a user `/account/data` | stesso controller |
| `/user/{username}/deck/delete` | UserGuiDeck (usa deckId) | elimina, restituisce account | stesso controller |
| `/game/quick/1vCom/join` | playerId, stringa semplice; header STOMP `category` (SB-29) e `level` (SB-30a) facoltativi | user `/game/quick/1vCom/ready`: gameId | [QuickGameQueuesController](../server/src/main/java/com/gsc/bm/api/ws/QuickGameQueuesController.java) |
| `/game/quick/1v1/join` | playerId stringa; header `category` facoltativo | `/user/queue/game/quick/1v1/ready`: gameId privato ai due partecipanti quando coda completa (I17a) | stesso controller |
| `/game/quick/ffa/join` | playerId stringa; header `category` facoltativo | `/topic/game/quick/ffa/joined`: lista QueuedPlayer (senza la categoria); `/user/queue/game/quick/ffa/ready` privato ai partecipanti se completa | stesso controller |
| `/game/quick/ffa/join/com` | vuoto | stessa lista joined e ready privato FFA; aggiunge un computer a Normale (SB-30a); solo da un umano in coda FFA, altrimenti nulla (QI-3a) | stesso controller |
| `/game/quick/ffa/start` | vuoto | `/user/queue/game/quick/ffa/ready`: gameId se almeno 2 e almeno un umano; aggiornamento joined; solo da un umano in coda FFA, altrimenti nulla (QI-3a) | stesso controller |
| `/game/open/1vCom/join/{username}/{deckId}` | ignorato dal metodo; header STOMP `level` facoltativo (SB-30a) | user `/game/open/1vCom/ready`: gameId | [OpenGameQueuesController](../server/src/main/java/com/gsc/bm/api/ws/OpenGameQueuesController.java) |
| `/game/{gameId}/move` | Move JSON | `/topic/game/{gameId}/move`: testo; dopo risoluzione `/topic/game/{gameId}/update`: gameId | [GameController.makeYourMove](../server/src/main/java/com/gsc/bm/api/ws/GameController.java) |
| `/game/{gameId}/{playerId}/view` | vuoto | user `/game/{gameId}/view`: ClientGameView | stesso controller, `getGameView` |
| `/game/{gameId}/{playerId}/leave` | vuoto | nessuna risposta esplicita | stesso controller, `leaveGame` |

**V:** `IllegalMoveException` nei metodi di `GameController` viene inviata a user `/illegalMove` come testo. Le eccezioni generiche non hanno un contratto applicativo uniforme. I metodi delle code possono restituire null quando non c'è una partita pronta; non sono risposte JSON con stato formalizzato.

## Carriere

Contratto di CA-0f F2 e F3 ([DC12 e DC17](ca-plan.md#decisioni)). Il server è l'autorità sul giro: il client manda azioni e riceve lo stato salvato;
da F3 le partite della carriera sono partite vere, create e lette dal server.
Il nome dell'account è sempre quello del principal, mai del percorso o del corpo. Fonti:
[CareerController](../server/src/main/java/com/gsc/bm/api/ws/CareerController.java),
[CareerService](../server/src/main/java/com/gsc/bm/career/CareerService.java), [CareerMatches](../server/src/main/java/com/gsc/bm/career/CareerMatches.java), tabelle `CAR001_PROGRESS` e `CAR002_MATCHES`
([V005](../server/src/main/resources/db/application/V005__careers.sql), [V006](../server/src/main/resources/db/application/V006__career_match_outcome.sql)).

| SEND | Corpo | Risposta privata |
|---|---|---|
| `/app/career/list` | ignorato | `/user/queue/career/list`: `[{id, titolo, versione, giocabile, motivo?}]` |
| `/app/career/{id}/open` | ignorato | `/user/queue/career/state` |
| `/app/career/{id}/act` | `{"revision": n, "azione": {"tipo": …}}` | `/user/queue/career/state` |

Queste cinque destinazioni sono le sole aperte; `{id}` ha solo minuscole, cifre e trattini singoli. Ogni altra destinazione sotto
`career`, comprese `play` e gli esiti, è rifiutata come le altre non previste: «Gioca» è l'azione `gioca` di `act` (sotto).

**Elenco (F3, DC17 (5)).** `giocabile` dice se la carriera si può giocare; se no, `motivo` dice perché (modificatori di incontro che il gioco
non applica ancora, personaggi senza starter nel set, R01 2.5) e manca quando è giocabile. Oggi `prova` e `tutorial` sono giocabili, `principale`
no. Il legame personaggio→starter è `tools/carriere/cast.json`, nel jar come `career-cast/cast.json` e letto all'avvio; uno starter che non è
vivo è scartato con un errore nel log.

**Risposta di `state`:** `{carriera, versione, impronta, revision, stato, eventi, partita?}`. `impronta` è lo SHA-256 del file del pacchetto: il pacchetto
non si trasmette, il client lo ha dalla build. `stato` è `{giro, account}` e `eventi` l'elenco della mossa, con la forma del motore
([tracce](../tools/carriere/tracce/README.md)); la schermata si calcola dal pacchetto e dallo stato. `partita` (F3) è l'ultima partita giocata
nella carriera, assente se non ce n'è: `{gameId, inCorso, giro, nodo, passo, tentativo, alleato, mazzo, modo, livello}` e, a partita finita,
`esito` (`vittoria`, `sconfitta`, `pareggio`, `forfait`, `riavvio`), `turni` (turni del giocatore), `valida` e `motivo` (`valida`, o perché
non lo è).

**Azioni** (nomi e campi delle tracce): `nuovoGiro`, `entra` (`nodo`), `avanti`, `salta`, `scegli` (`indice`), `scegliGiocatore` e
`scegliCatena` (`chi`), `ritenta`, `achievement` (`id`, solo quelli dell'interfaccia: oggi `al-suo-posto`). `vinci` e `perdi` non esistono
per il client: l'esito di una partita lo registra il server.

**`gioca` (F3, DC12, R01 2.5).** `{"tipo": "gioca", "mazzo"?: "id"}` sulla schermata di una partita (o di un duello di una catena, scelto chi
gioca) crea una partita vera: `career1vCom` con un avversario, `careerFfa` con due o più. L'umano gioca il personaggio che il motore risolve,
con il suo starter (prestato anche se l'account non lo ha ancora) o, con `mazzo`, un mazzo salvato dell'account per quel personaggio conforme a
R02; ogni avversario è un computer con il proprio starter, a livello fisso: Normale, Facile nel tutorial (CA-1m, R01 e R03 2.7). La risposta è lo stato a `revision` + 1 con `partita`
in corso; la partita si gioca poi come le altre, con `partita.gameId` (sottoscrizioni e mosse come in quick, ripresa con `resume`).
Finché la partita è in corso ogni azione della carriera, `gioca` compreso, è `in-partita`; per giocare la successiva il client esce prima
dalla partita finita (`leave`), come dopo una quick.

**Esito.** Il client non lo dice mai. Quando l'OUTCOME della partita è nell'archivio, il server lo legge: vince se il giocatore è il vincitore;
sconfitta, pareggio, uscita e tempo scaduto (`forfait`) sono «perdi». Scrive una volta in `CAR002_MATCHES` esito, fine, turni del giocatore
(una propria mossa accettata seguita da un turno risolto) e validità (almeno 3 turni e livello almeno Normale: una partita non valida fa
comunque avanzare la storia; nel tutorial, coi computer Facili, è valida la sola vittoria con almeno 3 turni, che dà solo i fatti di prima
vittoria, mentre sconfitte e pareggi non sono validi, R06a 2.7) e, nella stessa transazione, muove il giro e alza `revision`; poi manda il nuovo stato su
`/user/queue/career/state`. Ogni partita è un tentativo: un ritento o il duello successivo di una catena è una partita nuova. Una partita
chiusa da un riavvio del server (R06) non ha esito: la riga è chiusa come `riavvio`, il giro resta alla partita e il tentativo non si conta.
In `CAR002_MATCHES.T_DECK` c'è l'id dello starter o `salvato:` seguito dall'id del mazzo.

**Revisione.** La prima apertura crea il giro a `revision` 1; ogni azione accettata la aumenta di uno, anche se non cambia la schermata. Un'azione
con un'altra revisione (vecchia, doppia, insieme a un'altra) è un conflitto e non cambia nulla: il client riapre.

**Errore**, sullo stesso canale: `{carriera, errore: {codice, motivo}}`; lo stato salvato non cambia.

| Codice | Quando |
|---|---|
| `non-disponibile` | carriera che non c'è o nascosta |
| `non-aperta` | `act` prima del primo `open` |
| `in-partita` | azione mentre la partita della carriera è in corso (F3) |
| `conflitto` | revisione diversa da quella salvata, o giro salvato con un'altra versione del pacchetto: si riapre |
| `richiesta` | corpo o azione malformati, azione sconosciuta (`vinci` e `perdi` comprese) |
| `rifiutata` | mossa non lecita in questo stato, achievement non dell'interfaccia; `gioca` fuori da una partita, in una carriera non giocabile, con un mazzo di un altro personaggio o non conforme, o con una partita di quick ancora aperta |
| `errore` | guasto del server, per esempio il database |

**Versione salita.** `open` porta il giro salvato con un'altra versione (o impronta) del pacchetto a quella corrente, alza `revision` e lo registra
nel log: riprende dall'inizio del nodo corrente, con segni, visti, vinti e persi filtrati agli id che esistono; se il nodo non c'è più torna
alla mappa con le destinazioni salvate ancora valide; se non ce ne sono comincia un giro nuovo. Un giro finito resta finito; i fatti
dell'account non si toccano. `eventi` può portare ciò che annunciano i passi prima della prima schermata del nodo.

**«Prova».** La carriera `prova` non è nell'elenco ed è `non-disponibile` finché `app.careers.prova-visible` non è `true`: lo è nei profili
`local` e `test`, altrove no (DC17).

## Flusso ordinario ricostruito

**V:** `SignInComponent` verifica via REST → `WebsocketService.connect` apre STOMP → sottoscrive presenza/account e richiede dati → `joinGame` sottoscrive ready e invia join → riceve gameId → `subToGame` sottoscrive move/update/view/illegalMove → richiede vista → invia mossa → dopo update richiede nuovamente la vista completa. Non riceve patch incrementali né un numero di versione. Fonti: [SignInComponent](../client-debug/src/app/connection/sign-in/sign-in.component.ts), [WebsocketService](../client-debug/src/app/service/websocket.service.ts).

**Aggiornamento I17a/I17b:** ready quick 1v1 e FFA è inviato su destinazioni private ai soli partecipanti umani. Il client consuma quel ready e annulla le sottoscrizioni della coda; i vecchi topic ready sono negati. Presenza include i campi del [UserSessionInfo](../server/src/main/java/com/gsc/bm/service/session/model/UserSessionInfo.java), incluso sessionId; `QueuedPlayer` espone playerId e human.

## Modelli di messaggio

Mossa esemplificativa, con valori segnaposto: non è stata inviata al server.

```json
{
  "playedCardName": "nome GUI della carta in mano",
  "playerId": "giocatore",
  "targetId": "SELF",
  "gameId": "id-partita",
  "choices": {"TARGET_ITEM": "nome GUI oggetto"}
}
```

**V:** `choices` usa chiavi `DISCARD_ONE` e `TARGET_ITEM`; può essere null per carte senza scelta. La risposta di una mossa include `moveReport`, mappa SELF/OPPONENT di liste di stringhe, e il getter booleano void. Solo con le regole del playground (profilo `bozza`, D50) una mossa risolta può avere due campi opzionali, in sola lettura e assenti con le regole vive (SB-16f0, D56): `voidReason` (oggi solo `a terra`) e `search` (`card`, binding cercato; `found`; `revealed`, la carta trovata e mostrata a tutti, assente se non trovata; `copy`, da SB-16g 2a, l'id della carta trovata che da lì si mostra a faccia in su nella mano, assente se la ricerca fallisce; una ricerca non cerca oggetti, D70). Un comando che li contiene è rifiutato come gli altri campi non ammessi.

**Campi della 1.6 (SB-16i, D97, D102), solo con le regole del playground.** Il comando della mossa può portare `searchChoice`, facoltativo: il binding scelto fra i due nomi di una carta «Annuncia X o Y». Deve essere un testo non vuoto (altrimenti «Invalid search choice»); il motore controlla che sia stampato sulla carta giocata («the card does not announce …») e che abbia una copia nel mazzo («no copy of … in the deck»). Senza il campo si cerca il primo nome stampato con una copia. Con le regole vive un comando che lo contiene è rifiutato su `/user/queue/illegalMove` con «no search choice with these rules» (fino a SB-16i «Unexpected move field»). Il campo è in sola scrittura: nessuna vista lo mostra, nemmeno `pendingMove`. Una mossa risolta può avere in più, in sola lettura: `search.announced`, i due nomi annunciati in ordine stampato quando la carta ne annuncia due (`search.card` è il nome scelto, `found`, `revealed` e `copy` come sopra; con un nome solo il campo manca); `ahead`, booleano, solo per le carte con «Gioca d'anticipo» (vero se la mossa si è risolta in un gruppo di velocità prima della mossa del bersaglio); `plays`, solo per le carte con «Rincara», le giocate precedenti della carta da parte del suo autore. Tutti mancano con le regole vive. [Rapporto](reports/set-base/sb-16i-client-report.md).

L'ID della partita nel body viene usato per scegliere il motore; quello nel path per i topic. Non c'è un confronto fra i due. [Move](../server/src/main/java/com/gsc/bm/model/game/Move.java), [GameController](../server/src/main/java/com/gsc/bm/api/ws/GameController.java).

| DTO | Campi significativi |
|---|---|
| ClientGameView | gameId; players: mappa ID→vista; resolvedMoves; timeBasedEffects: ID→string[]; over; winner (ID o `NONE`) |
| ClientSelfPlayerView | playerId, character, cardsInHand: Card[], deck: numero; `revealed`, `lastTokenCopies` e `searchable` facoltativi (sotto) |
| ClientOpponentView | playerId, character, cardsInHand: numero, deck: numero; `revealed` facoltativo (sotto); `level` solo per un computer con livello (SB-30b V3, sopra) |
| ClientCharacterView | name, itemsSize, items, resources, statuses, immunities, timers, sprite; **non ha dead**; `plays` facoltativo (sotto) |
| RevealedCardView (SB-16g 2a) | copy: numero, card: Card, turn: numero; slot: numero solo nella propria vista |
| Card | name, bindingName, effect HTML, flag item/basicAction/lastResort/characterBound, boundToCharacter, priority, cost, canTarget; AbstractCard aggiunge image/sprite |
| UserAccountInfo | username, email, role, decks, collection |
| UserGuiDeck | deckId, character: CharacterCardView, basicActionCard, lastResortCard, characterBoundCards[], regularCards[] |

**Carte scoperte e gettoni di vulnerabilità (SB-16g 2a, D58, D64, D66, D69), solo con le regole del playground.** `revealed` elenca le carte trovate da una ricerca e mostrate a faccia in su nella mano, per tutti: è una vista di ciò che tutti hanno visto. Una carta smette di essere mostrata quando il proprietario gioca una carta con il suo nome (quella o un'altra copia) o quando quella copia esce dalla mano. `copy` è il suo id (lo stesso di `search.copy`), `turn` il turno in cui è stata trovata, `slot` l'indice in `cardsInHand`, solo per il proprietario. La mano avversaria resta un numero, che comprende le carte scoperte; nient'altro della mano o del mazzo è pubblico. Gli stati di un gettone di vulnerabilità (`statuses`, nome `Vulnerable`, uno per tipo di danno) hanno campi in più: `exposure` (l'id del gettone, comune ai suoi stati e uguale a `copy` della carta trovata dalla stessa ricerca), `factor` e `untilPlayed`, il nome della carta che lo toglie quando il proprietario ne gioca una, con `lastsForTurns` null (nessun timer). D71–D72: il gettone cade dopo gli effetti del fine turno della giocata omonima; la ricerca fallita non crea gettoni. Se il nome non è più né in mano né nel mazzo, `lastsForTurns` vale 0 nella vista prima del turno residuo intero: indica la scadenza al prossimo fine turno. Solo nella propria vista `lastTokenCopies` elenca i nomi legati a gettoni con una copia in mano e nessuna nel mazzo: serve all’avviso prima dello scarto e non espone il mazzo agli avversari. Tutti questi campi mancano quando sono vuoti, quindi sempre con le regole vive. [Rapporto](reports/set-base/sb-16g-2a-report.md).

**Scelta della ricerca e contatore delle giocate (SB-16i, D97, D102), solo con le regole del playground.** Solo nella propria vista `searchable` è una mappa dal binding di ogni carta in mano che annuncia due nomi alla lista dei nomi annunciati con almeno una copia nel proprio mazzo, nell'ordine stampato sulla carta: dice solo quali nomi hanno una copia, non l'ordine del mazzo né il numero di copie. Una lista di due nomi è la scelta che il client propone; di uno, il nome che si cercherà comunque; vuota, una ricerca che fallirà. La vista di un avversario non l'ha mai. In `ClientCharacterView`, per tutti, `plays` è il contatore pubblico delle giocate del personaggio nella partita, mosse annullate comprese, per titolo (nome della carta in minuscolo): il client lo mostra accanto alla last resort («Rincara»). Con le regole del playground `plays` c'è sempre (vuoto prima della prima giocata, così il client può dire «mai giocata»), `searchable` solo se una carta in mano annuncia due nomi; con le regole vive mancano entrambi. [Rapporto](reports/set-base/sb-16i-client-report.md).

Fonti: [ClientGameView](../server/src/main/java/com/gsc/bm/service/view/model/client/ClientGameView.java), [ClientCharacterView](../server/src/main/java/com/gsc/bm/service/view/model/client/ClientCharacterView.java), [Card](../server/src/main/java/com/gsc/bm/model/cards/Card.java), [UserGuiDeck](../server/src/main/java/com/gsc/bm/service/account/model/UserGuiDeck.java).

## Divergenze e limiti verificati

- Il tipo client [Player](../client-debug/src/app/model/player.ts) dichiara `deckSize`, il server manda `deck`. Il tipo [Character](../client-debug/src/app/model/character.ts) richiede `dead` e `bindingName`, ma la vista di partita server non li contiene; `GameService.opponents` filtra proprio su `dead`.
- Il tipo client [Card](../client-debug/src/app/model/card.ts) omette `bindingName` e `item` pur ricevendo dati usati nei mazzi. Le risposte sono assegnate via JSON.parse senza validazione runtime.
- BattleScene.handleDropEvent (`client-debug/src/app/client-phaser/scnenes/battle/battle-scene.ts`, non più presente) manda `choices:null` per carte ordinarie anche quando serve TARGET_ITEM; UI_Item (`client-debug/src/app/client-phaser/scnenes/battle/model/ui-item.ts`, non più presente) usa il nome item come target anziché il suo proprietario. Il client debug costruisce invece TARGET_ITEM in [CardInHandComponent.playThis](../client-debug/src/app/client-debug/card-in-hand/card-in-hand.component.ts).
- (Storico, superato da I06 e da [QI-3a](#sicurezza-del-filo-qi-3a).) I comandi usano username/playerId scelti dal client, senza legame al principal. L'autenticazione CONNECT non garantisce autorizzazione su account, partita, bersagli e sottoscrizioni. [WebSocketAuthorizationSecurityConfig](../server/src/main/java/com/gsc/bm/conf/ws/WebSocketAuthorizationSecurityConfig.java).
- Non risultano idempotency key, sequence number, versione turno, timeout di richiesta, retry applicativo o recupero sessione in [WebsocketService](../client-debug/src/app/service/websocket.service.ts). Il numero `turn` del motore non compare in ClientGameView.
