# SB-30b — V1: regole di Difficile e Maestro (regolamento 2.4)

Blocco del 30 novembre e 1 dicembre 2026, base `9c16729`. **Esito: consegnato; accettato il 1 dicembre 2026 ([D233](../../set-base-decisioni.md#decisioni-del-proprietario)).**
Commit locali: `d28d80d` (primo rapporto, STOP), `d377c29` (D232), `132e6dd` (regole e copie), più quello di questo rapporto.

## Esito in breve

- **Regolamento 2.4** (R01, R03, voce di revisione): Difficile e Maestro diventano livelli sceglibili. **Il gioco non cambia
  fino a V2:** nessun file di `server/src/main` all'infuori di ciò che il jar copia dai documenti, nessun bot e nessun client toccato.
- **Set Base 1.0.5** solo per richiedere il 2.4 ([D232](../../set-base-decisioni.md#decisioni-del-proprietario) (1)): schede,
  `sets/base.json` e `cards.sqlite` invariati.
- **STOP del 30 novembre, risolto da D232:** `check-rules.py` pretende che il set richieda il regolamento pubblicato, e il set
  era fuori perimetro.
- Verde tutto salvo il rosso noto **R3** nel contesto completo.
- Un errore mio trovato dal test del client e corretto prima del commit (sotto).

## Testo finale

### R01 (frase che cambia)

> Nella quick contro computer e nell'open l'umano sceglie il livello del computer fra Facile, Normale, Difficile e Maestro (R03); i computer aggiunti alla FFA giocano a livello Normale.

### R03 («Il computer»)

> **Il computer (2.4).** Un giocatore del computer sceglie fra le mosse valide per questa regola, con le sole informazioni di un giocatore al suo posto (R08; salvo i modificatori di incontro, R08a): la propria mano e le carte che restano nel proprio mazzo, non il loro ordine, e il tavolo pubblico. Non vede la mano coperta degli altri, l'ordine di nessun mazzo né le mosse presentate e non ancora risolte. Non riceve carte, risorse o salute in più, salvo i modificatori di incontro dichiarati (R08a). Il livello, Facile, Normale, Difficile o Maestro, cambia solo il modo di scegliere, mai ciò che il computer riceve.
>
> **Facile** sceglie a caso una carta giocabile, poi a caso un modo valido di giocarla.
>
> **Normale** sceglie secondo lo stile del computer scritto nella scheda del suo personaggio (documento del set). Prevedendo il turno in corso con le sole informazioni pubbliche, si para o si cura se un colpo mostrato e pagabile da un avversario lo porterebbe a terra, colpisce se un suo colpo porta sicuramente a terra un avversario, e fra la sconfitta e la patta sceglie la patta.
>
> **Difficile (2.4)** parte dalle stesse precauzioni del Normale per il turno in corso, poi prevede due turni, il corrente e il successivo, con le sole informazioni pubbliche: non immagina carte coperte né pescate. Si prepara al caso peggiore fra i colpi che gli avversari mostrano e possono pagare, uno alla volta, compresa l'incertezza sull'ordine a parità di velocità (R04) e sull'esito delle ricerche annunciate (R02a); una propria ricerca di una carta che sa di avere nel mazzo la considera riuscita. Fra le mosse che giudica equivalenti sceglie secondo lo stile del suo personaggio.
>
> **Maestro (2.4)** immagina molte volte ciò che non vede, mani coperte e mazzi compatibili con quanto ha visto, e in ciascun caso gioca avanti alcuni turni, supponendo che gli avversari giochino come computer Normali di stili diversi; sceglie la mossa che in media va meglio, e lo stile del suo personaggio decide fra mosse alla pari. Non ha le precauzioni fisse del Normale e del Difficile: decide dal solo confronto. Per immaginare usa solo la propria vista, le liste pubbliche degli starter del documento del set, tolte le carte già viste, e la propria memoria della partita, costruita solo con ciò che ha visto: carte giocate, scartate, mostrate e arrivate in campo, ricerche riuscite e fallite. Contro un mazzo personalizzato usa solo le carte del personaggio avversario e quelle viste. Non vede mai più di un giocatore al suo posto (R08).
>
> **Tempo e scelta del livello (2.4).** Il livello si fissa all'avvio della partita e non cambia: nella quick contro computer e nell'open, se l'avvio non lo indica vale Facile, e un avvio con un livello diverso da questi quattro si rifiuta. Il computer sceglie quando la partita controlla se tutte le mosse sono presentate. Facile, Normale e Difficile scelgono senza attesa. Il Maestro può prendersi tempo: nessuna sua scelta supera i 2 secondi; allo scadere del tempo che si concede gioca la mossa migliore trovata fino a quel momento. Se un computer non trovasse mosse valide passerebbe con mossa vuota: con mazzi conformi il caso non si presenta.

### Voce di revisione

> **2.4 — 1 dicembre 2026, SB-30b V1 (Difficile e Maestro):** R01, nella quick contro computer e nell'open l'umano sceglie fra quattro livelli, Facile, Normale, Difficile e Maestro; i computer della FFA restano Normali. R03, Difficile (previsione di due turni dalle sole informazioni pubbliche, con lo stile del personaggio) e Maestro (mani e mazzi immaginati compatibili con quanto visto, alcuni turni avanti), le fonti del Maestro, che non ha le precauzioni fisse degli altri due, e il tetto di 2 secondi alla sua scelta; il livello cambia solo il modo di scegliere, mai ciò che il computer riceve. Decisioni del proprietario D85 (quattro livelli, nessuno bara, fonti e tempi del Maestro), D91 (il campionamento distingue il Maestro, memoria per giocatore), D220 (Difficile e Maestro collegati insieme, FFA a Normale), D229 (il Maestro senza le precauzioni del Normale), D231 (parametri e scala accettati) e D232 (testo di questa revisione). Motivazione: il Difficile e il Maestro, misurati sul set vivo, diventano livelli che una persona può scegliere. **Nessuna partita cambia finché il server non collega i due livelli (SB-30b V2):** fino ad allora un avvio con Difficile o Maestro si rifiuta come prima; Facile e Normale non cambiano, nessun effetto, costo, risoluzione o carta cambia e le partite archiviate restano valide. La versione è minore perché nessuna partita che oggi si gioca cambia.

Rispetto alla bozza del 30 novembre, per D232: resta il solo tetto dei 2 secondi (3); frase sulle precauzioni del Maestro (5);
«sta pensando» fuori da R03, entra nel contratto del client in V3 (2); mazzo personalizzato con la formula di D85 (3) (6).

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
| nessuna precauzione fissa nel Maestro | `MaestroPolicy.choose` non passa da `TurnForecast.prefer` | D229 (3), D232 (5) |
| mazzo personalizzato: carte del personaggio e viste | `StarterList.custom`, ramo `isCustom` | D85 (3) |
| tetto 2 s; allo scadere la migliore trovata | `LIVE_LIMIT_NANOS`, controllo fra un mondo e l'altro | D85 (4), D91 (5), D232 (3) |

**«Sta pensando».** R03 dice ciò che cambia per chi gioca (il Maestro può far aspettare, entro un tetto); l'indicatore è
presentazione, non cambia la partita e ha forme diverse nei client (D232 (2)).

**Il tetto dei 2 secondi** è la sola promessa che il codice non mantiene da sé: il limite (800 ms, controllato fra un mondo e
l'altro) vale quando V2 lo accende. D229 riporta 2,2–2,3 s con 8 partite insieme, misurati senza limite: il tetto sotto carico
lo prova V2 (D229 (4)).

## Lasciato fuori dalle regole

- Pesi, banda di parità, *N*, *H*, miscela degli stili, il tempo che il Maestro si concede: tarature che non cambiano il gioco.
- La mediana sotto 1 secondo: obiettivo di misura (D85 (4), D232 (3)).
- Se il tempo scade prima del primo mondo il Maestro gioca la scelta del Normale: caso limite.
- Il Maestro non deduce nulla da ciò che un avversario non ha giocato: assenza di una capacità, non una regola.
- La forza misurata (D231) e le celle deboli del Difficile; il comportamento con le regole 1.13 archiviate.
- R08, R08a e R09 non cambiano: R08 rimanda già a R03. Nel set non cambiano schede né stili (D231 (3)).

## Copie aggiornate

| Che cosa | File |
|---|---|
| Regolamento | `docs/game-rules.md`, `client-debug/src/assets/docs/rules.md` (identici) |
| Generatore | `tools/set-catalog/set_catalog.py`: 1.0.5, data, regolamento 2.4, voce nuova; la 1.0.4 congelata su «2.3» |
| Rigenerati | `docs/sets/base.md` e copia del debug, `docs/rules-catalog.json` (solo `version`), `docs/sets/manifest.json` |
| PDF vivi | `output/pdf/botte-micidiali-carte` e `-starter`, PDF e manifest (cambiano solo set e regolamento); `bozza-*` non toccati |
| Righe di versione | `docs/README.md`, `docs/setup.md` |

## Attesi cambiati (solo versioni, D232 (1))

| File | Prima → dopo |
|---|---|
| `server/src/test/java/com/gsc/bm/MatchArchiveTest.java` | 2.3 → 2.4, 1.0.4 → 1.0.5 |
| `scripts/cli-match-export-test.cjs` | 2.3 → 2.4, 1.0.4 → 1.0.5 |
| `scripts/cli-open-complete-test.cjs`, `cli-quick-complete-test.cjs` | 1.0.4 → 1.0.5 |
| `tools/print-cards/test_generator.py` | 2.3 → 2.4, 1.0.4 → 1.0.5 (quattro asserzioni e due commenti) |

## Verifiche

| Verifica | Esito |
|---|---|
| `check-rules.py` | verde: regolamento 2.4, Set Base 1.0.5 |
| `prova-errori.py` (generatore cambiato) | tutti i casi OK |
| `build.ps1 -Task Test -Offline` (dopo l'ultima correzione) | **1548 test, 0 falliti, 23 saltati**; client di debug 54/54 |
| `build.ps1 -Task TestServerContext -Offline` | 1757 test, **1 fallito, noto R3**, 23 saltati; non rilanciato |
| `verify-match-manifests.py` | uscita 0, `allChecks: PASS`, `rulesVersion` 2.4 |
| Client web `Test` (comprende `public.test.ts` e `readability.test.ts`, che leggono il regolamento) | 412/412 (prima della correzione 411/412) |
| Client web `Build`, `Size` | verdi; JS 403 846 B gzip, totale 2 935 007 B, texture 96,8% di 48 MiB |
| `tools/print-cards/test_generator.py` | 14/14 |
| `verify.py` sui due PDF vivi | OK entrambi; 39 e 31 pagine; testo per pagina uguale a quello di prima salvo le versioni |
| `git diff --check` | pulito fuori da `output/pdf`; sul PDF delle carte le righe della tabella xref, rumore del formato già accettato in SB-30a B1 |
| `check-links.py` | 22 rotti, quelli noti |

**Rosso R3.** `QuickDuelCliTest.aBaseAndAnAdvancedHumanPlayTheirOwnStarters`, «Error: Event timeout»: stessa verifica, test e
firma della [voce R3](../rossi-noti.md). Gli altri test con la CLI, compresi quelli con gli attesi cambiati, sono verdi.

**Errore mio corretto.** La voce di revisione 2.4 era scritta con asterischi doppi (`- ****2.4`): `check-rules.py` passava,
`public.test.ts` no, perché il lettore del client non ne ricavava il numero. Corretta nei due file. `TestServerContext`,
manifest, stampa e PDF erano girati **prima** della correzione e non sono stati rilanciati: cambiano quattro caratteri di
formato nella cronologia. `Test`, client web e `check-rules.py` sono girati dopo.

**Non verificato.** Pagine dei PDF non guardate (né Poppler né PyMuPDF). Nessuna Playwright, nemmeno `verify-public.mjs`, che
mostra il regolamento: nessun file del client è cambiato. Nessuna partita manuale.

**Processi.** Prima di Maven nessun altro `java` o `node` di build. Durante il blocco un'altra sessione lavorava su EC-0
(`tools/economia/`, `docs/reports/ec/`): i suoi file non sono stati toccati né aggiunti ai commit.

## Per le altre macchine

Dopo il pull il jar del server va ricostruito (regolamento e set cambiati).

## Per V2 (letto nel codice, non provato)

1. **Liste per personaggio.** `WorldSampler` cerca la lista per personaggio sia per sé (riga 62) sia per l'avversario (riga 77).
   Nell'open, se il mazzo salvato dell'umano ha lo stesso personaggio del computer, una voce sola non può essere insieme lo
   starter del computer e il mazzo personalizzato: servono liste per posto, o equivalente.
2. **Mazzo personalizzato (D232 (6)).** V2 gli passa solo dati pubblici: la basic; le bound solo se il personaggio ne ha
   esattamente due disponibili; nessuna last resort finché non si vede.
3. **Tempo.** Accendere `LIVE_LIMIT_NANOS` e provare il tetto dei 2 secondi con più partite insieme.

## Cosa giudica il proprietario

Il testo di R01, R03 e della voce di revisione, qui sopra.

## Domande

1. **Testo.** Va bene così? Raccomandato: sì.
2. **Ripartenza.** Il riquadro del piano dice ancora regolamento 2.3 e Set Base 1.0.4: era fuori perimetro. Lo aggiorna la
   regia alla revisione? Raccomandato: sì.
