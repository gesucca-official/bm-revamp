# SB-30b — V1: regole di Difficile e Maestro (regolamento 2.4)

Blocco del 30 novembre 2026, base `9c16729`. **Esito: fermo (STOP 1), nulla delle regole è applicato.** Il regolamento resta 2.3.

## Esito in breve

- **Blocco.** `scripts/check-rules.py` (riga 54) pretende che il documento del set richieda il regolamento pubblicato. Col solo
  regolamento 2.4 fallisce: `The set document must require the published regulation 2.4`. Per tornare verde deve cambiare
  `docs/sets/base.md`, che il prompt vieta e per cui chiede di fermarsi. Stili e schede non c'entrano: cambia solo la versione
  richiesta, come per CA-0e ([DC7](../../ca-plan.md): set 1.0.4 solo per il passaggio di versione).
- Il testo della 2.4 è **pronto**, sotto, provato su una copia esportata fuori dal repository.
- Due punti per V2 trovati leggendo il codice (sotto, «Per V2»).

## Prova del blocco (su una copia, `git archive` nello scratchpad di sessione)

| Passo sulla copia | `check-rules.py` |
|---|---|
| base `9c16729` | verde (2.3, set 1.0.4) |
| regolamento 2.4 e copia del client di debug | **rosso**: il set deve richiedere il regolamento 2.4 |
| in più set **1.0.5** che richiede il 2.4, rigenerato con `set_catalog.py --vivo` | verde (2.4, set 1.0.5) |

## Che cosa serve oltre il perimetro (via raccomandata, domanda 1)

- `tools/set-catalog/set_catalog.py`: versione 1.0.5, data, regolamento richiesto, voce di revisione nuova (quella 1.0.4 si
  congela su «2.3»).
- Rigenerati: `docs/sets/base.md`, `client-debug/src/assets/docs/sets/base.md`, `docs/rules-catalog.json` (solo `version`),
  `docs/sets/manifest.json`. `cards.sqlite`, `sets/base.json` e le schede non cambiano.
- Attesi di sola versione (individuati con una ricerca, **non eseguiti**):

| File | Prima → dopo |
|---|---|
| `server/src/test/java/com/gsc/bm/MatchArchiveTest.java` (righe 145, 150) | 2.3 → 2.4, 1.0.4 → 1.0.5 |
| `scripts/cli-match-export-test.cjs` (44, 46) | 2.3 → 2.4, 1.0.4 → 1.0.5 |
| `scripts/cli-open-complete-test.cjs` (117), `cli-quick-complete-test.cjs` (67) | 1.0.4 → 1.0.5 |
| `tools/print-cards/test_generator.py` (67, 253, 264) | 2.3 → 2.4, 1.0.4 → 1.0.5 |

- Come in SB-30a B1: righe di versione di `docs/README.md` e `docs/setup.md`, e PDF vivi in `output/pdf/` (portano le versioni
  nel piè), senza toccare i `bozza-*` non tracciati.

## Testo proposto

#### R01 (frase che cambia)

> Nella quick contro computer e nell'open l'umano sceglie il livello del computer fra Facile, Normale, Difficile e Maestro (R03); i computer aggiunti alla FFA giocano a livello Normale.

#### R03 («Il computer»)

> **Il computer (2.4).** Un giocatore del computer sceglie fra le mosse valide per questa regola, con le sole informazioni di un giocatore al suo posto (R08; salvo i modificatori di incontro, R08a): la propria mano e le carte che restano nel proprio mazzo, non il loro ordine, e il tavolo pubblico. Non vede la mano coperta degli altri, l'ordine di nessun mazzo né le mosse presentate e non ancora risolte. Non riceve carte, risorse o salute in più, salvo i modificatori di incontro dichiarati (R08a). Il livello, Facile, Normale, Difficile o Maestro, cambia solo il modo di scegliere, mai ciò che il computer riceve.
>
> **Facile** sceglie a caso una carta giocabile, poi a caso un modo valido di giocarla.
>
> **Normale** sceglie secondo lo stile del computer scritto nella scheda del suo personaggio (documento del set). Prevedendo il turno in corso con le sole informazioni pubbliche, si para o si cura se un colpo mostrato e pagabile da un avversario lo porterebbe a terra, colpisce se un suo colpo porta sicuramente a terra un avversario, e fra la sconfitta e la patta sceglie la patta.
>
> **Difficile (2.4)** parte dalle stesse precauzioni del Normale per il turno in corso, poi prevede due turni, il corrente e il successivo, con le sole informazioni pubbliche: non immagina carte coperte né pescate. Si prepara al caso peggiore fra i colpi che gli avversari mostrano e possono pagare, uno alla volta, compresa l'incertezza sull'ordine a parità di velocità (R04) e sull'esito delle ricerche annunciate (R02a); una propria ricerca di una carta che sa di avere nel mazzo la considera riuscita. Fra le mosse che giudica equivalenti sceglie secondo lo stile del suo personaggio.
>
> **Maestro (2.4)** immagina molte volte ciò che non vede, mani coperte e mazzi compatibili con quanto ha visto, e in ciascun caso gioca avanti alcuni turni, supponendo che gli avversari giochino come computer Normali di stili diversi; sceglie la mossa che in media va meglio, e lo stile del suo personaggio decide fra mosse alla pari. Per immaginare usa solo la propria vista, le liste pubbliche degli starter del documento del set, tolte le carte già viste, e la propria memoria della partita, costruita solo con ciò che ha visto: carte giocate, scartate, mostrate e arrivate in campo, ricerche riuscite e fallite. Contro un mazzo personalizzato usa solo le carte del personaggio avversario e quelle viste. Non vede mai più di un giocatore al suo posto (R08).
>
> **Tempo e scelta del livello (2.4).** Il livello si fissa all'avvio della partita e non cambia: nella quick contro computer e nell'open, se l'avvio non lo indica vale Facile, e un avvio con un livello diverso da questi quattro si rifiuta. Il computer sceglie quando la partita controlla se tutte le mosse sono presentate. Facile, Normale e Difficile scelgono senza attesa. Il Maestro può prendersi tempo: la mediana delle sue scelte sta sotto 1 secondo e nessuna supera i 2 secondi; allo scadere del tempo che si concede gioca la mossa migliore trovata fino a quel momento. Se un computer non trovasse mosse valide passerebbe con mossa vuota: con mazzi conformi il caso non si presenta.

#### Voce di revisione

> **2.4 — 30 novembre 2026, SB-30b V1 (Difficile e Maestro):** R01, nella quick contro computer e nell'open l'umano sceglie fra quattro livelli, Facile, Normale, Difficile e Maestro; i computer della FFA restano Normali. R03, Difficile (previsione di due turni dalle sole informazioni pubbliche, con lo stile del personaggio) e Maestro (mani e mazzi immaginati compatibili con quanto visto, alcuni turni avanti), le fonti del Maestro, i tempi di scelta; il livello cambia solo il modo di scegliere, mai ciò che il computer riceve. Decisioni del proprietario D85 (quattro livelli, nessuno bara, fonti e tempi del Maestro), D91 (il campionamento distingue il Maestro, memoria per giocatore), D220 (Difficile e Maestro collegati insieme, FFA a Normale), D229 (il Maestro senza le precauzioni del Normale) e D231 (parametri e scala accettati). Motivazione: il Difficile e il Maestro, misurati sul set vivo, diventano livelli che una persona può scegliere. **Nessuna partita cambia finché il server non collega i due livelli (SB-30b V2):** fino ad allora un avvio con Difficile o Maestro si rifiuta come prima; Facile e Normale non cambiano, nessun effetto, costo, risoluzione o carta cambia e le partite archiviate restano valide. La versione è minore perché nessuna partita che oggi si gioca cambia.

## Da dove viene ogni affermazione

| Affermazione | Codice | Decisione |
|---|---|---|
| quattro livelli in quick contro computer e open; FFA Normale | `ComLevel.offered` (oggi due: cambia in V2) | D85 (6), D203 (1), D220 (3)–(4) |
| Facile se non indicato, altro livello rifiutato | `ComLevel.parse` | D203 (2) |
| stesse informazioni per tutti; il livello cambia solo la scelta | `BotView` come unico ingresso; `MaestroSourceTest`, `NoHiddenInformationTest` | D85 (2) |
| Difficile: precauzioni del Normale | `DifficilePolicy.values` → `TurnForecast.prefer` | D91 (1) |
| due turni, niente carte coperte né pescate | `DifficilePolicy.worstOverThreats`, `bestReply` | D85 (5), D91 (1) |
| colpi mostrati e pagabili, uno alla volta; ordine a parità; ricerche | `threats`, `variants` | D91 (1) |
| propria ricerca di una carta che sa nel mazzo: riuscita | `announcedInDeck` | D220 (1), D222 |
| stile fra mosse equivalenti | `kept` (banda di parità), poi `inner.choose` | D85 (6) |
| Maestro: mani e mazzi immaginati, più turni | `WorldSampler.sample`, `MaestroPolicy.decide` | D85 (1), D91 (1) |
| avversari come Normali di stili diversi; media migliore; stile ai pari | `opponentModels`, `MIX`, `Decision.best` | D220, D229 (3), D231 (1) |
| fonti: vista, liste degli starter meno le carte viste, memoria dalle viste | `WorldSampler.pool`, `PublicMemory.observe`, `failedSearches` | D85 (3), D91 (4) |
| mazzo personalizzato: carte del personaggio e viste | `StarterList.custom`, ramo `isCustom` | D85 (3) |
| mediana sotto 1 s, tetto 2 s; allo scadere la migliore trovata | `LIVE_LIMIT_NANOS`, controllo fra un mondo e l'altro | D85 (4), D91 (5) |

I tempi sono la sola promessa che oggi il codice non mantiene da sé: il limite vale quando V2 lo accende, ed è controllato fra
un mondo e l'altro. D229 riporta 2,2–2,3 s con 8 partite insieme (misure senza limite): il tetto sotto carico lo prova V2
(D229 (4)).

**«Sta pensando».** Nel testo proposto non c'è. R03 dice ciò che cambia per chi gioca (il Maestro può far aspettare, entro un
tetto); l'indicatore è presentazione, non cambia la partita, e ha forme diverse nei client (web, debug, CLI). Va nel contratto
del client con V3 (D85 (4) lo richiede già). Domanda 2.

## Lasciato fuori dalle regole

- Pesi, banda di parità, numero di mondi *N*, orizzonte *H*, miscela degli stili, il tempo che il Maestro si concede (800 ms):
  tarature, che cambiano senza cambiare il gioco.
- Se il tempo scade prima del primo mondo il Maestro gioca la scelta del Normale: caso limite.
- Il Maestro non deduce nulla da ciò che un avversario non ha giocato: assenza di una capacità, non una regola.
- La forza misurata (scala di D231) e le celle deboli del Difficile: stanno nei rapporti.
- Il comportamento con le regole 1.13 archiviate: non è partita viva.
- R08, R08a, R09 e il Set Base non cambiano di testo: R08 rimanda già a R03; gli stili restano quelli (D231 (3)).

## Per V2 (letto nel codice, non provato con un'esecuzione)

1. **Liste per personaggio.** `WorldSampler` cerca la lista per personaggio sia per sé (riga 62) sia per l'avversario (riga 77).
   Nell'open, se il mazzo salvato dell'umano ha lo stesso personaggio del computer, una voce sola non può essere insieme lo
   starter del computer e il mazzo personalizzato dell'umano: il testo sopra chiede liste per posto, o equivalente.
2. **Mazzo personalizzato.** Nessun codice vivo costruisce oggi `StarterList.custom`. V2 non deve passargli le bound e la last
   resort scelte davvero dall'umano, che non sono pubbliche. Domanda 6.

## Copie e verifiche

Copie aggiornate: **nessuna** (il regolamento non è cambiato).

| Verifica | Esito |
|---|---|
| `check-rules.py` sul repository | verde (2.3, set 1.0.4) |
| `check-rules.py` sulla copia | tabella sopra |
| `client-web/tests/public.test.ts` (legge `docs/game-rules.md`), sulla copia col testo 2.4, Node 24 | 10/10 |
| `git diff --check` | pulito |
| `check-links.py` | 22 rotti, quelli noti |
| `build.ps1 -Task Test -Offline` | **non eseguito**: nel repository cambiano solo rapporto e piano; va eseguito quando le regole si applicano |

Non verificati: gli altri test del client, le Playwright (`verify-public.mjs` legge il regolamento), i test della stampa. La
Ripartenza non è aggiornata: il prompt limita il piano alla riga SB-30 e al paragrafo di SB-30b.

## Cosa giudica il proprietario

La via per sbloccare e il testo di R01, R03 e della voce di revisione.

## Domande

1. **Sblocco.** Set Base **1.0.5** solo per richiedere il regolamento 2.4, col perimetro allargato ai file elencati sopra (come
   DC7)? Raccomandato: sì. L'alternativa, allentare `check-rules.py`, toglie una protezione.
2. **«Sta pensando»** solo nel contratto del client (V3), non in R03? Raccomandato: sì.
3. **Tempi in R03.** Tenere il solo tetto dei 2 secondi, verificabile partita per partita, e lasciare la mediana a D85 come
   obiettivo di misura? Raccomandato: sì. Il testo sopra li ha entrambi, come chiede il prompt.
4. **Quanto dire del metodo del Maestro.** Va bene il livello del testo (immagina, gioca avanti, avversari come Normali, media
   migliore), senza numeri? Raccomandato: sì.
5. **Precauzioni del Maestro.** Aggiungere «Non ha le precauzioni fisse del Normale e del Difficile: decide dal solo
   confronto» (D229 (3))? Chi legge potrebbe credere che il livello più alto le erediti. Raccomandato: sì.
6. **«Carte del personaggio»** contro un mazzo personalizzato (D85 (3)): la basic è certa, bound e last resort sono scelte del
   mazzo. Raccomandato: lasciare in R03 la formula di D85 e far usare a V2 solo dati pubblici (la basic; le bound se il
   personaggio ne ha esattamente due disponibili; nessuna last resort finché non si vede).
