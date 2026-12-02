# DE-1a — Spring Boot 2.7.18

**Esito: accettato il 2 dicembre 2026 ([decisione](#decisione-del-proprietario)).** Il server sulla 2.7.18 passa tutte le verifiche senza attesi cambiati e apre la copia di un
database vero. Il primo giro del client aveva aperto uno STOP (1 e 2): `VerifyProfile` rossa perché lo strumento cercava BCrypt in `spring-security-core`.
Il proprietario ha autorizzato la correzione ([DP4](../../de-plan.md#decisioni)): `VerifyProfile` ufficiale **verde a entrambe le misure**.

## Stato del lavoro

- Base (`9fc159d`): `Test`, contesto, manifest, jar, sonde. Modifica: genitore a 2.7.18, via OAuth, un bean. Verifica: fino al giro del client.
- STOP, risposta del proprietario, correzione dello strumento, confronto sui due jar, giro ufficiale. `server/target` e `client-web/dist` (condiviso) sono di questo blocco.

## Versioni

| Componente | Prima | Dopo |
|---|---|---|
| Spring Boot · Framework · Security | 2.4.3 · 5.3.4 · 5.4.5 | 2.7.18 · 5.3.31 · 5.7.11 |
| Spring Data JPA · Hibernate | 2.4.5 · 5.4.28 | 2.7.18 · 5.6.15 |
| Tomcat · Jackson · snakeyaml | 9.0.43 · 2.11.4 · 1.27 | 9.0.83 · 2.13.5 · 1.30 |
| sqlite-jdbc (sqlite-dialect resta 1.0) | 3.32.3.3 | 3.36.0.3, con la libreria `Linux/aarch64` |
| Logback · log4j-api · jakarta.mail · HikariCP | 1.2.3 · 2.13.3 · 1.6.5 · 3.4.5 | 1.2.12 · 2.17.2 · 1.6.7 · 4.0.3 |
| JUnit · Mockito · Lombok | 5.7.1 · 3.6.28 · 1.18.18 | 5.8.2 · 4.5.1 · 1.18.30 |
| maven-compiler-plugin (surefire resta 2.22.2) | 3.8.1 | 3.10.1 |

Java 11. Librerie nel jar: da 71 a 66. Alberi completi: [prima](de-1a/dipendenze-2.4.3.txt), [dopo](de-1a/dipendenze-2.7.18.txt).

## Adattamenti

- `server/pom.xml`: genitore 2.7.18; **tolta `spring-security-oauth2`**. Prova: nessuna classe la nomina (`oauth`, `org.codehaus`) e compilazione, test e avvio passano senza.
- `conf/http/EmptyMessageErrorAttributes` (nuovo, senza rami): Boot 2.5+ toglie `"message":""` dai corpi d'errore REST; il bean lo rimette. Senza,
  89 sonde su 186 cambiavano solo in questo. Il contratto REST è protetto, quindi si conserva.
- `client-web/tools/verify-profile.mjs` (DP4): `spring-security-crypto` nella regex dei jar di `bcrypt()` e commento aggiornato.
- Nient'altro: nessun riferimento circolare (niente `allow-circular-references`), `WebSecurityConfigurerAdapter` resta, configurazioni e test invariati.

## Verifiche

| Verifica | Base 2.4.3 | 2.7.18 |
|---|---|---|
| `Test -Offline` | 1606 server (23 saltati), 62 client di debug, verde | uguale, verde |
| `TestServerContext -Offline` | 1817 (23 saltati), **1 rosso** (R3) | 1817 (23 saltati), verde |
| `verify-match-manifests.py` | PASS | PASS |
| `check-rules.py` | verde (dentro `Test`) | verde |
| jar `-Offline` | fatto | fatto |
| client, giro a campione ([riepilogo](de-1a/client-run-summary.json)) | non eseguito | 13/15: rosse le due `profile` (strumento non ancora corretto) |
| `VerifyAll -Only 'profile'`, strumento corretto, jar rifatto ([riepilogo](de-1a/client-profile-run-summary.json)) | vedi confronto | **2/2 verde** |

Il giro del client è `VerifyAll -Only 'test,build,size,verify,modes,lifecycle,decks,public,profile' -Measures 1366x768,844x390` sul jar ricostruito. Avviso
dello strumento, non un rosso: `verify-844x390` `unpayableSeen = 0`. `VerifyLifecycle` verde a entrambe le misure (R28 non comparsa). Log in `%TEMP%\de1a`, `%TEMP%\de1a-base-*` e
`%TEMP%\bm-verify-all-2026-12-02T13-42-40-277Z-BZiwJR`.

## Rossi

- **R3** (base): `QuickDuelCliTest.aBaseAndAnAdvancedHumanPlayTheirOwnStarters`, «Event timeout». Noto. R27 non è comparsa.
- **Nuovo, chiuso in questo blocco:** `VerifyProfile`, «package org.springframework.security.crypto.bcrypt does not exist». BCrypt sta ora in
  `spring-security-crypto`, jar a sé. Non è preesistente: sulla 2.4.3 lo strumento originale è verde ([confronto](#confronto-dello-strumento)).
- Non è un rosso: a ogni chiusura di contesto nei test Tomcat avvisa dei thread (`WebappClassLoaderBase`, 345 righe contro 0).
  L'eccezione «after connection closed» compare una volta in entrambi.

## Confronto dello strumento

`VerifyProfile` a 1366×768 e 844×390, `BM_OUT` in `%TEMP%\de1a\toolcmp` ([dati](de-1a/verify-profile-confronto.json)):

| Strumento | Jar | Esito alle due misure |
|---|---|---|
| originale | 2.4.3 (`%TEMP%\de1a\old.jar`, di `9fc159d`) | verde |
| corretto | 2.4.3 | verde |
| corretto | 2.7.18 | verde |

Stessi 13 passi nello stesso ordine in tutte e sei le corse (`sameSteps` vero). Le differenze sono orari, nomi dei file scaricati, millisecondi, personaggi e
carte estratti con i controlli e i conteggi che ne dipendono, ordine dei posti in FFA. I nomi confrontati in una FFA (`diagnosticsFfa.A.checkedNames`) sono 0 in una
corsa: dipende dalle carte estratte; l'asserzione dello strumento è sul primo turno 1v1 ed è passata. `accounts` è 5 o 6 anche
fra le due corse dell'originale sul jar vecchio (lettura durante la semina di `devErin`). Nel confronto il commento del file diceva «since 5.7»;
corretto in «with Boot 2.7» prima del giro ufficiale, la riga di codice è la stessa. Il jar di `server/target` è stato salvato e ripristinato a ogni corsa, con impronta
`DD9D5F76…` prima e dopo; poi rifatto (`010E7B0F…`) e rifatto di nuovo da `VerifyAll` (`6D389F17…`, quello che è lì ora).

## Avvio e memoria

Cinque avvii per jar, alternati, profilo `local` e database temporaneo, 20 s dopo l'avvio, heap predefinito
([dati](de-1a/avvio-memoria.json)). Avvio = «Started … in»; memoria residente = working set.

| | 2.4.3 | 2.7.18 |
|---|---|---|
| Avvio, mediana (min–max) | 8,4 s (7,0–9,0) | 6,3 s (5,5–6,4) |
| Working set, mediana (min–max) | 571 MiB (569–648) | 508 MiB (499–623) |
| Memoria privata, mediana | 887 MiB | 897 MiB |

## Database esistente

Copia di `server/data/bm.sqlite` con i file accanto e `.match-recovery` (server fermo, originale con impronta invariata), due copie e due avvii per jar
([dati](de-1a/copia-database.json)): da V004 a V005, `integrity_check` ok, 2142 file di recupero invariati, contenuti delle tabelle uguali fra i due jar, nessun WARN o ERROR.

## Autorizzazione

186 sonde sullo stesso scenario, senza e con HTTP Basic sintetico: **0 differenze** in stato, intestazioni, corpo e frame STOMP
([dati](de-1a/autorizzazione.json)). Fra queste: accesso, registrazione e POST dei log anonimi; letture dei log negate senza credenziali; rotte ignote negate;
percorsi `..`, `//`, `;`, `%2F` rifiutati; CORS; origine estranea 403 su `info`, `xhr`, `jsonp`, `eventsource` e handshake; STOMP senza credenziali, con
password sbagliata, SEND e SUBSCRIBE prima di CONNECT rifiutati; destinazioni altrui e seconda sessione rifiutate.

## Non verificato

ARM64 (solo la presenza della libreria nativa); heap `-Xmx1g`; profilo `heroku` e SMTP; giro del client sulla base; ritorno da 2.7.18 a 2.4.3 sullo stesso database.

## Per le altre macchine

Dopo il pull: una build Maven **online** (`./scripts/build.ps1 -Task Server`, senza `-Offline`), che rifà anche il jar; poi tutto torna `-Offline`.
Il commit dello strumento viene **prima** dell'aggiornamento (funziona su entrambe le versioni); si pushano **insieme**: la 2.7.18 con lo strumento vecchio
lascia `VerifyProfile` rossa.
Dopo l'unione con SB-33, `Test`, `TestServerContext` e manifest si ripetono sullo stato comune (DC19).

## Scelte prese

1. OAuth rimossa, non aggiornata. 2. `"message":""` conservato con un bean, invece di accettare il corpo nuovo. 3. Nessun commit finché lo STOP era aperto, poi due commit.
4. `dependency:tree` ha scaricato il suo plugin da Maven Central in `.tools/m2`.

## Domande

Nessuna aperta. La domanda 1 (correzione dello strumento) ha avuto risposta: [DP4](../../de-plan.md#decisioni).

## Decisione del proprietario

2 dicembre 2026, «Sì, accetto DE-1a» ([DP5](../../de-plan.md#decisioni)). Scelte prese confermate.
