# Roadmap del prodotto — dopo C5 e il Set Base

Scritta il 10 novembre 2026 (versione 10 del 5 dicembre 2026: QI-3a e CA-0 chiuse, D26–D28), a partire dalle idee del proprietario raccolte e riordinate con la regia lo stesso giorno.
**Solo roadmap:** come ogni roadmap (R00 del [regolamento](game-rules.md)), non introduce regole attive; le tappe che cambiano il
gioco aggiornano prima il regolamento o il documento interessato. Lo stato del progetto resta nell'[indice](README.md#stato-corrente);
qui ci sono l'ordine delle tappe, le decisioni prese e i punti critici. I piani di dettaglio, con blocchi e verifiche, si scrivono
all'avvio di ciascuna tappa, come per [C4](client-c4-plan.md) e il [Set Base](set-base-plan.md).

**Quando parte ([D1](#decisioni-del-proprietario)):** dopo la chiusura di C5, avvenuta il 30 novembre 2026 ([D4 del piano C5](client-c5-plan.md#decisioni-del-proprietario)). Nulla di questa roadmap interferisce con C4, C5 e i
blocchi del Set Base in corso. Le prove umane che quei piani chiedono le fa il proprietario come oggi; i ritorni di amici e tester
arrivati dopo si correggono dopo. **Eccezione ([D22](#decisioni-del-proprietario)):** il lavoro di progetto e di contenuto delle carriere,
che non tocca `client-web` né i piani in corso, procede già ora; lo stato è nella sezione [lavori anticipati](#lavori-anticipati).

## Punto di partenza

Cosa esiste già e verrà riusato:

- **Client web** PixiJS/TypeScript con shell React ([scelta dello stack](client-roadmap.md#stack-proporzionato-e-riuso-futuro)), a parità del
  debug dopo C5. Il tavolo calcola le posizioni da larghezza e altezza (`tableLayout`); il landscape è obbligatorio dal gate C0.
- **Server** Spring Boot con partite e connessioni STOMP/SockJS in memoria, quindi un'istanza sola; dati applicativi in un file SQLite.
- **Bot su vista limitata con stili** (SB-4), in partita dal blocco SB-30; **runner con seme** (SB-3) e **banco di misura** (SB-7) per
  misurare coi bot; **archivio ed export delle partite** ([contratto](match-archive.md)); **CLI** per gli scenari automatici.
- **Modalità** di R01: quick contro computer, quick 1v1, quick FFA, open contro computer. **Open PvP non è disponibile.**
- **Decisioni rinviate** che questa roadmap riprende: collezione ed economia ([Q12](open-questions.md)), Elo e classifiche ([Q18, R08](open-questions.md)),
  hosting pubblico e client dedicati ([perimetro del client](client-roadmap.md#perimetro-e-parità-funzionale)).

Il paletto della [rarità](set-base-plan.md#rarità) del Set Base resta valido ed è la prima difesa contro il «pay to win»: una rara può avere
un picco più alto, ma non può essere una comune migliore allo stesso costo.

## Filoni e ordine

| Filone | Tappe | Dipende da | In breve |
|---|---|---|---|
| [Strumenti](#st--strumenti-di-verifica) | ST-1 | C5 | Verifiche a livelli, prima di aggiungere orientamenti e piattaforme |
| [Deploy](#de--deploy-per-giocare-con-gli-amici) | DE-1…DE-3 | C5 | Istanza privata a costo zero, per il proprietario e amici su invito |
| [App](#ap--app-e-client-desktop) | AP-1…AP-3 | DE-1 | Il client web nei contenitori: prova con soglie, pacchetti per gli amici, store solo con l'apertura |
| [Verticale](#ve--tavolo-in-verticale) | VE-1…VE-3 | ST-1 | Duello e FFA col telefono in verticale |
| [Economia](#ec--economia) | EC-0…EC-2 | C5, SB-28 | Due valute, collezione posseduta, jolly, buste e negozio con le sole valute di gioco |
| [Carriera](#ca--carriera-single-player) | CA-0…CA-5 | SB-30, EC-0 | Tutorial, campagna principale a rami con achievement, completamento al 100%, endgame infinito, carriere di Sergio e Duccio |
| [Qualità e igiene](#qi--qualità-e-igiene-della-codebase) | QI-1…QI-3 | chiusura di C, SB, CA, VE e DE (D23); QI-1 anticipata (D24) | Ricognizione dell'intera codebase, qualità dei test e bonifiche prioritarie |
| [PvP](#pv--pvp-e-classifica) | PV-1, PV-2 | EC-1, CA-2 | Mazzi costruiti contro persone, poi classifica del solo duello |
| [Apertura al pubblico](#pu--apertura-al-pubblico) | PU | decisione del proprietario | Registrazione aperta, parere legale e fiscale, acquisti con soldi veri, cosmetici, store |

**Ordine proposto.** Nessun limite al numero di filoni attivi insieme ([D28](#decisioni-del-proprietario) (2)): la regia tiene aggiornate la tabella
«Filoni attivi» dell'[indice](README.md#filoni-attivi) e la «Ripartenza» di ogni piano, perché si sappia sempre che cosa è attivo e come
continuarlo; filoni che girano insieme lavorano su file separati.

1. **Subito dopo C5:** ST-1 e DE-1.
2. **Poi:** AP-1, DE-2 e DE-3, VE-1 → VE-2 → VE-3; in parallelo, come soli documenti, EC-0 e CA-0.
3. **A Set Base trasferito nella partita viva (SB-28) e bot in partita (SB-30):** EC-1, CA-1, CA-2, EC-2, PV-1.
4. **Poi:** CA-3, CA-4, CA-5, AP-2 e le carriere successive.
5. **Dopo la chiusura di C, SB, CA, VE e DE:** QI-1 → QI-2 → QI-3, prima della successiva espansione del prodotto (D23). QI-1, la
   sola ricognizione, è anticipata al 4 dicembre 2026 sulle aree chiuse (D24).
6. **Quando ci sono abbastanza giocatori:** PV-2.
7. **Su decisione del proprietario:** PU, con AP-3.

## Lavori anticipati

Lavori di questa roadmap fatti prima che la sua tappa parta, per [D22](#decisioni-del-proprietario). **Questa tabella è la fonte del loro
stato:** si aggiorna a ogni passo, l'[indice](README.md#stato-corrente) ne riporta solo una riga corta. I documenti di dettaglio stanno nel
[serbatoio delle carriere](design/carriere/README.md) e nell'[identikit](design/set-base/identikit.md).

| Lavoro | Tappa | Stato | Documenti |
|---|---|---|---|
| Storia e dialoghi del tutorial | CA-1 | **Fatto** (10–11 novembre 2026), testo del proprietario; l'epilogo del fallimento è nella sua riga | [scaletta](design/carriere/tutorial.md), [dialoghi](design/carriere/tutorial-dialoghi.md) |
| Identikit dei personaggi | CA, SB-32 | **Tutti e sette approvati:** Spazienzio, Mara e Piera l'11 novembre 2026, Celestina, Beppe, Sergio e Duccio il 12 novembre 2026, prima dei dialoghi della campagna principale; originali di riferimento in git | [identikit](design/set-base/identikit.md) |
| Specifica degli asset del dialogo | CA-0 | **Confermata** dalla fetta verticale (11 novembre 2026) | [specifica](design/carriere/specifica-asset.md) |
| Materiale visivo del tutorial | CA-1 | **Completo e approvato** (11 novembre 2026): 3 sfondi con 2 varianti, 15 ritratti, 3 pose di Grappino, la bici, 2 sagome. Mara e Spazienzio esasperati arrivati il 12 novembre 2026 col giro delle bocche; mara-esasperata rifatta e approvata il 21 novembre 2026 col secondo giro delle bocche, insieme alla bocca di Spazienzio furioso | [fetta](design/carriere/prompt-fetta.md), [tre giri](design/carriere/prompt-tutorial-resto.md) |
| Materiale visivo della campagna principale | CA-2, CA-3 | **Completo e approvato** (21 novembre 2026): 4 ritratti base e 16 espressioni di Celestina, Beppe, Duccio, Sergio e Mara, S1 di giorno, S2 al buio, l'esterno del Dimmi Di Sì, la cantina, la sagoma del padrone. Entrato nel prototipo il 21 novembre 2026 (ritratti, sfondi, sagoma del padrone; restano i ripieghi dell'elenco) | [prompt](design/carriere/prompt-principale.md), [elenco](design/carriere/illustrazioni.md#campagna-principale) |
| Nome del bar | CA | **Deciso** (11 novembre 2026): Il Serraglio, insegna «BAR IL SERRAGLIO»; resta se farne il titolo del gioco | [flavour](design/set-base/flavour.md#il-mondo) |
| **CA-0a** Prototipo delle carriere | CA-0 | **Chiuso** (12 novembre 2026), dopo undici fasi (A–K): formato delle storie e convertitore, controllo del grafo, lettore di scene con maglia, bocche, entrate di lato e due in scena, bacheca di feltro viva, banco della fluidità. Resta nel repository per provare le storie nuove. **Aperti:** la prova su un telefono vero; le due immagini del secondo giro delle bocche, approvate il 21 novembre 2026, sono adottate dal prototipo | [chiusura](design/carriere/prototipo.md#chiusura), [prototipo](design/carriere/prototipo.md), [proposta della Fase A](design/carriere/prototipo-fase-a.md), [rapporto della Fase B](design/carriere/prototipo-fase-b.md), [rapporto della Fase C](design/carriere/prototipo-fase-c.md), [rapporto della Fase D](design/carriere/prototipo-fase-d.md), [rapporto della Fase E](design/carriere/prototipo-fase-e.md), [rapporto della Fase F](design/carriere/prototipo-fase-f.md), [rapporto della Fase G](design/carriere/prototipo-fase-g.md), [rapporto della Fase H](design/carriere/prototipo-fase-h.md), [rapporto della Fase I](design/carriere/prototipo-fase-i.md), [rapporto della Fase J](design/carriere/prototipo-fase-j.md), [rapporto della Fase K](design/carriere/prototipo-fase-k.md) |
| Storia della campagna principale | CA-2, CA-3 | **Scaletta 0.3.7** (20 novembre 2026): «Il Serraglio chiude», con Sergio proprietario segreto (spunto del proprietario), rivelato alla fine; tre atti a rombi, cinque fili fra le linee, quattro sconfitte segrete che aprono un ramo, finali, segreti, ganci verso le buste. **Mockup del grafo** nel prototipo, provato e approvato dal proprietario: lunghezza e complessità vanno bene, sconfitte segrete, il cerchio a evidenziatore sul nodo «sei qui». **Dialoghi:** **atto I riscritto dal proprietario** (19 novembre 2026), con le correzioni di coerenza della regia; **atto II riscritto dal proprietario** (19 novembre 2026), con le correzioni approvate e quelle della [revisione di coerenza](design/carriere/coerenza-principale.md); **atto III riscritto dal proprietario** (20 novembre 2026), dai suoi appunti messi in forma dalla regia, con i finali F1–F3, i segreti S1 e S2, gli achievement e l'ultima partita a catena contro Sergio. **Dialoghi completi.** **Mockup alla 0.3.7 con i dialoghi veri** (20 novembre 2026): il prototipo legge `principale-dialoghi.md` e la campagna si gioca da cima a fondo sulla bacheca, catena di III5 compresa; le espressioni e gli sfondi senza immagine ripiegano su quelli del cast, con le [domande aperte](design/carriere/mockup-principale.md#aggiornamento-alla-037-con-i-dialoghi-veri) | [scaletta](design/carriere/principale.md), [mockup del grafo](design/carriere/mockup-principale.md), [dialoghi](design/carriere/principale-dialoghi.md) |
| Epilogo del tutorial | CA-1 | **Fatto** (20 novembre 2026): stesura della regia approvata dal proprietario, battute al Dimmi Di Sì per chi raggiunge gli amici. I due test del prototipo che si aspettavano l'epilogo vuoto si allineano col mockup alla 0.3.7 | [dialoghi](design/carriere/tutorial-dialoghi.md#epilogo-del-fallimento--il-virgin-cuba-libre) |

**CA-0a, il prototipo.** È il primo pezzo di [CA-0](#ca--carriera-single-player) anticipato, in una cartella sua fuori da
`client-web`: definisce il formato dei dati delle carriere (nodi, scelte, segni, condizioni, battute), un convertitore dalle storie in
markdown, un lettore di scene con gli asset veri, la mappa dei rami, partite simulate con «vinci» e «perdi», una mini-carriera finta a
rombi e il controllo automatico del grafo. Formato, convertitore e controllo potranno passare in CA-0; il resto
non diventa il client, ma il prototipo resta nel repository, funzionante, per provare le storie nuove.

## ST — Strumenti di verifica

Il giro completo delle verifiche del client dura già 41:43 con `-Parallel 4` ([C4-1c](client-c4-plan.md#c4-1c--verifiche-più-veloci)), su due
viewport più una terza per due verifiche. Ogni orientamento o piattaforma in più lo moltiplicherebbe.

**ST-1 Verifiche a livelli.** Tre livelli:

1. **Geometria fuori dal browser:** sovrapposizioni, dimensioni minime, aree sicure e leggibilità calcolate dalle funzioni pure della
   disposizione, come test unitari in Node, per tutte le viewport e gli orientamenti. Secondi, non minuti.
2. **Giri nel browser per blocco:** un caso per flusso e per orientamento (duello, FFA, mira, una risoluzione), scelti in base ai file cambiati.
3. **Matrice completa** solo a fine tappa, come la [matrice di fine C4](client-c4-plan.md#matrice-completa-di-fine-c4).

**Completamento verificabile:** tempo del giro per blocco misurato prima e dopo; nessun controllo indebolito, con gli stessi contatori
di casi visti e un difetto introdotto apposta ancora rilevato.

## DE — Deploy per giocare con gli amici

Piano di DE-1: [de-plan.md](de-plan.md) (approvato il 2 dicembre 2026).

Pubblico: il proprietario e amici su invito ([D2](#decisioni-del-proprietario)). Costo zero, anche con un indirizzo provvisorio senza dominio ([D3](#decisioni-del-proprietario)).

**DE-1 Istanza privata.** Un container con server e client web statico; SQLite su un volume persistente; HTTPS; account creati dal
proprietario, quindi registrazione chiusa e niente server di posta; backup del file SQLite; rilascio dal ramo `main` con uno script.
Prima di esporre il servizio, un ricontrollo di sicurezza mirato: l'autorizzazione dei comandi è stata trattata nella base I22
([debito tecnico](technical-debt.md)), restano da guardare codici di verifica, limiti ai tentativi di accesso, credenziali di
amministrazione e log.

**Prova umana del client** ([D1 del piano C5](client-c5-plan.md#decisioni-del-proprietario), 26 novembre 2026): le prime partite con gli amici sostituiscono la prova umana C tolta da C5; dopo di esse si decide O19 (sequenza velocizzata) e si correggono i ritorni (D1).

**Rimandati da C4 al primo client servito in rete,** quindi da fare in DE-1 (decisioni del proprietario dell'11 novembre 2026):

- **Peso e caricamento degli asset:** compressione e caricamento mirato, il punto 2 di [C4-8b](client-c4-plan.md#c4-8b--prestazioni-e-budget)
  («rimandiamolo a quando il client vivrà da qualche parte che non sia il locale»); per un client online il peso torna da valutare (D9
  del piano C4, rivista). Vale anche per gli asset delle carriere, che oggi pesano 0,5–0,6 MB a ritratto.
- **Dichiarazione sulle immagini generate e relative stringhe** nel client, rimandate in [C4-9](client-c4-plan.md#c4-9--consolidamento-e-giudizio-del-proprietario)
  («Rimanda (b)»).

Hosting: **host da scegliere** dopo la [misura del server](reports/de/de-misura.md), con costo e spesa da rivedere ([DP8](de-plan.md#decisioni),
[D28](#decisioni-del-proprietario) (1)); la proposta aggiornata è in [de-host.md](reports/de/de-host.md). Le strade valutate all'inizio, da riverificare perché le
offerte gratuite cambiano:

- **Strada principale:** una VM gratuita sempre accesa (per esempio Oracle Cloud «Always Free», ARM), con un sottodominio gratuito
  (DuckDNS, nip.io o sslip.io) e Caddy per il certificato. Limiti: carta di credito chiesta per la sola verifica; le macchine gratuite
  inattive a lungo possono essere riprese.
- **Ripiego:** il PC del proprietario esposto con un tunnel, Tailscale Funnel (indirizzo fisso `*.ts.net`) o Cloudflare quick tunnel
  (indirizzo che cambia a ogni avvio). Gratuito, con HTTPS e WebSocket, ma si gioca solo a PC acceso.
- **Escluse:** le piattaforme che spengono il servizio quando è inattivo o che non hanno disco persistente gratuito, perché partite
  e connessioni vivono nel processo.

**DE-2 Due ambienti.** «Vivo», con la partita del regolamento vigente, e «bozza» (profilo `bozza`, [avvio](setup.md#avvio-con-la-bozza-del-set-base-sb-8))
finché il Set Base è in bilanciamento; dati separati.

**DE-3 Ritorni dei tester.** Le partite giocate online restano nell'archivio e si esportano per il bilanciamento; un modo semplice per
segnalare un problema legato a una partita (il suo identificativo e una nota).

## AP — App e client desktop

**Giudizio della regia (10 novembre 2026).** Il client web è una base credibile per app e desktop. Il tavolo è disegnato su WebGL come un
gioco 2D; precedenti come Duelyst (gioco di carte HTML5 su Steam dentro Electron), Vampire Survivors e CrossCode hanno seguito questa
strada. La qualità percepita viene da illustrazioni, animazioni, suono e ritmo più che dal motore. Wrappare non basta da solo: restano
acquisti nelle app, regole degli store, prestazioni sulle WebView economiche, ciclo di vita dell'app (background, rete, audio su iOS),
aree sicure e orientamento.

**AP-1 Prova dei contenitori,** con soglie decise prima: Capacitor su Android (e iOS se c'è un Mac o una build in cloud gratuita), Tauri o
Electron su desktop. Si misurano fluidità, risposta al tocco (oggi 116 ms con deroga su iPhone, [C0](reports/client-c0-r5-procedure.md#esiti)),
memoria, ripresa dal background, riconnessione, peso e audio. **Esito:** una decisione, avanti con il web o valutare un client nativo.

**AP-2 Pacchetti per gli amici,** a costo zero: APK Android installato a mano, installabile desktop, su iPhone la versione web aggiunta
alla schermata Home a tutto schermo. Il contenitore blocca il landscape (o accoglie il verticale, VE) e recupera lo spazio della barra del
browser ([O28](client-roadmap.md#osservazioni-registrate-durante-c4)).

**AP-3 Store,** solo con l'apertura al pubblico: account sviluppatore Apple (99 $/anno) e Google Play (25 $ una volta), probabilità delle
buste pubblicate, acquisti tramite i sistemi di Apple e Google.

**Quando valutare un client nativo (per esempio Unity):** tavolo 3D, console, oppure AP-1 che fallisce le soglie dopo una
semplificazione mirata. Sarebbe una riscrittura del client; server, regole, protocollo e asset restano.

## VE — Tavolo in verticale

Riapre la decisione del gate C0 «landscape obbligatorio con richiesta di rotazione»; all'avvio di VE-1 la
[roadmap del client](client-roadmap.md) la registra con la motivazione. Le altre schermate ammettono già il verticale (D7 di C2b).
Viene dopo ST-1, per non raddoppiare i tempi delle verifiche, e meglio prima di AP-2.

**VE-1 Mockup,** come R1: duello e FFA in verticale, giudicati dal proprietario sul telefono prima di scrivere codice.

**VE-2 Duello in verticale.** Avversario in alto, giocatore in basso, mano a ventaglio sul fondo, mira trascinando verso l'alto; testo
completo a richiesta per le carte sovrapposte.

**VE-3 FFA in verticale** con gli avversari che scorrono ([D12](#decisioni-del-proprietario)): una fila compatta sempre visibile con tutti gli
avversari (volto, salute, uno o due stati) e sotto l'avversario aperto, che si cambia scorrendo o toccando la fila. La freccia di mira
punta al volto nella fila; durante la risoluzione il colpo si vede sulla fila o la scena apre l'avversario colpito. La rotazione a
partita in corso ridispone il tavolo senza perdere la selezione.

## EC — Economia

**Decisioni prese:** due valute ([D10](#decisioni-del-proprietario)), una «scarsa» che si guadagna anche solo giocando, così il gioco resta free to
play, e una «forte» che si compra con soldi veri o si vince in modi più ostici. Nomi a tema da trovare: esempi del proprietario sono
tappi di bottiglia e denti rotti. La valuta forte è l'unica cosa comprabile che incide sul gioco: buste, non jolly né starter avanzati ([D9](#decisioni-del-proprietario), [E11](ec-plan.md#decisioni) (2)).
I soldi veri restano fuori dall'implementazione fino all'apertura al pubblico. Jolly sì, unico ogni 10 buste e dalle tappe, mai personaggi ([D8](#decisioni-del-proprietario), [E10](ec-plan.md#decisioni) (1), [modello 1.0, §2](economia/modello.md#2-sistema-scelto-d)).
Cosmetici molto più avanti.

**EC-0 Progetto dell'economia: chiuso il 1 dicembre 2026**, con [modello 1.0](economia/modello.md), [consegne a CA-0f ed EC-1](economia/consegne.md) e [misure di chiusura](reports/ec/ec-0d.md) secondo [E10](ec-plan.md#decisioni); i punti seguenti descrivono il mandato iniziale, precisato e superato dove indicato dal modello:

- **Entrate e uscite** di ogni valuta; prezzi di buste, starter avanzati e jolly.
- **Buste:** carte per rarità, garanzia minima di rare, due personaggi da booster.
- **Jolly,** da bilanciare fra quattro fonti candidate: dentro le buste al posto di una carta, con garanzia ogni N buste; dai doppioni
  oltre le 2 copie utili (R02), convertiti in frammenti, che sono anche la protezione dai doppioni; dalle tappe importanti della
  carriera; con la valuta forte, solo dopo le simulazioni e con prezzo alto o limite, perché vuol dire comprare la carta esatta.
- **Rarità P dei personaggi** ([D137 del Set Base](set-base-decisioni.md#decisioni-del-proprietario)): «funziona un po' come la mythic rarity di mtga»; frequenza nelle buste e jolly propri da progettare qui.
- **Tetti contro farming e inflazione:** ricompense giornaliere o decrescenti, decise dal server.
- **Obiettivo free to play misurabile:** per esempio un mazzo da classifica in N settimane di gioco normale.
- **Simulatore,** con la stessa cultura del banco di misura: guadagno medio per giorno, tempo per ogni traguardo.
- **Niente scambi fra giocatori** almeno all'inizio (truffe, commercio di account).

**EC-1 Collezione posseduta e registro dei movimenti.** Inventario per account, con gli starter base dati alla registrazione; valute
come movimenti (chi, quanto, perché, da dove), non come saldo; valuta forte guadagnata e comprata tenute separate fin da subito, per
rimborsi, storni e norme che le trattano in modo diverso; modello dati pronto anche per i cosmetici. **Tocca le regole:** R02 e le
modalità dovranno dire che un mazzo usa le carte possedute; l'accesso all'intero catalogo resta per test, bozza e strumenti (Q12).

**EC-2 Negozio con le valute di gioco:** buste e mercato del [modello 1.0](economia/modello.md); starter avanzati e jolly non si vendono ([E11](ec-plan.md#decisioni)); probabilità delle buste dichiarate fin da ora. Con EC-2 si accende il limite dei mazzi alle carte possedute.

**Punti critici.** «Pay to win» nella classifica, se le carte che contano si comprano: lo limitano il paletto della rarità, i jolly e
l'obiettivo free to play. Un'economia generosa nel single player senza tetti si svaluta. I soldi veri trasformano il progetto in
un'attività con aspetti fiscali e legali (sotto, [PU](#pu--apertura-al-pubblico)).

## CA — Carriera single player

**Decisioni prese:**

- **Tutorial,** poi una carriera contro il computer in cui si guadagnano carte e valuta.
- **Sblocchi:** il PvP a circa un terzo della campagna principale; gli starter avanzati lungo il percorso, non necessariamente insieme
  al PvP ([D5](#decisioni-del-proprietario)).
- **Avvincente da sola,** perché chi non vuole il PvP possa giocare solo quella; completarla al 100% richiede grind o acquisti ([D6](#decisioni-del-proprietario)).
- **Endgame infinito** per guadagnare valuta.
- **Più storie e più carriere** nel tempo ([D7](#decisioni-del-proprietario)): per il Set Base tutorial lineare, principale a rami e due
  secondarie, di Sergio e di Duccio ([D16, D17](#decisioni-del-proprietario)).
- **La FFA ha molto spazio nella carriera** ([D4](#decisioni-del-proprietario)), anche con varianti narrative come «ce l'hanno tutti con te» ([D11](#decisioni-del-proprietario)).
- **Una storia comica fa da filo conduttore,** con liti fra i personaggi, non una lista di partite ([D13](#decisioni-del-proprietario)).
- **Il giocatore è sé stesso e non parla mai** ([D14](#decisioni-del-proprietario)): a ogni incontro un frequentatore del bar prende le sue
  parti, ed è il personaggio che gioca, con un mazzo salvato di quel personaggio.
- **Racconto in stile visual novel,** con più testo ma senza esagerare, e dialoghi sempre saltabili, soprattutto quando si ritenta
  ([D15](#decisioni-del-proprietario)).

**Come si racconta: conseguenze di D13–D15** (ragionamento della regia, 10 novembre 2026).

- **Il personaggio lo sceglie la storia, il mazzo il giocatore.** Ogni incontro fissa l'alleato e l'avversario; il giocatore sceglie uno dei
  suoi mazzi salvati per quell'alleato, o lo starter se non ne ha. È la modalità open contro computer, con personaggi e avversario decisi
  dalla carriera.
- **Gli sblocchi diventano racconto.** La prima volta che un personaggio prende le parti del giocatore può consegnargli il suo starter: lo
  sblocco degli avanzati lungo il percorso ([D5](#decisioni-del-proprietario)) diventa una scena. Non si comprano ([E11](ec-plan.md#decisioni)).
- **Alleati e avversari si scambiano i ruoli.** Chi ti difende in un capitolo può attaccare briga nel successivo: è il motore delle liti fra
  personaggi. Lo stesso personaggio dalle due parti del tavolo va evitato o giustificato con una battuta.
- **Le scelte restano mute.** Un protagonista muto non ha risposte da scegliere: la scelta è *con chi* andare, quando due personaggi si
  offrono, ed è quella che ramifica il percorso ([D16](#decisioni-del-proprietario)). Niente dialoghi a rami.
- **Coerente con il 100% ([D6](#decisioni-del-proprietario)).** Il percorso principale si completa con lo starter di ogni alleato; le sfide del
  100% chiedono mazzi migliori per ciascun personaggio, quindi collezione, tempo o valuta forte.
- **La scena di dialogo è un pezzo nuovo del client:** ritratti con espressioni, nome di chi parla, avanzamento, salto delle scene già viste e
  di tutte al ritentare, magari la cronologia delle battute. Va nella shell React/HTML, non nel tavolo Pixi, che costa meno anche nelle
  verifiche, e regge bene anche in verticale (VE). I testi stanno nei dati della carriera, non nel codice, anche in vista di traduzioni.
- **Costo:** i ritratti con più espressioni per personaggio sono illustrazioni in più rispetto a quelle delle carte (SB-32); la scrittura è
  tempo del proprietario, con stesure e varianti della regia segnate come tali.

**Rami, rigiocabilità e achievement: conseguenze di D16–D19** (ragionamento della regia, 10 novembre 2026).

- **Rami che si riuniscono.** La mappa è a rombi: i rami si dividono e si ritrovano nei capitoli chiave. Le scelte lasciano *segni* (chi ti è
  amico, chi ce l'ha con te) che cambiano battute e incontri successivi senza duplicare la storia; i contenuti crescono in modo lineare, non
  esponenziale. Alcune scelte chiudono altri rami: per vederli tutti si rigioca la carriera.
- **Sblocchi garantiti su ogni percorso.** Lo sblocco del PvP e i tre starter avanzati stanno su tutti i percorsi, nei capitoli dove i rami si
  riuniscono o con incontri garantiti. Solo su certi percorsi: boss segreti, superboss, ricompense extra.
- **Sconfitte.** Di norma si ritenta lo stesso incontro, coi dialoghi saltabili; ogni tanto una sconfitta apre un altro ramo invece di fermare.
- **Rigiocare senza rompere l'economia.** Ricompense piene solo alla prima vittoria di ogni incontro, ridotte dopo. Un nuovo giro azzera solo
  la storia: collezione, sblocchi e rami già esplorati restano sull'account.
- **Achievement come guida alla scoperta.** Dicono quali rami, boss segreti e obiettivi mancano, con indizi su come arrivarci, scritti nel
  tono del gioco e progressivi (prima vago, poi più chiaro). Si calcolano dagli stessi dati della carriera (nodi, segni, condizioni) e dagli
  esiti delle partite in archivio, lato server. Ricompense una tantum, quindi niente farming. Gli achievement nascosti restano «???» finché
  non arriva un indizio. Possono coprire anche collezione, FFA e, più avanti, PvP; un giorno si possono rispecchiare in quelli degli store.
- **Ordine di grandezza di partenza,** da correggere scrivendo le storie: principale con 15–20 incontri per giro e 30–40 nodi in tutto;
  secondarie con 8–12 nodi.

**CA-0 Motore e formato delle carriere** ([piano](ca-plan.md), avviato il 20 novembre 2026 per D22: formato, strumento e pacchetti chiusi il 21 novembre 2026; modificatori dopo SB-28, chiuso il 24 novembre 2026; motore dopo SB-30 ed EC-0; client avviato dopo C5, il 30 novembre 2026, in fasi G0–G7; **CA-0 chiusa** il 4 dicembre 2026, [DC38](ca-plan.md#decisioni)). Ogni carriera è un pacchetto di dati con un documento e una versione, come
[`docs/sets/base.md`](sets/base.md) per le carte. È un grafo: incontri come nodi (alleato e avversario, personaggi e mazzi, duello o FFA,
modificatori, testi e dialoghi, ricompense), scelte come archi, segni lasciati dalle scelte e condizioni sui nodi (rami presi, segni,
obiettivi secondari come «vinci con Mara in meno di N round»), più gli achievement con i loro indizi. Niente linguaggio di scripting: bastano
segni e condizioni. Un controllo automatico, come `check-rules.py` per le carte, verifica che ogni nodo sia raggiungibile, che non ci siano
vicoli ciechi, che PvP e starter avanzati stiano su ogni percorso e che ogni boss segreto e ogni achievement abbiano almeno un percorso; il
banco dei bot misura la difficoltà dei singoli incontri. Una nuova storia è contenuto, non codice, e può uscire con un'espansione. I **modificatori di incontro** sono deroghe alle regole: il regolamento li definisce come sistema, e il
documento della carriera elenca quelli concreti, con la stessa precedenza fra regolamento e set di R00. Fra i modificatori ci sono le
regole con cui i bot della FFA scelgono i bersagli. Di norma non si accaniscono tutti sul giocatore né si ignorano fra loro; «ce l'hanno
tutti con te» è una variante dichiarata.

**CA-1 Tutorial** ([piano](ca-plan.md#ca-1--tutorial), DC40 e DC41: cancello per i nuovi account, indizi detti dall'alleato, computer Facili in tutte e tre le partite, partite costruite perché il giocatore non perda né pareggi quasi mai (mazzo dell'avversario composto, a copione dove la lista non basta), last resort nella partita 2 col mazzo corto; vittorie valide coi fatti di prima vittoria (DC42); la scaletta qui sotto è quella di partenza): tre partite guidate: duello con Mara contro Spazienzio, duello con Spazienzio contro
Piera, FFA a tre col personaggio scelto in silenzio fra i due. Insegnano costi e precedenza, bound, V e annullamento, FFA e last resort, e
sbloccano i due starter base; il tutorial si chiude con la risposta del giocatore ai messaggi della combriccola, che lo completa o lo fa
fallire. Scaletta e dialoghi in [carriere/tutorial.md](design/carriere/tutorial.md), dentro il
[serbatoio delle carriere](design/carriere/README.md). **Già pronto, in anticipo sulla tappa:** il materiale visivo del tutorial (sfondi,
ritratti, sprite), approvato l'11 novembre 2026 secondo la [specifica degli asset](design/carriere/specifica-asset.md); resta da costruire
la scena di dialogo nel client, con CA-0.

**CA-2 Campagna principale, primo terzo:** fino allo sblocco del PvP, con i primi starter avanzati. Per gli amici invitati serve un modo
per saltarla.

**CA-3 Resto della campagna e 100%.** Su due livelli: il percorso principale si completa con le carte che la carriera stessa dà, se si gioca
bene; il 100% (stelle, sfide extra, boss difficili, superboss finale) chiede una collezione migliore, quindi tempo o valuta forte. La
difficoltà viene da bot più bravi e mazzi più forti, misurata col banco prima della prova umana, mai da bot che vedono informazioni nascoste.
**L'unica eccezione è il superboss finale, che può barare** ([D11](#decisioni-del-proprietario)); la raccomandazione della regia è che bari
apertamente, con modificatori dichiarati e mostrati al tavolo (per esempio «vede la tua mano», «pesca due volte»), così resta una sfida e
non un inganno.

**CA-4 Endgame infinito:** corsa a tappe con modificatori e una sconfitta che la chiude; sfide giornaliere e settimanali; scala contro bot
sempre più forti. Ricompense con i tetti di EC-0.

**CA-5 Carriere secondarie di Sergio e Duccio** ([D17](#decisioni-del-proprietario)). Nella principale i due personaggi da booster si fanno
«annusare», come avversari o comparse, ma non si giocano. Chi trova il personaggio in una busta sblocca la sua mini-carriera: è anche
l'incentivo a comprare buste. Dipende da EC-2 (buste) e da CA-0. Per trovarli in un tempo ragionevole, buste speciali con un personaggio
non ancora posseduto come rara, offerte finché ne restano ([D20](#decisioni-del-proprietario)). Al primo personaggio il giocatore riceve il mazzo di prova completo, conforme a R02 ([modello 1.0, §3](economia/modello.md#3-buste-e-personaggi);
E7, E9, E10).

**Punti critici.** Tutta la carriera dipende dalla qualità dei bot, quindi da SB-30 e probabilmente da più livelli di difficoltà. Il costo vero
è il contenuto: scrittura, illustrazioni degli avversari, bilanciamento degli incontri. La CLI permette di giocare in automatico, quindi le
ricompense vanno protette dal farming lato server.

## QI — Qualità e igiene della codebase

**Collocazione ([D23](#decisioni-del-proprietario)):** dopo la chiusura delle tappe previste dei filoni C (fino a C5), SB, CA,
VE e DE. Si pianifica ora il filone; ricognizione completa e bonifiche si svolgono allora, sul codice risultante. Il piano di
dettaglio si scrive all'avvio. Questa previsione non avvia lavori né verifiche sui blocchi in corso, compreso SB-17.
**Anticipo di QI-1 ([D24](#decisioni-del-proprietario)):** la ricognizione senza correzioni parte il 4 dicembre 2026, dopo la chiusura
di C5, del Set Base e di CA-0, sulle aree chiuse; economia (EC-1) e deploy (DE) vi entrano come censimento parziale, da riprendere alla
loro chiusura. QI-2 e QI-3, che cambiano codice e test, restano dove li mette D23. Il rapporto di QI-1 propone il piano di dettaglio.
QI-1 è consegnata e accettata lo stesso giorno: [rapporto](reports/qi/qi-1.md) con 102 rilievi, piano proposto di QI-2 e QI-3 e
domande al proprietario. **QI-3a** (sicurezza del filo, con i test di QI-2c) è anticipato prima dell'esposizione di DE ([D25](#decisioni-del-proprietario)); consegnato e accettato il 5 dicembre 2026 ([rapporto](reports/qi/qi-3a.md), [D26](#decisioni-del-proprietario)).

**Obiettivo:** ridurre il debito accumulato fra i filoni e rendere attendibile la rete di verifiche. La ricognizione copre server,
client, bot, simulazioni, script e relativa documentazione; gli interventi procedono in blocchi piccoli, con priorità e perimetro
espliciti. La lunghezza di un file o una preferenza di stile, da sole, non giustificano una riscrittura.

**QI-1 Ricognizione senza correzioni.** Censire duplicazioni, percorsi provvisori o superati, responsabilità confuse, dipendenze
inutili, gestione degli errori e incoerenze documentali. Ogni rilievo riporta evidenza sul codice corrente, conseguenza, priorità
e intervento proposto. I censimenti storici, incluso il [debito tecnico](technical-debt.md), sono indizi da verificare.

**QI-2 Qualità dei test.** Riesaminare prima le aree critiche e campioni rappresentativi delle altre, estendendo l'esame dove
emergono problemi: comportamenti scoperti, asserzioni deboli, attesi calcolati dallo stesso algoritmo verificato, dipendenze
dall'ordine di esecuzione e accoppiamento a dettagli interni. Per i test rivisti, provare che un errore deliberato nel comportamento
richiesto faccia fallire il test per il motivo giusto e che una riorganizzazione interna a comportamento invariato resti ammessa.
Restano motivate le verifiche interne che proteggono contratti di architettura, isolamento o riproducibilità, inclusi i confronti
byte per byte delle simulazioni dove prescritti.

**QI-3 Bonifiche prioritarie.** Attuare gli interventi a maggior beneficio in blocchi circoscritti, con verifiche scelte dalla
[tabella delle aree](aree-protette.md) e confronto con una base stabile. Per il gioco, gli attesi si fondano su regolamento e set:
fotografare l'output corrente non ne dimostra la correttezza. Le discrepanze si trattano esplicitamente prima del refactoring;
nessun atteso, soglia o protezione si allenta per ottenere il verde. Le nuove scoperte entrano nell'elenco prioritario, senza
allargare automaticamente il blocco in corso.

**Criteri di chiusura del primo ciclo:**

- Tutte le aree della codebase sono state censite; i test dei comportamenti critici sono stati riesaminati e sono dichiarati
  campioni esaminati, estensioni e limiti della revisione delle altre aree.
- I rilievi prioritari sono stati trattati; quelli rinviati hanno motivazione e rischio residuo espliciti, sottoposti al
  proprietario. L'elenco del lavoro residuo è circoscritto e identificato, senza una pulizia aperta a tempo indefinito.
- Le bonifiche hanno superato le verifiche pertinenti; per i test rivisti ci sono evidenze che rilevino gli errori deliberati
  e ammettano le riorganizzazioni interne che conservano il comportamento, senza indebolire i contratti protetti.
- Documentazione corrente e codice risultano coerenti nei punti esaminati; sono dichiarati gli eventuali limiti non verificati.

**Nel frattempo:** ogni blocco continua a correggere i difetti scoperti, mantenere attendibili i test, eliminare il codice reso
obsoleto dalla propria modifica e annotare il debito più ampio. ST-1 mantiene la propria collocazione; le verifiche necessarie
prima di esporre il servizio restano in DE. QI non rinvia queste responsabilità.

## PV — PvP e classifica

**PV-1 PvP con mazzi costruiti e sfide fra amici.** Oggi open PvP non esiste (R01): serve una modifica del regolamento, coi mazzi conformi a
R02 e alla collezione posseduta. Lo sblocco viene dalla carriera, con deroga per gli amici invitati. Quick resta com'è; le categorie base e
avanzata di SB-29 e gli starter posseduti decidono i personaggi ammessi.

**PV-2 Classifica del solo duello** ([D4](#decisioni-del-proprietario)). La FFA resta fuori dalla classifica, per alleanze tacite,
accordi fra amici in coda e giocatori già persi che decidono chi vince. Raccomandazione della regia: Glicko-2, un Elo migliorato; ai
giocatori si mostrano fasce con nomi a tema e stagioni con un azzeramento parziale, mentre il numero preciso resta nascosto. Risponde alle
domande di [R08](open-questions.md): niente bot nelle partite classificate; da decidere forfait e pareggio da riavvio. **Si apre solo quando ci
sono abbastanza giocatori** perché le attese siano brevi e il rating abbia senso; la soglia è da decidere.

## PU — Apertura al pubblico

Solo su decisione del proprietario ([D2](#decisioni-del-proprietario)). Comprende:

- **Registrazione e sicurezza:** registrazione aperta con email (server di posta), dominio, protezioni d'accesso, privacy e condizioni d'uso.
- **Parere legale e fiscale prima dei soldi veri.** Buste a sorpresa comprate con denaro: vietate in Belgio e discusse altrove,
  probabilità obbligatorie sugli store, indicazione PEGI. Principi europei sulle valute virtuali: prezzo reale chiaro, tutela dei minori.
  Poi IVA europea sui servizi digitali, commissioni degli store, rimborsi e storni, assistenza.
- **Prodotto:** acquisto della valuta forte, negozio completo, cosmetici, store (AP-3).

## Rischi trasversali

- **Scala.** Ogni filone è un prodotto a sé; le grandi produzioni reggono questo schema con squadre che producono contenuti di continuo.
  Ogni fase deve essere giocabile anche se le successive non arrivano.
- **Numero di giocatori.** Il PvP, e ancora di più la classifica, hanno senso solo con abbastanza persone online; la carriera deve reggere da sola.
- **Rarità e congelamento del set.** Le rarità del Set Base decidono quanto è difficile ottenere una carta. Cambiarle dopo SB-24 costerebbe
  molto di più: vedi la [domanda aperta](#domande-aperte) sulle linee guida delle buste.

## Decisioni in vigore

Una riga per punto, dal registro qui sotto e dagli altri registri che lo precisano (E del [piano economia](ec-plan.md#decisioni), DC del
[piano carriere](ca-plan.md#decisioni), DP del [piano deploy](de-plan.md#decisioni)); «D» qui è il registro della roadmap. Il registro
prevale. Non compaiono le decisioni esaurite.

- Pubblico: il proprietario e amici su invito; apertura al pubblico più avanti, su sua decisione (D2).
- Costo e host da rivedere con la scelta dell'host: il costo zero e l'host Oracle non sono più vincoli fissi (D3, D28 (1), DP8).
- Classifica solo per il duello; la FFA per divertimento e molto usata nella carriera (D4).
- PvP sbloccato a circa un terzo della campagna principale, non per forza con gli starter avanzati (D5).
- Carriera avvincente, giocabile senza PvP, 100% con grind o valuta forte (D6); più storie e carriere nel tempo (D7).
- Jolly sì, con le regole del modello 1.0: unico ogni 10 buste e dalle tappe, mai personaggi (D8, E5, E10).
- Soldi veri fuori dall'implementazione; la valuta forte compra buste, non jolly né starter avanzati; cosmetici molto più avanti (D9,
  E11 (2)).
- Due valute, tappi e denti (D10, E2).
- Superboss finale che può barare; varianti narrative nella FFA (D11). FFA in verticale con gli avversari che scorrono (D12).
- Storia comica come filo; carriere: tutorial, principale del Set Base, due secondarie di Sergio e Duccio sbloccate trovandoli nelle
  buste (D13, D17).
- Il giocatore è sé stesso e non parla; un frequentatore del bar prende le sue parti col suo mazzo (D14); nel tutorial l'alleato gioca
  solo il suo starter (DC40).
- Stile visual novel, dialoghi sempre saltabili (D15); mappa a rami, ricompense piene alla prima vittoria, ridotte dopo (D16, DC33).
- Starter avanzato come ricompensa la prima volta che il personaggio prende le parti del giocatore (D18); achievement come guida (D19).
- Buste personaggio per Sergio e Duccio con le regole del modello 1.0, §3 (D20, E7, E9, E10); battute neutre sul genere (D21).
- Lavoro anticipato sulle carriere ammesso se non tocca i piani in corso (D22).
- QI dopo la chiusura dei filoni (D23, D26 (3)); QI-1 e QI-3a anticipati e chiusi (D24, D25 (2), D26); QI-R41 lavoro da fare del Set
  Base (D25 (1)); la domanda su R01 2.5 è decisa da DC39.
- Censimento e pulizia delle decisioni (QI-D, QI-Dp); nessuna riga di registro si cancella, ogni registro ha in testa le decisioni in
  vigore (D27).
- Nessun limite al numero di filoni attivi: la regia tiene aggiornati «Filoni attivi» dell'[indice](README.md#filoni-attivi) e la
  «Ripartenza» di ogni piano (D28 (2)).
- Nomi degli starter: se ci sono, quello di Spazienzio è «Pazienza finita» (D39 del Set Base); se debbano esserci resta un lavoro del
  Set Base (D28 (3)).

## Decisioni del proprietario

Del 10 novembre 2026, nella conversazione che ha prodotto questa roadmap, salvo dove indicato. Colonna «Stato» aggiunta dalla pulizia
[QI-Dp](reports/qi/qi-dp.md) del 5 dicembre 2026, con i rilievi del [censimento QI-D](reports/qi/qi-d.md#roadmap-del-prodotto-d1d26):
«in vigore», «superata» o «in parte superata da …», «precisata da …» (la decisione resta e un'altra la completa), «esaurita» (compiuta
o scaduta), «da rivedere»; «dedotta, da confermare» dove nessuna riga lo dice e la prova è nel censimento. «punto n» è il punto della
riga che supera, come nel [registro del Set Base](set-base-decisioni.md). Chi supera una decisione ne aggiorna lo Stato nello stesso
commit.

| # | Decisione | Stato |
|---|---|---|
| D1 | Il deploy, e con lui questa roadmap, parte dopo la fine del client (C5), «per non avere troppa carne al fuoco e non interferire con lo svolgimento dei piani in corso». Le prove umane dei piani in corso le fa il proprietario; ritorni arrivati dopo si correggono dopo. | esaurita: C5 chiusa il 30 novembre 2026; eccezione D22 |
| D2 | Per ora solo il proprietario e amici su invito; l'apertura al pubblico più avanti. | in vigore |
| D3 | Costo zero se possibile, anche con un indirizzo provvisorio senza dominio. | da rivedere con la scelta dell'host (D28 (1)) |
| D4 | Classifica solo per il duello; la FFA è per divertimento e verrà usata ampiamente nella carriera. | in vigore |
| D5 | Il PvP si sblocca a circa un terzo della campagna principale, non necessariamente insieme agli starter avanzati. | in vigore |
| D6 | La carriera deve essere avvincente e soddisfacente, giocabile anche senza mai fare PvP, e abbastanza difficile da chiedere grind o acquisti di valuta forte per il 100%. | in vigore |
| D7 | Prevedere più storie e più carriere, scritte via via. | in vigore |
| D8 | Jolly sì; da decidere come e dove si ottengono, anche se con la valuta forte. | precisata da E5 ed E10 ([modello 1.0](economia/modello.md), §2) |
| D9 | Soldi veri fuori dall'implementazione; la valuta forte sarà l'unica cosa comprabile con soldi veri che incide sul gioco (buste e forse jolly). Cosmetici molto più avanti. | in parte superata da E11 (2): i jolly non si comprano |
| D10 | Due valute, una scarsa guadagnabile giocando e una forte comprabile o vincibile in modi più ostici, con nomi a tema (esempi: tappi di bottiglia, denti rotti). | precisata da E2 (tappi e denti) |
| D11 | Varianti narrative nella FFA della carriera, come «ce l'hanno tutti con te»; per il 100% un superboss finale che può anche barare. | in vigore |
| D12 | Nella FFA in verticale gli avversari scorrono. | in vigore |
| D13 | Le carriere hanno una storia che fa da filo conduttore, con liti fra personaggi in chiave comica come tutto il tono del gioco: tutorial, carriera principale del Set Base e una carriera secondaria sbloccabile con un obiettivo secondario della principale. Le storie le inventa il proprietario («sono un vulcano di idee bislacche»). | in parte superata da D17 (sblocco delle secondarie) |
| D14 | Il giocatore è sé stesso, non uno dei personaggi, e non parla mai direttamente. La gente del bar prende di volta in volta le sue parti, e chi lo fa è il personaggio che gioca, con la scelta di un suo mazzo salvato per quel personaggio. Esempio del proprietario: qualcuno attacca briga col giocatore, Spazienzio dice «oh, non preoccuparti, so esattamente cosa fare con quelli come lui», poi scelta del mazzo e duello. | in vigore |
| D15 | Più testo, senza esagerare coi dialoghi, in uno stile da visual novel; dialoghi sempre saltabili, importante quando si ritenta. | in vigore |
| D16 | Il giocatore sceglie con chi andare e il percorso si ramifica, come una mappa a rami: alcune scelte ne precludono altre, per esplorare tutti i rami si rigioca la carriera, e boss segreti e superboss si raggiungono prendendo determinati percorsi. Sblocco del PvP e starter avanzati su ogni percorso. Ogni tanto una sconfitta apre un altro ramo. Ricompense piene alla prima vittoria di un incontro e ridotte dopo; un nuovo giro azzera solo la storia. | in vigore |
| D17 | Carriere previste: tutorial (lineare), principale del Set Base e due secondarie, una di Sergio e una di Duccio. Nella principale si fanno «annusare»; la loro mini-carriera si sblocca trovandoli nelle buste, come incentivo a comprarle. Supera, per le secondarie, lo sblocco con un obiettivo secondario della principale detto in D13. | in vigore |
| D18 | Lo starter avanzato di un personaggio arriva come ricompensa la prima volta che prende le parti del giocatore; Sergio e Duccio, solo da booster, nella principale non si giocano. | in vigore |
| D19 | Un sistema di achievement fa sapere al giocatore quali rami della carriera gli mancano da scoprire e gli dà indizi su come arrivarci. | in vigore |
| D20 | Direzione per trovare Sergio e Duccio in un tempo ragionevole (esempio del proprietario, da dettagliare in EC-0): buste speciali in cui la rara è sicuramente un personaggio non ancora in collezione, che non vengono più offerte quando non restano personaggi di quel set da trovare. | precisata da E7, E9 ed E10 |
| D21 | Le battute delle carriere che si rivolgono al giocatore o parlano di lui sono neutre rispetto al genere. | in vigore |
| D22 | (11 novembre 2026) Il lavoro sulle carriere che non tocca il client né i piani in corso procede in anticipo, in parallelo a C5 e al Set Base: storie, identikit, materiale visivo e ora il prototipo («potremmo cominciare a fare il prototipo che si diceva per le carriere?»). La roadmap tiene traccia di questi lavori («utilizziamola per segnarci quello che facciamo»). | in vigore |
| D23 | (16 novembre 2026) «Sì, aggiungi QI alla roadmap dopo C, SB, CA, VE e DE, con gli obiettivi e i criteri di chiusura che abbiamo discusso. Occhio al lavoro in corso su SB-17, non interferire». 1. QI è previsto dopo la chiusura delle tappe di questi filoni; ricognizione completa e bonifiche si svolgono allora. 2. Obiettivi e chiusura sono nella sezione QI: intera codebase, test orientati ai comportamenti, bonifiche prioritarie e rinvii motivati. 3. Restano le responsabilità ordinarie dei blocchi e le verifiche preventive di DE; nessun intervento sul lavoro SB-17. | punto 1 in parte superato da D25 (2): QI-3a anticipato |
| D24 | (4 dicembre 2026) «Sì, avvia QI-1», alla proposta della regia di usare Fable per la sola ricognizione. 1. QI-1 parte ora, senza correzioni al codice né verifiche esclusive, sulle aree chiuse (client fino a C5, Set Base e partita viva, carriere di CA-0, strumenti, script e documentazione); economia e deploy come censimento parziale. 2. QI-2 e QI-3 restano dopo la chiusura dei filoni, come D23. 3. Il rapporto di QI-1 riporta per ogni rilievo evidenza, conseguenza, priorità e intervento proposto, più il piano di dettaglio di QI-2 e QI-3. | punto 2 in parte superato da D25 (2): QI-3a anticipato |
| D25 | (4 dicembre 2026) Risposte alle domande della revisione di QI-1. Sulla carta dei riflessi (QI-R41): «segnamocelo come cosa da fare, non aprirei un blocco per farlo ora». Sulla sicurezza del filo (QI-R20, QI-R21, QI-R22): «sì questa cosa va corretta». 1. QI-R41 resta un lavoro da fare dell'area Set Base, senza blocco ora: la verifica (dedotta, non provata) si apre su istruzione del proprietario. 2. Il blocco **QI-3a** (sicurezza del filo) è anticipato rispetto a D23, prima che DE esponga il servizio. Per decisione della regia comprende i test di QI-2c: un blocco solo, test prima (rossi sul codice di partenza dove il difetto è vero), poi la correzione (domanda 17 del rapporto). 3. La domanda 1 (QI-R40, lettura di R01 2.5) resta aperta. Le domande 3–18 aspettano l'apertura di QI-2 e QI-3. | punto 3 superato da DC39 del piano carriere (dedotta, da confermare) |
| D26 | (5 dicembre 2026) «Accetto», sulla consegna di QI-3a e la revisione della regia ([rapporto](reports/qi/qi-3a.md#decisione-del-proprietario)). 1. QI-3a è accettato: chiusi QI-R20 (verificato vero: un frame `MESSAGE` scritto a mano mostrava la mano dell'avversario), QI-R21 e QI-R22, ciascuno provato da un test rosso prima della correzione. 2. Le due domande dell'esecutore restano come le ha decise la regia (rifiuto silenzioso di `ffa/join/com` e `ffa/start` da chi non è in coda). 3. Il resto di QI-2 e QI-3 resta dopo la chiusura dei filoni (D23). | in vigore |
| D27 | (5 dicembre 2026) Sulla documentazione: «credi che sia il caso di rivedere un po' tutte le decisioni segnate in tutti i quintali di documentazione e snellirle un po'? Togliere eventuali doppioni o cose contrastanti? Senza perdere niente di significativo, ovviamente»; poi, avviato il censimento QI-D: «Quando ha fatto lancia direttamente anche la pulizia vera, così chiudiamo». 1. QI-D censisce in sola lettura ([rapporto](reports/qi/qi-d.md)); la pulizia (QI-Dp) parte senza un altro via. 2. Nessuna riga dei registri si cancella: le superate prendono lo stato «superata da …», e ogni registro ha in testa le decisioni in vigore. 3. I contrasti che chiedono il proprietario (domande 1, 2, 3 e 5 di QI-D) restano a lui. | in vigore |
| D28 | (5 dicembre 2026) Domande 2, 3 e 5 di [QI-D](reports/qi/qi-d.md#domande) (la domanda 1 è [DC42](ca-plan.md#decisioni)). 1. **Costo e host:** «Tutto da rivedere, siamo ancora in alto mare per l'host»: il costo zero di D3 e l'host Oracle di DP1 (1) sono da rivedere con la scelta dell'host (DP8). 2. **Filoni attivi:** «togliamolo, basta che la regia sappia sempre cosa è attivo e come continuarlo»: il limite di due filoni attivi insieme è tolto; valgono la tabella «Filoni attivi» di `docs/README.md` e la «Ripartenza» di ogni piano, tenute aggiornate dalla regia. 3. **Nomi degli starter:** «ha ancora senso che gli starter abbiano nomi? In caso, pazienza finita mi piace»: se gli starter hanno un nome, quello di Spazienzio è «Pazienza finita» (D39 del Set Base); se debbano averne uno resta da decidere, come lavoro da fare del Set Base. | in vigore |

## Domande aperte

1. **Linee guida delle buste prima di SB-24:** chiusa. SB-24 è fatto e le rarità sono quelle del set; contenuto delle buste e modo di
   ottenere i due personaggi da booster sono nel [modello 1.0, §3](economia/modello.md#3-buste-e-personaggi) (E7, E9, E10).
2. **Jolly:** deciso nel [modello 1.0, §2](economia/modello.md#2-sistema-scelto-d): unico ogni 10 aperture e dalle tappe, mai personaggi; nessun acquisto diretto di jolly previsto (E5, E10).
3. **Durata della campagna principale** e del percorso fino allo sblocco del PvP.
4. **Nomi delle due valute:** decisa il 30 novembre 2026, tappi e denti ([E2 del piano EC-0](ec-plan.md#decisioni)).
5. **Superboss:** bara apertamente, come raccomanda la regia, o in modo nascosto?
6. **Soglia di giocatori** per aprire la classifica (PV-2).
7. **Hosting di DE-1:** host da scegliere e costo da rivedere ([D28](#decisioni-del-proprietario) (1), [DP8](de-plan.md#decisioni)); l'account Oracle di
   [DP1](de-plan.md#decisioni) (1) non è più la strada fissata. Proposta in [de-host.md](reports/de/de-host.md), dopo la [misura del server](reports/de/de-misura.md).
8. **Sergio e Duccio nelle buste:** deciso nel [modello 1.0, §3](economia/modello.md#3-buste-e-personaggi): garantita per set a 3.000 tappi o 300 denti finché manca un P; al primo personaggio il mazzo di prova completo per CA-5 (E7, E9, E10).
9. **Achievement:** [modello 1.0, §5](economia/modello.md#5-entrate): completamento di ogni set, 50 denti e titolo, una volta per account; indizi gratuiti. Il completamento è una copia di ogni carta, personaggi compresi e token escluso ([E11](ec-plan.md#decisioni)). Restano aperti premi degli altri achievement e forma dei cosmetici.

## Revisioni

- **Versione 1 — 10 novembre 2026:** prima stesura dalle idee del proprietario; filoni ST, DE, AP, VE, EC, CA, PV, PU; decisioni D1–D12.
- **Versione 2 — 10 novembre 2026:** come si racconta la carriera (D13–D15), con le conseguenze ragionate e le domande 8–10.
- **Versione 3 — 10 novembre 2026:** rami e rigiocabilità, quattro carriere, starter come ricompensa, achievement (D16–D19), buste speciali per Sergio e Duccio (D20); carriere
  secondarie di Sergio e Duccio come CA-5; formato delle carriere come grafo con controllo automatico; domande 8–10 della versione 2 decise
  e sostituite.
- **Versione 4 — 10 novembre 2026:** CA-1 descritto con le tre partite della scaletta del tutorial; aperto il
  [serbatoio delle carriere](design/carriere/README.md).
- **Versione 6 — 11 novembre 2026:** sezione dei lavori anticipati, che tiene lo stato del lavoro sulle carriere fatto prima della tappa;
  D22; CA-0a, il prototipo delle carriere.
- **Versione 5 — 10 novembre 2026:** battute neutre sul giocatore (D21); CA-1 con la scelta finale del tutorial, dialoghi scritti dal
  proprietario.
- **Versione 7 — 16 novembre 2026:** previsto QI dopo C, SB, CA, VE e DE (D23), con obiettivi, prime tre tappe e criteri di
  chiusura; ricognizione e bonifiche rinviate alla loro conclusione, senza interferire con SB-17.
- **Versione 8 — 4 dicembre 2026:** QI-1, la sola ricognizione, anticipata sulle aree chiuse (D24); QI-2 e QI-3 restano dopo la
  chiusura dei filoni.
- **Versione 9 — 4 dicembre 2026:** QI-1 consegnata; QI-3a, la sicurezza del filo con i suoi test, anticipato prima
  dell'esposizione di DE; la verifica della carta dei riflessi (QI-R41) segnata come lavoro da fare del Set Base (D25).
- **Versione 10 — 5 dicembre 2026:** QI-3a chiuso (D26); CA-0 chiusa il 4 dicembre (DC38 del piano carriere) e CA-1 descritta con
  DC41 e DC42; censimento delle decisioni QI-D e pulizia QI-Dp (D27): colonna «Stato» e «Decisioni in vigore» in testa al registro;
  host e costo da rivedere, limite dei due filoni attivi tolto, nomi degli starter (D28); economia allineata al modello 1.0 (jolly,
  buste personaggio).
