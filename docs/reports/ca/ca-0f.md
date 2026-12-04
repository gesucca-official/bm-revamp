# CA-0f — Motore delle carriere lato server: proposta

Proposta del 1 dicembre 2026 per [CA-0f](../../ca-plan.md#blocchi) (passo con proposta). **Esito:** proposta pronta; decisa il 1 dicembre
2026 con due correzioni della regia ([decisione](#decisione-del-proprietario), DC12 del piano). Solo questo documento; nessun codice, piano, regolamento o
formato cambiato.

**In breve.** Il motore del giro si porta in Java e diventa l'autorità; il TS resta per vista, strumento e prototipo, e le tracce di
conformità legano i due. I pacchetti entrano nel jar come risorse lette da `tools/carriere/pacchetti`. Il server salva per account
il giro e i fatti dell'account in SQLite (migrazione V005) e decide l'esito delle partite, che sono partite vere con lo starter
dell'alleato. CA-0f registra i **fatti** una volta per account (prima vittoria valida, ripetizioni, tappe, achievement, partite
valide); **EC-1** li trasforma in movimenti e saldi. I modificatori di R08a, che toccano il motore vivo, vanno in un blocco a sé
dopo la chiusura di CA-0: la «prova» non ne ha.

Dipendenze verificate: SB-30 chiuso (D237, regolamento 2.4, Set Base 1.0.5, quattro livelli vivi); EC-0 chiuso ([E10](../../ec-plan.md#decisioni),
[consegne](../../economia/consegne.md)); CA-0g G0 accettata (DC10), G1 in corso da un altro esecutore.

## 1. Fasi

Ogni fase ha un esecutore. Le verifiche sono quelle della [tabella delle aree](../../aree-protette.md), più le «Sempre».

| Fase | Risultato | Perimetro | Protetto | Verifiche | Fatto quando |
|---|---|---|---|---|---|
| **F0** Contratto | tracce in più (scelta del giocatore, catena, ritento a turno, uscite condizionate) prese da tutorial e principale, scritte una volta col motore TS e rivedute; legame personaggio del cast → starter del set (`starter` in `cast.json`, fuori da `castUsato`), controllato dallo strumento su `sets/base.json` | `tools/carriere/**` | storie, formato, pacchetti e loro versioni; tracce della «prova» | riga [Carriere](../../aree-protette.md#carriere): `-Task Check`, `-Task Test`; prototipo `-Task Test` | le tracce nuove passano col motore TS; ogni personaggio che gioca ha uno starter o è segnalato (Sergio e Duccio) |
| **F1** Motore Java | `com.gsc.bm.career`: lettore dei pacchetti (forma 2, formato noto, impronta SHA-256 del file) e motore del giro, funzioni pure su record Jackson; prova di conformità su tutte le tracce | `server/src/main/java/com/gsc/bm/career/**`, test omonimi, `server/pom.xml` (risorse da `../tools/carriere/pacchetti`, tracce nei test) | partita viva: nessun file di `model/**`, `service/**`, `api/**` | Sempre; `Test -Offline`; `TestServerContext` e `verify-match-manifests.py` (tocca `pom.xml`) | ogni mossa di ogni traccia dà lo stesso stato, gli stessi eventi e la stessa schermata; 3–8 mutazioni rilevate |
| **F2** Giro salvato | migrazione V005, repository, `CareerService` (elenco, apertura, azione con revisione), comandi STOMP, sezione di `docs/api.md`; `vinci`/`perdi` mai dal client | `career/**`, `conf/db/ApplicationDatabase.java`, `resources/db/application/V005__*.sql`, `api/ws/CareerController.java`, `docs/api.md` | tabelle e migrazioni esistenti; partite | come F1; area client web col jar rifatto, se la regia lo ritiene esposto | uno scenario di contesto percorre la «prova» fino a un finale, con esiti iniettati dal test, e la ritrova dopo il riavvio |
| **F3** Partite vere | «Gioca» crea una partita `career1vCom`/`careerFfa`: alleato con il suo starter o un mazzo salvato conforme a R02, avversari col proprio starter, livello della carriera; l'esito lo legge il server alla fine; validità registrata; archivio col contesto della carriera; regolamento 2.5 | `career/**`, `service/factories/**`, `service/session/GameSessionServiceImpl.java`, `MatchArchiveService`, `api/ws/**`, `docs/api.md`, `docs/match-archive.md`, regolamento e copie | `model/**` invariato (il diff lo prova; se serve toccarlo, STOP); quick, open, FFA | Sempre; area [regolamento e set](../../aree-protette.md#regolamento-e-set); `Test`, `TestServerContext`, manifest; area client web con jar rifatto | uno scenario di contesto gioca davvero la partita 1 della «prova» fino alla fine e il giro avanza dal lato giusto; riavvio a metà: nessun esito |
| **F4** Fonte del server | `CareerSource` del server nel client; «Gioca» apre il tavolo vero e torna alla scena; tolti salvataggio locale e partite simulate | `client-web/src/career/**`, `session.ts` se serve, `tests/` | hub e partite a interruttore spento | area client web: `Test`, `Build`, `Size`; `VerifyCareers`; `VerifyPublic`, `VerifyModes` a interruttore spento | la «prova» si gioca nel browser con le partite vere e riprende dopo il ricaricamento |
| **F5** Fatti e diritti | tabella dei fatti con chiavi uniche per account; giorno e settimana Europe/Rome; formato 0.3 con `[Carta: …]` e `[Tappa: …]`, se la domanda 8 lo decide | `career/**`, V006 o dentro V005 se F5 precede il rilascio; `docs/carriere/formato.md`, `tools/carriere/**` per la 0.3 | importi e saldi (sono di EC-1); storie | come F2; riga Carriere per il formato | richieste doppie, nuovi giri e partite non valide non producono un secondo fatto; le prove riproducono le ipotesi del modello |
| **F6** Chiusura di CA-0 | prova del proprietario nell'app vera a interruttore acceso (l'interruttore resta e si toglie con CA-1: domanda 4 corretta da [DC12](../../ca-plan.md#decisioni)); formato 1.0 (F13); righe nella tabella delle aree e in `CONTRIBUTING.md` | documenti, piccole correzioni in `career/**` e `client-web/src/career/**` | tutto il resto | tutte le precedenti; Playwright dell'hub | il proprietario dice soddisfatto il criterio di chiusura di CA-0 |

**Dopo CA-0, prima di CA-2:** il blocco dei **modificatori** (domanda 1), unico a toccare `model/**`: identità viva, mai durante una misura
del Set Base. **Ordine raccomandato:** F0 → F1 → F2 → F3 → F5 → F4 → F6 (F5 è solo server e fissa lo schema che EC-1 legge). EC-1 può
avviare la sua proposta dopo F2 e attuare dopo F5.

## 2. Il motore sul server

**Porting in Java.** Il motore è piccolo (`motore.ts`, circa 400 righe di funzioni pure) e il server è solo Java: un Node o GraalJS a
fianco aggiungerebbe un runtime al jar e al contenitore di DE-1 per poco. Il motore Java riceve il pacchetto e lo stato (`Giro`,
`Account`) con la stessa forma JSON del TS, quindi lo stato salvato è leggibile da entrambi.

**Prova.** Una prova JUnit legge `tools/carriere/tracce/*.json` dal checkout e ripete ogni caso: stato intero (giro e account),
eventi in ordine e schermata dopo ogni mossa, mosse rifiutate senza effetto, `scelto` assente uguale a `null`. Le tracce di oggi
coprono solo la «prova»; F0 aggiunge i casi che la «prova» non ha (scelta del giocatore, catena, ritento a turno, uscite condizionate),
altrimenti il porting di quelle parti non sarebbe provato da nulla.

**Proprietà dopo F1.** Le **tracce** sono il contratto e il **server** l'autorità: nell'app il giro lo decide il motore Java. Il TS resta per
lo strumento, il prototipo e la vista del client, che si calcola dal pacchetto e dallo stato ricevuti. Un cambio di comportamento si fa
in un solo blocco: decisione, tracce, poi i due motori; nessuno dei due si cambia da solo.

## 3. Pacchetti sul server

- **Risorse del jar lette dal posto unico.** `pom.xml` aggiunge `../tools/carriere/pacchetti` come risorsa in `careers/`, come il client li
  importa alla build (DC9): niente copie da tenere allineate. All'avvio il server legge ogni pacchetto, controlla forma e formato che sa
  leggere e calcola l'impronta del file. Un pacchetto non valido non si offre e si registra nel log; il server parte comunque.
- **Il catalogo dei modificatori** arriva già risolto nel pacchetto; il server non legge `modificatori.md`.
- **Versione salita.** I fatti dell'account (nodi esplorati, finali, achievement, sblocchi, diritti) restano come sono, per id, anche se
  un id non esiste più; non si revocano e non si rinnovano. Il giro in corso di una versione vecchia riprende **dall'inizio del nodo
  corrente** con segni, visti, vinti e persi filtrati agli id che esistono ancora. Se il nodo non esiste più, si torna alla mappa con le
  destinazioni ancora valide; se non ce ne sono, comincia un giro nuovo. Il passaggio si registra. Per questo gli id dei nodi vanno tenuti
  stabili: F0 fa dare allo strumento un avviso quando una versione nuova toglie un id che c'era (domanda 7).

## 4. Persistenza

SQLite applicativo, migrazione V005 (`ApplicationDatabase.MIGRATIONS`), JSON come `USR002_DECKS`.

| Tabella | Chiave | Contenuto |
|---|---|---|
| `CAR001_PROGRESS` | account, carriera | versione e impronta del pacchetto, `revision`, `J_ACCOUNT` (esplorati, sblocchi, achievement, finali, giri), `J_GIRO` |
| `CAR002_MATCHES` | gameId | account, carriera, versione, giro, nodo, passo, tentativo, alleato, mazzo, avversari, modo, livello, modificatori, inizio e fine, esito, turni del giocatore, validità e motivo |
| `CAR003_FACTS` (F5) | account + chiave unica | tipo, carriera, nodo, gameId, giorno e settimana, dati; per esempio `nodo:principale:i1:prima-vittoria`, `tappa:primo-finale`, `achievement:prova:fiuto-da-segugio`, `sblocco:starter-pino` |

Un **giro nuovo** riparte da `nuovoGiro` con lo stesso `J_ACCOUNT`; `CAR003` non si tocca mai. Ogni azione porta la `revision` letta:
una richiesta vecchia o doppia si rifiuta come conflitto, e le chiavi uniche dei fatti fanno da seconda difesa. Gli **sblocchi**
valgono per l'account: `starter-<personaggio>` si traduce nello starter del set col legame di F0 (`starter-piera` → `starter-pino`).

## 5. Partite di carriera

- **Avvio.** Solo dalla schermata `partita` (o dal duello di una catena) del giro salvato. Il server risolve chi gioca come fa il motore
  (segno, «a scelta», «gli altri fra»). L'**alleato** usa il suo starter, prestato dalla storia anche se non è sbloccato (D14), oppure un mazzo
  salvato dell'account per quel personaggio e conforme a R02 (domanda 9). Gli avversari sono computer col proprio starter. Il modo è un
  duello con un avversario, tutti contro tutti con due o più. **Livello:** quello della carriera (domanda 3). Una carriera con un
  personaggio senza starter vivo (oggi Sergio e Duccio) o con modificatori non ancora applicati non è giocabile e lo dice; la «prova» non
  ha né l'uno né gli altri.
- **Catena e ritento.** Ogni duello della catena e ogni ritento è una partita nuova, con un proprio tentativo. Il giro avanza solo
  sull'esito registrato dal server.
- **Esito.** Lo legge il server quando finisce la partita, nel punto in cui oggi registra l'esito (`GameSessionServiceImpl`): vince se
  l'umano è il vincitore; sconfitta, pareggio, abbandono e forfait valgono `perdi`. Una partita chiusa dal **riavvio del server** (pareggio
  tecnico di R06) non dà esito: il giro resta alla partita e si rigioca senza contare un tentativo. Il client non manda mai `vinci` o `perdi`.
- **Validità**, registrata per ogni partita: almeno **3 turni del giocatore**, cioè turni risolti in cui l'umano ha presentato una mossa,
  e livello **Normale o superiore**. Una partita non valida fa comunque avanzare la storia, ma non produce fatti di ricompensa.
- **Modificatori (blocco a sé).** Un oggetto di regole della partita, vuoto per quick, open e PvP, e codice che lo legge solo quando non è
  vuoto. Vista va nell'estrazione delle viste e in `BotView`, Pesca nella pesca dopo la mossa, Recupero nel fine turno, Bersagli nelle
  politiche FFA, Protezione nella validazione dei bersagli e nella rimozione degli oggetti. Si prova con l'**identità viva** del banco e i
  manifest uguali sulla base, più prove per primitiva. Rischio da dire: Vista «vede la mano» non aiuta un livello che non usa
  quell'informazione (il Normale); il Maestro sì.

## 6. Ricompense e anti-farming

**Confine con EC-1.** CA-0f registra i **fatti**, una volta per account: che cosa è successo e quando. EC-1 ne fa **movimenti e saldi**
(importi, portafoglio, collezione, offerta delle 3 carte) e accredita ogni fatto una sola volta, sulla sua chiave. Così il tariffario sta
in un posto solo (EC-1) e vale anche per quick e open contro computer, che il modello premia allo stesso modo. CA-0f non tocca valute.
La «prova» non produce fatti di ricompensa: solo progressi e achievement (domanda 4).

**Specifica che le consegne chiedono a CA-0f** (EC-1 la attua):

1. **Prima vittoria del nodo:** alla prima vittoria **valida** del nodo nell'account, una carta da scegliere fra 3 della rarità del nodo.
   Se la prima vittoria non era valida, il diritto aspetta la prima valida, anche in un giro successivo. Una catena conta una volta.
2. **Ripetizione:** una vittoria valida di un nodo già premiato aggiunge **10 tappi** al premio della partita. Il totale giornaliero
   delle vittorie, scala più ripetizioni, non supera **950 tappi**, la somma della scala: il massimo del modello (1.500, o 2.100 con tre
   giornaliere) resta tale, e i 10 tappi contano solo nei giorni in cui non si arriva al tetto (domanda 5).
3. **Scala giornaliera** su ogni partita valida contro computer, carriera compresa: 300/200/100, poi 50 fino alla decima vittoria; 25 per
   ciascuna delle prime 10 sconfitte. Il pareggio vale una sconfitta.
4. **Periodi:** il giorno comincia a mezzanotte, ora di Roma (Europe/Rome, con l'ora legale), e la partita appartiene al giorno in cui
   finisce; la settimana comincia il lunedì. Ogni giorno arriva una giornaliera nuova, fino a 3 accumulate; la settimanale a 7 vittorie
   valide si chiude una volta per settimana.
5. **Tappe e achievement:** un fatto per account e id; un giro nuovo, una richiesta doppia o un incontro ripetuto non ne creano un altro.
   Gli **achievement dell'interfaccia** (oggi `al-suo-posto`, dalla bacheca) li dichiara il client: il server accetta solo gli id di un
   elenco suo e non li premia mai.
6. **Sblocchi:** fatti per account; la consegna degli starter nella collezione è di EC-1 (E7.5).

**Ordine:** F0–F5 di CA-0f prima dell'attuazione di EC-1; la proposta di EC-1 può partire dopo F2. Le migrazioni si numerano in fila
(V005 a CA-0f, V006 al primo dei due che segue).

## 7. API per il client

STOMP, come il resto della sessione (il principal c'è solo lì); il nome dell'account lo dà sempre il principal, mai il percorso.

| SEND | Risposta privata | Contenuto |
|---|---|---|
| `/app/career/list` | `/user/queue/career/list` | carriere offerte: id, titolo, versione, giocabile o motivo |
| `/app/career/{id}/open` | `/user/queue/career/state` | pacchetto (o id e impronta, se il client lo ha già), stato, `revision`, ultima partita con esito e validità |
| `/app/career/{id}/act` | `/user/queue/career/state` | `{revision, azione}` con `nuovoGiro`, `entra`, `avanti`, `salta`, `scegli`, `scegliGiocatore`, `scegliCatena`, `ritenta`, `achievement` (solo interfaccia); risposta: stato ed eventi, oppure un errore con il motivo |
| `/app/career/{id}/play` | `/user/queue/career/ready` | `{revision, deckId?}` → gameId; poi i canali di partita esistenti |

`docs/api.md` riceve una sezione «Carriere» in F2 e F3. La fonte del server implementa la stessa `CareerSource` (`list`, `open`, `act`)
più `play`; la scena non cambia. **L'interruttore di build** resta dopo F6: si toglie con CA-1 e la «prova» non entra mai nella build degli amici
(domanda 4 corretta da [DC12](../../ca-plan.md#decisioni), [decisione del proprietario](#decisione-del-proprietario)).

## 8. Coordinamento

| File | Altri | Regola |
|---|---|---|
| `client-web/src/career/**` | CA-0g G1–G7 | F4 solo fra due fasi G, col turno assegnato dalla regia; mai insieme a G2–G6 |
| `client-web/src/session.ts`, `main.tsx`, `hub.tsx` | DE-1, G1 | F4 e F6 non in parallelo a DE-1 o G1 su questi file |
| `tools/carriere/**` | CA-0g (G2 legge `cast.json`) | F0 non in parallelo a G2 |
| `ApplicationDatabase.java`, migrazioni | EC-1, DE-1 (backup) | una migrazione alla volta, numeri in fila |
| `GameSessionServiceImpl`, `MatchArchiveService`, `service/factories/**` | Set Base, EC-1 | F3 da sola su questi file |
| `server/pom.xml` | DE-1 (contenitore) | non in parallelo |
| `docs/api.md`, `aree-protette.md`, `CONTRIBUTING.md` | tutti | sezioni proprie; al pull si tengono le righe di entrambi |

**Verifiche esclusive sul portatile**, una alla volta e mai durante una misura del Set Base: Maven (`Test`, `TestServerContext`), il jar
(`Server`), le porte di gioco, le Playwright di CA-0g e di F4, il banco delle carriere. DE-1 riguarda gli account: le carriere sono per
account, quindi il backup di DE-1 copre anche le tabelle `CAR*`, e con la registrazione chiusa gli starter base arrivano con EC-1. ST-1 può
mettere la prova di conformità Java nel livello 1 e lo scenario di contesto delle carriere nel livello 2.

## 9. Tabella delle aree, CONTRIBUTING e versioni

Righe proposte, non scritte:

- **Carriere**, riga nuova: «il motore del giro (`tools/carriere/src/gioco`) o le tracce → anche la conformità del server
  (`./scripts/build.ps1 -Task Test -Offline`)».
- **Partita viva**, riga nuova: «`server/src/main/java/com/gsc/bm/career/**` o i pacchetti → `Test`, `TestServerContext` con lo scenario
  della «prova», `verify-match-manifests.py`; il jar si rifà prima del client».
- **Allineamento fra le macchine**, punto 2: il jar si rifà anche se cambia `tools/carriere/pacchetti`.
- `CONTRIBUTING.md`: il comando della sola conformità e dello scenario delle carriere, fissato in F1 e F2.

**Versioni.** **Regolamento 2.5** (minore, F3): R01 e R03 dicono chi fissa il livello in una partita di carriera, che mazzo usa l'alleato e
che i computer della carriera giocano col proprio starter. Nessuna partita viva cambia. **Set:** nessuna versione, salvo i mazzi per Sergio
e Duccio, che servono a CA-2 e CA-5, non alla «prova». **Formato:** 0.3 in F5 (rarità del nodo e tappe, domanda 8), 1.0 in F6 (F13: il gioco
legge le carriere). **Archivio delle partite:** tipi nuovi e contesto della carriera in `docs/match-archive.md` (F3).

## 10. Domande per il proprietario

1. **Fasi.** F0–F6 in quest'ordine, e i modificatori in un blocco a sé dopo la chiusura di CA-0, prima di CA-2? **Raccomando:** sì.
   È l'unica parte che tocca il motore vivo, chiede l'identità del banco e non serve alla «prova».
2. **Motore.** Porting in Java con il server come autorità, le tracce come contratto e quelle nuove scritte in F0 col motore TS?
   **Raccomando:** sì.
3. **Livello.** Le partite di carriera si giocano a **Normale fisso**, finché una storia non chiede altro (allora `[Livello: …]` nel formato),
   con il regolamento 2.5? **Raccomando:** sì. Normale è il minimo valido per i premi, e lasciarlo scegliere al giocatore cambierebbe la
   difficoltà scritta nella storia.
4. **«Prova» e interruttore.** La «prova» non dà ricompense né sblocchi all'account (solo progressi e achievement), e l'interruttore si
   toglie in F6, così anche gli amici di DE-1 la vedono? **Raccomando:** sì. Se la «prova» desse `starter-piera`, contraddirebbe E7.5.
5. **Combinazioni dei premi** (§6): 10 tappi in più per una ripetizione vinta, entro 950 tappi di vittorie al giorno; pareggio come
   sconfitta; giorno e settimana dalla mezzanotte di Roma, settimana dal lunedì? **Raccomando:** sì.
6. **Confine con EC-1.** CA-0f registra i fatti, EC-1 li valuta e li accredita, compresa l'offerta delle 3 carte? **Raccomando:** sì.
7. **Versione salita.** Il giro riprende dall'inizio del nodo corrente; i diritti non si revocano né si rinnovano; lo strumento avvisa se
   un id di nodo sparisce? **Raccomando:** sì.
8. **Rarità del nodo e tappe.** Si scrivono nella storia, nel formato 0.3, con `[Carta: comune|non comune|rara]` dopo la partita e
   `[Tappa: …]` come passo, controllati dallo strumento? **Raccomando:** sì. Sono contenuto, come gli sblocchi.
9. **Mazzo dell'alleato.** Lo starter dell'alleato, oppure un mazzo salvato di quel personaggio conforme a R02, anche prima del possesso di
   EC-1? **Raccomando:** sì, come in D14 e nel ragionamento della roadmap.

## Decisione del proprietario

1 dicembre 2026, sulla revisione della regia: «Come raccomandi tu». È **DC12** del [piano](../../ca-plan.md#decisioni).

- **Domande 1, 2, 3, 5, 6, 7, 8 e 9:** come le raccomandazioni del §10.
- **Domanda 4, corretta:** la «prova» non dà ricompense né sblocchi all'account, ma **non entra mai nella build degli amici**: ha battute
  segnaposto e non è una storia del gioco. CA-0 si chiude in F6 con la prova del proprietario nell'app vera a interruttore acceso;
  l'interruttore di build si toglie con CA-1, quando c'è il tutorial vero da offrire. Il punto 2 di DC9 («spento fino a CA-0f») si
  legge così.
- **Versioni, corrette (§9):** il regolamento 2.5 di F3 porta con sé il **Set Base 1.0.6**, perché il set dice il regolamento che
  richiede (`check-rules.py`, come per CA-0e con DC7): file generati dal catalogo del set, copie client, asserzioni di versione nei test
  e negli script CLI, PDF di stampa. Il perimetro di F3 li comprende; la regia avvisa la regia del Set Base prima di F3, perché
  `docs/sets/base.md` è suo.
- **Nota della regia:** fino a EC-1 le carriere non accreditano nulla di concreto; CA-0f registra solo i fatti.

## Scelte prese

STOMP e non REST, perché solo lì il server conosce l'utente. Pacchetti come risorsa dal loro posto e non copiati. Il legame
personaggio → starter sta nel cast ma fuori da `castUsato`: gli id degli starter sono congelati (Set Base 1.0.3) e nessuna versione
cambia. Una partita chiusa dal riavvio non dà esito. Un pacchetto non valido non ferma il server. Nomi di tabelle e comandi indicativi.

## Verifiche

Questa proposta tocca un solo documento: `git diff --check`, `python scripts/check-links.py` (nessun link rotto nuovo oltre i 22 noti) e
`python scripts/check-rules.py`. Gli esiti sono nel commit e nella chiusura in chat.

## Stato del lavoro

- 1 dicembre 2026, letture: piano, metodo, consegne e modello, regolamento, formato, strumento e tracce, server, aree, roadmap.
- 1 dicembre 2026, proposta scritta, verifiche dei documenti; STOP per la decisione.
