# SB-30b — B5c: il Maestro sul set vivo

Blocco del 30 novembre 2026, su [D85](../../set-base-decisioni.md) (3)–(4), D91 (4)–(5), [D220](../../set-base-decisioni.md) (5) e
D222 (4); piano nel §4 della [ripresa](../../design/set-base/sb-30b-ripresa.md#4-piano-aggiornato-sostituisce-56-del-progetto).
Passo diretto. **Accettata** il 30 novembre 2026 ([D229](../../set-base-decisioni.md#decisioni-del-proprietario)): domande 1–5 come raccomandato dalla regia.

## Esito in breve

- **Il Maestro gioca sul set vivo** (`sets/base.json`, `Ruleset.LIVE`) solo mosse legali, con soli ingressi pubblici: vista,
  mosse legali, `Random`, testo delle carte, liste degli starter (D85 (3)) e la sua `PublicMemory`, una per giocatore (D91 (4)).
- **Anti-barare con la memoria**: su 10 partite vive intere, a ogni turno (69 decisioni) cambia ciò che il giocatore non vede
  (mano coperta cambiata in 67, mossa avversaria già inviata in 69, ordine dei mazzi, generatore avversario): viste uguali, stessi
  valori per mossa, stessa scelta, **memorie uguali byte per byte**. Prova dei sorgenti verde.
- **Costo per decisione** (N = 100, H = 3, un thread, 217 decisioni): **mediana 224 ms, P90 331 ms, massimo 723 ms**. D85 (4)
  rispettato (mediana < 1 s, tetto 2 s).
- **Partita di prova** (non una scala; 250 partite ciascuna, 25 coppie ordinate, stili della scheda): contro il Normale
  **206–41–3** (83,4% delle decise), contro il Difficile **176–67–7** (72,4%). La taratura verso il 60–70% di D85 è di B6.
- **Normale, Difficile e partita viva identici**: passo 0 e banco vivo da 480.000 partite byte per byte uguali alla base; la
  verifica B5b2 del Difficile rifatta dà 551–411–38, con i 19 campi non di tempo uguali.
- Suite ordinaria verde (1.543 test); contesto Spring con R3 noto e un rosso di `RestartCliTest` verde da solo (domanda 5).
- Otto mutazioni della logica nuova, tutte rilevate. **Budget B5c: 465,522 s su 950**; B5 a 1.122,587 s su 1.800.

## Stato per tappe

- Base (`92ee060`): passo 0 e identità viva registrati prima di ogni modifica, uguali ai riferimenti (`e38405a2…`, `ca131721…`).
  Durante il blocco un'altra sessione ha committato SB-32 fino a `58db692`: nessun file del server, del regolamento o del set.
- Modifica: fatta; tre rossi miei alla prima corsa, corretti (sotto, «Scelte prese»). Mutazioni: fatte (la prima corsa
  contaminata, rifatta). Verifica: fatta; nel contesto Spring R3 e un rosso di `RestartCliTest` verde da solo (sotto).

## Cosa cambia

Solo classi nuove in `server/src/main/java/com/gsc/bm/model/game/bot/`; nessuna classe esistente di `server/src/main` cambia.
`DifficilePolicy` non è stata toccata: il Maestro chiama la sua `evaluate`, già statica e visibile nel pacchetto, quindi
non è servito estrarla.

| Classe | Cosa fa |
|---|---|
| `StarterList` | La lista pubblica di uno starter: carte del personaggio (basic e legate), last resort, carte regolari con le copie. Con un mazzo personalizzato le regolari sono assenti (`custom`) |
| `PublicMemory` | Costruita solo dalle viste, una volta per turno: carta giocata da ciascuno (anche annullata), scarto, carta trovata o ricerca fallita, oggetti arrivati in campo, carte proprie arrivate in mano. Un'istanza per giocatore (un secondo proprietario è rifiutato). **Serializable**: solo nomi e conteggi in mappe ordinate, stringhe internate |
| `WorldSampler` | Mio mazzo: la mia lista meno mano e ciò che la memoria ha visto uscire, in ordine casuale. Avversario: carte del personaggio, carte mostrate, last resort se il mazzo è vuoto, poi la mano coperta senza oggetti dal resto della lista meno ciò che è stato visto; il mazzo è il resto. Deterministico dal `Random` |
| `MaestroPolicy` | N = 100 mondi, H = 3 turni; in ogni mondo ogni mossa legale dalla stessa copia, con lo stesso generatore e contro la stessa prima mossa avversaria (numeri comuni); poi Normale del proprio stile e, per l'avversario, il Normale dei tre stili a rotazione sui mondi; valore di B5b2 alla fine, media migliore, lo stile spareggia i pari esatti. Tempo massimo controllato prima di ogni mondo, solo se acceso; scaduto prima del primo mondo gioca la scelta del Normale. Con le regole 1.13 archiviate è lo stile |

`ComPolicies` e `ComLevel` non cambiano: il Maestro resta non offerto. Test nuovi:

| Test | Cosa prova |
|---|---|
| `bot/MaestroPolicyTest` (5) | memoria da viste scritte a mano (contenuti esatti, seconda vista dello stesso turno senza effetto, un solo proprietario); campionatore su 200 semi (nessuna carta vista, nessun oggetto in mano, ricerca fallita rispettata, mio mazzo esatto, stesso seme stesso mondo); due copie della stessa mossa con valori uguali all'ultimo bit; tempo massimo con un orologio finto (2 mondi su 50, nessun limite = 50, scaduto = scelta del Normale); scelta legale e pari allo stile |
| `bot/MaestroSourceTest` (2) | §4 parte 1: import solo da una lista chiusa di `java.util` e `Serializable`; nessun `Game`, `Player`, `ComPlayer`, `BotPlayer`, `Character`, `Move`, `Card`, riflessione o `BotView.of`; un caso finto mostra che il controllo scatta |
| `sim/MaestroLiveTest` (3) | le cinque liste vive; cinque partite vive intere Maestro (N = 8) contro Normale, mosse legali (le rifiuterebbe `BotPlayer`); numeri comuni su posizioni vive |
| `sim/NoHiddenInformationTest` (+1) | §4 parti 2 e 3 per il Maestro sopra; la modifica del nascosto è estratta in `hide`, invariata, e la prova del Normale e del Difficile resta identica (60/60) |
| `sim/PublicLists`, `sim/MaestroMeasure` | liste dal set come `PublicCatalog`; strumento del costo e delle partite (non è un test, non gira nella suite) |

La sonda `Sb30bProbeTest`/`Sb30bWorld` **resta**: i test nuovi ne riusano `points`, `bytes`, `game` e `stats`, e i comandi della
sonda B4 la citano.

**Attesi cambiati: nessuno.**

**Serializzazione (per V2).** `PublicMemory` è serializzabile e il suo modulo dipende solo dalla sequenza di viste. `MaestroPolicy`
no, come `DifficilePolicy`: tiene il testo delle carte (catalogo e liste) e l'orologio. Per copiarla con la partita, V2 ha due vie:
la fabbrica ricrea la politica dal set vivo e la partita tiene solo la memoria (da riagganciare dopo la copia), oppure catalogo e
liste diventano un riferimento serializzabile al set (per nome) risolto alla lettura.

## Costo per decisione

[costo.json](sb-30b-b5c/costo.json): 25 partite contro il Normale (semi 41.000.000–41.000.024, una per coppia ordinata), un
thread, JDK Zulu 11.0.29, nessun tempo massimo. Tutte le 217 decisioni avevano almeno due mosse legali (mediana 10, massimo 13).

| | Mediana | P90 | Massimo |
|---|---:|---:|---:|
| Maestro, N = 100, H = 3 | **224 ms** | **331 ms** | **723 ms** |
| Normale (avversario) | 0,08 ms | 0,17 ms | 3,1 ms |

Uguale alla sonda B4 sulla bozza (229 / 352 / 565 ms): memoria e valutazione di B5b2 costano poco. Con 8 partite in parallelo
(le corse sotto) la mediana sale a 358–396 ms e il massimo a 2,2–2,3 s: è la contesa fra thread, non il costo di D85, ma conta
per V2 (partite contemporanee sullo stesso server): il tempo massimo di 800 ms è la rete.

## Partita di prova

[partita-normale.json](sb-30b-b5c/partita-normale.json), [partita-difficile.json](sb-30b-b5c/partita-difficile.json). 250 partite
ciascuna (semi 41.100.000–41.100.249 e 41.200.000–41.200.249): la partita k gioca DECKS[k % 5] contro DECKS[(k / 5) % 5],
il Maestro al posto 1 quando k / 25 è pari; 10 partite per coppia ordinata, 5 per posto. Stile della scheda per tutti, 8 thread
(ogni partita dipende solo dal seme).

| Starter del Maestro | contro Normale (M–N–patte) | contro Difficile (M–D–patte) |
|---|---:|---:|
| Spazienzio | 41–8–1 | 42–8–0 |
| Mara | 44–6–0 | 32–17–1 |
| Celestina | 38–10–2 | 31–17–2 |
| Piera | 41–9–0 | 40–8–2 |
| Beppe | 42–8–0 | 31–17–2 |
| **Totale** | **206–41–3 (83,4%)** | **176–67–7 (72,4%)** |

Partite di 8,2 e 7,3 turni in media, nessun limite di turni. Errore standard circa 2,4 e 2,9 punti. Contro il Difficile di Piera
il Maestro fatica di più (Beppe 3–7, Mara 3–7): da guardare in B6. D85 chiede 60–70% fra **adiacenti**: Maestro–Difficile è al
72,4%, poco sopra; Maestro–Normale non sono adiacenti (83,4%, sotto l'85% oltre cui «manca un gradino»).

## Mutazioni

Mutante compilato con `javac` in `target/classes` dopo aver ricompilato gli originali, poi `mvn surefire:test` di
`MaestroPolicyTest` e `MaestroLiveTest`; sorgenti mai sostituiti; originali ricompilati alla fine e verdi
([mutazioni.json](sb-30b-b5c/mutazioni.json), [mutate.py](sb-30b-b5c/mutate.py)).

| Mutazione | Test che cadono |
|---|---|
| M1 la memoria non registra le carte giocate | memoria, campionatore |
| M2 la memoria rilegge lo stesso turno | memoria |
| M3 il campionatore non toglie le carte uscite | campionatore |
| M4 il campionatore ignora la ricerca fallita | campionatore |
| M5 generatore dei seguiti diverso per mossa | numeri comuni sul set vivo |
| M6 mondo diverso per mossa | numeri comuni, scritto e sul set vivo |
| M7 tempo massimo mai controllato | tempo massimo |
| M8 tempo massimo con un mondo di ritardo (`>` per `>=`) | tempo massimo |

La prima corsa lasciava compilato un mutante per il successivo (M3–M8 cadevano anche per M2 e M4): rifatta ricompilando gli
originali prima di ogni mutante; entrambe nel budget.

## Identità e verifiche

| Verifica | Esito |
|---|---|
| Passo 0 (bozza storica 1.5, braccio B, 8.640 partite), base e codice nuovo | **identico per impronta**, uguale al riferimento: `draft.json` `e38405a2…`, `matrix.json` `dc388578…`, `observations.json` `0d6b9e4e…`, `deck-observations.json` `95ec1457…` |
| Identità viva (`ChargeMeasureTest#liveBenchOnTheSameHistoricalDraft`, 480.000 partite), base e codice nuovo | **identici byte per byte**: `final-live.json` `ca131721…`, `final-live.md` `16d3bde4…` |
| Verifica B5b2 del Difficile rifatta (1.000 partite, semi 31.000.000–31.000.999) | **uguale**: 551–411–38, 19 campi su 19 ([verifica-difficile.json](sb-30b-b5c/verifica-difficile.json)) |
| `NoHiddenInformationTest` (Normale e Difficile 60/60, Maestro 69 decisioni), `LiveNoHiddenInformationTest` | verdi |
| `TurnForecastFidelityTest`, `ViewTableFidelityTest`, `DifficilePolicyTest` (13) | verdi nella suite ordinaria (nessun modello cambia) |
| `./scripts/build.ps1 -Task Test -Offline` | verde: 1.543 test server, 0 falliti, 23 saltati; client di debug 54/54 |
| `./scripts/build.ps1 -Task TestServerContext -Offline`, verifica separata | 1.752 test, **2 falliti**, 23 saltati. `QuickDuelCliTest.aBaseAndAnAdvancedHumanPlayTheirOwnStarters`, «Event timeout» della CLI: **noto, voce R3** del [registro](../rossi-noti.md), non rieseguito. `RestartCliTest.closesActivesAndPreservesConcludedThroughRealServerRestarts[2]` (scenario `crash`): il processo della CLI `cli-restart-test.cjs` si chiude dopo 7 s senza scrivere il fixture; **non nel registro per nome**. Rilanciato da solo a macchina ferma (`-Pcontext-tests -Dtest=RestartCliTest`): **verde**, 3 scenari su 3. Stessa famiglia di R3 (test che pilotano il server vero con la CLI di client-debug, insieme variabile); B5c non cambia nulla che il server esegua (solo classi nuove non referenziate fuori dai test). Non provato sulla base, perché non si riproduce; il registro è fuori dal perimetro: domanda 5 |
| `git diff --check`, `check-rules.py`, `check-links.py` | pulito; verde (regolamento 2.3, Set Base 1.0.4); 521 file, 22 link rotti, i preesistenti |

Impronte in [identita.json](sb-30b-b5c/identita.json). Nessun processo Java prima di ogni corsa (due `node` di un'altra app,
inattivi); nessuna misura di bilanciamento, ingresso di SB-32 nell'atlante o verifica del client in contemporanea.

## Budget

Orologio delle corse della logica nuova, compilazione compresa, tetto dichiarato prima di ciascuna
([budget.json](sb-30b-b5c/budget.json)). Stima iniziale circa 560 s: non sbagliata di oltre il doppio.

| Corsa | Tetto | Secondi |
|---|---:|---:|
| Compilazione e test nuovi, prima corsa (tre rossi) | 150 | 28,741 |
| Diagnosi del campionatore (classe di prova fuori dal repository; non cronometrata, stimata) | 20 | 5,000 |
| Test nuovi dopo le correzioni | 150 | 25,328 |
| Costo, 25 partite, un thread | 200 | 51,321 |
| Partita contro il Normale, 250 | 300 (le due) | 102,814 |
| Partita contro il Difficile, 250 | | 83,188 |
| Mutazioni, prima corsa (contaminata) | 250 | 76,416 |
| Mutazioni, seconda corsa, ripristino compreso | 120 | 92,714 |
| **Totale B5c** | **950** | **465,522** |

**B5: 657,065 + 465,522 = 1.122,587 s su 1.800**; restano 677,413 s. Fuori budget, verifiche obbligatorie: identità base 111,8 s
e nuova 144,7 s; verifica del Difficile 9,7 s; test ordinari 214,5 s; contesto Spring 628 s (10:28 min) e `RestartCliTest` da solo 101,7 s.

**Stima di B6 rifatta** (come chiede la ripresa): una partita col Maestro costa 2,04 s di CPU su un thread (stimati 1,8 s); su
8 thread 0,41 s per partita (resa circa 5×, non 8×). Quattro coppie col Maestro a 3.000 partite: circa **4.900 s** su 8 thread,
contro i 3.400 stimati: entro il doppio, nei 18.000 s di D91 A.

Log, uscite intere, script e mutanti in `%TEMP%/bm-sb30b-b5c/`.

## Limiti dichiarati

- La memoria vede solo i turni in cui il Maestro decide (`BotPlayer` non chiama la politica senza mosse legali): in quel caso sa
  meno, mai di più.
- Un oggetto che passa da un posto all'altro conterebbe come «arrivato» per chi lo riceve e toglierebbe una copia omonima dalla
  sua lista. Non verificato se una carta del set vivo lo fa.
- Nessuna inferenza da ciò che l'avversario non ha giocato (§2.4); avversario ipotizzato a pesi uguali sui tre stili (la stima
  dalla storia pubblica è nei pesi di B6).
- Il Maestro non applica la restrizione del Normale (salvo prima, letale certo): la ricerca valuta ogni mossa legale, come §2.3.
- Mazzo personalizzato: provato solo dal codice, non da un test con partite (nessun mazzo personalizzato nelle misure).
- FFA non provata (resta a Normale, D220 (4)); il campionatore gestisce più avversari.

## Scelte prese

- **Ricerca fallita costruttiva invece del rigetto.** Il §2.4 proponeva di ricampionare al più un numero fisso di volte; alla
  prima corsa un mondo su 200 lo violava ancora. Le copie rimaste di una carta non trovata vanno per prime nella mano coperta,
  poi il resto a caso: è esattamente l'estrazione condizionata al vincolo, e non fallisce.
- **Stringhe internate nella memoria.** Due memorie con lo stesso contenuto si serializzavano con lunghezze diverse (Java riusa
  i riferimenti alle stringhe identiche): ora il modulo serializzato dipende solo dal contenuto, come chiede la prova §4 parte 3.
- **Prova dei sorgenti** senza `getClass().getSimpleName()` fra i divieti (serve al nome d'archivio); restano vietati gli accessi
  riflessivi (`getDeclared…`, `getMethod`, `getField`, `setAccessible`, `java.lang.reflect`, `Class.forName`).
- **La prima mossa dell'avversario** si sceglie una volta per mondo e vale per tutte le mosse candidate (è simultanea e non vede
  la mia): numeri comuni e un quinto del costo in meno.
- Costo misurato su partite intere contro il Normale, non su posizioni d50 della bozza come la sonda: sono le decisioni vere del
  set vivo.

## Cosa giudica il proprietario

- Se il Maestro così (83,4% sul Normale, 72,4% sul Difficile) è il punto di partenza giusto per B6.
- Se la deviazione dal §2.4 (ricerca fallita costruttiva) va bene.

## Domande

1. **B5c accettata?** Se sì, prossima B6 (scala e taratura, ≤ 18.000 s), con la stima rifatta a circa 4.900 s per le coppie col
   Maestro su 8 thread.
2. **Maestro–Difficile al 72,4%**, poco sopra la fascia 60–70% di D85; Maestro–Normale all'83,4%. Si lascia a B6 (pesi della
   valutazione e della miscela, anche N e H) senza toccare il Maestro ora?
3. **Restrizione del Normale.** Il Maestro valuta ogni mossa legale senza il filtro «salvo prima, letale certo». Va bene, o in B6
   si prova anche con il filtro?
4. **Serializzazione in V2.** Preferisci che la fabbrica ricrei il Maestro e la partita porti solo la memoria, o un catalogo
   serializzabile per nome?
5. **`RestartCliTest` scenario `crash`**, rosso una volta nel contesto completo e verde da solo: lo aggiungo (o la regia lo
   aggiunge) ai test di **R3** nel registro dei rossi noti, che è fuori dal mio perimetro?
