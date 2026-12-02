# DE-1c — Client: registrazione chiusa nella build online

**Esito: accettato il 2 dicembre 2026 ([decisione](#decisione-del-proprietario)).** Con `BM_SIGNUP=0` la registrazione non si raggiunge e non viaggia nel bundle; la build
normale cambia solo per la riga sulle illustrazioni, uguale nelle due build. Tutte le verifiche richieste verdi su **entrambe** le build, nessun
rosso nuovo, nessun atteso né soglia cambiati, nessuno STOP. Nessun push.

## Stato del lavoro

- Base `eaf39f3`. Prima di toccare il codice: jar rifatto (`build.ps1 -Task Server -Offline`), `Test`, `Build`, `Size` e `VerifyPublic` ai due formati **sulla base**,
  con lo strumento non modificato (evidenza `public-base-normal-*`).
- Poi modifica, test del bundle, modalità online dello strumento, 5 mutazioni, verifiche su entrambe le build, `VerifyAll` sulla normale.
- Preliminare: `main` avanti di 24 commit su origin, non indietro; java assente, porte 8080 e 4320 libere; i due `node` in esecuzione erano di Codex,
  non di un esecutore del repository. Nessun altro processo di CA-0g G5 né di DE-1d visto.
- `client-web/dist` è **condivisa**: a fine blocco contiene la build normale (senza `BM_SIGNUP`), ricostruita da `VerifyAll` e poi di nuovo a mano. `server/target`
  è il jar rifatto di questo blocco.

## Cosa cambia

| File | Cambio |
|---|---|
| `vite.config.ts` | `BM_SIGNUP`: **esattamente** `0` chiude; altro o assente = build di oggi. `define` `__BM_SIGNUP__`, come `__BM_CAREERS__`. Solo il `define` |
| `src/env.d.ts` | dichiara `__BM_SIGNUP__` |
| `src/public.tsx` | pulsante «Registrati» della home solo se aperta; riga sulle illustrazioni (`data-testid="ai-note"`) sopra i diritti, in entrambe le build |
| `src/main.tsx` | riga «Non hai un account?» solo se aperta; `<SignUp/>` raggiungibile solo se aperta |
| `src/signup.ts` | la rotta `#/registrati` esiste solo se aperta, quindi chiusa è la home come ogni hash sconosciuto |
| `tests/signup-bundle.test.ts` (nuovo) | costruisce le due varianti (qualunque sia `BM_SIGNUP` della corsa) e prova sul bundle: chiusa, **nessuno** degli 9 marcatori (endpoint `/rest/sign-up`, campi e messaggi del modulo, riga dell'accesso, `go-signup`, `#/registrati`); normale: **tutti**. Riga IA in entrambe. Solo `0` chiude (`''`, `1`, `false`, `' 0'` = normale) |
| `tools/verify-public.mjs` | due modalità dichiarate (vedi sotto) |
| `README.md` | home, build online, modalità dello strumento |

`style.css` **non toccato**: la riga usa `.small` (14 px, come le altre note), non serve altro (vedi catture).

## Verifiche

Evidenze in [`de-1c/`](de-1c/): sei JSON di `VerifyPublic` (base, nuova normale, online; due misure ciascuna) e cinque catture. Il resto è in `%TEMP%\de1c`
(giri completi, log di `VerifyAll`: `%TEMP%\de1c\verifyall-normal.log`, evidenza in `%TEMP%\bm-verify-all-2026-12-02T18-04-28-339Z-OtrOgy`).

| Verifica | Build normale | Build online (`BM_SIGNUP=0`) |
|---|---|---|
| `git diff --check`, `check-links.py` (547 file, 0 rotti), `check-rules.py` | verdi | (stessi file) |
| `run.ps1 -Task Test` | 460/460 (458 della base + 2 nuovi) | 460/460 |
| `-Task Build` (`tsc` + `vite`) | verde, `index` 995,14 kB (base 994,94) | verde, `index` 989,49 kB |
| `-Task Size` (con `BM_OUT`) | JS gzip 404.330 (base 404.263, +67 B), totale 2.935.614 (base 2.935.546); limiti e soffitto texture verdi, texture invariate | JS gzip 402.461 (−1.802 B), totale 2.933.744; verdi |
| `VerifyPublic` 1366×768 e 844×390 | verde (il giro include 390×844) | verde, modalità ONLINE |
| `VerifyAll -Only 'test,build,size,verify,lifecycle,public,profile' -Measures '1366x768,844x390'` | **11/11 verdi**, 11 min 12 s, jar rifatto | non richiesta |
| Catture a 1366×768, 844×390, 390×844 | viste (home e accesso) | viste (home, accesso, `#/registrati`) |

`BASE_750` e i limiti di `Size` invariati. `Size` non cambia: nessuna immagine nuova.

### Prova sul bundle

`tests/signup-bundle.test.ts` costruisce davvero in una cartella temporanea (non tocca `dist`). Nel bundle chiuso non resta nemmeno la stringa `#/registrati`.
Il bundle chiuso pesa 1,8 KB gzip in meno del normale.

### Mutazioni (5, sulla logica nuova)

Ognuna fa fallire il test del bundle (`pass 1 / fail 1`), file ripristinati:

1. interruttore ignorato in `vite.config.ts` (`true`): rosso;
2. rotta sempre aperta in `signup.ts`: rosso (`#/registrati` resta nel bundle);
3. tolto il guard `__BM_SIGNUP__&&` su `route==='signup'` in `main.tsx`: rosso (il modulo entra nel bundle);
4. riga dell'accesso incondizionata: rosso;
5. pulsante della home incondizionato: rosso, grazie al marcatore `go-signup` (senza, il bundle non ha altra stringa: l'avrebbe preso solo `VerifyPublic`).

### Strumento condiviso: base contro nuovo (build normale)

Stesso `verify-public.mjs` sul commit di base e sul nuovo, stessa build normale, stesse due misure, stesse catture (22 per misura, stessi nomi). Confronto dei JSON
(`%TEMP%`, normalizzati: nomi `nuovoN`, durate):

- **Stessi casi visti e stessi esiti**: tutti i controlli di prima presenti e uguali; l'elenco delle richieste a `/rest/*` è identico (9 per misura, incluse le
  `sign-up` con gli stessi stati 200/500/409/502); errori di pagina vuoti e stesso numero di avvisi in console (5).
- **Differenze, tutte volute**: (1) nel controllo `home` compare il campo `ai` (la riga: testo, corpo 14 px, dentro il foglio, non tagliata, nulla sopra); (2) tre controlli
  nuovi in testa o in coda, `servedBuild` (la build servita corrisponde alla modalità dichiarata), `loginEntry` (nel normale: riga e pulsante presenti, 1 e 1),
  `signUpRequests` (nel normale 6, senza asserzione); (3) l'asserzione dei pulsanti della home dipende dalla modalità (normale: `Accedi, Registrati, Regole` come prima).
- Il percorso del file di evidenza e i nomi delle catture del normale non cambiano; l'online ha il prefisso `public-online`.

### Modalità online dello strumento

`BM_SIGNUP=0` la dichiara; all'avvio stampa `verify-public: mode ONLINE (BM_SIGNUP=0), build served at …` e scrive `mode` nel JSON. Controlla che gli script **serviti**
contengano l'endpoint nel normale e **non** nell'online (una build sbagliata per la modalità è rossa e lo dice). Online prova: pulsanti della home `Accedi, Regole`; nessuna riga né pulsante «Registrati»
nell'accesso; `#/registrati` mostra la home, senza `go-signup`, modulo né titolo «Registrati»; zero richieste a `/rest/sign-up` per tutto il giro (anche a server fermo); regole, accesso, login rifiutato,
accesso con server spento e portrait (con `#/registrati` = home) come nel normale.

## Rossi

Nessuno. R28 (`VerifyLifecycle` 1366×768) **non si è presentato**: verde a entrambe le misure nel giro. R29, R30, R31 riguardano scenari non lanciati (FFA, sonda dell'hub, risoluzione).
Nessuna voce aggiunta a `rossi-noti.md`.

## Non verificato

- Le Playwright non elencate (`VerifyFfa`, `VerifyResolution`, `VerifyAim`, `VerifyLayout`, `VerifyModes`, `VerifyDecks`, `Verify` a 1920×1080): la modifica non tocca tavolo, geometria né partita; `Verify` a 1366×768 e 844×390 è nel giro di `VerifyAll`.
- La build online contro il server in profilo `online` (DE-1b): `VerifyPublic` gira sul profilo `local`, dove gli endpoint di registrazione restano aperti. Prova quindi il **client** (nessuna richiesta), non la chiusura del server.
- `VerifyAll` e le altre verifiche di gioco **sulla build online**: richieste solo `Test`, `Build`, `Size` e `VerifyPublic`. Il codice chiuso è un sottoinsieme della normale, ma il giro intero non è stato fatto.
- Combinazione `BM_CAREERS=1` con `BM_SIGNUP=0`: non provata.
- Dispositivo fisico e rete mobile (DE-1e).

## Scelte prese

1. **Interruttore nelle rotte con `typeof`** (`signup.ts`): i test unitari girano con Node senza il `define` di Vite; con `typeof __BM_SIGNUP__ === 'undefined' || __BM_SIGNUP__` restano sul comportamento aperto e la rotta sparisce dal bundle chiuso.
2. **Doppio chiavistello**: oltre alla rotta, `main.tsx` mette `__BM_SIGNUP__&&` prima di `<SignUp/>`; così il modulo è irraggiungibile e il bundler lo elimina anche se la tabella delle rotte cambia.
3. **Riga sulle illustrazioni nella sezione «Chi l’ha fatto», sopra i diritti**, 14 px: leggibile a ogni misura e non sposta i pulsanti. A 844×390 e 390×844 si legge scorrendo il foglio, come la sezione che la contiene.
4. **Apostrofo tipografico** (`l’aiuto`), come il resto della pagina (`l’ha`, `un’email`); il prompt aveva quello dritto.
5. **Test del bundle che costruisce le due varianti da sé**, e non solo quella della corsa come `career-bundle.test.ts`: una corsa sola prova entrambi i lati, e `Test` sulla build online non si riduce a una ripetizione.
6. Nello strumento, la modalità si dichiara con `BM_SIGNUP` come la build e il controllo della build servita impedisce di confondere le due.
7. Evidenze in git: solo sei JSON e cinque catture (~0,4 MB).

## Domande

1. Va bene l’apostrofo tipografico nella riga, o si vuole quello dritto del testo del prompt (si cambiano riga, test e strumento)?
2. La riga resta in fondo, con i diritti, o la si vuole più in vista (per esempio sotto la presentazione, spingendo i pulsanti più in basso a 844×390)?

## Per le altre macchine

- Nessuna modifica a `server/`: il jar non va rifatto per questo blocco.
- Strumento condiviso: `verify-public.mjs` va **pushato prima** del blocco che lo usa altrove (DE-1e prova la build online con `BM_SIGNUP=0`).
- `client-web/dist` è condivisa: dopo una prova sulla build online, ricostruire senza `BM_SIGNUP` (`Remove-Item Env:BM_SIGNUP; ./client-web/run.ps1 -Task Build`). `VerifyAll` ricostruisce da sé la normale.
- Dopo il pull: `./client-web/run.ps1 -Task Test` deve dare 460/460.

## Decisione del proprietario

2 dicembre 2026, «Sì, accetto entrambe» ([DP7](../../de-plan.md#decisioni)). Apostrofo tipografico (domanda 1) e riga in fondo, vicino ai diritti (domanda 2).
