# CA-0g, fase G7 — Chiusura

**In corso (4 dicembre 2026): diagnosi e correzioni fatte, verifiche esclusive in attesa del via della regia.** Nessuna build, Playwright,
`java` o `node` server lanciati finora: un altro esecutore (R27–R28) ha il turno esclusivo sulla macchina.

- **Nuovo accesso all'apertura della carriera ([DC35](../../ca-plan.md#decisioni) (1)):** spiegato. Non lo chiede il client: Safari ha
  **ricaricato la pagina** mentre era sulla carriera, e una pagina nuova non ha la sessione (la password non si conserva, come nel resto del
  client). Prove sotto. Nessuna correzione al percorso hub → carriera, che non passa mai dal modulo d'accesso; una sonda lo prova.
- **Pagina d'accesso scomposta in verticale:** corretta. La riga «Accedi per giocare la carriera.» stava **accanto** alla scheda nel fondo
  (un contenitore flessibile in riga), così la scheda si stringeva e scivolava a destra e la riga finiva scura sul legno. Ora la scheda è
  quella dell'accesso ordinario e la riga sta dentro, dopo il motto.
- **Trovato strada facendo:** sulla pagina della carriera, durante `connecting` la scheda veniva smontata e rimontata, quindi un accesso
  rifiutato svuotava i campi (nell'accesso ordinario restano). Corretto insieme.

Base: `main` locale a `56a4e4ca` (`origin/main` a `30e27618`, più i due commit della regia con DC35).

## Diagnosi

### (1) Il nuovo accesso

Stato: diagnosi chiusa con i log della prova del 4 dicembre (`%TEMP%\g7-server.log`, `%TEMP%\g7-physical2.log`).

Nel client il modulo d'accesso sulla pagina di una carriera compare solo con la sessione in fase `login` (`main.tsx`). Con l'hub aperto la
fase è `hub`; le vie verso `login` sono il rifiuto dell'accesso, `close` (profilo non arrivato) e «Esci», e tutte e tre portano
l'indirizzo su `#/accedi` o `#/`, cioè all'accesso ordinario, non a quello della carriera. Una caduta del collegamento porta a `lost` e
mostra «Linea caduta». Il collegamento della scheda Carriera è un `href="#/carriera/prova"` sullo stesso documento (nessun `<base>`, niente
`location.reload`/`assign` nel client). Quindi **il modulo della carriera con la sua riga, quello della cattura, compare solo su un
documento nuovo aperto all'indirizzo della carriera**, cioè dopo un ricaricamento.

Il log del server lo conferma:

| Ora | Server di gioco | Proxy di `vite preview` |
|---|---|---|
| 14:48:08 | devBob collegato (`wgeurxqo`) | |
| 14:48:44 | devBob scollegato, **chiusura pulita** | nessun errore |
| 14:49 | (cattura del telefono: accesso della carriera) | |
| 14:49:55 | devBob collegato di nuovo (`silmooer`): il nuovo accesso | |
| 14:51:09 | devBob scollegato | `ws proxy error: ECONNRESET` |
| 14:51:34 | devBob collegato (`ehp1yesz`) | |
| 14:51:40 | partita di carriera avviata (nodo B, passo 5) | |
| 14:54:22 | devBob scollegato | `ECONNRESET` |

Alle 14:48:44, 36 secondi dopo l'accesso, il WebSocket si chiude in modo pulito: è ciò che fa il browser quando scarica la pagina
(navigazione o ricaricamento), non un crollo della rete, che nel proxy dà `ECONNRESET` come alle 14:51:09. L'anteprima non si è riavviata
(`g7-physical2.log` va dalle 14:46 alle 14:54 con un solo codice). Il ricaricamento lo ha fatto Safari. Le cause possibili, che da qui
non si distinguono: il trascinamento verso il basso in cima alla pagina (in Safari ricarica), oppure Safari che ricarica la scheda tornando
da un'altra app (la barra mostra «◀ Claude», quindi Safari era stato aperto dall'app Claude). La seconda caduta, alle 14:51:09, è brusca e
seguita da un nuovo collegamento 25 secondi dopo: può essere «Rientra» dopo «Linea caduta» oppure un altro ricaricamento. Il proprietario
la ricontrolla nella prova (sotto).

Dopo un ricaricamento chiedere di nuovo l'accesso è il comportamento di tutto il client (anche l'hub lo fa): non cambia in G7.

Non riprodotto: Safari vero. **WebKit per Playwright non è installato** su questa macchina (nessuna cartella `ms-playwright`); la sonda lo
usa se c'è, altrimenti Edge con il tocco (domanda 1).

### (2) La pagina d'accesso in verticale

Stato: causa trovata nel codice, correzione fatta; catture prima e dopo nel turno esclusivo.

`main.tsx` disegnava `<div class="backdrop"><p class="small">Accedi per giocare la carriera.</p><Login/></div>`. `.backdrop` è un
contenitore flessibile in riga e centrato: a 390 px la riga prende una colonna a sinistra, la scheda (`min(420px, 92vw)`) si restringe e va
a destra, e il testo grigio piccolo resta sul legno scuro. È esattamente la [cattura del proprietario](ca-0g-g7/telefono-accesso-carriera.png).

## Cosa cambia

- `client-web/src/main.tsx`, solo nel ramo dietro `__BM_CAREERS__`: la pagina d'accesso della carriera è il fondo dell'accesso ordinario con
  la stessa scheda `Login`, senza nulla accanto; vale anche in `connecting`, così la scheda resta montata e conserva i campi. La riga arriva
  da un modulo caricato in modo pigro, come `screens.tsx`: con l'interruttore spento l'espressione vale `null` e sparisce dalla build.
- `client-web/src/career/login-note.tsx` (nuovo): mette la riga dentro la scheda con un portale. `Login` non cambia, così la build spenta
  resta identica. Finché il modulo non arriva, la pagina è l'accesso ordinario.
- `client-web/src/career/career.css`: la riga va dopo il motto (ordine del flex della scheda), in grassetto e col colore del testo.
- `client-web/tests/career-login-probe.mjs` (nuovo): la sonda di G7, descritta sotto.

Nessun atteso, soglia o limite cambiato. I pulsanti di fine partita di carriera ([DC35](../../ca-plan.md#decisioni) (2)) restano a F6.

### La sonda dell'accesso di G7

`node client-web/tests/career-login-probe.mjs` con un'anteprima accesa (`./client-web/run.ps1 -Task Serve -Careers`), contro il doppio del
server dentro Playwright. Usa WebKit se c'è, altrimenti Edge. Gira a 390×844 e 844×390, col tocco e densità 3. Controlla:

1. la scheda della carriera è larga e centrata come l'accesso ordinario, non ha nulla accanto e contiene la riga dopo il motto;
2. un accesso rifiutato sulla pagina della carriera conserva il nome scritto;
3. dall'hub, «Carriera» → «Dov'è Grappino?» apre la carriera sullo stesso documento (una sola navigazione, nessun modulo d'accesso dopo
   l'hub); dopo il passaggio in secondo piano e il ritorno, la carriera risponde ancora;
4. una caduta del collegamento sulla carriera mostra «Linea caduta» come sull'hub, e «Rientra» torna alla carriera senza scrivere nulla;
5. un ricaricamento della carriera (quello di Safari) chiede l'accesso sulla scheda della carriera, poi la carriera si apre.

Senza la prima correzione falliscono i controlli del punto 1, senza la seconda quello del punto 2: si provano nel turno esclusivo con due
mutazioni (sotto).

## Verifiche fatte

Stato: solo verifiche leggere, in attesa del via.

| Verifica | Esito |
|---|---|
| `node --check client-web/tests/career-login-probe.mjs` | verde |
| `git diff --check` | pulito |

## Verifiche esclusive (in attesa del via della regia)

1. Righe «Sempre» della tabella delle aree; `./client-web/run.ps1 -Task Test`.
2. Build a interruttore spento: `dist` della base (`main.tsx` di `56a4e4ca`) e di G7, confrontate file per file (percorsi, byte, SHA-256).
3. `-Task Build -Careers`, `-Task Serve -Careers`, la sonda di G7 (verde) con le catture «dopo»; poi due mutazioni, ognuna con la sua
   build: (a) la riga di nuovo accanto alla scheda: la sonda deve fallire al punto 1, e dà le catture «prima»; (b) la pagina della carriera
   di nuovo senza `connecting`: deve fallire al punto 2.
4. La sonda del tocco nel nodo D (`career-touch-probe.mjs`): 0/8 e 0/3.
5. `VerifyCareers` (doppio e jar vero; il jar si rifà prima).
6. Alla fine `-Task Build` standard in `dist`, anteprime ferme, porte libere.

Rossi noti attesi: R36, R37.

## Scelte prese

- La riga resta in un modulo pigro con portale invece di una proprietà di `Login`: aggiungere una proprietà cambierebbe il codice di
  `Login` anche a interruttore spento.
- Nessuna difesa contro il ricaricamento di Safari: conservare le credenziali per evitarlo cambierebbe una regola del client (la password
  non si salva) e non è di G7.

## Cosa riprova il proprietario sul telefono

Con `./client-web/run.ps1 -Task Physical` (build accesa) e il server `local`:

1. Hub → «Carriera» → «Dov'è Grappino?», **senza uscire da Safari e senza trascinare la pagina verso il basso**: la carriera si apre senza
   chiedere l'accesso.
2. Dalla bacheca, passare all'app Claude e tornare dopo un minuto: dire se si vede la carriera, «Linea caduta» o l'accesso.
3. Sulla bacheca, in cima, trascinare verso il basso: se Safari ricarica, compare l'accesso della carriera, ora composto (punto 4).
4. La pagina d'accesso della carriera in verticale e in orizzontale: scheda centrata come l'accesso normale, «Accedi per giocare la
   carriera.» dentro la scheda, sotto «Il tavolo in fondo al bar è libero.».
5. Sull'accesso della carriera, una password sbagliata: il nome resta scritto.

Se il punto 1 chiede ancora l'accesso, l'ora della prova basta per ritrovarlo nel log del server.

## Domande

1. WebKit per Playwright: installarlo (`npx playwright install webkit`, uno scaricamento da Internet) per far girare la sonda nel motore di Safari,
   oppure basta Edge col tocco più la prova sul telefono? Raccomando la prova sul telefono, che è la sola a riprodurre Safari davvero.
