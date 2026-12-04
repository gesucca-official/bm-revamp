# CA-1m0 — Misure del tutorial

Blocco di sole misure del [piano CA-1](../../ca-plan.md#ca-1--tutorial) ([DC40](../../ca-plan.md#decisioni)), 5 dicembre 2026.
Nessun cambio a `server/src/main`, regolamento, Set Base, catalogo, pacchetti o client.

## Esito

**STOP, condizione 2 del prompt: l'idea del piano non regge così com'è scritta.** Le misure si sono fermate qui: N e lista sono
proposte condizionate, in attesa della regia.

1. **La last resort non arriva mai «verso il 60% della partita».** Col mazzo corto la partita si accorcia insieme al mazzo: la durata
   mediana segue N (5, 6, 7, 9 turni con N = 6, 7, 8, 10). La last resort entra quando il mazzo finisce, cioè all'ultimo turno: il
   rapporto mediano fra turno d'ingresso e durata è 1,0 a ogni N. Fa da chiusura, non da carta di metà partita.
   - L'altro obiettivo del piano, «verso il turno 6–8», si ottiene: con N = 8 la last resort entra al turno 7.
   - Ma entra solo nel 60% delle partite (78% con la lista morbida), perché le altre finiscono prima.
2. **Il mazzo corto alza i pareggi**, che nelle carriere valgono come sconfitta ([DC12](../../ca-plan.md#decisioni)): partita 2 al
   Normale da 1,6% (mazzo intero) a 12% con N = 8, 16% con la lista morbida, 24% con N = 6. Le due last resort con Rincara si
   chiudono a vicenda.
3. **Il giocatore ingenuo perde quasi sempre contro il Normale:** 11–12% nei due duelli col mazzo intero, 2–4% nella partita 2 col
   mazzo corto, 12% con la lista morbida.
   - **La leva della lista non basta:** la lista che più aiuta l'umano porta la partita 2 dal 4% al 12%, lontano dal 35–40%.
   - **Il livello Facile per l'avversario la risolve:** 40–58% nei duelli, 52% nella partita 2 con la lista morbida.
4. **Fuori dalle domande, ma pesa sulla FFA:** con Mara al posto dell'umano, la FFA è quasi persa in partenza.
   - Mara vince l'1,5% anche giocata dal Normale, e lo 0% da ingenua.
   - Piera vince il 71–75%; Mara è la prima a cadere (mediana, turno 4).
   - Con Spazienzio l'umano vince il 22,5% al Normale e il 26% da ingenuo.
   - Nella FFA la last resort compare solo nel 14% delle partite, al turno 15, quasi sempre di Piera: è coerente col piano, che
     l'ha spostata nella partita 2.

## Metodo

- **Banco:** classe di misura nuova
  [`TutorialMeasureTest`](../../../server/src/test/java/com/gsc/bm/sim/TutorialMeasureTest.java).
  - Attiva solo con `-Dsim.ca1m0`, con `@EnabledIfSystemProperty`: fuori dal giro `Test` ordinario come le altre misure.
  - Usa il `Draft` del set vivo (`classpath:/sets/base.json`) con `Ruleset.LIVE`.
  - Riusa `SimulationRunner.continueGame` col limite di 200 turni.
  - La FFA si costruisce con tre `Player` in un `Game`, come fa il runner per due.
- **Computer:** il Normale come lo costruisce il gioco vivo (`ComPolicies.policyFor(NORMALE)`):
  `LethalAwarePolicy(SoughtHitPolicy(stile della scheda, ALWAYS))`. L'ingenuo è il Facile (`RandomPolicy`).
- **Partite come R01 2.5:** ogni posto gioca lo starter del suo personaggio e i computer sono al Normale.
  - Il posto dell'umano è `seat-1`, primo nell'ordine d'inserimento.
  - Partita 1: Mara contro Spazienzio. Partita 2: Spazienzio contro Piera.
  - Partita 3: FFA a tre, con l'umano Mara (`m3-mara`) o Spazienzio (`m3-spaz`), le due scelte della scena 3.
- **Mazzo corto (solo test):** copia JSON del set con `rules.deckSize = N` e i tre starter del tutorial ridotti alla lista dichiarata.
  Basic, bound e last resort restano; gli altri starter sono tolti dalla copia. Liste in `SHORT` nella classe e in
  [`data.json`](ca-1m0/data.json) (`shortLists`); 108 è la lista «morbida» con N = 8.
- **Semi e campioni:** 2.000 partite per configurazione, semi 1–2000, gli stessi in ogni configurazione.
  - Ogni partita dipende solo dal seme: rilanciata, dà gli stessi numeri.
  - Intervallo di Wilson al 95%: ±2,2 punti intorno al 50%, ±1,4 punti intorno al 10%.
  - 42 configurazioni, 84.000 partite, pochi secondi di calcolo.
- **Comandi** (da `server`, JDK e Maven di `.tools` come `scripts/build.ps1`, log in `%TEMP%`):
  - `mvn -s ../scripts/maven-settings.xml -Dmaven.repo.local=../.tools/m2 -B -o test -Dtest=TutorialMeasureTest -Dsim.ca1m0=%TEMP%/ca1m0-r1 -Dsim.ca1m0Games=2000`
    con log in `%TEMP%\ca1m0-r1.log`;
  - lo stesso con `-Dsim.ca1m0Only=m2-short108,m1-short108`, log in `%TEMP%\ca1m0-r2.log`;
  - prova da 50 partite in `%TEMP%\ca1m0-smoke.log`.
- **Dati:** riepilogo per configurazione, minificato, in [`ca-1m0/data.json`](ca-1m0/data.json). Contiene durate, vittorie con
  intervalli, last resort per posto, carte viste e giocate per posto.
- **Turni:** il turno d'ingresso della last resort è il primo turno in cui il giocatore la ha in mano alla scelta. La durata è il
  numero di turni giocati.

## 1. Durata delle partite (mazzo intero, R01 2.5)

| Partita | Umano | Turni Q1 / mediana / Q3 | Vince l'umano | Pareggi | Last resort entrata (una qualsiasi) |
|---|---|---|---|---|---|
| 1 Mara–Spazienzio | Normale | 5 / 7 / 9 | 56,7% | 0,6% | 1,1% |
| 2 Spazienzio–Piera | Normale | 7 / 9 / 10 | 46,8% | 1,6% | 1,0% |
| 3 FFA, umano Mara | Normale | 9 / 12 / 14 | 1,5% | 1,8% | 14,4%, mediana turno 15; giocata nel 10,5% |
| 3 FFA, umano Spazienzio | Normale | 10 / 12 / 14 | 22,5% | 1,8% | 14,4%, turno 15; giocata nell'11,7% |

- **Nei duelli col mazzo intero la last resort quasi non entra (1%):** restano 17 carte e la partita dura 7–9 turni.
- **Nella FFA** la prima eliminazione cade al turno 4 (mediana), e vince Piera nel 71–75% delle partite.
- **La last resort della FFA** è quasi sempre di Piera: entra nel 13% delle partite, contro il 2–3% di Mara e Spazienzio.

## 2. Mazzo corto (computer al Normale su entrambi i posti)

Partita 2, Spazienzio (umano) contro Piera:

| N | Turni Q1 / med / Q3 | Last resort entrata (qualsiasi), turno mediano | Ingresso/durata (mediana) | Giocata prima della fine: Spazienzio / Piera | Pareggi | Vince l'umano |
|---|---|---|---|---|---|---|
| intero | 7 / 9 / 10 | 1,0% | — | quasi 0 | 1,6% | 46,8% |
| 6 | 5 / 5 / 6 | 99,8%, turno 5 | 1,0 | 56% / 67% | 23,7% | 50,8% |
| 7 | 5 / 6 / 7 | 68%, turno 6 | 1,0 | 56% / 51% | 14,6% | 38,2% |
| 8 | 5 / 7 / 8 | 60%, turno 7 | 1,0 | 53% / 37% | 12,0% | 38,2% |
| 8 morbida (108) | 7 / 7 / 8 | 78%, turno 7 | 1,0 | 71% / 47% | 15,7% | 66,3% |
| 10 | 7 / 9 / 10 | 59%, turno 9 | 0,9–1,0 | 54% / 31% | 9,1% | 49,2% |
| 12 | 6 / 7 / 9 | 10%, turno 10–11 | 1,0 | 5% / 5% | 1,8% | 33,5% |

Partita 1 (ripiego), Mara (umano) contro Spazienzio:

| N | Turni Q1 / med / Q3 | Last resort entrata, turno | Giocata: Mara / Spazienzio | Pareggi | Vince l'umano |
|---|---|---|---|---|---|
| 6 | 3 / 4 / 5 | 42,5%, turno 5 | 39% / 26% | 6,8% | 80,8% |
| 7 | 3 / 4 / 6 | 35%, turno 6 | 24% / 14% | 2,6% | 75,8% |
| 8 | 4 / 6 / 7 | 41%, turno 7 | 29% / 22% | 4,1% | 68,6% |
| 10 | 5 / 7 / 9 | 34%, turno 9 | 26% / 19% | 6,0% | 67,2% |

- **Turno d'ingresso:** è quasi fisso, N − 1, perché ogni mossa con carta regolare pesca una carta. Il quartile è uguale alla mediana.
- **La N = 12 accorcia la partita invece di allungarla:** la lista aggiunge il «Foratone da 28» e il «Rutto», più danno per turno.
  La forma della lista pesa quanto N.
- **Le carte da insegnare si vedono:** con le liste da 8 ogni carta elencata passa in mano nel 94–100% delle partite.
  - Le giocate del Normale sono un'altra cosa.
  - «FAI BASTA» (l'annullamento) si vede nel 99% delle partite, ma il Normale la gioca nel 28% (12% nella lista morbida).
  - «LIEVE FASTIDIO» (la parata che carica V, bound) la gioca nel 28%.
  - «PAZIENZA: FINITA» (accumulo di V) e il colpo grosso li gioca nel 95–98%.
- **Nella partita 1 il mazzo corto non serve:** non porta la last resort oltre il 42% delle partite e sbilancia il duello verso Mara.

## 3. Giocatore ingenuo (Facile al posto dell'umano)

| Partita | Contro Normale | Contro Facile (leva «Facile in una partita») |
|---|---|---|
| 1, mazzo intero | 11,1% [9,8–12,6] | 39,6% [37,4–41,7] |
| 2, mazzo intero | 12,2% [10,8–13,7] | 58,2% [56,0–60,3] |
| 3 FFA, umano Mara | 0,0% [0–0,2] | 27,4% [25,4–29,4] |
| 3 FFA, umano Spazienzio | 25,9% [24,0–27,8] | 31,2% [29,2–33,2] |
| 2, N = 6 | 2,0% | 32,5% (pareggi 20%) |
| 2, N = 7 | 2,0% | 34,0% |
| 2, N = 8 | 4,0% | 39,7% (pareggi 20%) |
| 2, N = 8 morbida (108) | 12,4% [11,0–13,9] | 51,8% [49,6–54,0] (pareggi 21,5%) |
| 2, N = 10 | 8,4% | 43,7% |
| 1, N = 8 / 8 morbida | 22,5% / 26,3% | — |

- **Facile contro Facile, partita 2, lista morbida:** la last resort entra nel 98% delle partite al turno 7 ed è giocata nel 97%.
  Rapporto ingresso/durata 0,7: è la sola configurazione vicina all'idea del piano.
- **L'ingenuo alla Facile è un pavimento:** sceglie a caso e non legge gli indizi. Un principiante guidato starà fra la colonna
  «contro Normale» con l'umano al Facile (11–12%) e la tabella 1 con l'umano al Normale (47–57%). La misura non dice dove.

## Proposta (condizionata alle domande)

- **N = 8, lista morbida, nella partita 2 su entrambi i posti.** È la misura migliore fra quelle provate: last resort al turno 7 nel
  78% delle partite, giocata nel 71%.
  - **Spazienzio (8):**
    - 2 «GARGANTUESCO IMPATTO SUL TU»: il colpo grosso a priorità 0;
    - 2 «GABBIANO, DUNQUE VOLIAMOTI»: il colpo rapido a priorità 1;
    - 1 «Foratone da 28»: un secondo colpo grosso che costa meno V;
    - 1 «FAI BASTA»: l'annullamento;
    - 1 «PAZIENZA: FINITA»: accumulo di V e ricerca del colpo grosso;
    - 1 «Denti Stretti»: V semplice.
    - La parata che carica è la bound «LIEVE FASTIDIO», sempre in mano.
    - La sua last resort è la generica «Addosso!!!»: le «due last resort dei personaggi» del piano sono in realtà una sola, l'«Ultimo
      Giro» di Piera.
  - **Piera (8):**
    - 2 «Alla Goccia»: la sua L che si spende, leggibile;
    - 2 «Avamposto Fortificato al Bancone»: difesa;
    - 2 «Spintone»: un colpo piccolo;
    - 1 «Fasciatura d'Emergenza»: allunga la partita;
    - 1 «Un Altro e Arrivo»: ricarica L e cerca «Alla Goccia».
    - Tolte le due «Scompenso da Ultimo Giro» da 35 HIT, che decidevano la partita prima della last resort.
  - **Più «FAI BASTA»:** se si vuole che l'annullamento si giochi più spesso, si sposta una copia da «Foratone» a «FAI BASTA». Non è
    misurato: è una modifica di una carta.
- **Partita 1:** mazzo intero; il ripiego del mazzo corto non serve.
- **FFA:** resta col mazzo intero quanto a durata (mediana 12). Ma col posto di Mara è persa in partenza: serve una decisione
  (domanda 4).
- **Facile:** serve, se l'obiettivo del 35–40% vale per un giocatore che sceglie a caso. La lista da sola non basta in nessuna
  partita. R01 2.5 oggi fissa il Normale in ogni partita di carriera, quindi il Facile chiede una revisione del regolamento.

## Limiti

- **L'ingenuo è il `RandomPolicy`, un pavimento.** Nessuna misura di un principiante con gli indizi.
- **Posti:** l'umano è sempre il primo posto. A pari priorità e A vale l'ordine d'inserimento (R04), quindi il primo posto ha un
  piccolo vantaggio nei pareggi di velocità. Non è misurato a posti invertiti.
- **Il gioco vivo non applica ancora la primitiva `Mazzo`:** la copia JSON dei test non dice come la scriverà CA-1m (per esempio
  se gli oggetti contano in N).
- **Liste:** ne ho provate poche, una per N più la morbida. Nessuna ricerca sistematica.
- **La durata della FFA** è misurata col mazzo intero soltanto.

## Verifiche

| Verifica | Esito |
|---|---|
| Misura (2.000 partite per configurazione, 42 configurazioni) | eseguita; log `%TEMP%\ca1m0-r1.log`, `%TEMP%\ca1m0-r2.log` |
| `./scripts/build.ps1 -Task Test -Offline` (giro ordinario, con `check-rules.py`) | verde: server 1.674 test, 0 falliti, 24 saltati (`TutorialMeasureTest` fra i saltati, misura spenta); client 62 su 62. Log `%TEMP%\ca1m0-ordinary-test.log` |
| `git diff --check`, `python scripts/check-links.py` | verdi (568 file, 0 link rotti) |

Mutazioni: nessuna. È una misura, non logica di prodotto.

## Scelte prese

- **Ingenuo:** il Facile al posto dell'umano, come chiede il prompt. La leva «Facile in una partita» è misurata come avversario al
  Facile.
- **N = 6, 7 e la lista morbida** sono fuori dalla forbice 8–12 del prompt: le ho aggiunte per vedere se un N qualsiasi bastava.
- **Le due scelte della FFA** sono misurate entrambe.

## Domande per la regia

1. **Obiettivo della last resort.** Il «60% della partita» non si ottiene con nessun N: la partita si accorcia col mazzo e la last
   resort fa da chiusura. Si accetta «entra verso il turno 7 e chiude», con N = 8 e la lista morbida (78% delle partite, giocata
   nel 71%)? Oppure si cerca una lista più difensiva che allunghi la partita, con un altro giro di misure?
2. **Pareggi.** Col mazzo corto i pareggi salgono al 12–16% (24% con N = 6), e valgono come sconfitta. Si accetta, o si tiene N ≥ 8
   e si chiede di limitarli?
3. **Facile.** La lista non porta l'ingenuo oltre il 12% contro il Normale. Si propone al proprietario il Facile nella partita 2
   (52%), e anche nella 1 (40%)? Chiede una revisione di R01 2.5. Oppure si giudica il Facile casuale un riferimento troppo severo e
   si tiene il Normale?
4. **FFA con Mara.** Col posto di Mara l'umano vince l'1,5% anche giocando come il Normale; Piera vince il 71–75%. Il piano esclude
   «bot diversi». Qual è la leva: il Facile nella FFA (27–31%), il mazzo corto anche lì, o un avviso al Set Base sull'equilibrio a
   tre?

## Revisione della regia

Letta il 5 dicembre 2026 sul commit `1d39fb81`. **Consegna accettata come misura; lo STOP è giusto.**

- **Perimetro:** una classe di misura spenta nel giro ordinario, il rapporto e i dati; nessun file di `server/src/main`. Nessun processo
  java o node lasciato acceso.
- **Metodo:** semi dichiarati, 2.000 partite per configurazione, intervalli dichiarati. I limiti sono detti chiaramente: l'ingenuo
  casuale è un pavimento, il primo posto ha un piccolo vantaggio, la primitiva `Mazzo` non esiste ancora.
- **Correzione al piano:** la last resort di Spazienzio è la generica «Addosso!!!». Le «due last resort dei personaggi» di DC40 sono
  una sola, l'«Ultimo Giro» di Piera.
- **Lettura della regia:** il mazzo corto funziona come chiusura della partita 2, non come carta di metà partita. Il tutorial col Normale
  è troppo duro per chi comincia, e la FFA col posto di Mara è persa in partenza.

**Raccomandazioni della regia sulle quattro domande**, da portare al proprietario:

1. **Last resort:** accettare «entra verso il turno 7 e chiude», con N = 8 e la lista morbida. Una chiusura con la last resort è buffa e
   si ricorda.
2. **Pareggi:** non accettarli al 15–20%, perché valgono come sconfitta e nel tutorial sono frustranti. CA-1m rifà un giro breve di
   misure sulle liste (pochi secondi di calcolo), con l'obiettivo di pareggi sotto il 10%: per esempio togliendo la reciproca chiusura
   delle due last resort.
3. **Facile:** nel tutorial i computer sono Facili in tutte e tre le partite, e il Normale resta per le altre carriere. È una revisione
   di R01 2.5, da fare in CA-1m insieme alla primitiva `Mazzo`. Il contrasto fra i personaggi lo portano gli indizi e le scene; un
   tutorial deve potersi vincere.
4. **FFA con Mara:** con i computer Facili l'umano vince il 27–31% anche giocando a caso. Lo squilibrio di Mara nella FFA a tre (1,5%
   anche giocata dal Normale) va segnalato al Set Base come lavoro da fare, come QI-R41, senza blocco ora.

## Decisione del proprietario

5 dicembre 2026, [DC41](../../ca-plan.md#decisioni):
1. **Last resort al turno 7, a chiudere la partita:** accettata.
2. **Pareggi:** nessun giro di misure. Le partite del tutorial si costruiscono, componendo il mazzo dell'avversario o con un avversario a
   copione, perché il giocatore non perda né pareggi quasi mai.
3. **Computer Facili** in tutte e tre le partite del tutorial.
4. **Equilibrio della FFA:** è un lavoro futuro di tutto il formato, forse con una lista di carte vietate. Nel tutorial anche la FFA si
   costruisce.
