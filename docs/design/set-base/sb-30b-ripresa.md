# SB-30b — Ripresa: Difficile e Maestro sul gioco vivo, proposta

**Versione 0.1 — 30 novembre 2026. Motivazione: SB-30b si era fermato a B5b (14 novembre) sulla bozza 1.5 nel playground;
da allora la partita viva è passata al regolamento 2.3 e al Set Base 1.0.4 (SB-28), con Facile e Normale collegati (SB-30a,
D211), e D217 (1) ha messo l'ordine delle chiavi in `BozzeStoriche` come primo passo. Questa proposta dice com'è oggi il
Difficile rispetto al gioco vivo, cosa mostra una piccola verifica sul set vivo e come proseguire. STOP per il proprietario.**

Fonti: [progetto SB-30b](sb-30b-progetto.md) (§2, §4–§6), [B5a](../../reports/set-base/sb-30b-b5a-report.md),
[B5b](../../reports/set-base/sb-30b-b5b-report.md), [proposta di SB-30a](sb-30a-proposta.md), decisioni D85, D91, D203,
D207, D211 (2), D217 (1). Rapporto ed evidenze: [rapporto](../../reports/set-base/sb-30b-ripresa/rapporto.md),
[verifica-viva.json](../../reports/set-base/sb-30b-ripresa/verifica-viva.json).

## Esito in breve

- **Il Difficile gira sul gioco vivo senza cambiare codice**, ma **oggi non è un gradino sopra il Normale**: su 1.000 partite
  del set vivo vince **471–479** (49,6% delle decise, 50 patte). Dipende molto dallo starter: con Piera 145–48, con
  Spazienzio **41–155**. Serve una fase di correzione del Difficile (**B5b2**) prima del Maestro, che ne riusa la valutazione.
- **Costo:** P90 **1,8 ms** per decisione, massimo 46 ms; il Normale 0,13 ms. Resta «istantaneo» (D85 (4)).
- **Anti-barare:** la prova di B5b, rieseguita sul file del set vivo, passa 60/60.
- **Piera e «Posto Fisso»:** il Normale lo gioca nel **36%** delle sue decisioni con Piera, il Difficile nel **2,6%**. Il
  difetto è della regola dello stile aggressivo, che il Difficile scavalca con la previsione; il Difficile ha però un suo
  difetto simile (spreca carte con le legate da 2 HIT).
- Budget B5 usato qui: **≈ 45 s** (conteggio prudente), restano **≈ 1.295 s** dei 1.800 di D91.

## 1. Il Difficile rispetto al gioco vivo di oggi

| Punto | Oggi | Conseguenza |
|---|---|---|
| Regole | `Ruleset.LIVE` = `D50`, `playground()` vero anche nella partita viva | Il Difficile è **pienamente attivo** sul gioco vivo. Il ramo «regole vive: passa allo stile» di `DifficilePolicy.choose` e il test `liveRulesPassTheHand` oggi valgono per le regole 1.13 (partite archiviate): nome e commento vanno aggiornati, il comportamento è giusto |
| Catena del Normale vivo | `ComPolicies`: `LethalAwarePolicy(SoughtHitPolicy(<stile della scheda>, ALWAYS))` | Il Difficile avvolge lo stesso `SoughtHitPolicy(stile, ALWAYS)` e applica per primo la stessa restrizione (`TurnForecast.prefer`, invariata). Con lo stile della scheda è il Normale vivo più i due turni |
| Livelli | `ComLevel.DIFFICILE`/`MAESTRO` riservati, `offered()` solo Facile e Normale; `ComPolicies.policyFor` li rifiuta | Niente da togliere: il collegamento li apre |
| Carte | `bozza.json` (1.7) e `sets/base.json` (1.0.4) hanno le stesse 117 carte, identiche fuori dai testi `gui` | I test di B5b, che leggono `bozza.json`, oggi girano già sulle carte vive (non più sulla 1.5) |
| Test del Difficile | `DifficilePolicyTest` (scenari a viste costruite) e `NoHiddenInformationTest` nella build ordinaria | Verdi (1.529 test, passo 1). Rieseguita sul file del set vivo, la prova anti-barare passa **60/60** (mano coperta cambiata in 59, mossa avversaria già inviata in 60, 4 posizioni con carte mostrate, 4 con restrizione) |
| Prova anti-barare viva | `LiveNoHiddenInformationTest` copre i livelli offerti dalla fabbrica | Il Difficile (e il Maestro) vanno aggiunti al collegamento |
| «Annuncia» a due nomi | Nel set vivo (es. «PAZIENZA: FINITA», «Un Altro e Arrivo»); `ViewTable.chosen` lo gioca dal SB-16i, `DifficilePolicy.sought` restituisce già una lista | L'ipotesi «solo bozza» di B5b è superata: è nel vivo ed è coperta |
| Catalogo non serializzabile | Confermato: `NotSerializableException: BotView$CardSeen` per la politica e per un `BotPlayer` col Difficile | **Blocca il collegamento**: la partita viva copia la `Game` con la serializzazione a ogni mossa (`GameSessionServiceImpl.copy`). Il catalogo va reso serializzabile o ricostruito da una fabbrica |
| Archivio | `BotPlayer.policyName` conosce `LethalAwarePolicy` e `SoughtHitPolicy`, non `DifficilePolicy` | Da estendere al collegamento (`archiveName` esiste già) |
| FFA | Valutazione pensata per il duello; FFA vivo sempre a Normale (D203 (1)) | Resta così, salvo decisione (domanda 4) |

## 2. Verifica sul set vivo: Difficile contro Normale

Non è una scala né una misura di bilanciamento: serve a sapere se il Difficile di B5b regge il gioco di oggi. Classe fuori dal
repository (come la misura di SB-30a), compilata sul classpath dei test, `Draft` dal file del set vivo, `Ruleset.LIVE`,
`SimulationRunner` dei test. I cinque starter in tutte le 25 coppie ordinate, Difficile al posto 1 e al posto 2 a metà, **stile
della scheda del personaggio per entrambi i livelli** (come la partita viva), un thread, JDK Zulu 11.0.29. Due blocchi da 500
semi (31.000.000–31.000.499 e 31.000.500–31.000.999); il primo rieseguito dà lo stesso risultato coppia per coppia.

| Blocco | Difficile | Normale | Patte | % delle decise |
|---|---:|---:|---:|---:|
| A | 227 | 252 | 21 | 47,4 |
| B | 244 | 227 | 29 | 51,8 |
| **Totale** | **471** | **479** | **50** | **49,6** |

| Starter del Difficile | Difficile | Normale | Patte |
|---|---:|---:|---:|
| Spazienzio | 41 | 155 | 4 |
| Mara | 90 | 101 | 9 |
| Celestina | 94 | 88 | 18 |
| Piera | 145 | 48 | 7 |
| Beppe | 101 | 87 | 12 |

Partite brevi: 8,0 turni in media, nessun limite di turni.

**Costo per decisione** (4.001 e 4.008 decisioni per livello nei blocchi A e B, nessun riscaldamento a parte):

| | Mediana | P90 | Massimo |
|---|---:|---:|---:|
| Difficile | 0,80 / 0,82 ms | 1,79 / 1,80 ms | 46,3 / 37,3 ms |
| Normale | 0,07 / 0,07 ms | 0,13 / 0,13 ms | 4,6 / 3,3 ms |

Il massimo del Difficile si avvicina ai 50 ms del limite di B5b (che è sul P90; nella prima corsa del blocco A, 49,0 ms): casi isolati, forse a JVM fredda, non indagati.

**Lettura (ipotesi, non verificate).** Con Spazienzio il Difficile gioca la legata «SVEGLIAMOCI - MA TU NO» (2 HIT, scarta una
carta) **774** volte contro 328 del Normale, e «PAZIENZA: FINITA» (annuncia il colpo grosso) 23 volte contro 184. Con Piera
gioca la legata «Violenta Spruzzata di Seltz» (2 HIT, scarta) 352 volte contro 285. Due cause plausibili nel codice di B5b:

1. **Lo scarto non costa nulla nella valutazione** (§2.6): la mano conta solo come carte pagabili al turno dopo (0,005 l'una),
   mentre 2 HIT valgono 0,02, sopra la soglia dello stile (0,015). Ogni legata che fa danno batte una mossa di preparazione, e
   il giudizio dello stile sullo scarto (`keepValue`) entra solo dentro la soglia.
2. **La ricerca vale il caso peggiore**: «trovata» e «non trovata» sono varianti su cui il Difficile prende il minimo, anche
   quando la propria vista sa che la carta annunciata è nel mazzo (`searchable`). Una carta che annuncia vale quindi come se
   fallisse sempre.

Con Piera i due difetti pesano meno perché Piera vince sul danno immediato e sulla L (gioca «Fino all'Ultima Goccia» 335
volte contro 134). Il Difficile quindi non è più debole per un errore di regole: valuta male la preparazione.

## 3. Piera e «Posto Fisso» (D211 (2))

«Posto Fisso» è una legata di Piera: +5 L e tre quarti dei danni per il turno, scartando un'altra carta. Nei due blocchi, sulle
decisioni di Piera:

| Piera | Normale | Difficile |
|---|---:|---:|
| Decisioni | 1.837 | 1.428 |
| «Posto Fisso» giocato | **659 (35,9%)** | **37 (2,6%)** |
| … senza un colpo regolare legale | 426 | 26 |
| … tenendo «Scompenso da Ultimo Giro» senza la L per pagarlo | 498 | 23 |
| Carte scartate da «Posto Fisso» (prime) | Un Altro e Arrivo 182, Avamposto 156, Afferrare 85, Due Dita in Gola 79, Fasciatura 79 | poche, sparse |
| «Scompenso da Ultimo Giro» giocato | 204 (11,1%) | 168 (11,8%) |

Il Normale mostra l'osservazione del proprietario: senza colpo gioca «Posto Fisso» e scarta carte utili, fra cui la ricerca di
«Alla Goccia». Il +5 L non prepara lo «Scompenso»: a fine turno l'alcol toglie metà della L più uno, quindi 5 L diventano 2.
**Il Difficile non lo mostra**: la previsione su due turni lo scavalca e lo stile spareggia solo dentro la soglia.

**Dove va la correzione.** La causa è la regola dello **stile aggressivo** (il punteggio di una legata difensiva con +L quando
non c'è un colpo, e il valore basso dello scarto), scritta nella scheda del personaggio e usata da tutti i livelli. Correggerla
lì cambia il Normale misurato, che D211 (2) chiede di non toccare. Per i livelli forti non serve una correzione dedicata a
«Posto Fisso»; serve quella generale di B5b2 sul valore dello scarto, che copre anche lo spreco con «Violenta Spruzzata di
Seltz». Proposta: lo stile resta com'è; se il proprietario vuole togliere il difetto anche al Normale, è un blocco sullo stile
con nuova misura del Normale (domanda 2).

## 4. Piano aggiornato (sostituisce §5–§6 del progetto)

Il progetto 0.1 (§5–§6) non è stato toccato: fuori dal perimetro di questa ripresa. Questo è il piano a oggi.

| Fase | Contenuto | Perimetro | Verifiche | Budget |
|---|---|---|---|---:|
| **B5b2** Difficile sul set vivo | Diagnosi delle due ipotesi di §2 con decisioni registrate; valore della mano e dello scarto nella valutazione; ricerca annunciata letta dalla vista (`searchable`) invece del caso peggiore; scenari nuovi (Spazienzio, scarto, ricerca); test sui nomi «regole vive» | `DifficilePolicy` e test; `ViewTable` solo se serve, con fedeltà | Test ordinari, `NoHiddenInformationTest`, fedeltà (`TurnForecastFidelityTest`, `ViewTableFidelityTest`), passo 0 e identità viva (il Normale non cambia, byte per byte), 3–8 mutazioni; verifica come §2, 1.000 partite | ≤ **300 s** |
| **B5c** Maestro sul set vivo | `PublicMemory`, `WorldSampler` sulle liste degli starter vivi (D85 (3)), `MaestroPolicy` con *N* = 100, *H* = 3, numeri comuni, miscela di stili, tempo massimo 800 ms fra un mondo e l'altro, valutazione di B5b2; anti-barare con la memoria (§4 parte 3); costo; partita di prova contro Normale e Difficile | classi nuove del pacchetto `bot`, test | come B5b2, più costo per decisione (D85 (4): mediana < 1 s, tetto 2 s) | ≤ **950 s** |
| **B6** Scala e taratura | Scala Facile–Normale–Difficile–Maestro a pool fermo (Set Base 1.0.4), pesi della valutazione e della miscela, soglia dello stile; obiettivo D85: adiacenti 60–70%, sotto il 55% si rivede il più forte, sopra l'85% manca un gradino; prova umana alla cieca | test e misure | righe delle misure; scala una volta, taratura a 30 semi | ≤ **18.000 s** (D91 A) |
| **V1** Regole | Regolamento 2.4 (R03: Difficile e Maestro offerti; «sta pensando»), Set Base invariato se lo stile non cambia | `docs/game-rules.md`, copie | `check-rules.py`, test | — |
| **V2** Server | `ComLevel.offered`, `ComPolicies.policyFor` con catalogo del set vivo serializzabile o da fabbrica e memoria del Maestro per giocatore; nome in archivio; scelta del Maestro **fuori** dal percorso sincronizzato di `submitMoveToGame` (oggi i computer scelgono lì dentro, sotto il lock del servizio); tempo massimo; `LiveNoHiddenInformationTest` esteso | `server/src/main`, test | test, `TestServerContext`, manifest, identità viva, banco vivo identico | — |
| **V3** Client | quattro livelli nella hub, «sta pensando» per il Maestro (D85 (4)) | `client-web`, `client-debug` | `run.ps1 Test/Build/Size`, jar rifatto, Playwright come SB-30a B3 | — |
| **V4** Partita | partita del proprietario contro Difficile e Maestro, a livello dichiarato | nessuno | — | — |

Ordine proposto: B5b2 → B5c → B6 → V1–V4, come SB-30a (domanda 3). **B5: 459,518 + ≈ 45 (questa ripresa) + 300 + 950 ≈
1.755 s su 1.800.**

**Stima del costo di B6, a oggi.** Nel set vivo una partita dura 8 turni (8 decisioni per posto, contro le 12 stimate nel
progetto). Con il costo della sonda (*N* = 100, *H* = 3: mediana 229 ms sulla bozza) un posto del Maestro costa circa 1,8 s per
partita. Coppie col Maestro (Facile, Normale, Difficile, specchio) a 3.000 partite: ≈ 27.000 s di CPU, ≈ 3.400 s su 8 thread se
la resa è lineare (**non verificata**). Le coppie senza Maestro costano poco (Difficile ≈ 1 ms per decisione). Margine ampio sui
18.000 s; la stima si rifà dopo il costo misurato in B5c, e se sbaglia di più del doppio è STOP.

**Cosa non gira mai insieme** (una sola verifica esclusiva per macchina):

- ogni corsa di B5b2, B5c e B6 con qualsiasi misura di bilanciamento (D85 (8), D91 (2)) e con altre verifiche esclusive;
- gli ingressi dei lotti di SB-32 nell'atlante quando rifanno il jar o lanciano Maven/Playwright (gli altri lavori di SB-32,
  solo prompt e anteprime, non pesano);
- C5-1 del client con V3, e con V2 quando rifà il jar;
- V2 con le corse di B6 (stesso codice del pacchetto `bot`).

## 5. Rischi

1. **Le ipotesi di §2 sono da verificare.** Se lo scarto e la ricerca non spiegano Spazienzio, B5b2 può crescere: STOP con
   nuova proposta invece di allargare.
2. **Il Maestro eredita la valutazione.** Senza B5b2 il Maestro campionerebbe bene mondi valutati male.
3. **Lock del servizio delle partite.** Una decisione del Maestro fino a 800 ms dentro `submitMoveToGame`, metodo
   `synchronized`, ferma tutte le partite del server: V2 deve spostarla fuori.
4. **Pool fermo.** Un cambio del Set Base durante B6 invalida la scala; B6 parte solo a set fermo.
5. **Serializzazione.** Catalogo e memoria del Maestro devono attraversare la copia della partita; con un errore la partita viva
   fallirebbe in modo esplicito, non silenzioso.
6. **Valori vicini al limite di costo** (massimi del Difficile fra 37 e 49 ms): da tenere d'occhio se B5b2 aggiunge termini.

## 6. Domande al proprietario

1. **B5b2 prima del Maestro.** Il Difficile oggi pareggia col Normale (49,6% delle decise) e con Spazienzio perde quasi
   sempre. Approvi una fase di correzione (valore dello scarto e della mano, ricerca letta dalla vista), ≤ 300 s, prima di B5c?
   Consigliato: sì.
2. **«Posto Fisso» del Normale.** Il Difficile non ha il difetto. Lasciamo lo stile e il Normale come misurati (D211 (2)), o
   apriamo un blocco sullo stile aggressivo per tutti i livelli, con nuova misura del Normale? Consigliato: lasciare.
3. **Quando collegare.** Difficile e Maestro insieme dopo B6 (consigliato: il gradino di D85 si giudica solo con la scala),
   oppure il Difficile subito dopo B5b2 e il Maestro dopo B6?
4. **FFA.** I computer della FFA restano a Normale anche dopo il collegamento, Difficile e Maestro solo nel duello? Consigliato:
   sì, la valutazione è pensata per il duello.
5. **Budget.** B5 come in §4 (B5b2 ≤ 300 s, B5c ≤ 950 s, totale ≤ 1.800 s) e B6 ≤ 18.000 s come D91 A, sul Set Base 1.0.4.
   Confermi?

## Stato del documento

Versione 0.1: proposta consegnata il 30 novembre 2026, **approvata** lo stesso giorno ([D220](../../set-base-decisioni.md#decisioni-del-proprietario)) come raccomandato. Nessun codice di `server/src/main` cambiato; passo 1 (`BozzeStoriche`) nel
commit precedente.
