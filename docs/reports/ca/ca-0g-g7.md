# CA-0g, fase G7 — Chiusura

**Seconda riprova chiesta (4 dicembre 2026).** La prima riprova del proprietario ([DC36](../../ca-plan.md#decisioni)) conferma la pagina
d'accesso. Ha però segnalato il tocco poco fluido sulla bacheca: ritardo fra il tocco di un nodo e il cartoncino, e alla chiusura. Causa
trovata e corretta in `career/**` ([sotto](#dc36-il-tocco-sulla-bacheca)), verifiche verdi; STOP per una riprova breve sul telefono.

Primo giro: il turno esclusivo l'ha dato la regia dopo la chiusura di R27–R28 (`68c3c029`, nessun `java` o `node` in corso).

- Build a interruttore spento **identica alla base** su 30 file; `Test` 505/505 con e senza carriere; `check-rules.py` verde.
- Sonda nuova dell'accesso: **G7 19/19 a 390×844 e a 844×390**; la base 10/18 e 11/18, con la [cattura del telefono](ca-0g-g7/telefono-accesso-carriera.png)
  riprodotta; ognuna delle due correzioni ha la sua mutazione rossa.
- Sonda del tocco nel nodo D 0/8 e 0/3; `VerifyCareers` verde (sei giri col doppio, server vero 13/13); `Size` uguale alla base.
- Tutto in Edge col tocco: WebKit per Playwright non è installato (domanda 1).

- **Nuovo accesso all'apertura della carriera ([DC35](../../ca-plan.md#decisioni) (1)):** spiegato. Non lo chiede il client: Safari ha
  **ricaricato la pagina** mentre era sulla carriera, e una pagina nuova non ha la sessione (la password non si conserva, come nel resto del
  client). Prove sotto. Nessuna correzione al percorso hub → carriera, che non passa mai dal modulo d'accesso; una sonda lo prova.
- **Pagina d'accesso scomposta in verticale:** corretta. La riga «Accedi per giocare la carriera.» stava **accanto** alla scheda nel fondo
  (un contenitore flessibile in riga), così la scheda si stringeva e scivolava a destra e la riga finiva scura sul legno. Ora la scheda è
  quella dell'accesso ordinario e la riga sta dentro, dopo il motto.
- **Trovato strada facendo:** sulla pagina della carriera, durante `connecting` la scheda veniva smontata e rimontata, quindi un accesso
  rifiutato svuotava i campi (nell'accesso ordinario restano). Ora la scheda è al primo posto del fondo, quindi resta montata, e la pagina
  resta quella della carriera, con la riga, anche durante «Mi siedo…».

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

Stato: causa trovata nel codice e riprodotta sulla base dalla sonda; correzione fatta; catture prima e dopo in «Verifiche fatte».

`main.tsx` disegnava `<div class="backdrop"><p class="small">Accedi per giocare la carriera.</p><Login/></div>`. `.backdrop` è un
contenitore flessibile in riga e centrato: a 390 px la riga prende una colonna a sinistra, la scheda (`min(420px, 92vw)`) si restringe e va
a destra, e il testo grigio piccolo resta sul legno scuro. È esattamente la [cattura del proprietario](ca-0g-g7/telefono-accesso-carriera.png).

## Cosa cambia

- `client-web/src/main.tsx`, solo nel ramo dietro `__BM_CAREERS__`: la pagina d'accesso della carriera è il fondo dell'accesso ordinario con
  la stessa scheda `Login`, senza nulla accanto; vale anche in `connecting`, così durante «Mi siedo…» la riga resta. La scheda, al primo posto del fondo, resta montata e conserva i campi. La riga arriva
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
2. un accesso rifiutato sulla pagina della carriera conserva il nome scritto, e durante «Mi siedo…» la riga resta nella scheda;
3. dall'hub, «Carriera» → «Dov'è Grappino?» apre la carriera sullo stesso documento (una sola navigazione, nessun modulo d'accesso dopo
   l'hub); dopo il passaggio in secondo piano e il ritorno, la carriera risponde ancora;
4. una caduta del collegamento sulla carriera mostra «Linea caduta» come sull'hub, e «Rientra» torna alla carriera senza scrivere nulla;
5. un ricaricamento della carriera (quello di Safari) chiede l'accesso sulla scheda della carriera, poi la carriera si apre.

Le due mutazioni del turno esclusivo (sotto) mostrano che ogni correzione ha un controllo che fallisce senza di essa.

## Verifiche fatte

Stato: tutte fatte una alla volta il 4 dicembre 2026, ogni processo avviato fermato alla fine. Evidenze complete in `%TEMP%m-g7-evidenze`
e `%TEMP%m-career-login`; nel repository solo le due catture affiancate.

| Verifica | Esito |
|---|---|
| `git diff --check`, `check-links.py` | puliti, 0 link rotti |
| `python scripts/check-rules.py` | verde |
| `./client-web/run.ps1 -Task Test` | verde, 505/505; anche con `BM_CAREERS=1` sulla build accesa, 505/505 |
| Build a interruttore spento, base contro G7 | **identica**: percorsi, byte e SHA-256 uguali su 30 file su 30 (`dist-base-off.sha`, `dist-g7-off.sha`). La base è `main.tsx` di `56a4e4ca` rimesso per la sola build e poi ripristinato |
| Build accesa | verde; rispetto alla base tre pezzi in più: `login-note` (0,55 kB), `jsx-runtime` (8,2 kB, staccato da `index`, che cala di 7,9 kB) e `rolldown-runtime` (0,7 kB) |
| Sonda dell'accesso su G7 (`career-login-probe.mjs`) | **verde**: 19/19 a 390×844 e 19/19 a 844×390 (Edge col tocco, densità 3) |
| Sonda sulla base (`main.tsx` di `56a4e4ca`) | rossa come atteso: 10/18 e 11/18. Riga fuori dalla scheda, scheda larga 245 px invece di 367 e centrata a 257 invece di 195 (390×844), nome svuotato dopo un rifiuto. Le prove 3 e 4 (hub → carriera, caduta) sono **verdi anche sulla base**: il percorso dall'hub non chiedeva l'accesso |
| Mutazione (a): la riga di nuovo accanto alla scheda | rossa sui controlli della composizione (punti 1 e 5), 11/18 e 12/18 |
| Mutazione (b): la pagina della carriera senza `connecting` | prima **non rilevata**: con la scheda al primo posto del fondo React la conserva anche nel ramo generico, quindi il nome resta grazie alla correzione (a). Il ramo `connecting` tiene la riga della carriera durante «Mi siedo…»: aggiunto alla sonda questo controllo (validazione ritardata di 1 s), la mutazione è rossa 18/19 in entrambe le viewport |
| Sonda del tocco nel nodo D (`career-touch-probe.mjs`) | verde: saltato col tocco 0/8, col clic 0/3 |
| `./scripts/build.ps1 -Task Server -Offline` (jar per `VerifyCareers`) | verde |
| `./client-web/run.ps1 -Task VerifyCareers` | **verde**: i sei giri col doppio (1366×768, 844×390, 390×844, ognuno anche ridotto: 34 mosse, 427–476 controlli, picco 19,8–24,2 MiB, nessun ripiego; a 390×844 anche il ricaricamento con nuovo accesso) e il server vero, 13 controlli (`verify-careers/career-verify.json`) |
| `-Task Build` standard alla fine | verde; `dist` di nuovo identica alla base su 30 file (`dist-final-off.sha`), lasciata nel checkout |
| `-Task Size` (`BM_OUT`) | verde, uguale alla base: JS gzip 405 868 B, totale gzip 2 937 309 B, texture 96,8% del tetto |

Catture prima e dopo, la base a sinistra o sopra: [390×844](ca-0g-g7/accesso-carriera-prima-dopo-390x844.jpg),
[844×390](ca-0g-g7/accesso-carriera-prima-dopo-844x390.jpg).

Il primo lancio di `VerifyCareers` è uscito con 1 subito dopo la build, senza girare: il `*>` di PowerShell trasforma in errore l'avviso di
vite su stderr. Rilanciato con il reindirizzamento fatto fuori da PowerShell; non è un rosso della verifica.

Rossi: nessuno nuovo. R36 e R37 non si sono presentati (le build sono uscite da sole entro il tempo massimo).

## DC36: il tocco sulla bacheca

Stato: diagnosi, correzione, sonda e verifiche fatte il 4 dicembre 2026 col via della regia; manca la riprova sul telefono. Il resto di
DC36 non chiede nulla a G7: (1) i pulsanti di fine partita sono di F6; (2) cambiare a mano l'indirizzo ricarica la pagina (nel log della
riprova la disconnessione arriva 7 secondi dopo l'accesso), quindi si rientra come in tutto il client.

**Causa.** Il cartoncino si apre col clic nativo del pulsante del nodo (nessuna attesa del doppio tocco: `touch-action: manipulation`,
nessun `setTimeout`, nessuna transizione sul cartoncino). Ogni apertura o chiusura cambia però lo stato di `CareerBoard`, e a ogni render:

- `layoutBoard` ricalcolava la disposizione e dava un oggetto `d` nuovo, anche con misure e stato uguali;
- con `d` nuovo lo strato vivo perdeva tutti i suoi `useMemo` (fili, angoli), fermava e rifaceva il ciclo dei fotogrammi e rimisurava
  la lettera sul testo SVG (`getStartPositionOfChar`, che forza il layout dell'SVG);
- il feltro (`StillArt`, centinaia di elementi SVG coi filtri) veniva rirenderizzato da React, perché riceveva `d`, `hidden` ed
  `extraTones` sempre nuovi.

Il lavoro finiva nello stesso compito del tocco, prima del primo fotogramma col cartoncino. Al telefono, dove l'SVG costa di più, è il
ritardo sentito. Restano lo stile e il layout che `showModal` impone, cioè l'inerzia della pagina e il testo del cartoncino in Caveat
Brush: sono del dialogo modale, che non si tocca (DC22 (2)).

**Correzione** (nessun cambiamento di ciò che la bacheca mostra né dei tempi):

- `board.tsx`: `d` memorizzato su bacheca, misure e spazi (`useMemo`);
- `board-live.tsx`: il feltro è `React.memo`; `hidden` ed `extraTones` sono memorizzati sui loro valori.

Provata e tolta: una regola di pausa più stretta in `board.css` al posto di `.career-board-live *`. In Edge non dà differenze misurabili,
quindi non c'è un controllo che fallisca senza di essa. La traccia ha mostrato che il tratto dell'evidenziatore non si ferma col
cartoncino aperto, perché la sua `animation` vince per specificità sulla pausa. Così fa anche il prototipo (`.risalto .tratto` non ha
pausa): resta così, e la sonda lo controlla.

**Sonda** `client-web/tests/career-board-tap-probe.mjs` (nuova). Gira in Edge a 390×844 e 844×390, col tocco, densità 3 e CPU 4×, contro
un'anteprima accesa e il doppio del server. Prima apre una volta ogni cartoncino senza misurare; poi fa 12 aperture e chiusure col tocco.
Per ogni tocco l'Event Timing dà il tempo fino al disegno (`duration`) e il lavoro dei gestori (`processing`: render e commit di React,
stile e layout forzati). Fallisce se la mediana dei gestori in apertura più quella in chiusura supera 50 ms. Fallisce anche se le pause
cambiano: a cartoncino aperto la mosca schiacciata è ferma e l'evidenziatore no, come prima di G7.

| Build (CPU 4×) | Gestori, apertura + chiusura (mediane) | Dal tocco al disegno, apertura / chiusura | Esito |
|---|---|---|---|
| Base (`4d48edae`) | 60,3 ms (390×844), 59,4 ms (844×390) | 120 / 128 ms, 128 / 128 ms | rossa |
| Mutazione A: `d` senza `useMemo` | 63,2 ms, 59,9 ms | 120 / 128 ms, 120 / 136 ms | rossa |
| Mutazione B: feltro senza `React.memo` | 55,1 ms, 45,7 ms | 112 / 112 ms, 104 / 120 ms | rossa (390×844) |
| G7, quattro giri | 34,5–45,7 ms, 35,0–35,6 ms | 88–104 / 104–128 ms, 88–96 / 104–120 ms | verde |

La traccia di un tocco a CPU 4× conferma la sonda: il lavoro del tocco d'apertura scende da 78 a 39 ms, quello di chiusura da 24 a 16.
Il tempo fino al disegno resta sopra i 90 ms in Edge, ma lì pesa soprattutto il compositore a densità 3 sulla scheda grafica del
portatile. La soglia la fissano quindi i gestori, cioè il lavoro che sul telefono cresce. Safari non si misura: WebKit non è installato e
il proprietario non l'ha chiesto. Resta al telefono il giudizio se apertura e chiusura ora sembrano immediate.

**Verifiche del secondo giro** (esclusive, una alla volta, su `408539d4`):

- sonda del tocco dei nodi verde nelle due viewport (tabella sopra); sonda dell'accesso 19/19 a 390×844 e 844×390; sonda del tocco nel
  nodo D 0/8 col tocco e 0/3 col clic;
- `VerifyCareers` verde: sei giri col doppio, server vero 13/13;
- `CareerBench` uscito 0 e **senza difetti visibili** in tutti i giri: scene, nodo D e bacheca a 1× e 4× nelle due viewport. Fotogrammi
  lunghi: scene 2, 7, 0, 7; nodo D 0, 1, 0, 1; bacheca 2, 1, 0, 0. Nelle due aperture vive della bacheca si vedono lettera caduta, note
  che si staccano, spillo in viaggio e nota strappata. Alla fine la `dist` è di nuovo quella standard, identica file per file a quella
  a interruttore spento;
- `Test` 505/505 con e senza carriere; `check-rules.py` verde; `git diff --check` pulito;
- build a interruttore spento **identica alla base** su 30 file (le modifiche stanno tutte dietro `__BM_CAREERS__`); `Size` uguale
  (JS gzip 405 868 byte, totale gzip 2 937 309, texture 96,8%).

## Scelte prese

- La riga resta in un modulo pigro con portale invece di una proprietà di `Login`: aggiungere una proprietà cambierebbe il codice di
  `Login` anche a interruttore spento.
- Nessuna difesa contro il ricaricamento di Safari: conservare le credenziali per evitarlo cambierebbe una regola del client (la password
  non si salva) e non è di G7.

## Cosa riprova il proprietario sul telefono

**Seconda riprova (DC36 (3)), breve.** Con `./client-web/run.ps1 -Task Physical` e il server `local`, sulla bacheca di «Dov'è Grappino?»:

1. toccare un nodo: il cartoncino compare subito, senza la pausa di prima;
2. «Chiudi»: sparisce subito;
3. ripetere su qualche nodo, in verticale e in orizzontale; la bacheca deve sembrare la stessa (fili, puntine, lettera, mosca).

Prima riprova (fatta, [DC36](../../ca-plan.md#decisioni)): con `./client-web/run.ps1 -Task Physical` (build accesa) e il server `local`:

1. Hub → «Carriera» → «Dov'è Grappino?», **senza uscire da Safari e senza trascinare la pagina verso il basso**: la carriera si apre senza
   chiedere l'accesso.
2. Dalla bacheca, passare all'app Claude e tornare dopo un minuto: dire se si vede la carriera, «Linea caduta» o l'accesso.
3. Sulla bacheca, in cima, trascinare verso il basso: se Safari ricarica, compare l'accesso della carriera, ora composto (punto 4).
4. La pagina d'accesso della carriera in verticale e in orizzontale: scheda centrata come l'accesso normale, «Accedi per giocare la
   carriera.» dentro la scheda, sotto «Il tavolo in fondo al bar è libero.».
5. Sull'accesso della carriera, una password sbagliata: il nome resta scritto.

Se il punto 1 chiede ancora l'accesso, l'ora della prova basta per ritrovarlo nel log del server.

## Domande

1. ~~WebKit per Playwright~~: chiusa, non si installa (la regia, 4 dicembre 2026: il proprietario non l'ha chiesto); vale la prova sul telefono.

## Decisione del proprietario

4 dicembre 2026, dopo la terza prova sul telefono: «È sempre lento, ma forse è un po' meglio. Lasciamo fare, lo sistemeremo quando poi faremo
l'app per iOS» ([DC37](../../ca-plan.md#decisioni)). **G7 accettata, CA-0g chiusa**, con il residuo del tocco in Safari rimandato all'app per iOS. Nessun push.
