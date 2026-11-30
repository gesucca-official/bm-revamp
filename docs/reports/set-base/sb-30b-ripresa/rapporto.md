# SB-30b — Ripresa: ordine delle chiavi e proposta per Difficile e Maestro

30 novembre 2026. Base `7655550`, working tree pulito salvo file non tracciati di altre sessioni (`output/pdf/**`, anteprime
di SB-32), non toccati. Prompt della regia: passo 1 diretto (D217 (1)), poi proposta. Nessun push.

## Stato

- **Passo 1 fatto:** `BozzeStoriche` con mappe a ordine fisso; passo 0 identico byte per byte alla base, due corse uguali.
- **Proposta consegnata:** [sb-30b-ripresa.md](../../../design/set-base/sb-30b-ripresa.md). STOP per il proprietario, domande 1–5.

## Passo 1 — ordine delle chiavi in `BozzeStoriche`

**Cosa cambia.** Solo `server/src/test/java/com/gsc/bm/sim/BozzeStoriche.java`: `TOLTI` e `TACIUTI` (e gli insiemi dentro
`TOLTI`) passano da `Map.of`/`Set.of`, il cui ordine di iterazione dipende da un sale scelto all'avvio della JVM, a
`LinkedHashMap`/`LinkedHashSet` immutabili, con le stesse chiavi e gli stessi valori. Per «Ultimo Giro» l'ordine scritto è
`perPlaySelf`, poi `perPlay`: è quello del `draft.json` di riferimento (`e38405a2…`, partenza di SB-34) e della base di oggi,
così il file resta identico e non serve un riferimento nuovo. L'ordine di `TOLTI` non arriva nei file (toglie soltanto), è
fissato per coerenza. Nessun atteso cambiato.

**Passo 0** (bozza storica 1.5, braccio B, 4 semi per cella, `deckObserve`, `sb16iCounters`, 8.640 partite; stesso comando
di SB-34), processi Java controllati prima di ogni corsa. Impronte in [passo0.json](passo0.json).

| Corsa | Orologio | `draft.json` | Altri file |
|---|---:|---|---|
| Base `7655550` | 32,2 s | `e38405a279a26f2b…` | — |
| Codice nuovo, prima corsa | 22,6 s | `e38405a279a26f2b…` | identici alla base |
| Codice nuovo, seconda corsa | 10,4 s | `e38405a279a26f2b…` | identici alla base |

Impronte di riferimento (SHA-256, da oggi senza confronto per contenuto): `draft.json` `e38405a279a26f2b…`,
`matrix.json` `dc388578b9ad60d1…`, `matrix.md` `8a7c04d5d343ed4c…`, `observations.json` `0d6b9e4ed6472a0f…`,
`deck-observations.json` `95ec14572734083b…`, `sb16i-observations.json` `c43a95008cd0f493…`. Escluso `seconds.txt` (tempo).

Limite: la base di oggi ha estratto per caso lo stesso ordine del riferimento, quindi le tre corse non mostrano la
variazione; la mostrano SB-30a B1 e SB-34 B1 (stesso file, ordine opposto). Col codice nuovo l'ordine non dipende più dal sale.

**Verifiche del passo 1.** `./scripts/build.ps1 -Task Test -Offline`: verde, 1.529 test server, 0 falliti, 23 saltati;
client di debug 54/54 (185 s). `git diff --check` pulito, `check-rules.py` verde, `check-links.py` 514 file e 22 link rotti, i preesistenti.

## Passo 2 — stato del Difficile e verifica sul set vivo

Dettagli e tabelle nella [proposta](../../../design/set-base/sb-30b-ripresa.md#1-il-difficile-rispetto-al-gioco-vivo-di-oggi);
qui gli esiti e come sono stati ottenuti.

**Stato.** Il Difficile è attivo sul gioco vivo (`Ruleset.LIVE` = `D50`), avvolge lo stesso `SoughtHitPolicy(stile, ALWAYS)`
del Normale vivo con la stessa restrizione. Ipotesi di B5b: «Annuncia» a due nomi ora nel set vivo e coperto; catalogo non
serializzabile confermato e bloccante per il collegamento (la partita viva copia la `Game` a ogni mossa); `bozza.json` 1.7 e
`sets/base.json` hanno le stesse 117 carte fuori dai testi `gui`.

**Come.** Classe `Sb30bRipresa` fuori dal repository (package `com.gsc.bm.sim`, compilata con `javac` sul classpath dei test
letto dal rapporto di surefire, perché il plugin `dependency` non è disponibile offline), copia in
`%TEMP%/bm-sb30b-ripresa/Sb30bRipresa.java`. Tre modi: `serial` (serializzazione), `hidden` (riesegue
`NoHiddenInformationTest` con `Draft` e catalogo del file del set vivo, stesse asserzioni), `check` (partite). Nessun processo
Java prima di ogni corsa; nessuna misura di bilanciamento in contemporanea. Evidenza: [verifica-viva.json](verifica-viva.json).

| Corsa | Tetto dichiarato | Orologio | Esito |
|---|---:|---:|---|
| `serial` | 60 s (con `hidden`) | 0,602 s | catalogo e `BotPlayer` col Difficile non serializzabili (`BotView$CardSeen`); Normale sì |
| `hidden` | | 2,936 s | 60/60, mano coperta cambiata in 59, mossa avversaria inviata in 60 |
| `check` 500, semi 31.000.000 | 300 s | 5,974 s | 227–252–21 |
| `check` 500, stessi semi (con i contatori delle carte) | 300 s | 5,819 s | identico coppia per coppia |
| `check` 500, semi 31.000.500 | 300 s | 5,819 s | 244–227–29 |

**Budget B5 (D91).** Corse: 21,150 s; due compilazioni `javac` non cronometrate. Conteggio prudente **45 s**: B5 = 459,518 +
45 = **504,518 s su 1.800**, restano **1.295,482 s**. Nessuna stima sbagliata di oltre il doppio.

**Risultato.** Difficile–Normale **471–479**, 50 patte (49,6% delle decise); per starter del Difficile: Spazienzio 41–155,
Mara 90–101, Celestina 94–88, Piera 145–48, Beppe 101–87. Costo P90 1,79/1,80 ms (Normale 0,13), massimi 46,3 e 37,3 ms
(49,0 nella prima corsa). Ipotesi sulle cause (scarto gratuito nella valutazione, ricerca al caso peggiore) nella proposta,
non verificate.

## Passo 4 — Piera e «Posto Fisso»

Normale: «Posto Fisso» in 659 decisioni su 1.837 (35,9%), 426 senza colpo regolare, 498 tenendo «Scompenso da Ultimo Giro»
senza L; scarta soprattutto «Un Altro e Arrivo» (182) e «Avamposto» (156). Difficile: 37 su 1.428 (2,6%). La causa è la regola
dello stile aggressivo; il Difficile la scavalca. Proposta: nessuna correzione dedicata, stile e Normale invariati (D211 (2));
il Difficile ha un difetto simile con le legate da 2 HIT, da correggere in B5b2.

## Verifiche

| Verifica | Esito |
|---|---|
| Passo 0 (base e due corse col codice nuovo) | identico byte per byte, sopra |
| `./scripts/build.ps1 -Task Test -Offline` (dopo il passo 1) | verde: 1.529 test server, 0 falliti, 23 saltati; client di debug 54/54 |
| `git diff --check`, `check-rules.py`, `check-links.py` | pulito; verde; 22 link rotti, i preesistenti |
| Identità viva, `TestServerContext` | non eseguite: nessun codice di `server/src/main` cambiato, il passo 1 tocca solo una classe dei test usata dal passo 0 |

Nessun rosso nuovo. Non verificato: le due ipotesi sul Difficile; la resa su 8 thread della stima di B6.

## Scelte prese

- Ordine «Ultimo Giro» `perPlaySelf`, `perPlay`: quello del riferimento, così nessuna impronta cambia.
- Piano aggiornato nella proposta (§4) invece che in §5–§6 di `sb-30b-progetto.md`: quel file non è nel perimetro; la regia può
  aggiungervi un rimando.
- Verifica con lo stile della scheda per entrambi i livelli (come la partita viva), non con gli stili a rotazione di B5b.

## Domande

Le cinque della [proposta](../../../design/set-base/sb-30b-ripresa.md#6-domande-al-proprietario): B5b2 prima del Maestro;
«Posto Fisso» del Normale; quando collegare; FFA; budget.
