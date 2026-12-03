# SB-33r — Rifiniture prima delle partite con gli amici

**In corso, diagnosi (3 dicembre 2026).** Base `f4057ba`, macchina GESUCCA_PC_UFF; `git fetch` eseguito, HEAD avanti di 7 commit su origin/main. Macchina riservata dal proprietario a SB-33r. Solo generati estranei non tracciati all'avvio (tsbuildinfo e bozza PDF/manifest): esclusi da ogni commit.

La sandbox non avvia processi (`setup refresh had errors`); esecuzione locale fuori sandbox autorizzata dal controllo automatico. Preview preesistente su 4320, riutilizzata senza fermare processi altrui; 8080 libera.

## Diagnosi

Rifiuti: censimento di MoveCheckResult(false, …), IllegalMoveException e MoveCommandValidator in server/src/main. Nessun testo richiede una decisione sul significato. Il server resta immutato. Pannello: problema confinato al suo CSS; nessun intervento alla geometria della scena previsto.

## Modifica

In preparazione: traduzioni con guardia sul sorgente Java; pannello compatto negli schermi bassi; due testi della relazione jump.

## Verifiche

Non ancora eseguite. Budget prima delle misure: un giro mirato per misura e commit di base, una matrice finale completa (limiti ordinari degli strumenti); rilanci solo per diagnosi/attribuzione, mai per cercare un verde. Prove reali: due partite scritte tramite client di produzione e server su database temporaneo, non una persona o un telefono. Heap-probe non richiesta: scene.ts e dispose.ts esclusi dalle modifiche.

## STOP — atteso protetto incompatibile con il risultato richiesto

Il test esistente `client-web/tests/session.test.ts:126–134` invia il motivo sintetico sconosciuto `Not enough VIOLENCE` e alla riga 132 esige `/VIOLENCE/` nel testo al giocatore. Il fallback richiesto dal prompt produce invece correttamente `Mossa non accettata dal server`. Prova mirata: 0/1, unica asserzione fallita quella sul testo; i tre nuovi test del censimento/traduzione/fallback passano. [Evidenza](sb-33r/refusal-checks.json).

**Fermo per STOP 1–2:** il prompt protegge gli attesi. Nessun atteso modificato, nessun commit. Modulo e collegamento della sessione predisposti; pannello e resolution.ts non ancora toccati. Nessuna matrice o partita avviata. Questo rosso è attribuito alla variazione intenzionale richiesta, non è un difetto preesistente da aggiungere al registro.

**Autorizzazione necessaria:** cambiare soltanto l'asserzione `/VIOLENCE/` nel test di sessione in un confronto esatto con il fallback italiano. Restano invariati input sconosciuto, stato `choose`, mossa correggibile e conteggio della rilettura della vista. Poi completare SB-33r come da prompt.

## Scelte prese

Il proprietario ha autorizzato in questa sessione **solo** la sostituzione di `assert.match(m.message, /VIOLENCE/)` con il confronto esatto `Mossa non accettata dal server` nel test «illegalMove leaves the choice correctable and rereads the view». Le altre asserzioni (choose, ready true, conteggio 2 delle riletture) restano identiche. Aggiunto accanto il caso reale `cant be cast with current resources` → `Rifiutata: Non hai abbastanza risorse`. Fonte: «Authorized, only this expectation […] No other expected value changes». Lo STOP precedente è risolto da questa autorizzazione; nessun altro atteso o soglia cambia.

### Rifiuti — verifica della modifica

`Test`: **477/477**, inclusi censimento dei 35 motivi (33 esatti e 2 con nome carta), fallback e integrazione della sessione. Quattro mutazioni isolate del solo modulo nuovo: rimozione di un motivo noto, originale esposto, console rimossa, template troppo largo; **4/4 uccise** ([risultati](sb-33r/mutations.json), [script](sb-33r/mutations.mjs)). `check-rules.py` e `git diff --check` verdi. Originali sconosciuti solo in console; stringhe server inalterate.

### Pannello — modifica e prima prova

Unica modifica di prodotto: una media query del solo `.outcome` negli schermi orizzontali alti al massimo 550 px. Pannello compatto al centro in basso sopra la mano conclusa, tre pulsanti in una riga dove entrano, aree di tocco almeno 44 px. Nessun cambiamento a scene.ts o alla sua disposizione.

Duello reale in Edge a 844×390: vittoria di devAlice, turno 8. [Coppie e metriche](sb-33r/panel-duel.json); [prima](sb-33r/screens/q1v1-before-844x390.jpg), [dopo](sb-33r/screens/q1v1-after-844x390.jpg). A 844 il pannello passa da quattro blocchi avversari coperti a zero. Le catture prima/dopo usano la medesima partita e vista: per «prima» si disattiva esclusivamente la nuova media query, ripristinando il CSS del pannello della base f4057ba. Scena e testata identiche in ogni coppia; pannello intero identico a 1366×768 e 1920×1080. A 375×812 resta la richiesta di ruotare il telefono, che copre il tavolo come prima.

Primo giro delle catture fermato dallo script (contava otto selettori CSS invece dei sette reali), nessun difetto di prodotto: log `%TEMP%/bm-sb33r-games-844.log`. Corretto lo script usando l'attivazione della sola media query; giro successivo verde. Open, FFA e verifiche globali restano da completare.

Durante il lavoro sono comparse modifiche estranee CA-0f F3 al regolamento e un rapporto; non toccate. Le verifiche globali attendono stabilità degli ingressi condivisi.

### Testi della relazione jump — vecchio → nuovo

1. `Risolti N turni fino al turno T: valori finali della vista. L’ultimo turno è in «Ultimo turno».` → `Risolti N turni fino al turno T: il tavolo è aggiornato. Vedi le mosse più recenti in «Ultimo turno».`
2. `Sono stati risolti N turni, fino a il turno T. I fatti qui sotto riguardano solo l’ultimo: variazioni, oggetti ed eliminazioni degli altri turni non sono disponibili.` → `Sono stati risolti N turni, fino a il turno T. Qui trovi solo l’ultimo turno. Il riepilogo dei turni precedenti non è disponibile.`

Il messaggio non presume che il giocatore fosse scollegato: vale sia dopo una riconnessione sia per chi guarda la FFA dopo l'eliminazione. Dice che il tavolo è aggiornato e che il riepilogo riguarda solo l'ultimo turno. Restano invariati numero di turni e rinvio a «Ultimo turno». L'incipit del secondo testo (compreso «fino a il turno») resta quello letterale protetto dal test esistente: nessun altro atteso è autorizzato a cambiare. Il ramo `crossed` fuori da jump non cambia.

Il proprietario ha autorizzato a continuare SB-33r e ad attendere la stabilità di CA-0f F3 per le verifiche globali. Nessun file di quel blocco viene incluso nei commit SB-33r.

### Rifiuti — diagnostica consultabile

La traccia «Messaggi ricevuti» nel menu è leggibile dal giocatore: anche lì il canale illegalMove conserva adesso soltanto il testo italiano. L'originale sconosciuto va esclusivamente in console, una sola volta. Aggiunto un test della traccia, senza alterare altri attesi; `session.test.ts` **55/55**. Quinta mutazione: traccia riportata al corpo grezzo, rilevata dal nuovo test (M5). Le prime quattro mutazioni restano rilevate.

### Pannello — completamento delle prove di prodotto

La prima prova FFA lasciava il bordo basso di due carte avversarie sotto il pannello a 844×390 (log `%TEMP%/bm-sb33r-final-games-1366-v2.log`). Corretto **solo il pannello**: titolo 24 px, spazi ridotti, pulsanti in griglia (tre colonne all'esito, quattro con «Resta a guardare»). Non è servito cambiare la scena. La prova corretta è verde in duello, open e FFA; ogni blocco dei posti avversari è scoperto a 844×390, pulsanti almeno 44 px, pannello entro lo schermo. Scene e testata identiche nelle coppie; intero pannello identico a 1366×768 e 1920×1080; invariato l'avviso di rotazione a 375×812. Le 18 catture del pannello in `sb-33r/screens/` sono le coppie prima/dopo dei tre modi a 844×390, 1366×768 e 375×812. A 1920×1080 restano le metriche identiche nei JSON; le sei catture complete restano nelle cartelle TEMP indicate dalle evidenze, per contenere il peso in git.

## Partite sulla build nuova

[Evidenze, impronte e testi](sb-33r/games-final.json), script [partite.mjs](sb-33r/partite.mjs) e [confronto pannello](sb-33r/panel-captures.mjs). Due giochi tramite UI di produzione in Edge e server vero, database temporaneo; giocatore scritto, non persona/telefono:

- **1v1, 844×390:** devAlice contro devBob, vittoria di devAlice, turno 11, entrambi all'esito.
- **FFA, 1366×768:** umano e quattro computer; devAlice eliminata, vince Computer 4 al turno 13. Il server ha risolto gli ultimi tre turni prima della vista finale: nessun pannello intermedio di eliminazione è apparso al giocatore scritto. Il testo jump è stato catturato sia nel pannello sia in «Ultimo turno». [Rifiuto reale](sb-33r/screens/refusal-italian-A-1366x768.jpg), [esito](sb-33r/screens/qffa-after-1366x768.jpg), [testo FFA](sb-33r/screens/qffa-report-A-1366x768.jpg).
- **Open, 1366×768:** mazzo creato nell'editor e salvato 20/2, partita persa contro il computer al turno 6; usata per le coppie del pannello.

Le partite finali girano su copia esportata di 513c0e9, aggiornata con session.ts di baf3d55 e il solo CSS finale del pannello; le quattro impronte dei sorgenti coincidono con il checkout. Jar ricostruito prima delle modifiche F3. La copia e i suoi node_modules sono copie reali, nessun collegamento; preview propria su 4325. Primo accesso alla preview isolata rifiutato con 403 perché mancava BM_PORT=4325 (il solo --port non adegua l'origine del proxy): configurazione corretta prima di qualunque partita riuscita, log `%TEMP%/bm-sb33r-final-games-1366.log`.

## Ancora da eseguire

Test/Build/Size finali del checkout, Verify/VerifyFfa/VerifyResolution/VerifyLayout alle misure ordinarie; confronto a 750×292 (anche VerifyAim, tabella delle aree); matrice finale esclusiva `VerifyAll -Parallel 4 -Split 'resolution,ffa'`; controlli globali di regole, link e diff. **Attendono la stabilità di CA-0f F3**, come autorizzato dal proprietario. Copie di confronto già predisposte in `%TEMP%/bm-sb33r-base-f4057ba` e `%TEMP%/bm-sb33r-head-513c0e9`; non sono worktree. Il diff globale al momento vede anche i PDF altrui in lavorazione (spazi finali), non attribuibili a SB-33r. Nessuna voce aggiunta al registro: i difetti propri trovati fin qui sono stati corretti, non ci sono rossi nuovi irrisolti delle verifiche globali (non avviate).

48 test di risoluzione e 55 di sessione verdi sul testo/codice finale. Evidenze selezionate in git sotto 3 MB; le immagini a 1920 non sono necessarie alla consegna delle catture, restano disponibili in TEMP. La preview propria della copia isolata viene chiusa; quella preesistente su 4320 resta al suo proprietario.
