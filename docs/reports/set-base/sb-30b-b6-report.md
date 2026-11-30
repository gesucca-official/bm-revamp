# SB-30b — B6: scala e taratura dei livelli del computer

Blocco del 30 novembre 2026, su [D85](../../set-base-decisioni.md) (1)–(9), D91 (2) e (5), [D220](../../set-base-decisioni.md) (2),
D222 (1)–(2) e D229 (1)–(3); piano nel §4 della [ripresa](../../design/set-base/sb-30b-ripresa.md#4-piano-aggiornato-sostituisce-56-del-progetto).
Passo diretto. **Accettata** il 30 novembre 2026 ([D231](../../set-base-decisioni.md#decisioni-del-proprietario)) con la via (a) della domanda 2: parametri della domanda 1, scala accettata, «Posto Fisso» invariato, celle da rileggere in V4. Pool fermo: Set Base 1.0.4, regolamento 2.3, `Ruleset.LIVE`, i cinque starter vivi, stile della scheda per tutti.

## Esito in breve

- **Scala prima** (codice di HEAD, % delle decise): Facile–Normale 91,2; Normale–Difficile **56,6**; Difficile–Maestro **71,1**;
  Facile–Difficile 93,4; Normale–Maestro 84,2; Facile–Maestro 96,8. Bradley–Terry (Elo, Facile = 0): N 401, D 459, M 645.
- **Le leve dei pesi spostano poco.** 26 configurazioni del Difficile (pesi, banda di parità, tre parametri provvisori) stanno
  tutte fra 55 e 60% sui semi di taratura; il Maestro è insensibile a N (50–100), H (2–3), miscela e pesi (D–M 69,4–71,1%).
- **Scelti:** Difficile con i **pesi della mano a zero** (D222 (1), «anche a zero»): +2,2 punti appaiati su 5.250 partite
  (z = 5,4); Maestro con **N = 50** (H = 3, miscela uguale): stessa forza entro il rumore, metà costo.
- **Scala dopo**: F–N 91,2; **N–D 59,1** [57,3–60,9]; **D–M 68,9** [66,4–71,2]; F–D 93,5; **N–M 82,0** [79,9–83,9]; **F–M
  96,3** [94,9–97,3]. Elo: N 396, D 467, M 624. D–M entra nella fascia; **N–D resta sotto il 60%**; F–N resta sopra l'85% (D203 (5)).
- **Celle sotto il 50%**: Difficile di Beppe e di Celestina contro il Normale di Spazienzio (38–80, 41–70), significative; il
  Difficile di Celestina perde col Normale in media (256–296). Il Maestro contro il Difficile di Piera vince solo 157–135.
- **Costo del Maestro** (N = 50, un thread): mediana **101 ms**, P90 143 ms, massimo 365 ms (B5c: 224 / 331 / 723).
- **«Posto Fisso»**: il Normale di Piera lo gioca nel **36%** delle decisioni (70% senza un colpo regolare legale). La variante di
  prova `pf-decay` (lo sblocco conta il calo dell'alcol a fine turno) lo porta all'**1,3%**, ma il Normale diventa più forte e la
  scala si stringe: N–D **54,5%** (sotto il 55%), N–M **79,1%**.
- Normale e partita viva identici byte per byte; suite verde; contesto Spring col solo R3 noto; sette mutazioni rilevate.
  **Budget B6: 3.718,8 s su 18.000.**

## Stato per tappe

- Base (`c55f245`; durante il blocco un'altra sessione ha committato EC-0 fino a `d770d5b`, nessun file del server, del
  regolamento o del set): passo 0 e identità viva uguali ai riferimenti (`e38405a2…`, `ca131721…`). Lavoro in `%TEMP%/bm-sb30b-b6/`.
- Scala 1: fatta sul codice di HEAD; banco fedele (B5b2 e B5c riprodotti partita per partita).
- Taratura: fatta (sotto); parametri provvisori tolti. Scala 2: fatta. «Posto Fisso»: misurato, variante provata, scala 3 fatta.
- Verifiche: identità nuova uguale, suite verde, mutazioni 7/7, contesto Spring col solo R3 noto. Prova umana: solo protocollo (V4, sotto).

## Banco della scala

`sim/LevelLadder` (strumento, fuori dalla suite) e `sim/Levels`: partita k sul seme `primo + k`, gli starter e i posti come
`MaestroMeasure` (50 partite coprono le 25 coppie ordinate dai due posti), **gli stessi semi per tutte le coppie di livelli**;
livelli costruiti come nella partita viva (D203), Maestro con N fisso e senza tempo massimo (D91 (5)): i risultati non dipendono
dai thread (16). Conta anche «Posto Fisso», le carte giocate e il costo per decisione.

**Fedeltà.** Normale–Difficile sui semi 31.000.000–999 dà 551–411–38 come B5b2; Difficile–Maestro sui semi 41.200.000–249 dà
176–67–7 come B5c: stesse partite, una per una, prima e dopo l'aggiunta dei parametri con i vecchi default
([identita.json](sb-30b-b6/identita.json), `ladderFidelity`).

**Campioni.** Scala: semi 60.000.000…, 3.000 partite per le coppie senza Maestro (120 per cella), 1.500 per N–M e D–M (60 per
cella), 1.000 per F–M (target oltre il 95%). Taratura: 30 semi per cella ordinata, 750 partite (62.000.000…); conferma su
1.500 (63.000.000…) e sui semi della scala.

## Scala prima e dopo

[scale1/summary.json](sb-30b-b6/scale1/summary.json), [scale2/summary.json](sb-30b-b6/scale2/summary.json); partite intere
per coppia nella stessa cartella (esito per seme in `outcomes`).

| Coppia (debole–forte) | Obiettivo D85 | Prima: V–S–P | % decise [95%] | Dopo: V–S–P | % decise [95%] |
|---|---|---:|---:|---:|---:|
| Facile–Normale | 60–70 | 2.697–260–43 | 91,2 [90,1–92,2] | identico | 91,2 |
| Normale–Difficile | 60–70 | 1.629–1.251–120 | **56,6** [54,7–58,4] | 1.698–1.175–127 | **59,1** [57,3–60,9] |
| Difficile–Maestro | 60–70 | 1.020–415–65 | **71,1** [68,7–73,4] | 993–449–58 | **68,9** [66,4–71,2] |
| Facile–Difficile | ≥ 80 | 2.771–197–32 | 93,4 | 2.774–194–32 | 93,5 |
| Normale–Maestro | ≥ 80 | 1.222–230–48 | 84,2 [82,2–86,0] | 1.186–261–53 | 82,0 [79,9–83,9] |
| Facile–Maestro | > 95 | 960–32–8 | 96,8 [95,5–97,7] | 956–37–7 | 96,3 [94,9–97,3] |

V = vince il più forte, S = vince il più debole. Nessuna partita al limite dei turni. Elo Bradley–Terry prima F 0, N 401, D 459,
M 645; dopo F 0, N 396, D 467, M 624 (gradini 396 / 71 / 157).

**Per starter del livello più forte** (V–S–P), prima → dopo:

| Starter | Difficile su Normale | Maestro su Difficile | Maestro su Normale |
|---|---:|---:|---:|
| Spazienzio | 320–262 → 328–254 | 228–62 → 233–62 | 266–29 → 257–41 |
| Mara | 339–248 → 343–242 | 210–77 → 207–81 | 257–38 → 252–45 |
| Celestina | **253–303 → 256–296** | 171–105 → 163–123 | 219–68 → 211–71 |
| Piera | 437–146 → 467–112 | 221–73 → 207–82 | 248–40 → 242–42 |
| Beppe | 280–292 → 304–271 | 190–98 → 183–101 | 232–55 → 224–62 |

**Celle sotto il 50%** (starter del forte contro starter del debole, dopo; n ≈ 120 per N–D, 60 per D–M):

| Coppia | Cella | V–S–P | Lettura |
|---|---|---:|---|
| N–D | Beppe-D contro Spazienzio-N | 38–80–2 (32%) | difetto, significativo |
| N–D | Celestina-D contro Spazienzio-N | 41–70–9 (37%) | difetto, significativo |
| N–D | Spazienzio-D contro Mara-N; Mara-D contro Spazienzio-N; Celestina-D contro Beppe-N e Mara-N | 52–68, 58–61, 48–62, 50–57 | sotto, entro il rumore |
| D–M | Beppe-M contro Piera-D; Celestina-M contro Mara-D e Piera-D | 29–30, 25–31, 25–33 | sotto, entro il rumore |

Nessuna cella sotto il 50% per F–N, F–D, N–M, F–M. Il Maestro contro il Difficile di Piera (come debole): 160–128 → 157–135,
il gradino più stretto della scala per starter.

## Taratura

[taratura.json](sb-30b-b6/taratura.json): ogni configurazione provata con proprietà, semi, esito e starter. Leve: pesi di
`DifficilePolicy.Weights` (salute, veleno, colpi mostrati, gettoni, carte pagabili, mano, banda di parità) e, per il Maestro,
pesi, miscela degli stili dell'avversario, N e H.

**Difficile** (N–D, 750 partite, live 56,0%): banda 0 / 0,005 / 0,03 / 0,06 → 55,0 / 55,2 / 57,4 / 56,9; mano a zero 59,5, mano
doppia 53,8; colpi mostrati, gettoni, carte pagabili, veleno a zero o doppi: 54,5–56,7. Diagnosi delle carte (3.000 partite): il
Difficile gioca molto meno difese e annullamenti (Celestina: Riflessi Aumentati dalla Speed 45 contro 162 del Normale; Beppe:
Secondo Bagagliaio 26 contro 127). Ipotesi provate con tre parametri
provvisori, tolti dopo ([diff dell'epoca](sb-30b-b6/tuning-era-main.diff.txt)): media invece del caso peggiore sulle varianti
d'ordine (`variantMean`), sulle minacce (`threatMean`), banda larga senza minacce mostrate (`tieQuiet`): nessun effetto oltre il
rumore (55,6–60,0, con la mano a zero sempre in testa). **Conferma** della mano a zero: 58,2 contro 57,0 su 1.500 semi nuovi,
59,1 contro 56,6 sui semi della scala; appaiato su 5.250 partite **+2,2 punti di punteggio, errore 0,4**.

**Maestro** (D–M, 750 partite): live 70,5; N 50 / 70 / 20 / 10 / 5 → 69,4 / 69,6 / 68,0 / 64,5 / 63,8; H 2 → 69,9; miscela
2,1,1 → 70,6; pesi con la mano a zero → 71,1. N–M: live 83,3; N 50 / 20 / 10 / 5 → 84,9 / 80,3 / 78,3 / 76,0. **La forza del
Maestro satura sotto N = 50, e anche con N = 5 batte il Difficile al 63,8%.**

**Scelte.** `W_HOLD_DAMAGE` e `W_HOLD_OTHER` a 0 (erano 0,005 e 0,03); `MaestroPolicy.WORLDS` 50 (era 100). Il Maestro usa gli
stessi pesi del Difficile (`Weights.LIVE`), come D222 (4). **Scartate:** tutte le altre righe di `taratura.json`; la miscela resta
uguale (adattarla agli stili dei bot del banco li sovrastimerebbe contro un umano); il filtro del Normale nel Maestro non provato
(D229 (3): solo se le altre leve non bastano, e per il Maestro bastano: D–M è nella fascia).

## «Posto Fisso» (D211 (2), D220 (2))

[scale3-pf/summary.json](sb-30b-b6/scale3-pf/summary.json). «Posto Fisso» dà 5 L; lo stile aggressivo vale come «sblocco» il colpo
più forte che quella L renderebbe pagabile (`unlockedDamage × 1,5`): «Scompenso da Ultimo Giro» (35 HIT, costo 5 L) vale 52,5
punti, ma a fine turno l'alcol toglie metà più uno e la L torna a 2. La variante di prova `PostoFissoVariant` (`pf-decay`, solo
nei test) conta lo sblocco dopo il calo; ogni altro termine dello stile è uguale. Nella scala vale per ogni giocatore di stile
aggressivo (Spazienzio, Piera) a ogni livello, tranne i modelli d'avversario interni al Maestro.

| Piera | Decisioni | «Posto Fisso» | … senza colpo regolare legale | … tenendo lo «Scompenso» |
|---|---:|---:|---:|---:|
| Normale, vivo (F–N, scala 2) | 6.237 | **2.252 (36,1%)** | 1.700 | 1.655 |
| Normale, `pf-decay` (F–N) | 4.396 | **27 (0,6%)** | 19 | 11 |
| Normale contro D / M, vivo → `pf-decay` | | 35,9 / 37,6% → 1,3 / 1,5% | | |
| Difficile, vivo / `pf-decay` | 3.878 / 3.682 | 1,0% / 0,4% | | |
| Maestro, vivo / `pf-decay` (contro D) | 1.893 / 1.794 | 21,3% / 16,9% | | |

Scarti più frequenti: Un Altro e Arrivo, Avamposto Fortificato al Bancone, Fasciatura d'Emergenza, Due Dita in Gola.

**Effetto sulla scala** (stessi semi e parametri della scala 2): F–N 92,0; **N–D 54,5** [52,7–56,3]; D–M 70,2; F–D 93,4; **N–M
79,1** [76,9–81,1]; F–M 96,5. Elo N 420, D 459, M 625. Il Normale di Piera passa da 197–380 a 327–247 contro il Difficile: le
celle Beppe-D e Celestina-D contro Piera-N scendono a 32–87 e 29–80. **Proposta:** la correzione toglie il difetto visto dal
proprietario, ma alza il Normale di circa 24 Elo; da sola porta N–D sotto il 55% (D85: «si rivede il più forte») e N–M sotto l'80%.
Se il proprietario la vuole, va in V1/V2 insieme a un Difficile più forte, e con una nuova misura del Normale (il banco di
bilanciamento usa lo stesso stile, D211 (2)). Non toccati: Normale vivo, `SoughtHitPolicy`, `ComPolicies`, `ComLevel`, regolamento, set.

## Costo del Maestro

[costo.json](sb-30b-b6/costo.json): 25 partite contro il Normale (semi 41.000.000–024, come B5c), un thread, N = 50, H = 3,
nessun tempo massimo; 218 decisioni con almeno due mosse (mediana 10, massimo 14). **Mediana 100,8 ms, P90 143,2 ms, massimo
364,7 ms**; D85 (4) rispettato con più margine (B5c, N = 100: 224 / 331 / 723 ms). Normale 0,06 / 0,12 / 2,3 ms.

## Cosa cambia nel codice

`DifficilePolicy`: i pesi della valutazione e la banda di parità diventano un insieme dichiarato, `Weights` (`LIVE` = le
costanti), con un costruttore che li riceve; `W_HOLD_DAMAGE` e `W_HOLD_OTHER` a 0. Il termine della mano resta (pesi tarabili).
`MaestroPolicy`: `WORLDS` 50; un costruttore per le misure con pesi e miscela (`MIX` = 1,1,1, la rotazione di prima); il
costruttore della partita e quello col tempo massimo non cambiano firma. `WorldSampler` e `PublicMemory` non cambiano. Nessuna
classe usata dalla partita viva cambia (`ComPolicies` offre solo Facile e Normale).

Test: `B6ParametersTest` (3: costanti scelte, banda dai pesi, pesi e miscela del Maestro, miscela vuota rifiutata), `sim/LevelsTest`
(2: lettura dei pesi, la miscela cambia i valori su posizioni vive); strumenti `sim/LevelLadder`, `sim/Levels`,
`bot/PostoFissoVariant` (solo test).

**Attesi cambiati** (tutti per i pesi della mano a zero, voluto):

| Test | Prima | Ora |
|---|---|---|
| `DifficilePolicyTest.spazienzioPreparesTheBigHitInsteadOfTheBound` | valori 0,39 / 0,215 / 0,045 coi pesi vivi | gli stessi coi pesi di B5b2 (`B5B2`, dichiarati nel test); coi pesi vivi stessa scelta, Glare 0,36 |
| `DifficilePolicyTest.aDiscardThatThrowsAwayAUsefulCard` | il Difficile tiene lo Strike (scarta Stone) | lo stesso coi pesi di B5b2; coi pesi vivi la differenza è −0,005 (entro la parità) e scarta lo Strike, come il Normale |

## Mutazioni

Sette, sulla logica nuova; mutante compilato con `javac` dopo aver ricompilato gli originali, poi `surefire:test` di
`DifficilePolicyTest`, `MaestroPolicyTest`, `B6ParametersTest`, `LevelsTest`; originali ricompilati e verdi
([mutazioni.json](sb-30b-b6/mutazioni.json), [mutate.py](sb-30b-b6/mutate.py)): la mano ignora i pesi; la scelta usa la
costante `TIE`; la ricerca valuta coi pesi vivi; il Maestro ignora i pesi; la miscela ignora i conteggi; la miscela vuota è
accettata; `Weights` tiene la costante `TIE`. **Tutte rilevate.**

## Identità e verifiche

| Verifica | Esito |
|---|---|
| Passo 0 (bozza storica 1.5, braccio B, 8.640 partite), base e codice nuovo | **identico per impronta**: `draft.json` `e38405a2…`, `matrix.json` `dc388578…`, `observations.json` `0d6b9e4e…`, `deck-observations.json` `95ec1457…` |
| Banco vivo (`ChargeMeasureTest#liveBenchOnTheSameHistoricalDraft`, 480.000 partite), base e nuovo | **identici byte per byte**: `final-live.json` `ca131721…`, `final-live.md` `16d3bde4…` |
| Facile–Normale nella scala, prima e dopo | identico partita per partita (2.697–260–43) |
| `NoHiddenInformationTest`, `LiveNoHiddenInformationTest`, `TurnForecastFidelityTest`, `ViewTableFidelityTest`, `DifficilePolicyTest` (13), `MaestroPolicyTest` (5), `MaestroSourceTest` (2), `MaestroLiveTest` (3) | verdi nella suite ordinaria |
| `./scripts/build.ps1 -Task Test -Offline` | verde: 1.548 test server, 0 falliti, 23 saltati; client di debug 54/54 |
| `./scripts/build.ps1 -Task TestServerContext -Offline` | 1.757 test, **1 fallito**, 23 saltati: `QuickDuelCliTest.aBaseAndAnAdvancedHumanPlayTheirOwnStarters`, «Event timeout» della CLI: **noto, voce R3** del [registro](../rossi-noti.md), non rieseguito. B6 non cambia nulla che il server esegua nella partita viva |
| `git diff --check`, `check-rules.py`, `check-links.py` | pulito; verde (regolamento 2.3, Set Base 1.0.4); 526 file, 22 link rotti, i preesistenti |

Impronte in [identita.json](sb-30b-b6/identita.json). Prima di ogni corsa nessun processo Java né Python (lo script lo rifiuta);
nessuna misura di bilanciamento, ingresso di SB-32 o verifica del client in contemporanea.

## Budget

Tetto e stima dichiarati prima di ogni corsa ([budget.json](sb-30b-b6/budget.json), 85 corse con le compilazioni).

| Voce | Secondi |
|---|---:|
| Compilazioni del banco e dei parametri (7) | 82,2 |
| Fedeltà e identità dei default (5 corse, una partita a vuoto per un argomento sbagliato) | 133,6 |
| Scala 1 | 1.040,5 |
| Taratura del Difficile (39 corse) e diagnosi delle carte | 167,6 |
| Taratura del Maestro (14 corse) | 1.291,5 |
| Scala 2 | 505,1 |
| Costo, un thread | 22,7 |
| Scala 3, `pf-decay` | 475,5 |
| **Totale B6** | **3.718,8 su 18.000** |

Stima di B5c per le coppie col Maestro: 0,41 s a partita su 8 thread; qui 0,26 s su 16 thread (N = 100): entro il doppio.
Alcune stime delle corse brevi erano più del doppio del tempo vero (avvio della JVM): mai uno sforamento. Fuori budget:
identità base 74,4 s e nuova 100,3 s; test dei bot e test nuovi 84,6 s (quattro corse); mutazioni 61,0 s; suite 169,2 s; contesto Spring 617 s.

## V4: prova umana alla cieca (protocollo, non eseguita)

Dopo V1–V3, nel client: (1) il proprietario, e se c'è una persona fuori dal progetto (Q12), gioca 5 partite per livello in ordine
casuale, con lo stesso starter, senza sapere il livello (un'opzione di prova lo nasconde e lo registra nell'archivio); (2) per ogni
partita annota esito e una parola fra «stupido / giusto / duro / ingiusto / noioso»; (3) alla fine indovina il livello di ciascuna:
due livelli non distinti vuol dire che la scala non regge per una persona; (4) per ogni mossa che sembra «sapere» la mano coperta,
si legge nell'archivio su quale dato pubblico ha deciso (livello e riepilogo della decisione per Difficile e Maestro, §4.2);
(5) si confrontano le vittorie con gli ordini di grandezza del §4.2 (Facile 85–95%, Normale 65–75%, Difficile 45–60%, Maestro
25–45%), come giudizio e non come soglia. Venti partite, circa due ore.

## Limiti dichiarati e scelte prese

- Scala solo fra bot con lo stile della scheda; celle a 60 partite (D–M, N–M) con errore di circa 6 punti. `pf-decay` non cambia
  i modelli d'avversario interni al Maestro. N = 50 scelto sulla taratura e visto nella scala 2, senza un confronto 50/100 sui suoi semi.
- **Scelte:** taratura a 30 semi **per cella ordinata** (750 partite; 30 partite in tutto darebbero 9 punti d'errore), con
  conferma su semi nuovi e prova appaiata; tre parametri provvisori per le ipotesi della diagnosi, tolti perché senza effetto
  (diff fra le evidenze); pesi condivisi fra Difficile e Maestro (la mano a zero non cambia il Maestro: 71,1 contro 70,5);
  scenari di B5b2 tenuti coi pesi di B5b2 dichiarati nel test; 16 thread invece di 8 (stessi risultati, meno tempo); lo STOP
  sulle stime letto come sforamento oltre il doppio, le corse più brevi del previsto solo annotate.

## Domande

1. **Parametri finali**: Difficile con la mano a zero e Maestro con N = 50 (H = 3, miscela uguale)? In alternativa si torna ai
   valori di B5b2/B5c (N–D 56,6%, D–M 71,1%).
2. **Il Difficile non arriva al 60–70% con le leve di B6.** La causa vista è di progetto: il caso peggiore sulle sole minacce
   mostrate non modella i colpi non visti, e il Difficile scarta difese e annullamenti (Celestina, Beppe). Le vie: (a) accettare il
   59% e andare a V1; (b) un blocco sul Difficile che modelli un colpo atteso non visto, come fanno gli stili; (c) rivedere D91 (1):
   un Difficile a campionamento leggero (Maestro con N = 5–10, 10–25 ms) batte il Normale ben oltre (N–M al 76% con N = 5),
   ma toglierebbe la distinzione «il campionamento distingue il Maestro» e chiederebbe un altro gradino fra N e D.
3. **«Posto Fisso»**: la correzione `pf-decay` (lo sblocco conta il calo dell'alcol) va in V1/V2? Da sola porta N–D al 54,5% e
   N–M al 79,1%, e cambia il Normale del banco di bilanciamento (nuova misura).
4. **La scala basta per V1–V4?** D–M, F–D, N–M, F–M nella fascia; N–D sotto (59,1%); F–N 91% come accettato in D203 (5).
5. **Celle**: Beppe-D e Celestina-D contro Spazienzio-N (32% e 37%) e il Difficile di Celestina sotto il Normale in media
   (D222 (2)) si leggono come difetto da correggere prima di V1, o si accettano finché c'è la via 2 (b)?
