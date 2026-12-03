# SB-33s — Strumenti dopo SB-33, Fase A: diagnosi e proposte

3 dicembre 2026. Esecutore su `main` a `ab834f8` (contiene `dc3c244`), checkout `E:\bm`, albero pulito salvo file non tracciati
preesistenti (`client-web/tsconfig.tsbuildinfo`, `output/pdf/*`). Il lavoro di DE-1b citato nel prompt era già committato
(`d03314b`, `ebd8ccc`): niente da fermare. Macchina: desktop a 32 thread logici, utente `gesucca`; prima di ogni corsa nessun
processo java o python, un solo node inattivo (servizio di Codex). Sonde, build e corse in `%TEMP%/sb33s`, fuori dal
repository. **Passo con proposta: nessuno strumento, client, server, test, atteso o soglia è cambiato.**

**Esito:** accettato il 3 dicembre 2026 ([D239](../../set-base-decisioni.md#decisioni-del-proprietario)): le cinque proposte valgono come scritte; la crescita della memoria del client va in un blocco a sé, subito, prima delle rifiniture. Prossima la Fase B.

## In breve

- **R29 è dello strumento.** `verify-ffa.mjs` legge a ogni `p.state()` l'intero `window.__bm.state`, che porta con sé
  `stats`: gli array diagnostici della scena (`closeUps`, `impacts`, `schedule`, `beats`, `flown`, `sequencePlans`…), che
  crescono di circa 11 KB al turno e non si svuotano mai. Le chiamate per turno restano 100–180, ma ognuna costa sempre di più:
  da 9–10 ms a 37–48 ms a velocità piena, da 22 a 90 ms con la CPU della pagina rallentata 4×. Il server risponde in 50–140 ms
  per tutta la partita. Il client disegna sempre a 8,3 ms di mediana per frame. Lo strumento prova sempre 2 carte e fa 22–38
  input per turno. La base `3055821` si comporta allo stesso modo.
- **Prova controllata:** stesso strumento, stessi input, stato letto senza `stats`. Il costo per lettura resta a 5–6 ms e il
  turno a 2–3 s fino al turno 20; con la CPU rallentata 4×, 6–7 s contro i 18–20 s dello stato intero.
- **Difetto del client per il giocatore, trovato di passaggio:** l'heap JS trattenuto dopo un GC forzato cresce di circa
  100 MB al turno (da 237 MB a 2,2 GB al turno 15 e oltre), anche senza `stats` nelle letture. Il profilo campionato lo mette
  nella geometria dei `Graphics` di Pixi (`GraphicsContext.updateGpuContext`, `triangulate`, `collectRenderables`). Non ho
  trovato quale oggetto la trattiene. Presente anche nella base.
- **Punto 5:** il percorso della fixture entra da `Bench.shownSource`. Sostituendo nel file di questa macchina il solo nome
  utente (`gesucca` → `PEDM17`) si ottengono esattamente `069817b8…` e `966af023…` di SB-33: la differenza è tutta lì.
  **Questa macchina riproduce `ca131721…`.**

## R29: evidenze

Scenario `two` (A e B umani più tre computer Normale), sonda = copia di `verify-ffa.mjs` con le sole misure (attese, timeout e
asserzioni identici; generatore in [sb-33s/make-probe.mjs.txt](sb-33s/make-probe.mjs.txt)). Build fatte fuori dal repository
con `git archive`: HEAD `ab834f8` e base `3055821` (jar e client entrambi della base, a differenza di SB-33). Mediane per fascia
di turni, tutte le corse dichiarate; righe per turno in [sb-33s/r29-turni.json](sb-33s/r29-turni.json), tabella completa in
[sb-33s/r29-tabella.txt](sb-33s/r29-tabella.txt). «Carico est.» è la CPU della macchina meno quella dei processi della corsa.

| Arm (corse, ultimo turno) | Carico est. | Turno, s: T0–2 → T10–14 (T15+) | ms per lettura | Stato letto, KB | Input / carte provate | Server, 1ª risposta | Frame p50 / p95 | Input→stato p50 |
|---|---|---|---|---|---|---|---|---|
| HEAD 1366 (3: T19, T13, T16) | 5–6% | 2,4 → 6,6 (9,6) | 10 → 37 (45) | 29 → 186 (243) | 22–36 / 2 | 52–138 ms | 8,3 / 25–33 | 49 → 74 ms |
| HEAD 844 (3: T5, T12, T18) | 5% | 2,3 → 5,5 (10,6) | 9 → 40 (48) | 27 → 169 (231) | 22–38 / 2 | 65–111 ms | 8,3 / 25–33 | 39 → 43 ms |
| Base 1366 (3: T16, T12, T20) | 5–7% | 2,4 → 6,7 (5,1) | 9 → 35 (37) | 29 → 171 (219) | 22–30 / 2 | 57–94 ms | 8,3 / 25–33 | 50 → 67 ms |
| Base 844 (1: T9) | 5,5% | 2,3 → 4,5 (T6–9) | 6 → 20 | 27 → 117 | 32 / 2 | 50–96 ms | 8,3 / 17–33 | 37 → 34 ms |
| **Senza `stats`**, HEAD 1366 (3: T4, T20, T20) | 6–12% | 2,1 → 2,7 (2,2) | 5,7 → 5,9 (5,1) | 15 → 17 (18) | 24–28 / 2 | 40–73 ms | 8,4 / 33–42 | 46 → 50 ms |
| CPU 4×, HEAD 1366 (3: T17, T13, T17) | 3–6% | 10,0 → 19,7 (18,1) | 22 → 69 (90) | 29 → 177 (217) | 28–40 / 2 | 99–124 ms | 8,4 / 167–208 | 210 → 199 ms |
| CPU 4× senza `stats` (3: T9, T13, T20) | 2–7% | 6,7 → 5,6 (5,9) | 18 → 11 | 14 → 17 | 22–28 / 2 | 82–110 ms | 8,4 / 125–158 | 200 → 146 ms |
| CPU 6×, HEAD 1366 (2: T8, T9) | 3% | 9,0 → 15,5 (T6–9) | 27 → 60 | 27 → 114 | 18–30 / 2 | 122–135 ms | 8,5 / 217–242 | 243 → 256 ms |
| CPU 6× senza `stats` (1: T7) | 4% | 7,5 → 9,7 (T6–9) | 20 → 18 | 14 → 18 | 20–28 / 2 | 119–150 ms | 8,4 / 192–225 | 235 → 257 ms |

- **(a) Due misure:** la stessa crescita a 1366×768 e a 844×390. Non dipende dalla misura.
- **(b) Base `3055821`, jar e client:** la stessa curva. `__bm.state` e `stats` sono uguali nelle due versioni, e il forfait
  di SB-33 sulla base torna con questa causa.
- **(c) Input costanti:** gli input per turno non crescono (22–38, sempre 2 carte provate). Il controllo vero è l'arm senza
  `stats`: stesso strumento e stessi input, lettura piatta. Il tempo che cresce è quello di `page.evaluate` (da 0,9 a 7,2 s per
  turno a velocità piena), non quello del client: frame e input→stato restano stabili.
- **(d) Forfait da 30 s: non riprodotto qui.** 24 corse verdi su 24. Il turno più lungo dell'umano è di 22,1 s (CPU 4×, stato
  intero) contro i 13,9 s dello stesso arm senza `stats`. L'archivio di SB-33 non è nel repository (in `sb-33/` ci sono solo le
  partite di prova). Il rapporto di SB-33 cita il pannello «Non hai mosso entro 30 secondi». Il portatile di SB-33, con 13–16 s
  all'11° turno, sta fra la velocità piena e il 4× di qui; con partite più lunghe la retta arriva a 30 s.
- **Memoria (difetto del client):** l'heap dopo GC forzato va da 234 a 856 MB in 6 turni con lo stato intero, e da 237 a
  2.244 MB al turno 15 e oltre senza `stats`. `page.evaluate` non trattiene niente: su una pagina vuota l'heap resta a 1,1 MB
  dopo 7.000 chiamate ([micro-prova](sb-33s/heap-micro.txt)). Profilo campionato al turno 6 di B: 940 MB vivi, quasi tutti
  allocati sotto `GraphicsContext.updateGpuContext` ([heap-sample-B-T6.json](sb-33s/heap-sample-B-T6.json)). Il tempo per
  frame resta costante nell'Edge headless. Su un telefono una partita lunga può però esaurire la memoria: è un difetto del
  client per il giocatore, preesistente; causa trovata solo fino alla libreria.

**Attribuzione: strumento**, per lo stato che rilegge. Né server, né client, né macchina. Il carico esterno è stato del 2–12% e
non cambia la forma.

## Proposte

**R29 — `client-web/tools/verify-ffa.mjs`.** (1) `p.state` legge una proiezione senza `stats`
(`const {stats,...rest}=window.__bm.state`); lo strumento non legge mai `stats`. (2) In `playOne`, se lo stato è `eliminated` o
`over` con forfait `move timeout` del giocatore stesso, si fallisce con un messaggio esplicito («B: forfeited by move timeout,
tool turn X s») invece di «no playable card». Resta rosso: un forfait causato dallo strumento non diventa verde. *Prova:* la
tabella sopra è già il prima e dopo della (1): corse a velocità piena e a 4×, 3 per arm. Dopo la modifica, `VerifyFfa` `two` 3
volte per misura; per la (2), una mutazione in una copia (clock del server portato a 5 s) deve dare il messaggio nuovo. *Rischio:*
basso. Le altre verifiche che leggono `stats` (`verify-layout`, `verify-outcome-audio`, `c4-12-captures`, `verify-aim`,
`verify-resolution`) restano come sono. **Memoria:** un blocco del client a parte (passo di rifiniture o nuovo), con questa sonda
come misura e un'istantanea dell'heap per trovare chi trattiene i `GraphicsContext` (ridisegno di `world`/`fx`, cache
`GraphicsContextSystem` di Pixi 8.22). Prova: heap dopo GC piatto per 15 turni.

**R26 — `client-web/tools/verify-layout.mjs`, `scenarioChips`.** L'unico chip presente dal turno 0 è l'immunità iniziale di
Celestina (S2 di `docs/sets/base.md`). Gli altri dipendono dalle carte giocate. I personaggi sono estratti con ripetizione
(nelle mie corse più sedi con lo stesso personaggio), quindi a volte Celestina manca. Proposta: si guarda fino a 12 turni o
all'esito invece di sei; se non compare nessun chip si abbandona e si apre una nuova FFA, fino a 3 partite. Nell'evidenza:
partite, turni e personaggi di ognuna. Rosso «no chip seen in 3 games» solo se mai visto. Le asserzioni sul chip (44 px,
ispezione col titolo e il testo) restano uguali. *Prova:* prima, 6 corse a 1920×1080 di HEAD, tutte verdi
([sb-33s/r26-prima.json](sb-33s/r26-prima.json)): in 5 il chip è l'immunità di Celestina al turno 0, in 1 una vulnerabilità
comparsa più avanti. Il rosso è raro, e su 6 corse non si può stimarne la frequenza. Dopo: 10 corse tutte con un chip, più una mutazione in copia (testo
dell'ispezione cambiato) che resta rossa. *Rischio:* durata, circa un minuto per partita in più nei casi rari.

**R30 — `client-web/tools/sb30b-hub.mjs`.** Esito a tre valori. `ok` resta l'insieme dei controlli severi (radio, header
`level`, nessun indicatore per Facile, Normale e Difficile, nessun errore di pagina). Se il budget finisce senza cattura:
`evidence.thinking={captured:false,games,turns,appearances}`, riga «INCONCLUSIVE: «sta pensando» not seen in G games / T turns
(D235 (2)); other checks green» e **codice d'uscita 3**, mai 0. Ogni comparsa registrata, anche troppo breve per la cattura,
viene controllata (testo, `role=status`, `aria-live=polite`, dentro la finestra, non tagliata, sparita col turno dopo): una
comparsa sbagliata resta rossa (1). *Prova:* prima, 2 corse col JIT (`BM_JVM_ARGS=-Xshare:auto`), tutte e due rosse con «captured
within 10 games and 30 turns» ([sb-33s/r30-prima.json](sb-33s/r30-prima.json)). Nella seconda: 30 turni contro il Maestro,
0 comparse dell'indicatore, gli altri 7 controlli verdi; la prima ha solo il messaggio, perché il mio lanciatore si è
interrotto. Dopo, le stesse devono dare 3. Con `-Xint` a 1366×768 si ottiene 0
con cattura; una mutazione in copia (header atteso `NORMALE` per il Maestro) dà 1. *Rischio:* chi legge solo «non 1» scambia 3
per verde; una riga nel README della sonda.

**Ordine di `VerifyAll` — `client-web/tools/verify-all.mjs` (righe 184 e 192–194), `verify-all-faults.mjs`, `client-web/README.md`
(riga 710).** Ordine nuovo Build → Test → Size, in serie e in parallelo. Dipendenze controllate:
- solo `tests/assets.test.ts` legge `client-web/dist` (e salta se manca);
- `career-bundle` e `signup-bundle` costruiscono in cartelle temporanee;
- `size` legge `dist` ed è già dopo.

Nessuno dipende da Test prima di Build. Se Build fallisce, Test gira lo stesso e il giro è già rosso. In
`verify-all-faults.mjs` i tre script finti sono `node -e ""`, quindi oggi l'ordine non è provato. Si aggiunge una fixture: `build`
scrive `dist/stamp` con l'ora, `test` fallisce se lo stamp manca o è più vecchio dell'inizio del giro, in serie e con
`--parallel=1`. Gli altri controlli usano `find` e `length`, non le posizioni. *Prova:* la fixture nuova sul `verify-all.mjs` di
oggi è rossa, su quello nuovo verde; poi `VerifyAll --only=build,test,size` con l'ordine nel log. *Rischio:* nessuno noto.

**Percorso nel banco vivo — `server/src/test/java/com/gsc/bm/sim/Bench.java`, `shownSource`.** Fuori dal repository il
percorso resta assoluto e finisce in `intestazione.bozza` (JSON) e nella riga «Bozza» (MD), una volta ciascuno. Proposta: se il
file sta sotto `java.io.tmpdir` (risolto con `toRealPath`, per i nomi brevi 8.3), si scrive `%TEMP%/<resto>`; altrimenti resta
com'è. Lo SHA-256 della bozza è già nell'intestazione, quindi l'identità della fixture resta provata. *Prova:* su questa macchina,
vecchio e nuovo sono uguali dopo aver sostituito `C:/Users/gesucca/AppData/Local/Temp/` con `%TEMP%/` ([prova-percorso.txt](sb-33s/prova-percorso.txt)).
Impronte attese: JSON `3fa8fc0c185b8b7f…` (266.840 B), MD `46cf4c5f7c276765…` (26.083 B). Le stesse si ottengono normalizzando il
`069817b8…` del portatile. *Rischio:* `shownSource` serve anche a `BenchMeasureTest`, `BenchReport`, `DeckSearch` e
`ListinoMeasureTest`: cambia solo il testo di bozze fuori dal repository. Serve una decisione che adotti il riferimento nuovo.
Citano le impronte come correnti:
- [aree-protette.md](../../aree-protette.md), riga dell'identità viva: rimanda a SB-16i, che registra 266.868 B, la forma del
  portatile;
- [set-base-plan.md](../../set-base-plan.md), consegna di SB-33;
- [sb-33-report.md](sb-33-report.md), «Identità».

Gli altri (SB-17…SB-34) sono storia.

## Scelte fatte

- Build fuori dal repository (`git archive`, `.tools` e `node_modules` collegati), per non toccare `dist` e `target` di `E:\bm`.
- Come controllo (c) ho usato l'arm senza `stats` invece di un giocatore nuovo: isola la sola variabile sospetta, con gli stessi
  input.
- Rallentamento della CPU della pagina via CDP (4× e 6×) per avvicinare il portatile di SB-33, non disponibile qui. Simula la
  pagina lenta, non la JVM.
- Durante `head-1366-2` e `base-1366-1` ha girato per circa 2 minuti una mia ricerca su tutto il repository: il carico esterno
  registrato (5–7%) la comprende. Le due corse sono coerenti con le altre del loro arm.
- Tempo di corse esclusive: circa 85 minuti su 180, compresi 6 «prima» di R26 e 2 di R30.
- **La macchina non era del tutto esclusiva.** Fra le 10:52 e le 11:41 un altro esecutore ha committato CA-0g su `main` in
  `E:\bm` (da `14bd6e4` a `e85f207`). Me ne sono accorto solo al commit. Le sue modifiche toccano carriere e
  `career-assets`/`career-bench`/`size.mjs`, non scena, tavolo, `verify-ffa` o server. Ogni corsa ha il suo carico esterno
  registrato (medie 2–12%, picchi fino al 52%); gli arm erano alternati nel tempo, quindi un carico comune non spiega la
  differenza fra stato intero e stato senza `stats`. Il mio commit va sopra `e85f207`; le misure restano su `ab834f8`.

## Domande

1. R29: adottare le due modifiche allo strumento (proiezione senza `stats` e messaggio esplicito del forfait)?
2. La crescita della memoria del client: blocco a sé subito, o dentro le rifiniture del client prima delle partite con gli amici?
3. R26: fino a 3 partite da 12 turni, o preferisce un limite diverso?
4. R30: codice d'uscita 3 per «non visto», distinto da verde e rosso?
5. Banco vivo: adottare la forma `%TEMP%/` e, dopo una corsa di conferma, le impronte nuove come riferimento?

## Non verificato

- Il forfait da 30 s (d), non raggiunto in 24 corse, e nessun archivio di SB-33 qui.
- La base a 844×390, una sola corsa.
- Solo Edge headless su PC; nessuna misura della memoria su un telefono vero.
- L'oggetto che trattiene la geometria di Pixi.
- Il «dopo» di tutte e quattro le proposte, che sono solo proposte.
- Il banco vivo non è stato rilanciato: le impronte vengono dai file del 1° dicembre in `%TEMP%/bm-sb16g2b2-live` (`ca131721…` e
  `16d3bde4…`, letti oggi).

## Per le altre macchine

- **Portatile di SB-33 (`PEDM17`, 8 thread):** è la macchina dove R29 è rosso. Una corsa di `two` con lo strumento di oggi e una
  con la proiezione senza `stats` confermano l'attribuzione alla velocità reale e lì possono mostrare il forfait (d).
- **Banco vivo:** dopo la modifica di `shownSource`, la stessa corsa deve dare `3fa8fc0c…`/`46cf4c5f…` sia qui sia sul portatile.
  Finché non c'è la modifica, `ca131721…` si riproduce solo con un utente di 7 caratteri e la fixture in
  `%TEMP%/bm-sb16g2b2-live` (oggi questo desktop), `069817b8…` col portatile.

## Fase B

**Esito della regia:** accettata il 3 dicembre 2026 ([D240](../../set-base-decisioni.md#decisioni-del-proprietario)) con le risposte raccomandate: il controllo in `playToEnd` resta, le vecchie impronte restano storia, R29 chiuso con una corsa di conferma sul portatile.

3 dicembre 2026, esecutore su `main` (partenza `716c883`), checkout `E:\bm`. **Esito: le cinque proposte di [D239](../../set-base-decisioni.md#decisioni-del-proprietario) sono attuate e provate; R26, R29 e R30 sono chiusi nel [registro](../rossi-noti.md); il banco vivo dà `3fa8fc0c…`/`46cf4c5f…` su questa macchina e aspetta il portatile.** Commit, uno per proposta, locali, niente push: R29 `7e1d1cc`, R26 `6e9eea2`, R30 `51edd13`, ordine di `VerifyAll` `94f0cd8`, banco vivo `da1a20a`, più uno di soli documenti. Nessun atteso, soglia o file fuori perimetro cambiato; client e server di gioco intatti.

**Macchina.** Desktop `GESUCCA_PC_UFF`, utente `gesucca`, 32 thread logici. Prima di ogni corsa nessun `java` né `python`; in giro solo l'app Edge del proprietario (carico 2–17%) e due `node` del servizio di Codex, inattivi. Le corse non erano esclusive in senso stretto: su `E:\bm` un altro lavoro (CA-0g) lascia modifiche non committate (`board.tsx`, `career-verify.mjs`) e ha ricostruito `client-web/dist` alle 13:05. Per non toccarlo, le anteprime delle corse di gioco servono la build di Fase A fuori dal repository (`%TEMP%/sb33s/head`, `ab834f8`: dopo di allora in `client-web/src` e `server/src` sono cambiati solo file delle carriere, quindi il gioco è lo stesso). Lo strumento nuovo gira da `E:\bm\client-web` con il jar di `E:\bm\server\target` (del 2 dicembre, dopo l'ultima modifica a `server/src/main`). `VerifyAll -Only` (punto 4) ha eseguito `npm run build` in `E:\bm` e quindi ha riscritto `client-web/dist` (ignorato da git), con dentro le modifiche non committate di CA-0g. Carico esterno per corsa (media/massimo): 3–9% / 7–18%, in [fase-b-corse.json](sb-33s/fase-b-corse.json) con ogni corsa e le sue uscite.

### 1. R29 — `verify-ffa.mjs`

`p.state` legge `window.__bm.state` senza `stats`; `selfTimeout` fallisce con «B: forfeited by move timeout, tool turn X s (game turn N); the tool was too slow for the move clock» quando l'ultima vista porta `forfeits[<giocatore>]==='move timeout'`, in fondo a `playOne` (al posto di «no playable card») e, **oltre a quanto scritto nella proposta**, anche in `playToEnd` quando lo stato è `eliminated`: lì un forfait per timeout finiva in silenzio nel ramo `watched.forfeit`, cioè verde.

| Corsa (`two`) | Esito | s | Turni di partita |
|---|---|---|---|
| nuovo 1366 ×3 | verdi | 74 · 17 · 63 | 21 · 14 · 18 |
| nuovo 844×390 ×3 | verdi | 31 · 21 · 44 | 16 · 15 · 17 |
| vecchio 1366 ×2 (sonda con le sole misure, `make-probe.mjs`) | verdi | 79 · 100 | 16 · 17 |
| copia mutata, clock a 5 s | verde (34 s, 15 turni): i turni non arrivano a 5 s | | |
| copia mutata, clock a 2 s | **rossa**, «B: forfeited by move timeout, tool turn 4 s (game turn 15)…» | 15 | |

Il rallentamento del vecchio strumento si vede qui: il turno di A passa da 1,5–1,6 s al turno 0 a 6,4 s (turno 15, prima corsa) e 8,6 s (turno 15, seconda), con 154–181 letture di stato che costano da 594 a 4.678 ms per turno ([righe per turno](sb-33s/fase-b-corse.json), `probeTurns`). Il nuovo non ha misure per turno (non ne ho aggiunte allo strumento): il confronto è nei secondi totali per turno di partita (vecchio 4,9 e 5,9 s, nuovo 1,2–3,5 s), con partite diverse e brevi.

### 2. R26 — `scenarioChips`

`CHIP_GAMES=3`, `CHIP_TURNS=12`; `rec.games` elenca per partita numero, turni guardati, personaggi e fine (`over`/`eliminated`/`null`); rosso «no chip seen in N games (T turns)» solo se non compare mai. 10 corse a 1920×1080: **10 verdi con un chip**, 12–58 s. Chip: immunità di Celestina al turno 0 in 6 corse, vulnerabilità (`vu`) in 3, `st` in 1; in 2 corse la prima partita finì all'esito senza chip e la seconda ne ebbe uno (il ramo di ripetizione è stato percorso). Copia mutata (testo dell'ispezione atteso con «MUTATED»): **rossa**, «not in the inspection», uscita 1.

### 3. R30 — `sb30b-hub.mjs`

Se non c'è cattura: `evidence.thinking={captured:false,games,turns,appearances}`, riga «INCONCLUSIVE: «sta pensando» not seen in G games / T turns (D235 (2)); other checks green» e `process.exitCode=3`; ogni comparsa registrata è controllata (testo, `role`, `aria-live`, dentro la finestra, non tagliata, chiusa) e una sbagliata è rossa. Con la cattura il ramo è quello di prima, con `captured:true` in più. Una riga del README: «3 non è verde».

| Corsa | Uscita | |
|---|---|---|
| JIT (`-Xshare:auto`) 1920×1080, 2 corse | **3** | 10 partite, 30 turni, 0 comparse, gli altri 7 controlli verdi (117 s, 116 s) |
| `-Xint` 1366×768 | **0** | catturato alla partita 6, turno 0 (304 s) |
| copia mutata (header atteso `NORMALE` per il Maestro), JIT 1366×768 | **1** | «the exact upper-case name» |

### 4. Ordine di `VerifyAll`

Build → Test → Size in `verify-all.mjs`, in serie e in parallelo (prima: Test, Build, Size). `verify-all-faults.mjs`: due prove (serie e `--parallel=1`) con `build` che scrive `dist/stamp` e `test` che fallisce se lo stamp manca o è precedente all'inizio del giro (`BM_FIXTURE_ROUND`), più l'ordine dei risultati. Sul `verify-all.mjs` di `716c883` la prova è **rossa** («order-serial: test must see the stamp of this round's build», [vecchio](sb-33s/verify-all-faults-vecchio.txt)); sul nuovo il giro completo delle fixture è **PASS** ([nuovo](sb-33s/verify-all-faults-nuovo.txt)). `VerifyAll -ReuseJar -Only 'build,test,size'`: nel log build (3 s), test (4 s), size (0 s), 3/3 verdi ([log](sb-33s/verify-all-only.txt)); avvisi dichiarati: jar riusato e più vecchio dei sorgenti di test (la mia modifica a `Bench.java`), albero con modifiche non committate.

### 5. Banco vivo

`Bench.shownSource`: se il file sta sotto `java.io.tmpdir` (`toRealPath`) e non sotto la radice del repository, scrive `%TEMP%/<resto>`. `ChargeMeasureTest#liveBenchOnTheSameHistoricalDraft`, regole 1.13, 480.000 partite, BUILD SUCCESS: `final-live.json` `3fa8fc0c185b8b7f…` **266.840 B**, `final-live.md` `46cf4c5f7c276765…` **26.083 B**: **uguali** a quelle attese ([evidenza](sb-33s/banco-vivo-fase-b.txt)). In `aree-protette.md`: «confermata su GESUCCA_PC_UFF (utente gesucca), in attesa dell'altra macchina». Il vecchio `final-live` (`ca131721…`) è salvato come `final-live.pre-sb33s-b.*`. Non ho toccato [sb-33-report.md](sb-33-report.md) né SB-16i: restano storia.

### Verifiche

Server: `./scripts/build.ps1 -Task Test -Offline` verde (1.630 test, 0 falliti, 23 saltati; test del client 62/62); `python scripts/check-rules.py` e `python scripts/check-links.py` verdi; `git diff --check` pulito.

### Scelte prese

- `selfTimeout` anche in `playToEnd` (sopra).
- I controlli sulle comparse registrate valgono nel ramo INCONCLUSIVE, che è quello nuovo; il ramo con cattura resta com'era (non ho irrigidito il verde).
- Mutazione del clock a 2 s invece di 5: a 5 s la partita (15 turni) non ha avuto turni dello strumento oltre i 5 s. La copia è il jar di `E:\bm` con la costante `30000` di `GameSessionServiceImpl` portata a 2000 byte per byte (la stessa costante vale anche per la riconnessione).
- Le copie mutate di `verify-layout` e `sb30b-hub` stanno nell'albero fuori dal repository.
- «Strumento vecchio»: la sonda di Fase A (solo misure), non il file originale, per avere i tempi per turno.
- R26, R29 e R30 chiusi nel registro con i commit della proposta in un commit di soli documenti, perché un commit non può citare il proprio hash.

### Corse dichiarate

25 corse di strumenti (tutte in [fase-b-corse.json](sb-33s/fase-b-corse.json)): 6 `VerifyFfa` nuove + 2 vecchie + 2 mutate; 10 `chips` + 1 mutata; 2 JIT + 1 `-Xint` + 1 mutata di `sb30b-hub`. Più: fixture di `VerifyAll` (1 sul vecchio, 1 completa sul nuovo), `VerifyAll -Only` 1, banco vivo 1, test del server 1. Nessuna corsa rifatta per far tornare il verde.

### Non verificato

- Il forfait da 30 s per lentezza dello strumento non si è presentato in nessuna corsa nuova o vecchia (partite brevi, 14–21 turni): il **«dopo» di R29 a velocità reale è provato qui solo come assenza di rosso e come mutazione**; il portatile `PEDM17` può mostrarlo.
- R26 e R30 solo a 1920×1080 (JIT) e 1366×768 (`-Xint`); non a 844×390.
- Il ramo INCONCLUSIVE con comparse registrate (`appearances>0`): in tutte le corse erano 0, quindi il controllo delle comparse nel ramo nuovo non è stato percorso da una mutazione.
- Le impronte del banco vivo sul portatile; `sb-33-report.md` e il piano di SB-33 citano ancora le vecchie.
- La crescita della memoria del client (SB-33m, blocco a parte) e tutta la matrice di `VerifyAll`.

### Domande

1. Il nuovo controllo anche in `playToEnd` (forfait per timeout silenzioso) va bene, o si torna alla sola `playOne` della proposta?
2. Le citazioni delle vecchie impronte in `sb-33-report.md` e nel piano di SB-33 si lasciano come storia, o si annotano col riferimento nuovo quando arriva la conferma del portatile?
3. Chiudere R29 su questa macchina va bene, o si aspetta la corsa sul portatile (dove il rosso nasceva)?

## Conferma sul portatile

3 dicembre 2026, esecutore su `main` a `a5d649e`, portatile `PEDM17`, checkout `C:\_simone\claude\bm-revamp-on-laptop`, corsa chiesta da [D240](../../set-base-decisioni.md#decisioni-del-proprietario) (3). **Esito: verde su entrambe le prove. Il banco vivo dà `3fa8fc0c…` (266.840 B) e `46cf4c5f…` (26.083 B), come su GESUCCA_PC_UFF, e `VerifyFfa` `two` è verde 6 volte su 6, senza forfait: R29 resta chiuso.** Niente codice, attesi o soglie cambiati; in `aree-protette.md` la riga del banco vivo dice ora «confermata anche su PEDM17».

**Macchina.** Portatile `PEDM17`, utente `PEDM17`, 8 thread logici. Prima di ogni corsa nessun `java` né `python`; i soli `node` durante le corse di gioco erano l'anteprima `vite preview` su 4320 e il suo `npm` (`run.ps1 -Task Serve`), poi fermati. Carico CPU prima del banco 29%, prima di ogni corsa di gioco 2–23% (tre letture a 1 s, in [ffa-two-pedm17.json](sb-33s/ffa-two-pedm17.json)); il carico durante le corse non è stato registrato. Nient'altro misurava sulla macchina.

**Preparazione.** `./scripts/build.ps1 -Task Server -Offline` falliva prima di compilare: la cache Maven del portatile (`.tools/m2`) non aveva il genitore Spring Boot 2.7.18 (cambiato in `770f206`, DE-1a) e il jar in `server/target` era del 2 dicembre alle 12:01, cioè precedente. Con il via del proprietario una sola build in linea (`-Task Server`, BUILD SUCCESS), poi quella prescritta `-Offline` (BUILD SUCCESS, 15:01) e `client-web/run.ps1 -Task Build` (Vite, 5 s).

### Banco vivo

`ChargeMeasureTest#liveBenchOnTheSameHistoricalDraft`, regole 1.13, fixture in `%TEMP%\bm-sb16g2b2-live` (`base-draft.json` `faf265fa…`, 46.593 B), JDK 11.0.29, Maven `-o`: BUILD SUCCESS in 257 s (251 s di test, contro 81,8 s del desktop). `final-live.json` `3fa8fc0c185b8b7f…` **266.840 B**, `final-live.md` `46cf4c5f7c276765…` **26.083 B**: **uguali** ai riferimenti ([evidenza](sb-33s/banco-vivo-pedm17.txt)). Le uscite precedenti del 2 dicembre (`069817b8…`/`966af023…`, col vecchio `Bench.shownSource`) sono salvate come `final-live.pre-pedm17.*` nella fixture.

### `VerifyFfa` `two`

`node tools/verify-ffa.mjs` con `BM_SCENARIOS=two`, `BM_OUT` in `%TEMP%\pedm17-ffa\<corsa>` (fuori dal repository), jar e `dist` appena ricostruiti; corse in serie, nessuna rifatta.

| Corsa | Esito | s | Turni di partita | Forfait | Turni guardati A · B |
|---|---|---|---|---|---|
| 1366×768 #1 | verde | 118 | 15 | nessuno | 15 · 1 |
| 1366×768 #2 | verde | 113 | 15 | nessuno | 12 · 4 |
| 1366×768 #3 | verde | 156 | 17 | nessuno | 16 · 16 |
| 844×390 #1 | verde | 90 | 19 | nessuno | 17 · 9 |
| 844×390 #2 | verde | 65 | 17 | nessuno | 5 · 9 |
| 844×390 #3 | verde | 82 | 18 | nessuno | 18 · 2 |

Tutte finite per combattimento con la vittoria di un computer, `errors` vuoto. Le corse sono più lente che sul desktop (65–156 s contro 17–74 s) ma nessun turno dello strumento ha raggiunto i 30 s del clock: «forfeited by move timeout» non è comparso. Il dettaglio per corsa è in [ffa-two-pedm17.json](sb-33s/ffa-two-pedm17.json); catture e JSON completi restano in `%TEMP%\pedm17-ffa`.

### Verifiche

`python scripts/check-links.py` verde; `git diff --check` pulito. Test del server non rilanciati: nessun file di codice toccato.

### Non verificato

- Il ramo rosso di R29 a velocità reale: anche qui partite di 15–19 turni, quindi il «dopo» resta provato come assenza di forfait e con la mutazione di Fase B; il rosso originale veniva da partite più lunghe.
- Il carico esterno durante le corse (solo prima).

### Scelte prese

- `BM_OUT` fuori dal repository: il valore predefinito dello strumento scrive in `docs/reports/client-c2/c2b-3`, fuori perimetro.
- La build in linea una sola volta, con il via del proprietario, per popolare la cache Maven; poi la build `-Offline` prescritta.
