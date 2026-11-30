# SB-30b — B5b2: il Difficile corretto sul set vivo

Blocco del 30 novembre 2026, su [D220](../../set-base-decisioni.md) (1) e (5); piano nel §4 della
[ripresa](../../design/set-base/sb-30b-ripresa.md#4-piano-aggiornato-sostituisce-56-del-progetto). Passo diretto. **Accettata** il 30 novembre 2026 ([D222](../../set-base-decisioni.md#decisioni-del-proprietario)): domande 1–4 come raccomandato dalla regia.

## Esito in breve

- **Diagnosi.** L'ipotesi 2 (ricerca al caso peggiore) è **confermata** e spiega Spazienzio; l'ipotesi 1 (scarto gratuito) è
  **confutata come causa**: da sola non sposta né Spazienzio né i conteggi.
- **Correzione** in `DifficilePolicy` (solo lì): la ricerca annunciata che la propria vista sa nel mazzo vale «trovata»; la mano
  nota a fine orizzonte ha un valore, quindi lo scarto costa. Ramo e test «regole vive» rinominati per le regole 1.13 archiviate.
- **Verifica sul set vivo** (1.000 partite, stessi semi della ripresa): Difficile–Normale **551–411**, 38 patte, **57,3%** delle
  decise (era 471–479, 49,6%); Spazienzio **119–76** (era 41–155). Sotto il 60–70% di D85: la taratura è di B6.
- **Normale e partita viva identici byte per byte**: passo 0 per impronta e banco vivo da 480.000 partite, base e codice nuovo.
- Tre scenari nuovi, sette mutazioni tutte rilevate; anti-barare invariato e verde.
- **Budget B5b2: 152,547 s su 300.** B5: 657,065 s su 1.800, restano 1.142,935 s.

## Stato per tappe

- Base (`a246b69`): passo 0 e identità viva registrati prima di ogni modifica, uguali ai riferimenti (`e38405a2…`, `ca131721…`).
- Diagnosi: fatta, sotto. Modifica: fatta, scenari e mutazioni verdi. Verifica: fatta; `TestServerContext` con il solo rosso
  noto R3.

## Diagnosi

**Come.** Banco `Sb30bB5b2` fuori dal repository, come `Sb30bRipresa`: classpath dei test letto da surefire, `Draft` da
`sets/base.json`, `Ruleset.LIVE`, 25 coppie ordinate, Difficile al posto 1 per `k/25` pari, stile della scheda per entrambi i
livelli, un thread, semi 31.000.000–31.000.999. Accanto, `DifficileVariant`: il `DifficilePolicy` di B5b con due interruttori,
**S** (ricerca letta dalla vista: solo «trovata» quando `searchable` contiene una carta annunciata) e **H** (mano a fine
orizzonte: mezzo punto di salute per punto di danno nominale di un colpo, 3 punti per una carta senza danno). Sorgenti fra le
evidenze ([Sb30bB5b2](sb-30b-b5b2/Sb30bB5b2.java.txt), [DifficileVariant](sb-30b-b5b2/DifficileVariant.java.txt)); numeri in
[diagnosi.json](sb-30b-b5b2/diagnosi.json).

**Fedeltà del banco.** Con la politica di HEAD il blocco A dà 227–252–21, e la variante a interruttori spenti dà 471–479–50
sui 1.000 semi, starter per starter e carta per carta (774, 23, 352): la ripresa è riprodotta esattamente.

**Decisione per decisione** (Spazienzio Difficile, semi del blocco A, 835 decisioni; mossa prima per valore, prima dello stile):

| | Legata 2 HIT in testa | Cambia con S | Cambia con H | Cambia con S+H |
|---|---:|---:|---:|---:|
| Tutte le decisioni | 525 | 199 | 87 | 268 |
| Con «PAZIENZA: FINITA» giocabile | 163 | **146** diventano «PAZIENZA: FINITA» | 0 | 145 |

**Partite intere** (1.000 semi):

| Variante | Totale | % decise | Spazienzio | SVEGLIAMOCI (D) | PAZIENZA (D) | Seltz (D) |
|---|---:|---:|---:|---:|---:|---:|
| B5b (spenti) | 471–479–50 | 49,6 | 41–155 | 774 | 23 | 352 |
| S | 576–391–33 | 59,6 | 122–74 | 247 | 157 | 132 |
| H | 475–476–49 | 49,9 | 47–149 | 708 | 28 | 344 |
| S+H (consegnata) | 551–411–38 | 57,3 | 119–76 | 241 | 155 | 117 |

**Lettura.**

1. **Ricerca al caso peggiore: confermata.** «PAZIENZA: FINITA» annuncia due colpi che la vista di Spazienzio sa nel mazzo; al
   caso peggiore valeva +5 V e una pesca, mai il colpo da 35 del turno dopo. Letta dalla vista, passa da 23 a 157 giocate (il
   Normale nella ripresa: 184) e la legata da 774 a 247 (Normale 328); Spazienzio da 41–155 a 122–74. Spiega anche la Seltz di
   Piera (352 → 132): le sue due ricerche a due nomi («Un Altro e Arrivo», «Un Altro... Grappino...») passano da 0 giocate a
   129 e 70 nella versione consegnata (col Normale, nella corsa di B5b, 0 e 0).
2. **Scarto gratuito: confutata come causa.** Con H soltanto Spazienzio resta 47–149 e la legata 708. Il motivo: una mossa
   regolare e una legata tolgono entrambe una carta nota dalla mano (la giocata o lo scarto) e ne pescano una ignota; lo scarto
   costava poco, ma anche la preparazione costava la carta giocata, e la preparazione perdeva perché la ricerca valeva «non
   trovata». H resta per D220 (1) e per gli scarti di carte utili (scenario sotto); in partite intere non cambia il risultato in
   modo misurabile (S+H 57,3% contro S 59,6%: circa 1,5 errori standard su 962 decise).

Nessun STOP: un'ipotesi spiega Spazienzio e i conteggi.

## Cosa cambia

Solo `server/src/main/java/com/gsc/bm/model/game/bot/DifficilePolicy.java` e il suo test. `ViewTable` non cambia.

- **Ricerca dalla vista.** `variants` gioca soltanto «trovata» per il posto la cui mossa annuncia una carta che la propria vista
  sa nel mazzo (`announcedInDeck`, da `BotView.Self.searchable`, SB-16i, D97); altrimenti «trovata o no» come prima. Solo il
  lato del bot porta `searchable`: la ricerca dell'avversario resta al caso peggiore.
- **Mano nella valutazione.** `evaluate` somma `held(self)`: `W_HOLD_DAMAGE` = 0,005 per punto di danno nominale di un colpo
  (`StyleSupport.damageOf`, testo pubblico) e `W_HOLD_OTHER` = 0,03 per una carta senza danno; legate, basic e last resort non
  contano (non lasciano la mano). Le carte pescate nell'orizzonte sono ignote e non contano, uguali per ogni mossa. Pesi
  dichiarati come costanti; la taratura è di B6.
- **Regole 1.13.** Il ramo che passa la mano allo stile si chiama `archivedRules` e il test `archivedRulesPassTheHand`
  (era `liveRulesPassTheHand`): vale per `Ruleset.LEGACY`, le partite archiviate. Comportamento invariato.

Ogni ingresso resta pubblico: la mano propria, la lista propria del mazzo senza ordine (`searchable`), il testo delle carte.

**Attesi cambiati: nessuno.** Gli scenari di B5b passano con gli stessi attesi: nei loro colpi costruiti il danno nominale
del catalogo è vuoto, quindi ogni carta tenuta vale 0,03 in tutte le linee e le differenze non cambiano.

## Scenari nuovi (`DifficilePolicyTest`)

| Test | Cosa prova |
|---|---|
| `spazienzioPreparesTheBigHitInsteadOfTheBound` | Apertura di Spazienzio in breve (legata 2 HIT, ricerca a due nomi, carta +10 V, nessuna V). Lo stile preferisce la legata e il Normale la gioca; il Difficile riceve solo la ricerca, che cerca il colpo da 35. Valori esatti: ricerca 0,39, legata scartando la carta +10 V 0,215, legata scartando la ricerca 0,045 |
| `aSearchTheViewKnowsWillSucceed` | Stessa posizione con e senza le carte annunciate nella vista: con la vista vale la linea trovata, senza vale la linea mancata, sotto la legata, e il Difficile gioca la legata anche se lo stile preferisce la ricerca |
| `aDiscardThatThrowsAwayAUsefulCard` | Legata con tre scarti possibili (colpo da 20 non pagabile nell'orizzonte, carta +10 V, colpo da 5). Lo stile e il Normale buttano il colpo da 20; il Difficile non lo offre mai allo stile. Differenza fra tenere il colpo e tenere la carta +10 V: 20 × 0,005 − 0,03 − 0,005 |

## Mutazioni

Mutante compilato con `javac` in `target/classes` da una copia, `mvn surefire:test -Dtest=DifficilePolicyTest`; sorgente mai
sostituito, originale ricompilato nel `finally` e verde. Tutte rilevate da asserzioni ([mutazioni.json](sb-30b-b5b2/mutazioni.json),
[mutate.py](sb-30b-b5b2/mutate.py)).

| Mutazione | Test che cadono |
|---|---|
| M1 la vista non sa mai la ricerca | i due scenari di ricerca |
| M2 ricerca saputa ma sempre mancata | i due scenari di ricerca |
| M3 ricerca saputa ma ancora trovata o no | i due scenari di ricerca |
| M4 mano non valutata | scarto, Spazienzio |
| M5 pesi della mano scambiati (colpo e carta senza danno) | scarto, Spazienzio |
| M6 legate contate nella mano | Spazienzio (valori esatti) |
| M7 ramo delle regole 1.13 invertito | nove scenari |

## Verifica sul set vivo

Come la ripresa: 1.000 partite, semi 31.000.000–31.000.999, 25 coppie ordinate, Difficile contro Normale, stile della scheda,
un thread, JDK Zulu 11.0.29. Partite di 6,6 turni in media, nessun limite di turni. [verifica-viva.json](sb-30b-b5b2/verifica-viva.json).

| Starter del Difficile | Ripresa (D–N–patte) | B5b2 |
|---|---:|---:|
| Spazienzio | 41–155–4 | **119–76–5** |
| Mara | 90–101–9 | 105–93–2 |
| Celestina | 94–88–18 | 84–103–13 |
| Piera | 145–48–7 | 145–46–9 |
| Beppe | 101–87–12 | 98–93–9 |
| **Totale** | 471–479–50 (49,6%) | **551–411–38 (57,3%)** |

**D85** chiede 60–70% delle decise fra livelli adiacenti: il Difficile arriva al **57,3%** (errore standard circa 1,6 punti),
sotto la fascia ma sopra il 55% sotto cui D85 fa rivedere il più forte. Celestina col Difficile scende sotto il Normale
(84–103): da guardare in B6.

**Conteggi** (giocate del Difficile / del Normale con quel personaggio, 1.000 partite):

| Carta | Ripresa | B5b2 |
|---|---:|---:|
| SVEGLIAMOCI - MA TU NO (legata di Spazienzio) | 774 / 328 | 241 / 210 |
| PAZIENZA: FINITA | 23 / 184 | 155 / 150 |
| Violenta Spruzzata di Seltz (legata di Piera) | 352 / 285 | 117 / 231 |
| Posto Fisso, Piera | 37 / — (Normale 36% delle decisioni) | 18 su 1.337 decisioni (1,3%) / 482 su 1.513 (31,9%) |

I conteggi del Normale cambiano perché cambiano le partite, non il Normale (identità sotto).

**Costo per decisione** (6.562 decisioni per livello):

| | Mediana | P90 | Massimo |
|---|---:|---:|---:|
| Difficile | 0,77 ms | **1,72 ms** (limite 50) | 54,1 ms |
| Normale | 0,08 ms | 0,14 ms | 7,1 ms |

Il massimo del Difficile supera i 50 ms in questa corsa (ripresa: 46,3, 37,3 e 49,0 ms); il limite di B5b è sul P90. Casi isolati
non indagati (rischio 6 della ripresa).

## Identità e verifiche

| Verifica | Esito |
|---|---|
| Passo 0 (bozza storica 1.5, braccio B, 8.640 partite), base e codice nuovo | **identico per impronta**, uguale al riferimento: `draft.json` `e38405a279a26f2b…`, `matrix.json` `dc388578…`, `matrix.md` `8a7c04d5…`, `observations.json` `0d6b9e4e…`, `deck-observations.json` `95ec1457…`, `sb16i-observations.json` `c43a9500…` |
| Identità viva (`ChargeMeasureTest#liveBenchOnTheSameHistoricalDraft`, 480.000 partite, cartella `bm-sb16g2b2-live`), base e codice nuovo | **identici byte per byte**: `final-live.json` `ca131721c9bd6549…`, `final-live.md` `16d3bde4c385cc3a…` |
| `DifficilePolicyTest` (13), `NoHiddenInformationTest` (60 posizioni), `LiveNoHiddenInformationTest` | verdi; la prova anti-barare non è stata toccata |
| `TurnForecastFidelityTest`, `ViewTableFidelityTest` | verdi nella suite ordinaria: tutti i turni confrontati coincidono (nessuno dei due modelli cambia) |
| `./scripts/build.ps1 -Task Test -Offline` | verde: 1.532 test server, 0 falliti, 23 saltati; client di debug 54/54 |
| `./scripts/build.ps1 -Task TestServerContext -Offline`, verifica separata | 1.741 test, **1 fallito**, 23 saltati: `QuickDuelCliTest.aBaseAndAnAdvancedHumanPlayTheirOwnStarters`, «Event timeout» della CLI. **Noto, voce R3** del [registro](../rossi-noti.md): stesso test e stessa firma; il Difficile non è collegato alla partita viva. Non rieseguito, come vuole il contratto |
| `git diff --check`, `check-rules.py`, `check-links.py` | pulito; verde; 516 file, 22 link rotti, i preesistenti |

Impronte in [identita.json](sb-30b-b5b2/identita.json). Nessun processo Java prima di ogni corsa; nessuna misura di
bilanciamento, ingresso di SB-32 nell'atlante o verifica del client in contemporanea. Un solo rosso, noto (R3); nessun
rosso nuovo.

## Budget

Orologio delle corse della diagnosi e della logica nuova, compilazione compresa, tetto dichiarato prima di ciascuna
([budget.json](sb-30b-b5b2/budget.json)). Stima iniziale circa 225 s: non sbagliata di oltre il doppio.

| Corsa | Tetto | Secondi |
|---|---:|---:|
| Diagnosi 1: compilazione, riproduzione del blocco A, decisioni di Spazienzio | 40 | 12,001 |
| Diagnosi 2: cinque varianti, Spazienzio | 40 | 13,442 |
| Diagnosi 3: quattro varianti, tutti gli starter (con un primo tentativo a filtro vuoto e una ricompilazione) | 40 | 39,195 |
| Scenari e anti-barare, tre corse | 120 | 48,510 |
| Sette mutazioni, ripristino compreso | 150 | 30,876 |
| Verifica, 1.000 partite | 60 | 8,523 |
| **Totale B5b2** | **300** | **152,547** |

**B5: 504,518 + 152,547 = 657,065 s su 1.800**; restano 1.142,935 s (B5c ≤ 950 s, D220 (5)). Fuori budget, verifiche
obbligatorie: identità base 100,1 s e nuova 94,9 s; test ordinari 170,7 s; contesto Spring 646 s (10:46 min).

Log, uscite intere e mutanti in `%TEMP%/bm-sb30b-b5b2/`.

## Limiti dichiarati

- `searchable` esiste solo per le carte che annunciano **due** nomi (SB-16i): una ricerca a un nome resta al caso peggiore.
- Dentro l'orizzonte la vista del mazzo è quella della radice: se il turno 1 trova l'unica copia, il turno 2 la crede ancora
  nel mazzo. Caso raro (due ricerche della stessa carta in due turni).
- La ricerca dell'avversario resta «trovata o no»: la sua lista del mazzo non è pubblica.
- FFA non verificata (resta a Normale, D220 (4)).

## Scelte prese

- Pesi della mano dalla sola informazione pubblica (danno nominale stampato), non il `keep` dello stile: lo stile aggressivo di
  Spazienzio dà 0 a ogni carta senza danno, cioè proprio alla preparazione, e la sua scala (un colpo da 15 vale 30–45) non è
  quella della valutazione.
- H tenuto nonostante l'effetto non misurabile in partite intere: D220 (1) lo chiede e lo scenario dello scarto lo mostra.

## Cosa giudica il proprietario

Se il Difficile corretto (57,3%, Spazienzio 119–76) basta per passare al Maestro, sapendo che la fascia di D85 si cerca in B6.

## Domande

1. **Valore della mano.** Tenerlo ai pesi dichiarati (0,5 punti per punto di danno, 3 per carta senza danno), o portarlo a
   zero fino a B6, visto che in partite intere non migliora il risultato (S+H 57,3%, S solo 59,6%, differenza nel rumore)?
2. **Celestina** col Difficile perde contro il Normale (84–103): guardarla in B6 con la taratura, o prima di B5c?
3. **Massimo di costo** a 54 ms in un caso isolato (P90 1,7 ms): va bene finché il limite resta sul P90?
4. **Prossimo:** B5c (Maestro, ≤ 950 s) con questa valutazione?
