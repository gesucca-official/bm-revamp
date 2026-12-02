# DE-1d — Immagini, Caddy, rilascio, ritorno, backup

**Esito: accettato il 2 dicembre 2026 ([decisione](#decisione-del-proprietario)).** `deploy/` contiene tutto ciò che serve a installare, rilasciare, tornare indietro, copiare e ripristinare
sulla VM, con le [istruzioni](../../../deploy/README.md). Logica degli script provata qui con controfigure; **Docker, Caddy, Linux, ARM64 e systemd non
provati**: elenco in [Non verificato](#non-verificato). Nessuno STOP: nessun cambiamento a server o client. Nessun push.

## Stato del lavoro

- Base `eaf39f3`; DE-1c ha committato `c043d57` durante il lavoro. `main` era avanti di 24 commit su `origin/main`, non indietro.
- Scritto, provato, corretto. Nessuna build nel checkout: quella del client è stata fatta in una copia (`git archive`) nella cartella temporanea.

## File

| File | Contenuto |
|---|---|
| `server.Dockerfile`, `web.Dockerfile`, i due `.dockerignore` | immagini e contesto ridotto a ciò che si copia |
| `compose.yml`, `Caddyfile`, `.env.example` | servizi, inoltro, configurazione |
| `lib.sh`, `installa.sh`, `rilascia.sh`, `torna.sh`, `backup.sh`, `ripristina.sh`, `account.sh`, `systemd/` | VM |
| `copia-backup.ps1` | PC del proprietario (PowerShell 5.1) |
| `prove/prova.py` | prova ripetibile della logica: 20 casi, circa 3 minuti |
| `README.md` | istruzioni e tabella delle prove di DE-1e |

## Immagini

Lettura anonima del registro pubblico il 2 dicembre 2026 (manifesto e configurazione arm64 di ciascuna). **Tutte esistono per arm64**, fissate per etichetta e impronta:

| Immagine | Uso |
|---|---|
| `maven:3.6.3-jdk-11-slim` | solo la cartella di Maven 3.6.3 (il suo JDK è l'11.0.10) |
| `eclipse-temurin:11.0.33.1_1-jdk-noble` · `-jre-noble` | costruzione · esecuzione (Ubuntu, glibc). L'ultima 11 pubblicata; in locale il progetto usa la 11.0.29 |
| `node:24.13.0-bookworm-slim` | costruzione del client; la build controlla Node 24.13.0 e npm 11.6.2 |
| `caddy:2.11.9-alpine` | Caddy; `wget` di busybox per il controllo di salute |

`package-lock.json` contiene le versioni `linux-arm64-gnu` di rolldown e lightningcss.

## Scelte di disegno

- **Ubuntu 24.04:** Docker, Compose, Buildx e `sqlite3` nei suoi archivi; Oracle Linux propone Podman e SELinux.
- **Rete:** il server sta su una rete interna senza uscita e senza porte. Docker scavalca il firewall della VM per le porte pubblicate: a tenere chiuso il sito
  durante le prove è `BM_BIND=127.0.0.1` (imposto dagli script quando il sito è `http://localhost`), insieme alle regole di Oracle.
- **Salute senza strumenti nuovi:** `bash` con `/dev/tcp` nel server; `wget` verso un ascolto interno di Caddy, che prova insieme Caddy, riscrittura e server. Sta
  nelle immagini, così vale anche per la prova di ripristino.
- **Inoltro:** solo le tre vie chieste; 404 su tutto il resto di `/rest` e `/api`. `X-Forwarded-For/-Proto/-Host` li riscrive Caddy; `-Port`, `-By`, `-Prefix`, `-Ssl`,
  `Forwarded` e `X-Real-Ip` si tolgono, perché Tomcat legge anche `X-Forwarded-Port`. Niente HTTP/3: la 443/udp non è pubblicata.
- **CSP:** `'unsafe-eval'` è necessario a Pixi (provato sotto); `worker-src blob:`, `connect-src data: blob:` per i worker delle immagini. Niente `read_body` né
  limite di corpo sui WebSocket. Il limite è 4 KB su accesso e log, 64 KB sui POST di SockJS. Nessun log degli accessi: conterrebbe indirizzi.
- **Cache:** `immutable` solo se il file esiste, perché un 404 dopo un rilascio non resti in cache un anno.
- **Partite vive:** `SELECT count(*) FROM LOG004_MATCH_REGISTRY WHERE N_OUTCOME_SEQUENCE IS NULL`, la condizione di `MatchEventRepository.activeMatchIds()`. A server
  fermo conta 0 (le chiude l'avvio, I24). Se non si legge, rifiuta. Limite: una partita il cui primo evento non è ancora arrivato a SQLite non si vede.
- **Utente:** `sqlite3` gira sulla VM con `setpriv` come 10001, l'utente del container: `-wal` e `-shm` restano suoi.
- **Migrazioni:** lo schema che un commit accetta è il numero dei suoi file `V*.sql`, registrato al rilascio. `torna.sh` lo confronta col database.
- **Rilascio:** due backup. Quello «prima» chiesto, e un secondo **a server fermo**, dopo la costruzione: è quello a cui si torna, così non si perdono i minuti della
  build. Ordine al cambio: ricontrollo delle partite, Caddy fermo, ricontrollo, server fermo, backup, server nuovo, Caddy nuovo.
- **Ritorno automatico con migrazione:** se il server nuovo fallisce, nessuno è potuto entrare (Caddy è fermo) e il backup si rimette senza perdite. Se fallisce
  Caddy, dopo che il sito è stato raggiungibile, **non** ripristina da solo: ferma l'istanza e scrive il comando. È l'unico caso in cui un controllo
  fallito non riporta alla versione precedente.
- **Nulla si cancella**, salvo le copie notturne oltre la 14ª e le cartelle di lavoro, con nome controllato. I dati sostituiti vanno in `accantonati/`.

## Verifiche eseguite

| Verifica | Esito |
|---|---|
| `bash -n` sui 7 script | verde |
| `python deploy/prove/prova.py` (Git Bash; Docker, setpriv, flock, sqlite3, curl, id e chown finti; git, tar, sha256sum veri; schema V001–V005 vero) | 20 su 20 verdi |
| Mutazioni | 12 su 12 rosse |
| `copia-backup.ps1`: parser di PowerShell 5.1.26100 | 0 errori |
| `copia-backup.ps1` con `ssh` e `scp` finti | copia, seconda volta senza copie, `FALLITO`, impronta diversa, copia vecchia, server non valido: come atteso |
| `compose.yml` con `js-yaml` (già in `client-debug/node_modules`) | letto; server senza porte, rete interna |
| Comando di salute del server, estratto dal Dockerfile | 0 con 200, 1 con 503, 1 a porta chiusa |
| Contesto della build del client: solo i file ammessi, copia di `node_modules`, Node 24.13.0, npm 11.6.2, `BM_SIGNUP=0` (Windows) | `tsc` e `vite` verdi; nel bundle nessun `sign-up` |
| CSP del Caddyfile servita a un browser vero: home della build online e una pagina con Pixi 8 (WebGL, texture, filtro, testo) | nessuna violazione; **senza `'unsafe-eval'` Pixi si rifiuta di partire** |
| `git diff --check`, `check-links.py`, `check-rules.py` | verdi |

Le mutazioni: condizione delle partite vive, loro rifiuto, commit su `main`, terzo controllo delle partite, sito già raggiungibile, backup di prima conservato, ripristino
dopo la migrazione, flag del ritorno, dati rimessi, nomi delle copie notturne, nomi nell'archivio, terminale per le password.

**Corretto durante le prove:** un database vivo corrotto impediva il proprio ripristino (il backup preventivo falliva). Ora si accantona com'è.

`shellcheck`, Docker, Caddy e `sqlite3` non ci sono: non eseguiti. Maven non lanciato (verifica esclusiva, turno non assegnato): il contesto del server è
controllato leggendo le risorse di `pom.xml`. `Test` del server non richiesto: nessun file di server, client o regole.

## Non verificato

| Cosa | Prova di DE-1e ([tabella](../../../deploy/README.md#prove-di-de-1e)) |
|---|---|
| Costruzione vera delle immagini, contesto Maven, Dockerfile, ARM64 | 1 |
| JRE 11.0.33 su glibc, SQLite nativa, `/tmp`, `-Xmx1g`, limiti di memoria, strumento degli account, `cap_drop` | 2 |
| Caddyfile: sintassi, ordine, riscritture, intestazioni differite, limiti, `Origin` invariata, X-Forwarded | 4 (e `caddy validate` a ogni rilascio) |
| CSP su tavolo, audio e WebSocket dentro il gioco vero | 3 |
| Certificato, porte, firewall di Oracle e della VM, Docker che scavalca iptables | 4, 5 |
| Blocco con `flock`, `setpriv`, permessi, `-wal` condiviso fra container e VM | 7 |
| Timer, `FALLITO`, systemd, `scp` vero | 8, 9 |
| Rilascio, ritorno, ripristino veri; terminale caduto a metà cambio | 9, 10, 11 |
| Riavvio della VM, `live-restore` | 12 |

## Riga proposta per `docs/aree-protette.md` (non scritta)

> ## Istanza privata
>
> **Percorsi:** `deploy/`. **Protetto:** il server mai pubblicato e le sole tre vie inoltrate; niente si perde senza un flag esplicito; nessun segreto, nome o
> indirizzo vero in git.
>
> | Se cambia | Esegui | Prosegui se |
> |---|---|---|
> | uno script o `lib.sh` | `bash -n` sugli script e `python deploy/prove/prova.py` | 20 casi verdi (o di più) |
> | Dockerfile, `compose.yml`, `Caddyfile`, unità systemd | la prova di DE-1e corrispondente, sulla VM | come dice la tabella in `deploy/README.md` |
> | le risorse di `server/pom.xml`, gli import del client fuori da `client-web`, una migrazione | controllare elenco dei file in `rilascia.sh` e nei `.dockerignore` | tutto ciò che la build legge è nel contesto |

## Scelte prese

1. Nomi dei comandi in italiano (`rilascia`, `torna`, `ripristina`); `--force` e `--dry-run` come nel prompt.
2. Due backup per rilascio e nessun ripristino automatico dopo che il sito è stato raggiungibile (sopra).
3. Tutto di root sulla VM, clone in `/opt/bm/repo` con solo `deploy/`; gli script si aggiornano a parte con `git pull`.
4. `.env` parte dalla prova nel tunnel. Nessun token DuckDNS: l'IP è riservato.
5. Nessun tetto di CPU al server: il Maestro decide a tempo. 2 GB al server, 256 MB a Caddy.
6. Le copie non notturne e le immagini vecchie si tolgono a mano (README, «Spazio»).
7. `prova.py` committata, perché l'area abbia un comando che la prova.

## Domande

Nessuna che blocchi.

## Decisione del proprietario

2 dicembre 2026, «Sì, accetto entrambe» ([DP7](../../de-plan.md#decisioni)). La riga proposta è scritta in [aree-protette.md](../../aree-protette.md#istanza-privata).
