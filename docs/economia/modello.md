# Modello dell'economia — 1.0

Versione **1.0 — 1 dicembre 2026**, chiusura di EC-0d secondo [E2–E10](../ec-plan.md#decisioni).
**Non è una regola attiva del gioco** (R00 del [regolamento](../game-rules.md)): EC-1 ed EC-2 dovranno portarla nei documenti normativi
prima dell'attuazione. Dal regolamento 2.6 (EC-1b, [E12](../ec-plan.md#decisioni)) R06a dice quando un premio spetta e cita questo modello
per gli **importi** dei §5 e §6 (scala, ripetizione, tetto di 950, missioni, tappe, set completo): un loro ritocco cambia il modello, non il regolamento. Le decisioni restano nel piano; qui se ne fissano i requisiti. [Consegne](consegne.md) ·
[Rapporto di chiusura](../reports/ec/ec-0d.md).

## 1. Che cosa si possiede

Fonti: [E2, E5, E7](../ec-plan.md#decisioni); contenuto e vincoli del [Set Base 1.0.5, S1](../sets/base.md#s1--contenuto-e-starter) e R02.

- **Collezione:** copie per identità di carta. Il Base contiene 124 carte: 42 C, 56 NC, 19 R, 7 P (personaggi).
  Un mazzo ha 20 regolari con al più 2 copie; dalla terza copia una carta non personaggio è eccedente.
- **Valute:** tappi (scarsa, guadagnata giocando) e denti (forte, guadagnata per vie più ostiche e in futuro acquistabile).
  Denti guadagnati e comprati restano distinti fin da EC-1, come richiede la [roadmap EC-1](../product-roadmap.md#ec--economia).
- **Jolly unico:** un jolly riscatta una copia di una carta a scelta di qualsiasi rarità e set, esclusi i P, mai un personaggio.
- **Niente scambi fra giocatori**, secondo la roadmap.

Alla registrazione arrivano gli starter base Spazienzio e Mara; Celestina, Piera e Beppe si sbloccano dalla carriera (E7.5).
Lo starter comprende personaggio, base, due legate, ultima risorsa e 20 regolari nella composizione S1.

## 2. Sistema scelto: D

Fonti: [E4, E5, E9.1, E10.1](../ec-plan.md#decisioni).

Un **jolly unico ogni 10 buste aperte**, in aggiunta alle carte della busta. Contano anche le buste gratuite e quelle personaggio.
Il contatore è per account e condiviso fra i set; il saldo dei jolly è separato dal progresso verso il prossimo jolly.
Le tappe di carriera danno altri jolly (§5). Nessuna protezione dai doppioni delle regolari e nessuna conversione in frammenti:
le eccedenti si vendono al mercato (§4). Per i personaggi vale la protezione del §3.

Lo scenario R e i confronti con altri contatori restano nella storia della 0.1 e nei rapporti
[EC-0c](../reports/ec/ec-0c.md), [fase A](../reports/ec/ec-0d-proposta.md) e [A2](../reports/ec/ec-0d-a2.md).
La configurazione scelta è [modello 1.0](../../tools/economia/parametri-modello-1.0.json).

## 3. Buste e personaggi

Fonti: [E7.1, E7.4, E9.2, E10.1](../ec-plan.md#decisioni), con i prezzi della bozza confermati da E10.

| Busta, selezionata per set | Contenuto | Prezzo in tappi | Prezzo in denti |
|---|---|---:|---:|
| ordinaria | 3 C, 2 NC, 1 slot alto | 1.000 | 100 |
| personaggio | 3 C, 2 NC, 1 personaggio mancante del set | 3.000 | 300 |

Nell'ordinaria lo slot alto è R, oppure **1 volta su 10** un personaggio mancante **del set della busta**.
Se il set non ha personaggi mancanti, lo slot dà una R. La busta personaggio pesca fra i personaggi mancanti del proprio set e
**non è acquistabile quando quel set non ne ha**; un'espansione senza personaggi non offre questa busta.
Nel Base, dopo gli sblocchi della principale, restano Sergio e Duccio. Le probabilità vanno dichiarate al giocatore in EC-2.

La prima copia di Sergio o Duccio porta il suo **mazzo di prova del Set Base**, con personaggio, base, due legate, ultima risorsa e
20 regolari: la mini-carriera CA-5 può partire con un mazzo conforme a R02. È la dotazione della bozza mantenuta nella strada a
(E10.1), misurata nella fase A e in A2; i mazzi sono quelli del [catalogo di prova](../../server/src/test/resources/set-base/mazzi-prova.json).
Le dotazioni di personaggi futuri andranno definite col relativo set; quelle sintetiche sono soltanto ipotesi della misura.

## 4. Mercato nero di Sergio

Fonti: [E4.3, E5.1–3, E7.2, E10.1](../ec-plan.md#decisioni).

Compra soltanto le copie oltre la seconda, mai P, Sergio o Duccio. A ogni vendita si sceglie una delle due valute.
Nel racconto Sergio ricicla le carte in pacchetti sottobanco e li spaccia per nuovi; il giocatore vende carte, non buste.

| Rarità | Tappi per copia | Denti per copia |
|---|---:|---:|
| C | 20 | 1 |
| NC | 50 | 2 |
| R | 200 | 10 |

**Tetto settimanale: 30 denti** dalle vendite; oltre il tetto resta possibile vendere per tappi.
Nessun giro si ripaga: il valore di tutti gli slot rivendibili di una busta, se eccedenti, deve essere **inferiore al 40%** del prezzo
in ciascuna valuta. Ordinaria: 360 tappi/1.000 = 36%, 17 denti/100 = 17%; personaggio: 160/3.000 = 5,33%, 7/300 = 2,33%.
Il P non si vende; questi rapporti controllano i sei slot della busta, senza includere la dotazione una tantum al primo personaggio.

**Aperto:** che cosa sia l'«altro» venduto dal mercato (E4.3). Nessun nuovo articolo, cosmetico o oggetto di carriera è definito qui.

## 5. Entrate

Fonti: [E4.2, E5, E7.3 e 5–7, E10.1](../ec-plan.md#decisioni): premi e missioni della bozza confermati nella strada a.

**Partite valide**, contro computer o in futuro PvP, per giorno:

- vittorie: 300 tappi alla prima, 200 alla seconda, 100 alla terza, 50 ciascuna dalla quarta alla decima;
- sconfitte: 25 tappi ciascuna, al più 10 premiate al giorno.

**Missioni:** una giornaliera da 300 tappi, con al più 3 accumulate; settimanale a 7 vittorie, con 1 busta e 10 denti.
Il profilo normale (§7) rende circa 1.000 tappi al giorno: la media teorica con queste ipotesi è 1.036,52, sufficiente per una busta;
è un'attesa, non un minimo garantito a ogni giocatore (E7.3).

**Carriera:** alla prima vittoria di un nodo si sceglie una carta fra **3 offerte distinte della rarità fissata dal nodo** (E7.6).
Un nodo già vinto dà **10 tappi** alla ripetizione, senza una nuova carta (D16 della roadmap, importo della bozza confermato da E10).
I premi ripetibili rispettano i tetti del §6.

| Tappa, una volta per account | Ricompensa |
|---|---|
| fine tutorial | 1 jolly |
| sblocco PvP | 1 busta, 1 jolly |
| primo finale | 1 busta, 500 tappi, 1 jolly, 20 denti |
| 100% della carriera | 2 jolly, 50 denti |
| superboss | 50 denti |

**Primo finale usato nelle misure** (E8.1, E10): «Il Serraglio è di tutti», Mara → Piera → torneo.
Registrazione con Spazienzio e Mara; `i4` dà Celestina e PvP, `ii2a` Piera, `ii3` Beppe grazie al segno «frase».
I 12 nodi premiati sono `i1 i2a i3a i4 ii1 ii2a ii3 iii1 iii2a iii3a iii4 iii5`; la catena finale conta una sola ricompensa di nodo,
poi `f2` porta a `f1`. Il tutorial è assunto concluso con `i1`.
La misura mantiene il ciclo C/C/NC/R di EC-0c: 6 scelte C, 3 NC e 3 R, ciascuna fra tre offerte distinte del Base.
Tutorial, PvP e primo finale danno in tutto **3 jolly, 2 buste, 500 tappi, 20 denti**, senza 100%, superboss o premi partita
precedenti al giorno 0. Percorso e ciclo sono ipotesi di misura della [fase A](../reports/ec/ec-0d-proposta.md#punto-di-partenza-e-mazzo-scelto),
non assegnazioni definitive delle rarità dei nodi alle carriere.

**Achievement:** una sola attribuzione per account; completare ogni set è un achievement (E5.1), con **50 denti e un titolo**
(dato della bozza mantenuto da E10.1 e usato nella misura). La misura intende completamento come almeno una copia di ogni identità del set,
compresi i P; il server di EC-1b usa la stessa definizione sulle 124 identità vive del Base, base e ultima risorsa comprese (scelta di EC-1b, E11 (5), E14 (3)). Gli indizi sui rami restano gratuiti come nella bozza.
**Aperti:** ricompense degli altri achievement; gli intervalli 50–200 tappi e 5–20 denti della bozza non sono un tariffario della 1.0.
I cosmetici, compresa la forma concreta del titolo, restano da progettare.

Le vie definite dei denti sono settimanale, primo finale, 100%, superboss, completamento del set e mercato entro il tetto.
Classifica, ulteriori achievement e acquisto con euro restano a fasi successive.

## 6. Tetti contro il farming

Fonti: [E5.2–3, E7.3 e 7, E10.1](../ec-plan.md#decisioni), mantenendo i tetti della bozza.
Il server dovrà farli rispettare (CA-0f, EC-1); il simulatore ne misura l'effetto.

- Una partita valida dura almeno **3 turni del giocatore**; contro computer richiede livello **Normale o superiore**. Unica eccezione,
  il tutorial (R06a del regolamento 2.7, [DC42](../ca-plan.md#decisioni), [DC43](../ca-plan.md#decisioni) (6)): i suoi computer sono Facili
  e la sua vittoria con almeno 3 turni è valida ma dà **solo i fatti di prima vittoria** del nodo; non matura la scala del §5, non chiude
  giornaliere, non conta per le settimanali e non dà il premio di nodo ripetuto, perché il tutorial si rigioca contro Facili e mazzi
  indeboliti. Sconfitte e pareggi del tutorial non sono validi.
- Le scale del §5 sono giornaliere e per account: dopo la decima vittoria e la decima sconfitta non maturano altri premi partita.
- Nodi alla prima vittoria, tappe e achievement si accreditano una volta per account; ricominciare una carriera non li azzera.
- **Massimo partite e giornaliera:** 1.500 tappi/giorno (950 dalle vittorie, 250 dalle sconfitte, 300 dalla missione),
  oppure **2.100** smaltendo tre giornaliere accumulate. Tappe e altri premi una tantum non rientrano in questo totale.
- Il premio di nodo ripetuto rientra nei limiti giornalieri; non può diventare una fonte illimitata parallela alle partite.
- Il tetto di vendita del mercato è **30 denti per settimana e account**, comune ai set.

La bozza non specifica come combinare i 10 tappi del nodo ripetuto con il premio della partita né l'istante di rinnovo dei periodi:
li ha risolti la proposta EC-1p ([E12](../ec-plan.md#decisioni)), in R06a dal regolamento 2.6. La partita del nodo ripetuto conta nella scala
come le altre e i 10 tappi si aggiungono; vittorie e ripetizioni insieme non superano 950 tappi al giorno. Giorno e settimana cominciano a
mezzanotte e il lunedì, ora di Roma, e conta la fine della partita. Una partita valida chiude una sola giornaliera, la più vecchia aperta. La misura dopo il primo finale
usa partite ordinarie, non una serie di nodi ripetuti; non prova quella combinazione.

## 7. Obiettivo free to play e misure

Fonti: [E6, E8, E9.3, E10.2–3](../ec-plan.md#decisioni). E10 precisa E8 in **due parti**:

1. Un **nuovo giocatore** completa il costruito scelto del **set in corso** entro **14 giorni**, per l'**80%** del profilo normale,
   partendo dal primo finale della principale, senza 100% né superboss.
2. Chi **rientra per un set nuovo** completa un costruito di quel set entro **4 settimane (28 giorni)** senza spendere;
   la misura controlla la stessa soglia dell'80% per ciascuna delle cinque liste. I denti comprati accorciano i tempi.

Si misurano separatamente i cinque costruiti dei personaggi con starter, scelti fin dal giorno 0, derivati dai sette SB-21z aggiornati
al set vigente (E6). Sergio e Duccio restano fuori dalla soglia dei cinque: richiedono il P da busta e sono misurati a parte.

**Profili di misura ereditati**, ipotesi di EC-0c mantenute in A/A2, non nuovi premi decisi:

| Profilo | Partite al giorno | Vittorie | Giornaliera | Giorni saltati/settimana |
|---|---:|---:|---|---:|
| leggero | 4 | 45% | sì | 2 |
| normale | 8 | 50% | sì | 0 |
| intenso | 20 | 55% | sì | 0 |
| farming | 60 | 70% | sì | 0 |

Il farming misura l'effetto dei tetti. Si rilevano quote a 14/28/42 giorni, mediana e p90 per mazzo, accesso ai P, flussi e saldi,
eccedenze e jolly, rivendita e rapporto farming/normale. I giri storici D/R restano riproducibili senza cambiare i loro parametri.
La 1.0 riproduce A2-a: 240 prove per caso, seme 20261211, orizzonte 42 giorni, stessi cataloghi e stessa politica;
questi sono numeri di misura, non soglie di prodotto.

**Sergio e Duccio (E10.3):** i tempi del Base sono accettati. Oltre le sei settimane nei cataloghi sintetici è un limite della politica
che compra subito il set utile e non risparmia per la garantita del Base. Non dimostra l'impossibilità di ottenerli;
non si aggiungono misure nuove di risparmio in EC-0d B. Esiti e limiti nel [rapporto](../reports/ec/ec-0d.md).

## 8. Numeri tondi

Fonte: [E7.8](../ec-plan.md#decisioni), confermata dalla strada a di E10.
Ogni prezzo, ricompensa e soglia visibile è tonda e facile da dividere: per i tappi **10, 20, 25 o 50** sotto il centinaio,
**multipli di 50** dal centinaio; per i denti **1, 2, 5 o multipli di 5**. Il simulatore controlla questi vincoli.
Medie, percentili, percentuali e conteggi osservati non sono prezzi o premi da arrotondare.

## 9. Set futuri e punti aperti

Fonti: [E8.3, E9.2–3, E10](../ec-plan.md#decisioni).

**Per set:** pool delle carte, slot P dell'ordinaria, pool e disponibilità della busta personaggio; achievement di completamento.
**Condivisi per account fra tutti i set:** tappi, denti (con provenienza distinta), contatore delle aperture verso il jolly,
saldo dei jolly spendibili in ogni set, tetto settimanale in denti del mercato e limiti giornalieri.
Il giocatore seleziona il set delle buste. Non si introduce una nuova valuta o un jolly vincolato a ogni uscita.

**Recupero dei nuovi giocatori:** aperto per la prima espansione reale (E9.3), fuori dalla 1.0. I cataloghi sintetici non provano il
raggiungimento a 14 giorni dei nuovi su ogni uscita futura; la chiusura accetta questo limite e richiede una nuova verifica sul catalogo reale.
Restano aperti premi degli achievement oltre al completamento, «altro» al mercato, cosmetici, dettagli di contabilizzazione dei nodi
ripetuti e rinnovo dei periodi (§6), prezzi in euro e politica di risparmio. Le dotazioni dei futuri P si definiscono col loro set.

## Revisioni

- **1.0, revisione del 5 dicembre 2026, CA-1m:** il §6 registra l'eccezione del tutorial della R06a del regolamento 2.7
  ([DC42](../ca-plan.md#decisioni) (3), [DC43](../ca-plan.md#decisioni) (6)): vittorie valide a Facile con i soli fatti di prima vittoria,
  senza scala, giornaliere, settimanali né ripetizione. Nessun importo, prezzo o tetto cambia.

- **1.0, revisione del 5 dicembre 2026, EC-1b:** R06a del regolamento 2.6 cita questo modello per gli importi ([E12](../ec-plan.md#decisioni) (2));
  il §6 registra le combinazioni decise con EC-1p (ripetizione dentro il tetto di 950, periodi di Roma, una giornaliera per partita) e il §5
  la definizione operativa del set completo. Nessun importo, prezzo o tetto cambia.
- **1.0 — 1 dicembre 2026, EC-0d B:** strada a decisa da E10; D unico ogni 10 aperture, P per set (E9), prezzi e premi della bozza
  confermati, obiettivo in due parti, consegne e limiti espliciti. R resta storico; nessuna regola attiva modificata.
- **0.1 (bozza) — 30 novembre 2026:** prima stesura della regia, coi due scenari D e R.
- **0.1 (bozza, seconda stesura) — 30 novembre 2026:** busta 3 C, 2 NC, 1 R; una busta al giorno per il profilo normale; numeri tondi;
  risposte al vecchio §8 (E7).
