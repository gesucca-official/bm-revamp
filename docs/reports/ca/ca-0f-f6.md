# CA-0f F6 — Chiusura di CA-0: «Continua», doppione del pacchetto, formato 1.0

Rapporto dell'esecutore, 4 dicembre 2026. Base `da000269`. Passo diretto, perimetro del prompt di F6
([riga F6](ca-0f.md#1-fasi), [DC12](../../ca-plan.md#decisioni), DC32 (2), DC34 (2), DC35 (2), DC36, DC37).

## Esito

**Fatti i cinque punti.** Verifiche verdi, salvo due rossi del contesto Spring completo che dipendono dal carico: uno è R36, l'altro è
una seconda firma dello stesso meccanismo, non nel registro (domanda 1). Nessuno STOP: il giro salvato regge il formato nuovo, la build
a interruttore spento è identica alla base. Restano la prova del proprietario sul telefono (la prepara la regia) e due piccole cose
fuori dal mio perimetro (domande 2 e 3).

![Fine di una partita di carriera a 844×390: «Hai perso», «Continua» e «Ultimo turno»](ca-0f-f6/fine-partita-continua.jpg)

## Che cosa cambia

1. **Un solo «Continua» a fine partita di carriera** (DC35 (2), DC32 (2)). `client-web/src/table.tsx`: nel pannello dell'esito, se
   `__BM_CAREERS__` e la partita è di carriera, i pulsanti sono «Resta a guardare» (da eliminati), **«Continua»** (`session.leave('hub')`,
   che nella build accesa riporta alla scena come prima) e «Ultimo turno»; altrimenti il pannello comune, invariato. La condizione è in
   `client-web/src/career/match.ts` (`careerMatch`), la stessa che usa `leave` nel blocco delle carriere di `session.ts`: partita
   aperta con «Gioca» o ripresa sulla pagina di una carriera. Con l'interruttore spento la condizione vale `false` già in build e resta
   solo il pannello comune: la `dist` spenta è **identica alla base, file per file** (30 file, SHA-256). README del client: il paragrafo
   delle carriere dice il «Continua».
2. **Il pacchetto una volta sola nel chunk delle carriere** (DC34 (2)). Il doppione veniva da `packages.ts`, che il browser importava per
   leggere i pacchetti e che porta anche `careerPackages`, il pacchetto come JSON per il plugin di `vite.config.ts`. Il lettore passa in
   `client-web/src/career/package-reader.ts` (senza alcun file di pacchetto), che `builtin.ts` e `source.ts` importano; `packages.ts`
   tiene solo la lista JSON e riesporta il lettore, così il plugin e i test lo importano come prima. `vite.config.ts` non cambia (scelta
   1).
3. **Formato 1.0** (F13). Prima il documento: [`docs/carriere/formato.md`](../../carriere/formato.md) alla 1.0, con la voce nelle
   Revisioni e la motivazione. Poi `FORMATO` in `tools/carriere/src/formato.ts`, i tre pacchetti rigenerati (cambiano solo i due campi
   `formato`, del pacchetto e della carriera; impronte interne e versioni restano: tutorial 1, prova 1, principale 2),
   `CareerPackageReader.FORMATO` del server e le prove che dicevano «0.3» (`pacchetto.test.ts`, `fatti.test.ts`, `CareerPackageReaderTest`,
   e i pacchetti finti di `CareerEngineTest` e `CareerFactsTest`). In `CareerPackageReaderTest` il pacchetto `c-formato` col formato «0.3»
   ora è davvero un formato che non si legge.
4. **Tabella delle aree e `CONTRIBUTING.md`** (sotto, «Righe controllate»): una riga nuova e due aggiunte.
5. **L'interruttore resta.** In [ca-0f.md](ca-0f.md) la riga F6 e il §7 non dicono più «interruttore tolto»: rimandano a DC12 (si toglie
   con CA-1, la «prova» non entra mai nella build degli amici). L'interruttore non è toccato.

**Giro salvato e formato nuovo (DC12, domanda 7).** Con la 1.0 cambia l'impronta (SHA-256 del file) dei tre pacchetti, non la versione.
`CareerService.open` vede un giro con un'altra impronta e lo porta con `Ripresa`, come dopo una versione salita: fatti dell'account,
segni, nodi visti, vinti e persi restano; il nodo in corso riparte dal suo inizio. Provato col jar nuovo, oltre che sul codice:
giro della «prova» salvato a metà del nodo B, impronta della riga riportata a quella del file 0.3 della base (`52926efe…`, ciò che
avrebbe scritto il jar della base: stessa versione 1, stesso motore), riavvio, riapertura → revisione 6 → 7, versione 1, impronta 1.0,
account identico, giro 1, nodo B, segni `{"alleato":"mara"}`, visti A e B, passo 5 → 3 (la prima battuta), e nel log del server
«carried from version 1 (52926efe…) to 1 (a35c01eb…): NODO» ([prova](ca-0f-f6/continua.json)). Una partita di carriera in corso
durante l'aggiornamento non è persa: il suo esito resta sulla riga e il giro non si muove (`CareerMatches.advance`), come per una
versione salita.

## Chunk delle carriere, prima e dopo

Build a interruttore acceso (`-Task Build -Careers`), minificato e gzip:

| Chunk | Base `da000269` | F6 |
|---|---|---|
| `screens-*.js` (carriere) | 149,54 kB · gzip 49,34 kB | **141,67 kB · gzip 48,03 kB** |
| `index-*.js` | 993,88 kB · gzip 288,15 kB | 994,23 kB · gzip 288,25 kB («Continua» e `careerMatch`) |
| impronta della storia della «prova» nel chunk delle carriere | 2 volte | **1 volta** |

Il guadagno è di 7,9 kB minificati, non 13: i 13 KB di F4 erano il file, il doppione toglieva il JSON già compattato. Gli altri chunk
sono invariati salvo i nomi di alcuni. **Build normale:** chunk invariati, `dist` identica alla base (`index` 999,86 kB, gzip 289,91 kB).

## Verifiche

Una alla volta; prima di ogni verifica esclusiva guardati i processi `java`/`node`. Log in `%TEMP%\bm-f6\`.

| Verifica | Esito | Log |
|---|---|---|
| `./tools/carriere/run.ps1 -Task Check` | 0 errori; pacchetti: 3 nel manifest, 0 errori; numeri delle storie invariati | `carriere-check.log` |
| `-Task Test` dello strumento | 71/71 | `carriere-test.log` |
| `-Task Package` | i tre pacchetti cambiano solo nei due campi `formato`; ripetuto, stessi file | `carriere-package.log` |
| `./prototipi/carriere/run.ps1 -Task Test`, `-Task Check` | 107/107; 0 errori | `proto-*.log` |
| `./scripts/build.ps1 -Task Test -Offline` | **verde**: 1667 test, 0 falliti o in errore, 23 saltati | `server-test.log` |
| `-Task TestServerContext -Offline` | 1892 test, **2 falliti**: R36 e una seconda firma dello stesso meccanismo (sotto, «Rossi»). `CareerContextTest` (scenario della «prova») 3/3 e tutte le prove `career/**` verdi | `server-context.log` |
| i due test rossi da soli, profilo di contesto | 14/14 verdi | `maestro-alone.log` |
| `python scripts/verify-match-manifests.py` | allChecks PASS | `manifests.log` |
| `-Task Server -Offline` (jar rifatto prima del client) | verde; il jar porta i pacchetti 1.0 | `server-jar.log` |
| `./client-web/run.ps1 -Task Test` spento e con `BM_CAREERS=1` | 505/505 e 505/505 | `client-test-off.log`, `client-test-on.log` |
| `-Task Build` spento contro la base | **identica**: SHA-256 dei 30 file di `dist` uguali alla build di `da000269`, anche alla fine | `dist-base-off.sha`, `dist-final-off.sha` |
| `-Task Size` spento e acceso | limiti rispettati; spento JS 405.868 B gzip e totale 2.937.309 B (la `dist` è la stessa della base); acceso picco della «prova» 32.231.208 B al nodo A, margine 1.323.224 B | `size-off/`, `size-on/` |
| `-Task VerifyCareers` col jar nuovo | verde: sei viste (34 mosse ciascuna, picco massimo 24,17 MiB, nessun ripiego) e parte col server vero, 13 controlli | `verify-careers/career-verify.json` |
| Partita di carriera vera a 844×390 (script usa e getta in `%TEMP%`, gioco a caso come `career-ending.mjs`) | pannello: «Continua \| Ultimo turno», senza «Nuova partita» né «Torna all’hub»; «Continua» → scena con la sconfitta letta dal server (valida); nessuna coda rapida; 0 errori di pagina; più la ripresa del giro col formato nuovo | `continua/`, [continua.json](ca-0f-f6/continua.json), `f6-continua.mjs` |
| `VerifyModes` **a interruttore acceso** (jar nuovo su database temporaneo, anteprima su 4320) | verde, nessun errore: fuori dalle carriere la partita 1v1 finisce col pannello comune e «Nuova partita» ripete il modo | `modes-on/modes.json` |
| Sempre: `git diff --check`, `check-links.py`, `check-rules.py` | pulito; 0 link rotti; verde | `check-*.log` |
| `review-block.py da000269..HEAD` | in fondo, «Revisione del blocco» | |

**Mutazioni.** La logica nuova con un ramo è il pannello di carriera. (A) Tolta la guardia `__BM_CAREERS__` dalla condizione: la `dist`
spenta cambia (`index-*.js` e `browserAll-*.js`), quindi il confronto con la base la rileva. Nessun test del repository vede il pannello
di una partita di carriera finita (domanda 2): l'ho provato solo con lo script usa e getta, una partita, non con mutazioni. Il
doppione tolto si vede contando l'impronta nel chunk, non con un test.

**Non eseguite.** `CareerBench`: la tabella la chiede per scena, bacheca e movimenti, che F6 non tocca (il chunk delle carriere cambia
solo nel pacchetto letto una volta). Le sonde del tocco e dell'accesso: `main.tsx`, `login-note.tsx` e la bacheca non cambiano.
`VerifyPublic` e `VerifyModes` a interruttore spento: la `dist` spenta è identica alla base.

## Rossi

- **R36, noto:** `LiveNoHiddenInformationTest.maestroOnTheLivePathWithItsMemoryAcrossCopies:250`, «array lengths differ, expected:
  <1062> but was: <1094>», solo in `TestServerContext`.
- **Seconda firma dello stesso meccanismo, non nel registro:** `MaestroThinkingTest.theMaestroMemoryLivesInTheGameAcrossItsCopies:270`,
  «decisions checked: 3 ==> expected: <true> but was: <false>» (la prova vuole almeno 4 decisioni del Maestro nella partita). Verde in
  `Test` sullo stesso albero e da sola col profilo di contesto. La partita della prova si gioca col limite di tempo vivo del Maestro
  (800 ms), come R36, quindi la sua lunghezza dipende dal carico; durante il contesto giravano due processi `node` non miei. F6 non
  tocca nulla su quel percorso (motore, bot, `service/factories`): il bytecode che quei test eseguono è quello della base, e per questo
  non l'ho riprovata sul commit di base. Il registro è della regia: domanda 1.
- R37 non si è presentata: ogni `vite build` è uscito da solo.

## Righe controllate (punto 4)

| Area di CA-0f | Riga della tabella | Comando in CONTRIBUTING | Esito |
|---|---|---|---|
| F0 strumento, tracce, legame con gli starter | Carriere | `-Task Check`, `Test`, `Package` | c'è |
| F1 motore Java e conformità | Carriere («da F1») e Partita viva (`career/**`) | `-Dtest=Career*Test`, `CareerConformanceTest` | c'è |
| F2 giro salvato, `CareerContextTest` | Partita viva (`career/**`) | `-Pcontext-tests … CareerContextTest` | c'è |
| F3 partite vere, archivio | Partita viva (archivio, `career/**`) | `Test`, `TestServerContext` | c'è |
| F5 fatti e calendario | Partita viva (`calendar/**`, `CAR003_FACTS`) | dentro `Test` | c'è |
| F4 fonte del server, `VerifyCareers` col jar | Client web (scena e bacheca) | README del client | c'è |
| F4 blocco delle carriere di `session.ts` e `hub.tsx`; F6 pannello di `table.tsx` | **mancava** | — | **riga nuova** in Client web: build spenta confrontata con la base, `Test` spento e acceso, `VerifyCareers` |
| G7 accesso e tocco dei nodi | Client web (ingresso, bacheca) | sonde in CONTRIBUTING | c'è |
| confronto della `dist` spenta con la base | citato, senza comando | — | **aggiunto** il comando PowerShell in CONTRIBUTING |
| cambio del formato | non detto | — | **aggiunto** in CONTRIBUTING: rigenerare i pacchetti senza alzare le versioni (F13), rifare il jar |

L'allineamento fra le macchine (punto 2 di [orchestrazione-lavoro.md](../../orchestrazione-lavoro.md)) rifà già il jar se cambiano i
pacchetti: va bene così.

## Scelte prese

1. **Il doppione senza toccare `vite.config.ts`.** Il plugin continua a importare `packages.ts`; è il browser che non lo importa più.
   Così nessun test cambia (`career-source.test.ts` importa `careerPackages` da lì) e il plugin valida come prima.
2. **Due pannelli scritti per intero nel ramo di `table.tsx`**, invece di variabili in comune: è l'unico modo in cui la build spenta resta
   byte per byte quella della base (il ternario con `false` si ripiega e resta il `<div>` di prima).
3. **`careerMatch` ripete la condizione di `leave` in `session.ts`**, una riga, perché `session.ts` è fuori dal perimetro.
4. **`pacchetto.test.ts`:** sulla riga del formato tre asserzioni (`pacchetto`, `id`, `versione`) erano finite per errore dentro il
   commento di F5; le ho rimesse in codice. Passano.
5. **Cattura in JPEG** (844×390, 101 KB) invece del PNG da 520 KB.

## Che cosa giudica il proprietario

Sul telefono, nell'app vera a interruttore acceso, dopo una partita della «prova»: un solo «Continua» (con «Ultimo turno»), che riporta
alla scena con l'esito. Con la prova completa della «prova» (scena, bacheca, partite contro computer, progressi e achievement salvati sul
server) è il criterio di chiusura di CA-0; la prepara la regia.

## Domande

1. **Registro dei rossi:** aggiungere a R36 la seconda firma (`MaestroThinkingTest.theMaestroMemoryLivesInTheGameAcrossItsCopies:270`,
   «decisions checked: 3»), stesso meccanismo del limite di tempo vivo del Maestro sotto carico? *Raccomando sì*, come firma della
   stessa voce, da riprendere nel blocco breve del Set Base già previsto.
2. **`client-web/tools/career-ending.mjs`** (lo strumento del finale col server vero di F4) clicca ancora «Torna all’hub» a fine partita:
   dopo F6 aspetterebbe 120 s e si fermerebbe. È fuori dal mio perimetro. *Raccomando* di correggerlo (cliccare «Continua») e di
   aggiungervi, o a `career-verify-server.mjs`, il controllo del pannello: oggi nessuna prova del repository lo vede.
3. **Ripartenza del piano:** dice ancora «formato delle carriere 0.3». La aggiorna la regia a 1.0.

## Revisione del blocco

`PYTHONIOENCODING=utf-8 python scripts/review-block.py da000269..HEAD --scope …` col perimetro del prompt, sui commit `e17b0532`
(formato 1.0), `2f172055` (client) e quello dei documenti: 24 file, **0 fuori dal perimetro**. Fra le prove l'unico atteso cambiato
è il formato, «0.3» → «1.0» (F13, decisione del §9 della proposta e DC12); nessuna soglia degli strumenti; evidenze 101 KB in 2 file.
`vite.config.ts` non è nel diff (scelta 1). Nessun push.

## Stato del lavoro

- **Diagnosi:** fatta. Doppione confermato; il giro salvato regge un'impronta cambiata (`CareerService.open` → `Ripresa`).
- **Modifica e verifiche:** fatte e committate (`e17b0532`, `2f172055`, documenti). In attesa: revisione della regia, domande 1–3, poi
  la prova del proprietario sul telefono.

## Revisione della regia

4 dicembre 2026. Letti il rapporto e il diff `da000269..2901154f` (24 file, nessuno fuori dal perimetro). Il pannello di carriera di
`table.tsx` sta dietro `__BM_CAREERS__` e la `dist` spenta è identica alla base file per file; `careerMatch` ripete la condizione di
`leave` di `session.ts`. Il jar usato per la prova porta i pacchetti 1.0 (`BOOT-INF/classes/careers/prova.json`, `"formato": "1.0"`).
I due rossi del contesto completo sono il meccanismo di R36 sotto carico, fuori dal percorso di F6. Domande: (1) sì, la seconda firma
entra nella voce R36; (2) sì, `career-ending.mjs` clicca «Continua» e una prova del repository guarda il pannello: lo fa questo
esecutore, a parte; (3) la Ripartenza dice formato 1.0.

Prova del proprietario preparata dalla regia: server `local` del portatile col jar di F6 e build `Physical` a interruttore acceso
(`BM_CAREERS=1`), Safari su iPhone sul Wi-Fi di casa; chiusi entrambi dopo la prova, nessun java o node rimasto.

## Decisione del proprietario

4 dicembre 2026, dopo la prova sul telefono: «Tutto ok, CA-0 si può chiudere». **F6 accettata; criterio di chiusura di CA-0
soddisfatto: CA-0f e CA-0 chiuse.** È **DC38** del [piano](../../ca-plan.md#decisioni).

## Seguito: strumento del finale

4 dicembre 2026, sulla risposta della regia alla domanda 2 (passo diretto). `client-web/tools/career-ending.mjs` a fine partita non
clicca più «Torna all’hub»: guarda il pannello dell'esito, che in una partita di carriera deve avere solo «Continua» e «Ultimo turno»
(più «Resta a guardare» da eliminati), ed esce con «Continua» (`data-testid="continue"`) verso la scena. Un pannello diverso ferma la
corsa con un errore (uscita 1), a differenza della mancata vittoria entro il tetto. **Il controllo sta solo lì:** nessun posto più
economico arriva alla fine di una partita di carriera. In `career-verify-server.mjs` la partita finisce con l'abbandono, che lascia il
tavolo senza pannello («Sì, abbandona» chiama subito `leave('hub')`), e il doppio di `career-verify.mjs` non apre un tavolo vero. Il README
del client non nomina il pulsante dello strumento: non cambia.

| Verifica | Esito |
|---|---|
| `node --check client-web/tools/career-ending.mjs` | pulito |
| `./client-web/run.ps1 -Task VerifyCareers` col jar di F6 | verde: sei viste e server, 13 controlli |
| Mutazione, mai committata: `table.tsx` col pannello di carriera che rimostra «Torna all’hub», build accesa, lo strumento con tetto di 15 minuti | **rosso** alla prima partita: «pannello di fine partita di carriera: Continua \| Torna all’hub \| Ultimo turno (atteso Continua \| Ultimo turno)», uscita 1; sorgente ripristinato con `git checkout` |
| `career-ending.mjs` col server vero, build accesa pulita, tetto 45 minuti | verde in 10 minuti: **vittoria nel nodo D** alla partita 18 (B: 3 sconfitte e la vittoria; D: 12 sconfitte, un pareggio, la vittoria); in tutte le 18 il pannello è «Continua \| Ultimo turno» e «Continua» torna alla scena; nessun esito mandato dal client, nessun errore di pagina |
| build standard rifatta alla fine | `dist` identica alla base file per file |
| `git diff --check`, `check-links.py` | pulito; 0 link rotti |

Anteprima su 4321 e server avviati e chiusi per PID (il server lo ferma lo strumento); nessun java o node rimasto, nessuna cattura
tracciata riscritta. Log in `%TEMP%\bm-f6b\`.
