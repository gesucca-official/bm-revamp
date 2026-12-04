# CA-0f, F3 — Partite vere

**Esito: fatto e chiuso il 4 dicembre 2026, in attesa della revisione; aperte le domande 5 e 6.** «Gioca» crea sul server una partita vera (`career1vCom` o
`careerFfa`) con l'alleato che il motore risolve, il suo starter o un mazzo salvato conforme a R02, e i computer col proprio starter a
Normale. Il server legge l'esito alla fine della partita, scrive una volta esito, turni del giocatore e validità in `CAR002_MATCHES` (V006) e
muove il giro nella stessa transazione; un riavvio non dà esito né conta il tentativo. Regolamento **2.5**, Set Base **1.0.6**.
**Ripresa del 4 dicembre 2026** ([DC24](../../ca-plan.md#decisioni)): `AccountToolTest` alla versione 6 e `Test` verde; il cast entra
nell'immagine Docker e `prova.py` segue la V006 (20 su 20); manifest PASS; jar con cast e V006; client verde salvo `VerifyLifecycle` 1366×768, rosso noto R28.
`CareerContextTest`, scritta in F3 e mai eseguita prima, si fermava alla riga 282 (`richiesta` dove `docs/api.md` dà `in-partita`):
corretta con la risposta del proprietario alla domanda 4, ora è verde per intero (partita giocata fino alla sconfitta, 16 turni, valida;
riavvio a metà chiuso come `riavvio`, tentativo 1). Nel secondo contesto completo è caduta
`LiveNoHiddenInformationTest.maestroOnTheLivePathWithItsMemoryAcrossCopies` (anti-barare del Maestro, SB-30b V2), verde nella suite `Test`,
nel primo contesto e in 5 esecuzioni da sola sullo stesso codice di prodotto. La variazione viene dal tempo; se ci sia una posizione in cui
la memoria del Maestro diverge davvero fra le due copie resta da capire («Rossi»). Il proprietario ha deciso (domanda 7) che la voce va
nel registro, scritta dalla regia, F3 si chiude e la diagnosi va a un blocco breve del Set Base.

## Stato del lavoro

- 3 dicembre 2026, preliminare: `git fetch`, main avanti di 8 su origin/main, origin senza commit mancanti; base `1cc16ea` (dopo `f4057ba`).
  Letture: contratto, Ripartenza, CA-0f (§4, §5, §9, DC12), F2, EC-1 §1 e §9, DC17, DC19, aree, CONTRIBUTING.
- Diagnosi: `DestinationPolicy` (fuori perimetro) apre solo `list`, `open` e `act`: «Gioca» passa da `act` per non uscirne.
- Modifica: regolamento 2.5 e Set Base 1.0.6 coi file che ne seguono, V006, cast nel jar, giocabilità, partite e esito, archivio, prove,
  documenti. Compilazione col solo `javac` finché un'altra verifica Maven era in corso.
- Verifica: Maven libero (nessun processo Java), suite `Test -Offline`, prove delle carriere ripetute, mutazioni. Le verifiche esclusive
  (contesto completo, manifest, jar, client) attendono il turno del proprietario.
- 4 dicembre 2026, ripresa dopo lo STOP 2 con [DC24](../../ca-plan.md#decisioni): `git fetch`, main avanti di 3 su origin/main, origin
  senza commit mancanti; base `cd5ec81`. `AccountToolTest` alla versione 6 (DC24 (1)), `Test -Offline` verde. Deploy: cast nell'immagine,
  `prova.py` sulla V007 simulata; 20 su 20 con un lanciatore per git 2.24 (sotto, «Verifiche»). Poi le verifiche esclusive, una alla volta.
- Stesso giorno: domanda 4 risolta dal proprietario, riga 282 corretta; secondo contesto completo, poi i manifest. Rosso nuovo del Maestro:
  diagnosi (5 esecuzioni da solo, lettura del limite di tempo e del diff di F3), poi STOP 3.

## Cosa cambia

| File | Contenuto |
|---|---|
| `docs/game-rules.md` 2.5, `tools/set-catalog/set_catalog.py` → `docs/sets/base.md` 1.0.6 | R01: le partite di carriera, chi gioca e con che mazzo, i computer col proprio starter, Normale fisso, quando non si gioca; R03: il livello delle partite di carriera. Il set richiede la 2.5, nessuna carta cambia |
| generati e copie | `docs/rules-catalog.json`, `docs/sets/manifest.json`, copie in `client-debug/src/assets/docs/`, PDF di stampa e manifest (`output/pdf/botte-micidiali-carte*`, `-starter*`), versioni attese in `MatchArchiveTest`, tre script CLI, `tools/print-cards/test_generator.py`, `docs/setup.md` |
| `db/application/V006__career_match_outcome.sql`, `ApplicationDatabase` | `N_REWARDS` (falso per `prova`); al più una partita aperta per account e carriera; identità fissa; esito scritto una volta, intero (cinque valori, `riavvio` mai valido); riga chiusa mai cancellata |
| `server/pom.xml` | `tools/carriere/cast.json` nel jar come `career-cast/cast.json` |
| `career/CareerCast` | all'avvio, personaggio → starter (solo `id` e `starter`); uno starter non vivo è scartato con un errore nel log |
| `career/CareerPlayability`, `CareerService` | `giocabile` e `motivo` nell'elenco; `partita` nello stato; `in-partita` durante la partita |
| `career/CareerMatches`, `CareerMatchRepository`, `CareerMatch`, `CareerOutcome` | «Gioca», chiusura all'OUTCOME durevole, chiusura all'avvio, passata periodica; esito, turni e validità come funzioni pure degli eventi |
| `api/ws/CareerController` | `act` con `{tipo: "gioca", mazzo?}` va a `CareerMatches` |
| `service/factories/*` | `craftCareerAlly`, `craftCareerComputer`, `craftCareerGame` (id dei computer distinti) |
| `service/session/MatchArchiveService`, `GameSessionServiceImpl`, `GameLoggingServiceImpl` | `career*` archiviate nei tre punti come quick; `configuration.career` nell'INITIAL; avviso all'OUTCOME durevole |
| `docs/api.md`, `docs/match-archive.md` | `gioca`, `partita`, `in-partita`, `giocabile`/`motivo`, esito e tentativi; tipi e contesto della carriera nell'archivio |
| ripresa: `AccountToolTest` | versione massima 6, versioni inserite 6 e 7 ([DC24](../../ca-plan.md#decisioni) (1)) |
| ripresa: `deploy/server.Dockerfile`, `.dockerignore`, `deploy/prove/prova.py` | il cast nella fase di build e nel contesto; migrazione simulata dalla 6 alla 7 |
| ripresa: `docs/aree-protette.md`, `docs/orchestrazione-lavoro.md` | due righe nella [partita viva](../../aree-protette.md#partita-viva) (carriere, archivio); punto 2 dell'allineamento col cast |

## Attesi cambiati

- **Conteggio delle migrazioni, da 5 a 6** ([DC17](../../ca-plan.md#decisioni) (3), come nel prompt): `ApplicationSchemaTest`,
  `SetBaseDecksMigrationTest` (due volte), `MatchArchiveRecoveryTest`, `MatchArchiveTest`, `CareerMigrationTest`.
- **Versioni del regolamento e del set** (2.4 → 2.5, 1.0.5 → 1.0.6), come chiede la riga regolamento-e-set: `MatchArchiveTest`, tre script
  CLI, `test_generator.py`.
- **Elenco delle carriere in `CareerServiceTest` e `CareerContextTest`:** in più `giocabile` (e `motivo` per `principale`). È il campo di
  DC17 (5) che il prompt chiede; lo dichiaro perché tocca un atteso di F2.
- **Nella ripresa:** `AccountToolTest.refusesAnotherSchemaVersionAndNeverMigrates`, versione massima da 5 a 6 ([DC24](../../ca-plan.md#decisioni)
  (1)); in `prova.py` gli attesi dello schema da 5/6 a 6/7, con la correzione del deploy approvata dal proprietario (sotto, «Decisione»).
- **`CareerContextTest`, riga 282:** da `richiesta` a `in-partita` per un `vinci` durante la partita, con la risposta del proprietario alla
  domanda 4 (sotto, «Decisione»), più il commento che rimanda a `docs/api.md`.

## Prove

| Classe | Prove | Che cosa |
|---|---|---|
| `CareerOutcomeTest` | 3 | esito per l'umano (vittoria, sconfitta, pareggio, forfait per uscita e tempo, forfait di un altro, riavvio); turni come funzione pura (mossa propria seguita da turno risolto; turni senza mossa, mosse altrui, mossa mai risolta non contano); validità (soglia 3, livello almeno Normale, il livello prima); premi |
| `CareerPlayabilityTest` | 3 | il cast del jar (cinque personaggi con starter); uno starter non vivo scartato; cast illeggibile; `prova` e `tutorial` giocabili, `principale` no col motivo intero; ogni modo in cui una partita nomina un personaggio (diretto, segno, «gli altri fra») |
| `CareerMatchesTest` | 4 | SQLite vero, sessioni, archivio e fabbriche veri. «Gioca» su partita-1: riga prima del primo evento, INITIAL con `configuration.career`, computer a Normale, LOG004 `career1vCom`; `in-partita` durante; uscita subito → forfait, 0 turni, non valida, giro alla sconfitta; ritento = tentativo 2, partita nuova, giocata fino alla fine (esito, fine e turni uguali agli eventi, lato giusto del giro). Riavvio a metà → `riavvio`, giro fermo, il prossimo è di nuovo il tentativo 1; riga mai avviata chiusa all'avvio; computer a 1 di salute → vittoria in un turno, non valida, la storia avanza. Trigger: una sola aperta, identità, esito intero, una volta, niente cancellazione, niente riga nata chiusa. Rifiuti senza effetti: `principale`, non aperta, schermata sbagliata, revisione vecchia, mazzo non testo, mazzo di un altro personaggio o inesistente; mazzo salvato di Mara → `salvato:mia` |
| `CareerContextTest` | +1 (verde dalla ripresa) | via STOMP: elenco con `giocabile`/`motivo`; `gioca` sulla prima partita della traccia; `in-partita` e `vinci` rifiutati durante; partita giocata fino alla fine, stato spinto dal server con esito e giro dal lato giusto; riavvio a metà della partita di un altro account: `riavvio`, revisione invariata, tentativo 1 |

`CareerMatchesTest` ripetuta tre volte: verde ogni volta, con la partita giocata vinta due volte e persa una (5, 8 e 14 turni del giocatore).

Mutazioni: [mutazioni.txt](ca-0f-f3/mutazioni.txt), con le prove che uccidono ciascuna; log in `%TEMP%\ca0f-f3-mut-*.log`.

## Verifiche

| Verifica | Esito |
|---|---|
| `git diff --check`, `check-links.py` (554 file, 0 link rotti), `check-rules.py` | puliti e verdi; «Regolamento 2.5 e Set Base 1.0.6 allineati» |
| `tools/print-cards`: `verify.py` sui due PDF, `test_generator.py` | verdi (14 prove) |
| `-Dtest=Career*Test` | verde, 44 |
| `./scripts/build.ps1 -Task Test -Offline` | server 1640, 23 saltati, **1 fallito: `AccountToolTest`** (sotto, «Rossi»); la suite si ferma lì, quindi il client di debug l'ho eseguito a parte con `-Task TestClient`: verde, 62 |
| mutazioni (esito, validità, turni, una volta) | **9 su 9 uccise** (più la base, verde): forfait ignorato, pareggio come vittoria, riavvio come pareggio, soglia a 2 turni, livello ignorato, mossa contata senza turno risolto, mosse altrui, `close` senza `T_OUTCOME IS NULL`, trigger `CAR002_OUTCOME_ONCE` spento; file ripristinati dalle copie |
| **Ripresa, 4 dicembre 2026** | |
| `./scripts/build.ps1 -Task Test -Offline` | verde: server 1640, 0 falliti, 23 saltati (`AccountToolTest` compresa); client di debug 62 |
| `-Task TestServerContext -Offline` (esclusiva) | **1862, 1 fallito, 23 saltati: `CareerContextTest`** riga 282 (sopra e «Rossi»); le altre due prove di `CareerContextTest` verdi; R27 non comparso; log `%TEMP%\ca0f-f3-context.log` |
| `python scripts/verify-match-manifests.py` (esclusiva, sui log del contesto appena eseguito) | `allChecks` PASS, regolamento 2.5: 12 partite del ciclo di vita, 12 al riavvio, 7 ordinarie |
| `-Task TestServerContext -Offline`, secondo giro dopo la domanda 4 | **1862, 1 fallito, 23 saltati:** `CareerContextTest` verde (3 su 3), R27 non comparso; **rosso nuovo `LiveNoHiddenInformationTest.maestroOnTheLivePathWithItsMemoryAcrossCopies`** («la memoria resta la stessa, punto 0 ==> array lengths differ, expected: <1097> but was: <1129>», riga 250); log `%TEMP%\ca0f-f3-context-2.log` |
| `verify-match-manifests.py` sul secondo contesto | `allChecks` PASS, regolamento 2.5, stessi conteggi |
| `LiveNoHiddenInformationTest` da sola, 5 volte (diagnosi) | 5 su 5 verdi; log `%TEMP%\ca0f-f3-lnhi-head-*.log` |
| `-Task Server -Offline` (esclusiva) | jar rifatto; contiene `career-cast/cast.json` e `db/application/V006__career_match_outcome.sql` |
| `client-web`: `Test`, `Build`, `Size` (`BM_OUT` in `%TEMP%\ca0f-f3-client`) | verdi: 490 prove; `Size` entro i limiti (JS gzip 405.868 B, texture 96,8% del tetto C4), `BASE_750` non toccato |
| `Verify` a 1366×768, 844×390, 1920×1080 (con `Serve` e `./scripts/dev.ps1 -Task Server -SeedAccounts` su un database in `%TEMP%`) | verdi tutte e tre: due partite fino all'esito per viewport (quattro a 1920×1080), legame, oggetto, trascinamento, tocco, riordino, rifiuto e controllo periodico veri |
| `VerifyLifecycle` 844×390 | verde |
| `VerifyLifecycle` 1366×768 | **rosso noto, voce R28:** `TimeoutError` su `.clock:not(.away)` in `clockText` (`verify-lifecycle.mjs:127`), stessa firma |
| `bash -n` sugli script di `deploy/` | puliti (7 script) |
| `python deploy/prove/prova.py` | **20 su 20 verdi**, con un lanciatore per git 2.24 (sotto); sulla base, stesso lanciatore, 16 su 20: rossi i due casi con la migrazione simulata dopo un rilascio rotto, il ritorno con migrazione e il ripristino, perché la V006 vera faceva già 6 versioni |
| build dell'immagine Docker | **non eseguita qui:** si prova sulla VM in DE-1e (tabella in `deploy/README.md`) |
| `git diff --check`, `check-links.py`, `check-rules.py` | puliti e verdi: 555 file, 0 link rotti; «Regolamento 2.5 e Set Base 1.0.6 allineati» |

**`prova.py` su questa macchina.** Il git del portatile è il 2.24, e `git init -b main` (dal 2.28), che `prova.py` usa per il repository
finto, esce con 129: senza aiuto i 20 casi sono rossi prima di qualsiasi controllo, anche sulla base. L'ho eseguito con un lanciatore
fuori dal repository (`%TEMP%\claude\s\690776694254\scratchpad\prova-git224.py`) che riscrive solo quella chiamata in `git init` più
`git symbolic-ref HEAD refs/heads/main`; gli script di `deploy/` usano solo `archive`, `cat-file`, `fetch`, `ls-tree`, `merge-base` e
`rev-parse`, che il 2.24 ha. DE-1d l'aveva eseguito su un'altra macchina. Log in `%TEMP%\ca0f-f3-prova.log` e `ca0f-f3-prova-base.log`.

## Rossi

- **`AccountToolTest.refusesAnotherSchemaVersionAndNeverMigrates`, causato da V006: chiuso nella ripresa.** Massima 6, versioni inserite
  6 («modified») e 7 («future»), riga «CA-0f F3: V006» ([DC24](../../ca-plan.md#decisioni) (1)); `Test` verde.
- **`CareerContextTest.aMatchOfTheTrialCareerIsPlayedOnTheServerAndARestartGivesNoOutcome`, nuovo, di F3: chiuso con la domanda 4.**
  «expected: <richiesta> but was: <in-partita>» alla riga 282. `CareerService.act` controlla la partita aperta prima di leggere l'azione, quindi durante
  la partita anche `vinci` è `in-partita`: è il contratto di `docs/api.md` e della scelta 2, e la prova non lo segue. Deterministico, non
  dipende dal caso; sulla base `cd5ec81` prova e codice sono gli stessi (la ripresa non tocca `career/**`). Correzione proposta
  (domanda 4): atteso `in-partita`. Non l'ho provata nemmeno a parte: la modifica temporanea del file, fuori dal perimetro, è stata
  rifiutata dal controllo dei permessi, giustamente. Dopo la risposta del proprietario, atteso `in-partita`: verde per intero.
- **`LiveNoHiddenInformationTest.maestroOnTheLivePathWithItsMemoryAcrossCopies`, nuovo e intermittente: al registro e al Set Base (domanda 7).** Nel secondo
  contesto completo la memoria del Maestro, al punto 0, ha lunghezze diverse nelle due copie (1097 e 1129 byte). Verde nella suite `Test`
  e nel primo contesto della ripresa, verde 5 volte su 5 da sola; fra il primo e il secondo contesto è cambiata solo la riga 282 di
  `CareerContextTest`. Diagnosi: la prova ricava le posizioni da partite giocate attraverso `GameSessionServiceImpl`, che dà al Maestro il
  limite di tempo vivo (`MaestroPolicy.LIVE_LIMIT_NANOS`, 800 ms, controllato prima di ogni mondo); quindi quali posizioni nascono dipende
  dal carico della macchina, mentre il confronto delle due copie gira senza limite. F3 non tocca questo percorso: aggiunge
  `craftCareerAlly`, `craftCareerComputer` e `craftCareerGame` e allarga la condizione dell'archivio a `career*`, e la prova usa
  connessioni e registro finti. Non spiegato: se in qualche posizione la memoria diverga davvero fra copia uguale e copia col nascosto
  cambiato (un difetto dell'anti-barare) o sia un effetto della prova. Non l'ho riprodotto sul commit prima di F3: da sola non cade
  nemmeno sul codice attuale, quindi un giro sulla base senza carico non dimostrerebbe nulla. Area del Set Base (Maestro, SB-30b V2):
  domanda 7. Fuori dal perimetro: la voce del registro la scrive la regia.
- Rossi noti: R27 non comparso nel contesto (`QuickDuelCliTest` 11 su 11); R28 comparso in `VerifyLifecycle` 1366×768, stessa firma (verde a 844×390).

## Non verificato

- La build dell'immagine Docker col cast: sulla VM in DE-1e.
- **`careerFfa`** provata solo dalla fabbrica e dal codice comune: la «prova» e il tutorial giocabili hanno solo duelli, salvo il terzo incontro
  del tutorial («gli altri fra»), non giocato nelle prove.
- Un duello di una **catena**: il codice c'è (`scelto` e `avversario` della vista), nessuna carriera giocabile oggi ne ha una.
- Due server sullo stesso database: non è uno scenario del progetto (come in F2).

## Scelte prese

1. **«Gioca» è un'azione di `act`**, non `/app/career/{id}/play`: `DestinationPolicy` è fuori dal perimetro e apre solo cinque destinazioni.
   La risposta arriva sullo stesso canale dello stato. È una domanda (sotto).
2. **Il giro non si muove durante la partita:** ogni azione è `in-partita`. «Gioca» alza la revisione e scrive la riga nella stessa
   transazione; l'esito la alza di nuovo e il server spinge lo stato su `/user/queue/career/state`.
3. **Per la partita successiva si esce dalla finita** (`leave`), come dopo una quick: la sessione tiene l'umano sulla partita finché non
   esce, e «Gioca» lo rifiuta prima. Il client dovrà farlo dopo l'esito.
4. **`T_DECK`** è l'id dello starter o `salvato:<id>`; `J_OPPONENTS` è `[{personaggio, starter, playerId}]`.
5. **Validità:** `T_VALIDITY_REASON` vale `valida` se valida, altrimenti il motivo («meno di 3 turni del giocatore», «livello sotto
   Normale», «riavvio server»). Il livello si controlla prima dei turni.
6. **Riavvio:** la riga si chiude come `riavvio` con 0 o più turni contati, `N_VALID` 0; il conteggio dei tentativi esclude `riavvio`.
7. **Una partita non avviata** (errore fra la riga e il primo evento) cancella la sua riga aperta; un arresto in quel punto la lascia aperta e
   l'avvio la chiude come `riavvio`.
8. **Esito durevole:** la carriera ascolta l'archivio («OUTCOME in SQLite»), su un proprio thread; una passata ogni 5 s
   (`app.careers.sweep-ms`) riprende un avviso perso; lo stesso codice all'avvio chiude come `riavvio` le righe senza OUTCOME.
9. **`customSeats`** (solo Maestro) non tiene conto del mazzo salvato di carriera: le partite di carriera sono a Normale.

Nella ripresa:

10. **La riga dell'archivio** sta come riga a sé nella [partita viva](../../aree-protette.md#partita-viva): la tabella non ha un'area
    «Archivio delle partite» (in CA-0f §9 era solo una nota sulle versioni) e il codice dell'archivio è in `server/src/main`.
11. **Punto 2 dell'allineamento:** solo il cast, come proposto qui. I pacchetti, proposti per F1 in CA-0f §9, mancano ancora: domanda 5.
12. **`Serve`:** l'anteprima su 4320 attiva all'inizio (non mia) si è chiusa durante `Build`/`Size`, e il primo giro delle cinque Playwright
    è uscito subito con `ERR_CONNECTION_REFUSED` (log in `%TEMP%\ca0f-f3-client\senza-serve`). Ho avviato `Serve` io e rifatto le cinque. `Verify` chiede anche il server locale con gli account di prova (il suo commento in testa),
    che nel secondo giro mancava («Server non raggiungibile», log in `senza-server`): l'ho avviato con `BM_DATABASE_PATH` in `%TEMP%` e
    rifatto le tre `Verify`. Alla fine ho fermato server e anteprima: porte 8080 e 4320 libere.

## Cosa serve dopo F3

- **Istanza privata, corretto nella ripresa.** Qui avevo scritto che l'immagine aveva il cast perché viaggia nel jar: era sbagliato. Il jar
  lo prende da `../tools/carriere/cast.json` (`pom.xml`), ma `server.Dockerfile` copiava nella fase di build solo i pacchetti e il
  `.dockerignore` lasciava fuori il cast: il jar dell'immagine sarebbe uscito senza. Ora il Dockerfile copia `tools/carriere/cast.json` in
  `/src/tools/carriere/cast.json` e il `.dockerignore` lo ammette (`rilascia.sh` lo metteva già fra i sorgenti). `prova.py` simula la
  migrazione dalla 6 alla 7 (`V007__prova.sql`) e gli attesi dello schema seguono (6 prima, 7 dopo). La build vera dell'immagine si prova
  sulla VM in DE-1e.
- Il client (CA-0g) deve: chiamare `gioca`, seguire `partita.gameId` coi canali delle partite, uscire dopo l'esito, mostrare `motivo`.

## Righe proposte per la tabella delle aree (§9 di CA-0f)

- **Partita viva**, riga nuova: «`server/src/main/java/com/gsc/bm/career/**`, `tools/carriere/cast.json` o i pacchetti → `Test`,
  `TestServerContext` con lo scenario della «prova» (`CareerContextTest`), `verify-match-manifests.py`; il jar si rifà prima del client».
- **Archivio delle partite**, aggiunta: «i tipi `career1vCom`/`careerFfa` e `configuration.career` → `MatchArchiveTest`, `CareerMatchesTest`».
- **Allineamento fra le macchine**, punto 2: il jar si rifà anche se cambia `tools/carriere/cast.json`.

## Cosa giudica il proprietario

Niente da guardare nel client: la carriera nel client è di CA-0g. Il diff del regolamento 2.5 e del Set Base 1.0.6 è nel commit
(`git show` sui due documenti).

## Domande

1. **`AccountToolTest`.** Posso portare la versione massima a 6 e le versioni inserite a 6 e 7? **Raccomando:** sì, è la stessa modifica
   del conteggio delle migrazioni in un file non elencato.
2. **«Gioca» via `act`.** Va bene come contratto, o si apre `/play` in `DestinationPolicy` in un blocco a parte? **Raccomando:** `act`: una
   destinazione in meno da proteggere, stesse regole di revisione.
3. **Turno delle verifiche esclusive** (contesto con lo scenario, manifest, jar, aree client): quando?

## Domande della ripresa

4. **`CareerContextTest`, riga 282.** Posso cambiare l'atteso da `richiesta` a `in-partita` e rifare `TestServerContext` con i manifest?
   **Raccomando:** sì: la prova va allineata al contratto di `docs/api.md`, non il server alla prova. Il resto dello scenario girerà per la
   prima volta e potrebbe mostrare altro; se succede, lo riporto senza toccarlo.
5. **Punto 2 dell'allineamento, i pacchetti.** Aggiungo anche `tools/carriere/pacchetti` (nel jar da F1)? **Raccomando:** sì, nella stessa
   ripresa: oggi un pull che cambia solo un pacchetto non fa rifare il jar.
6. **`prova.py` e git 2.24.** Sostituire `git init -b main` con `git init` più `git symbolic-ref` dentro `prova.py`, così gira su ogni
   macchina senza lanciatore? **Raccomando:** sì, in un blocco DE (è uno strumento dell'istanza privata), non qui.
7. **`LiveNoHiddenInformationTest`, rosso intermittente del Maestro.** Lo si registra come rosso nuovo (voce scritta dalla regia, come R27
   e R28 con [DC19](../../ca-plan.md#decisioni)) e F3 si chiude, con la diagnosi in un blocco breve del Set Base: riprodurlo sotto carico,
   salvare la posizione e capire se la memoria del Maestro diverge davvero fra le due copie? **Raccomando:** sì. F3 non tocca il percorso e
   il resto è verde; se fosse un difetto dell'anti-barare è della partita viva e non delle carriere, e va guardato comunque, non coperto da
   un rilancio.

## Decisione del proprietario

Il 4 dicembre 2026 il proprietario ha risposto alle domande 1–3 come raccomandato dalla regia: «Sì, come raccomandi» ([DC24](../../ca-plan.md#decisioni)).
Lo stesso giorno, nella chat della regia, ha approvato la correzione del deploy: il cast copiato nella fase di build di
`deploy/server.Dockerfile` e ammesso nel `.dockerignore`, `prova.py` con la migrazione simulata dalla 6 alla 7 (riportata dal prompt della
ripresa).

Sempre il 4 dicembre 2026, nella sessione dell'esecutore, il proprietario ha risposto alla domanda 4 come raccomandato: «Yes, as
recommended». `CareerContextTest` entra nel perimetro per la sola riga 282 (atteso `in-partita`) e si rifanno `TestServerContext` e i
manifest. Le domande 5 e 6 restano aperte.

Sempre il 4 dicembre 2026, nella sessione dell'esecutore, il proprietario ha risposto alla domanda 7 come raccomandato: «Yes, as
recommended». Il rosso intermittente di `LiveNoHiddenInformationTest` va nel registro dei rossi noti (voce scritta dalla regia), F3 si
chiude e la diagnosi (riprodurlo sotto carico, salvare la posizione, capire se la memoria del Maestro diverge davvero) va a un blocco breve
del Set Base.

Il 4 dicembre 2026, dopo la revisione della regia, il proprietario ha accettato F3: «Sì, accetta F3» ([DC26](../../ca-plan.md#decisioni)). Domanda 5: sì, i pacchetti entrano nel punto 2 dell'allineamento (scritto dalla regia). Domanda 6: in un blocco del deploy, quando l'host è scelto. La voce del rosso del Maestro è [R36](../rossi-noti.md) ([DC25](../../ca-plan.md#decisioni)).
