# DE-1b — Server dell'istanza privata

**Esito: accettato il 2 dicembre 2026 ([decisione](#decisione-del-proprietario)).** Profilo `online`, registrazione chiusa, freno ai tentativi di accesso, limiti ai log del client e
strumento degli account. Tutte le verifiche verdi, salvo R3 (noto, identico sulla base). Nessun atteso cambiato, nessuno STOP.

## Stato del lavoro

- Base `9395e03`: `Test`, contesto, manifest. Modifica, test, 15 mutazioni, jar vero, sonde. Mentre lavoravo la regia ha unito SB-33 (`dc3c244`): solo
  documenti ed evidenze, nessun file di `server/`, `client-web/` o strumenti. Le verifiche finali sono **sullo stato comune**.
- `server/target` e `client-web/dist` (condiviso) sono di questo blocco.

## Cosa fa ogni punto

| Punto | Come | Dove |
|---|---|---|
| Profilo | `application-online.yml` con `OnlineProfile`, che ferma l'avvio **prima** di bean, database e porta: `BM_DATABASE_PATH` o `BM_PUBLIC_ORIGIN` mancanti o vuote, origine con `*`, oppure `local`, `test`, `bozza`, `heroku` attivi insieme. Ascolto su `0.0.0.0`; `X-Forwarded-*` letti da Tomcat solo da indirizzi privati; nessun amministratore. https non richiesto | `conf/OnlineProfile` |
| Carriere | Nessuna modifica al package. Contesto `online`: «prova» fuori dall'elenco; `open` e `act` → `non-disponibile`; «tutorial» si apre | `OnlineContextTest` |
| Registrazione | `app.registration.enabled` (predefinita accesa): spenta, il controller non nasce e ogni rotta sotto `/sign-up` dà 404. Il test prova che `AuthService` è in mano solo all'accesso e al CONNECT, che nessuna rotta la nomina e che `DevelopmentAccounts` non c'è | `UserSignUpController` |
| Freno | `LoginThrottle` dentro `getAuthTokenOrFail`, sotto la ricerca dell'account | `service/session` |
| Log del client | Corpo letto al più fino al limite + 1 byte, senza guardare `Content-Length`: oltre → **413**. Riga nuova oltre il tetto → **507**, in una sola istruzione SQL (atomica); riscrivere una riga che c'è resta ammesso. 400 e 415 come prima | `ClientLogBodyLimit`, `WebClientLogRepository` |
| Account | `AccountTool` nello stesso jar, senza Spring: `crea` e `password` | `com.gsc.bm.account` |

`report.ts` tollera 413 e 507: ogni risposta non 2xx conta in `stats.failed`, il corpo si legge e non parte un'altra segnalazione (riga 49–56).

## Freno: soglie e perché

- **5 password sbagliate libere**, poi attesa 5 s, 10, 20, 40, 80, 160, **tetto 300 s**; una riuscita azzera; 30 minuti senza errori dimenticano il conto.
- Un accesso normale (`validate` poi CONNECT) con uno o due errori non si avvicina: provato anche tre volte di fila, via rete.
- Al tetto un attaccante ha circa 288 tentativi al giorno per account; le password dello strumento hanno oltre 116 bit. Dimenticare non aiuta: 5
  tentativi ogni 30 minuti sono meno di uno ogni 5 minuti, perché 30 minuti superano 5 attese al tetto (il test lo impone).
- **Memoria:** il conto esiste solo per account **registrati**, quindi al più una voce per account. Nessuno sfratto: provare altri nomi non occupa
  memoria e non cancella l'attesa di nessuno. Un nome non registrato già oggi è rifiutato senza BCrypt. L'attesa non si allunga con i tentativi rifiutati.
- **Insieme:** un controllo in corso conta come errore; dopo le 5 libere ne passa uno alla volta. 32 tentativi simultanei: 5 controlli.
- **Risposta:** `false` con lo stesso stato e le stesse intestazioni; frame ERROR del CONNECT identico. Il tempo cambia (nessun BCrypt), come per un nome ignoto.

## Limiti dei log

2048 byte e 10.000 righe (al più circa 20 MB). Il client web manda al massimo 300 caratteri, 1.800 byte nel caso peggiore più circa 85 di involucro.
Il database locale ha 20 righe. Il client di debug non taglia il messaggio: un errore Angular oltre 2 KB verrebbe rifiutato e non salvato.
In `online` nessuno può svuotare i log: al tetto si smette di salvare.

## Verifiche

| Verifica | Base `9395e03` | Dopo, su `dc3c244` |
|---|---|---|
| `Test -Offline` (con `check-rules.py`) | 1606 (23 saltati), 62 debug, verde | 1630 (23 saltati), 62 debug, verde |
| `TestServerContext -Offline` | 1817 (23 saltati), 1 rosso (R3) | 1851 (23 saltati), 1 rosso (R3) |
| `verify-match-manifests.py` | PASS | PASS |
| Jar vero in `online` ([42 prove](de-1b/jar-online.json)) | — | 42 verdi |
| Sonde di DE-1a su `local` ([dati](de-1b/autorizzazione.json)) | 186 | 186, **0 differenze** |
| Client, 13 passi | — | 13/13 verdi sul jar ricostruito (`b4f2ad21bde781f2`); avviso «VACUOUS?» solo su `unpayableSeen` = 0 in `verify` 1366×768. Un primo lancio non è partito: `-Measures` senza virgolette |
| `git diff --check`, `check-links.py`, `check-rules.py` | — | verdi; 547 file, 0 link rotti. Il jar finale ha lo stesso contenuto di quello delle 42 prove |

**Jar vero**, database in `%TEMP%\de1b`, mai `server/data`: dieci avvii rifiutati col loro messaggio e senza file; registrazione 404; freno da REST e da
STOMP nei due sensi; origini estranee 403; log oltre misura 413 anche senza `Content-Length`; rotte chiuse 401. Strumento: account creato a server acceso,
accesso REST e STOMP, **partita quick in corso ancora viva** dopo quattro esecuzioni (vista ricevuta, registro senza esito, nessun evento `OUTCOME`), cambio
di password, rifiuti; nessuna password nei log del server. Copia del vecchio jar: `%TEMP%\de1b\base.jar`.

**Mutazioni:** [15 su 15 rosse](de-1b/mutazioni.json), ripristinate byte per byte: interruttore della registrazione; freno assente su REST e su CONNECT,
riuscita che non azzera, simultanei, memoria; dimensione e righe dei log; quattro sul profilo e una sul freno acceso in `online`; due sullo strumento.

## Rossi

- **R3**, su base e su stato comune con la stessa firma: `QuickDuelCliTest.aBaseAndAnAdvancedHumanPlayTheirOwnStarters`, «Event timeout». R27 e R28: non comparsi.

## Comandi per DE-1d

```sh
java -Xmx1g -jar /app/bm-server-0.0.1-SNAPSHOT.jar --spring.profiles.active=online     # con BM_PUBLIC_ORIGIN e BM_DATABASE_PATH
docker exec <container> java -cp /app/bm-server-0.0.1-SNAPSHOT.jar -Dloader.main=com.gsc.bm.account.AccountTool \
  org.springframework.boot.loader.PropertiesLauncher crea <nome>       # oppure: password <nome>
```

- Lo strumento gira **con l'utente del server**: un altro utente potrebbe lasciare `-wal` e `-shm` che il server non apre. Richiede `/tmp` scrivibile (SQLite).
- Caddy deve **riscrivere** `X-Forwarded-Host` e `-Proto` (lo fa di suo): un'origine uguale all'indirizzo inoltrato è del server stesso.
- La porta 8080 non si pubblica. `BM_PUBLIC_ORIGIN` senza barra finale.

## Non verificato

Container, Linux e ARM64; il file `-wal` condiviso fra due processi dentro un container; Caddy vero; ascolto su `0.0.0.0` (solo la proprietà: le prove
usano 127.0.0.1 per non aprire la porta sulla rete di casa). Avvio con `-Xmx1g`.

## Per le altre macchine

Dopo il pull **rifare il jar** (`./scripts/build.ps1 -Task Server -Offline`). Nessuna dipendenza nuova, nessuna migrazione, nessuno strumento di verifica cambiato.
`Test`, contesto e manifest sono già sullo stato comune con SB-33 (DC19).

## Scelte prese

1. **Freno spento fuori da `online`** (`app.login-throttle.enabled`): «local behavior is unchanged» preso alla lettera. I limiti dei log invece sono ovunque, come chiesto.
2. Il conto del freno solo per account registrati, invece di una memoria con sfratto.
3. 507 per il tetto di righe, 413 per la dimensione. Il preflight CORS su `/sign-up` in `online` risponde 403, non 404.
4. Nomi degli account: regola della pagina di registrazione, 1–32 caratteri; vale anche per il cambio.
5. Il controllo del profilo è un inizializzatore nominato in `application-online.yml`: come bean arrivava dopo le auto-configurazioni e `online,heroku` falliva
   con un messaggio su `MAIL_HOST`. Niente file in `META-INF`, fuori dal perimetro: per questo le nuove proprietà non sono nei metadati Spring.
6. `HttpSecurityConfig.bcrypt()` statico, così server e strumento usano lo stesso codificatore. `ApplicationDatabase` diviso per aprire senza migrare.
7. `DevelopmentAccountsTest`: un argomento in più nel costruttore, nessun atteso.

## Domande

1. Il freno resta spento in `local` (scelta 1) o lo si vuole ovunque? Si ribalta con un valore predefinito.

## Decisione del proprietario

2 dicembre 2026, «Sì, accetto DE-1b» ([DP6](../../de-plan.md#decisioni)). Domanda 1: il freno resta spento in `local`.
