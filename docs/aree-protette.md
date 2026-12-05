# Aree protette e verifiche

**Fonte unica per scegliere le verifiche di una modifica.** I comandi sono in [CONTRIBUTING.md](../CONTRIBUTING.md); il modo di
usare questa pagina è nel [metodo](orchestrazione-lavoro.md#le-quattro-righe-di-ogni-prompt). Scritta il 15 novembre 2026 raccogliendo
regole già in vigore in metodo, AGENTS, CONTRIBUTING e piani; verificata sul commit `336e0ff`.

## Come si legge

1. Si cercano **tutte** le aree toccate: quelle dei file scritti e quelle che dipendono dalla modifica (chi legge ciò che cambia).
   Le aree si sommano: `client-web/tools` è [client](#client-web) e [strumento condiviso](#strumenti-condivisi).
2. Per ogni area si guarda la colonna «Se cambia»: ogni riga che corrisponde fa scattare la sua verifica. Si prosegue solo con
   l'esito della terza colonna; altrimenti è lo STOP 2 del metodo.
3. Una **deroga** esenta solo dagli obblighi che nomina e solo alle sue condizioni. Se una condizione non è provata, vale la riga
   intera.
4. **Area non classificata** (un percorso che nessuna riga sotto nomina, per esempio `client-c0/`; `tools/` e `prototipi/` hanno
   righe proprie per le loro parti): la regia scrive nel prompt impatto e verifica prima
   della modifica.
5. Una protezione cambia solo con una riga di decisione del proprietario. Chi crea o allarga un'area aggiunge qui la riga nel
   commit che la chiude; al pull le righe aggiunte da due macchine si tengono entrambe, due prescrizioni diverse sulla stessa
   protezione si risolvono con il proprietario.

## Sempre

| Se cambia | Esegui | Prosegui se |
|---|---|---|
| qualsiasi file | `git diff --check` | nessuna segnalazione |
| un `.md` | `python scripts/check-links.py` | nessun link rotto **nuovo** rispetto al commit di base |
| qualsiasi file, salvo i blocchi di soli documenti fuori da `docs/game-rules.md`, `docs/sets/` e `docs/rules-catalog.json` | `python scripts/check-rules.py` | verde |
| qualsiasi file sotto `server/` o `client-debug/`, il regolamento, i documenti di set, l'allegato | `./scripts/build.ps1 -Task Test -Offline` | 0 test falliti o in errore; un rosso si tratta come dice il [contratto](orchestrazione-lavoro.md#contratto-dellesecutore) |

Un atteso o una soglia non cambiano per tornare al verde (AGENTS): cambiano solo con la decisione che lo autorizza, citata nel rapporto.

## Regolamento e set

**Percorsi:** `docs/game-rules.md`, `docs/sets/*.md`, `docs/rules-catalog.json` (allegato), `server/src/main/resources/cards.sqlite`
(catalogo), `client-debug/src/assets/docs/` (copie). **Protetto:** la norma del gioco.

| Se cambia | Esegui | Prosegui se |
|---|---|---|
| uno qualsiasi di questi file | `python scripts/check-rules.py` | verde: regolamento, set, allegato, catalogo e copie coincidono |
| uno qualsiasi di questi file | le verifiche della [partita viva](#partita-viva), riga «servizi» (le partite sono marcate con le impronte di questi file) | come in quella riga |
| `docs/game-rules.md` o un documento di set (`docs/sets/*.md`) | `./client-web/run.ps1 -Task Test` (`tests/public.test.ts` legge regolamento e set e ne confronta le sezioni; E16) | verde |

**Obblighi:** passo sempre «con proposta»; versione e motivazione nel documento **prima** di test, codice, catalogo e copie, nella
stessa modifica (AGENTS); dopo il pull le altre macchine rifanno il jar.

## Partita viva

**Percorsi:** `server/src/main` e `server/pom.xml` (nessun file ne è più escluso: [playground](#playground-e-misure)). **Protetto:** la partita del
regolamento vigente e l'avvio dell'applicazione. **Isolamento:** le regole del playground entrano nel motore e nei bot dietro
l'interruttore `Ruleset.playground()`, non in cartelle separate: qui il diff dei percorsi **non** prova nulla.

| Se cambia | Esegui | Prosegui se |
|---|---|---|
| `com/gsc/bm/model/**` (motore, personaggi, carte vive e il loro registro in `model/cards/base`, `PrintedEffects`, bot) o il caricatore del set in `com/gsc/bm/sim`, senza l'intenzione di cambiare la partita viva | **identità viva**: il banco vivo di 480.000 partite confrontato con la base; procedura e impronte nell'ultimo rapporto che l'ha eseguita (oggi [SB-16i](reports/set-base/sb-16i-report.md#cancelli-b-prima-di-cambiare-la-bozza), `sb-16i/live-identity.json`); **impronte di riferimento dal 3 dicembre 2026** ([SB-33s Fase B](reports/set-base/sb-33s-report.md#fase-b), [D239](set-base-decisioni.md#decisioni-del-proprietario) (5)): da quando `Bench.shownSource` scrive `%TEMP%/<resto>` la bozza fuori dal repository non porta più il nome utente, e il banco vivo dà JSON `3fa8fc0c…` (266.840 B) e Markdown `46cf4c5f…` (26.083 B), attese su ogni macchina, con la fixture in `%TEMP%/bm-sb16g2b2-live`: **confermata su GESUCCA_PC_UFF (utente gesucca), confermata anche su PEDM17** | JSON e Markdown identici byte per byte alla base |
| gli stessi file, **per** cambiare la partita viva | prima l'area [regolamento e set](#regolamento-e-set); poi l'identità viva come nuova base | la differenza è quella decisa e il rapporto la dichiara con la decisione |
| qualsiasi file di `server/src/main`, `server/pom.xml`, i test di contesto o della CLI (servizi, `api`, `conf`, `repo`, `com/gsc/bm/bozza`, risorse, e anche motore e modello: gli scenari applicativi giocano partite vere) | `./scripts/build.ps1 -Task TestServerContext -Offline`, poi `python scripts/verify-match-manifests.py` | 0 test falliti o in errore, compresi i test della sicurezza del filo di [QI-3a](reports/qi/qi-3a.md) (`InboundCommandsTest` e `QueueServiceImplTest` in `Test`, `WireSecurityContextTest` qui); tutti i controlli dei manifest PASS |
| ciò che il server espone al client (`api`, estrazione delle viste, `docs/api.md`) | anche l'area [client web](#client-web), con il jar rifatto | come in quell'area |
| `server/src/main/java/com/gsc/bm/career/**`, `tools/carriere/cast.json` o i pacchetti (`tools/carriere/pacchetti/`) (CA-0f F3) | `./scripts/build.ps1 -Task Test -Offline`, `-Task TestServerContext -Offline` con lo scenario della «prova» (`CareerContextTest`), poi `python scripts/verify-match-manifests.py`; il jar si rifà (`-Task Server -Offline`) prima di ogni verifica del client | 0 test falliti o in errore; tutti i controlli dei manifest PASS |
| i tipi di partita `career1vCom`/`careerFfa` o `configuration.career` nell'archivio delle partite (`MatchArchiveService`, `docs/match-archive.md`) (CA-0f F3) | `MatchArchiveTest` e `CareerMatchesTest` (dentro `Test`) | verdi |
| `server/src/main/java/com/gsc/bm/calendar/**` o i fatti delle carriere (`CAR003_FACTS`: `V007`, `CareerFacts`, `CareerFactRepository`) (CA-0f F5, [DC30](ca-plan.md#decisioni)) | `RomeCalendarTest` e `CareerFactsTest` (dentro `Test`), più le verifiche della riga di `career/**` | verdi; una chiave o un tipo di fatto cambiato è una migrazione nuova e una decisione, perché EC-1 li legge |
| `server/src/main/java/com/gsc/bm/economy/**` o le migrazioni dell'economia (tabelle `ECO`: `V008`; premi: `V009`, EC-1b, [E12](ec-plan.md#decisioni)) (EC-1a, [E13](ec-plan.md#decisioni)) | `./scripts/build.ps1 -Task Test -Offline`, `-Task TestServerContext -Offline`, poi `python scripts/verify-match-manifests.py`; le prove dell'economia con il contesto (`-Pcontext-tests` e `-Dtest=Economy*Test`, comando in [CONTRIBUTING](../CONTRIBUTING.md)) | verdi e nessun movimento già scritto cambia: il registro è append-only per trigger, una chiave o un'origine cambiata è una migrazione nuova e una decisione |

Il contesto Spring completo è una verifica separata: i test unitari verdi non provano l'avvio. `com/gsc/bm/bozza` contiene le
fabbriche del profilo `bozza`: il loro isolamento dipende dal profilo e lo prova `BozzaProfileOffContextTest`, che gira solo con
`TestServerContext`.

## Playground e misure

**Percorsi:** `server/src/main/java/com/gsc/bm/sim`, `server/src/main/java/com/gsc/bm/model/cards/base`, `server/src/test/java/com/gsc/bm/sim`
(banco, bracci, test della bozza), `server/src/test/resources/set-base/` (dati della bozza). **Protetto:** (a) nulla della bozza
raggiunge la partita viva; (b) una misura di bilanciamento non è confusa da cambiamenti del codice: stesso codice, stessi numeri.

**Niente più deroga in `server/src/main`** (riscritta in SB-34 B1, [D213](set-base-decisioni.md#decisioni-del-proprietario) (2)).
Fino a SB-34 i due package di `server/src/main` erano esentati dall'identità viva e da `TestServerContext` a tre condizioni (diff
solo nei due package, nessun codice vivo che ne dipende, catalogo vivo senza classi di `model/cards/base`). Oggi la seconda e la terza
sono false: da SB-28 la partita viva carica il set con `sim/Draft` e `sim/DraftSource` (`LiveSet` e le fabbriche dei
servizi) e il catalogo vivo usa classi di `model/cards/base`; da SB-34 lì stanno tutte le classi vive delle carte, col loro registro
`SetBaseClasses`, e `PrintedEffects` e `CardClasses` le importano. Quindi `com/gsc/bm/sim` e `model/cards/base` di `server/src/main`
seguono le righe della [partita viva](#partita-viva) come il resto del modello, e in più il passo 0 qui sotto perché la misura li
esegue.

**Cosa resta playground:** i banchi, i bracci e i test della bozza in `server/src/test/java/com/gsc/bm/sim`, i dati della bozza in
`server/src/test/resources/set-base/` (che non entrano nel jar) e le regole che il motore applica solo dietro `Ruleset.playground()`.
Per questi vale la protezione (b): stesso codice, stessi numeri.

| Se cambia | Esegui | Prosegui se |
|---|---|---|
| solo dati della bozza (`server/src/test/resources/set-base/`), rispetto al commit dell'ultima misura di riferimento | nessuna corsa d'identità: `git diff --stat <commit della misura>..` | il diff contiene solo quei dati e documenti |
| `server/src/test/resources/set-base/bozza.json` ([D143](set-base-decisioni.md#decisioni-del-proprietario)) | `python -X utf8 docs/design/set-base/controlla-numeri.py` e `python -X utf8 docs/design/set-base/testi/controlla-testi.py` (dopo `genera-testi.py --scrivi` se cambiano gli effetti) | entrambi escono con 0; un'eccezione nuova a R1–R4 solo con la decisione che la autorizza |
| `server/src/test/resources/set-base/bozza.json` dalla bozza congelata 1.7 ([D166](set-base-decisioni.md#decisioni-del-proprietario), SB-24) | `python -X utf8 docs/design/set-base/controlla-nomi.py` | esce con 0: nessun nome provvisorio (inglese di catalogo, segnaposto, nome ripetuto, flavour mancante) |
| `tools/set-catalog/`, il file del set vivo `server/src/main/resources/sets/base.json`, i mazzi di prova `server/src/test/resources/set-base/mazzi-prova.json` o gli altri ingressi del catalogo (`testi/testi-completi.json`, `testi/slot.json`, `testi/testi_stampati.py`) ([D175](set-base-decisioni.md#decisioni-del-proprietario), SB-26; vivo da SB-28, D182, D183) | `python -X utf8 tools/set-catalog/set_catalog.py --vivo` (rigenera documento del set, allegato, `cards.sqlite`, copie client e manifest), poi `python -X utf8 scripts/check-rules.py`; se cambiano generatore o controllo, anche `python -X utf8 tools/set-catalog/prova-errori.py`; se cambia il file del set, anche i test del server e la stampa (`tools/print-cards/`) | verde: catalogo vivo identico alla generazione, schede e testi brevi coerenti coi loro generatori, starter con nome e categoria, nessun «Ultimo colpo»; `prova-errori.py` tutto OK |
| `tools/print-cards/` (stampa del set vivo e delle bozze; SB-25 B2, set vivo da SB-28) | `python -X utf8 tools/print-cards/test_generator.py` e `python tools/print-cards/verify.py` (anche su `output/pdf/botte-micidiali-starter.pdf`); poi alcune pagine guardate (senza Poppler con PyMuPDF, [README](../tools/print-cards/README.md#verifiche-riproducibili)) | test verdi e `verify.py` OK; nessun fronte rifiutato; i PDF vivi committati in `output/pdf/` cambiano solo se cambia il set vivo, e allora si rigenerano |
| codice che la misura esegue: i due package, il banco e i bracci nei sorgenti di test, oppure motore e bot | **passo 0 d'identità**, prima di cambiare la bozza: codice nuovo con la bozza di riferimento precedente, contro il passo 0 di riferimento ([procedura](reports/set-base/sb-16i-report.md#evidenze-e-riproduzione): `-Phase identity`) | `matrix.json`, `observations.json`, `draft.json`, `deck-observations.json` identici byte per byte |
| motore o bot | anche le righe della [partita viva](#partita-viva) | come in quelle righe |
| logica nuova dei bot o dei loro modelli (`TurnForecast`, `ViewTable`) | i test di fedeltà (`TurnForecastFidelityTest`, `ViewTableFidelityTest`), sulle bozze e sui bracci che il prompt indica | tutti i turni confrontati coincidono; le esclusioni sono quelle previste dalla verifica e dichiarate |

**Obblighi di una misura** ([piano del Set Base](set-base-plan.md#bilanciamento-metodo-e-criteri)): passo 0 di fattibilità, tetto dei
giri e budget di calcolo fissati prima; ogni misura dichiara seme, numero di partite, bot e versione della bozza; i numeri si
decidono con la delega di D38, i ridisegni vanno al proprietario; una sola misura o un solo Maven per macchina.

## Client web

**Percorsi:** `client-web/` (per `client-web/tools` e `run.ps1` vale anche [strumenti condivisi](#strumenti-condivisi)). **Protetto:**
le regole di non regressione ([1–9](client-c3-plan.md#regole-di-non-regressione), [10–18](client-c4-plan.md#regole-di-non-regressione)),
`BASE_750`, i limiti di `Size`, durate e calendario della sequenza. Comandi, insidie e punti di revisione:
[verifiche del client](verifiche-client.md).

| Se cambia | Esegui | Prosegui se |
|---|---|---|
| qualsiasi file di `client-web/` | `./client-web/run.ps1 -Task Test`, `-Task Build`, `-Task Size` (con `BM_OUT`) | verdi; `Size` entro i [limiti](verifiche-client.md#punti-di-revisione); `BASE_750` invariato |
| ciò che si vede o si gioca (`src`, `public`) | le Playwright che il prompt elenca, scelte dalla regia fra i compiti `Verify…` secondo ciò che il blocco tocca ([cosa copre ciascuna](../client-web/README.md#verifiche)), a 1366×768 e 844×390, più 1920×1080 per `Verify` e `VerifyLayout` | verdi, oppure rossi che corrispondono a una voce del [registro dei rossi noti](reports/rossi-noti.md) |
| la scena, la bacheca, i movimenti o i derivati delle carriere (`client-web/src/career/**`, `client-web/career-assets/**`) | `./client-web/run.ps1 -Task VerifyCareers` e `-Task CareerBench` (misura **esclusiva**, da sola sulla macchina; CA-0g G3–G6), poi `-Task Build` per la build standard. Da CA-0f F4 ([DC34](ca-plan.md#decisioni)) `VerifyCareers` gira prima contro un doppio del server dentro Playwright e poi col jar vero (`career-verify-server.mjs`): il jar si rifà prima (`./scripts/build.ps1 -Task Server -Offline`); `CareerBench` gira contro il doppio | traccia della «prova» in Edge dalla bacheca nelle tre viewport, anche con movimento ridotto; stati della bacheca pari a `statiMappa`, rilascio delle risorse e picco per schermata entro 32 MiB, bacheca inclusa; zero difetti visibili al banco su ritratti, bocche e cambio d'espressione (nodo D; a 4× gli zeri al cambio non provano il raccordo); i fotogrammi lunghi e la copertura tra sorgenti si riportano; da G6 la bacheca al banco in due aperture vive (dopo i nodi A e B), dove contano i fotogrammi lunghi, e la sonda del tocco nel nodo D (`client-web/tests/career-touch-probe.mjs`): 0/8 col tocco e 0/3 col clic; da CA-0g G7 ([DC36](ca-plan.md#decisioni)), per la bacheca, con un'anteprima `-Task Serve -Careers`, la sonda del tocco dei nodi (`client-web/tests/career-board-tap-probe.mjs`, esclusiva): uscita 0, gestori di apertura più chiusura entro 50 ms a CPU 4× nelle due viewport e pause col cartoncino aperto come prima |
| l'ingresso nelle carriere: il ramo dietro `__BM_CAREERS__` di `client-web/src/main.tsx` (accesso sulla pagina di una carriera) o `client-web/src/career/login-note.tsx` (CA-0g G7, [DC35](ca-plan.md#decisioni)) | con un'anteprima `./client-web/run.ps1 -Task Serve -Careers`, `node client-web/tests/career-login-probe.mjs` (Playwright, **esclusiva**; WebKit se installato, altrimenti Edge), più `-Task Build` a interruttore spento con la `dist` confrontata file per file con quella della base | uscita 0 a 390×844 e 844×390: scheda dell'accesso della carriera larga e centrata come quella ordinaria, con la riga dentro dopo il motto; campi conservati dopo un accesso rifiutato; hub → carriera sullo stesso documento e senza accesso, anche dopo il secondo piano; «Linea caduta» a una caduta come sull'hub; `dist` spenta identica alla base |
| i rami dietro `__BM_CAREERS__` fuori da `client-web/src/career/**`: il blocco delle carriere di `client-web/src/session.ts` e `hub.tsx` (CA-0f F4, [DC32](ca-plan.md#decisioni)), il pannello di fine partita di carriera in `client-web/src/table.tsx` con `career/match.ts` (CA-0f F6, [DC35](ca-plan.md#decisioni) (2)) | `-Task Build` a interruttore spento con la `dist` confrontata file per file con quella della base (comando in [CONTRIBUTING](../CONTRIBUTING.md)); `-Task Test` con e senza `BM_CAREERS=1`; `VerifyCareers` col jar rifatto | `dist` spenta identica alla base (altrimenti anche `VerifyPublic` e `VerifyModes` a interruttore spento, come in F4); verdi |
| disposizione, dimensioni o geometria | in più `Verify`, `VerifyFfa`, `VerifyAim`, `VerifyLayout` a 750×292, confrontate con il commit di base | conteggi non peggiori della base (regola 18) |
| come la scena di gioco crea o distrugge i nodi Pixi (`client-web/src/scene.ts`, `dispose.ts`) | `node tools/heap-probe.mjs` a 1366×768 e 844×390, misura **esclusiva** (SB-33m, [D240](set-base-decisioni.md#decisioni-del-proprietario)) | uscita 0: heap dopo GC entro 5 MB per turno dopo il turno 3, almeno 15 turni |
| fine di una tappa del client, o quando il piano lo chiede | la matrice completa: `./client-web/run.ps1 -Task VerifyAll -Parallel 4 -Split 'resolution,ffa'` | come stabilisce il piano della tappa |
| server, regolamento o set, prima di una verifica del client | `./scripts/build.ps1 -Task Server -Offline` | jar rifatto |

## Carriere

**Percorsi:** `tools/carriere/`, `prototipi/carriere/`, `docs/carriere/` e le storie del serbatoio (`docs/design/carriere/*-dialoghi.md`). **Protetto:**
il [formato delle carriere](carriere/formato.md) e i numeri del controllo sulle storie (nodi, stati, finali, avvisi). Il prototipo non è parte del prodotto.

| Se cambia | Esegui | Prosegui se |
|---|---|---|
| una storia, il cast (`tools/carriere/cast.json`), il catalogo dei modificatori (`docs/carriere/modificatori.md`), il formato, lo strumento, o i mazzi del set (`server/src/main/resources/sets/base.json`, che lo strumento legge per il legame personaggio → starter) | il controllo delle carriere: `./tools/carriere/run.ps1 -Task Check` (confronta anche i pacchetti committati; dopo una storia, il cast usato o un modificatore usato alzare la versione in `carriere.json` e `-Task Package`); per lo strumento anche `-Task Test`, e per il prototipo `./prototipi/carriere/run.ps1 -Task Test` e `-Task Check`; da G1 (CA-0g), quando il client li importa, per il motore condiviso (`tools/carriere/src/gioco/`) o lo strumento anche `./client-web/run.ps1 -Task Test` e `-Task Build`; da F1 (CA-0f), per i pacchetti (`tools/carriere/pacchetti/`) o le tracce (`tools/carriere/tracce/`) anche le prove delle carriere del server (`-Dtest=Career*Test`, comando in [CONTRIBUTING](../CONTRIBUTING.md); le impronte di `CareerMapTest` si ricalcolano col TS) | 0 errori; numeri uguali a prima, o ogni differenza spiegata nel rapporto |

## Economia

**Percorsi** `tools/economia/`, `docs/economia/` e rapporti `docs/reports/ec/`. **Protetto** l'isolamento dal gioco, la lettura
dei mazzi secondo R02 e i vincoli del [modello](economia/modello.md).

| Se cambia | Esegui | Prosegui se |
|---|---|---|
| simulatore, parametri o ingressi di una misura dell'economia | i test e il run completo indicati in [CONTRIBUTING](../CONTRIBUTING.md), più le verifiche [Sempre](#sempre) pertinenti | test verdi, entrambe le famiglie di scenari presenti per tutti i profili, vincoli del modello rispettati e differenze nelle misure spiegate nel rapporto |

## Client di debug

**Percorsi:** `client-debug/`. **Protetto:** la parità delle funzioni e le copie delle regole.

| Se cambia | Esegui | Prosegui se |
|---|---|---|
| qualsiasi file | le verifiche «Sempre» (`Test` comprende i test del client di debug; `check-rules.py` le copie) | verdi |

## Strumenti condivisi

**Percorsi:** `scripts/`, `client-web/tools/`, `client-web/run.ps1`, `.tools` (non tracciato). **Protetto:** uno strumento controlla
la stessa cosa di prima.

| Se cambia | Esegui | Prosegui se |
|---|---|---|
| un verificatore o uno script di build o di controllo | lo strumento sul commit di base e sul commit nuovo, senza altre modifiche | stessi casi visti e stessi esiti; ogni differenza è spiegata nel rapporto |
| `.tools` danneggiato | `python scripts/bootstrap.py`, da una sola sessione che avvisa le altre prima e dopo | strumenti presenti con le impronte di `scripts/toolchain.json` |

**Obblighi:** passo «con proposta»; il rapporto ha una sezione per le altre macchine; lo strumento si pusha prima del blocco che lo
usa altrove.

## Istanza privata

**Percorsi:** `deploy/`. **Protetto:** il server mai pubblicato e le sole tre vie inoltrate; niente si perde senza un flag esplicito; nessun segreto, nome o
indirizzo vero in git.

| Se cambia | Esegui | Prosegui se |
|---|---|---|
| uno script o `lib.sh` | `bash -n` sugli script e `python deploy/prove/prova.py` | 20 casi verdi (o di più) |
| Dockerfile, `compose.yml`, `Caddyfile`, unità systemd | la prova di DE-1e corrispondente, sulla VM | come dice la tabella in [deploy/README.md](../deploy/README.md#prove-di-de-1e) |
| le risorse di `server/pom.xml`, gli import del client fuori da `client-web`, una migrazione | controllare l'elenco dei file in `rilascia.sh` e nei `.dockerignore` | tutto ciò che la build legge è nel contesto |

## Fuori dal repository

Istanze online, account, credenziali, DNS, spese, pubblicazioni: nessuna prova è possibile dal repository. Le azioni le fa il
proprietario; l'agente prepara script e istruzioni. Segreti e dati applicativi non entrano in git ([CONTRIBUTING.md](../CONTRIBUTING.md)).
