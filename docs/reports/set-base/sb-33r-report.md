# SB-33r — Rifiniture prima delle partite con gli amici

**Rifiniture implementate, consegna in STOP 3.** Tutte le verifiche richieste sono state eseguite: matrice completa **24/25 gruppi verdi**, due parti rosse di Resolution 1366×768 non attribuite dopo diagnosi isolata e confronto base (**R34/R35**). Confronto 750 concluso, limiti preesistenti registrati. Nessun push.

**Esito della regia:** accettato il 3 dicembre 2026 ([D241](../../set-base-decisioni.md#decisioni-del-proprietario)): lo STOP 3 si chiude senza altra diagnosi; R34 va fra i tempi sotto carico (famiglia di R7, R17, R31), R35 resta aperto e non attribuito; resta la prova del proprietario su un telefono vero.

## Stato e ingressi

3 dicembre 2026, macchina **GESUCCA_PC_UFF**, riservata esplicitamente dal proprietario. Base **f4057ba**; avvio con git fetch, log e status. Esclusi dai commit tsbuildinfo e bozza PDF/manifest già presenti. Durante il lavoro è entrato CA-0f F3: il proprietario ha autorizzato «Prosegui SB-33r, attendi stabilità per le verifiche» e poi la ripresa. F3 stabilizzato in **48e1ee4** prima delle verifiche globali: nessuna ulteriore modifica di altri attori durante le misure. Il suo STOP su AccountToolTest appartiene a F3: SB-33r non certifica tutti i test server.

Tre interventi in commit separati: rifiuti **1cc16ea**, pannello **0c8eb4d**, jump **513c0e9**; successivi affinamenti **baf3d55**, **be9bb9a**, **96a5258**, **ef49e36**. Matrice sullo stato committato **7c3b06e**, nessuna modifica di prodotto durante o dopo il giro. Regole, set, server, carriere, strumenti e verificatori non modificati da SB-33r.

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

Il pannello ha inoltre altezza massima 166 px: testi lunghi (più forfait e jump) scorrono al suo interno, così non invadono i posti avversari. I comandi oltre il bordo richiedono scorrimento. Nessun cambio alla scena o ai nodi Pixi.

## Test

Finale **480/480**; base 473/473. Nuova logica dei rifiuti: **6/6 mutazioni rilevate**, incluso il mancato uso del nome italiano della carta; nessuna mutazione al server. [Risultati](sb-33r/mutations.json), [script](sb-33r/mutations.mjs). Le sole correzioni a test nuovi hanno riguardato il loro setup.

## Build

Verde nella matrice finale. Jar ricostruito dal runner: **8616299a8421b71e**; dist **655f743a06e1f541**, uguale al giro HEAD 750. Un primo avvio precedente si era fermato prima della build per PSModulePath ereditato da PowerShell 7: corretto soltanto l’ambiente del processo ai percorsi WindowsPowerShell, nessuna modifica agli strumenti.

## Size

Verde, BM_OUT sempre in TEMP: `docs/reports/client-c2/size.json` immutato. JS gzip **405868 B**, totale gzip **2937309 B**, texture decodificate **48700568 B**; tutti limiti e ceiling rispettati. [Impronta finale](sb-33r/checks/matrix/size.json).

## Verify

Verde a **1366×768, 844×390, 1920×1080** nella matrice. Warning a 1920: unpayableSeen=0, senza cambiare attesi; il rifiuto reale per risorse insufficienti è stato provocato e catturato nelle partite dedicate.

## VerifyFfa

Verde a **1366×768 e 844×390**, tutte le sette parti split. A 750: queue verde su base e HEAD; geometria minima rossa come R4 e R33.

## VerifyResolution

Matrice: **844×390 interamente verde**; a **1366×768 nove parti verdi su undici**, rossi open/c32 e infoFfa/dettaglio agganciato. Diagnosi isolata **verde** per entrambe le parti, senza rilanciare la matrice. Giro mirato iniziale alle due misure interamente verde sul dist precedente agli ultimi affinamenti, quindi non presentato come certificazione del CSS finale. [Giro mirato](sb-33r/checks/targeted-initial/run-summary.json).

## VerifyLayout e VerifyAim

Matrice: Layout verde a **1366×768, 844×390, 1920×1080**; Aim verde a **1366×768 e 844×390**, eseguiti da soli dopo 15 s di quiete. Nessuna soglia cambiata.

## Confronto a 750×292

Un giro base f4057ba e un giro HEAD ef49e36, un solo slot, split resolution,ffa: **4/8 gruppi verdi su entrambi** (Build, Test, Size, Verify). Comando: VerifyAll -ReuseJar -Parallel 1 -Split 'resolution,ffa' -Measures 750x292 -Only 'test,build,size,verify,ffa,resolution,aim,layout'. Base esportata con copie vere di node_modules, nessun link o worktree; jar della base ricostruito offline dal suo pom, impronta **bf9f41d16d307268**.

Layout: 47 problemi base e 40 HEAD perché la FFA HEAD termina prima; duello 6/6/6 su entrambi, FFA 11/11 nei turni comuni (base anche T2 con 12). Nessun miglioramento attribuito al diverso numero di turni. BASE_750 invariato e verde, R1. Aim: un rosso R25 su entrambi (mossa sopra il posto mirando un proprio oggetto). Ffa: stessi tipi di sovrapposizioni minime, R4/R33, conteggi variabili con oggetti e turni. Resolution: sei parti verdi e cinque rosse su entrambi, stessi c4s (clear/toPile/toHand assenti, manca L.played) e d13 (primo piano su altri personaggi), R32. Correggerli richiederebbe la scena, fuori dal pannello SB-33r.

[Confronto numerico e firme](sb-33r/checks/comparison-750.json), [base](sb-33r/checks/base-750/run-summary.json), [HEAD](sb-33r/checks/head-750/run-summary.json). Impronte LF di scena, geometria e verificatori uguali nel [file di diagnosi](sb-33r/checks/base-750/diagnosis.json). Nessun rosso non attribuito prima di avviare la matrice.

## Matrice finale esclusiva

Comando esatto: `./client-web/run.ps1 -Task VerifyAll -Parallel 4 -Split 'resolution,ffa'`, senza Only, Measures o riusi. Macchina riservata, nessun altro Java o VerifyAll; porte del pool libere al preliminare. **Completa**, equivalentToConsolidation=true; **24/25 gruppi verdi**, durata **36 min 53 s**, pool 21 min 56 s, solo 14 min 16 s. Build, Test, Size, Verify, Modes, Lifecycle, Ffa, Decks, Public, Profile, Aim e Layout verdi alle loro misure ordinarie. Nessun conteggio rosso nascosto.

[JSON originale minificato](sb-33r/checks/matrix/run-summary.json), [indice e SHA degli originali](sb-33r/checks/matrix/index.json). Dati completi: `%TEMP%/bm-verify-all-2026-12-03T21-25-37-364Z-gkZvSh`; log `%TEMP%/bm-sb33r-matrix-final.log`. JSON finali conservati senza cambiare gli esiti.

## Diagnosi dei rossi finali

**R34**, open C3 furti T3: un solo c32, **9569 ms contro 9250**, scarto 319 ms (69 oltre la tolleranza 250). **R35**, infoFfa: due controlli T7/T16 col dettaglio Requisire al Volo per card-1/2/3, azione «rest on the (i) of the card sent»; nessun hit mancante, tre ispezioni aperte correttamente per controllo. Entrambi i record restano rossi: [open](sb-33r/checks/matrix/red-parts/resolution-1366x768.open.json), [infoFfa](sb-33r/checks/matrix/red-parts/resolution-1366x768.infoFfa.json).

Una sola prova **isolata HEAD**, stesso build/jar, BM_SCENARIOS=open,infoFfa e BM_VIEWPORT=1366x768: **verde**, 17 round infoFfa comprese due prove dell’azione coinvolta e 17 sequenze completate nei due mazzi open senza violazioni. [Record](sb-33r/checks/head-alone/resolution-1366x768.json), [provenienza](sb-33r/checks/head-alone/index.json); log `%TEMP%/bm-sb33r-resolution-alone-1366.log`.

Un solo confronto diagnostico con **client base f4057ba e stesso jar server 8616299a8421b71e** della matrice per isolare il client: runner della base, --reuse-jar --parallel=4 --split=resolution --measures=1366x768 --only=test,build,size,resolution. **4/4 gruppi e tutte le undici parti verdi**, durata effettiva 7 min 16 s. Non è una seconda matrice né un consolidamento. [Riepilogo](sb-33r/checks/base-resolution-pool/run-summary.json), [indice e qualificazione della copia esportata](sb-33r/checks/base-resolution-pool/index.json). Dati `%TEMP%/bm-verify-all-2026-12-03T22-12-59-027Z-X1txyw`; log `%TEMP%/bm-sb33r-base-resolution-pool.log`.

**Limite decisivo:** la FFA della base è finita dopo due round (31 sorvoli, 6 aperture), prima dell’azione coinvolta: il verde non prova la preesistenza di R35. R34 non riprodotto sulla base. [Scena, table.tsx, geometria e verificatore](sb-33r/checks/matrix/source-isolation.json) sono identici alla base e la media query è inattiva a 1366, ma ciò non dimostra la causa dei due episodi. Nessuna attribuzione forzata a R17/R31, nessun cambio a strumenti o soglie. Nuove sole righe **R34/R35 non attribuite** nel [registro](../rossi-noti.md), oltre a R32/R33 provate sulla base a 750.

Si applica lo **STOP 3** del [contratto](../../orchestrazione-lavoro.md#quattro-stop): «Un rosso nuovo resta non spiegato dopo la diagnosi che serve ad attribuirlo (confronto con il commit di base compreso)». Budget diagnostico concluso, nessun altro rilancio o lavoro dipendente. Per chiudere serve una diagnosi dedicata di timing e dettaglio carta; non una modifica al layout della scena nell’ambito SB-33r.

## Partite e pannello

Partite reali tramite UI di produzione Edge e server vero, database temporaneo; giocatore automatizzato, non una persona o un telefono. Nuovo **1v1 a 844×390**: A vince al turno 11. Nuova **FFA a 1366×768**: B abbandona, A eliminata e Computer 3 vince al turno 16; quattro rifiuti per risorse mostrati in italiano. Open con mazzo 20/2 salvato, sconfitta al turno 6. Le quattro impronte dei sorgenti coincidono col prodotto finale. [Record e metriche](sb-33r/games-final.json), [script](sb-33r/partite.mjs).

Coppie prima/dopo per **duello, open e FFA** a **844×390, 1366×768, 375×812**; anche metriche 1920×1080. Prima: solo la nuova media query disattivata, stessa partita e vista, CSS del pannello della base; dopo: riattivata. Scena e testata identiche; a desktop e ritratto anche pannello e controlli identici. A 844 nessun blocco avversario coperto, pulsanti dei tre casi misurati interamente visibili e almeno 44 px. Per contenuti più lunghi vale lo scorrimento, osservato nella matrice. [Metodo](sb-33r/panel-captures.mjs), [duello](sb-33r/panel-duel.json).

Catture scelte: [duello prima](sb-33r/screens/q1v1-before-844x390.jpg) / [dopo](sb-33r/screens/q1v1-after-844x390.jpg), [open prima](sb-33r/screens/open-before-844x390.jpg) / [dopo](sb-33r/screens/open-after-844x390.jpg), [FFA prima](sb-33r/screens/qffa-leave-before-844x390.jpg) / [dopo](sb-33r/screens/qffa-leave-after-844x390.jpg), [rifiuto](sb-33r/screens/refusal-italian-A-1366x768.jpg), [testo FFA jump corrente](sb-33r/screens/matrix-resolution-jump-dialog-1366x768.jpg), [esito lungo corrente](sb-33r/screens/matrix-resolution-jump-after-844x390.jpg). Le catture 1920 sono in TEMP, metriche nei record. Il metadato firstDeadView open era mescolato con la FFA precedente: escluso, filtro gameId corretto nello script; stato finale e coppie open corretti.

## Controlli Sempre, limiti e consegna

Controlli finali **verdi**: git diff --check, check-rules.py (regolamento 2.5/Set Base 1.0.6) e check-links.py (**554 file, zero link rotti**). [Record](sb-33r/checks/closure.json). Heap-probe non richiesta: creazione/distruzione Pixi invariata. Budget: un giro per confronto e misura, una sola matrice; ulteriori prove soltanto per diagnosi dei due rossi, non per ottenere un verde.

Non verificati: telefono vero e giudizio umano sul ritmo restano al proprietario (D240); nessun test completo server dichiarato verde. Nessun cambio di regola, verificatore, soglia o altro atteso. La consegna resta in STOP 3 per R34/R35. Nessun processo di verifica rimasto attivo, turno macchina SB-33r liberato dopo il confronto diagnostico; preview altrui preesistente non fermata. Al proprietario la revisione delle catture e la decisione sul seguito diagnostico, senza domande di prodotto aperte.
