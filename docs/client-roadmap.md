# Roadmap del client web animato

**30 novembre 2026 — versione 65. Le tappe C0–C5 sono tutte chiuse.** C5, ridotta, è stata chiusa dal proprietario il 30 novembre 2026 («Sì, chiudi C5»; [piano C5](client-c5-plan.md), D4). Il seguito è nella [roadmap del prodotto](product-roadmap.md). C4 è stata chiusa dal proprietario l'11 novembre 2026 («Approvo, chiudi C4»; [piano C4](client-c4-plan.md), [Fase B di C4-9](reports/client-c4/c4-9.md#fase-b-11-novembre-2026)). C3 è stata chiusa dal proprietario il 3 novembre 2026 dopo la prova su desktop e iPhone ([piano C3](client-c3-plan.md), [rapporto C3](reports/client-c3-report.md)). Stato corrente in sintesi nell'[indice della documentazione](README.md#stato-corrente);
esiti nei rapporti [C0](reports/client-c0-r2-report.md), [C1](reports/client-c1-report.md)
e [C2](reports/client-c2-report.md). Questa pagina tiene criteri e attività delle
tappe, osservazioni [O1–O14](#osservazioni-del-proprietario-dopo-c1) e
[O15–O18](#osservazioni-della-prova-umana-b-c2b-7), [O19–O23](#osservazioni-registrate-durante-c3),
[O24–O25 e O28–O32](#osservazioni-registrate-durante-c4), [O26–O27](#osservazioni-della-prova-di-c4-5a) e decisioni aperte; le revisioni
1–20 sono [archiviate](history/client-roadmap-revisions.md). Obiettivo: permettere a giocatori umani di
provare Botte Micidiali attraverso un client leggibile, rapido e piacevole,
con tavolo e carte animati. Le funzionalità finali saranno le stesse del
client debug; il web sarà la base riutilizzabile per eventuali client dedicati.

Il proprietario ha respinto la prima grafica e ha poi **approvato come
riferimento visivo [duello, FFA cinque e carta/ispezione R1](design/client-c0/r1/approval.md)**.
Sono identificati dall'inventario R1; gli asset precedenti restano esclusi.
La [revisione del tavolo del bar](design/client-c0/bar-table-revision.md) è
ora implementata in [una sola scena sintetica](../client-c0/revision/README.md),
con PixiJS/TypeScript per il tavolo e React/HTML per shell e dettagli.
Duello e FFA sono configurazioni della stessa scena, senza collegamento al server.

**C0 è chiusa** (27 ottobre 2026), con deroga sulla risposta al tocco e
landscape forzato: [esiti C0-R5](reports/client-c0-r5-procedure.md#esiti),
[rapporto ed evidenze](reports/client-c0-r2-report.md). **C1 è chiusa** in
[client-web](../client-web/README.md) (27 ottobre 2026) e **C2 è chiusa**
(29 ottobre 2026): dettagli nelle rispettive sezioni sotto.
`client-c0/revision` resta congelata come evidenza del gate C0.

La [checklist P01–P44](client-c0-parity.md) e il [contratto delle interazioni](design/client-c0/interaction-contract.md)
sono state le basi di C1–C2. Il [primo rapporto](reports/client-c0-report.md)
e il laboratorio Angular sono evidenze storiche della scena respinta.
Il [regolamento 1.11](game-rules.md) rimane la fonte normativa (1.8, C2b-4: nessun «/» nell'identificativo dei mazzi; 1.11, R01: le risorse che la scheda non indica partono da 0). Il rifacimento
non cambia regole né effetti; per decisione del proprietario su O14 il catalogo
ha due campi descrittivi (ruolo e guadagni, R07a, 1.7), a cui A1 e A3 del piano C3 aggiungono
tipo e importo nominale del danno (1.9 e 1.10), esposti dal server e copiati
nelle regole del debug. La base I22
resta [approvata e archiviata](roadmap.md); C0–C5 non riaprono gli incrementi storici differiti.

## Base effettiva e fonti

La ricognizione del 26 ottobre comprende [istruzioni](../AGENTS.md),
[contributi](../CONTRIBUTING.md), [preparazione precedente](history/client-roadmap-preparation.md),
[setup](setup.md), [decisioni](open-questions.md), [API](api.md),
[archivio](match-archive.md) e [report I22](reports/i22-report.md), confrontati
con i sorgenti correnti. I report attestano la base storica; non certificano
l'esperienza del futuro client animato.

Il client grafico collegato al gioco resta [client-debug](../client-debug/README.md):
Angular 11.2, TypeScript 4.1, RxJS 6, SockJS e STOMP, con Node 12 fissato dalla
[toolchain](../scripts/toolchain.json). Le route sono home, rules, hub e
sign-up: Phaser, route `/phaser` e relative dipendenze sono stati rimossi.
La [CLI](cli.md) è disponibile per scenari applicativi, senza interfaccia
grafica. Non esistono client dedicati desktop o mobile.

Il debug usa schede Material, carte in pannelli espandibili, menu per bersaglio
e scarto, messaggi e finestre di riepilogo con Continue e Log JSON. Il gioco è
utilizzabile, ma leggere finestre sequenziali interrompe il tavolo; effetti,
stati e decisioni sono presentati soprattutto come dati. Le fonti operative
sono [hub](../client-debug/src/app/user-hub/user-hub.component.html),
[partita](../client-debug/src/app/client-debug/debug-client.component.ts),
[carta in mano](../client-debug/src/app/client-debug/card-in-hand/card-in-hand.component.ts)
e [trasporto](../client-debug/src/app/service/websocket.service.ts).

L'identità visiva R1 è approvata come riferimento. **Gli asset storici sono esclusi dal
nuovo client**, su indicazione del proprietario: non costituiscono riferimenti
artistici né materiali da recuperare. Restano nei file della base; il nuovo
percorso usa risorse selezionate ex novo. I mockup R1 sono immagini nuove
generate con imagegen; i precedenti schizzi e asset non sono stati usati come input.

## Perimetro e parità funzionale

La prima partita completa è una consegna intermedia; la roadmap si completa
soltanto con la parità dell'intero client debug. Le schermate possono cambiare,
ma ogni operazione esistente deve avere un equivalente raggiungibile. I tool
diagnostici restano in una sezione secondaria, senza occupare il tavolo.

| Area | Funzionalità da mantenere e confini | Tappa di parità |
|---|---|---|
| Home e regole | Presentazione, navigazione, collegamenti informativi/contatto/sostegno esistenti, consultazione del regolamento vigente. Correggere la copia informativa obsoleta sui diritti secondo README/CONTRIBUTING. | C2 |
| Accesso e registrazione | Login, caricamento profilo, errori, sessione unica, logout; form registrazione, disponibilità username/email, codice e invio registrazione sui servizi esistenti. Il profilo locale ha email disabilitata: mantenere il percorso e l'errore di indisponibilità, senza promettere onboarding pubblico. | Login C1; restante C2 |
| Hub e presenza | Elenco utenti e attività, conteggio, ordinamento/paginazione equivalenti; ingresso, attesa, errori e uscita dalle code. | C2 |
| Modalità | Quick 1vCom, quick 1v1, quick FFA, open 1vCom con scelta del mazzo salvato; elenco FFA, aggiunta bot e avvio anticipato con almeno due iscritti. FFA parte a cinque; niente open PvP o lobby privata nuova. | Quick 1vCom C1; tutte C2 |
| Catalogo e mazzi | Consultazione carte/personaggi ed effetti, immagini sostitutive; elenco, creazione, modifica, annullamento, salvataggio/sovrascrittura e cancellazione mazzi; ricerca e gestione copie/slot già presenti. R02, senza nuovi vincoli 20+2, limiti copie o filtri di compatibilità bound. | C2 |
| Partita | Mano privata; personaggi, risorse, oggetti, stati, timer e immunità; bersaglio, scarto bound, proprietario/oggetto; invio, rifiuto, pending, risoluzione e fine turno. Distinguere personaggio, azione, oggetto, token ed equip. | C1; FFA C2 |
| Ciclo di vita | Clock, forfait, abbandono, disconnessione e rientro con lo stesso account, pending conservata, esiti e ritorno all'hub; ricevuta privata di draw al riavvio anche senza vista. | C2 |
| Diagnostica | Equivalenti di Log Card, Log State, Log Item, Log JSON e simulazione disconnessione; stessi dati consentiti, con accesso secondario esplicito. Riepiloghi mosse/fine turno consultabili senza finestre obbligatorie. | C1–C2 |
| Profilo e amministrazione | Lettura username/email/ruolo; per ADMIN conteggio log partite/client, elenco partite non concluse, download e cancellazione log con conferma. Conservare la separazione fra account di gioco e HTTP Basic amministrativo configurato; niente console amministrativa nuova. | C2 |
| Log client | Conservare segnalazione errori/ingestione esistenti e protezione delle credenziali nei log. I log legacy non coincidono con l'archivio eventi delle partite. | C2 |

Per riferimenti: [selezione modalità](../client-debug/src/app/connection/choose-game/choose-game.component.html),
[editor](../client-debug/src/app/user-hub/collection/edit-deck/edit-deck.component.html),
[registrazione](../client-debug/src/app/connection/sign-up/sign-up.component.ts),
[pannello admin](../client-debug/src/app/user-hub/admin-control-panel/admin-control-panel.component.ts).
La parità comprende anche questi percorsi condizionati dalla configurazione;
non richiede di rendere SMTP o account amministrativi disponibili per default.

Fuori perimetro: nuove modalità, pass umano, modifiche ai mazzi o alle carte,
bot diverso, Elo, economia, premi, recupero password, cronologia persistente,
replay utente, spettatori, hosting pubblico e sviluppo dei client dedicati.
L'export archivio esiste nel server/CLI ma non nella UI debug corrente:
riusarlo per le evidenze tecniche non implica aggiungere una nuova funzione UI.

## Contratti disponibili e lacune

Il server Spring rimane autorevole. Il proxy locale espone `/rest` e `/ws`
verso `/api/rest/v1` e `/api/ws/v1`; REST valida l'accesso, CONNECT STOMP usa
login/passcode e non un token REST. Il client deve continuare a consumare le
destinazioni private `/user/queue/...`, senza accedere alle mani avversarie o
all'ordine dei mazzi. Le sezioni storiche di API/architettura contengono
diagnosi superate: per esempio `dead`, `bindingName`, `turn`, autorizzazioni e
resume sono presenti nel codice corrente.

| Bisogno della UX | Capacità effettiva | Conseguenza per il piano |
|---|---|---|
| Tavolo e mano | `ClientGameView`: players, mano propria completa e conteggi altrui, personaggio, oggetti, risorse, stati, immunità e timer. | Sufficiente per il tavolo 2D e i dettagli carte, senza nuovo motore delle regole nel client. Mostrare anche valori negativi e oltre quelli iniziali. |
| Scelta e conferma | `/app/game/{gameId}/move` accetta nomi carta, player/target/game e `choices` con `DISCARD_ONE`/`TARGET_ITEM`. Notifica move testuale; rifiuto su `/user/queue/illegalMove`; richiesta privata view. | Separare selezione locale, invio in corso e accettazione. Pending propria o avanzamento turno confermano il risultato; il solo SEND non basta. Nessuna sostituzione della mossa accettata o ritrasmissione cieca dopo drop. |
| Animazioni del round | `resolvedMoves` ordinate, `moveReport` testuali, `timeBasedEffects`, vista finale. `/topic/game/{id}/update` segnala di rileggere la vista. | Si possono animare carta/autore/bersaglio e risultato complessivo verificato. Mancano eventi strutturati con tutti gli stati intermedi: niente calcolo locale degli effetti o parsing fragile delle frasi per inventarli. |
| Coerenza degli aggiornamenti | `turn` e `gameId` disponibili; nessuna revisione monotona della vista o ID univoco per ogni evento UI. Le viste dello stesso turno possono avere pending/clock diversi. | Applicare gli aggiornamenti dello stesso turno, evitare doppie animazioni del round, ignorare callback di vecchie connessioni. Se manca un round dopo reconnect, mostrare lo stato attuale senza ricostruirlo. Valutare revisioni/eventi solo se i casi reali ne dimostrano la necessità. |
| Carte e oggetti duplicati | Comandi identificati per nome, senza ID di istanza esposto; le copie esistono nei mazzi. | Chiavi locali per la sola resa grafica, senza cambiare il comando. Non promettere di selezionare una specifica copia identica distinguibile solo dal client; verificare il comportamento dei duplicati in C0. |
| Clock e ripresa | `moveDeadlines`, `reconnectDeadlines`, `pendingMove`, `forfeits`, `outcomeReason`; `/app/session/resume`, queue/leave/logout e ricevuta restart senza `view`. | Il clock server continua durante animazioni e drop. Epoch disponibili, ma nessun campione esplicito dell'ora server nella vista: countdown indicativo, nessun esito deciso localmente; valutare una misura dello scarto orario prima di promettere precisione. |
| Nessuna mossa valida | R03 dichiara il limite umano; il pass del bot non è un comando umano affidabile. | Spiegare l'assenza di azioni disponibili, conservare dati diagnostici e abbandono. Registrare il caso come limite di giocabilità: risolverlo con nuove regole richiederebbe un'attività distinta secondo R00. Non dichiarare garantita la conclusione di ogni configurazione possibile. |
| Account e admin | Form/API registrazione presenti, email locale disabilitata; log REST protetti da ADMIN HTTP Basic, distinto dal ruolo del profilo STOMP. | Parità del client e messaggi coerenti; prove positive solo con configurazioni di test dedicate. Nessun nuovo servizio account o bypass delle autorizzazioni. |

Fonti di codice: [controller](../server/src/main/java/com/gsc/bm/api/ws/GameController.java),
[validatore](../server/src/main/java/com/gsc/bm/api/ws/MoveCommandValidator.java),
[vista](../server/src/main/java/com/gsc/bm/service/view/model/client/ClientGameView.java),
[estrattore](../server/src/main/java/com/gsc/bm/service/view/ViewExtractorServiceImpl.java),
[sicurezza HTTP](../server/src/main/java/com/gsc/bm/conf/http/HttpSecurityConfig.java).
L'archivio completo è uno strumento di verifica a partita conclusa, non un
flusso animabile in tempo reale. Un eventuale contratto di eventi strutturati
resta rinviato: la prima esperienza deve funzionare con le API disponibili.

## Direzione visiva e interazioni

### Identità e scena richieste dal proprietario

**Un videogioco che rappresenta una partita a carte in un bar marcio.**
Tavolo sudicio con aloni di bicchieri, macchie, bruciature e mozziconi;
fumetto semplice, materiali e spessore leggibili. La griglia carbone/ambra
dei primi schizzi è respinta e non costituisce la base artistica da rifinire.
Direzione approvata: legno noce/tabacco, macchie brune, vetro verdastro, carta
avorio consumato, accenti bordeaux/petrolio; niente predominio giallo/nero.
Niente 3D, sfondi video o art completa delle 39 carte come prerequisiti.

Mano propria a ventaglio in primo piano, carte sovrapposte che si prendono,
si riordinano e si calano. Carta personaggio presso ogni postazione e
**carte oggetto scoperte fisicamente sul tavolo**, accanto al proprietario:
fronte, bordo e ombra, ispezione e bersaglio diretto, non scrittine sotto
un avatar. Equip/stati non diventano nuove carte oggetto se il modello non
li rappresenta tali. Sporcizia scenica non interattiva distinta dalle carte
giocabili, senza aggiungere oggetti/regole al catalogo.

Ogni avversario ha una **mano visibile di carte coperte**, in piccolo ventaglio
rivolto alla sua sede; numero uguale a `cardsInHand` della vista, anche zero.
In FFA si vedono tutte e quattro le mani avversarie. I dorsi non rivelano
fronti, identità o pending altrui: il server fornisce soltanto il conteggio.
Le carte giocate diventano scoperte quando la risoluzione pubblicata le identifica.

Gerarchia: scena e carte, bersagli e salute, clock, altre risorse/stati;
testo completo su ispezione, regole/riepilogo/diagnostica in accesso secondario.
Niente citazioni Rxx, JSON, testi di laboratorio o spiegazioni normative nel
normale tavolo. Il testo meccanico fedele resta consultabile, senza modificare
SQLite, regolamento o copia debug. HUD discreto; nessuna scheda dati permanente
come sostituto della carta. Il proprio personaggio è in basso, gli avversari
in sedi stabili, distinguendo morte e forfait. Il centro ospita calata e
risoluzione, senza nuove zone con significato regolamentare.

La carta mostra nome, tipo/sottotipo, costo e priorità prima del testo esteso.
Ingrandimento su focus/hover e apertura su tap, con testo leggibile senza
zoom del browser. Azioni base e bound persistenti hanno un segno diverso dalle
azioni da scartare; oggetti sul tavolo ed equipaggiamenti hanno aree distinte.
La barra salute accompagna sempre il valore numerico e non nasconde eccessi
o numeri negativi dietro un limite grafico.

### Spunti dai quattro riferimenti

I collegamenti rimandano ai materiali ufficiali. Le traduzioni in scelte UX
sono proposte per Botte Micidiali, senza importare le meccaniche dei riferimenti.

| Riferimento | Spunto da adattare | Applicazione proposta |
|---|---|---|
| [Magic The Gathering Arena](https://magic.wizards.com/en/mtgarena) | Tavolo riconoscibile, mano in primo piano e ispezione carta. | Zone stabili e collegamento visivo carta→bersaglio; nessuna pila o finestra di risposta nuova. |
| [Hearthstone](https://hearthstone.blizzard.com/en-us) | Materialità delle carte, gesto diretto e risposta immediata. | Sollevamento leggero, selezione netta, impatto breve e suono discreto; click/tap completo anche senza trascinamento. |
| [Gwent](https://www.playgwent.com/en/play-mobile) | Composizione ordinata e spazio per leggere carte e campo. | Ridurre decorazioni nelle aree informative; distribuire i partecipanti FFA senza introdurre righe tattiche. |
| [Yu-Gi-Oh! Master Duel](https://www.konami.com/yugioh/masterduel/us/en/) | Enfasi sugli eventi importanti e sequenza di risoluzione comprensibile. | Breve accento per annullamento, eliminazione ed esito; evitare filmati lunghi e conferme ripetitive. |

Questi giochi sono riferimenti visivi, non fonti di asset riutilizzabili.

### Gesto di gioco e feedback

1. Mano riordinabile: drag entro la mano per inserire la carta in un'altra
   posizione; alternativa da tastiera (Maiusc+frecce). Il pulsante
   «Riordina» con scambio click/tap è tolto su decisione del proprietario (O1):
   il riordino è solo locale e non è un'azione essenziale. Solo ordine grafico locale, nessuna API/ordine mazzo
   modificato; copie omonime senza ID d'istanza wire inventati.
2. Prendere la carta e calarla **direttamente sul bersaglio nel tavolo**:
   carta personaggio/postazione o carta oggetto. Evidenziare la categoria
   ammessa e il destinatario, senza promettere validazione locale definitiva.
   Alternativa equivalente: click/tap carta, poi click/tap bersaglio; tastiera
   completa. Nessun menu obbligatorio al posto degli oggetti visibili.
3. Rilascio valido: anteprima della calata e proposta di piccolo check/annulla
   vicino alla carta. Bound: scegliere prima del check una regolare dalla
   mano come scarto, con gesto distinto dal riordino. Drop invalido, Escape
   o pointercancel: ritorno in mano senza invio. Check: un solo SEND con
   gli stessi campi correnti, senza pagare o consumare ottimisticamente.
4. Mostrare invio in corso, mossa ricevuta o rifiuto recuperabile con feedback
   breve nella scena. Calare non significa colpire subito: scelta simultanea
   e risoluzione restano quelle server. Dopo accettazione niente ripensamento.
   Nell'attesa si possono ispezionare dati già visibili; le mosse altrui
   restano nascoste.
5. Presentare la risoluzione nell'ordine server: costi prima degli effetti,
   poi mosse, scarto/pesca quando osservabili, effetti periodici ed esito.
   Con i dati attuali usare transizioni aggregate per le variazioni non
   attribuibili con certezza, mantenendo il report leggibile a richiesta.

Durate iniziali proposte: 100–150 ms per selezione, 200–350 ms per spostamento
carta o impatto; sequenza totale normalmente entro 2 s, portata **fino a 10 s** dal
proprietario per C3 (D10 del [piano C3](client-c3-plan.md): 5 s alla conferma, 10 s dalla revisione di C3-2). Il nuovo turno è
utilizzabile appena la vista autorevole arriva: animazioni interrompibili,
accelerate o saltate se ostacolano l'input, con riepilogo consultabile. Nessun
Continue obbligatorio tra turni e nessuna pausa del clock multiplayer. Con
movimento ridotto mantenere evidenziazioni e testo, eliminando scosse e voli.
Le mosse già inviate possono risolversi anche dopo la morte dell'autore;
l'animazione non deve fermare il round alla prima eliminazione.

Nuove viste, resize/orientamento, background e interruzione del puntatore
devono cancellare anche un drag in corso senza generare comandi. Sul minimo
landscape, mano/bersagli/conferma raggiungibili nella scena senza scorrere
pannelli; dettaglio testo apribile e richiudibile. La precedente proposta
di pagina lunga con scroll non è approvata. [Dettagli e casi](design/client-c0/bar-table-revision.md).

## Stack proporzionato e riuso futuro

### Decisione C0-R1, rivalutata dopo la nuova direzione artistica

**Implementazione corrente: PixiJS 8.22.0 + TypeScript 5.9.3 per tutto il
tavolo; React/ReactDOM 19.3.1 con HTML/CSS per shell e ispezione; Vite 8.3.5.**
Node 24.13.0 e npm 11.6.2 isolati, dipendenze e integrità fissate nel lock.
La build supera peso e misure sul PC; confermata alla chiusura di C0, con
deroga del proprietario sulla risposta al tocco su iPhone. [Confronto, fonti primarie e confini](design/client-c0/r1/technology.md).
Il confronto è stato riaperto su richiesta del proprietario in C0-R1: la precedente
raccomandazione Angular/DOM con Pixi limitato agli effetti è superata.

La scena richiesta usa carte ruotate, ombre, sovrapposizione, ventagli di
dorsi e bersagli sullo stesso tavolo. Si preferisce un solo spazio di coordinate
e una gerarchia grafica per questi elementi. Non servono fisica o simulazione
locale. La qualità artistica viene da composizione e asset: cambiare libreria
non produce automaticamente un bar convincente.

| Alternativa | Decisione e compromesso |
|---|---|
| Angular + DOM/CSS/SVG | Capace di questa grafica e valido per form e parità. Il precedente layout non è un limite del framework. Resta alternativa di riserva se canvas/peso/accessibilità non reggono; il vecchio tavolo non è la base artistica da conservare. |
| React + DOM/CSS/SVG | Stesse capacità grafiche di base. Il solo cambio di framework non risolve mano e tavolo; non è la scelta per la scena. |
| PixiJS + shell HTML | Implementata in C0: tavolo, carte, bersagli e animazioni nel renderer 2D; testo esteso e controlli applicativi HTML. Coordinate e livelli comuni, ma texture, GPU e accessibilità richiedono lavoro esplicito. |
| Phaser + shell HTML | Alternativa capace di scene, input e tween. Non scelto per questa singola scena senza simulazione locale: i servizi aggiuntivi non sono un requisito. Nessun vantaggio di peso o prestazioni dichiarato senza confronto. |

React è una scelta della shell, non del rendering: integrazione imperativa
del tavolo e componenti HTML per il resto. Angular potrebbe ospitare lo stesso
renderer; React comporta un porting dei flussi esistenti, da verificare nella
parità P01–P44. Nessuna promessa di bundle minore o porting gratuito.

### Composizione e vincoli

| Parte | Scelta proposta |
|---|---|
| Tavolo | PixiJS possiede carte, personaggi, oggetti, ventagli, ordine di disegno e movimento. Un controller dei gesti per drag, riordino, mira e scarto; tastiera e click/tap chiamano gli stessi intenti. |
| Shell e testo | React/HTML per account, hub, catalogo, editor, menu e dettagli. Testo reale selezionabile, focus e controlli semantici; niente pannelli applicativi permanenti al posto del tavolo. |
| Accessibilità | Overlay semantico esplicito, focus visibile, ordine prevedibile, alternativa completa al drag e movimento ridotto. Il supporto Pixi opt-in non equivale a una verifica già passata. |
| Stato e rete | DTO/adattatori TypeScript indipendenti dal renderer; stato autorevole, selezione e animazione separati. STOMP/SockJS e destinazioni private invariati; niente secondo motore delle regole, effetti predittivi o reinvio automatico. |
| Risorse | Illustrazione, cornice, dorso e testo separati nella scena corrente; PNG R1 solo per revisione. Caricamento mirato, texture ottimizzate, nomi/numeri dal catalogo/vista. |
| Versioni e build | Versioni puntuali e lock in client-c0/revision; runtime Node isolato condiviso con la prima prova, dipendenze separate. R1 resta una consegna statica storica. |
| Continuità | Server, SQLite, debug e laboratorio Angular storico intatti. La toolchain già compilata (Angular 21.2, TS 5.9, Node 24) documenta solo la prima prova, non la proposta nuova. |

Le misure Angular precedenti validano solo la scena storica. Le nuove
[evidenze R2–R5](reports/client-c0-r2-report.md) riguardano la build Pixi/React,
con soglie invariate e tutte le risorse di produzione incluse nel peso.
Il cambio è motivato dalla costruzione della scena, senza attribuire il
rifiuto artistico a un fallimento prestazionale di Angular.

Sono verificati automaticamente perdita/ripristino del contesto grafico,
teardown, resize, zoom emulato, carte sovrapposte, interruzione del drag e focus. Se la scena non supera
le soglie dopo una semplificazione mirata, confrontare lo stesso contenuto
in DOM/SVG; non alzare i budget per giustificare la scelta. Nessun confronto
aggiuntivo è stato necessario: sul telefono la fluidità passa e la soglia input
è accettata con deroga dal proprietario, senza confronto DOM/SVG.

Il riuso futuro riguarda contratti, stato, asset e comportamenti. Un contenitore
desktop/mobile rimane futuro, senza app native, PWA, service worker, fisica,
3D o pipeline di shader aggiunti ora. La scelta React non implica riuso diretto
in React Native. Il perimetro rimane un unico client web a parità del debug.

## Asset iniziali e condizioni di utilizzo

Fonti consultate il 26 ottobre 2026. La prima prova ha prodotto SVG/CSS
e screenshot storici. **C0-R1 aggiunge tre mockup PNG illustrati**, generati
ex novo con imagegen integrato, senza asset precedenti o immagini esterne
come input. [Inventario R1 e prompt](design/client-c0/r1/README.md). Le PNG
sono elaborati di revisione. La scena usa due nuove texture WebP derivate
dal riferimento approvato, con testo e cornici disegnati separatamente:
[provenienza](design/client-c0/r2-assets/README.md). Preferire poche risorse locali, senza dipendenze
da CDN durante la partita; mai importare un intero set quando bastano pochi
SVG. Il primo set non richiedeva illustrazioni individuali delle 39 carte;
ora sono previste in forma provvisoria in C2 (O9).

| Fonte | Uso proposto | Condizioni da conservare |
|---|---|---|
| SVG/CSS originali semplici | Cornici, dorso, tavolo, sagome personaggio e segni d'impatto; testo e pittogramma distinguono le carte senza art dedicata. | Materiali nuovi del progetto secondo i diritti concordati; nessuna nuova licenza open source implicita. |
| [Game-icons.net](https://game-icons.net/about.html) | Piccola famiglia coerente di simboli per azioni, risorse, bottiglie, danni e stati; fonte principale dei pittogrammi di gioco. | CC BY 3.0: attribuire l'autore di ciascuna icona, collegare fonte e licenza, indicare adattamenti. Verificare la pagina del singolo file prima dell'inclusione. |
| [Kenney UI Pack](https://kenney.nl/assets/ui-pack) | Pochi elementi neutri o riferimenti per controlli secondari, solo se coerenti con il tavolo vettoriale. | Pack dichiarato CC0: uso e adattamento anche commerciale, attribuzione non obbligatoria; conservare comunque provenienza e licenza. Non è necessario usare il pack completo. |
| [Lucide](https://lucide.dev/license) | Alternativa per sole icone di navigazione e strumenti, evitando di mescolarle casualmente ai simboli di gioco. | ISC: conservare copyright e avviso di licenza; verificare le note dei file distribuiti. |
| [Play nel repository Google Fonts](https://github.com/google/fonts/tree/main/ofl/play) e [licenza](https://raw.githubusercontent.com/google/fonts/main/ofl/play/OFL.txt) | Un solo font iniziale per UI e carte, numeri ben leggibili; font di sistema come fallback. Scelta ex novo, indipendente dagli asset precedenti. | SIL OFL 1.1: distribuire copyright e licenza, non vendere il font da solo; rispettare i nomi riservati in caso di modifica. |
| [Kenney Interface Sounds](https://kenney.nl/assets/interface-sounds) | Facoltativamente pochi suoni per selezione, invio ed esito in C4, con volume/mute. | Pack CC0; nessuna attribuzione obbligatoria. Non subordinare il feedback alla disponibilità dell'audio. |

All'inclusione registrare file, autore, URL originale, versione/data, licenza,
eventuali modifiche e destinazione in un inventario asset con testi di licenza
e crediti consultabili. I permessi dei fornitori riguardano le loro risorse,
non cambiano «tutti i diritti riservati» del progetto. Nessuna art, musica,
cornice o marchio estratto dai quattro giochi di riferimento.

## Tappe ordinate per dipendenze

Ordine: **C0 → C1 → C2 → C3 → C4 → C5**. Si anticipano gioco completo e
parità; la finitura costosa arriva dopo. L'aspetto da partita a carte e i gesti
fondamentali devono però esserci già in C0/C1, non essere rinviati alla finitura.
C0 ha prodotto una prima prova tecnica, respinta nella direzione visiva, poi
i passaggi di revisione R1–R5 che hanno chiuso la tappa. C1–C5 restano future.
Nessuna stima di calendario finché non sono noti disponibilità e dispositivi;
la priorità è chiudere un risultato osservabile per tappa.

### C0 Definire i contratti e verificare la tecnologia

**Risultato richiesto:** parità tracciata, tavolo da bar riconoscibile,
mano e calata convincenti, tecnologia motivata su una prova rappresentativa.
Le sole prestazioni non chiudono C0.

**Stato al 27 ottobre:** [rapporto e verifiche](reports/client-c0-r2-report.md),
[scena ripetibile](../client-c0/revision/README.md),
[catture della build](design/client-c0/r2-screenshots/README.md).
Una sola scena con snapshot sintetici conformi ai DTO: FFA cinque, sei
azioni proprie, quattro ventagli coperti, nove carte oggetto alle capacità
1/3/1/3/1, stati/immunità/timer e testo reale anche lungo. Nessun account,
trasporto di gioco o risolutore locale. Il check produce un'anteprima comando;
il laboratorio inietta viste fissate indipendenti dalla scelta.

| Passaggio | Esito corrente | Evidenza e limite |
|---|---|---|
| C0-R1 Scena e carte | **Approvata** come riferimento visivo | [Duello, FFA cinque e carta](design/client-c0/r1/approval.md), identificati dall'inventario R1. Non approva automaticamente i gesti successivi. |
| C0-R2 Mano interattiva | Implementata e verificata automaticamente | Ventaglio, dettagli HTML, drag, scambio click/tap, frecce/Invio/Escape; copie conservate e conteggi 0/1/6/4. Privacy limitata ai dati DTO sintetici. |
| C0-R3 Calata e oggetti | Implementata e verificata automaticamente | Personaggio/oggetto, proprietario, SELF, scarto bound, check unico, zero comandi su riordino o annullamento. Touch emulato; mira sul telefono confermata nella revisione R5. |
| C0-R4 Interruzioni e stato | Implementata e verificata automaticamente | Pending/rifiuto/drop/ripresa, viste dello stesso turno, callback vecchie, resize/zoom/orientamento, movimento ridotto, focus, clock e contesto WebGL. Alcuni segnali background sono sintetizzati e dichiarati. |
| C0-R5 Misure e accettazione | **Chiusa con deroga** | Produzione desktop e touch emulato 60+ s, peso entro budget. iPhone 16 Pro: frame PASS, input 116 ms accettato dal proprietario; revisione umana sì con riserve; landscape forzato. |

La prima prova Angular e le sue misure restano storiche. Il rifacimento
R1–R5 è registrato separatamente, fra 26 e 27 ottobre con due sospensioni
per limite d'uso ([punto di ripresa archiviato](history/client-c0-resume.md));
non è disponibile una misura affidabile delle ore attive.
Non estendere questa prova a un client completo o all'art delle 39 carte.

| Criterio | Soglia mantenuta e verifica |
|---|---|
| Scena e leggibilità | Atmosfera R1 approvata; sei carte proprie, quattro mani coperte e oggetti come carte. Testo completo su richiesta, alternativa a drag/hover, nessuno scroll di pannelli per giocare in landscape. Controlli principali almeno 44 CSS px; geometria e dettaglio ≥15 px verificati automaticamente. Lettura e mira sul minimo reale 750×292 confermate nella revisione R5, con riserve sui dettagli grafici. |
| Fluidità | Cattura di almeno 60 s sulla stessa FFA: obiettivo 60 fps, almeno 95% degli intervalli ≤20 ms desktop e ≤33 ms touch campione. Input→feedback software ≤100 ms. PC Windows/Edge ed emulazione PASS; iPhone 16 Pro: frame PASS, input 116 ms accettato con deroga. |
| Peso | Fissato in C0: 500 KiB gzip JS e 1 MiB gzip complessivo. **Dal 27 ottobre 2026, decisione del proprietario per O9:** JS ≤ 500 KB gzip invariato; totale ≤ 4 MB gzip; ogni atlante ≤ 2048×2048; texture decodificate in tutto ≤ 64 MB. La misura include tutti i file produzione, anche chunk facoltativi e manifest, quindi è conservativa; `tools/size.mjs` verifica i quattro limiti. Riconfermare a parità C2 e finitura C4. |
| Semplicità | Un controller degli intenti e una vista autorevole; animazioni cancellabili senza risolvere le carte nel client. Dorsi da conteggi, nessuna identità avversaria ricostruita o danno ottimistico. |

Desktop 1366×768 e landscape emulato 844×390 sono verificati; su iPhone 16 Pro
Safari lascia 750×292 CSS px, giudicati sufficienti dal proprietario. **Decisione:
landscape obbligatorio**; in portrait resta la richiesta di rotazione, senza
layout verticale. Un futuro contenitore a schermo intero recupererà lo spazio
della barra del browser; il touch web non è un'app nativa. **Dal 3 novembre 2026
(D6 del [piano C4](client-c4-plan.md#decisioni-del-proprietario)):** il minimo garantito è 844×390; 750×292 resta
protetta da regressioni, senza essere un obiettivo. Il supporto vero al telefono è dell'app futura (Q16).

**Stato del gate C0:**

- [x] Checklist P01–P44, contratti, tre esempi di comando e restart senza vista.
- [x] Prima grafica respinta e conservata come storico; asset precedenti esclusi.
- [x] R1 approvata dal proprietario nei tre elaborati definitivi.
- [x] R2–R4 implementate e provate nella sola scena sintetica.
- [x] R5: build produzione, misure PC/emulazione e peso documentati.
- [x] R5: almeno 60 s sul touch fisico, con modello, browser, CSS px e input
  annotati — **accettato con deroga dal proprietario**. Due catture su iPhone
  16 Pro/Safari (750×292): frame entro soglia, input max 125 e poi 116 ms
  contro 100 ms dopo l'unica semplificazione mirata. Fluidità giudicata
  accettabile; soglie invariate, ridisegno incrementale da riconsiderare in C4.
  [Esiti](reports/client-c0-r5-procedure.md#esiti).
- [x] R5: breve giudizio umano su atmosfera della scena, lettura, riordino e mira al minimo — sì su tutti i punti, riserve su riordino, rifinitura grafica e controlli; landscape forzato.

**C0 chiusa il 27 ottobre 2026.** La prova fisica ha richiesto
l'unica semplificazione mirata (testo riusato nei ridisegni); la soglia input
resta superata e il proprietario ha accettato la fluidità, senza confronto
DOM/SVG e senza cambiare le soglie. **Stack confermato:** PixiJS/TypeScript per
il tavolo, React/HTML e Vite. Riserve da portare avanti: in C1 la carta presa
segue chiaramente dito o mouse nel trascinamento; in C4 ridisegno incrementale,
rifinitura grafica e dei controlli, nuova misura fisica a parità completa.

### C1 Giocare una partita completa contro computer

**Stato (27 ottobre 2026): chiusa** dal proprietario. Criteri
automatizzabili soddisfatti con partite reali sul server locale
([rapporto](reports/client-c1-report.md)). Su iPhone 16 Pro, servito in rete
locale con `client-web/run.ps1 -Task Physical`, il proprietario giudica
adeguati drag col dito e risposta al tocco (valutazione umana, senza misure).
La prova umana A non riferisce blocchi; le quattro incomprensioni principali
sono O11–O14.

**Dipende da C0. Risultato:** login → quick 1vCom → partita → esito → nuova
partita nel nuovo client, con il tavolo del bar e le carte/gesti accettati in C0.

**Attività:** usare la soluzione grafica confermata in C0 per collegare
protocollo e viste private a mano, personaggi/risorse e stati/oggetti;
collegare riordino locale della mano, calata su personaggio/carta oggetto,
scarto bound dalla mano, check discreto e feedback invio/rifiuto. Carte
avversarie coperte dai conteggi server, senza rivelarne i fronti. Riepilogo
non bloccante e diagnostica equivalente. Gestire
disconnessione senza invii automatici duplicati. Animazioni limitate a
selezione, passaggio carta e risultato aggregato; niente effetti specifici
per ogni carta.

**Completamento verificabile:** completare una partita con ciascuno dei due
personaggi, anche attraverso più avvii per l'assegnazione casuale; eseguire
bound e bersaglio oggetto, leggere un effetto periodico, raggiungere un esito
e rientrare all'hub senza JSON obbligatorio. Oggetti visibili come carte e
mani avversarie come dorsi; provare calata drag, percorso click/tap e riordino
che non invia mosse. Un rifiuto lascia correggere la
scelta. Nessuna sottrazione costi anticipata, nessuna alterazione R02–R06.
Un caso senza mosse valide deve essere segnalato come limite esistente.

**Prova umana A:** due persone, circa 30–45 minuti complessivi, partite vsCom
e tre domande: «cosa puoi fare?», «su chi agisci?», «cosa è successo?».
Entrambe devono inviare autonomamente una mossa completa dopo la sola
spiegazione iniziale. Annotare solo blocchi e principali incomprensioni;
correggere quelli che impediscono di giocare prima di estendere la copertura.

**Residui prima della prova A:** O1 (togliere il pulsante «Riordina») e O5
(dettagli carta con un tocco) sono **fatti** e verificati sul server reale
([rapporto](reports/client-c1-report.md#residui-c1-o1-e-o5)).

### C2 Raggiungere la parità del client debug

**Dipende da C1. Risultato:** tutte le righe della matrice disponibili nel
nuovo client, ancora con finitura essenziale.

**Attività:** aggiungere 1v1 e FFA, code/bot/start/leave, open con mazzo
salvato; portare catalogo/editor, presenza/profilo, home/regole, registrazione
e funzioni admin/diagnostiche esistenti. Completare clock e ciclo di vita,
forfait FFA, rientro pending, sessione unica e ricevuta restart. Conservare
errori e limitazioni di servizi disabilitati senza introdurre nuovi servizi.
La FFA conserva quattro mani avversarie coperte e oggetti come carte presso
le rispettive postazioni; non tornare a pannelli testuali per far spazio.

**Completamento verificabile:** checklist di parità senza omissioni; creare,
modificare, salvare e cancellare un mazzo e usarlo in open; completare le
quattro modalità. Eseguire FFA anticipata a due e piena a cinque, anche con bot;
due account isolati non leggono la mano reciproca. Provare rientro prima/dopo
scadenza, pending conservata, logout/leave, timeout simultaneo e restart-draw
senza inviare comandi al vecchio match. Negli ambienti previsti verificare
registrazione e azioni admin; nel profilo locale verificarne indisponibilità
esplicita, non dichiararne il successo. Le cancellazioni admin si provano su
dati sintetici. Nessuna nuova legalità imposta ai mazzi.

**Prova umana B:** 3–5 partecipanti in una sessione di circa un'ora, combinando
duello, FFA con eventuali bot e uso di un mazzo salvato. Ogni persona coinvolta
deve riconoscere attesa, mossa accettata e proprio esito; chi è ancora in FFA
deve poter continuare dopo un forfait altrui. Le scadenze rare si verificano
con CLI/fixture, senza far attendere ripetutamente i giocatori.

**Blocchi.** C2a «leggibilità di base» (O11–O14 con O3/O4, solo quick 1vCom):
**chiuso** dal proprietario il 27 ottobre 2026, dopo verifica su server locale,
prova del proprietario su iPhone e desktop senza rilievi, distinta dalla prova umana B del 29 ottobre ([rapporto](reports/client-c2-report.md#c2a--leggibilità-di-base)).
O9 (illustrazioni provvisorie) non è in C2a: è stata fatta dopo, 40 illustrazioni in un atlante
([rapporto](reports/client-c2-report.md#o9--illustrazioni-provvisorie)). C2b porta le modalità e il resto
della parità in sette blocchi ([piano](history/client-c2b-plan.md)): C2b-1 modalità e code, C2b-2 ciclo
di vita in 1v1, C2b-3 FFA a cinque, C2b-4 catalogo, mazzi e open 1vCom, C2b-5 home, regole e registrazione e C2b-6 profilo, amministrazione e log client e C2b-7 checklist e prova umana B sono fatti: **C2 è chiusa** dal proprietario il 29 ottobre 2026 ([rapporto](reports/client-c2-report.md#c2b-7--checklist-di-parità-e-prova-umana-b)). La FFA usa la geometria di C2a (oggetti
propri sulla riga del personaggio, ventaglio che inizia dopo di loro, oggetti avversari
sovrapposti al 25% che si alzano al passaggio del mouse o al primo tocco), provata
su viste reali a ogni turno; i ventagli avversari hanno ora uno spazio proprio e
ruotano meno ([rapporto](reports/client-c2-report.md#c2b-3--ffa-a-cinque)). L'editor dei
mazzi applica solo le regole del debug e di R02; per decisione del proprietario il
regolamento 1.8 vieta «/» nel nome di un mazzo, perché l'avvio open lo porta nella
destinazione ([rapporto](reports/client-c2-report.md#c2b-4--catalogo-editor-mazzi-e-open-1vcom)). Il
regolamento mostrato dal client web è `docs/game-rules.md` importato al build, senza una
terza copia; nel profilo locale la registrazione dice solo che non è disponibile
([rapporto](reports/client-c2-report.md#c2b-5--home-regole-e-registrazione)). Il pannello di
amministrazione lascia le credenziali HTTP Basic al browser (prompt nativo, verificato su
Edge) e la segnalazione degli errori manda un invio alla volta, senza credenziali né dati di
gioco ([rapporto](reports/client-c2-report.md#c2b-6--profilo-amministrazione-log-client-e-diagnostica)).

**Osservazioni assegnate:** prima della prova umana B, perché aiutano a
riconoscere le carte in mano e sul tavolo durante i playtest:
O9 (illustrazione provvisoria per ogni carta); O11 (carte non pagabili
attenuate); O12 (carte più grandi e leggibili, dimensionate insieme alla FFA);
O13 con O3 e O4, anticipate da C3 (risorse proprie leggibili e carte che le
danno); O14 in forma essenziale (ruolo della carta riconoscibile). Finitura
grafica in C4. Sono leggibilità di base, non nuove regole: il server resta
l'unico giudice di costi e legalità.

### C3 Rendere leggibile e soddisfacente la risoluzione

**Dipende da C2. Risultato:** il round si comprende dal tavolo, con movimento
ed enfasi coerenti, senza rallentare le decisioni.

**Piano (29 ottobre 2026):** sette blocchi C3-1…C3-7, osservazione del server reale,
regole di non-regressione e decisioni nel [piano C3](client-c3-plan.md).
**C3-1 fatto (29 ottobre 2026):** modello puro dei fatti certi del round e verifica
`VerifyResolution` su partite reali; la scena non cambia ancora, K1–K6 misurati nel
[rapporto C3](reports/client-c3-report.md).
**C3-2 fatto (29 ottobre 2026):** la sequenza del round non è più annullata dalle viste
dello stesso turno e arriva in fondo; nessuna animazione dopo un salto di turni, con la
riga dei turni risolti; riepilogo statico delle variazioni accanto a ogni posto, anche
con movimento ridotto, dopo «Salta effetti», un tocco o la scheda nascosta.
**Revisione di C3-2 dopo la prova del proprietario:** una carta per volta (1,5 s), un
tocco passa alla carta successiva (D12), budget del round portato a 10 s (D10); D1
riaperta per le variazioni carta per carta in C3-4, dopo una misura su partite reali.
**C3-3 fatto (30 ottobre 2026):** con una carta scelta o trascinata, frecce verso i bersagli
ammessi (un personaggio per categoria, un posto per le carte che prendono un oggetto),
statiche con movimento ridotto, nessuna a scelta bloccata, controllate su partite reali
a 1366×768 e 844×390 (`VerifyAim`), prestazioni del trascinamento invariate
([rapporto C3](reports/client-c3-report.md#c3-3--o6-frecce-verso-i-bersagli-ammessi)).
**C3-4 fatto (30 ottobre 2026):** la sequenza mostra costi, carte, annullate, oggetti
consumati, passati o rotti, scarti delle bound, pesca, fine turno, morti e forfait, dai
soli dati certi; barre e numeri si muovono carta per carta quando le righe regolari del
report ricostruiscono esattamente la vista, altrimenti dal valore precedente al finale
(D1 riaperta, D5). Fra umani, in FFA a cinque, la sequenza usa quasi tutti i 10 s e lascia
20–21 s del clock: dato per A2 ([rapporto C3](reports/client-c3-report.md#c3-4--sequenza-del-round-con-i-soli-dati-certi)).
**Revisione di C3-4 dopo la prova del proprietario (D13):** le risorse non si animano più
prima della carta (i costi di tutti gli autori precedevano la prima carta); ogni carta, anche
in duello, segue costo → primo piano di chi gioca con la carta → ritorno → volo e impatto →
primo piano del bersaglio → variazioni; tetto del round 20 s (D10), un tocco passa al passo
successivo. Misurato: duello 7,0–8,6 s, FFA con cinque mosse 15,2–18,2 s, fra umani 12–15 s di
clock residuo, mai sotto 10 s ([rapporto C3](reports/client-c3-report.md#c3-4--revisione-dopo-la-prova-del-proprietario)).
Osservazione per C4/C5: sequenza velocizzata attivabile dall'utente.
**C3-4s fatto (2 novembre 2026), dopo la prova di C3-L:** scritte leggibili, oggetti e scarti animati, pesche dal
mazzo, (i) sempre disponibili ([rapporto](reports/client-c3-report.md#c3-4s--rifinitura-delle-animazioni-della-sequenza)).
**C3-6 fatto (2 novembre 2026), con l'osservazione del proprietario del 30 ottobre:** strisce del riepilogo con i
simboli delle risorse e testo grande, riga breve fuori dai posti, «Ultimo turno» con i fatti prima del testo del
server ([rapporto](reports/client-c3-report.md#c3-6--riepilogo-e-ultimo-turno-leggibili)).
**C3-5 fatto (2 novembre 2026), con le decisioni del proprietario del 30 ottobre:** sul volto di ogni carta il tipo e l'importo nominale del
danno come simboli (A1 e A3), la priorità solo nell'ispezione, stesso volto in mano, nei primi piani, nel catalogo e nell'editor; impatto di ogni
carta per tipo di danno (colpo, taglio, veleno) o, dove non si applica, per ruolo; enfasi per annullamento, eliminazione ed esito; residuo di C3-6 sulle
scritte in FFA chiuso come errore della misura, soglia invariata, da approvare ([rapporto](reports/client-c3-report.md#c3-5--volto-della-carta-ed-effetti-per-tipo-di-danno-o7)).

**C3-L fatto (30 ottobre 2026), dopo il feedback del proprietario** (centro vuoto, tutto piccolo, proprio
personaggio grande quanto gli altri; D14): personaggio proprio ×1,5 e risorse fino a ×1,25 su desktop; gli altri
×1,2 nel duello desktop e ×1 dove lo spazio non basta, con le priorità del proprietario (cedono prima gli
oggetti, poi gli altri, poi le risorse). Al centro le carte dell'ultimo round a cascata, in ordine di risoluzione,
con l'autore accanto; dopo l'impatto le carte della sequenza vi si posano. Mazzo e scarti propri, piccoli, accanto
al proprio posto. Verificato su partite reali a 1366×768 e 844×390 (`VerifyLayout`); 750×292 non entra, come prima,
e passa a C4 ([rapporto C3](reports/client-c3-report.md#c3-l--scala-e-uso-dello-spazio-del-tavolo)).

**C3-7 fatto e C3 chiusa dal proprietario (3 novembre 2026):** consolidamento di tutte le verifiche a 1366×768 e 844×390 sulla stessa build, regole di non regressione 1–9 dichiarate, durate fino a 19,7 s e clock tra umani almeno 11 s (nessun segnale per A2); giudizio del proprietario su desktop e iPhone positivo, con quattro ritocchi di presentazione chiesti durante la prova ([rapporto C3](reports/client-c3-report.md#c3-7--consolidamento)). Le osservazioni O19–O23 passano a C4, C5 o al proprietario.

**Attività:** affinare selezione/bersagli, costo, carta confermata, annullamento,
variazioni risorse, trasferimento/consumo oggetti, scarto/pesca osservabili,
fine turno ed esito. Usare i report disponibili come spiegazione testuale;
mostrare delta aggregati quando non esiste una sequenza strutturata affidabile.
Gestire viste ripetute, aggiornamenti nello stesso turno, cancellazione delle
animazioni, scheda in background e reconnect. Report dell'ultimo round
consultabile, senza creare cronologia persistente o replay.
Con lo stack implementato in C0 il renderer possiede l’intero tavolo;
la shell HTML non mantiene una seconda versione interattiva delle carte.
Resta una sola fonte dello stato e un solo controller degli intenti.

**Completamento verificabile:** una stessa risoluzione non si anima due volte;
lo stato finale coincide sempre con la vista server; pending dello stesso turno
si aggiorna. Nessuna risoluzione inventata dopo un round saltato. Le animazioni
non impediscono invio o lettura del clock del turno corrente; movimento
ridotto e salto sequenza conservano le informazioni. Coprire annullamento,
oggetto scomparso, morte con mossa già inviata e fine turno letale con pochi
scenari mirati esistenti. La verifica umana del ritmo confluisce nella sessione
finale C5, evitando un nuovo ciclo separato di playtest.

**Osservazioni assegnate:** O6 (frecce dalla carta ai bersagli ammessi),
O7 (effetti di risoluzione: colpo, taglio, veleno e altro). O3 e O4 sono
anticipate in C2 con O13.

### C4 Rifinire grafica e uso su schermi diversi

**Dipende da C3. Risultato:** identità provvisoria coerente in tutte le
schermate e controlli utilizzabili anche senza hover.

**Piano (3 novembre 2026):** stato misurato, blocchi C4-1…C4-9, regole di non regressione e
decisioni D1–D14, tutte prese, nel [piano C4](client-c4-plan.md). O19 non è in C4: resta a C5.
**Stato (7 novembre 2026):** C4-1 (strumenti), C4-1b (misura di partenza), C4-3 (simboli, font, inventario), C4-2 (dimensioni, 44 px, conferma sulla carta, tutela di 750×292) e C4-4 (cornici per tipologia e segno del ruolo) fatti, gli ultimi tre approvati dal proprietario, [rapporto C4](reports/client-c4-report.md); C4-5a **approvato dal proprietario il 5 novembre 2026, O2 chiusa** ([rapporto e catture](reports/client-c4/c4-5a.md#c4-5a--integrazione-dello-sfondo-del-tavolo-o2)); C4-5a-bis approvato dal proprietario il 5 novembre 2026 dopo una partita vera (O26 e O27 chiuse); C4-5b **approvato dal proprietario il 6 novembre 2026** ([dopo](reports/client-c4/c4-5b/dopo/README.md), A comune e B di calata con invito singolo). C4-6* saltato per D1 (a); **C4-7: non approvato dopo la prova del proprietario del 7 novembre 2026** ([prova](reports/client-c4/c4-7.md#c4-7--prova-del-proprietario-del-7-novembre-2026)); prossimi C4-7-ter (suoni dei colpi per tipo di danno, esito col pannello), C4-10 (guida visiva) e C4-11 (spazio e profondità), prima di C4-8a (D15). Storia di C4-7 e C4-7-bis: ([proposta C4-7](design/client-c4/audio/proposta.md), [diagnosi dell'esito](design/client-c4/audio/proposta-esito.md), [rapporto C4-7-bis](reports/client-c4/c4-7-bis.md#c4-7-bis--fase-b)).

**C4-9 fatto e C4 chiusa dal proprietario (11 novembre 2026):** blocchi C4-1…C4-12 (C4-6* saltato), matrice completa di fine C4 sull'ultimo codice (24/25, il solo rosso R5 è dello script di `VerifyAim`), regole di non regressione 1–18 dichiarate; alla prova di C4-9 il proprietario ha visto eliminazione ed esito prima della sequenza, corretti in C4-12 e approvati dopo il controllo dal vivo («Approvo, chiudi C4»). Rimandati a quando il client sarà servito fuori dal locale: compressione e caricamento mirato (C4-8b) e dichiarazione dell'IA; O31 dopo C5 con VE-1; a C5 la prova umana C, O19 e il ritmo ([C4-9 Fase B](reports/client-c4/c4-9.md#fase-b-11-novembre-2026)).

**Attività:** rifinire l'identità del bar e i gesti già accettati in C0/C1,
uniformare tavolo/carte/form, sostituire tutti i placeholder
incoerenti con il piccolo set selezionato; ottimizzare SVG e caricamento,
aggiungere eventuali suoni brevi. Adattare mano, FFA e editor a desktop e touch;
focus visibile, testi ampliabili, contrasto, simboli oltre al colore, dimensione
comoda dei controlli e preferenza movimento ridotto. Catalogo/editor e admin
possono essere sobri, ma devono restare completi e leggibili.

**Completamento verificabile:** nessun asset casuale precedente nel nuovo
client; ogni file esterno ha provenienza/licenza. Proposta iniziale di misura:
desktop 1366×768 e touch landscape circa 844×390 CSS pixel come minimo garantito; 750×292
su iPhone 16 Pro/Safari non peggiora, senza essere un obiettivo (D6 del piano C4); landscape
obbligatorio deciso in C0, con richiesta di rotazione in portrait.
Nessuna azione essenziale dipende dal drag; target principali di almeno 44 CSS
pixel e testo carta completo consultabile. Su desktop puntare
a 60 fps nelle transizioni comuni, verificando il criterio di C3-L e il
budget di download stabilito in C0 su round normale e FFA, a parità completa.
La cattura fisica su iPhone non è più richiesta in C4.
Distinguere ritardo rete; se il budget non regge, ridurre decorazioni prima di
rivalutare il renderer secondo gli stessi criteri C0, senza una nuova campagna
di confronti tecnologici.
La valutazione umana di leggibilità e touch confluisce in C5.

**Osservazioni assegnate:** O2 (sfondo con sedute da bar marcio), O8 con
O14 (cornice per tipologia e segno del ruolo nella stessa grafica), O10
(simboli per costi, priorità e risorse sulle carte), finitura di O12 su
desktop e touch. Sostituiscono anche le illustrazioni provvisorie di O9 dove
serve.
Da C3-L: a 750×292 (iPhone in Safari) il tavolo non entra (la mano compatta occupa 166 px di 292;
in FFA un posto esce dallo schermo), già prima di C3-L. In C4 non si colma: quella misura non deve peggiorare e un
miglioramento economico si fa; l'adattamento completo passa all'app futura. Un test in unità
segnala quando la disposizione entra.

### C5 Consegnare il client web per i playtest

**Chiusa dal proprietario il 30 novembre 2026 ([D4 del piano C5](client-c5-plan.md#decisioni-del-proprietario)):** regressione completa sul codice corrente ([C5-1](reports/client-c5/c5-1.md)), strumenti corretti ([C5-2](reports/client-c5/c5-2.md)), guida di avvio provata da clone pulito; limiti di 750×292 nel [registro dei rossi](reports/rossi-noti.md).

**Ridotta dal proprietario il 26 novembre 2026 ([D1 del piano C5](client-c5-plan.md#decisioni-del-proprietario)):**
resta tutto tranne la prova umana C, che passa alle prime partite con gli amici dopo DE-1; O19 si decide dopo quelle
partite. Blocchi e stato nel [piano C5](client-c5-plan.md).

**Dipende da C4. Risultato:** versione locale ripetibile, a parità funzionale,
che i giocatori possono usare per provare il gioco con istruzioni brevi.

**Attività:** una regressione consolidata dei percorsi (la prova umana finale è tolta da D1 del piano C5),
correzione dei blocchi emersi, guida di avvio del nuovo client e rapporto con
limiti residui. Conservare il debug come riferimento diagnostico finché la
parità non è verificata. Non includere deploy o pacchetti nativi.

**Completamento verificabile:** tutte le righe della matrice chiuse con
evidenza o limitazione della base esplicita; nessun nuovo blocco nei percorsi
prima funzionanti. Nessuna discrepanza con il regolamento, nessun dato privato
in più, nessuna funzione rimossa per privilegiare la grafica. Avvio documentato
da checkout con cache predisposte, esiti e rientro ripetibili.

**Prova umana C (non più in C5, D1 del piano C5; resta come riferimento per le partite dopo DE-1):** quattro persone, includendone almeno una nuova al client,
circa un'ora; un duello, una FFA e passaggi mirati su editor/touch. Ciascuno
deve riconoscere costo, bersaglio, scarto, accettazione ed esito senza aprire
diagnostica; almeno tre su quattro devono spiegare correttamente l'ultimo
round osservato e valutare chiarezza e reattività almeno 4/5. I passaggi touch si fanno
da almeno 844×390; su iPhone in Safari la FFA ha un limite dichiarato (D6 del piano C4). È una soglia
pratica di accettazione, non una misura statistica. Un solo passaggio di
correzione e controllo mirato; ripetere una sessione completa solo se restano
problemi che impediscono o falsano il gioco.

## Osservazioni del proprietario dopo C1

27 ottobre 2026: O1–O10 dopo la prima prova del proprietario, O11–O14 dalla
prova umana A. Ogni osservazione ha una tappa; l'ordine C1→C5 resta
invariato. Nessuna richiede modifiche a regole, server o catalogo, salvo dove
indicato come decisione aperta.

| ID | Osservazione | Tappa | Note e vincoli |
|---|---|---|---|
| O1 | Il pulsante «Riordina» non serve: il riordino si fa trascinando. | C1, **fatto** | Decisione del proprietario: aggiornato il gesto 1. Resta l'alternativa da tastiera; su touch il riordino resta solo trascinando, accettabile perché non è un'azione di gioco. |
| O2 | Le sedie dello sfondo sono troppo eleganti per un bar marcio. | C4-5a: **approvato il 5 novembre 2026, chiusa** | 4 novembre 2026: piano 2 stirato e tre sprite uniformi, modalità S scelta dal proprietario. [Registri](design/client-c4/background/layers/NOTA.md), [rapporto e catture](reports/client-c4/c4-5a.md#c4-5a--integrazione-dello-sfondo-del-tavolo-o2). Giudizio del 5 novembre 2026 riportato letteralmente nel rapporto; O2 chiusa. O26 e O27 passano a C4-5a-bis. |
| O3 | Allerta, tossicità, violenza e alcol sono poco visibili rispetto alla salute. | C2a con O13, **implementata** | Integrarle nel segnapunti della salute con simboli e colori propri, sempre con il numero. Nessuna informazione affidata solo al colore. |
| O4 | Oltre al numero serve una barra o una torta per capire se una risorsa è tanta o poca. | C2a con O13, **implementata** | Indicatore rispetto al valore iniziale del personaggio: salute piena all'inizio, le altre risorse a metà barra (decisione del proprietario in C2a). R01 non ha tetti né pavimenti: mostrare eccesso oltre l'iniziale e valori negativi, senza saturare l'indicatore o nascondere il numero. |
| O5 | «Dettagli carta» è scomodo: meglio un pulsantino (i) sulla carta. | C1, **fatto** | (i) in alto a sinistra su hover e sulla carta selezionata o con focus. Su touch non c'è hover: il pulsante compare sulla carta selezionata. Tastiera invariata (I). |
| O6 | Oltre al contorno, frecce dalla carta selezionata ai bersagli possibili. | C3 | Frecce verso le sole categorie ammesse dalla carta, come gli attuali contorni: assistenza visiva, non validazione definitiva del server. |
| O7 | Manca un'animazione della risoluzione: colpi, tagli, effetti spettacolari. | C3 | Effetti per carta e per tipo di danno, nell'ordine di `resolvedMoves`, interrompibili e con movimento ridotto. Con le API attuali i valori finali restano quelli della vista e le variazioni intermedie non sono attribuibili con certezza. **Deciso il 29 ottobre 2026** ([piano C3](client-c3-plan.md), D1–D2): solo dati certi, nessun evento strutturato dal server in C3; il tipo di danno, che il server non pubblica, verrà da un campo descrittivo del catalogo (attività A1, dal regolamento). |
| O8 | Le carte sono tutte uguali; il tipo si capisce solo dalla scritta. | C4 | Cornice, colore o fregio diversi per personaggio, azione regolare, base, legata, ultima risorsa, oggetto e token, mantenendo la scritta. |
| O9 | Mancano le immagini di molte carte; servono anche provvisorie. | C2, **chiusa** (iPhone e giudizio del proprietario) | Una illustrazione provvisoria per ognuna delle 39 carte e del token. **Non immagini prese da Internet:** diritti incerti e progetto «tutti i diritti riservati». Si generano ex novo, come le WebP C0, con prompt e provenienza registrati, oppure si usano fonti con licenza compatibile. Supera la vecchia indicazione che il primo set non richiedesse illustrazioni individuali. |
| O10 | Priorità, costi ed effetti in basso sulla carta vanno bene, ma con simboli invece delle lettere. | C4 | Famiglia di simboli coerente (fonti e licenze in «Asset iniziali»), sempre con il numero e consultabile in testo. Da usare anche in O3. |
| O11 | Prova A: non si capisce quando una carta si può giocare con le risorse disponibili. | C2a, **implementata** | Attenuare leggermente le carte in mano il cui costo supera le risorse correnti della vista (R03: costi disponibili all'invio). La carta resta ispezionabile e il percorso di scelta e invio non cambia: il server resta l'unico giudice e il rifiuto resta gestito. Solo il costo in risorse; gli altri requisiti restano al rifiuto. |
| O12 | Prova A: le carte sono piccole e sul tavolo si leggono male. | C2a **implementata**, finitura C4 | Carte in mano e sul tavolo più grandi ai formati di riferimento, decise insieme alla disposizione FFA a cinque, che riduce lo spazio. La (i) resta per il testo completo. |
| O13 | Prova A: non si capisce quali e quante risorse si hanno, né quali carte in mano le fanno ottenere. | C2a con O3 e O4, **implementata** | Risorse proprie leggibili vicino al proprio personaggio e alla mano; sulle carte, guadagni di risorse riconoscibili a colpo d'occhio dall'effetto, oltre al costo. |
| O14 | Prova A: le tipologie devono riconoscersi a colpo d'occhio, compresi i ruoli: danno, risorse, contrasto delle mosse avversarie. | C2a essenziale **implementata**, C4 con O8 | Un segno di ruolo sulla carta senza snaturarne l'aspetto attuale, che piace. In C2 un segno essenziale; in C4 cornici e simboli definitivi con O8 e O10. **Deciso il 27 ottobre 2026:** la classificazione è un campo del catalogo SQLite, così tutte le informazioni sulle carte restano nello stesso posto ([regolamento 1.7, R07a](game-rules.md#r07a--ruoli-descrittivi-delle-carte-17)). Ruoli DAMAGE, DEFENSE, RESOURCES, COUNTER, DISRUPT, ITEMS e OTHER per le carte ambigue, da rivedere con il bilanciamento; accanto, i guadagni a sé usati da O13. Il server li espone come `role` e `gains` della carta. |

## Osservazioni della prova umana B (C2b-7)

29 ottobre 2026, prova condotta dal proprietario con la
[scheda](reports/client-c2/c2b-7/prova-b-scheda.md): duello, FFA con computer e telefono
senza rilievi; dal mazzo salvato (S3) una incomprensione e tre proposte. Nessun blocco.

| ID | Osservazione | Tappa | Note e vincoli |
|---|---|---|---|
| O15 | Prova B: nell'editor non si capisce bene cosa è nel mazzo e cosa no; manca un riepilogo del mazzo corrente. | Con O16 in un'attività successiva dedicata, **deciso** dal proprietario | Solo client: riepilogo sempre visibile di personaggio, base, ultima risorsa, legate e regolari con le copie. Nessuna regola cambia. |
| O16 | Prova B: l'editor riprende la struttura del debug; un deckbuilder più funzionale. | Attività successiva dedicata, con O15 | Solo client, se resta dentro R02. Da progettare tenendo conto di O17. |
| O17 | Prova B: in seguito il mazzo si costruirà con le carte della collezione dell'utente. | **Regole**, attività separata | Concetto nuovo di carte possedute: oggi la collezione dell'account (`account/data.collection`) è l'intero catalogo e R02 non limita le carte a quelle possedute. Cambia regolamento, server e dati: prima `docs/game-rules.md` con versione e motivazione (AGENTS.md). Fuori dal perimetro attuale («economia», «modifiche ai mazzi»). |
| O18 | Prova B: il mazzo si sceglie sempre, non in una coda a parte; starter sempre selezionabile per ogni personaggio, oppure un mazzo proprio. | **Regole**, attività separata | Oggi R00 assegna a caso personaggio e starter nelle code quick, e solo open usa un mazzo salvato. Richiede regolamento (R00/R02), code e protocollo di ingresso. |

## Osservazioni registrate durante C3

2 novembre 2026, dalle prove del proprietario su C3-2, C3-4 e C3-L e dal lavoro dei blocchi. Sono
**registrate e assegnate, non risolte in C3** ([piano C3](client-c3-plan.md), rischi di C3-7). Nessuna
modifica a regole, server o catalogo è già decisa.

| ID | Osservazione | Tappa | Note e vincoli |
|---|---|---|---|
| O19 | Prova C3-4: oltre alla sequenza una carta per volta (D12, D13) serve una **versione velocizzata, attivabile dall'utente**. | Dopo le prime partite con gli amici in DE-1 ([D1 del piano C5](client-c5-plan.md#decisioni-del-proprietario)); prima era C5 | Impostazione dell'utente, non un default. Deve conservare le regole 1–9 del piano C3: stato finale uguale alla vista del server, nessun blocco di invio né del clock di 30 s, movimento ridotto che mantiene le informazioni. Decidere dopo la prova umana del ritmo in C5, con le durate misurate in C3 (due mosse 7,1–10,4 s; FFA a cinque mosse 15,9–19,7 s; tetto 20 s di D10/D13). |
| O20 | Prova FFA: dopo il forfait per tempo dei due umani, i computer hanno combattuto altri **25 round**; l'esito riporta `outcomeReason: timeout` con un **computer vincitore**. | **Chiusa il 10 novembre 2026** (correzione del server, commit `1eb2579`, [rapporto](reports/o20-report.md)); non riguarda il client | Letta contro R06: proseguire fra i computer è conforme, l'anomalia era solo il motivo dell'esito. Ora `outcomeReason` è `combat` quando la partita finisce nella risoluzione dopo un forfait, `timeout` o `leave` solo se la chiudono i forfait stessi ([domande aperte](open-questions.md#o20--motivo-dellesito-dopo-un-forfait), [api.md](api.md)); regolamento invariato. Non rieseguito lo scenario `ffaForfeit` del client: rientra nella matrice di fine C4. |
| O21 | Residui dichiarati da C3-5 e C3-6. | C3-7 e C4 | **POISON:** simbolo e impatto provati solo in unità, nessuna carta lo usa. **ExtremelyViolentBlow (`HIT 20+x`)**: **chiuso da C4-8a** (10 novembre 2026): la V reale sul volto è stata vista (V 45 → «32», Fase A) e `VerifyResolution open` controlla a ogni turno la pillola e l'etichetta (20 + trunc((V − costo)/2)). **Carte piccole del round (36–40 px):** solo il simbolo del danno, l'importo è nell'ispezione. **Movimento ridotto:** il segno del tipo di danno resta sul volto ma non c'è impatto sul bersaglio; **chiuso da D5 (b)** in C4-8a: «Ultimo turno» dice il tipo (riga «Danno nominale»). **Controllo delle scritte a 844×390 in FFA:** il guasto di C3-6 non si è riprodotto; il controllo ora misura fino all'inizio della sfumatura (soglia `LABEL.read` − 50 ms invariata, approvato il 2 novembre 2026), e le scritte registrano `end` e `gap` per spiegarlo se ricapita. |
| O22 | C3-L: a 750×292 (minimo iPhone) il tavolo non entra; già prima di C3-L, in FFA un posto esce dallo schermo. | C4 per la non regressione, app futura per l'adattamento | Decisione del proprietario del 3 novembre 2026 (D6 del piano C4): 750×292 non peggiora e un miglioramento economico si fa, ma non è un obiettivo di C4. Un test in unità segnala quando la disposizione entra. |
| O23 | C3-7: il consolidamento completo costa circa due ore e mezza (`VerifyResolution` circa 35 minuti per misura); `Verify` e `VerifyModes` non avviano il server mentre le altre verifiche sì, e due verifiche insieme collidono sugli account. | C4 | Solo strumenti, nessun effetto sul gioco: un lancio unico che serializzi le verifiche, avvii il server una volta, scelga la build e conservi solo le esecuzioni finali; `BM_SCENARIOS` ridotti per i controlli rapidi. Nessuna soglia da rilassare. |

## Osservazioni registrate durante C4

4 novembre 2026, dal proprietario durante C4-5a. **Registrate, non assegnate a un blocco di C4.** O28 e O29: 6 novembre 2026, dalla prova di C4-7 su iPhone, con la destinazione indicata. O31: 11 novembre 2026, dalla prova di C4-9, tappa scelta dal proprietario. O32: 12 novembre 2026, dal proprietario durante le prove umane del Set Base (dopo la chiusura di C4), tappa scelta dal proprietario. O30: 7 novembre 2026, dalla prova di C4-7-bis; nella stessa prova le destinazioni di O28 e O29 cambiano con D15 del [piano C4](client-c4-plan.md#decisioni-del-proprietario).

| ID | Osservazione | Tappa | Note e vincoli |
|---|---|---|---|
| O24 | **Easter egg**: cliccando gli oggetti aggiunti sopra il tavolo (sottobicchiere sul bordo, Negroni, posacenere, ed eventuali altri) deve partire una breve **animazione buffa**. | Dopo C4-5a; probabile C5 o un blocco C4 facoltativo (come C4-6/C4-7) | Gli oggetti sono sprite separati dal piano (C4-5a-layers), quindi cliccabili. Vincoli: nessuna azione di gioco dipende da essi (regola 12: mai azione essenziale solo con tocco su elemento decorativo); non devono coprire né intercettare i tocchi su posti, mano, pile e comandi (zone sicure di `specifica-ritaglio.md`); movimento ridotto = niente animazione o una versione statica (regola 11 e D5); nessun suono obbligatorio (regola 13); costo in frame da guardare in FFA; ogni asset o animazione nuova con provenienza (regola 10). |
| O25 | **Varianti dello sfondo** per cambiare l'atmosfera di gioco (diverse versioni del piano e degli sprite generati). | Dopo C4-5a, anche dopo C4 | La qualità del piano e degli sprite di C4-5a è provvisoria e da rivedere. Ogni variante ha prompt committato prima, registro e voce di inventario (D11). Se vengono scelte in partita, l'atlante delle texture resta sotto il tetto di 32 MiB (D9). |
| O28 | **Safari in orizzontale su iPhone toglie molto spazio** (isola delle fotocamere ai lati, schede e barra degli indirizzi in alto). | C4-11 (prima C4-8b; D15) | Aree sicure (`env(safe-area-inset-*)`, `viewport-fit=cover`) e schermo intero se economici; altrimenti app futura, come O22. Non verificabile da Edge: va provato su iPhone. **C4-11, 10 novembre 2026:** `viewport-fit=cover`, tavolo nella larghezza sicura, titolo, menu, orologio e suggerimento dentro le aree sicure; provato su PC solo con aree sicure simulate; **non verificato su iPhone**, aperta fino alla prova del proprietario ([rapporto](reports/client-c4/c4-11.md#c4-11--fase-b)). |
| O29 | **Il riepilogo giallo del turno in alto disturba** sullo schermo piccolo. | C4-10 (prima C4-8a o C4-8b; D15); Fase A: [proposta](design/client-c4/guida/proposta.md#o29--riepilogo-giallo-in-alto); Fase B fatta e **approvata** il 9 novembre 2026: riquadro non disegnato, testo nello stato nascosto, note dopo un salto visibili | Il proprietario, 7 novembre 2026: «rivedrei il tooltip giallo in alto che a volte da fastidio»; da rivedere con strategie visive, senza testi nuovi. Con ogni probabilità il riepilogo breve (`toast`, fondo giallo chiaro) di C3-6, da confermare con il proprietario (D4, K5); qualunque riduzione conserva l'informazione e l'accesso a «Ultimo turno» (regole 5 e 16). |
| O30 | **Sugli schermi grandi la conferma dello scarto può stare sulla carta scelta**: oggi lo sguardo va avanti e indietro fra la carta e il comando. | C4-10 (D15); Fase A: [proposta](design/client-c4/guida/proposta.md#o30--conferma-dello-scarto-sulla-carta-scelta); Fase B fatta a tutte le misure ufficiali e **approvata** il 9 novembre 2026 | Parole del proprietario: «sugli schermi grandi, la conferma dello scarto può essere direttamente sulla carta che si sceglie da scartare, se no tocca spostare l'attenzione da una parte all'altra dello schermo varie volte». Stesso modello di ✓ e × sulla carta di C4-2; tastiera e tocco restano completi (regola 12). |
| O31 | **Le risorse non sono immediatamente visibili**: per consultarle serve uno sforzo. Riprendere l'idea del concept dei sottobicchieri per le risorse di ciascun personaggio. | Dopo C5, con il mockup VE-1 ([roadmap di prodotto](product-roadmap.md#ve--tavolo-in-verticale)); nessun codice in C4 | Il proprietario, 11 novembre 2026, alla prova di [C4-9](reports/client-c4/c4-9.md#prova-del-proprietario-11-novembre-2026): «le risorse non sono immediatamente visibili, richiedono sforzo per andarle a consultare. l'idea del concept di usare i sottobicchieri per le risorse di ciascun personaggio non mi sembrava male, dovremmo provare a riutilizzarla». Il concept è nel [mockup R1](design/client-c0/r1/README.md) («Salute numerica sui sottobicchieri, altre risorse compatte»). Riprende [O3](#osservazioni-del-proprietario-dopo-c1), O4 e O13 (implementate in C2a): restano il numero sempre visibile, valori negativi e oltre l'iniziale, nessuna informazione solo nel colore (regola 11). |
| O32 | **L'impatto di un danno dice quanto ha fatto e se è stato parato**: oltre alla stella o al coltello, la quantità di danno inflitta; una piccola barriera che para il colpo quando uno stato o un equipaggiamento di chi lo riceve lo protegge. | Dopo C5, con eventi strutturati dal server; da far coincidere con l'arrivo di stati ed equipaggiamenti difensivi del Set Base nella partita viva (SB-28, [piano Set Base](set-base-plan.md)) | Il proprietario, 12 novembre 2026, durante le prove umane del Set Base: «quando c'è l'animazione di un danno, dovrebbe comparire oltre alla stellina o al coltello, la quantità di danni fatti, e una piccola barriera che para il colpo se chi lo riceve ha qualche stato o equip a proteggerlo». Tappa scelta dal proprietario («Sì, registralo»). **Limite di oggi:** il client conosce solo il danno nominale del catalogo, già sulla faccia della carta (C3-5); il danno reale arriva solo come variazione della salute nelle righe del report, che C4-7-ter vieta di usare per dedurre il danno (nella stessa mossa possono esserci guadagni; in alcuni round le righe non tornano, [D1 di C3](client-c3-plan.md)), e nessun dato dice quale stato o equipaggiamento ha parato. Mostrare il nominale sull'impatto sarebbe sbagliato proprio quando una protezione interviene. **Serve** che il server mandi, per ogni colpo, il danno inflitto e la protezione intervenuta (contratti e server, non solo grafica); poi il client li disegna sull'impatto, con movimento ridotto (regola 11) e senza informazione solo nel colore. |

## Osservazioni della prova di C4-5a

5 novembre 2026. O2 chiusa con l’approvazione riportata nel [rapporto C4-5a](reports/client-c4/c4-5a.md#c4-5a--integrazione-dello-sfondo-del-tavolo-o2). Correzioni assegnate al blocco C4-5a-bis; nessun cambiamento a regole, server, protocollo o catalogo.

| ID | Osservazione | Tappa | Note e vincoli |
|---|---|---|---|
| O26 | Nella scelta dello scarto la carta legata resta ingrandita e copre le candidate. | C4-5a-bis, approvata il 5 novembre 2026 | Decisione successiva del proprietario: tutte le carte in anteprima lasciano vuoto il proprio posto nella mano e vi tornano con ×. Prima del bersaglio legata a riposo; non scartabili attenuate e indicate in testo solo mentre manca lo scarto. Stessi tocchi, server giudice e conferma C4-2. [Rapporto](reports/client-c4/c4-5a-bis.md#c4-5a-bis); verifiche riprese dopo il via libera e concluse; risultati nel rapporto. |
| O27 | In duello gli oggetti propri coprono il posacenere anche con spazio a destra del personaggio. | C4-5a-bis, approvato il 5 novembre 2026 | Scelta del proprietario: A con passo pieno, ripiego 0,75, poi sopra; C esclusa, posacenere fermo. 236 unità verdi, FFA identica e nessun peggioramento dei fattori o di 750×292; giri ufficiali verdi sul jar pre-SB-3/SB-4 e limite del nuovo jar accettato dal proprietario; contesto corrente verde. [Stato e verifiche](reports/client-c4/c4-5a-bis.md#c4-5a-bis). |

## Osservazioni registrate durante SB-22

21 novembre 2026, dal proprietario durante la prova umana del Set Base ([SB-22](set-base-plan.md#sb-22--prova-umana-con-mazzi-costruiti)), giocando col server della bozza. **Registrate, non assegnate a un blocco:** si affrontano quando si lavora sul client.

| ID | Osservazione | Tappa | Note e vincoli |
|---|---|---|---|
| O33 | **La priorità diversa dalla normale si vede sulla carta**: un segno P+ o P− sulla faccia, senza aprire la (i). | Da assegnare, con il prossimo lavoro sul client | Oggi la priorità sta solo nella (i) (C3-5: al suo posto sulla faccia è andato il danno nominale). Il segno compare solo quando la priorità non è quella normale; serve un testo consultabile per chi non vede il segno. |
| O34 | **Un personaggio morto non mostra la propria mossa annullata**: oggi, almeno in duello, la sequenza fa vedere l'animazione della sua mossa come annullata, che non ha senso se è già eliminato. FFA da controllare. | Da assegnare, con il prossimo lavoro sul client | Riguarda la sequenza di risoluzione (C3, C4-12). La mossa resta annullata nel resoconto del turno; cambia solo l'animazione. |

## Verifiche proporzionate

Conservare test del motore e scenari CLI già acquisiti. Aggiungere prove
mirate solo per nuovi rischi client: composizione comando, transizioni
selezione/invio/pending/rifiuto, riconciliazione viste, annullamento animazioni
e resize/focus. Pochi percorsi browser verificano interazione e parità; non
riscrivere con il mouse tutte le combinazioni di carte coperte dal server.

Tre sessioni umane A/B/C sono sufficienti come piano iniziale. Raccogliere
per ciascuna una breve lista di blocchi, incomprensioni e interventi ordinati
per impatto. I test automatici non sostituiscono il giudizio su leggibilità
e soddisfazione; i giocatori non devono ripetere scenari tecnici di crash.

Alle consegne eseguire le verifiche del repository elencate in
[CONTRIBUTING](../CONTRIBUTING.md), oltre ai controlli del nuovo client
(per la scena C0: [verifiche ripetibili](../client-c0/revision/README.md#verifiche-ripetibili)). Una sola esecuzione
consolidata per consegna è sufficiente se non emergono nuove modifiche o
difetti. Il contesto Spring resta separato: unit test verdi non attestano
l'avvio applicativo, né un browser aperto attesta una partita completa.
Manifest e approvazione I22 non vanno rigenerati per adeguarli al nuovo client.

## Decisioni ancora aperte

Voci nate come aperte; quelle poi decise lo dicono, col rimando alla decisione.

- **Direzione artistica acquisita:** i tre mockup R1 sono approvati. Bar
  marcio, materiali, palette e carte fisiche guidano già la scena corrente
  e C1; gli asset precedenti restano esclusi. Resta da giudicare il risultato
  interattivo, senza riaprire automaticamente il confronto artistico.
- **Dispositivi:** PC Windows/Edge e iPhone 16 Pro/Safari come touch campione
  registrato. Landscape obbligatorio; 750×292 reali in Safari accettati. Da C4 (D6) le misure
  garantite sono 1366×768 e 844×390; l'iPhone è una prova facoltativa e 750×292 non deve peggiorare.
- **Stack:** PixiJS/TypeScript e React/HTML/Vite confermati a gate C0 chiuso.
  Porting e parità applicativa rimangono attività C1–C2.
- **Conferma e riordino:** check dopo drop e tastiera accettati; scambio
  click/tap tolto con il pulsante «Riordina» (O1). In C1 la carta trascinata segue il puntatore a grandezza piena,
  sopra il dito su touch: confermato su iPhone dal proprietario; aspetto dei controlli in C4.
- **Origine STOMP locale:** il profilo `local` ammette una sola origine
  (`localhost:4200`). Il proxy di loopback di `client-web` la presenta solo per
  la propria pagina, senza modificare il server; per un ambiente condiviso
  serve una configurazione esplicita delle origini.
- **Contratto visivo:** accettare animazioni aggregate con le API correnti;
  valutare in seguito eventi strutturati/revisioni/ora server solo per esigenze
  dimostrate. Non condizionare la prima partita a un nuovo protocollo. Confermato
  per C3 dal proprietario (D1 del [piano C3](client-c3-plan.md)).
- **Lingua e audio:** proposta UI italiana con identificatori wire invariati;
  suoni e volume iniziale decisi: 4–6 suoni, volume basso e muto, nessuna musica ([D2 del piano C4](client-c4-plan.md#decisioni-del-proprietario)). La copia di regole pubblicata deve restare
  identica alla fonte; nessuna traduzione normativa implicita.
- **Organizzazione:** decisa per la prova umana: la prova C esce e la sostituiscono le prime
  partite con gli amici dopo DE-1, con O19 ([D1 del piano C5](client-c5-plan.md#decisioni-del-proprietario)). Resta da
  decidere come trattare in un'attività distinta il limite umano senza mosse,
  se le prove ne mostrano frequenza incompatibile con i playtest.

**Prossimo passo (30 novembre 2026):** C5 è chiusa ([piano](client-c5-plan.md), D4); si passa alla [roadmap del prodotto](product-roadmap.md), subito ST-1 e DE-1. La prova umana del ritmo e la decisione su O19 vengono con le partite con gli amici dopo DE-1. C4 è chiusa ([piano](client-c4-plan.md)). C3 è chiusa ([rapporto](reports/client-c3-report.md#c3-7--consolidamento)); le attività A1 e A3 (tipo e importo del danno nel catalogo, dal regolamento) l'hanno preceduta. O15 e O16 (riepilogo del mazzo e deckbuilder più funzionale) vanno insieme in un'attività successiva dedicata; O17 e O18 cambiano regole e protocollo: attività separate, da aprire dal regolamento; O20 resta da valutare a parte dal proprietario.
Nessuna prova sintetica vale come parità funzionale o partita reale.

## Revisioni

- **Versione 65 — 30 novembre 2026:** **C5 chiusa dal proprietario** («Sì, chiudi C5», [D4 del piano C5](client-c5-plan.md#decisioni-del-proprietario)) dopo [C5-1](reports/client-c5/c5-1.md) (matrice completa sul codice corrente, guida di avvio da clone pulito) e [C5-2](reports/client-c5/c5-2.md) (R21, R22, R24 negli strumenti). Limiti di 750×292: R1, R4, R23, R25 e `statusLimit` di `Verify`. Tappe C0–C5 tutte chiuse.
- **Versione 64 — 26 novembre 2026:** C5 ridotta dal proprietario ([D1 del piano C5](client-c5-plan.md#decisioni-del-proprietario), «C5 ridotta»): tolta la prova umana C, che passa alle prime partite con gli amici dopo DE-1, e con lei la decisione su O19; restano regressione completa, correzione, guida di avvio e rapporto. Nuovo [piano C5](client-c5-plan.md).
- **Versione 63 — 21 novembre 2026:** nuove osservazioni [O33 e O34](#osservazioni-registrate-durante-sb-22) dalla prova SB-22 del Set Base (segno P+/P− sulla carta; nessuna mossa annullata animata per un personaggio morto), da assegnare.
- **Versione 62 — 12 novembre 2026:** nuova osservazione [O32](#osservazioni-registrate-durante-c4) (quantità di danno e barriera sull'impatto), dopo C5 con eventi strutturati dal server.
- **Versione 61 — 11 novembre 2026:** **C4 chiusa dal proprietario** («Approvo, chiudi C4», dopo il controllo dal vivo di [C4-12](client-c4-plan.md#c4-12--eliminazione-ed-esito-dopo-la-sequenza)); matrice completa di fine C4 24/25 con il solo rosso R5 dello script di `VerifyAim`; residui e rimandi in [C4-9 Fase B](reports/client-c4/c4-9.md#fase-b-11-novembre-2026). Prossima tappa: C5.
- **Versione 60 — 11 novembre 2026:** prova del proprietario di [C4-9](reports/client-c4/c4-9.md#prova-del-proprietario-11-novembre-2026): nuova osservazione O31 (risorse sui sottobicchieri, dopo C5 con il mockup VE-1); eliminazione ed esito che anticipano la sequenza vanno al blocco [C4-12](client-c4-plan.md#c4-12--eliminazione-ed-esito-dopo-la-sequenza), prima della Fase B di C4-9.
- **Versione 59 — 10 novembre 2026:** C4-11, [Fase B](reports/client-c4/c4-11.md#c4-11--fase-b) fatta, in attesa del giudizio del proprietario: misure che crescono sugli schermi grandi (b1, ×1,215 a 1920×1080), tavolo compatto più leggero e carte del round in pila (a1, a2), ombra delle carte più profonda e morbida, aree sicure e `viewport-fit=cover` (O28, da provare su iPhone), punta delle frecce su un altro lato (v1, `VerifyAim` 844), un ridimensionamento ferma solo i colpi del round e non più il jingle d'esito (J2, da sentire dal vivo su iPhone). 1920×1080 diventa misura ufficiale per `Verify` e `VerifyLayout`. Decisione di metodo D16 del [piano C4](client-c4-plan.md#decisioni-del-proprietario): verifiche Playwright mirate per blocco, matrice completa a fine C4.
- **Versione 58 — 9 novembre 2026:** [prova del proprietario](reports/client-c4/c4-10.md#c4-10--prova-del-proprietario-del-9-novembre-2026): approvati C4-10 (Fase 0, Fase B, O29, O30) e C4-7 dopo C4-7-ter, «mi sembra tutto adatto a quello che abbiamo corretto». Prossimo C4-11, che riceve il rosso preesistente di `VerifyAim` a 844 (freccia sopra ✓/× in FFA) e il jingle d'esito troncato dai ridimensionamenti ([destinazioni](reports/client-c4/c4-10.md#c4-10--destinazioni-della-regia)).
- **Versione 57 — 9 novembre 2026:** C4-10, [Fase B](reports/client-c4/c4-10.md#c4-10--fase-b) fatta, in attesa del giudizio del proprietario: B «Richiamo» (onda sulla mano più bassa e rapida, bersagli e ✓ che pulsano, avversari in attesa, autore e bersaglio che crescono, tremito al colpo), O29 riquadro giallo tolto senza bagliore, O30 ✓ e × centrati sulla carta scartata e più trasparenti; tolta la frase del menu su R03; il canvas ferma il click sintetico dopo il tocco, che con O30 annullava lo scarto.
- **Versione 56 — 9 novembre 2026:** C4-10, [scelta del proprietario](design/client-c4/guida/proposta.md#scelta-del-proprietario) dopo la prova dal vivo: strategia B «Richiamo» con l'onda sulla mano più veloce e meno ampia; O29 riquadro giallo tolto, senza bagliore; O30 (a) con ✓ e × centrati sulla carta scartata e più trasparenti. Fase B da avviare.
- **Versione 55 — 7 novembre 2026:** C4-10, [Fase A](design/client-c4/guida/proposta.md) pronta, in attesa della scelta del proprietario: diagnosi dell'attenzione sul tavolo vero, tre strategie prototipate (A «Riflettore» raccomandata, B «Richiamo», C «Contrasto»), proposte per O29 (bagliore sulle carte del round) e O30 (✓ e × sulla carta scartata). Nessun codice di prodotto cambiato. [Rapporto](reports/client-c4/c4-10.md#c4-10--fase-a).
- **Versione 54 — 7 novembre 2026:** C4-7-ter implementato e verificato: un suono per colpo nominale HIT/CUT, POISON muto, esito personale col pannello e attacco di 5 ms sulla conferma; file Kenney CC0 originali e inventario aggiornato. C4-7 fatto dopo C4-7-ter, in attesa del giudizio del proprietario. [Rapporto e limiti](reports/client-c4/c4-7-ter.md#c4-7-ter--fase-b).

- **Versione 53 — 7 novembre 2026:** C4-7-ter, [Fase A](design/client-c4/audio/proposta-colpi.md) pronta: diagnosi del click, candidati Kenney CC0 e ascolto solo LAN, regole e controlli proposti. Nessun codice di prodotto modificato; in attesa della scelta. C4-7 resta non approvato.

- **Versione 52 — 7 novembre 2026:** prova del proprietario di C4-7 dopo C4-7-bis su desktop e iPhone: C4-7 non approvato. Nuovo C4-7-ter (un suono per colpo, diverso per tipo di danno, esito col pannello, click della conferma su iPhone). Due blocchi nuovi prima di C4-8a, per il gioco che resta «meccanico, non ancora tanto da videogioco»: C4-10 guida visiva (con O29) e C4-11 spazio e profondità (con O28), D15. Nuova O30 (conferma dello scarto sulla carta, C4-10). [Prova](reports/client-c4/c4-7.md#c4-7--prova-del-proprietario-del-7-novembre-2026), [piano](client-c4-plan.md#c4-10--guida-visiva).
- **Versione 51 — 7 novembre 2026:** C4-7 fatto dopo la correzione C4-7-bis, in attesa del giudizio del proprietario: suoni d'esito distinti (Kenney Music Jingles SAX10 vittoria, SAX07 sconfitta e pareggio, CC0), esito sul colpo decisivo o all'inizio della coda e anche toccando, riproduzione con Web Audio; `confirmation_002.ogg` tolto. Da provare su iPhone. [Rapporto](reports/client-c4/c4-7-bis.md#c4-7-bis--fase-b).

- **Versione 50 — 6 novembre 2026:** C4-7: correzione in corso (C4-7-bis), Fase A pronta, in attesa della scelta. Prova del proprietario registrata; diagnosi dell'esito non udito o in ritardo, proposta di suoni di vittoria e sconfitta distinti e di Web Audio ([proposta](design/client-c4/audio/proposta-esito.md)). Nuove osservazioni O28 (Safari in orizzontale, C4-8b) e O29 (riepilogo giallo, C4-8a o C4-8b).

- **Versione 49 — 6 novembre 2026:** C4-7 fatto, in attesa del giudizio del proprietario: cinque suoni Kenney CC0, controlli nel menu, prove con audio negato e file mancanti. [Rapporto](reports/client-c4/c4-7.md#c4-7--fase-b).

- **Versione 48 — 6 novembre 2026:** C4-7 Fase 0 misurata sul regolamento 1.11 e approvata dal proprietario; Fase A pronta, in attesa della scelta. [Proposta dei suoni e catture](design/client-c4/audio/proposta.md); nessun file audio scaricato.

- **Versione 47 — 6 novembre 2026:** C4-5b approvato dal proprietario: «giudizio su c4-5b positivo». Decisioni del 6 novembre 2026 nel [piano C4](client-c4-plan.md#decisioni-del-proprietario): D1 (a), nessuna illustrazione nuova, C4-6* saltato perché il Set Base è in corso e le illustrazioni andranno rifatte per le carte definitive; D2 (b), 4–6 suoni senza musica; D5 (b); D12 (a) e (d). Il regolamento 1.11 (R01, risorse a 0), entrato dal filone Set Base, non cambia effetti di carta; le viste mostrano cinque risorse per posto dal primo turno. Nessuna regola, API o protocollo cambiati da C4.
- **Versione 46 — 5 novembre 2026:** C4-5b fatto, in attesa del giudizio del proprietario. A comune/editor/admin, B di calata senza targhette per candidata e con un solo invito sulla riga dei costi; 19/19 verifiche ufficiali, 240 unità finali, sorgente vincolato ai token e controlli touch ordinari almeno 44×44. 750 resta rosso dichiarato, BASE_750 e geometria invariati. [Rapporto](reports/client-c4/c4-5b.md#fase-b--esiti-finali-e-cosa-giudicare), [dopo](reports/client-c4/c4-5b/dopo/README.md).
- **Versione 45 — 5 novembre 2026:** C4-5b, sola Fase A: riformattazione CSS equivalente in `11bc95e`, inventario, censimento, prima odierno e proposta A/B; 19/19 verifiche ufficiali verdi, rossi 750 dichiarati e confronto sugli stessi input invariato. [Rapporto](reports/client-c4/c4-5b.md#c4-5b). Arresto prima dei token e della finitura, in attesa della scelta.
- **Versione 44 — 5 novembre 2026:** C4-5a-bis approvato dal proprietario dopo una partita vera: «ho giocato una partita vera e approvo quanto abbiamo fatto». O26 e O27 chiuse; [giudizio e limite delle verifiche](reports/client-c4/c4-5a-bis.md#c4-5a-bis).
- **Versione 43 — 5 novembre 2026:** O27 scelta A con passo pieno prima del ripiego 0,75, poi riga superiore; nessuna C. Blocco fatto in attesa del giudizio: 236 unità e giri ufficiali verdi, 750 con conteggi invariati e rossi dichiarati. Contesto corrente verde, audit manifest rosso noto; il proprietario accetta la chiusura senza un ulteriore giro grafico sul jar SB-3/SB-4 entrato durante la pausa.
- **Versione 42 — 5 novembre 2026:** registrata l’approvazione letterale di C4-5a, O2 chiusa; O26 e O27 assegnate a C4-5a-bis, con arresto alla proposta per O27 prima della scelta del proprietario. [Rapporto](reports/client-c4/c4-5a.md#c4-5a--integrazione-dello-sfondo-del-tavolo-o2).
- **Versione 41 — 4 novembre 2026, C4-5a:** integrato piano 2 in modalità S, con tre sprite uniformi non interattivi e ombre dal codice; scelta esplicita del proprietario al posto del cover senza deformazione. Registri e inventario aggiornati; giro ufficiale 7/7 verde, Size entro limiti rigidi e 32 MiB di texture; rossi 750 preesistenti e conteggi invariati documentati; rossi separati Spring/manifest registrati senza cambiare attesi. O2 **fatto, in attesa del giudizio del proprietario** sul tavolo vero. Nessuna regola, API, protocollo o catalogo cambiati. [Rapporto](reports/client-c4/c4-5a.md#c4-5a--integrazione-dello-sfondo-del-tavolo-o2).

- **Versione 40 — 4 novembre 2026, C4-3, C4-2 e C4-4 approvati:** il proprietario approva i tre blocchi. C4-4 dà a ogni tipologia di carta il proprio filetto nel margine, nello spessore medio scelto dal proprietario, e un segno del ruolo che esce dalla cornice. Nessuna regola, API o protocollo cambiati. [Rapporto](reports/client-c4/c4-4.md#c4-4--cornici-per-tipologia-e-segno-del-ruolo-o8-con-o14).
- **Versione 39 — 4 novembre 2026, C4-2:** il proprietario sposta ✓ e × sulla carta scelta, divisa a metà, con il testo della mossa in basso a sinistra e la carta il più vicino possibile a dove è stata rilasciata; D8 è confermata. Nessuna regola, API o protocollo cambiati. [Rapporto](reports/client-c4/c4-2.md#c4-2--finitura-delle-dimensioni-e-tutela-di-750292).
- **Versione 38 — 3 novembre 2026, priorità dell'iPhone (D6 del [piano C4](client-c4-plan.md#decisioni-del-proprietario)):** su indicazione del proprietario, il supporto vero al telefono è dell'app futura. Il minimo garantito è 844×390; 750×292 è protetta da una regola di non regressione e un miglioramento economico si fa. O22 cambia destinazione; cattura fisica e soglie su iPhone non sono più richieste in C4. Nessuna regola, API o servizio cambiato.
- **Versione 37 — 3 novembre 2026, piano C4:** [piano C4](client-c4-plan.md) con blocchi, regole di non regressione e decisioni D1–D14 proposte, non ancora prese. O19 passa a C5 su indicazione del proprietario. Nessuna regola, API o servizio cambiato.
- **Versione 36 — 3 novembre 2026, chiusura di C3:** il proprietario, dopo la prova su desktop e iPhone, chiude C3-7 e con esso C3. Seguono tre ritocchi di presentazione già nel codice (onda d'urto circolare per il colpo al posto delle righe, stella e coltello bicolori al posto del pugno scartato). Pulizia della documentazione: indice, piano, rapporto e righe P allineati, intestazioni e «prossima tappa» portate a C4. Nessuna regola, API o servizio cambiato ([rapporto](reports/client-c3-report.md#c3-7--consolidamento)).
- **Versione 35 — 3 novembre 2026, C3-7:** consolidamento. Tutte le verifiche di `client-web` verdi a 1366×768 e 844×390 sul jar ricostruito dal sorgente (`VerifyAim` a copertura ridotta), test del repository, `check-rules.py` e contesto Spring verdi; regole di non regressione 1–9 dichiarate; durate fino a 19,7 s e clock fra umani 11–13 s, nessun segnale per A2; righe P30, P31, P36 aggiornate; scheda di prova per il proprietario; O23 registrata. Nessuna regola, API o servizio cambiato; al client quattro ritocchi di presentazione dopo la prova del proprietario (simbolo doppio tolto dalle carte piccole, bersaglio che vibra e si scurisce per ogni danno, stella, coltello e goccia bicolori, onda d'urto circolare per il colpo). **C3 non è chiusa:** attende il giudizio del proprietario ([rapporto](reports/client-c3-report.md#c3-7--consolidamento)).
- **Versione 34 — 2 novembre 2026, C3-5:** volto della carta con tipo e importo nominale del danno (simboli) e senza priorità, che resta
  nell'ispezione; impatti per tipo di danno o per ruolo, enfasi per annullamento, eliminazione ed esito; movimento ridotto senza scosse; residuo
  di C3-6 sulle scritte (misura corretta, soglia invariata, da approvare). Nessuna regola, API o servizio cambiato; resta C3-7
  ([rapporto](reports/client-c3-report.md#c3-5--volto-della-carta-ed-effetti-per-tipo-di-danno-o7)).
- **Versione 33 — 2 novembre 2026, C3-6:** riepilogo e «Ultimo turno» leggibili. La striscia statica per posto ha
  i simboli delle plance al posto delle lettere e il testo grande (19 px a 1366×768, 14 px a 844×390),
  disposta a ogni round accanto al proprio posto senza coprire altro (`stripPlan` in `readability.ts`); la
  riga breve ha un posto libero fuori dai posti (`briefSpot`, 16 e 13 px); «Ultimo turno» dice prima i fatti
  certi in italiano, dal modello (`roundReport`), poi il testo del server, e dopo un salto di turni quanti
  ne sono stati risolti ([rapporto](reports/client-c3-report.md#c3-6--riepilogo-e-ultimo-turno-leggibili)). Nessuna regola, API o servizio cambiato; ordine dei blocchi
  restanti C3-5, C3-7.
- **Versione 32 — 2 novembre 2026, C3-4s:** rifinitura delle animazioni dopo la prova di C3-L: scritte delle risorse
  con 1200 ms di lettura, oggetti animati secondo i fatti, carte giocate alla pila, pesche dal mazzo; difetto delle (i)
  perse in partita avanzata riprodotto e corretto, con controllo a ogni round in `VerifyResolution`
  ([rapporto](reports/client-c3-report.md#c3-4s--rifinitura-delle-animazioni-della-sequenza)). FFA con cinque mosse
  fino a 19,7 s, tetto di 20 s rispettato. Nessuna regola, API o servizio cambiato.
- **Versione 31 — 30 ottobre 2026, C3-L:** scala e uso dello spazio del tavolo dopo il feedback del proprietario
  (D14): fattori `SCALE` con ordine di cessione `YIELD` e controllo `layoutProblems` in `readability.ts`, carte
  dell'ultimo round a cascata al centro (cambio in corsa del proprietario rispetto a mazzo e scarti al centro), mazzo
  e scarti propri accanto al proprio posto, nuova verifica `VerifyLayout`; ordine dei blocchi restanti C3-6, C3-5,
  C3-7. 750×292 registrato per C4. Nessuna regola, API o servizio cambiato.

- **Versione 30 — 30 ottobre 2026, revisione di C3-4 (C3-4r):** regia D13 per ogni carta
  (costo, primo piano di chi gioca, ritorno, volo e impatto, primo piano del bersaglio,
  variazioni), funzione pura `pace`/`directionProblems` in `resolution.ts` e geometria dei primi
  piani `closeUp`/`targetUp` in `readability.ts`; tetto del round 20 s (D10); verificata su
  partite reali a 1366×768 e 844×390. Osservazione «sequenza velocizzata attivabile» registrata
  per C4/C5. Nessuna regola, API o servizio cambiato.
- **Versione 29 — 30 ottobre 2026, C3-4:** sequenza del round con i soli dati certi
  (linea temporale pura `timeline` e verifica delle righe `reportSteps` in `resolution.ts`),
  variazioni per carta secondo D1 riaperta con ripiego sul totale (D5), verificata su partite
  reali a 1366×768 e 844×390; i «5 s» rimasti nei documenti portati ai 10 s di D10.
  Nessuna regola, API o servizio cambiato.
- **Versione 28 — 30 ottobre 2026, C3-3:** frecce verso i bersagli ammessi (O6, D3):
  geometria pura in `readability.ts`, livello dedicato in `scene.ts`, nessuna freccia a scelta
  bloccata, statiche con movimento ridotto; `VerifyAim` su partite reali a 1366×768 e
  844×390 ([rapporto C3](reports/client-c3-report.md#c3-3--o6-frecce-verso-i-bersagli-ammessi)).
  Le scritte «Scegli…» al centro del tavolo (osservazione del proprietario) sono poi state spostate
  nell'angolo in basso a sinistra con alone di richiamo.
  Nessuna regola, API o servizio cambiato.
- **Versione 27 — 29 ottobre 2026, revisione di C3-2:** dopo la prova del proprietario
  la sequenza mostra una carta per volta, più lenta, e un tocco passa alla successiva
  (D12); budget del round da 5 a 10 s (D10). D1 riaperta: in C3-4 le variazioni carta per
  carta verranno dalle righe regolari del report, verificate sulla vista (misura: 113 round
  su 118 tornano, gli altri sono il veleno a timer di MarvelousCocktail). Nessuna regola,
  API o servizio cambiato.
- **Versione 26 — 29 ottobre 2026, C3-2:** sequenza del round affidabile (K1–K5 del
  piano C3): non più annullata dalla seconda vista del round, mai dopo un salto di turni
  o un rientro, riepilogo statico per posto fino alla prima scelta o al round successivo,
  riepilogo breve che non scade a scheda nascosta; regole 1–6 controllate su partite
  reali a 1366×768 e 844×390 ([rapporto C3](reports/client-c3-report.md)). A1
  (regolamento 1.9) fatta a parte. Nessuna regola, API o servizio cambiato da C3-2.
- **Versione 25 — 29 ottobre 2026, C3-1:** modello puro della risoluzione
  (`client-web/src/resolution.ts`), test su viste reali registrate e verifica
  `VerifyResolution` su quick 1vCom, FFA e open 1vCom con mazzi sintetici, a 1366×768 e
  844×390; K1–K6 misurati come stato di partenza
  ([rapporto C3](reports/client-c3-report.md)). Osservato che il server può cambiare
  l'ordine dei timer fra viste dello stesso turno (fuori perimetro). Nessuna regola,
  API o servizio cambiato.
- **Versione 24 — 29 ottobre 2026, decisioni del piano C3:** il proprietario conferma
  D5–D11; D10 cambia: sequenza del round fino a 5 s invece di 2, per animazioni più
  curate. Un clock della mossa più lungo resta un'eventuale attività A2 dal
  regolamento (R06). Nessuna regola, API o servizio cambiato.
- **Versione 23 — 29 ottobre 2026, piano C3:** [piano C3](client-c3-plan.md) in sette
  blocchi, fondato su un'osservazione del server reale su database temporaneo. Il
  proprietario conferma D1–D4: risoluzione animata con i soli dati certi, tipo di
  danno da un campo del catalogo (A1, dal regolamento), frecce O6 verso i posti
  ammessi, nessuna animazione dopo un salto di turni. O7 non è più una decisione
  aperta. Nessuna regola, API o servizio cambiato.
- **Versione 22 — 29 ottobre 2026, riordino documentale prima di C3:** apertura
  ridotta a sintesi con rimando all'indice, «Prossimo passo» aggiornato (C3 è la
  prossima tappa), O15 e O16 assegnate dal proprietario a un'attività successiva
  dedicata, precisato che la prova del 27 ottobre che chiude C2a è distinta
  dalla prova umana B del 29 ottobre. Revisioni 1–20 archiviate; piano C2b
  spostato in `history/`. Nessuna regola, API o servizio cambiato.
- **Versione 21 — 29 ottobre 2026, chiusura di C2:** il proprietario chiude C2 dopo la
  prova umana B di C2b-7 (nessun blocco). O15 (riepilogo del mazzo) non si corregge in C2:
  va con il nuovo deckbuilder O16. O17 e O18 restano attività separate che partono dal
  regolamento. Nessuna regola, API o servizio cambiato.

- **Versioni 1–20 (26–29 ottobre 2026):** [archiviate](history/client-roadmap-revisions.md).
