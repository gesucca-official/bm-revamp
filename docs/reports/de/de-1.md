# DE-1 — Proposta tecnica dell'istanza privata

**Esito: proposta scritta il 2 dicembre 2026, STOP: si attende il proprietario.** Solo lettura del repository e delle pagine dei
fornitori; nessun codice, nessun servizio. Piano: [de-plan.md](../../de-plan.md).

## In breve

Una VM ARM gratuita di Oracle con due container: **Caddy** (HTTPS, client statico, inoltro) e il **server Java**. SQLite su disco
della VM, backup giornaliero copiato sul PC del proprietario. Le immagini si costruiscono **sulla VM** da un commit di `main`
pushato: sul PC della regia Docker non c'è, e così un rilascio non tocca il checkout né il turno delle verifiche.

## 1. Cosa dice il codice di oggi

| Punto | Stato verificato | Conseguenza |
|---|---|---|
| Percorsi del client | Relativi: `/rest` e `/ws` | Stessa origine del server: basta la riscrittura che oggi fa Vite (`/rest` → `/api/rest/v1`, `/ws` → `/api/ws/v1`) |
| Origine STOMP | Proprietà `stomp.allowedOrigin` | Si imposta l'indirizzo pubblico |
| Profili | `local` solo su 127.0.0.1 e con account di prova; `heroku` storico | Serve un profilo `online` |
| Registrazione | Endpoint aperti, codice a 6 cifre con `Random`, senza scadenza né limite | Da chiudere sul server, non solo in Caddy |
| Accesso | Password in BCrypt; nessun limite ai tentativi; REST e CONNECT passano entrambi da `getAuthTokenOrFail` | Un solo punto dove mettere il limite |
| Sessioni | Una per account; il client non manda heartbeat STOMP e non si ricollega da solo | Una rete caduta può lasciare l'account occupato: da provare dal telefono |
| Log del client | POST anonimo su SQLite; `reportText` limita il client, non il server | Serve un limite di dimensione e di righe |
| `log.db` | `N` spegne anche il log delle partite, e la stessa proprietà entra nella creazione della partita | Non usarla come interruttore dei log del client |
| Amministrazione | Nessuna credenziale se non configurata | Si lascia non configurata; Caddy non inoltra `/rest/logs/back` né le letture di `/rest/logs/client` |
| SQLite | WAL; accanto c'è la cartella `.match-recovery` | Il backup comprende entrambe |
| ARM | `sqlite-jdbc` 3.32.3.3 contiene la libreria Linux aarch64 | Immagine su glibc: per Alpine c'è solo x86_64 |
| Stack | Spring Boot 2.4.3 e `spring-security-oauth2` 2.3.4, Java 11 | Rami fuori supporto (domanda 1) |
| Peso | `dist` circa 4,0 MB, 1,5 MB circa di JS e CSS | La compressione in Caddy copre la parte testuale |

## 2. Disegno

**Rete.** DuckDNS → IP riservato della VM → Caddy (80, 443) → server in rete interna, mai esposto. Solo SSH con chiave, oltre a 80 e
443, sia nelle regole di Oracle sia nel firewall della VM.

**Caddy.** Riscritture qui sopra, WebSocket, `zstd` e `gzip`, cache lunga per `/assets` (nomi con impronta) e rivalidazione per il
resto, intestazioni di sicurezza, limite al corpo delle richieste. Inoltra solo l'accesso, `/ws` e il POST dei log del client; tutto
il resto sotto `/rest` risponde 404.

**Server (DE-1b).**
- Profilo `online`: in ascolto nel container, proxy fidato, `log.db: Y`, origine e database da variabili d'ambiente.
- `app.registration.enabled`, accesa per default e spenta in `online`: gli endpoint di registrazione rispondono 404. Il locale non cambia.
- Limite ai tentativi per nome utente in `getAuthTokenOrFail`, con attesa crescente e tetto; riuscita = azzeramento. Vale sia per REST
  sia per CONNECT. Chi conosce un nome può ritardarne l'accesso: accettato per un gruppo su invito.
- Log del client: rifiuto oltre 2 KB e oltre un tetto di righe.
- **Strumento degli account:** una classe nel jar senza contesto Spring, eseguita nel container. Crea un account o ne cambia la
  password, generandone una casuale mostrata una sola volta. **Non** un secondo avvio del server: all'avvio chiude in pareggio le partite
  attive (I24) e interromperebbe quelle in corso.

**Client (DE-1c).** Variabile di build `BM_SIGNUP=0`: spariscono i pulsanti e la pagina di registrazione; la build normale resta
identica. Una riga sulle immagini generate nella pagina d'ingresso (testo in domanda 5).

**Rilascio (DE-1d).** Script in `deploy/`, lanciato via SSH con un commit di `main`: controlla che sia su `origin/main`; rifiuta se ci
sono partite attive, salvo `--force`; fa il backup; costruisce con JDK 11, Maven 3.6.3 e Node 24.13.0; riavvia; controlla
`/api/ws/v1/info`. Le immagini si chiamano col commit, così il ritorno è un riavvio sulla precedente. Se una migrazione è passata, il
vecchio server **rifiuta** il database: il ritorno ripristina anche il backup fatto prima del rilascio.

**Backup.** Ogni notte sulla VM: prima la cartella di recupero, poi `sqlite3 .backup`; si tengono 14 copie. Uno script PowerShell le
copia sul PC. La prova di ripristino è nel criterio di chiusura.

**VM.** 2 CPU ARM e 6 GB, Java con `-Xmx1g`. Oracle può riprendere le macchine sotto il 20% di CPU, rete e memoria per 7 giorni: con 6 GB
il 20% sono 1,2 GB, soglia più vicina al consumo reale che con 12, ma **non è una garanzia**. La difesa vera è il backup fuori dalla VM.

## 3. Blocchi e verifiche

| Blocco | Passo | Verifiche | Claude · GPT |
|---|---|---|---|
| DE-1a | con proposta (questa) | Test, TestServerContext, manifest, jar, poi la matrice del client a campione | Opus, alto · Sol, alto |
| DE-1b | diretto | Test, TestServerContext, manifest, `check-rules.py`; mutazioni su registrazione, limite e log | Opus, alto · Sol, alto |
| DE-1c | diretto | Test, Build, Size, `VerifyPublic` su build normale e online | Sonnet, alto · Terra, alto |
| DE-1d | diretto | `git diff --check`, link; sintassi degli script; la prova vera è sulla VM | Opus, alto · Sol, alto |
| DE-1e | a banco | Prove del paragrafo 4, con evidenze | Opus, alto · Sol, alto |

Nessun blocco tocca regolamento, set, catalogo, motore o bot. `deploy/` è un'area nuova: DE-1d propone la riga della tabella.

## 4. Prove prima di aprire agli amici

1. Attraverso un tunnel SSH: accesso, quick contro Maestro, riavvio a partita in corso (pareggio I24), export dell'archivio.
2. Costo del Maestro su ARM con più partite insieme: quota di decisioni entro il tetto.
3. Memoria e tempo di avvio del server, misurati e scritti.
4. Dall'esterno: porte, registrazione 404, log non leggibili, tentativi ripetuti rallentati, origine estranea rifiutata.
5. Telefono su rete mobile: caduta e rientro, account occupato, tempo del primo caricamento. Se supera 10 secondi si apre il
   caricamento mirato (C4-8b, punto 2); altrimenti resta chiuso con la sola compressione.
6. Backup ripristinato e ritorno alla versione precedente.

## 5. Scelte prese

Ribaltabili con una parola: build sulla VM e non sul PC; due container e non uno, per aggiornare Caddy da solo (la roadmap diceva
«un container»); DuckDNS e non sslip.io, perché il nome resta se cambia l'IP; nessun pannello di amministrazione online; DE-2
(ambiente «bozza») non si prepara, il Set Base è ormai nella partita viva; Render e Google scartati, Tailscale Funnel di riserva.

## 6. Azioni del proprietario (solo in DE-1e)

Scegliere la regione e creare la VM; chiave SSH; IP riservato; regole di rete; account DuckDNS; primo comando di rilascio; consegna
delle password agli amici. La regia prepara istruzioni e script; non tocca account, credenziali o carte.

## 7. Domande

1. **Spring Boot:** aggiornare a 2.7.18 (ultima della serie 2, stesso Java 11) prima di esporre? **Raccomando sì**, come blocco a sé;
   non è un ramo supportato, ma è più recente della 2.4.3. La serie 3 chiede Java 17 e un lavoro molto più grande.
2. **Regione Oracle:** hai scritto «account us»: è «su», o la regione di casa è negli Stati Uniti? Non cambia il codice; con gli USA la
   latenza dall'Italia è maggiore, accettabile per turni di 30 secondi. Conta se c'è posto per A1.
3. **Repository GitHub:** pubblico o privato? Se privato, la VM usa una chiave di sola lettura.
4. **SB-33 prima degli amici?** **Raccomando sì:** il codice di DE-1 può andare avanti, gli inviti aspettano.
5. **Testo sulle immagini:** «Le illustrazioni di questo gioco sono state create con l'aiuto di strumenti di intelligenza
   artificiale generativa.» Va bene?

## Non verificato

Disponibilità di A1 nella regione; funzionamento su ARM64; consumo reale; compatibilità con 2.7.18; caduta di rete mobile. I limiti di
Oracle (2 CPU e 12 GB, 200 GB, 10 TB, regola di ripresa) vengono dalla
[pagina ufficiale](https://docs.oracle.com/en-us/iaas/Content/FreeTier/resourceref.htm), letta il 2 dicembre 2026.
