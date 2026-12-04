# CA-0f F4 — Fonte del server: proposta

Data: 4 dicembre 2026. Passo con proposta ([DC31](../../ca-plan.md#decisioni)). **Esito: proposta consegnata, STOP** in attesa della
decisione del proprietario sulle domande 1–5. Nessun file di codice toccato.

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
