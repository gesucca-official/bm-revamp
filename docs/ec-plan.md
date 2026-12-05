# Piano EC — Economia (EC-0 ed EC-1)

Scritto il 30 novembre 2026, a banco fra il proprietario e la regia dell'economia, e approvato dal proprietario lo stesso giorno («Approvo»). È il piano di
[EC-0](product-roadmap.md#ec--economia) della roadmap del prodotto, esteso a EC-1 il 2 dicembre 2026 ([sezione](#ec-1--collezione-e-registro)). **Solo piano:** non introduce regole attive (R00 del
[regolamento](game-rules.md)). Il metodo è quello di [orchestrazione-lavoro.md](orchestrazione-lavoro.md); le verifiche si scelgono
dalla [tabella delle aree](aree-protette.md).

> **Ripartenza** (aggiornata il 5 dicembre 2026, E17). La aggiorna chi chiude un blocco e la regia a ogni decisione.
>
> - **In vigore:** EC-0 **chiuso** il 1 dicembre 2026 ([modello 1.0](economia/modello.md), strada a di [E10](#decisioni), [consegne](economia/consegne.md), [rapporto](reports/ec/ec-0d.md); rivisto dalla regia il 2 dicembre senza rilievi bloccanti): solo progetto e simulatore (E3), nessuna regola attiva. [Piano EC-1](#ec-1--collezione-e-registro) ([E11](#decisioni)) e [proposta EC-1p](reports/ec/ec-1.md#decisione-del-proprietario) ([E12](#decisioni)) decisi.
> - **Accettati:** EC-1a il 4 dicembre 2026 ([E14](#decisioni), [rapporto](reports/ec/ec-1a.md)): V008, registro append-only e collezione, Spazienzio e Mara una volta a ogni account. EC-1b il 5 dicembre 2026 ([E15](#decisioni), [rapporto](reports/ec/ec-1b.md)): V009 accende i premi, regolamento 2.6 col Set Base 1.0.7; nessuna vista. EC-1b2 il 5 dicembre 2026 ([E17](#decisioni), [rapporto](reports/ec/ec-1b2.md)): `client-web` `Test` di nuovo verde, riga nuova nella tabella delle aree.
> - **In attesa:** niente dal proprietario. Push solo su comando.
> - **Prossimo:** EC-1c (saldi, collezione, movimenti e scelta della carta del nodo nel client, con proposta), col turno della regia carriere: prima CA-1m, che tocca anche `economy/**` per [DC43](ca-plan.md#decisioni) (6) e per la funzione unica dei turni (E15 (3)). Poi EC-1d con EC-2.
> - **Decisioni da leggere:** E5, E7, E9–E17; requisiti vigenti e punti aperti nel modello 1.0.

## Obiettivo e chiusura

Prima di scrivere una riga di inventario o di negozio (EC-1, EC-2), l'economia si decide sulla carta e si prova con un simulatore,
con la stessa cultura del banco di misura del Set Base: i numeri prima, l'implementazione dopo.

**Criterio di chiusura di EC-0:**

- il **modello dell'economia** ha una versione e dice tutti i numeri: entrate e uscite di tappi e denti, buste, jolly, tetti,
  prezzi, ricompense della carriera e buste speciali di Sergio e Duccio;
- il **simulatore**, coi parametri del modello, verifica l'obiettivo precisato da [E10](#decisioni): nuovo giocatore nel set in corso
  entro 14 giorni, rientro per un nuovo set entro quattro settimane senza spendere, con ipotesi dichiarate. Nella 1.0: Base nuovo
  almeno 80% per ciascuno dei cinque costruiti scelti e rientri sintetici almeno 80% a 28 giorni. Il recupero dei nuovi nei cataloghi
  futuri resta alla prima espansione reale (E9.3), senza dichiarare raggiunti i 14 giorni in ogni catalogo sintetico;
- sono scritte le **consegne** a CA-0f (ricompense della carriera e tetti che il motore deve far rispettare) e a EC-1 (che cosa
  il registro dei movimenti deve saper rappresentare).

## Confini e dipendenze

- **Dipende da** C5 (chiusa il 30 novembre 2026) e SB-28 (Set Base 1.0 nella partita viva): soddisfatte. Le rarità del set sono quelle
  del [Set Base](sets/base.md) in vigore (1.0.4: 124 carte, 42 C, 56 NC, 19 R, 7 P).
- **Scrive solo in:** `docs/ec-plan.md`, `docs/economia/`, `docs/reports/ec/`, `tools/economia/`; più, per EC-0c, una riga nuova nella
  tabella delle aree e il comando in `CONTRIBUTING.md`, e la riga dell'economia in «Filoni attivi» dell'[indice](README.md#filoni-attivi).
- **Non tocca** `server/`, `client-web/`, il regolamento, i documenti di set, il catalogo, i piani degli altri filoni.
- **Chi aspetta EC-0:** CA-0f (motore delle carriere, ricompense protette dal farming), EC-1, EC-2, CA-5.

## Ingressi già decisi

Non si riscrivono qui: si leggono.

- Roadmap del prodotto: D8 (jolly sì), D9 (soldi veri fuori dall'implementazione), D10 (due valute), D16 (ricompense piene alla prima
  vittoria, ridotte dopo), D17–D18 (starter avanzati, Sergio e Duccio solo da busta), D20 (buste speciali coi personaggi),
  [domande aperte](product-roadmap.md#domande-aperte) 2, 8 e 9.
- Set Base: D137 (rarità P «come la mythic rarity di mtga», frequenza nelle buste e jolly da progettare qui).
- Campagna principale: [forma delle ricompense](design/carriere/principale.md) decisa il 14 novembre 2026 (carta a scelta alla prima
  vittoria di un nodo, busta allo sblocco del PvP, busta e valuta al primo finale) e sconfitte che aprono un ramo.

## Blocchi

| Blocco | Cosa | Passo | Stato |
|---|---|---|---|
| EC-0a | Confronto dei sistemi di collezione dei giochi di carte digitali | diretto | fatto · [rapporto](reports/ec/ec-0a.md) |
| EC-0b | Modello dell'economia 1.0 | a banco | chiuso · [modello 1.0](economia/modello.md) |
| EC-0c | Simulatore indipendente | diretto | fatto · [rapporto e misure](reports/ec/ec-0c.md) |
| EC-0d | Taratura coi numeri, consegne a CA-0f ed EC-1, chiusura | con proposta | chiuso · [rapporto finale](reports/ec/ec-0d.md), [consegne](economia/consegne.md) |

### EC-0a — Confronto dei sistemi di collezione

Il proprietario vuole decidere i jolly confrontando come lo fanno i migliori giochi di carte collezionabili digitali ([E1](#decisioni),
punto 2). Un rapporto, `docs/reports/ec/ec-0a.md`, con fonti citate, su almeno: Magic: The Gathering Arena, Hearthstone, Legends of
Runeterra, Marvel Snap, Pokémon TCG Pocket, Gwent; altri solo se aggiungono un meccanismo diverso.

Per ciascuno, in forma confrontabile: valute e come si guadagnano, composizione delle buste e garanzie (pity), rarità più alta e sua
frequenza, jolly o crafting (fonti, tassi, conversione dei doppioni), protezione dai doppioni, tetti giornalieri e missioni, tempo
stimato per un mazzo competitivo per chi non paga, critiche note dei giocatori. Poi, per il nostro gioco (mazzi da 20 carte con 2 copie
per R02, 123 carte, 7 personaggi P, Sergio e Duccio solo da busta, niente scambi): due o tre combinazioni candidate di fonti dei jolly,
con pro, contro e cosa il simulatore dovrà misurare per sceglierle. Nessuna decisione: la prende il proprietario in EC-0b.

**Fatto quando:** il rapporto c'è, ogni dato ha una fonte con data, e le combinazioni candidate sono confrontate sugli stessi criteri.

### EC-0b — Modello dell'economia 0.1

A banco, regia e proprietario. Scrive `docs/economia/modello.md`, con versione e storia delle revisioni, a partire da EC-0a. Contiene:
fonti di jolly scelte; contenuto e prezzo delle buste, garanzie e frequenza della P; buste speciali di Sergio e Duccio e che cosa si
riceve col personaggio per giocare subito la sua mini-carriera (domanda aperta 8 della roadmap); entrate di tappi (partite, missioni
giornaliere, carriera) e di denti (vie «più ostiche», per D10); tetti contro il farming; ricompense degli achievement (domanda 9);
**definizione misurabile di «tier 2»** per l'obiettivo di [E1](#decisioni); numeri provvisori, da tarare in EC-0d.

### EC-0c — Simulatore indipendente

Script Python in `tools/economia/`, senza dipendenze dal server ([E1](#decisioni), punto 4), con test propri, seme e più ripetizioni.

- **Ingressi, solo letti:** i parametri del [modello](economia/modello.md), trascritti in `tools/economia/parametri.json`, uno per
  scenario (D, R) e per variante; rarità e starter da `server/src/main/resources/sets/base.json`; i sette mazzi-obiettivo di
  [E6](#decisioni) da `server/src/test/resources/set-base/sb-22/costruiti.json`.
- **Giocatore simulato:** parte con gli starter base e i tre avanzati, le tappe della carriera e le carte dei nodi. Ogni giorno gioca
  secondo il profilo, compra buste appena può, spende jolly e carte dei nodi sulle carte mancanti del mazzo più vicino, vende le
  eccedenti (scenario D). Ogni politica del giocatore è una scelta dichiarata nel rapporto.
- **Uscite:** le misure del §7 del modello, per scenario, variante e profilo, e il controllo dei vincoli: rivendita sotto il 40%
  e numeri tondi.
- **Una prima corsa sui numeri della bozza**, senza tararli: la taratura è EC-0d. Se una misura richiede un numero che il modello
  non dà, l'esecutore sceglie un'ipotesi tonda, la segna in `parametri.json` e la elenca nel rapporto.
- Una riga nuova nella tabella delle aree e i comandi in `CONTRIBUTING.md`.

### EC-0d — Taratura e chiusura

Con proposta, in due fasi. Obiettivo e punto di partenza di [E8](#decisioni).

- **Fase A, proposta di taratura.** Il simulatore parte dal primo finale e misura ogni costruito come scelto dal giocatore fin dal
  giorno 0 (non il più vicino). Poi prova le leve in quest'ordine: prima le regole che valgono per ogni set (contatore dei jolly,
  jolly unico o per rarità, slot del personaggio, mercato), poi le ricompense in valuta, sempre coi numeri tondi. **Prova di durata**
  ([E8](#decisioni), punto 3): gli stessi parametri su set sintetici, cioè il Set Base più un'espansione e un secondo set completo,
  con mazzi-obiettivo sintetici dichiarati. Si mostra che cosa regge senza ritarare e che cosa va scelto per ogni set. Proposta breve,
  STOP per il proprietario.
- **Fase B, chiusura.** Il modello passa alla 1.0 coi numeri decisi; consegne a CA-0f (ricompense e tetti della carriera) ed EC-1
  (che cosa il registro dei movimenti deve rappresentare); rapporto di chiusura.

## EC-1 — Collezione e registro

Scritto dalla regia e approvato dal proprietario il 2 dicembre 2026 ([E11](#decisioni)).

**Risultato:** il server tiene per ogni account un registro di movimenti e una collezione da cui si ricavano saldi e diritti, e accredita
una volta sola i premi del [modello 1.0](economia/modello.md) secondo le [consegne](economia/consegne.md). Il limite dei mazzi alle carte
possedute è pronto, ma si accende quando le carte si possono ottenere ([E11](#decisioni), punto 1).

**Criterio di chiusura:** in un'istanza di prova una partita valida, un fatto di carriera e una missione producono i movimenti attesi;
ripetere la richiesta o riavviare il server non li duplica né li perde; saldi e copie si ricalcolano dai movimenti; il giocatore li vede.

### Blocchi di EC-1

| Blocco | Cosa | Quando | Passo | Stato |
|---|---|---|---|---|
| EC-1p | Proposta tecnica sul codice vero: schema, punto di accredito, API, testi del regolamento, perimetri | dopo F2 accettata | con proposta, soli documenti | decisa il 2 dicembre 2026 (E12) · [rapporto](reports/ec/ec-1.md) |
| EC-1a | Registro, collezione, dotazioni iniziali e degli account esistenti; nessun premio | dopo CA-0f F5 e SB-33 | diretto, dalla proposta decisa | **accettato** il 4 dicembre 2026 (E14) · [rapporto](reports/ec/ec-1a.md) |
| EC-1b | Fatti delle partite fuori carriera, accrediti, missioni, tappe, buste da aprire, set completo; regolamento (R06, R06a, R08) | dopo EC-1a | diretto | **accettato** il 5 dicembre 2026 (E15) · [rapporto](reports/ec/ec-1b.md) |
| EC-1b2 | Rosso di `client-web` lasciato da EC-1b (`tests/public.test.ts`: R06a nell'indice atteso del regolamento) e riga della tabella delle aree che fa girare `client-web` `Test` quando cambiano regolamento o documenti di set ([E16](#decisioni)) | subito | diretto | **accettato** il 5 dicembre 2026 (E17) · [rapporto](reports/ec/ec-1b2.md) |
| EC-1c | Saldi, collezione, movimenti e scelta della carta del nodo nel client | dopo EC-1b, col turno della regia carriere | con proposta | — |
| EC-1d | Mazzi con le sole carte possedute: regolamento (R02, R08), mazzi salvati | insieme a EC-2 | con proposta | — |

**EC-1b, consegnato il 5 dicembre 2026** ([rapporto](reports/ec/ec-1b.md)). Regolamento 2.6 (R06, R06a senza cifre, R08) e Set Base 1.0.7;
V009 accende i premi (riga `premi` di `ECO005`, partite già chiuse segnate senza premio); `EconomyRewards` liquida partite, fatti di
carriera e missioni con gli importi del modello 1.0, una transazione per partita. Set completo sulle 124 identità vive, base e ultima
risorsa comprese; DC42 si innesta in `CareerOutcome.nonValida` (CA-1m), da cui l'economia legge la validità delle partite di carriera.
Allargamento di perimetro autorizzato dal proprietario: la sola riga di V009 in `ApplicationDatabase.MIGRATIONS`.

### Che cosa dice il codice di oggi

Letto il 2 dicembre 2026; F2 era in lavorazione nello stesso checkout, quindi EC-1p rilegge tutto dopo la sua accettazione.

- **Regolamento 2.4.** R06 esclude ogni premio («Nessun premio o aggiornamento Elo», a fine partita e per il draw da riavvio); R08 dice
  che la collezione espone l'intero catalogo, senza economia; R02 non conosce il possesso. Vanno cambiati, non solo R02.
- **Collezione e mazzi:** `UserAccountServiceImpl` dà a tutti ogni carta. `DeckRules` serve sia ai mazzi salvati sia agli starter e alla
  bozza: il possesso non può diventare una sua regola generale.
- **Registrazione:** `AuthServiceImpl.completeRegistration` salva solo le credenziali; DE-1 la chiude e crea gli account in altro modo.
  La dotazione va su ogni strada di creazione e una volta sola.
- **Fine partita:** il registro permanente `LOG004_MATCH_REGISTRY` si chiude una volta, con chiave della partita: è il candidato per
  l'idempotenza. Un arresto fra esito e accredito si recupera all'avvio. Giocatore, livello e turni validi vanno verificati in EC-1p.
- **Carriera:** CA-0f registra i fatti, EC-1 li accredita ([proposta](reports/ca/ca-0f.md#6-ricompense-e-anti-farming)); di quelli
  precedenti all'accensione solo gli una tantum (E12). F5 fissa lo schema che EC-1 legge.

#### Riletto dopo F3, F5 e DE-1b

La regia, 4 dicembre 2026, sui commit accettati di F3 ([DC26](ca-plan.md#decisioni)), F5 ([DC30](ca-plan.md#decisioni)) e DE-1b ([DP6](de-plan.md#decisioni)).
La proposta [EC-1p](reports/ec/ec-1.md) regge; cambiano solo numeri e attesi.

- **Migrazione:** V007 è di F5 (`CAR003_FACTS`), quindi EC-1a è **V008** ed EC-1b V009. Agli attesi da autorizzare del §8 si aggiungono
  `AccountToolTest` (massima 8, versioni inserite 8 «modified» e 9 «future»), `CareerFactsTest` se conta le migrazioni, e
  `deploy/prove/prova.py` (migrazione simulata `V009__prova.sql`, versione inserita 9, schema atteso 8/9), come in F3 e F5.
- **F3:** `CAR002_MATCHES` ha esito, fine, turni, validità e il segno dei premi della carriera sulla riga, come chiedeva il §9; la «prova» non dà premi.
- **F5:** i fatti del §9 ci sono tutti, ripetizione compresa (`ripetizione:<gameId>`, una per catena). Calendario in `com.gsc.bm.calendar.RomeCalendar`.
  Rarità in `J_DATA` di `vittoria:` coi codici di `cards.sqlite` (`COMMON`, `UNCOMMON`, `RARE`). Gli sblocchi degli starter sono
  `sblocco:starter-<personaggio>` con lo starter in `J_DATA.starter`: è quello che EC-1b trasforma in `starter:<starter>`.
  Le cinque tappe hanno gli id del rapporto di F5. Servono a EC-1b, non a EC-1a.
- **DE-1b:** lo strumento degli account ha solo `crea` e `password`, nessuna cancellazione; `DevelopmentAccounts` è del profilo `local`.
  Nessuna strada di creazione cambia: `ensure` all'avvio e prima di ogni operazione copre anche gli account creati dallo strumento a server acceso.
- **Coordinamento:** EC-1a scrive codice del server nello stesso checkout in cui F4 rifà il jar per le sue verifiche: parte dopo la consegna di F4.
  Così si evita che il jar di F4 contenga lavoro a metà.

### Confini

- **Fuori da EC-1:** negozio, apertura delle buste, jolly spesi, mercato e probabilità dichiarate (EC-2): EC-1 li rappresenta, e una
  busta vinta resta da aprire. Niente euro, rimborsi, scambi, cosmetici, premi degli altri achievement.
- **Altri filoni:** migrazioni in fila, numero assegnato all'avvio (V005 è di F2); mai insieme a F3 su `GameSessionServiceImpl` e
  `MatchArchiveService`, né a G, F4 o F6 su `hub.tsx` e `session.ts`; DE-1 su account e backup; avviso alla regia del Set Base per
  ogni versione del regolamento, che porta con sé quella del set. Le storie non cambiano: rarità dei nodi e tappe vengono dal formato 0.3.
- **Protetto:** partite, archivio e manifest identici salvo i fatti nuovi; carte, starter e bilanciamento; la «prova» e il profilo bozza
  non producono premi. Verifiche dalla [tabella delle aree](aree-protette.md), scelte in EC-1p.

### Scelte prese dalla regia

Approvate con [E11](#decisioni).

1. Le valute sono movimenti con una chiave unica di origine; il saldo si ricava. Denti guadagnati e comprati separati da subito.
2. Il draw da riavvio non dà premi né conta nelle scale. Un forfait è una sconfitta come le altre, valida solo con 3 turni.
3. La quick continua a prestare uno starter, anche non posseduto: è una modalità da ripensare (D188 del Set Base).
4. Le dotazioni vivono nell'account e un nuovo giro di carriera non le tocca.

## Decisioni in vigore

Una riga per punto, dal registro E qui sotto; il registro prevale, i numeri sono nel [modello 1.0](economia/modello.md). Non compaiono
le scelte di fase esaurite.

- Obiettivo free to play: un giocatore nuovo completa il costruito scelto del set in corso entro 14 giorni (80% del profilo normale);
  chi rientra per un set nuovo entro 4 settimane senza spendere (E8, E10 (2)).
- Regole che valgono per ogni set prima dei numeri tarati sul Set Base (E8 (3)).
- Strada a: jolly unico ogni 10 buste, dalle tappe, mai personaggi né P; mercato nero di Sergio con le regole di E5; premi e prezzi del
  modello 1.0 (E4, E5, E10 (1)).
- Valute: tappi e denti (E2).
- Busta da 3 comuni, 2 non comuni, 1 rara; personaggi nello slot alto solo se non posseduti, per set (E7, E9 (2)).
- Cifre tonde (E7 (8)); una busta al giorno al profilo normale (E7 (3)).
- Limite dei mazzi alle carte possedute: pronto in EC-1, acceso con EC-2 quando gli avanzati si ottengono dalla carriera (E11 (1)).
- Starter avanzati e jolly non si vendono (E11 (2)).
- Premi per ora solo a quick e open contro computer e carriera (E11 (3)); account esistenti con la dotazione dei nuovi (E11 (4)).
- Set completo: una copia di ogni carta, personaggi compresi, token escluso; base e ultime risorse comprese, 124 identità nel Base (E11 (5), E15 (1)).
- Missione giornaliera: una partita valida chiude la più vecchia; importi nel modello, non nel regolamento (E12).
- Validità contro computer a Normale o superiore, con l'unica eccezione delle vittorie del tutorial (DC42 del piano carriere, da
  attuare in CA-1m con EC-1b).
- Registro append-only, nessuna riscrittura; dotazione anche nel profilo `bozza` (E14).

## Decisioni

Colonna «Stato» aggiunta dalla pulizia [QI-Dp](reports/qi/qi-dp.md) del 5 dicembre 2026, con i rilievi del
[censimento QI-D](reports/qi/qi-d.md#economia-e1e14); stati e «punto n» come nel [registro della roadmap](product-roadmap.md#decisioni-del-proprietario).
Chi supera una decisione ne aggiorna lo Stato nello stesso commit.

| # | Data | Decisione | Fonte | Stato |
|---|---|---|---|---|
| E1 | 30 novembre 2026 | Avvio di EC-0, con le risposte del proprietario alle domande della regia. 1. **Obiettivo free to play** (idee «buttate lì», da precisare in EC-0b): «una volta finite le carriere uno dovrebbe avere un mazzo per poter farmare currency, e farmando tutti i giorni le "quest" o qualunque cosa inventeremo uno dovrebbe potersi sbustare o craftare almeno un tier 2 in una settimana». 2. **Jolly:** «questa cosa andrebbe brainstormata mettendo a confronto come lo fanno i giochi di carte collezionabili digitali migliori, e decidere quale sistema o quale combinazione di sistemi si adatti meglio al nostro gioco»: da qui EC-0a. 3. Nomi delle valute: E2. 4. **Simulatore:** «una cosa indipendente per ora». | proprietario, in sessione | punto 1 superato da E8 (2), precisato da E10 (2) |
| E2 | 30 novembre 2026 | **Nomi delle valute** (domanda aperta 4 della roadmap): la scarsa sono i **tappi**, «quelli a corona delle bottiglie di birra»; la forte sono i **denti**, «rotti recuperati agli avversari delle risse». | proprietario, in sessione | in vigore |
| E3 | 30 novembre 2026 | Confini di EC-0: solo documenti e un simulatore indipendente, nei percorsi di «Confini e dipendenze»; niente `server`, `client-web`, regolamento, documenti di set e catalogo. | proposta della regia; piano approvato dal proprietario: «Approvo» | in vigore |
| E4 | 30 novembre 2026 | **Variante D del proprietario**, da mettere a confronto nel modello e nel simulatore insieme alla combinazione raccomandata dalla regia (A del [rapporto EC-0a](reports/ec/ec-0a.md) più le tappe di B, senza C). Il proprietario: «l'idea di convertire frammenti in jolly non mi fa impazzire». La variante: 1. «il contatore di A, che ogni N buste ti garantisce un jolly che puoi convertire in qualunque carta, ma senza la protezione dei doppioni e i frammenti»; 2. «le tappe della carriera, poche e importanti»; 3. «una specie di negozio alternativo, tipo "Il mercato nero di Sergio", che compra le tue carte in cambio di valuta. così il giocatore può convertire le carte in eccesso in una delle due valute a sua scelta, con le quale può comprare buste per ottenere le carte che gli servono, o altro». Prezzi, limiti e che cosa si può vendere si decidono in EC-0b. | proprietario, in sessione | decisa da E10 (1): strada a, jolly unico ogni 10 buste |
| E5 | 30 novembre 2026 | **Regole della variante D** ([E4](#decisioni)), alle proposte della regia. 1. Il mercato nero compra «solo le carte che eccedono la tua collezione»: le copie oltre la seconda (R02); P, Sergio e Duccio non si vendono. Nota a margine del proprietario: «completare il set base e le successive espansioni dovrà essere un achievement». 2. La vendita in denti ha un cambio molto peggiore di quella in tappi, con un tetto settimanale («sono d'accordo»). 3. Nessun giro che si ripaga da sé: busta comprata, carte rivendute, busta nuova perdono sempre valore («d'accordissimo»). 4. **Jolly unico o per rarità, da studiare:** «se uno utilizza un jolly per una comune, peggio per lui. i personaggi sono pochi, un jolly specifico per P non avrebbe tanto senso. potremmo fare che i personaggi non si possono ottenere con i jolly, e mantenere il jolly unico. va studiato». Il modello porta come ipotesi principale il jolly unico, che non dà personaggi; il simulatore lo confronta coi jolly per rarità. | proprietario, in sessione | punto 4 deciso da E10 (1) |
| E6 | 30 novembre 2026 | **Che cos'è un «tier 2»** (questione 1 del [rapporto EC-0a](reports/ec/ec-0a.md#questioni-per-ec-0b)). Il proprietario: «diciamo che i mazzi tier2 sono quelli che abbiamo provato con le misure del set base: immagino che non siano i migliori in assoluto, e che il metagame si evolverà in modo diverso da quello trovato con le misure. sono però mazzi sicuramente più competitivi degli starter». Quindi: 1. i mazzi-obiettivo sono i sette costruiti di SB-21z ([guida di SB-22](reports/set-base/sb-22-prova.md)), riportati al Set Base in vigore; 2. l'assunzione è prudente: quei mazzi battono gli starter oltre il 70% coi bot, quindi se il simulatore li rende raggiungibili in una settimana lo è a maggior ragione un tier 2 vero; 3. i costruiti di Sergio e Duccio si misurano a parte, perché richiedono il personaggio dalle buste ([E5](#decisioni), punto 4); 4. nessun banco nuovo in EC-0: il simulatore conta solo le carte che mancano. | proprietario, in sessione, alla domanda della regia | in vigore |
| E7 | 30 novembre 2026 | **Correzioni alla bozza del modello 0.1** ([modello](economia/modello.md)). 1. Busta: «facciamo semmai 3 comuni, 2 non comuni e 1 rara». 2. Mercato nero: il proprietario ha letto il controllo del 40% come vendita di buste («vuoi far comporre al giocatore dei "pacchetti" sottobanco che sergio ti paga?»); le buste non si rivendono, ma il racconto resta: «molto bello come flavour di sergio che "ricicla" dei pacchetti e poi spaccia come nuovi a qualcun altro». 3. «Non sarebbe più coinvolgente far guadagnare abbastanza in un giorno da comprare almeno una busta? così la gente ha la soddisfazione di giocare»: il profilo normale guadagna una busta al giorno. 4. Personaggi nello slot alto solo se non posseduti: «sì. le buste personaggio se non hai altri personaggi da sbloccare non dovranno essere più acquistabili». 5. Alla registrazione gli starter base, gli avanzati dalla carriera: «sì». 6. Carta del nodo fra 3 di una rarità fissata dal nodo: «sì». 7. Cifre delle tappe e soglia dell'80% come primo tentativo: «boh credo di sì». 8. «Non possiamo fare numeri "brutti", tipo che una busta costa 731 tappi, dobbiamo fare delle cifre tonde e facilmente divisibili». | proprietario, in sessione | in vigore |
| E8 | 30 novembre 2026 | **Obiettivo free to play rivisto e durata nel tempo**, dopo il [primo giro EC-0c](reports/ec/ec-0c.md) (l'obiettivo «uno qualsiasi» era già raggiunto al giorno 0). Il proprietario: «sono d'accordo con le tue proposte, ma sulla 2 mi va bene un mazzo qualsiasi in due settimane». Quindi: 1. si parte dal **primo finale** della carriera principale, senza 100% né superboss; 2. l'obiettivo di E1 diventa: **il costruito che il giocatore sceglie**, uno qualsiasi dei cinque personaggi con starter, si completa entro **14 giorni** per l'80% del profilo normale (lettura della regia di «un mazzo qualsiasi»: ogni mazzo, non il più facile). 3. Il proprietario: «teniamo conto poi che noi stiamo facendo tutti questi ragionamenti sul solo set base, mentre in futuro aggiungeremo tante espansioni e forse nuovi set completi tipo un set base 2. facciamo in modo che non sia tutto da ritarare, e di prendere decisioni che consentano di funzionare anche in futuro». EC-0d quindi preferisce regole che valgono per ogni set a numeri tarati sul solo Set Base, e prova il modello anche con un'espansione e un secondo set sintetici. | proprietario, in sessione, alle proposte della regia | punto 2 precisato da E10 (2) |
| E9 | 1 dicembre 2026 | **Risposte alla [proposta EC-0d](reports/ec/ec-0d-proposta.md)** (fase A). 1. **Jolly rari:** al jolly ogni 3 buste il proprietario risponde «mi sembra molto poco, i jolly dovrebbero essere rari. perché non jolly ogni 10 buste? dobbiamo portare i giocatori a spendere per comprarsi denti con soldi veri». Con N=8 la fase A misurava già il 37,5% sull'obiettivo di [E8](#decisioni): prima di decidere si misura N=10 (fase A2), per sapere quanto rallenta il gratuito e quanti denti comprati servono a stare nei 14 giorni. 2. **Personaggi per set:** «la busta personaggio del set base pescherà fra i personaggi mancanti del set base, mentre le buste di altri set fra quelli degli altri set»; lo stesso vale per lo slot del personaggio nella busta ordinaria. 3. **Recupero dei nuovi giocatori:** fuori dal modello 1.0, da riprovare sul catalogo vero della prima espansione («d'accordo»). | proprietario, in sessione, alle raccomandazioni della regia | punto 1 deciso da E10 (1) |
| E10 | 1 dicembre 2026 | **Scelta dopo la [fase A2](reports/ec/ec-0d-a2.md)**, alla raccomandazione della regia. Il proprietario: «sì, sono d'accordo». Quindi: 1. **Strada a:** scenario D con un jolly unico ogni **10** buste e i premi, i prezzi e il mercato della bozza 0.1, con E9 punto 2 (personaggi per set). 2. **Obiettivo di E8 precisato:** un giocatore nuovo completa il costruito scelto del set in corso entro **14 giorni** (80% del profilo normale); chi rientra per un set nuovo completa un costruito di quel set entro **4 settimane** senza spendere; i denti comprati accorciano i tempi. 3. **Sergio e Duccio:** i tempi del Set Base vanno bene; oltre le 6 settimane nei set sintetici è un limite della politica simulata, che non risparmia per la busta personaggio: si annota, senza misure nuove. Si passa alla fase B. | proprietario, in sessione | in vigore |
| E11 | 2 dicembre 2026 | **Piano EC-1 approvato**, con le scelte prese dalla regia e le cinque raccomandazioni. 1. **Limite alle carte possedute:** si prepara in EC-1 e si accende con EC-2, e solo quando gli starter avanzati si ottengono dalla carriera. 2. **Starter avanzati e jolly** non si vendono: vale il modello 1.0, la roadmap si allinea. 3. **Premi** per ora solo a quick contro computer, open contro computer e carriera; 1v1 e FFA quick con PV-1. 4. **Account esistenti:** stessa dotazione dei nuovi (Spazienzio e Mara), nessun premio per le partite passate; i mazzi non si cancellano e, acceso il limite, quelli con carte mancanti si vedono ma non si usano. 5. **Set completo:** una copia di ogni carta del set, personaggi compresi e token escluso. | proprietario, in sessione, alle raccomandazioni della regia: «Sì, approvo» | in vigore; punto 5: base e ultime risorse comprese nel set completo (E15 (1)) |
| E12 | 2 dicembre 2026 | **Proposta EC-1p approvata** ([rapporto](reports/ec/ec-1.md#decisione-del-proprietario)), con quattro raccomandazioni della regia. 1. **Missione giornaliera:** una partita valida, vinta o persa, chiude una sola missione, la più vecchia. 2. **Cifre:** R06a dice quando un premio spetta e come si contano giorni e limiti; gli importi restano nel [modello](economia/modello.md), che R06a cita, perché un ritocco non alzi le versioni di regolamento e set. 3. **Tempi:** R06, R06a e R08 cambiano in EC-1b, R02 e la parte di R08 sui mazzi in EC-1d. 4. **Fatti di carriera precedenti ai premi:** si accreditano solo gli una tantum (prime vittorie, tappe, sblocchi), non le ripetizioni. Restano le scelte del rapporto: tre carte del nodo dall'intero set, personaggi esclusi, scelta senza scadenza; limite sui mazzi solo nel profilo `online`; tre turni e poi abbandono valgono come sconfitta. | proprietario, in sessione, alle raccomandazioni della regia: «Sì, approvo» | in vigore |
| E13 | 4 dicembre 2026 | **Avvio di EC-1a dopo CA-0f F4.** Alla domanda se EC-1a dovesse partire dopo F4, il proprietario: «Yes, after F4». Accettata F4 ([DC34](ca-plan.md#decisioni)) e fatte le sue verifiche, il proprietario: «Facciamo ec1a». EC-1a parte col passo diretto, migrazione V008, dalla proposta decisa (E12). | proprietario, alla regia dell'economia, riportato nel prompt dell'esecutore | in vigore |
| E14 | 4 dicembre 2026 | **EC-1a accettato** dopo la revisione della regia ([rapporto](reports/ec/ec-1a.md#decisione-del-proprietario)), domande 1–3 come raccomandato. 1. Il registro rifiuta ogni riscrittura, anche `INSERT … ON CONFLICT DO NOTHING`; il codice controlla l'origine prima di scrivere, nella transazione `IMMEDIATE`, ed EC-1b usa lo stesso `EconomyLedger.write`. 2. La dotazione gira anche nel profilo `bozza`, dal set vivo. 3. Base e ultima risorsa di ogni starter sono copie possedute (modello 1.0 §1); se il «set completo» le conti lo decide EC-1b. Nessun push | proprietario: «Sì, accetto EC-1a», alla domanda «Accetti EC-1a con le domande 1–3 come raccomandato?» | in vigore; punto 3 deciso da E15 (1) |
| E15 | 5 dicembre 2026 | **EC-1b accettato** dopo la revisione della regia ([rapporto](reports/ec/ec-1b.md#decisione-del-proprietario)), domande 1–3 come raccomandato. 1. Il set completo conta 124 identità nel Base: le carte del set vivo, basi e ultime risorse comprese, più i 7 personaggi; token escluso (modello §1 e §5). 2. R06a 2.6 tiene la frase di E12 (1): una partita completa una sola missione, la più vecchia. 3. I turni del giocatore si contano con una sola funzione, quella della carriera, resa pubblica e usata anche dall'economia: la unifica CA-1m quando apre `career/**`. Allargamento del perimetro di EC-1b alla sola voce di V009 in `ApplicationDatabase.MIGRATIONS` («Digli pure di si allora»). Nessun push | proprietario: «Sì, come raccomandi», alla domanda «Accetti EC-1b con le domande 1–3 come raccomando?» | in vigore |
| E16 | 5 dicembre 2026 | **Rosso di `client-web` lasciato da EC-1b.** `client-web/tests/public.test.ts` confronta le sezioni del regolamento con un elenco atteso che non ha R06a, entrata col regolamento 2.6 (E12, E15): rosso da EC-1b, non visto perché la tabella delle aree non chiedeva `client-web` `Test` per il regolamento. 1. Un blocco EC-1b2 aggiunge R06a all'elenco atteso, citando E12 (come C5-2 fece per R08a), e prova `client-web` `Test` verde. 2. **Protezione nuova:** nella tabella delle aree, area «Regolamento e set», la riga «se cambiano `docs/game-rules.md` o i documenti di set → `./client-web/run.ps1 -Task Test`». Nessun push | proprietario, alla regia: «Sì, entrambi», alla domanda «Accetti CA-1m2 e faccio correggere il rosso del client con la nuova riga di verifica?» | in vigore |
| E17 | 5 dicembre 2026 | **EC-1b2 accettato** dopo la revisione della regia ([rapporto](reports/ec/ec-1b2.md#decisione-del-proprietario)), commit `25ac4228`: R06a nell'elenco atteso di `client-web/tests/public.test.ts` (505 su 505) e riga di E16 nella tabella delle aree. Nessun push | proprietario: «Sì, accetto», alla domanda «Accetti EC-1b2?» | in vigore |
