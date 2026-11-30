# Modello dell'economia — 0.1 (bozza)

Bozza della regia del 30 novembre 2026, scritta in EC-0b del [piano EC-0](../ec-plan.md) su richiesta del proprietario («vai, scrivila
te»). **Non è una regola del gioco** (R00 del [regolamento](../game-rules.md)): niente di quanto scritto qui vale in partita o nel server
finché EC-1 ed EC-2 non lo portano nei documenti normativi. **Tutti i numeri sono provvisori:** sono il punto di partenza del simulatore
(EC-0c) e si tarano in EC-0d. Le scelte già decise citano la riga del piano; il resto è proposta della regia, segnata con *(proposta)*.

## 1. Che cosa si possiede

- **Collezione:** copie per carta. Il set in vigore è il [Set Base 1.0.4](../sets/base.md): 124 carte, 42 C, 56 NC, 19 R, 7 P (le P sono
  i sette personaggi). R02 chiede 20 carte regolari con al più 2 copie, quindi oltre la seconda copia una carta è **eccedente**.
- **Due valute** ([E2](../ec-plan.md#decisioni)): **tappi**, la scarsa, si guadagnano giocando; **denti**, la forte, si guadagnano in modi
  ostici e un giorno si potranno comprare. Denti guadagnati e comprati si tengono separati fin da EC-1.
- **Jolly:** si riscatta con una carta a scelta, mai con un personaggio ([E5](../ec-plan.md#decisioni), punto 4).
- **Niente scambi fra giocatori.**

**Collezione di partenza** *(proposta)*: alla registrazione gli starter base (Spazienzio e Mara); gli starter avanzati (Celestina, Piera,
Beppe) arrivano dalla carriera per D18. Con uno starter arrivano il personaggio, la base, le legate e l'ultima risorsa del mazzo.

## 2. Due scenari da confrontare

Il simulatore li fa girare sugli stessi profili e sugli stessi mazzi-obiettivo ([E6](../ec-plan.md#decisioni)).

| | **D, del proprietario** ([E4](../ec-plan.md#decisioni), [E5](../ec-plan.md#decisioni)) | **R, della regia** (A più le tappe di B di [EC-0a](../reports/ec/ec-0a.md)) |
|---|---|---|
| Jolly dalle buste | contatore: 1 jolly unico ogni **N = 8** buste aperte | contatore per rarità: 1 jolly NC ogni 4 buste, 1 R ogni 12; C a caso, 1 su 10 buste |
| Jolly dalla carriera | poche tappe importanti (§5) | le stesse tappe |
| Doppioni | nessuna protezione | nessuna protezione; le eccedenti diventano frammenti, 1.000 frammenti = 1 jolly R |
| Carte eccedenti | si vendono al mercato nero di Sergio (§4) | non si vendono |

Varianti da misurare dentro D: jolly unico contro jolly per rarità, a parità di valore atteso ([E5](../ec-plan.md#decisioni), punto 4);
N da 6 a 12.

## 3. Buste

**Busta ordinaria** *(proposta)*: **6 carte**, cioè 2 C, 3 NC e uno slot alto. Nello slot alto esce una R; con probabilità **1 su 10** un
personaggio al posto della R. La proporzione segue il set, dove le NC sono più delle C.

- **Prezzo:** 1.000 tappi o 100 denti.
- **Personaggi nello slot alto** *(proposta, da decidere)*: solo personaggi non ancora posseduti; se li hai tutti, esce una R. Senza questa
  regola un personaggio doppio non serve a nulla e non si vende ([E5](../ec-plan.md#decisioni), punto 1). È l'unica protezione dai doppioni
  dello scenario D.
- **Probabilità dichiarate** al giocatore fin da EC-2 (roadmap).

**Busta del personaggio** ([D20](../product-roadmap.md#decisioni-del-proprietario)) *(proposta)*: una busta ordinaria con lo slot alto
garantito su un personaggio non ancora posseduto, fra quelli che non arrivano con uno starter (oggi Sergio e Duccio). Costa **3.000 tappi o
250 denti**. Non si offre più quando non restano personaggi da trovare.

**Che cosa arriva col personaggio** (domanda 8 della [roadmap](../product-roadmap.md#domande-aperte)) *(proposta)*: la prima copia di Sergio
o di Duccio porta il suo mazzo di prova del Set Base (personaggio, base, legate, ultima risorsa e 20 regolari), come uno starter avanzato.
Così la sua mini-carriera (CA-5) si gioca subito con un mazzo conforme a R02.

## 4. Mercato nero di Sergio (solo scenario D)

Compra **solo le copie eccedenti**, mai personaggi ([E5](../ec-plan.md#decisioni), punto 1). A ogni vendita il giocatore sceglie la valuta.

| Rarità | Tappi | Denti |
|---|---:|---:|
| C | 20 | 1 |
| NC | 50 | 2 |
| R | 200 | 8 |

- **Tetto in denti:** 30 denti a settimana dal mercato; oltre, solo tappi ([E5](../ec-plan.md#decisioni), punto 2).
- **Nessun giro che si ripaga** ([E5](../ec-plan.md#decisioni), punto 3): il valore atteso di rivendita di una busta deve restare sotto il
  **40% del suo prezzo**, in ciascuna valuta. Coi numeri qui sopra una busta tutta eccedente rende 390 tappi su 1.000, oppure 16 denti
  su 100. Il simulatore controlla il vincolo a ogni taratura.
- *(proposta)* Il mercato vende anche «altro», come chiede E4: per ora nulla oltre alle buste. Cosmetici e oggetti di carriera sono lavoro più
  avanti.

## 5. Entrate

**Partite** *(proposta)*. Contano contro il computer e, quando ci sarà, in PvP. Per ogni giorno:

- 1ª vittoria 150 tappi, 2ª 100, 3ª 50, dalla 4ª alla 15ª 10 tappi ciascuna;
- sconfitta: 10 tappi, fino a 10 al giorno.

**Missioni** *(proposta)*:

- **giornaliera:** 1 al giorno, 250 tappi, se ne accumulano al più 3;
- **settimanale:** 7 vittorie nella settimana, 1 busta più 10 denti.

**Carriera.** Forma decisa il 14 novembre 2026 ([principale.md](../design/carriere/principale.md)). La prima vittoria di un nodo dà una
carta a scelta; *(proposta)* la scelta è fra 3 carte di una rarità fissata dal nodo, e un nodo vinto di nuovo dà 10 tappi (D16). Le tappe
importanti ([E4](../ec-plan.md#decisioni), punto 2) *(numeri proposti)*:

| Tappa | Ricompensa |
|---|---|
| fine del tutorial | 1 jolly |
| sblocco del PvP | 1 busta (decisa), 1 jolly |
| primo finale | 1 busta e 500 tappi (decisi; quantità proposta), 1 jolly, 20 denti |
| 100% della carriera | 2 jolly, 50 denti |
| superboss | 50 denti |

**Achievement** (domanda 9) *(proposta)*: ricompense una tantum, piccole. 50–200 tappi per quelli comuni, 5–20 denti per i difficili. Gli
indizi sui rami restano gratuiti. **Completare un set è un achievement** (nota del proprietario in [E5](../ec-plan.md#decisioni)), con
50 denti e un titolo.

**Vie dei denti:** missione settimanale, primo finale, 100%, superboss, achievement difficili, mercato nero entro il tetto; più avanti la
classifica (PV) e l'acquisto (PU).

## 6. Tetti contro il farming

*(proposta)* Tutto si decide sul server (CA-0f, EC-1); il simulatore misura soltanto l'effetto dei numeri.

- Le ricompense delle partite calano nel giorno come in §5; dopo la 15ª vittoria non si guadagna altro.
- Una partita vale per le ricompense solo se dura almeno 3 turni del giocatore e, contro il computer, a livello Normale o superiore.
- Tappe, nodi alla prima vittoria e achievement si accreditano una volta sola per account.
- **Guadagno massimo di un giorno** (partite e missione): 770 tappi (420 dalle vittorie, 100 dalle sconfitte, 250 dalla missione); con le missioni accumulate al più 1.270.

## 7. Obiettivo free to play e misure

Obiettivo di [E1](../ec-plan.md#decisioni), con i mazzi di [E6](../ec-plan.md#decisioni). Il giocatore parte da una carriera principale
finita e da un mazzo con cui guadagnare. Giocando ogni giorno, entro **7 giorni** deve poter completare almeno uno dei sette costruiti di
SB-21z, aprendo buste o riscattando jolly.

**Soglia proposta:** ci riesce l'**80%** dei giocatori simulati del profilo «normale».

**Profili** *(proposta)*:

| Profilo | Partite al giorno | Vittorie | Missione giornaliera | Giorni saltati |
|---|---:|---:|---|---|
| leggero | 4 | 45% | sì | 2 a settimana |
| normale | 8 | 50% | sì | nessuno |
| intenso | 20 | 55% | sì | nessuno |
| farming | 60 | 70% | sì | nessuno |

Il profilo farming serve a misurare quanto rendono i tetti, non l'obiettivo.

**Il simulatore dice, per ogni scenario e variante:**

- quota che raggiunge l'obiettivo e giorni mediani e al 90º percentile per ciascuno dei sette mazzi;
- giorni per trovare Sergio e Duccio;
- saldo di tappi e denti nel tempo;
- jolly sprecati su carte già possedute e carte eccedenti;
- valore di rivendita per busta, per il vincolo del 40%;
- rapporto fra il guadagno del profilo farming e quello del normale.

## 8. Da decidere

1. Personaggi nello slot alto solo se non posseduti (§3)?
2. Collezione di partenza: solo gli starter base, con gli avanzati dalla carriera (§1)?
3. La carta a scelta del nodo: 3 proposte di una rarità fissata dal nodo (§5)?
4. Le cifre delle tappe di carriera e della soglia dell'80% vanno bene come primo tentativo?

## Revisioni

- **0.1 (bozza) — 30 novembre 2026:** prima stesura della regia, coi due scenari D e R.
