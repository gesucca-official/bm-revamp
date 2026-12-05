# Piano CA — Carriere (CA-0 e CA-1)

Scritto il 20 novembre 2026, a banco fra il proprietario e la regia delle carriere, e approvato dal proprietario lo stesso giorno
(«Approvo»). È il piano di [CA-0](product-roadmap.md#ca--carriera-single-player) della roadmap del prodotto, esteso a CA-1 il 4 dicembre 2026 ([sezione](#ca-1--tutorial), [DC40](#decisioni)). **Solo piano:** non introduce
regole attive (R00 del [regolamento](game-rules.md)). Il metodo è quello di [orchestrazione-lavoro.md](orchestrazione-lavoro.md); le
verifiche si scelgono dalla [tabella delle aree](aree-protette.md).

> **Ripartenza** (aggiornata il 5 dicembre 2026, DC42). La aggiorna chi chiude un blocco e la regia a ogni decisione.
>
> - **In vigore:** regolamento **2.5** col Set Base 1.0.6 (F3: [DC12](#decisioni), [DC26](#decisioni)); [formato delle carriere 1.0](carriere/formato.md). **CA-0 chiusa** il 4 dicembre 2026 ([DC38](#decisioni)): CA-0a–CA-0g tutti chiusi (il tocco della bacheca resta lento in Safari, lo riprende l'app per iOS, [DC37](#decisioni)).
> - **Tenuto fermo:** carriere nel client dietro un interruttore di build spento, che si toglie con CA-1; la «prova» non entra mai nella build degli amici ([DC12](#decisioni)). I modificatori di incontro ([catalogo](carriere/modificatori.md), R08a) non sono applicati da nessuna partita: la sola `Mazzo` entra in CA-1m ([DC40](#decisioni)), il resto nel blocco dei modificatori prima di CA-2 (DC12). Le storie restano nel [serbatoio](design/carriere/README.md), senza valore normativo ([DC4](#decisioni)).
> - **In attesa:** il via del proprietario all'attuazione di CA-1m, proposta decisa il 5 dicembre 2026 ([DC43](#decisioni)); EC-1b accettato ([E15](ec-plan.md#decisioni)), regolamento 2.6 committato. [R36](reports/rossi-noti.md) aperta, con una seconda firma da F6 (diagnosi del Set Base, [DC25](#decisioni), [DC38](#decisioni)); [R37](reports/rossi-noti.md) aperta ma non si riproduce ([rapporto](reports/ca/r37-vite-build.md)). Push solo su comando.
> - **Prossimo:** nessun blocco delle carriere avviato (`career-ending.mjs` controlla il pannello «Continua» da `7b021f3f`, [DC38](#decisioni) (2)): [CA-1](#ca-1--tutorial), il tutorial vero, è pianificata ([DC40](#decisioni)): CA-1m0 (misure) fatta il 5 dicembre 2026, domande decise ([DC41](#decisioni)): prossimo CA-1m, dopo EC-1b; i blocchi sul server dopo EC-1b. CA-1m attua anche [DC42](#decisioni): le vittorie del tutorial, a Facile, sono valide e danno i fatti di prima vittoria (unica eccezione), coordinata con EC-1b. Il resto dei modificatori resta al blocco prima di CA-2. EC-1b dell'[economia](ec-plan.md) accredita i fatti che CA-0f registra. Il rifiuto dell'apertura delle carriere non giocabili ([DC39](#decisioni)) entra in CA-1a.
> - **Fuori dal piano:** dialoghi, illustrazioni e bocche della campagna principale stanno nel serbatoio ([lavori anticipati](product-roadmap.md#lavori-anticipati)); idea non decisa di rinominare il nodo F1 ([prossimi passi](design/carriere/principale.md#prossimi-passi)).
> - **Decisioni da leggere:** [DC38](#decisioni) per la chiusura di CA-0; [DC12](#decisioni) per il quadro di CA-0f e l'interruttore ([DC11](#decisioni) corregge i punti 4 e 5 di DC9). [DC39](#decisioni) per la lettura di R01 2.5 sulle carriere non giocabili (da attuare). [DC40](#decisioni) per il piano di CA-1, corretto da [DC41](#decisioni) (computer Facili e partite costruite nel tutorial); [DC42](#decisioni) per la validità delle partite del tutorial, precisata da [DC43](#decisioni) (6); [DC43](#decisioni) per l'attuazione di CA-1m. Per tema, le [decisioni in vigore](#decisioni-in-vigore). Registro DC1–DC42.

## Obiettivo e chiusura

Una carriera scritta in markdown di regia diventa un **pacchetto con una versione**: un controllo automatico lo valida e il gioco vero lo
legge. Il prototipo ha mostrato che il formato regge sul tutorial, sulla campagna principale con i dialoghi veri e su una mini-carriera di
prova. CA-0 lo trasforma in uno strumento del progetto, senza riscrivere le storie.

**Criterio di chiusura di CA-0:** la mini-carriera «prova» del prototipo si gioca nell'app vera, con scena di dialogo, bacheca, partite
contro computer, progressi e achievement salvati lato server. Il tutorial vero è CA-1.

## Confini e dipendenze

- **Subito, in parallelo a C5 e al Set Base ([D22](product-roadmap.md#decisioni-del-proprietario)):** CA-0b, CA-0c, CA-0d. Scrivono solo in
  `docs/carriere/`, `tools/carriere/`, `prototipi/carriere/` e nei documenti di questo filone; più, per CA-0c, una riga nuova nella tabella
  delle aree e il comando in `CONTRIBUTING.md`.
- **Dopo SB-28:** CA-0e (modificatori di incontro nel regolamento). **Dopo SB-30 ed EC-0:** CA-0f (motore lato server). **Dopo C5:**
  CA-0g (client).
- **Macchina:** il portatile, sullo stesso checkout del Set Base. I due filoni non condividono file scritti né input misurati: il prototipo
  e lo strumento usano il Node isolato di `.tools/client-c0`, non Maven né le porte di gioco. Le misure lunghe del Set Base non si
  disturbano: niente `Misura`, `Banco` o `Registra` del prototipo mentre gira una misura.
- **Commit:** prefisso del blocco («CA-0b: …»). Rapporti in `docs/reports/ca/<blocco>.md`, evidenze nella cartella omonima.

## Blocchi

| Blocco | Cosa | Quando | Passo | Stato |
|---|---|---|---|---|
| CA-0a | Prototipo delle carriere | — | a fasi | **Chiuso** il 12 novembre 2026 ([chiusura](design/carriere/prototipo.md#chiusura)) |
| [CA-0b](#ca-0b--formato-delle-carriere-01) | Formato delle carriere 0.1, documento normativo | subito | con proposta | **Chiuso** il 21 novembre 2026 ([rapporto](reports/ca/ca-0b.md), [formato 0.1](carriere/formato.md)) |
| [CA-0c](#ca-0c--strumento-delle-carriere) | Strumento: convertitore, validazione, controllo del grafo | dopo CA-0b | diretto | **Chiuso** il 21 novembre 2026 ([rapporto](reports/ca/ca-0c.md)) |
| [CA-0d](#ca-0d--pacchetto-delle-carriere) | Pacchetto JSON con versione e impronte, controllato come `check-rules.py` controlla le carte | dopo CA-0c | diretto | **Chiuso** il 21 novembre 2026 ([rapporto](reports/ca/ca-0d.md)) |
| [CA-0e](#ca-0e--modificatori-di-incontro) | Modificatori di incontro nel regolamento, con la precedenza di R00 | dopo SB-28 | con proposta | Proposta decisa ([DC5](#decisioni)); **Chiuso** il 26 novembre 2026 ([rapporto](reports/ca/ca-0e.md), [DC8](#decisioni)) |
| [CA-0f](#ca-0f--motore-delle-carriere-lato-server) | Motore lato server: progressi, segni, achievement, ricompense protette dal farming | dopo SB-30 ed EC-0 | con proposta, poi a fasi | Proposta decisa il 1 dicembre 2026 ([rapporto](reports/ca/ca-0f.md), [DC12](#decisioni)); F0 accettata ([rapporto](reports/ca/ca-0f-f0.md), [DC14](#decisioni)); F1 accettata ([rapporto](reports/ca/ca-0f-f1.md), [DC16](#decisioni)); F2 accettata ([rapporto](reports/ca/ca-0f-f2.md), [DC19](#decisioni)); F3 accettata ([rapporto](reports/ca/ca-0f-f3.md), [DC26](#decisioni)); F5 avviata ([DC27](#decisioni)), proposta decisa ([DC28](#decisioni)), accettata ([rapporto](reports/ca/ca-0f-f5.md), [DC30](#decisioni)); F4 avviata ([DC31](#decisioni)), proposta decisa ([DC32](#decisioni), [DC33](#decisioni)), attuata ([rapporto](reports/ca/ca-0f-f4.md#attuazione)), accettata ([DC34](#decisioni)); **F6 accettata** il 4 dicembre 2026 ([rapporto](reports/ca/ca-0f-f6.md), [DC38](#decisioni)): **CA-0f chiusa, CA-0 chiusa** |
| [CA-0g](#ca-0g--client-delle-carriere) | Scena di dialogo e bacheca nella shell React, banco della fluidità nel client | dopo C5 | con proposta, poi a fasi | Proposta decisa il 30 novembre 2026 ([rapporto](reports/ca/ca-0g.md), [DC9](#decisioni)); G0 accettata ([rapporto](reports/ca/ca-0g-g0.md), [DC10](#decisioni)); G1 accettata ([rapporto](reports/ca/ca-0g-g1.md), [DC13](#decisioni)); G2 accettata ([rapporto](reports/ca/ca-0g-g2.md), [DC15](#decisioni)); G3 accettata ([rapporto](reports/ca/ca-0g-g3.md), [DC18](#decisioni)); G4 accettata ([rapporto](reports/ca/ca-0g-g4.md), [DC20](#decisioni), [DC21](#decisioni)); G5 accettata ([rapporto](reports/ca/ca-0g-g5.md), [DC22](#decisioni)); G6 accettata ([rapporto](reports/ca/ca-0g-g6.md), [DC23](#decisioni)); **G7 accettata** il 4 dicembre 2026 ([rapporto](reports/ca/ca-0g-g7.md), [DC37](#decisioni)): **CA-0g chiusa**; il tocco ancora lento in Safari passa all'app per iOS |

### CA-0b — Formato delle carriere 0.1

**Risultato:** `docs/carriere/formato.md`, documento normativo con versione e cronologia come [`docs/sets/base.md`](sets/base.md),
subordinato al regolamento. Descrive tutto ciò che il convertitore del prototipo accetta sulle tre storie e nient'altro:

- il **markdown di regia**: preambolo e `[Carriera: …]`, nodi `## X — titolo`, battute ed espressioni, stacchi, corsivo e telefono,
  comandi fra parentesi quadre, partite, catena e ritento, scelte mute e messaggi, «a scelta», segni e condizioni, sblocchi e obbligatori,
  nodi segreti e tasche, uscite (anche condizionate), finali, achievement con indizi progressivi;
- il **cast**: personaggi, espressioni, espressioni future, ripieghi, alias, sfondi e varianti, sprite;
- le **garanzie del controllo**: che cosa è un errore e che cosa un avviso (raggiungibilità, vicoli ciechi, obbligatori su ogni percorso,
  segreti e achievement raggiungibili, battute che non si vedono mai), e il tetto degli stati;
- la **regola della versione**: che cosa cambia la versione del formato e che cosa la versione di una carriera. I modificatori di incontro
  sono solo un posto riservato fino a CA-0e.

Le estensioni nate nel prototipo entrano solo se usate da una storia vera; quelle rimaste solo nella storia di prova si segnalano come
domande. Il serbatoio ([regole del formato](design/carriere/README.md#come-si-scrivono-le-scene)) rimanda al documento invece di
ripeterlo.

**Perimetro:** `docs/carriere/formato.md` (nuovo), `docs/reports/ca/ca-0b.md`, la riga e la sezione di CA-0b e la Ripartenza di questo
piano, la sezione «Come si scrivono le scene» del serbatoio (solo il rimando). **Letture:** `prototipi/carriere/src/formato.ts`,
`converti.ts`, `valida.ts`, `grafo.ts`, `dati/cast.json`, le tre storie, i rapporti delle fasi del prototipo per le decisioni.
**Protetto:** le storie e il prototipo non cambiano. **Verifiche:** quelle «Sempre» per i soli documenti.
**Fatto quando:** ogni costrutto che il convertitore accetta sulle tre storie è descritto, con un esempio preso da una storia; nessuna
regola descritta manca al convertitore senza essere segnata come domanda; proposta, STOP, decisione del proprietario, poi la versione 0.1.

**Stato:** chiuso il 21 novembre 2026. [`docs/carriere/formato.md`](carriere/formato.md) è in vigore nella versione 0.1, con la
[decisione del proprietario](reports/ca/ca-0b.md#decisione-del-proprietario) sulle domande 1–4.

### CA-0c — Strumento delle carriere

**Risultato:** `tools/carriere/`, in TypeScript ([DC2](#decisioni)), con il Node isolato di `.tools/client-c0` e dipendenze proprie:
convertitore, validazione e controllo del grafo estratti dal prototipo, con le loro prove, e un comando che converte e controlla tutte le
storie del serbatoio. Il prototipo usa lo strumento al posto della sua copia ([DC3](#decisioni)): un solo convertitore.

**Perimetro:** `tools/carriere/**` (nuovo), `prototipi/carriere/**`, una riga nuova in [aree-protette.md](aree-protette.md) («se cambia
una storia, il cast, il formato o lo strumento → il controllo delle carriere»), il comando in `CONTRIBUTING.md`, rapporto e stato di
questo piano. **Protetto:** le storie del serbatoio; i numeri del controllo sulle tre storie (nodi, stati, finali, avvisi) uguali a quelli
del prototipo prima dell'estrazione; le prove del prototipo verdi. **Dal formato 0.1:** lo strumento rifiuta ciò che il formato non ammette, quindi la storia di prova va adattata alla 0.1 (niente «giri
n»); un `**Ritento.**` che dopo una `[Sconfitta: …]` non si vede mai è un avviso candidato ([discrepanza 4 di CA-0b](reports/ca/ca-0b.md)).
**Fatto quando:** il comando dello strumento dà gli stessi numeri del
prototipo, il prototipo li ottiene passando dallo strumento, e la tabella delle aree ha la riga nuova.

**Stato:** chiuso il 21 novembre 2026. [Rapporto](reports/ca/ca-0c.md): `tools/carriere/` senza dipendenze proprie (solo il Node isolato), 22 prove
dello strumento e 117 del prototipo verdi, stessi numeri di prima sulle tre storie, avviso nuovo per il ritento dopo una `[Sconfitta: …]`.

## CA-0d — Pacchetto delle carriere

**Risultato:** ogni carriera (tutorial, prova, principale) è un file JSON committato in `tools/carriere/pacchetti/<id>.json`, prodotto dallo
strumento: forma del pacchetto, `formato: "0.1"`, id, `versione`, le impronte (storia e cast usato) e la carriera convertita. La versione di
ogni carriera è in `tools/carriere/carriere.json`, perché il markdown non la dichiara ([F13](carriere/formato.md#f13--versioni)).
`run.ps1 -Task Package` scrive i pacchetti; `-Task Check` li confronta in sola lettura con quello che si genererebbe e fallisce se mancano,
sono in più, sono fuori data, o se storia o cast usato sono cambiati senza alzare la versione.

**Stato:** chiuso il 21 novembre 2026. [Rapporto](reports/ca/ca-0d.md): 3 pacchetti riproducibili, 27 prove dello strumento (5 nuove) e 117 del
prototipo verdi, numeri delle tre storie invariati. Il convertitore ora ignora BOM e CRLF della storia.

### CA-0e — Modificatori di incontro

**Risultato:** il regolamento definisce i modificatori di incontro come sistema (primitive, dichiarazione al tavolo, precedenza nello
stile di R00, solo partite di carriera, nessun bot che bara da solo) e un catalogo dice quelli concreti che le storie nominano; il
formato e lo strumento li risolvono e li controllano. Passo con proposta.

**Stato:** proposta del 26 novembre 2026 ([rapporto](reports/ca/ca-0e.md)): sei primitive in una sezione nuova R08a, catalogo
`docs/carriere/modificatori.md`, formato 0.2, principale 2. Decisa il 26 novembre 2026 ([DC5](#decisioni)): cinque primitive, senza
Mazzo. Attuata il 26 novembre 2026 dopo la chiusura di SB-34 ([DC6](#decisioni), [DC7](#decisioni)): regolamento 2.3 con R08a, Set Base
1.0.4 (solo il regolamento richiesto), [catalogo dei modificatori](carriere/modificatori.md) 0.1 coi sei della principale, formato 0.2, strumento che
risolve e controlla i modificatori, pacchetti di forma 2 con principale alla versione 2 ([attuazione](reports/ca/ca-0e.md#attuazione)). **Chiuso** il 26 novembre 2026
dopo la revisione della regia ([DC8](#decisioni), [chiusura](reports/ca/ca-0e.md#chiusura)).

### CA-0g — Client delle carriere

**Risultato:** la mini-carriera «prova» si gioca nella shell React con la scena di dialogo e la bacheca del prototipo, e il banco della
fluidità gira nel client. Progressi lato server e partite vere contro computer restano a CA-0f. Sbloccato dalla chiusura di C5 (30
novembre 2026), che chiude anche il confine di [DC1](#decisioni) su `client-web` per questo blocco, dopo la decisione sulla proposta.

**Stato:** proposta consegnata il 30 novembre 2026 ([rapporto](reports/ca/ca-0g.md)): otto fasi G0–G7, dalla estrazione del motore in
`tools/carriere` alla chiusura con la prova del proprietario; interruttore di build spento nella build di DE-1; pacchetti importati alla
build dietro una fonte sostituibile da CA-0f; salvataggio locale provvisorio e partite simulate; regola di `Size` a parte per gli asset
delle carriere e font OFL solo nella loro parte. Decisa il 30 novembre 2026 con le raccomandazioni ([DC9](#decisioni)); asset e font corretti da [DC11](#decisioni).
**G0** fatta e accettata il 30 novembre 2026 ([rapporto](reports/ca/ca-0g-g0.md), [DC10](#decisioni)): motore, mappa e cast in `tools/carriere`, tracce di
conformità della «prova» in `tools/carriere/tracce/`. **G1** fatta e accettata il 1 dicembre 2026
([rapporto](reports/ca/ca-0g-g1.md), [DC13](#decisioni)): scheda «Carriera» e «prova» di solo testo a interruttore acceso, build
normale identica. **G2** accettata il 2 dicembre 2026 ([rapporto](reports/ca/ca-0g-g2.md), [DC15](#decisioni)): la «prova» nella scena
vera con immagini e Russo One, picco di texture 30,01 MiB su 32. **G3** accettata
il 2 dicembre 2026 ([rapporto](reports/ca/ca-0g-g3.md), [DC18](#decisioni)): `CareerBench`, zero difetti visibili sulla prima scena della «prova», difetto di
prova rilevato. **G4** accettata il 2 dicembre 2026 ([DC21](#decisioni)). Ritratti animati nella «prova», picco statico 30,74 MiB su 32.
Dopo il raccordo di [DC20](#decisioni), due giri validi a zero difetti visibili e 12/12 iniezioni rilevate.
[Rapporto e catture G4](reports/ca/ca-0g-g4.md). **G5** accettata il 3 dicembre 2026 ([DC22](#decisioni)).
Bacheca ferma con stati verificati sulle tracce. Ritmo in Edge, `VerifyCareers`, banco e `Size` verdi. `dist` standard identica alla base a parità di SB-33m.
Vanno in G6 il pulsante «Continua verso…» e il doppio azionamento al tocco in scena nel nodo D. [Rapporto e catture G5](reports/ca/ca-0g-g5.md). **G6** fatta il 3 dicembre 2026: bacheca viva coi tempi e i semi del prototipo, «Continua verso…» ed «Entra» (DC22 (1)), pulsanti nativi in scena per il tocco nel nodo D (DC22 (2)). Test, link, regole e 8 mutazioni su 8 verdi. Nel turno esclusivo: `VerifyCareers` verde nei sei giri, `Build` e `Size` verdi, `dist` standard identica alla base su 30 file, sonda del tocco nel nodo D da 8/8 a 0/8 (clic 0/3), catture affiancate. `CareerBench` (con `sharp` installato dal registro npm col permesso del proprietario): bacheca senza difetti visibili, ma veli o lampeggi nelle scene a CPU 4× sia sulla base sia su G6, nello stesso istante; STOP 2. L'indagine sul portatile dà base rossa 4 giri su 11 e G6 4 su 10 nella prima scena a 4×, stesso meccanismo (Mara che scivola, schermo indietro di un fotogramma), nessun carico in più da G6; bacheca G6 allineata al banco del prototipo sulla stessa macchina. [Rapporto G6](reports/ca/ca-0g-g6.md). Il proprietario ha chiuso lo STOP 2: «Accept G6 as is». Rivista dalla regia il 4 dicembre 2026: diff nel perimetro, nessun atteso, soglia o rilevatore cambiato, verificatori più severi (cartoncino ed «Entra», lettera trascinata, «Continua verso» pari a `statiMappa`), evidenze 1,5 MB; sulla bacheca il banco riporta i fotogrammi lunghi senza soglia, come il prototipo. **G6 accettata** il 4 dicembre 2026 dopo la prova dal vivo ([DC23](#decisioni)). **G7** attuata il 4 dicembre 2026 senza le verifiche esclusive ([rapporto](reports/ca/ca-0g-g7.md)): il nuovo accesso di [DC35](#decisioni) (1) è un ricaricamento fatto da Safari (chiusura pulita del WebSocket nel log del server, nessun percorso del client dall'hub all'accesso della carriera); la riga dell'accesso della carriera sta dentro la scheda, che resta montata anche durante `connecting`; nuova sonda `career-login-probe.mjs`. Verifiche esclusive fatte il 4 dicembre 2026 col via della regia: build spenta identica alla base su 30 file, sonda dell'accesso 19/19 nelle due viewport (base rossa, una mutazione rossa per correzione), sonda del tocco 0/8 e 0/3, `VerifyCareers` (vedi rapporto). Dopo la riprova di [DC36](#decisioni), il ritardo al tocco dei nodi: a ogni apertura o chiusura del cartoncino la bacheca rifaceva la disposizione, ripartiva il ciclo dello strato vivo e React ridisegnava il feltro; ora disposizione memorizzata e feltro `React.memo`, nessun cambiamento di ciò che si vede né dei tempi; nuova sonda `career-board-tap-probe.mjs` (gestori a CPU 4× da circa 60 a 29–46 ms, base e due mutazioni rosse); verifiche esclusive di nuovo verdi. **Prossimo:** la riprova breve del proprietario sul telefono.

### CA-0f — Motore delle carriere lato server

**Risultato:** il server diventa l'autorità sul giro delle carriere: motore del giro in Java legato dalle tracce di conformità al
motore TS, giro e fatti dell'account salvati in SQLite, partite di carriera vere con l'esito deciso dal server, fatti di ricompensa
registrati una volta per account che EC-1 trasformerà in movimenti e saldi. Con la prova del proprietario sulla «prova» chiude CA-0.

**Stato:** proposta del 1 dicembre 2026 ([rapporto](reports/ca/ca-0f.md)), decisa lo stesso giorno con due correzioni della regia
([DC12](#decisioni)). Fasi F0 → F1 → F2 → F3 → F5 → F4 → F6; i modificatori in un blocco a sé dopo CA-0, prima di CA-2. **F0** fatta e accettata il 1 dicembre 2026 ([rapporto](reports/ca/ca-0f-f0.md),
[DC14](#decisioni)). **F1** accettata il 2 dicembre 2026 ([rapporto](reports/ca/ca-0f-f1.md), [DC16](#decisioni)): lettore dei pacchetti
e motore del giro in Java, uguali al TS sulle tracce. **F2** accettata il 2 dicembre 2026 ([rapporto](reports/ca/ca-0f-f2.md), [DC19](#decisioni)): giro salvato con revisione, comandi
STOMP, la «prova» giocata fino al finale e ritrovata dopo il riavvio. **F3** fatta il 3 dicembre 2026, ferma al punto 2 ([rapporto](reports/ca/ca-0f-f3.md)):
partite vere create e lette dal server, V006, regolamento 2.5 e Set Base 1.0.6. Ripresa il 4 dicembre 2026 ([DC24](#decisioni)):
`AccountToolTest` alla versione 6, cast nell'immagine Docker e `prova.py` sulla V007 simulata, righe nella tabella delle aree; `Test`,
manifest, jar e client eseguiti; `CareerContextTest` (F3, mai eseguita prima) corretta alla riga 282 con la risposta del proprietario
alla domanda 4 e verde. Nel secondo contesto completo un rosso nuovo e intermittente del Maestro (`LiveNoHiddenInformationTest`),
fuori dal percorso di F3: con la domanda 7 va nel registro e a un blocco breve del Set Base, e F3 si chiude. **F3 accettata** il 4 dicembre 2026 ([DC26](#decisioni)). **F5** avviata il 4 dicembre 2026 con i vincoli di EC-1 ([DC27](#decisioni)): proposta
decisa il 4 dicembre 2026 ([DC28](#decisioni)), con `CAR003_FACTS` in V007, sei tipi di fatto, calendario di Roma e formato 0.3.
**Attuata** lo stesso giorno ([rapporto](reports/ca/ca-0f-f5.md#attuazione)): fatti scritti una volta per account e chiave nelle transazioni
del giro, nessuno dalla «prova»; mutazioni 10 su 10; verifiche verdi salvo il rosso noto R36 nel contesto completo; sul portatile `vite build` non esce
(anche sulla base), le 490 prove del client verdi file per file: voce R37 del registro ([DC29](#decisioni)). Rivista dalla regia ([rapporto](reports/ca/ca-0f-f5.md#revisione-della-regia)). **F5 accettata** il 4 dicembre 2026 ([DC30](#decisioni)).
**F4** avviata il 4 dicembre 2026, passo con proposta ([DC31](#decisioni)): proposta consegnata lo stesso giorno ([rapporto](reports/ca/ca-0f-f4.md)).
La fonte del server usa la connessione della sessione, con revisione, impronta e i codici di errore di `docs/api.md`. «Gioca» porta al
tavolo vero e si torna alla scena dopo `leave`, anche dopo un ricaricamento a metà partita. Fonte locale e partite simulate escono dalla
build; gli ospiti vedono il modulo di accesso. `VerifyCareers` e `CareerBench` girano contro un doppio del server in Playwright, più una
parte col server vero; il finale col server vero si prova una volta. Cinque domande: file fuori da `career/**`, pulsanti dell'esito al
tavolo, come provare la «prova», «Ricomincia da capo», G7 dopo F4. Decisa lo stesso giorno ([DC32](#decisioni), punto 4 corretto da
[DC33](#decisioni)). **Attuata** il 4 dicembre 2026 ([rapporto](reports/ca/ca-0f-f4.md#attuazione)): fonte del server con revisione e
impronta, «Gioca» al tavolo vero e ritorno alla scena, «Ricomincia la carriera» come giro nuovo, codice delle carriere di `session.ts`
dietro l'interruttore (build spenta identica alla base); verifiche verdi, nessun rosso nuovo. Rivista dalla regia. **F4 accettata** il 4 dicembre 2026 ([DC34](#decisioni)).
**F6** fatta il 4 dicembre 2026 ([rapporto](reports/ca/ca-0f-f6.md)): un solo «Continua» a fine partita di carriera, il pacchetto una volta
sola nel chunk delle carriere, formato delle carriere 1.0 (il giro salvato riparte dall'inizio del nodo, come dopo una versione salita),
righe delle aree; l'interruttore resta fino a CA-1 ([DC12](#decisioni)). Rivista dalla regia; prova del proprietario sul telefono superata.
**F6 accettata** il 4 dicembre 2026 ([DC38](#decisioni)): **CA-0f e CA-0 chiuse**.

## CA-1 — Tutorial

Piano scritto il 4 dicembre 2026 dalla regia e approvato dal proprietario lo stesso giorno («Sì, scrivilo», [DC40](#decisioni)). Parte dalle
precisazioni del proprietario e da un confronto con un secondo parere (Fable, sola lettura), le cui quattro proposte il proprietario ha
accolto. La scaletta e i dialoghi restano nel [serbatoio](design/carriere/tutorial.md), senza valore normativo ([DC4](#decisioni)). Dove il
serbatoio parla di «mosse scriptate» o di last resort nella partita a tre, vale questo piano.

**Che cosa c'è già.** Il pacchetto `tutorial` si gioca da CA-0:
- cinque scene e tre partite semplici contro il computer;
- la scelta muta «con chi stai» e la risposta alla combriccola;
- l'epilogo del fallimento con l'achievement nascosto.

**Criterio di chiusura di CA-1:**
- un account nuovo gioca il tutorial prima di ogni altra cosa, guidato da indizi, e alla fine trova aperto il resto del gioco;
- chi lo salta ha le stesse ricompense, senza gli achievement;
- gli account esistenti non restano chiusi fuori;
- le carriere sono nella build degli amici senza interruttore, e la «prova» non ci entra;
- il proprietario l'ha provato sul telefono.

### Scelte

1. **Il tutorial è il cancello.** Si gioca all'inizio, prima di ogni altra cosa: gioco libero, negozio, bacheca degli achievement e ogni
   altra modalità si aprono solo dopo. Gli sblocchi degli starter di Mara e Spazienzio nelle scene sono scenografici, perché ogni account li ha
   già ([E11](ec-plan.md#decisioni) (4)).
   - **Lato server:** il cancello vale almeno per code, partite fuori carriera e negozio; nel client da solo sarebbe cosmetico.
   - **Se il tutorial non è giocabile** (per esempio un modificatore che il server non applica, [DC39](#decisioni)), il cancello non c'è:
     non deve chiudere fuori tutti.
2. **Tre stati per account:** `da fare`, `saltato`, `completato`; il cancello si apre con gli ultimi due.
   - **Chi salta** ottiene tutte le ricompense del tutorial ma non i suoi achievement:
     - gli starter, che ha comunque;
     - lo sblocco della carriera principale, senza il segno `tutorial_con`, quindi la principale avrà battute di ripiego;
     - il premio del [modello economico](economia/modello.md), oggi 1 jolly; altre cifre si decidono in EC.
   - **Il premio si paga una volta sola**, legato a un fatto unico «tutorial chiuso»: chi salta e poi gioca il tutorial non incassa due volte.
   - **«Salta»** sta all'inizio e anche nella schermata di ritento, con una conferma che dice che cosa si perde.
   - **Salto a metà:** gli achievement già presi restano.
   - **Rigioco:** il tutorial si rigioca dall'elenco delle carriere, da scena 0; si possono ancora prendere gli achievement.
   - **Gli account esistenti** passano a `saltato`: nessun amico resta chiuso fuori.
   - **Il finale fallito** riporta alla scelta di scena 4, anche dopo la chiusura dell'app; il cancello resta chiuso finché non si sceglie
     di restare.
3. **Guida: indizi detti dall'alleato, su eventi.** L'indizio è un fumetto del personaggio che ha preso le parti del giocatore, nella sua
   voce, scritto nel pacchetto.
   - **Quando scatta:** su ciò che succede, non sul numero del turno. Prima della mossa: prima bound giocabile, colpo grosso
     dell'avversario, «Fermati!» in mano, last resort che entra. Dopo la risoluzione: «è arrivata prima lei», carta annullata, parata che
     carica V. Gli eventi sono una lista chiusa, definita dal formato.
   - **Quanti:** ciascuno una volta, al più uno per turno, mai al ritento ([D15](product-roadmap.md#decisioni-del-proprietario)); 5–6 per
     partita al massimo.
   - **Bagliore:** un bagliore leggero sulla carta che l'indizio nomina.
   - **Niente mosse suggerite o forzate**, niente «cosa farebbe Mara?».
4. **Computer del tutorial (corretta da [DC41](#decisioni)).** Facili in tutte e tre le partite; il Normale resta per le altre carriere.
   Le partite si costruiscono perché il giocatore non perda né pareggi quasi mai: prima il mazzo dell'avversario composto con la
   lista di `Mazzo`, poi un avversario a copione dove la lista non basta. Le misure di [CA-1m0](reports/ca/ca-1m0.md) dicono che il
   Normale e la sola lista non bastano.
5. **Last resort nella partita 2, col «mazzo corto».**
   - **Primitiva nuova del regolamento:** `Mazzo`. Un posto parte con le N carte regolari del suo starter elencate dal catalogo, una lista
     dichiarata e non casuale; basic, bound e last resort restano. È il caso che [DC5](#decisioni) (5) aspettava.
   - **Nome in tono**, per esempio «Grappino s'è mangiato mezzo mazzo», dichiarato e mostrato come vuole R08a.
   - **Partita 2 (Spazienzio contro Piera), su entrambi i posti,** con 8 carte: la last resort entra verso il turno 7 e chiude la
     partita ([DC41](#decisioni)); punto di partenza la lista morbida di [CA-1m0](reports/ca/ca-1m0.md#proposta-condizionata-alle-domande).
     La last resort di Spazienzio è la generica «Addosso!!!», quella di Piera l'«Ultimo Giro». La lista garantisce anche che si vedano
     le carte da insegnare.
   - **Ripiego:** se la partita 2 risulta troppo carica, il mazzo corto va anche nella partita 1.
   - **Mazzi:** nel tutorial l'alleato gioca solo il suo starter, non un mazzo salvato; il regolamento lo dice insieme alla primitiva.
   - **La FFA resta,** perché è la rissa e la firma del gioco, e insegna solo bersagli, frecce e «chi colpisce chi». Si costruisce con le
     stesse leve delle altre partite ([DC41](#decisioni)): col posto di Mara oggi è persa in partenza.
   - **Le altre cinque primitive** restano non applicate fino al blocco dei modificatori, prima di CA-2.

### Blocchi di CA-1

| Blocco | Cosa | Quando | Passo | Stato |
|---|---|---|---|---|
| CA-1m0 | **Misure** col runner, senza codice: durata dei due duelli e della FFA; turno d'ingresso della last resort con N = 8, 10, 12; vittorie di un giocatore ingenuo (Facile al posto dell'umano) contro il Normale. Propone N, la lista e se serve il Facile | quando la macchina è libera (dopo QI-3a) | con proposta | Fatto il 5 dicembre 2026, fermo su STOP 2 ([rapporto](reports/ca/ca-1m0.md)): la last resort fa da chiusura (turno 7 con N = 8), i pareggi salgono al 12–16%, l'ingenuo vince l'11–12% contro il Normale, la FFA col posto di Mara è persa in partenza. Rivisto dalla regia; domande decise dal proprietario ([DC41](#decisioni)) |
| CA-1m | **Mazzo corto:** revisione del regolamento (primitiva `Mazzo`, mazzo dell'alleato nel tutorial, computer Facili nel tutorial per [DC41](#decisioni), precisazione di R01 2.5 per [DC39](#decisioni)), liste delle tre partite costruite perché il giocatore non perda né pareggi quasi mai, avversario a copione solo se la lista non basta, catalogo dei modificatori, applicazione sul server della sola `Mazzo` | dopo CA-1m0 ed EC-1b | con proposta | Proposta scritta il 5 dicembre 2026 ([rapporto](reports/ca/ca-1m.md)), sul regolamento 2.6 non ancora committato di EC-1b: regolamento 2.7, liste da misurare, server dopo EC-1b. Decisa il 5 dicembre 2026 ([DC43](#decisioni)): attuazione dopo l'accettazione di EC-1b |
| CA-1a | **Server:** tre stati del tutorial, fatto unico «tutorial chiuso» e fatto «saltato» per l'economia, account esistenti a `saltato`, cancello lato server, rifiuto dell'apertura delle carriere non giocabili ([DC39](#decisioni)) | dopo EC-1b; con CA-1m o subito dopo | diretto | — |
| CA-1b | **Formato e strumento:** formato 1.1 con gli indizi su eventi (lista chiusa), pacchetto del tutorial con indizi e mazzo corto | dopo CA-1m | diretto | — |
| CA-1c | **Client:** indizi sul tavolo con bagliore, ingresso e «Salta», cancello nelle schermate, build degli amici con le carriere e senza «prova» | dopo CA-1a e CA-1b | a fasi | — |
| CA-1d | **Prova del proprietario sul telefono;** poi, come ultimo atto, si toglie l'interruttore e il cancello si accende per gli amici | dopo CA-1c | — | — |

**Dipendenze.**
- I blocchi sul server (CA-1m, CA-1a) vanno dopo EC-1b: stessi file, stessa transazione, un jar alla volta nella stessa cartella. Le
  revisioni del regolamento di EC-1b e di CA-1m prendono il numero di versione nell'ordine in cui si fanno.
- Il pacchetto che usa `Mazzo` (CA-1b) entra solo dopo che il server la applica: altrimenti il tutorial diventa ingiocabile (R01 2.5).
- Il premio del tutorial: se EC-1b lo lega al finale, CA-1a lo sposta sul fatto unico «tutorial chiuso».

**Da allineare quando si toccano:**
- la riga di CA-1 nella [roadmap](product-roadmap.md#ca--carriera-single-player) («scriptate col runner con seme»);
- la scaletta del serbatoio (`design/carriere/tutorial.md`, partite 1–3 e domanda aperta 2).

## Decisioni in vigore

Una riga per punto, dal registro DC qui sotto; il registro prevale. Non compaiono le accettazioni di fasi e le scelte esaurite con CA-0.

- Formato delle carriere normativo (1.0); storie e dialoghi nel serbatoio senza valore normativo, scaletta del tutorial compresa (DC4,
  DC40).
- Strumento in TypeScript, prototipo come suo utilizzatore (DC2, DC3).
- Modificatori: catalogo condiviso [modificatori.md](carriere/modificatori.md), limiti dei parametri nel catalogo (DC5 (4), DC8 (2));
  cinque primitive più `Mazzo` (DC40, da attuare in CA-1m); applicati solo dal blocco dei modificatori: `Mazzo` in CA-1m, il resto
  prima di CA-2 (DC12, DC40).
- Motore in Java, server come autorità; partite di carriera a Normale fisso, tranne il tutorial con computer Facili (DC12, DC41 (3)).
- Le vittorie del tutorial sono valide e danno i fatti di prima vittoria come nelle altre carriere: unica eccezione a «valida solo a
  Normale o superiore»; non danno scala, missioni né ripetizioni (DC43 (6)); resta il fatto unico «tutorial chiuso» per il premio di
  fine tutorial (DC42, da attuare in CA-1m con EC-1b).
- Economia della carriera: 10 tappi a ripetizione vinta entro 950 di vittorie al giorno, pareggio come sconfitta, giorno di Roma (DC12).
- Ripetere una carriera: «Ricomincia la carriera» fa un giro nuovo, l'account resta; niente azzeramento totale (DC33).
- Fatti: prima vittoria solo con duelli validi (eccezione del tutorial, DC42), tappe e sblocchi una volta per account, nessun fatto
  dalla «prova» (DC27, DC28 (2)).
- La «prova» non entra mai nella build degli amici; interruttore di build tolto con CA-1 (DC12).
- Asset delle carriere caricati per carriera, tetto di 32 MiB di texture decodificate per schermata (DC11 (4)).
- Font distribuiti ammessi se OFL e non modificati, regola del client (DC11 (5)).
- Carriera non giocabile: il server rifiuta anche apertura e avanzamento, regolamento prima (DC39, da attuare in CA-1m: DC43 (4)).
- CA-1: tutorial come cancello, tre stati per account, premio una volta, indizi detti dall'alleato su eventi, last resort nella partita
  2 col mazzo corto (DC40, DC41 (1)); partite costruite perché il giocatore non perda né pareggi quasi mai, Facile in tutte e tre
  (DC41 (2), (3)); nel tutorial l'alleato gioca solo il suo starter (DC40).
- CA-1m: soglie della misura del tutorial e N diversi per posto nella partita 2; se le liste non bastano, STOP e proposta a parte;
  catalogo dei modificatori e strumento con `Mazzo` in CA-1m (DC43).
- Equilibrio della FFA a tre: lavoro futuro del Set Base, forse con una lista di carte vietate (DC41 (4)).
- Tocco lento della bacheca in Safari: si riprende con l'app per iOS (DC37).

## Decisioni

Colonna «Stato» aggiunta dalla pulizia [QI-Dp](reports/qi/qi-dp.md) del 5 dicembre 2026, con i rilievi del
[censimento QI-D](reports/qi/qi-d.md#carriere-dc1dc41) e DC42; stati e «punto n» come nel [registro della roadmap](product-roadmap.md#decisioni-del-proprietario).
Chi supera una decisione ne aggiorna lo Stato nello stesso commit.

| Id | Data | Decisione | Fonte | Stato |
|---|---|---|---|---|
| DC1 | 20 novembre 2026 | CA-0 in due parti: formato, strumento e pacchetto subito; modificatori, motore e client dopo SB-28, SB-30 ed EC-0 e C5. Prima di allora niente `client-web`, `server`, regolamento e documenti di set | Piano approvato dal proprietario: «Approvo» | esaurita con CA-0 (DC38) |
| DC2 | 20 novembre 2026 | Lo strumento è in TypeScript, riusando il codice del prototipo e il linguaggio del client | Stesso | in vigore |
| DC3 | 20 novembre 2026 | Il prototipo diventa un utilizzatore dello strumento: un solo convertitore | Stesso | in vigore |
| DC4 | 20 novembre 2026 | Adesso diventa normativo solo il formato; storie e dialoghi restano nel serbatoio, senza valore normativo, fino all'avvio di CA-1 e CA-2 | Stesso | per CA-1 il piano approvato con DC40 tiene scaletta e dialoghi nel serbatoio, senza valore normativo (dedotta, da confermare) |
| DC5 | 26 novembre 2026 | Proposta di CA-0e approvata con le raccomandazioni della regia: (1) attuazione dopo la **chiusura** di SB-30a, come regolamento 2.3; (2) S1, lettura (a): Protezione degli oggetti di Piera e Vista in meno per il giocatore; (3) Recupero ogni 3 turni, l'ultima carta regolare scartata, deterministico e mostrato; (4) catalogo condiviso `docs/carriere/modificatori.md`; (5) **niente primitiva Mazzo** finché una storia vera non la usa, come per le estensioni del formato (CA-0b): le primitive sono cinque | Proprietario: «Come raccomandi tu», sulla [revisione della regia](reports/ca/ca-0e.md#decisione-del-proprietario) | punto 5 superato da DC40 (primitiva `Mazzo`) |
| DC6 | 26 novembre 2026 | L'attuazione di CA-0e aspetta anche la chiusura di SB-34: SB-34 scrive `docs/sets/base.md` e `scripts/check-rules.py`, e il set deve richiedere il regolamento pubblicato, quindi il passaggio alla 2.3 tocca lo stesso documento | Proprietario: «aspettiamo di chiudere anche sb 34 a questo punto» | in vigore |
| DC7 | 26 novembre 2026 | Eccezione a DC1 per l'attuazione di CA-0e, solo per il passaggio di versione: il regolamento 2.3 porta il Set Base alla 1.0.4 (il set richiede il regolamento pubblicato), quindi possono cambiare `server/src/main/resources/sets/base.json` (generato) e la riga della versione in `MatchArchiveTest.java`; nessun codice di `server/src/main` | Proprietario: «Sì, approvo» | in vigore |
| DC8 | 26 novembre 2026 | CA-0e chiuso con le raccomandazioni della regia sulle domande 1–3 dell'attuazione: (1) i testi dei sei modificatori restano come li ha scritti l'esecutore; (2) i limiti dei parametri restano nel catalogo, non nel regolamento; (3) i PDF di stampa rimasti al Set Base 1.0.2 sono del Set Base: si segnalano alla sua regia, nessun lavoro delle carriere | Proprietario: «Sì, chiudi» | in vigore |
| DC9 | 30 novembre 2026 | Proposta di CA-0g approvata con le raccomandazioni sulle domande 1–5 del [rapporto](reports/ca/ca-0g.md#decisione-del-proprietario): (1) fasi G0–G7 in quest'ordine, G0 subito, G1 mai in parallelo alla fase di DE-1 su `vite.config.ts` e `main.tsx`, G2 dopo l'ingresso dei lotti di SB-32 nell'atlante, CA-0g sul portatile con Playwright e banco mai insieme alle misure del Set Base; (2) carriere dietro un interruttore di build spento fino a CA-0f, nel client solo la «prova»; (3) salvataggio locale provvisorio senza migrazione e partite simulate fino a CA-0f; (4) asset delle carriere fuori dalla build normale e dai suoi limiti; a interruttore acceso picco di texture decodificate di una scena o della bacheca entro 32 MiB, derivati ridotti; (5) eccezione a C4-3 per Russo One, League Gothic e Caveat Brush (OFL), solo nella parte delle carriere. Il confine di DC1 su `client-web` cade per CA-0g nel perimetro di ciascuna fase; `server` resta escluso | Proprietario: «Come raccomandi tu» | punti 4 e 5 superati da DC11 |
| DC10 | 30 novembre 2026 | G0 di CA-0g accettata dopo la revisione della regia ([rapporto](reports/ca/ca-0g-g0.md#decisione-del-proprietario)): motore, mappa e cast in `tools/carriere`, tracce di conformità della «prova». Ratificato l'allargamento del perimetro ai soli sei indirizzi di link in tre documenti di design (risposta del proprietario all'esecutore: «Aggiorna i link»). Domanda 1: la storia «prova» resta in `prototipi/carriere/storie/` e si sposta in `tools/carriere/` nel primo blocco che alza comunque la sua versione; il segnaposto di Grappino lo decide G2 | Proprietario: «Sì, accetta» | in vigore |
| DC11 | 30 novembre 2026 | Correzione dei punti 4 e 5 di [DC9](#decisioni), dopo un ragionamento a banco con la regia. (4) Il peso scaricato e la memoria sono due cose diverse: il peso conta finché si gioca dal browser e si risolve caricando gli asset di una carriera solo quando la si apre, con la cache; la memoria delle texture decodificate conta anche nelle app (Capacitor e Tauri sono WebView). Per le carriere: asset caricati per carriera, fuori dal caricamento iniziale; **tetto di 32 MiB di texture decodificate per schermata** (una scena o la bacheca); peso scaricato per carriera solo riportato; derivati ridotti alla misura con cui si disegnano, anche per la qualità (niente mipmap). La build normale e i suoi limiti non cambiano. Alla regia del client si segnala che la somma di tutti i raster di `size.mjs` andrà sostituita da una misura per schermata anche per le carte, quando servirà. (5) Non un'eccezione per le carriere ma una **regola del client**: i font distribuiti sono ammessi se OFL, nei file originali non modificati (niente sottoinsiemi, per i nomi riservati), nell'inventario con licenza e impronta; C4-3 e la sua prova in `assets.test.ts` si aggiornano in G2. Le carriere usano Russo One, League Gothic e Caveat Brush; se usarne uno anche per il tavolo (Impact potrebbe mancare su iOS, D4 di C4) lo decide la regia del client | Proprietario: «Sì, correggi DC9 così» | in vigore |
| DC12 | 1 dicembre 2026 | Proposta di CA-0f approvata ([rapporto](reports/ca/ca-0f.md#decisione-del-proprietario)): domande 1, 2, 3, 5, 6, 7, 8 e 9 come le raccomandazioni (fasi F0–F6 e modificatori in un blocco a sé dopo CA-0; motore in Java con le tracce come contratto e il server come autorità; partite di carriera a Normale fisso col regolamento 2.5; 10 tappi per una ripetizione vinta entro 950 tappi di vittorie al giorno, pareggio come sconfitta, giorno e settimana da mezzanotte di Roma; CA-0f registra i fatti ed EC-1 li accredita; versione salita: si riprende dall'inizio del nodo, diritti né revocati né rinnovati; rarità del nodo e tappe nel formato 0.3; alleato con lo starter o un mazzo salvato conforme a R02). Due correzioni della regia: (a) la «prova» non entra mai nella build degli amici; CA-0 si chiude a interruttore acceso e l'interruttore si toglie con CA-1; (b) il regolamento 2.5 di F3 porta il Set Base 1.0.6, con file generati, copie client, asserzioni di versione e PDF di stampa nel perimetro di F3, avvisando prima la regia del Set Base | Proprietario: «Come raccomandi tu» | in vigore; Normale fisso, eccezione del tutorial: DC41 (3) e DC42; modificatori: `Mazzo` anticipata da DC40 in CA-1m |
| DC13 | 1 dicembre 2026 | G1 di CA-0g accettata dopo la revisione della regia ([rapporto](reports/ca/ca-0g-g1.md#decisione-del-proprietario)) | Proprietario: «Sì, accetta» | in vigore |
| DC14 | 1 dicembre 2026 | F0 di CA-0f accettata dopo la revisione della regia ([rapporto](reports/ca/ca-0f-f0.md#decisione-del-proprietario)): tracce di tutorial e principale, legame personaggio → starter in `cast.json` controllato sui mazzi del set, avviso sui nodi tolti. Domande: (1) la riga «Carriere» della tabella delle aree aggiunge i mazzi del set fra ciò che fa girare `Check` e `Test` delle carriere (scritta dalla regia); (2) l'avviso sui nodi tolti basta quando si genera la versione nuova | Proprietario: «Sì, accetta» | in vigore |
| DC15 | 2 dicembre 2026 | G2 di CA-0g accettata dopo la revisione della regia ([rapporto](reports/ca/ca-0g-g2.md#decisione-del-proprietario)): scena con le immagini; misure dei derivati come consegnate (ritratti 683×1024, sfondi 1536×1024, sprite al doppio della misura disegnata). La regia ha aggiunto a `.gitattributes` l'eccezione per gli spazi a fine riga degli `OFL.txt` originali | Proprietario: «Sì, accetta» | in vigore |
| DC16 | 2 dicembre 2026 | F1 di CA-0f accettata dopo la revisione della regia ([rapporto](reports/ca/ca-0f-f1.md#decisione-del-proprietario)): lettore dei pacchetti e motore del giro in Java. Domande: (1) la «prova» resta nel jar, F2 decide se nasconderla fuori dal profilo di sviluppo; (2) le impronte di `CareerMapTest` si ricalcolano a mano col TS fino a F4; (3) la riga «Carriere» della tabella delle aree aggiunge le prove del server per pacchetti e tracce (scritta dalla regia) | Proprietario: «Sì, accetta» | in vigore |
| DC17 | 2 dicembre 2026 | G3 e F2 partono insieme, come proposti dalla regia, passo diretto. (1) **Turni:** verifiche esclusive prima a G3, poi a F2; `client-web/dist` è comune. (2) **G3:** banco sulla sola scena della «prova»; la scena non si tocca, fondo grigio e difetto di prova li inietta lo strumento; bocche e bacheca dichiarate «non coperte» fino a G4 e G5; un difetto vero si riporta, nessuna soglia cambia. (3) **F2:** il perimetro comprende anche `DestinationPolicy.java`, i repository, `application*.yml` e i test; il conteggio delle migrazioni passa da 4 a 5 in `ApplicationSchemaTest`, `SetBaseDecksMigrationTest`, `MatchArchiveRecoveryTest` e `MatchArchiveTest`, unico atteso che cambia. (4) La «prova» è nascosta di default sul server e visibile solo con una proprietà accesa in `local` e nei test. (5) «Giocabile o motivo» si sposta da F2 a F3, perché il legame personaggio → starter sta in `cast.json` e non nei pacchetti. (6) SB-33 dopo F2; il suo posto rispetto a F3 si concorda con la regia del Set Base | Proprietario: «Sì, via a entrambi» | punto 6 superato da DC19 |
| DC18 | 2 dicembre 2026 | G3 di CA-0g accettata dopo la revisione della regia ([rapporto](reports/ca/ca-0g-g3.md#decisione-del-proprietario)): `CareerBench` sulla prima scena della «prova». La regia ha corretto un carattere di controllo nel README del client e scritto la riga del banco nella tabella delle aree. Il cambio d'espressione dello stesso ritratto in scena va coperto in G4 | Proprietario: «Sì, accetta così» | in vigore |
| DC19 | 2 dicembre 2026 | F2 di CA-0f accettata dopo la revisione della regia ([rapporto](reports/ca/ca-0f-f2.md#decisione-del-proprietario)): giro salvato sul server. Domande: (1) i due rossi preesistenti vanno nel registro (R27, R28, scritti dalla regia) e i due strumenti si correggono in un blocco breve **dopo** la chiusura di SB-33; (2) che il profilo dell'istanza degli amici nasconda la «prova» lo prova DE-1b. Corregge DC17 (6): SB-33 è in corso su un'altra macchina su una build senza F2 e resta valido per il Set Base, perché F2 non tocca `model/**`, regolamento o set; fino alla sua chiusura niente push da questa macchina e F3 non parte; dopo l'unione si rilanciano `Test`, `TestServerContext` e manifest sullo stato comune. G4 può partire subito | Proprietario: «Sì, accetta così» | in vigore |
| DC20 | 2 dicembre 2026 | STOP 2 di CA-0g G4 (salto al cambio d'espressione di Piera nel nodo D): sì al raccordo della posa durante la dissolvenza di 180 ms, per ogni personaggio e ogni cambio d'espressione, in tempo reale; dopo 180 ms la posa è quella del prototipo. Il salto viene prima di tutto dal rimbalzo (-5% in altezza, +2% in basso), che ha la stessa formula nel prototipo, e non si nasconde allineando immagine e posa nello stesso fotogramma. Il banco confronta lo stesso personaggio anche a cavallo del cambio d'immagine, con la soglia del 3% e un difetto iniettato; dove non ci sono confronti utili scrive «non coperto», mai zero; nessuna soglia o esclusione si allarga. Giri: uno sul nodo D senza raccordo, che deve fallire, due finali sulla build corretta, uno coi difetti iniettati. Il raccordo lo giudica il proprietario dal vivo | Proprietario: «Sì, confermo» | in vigore |
| DC21 | 2 dicembre 2026 | G4 di CA-0g accettata dopo la revisione della regia e la prova dal vivo ([rapporto](reports/ca/ca-0g-g4.md#decisione-del-proprietario)). Le bocche vanno più veloci che nel prototipo: è una piccolezza, da sistemare in seguito. Causa trovata dalla regia: nel prototipo la pausa sulla punteggiatura quasi non agiva (indice frazionario), nel client agisce. La regia propone la correzione come primo passo di G5. Limite del banco: a 4× gli zeri al cambio d'espressione non provano il raccordo | Proprietario: «la accetterei, ma le animazioni delle bocche mi sembra che vadano più veloci di come le avevamo fatte nel prototipo. è cmq una piccolezza, la possiamo sistemare anche in seguito» | in vigore |
| DC22 | 3 dicembre 2026 | G5 di CA-0g accettata dopo la revisione della regia e la prova dal vivo ([rapporto](reports/ca/ca-0g-g5.md#decisione-del-proprietario)): ritmo delle bocche come nel prototipo, bacheca ferma con gli stati di `statiMappa`. La sonda del ritmo conta solo gli intervalli interni a una scrittura: i tratti ai bordi sono previsti dal tempo assoluto del prototipo, e i minimi della simulazione di G4 (949 e 280 ms) erano un effetto della simulazione. Vanno in **G6**: (1) il pulsante «Continua verso…» del prototipo e l'«Entra» del cartoncino (oggi si entra toccando il nodo disponibile); (2) il doppio azionamento al tocco in scena nel nodo D (il tap su «Vinci» salta la scelta seguente), presente già sulla base `14bd6e4` | Proprietario: «Sì, in G6» | in vigore |
| DC23 | 4 dicembre 2026 | G6 di CA-0g accettata dopo la revisione della regia e la prova dal vivo ([rapporto](reports/ca/ca-0g-g6.md#decisione-del-proprietario)): bacheca viva coi tempi e i semi del prototipo, «Continua verso…» ed «Entra», pulsanti nativi nei pannelli della scena. Le domande 1–5 del rapporto si chiudono così come consegnato: movimento invariato, posizione di «Continua verso» e cartoncino al tocco del nodo, nessuna lampada, puntini dell'evidenziatore come nel prototipo. La domanda 3 (tap su «Vinci» al telefono) passa alla prova su un telefono vero di G7. Il rosso del banco a CPU 4× sul portatile resta quello chiuso dal proprietario («Accept G6 as is») | Proprietario: «va bene così, accetta G6» | in vigore |
| DC24 | 4 dicembre 2026 | STOP 2 di CA-0f F3 ([rapporto](reports/ca/ca-0f-f3.md#decisione-del-proprietario)), domande come raccomandato dalla regia: (1) `AccountToolTest.refusesAnotherSchemaVersionAndNeverMigrates` passa alla versione massima 6, con le versioni inserite 6 («modified») e 7 («future»): è lo stesso cambiamento del conteggio delle migrazioni di DC17 (3), in un file non elencato; (2) «Gioca» resta un'azione di `act` (`{tipo: "gioca", mazzo?}`), senza aprire `/play` in `DestinationPolicy`; (3) le verifiche esclusive mancanti (contesto completo con lo scenario, manifest, jar, aree del client) partono subito: G6 è chiusa e non ne usa | Proprietario: «Sì, come raccomandi» | in vigore |
| DC25 | 4 dicembre 2026 | Risposte del proprietario nella sessione dell'esecutore della ripresa di F3, ritrovate dalla regia nella trascrizione ([rapporto](reports/ca/ca-0f-f3.md#decisione-del-proprietario)): (1) domanda 4: `CareerContextTest` entra nel perimetro per la sola riga 282, atteso `in-partita` come in `docs/api.md`, poi contesto e manifest rifatti; (2) domanda 7: il rosso intermittente di `LiveNoHiddenInformationTest` (Maestro) va nel registro come [R36](reports/rossi-noti.md), scritto dalla regia; F3 si chiude e la diagnosi va a un blocco breve del Set Base | Proprietario: «Yes, as recommended» (due volte) | in vigore |
| DC26 | 4 dicembre 2026 | F3 di CA-0f accettata dopo la revisione della regia ([rapporto](reports/ca/ca-0f-f3.md#decisione-del-proprietario)): partite vere create e lette dal server, V006, regolamento 2.5 e Set Base 1.0.6, cast nell'immagine Docker. Domande: (5) sì, il punto 2 dell'[allineamento fra le macchine](orchestrazione-lavoro.md#allineamento-fra-le-macchine) comprende anche `tools/carriere/pacchetti`, scritto dalla regia; (6) `git init -b` in `deploy/prove/prova.py` si corregge in un blocco del deploy, quando l'host è scelto. Prossima F5 | Proprietario: «Sì, accetta F3» | in vigore |
| DC27 | 4 dicembre 2026 | Avvio di F5 di CA-0f, passo con proposta: confermati per F5 i vincoli della regia Economia nel §9 di [EC-1](reports/ec/ec-1.md#9-che-cosa-serve-da-f3-e-f5) («Vincoli per F5, dalla regia Economia»): (1) catena: prima vittoria o ripetizione solo se ogni duello è valido, `gameId` e istante dell'ultimo duello vinto; (2) tappe e sblocchi senza guardare la validità, una volta per account; (3) il fatto PvP nasce dallo sblocco `pvp`; (4) il primo finale è solo della principale; (5) il 100% lo dichiara la storia, F5 prepara l'id; (6) funzione pura del calendario condivisa, in un package neutro fra `career` ed `economy`. V007 a F5, EC-1a da V008. Riferita dalla regia all'esecutore di F5 | Proprietario: «Sì, prepara F5» | in vigore; punto 1, eccezione del tutorial: DC42 |
| DC28 | 4 dicembre 2026 | Proposta di F5 di CA-0f decisa dopo la revisione della regia ([rapporto](reports/ca/ca-0f-f5.md#domande)): domande 1–5 come raccomandato. (1) Rarità e tappe nelle storie in un blocco di contenuti successivo; F5 prova `[Carta]` e `[Tappa]` su una storia dei test. (2) Nessun fatto dalla «prova», nemmeno achievement e interfaccia. (3) Il perimetro comprende il conteggio delle migrazioni da 6 a 7 in `ApplicationSchemaTest`, `MatchArchiveTest`, `MatchArchiveRecoveryTest`, `SetBaseDecksMigrationTest`, `AccountToolTest` (versioni inserite 7 e 8), `deploy/prove/prova.py` (migrazione simulata V008, schema 7/8) e la riga `tappa` di `client-web/src/career/plan.ts`. (4) Un nodo senza `[Carta]` scrive `vittoria:` senza rarità; nota della regia: CA-1 non toglie l'interruttore finché ogni nodo con partita di una carriera che dà premi non ha la sua `[Carta]`. (5) Nessun comando né `docs/api.md` per i fatti in F5 | Proprietario: «mi sembra tutto buono. Sono d'accordo con te» | in vigore |
| DC29 | 4 dicembre 2026 | Domanda 1 dell'attuazione di F5 di CA-0f ([rapporto](reports/ca/ca-0f-f5.md#domande)), decisa dalla regia per delega: `vite build` che non esce dopo aver scritto la build va nel registro come voce R37, della macchina e non di F5 (si ripete sulla base `5c351b62` e, riprovato dalla regia, anche col Node 24.13.0 isolato del progetto e col Node 26 di sistema). La diagnosi è un blocco breve a parte, a partire da un riavvio del portatile; finché non c'è, chi la incontra prova i file uno per uno e la dichiara «noto, voce R37». La revisione di F5 legge le 490 prove del client verdi file per file; l'accettazione resta del proprietario | Proprietario, delega alla regia per la notte: «Se si ferma su uno stop che puoi risolvere e decidere tu, fallo e mandalo avanti» | in vigore |
| DC30 | 4 dicembre 2026 | F5 di CA-0f accettata dopo la revisione della regia ([rapporto](reports/ca/ca-0f-f5.md#decisione-del-proprietario-sullattuazione)): `CAR003_FACTS` in V007, sei tipi di fatto, calendario di Roma, formato 0.3. Le tre scelte come raccomandato dalla regia: (1) `J_DATA` di `vittoria:` (rarità, set, partite) va bene per EC-1; (2) le prove dirette dei due motori sostituiscono la traccia di conformità con `[Carta]` e `[Tappa]`; (3) nella [tabella delle aree](aree-protette.md#partita-viva) una riga per `calendar/**` e i fatti, scritta dalla regia. Prossima fase F4 | Proprietario: «Yes, accept F5», alla domanda della regia «Accetti F5, con le tre scelte qui sopra come raccomandato?» | in vigore |
| DC31 | 4 dicembre 2026 | Avvio di F4 di CA-0f («Fonte del server»), passo con proposta: il client passa dalla fonte locale a quella del server, carriere salvate sul server e «Gioca» con partite vere. Riferita dalla regia all'esecutore di F4 | Proprietario: «Sì, prepara F4» e «Start it now» | in vigore |
| DC32 | 4 dicembre 2026 | Proposta di F4 di CA-0f decisa dopo la revisione della regia ([rapporto](reports/ca/ca-0f-f4.md#domande)): domande 1–5 come raccomandato, con le due precisazioni della regia. (1) F4 tocca `session.ts` e, solo nel ramo a interruttore acceso, `main.tsx` e `hub.tsx`; il codice delle carriere in `session.ts` sta dietro `__BM_CAREERS__`, così la build a interruttore spento resta uguale alla base. (2) `table.tsx` non si tocca: in una partita di carriera «Nuova partita» e «Torna all'hub» riportano alla scena; le etichette si rivedono in F6. (3) `VerifyCareers` e `CareerBench` contro un doppio del server in Playwright, più una parte col server vero fino alla sconfitta con i ricaricamenti; il finale col server vero lo prova una volta uno strumento che gioca a caso entro 45 minuti, come prova in più e non come condizione, poi la partita del proprietario. (4) «Ricomincia da capo» si toglie. (5) G7 di CA-0g dopo F4, sulla fonte del server | Proprietario: «Yes, as recommended» | punto 4 superato da DC33 |
| DC33 | 4 dicembre 2026 | Corregge il punto 4 di DC32. I giocatori ripetono le carriere già fatte per tentare altre strade: le ricompense della prima volta non si vincono di nuovo, le ripetizioni danno premi minori (già deciso: 10 tappi a ripetizione, [modello](economia/modello.md); i fatti di prima vittoria, tappe e achievement restano una volta per account, F5). Quindi in F4 il pulsante della bacheca **non si toglie**: «Ricomincia la carriera» manda `nuovoGiro` al server, anche a metà giro (non durante una partita), con una conferma se il giro non è finito; il giro riparte dall'inizio e l'account resta (rami esplorati, sblocchi, achievement, finali, fatti). Sparisce solo l'azzeramento totale della fonte locale (`restart`), che il server non ha e non deve avere | Proprietario: «un "resetta carriera" da qualche parte ci vorrebbe, perché i giocatori possono ripetere le carriere già fatte per tentare altre strade. ovviamnte, i reward del primo completamento non vengono vinti di nuovo, ma vengono vinti altri molto minori» | in vigore |
| DC34 | 4 dicembre 2026 | F4 di CA-0f accettata dopo la revisione della regia ([rapporto](reports/ca/ca-0f-f4.md#revisione-della-regia-sullattuazione)): fonte del server, «Gioca» al tavolo vero e ritorno alla scena, «Ricomincia la carriera» come giro nuovo, build spenta identica alla base. Domande dell'esecutore: (1) i tre script vecchi del client li sistema l'esecutore di F4 prima di chiudere: `career-browser.mjs` e `career-board-captures.mjs` si tolgono, con la riga del README del client; `career-touch-probe.mjs`, che la [tabella delle aree](aree-protette.md#client-web) cita per la sonda del tocco di G6, si adatta alla fonte del server invece di togliersi; la riga di `VerifyCareers` nella tabella la aggiorna la regia (ora vuole il jar). (2) Il doppione del pacchetto (13 KB) si toglie in F6. Prossimi: G7 di CA-0g, poi F6 | Proprietario: «Accetto, andiamo avanti», alla domanda della regia «Accetti F4, con la pulizia dei tre script fatta prima dal suo esecutore?» | in vigore |
| DC35 | 4 dicembre 2026 | Prova del proprietario su un telefono vero (G7 di CA-0g) sulla fonte del server: Safari su iPhone, Wi-Fi di casa, server `local` del portatile col jar di `30e27618` e build `Physical` a interruttore acceso. (1) Aprendo «Dov'è Grappino» dalla scheda Carriera il client chiede di nuovo l'accesso, poi entra; la pagina d'accesso della carriera in verticale è scomposta (scheda spostata a destra, «Accedi per giocare la carriera.» fuori dalla scheda, scuro sul legno; [cattura](reports/ca/ca-0g-g7/telefono-accesso-carriera.png)). Si diagnostica e si corregge in G7. (2) A fine partita di carriera il tavolo mostra le scelte comuni: ci va un solo «Continua», che riporta alla scena; in F6, che già rivede quelle etichette ([DC32](#decisioni) (2)). (3) Il resto va bene. | Proprietario: «Quando clicco su "dov'è grappino" in carriere mi fa riloggare e si vede cosi. Poi mi fa entrare», con una cattura; «Dopo le partite mi compare Comunque le scelte gioca di nuovo e torna all'hub, dovrebbe esserci qualcosa tipo "continua" e basta»; «Il resto mi sembra ok» | in vigore |
| DC36 | 4 dicembre 2026 | Riprova del proprietario sul telefono dopo le correzioni di G7 (Safari su iPhone, server `local` col jar di `a8c13e97`). (1) A fine partita di carriera restano «Torna all'hub» e «Nuova partita»: atteso, il solo «Continua» è di F6 ([DC35](#decisioni) (2)). (2) Cambiando a mano l'indirizzo verso la carriera si deve rientrare: il server registra una disconnessione 7 secondi dopo l'accesso (16:28:23–16:28:30), cioè un nuovo caricamento della pagina; è la regola di tutto il client (l'accesso non sopravvive a un ricaricamento), non cambia in G7. (3) **Il tocco in Safari è poco fluido**: c'è un ritardo fra la scelta di un nodo e la comparsa del cartoncino, e alla sua chiusura. Si diagnostica e si corregge in G7, prima di chiuderla. (4) Il resto va bene, compresa la pagina d'accesso. | Proprietario: «Ci sono sempre i pulsanti torna all'hub e nuova partita»; «Devo comunque riloggarmi quando cambio url per la carriera»; «Mi sembra poco fluido il tocco da safari, c'è un lag fra la selezione di un nodo e la comparsa della spiegazione e anche quando lo voglio chiudere»; «Il resto mi sembra che vada» | in vigore |
| DC37 | 4 dicembre 2026 | Terza prova del proprietario sul telefono, dopo la correzione del tocco sulla bacheca (`408539d4`): «sempre lento, ma forse un po' meglio». Il proprietario lascia il resto all'app per iOS. Lettura della regia: **G7 accettata e CA-0g chiusa**, con un residuo dichiarato, il tocco su nodo e «Chiudi» della bacheca ancora lento in Safari su iPhone, da riprendere con l'app per iOS ([AP](product-roadmap.md#ap--app-e-client-desktop)); non è misurabile dal portatile (WebKit non installato, DC36). Prossima F6 di CA-0f, col solo «Continua» a fine partita di carriera ([DC35](#decisioni) (2)) | Proprietario: «È sempre lento, ma forse è un po' meglio. Lasciamo fare, lo sistemeremo quando poi faremo l'app per iOS» | in vigore |
| DC38 | 4 dicembre 2026 | F6 di CA-0f accettata ([rapporto](reports/ca/ca-0f-f6.md#decisione-del-proprietario)) dopo la revisione della regia e la prova del proprietario sul telefono (Safari su iPhone, server `local` del portatile col jar di F6, build `Physical` a interruttore acceso): la «prova» si gioca nell'app vera con scena, bacheca, partite contro computer, progressi e achievement sul server, e a fine partita c'è un solo «Continua». **Criterio di chiusura di CA-0 soddisfatto: CA-0f e CA-0 chiuse.** Domande dell'esecutore: (1) la seconda firma del Maestro sotto carico (`MaestroThinkingTest…AcrossItsCopies:270`) entra nella voce R36 del registro, stesso blocco breve del Set Base; (2) `career-ending.mjs` clicca «Continua» e una prova del repository guarda il pannello della fine di una partita di carriera: lo sistema l'esecutore di F6, a parte; (3) la Ripartenza dice formato 1.0 (regia) | Proprietario: «Tutto ok, CA-0 si può chiudere» | in vigore |
| DC39 | 4 dicembre 2026 | Lettura di R01 2.5 ([QI-R40 di QI-1](reports/qi/qi-1.md#server-carriere-calendario-economia-parziale)): «(a) Rifiuta anche l'apertura». 1. Una carriera non giocabile (personaggio senza starter nel set, o partita con modificatori di incontro che il gioco non applica) non si gioca per intero: il server rifiuta anche l'apertura e l'avanzamento, non solo l'avvio della partita, come già fa il client che non la rende cliccabile. 2. Il blocco che lo attua precisa prima la frase di R01 2.5 nel regolamento, con versione e motivazione, poi adegua server, test e `docs/api.md`. 3. Nessun blocco ora: entra nel prossimo blocco delle carriere sul server (con CA-1 o con QI-3d), dopo EC-1b. | in vigore; attuazione spostata da CA-1a a CA-1m: DC43 (4) |
| DC40 | 4 dicembre 2026 | **Piano di CA-1 approvato** ([sezione](#ca-1--tutorial)). Precisazioni del proprietario: «la carriera tutorial è quella che si gioca (o si giocherà) all'inizio, prima di poter fare qualunque altra cosa come nuovo giocatore […] il gioco libero, il negozio, bacheca degli achivement e tutte le altre modalità si potranno accedere solo dopo aver completato il tutorial»; «se uno salta il tutorial per scelta, ottiene tutte le ricompense del tutoial […] ma non gli achivement ad esso legato»; la last resort non in una partita lunga ma «in un 1v1, magari con mazzo ridotto». Sulle raccomandazioni della regia: «confrontiamoci con fable». Il secondo parere ne conferma l'impianto e propone quattro cambiamenti, accolti: indizi detti dall'alleato e legati agli eventi, anche dopo la risoluzione; primitiva nuova `Mazzo` con lista dichiarata, nella partita 2 (supera DC5 (5)); tre stati del tutorial, premio pagato una volta, account esistenti a `saltato`, cancello che non scatta se il tutorial non è giocabile; un blocco di misure prima di tutto. Blocchi CA-1m0, CA-1m, CA-1a, CA-1b, CA-1c, CA-1d | Proprietario: «Sì, scrivilo» | scelta 4 corretta da DC41 (2) e (3) per il solo tutorial |
| DC41 | 5 dicembre 2026 | Risposte alle quattro domande di [CA-1m0](reports/ca/ca-1m0.md#domande-per-la-regia). 1. **Last resort:** «Si ottimo»: nella partita 2 entra verso il turno 7 e chiude la partita (mazzo corto, N = 8, lista morbida del rapporto come punto di partenza). 2. **Pareggi e sconfitte:** «no, scriptiamo la partita piuttosto, o componiamo il mazzo dell'avversario per non farci perdere o pareggiare quasi mai»: niente giro di misure per limitarli; le partite del tutorial si costruiscono perché il giocatore non perda né pareggi quasi mai. Corregge la scelta 4 di DC40 (nessuna mossa a copione) per il solo tutorial. Leve, nell'ordine della regia: prima il mazzo dell'avversario composto con la lista di `Mazzo`, poi un avversario a copione dove la lista non basta. 3. **Facile:** «si»: nel tutorial i computer sono Facili in tutte e tre le partite, il Normale resta per le altre carriere; revisione di R01 2.5 in CA-1m. 4. **FFA:** «si, ma probabilmente tutto il formato ffa è da bilanciare, magari con una banlist, quindi ci penseremo in futuro. Nel tutorial possiamo trovare tante strade per far andare le partite come vogliamo noi per insegnare le meccaniche di gioco»: l'equilibrio della FFA a tre (Mara all'1,5%) è un lavoro futuro del Set Base, forse con una lista di carte vietate, senza blocco ora; nel tutorial anche la FFA si costruisce con le stesse leve. | Proprietario, in sessione | in vigore |
| DC42 | 5 dicembre 2026 | Domanda 1 di [QI-D](reports/qi/qi-d.md#domande): «Il tutorial é l'unica eccezione, deve insegnare che vincere in un nodo per la prima volta fa guadagnare qualcosa». 1. Le vittorie del tutorial, contro computer Facili (DC41 (3)), sono valide e producono i fatti di prima vittoria del nodo come nelle altre carriere: è l'unica eccezione alla regola «valida solo a Normale o superiore» (`docs/economia/modello.md`, `docs/api.md`, DC27 (1)). 2. Resta il fatto unico «tutorial chiuso» per il premio di fine tutorial, pagato una volta (DC40). 3. Si attua nella revisione di regolamento e modello di CA-1m, coordinata con EC-1b. | Proprietario, in sessione | in vigore; precisata da DC43 (6): solo i fatti di prima vittoria |
| DC43 | 5 dicembre 2026 | **Proposta di CA-1m decisa** ([rapporto](reports/ca/ca-1m.md#decisione-del-proprietario)), domande 1–6 come raccomandato dalla regia. 1. Soglie della misura del §2 (guidato, il Normale al posto dell'umano: almeno 95% di vittorie e al più 2% di pareggi; ingenuo: almeno 70% nei duelli e 60% nella FFA), sul limite basso dell'intervallo. 2. Partita 2: N diversi per i due posti (Spazienzio 8, Piera fino a 11), scelti dalla misura. 3. Se le liste non bastano a budget finito: STOP e proposta a parte (copione, o Bersagli anticipata nella FFA), niente copione dentro CA-1m. 4. DC39 (frase di R01 e rifiuto sul server di apertura e avanzamento) si attua in CA-1m, non in CA-1a. 5. Righe `Mazzo` del catalogo e loro controllo nello strumento (`tools/carriere`) in CA-1m. 6. Domanda della regia: le vittorie valide del tutorial danno solo i fatti di prima vittoria del nodo; nessuna scala giornaliera, missione o ripetizione, perché il tutorial si rigioca contro Facili e mazzi indeboliti. Attuazione in CA-1m, nel punto unico di validità e nella liquidazione di EC-1b | Proprietario, alla regia: «Sì, come raccomandi» | in vigore |
