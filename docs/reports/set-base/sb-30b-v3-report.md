# SB-30b V3 — Il client per Difficile e Maestro

**Esito: consegnata il 1 dicembre 2026; accettata lo stesso giorno ([D235](../../set-base-decisioni.md#decisioni-del-proprietario)), domande 1–6 come raccomandato dalla regia.** Nell'hub di `client-web` il gruppo «Computer» offre Facile, Normale, Difficile e
Maestro (Normale all'inizio, D203 (2)) e manda il nome esatto nell'header `level`, ripetuto da «Nuova partita». Al tavolo, dopo il
proprio invio contro un Maestro, la riga di stato dice «Mossa ricevuta · Il computer sta pensando» con tre puntini lenti, fino
all'aggiornamento del turno. Il server mette il livello di ogni computer nella vista (campo additivo `level`), così lo sa anche un
client che rientra da un altro dispositivo (D234 (5)). `client-debug` offre i quattro livelli. Otto mutazioni rilevate su otto.
Verifiche verdi salvo R3 noto nel contesto completo e due rossi del giro Playwright parallelo, diagnosticati sotto (domanda 5). **Trovato:** da solo il Maestro decide in 150–250 ms dall'apertura del
turno, prima di qualunque invio umano, quindi in una partita normale l'indicatore **quasi non compare** (domanda 2).

Base `dbdbaad`; commit del codice `647394d` (server) e `49fbcdc` (client). Quattro PDF non tracciati in `output/pdf/` appartengono ad altre lavorazioni e non entrano nei commit.

**Correzione dopo l'accettazione** (1 dicembre 2026, regia, segnalata dal proprietario all'inizio di V4): sul PC i quattro
pulsanti del gruppo «Computer» stavano su una riga nella colonna dell'hub larga 345 px, si restringevano e tagliavano le parole
(«Facile», «Normale», «Difficile»); la sonda non lo vedeva perché non controllava il testo dei pulsanti. Ora il gruppo è una griglia
due per due accanto a «Computer:» a ogni misura, e `sb30b-hub.mjs` controlla che nessun pulsante tagli la parola o esca dal gruppo
(il controllo, provato nel browser, segnala i quattro pulsanti col vecchio stile a 1366×768). Le catture dell'hub a 1366×768 qui sotto
sono rifatte con la griglia; le altre mostrano la riga di prima. Provato nel browser a 1024×768, 1366×768, 1920×1080, 844×390 e 375×812; web `Test` 424/424, `Build`, `Size`
verdi; `sb30b-hub.mjs` rieseguita dopo V4 a 1366×768: verde, col controllo nuovo ([D237](../../set-base-decisioni.md#decisioni-del-proprietario)).

## Stato per tappe

- **Diagnosi:** «sta pensando» si ricava dalla vista (`pendingMove`, turno fermo) più il livello dell'avversario; il livello dopo un
  rientro mancava (V2, domanda 5, D234 (5)): unico cambiamento del server.
- **Modifica:** server (campo e test), client web (livelli, indicatore, test), debug (selettore), sonda nuova, `sb30a-hub` adeguata.
- **Verifica:** test, build, size, sonde a tre misure, Playwright di B3 con `verify-public`, server e contesto, banco vivo, link.

## Cosa cambia

**Server (solo la vista).** `ClientOpponentView` ha `level` (`FACILE`, `NORMALE`, `DIFFICILE`, `MAESTRO`), preso dal `BotPlayer`
che lo ha fissato all'avvio; `@JsonInclude(NON_NULL)`: il campo manca per gli umani, nella propria vista e per un computer senza
livello (playground, profilo `bozza`, `ComPlayer` casuale). Nessun altro comportamento cambia. `docs/api.md`: paragrafo del
livello e riga di `ClientOpponentView`. Il commento di `BotPlayer.level()` («views never carry it») resta: `BotPlayer` è fuori
dal perimetro; ora il campo passa dalla vista avversaria, non dal bean.

**Client web.**

- `ComLevel` coi quattro valori in `contracts.ts` (anche `Player.level?`), `LEVELS` coi quattro nomi in `session.ts`; il gruppo
  dell'hub non cambia altrimenti: stesso stile, ruoli, frecce, un solo ingresso Tab, testid `level-DIFFICILE` e `level-MAESTRO`.
  Nessun livello in 1v1, FFA o nell'aggiunta di un computer alla FFA (invariato).
- Riga di aiuto, una sola: «Facile: casuale. Normale: segue il personaggio. Difficile: prevede due turni. Maestro: immagina le
  carte nascoste.» Ogni frase viene da R03 2.4 (proposta al punto «Da giudicare»).
- `src/thinking.ts`, nuovo: `maestroThinking(view, me, phase)` vale vero solo con fase `pending` (quindi `pendingMove` e turno
  fermo), partita non finita, io in gioco e un avversario vivo, non ritirato, con `level === 'MAESTRO'`. `ThinkingDelay` lo mostra
  dopo `THINKING_DELAY` = 300 ms e lo toglie subito quando finisce.
- `table.tsx`: con l'indicatore la riga di stato in basso a sinistra (`role="status"`, `aria-live="polite"`, la stessa di «Mossa
  ricevuta · In attesa») diventa «Mossa ricevuta · Il computer sta pensando» con tre puntini che pulsano piano (fermi con
  `prefers-reduced-motion`), `data-testid="thinking"`. Nessuna etichetta del livello al tavolo (D203 (6)).

**Perché solo il Maestro, e dopo 300 ms.** R03 2.4: Facile, Normale e Difficile scelgono senza attesa, nella stessa chiamata
dell'invio umano; il loro `pending` esiste solo aspettando un umano (1v1, FFA), dove «il computer sta pensando» sarebbe falso. Il
Maestro pensa dall'apertura del turno (D234 (2)): se ha già presentato, l'invio risolve il turno subito; se manca poco, la vista
`pending` dura qualche decina di millisecondi. Il ritardo evita quel lampo; sotto carico (P50 453 ms con 16 partite, V2) il pensiero
supera il ritardo e l'indicatore compare.

**client-debug.** Il selettore condiviso offre `DIFFICILE` e `MAESTRO` dopo `None (Facile)` (sempre primo, header omesso),
`FACILE`, `NORMALE`. La sezione dell'hub nel README di `client-web` (che descrive anche il debug) è aggiornata; il README di
`client-debug` non parla del livello.

## Test nuovi

| Test | Cosa prova |
|---|---|
| `Sb30bViewLevelTest` (3) | Ognuno dei quattro livelli nella vista avversaria col nome esatto, solo quel campo in più; nessun campo per umano, computer senza livello e `ComPlayer` casuale, né nella propria vista; FFA con due Normale vista da due umani. |
| `ComLevelContextTest` (4, estesi) | Server vero: per ogni header della quick e dell'open il livello nella vista dell'umano, assente nella sua; FFA a `NORMALE` nella vista. |
| Web `thinking.test.ts` (8) | Maestro: indicatore dopo l'invio accettato, non durante `sending`, non tolto da una vista dello stesso turno, tolto dal turno nuovo; mai per Facile, Normale, Difficile e umano; non prima dell'invio, a partita finita, contro un Maestro morto o ritirato, né da fuori; dopo un rientro (vista nuova col livello); ritardo, un solo timer, sparisce subito, nessun lampo se l'aggiornamento arriva entro il ritardo. |
| Web `session.test.ts` | I quattro livelli nei due duelli, header esatto, ripetuti da «Nuova partita» (8 casi, erano 4). |
| Debug `a-websocket.spec.ts` | Tabella degli header con None/FACILE/NORMALE/DIFFICILE/MAESTRO nei quattro ingressi (20 casi, erano 12). |
| `sb30b-hub.mjs` (nuovo) | Sotto. |

## Attesi cambiati (deliberati, D233 e D234)

1. `session.test.ts`, test SB-30a dei duelli: la lista dei livelli passa da `FACILE, NORMALE` ai quattro (aggiunta di casi).
2. `session.test.ts`, «unsupported levels are ignored»: `DIFFICILE` e `MAESTRO` non sono più valori rifiutati (D234: sono
   livelli); al loro posto `difficile`, `Maestro`, ` MAESTRO`, `ESPERTO`. Stesse asserzioni.
3. `a-websocket.spec.ts`: tabella degli header estesa a cinque colonne; le tre di prima identiche.
4. `ComLevelContextTest`: `assertComputerAt` riceve l'umano e controlla anche la vista (asserzioni aggiunte, nessuna tolta).
5. `sb30a-hub.mjs`: il gruppo ha quattro radio. Elenco dei radio, `aria-checked`/`tabIndex` calcolati sui quattro, riga di aiuto
   nuova; frecce: da Facile ← va a Maestro (avvolge), End va a Maestro, da Normale → va a Difficile. I due header reali
   (`NORMALE`, `FACILE`) e il resto invariati.

Nessuna asserzione, soglia, timeout o `BASE_750` allentati.

## Tool Playwright e livello inviato

Come in SB-30a B3: tutti gli strumenti che avviano duelli dall'hub scelgono **FACILE dal radio** e non sono cambiati
(`verify`, `verify-lifecycle`, `verify-decks`, `verify-resolution`, `verify-aim`, `verify-layout`, `draw-probe`,
`guide-captures`, `c4-12-captures`, `sb31-f3-captures`, `sb31-f4-captures`); `verify-ffa` e `verify-profile` nessun header
(FFA a Normale sul server); `verify-modes` e `verify-outcome-audio` fra umani; `verify-public` non gioca.

| Sonda | Livelli | Cosa fa |
|---|---|---|
| `sb30a-hub.mjs` (adeguata) | NORMALE e FACILE | Come in B3, sul gruppo a quattro radio. |
| `sb30b-hub.mjs` (nuova) | i quattro, da tastiera | Gruppo: Normale all'inizio, ordine, un solo Tab stop, ←→↑↓ che avvolgono, Home/End, Tab esce e Maiusc+Tab rientra sul radio scelto; nessun gruppo in 1v1 e FFA; open che condivide il livello. Per ogni livello: scelta da tastiera, Tab su «Gioca», Invio; header reale `level` esatto e `category: base`; nessun gruppo e nessuna etichetta del livello al tavolo. Contro Facile, Normale e Difficile una mossa, e un osservatore del DOM conferma che l'indicatore non compare mai. Contro il Maestro mosse rapide fino all'indicatore (al più 10 partite brevi da 3 turni): cattura, `role=status`, `aria-live=polite`, dentro la finestra, non tagliato, sparito col turno nuovo. Non misura forza né vittorie. |

**Come la sonda arriva all'indicatore.** Da solo il Maestro decide prima che la sonda (o un umano) abbia inviato: nella prima
prova, 17 turni contro il Maestro senza mai l'indicatore. La sonda avvia quindi il suo server con la JVM interpretata
(`BM_JVM_ARGS`, default `-Xint`): stesso jar e stesso codice, solo più lento, come un server carico; anche così l'indicatore resta
visibile poco: 94, 119 e 134 ms dopo i 300 ms di ritardo, colto al turno 0 (prima, terza e seconda partita). Ogni cattura conta
solo se l'indicatore era sullo schermo per tutto lo scatto (osservatore con i tempi).

## Catture

Riga di stato «sta pensando»: [1366×768](sb-30b-v3/v3-thinking-1366x768.jpg) (una riga), [844×390](sb-30b-v3/v3-thinking-844x390.jpg)
(due righe nella pillola larga 250 px), [1920×1080](sb-30b-v3/v3-thinking-1920x1080.jpg) (una riga). Hub coi quattro livelli:
quick [1366×768](sb-30b-v3/v3-hub-quick-1366x768.jpg), [844×390](sb-30b-v3/v3-hub-quick-844x390.jpg),
[1920×1080](sb-30b-v3/v3-hub-quick-1920x1080.jpg); open [1366×768](sb-30b-v3/v3-hub-open-1366x768.jpg),
[844×390](sb-30b-v3/v3-hub-open-844x390.jpg). Esiti: [1366×768](sb-30b-v3/v3-hub-1366x768.json),
[844×390](sb-30b-v3/v3-hub-844x390.json), [1920×1080](sb-30b-v3/v3-hub-1920x1080.json).

## Mutazioni (8/8 rilevate, poi ripristinate; [esiti](sb-30b-v3/mutations.json))

| | Mutazione | Test rosso |
|---|---|---|
| M1 | Indicatore per qualunque computer con un livello | «never for» Facile, Normale, Difficile |
| M2 | Indicatore già durante `sending` | Maestro dopo l'invio; «not before the own move» |
| M3 | Indicatore contro un Maestro morto o ritirato | «not before the own move, nor at the end…» |
| M4 | Indicatore a partita finita | idem |
| M5 | Nessun ritardo | ritardo e lampo |
| M6 | Timer non annullato quando l'attesa finisce | ritardo e lampo |
| M7 | Solo Facile e Normale offerti | i quattro livelli in quick e open |
| M8 | Header dell'open sbagliato per il Maestro | open con `MAESTRO` |

## Verifiche

Jar rifatto prima delle prove nel browser (e di nuovo dopo la prova sulla base). Esiti dell'orchestratore e impronte:
[verifiche.json](sb-30b-v3/verifiche.json). Corse esclusive una alla volta, controllando prima i processi `java` e `node`.

| Verifica | Esito |
|---|---|
| Web `Test` / `Build` / `Size` (`BM_OUT` fuori dal tracciato) | 424/424; verde; verde (JS gzip 404.260 B, texture 96,8% di 48 MiB) |
| `sb30b-hub.mjs` a 1366×768, 844×390, 1920×1080 | verdi (sopra) |
| `sb30a-hub.mjs` a 1366×768 e 844×390 | verdi, header reali `NORMALE` e `FACILE` ([1366](sb-30b-v3/sb30a-hub-1366x768.json), [844](sb-30b-v3/sb30a-hub-844x390.json)) |
| Set Playwright di B3 più `verify-public`, orchestratore a 4 slot, jar riusato (`-Only test,build,size,verify,modes,lifecycle,ffa,decks,public,resolution,aim,layout`) | 20/23 verdi: `verify` (tre misure), `modes`, `lifecycle`, `decks`, `public`, `resolution`, `aim`, `layout` 1366 e 844 verdi; rossi `ffa` 1366 e 844 e `layout` 1920 (sotto). Il primo lancio si era fermato prima di ogni verifica («preview of slot 0 did not start on 14320», la preview risultava avviata nel suo log); rilanciato identico una volta |
| `build.ps1 -Task Test -Offline` | verde: 1.570 test, 0 falliti, 23 saltati; client-debug 62/62 |
| `build.ps1 -Task TestServerContext -Offline` | 1.779 test, **2 falliti**: `QuickDuelCliTest.completeDuelsWithPrivateViewsAndIndependentJournals` e `aBaseAndAnAdvancedHumanPlayTheirOwnStarters`, «Event timeout» in `bm-cli.cjs`: **noto, voce R3**, non rieseguito. `ComLevelContextTest` 4/4 |
| `verify-match-manifests.py` | `allChecks: PASS` |
| Banco vivo `ChargeMeasureTest#liveBenchOnTheSameHistoricalDraft` | identico byte per byte: `final-live.json` `ca131721…`, `final-live.md` `16d3bde4…` (80 s) |
| Mutazioni | 8/8 (sopra) |
| `check-rules.py`, `git diff --check` | verdi |
| `check-links.py` | 22 link rotti, gli stessi preesistenti |

**Rossi del giro parallelo, diagnosi.**

- `VerifyFfa` 1366×768 e 844×390, scenario `two`: `afterInput` non vede elaborato un tocco entro 2 s (`page.waitForFunction`
  2000 ms). Da sola, in serie, la stessa verifica è **verde alle due misure** (5 min 38 s e 8 min 13 s). Nella FFA non c'è
  Maestro: `maestroThinking` resta falso e il campo `level` (sempre `NORMALE`) non è letto altrove. Lo leggo come tempi sotto
  il carico di 4 slot (la FFA era divisa in parti parallele). **Non provato sulla base in parallelo** (40 minuti di giro): domanda 5.
- `VerifyLayout` 1920×1080, scenario `chips`: «no chip seen in six turns: nothing proved», cioè vacuità. Lo scenario gioca una FFA
  con quattro computer Normale e cerca un chip di stato; nella base il chip visto era l'immunità alla tossicità di un computer,
  che dipende dai personaggi estratti a caso. Nuovo: rosso 2 volte (parallelo e da solo), poi **verde 2 volte su 2**; base
  `dbdbaad` (jar e client ricostruiti dai suoi sorgenti, poi ripristinati): verde 1 su 1. Instabilità per estrazione, non di V3:
  propongo alla regia una voce nel registro dei rossi noti (fuori dal mio perimetro).

## Non verificato

- Nessuna partita manuale contro Difficile o Maestro (V4).
- L'indicatore su un server reale sotto carico: provato solo con la JVM interpretata della sonda.
- Il rientro da un altro dispositivo con il Maestro che pensa: provato nei test (vista nuova col livello) e nel contesto (campo
  nella vista), non nel browser.
- Lettori di schermo veri: provati solo `role="status"` e `aria-live="polite"` sull'elemento.
- La Ripartenza del piano: non è nel perimetro del prompt (solo riga SB-30 e paragrafo di SB-30b); la aggiorna la regia.
- `VerifyProfile` non eseguita (non era nel set di B3; nessun livello in FFA).
- Gli strumenti di cattura invariati (`draw-probe`, `guide-captures`, `c4-12-captures`, `sb31-f3/f4-captures`) non eseguiti.

## Scelte prese

- Indicatore solo per il Maestro, dopo 300 ms (sopra).
- Il testo riusa la riga di stato esistente invece di un elemento nuovo: stessa posizione alle tre misure, stessa regione `aria-live`.
- Campo `level` nella sola vista avversaria, assente invece di `null` per gli umani, come gli altri campi facoltativi.
- `sb30a-hub` adeguata invece che ritirata: resta la sonda di B3, `sb30b-hub` la estende.
- JVM interpretata solo nella sonda nuova, dichiarata nel file e nel README.

## Per le altre macchine

Server e client cambiati: dopo il pull rifare il jar e `client-web`.

## Da giudicare

- La riga di stato «Mossa ricevuta · Il computer sta pensando…» nelle tre catture.
- La riga di aiuto dei quattro livelli nell'hub. In alternativa, una riga che descrive solo il livello scelto, più corta a 844×390:
  Facile «Sceglie a caso.»; Normale «Gioca secondo il suo personaggio e non si lascia finire.»; Difficile «Prevede questo turno e
  il prossimo.»; Maestro «Immagina le carte che non vede e ci pensa fino a 2 secondi.» (tutte da R03 2.4).

## Domande per il proprietario

1. Accetti V3?
2. Da solo il Maestro presenta in 150–250 ms dall'apertura del turno: in una partita normale «sta pensando» quasi non si vede, e
   quando compare dura poco (con la JVM lenta 94–134 ms dopo il ritardo). Va bene così (compare solo quando l'attesa è reale), o
   vuoi un tempo minimo di visibilità (per esempio 600 ms, anche dopo l'arrivo del turno) o un ritardo più breve?
3. La riga di aiuto: i quattro livelli in una frase (oggi) o la descrizione del solo livello scelto (proposta sopra)?
4. La sonda arriva all'indicatore con la JVM interpretata: va bene come prova, o preferisci un carico vero (più partite insieme)?
5. I due rossi del giro parallelo: va bene la diagnosi (FFA verde da sola; chip dipendente dall'estrazione, verde sul nuovo 2 su
   2), con la voce nuova nel registro dei rossi noti a cura della regia, o vuoi la FFA della base in parallelo?
6. Si passa a V4, la tua partita contro Difficile e Maestro?
