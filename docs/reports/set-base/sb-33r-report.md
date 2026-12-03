# SB-33r — Rifiniture prima delle partite con gli amici

**Verifiche riprese dopo il commit F3 48e1ee4.** Giro mirato iniziale 13/13 verde; affinamenti emersi dalla revisione verificati con Test 480/480, sei mutazioni e nuove partite. Confronto 750 e matrice finale ancora da eseguire: il blocco non è chiuso. Tre interventi in commit separati: rifiuti `1cc16ea` (completati da `baf3d55`), pannello `0c8eb4d` (completato da `be9bb9a`), testi jump `513c0e9`. Nessun push.

## Stato e diagnosi

3 dicembre 2026, macchina **GESUCCA_PC_UFF**, base `f4057ba`. Avvio con `git fetch`, `git log`, `git status`: HEAD avanti di 7 commit su origin/main. All'avvio solo generati estranei non tracciati (tsbuildinfo e bozza PDF/manifest), mai aggiunti. Il proprietario ha riservato la macchina a SB-33r. La sandbox non avvia processi (`setup refresh had errors`): i comandi locali sono stati eseguiti fuori sandbox tramite controllo automatico.

Durante SB-33r sono comparse modifiche CA-0f F3 a regolamento, set, server e copie. Il proprietario ha disposto: **«Prosegui SB-33r, attendi stabilità per le verifiche»**. Quelle modifiche non sono state toccate o committate da SB-33r. Verifiche globali e matrice non avviate sugli ingressi in mutazione.

Censiti MoveCheckResult(false, …), IllegalMoveException e motivi di MoveCommandValidator in server/src/main. Nessun motivo dal significato oscuro da sottoporre al proprietario. Il pannello è stato corretto esclusivamente nel suo CSS: nessuna modifica a scene.ts o alla geometria del tavolo.

## Cosa cambia

- **Rifiuti:** modulo `refusals.ts`, 33 motivi esatti e due modelli col nome della carta, testo breve italiano con il prefisso esistente «Rifiutata:». Sconosciuto → `Mossa non accettata dal server`; originale solo in console, una volta. Anche la traccia «Messaggi ricevuti», consultabile nel menu, conserva il testo italiano. Server e stringhe inglesi immutati. Il test legge ricorsivamente i Java in server/src/main: un nuovo motivo sconosciuto o una nuova espressione non riconosciuta rende rosso il test; sono comprese le eccezioni inoltrate da e.getWhatHeDid().
- **Pannello:** una media query del solo `.outcome`, orizzontale e altezza ≤550 px. Pannello in basso sopra la mano conclusa; titolo 24 px, spazi compatti, pulsanti in griglia (tre colonne all'esito, quattro con «Resta a guardare»), tocco almeno 44 px. A 844×390 nessun blocco dei posti avversari coperto in duello, open e FFA. Nessuna modifica al desktop o al trattamento del ritratto.
- **Jump:** testo che non presume una disconnessione; vale per chi torna dopo turni persi e per chi osserva dopo l'eliminazione. Numeri e rinvio al dettaglio dell'ultimo turno conservati.

### Tutti i testi vecchi → nuovi di jump

1. `Risolti N turni fino al turno T: valori finali della vista. L’ultimo turno è in «Ultimo turno».` → `Risolti N turni fino al turno T: il tavolo è aggiornato. Vedi le mosse più recenti in «Ultimo turno».`
2. `Sono stati risolti N turni, fino a il turno T. I fatti qui sotto riguardano solo l’ultimo: variazioni, oggetti ed eliminazioni degli altri turni non sono disponibili.` → `Sono stati risolti N turni, fino a il turno T. Qui trovi solo l’ultimo turno. Il riepilogo dei turni precedenti non è disponibile.`

Il ramo crossed fuori da jump non cambia. L'incipit del secondo testo, compreso «fino a il turno», resta quello letterale protetto dal test e dal verificatore esistenti: nessun altro atteso è autorizzato a cambiare.

## Scelte prese e autorizzazione sugli attesi

Unica modifica a un atteso esistente: nel test «illegalMove leaves the choice correctable and rereads the view», `assert.match(m.message, /VIOLENCE/)` è diventato `assert.equal(m.message, 'Mossa non accettata dal server')`. Invariati input sconosciuto `Not enough VIOLENCE`, phase choose, ready true e conteggio 2 delle riletture. Aggiunto accanto il caso reale `cant be cast with current resources` → `Rifiutata: Non hai abbastanza risorse`.

**Fonte:** autorizzazione esplicita del proprietario in questa sessione: «Authorized, only this expectation […] Keep every other assertion of the test as it is […] No other expected value changes». L'autorizzazione ha risolto lo STOP iniziale sul vecchio atteso incompatibile col fallback richiesto ([prova iniziale](sb-33r/refusal-checks.json)). Nessun altro atteso, soglia o verificatore modificato.

Scelta visiva: il pannello copre parte della mano a partita conclusa, lasciando leggibili i posti avversari. A 375×812 resta l'avviso di ruotare il telefono: non si è aperto un intervento sul tavolo verticale.

## Verifiche eseguite

| Verifica | Esito e limite |
|---|---|
| `./client-web/run.ps1 -Task Test`, dopo i primi rifiuti | **477/477**, prima dell'ultimo test sulla traccia; log `%TEMP%/bm-sb33r-test-refusals.log` |
| `session.test.ts`, dopo la protezione della traccia | **55/55**, log `%TEMP%/bm-sb33r-session-unit.log` |
| `resolution.test.ts`, dopo i testi jump | **48/48**, nessun atteso modificato, log `%TEMP%/bm-sb33r-resolution-unit.log` |
| Mutazioni isolate | **5/5 rilevate**: motivo noto rimosso, originale esposto, console rimossa, modello troppo largo, traccia grezza. [Risultati](sb-33r/mutations.json), [script](sb-33r/mutations.mjs); nessuna mutazione al server |
| Build server iniziale, `-Task Server -Offline` | verde, jar ricostruito prima di F3; `%TEMP%/bm-sb33r-server-build.log` |
| Build client per le partite | verde, ultima su copia isolata; `%TEMP%/bm-sb33r-snapshot-build-final.log` |
| `check-rules.py` iniziale | verde su regolamento 2.4 e Set Base 1.0.5; da rifare dopo stabilizzazione F3 |
| `git diff --check` sui percorsi SB-33r | verde; quello globale vede anche PDF altrui in lavorazione, da riprendere dopo F3 |
| Coppie del pannello | duello/open/FFA, 844×390, 1366×768, 375×812 e 1920×1080: scena e testata identiche; pannello identico sopra 550 px. A 844 zero sovrapposizioni coi blocchi avversari, pulsanti ≥44 px e pannello entro lo schermo |

Budget fissato prima delle misure: un giro mirato per misura e base, una matrice finale completa coi limiti ordinari degli strumenti; rilanci soltanto per diagnosi/attribuzione. **Heap-probe non richiesta:** nessuna modifica a creazione o distruzione dei nodi Pixi.

## Partite e catture

[Evidenze, impronte, metriche e testi](sb-33r/games-final.json), [duello](sb-33r/panel-duel.json), [script partite](sb-33r/partite.mjs), [confronto pannello](sb-33r/panel-captures.mjs). Giocatore scritto attraverso UI di produzione in Edge e server vero con database temporaneo: **non una persona né un telefono**.

- **1v1, 844×390:** devAlice contro devBob, vittoria di devAlice, turno 11, entrambi all'esito. [Prima](sb-33r/screens/q1v1-before-844x390.jpg), [dopo](sb-33r/screens/q1v1-after-844x390.jpg).
- **FFA, 1366×768:** devAlice eliminata, vince Computer 4 al turno 13. Il server ha risolto gli ultimi tre turni prima della vista finale: nessun pannello intermedio di eliminazione è apparso al giocatore scritto. Testo jump catturato nel pannello e in «Ultimo turno». [Rifiuto reale](sb-33r/screens/refusal-italian-A-1366x768.jpg), [esito](sb-33r/screens/qffa-after-1366x768.jpg), [testo FFA](sb-33r/screens/qffa-report-A-1366x768.jpg).
- **Open, 1366×768:** mazzo creato nell'editor e salvato 20/2, partita persa contro il computer al turno 6; usata per le coppie del pannello. [Prima](sb-33r/screens/open-before-844x390.jpg), [dopo](sb-33r/screens/open-after-844x390.jpg).

Le 18 catture del pannello in `sb-33r/screens/` sono le coppie prima/dopo dei tre modi a 844×390, 1366×768 e 375×812. Il confronto usa la stessa partita e vista: «prima» disabilita soltanto la nuova media query, ripristinando il CSS del pannello della base f4057ba. A 1920×1080 le metriche restano nei JSON, le sei catture complete nelle cartelle TEMP indicate dalle evidenze. Circa **1,9 MB** di evidenze selezionate in git.

Le due partite finali girano su copia esportata di 513c0e9 aggiornata con session.ts di baf3d55 e il solo CSS finale; le quattro impronte dei sorgenti coincidono con il checkout finale. L'open precede il solo affinamento diagnostico della traccia. Node_modules copiati, nessun collegamento; preview propria su 4325, chiusa dopo le prove. La preview altrui preesistente su 4320 non è stata fermata.

### Difetti trovati e corretti durante le prove

1. Primo script delle catture: contava otto selettori CSS invece dei sette reali; sostituito con attivazione/disattivazione della sola media query. Log `%TEMP%/bm-sb33r-games-844.log`, successivo giro verde.
2. Preview isolata: 403 al login perché il solo --port non adegua l'origine del proxy; impostato BM_PORT=4325 prima delle partite riuscite. Log `%TEMP%/bm-sb33r-final-games-1366.log`.
3. Prima versione del pannello: in FFA copriva il bordo basso di due carte a 844×390; corretti soltanto tipografia, spazi e griglia del pannello. Log `%TEMP%/bm-sb33r-final-games-1366-v2.log`, prova corretta e giochi finali verdi. Nessun cambiamento alla scena necessario.

## Da riprendere dopo la stabilizzazione di F3

- Test, Build, Size finali del checkout; Size con BM_OUT fuori repo, senza toccare `docs/reports/client-c2/size.json`.
- Verify, VerifyFfa, VerifyResolution, VerifyLayout alle misure ordinarie; a 750×292 confronto con f4057ba, compresa VerifyAim richiesta dalla tabella delle aree.
- Matrice finale esclusiva `VerifyAll -Parallel 4 -Split 'resolution,ffa'`; ogni rosso attribuito al registro o corretto.
- Controlli globali di regole, link e diff e chiusura del rapporto.

Copie reali di confronto già predisposte in `%TEMP%/bm-sb33r-base-f4057ba` e `%TEMP%/bm-sb33r-head-513c0e9`; non sono worktree. Prima delle verifiche riallineare la copia HEAD al prodotto finale oppure usare il checkout stabilizzato e ricostruire il jar se F3 è entrato.

**Rossi e non verificato:** nessuna voce nuova aggiunta al registro: i difetti propri trovati sono corretti; verifiche globali non avviate, quindi nessun loro verde dichiarato. Il pannello intermedio di eliminazione con quattro pulsanti non è stato osservato nelle partite finali (i computer hanno concluso prima della vista successiva). Nessuna prova del proprietario su telefono, nessun giudizio umano sul ritmo.

## Ripresa delle verifiche — 3 dicembre 2026

F3 committato in `48e1ee4`: checkout tracciato pulito, nessun Java attivo; restano soltanto i generati estranei già esclusi. Il rapporto F3 dichiara lo STOP sul test server AccountToolTest e attende il suo turno: non è una certificazione server verde, non viene corretto da SB-33r. Il proprietario ha richiesto di riprendere le verifiche di SB-33r a macchina esclusiva: turno riservato da questa ripresa alla fine della matrice.

Ingressi verificati: HEAD `48e1ee4`, regolamento 2.5, Set Base 1.0.6. Budget: un giro mirato completo alle misure ordinarie, un giro a 750×292 sulla base f4057ba e uno su HEAD (inclusa resolution richiesta dal prompt e aim dalla tabella); una matrice finale completa Parallel 4 Split resolution,ffa. Rossi del pool rilanciati da soli soltanto per attribuzione, secondo il metodo; nessun rilancio per ottenere un verde. Ogni giro usa cartelle TEMP, Size con BM_OUT esterno. Base esportata, senza collegamenti; jar base ricostruito dal suo pom con gli strumenti offline già presenti.

### Verifiche mirate — in corso

Runner attivo sul checkout 48e1ee4: sessione locale 5829, log `%TEMP%/bm-sb33r-targeted-v2.log`, evidenze `%TEMP%/bm-verify-all-2026-12-03T17-08-46-746Z-cNqMuJ/evidence`. Jar ricostruito (97618d16cadb3199), Build verde, Test 478/478, Size verde; Verify verde a 1366×768, 844×390 e 1920×1080; VerifyFfa 1366×768 verde. VerifyResolution 1366×768 ancora in corso (caso infoDuel 34 controlli, zero perdite). Nessun'altra verifica o misura avviata insieme.

Primo avvio interrotto prima della build: PowerShell 5 lanciato da Node ereditava PSModulePath con moduli PowerShell 7 e non trovava Get-FileHash. Corretto soltanto PSModulePath del processo ai percorsi WindowsPowerShell; prova del comando verde, runner ripartito. Log iniziale `%TEMP%/bm-sb33r-targeted.log` e cartella `%TEMP%/bm-verify-all-2026-12-03T17-07-46-116Z-W59AKp`. Nessun file di strumento modificato.

### Diagnosi visiva durante il giro mirato

VerifyFfa 844×390 verde, ma la sua cattura `ffa-leave-outcome-844x390.jpg` mostra una sovrapposizione residua col bordo basso della carta avversaria quando si aggiunge una riga di abbandono. Correzione predisposta nel solo CSS del pannello: righe brevi affiancate e altezza massima 166 px con scorrimento per testi più lunghi. Da provare su build nuova **prima** di confronto 750 e matrice; nessuna modifica alla scena richiesta. Il giro mirato ancora attivo usa il dist iniziale: non viene presentato come certificazione del CSS corretto.

La guardia del nuovo test rifiuti viene inoltre ristretta ai soli tre siti Java di inoltro noti: una variabile `reason` in un nuovo produttore non viene più ignorata per il solo nome. Nessun atteso esistente cambiato. Test e mutazioni da rieseguire alla fine del runner corrente, poi matrice sullo stato committato.

### Rifiuti — nomi delle carte

Confermato che i due motivi con searchChoice trasportano un binding, non il nome stampato. Il traduttore accetta ora il risolutore del nome; la sessione usa catalogo e allegato già disponibili, mantenendo il valore originale se è già un nome. Aggiunti test per entrambi i modelli e per l'integrazione con il catalogo, più mutazione M6 (identificatore esposto al posto del nome). Test e mutazioni attendono la fine del runner attivo: nessuna verifica concorrente. Nessun testo server o atteso esistente cambiato.

### Chiusura del giro mirato iniziale

13/13 verdi: Build, Test 478/478, Size, Verify alle tre misure, Ffa e Resolution a entrambe, Layout alle tre. Totale 71 min 52 s; nessun rosso geometrico o di cadenza. Due avvisi di copertura: unpayableSeen=0 in Verify 1366 e 1920; rifiuto reale già osservato nelle partite e nella misura 844, da controllare anche in matrice. Il runner dichiara correttamente il riuso della preview preesistente.

La prima prova del nuovo test sui nomi falliva perché mandava il rifiuto senza una mossa in invio: Model.reject accetta solo lo stato sending. Corretto esclusivamente il setup del nuovo caso, inviando prima ciascuna mossa; attesi immutati. Test completo successivo e mutazioni eseguiti senza altri carichi (log `%TEMP%/bm-sb33r-corrections-test-v2.log`).


### Prova delle correzioni prima delle misure

Build corretta verde, Test **480/480**, mutazioni **6/6 rilevate**. Nuovo duello a 844×390: vittoria devAlice, turno 11. Nuova FFA a 1366×768 con abbandono di devBob: devAlice eliminata, vince Computer 3 al turno 16. Open col mazzo salvato: sconfitta al turno 6. Coppie prima/dopo rinnovate; zero blocchi avversari coperti a 844, pulsanti interamente dentro il pannello e almeno 44 px. La FFA di questa prova arriva all’eliminazione nell’ultimo turno, senza nota jump: il testo jump resta documentato dalle osservazioni precedenti e dalle prove reali di VerifyResolution. [Evidenze aggiornate](sb-33r/games-final.json), [pannello con abbandono](sb-33r/screens/qffa-leave-after-844x390.jpg).

Nel solo metadato aggiuntivo firstDeadView dell’open lo script mescolava le viste della FFA precedente: campo escluso dal record open (lo stato finale e le coppie del pannello sono corretti), filtro per gameId corretto nello script. Nessun dato di gioco cambiato.

Controlli globali ora verdi: git diff --check; check-rules.py su 2.5/1.0.6; check-links.py, 554 file e zero link rotti. [JSON del giro mirato iniziale](sb-33r/checks/targeted-initial/run-summary.json), completi e minificati nella stessa cartella, con percorso e impronte degli originali nell’index.json.

### Confronto 750 — base in corso

Copia esportata f4057ba: jar ricostruito offline dal suo pom (build 18,216 s, impronta breve bf9f41d16d307268), Build/Test **473/473**/Size verdi. Runner a un solo slot con split resolution,ffa; sessione 82233, log `%TEMP%/bm-sb33r-base-750.log`, dati `%TEMP%/bm-verify-all-2026-12-03T18-32-24-058Z-YA59Oh`. La copia esportata non ha .git: HEAD vuoto nel JSON originale è atteso e viene qualificato esplicitamente come f4057ba nel rapporto/indice. Anteprime isolate, nessun altro carico di verifica.

### Base 750 conclusa e diagnosi

Base f4057ba: **4/8 gruppi verdi**, Verify verde; Layout 47 problemi (R1), Aim un solo testo della mossa sul posto mirando un proprio oggetto (R25, indice 1), Ffa queue verde e sovrapposizioni note della misura minima nelle partite. Resolution: verdi report/reduced/interrupt/info/infoFfa/infoTouch; rossi quick/open per c4s (clear/toPile/toHand a zero perché a 750 manca L.played), ffa/jump/humans per d13 (primi piani sopra altri personaggi). Entrambe le firme sono già presenti sulla base, non sono nuove regressioni SB-33r. [Risultati completi](sb-33r/checks/base-750/run-summary.json), [diagnosi e impronte](sb-33r/checks/base-750/diagnosis.json).

Scene, geometria, BASE_750 e i quattro verificatori sono identici fra base e HEAD (impronte dei sorgenti normalizzati a LF nella diagnosi). I limiti Resolution 750 e le varianti Ffa dello split non hanno una riga di registro esatta: da registrare con i risultati HEAD; non si correggono entrando nella scena o nei verificatori protetti. Nessun rosso rimasto senza spiegazione prima di avviare il confronto HEAD. Il turno macchina è ancora esclusivo, nessun Java rimasto attivo.

### Ripresa dopo il giro base completato

Il proprietario ha chiesto «riprendi pls»: base terminata regolarmente in 41 min 06 s, nessun processo residuo né modifica estranea. Avviato HEAD ef49e36 con lo stesso comando, un solo slot: sessione 32418, log `%TEMP%/bm-sb33r-head-750.log`, dati `%TEMP%/bm-verify-all-2026-12-03T20-46-31-618Z-bA3xAJ`. Build/Test 480/480/Size verdi; prima parte resolution.ffa rossa per d13, identica firma geometrica già diagnosticata sulla base. Nessun rilancio della base.


## Confronto 750 concluso

Base f4057ba e HEAD ef49e36: **4/8 gruppi verdi su entrambi** (Build, Test, Size, Verify). Test 473/473 contro 480/480. Layout: totale 47 sulla base e 40 su HEAD perché la FFA HEAD termina prima; duello 6/6/6 su entrambi, FFA 11/11 nei turni comuni (la base ha anche T2 con 12). Nessun peggioramento dei conteggi protetti, nessun credito di miglioramento dal diverso numero di turni. Aim: un solo rosso di R25 su entrambi, proprio oggetto (indice 1 sulla base, 0 su HEAD). Ffa: queue verde su entrambi, partite rosse di geometria minima (R4 e varianti R33). Resolution: stessi sei casi verdi e cinque rossi su entrambi, medesime firme d13/c4s; totali per partita variabili con carte e turni, cause preesistenti registrate in R32. Nessun rosso rimasto non attribuito prima della matrice.

[Confronto numerico e firme](sb-33r/checks/comparison-750.json), [HEAD](sb-33r/checks/head-750/run-summary.json), [base](sb-33r/checks/base-750/run-summary.json). JSON finali minificati con impronte e percorsi degli originali nei rispettivi index.json. Verifiche serializzate dentro VerifyAll Parallel 1, parti resolution/ffa separate, aim e layout da sole dopo 15 s di quiete. Nessuna soglia, atteso o verificatore cambiato. Nuove sole righe R32 e R33 nel registro, non correggibili nel perimetro perché limiti della scena già sulla base.

**Prossimo:** matrice completa finale, macchina ancora riservata; un solo VerifyAll Parallel 4 Split resolution,ffa, jar ricostruito. Eventuali rossi del pool da provare da soli prima di attribuirli.
