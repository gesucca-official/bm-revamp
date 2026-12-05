# Contribuire a Botte Micidiali

Prima di lavorare leggere [AGENTS.md](AGENTS.md), la [guida locale](docs/setup.md)
e il [regolamento](docs/game-rules.md) con i documenti di set ([Set Base](docs/sets/base.md)),
fonte normativa del gioco.

Ogni cambiamento deliberato al comportamento richiede prima una versione e una
motivazione nel regolamento (sistema) o nel documento del set (carte), poi test, codice, descrizioni SQLite e copia client
nella stessa modifica. Non aggiornare gli attesi per accettare regressioni.

Quali verifiche eseguire dipende da ciò che la modifica tocca: lo stabilisce la
[tabella delle aree](docs/aree-protette.md), fonte unica della scelta. Questa
pagina dà i comandi. Quelli del server, dalla radice (i primi due per ogni
modifica al server, gli altri due quando la tabella li chiede):

```powershell
./scripts/build.ps1 -Task Test -Offline
python scripts/check-rules.py
./scripts/build.ps1 -Task TestServerContext -Offline
python scripts/verify-match-manifests.py
```

Per il catalogo vivo, generato dal file del set (SB-26, vivo da SB-28; [tabella delle aree](docs/aree-protette.md)):
rigenera, controlla e prova che un disallineamento voluto faccia fallire il controllo:

```powershell
python -X utf8 tools/set-catalog/set_catalog.py --vivo
python -X utf8 scripts/check-rules.py
python -X utf8 tools/set-catalog/prova-errori.py
```

Un catalogo di prova (per esempio con un'espansione) si genera in una cartella con
`set_catalog.py --out CARTELLA` e si controlla con `check-rules.py --candidate CARTELLA`.

Il contesto completo verifica anche l'avvio e gli scenari applicativi; i soli
unit test non lo sostituiscono. Nella proposta descrivere problema, risultato e
verifiche realmente eseguite, indicando eventuali limiti.

Per le carriere (storie, cast, formato o strumento, [tabella delle aree](docs/aree-protette.md#carriere)):

```powershell
./tools/carriere/run.ps1 -Task Check
./tools/carriere/run.ps1 -Task Test
./tools/carriere/run.ps1 -Task Package
```

`Check` converte e controlla ogni storia del serbatoio e la prova del prototipo contro il cast: per storia nodi, stati, finali, errori
e avvisi (esce con 1 se c'è un errore) e confronta i pacchetti JSON committati (`tools/carriere/pacchetti/`) con quelli che si genererebbero: dopo una modifica a una storia o al cast che usa, alzare la `versione` in `tools/carriere/carriere.json` e rigenerarli con `-Task Package`; dopo un cambio del formato (`FORMATO` in `tools/carriere/src/formato.ts` e `CareerPackageReader.FORMATO` nel server, CA-0f F6) rigenerarli senza alzare le versioni (F13 del [formato](docs/carriere/formato.md)), e rifare il jar. Per le sole prove del prototipo: `./prototipi/carriere/run.ps1 -Task Test`.

Per il client delle carriere (CA-0g) i comandi sono nel [README del client](client-web/README.md#verifiche-delle-carriere) e la scelta nella [tabella delle aree](docs/aree-protette.md#client-web): `VerifyCareers`, `CareerBench`, la sonda del tocco nel nodo D (`client-web/tests/career-touch-probe.mjs`) e, per l'ingresso nelle carriere, la sonda dell'accesso (`client-web/tests/career-login-probe.mjs`, CA-0g G7) e, per la bacheca, la sonda del tocco dei nodi (`client-web/tests/career-board-tap-probe.mjs`, CA-0g G7), tutte esclusive. Il codice delle carriere sta dietro l'interruttore `__BM_CAREERS__`: la build standard (`-Task Build` senza `BM_CAREERS`) deve restare identica, file per file, a quella del commit di base. Per confrontarla, dalla radice, dopo `-Task Build` sul commit di base e poi sul lavoro, con un nome diverso per ciascuno:

```powershell
$d = (Resolve-Path client-web/dist).Path; Get-ChildItem $d -Recurse -File | Sort-Object FullName | ForEach-Object { "$((Get-FileHash $_.FullName -Algorithm SHA256).Hash)  $($_.FullName.Substring($d.Length))" } | Set-Content -Encoding utf8 "$env:TEMP/dist-base.sha"
```

Le due liste devono coincidere riga per riga (`Compare-Object (Get-Content "$env:TEMP/dist-base.sha") (Get-Content "$env:TEMP/dist-lavoro.sha")` non stampa nulla).

Il motore delle carriere del server (CA-0f) ripete le tracce di conformità (`tools/carriere/tracce/`) sui pacchetti del jar; la sola
prova di conformità, dalla radice (con `-Dtest=Career*Test` tutte le prove delle carriere del server; Maven è una verifica esclusiva):

```powershell
$env:JAVA_HOME = "$PWD/.tools/zulu11.84.17-ca-jdk11.0.29-win_x64"; ./.tools/apache-maven-3.6.3/bin/mvn.cmd -f server/pom.xml -s scripts/maven-settings.xml "-Dmaven.repo.local=$PWD/.tools/m2" -B -o test "-Dtest=CareerConformanceTest"
```

Lo scenario del giro salvato (CA-0f, F2) gioca la «prova» sugli endpoint veri fino a un finale e la ritrova dopo il riavvio del server;
è una prova di contesto, quindi gira con `TestServerContext` oppure da sola:

```powershell
$env:JAVA_HOME = "$PWD/.tools/zulu11.84.17-ca-jdk11.0.29-win_x64"; ./.tools/apache-maven-3.6.3/bin/mvn.cmd -f server/pom.xml -s scripts/maven-settings.xml "-Dmaven.repo.local=$PWD/.tools/m2" -B -o -Pcontext-tests test "-Dtest=CareerContextTest"
```

Per l’economia ([tabella delle aree](docs/aree-protette.md#economia)):

```powershell
python -X utf8 -B -m unittest discover -s tools/economia
python -X utf8 -B tools/economia/run.py
```

Il secondo comando esegue D e R con il seme e le ripetizioni di `parametri.json`, ferma il calcolo dopo 10 minuti e scrive le
misure in `docs/reports/ec/ec-0c/`. Per una misura dichiarata con un campione diverso usare `--ripetizioni` e `--seme`.

Per il client web le verifiche e le misure ufficiali sono nel [README del client](client-web/README.md#lancio-unico-c4-1-o23)
e nel [piano C4](docs/client-c4-plan.md#obiettivo-e-regole-comuni): 1366×768 e 844×390 per tutte, e dal 10 novembre 2026
anche **1920×1080 per `Verify` e `VerifyLayout`** (C4-11). Da C4-1c il giro predefinito la include per queste due sole verifiche.
Consolidamento e matrice completa di fine C4 (D16 del piano C4):

```powershell
./client-web/run.ps1 -Task VerifyAll -Parallel 4 -Split 'resolution,ffa'
./client-web/run.ps1 -Task VerifyAll -Parallel 4 -Split 'resolution,ffa' -Publish docs/reports/client-c4/<blocco>
```

Una sola VerifyAll per macchina; aim e layout da sole alla fine, dopo 15 s di quiete. Senza `-Parallel` resta la serie su 8080/4320.
N>4 non equivale al consolidamento e non pubblica; ogni parte divisa ha 15 min di tempo massimo, poi rosso con log e processi propri chiusi.
Sull'altra macchina nessun obbligo di parallelo: prima un giro di prova con `-Parallel 2 -Split 'resolution,ffa'`.
Un rosso del pool si rilancia da solo a macchina ferma, prima di attribuirlo; per esempio (stesso jar ricostruito in precedenza):

```powershell
./client-web/run.ps1 -Task VerifyAll -ReuseJar -Only 'test,build,size,ffa' -Measures 844x390
```

`-Only`, `-Measures`, `-Quick`, `-ReuseJar` e `-ReuseClient` dichiarano giri parziali o riusi nel riepilogo; per `-Only` includere sempre
`test,build,size`. `-Measures 1920x1080 -Only 'test,build,size,verify,layout'` resta disponibile come giro dichiarato, non pubblicabile.
Per blocco valgono le verifiche mirate di D16 del piano C4; la matrice completa si esegue alla fine di C4.
Insidie e punti di revisione: [verifiche del client](docs/verifiche-client.md).

Documenti e revisione. Il controllo dei link (relativi e ancore dei `.md` in `docs/`, `CONTRIBUTING.md`, `AGENTS.md`,
`client-web/README.md`; esce con 1 se ce ne sono di rotti) e il riepilogo di un blocco per chi lo rivede (file per categoria e fuori
`--scope`, righe di test con attesi e di strumenti con numeri, peso delle evidenze, esiti dei `run-summary.json`, messaggi dei commit):

```powershell
python scripts/check-links.py
python scripts/review-block.py <base>..<testa> --scope 'client-web/src/*,client-web/tests/*'
```

Non includere database applicativi, journal di recupero, credenziali, cache o
log locali. Il catalogo `server/src/main/resources/cards.sqlite` e i PDF di
stampa già prodotti sono invece parte del repository. Non rigenerare i manifest
I22 per farli corrispondere a modifiche successive: documentano una base storica.

## Diritti

Il progetto mantiene la precedente indicazione «All rights reserved».
Non è stata concessa una licenza open source né definito un accordo standard
per i contributi. Concordare con il proprietario le condizioni prima di inviare
codice o materiali; la pubblicazione non modifica i diritti preesistenti.
