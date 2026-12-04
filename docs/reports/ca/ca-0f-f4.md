# CA-0f F4 — Fonte del server: proposta

Data: 4 dicembre 2026. Passo con proposta ([DC31](../../ca-plan.md#decisioni)). **Esito: proposta consegnata, STOP** in attesa della
decisione del proprietario sulle domande 1–5. Nessun file di codice toccato. Proposta decisa lo stesso giorno ([DC32](../../ca-plan.md#decisioni),
[DC33](../../ca-plan.md#decisioni)) e attuata: vedi [«Attuazione»](#attuazione).

## In breve

La scena e la bacheca restano come sono: cambia la fonte. `localCareerSource` (salvataggio in `localStorage`, `vinci`/`perdi` simulati)
esce dalla build e al suo posto c'è una fonte che parla col server sulla connessione STOMP della sessione. «Gioca» manda l'azione `gioca`,
apre il tavolo vero con `partita.gameId`, e dopo `leave` si torna alla scena, che riceve l'esito solo dal server. Tre cose vanno decise
perché il lavoro cambia: i file fuori da `career/**` (domande 1 e 2), come si prova la «prova» senza poter forzare una vittoria vera
(domanda 3), e il pulsante «Ricomincia da capo», che il server non ha (domanda 4).

## 1. La fonte del server

- **Canale.** Il server accetta una connessione per account: la fonte usa quella della `Session`, che espone un canale minimo
  (sottoscrive `career/list` e `career/state`, manda `/app/career/…`) finché la schermata della carriera è montata.
- **`list`.** Elenco del server intersecato con i pacchetti della build: si mostra solo ciò che il client sa disegnare (oggi la
  «prova»). Una carriera non giocabile mostra il `motivo`. Con un server senza `app.careers.prova-visible` (profili diversi da `local` e
  `test`, DC17 (4)) l'elenco è vuoto e lo dice.
- **`open` e `act`.** Il client manda con ogni azione l'ultima `revision` ricevuta, una richiesta alla volta. La schermata si calcola
  dal pacchetto della build e da `stato` col motore condiviso (`vista`), come oggi. Le azioni sono quelle di `docs/api.md`, `gioca`
  compresa; `vinci`, `perdi` e `restart` spariscono dal tipo delle azioni.
- **Ordine dei messaggi.** Le risposte non hanno un id di richiesta: arrivano tutte su `state`. Regola: uno stato con `revision` minore o
  uguale a quella già mostrata si scarta; il primo stato che arriva risolve la richiesta in corso, gli altri aggiornano la schermata
  (l'esito spinto dal server a fine partita è uno di questi). Senza risposta entro 5 s: messaggio «Il server non ha risposto» e la
  prossima azione riapre prima di agire.
- **Pacchetto e `impronta`.** Il server non trasmette il pacchetto: il client lo prende dalla build e confronta `versione` e `impronta`
  (SHA-256 del file) con quelle di `state`. Il pacchetto si importa come testo (`?raw`) e poi si valida come oggi; l'impronta la calcola
  uno SHA-256 in TypeScript provato contro `node:crypto`, perché in http su un indirizzo di rete locale (`Physical`, il telefono)
  `crypto.subtle` non esiste. Se l'impronta è diversa la scena si ferma con
  «Questa pagina ha un'altra versione della carriera: ricaricala» e non manda azioni.

## 2. Errori e come li mostra la scena

| Codice | Cosa fa il client |
|---|---|
| `conflitto` | riapre da solo e mostra lo stato salvato, con una riga «Ripreso dallo stato salvato sul server» |
| `in-partita` | riapre: se `partita.inCorso`, la scena mostra «Partita in corso» e «Torna al tavolo» (si riattacca a `gameId`) |
| `rifiutata` | mostra il `motivo` del server (per esempio una partita rapida ancora aperta); lo stato non cambia |
| `non-disponibile`, `non-aperta` | «Carriera non disponibile su questo server», con «Esci» |
| `richiesta`, `errore` | il `motivo` e la possibilità di riprovare (la prossima azione riapre) |
| connessione persa | è la sessione a mostrare «Linea caduta» (`phase` `lost`, come oggi); la richiesta in corso fallisce; al rientro la schermata si rimonta e riapre |

## 3. «Gioca»: dalla scena al tavolo e ritorno

1. Il cartoncino dell'incontro perde «simulato»: alleato (o la scelta del giocatore), avversari, modo, livello Normale (fisso, DC12),
   modificatori dichiarati e non applicati. Al posto di Vinci e Perdi c'è **«Gioca»**, con lo starter del personaggio.
2. «Gioca» manda `gioca`; lo stato a `revision` + 1 porta `partita.gameId` in corso. La `Session` si aggancia a quella partita come
   dopo il `ready` di una coda rapida, passa a `game` e `main.tsx` mostra il tavolo; l'indirizzo resta `#/carriera/prova`.
3. Fine partita: il pannello dell'esito del tavolo resta com'è; in una partita di carriera **sia «Torna all'hub» sia «Nuova partita»**
   fanno `leave` e riportano alla scena, senza entrare in nessuna coda (domanda 2). «Abbandona» è un forfait, cioè «perdi» per il
   server.
4. Dopo la conferma di `leave` la sessione torna a `hub`; l'indirizzo è ancora quello della carriera, quindi riappare la scena, che
   riapre. Il server legge l'esito in un suo thread: se lo stato riaperto ha ancora `partita.inCorso`, la scena mostra «Esito in
   arrivo…» e aspetta lo stato spinto su `/user/queue/career/state` (riapre da sola dopo 5 s, una volta). L'esito lo dice solo il
   server.
5. **Ricaricamento a metà partita.** Dopo il ricaricamento serve di nuovo l'accesso (la password non si salva). Sull'indirizzo di una
   carriera il modulo di accesso appare al posto della scena senza cambiare indirizzo; dopo l'accesso la ripresa della sessione rimette
   il tavolo (come per le rapide) e `main.tsx` segna quella partita come della carriera dell'indirizzo, così l'esito riporta alla scena.
   Ricaricare nella scena riapre lo stato del server, con la stessa `revision`. Una partita chiusa da un riavvio del server (`riavvio`)
   lascia il giro alla partita: la scena rimostra «Gioca».

## 4. Fonte locale, ospiti, restart

- **Fonte locale e partite simulate.** Tolte dalla build a interruttore acceso (niente `bm:career:`, «Vinci», «Perdi», «Incontro
  simulato»: lo controlla `career-bundle.test.ts` sul `dist`). Il motore resta, perché calcola la schermata. Nei test resta un **doppio
  del server** (motore TS ed esiti iniettati), non una fonte locale.
- **Ospiti.** Il server non serve chi non ha un account: sull'indirizzo di una carriera senza accesso si vede il modulo di accesso
  («Accedi per giocare la carriera»), e la «prova» non si gioca più da ospite.
- **«Ricomincia da capo».** Il server non ha un comando che cancelli il giro: il pulsante della bacheca si toglie (domanda 4).
  `nuovoGiro` a fine giro resta.

## 5. Come girano `VerifyCareers` e `CareerBench`

Una vittoria vera non si forza dal browser: il server non accetta esiti dal client, e le partite sono a Normale fisso. Ogni via verso un
finale della «prova» passa da una partita vinta nel nodo D. Proposta (domanda 3):

- **`VerifyCareers`, parte della scena:** la traccia della «prova» nelle tre viewport, come oggi, ma contro un **doppio del server**
  dentro Playwright (`page.route` per `/rest` e `/ws/info`, `page.routeWebSocket` per SockJS e STOMP), che risponde col motore TS e spinge
  gli esiti che la traccia vuole. Le prove della scena (misure, texture, rilascio, font) restano uguali.
- **`VerifyCareers`, parte del server:** il jar vero sul suo database temporaneo, profilo `local` (la «prova» è visibile), porta 8080,
  `devAlice`, come le altre verifiche del client. Il giro: elenco dal server, apertura, fino alla prima partita, «Gioca» e tavolo vero,
  ricaricamento a metà con ripresa del tavolo, forfait, ritorno alla scena con la sconfitta letta dal server, «Ritenta», ricaricamento
  nella scena con la stessa `revision`. Nessuna richiesta della build contiene `vinci` o `perdi`.
- **Il finale col server vero** si prova una volta, non ripetibile, con `tools/career-ending.mjs`: gioca dal browser con le mosse a caso
  di `playOut` (`verify-modes.mjs`) e ritenta finché vince nel nodo D, entro 45 minuti fissati prima; partite, esito e catture nel
  rapporto. Poi il proprietario gioca la «prova» per conto suo.
- **`CareerBench`** misura solo la prima scena, prima di ogni partita: gira contro il doppio, così durante la misura non c'è un processo
  Java sulla macchina.
- `run.ps1` non cambia: sono gli script a lanciare il jar (va rifatto prima, `./scripts/build.ps1 -Task Server -Offline`). Per R37: se
  `vite build` ancora non esce, la build si lancia con un tempo massimo e si giudica dal `dist` scritto; gli script si lanciano a mano e il
  rapporto lo dice.

## 6. Perimetro esatto dell'attuazione

- `client-web/src/career/source.ts` (riscritto: tipo delle azioni senza `vinci`/`perdi`/`restart`, fonte del server), `sha256.ts`
  (nuovo), `packages.ts` (testo e impronta), `screens.tsx` (incontro, «Gioca», attese ed errori, accesso), `board.tsx` (solo il pulsante
  «Ricomincia da capo»).
- `client-web/src/session.ts`: canale delle carriere, aggancio a una partita di carriera, `leave` che dopo una partita di carriera non
  entra in nessuna coda. Le rapide, le partite aperte e la ripresa non cambiano.
- Con la domanda 1, solo nel ramo a interruttore acceso: `main.tsx` (passa la sessione, accesso sull'indirizzo della carriera, partita
  ripresa segnata come della carriera) e `hub.tsx` (passa la sessione a `CareerHub`).
- Test: `career-source.test.ts` riscritto (fonte del server contro un collegamento finto che parla col doppio: le quattro tracce, il
  conflitto, l'ordine delle revisioni, l'impronta), prove nuove in `session.test.ts` e `career-bundle.test.ts`.
- Verifiche: `tests/career-verify.mjs`, `tools/career-bench.mjs`, il doppio condiviso (`tests/career-server-double.mjs`, nuovo) e
  `tools/career-ending.mjs` (nuovo).
- Documenti: questo rapporto e il piano. La riga di `VerifyCareers` nella tabella delle aree (ora vuole il jar) e il README del client
  restano alla regia.
- **Mai:** server, `model/**`, `table.tsx`, `tools/carriere/**`, storie, prototipo; la scena e i movimenti di G1–G6 salvo dove leggono
  la fonte. Se ne serve uno: STOP 1.

**Mutazioni previste (5):** (1) `conflitto` senza riapertura; (2) uno stato con `revision` vecchia mostrato lo stesso; (3) la scena che
dopo `leave` mostra lo stato riaperto ancora in corso come finito, senza aspettare quello spinto dal server; (4) `leave` di una partita di
carriera che rientra in una coda rapida; (5) la partita ripresa dopo il ricaricamento non segnata come della carriera. Ognuna deve far
fallire una prova.

**Verifiche dell'attuazione:** Sempre; `Test`, `Build`, `Size` del client; `VerifyCareers` e `CareerBench` (esclusive, una alla volta,
processi `java`/`node` guardati prima); `VerifyPublic` e `VerifyModes` a interruttore spento, col jar rifatto. La build a interruttore
spento cambia solo nel codice nuovo di `session.ts` (il resto sta dietro `__BM_CAREERS__`): lo provano `Size`, `VerifyPublic`,
`VerifyModes` e le prove esistenti di `session.test.ts`, che non cambiano.

## Scelte prese

Solo lo starter in F4, nessun mazzo salvato; l'elenco mostra le carriere del server che la build sa disegnare; un'impronta diversa ferma
la scena; `conflitto` riapre senza chiedere; gli ospiti vedono il modulo di accesso sull'indirizzo della carriera.

## Domande

1. **File fuori da `career/**`.** Si possono toccare `session.ts` (canale, aggancio, `leave`) e, solo nel ramo a interruttore acceso,
   `main.tsx` e `hub.tsx`, come al §6? Senza, la fonte non ha la connessione e il ricaricamento a metà partita non torna alla scena.
   *Raccomando sì.*
2. **Pulsanti dell'esito al tavolo.** `table.tsx` non si tocca: in una partita di carriera «Nuova partita» e «Torna all'hub» riportano
   entrambi alla scena. In alternativa un'etichetta «Torna alla carriera», che però tocca il tavolo (area protetta).
   *Raccomando di lasciare il tavolo com'è in F4 e di rivedere le etichette in F6.*
3. **Prova della «prova».** Va bene il §5? Cioè `VerifyCareers` e `CareerBench` contro un doppio del server dentro Playwright per la
   traccia intera e la misura, più una parte col server vero fino alla sconfitta, ricaricamenti compresi. Il finale col server vero lo
   prova una volta uno strumento che gioca a caso e ritenta finché vince, entro 45 minuti, e poi lo gioca il proprietario.
   *Raccomando sì.* L'alternativa, un comando di prova sul server che forzi gli esiti, è un blocco del server fuori da F4.
4. **«Ricomincia da capo».** Si toglie, perché il server non sa cancellare un giro? *Raccomando sì.* Se serve per le prove, si fa con
   un account nuovo oppure con un blocco del server a parte.
5. **G7 di CA-0g dopo F4?** *Raccomando sì:* la prova del proprietario su un telefono vero si fa una volta sola, sulla fonte del server
   (`Physical` con l'interruttore acceso e il server `local`), invece di provare oggi Vinci e Perdi, che F4 toglie.

## Decisione del proprietario

Il 4 dicembre 2026, dopo la revisione della regia: «Yes, as recommended» ([DC32](../../ca-plan.md#decisioni)). Domande 1–5 come raccomandato,
con le due precisazioni della regia (sotto, «Revisione della regia»): codice delle carriere in `session.ts` dietro `__BM_CAREERS__`;
lo strumento del finale è una prova in più, non una condizione.

Lo stesso giorno il proprietario ha corretto la domanda 4 ([DC33](../../ca-plan.md#decisioni)): il pulsante resta come «Ricomincia la
carriera», che manda `nuovoGiro` (anche a metà giro, con conferma) e conserva l'account; sparisce solo l'azzeramento totale locale.

## Stato del lavoro

- 4 dicembre 2026: DC31 registrata (`825df1aa`); letture fatte; proposta scritta. Verifiche «Sempre» per soli documenti:
  `git diff --check` pulito, `check-links.py` 0 link rotti su 557 file; `check-rules.py` non dovuto. La riga «Decisioni da leggere» della
  Ripartenza (DC1–DC30) resta alla regia. **STOP:** in attesa della decisione del proprietario
  sulle domande 1–5, tramite la regia.

## Revisione della regia

4 dicembre 2026, sui commit `825df1aa` e `1ca0cce6`: solo `docs/ca-plan.md` e questo rapporto, dentro il perimetro della fase di proposta.
La proposta copre ciò che il prompt chiedeva (fonte, revisioni, impronta, errori, «Gioca» e ritorno, ricaricamento, ospiti, verifiche,
perimetro) e resta dentro il contratto di `docs/api.md`, senza toccare il server. Raccomandazioni della regia: domande 1–5 come
raccomandato dall'esecutore, con due precisazioni.

- **Domanda 1:** il codice delle carriere in `session.ts` sta dietro `__BM_CAREERS__`, così la build a interruttore spento resta uguale
  alla base, come chiede il «Fatto quando». Se una parte non può starci, il rapporto lo dice e `Size` mostra la differenza.
- **Domanda 3:** lo strumento che gioca a caso fino al finale è una prova in più, non una condizione: se entro i 45 minuti non vince, non è
  un rosso. Lo dice il rapporto e il finale col server vero resta alla partita del proprietario. Gira da solo sulla macchina, come le
  verifiche esclusive.

## Attuazione

4 dicembre 2026, sulla proposta decisa ([DC32](../../ca-plan.md#decisioni), punto 4 corretto da [DC33](../../ca-plan.md#decisioni)).
**Esito: fatto.** La «prova» si gioca dal browser con la fonte del server: dalla scena al tavolo vero e ritorno, con l'esito letto dal
server, e riprende dopo un ricaricamento dallo stato del server; lo strumento del finale ha vinto nel nodo D col server vero. Nella build
a interruttore acceso non ci sono più salvataggio locale né partite simulate; la build a interruttore spento è identica alla base, file per
file. Verifiche verdi, nessun rosso nuovo; R37 non si è ripresentata.

### Che cosa cambia

- **Fonte del server** (`career/source.ts`, riscritto). `serverCareerSource` parla col server sul canale della sessione: una richiesta
  alla volta, ogni azione con l'ultima `revision`; uno stato con `revision` non più nuova si scarta (se la richiesta in corso è
  un'apertura la risolve con lo stato già noto); un `act` si risolve solo con una `revision` maggiore di quella mandata; gli stati non
  chiesti (l'esito spinto a fine partita) vanno a chi guarda (`watch`). `conflitto` e `in-partita` riaprono da soli con una riga
  («Ripreso dallo stato salvato sul server», «Partita in corso…»); senza risposta entro 5 s la richiesta fallisce e l'azione dopo riapre
  prima. `versione` o `impronta` diverse fermano la scena con «Questa pagina ha un’altra versione della carriera: ricaricala.». Il tipo
  delle azioni non ha più `vinci`, `perdi`, `restart`; ha `play` (`gioca`).
- **Impronta.** Il pacchetto entra nella build come testo (`career/builtin.ts`, `?raw`) ed è validato come prima
  (`readPackageText` in `packages.ts`); lo SHA-256 lo calcola `career/sha256.ts`, in TypeScript, provato contro `node:crypto` (in http
  su un indirizzo di rete locale `crypto.subtle` non c'è). Le costanti sono testo esadecimale: la guardia dei colori di `style.test.ts`
  leggeva i letterali `0x…` come colori, e la guardia non si tocca.
- **Schermate** (`screens.tsx`). Elenco: le carriere del server che la build sa disegnare, il `motivo` di quelle non giocabili, «Nessuna
  carriera disponibile su questo server.» se vuoto. Incontro: «Incontro», livello Normale, «Mazzo: Starter del personaggio»,
  «Modificatori non ancora applicati dal gioco.», e **«Gioca»** al posto di Vinci e Perdi; con la partita in corso «Partita in corso:
  l’esito lo registra il server.» e «Torna al tavolo». Sconfitta: per `pareggio` e `forfait` una riga che lo dice («Partita lasciata: per
  la carriera conta come una sconfitta.»). Di ritorno dal tavolo, se lo stato riaperto ha ancora la partita in corso, la scena aspetta
  quello spinto e riapre una volta dopo 5 s.
- **Bacheca** (`board.tsx`, DC33). Il pulsante diventa **«Ricomincia la carriera»**: manda `nuovoGiro`, anche a metà giro, con la
  conferma «Ricominciare la carriera dall’inizio? Il giro in corso si perde; i progressi restano.» se il giro non è finito; durante una
  partita non manda niente. La decisione sta in `restartAction` (`source.ts`), che la schermata usa e le prove unitarie provano. L'account
  resta. L'azzeramento totale locale non c'è più.
- **Sessione** (`session.ts`, DC32 (1)). Tutto il codice delle carriere sta in un blocco finale dietro `__BM_CAREERS__`, che a
  interruttore spento sparisce: `careerChannel()` (sottoscrive e manda sul collegamento della sessione, finché vive),
  `playCareer(gameId)` (si aggancia alla partita come dopo il `ready` di una coda, senza lampo di fase) e un `leave` che, dopo una partita
  di carriera, torna sempre all'hub, cioè alla scena, senza entrare in nessuna coda (anche con «Nuova partita», DC32 (2)). Una partita
  ripresa dopo il ricaricamento è della carriera se l'indirizzo è quello di una carriera (`careerReturn`, messo da `main.tsx`). Per farlo
  da fuori della classe, `link`, `generation` e `attach` non sono più `private`: il codice emesso non cambia.
- **`main.tsx` e `hub.tsx`**, solo nel ramo acceso: la sessione passa alla scena e all'elenco; sull'indirizzo di una carriera senza
  accesso appare il modulo di accesso con «Accedi per giocare la carriera.», senza cambiare indirizzo.

### Prove cambiate (deliberate, DC32 e DC33)

- `career-source.test.ts` riscritto: le quattro tracce passano dalla fonte del server e da un canale finto che parla col doppio
  (`vinci`/`perdi` delle tracce diventano «Gioca» e l'esito deciso dal doppio e spinto); più conflitto, `in-partita`, ordine delle
  revisioni, stato spinto non perso, impronta e versione diverse, tempo scaduto e riapertura, canale assente, filtro dell'elenco, busta
  del pacchetto, SHA-256 contro `node:crypto`; e DC33: «Ricomincia la carriera» a metà giro chiede la conferma, rifiutata non manda
  niente, accettata manda `nuovoGiro` e il giro riparte dall'inizio con l'account intatto; a giro finito non chiede, durante una partita
  non manda niente. 17 prove.
- `career-board-motion.test.ts`, prova di DC22 (2): i pulsanti nativi attesi sono «Gioca», «Torna al tavolo», «Nuovo giro», «Ritenta»;
  nessun «Vinci» o «Perdi».
- `career-bundle.test.ts`: il segno della build accesa è «Modificatori non ancora applicati dal gioco.»; `/app/career/` c'è solo
  accesa; `bm:career:`, «Incontro simulato», «Ricomincia da capo» e il segno vecchio non ci sono in nessuna build; `builtin.ts` solo
  accesa.
- Nuove: `career-session.test.ts` (5 prove: canale legato al collegamento, «Gioca» si aggancia e `leave('again')` non entra in coda,
  partita ripresa che torna alla scena, «Nuova partita» fuori dalla carriera che entra ancora nella rapida, `playCareer` ignorato con una
  partita in mano) e una prova in `session.test.ts`: a interruttore spento la sessione non ha nessun membro delle carriere.
- Verifiche: `career-verify.mjs` contro il doppio (`tests/career-server-double.mjs`, nuovo, instradato dentro Playwright) e, dopo,
  `career-verify-server.mjs` (nuovo) col jar vero; in `career-verify.mjs` la prova di «Ricomincia da capo» (azzeramento e bacheca
  della prima apertura) diventa quella di «Ricomincia la carriera» (DC33: giro nuovo, account intatto); `career-bench.mjs` contro il
  doppio; `tools/career-ending.mjs` (nuovo).

### Verifiche

Esclusive una alla volta, con i processi `java` e `node` guardati prima di ognuna (nessuno attivo); jar rifatto prima
(`./scripts/build.ps1 -Task Server -Offline`, BUILD SUCCESS). Prove in `%TEMP%`.

| Verifica | Esito | Prove |
|---|---|---|
| `./client-web/run.ps1 -Task Test` | verde, 505/505 (codice finale, con la prova di DC33) | `bm-f4-test2.log` |
| `tsc --noEmit` e `vite build` (dentro `Build`, `VerifyCareers`, `CareerBench`) | verdi; ogni `vite build` è uscito da solo in 1–4 s | log delle singole verifiche |
| Build a interruttore spento contro la base | **identica**: SHA-256 dei 30 file di `dist` uguali a quelli della build del commit di partenza, senza le modifiche di F4, anche dopo DC33 | elenchi `dist-base-off.sha`, `dist-f4b-off.sha` nella cartella di lavoro dell'esecutore |
| `-Task Build` (interruttore spento, rifatta alla fine) | verde; `dist` ancora identico alla base (anche dopo l'ultima modifica di DC33) | |
| `-Task Size` (BM_OUT) | verde: JS gzip 405 868 B, totale gzip 2 937 309 B, texture 48 700 568 B (96,8% del tetto), limiti e tetti rispettati; uguale alla base perché `dist` è identico | `bm-f4-size` |
| `-Task VerifyCareers` (esclusiva), parte col doppio | verde sul codice finale: 1366×768 447 prove, ridotto 427; 844×390 444, ridotto 427; 390×844 476, ridotto 454; 34 mosse per giro, picco di texture 24,17 MiB (nodo A), nessun ripiego. A 390 anche «Ricomincia la carriera» (rifiutata: nessun invio; accettata: giro nuovo dall'inizio, account intatto, bacheca giusta) | `bm-f4-verify3` (catture e `career-verify.json`) |
| `-Task VerifyCareers`, parte col server vero | verde, 13 prove: elenco dal server (solo la «prova»), apertura a revisione 1, «Gioca» al tavolo vero (revisione 7), ricaricamento a metà partita con ripresa dello stesso `gameId`, forfait letto dal server (revisione 8, `esito` `forfait`, la riga della scena), nessuna coda rapida, «Ritenta» (revisione 9), ricaricamento nella scena alla stessa revisione e stato, nessun `vinci`/`perdi` inviato, nessun errore di pagina | `bm-f4-verify3/server-*.jpg`, log del server indicato nel JSON |
| `-Task CareerBench` (esclusiva, contro il doppio) | verde: 12 giri, difetti visibili 0 (vuoti, lampeggi, salti, veli, bocche fuori battuta, cambio espressione); fotogrammi lunghi 60 in tutto, p95 17 ms salvo la bacheca orizzontale (34 ms a 1×, 50 ms a 4×); le quattro animazioni della bacheca viste in ogni giro | `bm-f4-bench/bench.md` |
| `-Task VerifyPublic`, interruttore spento | verde (modo normale) | `bm-f4-public` |
| `-Task VerifyModes`, interruttore spento, jar `local` con gli account di prova | verde: presenza, uscita dalla coda, partita 1v1 intera, viste private, «Nuova partita» ripete il modo, join rifiutato con partita riprendibile, forfait | `bm-f4-modes` |
| Mutazioni (7) | 7/7 rilevate: (1) `conflitto` senza riapertura; (2) stato con revisione vecchia mostrato; (3) `encounterStep` che ignora la partita in corso (la scena la darebbe per finita); (4) `leave` senza la guardia della partita di carriera; (5) `leave` senza `careerReturn` (partita ripresa non della carriera); DC33, chiesta dalla regia: (6) `restartAction` senza conferma, la prova unitaria di DC33 cade; (7) la bacheca che manda `newRun` senza passare da `restartAction`, cade `VerifyCareers` a 390 (entrambi i giri: «a refused «Ricomincia la carriera» sends nothing») | (1)–(6) prove unitarie che cadono; (7) `bm-f4-mut7.log`; script nella cartella di lavoro |
| `tools/career-ending.mjs` (da solo, prova in più) | **vinto** in 9 minuti e mezzo, col jar vero e il client a interruttore acceso: 22 partite (17 sconfitte e una vittoria nel nodo B, 3 sconfitte e una vittoria nel nodo D), ognuna con l'esito letto dal server e il ritorno alla scena; dopo la vittoria in D la scena mostra la scelta verso i finali. Una partita di 2 turni è segnata non valida («meno di 3 turni del giocatore»), le altre valide. Nessun `vinci`/`perdi` inviato, nessun errore di pagina. Due correzioni dello strumento prima del giro buono: aspettare il pannello di fine partita, e fermarsi con una cattura dopo 30 s senza controlli noti | `bm-f4-ending` |
| Sempre: `git diff --check`, `check-links.py`, `check-rules.py` | `git diff --check` pulito (e nessuno spazio in coda nei file nuovi); `check-links.py` 0 link rotti su 559 file; `check-rules.py` verde | |

**Rossi.** Nessuno nuovo. R27, R28, R36 non toccati (il server non cambia; `Test` del server e contesto completo non dovuti dalla
tabella). R37: non si è ripresentata, ogni `vite build` è uscito da solo.

**Non verificato.** La «prova» su un telefono vero (`Physical` con l'interruttore acceso: è G7 di CA-0g, dopo F4). L'avviso di
versione diversa e il tempo scaduto solo nelle prove unitarie, non nel browser. I finali dopo il nodo D col server vero: lo strumento
si ferma alla vittoria in D.

### Scelte prese

- `link`, `generation` e `attach` della `Session` non sono più `private`, per il blocco delle carriere in fondo al file; il codice
  emesso non cambia (la build spenta è identica).
- Il pacchetto della «prova» è due volte nel chunk delle carriere (circa 13 KB in più): come testo per l'impronta (`builtin.ts`) e come
  JSON in `careerPackages`, che resta perché il plugin di `vite.config.ts` valida i pacchetti importando `packages.ts`. Toglierlo vuol dire
  toccare `vite.config.ts`, fuori perimetro: lo lascio a F6 o alla regia.
- Il pannello di fine partita del tavolo resta com'è (DC32 (2)): «Nuova partita» e «Torna all’hub» riportano entrambi alla scena. La
  scena, smontata durante la partita, non riceve lo stato spinto: lo riprende riaprendo al ritorno.
- Tre script vecchi, non lanciati da `run.ps1`, usano ancora il flusso da ospite col salvataggio locale e con F4 non funzionano più:
  `tests/career-browser.mjs` (citato nel README del client, riga 85), `tests/career-touch-probe.mjs`, `tests/career-board-captures.mjs`.
  Li lascio come sono: quello che provavano lo coprono `VerifyCareers` e `CareerBench`. Toglierli o adattarli, e aggiornare il README e
  la riga di `VerifyCareers` nella tabella delle aree (ora vuole il jar), resta alla regia.

### Che cosa giudica il proprietario

Che la «prova» col server sia giocabile come prima: elenco, scena, «Gioca» che porta al tavolo vero, ritorno alla scena con l'esito
del server, ricaricamento. Il pulsante «Ricomincia la carriera» con la sua conferma (DC33). Un finale col server vero giocato da sé (lo strumento ha vinto
in D a caso, non ha giudicato niente), e G7 su un telefono vero.

### Domande

1. Va bene lasciare i tre script vecchi alla regia (toglierli o adattarli), insieme al README e alla riga della tabella delle aree?
   *Raccomando di toglierli in un blocco breve:* li sostituiscono `VerifyCareers` e `CareerBench`.
2. Il doppione del pacchetto nel chunk delle carriere (13 KB) si toglie in F6, toccando `vite.config.ts`? *Raccomando sì.*

## Revisione della regia sull'attuazione

4 dicembre 2026, sui commit `023e77f3` e `499f5db3` (base `4eb50666`), con `scripts/review-block.py`.

- **Perimetro:** 19 file del blocco, tutti dentro il §6 e DC32 (1). `session.ts` cambia fuori dal blocco finale solo per tre membri non
  più `private`: il codice emesso non cambia, e la build a interruttore spento è identica alla base file per file.
- **Prove cambiate:** solo quelle che DC32 e DC33 rendono necessarie: niente più «Vinci» e «Perdi», «Gioca», «Ricomincia la carriera»,
  segni della build. Nessun atteso numerico toccato.
- **Mutazioni:** 7 su 7 rilevate, comprese le due di DC33 chieste dalla regia.
- **Verifiche:** tutte quelle della tabella, una alla volta: `Test` 505 su 505, `VerifyCareers` col doppio e col server vero,
  `CareerBench`, `VerifyPublic` e `VerifyModes` a interruttore spento, `Size` uguale alla base. Lo strumento del finale ha vinto nel nodo D
  in 9 minuti e mezzo. R37 non si è ripresentata.
- **Domande dell'esecutore:**
  1. Togliere i tre script vecchi (`career-browser.mjs`, `career-touch-probe.mjs`, `career-board-captures.mjs`) e aggiornare il README del
     client: la regia raccomanda di farlo fare a questo esecutore prima della chiusura, perché è dentro `client-web/tests/**`. Con il
     README, una riga in più. La riga di `VerifyCareers` nella tabella delle aree (ora vuole il jar) la scrive la regia all'accettazione.
  2. Il doppione del pacchetto (13 KB) si toglie in F6: sì.
- **Parere della regia:** F4 è accettabile.

## Decisione del proprietario sull'attuazione

Il 4 dicembre 2026: «Accetto, andiamo avanti» ([DC34](../../ca-plan.md#decisioni)). **F4 accettata.** Prima di chiudere, questo esecutore toglie
`career-browser.mjs` e `career-board-captures.mjs` con la riga del README del client, e adatta `career-touch-probe.mjs` alla fonte del server,
perché la tabella delle aree la usa per la sonda del tocco. Il doppione del pacchetto si toglie in F6.

## Pulizia dopo DC34

4 dicembre 2026, durante una misura del server sulla macchina, quindi senza esecuzioni. Tolti `client-web/tests/career-browser.mjs` e
`client-web/tests/career-board-captures.mjs`; nel README del client la riga del primo rimanda a `VerifyCareers`, e il paragrafo delle
carriere, che descriveva ancora la fonte locale, dice quella del server. `client-web/tests/career-touch-probe.mjs` adattato alla fonte del
server come `career-verify.mjs`: doppio instradato in Playwright, accesso prima, la partita del nodo C della traccia giocata con «Gioca»
e l'esito spinto dal doppio. Il pulsante premuto nel nodo D è «Gioca» (prima «Vinci»): il pannello che lo sostituisce mostra «Torna al
tavolo» sotto il dito, quindi un secondo clic lì è il salto; dopo, il doppio spinge la vittoria e la scelta del nodo D deve essere sullo
schermo. Nei rapporti di G1 e G2 il collegamento a `career-browser.mjs` diventa testo con «tolto in CA-0f F4» (`check-links.py` li
dava rotti); in quello di G6 restano citazioni senza collegamento.

Verifiche fatte: `git diff --check` pulito, `node --check` sulla sonda, `check-links.py` 0 link rotti, nessun altro rimando ai due script
tolti. A misura finita, una alla volta con `java` e `node` fermi prima: la sonda
(`./client-web/run.ps1 -Task Serve -Careers`, poi `node client-web/tests/career-touch-probe.mjs`) è **verde, saltato col tocco 0/8 e col
clic 0/3**; in ognuna delle 11 pressioni un solo `pointerup` e un solo `click`, entrambi su «Gioca», poi la partita in corso e, dopo la
vittoria spinta, la scelta del nodo D (`%TEMP%/bm-career-touch/tocco-d-f4.json`, log `bm-f4-probe.log`). Anteprima fermata dopo.
`./client-web/run.ps1 -Task Test` verde, 505/505 (`bm-f4-test3.log`).
