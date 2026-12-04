# DE — Misura del server prima di scegliere l'host

**Esito: misura eseguita il 4 dicembre 2026, STOP: la regia rivede, il proprietario sceglie host e spesa.** Il server a riposo sta in circa **400 MB** di memoria del processo e sotto carico ne usa al
massimo **circa 550 MB** con la configurazione di DE-1 (`-Xmx1g`); con le impostazioni adatte a poca memoria (heap 256 MB, GC seriale) sta **sotto i 410 MB**. La CPU conta più della memoria: il Maestro
regge su 2 vCPU, regge a fatica su 1 vCPU e, quando il server ha poco più della metà di un core (0,55 misurato), la mediana delle sue decisioni supera il tetto di 800 ms. Solo lettura del repository, un jar costruito per l'occasione, nessuna modifica a `server/`,
`client-web/` o `deploy/`. Decisione: [DP8](../../de-plan.md#decisioni). Proposta dell'host da aggiornare: [de-host.md](de-host.md).

## In breve

| Domanda | Risposta misurata |
|---|---|
| Memoria a riposo dopo l'avvio | RSS del processo **≈ 400 MB** (heap usato 119 MB, heap impegnato 254 MB, il resto è metaspazio, codice, strutture del GC, thread). Con `-Xms64m` e GC seriale: **256 MB** |
| Una partita umano contro Maestro | RSS 485 MB al massimo, heap usato 181 MB al massimo, CPU media **0,44 core** (picchi a 3,6) con un umano che pensa 1–2,5 s; la quota dei picchi è il Maestro |
| Tre partite insieme (due contro il Maestro, una FFA con 3 umani e 2 computer) | RSS **500 MB**, heap usato 201 MB, CPU media 0,79 core. Senza pause di pensiero (carico estremo): RSS **552 MB**, heap usato 224 MB, **2,6 core** in media |
| `-Xmx` più piccolo | **128 MB** esegue tutti gli scenari senza errori, con GC al 3,4 % del tempo; **96 MB** gira ma con GC al 15 %, cioè al limite dello sfinimento. **Consiglio 256 MB** (GC ≈ 1 %); 192 MB è il minimo con margine. Insieme vivo dopo un GC completo: 49–66 MiB |
| Maestro con poca CPU | 2 vCPU: una partita invariata (mediana 198 ms); con due Maestro insieme la mediana raddoppia (455 ms contro 252). 1 core pieno: 21 % delle decisioni al tetto con due Maestro. **Quando il server ottiene 0,55 core (misurato) la mediana è 867 ms**: il tetto di 800 ms si supera, con punte a 1,8 s. Un «20 % di un core» non l'ho ottenuto: sarebbe peggio |
| Peso del client in uscita | **2.936.217 byte gzip** (2,8 MiB; 4,06 MB grezzi): 2,44 MB sono immagini WebP che non si comprimono; JS 405 KB gzip |
| 1 GB, 2 GB, 4 GB | 4 GB: abbondante. 2 GB: il server ci sta con ampio margine **se l'immagine non si costruisce sulla VM**. 1 GB: ci sta solo con le impostazioni piccole e swap, e le macchine da 1 GB offerte sono anche povere di CPU. Dettaglio in [§7](#7-che-cosa-significa-per-gli-host) |

**Che cosa non ho potuto fare:** Docker non è installato sul portatile, quindi **niente totale del contenitore né `docker stats`**; il processo è misurato direttamente su Windows (Zulu 11). Vedi
[Non verificato](#non-verificato).

## 1. Metodo

**Macchina.** Portatile Windows 11 Pro, Intel Core i7-10510U (4 core fisici, 8 logici, 1,8 GHz base), 16 GB, a corrente, piano «Bilanciato». Non era silenziosa: la CPU di sistema nelle fasi a riposo era
tra il 9 % e il 24 % (altre applicazioni; il contatore l'ho aggiunto dalla quarta corsa, `m256`, in poi). Prima e dopo non c'erano processi `java` né `node` miei o altrui.

**Jar.** Costruito una volta con `./scripts/build.ps1 -Task Server -Offline` (49 s, `server/target/bm-server-0.0.1-SNAPSHOT.jar`, 53.128.766 byte). Avviato con il JDK del progetto
(**Zulu 11.0.29**, `.tools/`), lo stesso 11 dell'immagine (Temurin 11.0.33); non con il Java 15 del sistema.

**Profilo.** `online`, come in DE-1, con tre scostamenti dichiarati: `--server.address=127.0.0.1` (il profilo vorrebbe `0.0.0.0`), porta 18080, `BM_PUBLIC_ORIGIN=http://127.0.0.1`. Gli account di sviluppo
(`devAlice`, `devBob`, `devCarol`, `devDave`, `devErin`) sono stati creati **una volta** da un primo avvio col profilo `local` e `app.dev.seed-accounts=true`; ogni misura riparte da una copia di quel
database. Il profilo `online` rispetto a `local` cambia: ascolto, origine, registrazione spenta, limite ai tentativi di accesso acceso, posta spenta; `log.db: Y` c'è in entrambi. Non ho motivo di
pensare che cambi la memoria, ma non ho misurato `local` a parte.

**Carico.** Un driver Node (`scripts/bm-cli.cjs` della CLI, importato; node 12 del progetto) gioca partite vere sul server, in anello, con mosse scelte a caso fra quelle accettate (il driver prova una
carta, e se il server la rifiuta su `/user/queue/illegalMove` ne prova un'altra, con lo scarto richiesto: i rifiuti sono normali). Quick 1vCom con header `level: MAESTRO`; FFA con 3 umani e 2 computer
(`add-bot`), che giocano a Normale. Tutte le partite si chiudono con `leave`.

| Fase | Contenuto | Pensiero dell'umano |
|---|---|---|
| `idle` | solo l'avvio concluso | — |
| `s2` | **una** partita umano–Maestro in anello | 1–2,5 s a mossa |
| `s3` | **tre** partite insieme: due umano–Maestro e una FFA (3 umani + 2 computer) | 0,5–1,5 s |
| `dec` | una partita umano–Maestro, **senza pausa**: serve a misurare le decisioni del Maestro | 0 |
| `stress` | le tre partite di `s3` senza pausa | 0 |

**Campioni.** Una riga al secondo: working set (`WorkingSet64`, l'RSS di Windows) e memoria privata del processo; tempo di CPU del processo (`TotalProcessorTime`); thread; `jstat -gc`
(heap per generazione, numero e durata dei GC). Il GC si legge anche dal log `-Xlog:gc*`. Alla fine di ogni giro: `jcmd GC.run` e `GC.heap_info` per l'insieme vivo. Con 1–2 core il processo è fissato con
`-XX:ActiveProcessorCount` **e** con l'affinità di processore (core 0, o 0 e 2: due core fisici distinti), mentre driver e campionatore stanno sugli altri; per i due casi «core diviso» 1 o 4 processi `node` che
girano a vuoto sullo stesso core tolgono CPU al server (la quota che il server ha ottenuto l'ho letta dal suo tempo di CPU: **0,75–0,79 core con 1 processo, 0,54–0,57 con 4**; non il 50 % e il 20 % nominali, perché il server ha più thread pronti). Ogni processo l'ho avviato e fermato io, per numero di processo.

**Latenza del Maestro.** Il server non scrive i tempi di decisione (l'ascoltatore c'è solo per i test: `thinkingListener`). Misuro quindi, dal client, il tempo fra l'invio della mia mossa e
`/topic/game/{id}/update`. Il Maestro **comincia a pensare appena il turno inizia**, mentre l'umano ancora sceglie: con l'umano che pensa 1–2,5 s la latenza è 47–65 ms (il Maestro ha già finito);
con l'umano a 0 ms la latenza è ciò che resta della decisione, un po' meno di essa. Per questo la sezione sulla CPU usa le fasi `dec` e `stress`. Il tempo include la coda: il Maestro ha
`THINKING_THREADS = max(1, min(8, CPU/2))` thread (4 con 8 CPU, **1 con 1–3 CPU**), e il tetto di 800 ms ([`MaestroPolicy.LIVE_LIMIT_NANOS`](../../../server/src/main/java/com/gsc/bm/model/game/bot/MaestroPolicy.java))
conta dal momento della richiesta, coda compresa.

**Ripetibilità.** Pessima sul tempo. La stessa configurazione (`-Xmx512m`, 8 CPU, `dec` e `stress`) ha dato mediane di 284 ms e 512 ms nel primo giro e 236 ms e 268 ms nella ripetizione; il primo
giro ha code lunghe e 30 decisioni su 221 oltre 800 ms, la ripetizione 1 su 456. Le differenze di latenza fra `-Xmx` diversi sono quindi **rumore**, non effetto della memoria. Memoria e CPU sono
molto più stabili (RSS a ±10 MB).

## 2. Avvio e riposo

| Configurazione | Tempo fino a «pronto» | CPU consumata all'avvio | RSS a riposo | Heap usato / impegnato |
|---|---|---|---|---|
| `-Xmx1g`, 8 CPU (come DE-1) | 10,4 s (Spring «Started in»); 11,5 s al controllo di salute | ≈ 36–39 s di CPU | 400 MB (max 453) | 119 / 254 MB |
| `-Xms64m -Xmx256m`, GC seriale | 12,3 s (13,8 s) | ≈ 42 s | **256 MB** | 90 / 115 MB |
| 2 CPU (`-Xmx512m`) | 13,4 s | — | 393 MB | 121 / 254 MB |
| 1 core (`-Xmx512m`, GC seriale per ergonomia) | **25,9 s** | — | 258 MB | 45 / 254 MB |
| 1 core diviso con 1 o 4 processi a vuoto | **27,5–28,3 s** | — | 257 MB | — |

L'avvio costa **circa 40 secondi di CPU** (carico del catalogo, pacchetti delle carriere, Spring); su una macchina con meno CPU l'attesa cresce di conseguenza. Il controllo di salute di
`deploy/server.Dockerfile` ha `--start-period=90s`: avanza (10–28 s misurati; su un core più lento il margine si riduce). Prima di ogni misura la copia del database è nuova, quindi l'avvio qui è con
database quasi vuoto: con un archivio grande potrebbe essere più lento (non misurato).

A riposo la CPU del server è nulla (0,0–0,05 core in 45 s).

## 3. Una partita, tre partite (configurazione di DE-1: `-Xmx1g`, G1, 8 CPU logiche)

| Fase | Partite / mosse giocate | RSS max (media) | Heap usato max (media) | Heap impegnato | CPU media / picco | GC | Latenza 1vCom mediana · p90 · max |
|---|---|---|---|---|---|---|---|
| `idle` (44 s) | — | 453 (400) | 119 (119) | 254 MB | 0,01 / 0,04 | 0 | — |
| `s2` (120 s) | 7 partite, 76 mosse | 485 (463) | 181 (110) | 254 MB | **0,44 / 3,56** core | 0,15 % | 47 · 63 · 109 ms |
| `s3` (160 s) | 39 partite, 516 mosse | 500 (488) | 201 (119) | 254 MB | **0,79 / 3,48** | 0,33 % | 47 · 62 · 130 ms (FFA: 120 ms, max 1,2 s) |
| `dec` (59 s) | 26 partite, 254 mosse | 496 (490) | 214 (128) | 254 MB | 1,13 / 1,8 | 0,62 % | **197 · 294 · 494 ms** |
| `stress` (97 s) | 68 partite, 939 mosse | **552** (514) | 224 (146) | 254 MB | **2,6 / 4,0** | 1,19 % | 252 · 423 · 765 ms (FFA: 138 ms, max 0,5 s) |

- Nessun errore del server in nessuna delle 14 corse (nessuna riga `ERROR` o `WARN`, nessun `OutOfMemoryError`; i 14 file `*-err.log` sono vuoti tranne due con una `AccessDeniedException: Stale
  session`, spiegata sotto).
- **Heap impegnato fisso a 254 MB**: il G1 parte da 1/64 della RAM (256 MB qui) e non ha mai avuto bisogno di crescere fino a 1 GB. Nessuna delle corse a `-Xmx1g`, 512, 384 o 256 MB è stata limitata
  dal tetto. Su una macchina con meno RAM l'heap iniziale sarebbe più piccolo e anche l'RSS a riposo.
- **Costo per mossa:** in `dec` il server ha consumato 69 s di CPU per 254 turni, cioè **≈ 0,27 s di CPU per turno** (decisione del Maestro, motore, serializzazione, GC); in `s3` 126 s per 516 mosse,
  ≈ 0,24 s. Un umano ci mette 5–15 s a turno, quindi **una partita col Maestro tiene occupato circa il 2–3 % di un core** (stima, non misura): dieci partite insieme valgono circa un quarto di core.
- **Passare da una a tre partite** ha aggiunto 15 MB di RSS e 20 MB di heap usato al massimo: il costo per partita è piccolo rispetto alla base.
- La **FFA** non usa il Maestro (i computer giocano a Normale, in linea): ha latenze alte solo quando un umano è in ritardo (max 1,2 s).
- L'avvio di partite quasi consecutive dello stesso account ha dato **rifiuti di accesso del driver** («Login rejected»: la rete a sessione unica di `UserLogInController` respinge chi è ancora
  connesso): fra 0 e 121 per fase, aumentano quando il server ha poca CPU e chiude più lentamente. È una scorrettezza del mio driver, che si ricollega subito dopo `close`, non un guasto del server. Non
  ho altro modo di dire che sia così: nessuna riga di log.

## 4. Il più piccolo `-Xmx`

Tutte le corse sono col G1 e 8 CPU, `idle`, `s3` e `stress`; a 1g, 512m, 384m e 256m anche `s2` e `dec`.

| `-Xmx` | RSS a riposo | RSS max in `stress` | Heap usato max in `stress` | GC in `stress` (tempo / giri) | Full GC in carico | `OutOfMemoryError` |
|---|---|---|---|---|---|---|
| 1g | 400 | 552 | 224 MB | 1,19 % · 775 | 0 | no |
| 512m | 397 | 526 (528 nella ripetizione) | 222 | 0,84 % · 358 | 0 | no |
| 384m | 397 | 531 | 219 | 1,02 % · 444 | 0 | no |
| **256m** | 399 | 561 | 220 | 1,16 % · 721 | 0 | no |
| **192m** | 364 | 495 | 168 | 1,54 % · 991 | 0 | no |
| **128m** | **282** | 402 | 103 (su 119 impegnati) | **3,42 %** · 2766 | 0 | no |
| 96m | 267 | 382 | 82 (su 123) | **15,5 %** · 2593 | 0 | no |

I *Full GC* che appaiono nei log sono due, a freddo, per «Humongous Allocation» (l'avvio carica strutture grandi) e quello del mio `jcmd GC.run`. Con 96 MB l'heap è al limite: il G1 spende il 15 % del tempo in
GC e consuma 3,6 core (contro 2,7 a 128 MB) per fare lo stesso lavoro: **sfinimento**.

L'**insieme vivo** dopo un GC completo è 49–66 MiB (51,8 MiB a 512m, 52,7 MiB a 128m, 49,0 MiB a 96m, 61,5 MiB a 256m, 66,1 MiB a 1g, dall'`heap_info` di `GC.run`): il minimo teorico è sopra quel valore.

**Conclusione.** Il più piccolo `-Xmx` che esegue gli scenari senza errori né sfinimento è **128 MB**; 192 MB lascia più margine (GC 1,5 %); **256 MB è la scelta prudente** (4–5 volte l'insieme vivo, GC
come con 1 GB). Il carico misurato è però di **tre partite**: il consumo di heap per partita non l'ho isolato, e con molte più partite o con archivi più grandi il margine si riduce. Il `-Xmx1g` di DE-1 è
un tetto di sicurezza, non un bisogno.

**Variante per macchine piccole** (`-Xms64m -Xmx256m -XX:+UseSerialGC`, 8 CPU, un giro completo): RSS 256 MB a riposo, **403 MB al massimo** in `stress`, heap usato 114 MB, GC 6 % del tempo in `stress`
(il GC seriale fa più giri, 2863, ma il lavoro dell'umano non ne risente: latenze 239 ms mediana in `stress`, nessuna oltre 800 ms). È ciò che il JVM sceglierebbe da solo (cgroup di 1 GB: heap massimo
256 MB, GC seriale sotto 1792 MB) se non ci fosse `-Xmx1g` nell'`ENTRYPOINT` e `mem_limit: 2g` in [deploy/compose.yml](../../../deploy/compose.yml).

**Dove va la memoria** (corsa con `-XX:NativeMemoryTracking=summary`, 512 MB di heap, dopo il carico; 496 MiB impegnati in tutto): heap 254 MiB (impegnati, non tutti toccati), classi/metaspazio 88 MiB, codice
compilato 54 MiB, strutture del GC 60 MiB (card table e insiemi ricordati del G1 con 8 thread), simboli 17 MiB, arene del compilatore 7 MiB, pile dei thread 6 MiB. **Fuori dall'heap ≈ 240 MiB**, che il tetto
`-Xmx` non controlla: la memoria impegnata dal processo è ≈ heap + 240 MiB con G1 e 8 CPU, meno con GC seriale (RSS 256 MB a riposo contro 400). (L'NMT aggiunge un piccolo costo; la corsa a parte ha RSS max 509 MB in `stress`.)

## 5. Il Maestro con poca CPU

Il Maestro ha un limite **a tempo** ([`MaestroPolicy`](../../../server/src/main/java/com/gsc/bm/model/game/bot/MaestroPolicy.java)): 50 mondi, orizzonte 3, tetto di 800 ms, controllato **prima di ogni
mondo**; allo scadere sceglie con i mondi fatti e, senza nessuno, gioca la scelta del Normale. Il tetto vale dalla richiesta, coda compresa. Una decisione completa costa circa 200 ms su un core di questo
portatile (mediana di `dec`: 196–284 ms, sei giri). Misure, umano senza pausa:

| Configurazione | Thread del Maestro | `dec`: mediana · p90 · max | Oltre 800 ms | `stress` (2 Maestro + FFA): mediana · p90 · max | Oltre 800 ms |
|---|---|---|---|---|---|
| 8 CPU logiche, nessun limite (6 giri, `-Xmx` diversi) | 4 | 196–284 · 294–569 · 420–1002 ms | 0–5 su 165–254 | 233–512 · 406–829 · 715–1168 ms | 0–30 su 221–461 |
| `-XX:ActiveProcessorCount=2` + 2 core fisici | 1 | **198 · 312 · 503** | 0 su 233 | **455 · 716 · 884** | 14 su 313 (4,5 %) |
| 1 core (`-XX:ActiveProcessorCount=1` + affinità) | 1 | 208 · 277 · 686 | 0 su 226 | **640 · 837 · 2207** | **49 su 228 (21 %)** |
| 1 core con 1 processo a vuoto: il server ottiene **0,75–0,79 core** | 1 | 539 · 1013 · 1694 | 20 su 88 (23 %) | 765 · 908 · 1222 | 64 su 170 (38 %) |
| 1 core con 4 processi a vuoto: il server ottiene **0,54–0,57 core** | 1 | **867 · 1121 · 1815** | **40 su 55 (73 %)** | 759 · 992 · 1881 | 61 su 134 (46 %) |

- **Una sola partita col Maestro non risente della CPU** fino a un core pieno: la mediana è ~200 ms con 8, 2 o 1 CPU, perché una decisione usa un thread solo. Il Maestro è parallelo fra partite, non dentro la
  partita.
- **Più partite col Maestro insieme si accodano sul thread unico**: con 1–3 CPU, due Maestro insieme dànno una mediana di 455 ms (contro 252 con 4 thread). Sopra gli 800 ms il Maestro sceglie su
  meno mondi: **gioca peggio, non più piano**. Quanto peggio non l'ho misurato (richiederebbe una gara fra livelli).
- **Il tetto non è un limite rigido**: con poca CPU le decisioni durano fino a **2,2 s** (1 core pieno) e 1,8 s (0,55 core), vicino al **tetto di 2 s** del regolamento (R03, [api.md](../../api.md)). Il tetto di
  800 ms controlla il tempo *prima* di cominciare un mondo; un mondo, o la coda, o un GC lo superano.
- **Con un umano che pensa** (1–2,5 s a mossa) il Maestro ha il tempo per finire: la latenza vista dall'umano è 47–65 ms, e anche con 1 core a metà (`s2` a 1 core: mediana 76 ms, p90 418 ms, 1 su 37 oltre
  800 ms). Il costo vero della poca CPU è la qualità del Maestro, non l'attesa, finché l'umano non è più veloce di lui.
- Sulle macchine **«a crediti»**: lo scenario a 0,55 core somiglia a ciò che un VPS a crediti (B-series, e2-micro) dà dopo aver finito i crediti, ma **con meno CPU di quella che ho provato** (B2pts v2: 20 % di base per vCPU, [de-host.md](de-host.md)): lì sarebbe peggio, non misurato. L'avvio da solo vale ~40 s di CPU e una partita col Maestro circa il 2–3 %
  di un core (stima): il consumo normale non svuota i crediti, ma **una costruzione sulla VM, un backup compresso o un picco di partite sì**. Un core di questo portatile è inoltre **più veloce di un
  vCPU di una macchina da pochi euro** (non ho misura del rapporto): le percentuali sopra sono ottimistiche per quelle macchine.

## 6. Costo di un download del client (uscita)

`client-web/dist`, ricalcolato con lo stesso metodo di `tools/size.mjs` (gzip a livello 9, lettura sola; non ho eseguito `Size` perché scrive nel repository), cartella del 4 dicembre 2026, 11:09:

| Tipo | File | Byte | Gzip |
|---|---|---|---|
| WebP (atlanti, tavolo, sfondi) | 6 | 2.443.458 | 2.443.789 |
| JS | 14 | 1.484.826 | 405.115 |
| Ogg (audio) | 7 | 92.075 | 77.562 |
| CSS | 1 | 30.417 | 7.071 |
| JSON | 1 | 6.343 | 2.171 |
| HTML | 1 | 1.202 | 509 |
| **Totale** | **30** | **4.058.321** | **2.936.217** (2,80 MiB) |

Coincide con [DE-1c](de-1c.md) (totale gzip 2.935.614, +603 B). Il «1,5 MB» di [DE-1 §1](de-1.md#1-cosa-dice-il-codice-di-oggi) è la parte JS e CSS grezza di `dist/assets`; **il caricamento
completo è 2,9 MB**. Le immagini sono l'83 %, non si comprimono, hanno nomi senza impronta (si rivalidano con ETag) e non cambiano a ogni rilascio.

- **Prima visita di un dispositivo:** ≈ **2,9 MB** in uscita; con `zstd` o `gzip` in Caddy non scende di più (le immagini sono già compresse). Cento primi caricamenti ≈ 294 MB.
- **Dopo un rilascio:** solo JS, CSS e JSON cambiano, circa **0,41 MB** (compresso) per dispositivo, se la cache dei nomi con impronta funziona.
- **Il traffico di gioco non è stato misurato** (byte dei messaggi STOMP per partita): le viste sono JSON e la mano ha testi per carta; è una lacuna, probabilmente piccola rispetto al client, ma non
  una cifra.
- **Prova 5 di DE-1** (primo caricamento ≤ 10 s su rete mobile): 2,9 MB in 10 s richiedono almeno 2,4 Mbit/s effettivi.
- Contro i tetti di uscita già riportati in [de-host.md](de-host.md): Google e2-micro (1 GB al mese) ≈ 340 primi caricamenti al mese, senza contare il gioco; Hetzner (20 TB) e Oracle (10 TB) nessun problema.

## 7. Che cosa significa per gli host

Ipotesi di partenza: l'immagine **non** si costruisce sulla VM (DP8). Il dato di DE-1 «almeno 4 GB» veniva dalla costruzione (Maven e Node sulla stessa macchina), non dal server: **la costruzione non
l'ho misurata**, e un build di Maven con le dipendenze del progetto e uno di Vite superano di solito il gigabyte ciascuno (conoscenza generale, non misura qui).

| RAM | Il server | Configurazione che ne segue | Margine e rischio |
|---|---|---|---|
| **4 GB** | Abbondante | `-Xmx1g` e `mem_limit: 2g` come ora, o `-Xmx512m` e 1 GB | RSS ≤ 560 MB misurato; resta oltre 2,5 GB al sistema, Docker e Caddy. Qui si può anche costruire sulla VM |
| **2 GB** | Sì, con ampio margine **senza costruzione sulla VM** | `-Xmx384m`, `mem_limit: 768m`; G1 o seriale | JVM ≈ 530 MB al massimo misurato con `-Xmx384m` (G1, 8 CPU); restano ≈ 1 GB al sistema, a Docker e a Caddy (non misurati) |
| **1 GB** | Ci sta, **senza margine**, solo con le impostazioni piccole | `-Xms64m -Xmx256m -XX:+UseSerialGC`, `mem_limit` 640 MB, 1–2 GB di swap su disco, nessuna costruzione sulla VM | JVM 256 MB a riposo, 403 MB al massimo misurato; sistema, `dockerd`/`containerd` e Caddy possono mangiare 300–500 MB (**non misurati**): si resta all'80 %. Un picco di partite o una pagina del kernel può far scattare l'OOM |

**Per le CPU:** conta il numero di vCPU **sostenute**, non i GB.
- **2 vCPU sostenute** (come i VPS di [de-host.md](de-host.md): CAX11, CX23, VPS-1; che la quota sia davvero sostenuta non l'ho verificato): il Maestro è a posto; con più di una partita contro il Maestro insieme si accodano (1 thread di decisione con ≤ 3 CPU: da 4 CPU sale a 2).
- **1 vCPU piena**: regge per pochi amici; le decisioni sfiorano il tetto solo con due Maestro insieme.
- **A crediti («burstable»)**: ok in regime normale, **ma** l'avvio e gli aggiornamenti bruciano ≈ 40 s di CPU ciascuno e **senza crediti il Maestro rallenta molto**: con 0,55 core misurati la mediana è 0,87 s, il 73 % delle decisioni oltre il tetto, punte a 1,8 s; a un quinto di core sarebbe peggio (non misurato). Servono i crediti iniziali per l'avvio e nessun lavoro pesante sulla stessa macchina. Le macchine a 1 GB di Azure (B-series, 20 % di base) e di Google (e2-micro) sono **entrambe** povere di CPU **e**
  di RAM: per DE-1 sono scartate a ragione, anche con la costruzione fuori.

**Che cosa cambia in DE (indicazione, non l'ho toccato):**
1. `deploy/server.Dockerfile` ha `-Xmx1g` fisso nell'`ENTRYPOINT` e `deploy/compose.yml` ha `mem_limit: 2g` fisso: per host sotto i 4 GB diventano parametri (variabile d'ambiente `JAVA_TOOL_OPTIONS` o
   argomento del compose), con i valori della tabella. La regola «nessun tetto di CPU» di compose si conferma giusta: il Maestro è a tempo.
2. La **prova 3 di DE-1** («memoria e tempo di avvio») si ripete sulla macchina vera con `docker stats` e il carico di questo rapporto (driver in `de-misura-raw`, vedi sotto), perché qui manca il totale del
   contenitore.
3. Se si sceglie la costruzione fuori dalla VM (PC o GitHub), l'immagine passa alla VM con un registro o con `docker save`: il peso dell'immagine (jar da 53 MB più il JRE) è l'altro dato che serve alla
   proposta; non l'ho misurato (nessun Docker).

## Non verificato

- **Docker non c'è sul portatile**: niente totale del contenitore, niente `docker stats`, niente prova con `mem_limit` e `cap_drop`. Il processo è misurato come working set di Windows, che di solito è
  poco più alto dell'RSS di Linux (pagine del JAR mappate in memoria e librerie); l'ordine di grandezza regge, ma non so di quanti MB. La proporzione fra heap e resto dipende anche dall'architettura
  (ARM per CAX11): non misurata.
- **Il portatile ha 16 GB**, quindi l'heap iniziale del G1 (1/64 della RAM) è di 256 MB: su una macchina da 2 o 4 GB sarebbe di 32 o 64 MB e l'RSS a riposo più basso. La variante «piccola»
  (`-Xms64m`, GC seriale) è la misura più vicina.
- **Le CPU non sono quelle di un VPS**: ho emulato poca CPU con l'affinità di processo e processi che girano a vuoto, su un core di un Comet Lake a 15 W; un vCPU di Hetzner, Oracle o Azure è più lento
  e i crediti si esauriscono in modo diverso da una quota costante. I tempi sono indicativi dell'andamento, non previsioni.
- **Pochissime partite insieme**: 3 (con 3 umani in una). Con 10 partite insieme o più giocatori in FFA (5) il consumo di heap non l'ho misurato.
- **Il driver non è un giocatore**: mosse a caso, sempre le stesse carte di partenza; una partita dura 4–18 turni e finisce in pochi secondi; le partite vere (con più turni) mettono sotto stress il
  Maestro in modo diverso. I rifiuti di mossa (`illegalMove`) sono frequenti (circa una prova ogni due mosse accettate) e vanno bene: sono la validazione del server.
- **Tempi di decisione del Maestro misurati da fuori**, come latenza della mossa: non c'è un log lato server. Il numero di mondi completati non l'ho misurato, ho solo il tempo.
- **Rumore:** la stessa configurazione dà mediane di latenza che differiscono di 2 volte da un giro all'altro (§1). Non ho ripetuto ogni configurazione.
- **Altre eccezioni viste:** due `AccessDeniedException: Stale session` nei log di errore standard (`96m`, `1 core al 50 %`), cioè un `leave` del driver da una sessione già chiusa quando lo stesso account
  si era già ricollegato (la regola della sessione unica). Nessun effetto sul server.
- **Caddy, `dockerd`, sistema operativo, costruzione dell'immagine, traffico di gioco, archivio grande:** non misurati.
- **Il jar** è costruito da `468ef6c3` con l'albero pulito (HEAD di allora; poi CA-0f F4 ha committato solo script del client); il `dist` è quello presente in `client-web/dist` il 4 dicembre alle 11:09 (non mio).

## Riproduzione

Gli script e i dati grezzi non stanno nel repository: sono nella cartella delle note della sessione, `…/side-session-notes/local_51168603-04d8-4da1-bd66-2619c58cdf70/de-misura-raw/` (`driver.cjs`,
`orchestrate.py`, `batch.py`, `sample.ps1`, `start-server.ps1`, `analyze.py`, i campioni al secondo `*-samples.csv`, i log del GC, `all.json` con i riepiloghi). Schema: `start-server.ps1` avvia il jar con
`-Xlog:gc*` e il profilo `online`; `sample.ps1` campiona; `driver.cjs` gioca con la `Client` di `scripts/bm-cli.cjs`; `orchestrate.py` mette in fila le fasi; `batch.py` ha le configurazioni (`m1g`,
`m512`, `m384`, `m256`, `m192`, `m128`, `m96`, `t1`, `c2`, `c1`, `c1h2`, `c1h`, `nmt`, `m512b`). Il database di partenza è la copia del profilo `local` con gli account di sviluppo.

## Revisione della regia

4 dicembre 2026, sul commit `7371cec9`. **Misura accolta come base della scelta dell'host**; la scelta resta del proprietario ([DP8](../../de-plan.md#decisioni)).

- **Metodo.** Gli scostamenti dal profilo `online` sono dichiarati e non toccano la memoria; il jar è quello di `468ef6c3`, cioè il server di oggi (F4 ha cambiato solo script del client). I numeri
  di memoria tornano fra le tabelle: 400 MB a riposo e 552 MB al massimo con `-Xmx1g`, 256 e 403 MB con la variante piccola; l'insieme vivo di 49–66 MiB spiega perché 128 MB di heap bastano.
- **Lettura.** Il «4 GB» di DE-1 veniva dalla costruzione, non dal server. Con l'immagine costruita fuori dalla VM, **2 GB bastano con margine** e **1 GB regge solo senza margine**; più della RAM conta avere
  **2 vCPU sostenute**: le macchine «a crediti» da 1 GB restano scartate. Il Maestro con poca CPU gioca peggio, non più piano, finché l'umano pensa.
- **Limiti che pesano sulla scelta**, tutti dichiarati: niente Docker (manca il totale del contenitore e il peso dell'immagine), Windows e x86 invece di Linux e ARM, un core del portatile più veloce di un
  vCPU economico, tre partite insieme al massimo, costruzione non misurata. Si chiudono nella prova 3 di DE-1e, sulla macchina vera, con `docker stats`.
- **Per il blocco DE dopo la scelta dell'host**, insieme a `git init -b` in `prova.py` ([DC26](../../ca-plan.md#decisioni) (6)): `-Xmx` nell'`ENTRYPOINT` di `deploy/server.Dockerfile` e `mem_limit` in
  `deploy/compose.yml` diventano parametri, con i valori del §7 per la RAM scelta; se la costruzione esce dalla VM, il passaggio dell'immagine (registro o `docker save`) entra nel rilascio e nel ritorno.
- **Dati grezzi fuori dal repository**, nella cartella delle note della sessione sotto `AppData/Local/Claude-Data/…`: possono sparire. Il driver di carico serve alla prova 3 di DE-1e; se servirà, lo
  porta nel repository quel blocco, non questo.
