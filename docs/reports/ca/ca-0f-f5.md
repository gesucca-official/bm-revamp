# CA-0f, F5 — Fatti e diritti

Proposta del 4 dicembre 2026 per la fase F5 di [CA-0f](ca-0f.md#1-fasi) (passo con proposta). **Esito: proposta decisa ([DC28](../../ca-plan.md#decisioni)),
attuazione fatta il 4 dicembre 2026, in attesa della revisione; una domanda sulla macchina** (sotto, [«Attuazione»](#attuazione)). Avvio confermato dal proprietario con i vincoli del §9 di [EC-1](../ec/ec-1.md#9-che-cosa-serve-da-f3-e-f5): [DC27](../../ca-plan.md#decisioni).
La proposta: solo documenti, codice letto a `512ca9ae`.

**In breve.** Una tabella `CAR003_FACTS` (V007) append-only, unica per account e chiave. Sei tipi di fatto. I fatti nascono dove già si muove
il giro: nella transazione che chiude la partita (`CareerMatches.settle`) e in quella, nuova, che salva un'azione (`CareerService.write`).
Il calendario è una funzione pura in `com.gsc.bm.calendar`. Il formato 0.3 aggiunge `[Carta: …]` e `[Tappa: …]`; le storie non cambiano.

## 1. Schema (V007)

```sql
CREATE TABLE CAR003_FACTS (
    N_ID INTEGER PRIMARY KEY AUTOINCREMENT,
    C_USERNAME TEXT NOT NULL REFERENCES USR001_CREDENTIALS(C_USERNAME),
    C_KEY TEXT NOT NULL,                       -- la chiave del fatto, sotto
    T_KIND TEXT NOT NULL CHECK (C_KEY LIKE T_KIND || ':%'),
    C_CAREER TEXT NOT NULL, N_VERSION INTEGER NOT NULL,  -- la carriera (e versione) che l'ha dato
    C_NODE TEXT,                               -- vittoria, ripetizione; il nodo del passo per gli altri, se c'è
    C_GAME_ID TEXT REFERENCES CAR002_MATCHES(C_GAME_ID),  -- la partita che l'ha prodotto; NULL per un'azione
    T_AT TEXT NOT NULL, T_DAY TEXT NOT NULL, T_WEEK TEXT NOT NULL,  -- istante; giorno e lunedì di Roma (ISO)
    J_DATA TEXT NOT NULL DEFAULT '{}',
    UNIQUE (C_USERNAME, C_KEY)
);;
-- trigger CAR003_APPEND_ONLY: BEFORE UPDATE e BEFORE DELETE → RAISE(ABORT, 'career facts are append-only')
```

Scrittura con `INSERT … ON CONFLICT (C_USERNAME, C_KEY) DO NOTHING`: zero righe vuol dire «già c'era». `T_KIND` è un enum Java senza elenco nel
`CHECK`, come `ECO001`; il `CHECK` lega il tipo al prefisso della chiave. Indice `(C_USERNAME, T_KIND, T_DAY)` per EC-1.

## 2. Tipi di fatto e chiavi

| Tipo | Chiave (per account) | Quando | `J_DATA` |
|---|---|---|---|
| `vittoria` | `vittoria:<carriera>:<nodo>` | prima vittoria **valida** del nodo, anche in un giro successivo | `{rarita?, set, partite}` |
| `ripetizione` | `ripetizione:<gameId>` | vittoria valida di un nodo che ha già `vittoria:` | `{partite}` |
| `tappa` | `tappa:<id>` | passo `[Tappa: id]`; `tappa:pvp` dallo sblocco `pvp` | `{}` |
| `sblocco` | `sblocco:<id>` | evento `sblocco` del motore | `{starter}` per `starter-<personaggio>` |
| `achievement` | `achievement:<carriera>:<id>` | evento `achievement` di un passo o di `[Quando: …]` | `{}` |
| `interfaccia` | `interfaccia:<id>` | azione `achievement` del client (oggi `al-suo-posto`) | `{}`; mai premiato |

- **Rarità e set.** `rarita` è il codice delle carte del set (`COMMON`, `UNCOMMON`, `RARE`, come `ECO003`), tradotto da `[Carta: …]` della
  partita del nodo; assente se il nodo non ha la carta (domanda 4). `set` è `base`, l'unico set vivo; con un secondo set lo dirà la carriera.
- **Sblocchi.** Per account, non per carriera: `starter-piera` preso nel tutorial e poi nella principale è un fatto solo. `starter` è lo
  starter del set dal legame del cast (F0): `sblocco:starter-piera` → `{starter: "starter-pino"}`. Lo sblocco `pvp` scrive anche `tappa:pvp`
  nella stessa transazione (DC27 (3)).
- **Tappe.** Cinque id, chiusi nel formato: `tutorial`, `pvp`, `primo-finale`, `superboss`, `cento-per-cento`. `cento-per-cento` è solo
  riservato: come lo dà la storia lo decide CA-3 (DC27 (5)). Una volta scritte non si revocano né si rinnovano.
- **Validità.** Solo `vittoria` e `ripetizione` la guardano; tappe, sblocchi e achievement no (DC27 (2)): li dà la storia e la chiave basta.
- **Carriere escluse.** La «prova» (`N_REWARDS = 0`) non scrive fatti (domanda 2).

## 3. Quando si scrive: nella transazione del giro

- **Fine della partita** (`settle`, già una transazione IMMEDIATE con chiusura della riga e `vinci`/`perdi`): dopo `advance`, se la carriera dà
  premi: (a) se la mossa ha **completato il nodo** (partita vinta; catena con l'ultimo duello vinto, cioè `catena` torna nulla), si giudica
  la validità e si scrive `vittoria:` se manca, altrimenti `ripetizione:<gameId>`; (b) per ogni evento della mossa (`sblocco`, `tappa`,
  `achievement`), il suo fatto. `C_GAME_ID` è la partita, `T_AT` è `T_ENDED_AT` della riga (l'`OUTCOME`). Un `riavvio` non muove il giro e
  non dà fatti; un `advance` rifiutato nemmeno.
- **Azione** (`act`, `open` con la ripresa): oggi `progress.replace` da solo; diventa una transazione con i fatti degli eventi della mossa,
  `C_GAME_ID` nullo, `T_AT` l'istante del salvataggio. L'azione `achievement` dell'interfaccia scrive `interfaccia:`.
- **Doppioni.** Una richiesta doppia o vecchia muore sulla revisione prima dei fatti; un giro nuovo, un ritento o un incontro ripetuto
  ritrovano la chiave.

**La catena** (DC27 (1)). Il nodo si completa al duello che fa vincere tutti. I duelli di **questo passaggio** sono le ultime N righe vinte di
`CAR002` per account, carriera, giro, nodo e passo, con N i giocatori della catena: una sconfitta chiude il passaggio e i `riavvio` non
contano. Fatto solo se tutte e N sono valide; `gameId` e istante sono dell'ultimo duello. `partite` elenca le N partite. Una catena vinta con
un duello non valido non dà `vittoria:` e il diritto aspetta un passaggio tutto valido.

## 4. Calendario

`com.gsc.bm.calendar.RomeCalendar`, package neutro senza dipendenze: `day(Instant) → LocalDate` e `week(Instant) → LocalDate` (il lunedì),
con `ZoneId.of("Europe/Rome")`. CAR003 la applica a `T_AT`; EC-1 la userà per le sue operazioni. Le prove: mezzanotte di Roma d'inverno
(`23:00Z`) e d'estate (`22:00Z`); i due cambi d'ora del 2026 (29 marzo e 25 ottobre, giorno di 23 e di 25 ore); domenica 23:59:59 e lunedì
00:00 di Roma; una partita iniziata alle 23:50 e finita alle 00:10 appartiene al giorno dopo (si usa `T_ENDED_AT`, non `T_STARTED_AT`).

## 5. Formato 0.3

- **F5, `[Carta: comune|non comune|rara]`** dopo la partita, come `[Sconfitta: …]`; una catena lo scrive dopo la sua riga e vale per il nodo.
  Nel pacchetto: `carta` su `partita` e `catena` (`comune`, `non-comune`, `rara`). È la rarità della carta che il nodo offre alla prima vittoria
  valida; l'offerta è di EC-1.
- **F7, `[Tappa: id]`**, un passo senza condizione. Il motore (TS e Java) lo applica emettendo l'evento `{tipo: "tappa", tappa}` ogni volta che
  lo attraversa, anche saltando le battute, come gli sblocchi; nessuno stato. Il motore resta l'unica fonte degli eventi: il server non rilegge
  i passi.
- **F12, errori nuovi:** rarità sconosciuta; due `[Carta]` sulla stessa partita o una fuori da una partita; id di tappa fuori dall'elenco;
  `[Tappa: pvp]` (viene dallo sblocco); `tutorial` fuori dalla carriera `tutorial` e `primo-finale` fuori da `principale` (DC27 (4)); un nodo
  con due partite (il diritto è per nodo; oggi nessuna storia ne ha). Nessun avviso nuovo: i numeri del controllo sulle storie restano uguali.
- **F2:** «un nodo è una tappa della bacheca» diventa «un punto della bacheca», per non confondere le parole. **F13 e Revisioni:** voce 0.3.

**Chi legge la versione del formato:** lo strumento (`FORMATO` in `formato.ts`), il lettore del server (`CareerPackageReader.FORMATO`,
uguaglianza esatta) e il client (`packages.ts`, che importa `FORMATO` dallo strumento). Il prototipo converte con lo strumento e non ha un
controllo suo. I tre pacchetti si rigenerano col solo `formato: "0.3"`: le versioni delle carriere restano (tutorial 1, prova 1, principale 2),
perché le impronte di storia, cast e modificatori non cambiano. Cambia lo SHA-256 dei file: un giro salvato in una base di sviluppo si ripresenta
una volta come «versione salita» (si riprende dall'inizio del nodo, DC12 q7). Nessuna istanza con carriere giocate esiste.

## 6. Perimetro dell'attuazione

Già nel prompt: `career/**` (fatti, repository, `CareerMatches`, `CareerService`, lettore, motore, `Passo` `tappa` e `carta`),
`com/gsc/bm/calendar/**`, `V007__career_facts.sql`, `ApplicationDatabase.java`, i test di carriera e calendario; `docs/carriere/formato.md`,
`tools/carriere/**` (formato, convertitore, controllo, motore TS, pacchetti, una storia di prova e una traccia per `[Tappa]` e `[Carta]` nei test).
Fuori dal prompt, da approvare (domanda 3): il conteggio delle migrazioni da 6 a 7 in cinque test (`ApplicationSchemaTest`, `MatchArchiveTest`,
`MatchArchiveRecoveryTest`, `SetBaseDecksMigrationTest`, `AccountToolTest` con le versioni inserite 7 e 8), come DC17 (3) e DC24 (1);
`deploy/prove/prova.py` (la migrazione simulata passa a `V008__prova.sql`, lo schema atteso da 6/7 a 7/8); `client-web/src/career/plan.ts`
(`tappa` fra i passi che non si mostrano, una riga). Prototipo: nessun file (ignora gli eventi sconosciuti), solo le sue verifiche.
Non cambiano: `CareerController`, `docs/api.md` (domanda 5), `model/**`, CAR001 e CAR002, V001–V006, le storie.

**Verifiche:** quelle del prompt, più client `Test` e `Build` e, per `prova.py`, `bash -n` e `prova.py` (riga Istanza privata). Ogni tipo ha una
prova che fallisce senza la sua chiave unica. **Mutazioni:** validità ignorata; «tutti validi» → «uno valido» nella catena; ultime N → tutte le
righe del passo; ripetizione senza `vittoria:`; calendario in UTC o dalla domenica; `T_STARTED_AT` al posto di `T_ENDED_AT`; «prova» non esclusa.

## 7. Scelte prese

Chiavi col prefisso del tipo (`vittoria:` invece di `nodo:…:prima-vittoria` del §4 di CA-0f). Rarità col codice del set. `tappa:pvp` scritto
dal server, così le cinque tappe sono tutte `tappa:`. Il client non annuncia le tappe. Achievement della storia per carriera, dell'interfaccia
per account. Ciò che sta in `J_ACCOUNT` prima di V007 (solo basi di sviluppo) non diventa fatto.

## Domande

1. **Storie.** Rarità e tappe nelle storie (tutorial e principale) **in un blocco di contenuti successivo**, non in F5? **Raccomando:** sì. Le
   rarità sono contenuto da decidere con l'autore (consegne di EC-0: «da fissare nei contenuti»), le storie sono del serbatoio fino a CA-1 e
   CA-2, e F5 resta senza versioni di carriera nuove. F5 prova `[Carta]` e `[Tappa]` su una storia dei test.
2. **«Prova».** Nessun fatto dalla «prova», nemmeno gli achievement e quelli dell'interfaccia? **Raccomando:** sì. `CAR003` resta l'elenco di ciò
   che EC-1 può leggere, e la «prova» non entra nella build degli amici (DC12); i suoi achievement restano in `J_ACCOUNT`. Lo scenario di contesto
   sulla «prova» prova allora che non nasce nessun fatto; i fatti si provano con le prove del servizio su una carriera dei test.
3. **Perimetro.** Entrano il conteggio delle migrazioni nei cinque test, `deploy/prove/prova.py` e la riga di `plan.ts` del §6? **Raccomando:**
   sì: è lo stesso cambiamento di DC17 (3) e DC24 (1), e senza `plan.ts` un `[Tappa]` farebbe disegnare al client una scena ereditata sbagliata.
4. **Nodo senza `[Carta]`.** La prima vittoria valida scrive comunque `vittoria:` senza `rarita` (il «primo» si consuma, EC-1 non offre carte)?
   **Raccomando:** sì. Il fatto dice che cosa è successo; aggiungere la carta dopo non dà carte a chi ha già vinto, ma oggi le carriere non
   sono giocate da nessuno. In alternativa niente `vittoria:` senza carta, e niente ripetizioni su quel nodo.
5. **API.** I fatti restano solo nel server in F5, senza comandi né `docs/api.md`? **Raccomando:** sì. Il giocatore li vedrà come movimenti di
   EC-1 (EC-1c); il giro mostra già sblocchi e achievement.

## Decisione del proprietario

Il 4 dicembre 2026, dopo la revisione della regia: «mi sembra tutto buono. Sono d'accordo con te» ([DC28](../../ca-plan.md#decisioni)). Domande 1–5 come raccomandato; alla 4 la nota della regia: CA-1 non toglie l'interruttore finché ogni nodo con partita di una carriera che dà premi non ha la sua `[Carta]`.

## Stato del lavoro

- 4 dicembre 2026: DC27 registrata (`512ca9ae`), letture del prompt e codice di `career/**`, V005–V006, strumento, client e prototipo.
  Proposta scritta. **STOP:** attende la decisione del proprietario.
- 4 dicembre 2026: DC28 letta (`5c351b62`); parte l'attuazione col perimetro del §6 e le tre aggiunte della domanda 3.
- 4 dicembre 2026: attuazione scritta (V007, `RomeCalendar`, `CareerFacts`, formato 0.3 in strumento, motore TS e Java, pacchetti); prove
  delle carriere e del calendario verdi, strumento 67/67 (poi 71 con `fatti.test.ts`), numeri del controllo uguali alla base. Si passa alle mutazioni.
- 4 dicembre 2026: mutazioni 10 su 10 uccise; `prova.py` 17 su 20, poi 20 su 20 con la riga 62 (versione inserita dal server finto);
  verifiche esclusive una alla volta: `Test`, contesto completo e manifest, jar, client. Il client non finisce (`vite build` resta aperto),
  anche sulla base: prove file per file, poi rapporto e piano.

## Attuazione

**Esito: fatta il 4 dicembre 2026, in attesa della revisione; aperta la domanda 1 (sotto).** `CAR003_FACTS` (V007) scrive una volta per account
e chiave i sei tipi di fatto del §2, nella transazione che chiude la partita (`CareerMatches.settle`) e in quella, nuova, che salva
un'azione (`CareerService.write`). Il calendario di Roma è in `com.gsc.bm.calendar`. Il formato 0.3 aggiunge `[Carta: …]` e `[Tappa: …]`
a strumento, motore TS e Java; le storie e i numeri del controllo non cambiano. Nessun comando né `docs/api.md` per i fatti
([DC28](../../ca-plan.md#decisioni) (5)); la «prova» non scrive fatti (DC28 (2)). Mutazioni 10 su 10 uccise. Verifiche verdi salvo il rosso
noto R36 nel contesto completo e un difetto di questa macchina: `vite build` non esce dopo aver finito, anche sulla base (sotto, «Rossi»).

### Cosa cambia

| File | Contenuto |
|---|---|
| `db/application/V007__career_facts.sql`, `conf/db/ApplicationDatabase` | `CAR003_FACTS` come nel §1: unica per (`C_USERNAME`, `C_KEY`), chiave che comincia col tipo (`CHECK`), giorno e settimana di Roma, `J_DATA`; trigger che rifiutano modifica e cancellazione; indice per account, tipo e giorno. Un database alla 7 senza la tabella è rifiutato all'avvio |
| `calendar/RomeCalendar` (package nuovo) | `day` e `week` (il lunedì) di Europe/Rome per un istante; funzione pura, senza dipendenze da `career` |
| `career/CareerFactRepository` | `insert … ON CONFLICT (C_USERNAME, C_KEY) DO NOTHING` (falso se la chiave c'era già), `all` in ordine di scrittura; i tipi come enum |
| `career/CareerFacts` | dopo una partita: prima vittoria valida del nodo → `vittoria:<carriera>:<nodo>` con rarità (se c'è la `[Carta]`), set e partite; ogni altra vittoria valida → `ripetizione:<gameId>`; la catena conta solo a passaggio finito e se le ultime N vittorie del passo sono tutte valide, col `gameId` e l'istante dell'ultimo duello (DC27 (1)). Dopo una partita o un'azione: `sblocco:`, `tappa:` (anche `tappa:pvp` dallo sblocco `pvp`, DC27 (3)), `achievement:<carriera>:<id>`, `interfaccia:<id>`, senza validità (DC27 (2)). Niente per le carriere senza premi |
| `career/CareerMatchRepository` | `lastWon`: le ultime N vittorie di un passo di un giro, dalla più recente |
| `career/CareerService`, `CareerMatches` | l'azione salvata e i suoi fatti in una transazione (`inTransaction`); i fatti della partita dentro la transazione di `settle`, dopo il giro |
| `career/CareerPackageReader`, `model/Passo`, `engine/Evento`, `engine/Motore` | formato 0.3: `carta` su partita e catena, passo `tappa`, evento `tappa` a ogni passaggio (come i segni: la volta che conta la decide la chiave) |
| `docs/carriere/formato.md` 0.3 | F2 (un nodo ha al più una partita), F5 `[Carta]`, F7 «Segni, sblocchi e tappe», F12 errori nuovi, revisione 0.3 |
| `tools/carriere/src/{formato,converti,valida}.ts`, `gioco/motore.ts`, `pacchetti/*.json` | lo stesso nello strumento; i tre pacchetti rigenerati col formato 0.3, versioni delle carriere invariate (1, 1, 2) |
| `client-web/src/career/plan.ts` | `tappa` fra i passi che non si mostrano (DC28 (3)) |
| `deploy/prove/prova.py` | migrazione simulata `V008__prova.sql`, versione inserita dal server finto 8, schema atteso 7/8 (DC28 (3)) |

### Attesi cambiati

- **Conteggio delle migrazioni, da 6 a 7** ([DC28](../../ca-plan.md#decisioni) (3)): `ApplicationSchemaTest`, `MatchArchiveTest`,
  `MatchArchiveRecoveryTest`, `SetBaseDecksMigrationTest` (due volte), `CareerMigrationTest`; `AccountToolTest` con massima 7 e versioni
  inserite 7 («modified») e 8 («future»); in `prova.py` la versione che il server finto inserisce (riga 62, da 7 a 8) e lo schema atteso
  da 6/7 a 7/8. La riga 62 l'ho trovata dopo il primo giro di `prova.py` (17 su 20, rossi i tre casi con la migrazione simulata): è la
  stessa riga che F3 aveva portato da 6 a 7.
- **Formato da 0.2 a 0.3:** `pacchetto.test.ts`, `CareerPackageReaderTest` (la prova del formato sbagliato usa ora 0.4), le tre
  carriere scritte a mano in `CareerEngineTest`. È la versione che la modifica alza (§5).
- **Costruttori** di `CareerService` e `CareerMatches` nelle prove (`CareerServiceTest`, `CareerMatchesTest`): un argomento in più, `CareerFacts`.
- **`CareerContextTest`:** una riga in più, dopo il finale della «prova» nessun fatto per l'account (DC28 (2)). Nessun atteso tolto.

### Prove

| Classe | Prove | Che cosa |
|---|---|---|
| `RomeCalendarTest` | 4 | mezzanotte d'inverno e d'estate; i due cambi d'ora del 2026 (29 marzo, 25 ottobre); la settimana comincia il lunedì, anche di domenica sera; la partita è del giorno in cui finisce |
| `CareerFactsTest` | 10 | SQLite vero, `settle` vero su eventi di partita sintetici. Prima vittoria valida, poi ripetizioni, niente per le non valide, sconfitte e ritiri, con giorno e settimana (domenica 23:59:59 di Roma e lunedì 00:00); nodo senza `[Carta]`; sblocchi e tappe una volta per account fra carriere, senza validità, `tappa:pvp`; catena: un duello non valido toglie il passaggio, il passaggio rifatto tutto valido conta; giro nuovo, ritento e «prova» senza fatti; achievement dell'interfaccia; ogni tipo scritto una volta per chiave (conteggi per tipo); tabella append-only, prefisso della chiave, chiave esterna, tabella mancante; un fatto che non si scrive lascia giro ed esito come prima, e un'azione il cui fatto fallisce non salva nulla |
| `fatti.test.ts` (strumento) | 4 | `[Carta]` e `[Tappa]` letti e validati; errori del F12; `valida` rifiuta carta `epica` e `tappa: pvp`; il motore TS emette `tappa` a ogni passaggio e `sblocco` una volta |
| `CareerPackageReaderTest` | +2 casi | carta sconosciuta, `tappa: pvp` scritta nel pacchetto |
| `CareerContextTest` | +1 riga | nessun fatto dalla «prova», via STOMP |

**Mutazioni** (ciascuna da sola, `-Dtest=CareerFactsTest,RomeCalendarTest`, file rimessi dalle copie e controllati con `git diff`; log in
`%TEMP%\ca0f-f5-M*.log`, riassunto in `%TEMP%\ca0f-f5-mutazioni.json`):

| Mutazione | Uccisa da |
|---|---|
| M1 chiave unica tolta (`UNIQUE` e `ON CONFLICT`) | `everyKindIsWrittenOncePerKey` (ogni tipo due volte), più le prove di vittoria, catena e sblocchi |
| M2 validità ignorata | vittoria, catena, sblocchi (un `vittoria:` in più) |
| M3 catena: basta un duello valido | `aChainCountsOnlyIfEveryDuelOfItsPassageIsValid` |
| M4 catena: tutte le vittorie del passo, non le ultime N | la stessa (il passaggio rifatto non conta più) |
| M5 catena: un duello intermedio chiude il nodo | la stessa |
| M6 ripetizione anche alla prima vittoria | cinque prove |
| M7 calendario in UTC | le quattro di `RomeCalendarTest` e la prova di giorno e settimana dei fatti |
| M8 settimana dalla domenica | `theWeekStartsOnMondayInRome` e la prova dei fatti |
| M9 inizio della partita invece della fine | catena (istante dell'ultimo duello) e giorno dei fatti |
| M10 «prova» non esclusa | `aRestartAndTheTrialCareerGiveNoFact` |

### Verifiche

| Verifica | Esito |
|---|---|
| `-Dtest=Career*Test,RomeCalendarTest` | verde |
| `./tools/carriere/run.ps1 -Task Test`, `-Task Check` | verdi: 71 prove; le otto righe di riepilogo del controllo identiche a quelle della base `5c351b62`, avvisi compresi (principale 49); pacchetti 3 nel manifest, 0 errori |
| `./prototipi/carriere/run.ps1 -Task Test`, `-Task Check` | verdi: 107 prove; 0 errori |
| mutazioni | **10 su 10 uccise**, sorgenti rimesse |
| `python deploy/prove/prova.py` (lanciatore per git 2.24 di F3) | **20 su 20** dopo la riga 62 (sopra); log `%TEMP%\ca0f-f5-prova.log`. `bash -n` non serve: nessuno script di `deploy/` cambiato |
| `./scripts/build.ps1 -Task Test -Offline` | verde: server 1654, 0 falliti, 23 saltati (14 nuove); client di debug 62; log `%TEMP%\ca0f-f5-test.log` |
| `-Task TestServerContext -Offline` (esclusiva) | 1876, **1 fallito, R36** (sotto), 23 saltati; `CareerContextTest` 3 su 3, `QuickDuelCliTest` 11 su 11 (R27 non comparso); log `%TEMP%\ca0f-f5-context.log` |
| `python scripts/verify-match-manifests.py` (esclusiva) | `allChecks` PASS: 12 partite del ciclo di vita, 12 al riavvio, 7 ordinarie |
| `-Task Server -Offline` (esclusiva) | jar rifatto; contiene `V007__career_facts.sql`, `RomeCalendar`, `CareerFacts` e il cast |
| `client-web`: `Test`, `Build` | **490 prove verdi, ma i due comandi non finiscono** (sotto, «Rossi»): `Test` resta aperto dopo `career-bundle.test.ts` e `signup-bundle.test.ts`; ogni file da solo: 42 escono verdi (487 prove), quei due passano le loro prove (1 e 2) e restano aperti. `Build`: `tsc --noEmit` verde, `vite build` scrive tutta `dist` in 441 ms, poi il processo resta aperto. Log `%TEMP%\ca0f-f5-client-*.log`, `ca0f-f5-cf-*.log` |
| `git diff --check`, `check-links.py`, `check-rules.py` | puliti e verdi: 556 file, 0 link rotti; «Regolamento 2.5 e Set Base 1.0.6 allineati» |

### Rossi

- **R36** (`LiveNoHiddenInformationTest.maestroOnTheLivePathWithItsMemoryAcrossCopies`), nel contesto completo: «la memoria resta la stessa,
  punto 0 ==> array lengths differ, expected: <1007> but was: <1019>», riga 250, stessa firma del registro (lunghezze diverse da F3).
  F5 non tocca il Maestro né le fabbriche; nella suite `Test` è verde. La diagnosi è del blocco breve del Set Base ([DC25](../../ca-plan.md#decisioni)).
- **Nuovo, della macchina e non di F5: `vite build` non esce.** Nel client le 490 prove passano, ma `Test` e `Build` non finiscono: il
  processo che esegue `vite build` resta aperto, senza consumare CPU, dopo aver scritto la build. Succede nei due file che costruiscono da sé
  (`career-bundle.test.ts`, `signup-bundle.test.ts`) e in `npm run build`. Riprodotto **sulla base `5c351b62`** (copia con `git archive` e gli
  stessi `node_modules`, `career-bundle.test.ts` resta aperto allo stesso modo) e con `plan.ts` rimesso com'era; la build predefinita ha
  l'interruttore delle carriere spento e non legge nessun file di F5. `node_modules` invariato dal 23 novembre; il client di F3, poche ore prima,
  finiva. Non ho cercato la causa (fuori dal perimetro). Ogni esecuzione interrotta col limite di tempo lasciava aperti i processi figli dei
  file di prova: alla fine non ne resta nessuno.
- R27 non comparso; R28 non in gioco (nessuna `VerifyLifecycle` fra le verifiche di F5).

### Non verificato

- La build dell'immagine Docker: nessun file del deploy cambiato salvo `prova.py`; V007 entra nel jar come le altre migrazioni.
- **Nessuna traccia di conformità con `[Tappa]` o `[Carta]`:** il §6 ne prevedeva una; l'ho sostituita con le prove dirette dei due motori
  su una copia della «prova» con carte e tappe (`fatti.test.ts` per il TS, la carriera `fatti` di `CareerFactsTest` per Java). Le tracce
  esistenti non cambiano perché nessuna storia usa le due righe (DC28 (1)).
- Il prototipo con un evento `tappa`: ignora gli eventi sconosciuti per costruzione, ma nessuna prova del prototipo lo esercita.
- Due richieste davvero concorrenti sullo stesso account: le prove ripetono la richiesta dopo, non insieme; la protezione è la chiave unica
  dentro la transazione IMMEDIATE di `inTransaction` (M1 mostra che senza chiave i doppi passano).

### Scelte prese

- **`C_NODE` anche per sblocchi, tappe e achievement:** il nodo in cui il giro era quando l'evento è nato; `C_GAME_ID` se è nato da una partita.
  Per EC-1 non serve, per capire un fatto sì.
- **Istante:** per i fatti di una partita la fine della partita (`T_ENDED_AT`), anche per sblocchi e tappe che ne seguono; per un'azione l'ora
  della scrittura.
- **`J_DATA`:** `vittoria:` con `rarita` (codice del set: `COMMON`, `UNCOMMON`, `RARE`), `set` (`base`, costante finché il set è uno) e
  `partite` (i `gameId` in ordine, uno o i duelli della catena); `ripetizione:` con `partite`; `sblocco:starter-*` con lo `starter` dal cast.
- **Catena:** «le ultime N vittorie del passo nel giro», con N = duelli del passaggio; un passaggio rifatto dopo una sconfitta conta solo coi
  suoi duelli (M4).
- **`interfaccia:`** per account, con la carriera in cui è stato dichiarato in `C_CAREER`.
- **Il convertitore rifiuta un nodo con due partite** (F2 del formato): nessuna storia ne ha, il controllo resta a 0 errori.
- **Nessun recupero** da `J_ACCOUNT` (§7): le basi con progressi sono solo di sviluppo.
- La Ripartenza «In vigore» di `docs/ca-plan.md` cita ancora il formato 0.2: fuori dalla riga che posso toccare, la lascio alla regia.
- Nessun contrasto con la nota della regia alla domanda 4: F5 non tocca l'interruttore di build.

### Righe proposte per la tabella delle aree

- **Partita viva**, nella riga di `career/**` (F3) o in una riga nuova: «`server/src/main/java/com/gsc/bm/calendar/**`, `CAR003_FACTS`
  (`V007`, `CareerFacts`, `CareerFactRepository`) → `RomeCalendarTest` e `CareerFactsTest` (dentro `Test`); una chiave cambiata è una
  migrazione nuova e una decisione, perché EC-1 la legge». Non scritta: la tabella è fuori dal perimetro.

### Cosa giudica il proprietario

- Se i fatti dicono ciò che EC-1 si aspetta (§9 di [EC-1](../ec/ec-1.md#9-che-cosa-serve-da-f3-e-f5)), in particolare `J_DATA` di `vittoria:`.
- La sostituzione della traccia con le prove dirette dei due motori.

### Domande

1. **`vite build` che non esce su questa macchina:** va nel registro dei rossi, scritto dalla regia, con una diagnosi a parte (prima di
   tutto: si ripete dopo un riavvio del portatile?), e F5 si giudica con le 490 prove verdi file per file? **Raccomando:** sì. Non dipende da
   F5 (si ripete sulla base) e le verifiche del client di F5 hanno dato tutto ciò che possono dare.

## Revisione della regia

4 dicembre 2026, sul commit `ff5bd9f7` (base `5c351b62`), con `scripts/review-block.py`.

- **Perimetro:** 39 file, nessuno fuori dal §6 e dalle tre aggiunte di [DC28](../../ca-plan.md#decisioni) (3). `CareerMigrationTest` non era
  nell'elenco della domanda 3, ma è una prova di `career/**`, dentro il perimetro di F5.
- **Attesi cambiati:** solo quelli autorizzati: il conteggio delle migrazioni da 6 a 7 (con `AccountToolTest` 7/8 e `prova.py` a V008), la
  versione del formato e i costruttori. `CareerContextTest` aggiunge una riga e non ne toglie nessuna.
- **Codice letto:**
  - V007: unicità per account e chiave, prefisso del tipo nel `CHECK`, trigger append-only, controllo all'avvio.
  - I fatti della partita nella transazione di `settle`; quelli di un'azione in una transazione nuova con il giro, dove un conflitto non
    scrive nulla.
  - La catena conta le ultime N vittorie del passo, con la semantica del motore: la prima sconfitta chiude il passaggio.
  - Un nodo senza `[Carta]` scrive `vittoria:` senza rarità (DC28 (4)); nessun fatto dalla «prova» (DC28 (2)); `RomeCalendar` funzione
    pura con la settimana dal lunedì.
  - Coerente con la proposta decisa.
- **Mutazioni** 10 su 10 uccise: coprono unicità, validità, catena, calendario e «prova».
- **Rossi:** R36 con la firma del registro (lunghezze diverse, già previsto). `vite build` che non esce: riprovato dalla regia sullo stesso
  albero, resta aperto dopo aver scritto `dist` sia col Node 24.13.0 isolato del progetto sia col Node 26 di sistema. Va nel registro come
  **R37**, con diagnosi a parte ([DC29](../../ca-plan.md#decisioni), domanda 1, decisa per delega).
- **Fatto dalla regia:** la Ripartenza «In vigore» del piano passa al formato 0.3.
- **Lasciato al proprietario:**
  - La riga proposta per la tabella delle aree (`calendar/**`, `CAR003_FACTS`): la regia la scrive dopo l'accettazione, se il proprietario
    è d'accordo.
  - Il giudizio su `J_DATA` di `vittoria:` per EC-1.
  - Le prove dirette dei due motori, al posto della traccia di conformità.
- **Non verificato:** quello che il rapporto elenca, cioè l'immagine Docker e due richieste concorrenti.
- **Parere della regia:** F5 è accettabile.

## Decisione del proprietario sull'attuazione

Il 4 dicembre 2026, dopo la revisione della regia: «Yes, accept F5» ([DC30](../../ca-plan.md#decisioni)). **F5 accettata**, con le tre scelte
come raccomandato: `J_DATA` di `vittoria:` per EC-1, prove dirette dei due motori al posto della traccia, riga nuova nella
[tabella delle aree](../../aree-protette.md#partita-viva). Prossima fase di CA-0f: F4.
