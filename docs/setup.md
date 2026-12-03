# Preparazione, avvio e verifiche

La base I22 è stata approvata il 26 ottobre 2026: regolamento **1.6**, schema
applicativo **V001–V003**, client debug e CLI, quattro modalità locali.
Il client corrente è `client-debug/` (prima `bm-web-client/`): Phaser e il
selettore grafico/debug sono stati rimossi, senza modificare il gioco.
Il server è in `server/` (prima `bm-server/`); il nome Maven e il JAR
`bm-server-0.0.1-SNAPSHOT.jar` restano invariati.
I percorsi nei report, nei manifest PDF e negli script del candidato storico I22 identificano
lo snapshot originale e restano invariati; nei report soltanto la destinazione dei
collegamenti ai sorgenti è stata aggiornata a `server/` e `client-debug/`.
Stato corrente e indice dei documenti in [docs/README.md](README.md). La scena C0
del client animato ha una guida propria in [client-c0/revision](../client-c0/revision/README.md),
con runtime Node isolato. La [roadmap](roadmap.md) conserva criteri e risultati; le precedenti istruzioni
operative sono nello [storico](history/setup-pre-i22.md).

## Prima installazione

Servono Windows x64, PowerShell, Git e Python 3.12. Dalla radice del clone:

```powershell
python scripts/bootstrap.py
./scripts/build.ps1 -Task Install
./scripts/build.ps1 -Task Server
./scripts/build.ps1 -Task Client
```

Il bootstrap installa Java, Maven e Node nelle versioni e con i checksum di
[`toolchain.json`](../scripts/toolchain.json), senza cambiare le impostazioni
globali. Il primo download e la prima risoluzione delle dipendenze richiedono
rete. Le successive build possono usare `-Offline` se `.tools/m2`,
`.tools/npm-cache` e `client-debug/node_modules` sono già popolati.
La toolchain recupera lo stack legacy; la pubblicazione dei sorgenti non
certifica un servizio pronto per l'esposizione pubblica.

## Avvio locale

Il client per giocare (e per i playtest) è il **client web** su `http://127.0.0.1:4320`: avvio e istruzioni per chi
prova il gioco in [client-web/README.md](../client-web/README.md#avvio-locale). Serve lo stesso server qui sotto; il jar
va costruito prima («Prima installazione», poi `./scripts/build.ps1 -Task Server -Offline` dopo ogni pull). Il client di
debug, sotto, resta come riferimento diagnostico.

```powershell
./scripts/dev.ps1 -Task Server -SeedAccounts
# In un secondo terminale, sempre dalla radice (client di debug):
./scripts/dev.ps1 -Task Client
```

Aprire `http://localhost:4200/hub`. Gli account sintetici facoltativi sono
`devAlice/local-alice`, `devBob/local-bob`, `devCarol/local-carol`,
`devDave/local-dave` e `devErin/local-erin`; il provisioning non sovrascrive
identità esistenti. Ai riavvii basta `./scripts/dev.ps1 -Task Server`.
Fermare i processi con Ctrl+C prima di ricompilare. Non usare Procfile,
`start:heroku` o `server.js` legacy per l'avvio locale. [Guida CLI](cli.md).

Il server ascolta su `127.0.0.1:8080`, context path `/api`. Con `dev.ps1` i dati
sono in `server/data/bm.sqlite`; `BM_DATABASE_PATH` consente un percorso
alternativo. Usare un filesystem locale, un solo processo server e un file
separato dal catalogo. Conservare insieme SQLite e `<database>.match-recovery`.
Non occorrono PostgreSQL, SMTP o credenziali reali. La configurazione condivisa
`application-local.yml` è versionata; i segreti restano fuori dal repository.

## Avvio con la bozza del Set Base (SB-8)

Per le prove umane del Set Base (SB-12b, SB-16) il server può giocare la bozza del set invece del catalogo. Il
client web non cambia: il server gli manda le carte e la collezione della bozza.

```powershell
./scripts/build.ps1 -Task Server -Offline          # jar aggiornato, una volta dopo ogni pull
./scripts/dev.ps1 -Task Server -Bozza -SeedAccounts
# In un secondo terminale, dalla radice:
./client-web/run.ps1 -Task Build                   # build aggiornata, una volta dopo ogni pull: Serve mostra dist
./client-web/run.ps1 -Task Serve                   # http://127.0.0.1:4320
```

- **Profilo:** `--spring.profiles.active=local,bozza`. Il profilo `bozza` parte solo insieme a `local` (o `test`) e mai con
  `heroku`; una bozza non valida ferma l'avvio col messaggio del caricatore.
- **Dati separati:** `server/data/bm-bozza.sqlite` (o `BM_DATABASE_PATH`); account, mazzi salvati e partite della bozza non si
  mescolano con quelli del profilo normale. Gli account sintetici si creano anche qui con `-SeedAccounts`.
- **Bozza:** `server/src/test/resources/set-base/bozza.json`, letta da file e non dal jar: per cambiare un numero basta
  riavviare il server. `-Draft <percorsi>` ne sceglie un'altra (più set separati da `;`, come `-Dsim.draft`).
- **Il proprio starter:** in «Con un tuo mazzo» (open 1vCom) compaiono i cinque starter della bozza come mazzi pronti, in sola lettura
  (`starter-spazienzio`, `starter-mara`, `starter-tossico`, `starter-pino`, `starter-gigi`). La collezione e l'editor mostrano
  le carte della bozza; i mazzi costruiti con quelle carte si salvano nel database della bozza.
- **Quick 1vCom, quick 1v1 e FFA:** starter a caso dalla riserva `-Pool` (predefinita: i cinque starter, gli id `starter-*`; un mazzo di prova come `prova-sergio` ci entra solo con `-Pool` esplicito, ed è scelto in «Con un tuo mazzo» o con `-Com`), per esempio
  `-Pool 'starter-spazienzio,starter-mara'` per giocare solo quel matchup.
- **Computer:** `-Com` sceglie il suo mazzo (`pool` = a caso dalla riserva, predefinito, oppure uno starter) e `-Bot` il suo
  stile: `risorse` (predefinito), `aggressivo`, `prudente` (i bot euristici di SB-4) o `casuale` (il computer della partita viva).
  Esempio: `./scripts/dev.ps1 -Task Server -Bozza -Com starter-spazienzio -Bot prudente`.
- **Partite:** l'archivio le marca con `versions.draft` (fonti con SHA-256, set e versione «bozza», riserva, computer e stile),
  oltre al database separato.
- Senza `-Bozza` il server gioca il set vivo (SB-28, SB-29): Set Base 1.0.6 col regolamento 2.5, dal file del set
  `server/src/main/resources/sets/base.json` impacchettato nel jar, coi cinque starter di D182 (quick ne assegna uno a caso).
  I mazzi di prova (`prova-*`, `iso-*`) e i numeri di una bozza diversa restano raggiungibili solo col profilo `bozza`.

## Istanza privata: profilo `online` e account (DE-1b)

Solo il server; immagini, proxy e rilascio sono di DE-1d ([piano](de-plan.md)). Il profilo si avvia **da solo** e vuole due variabili d'ambiente
senza valore predefinito:

| Variabile | Contenuto |
|---|---|
| `BM_PUBLIC_ORIGIN` | l'unica origine ammessa dal WebSocket, per esempio `https://nome.duckdns.org` (senza barra finale; mai `*`) |
| `BM_DATABASE_PATH` | il file SQLite, su un disco locale del container che resta |

```sh
java -jar /app/bm-server-0.0.1-SNAPSHOT.jar --spring.profiles.active=online
```

L'avvio si ferma, prima di aprire il database, se una variabile manca o è vuota, se l'origine contiene `*` o se `online` è attivo insieme a
`local`, `test`, `bozza` o `heroku`. Il profilo ascolta su tutte le interfacce **del container**: la porta 8080 non si pubblica, la raggiunge il
proxy. Gli `X-Forwarded-*` valgono solo da indirizzi privati (la rete dei container). Registrazione chiusa (404), freno ai tentativi di accesso
acceso, log delle partite acceso, posta spenta, nessun amministratore HTTP Basic, «prova» nascosta.

| Proprietà | Predefinito | In `online` |
|---|---|---|
| `app.registration.enabled` | `true` | `false` |
| `app.login-throttle.enabled` | `false` | `true` |
| `app.client-log.max-bytes` · `app.client-log.max-rows` (ovunque) | `2048` · `10000` | uguali |

**Account.** Dentro il container, con lo stesso utente del server, anche a server acceso e a partite in corso (le partite non si toccano):

```sh
docker exec <container> java -cp /app/bm-server-0.0.1-SNAPSHOT.jar -Dloader.main=com.gsc.bm.account.AccountTool \
  org.springframework.boot.loader.PropertiesLauncher crea <nome>
docker exec <container> java -cp /app/bm-server-0.0.1-SNAPSHOT.jar -Dloader.main=com.gsc.bm.account.AccountTool \
  org.springframework.boot.loader.PropertiesLauncher password <nome>
```

Il nome è di 1–32 lettere latine e cifre. La password è casuale e compare **una volta sola** sullo standard output: non va in un log né in un file.
`crea` non riscrive un account che c'è; `password` cambia solo la password. Lo strumento legge `BM_DATABASE_PATH`, rifiuta un database assente o
di un altro schema e non migra mai. Esce con 0 (fatto), 1 (rifiutato, niente scritto) o 2 (uso sbagliato). Una sessione già aperta resta aperta
dopo il cambio; un account in attesa per troppi errori aspetta fino a 5 minuti. Non usare un secondo avvio del server: chiuderebbe le partite
in pareggio (I24).

## Verifiche

```powershell
./scripts/build.ps1 -Task Test -Offline
python scripts/check-rules.py
./scripts/build.ps1 -Task TestServerContext -Offline
python scripts/verify-match-manifests.py
```

La suite ordinaria esegue test server e client. La verifica Spring separata
comprende integrazioni, scenari CLI e riavvii reali e rigenera le evidenze
necessarie al controllo dei manifest. I test ordinari da soli non certificano
l'avvio applicativo. I comandi usano fixture sintetiche separate dai dati locali.

Il candidato storico `I22-3e71300e057687ba` resta legato alla revisione originale.
`python scripts/i22-candidate.py --verify --snapshot` richiede anche gli
artefatti e le evidenze locali originali: non è una verifica eseguibile dal solo
clone. Eseguirla prima di rigenerare build o prove, che possono cambiare hash e
ID. Le modifiche successive non ricevono automaticamente l'approvazione I22.
[Report, approvazione e limiti](reports/i22-report.md).
