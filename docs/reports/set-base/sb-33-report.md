# SB-33 — Consolidamento e giudizio del proprietario

2 dicembre 2026. Esecutore su `main` a `5ba723c` (contiene `40e3dc5`, allineato a origin/main, albero pulito), checkout `C:\_simone\claude\bm-revamp-on-laptop` (il prompt diceva `E:\bm`). Regolamento 2.4, Set Base 1.0.5. Perimetro: nessuna funzione nuova né bilanciamento; solo correzioni piccole. **Nessuna correzione è stata necessaria.**

**Esito:** accettato il 2 dicembre 2026; **Set Base chiuso** ([D238](../../set-base-decisioni.md#decisioni-del-proprietario)), domande 1–6 come raccomandato dalla regia. Correzioni della regia all'unione: le tre voci nuove del registro, consegnate come R27–R29, sono **R29–R31**, perché R27 e R28 erano già di [CA-0f F2](../ca/ca-0f-f2.md#rossi); le partite sono 22 più 2 prove dell'editor (erano contate 24). I 22 link rotti di sotto sono riparati da `8fb5b7f`, fuori dalla build provata.

## In breve

- Una sola build: jar `600239587e29d3b2` (2026-12-02T11:01:56Z) e client `dist` `38c1c4c5f9fe8cf2` (30 file), rifatti dal commit dalla matrice e riusati da tutto il resto; impronta del jar controllata prima e dopo i giri Maven.
- Server verde, salvo R3 noto; avvio Spring pulito; passo 0 identico; banco vivo identico fra base e HEAD su questa macchina (il riferimento registrato contiene il percorso dell'altra macchina, vedi [Identità](#identità)).
- Client: in parallelo 10/25 per carico della macchina; in serie 14/20; ogni rosso ha un'attribuzione. Tre voci nuove nel registro: R29 (preesistente), R30 (vacuità, D237 (3)), R31 (non attribuita).
- 22 partite reali su 22 fino all'esito, a 1366×768 e 844×390, in tutte le modalità; 2 prove dell'editor (una per misura) con un mazzo 20/2 salvato e giocato in open.
- Per un giocatore restano due cose già note dal client C1: il rifiuto del server in inglese e il pannello d'esito sopra la sede avversaria a 844×390.

## Verifiche

| Verifica | Esito | Note |
|---|---|---|
| `./scripts/build.ps1 -Task Test -Offline` | verde | 1590 test, 0 fallimenti (23 saltati); client-debug 62/62 |
| `-Task TestServerContext -Offline` | 1 rosso, **R3** | 1799 test; `QuickDuelCliTest.aBaseAndAnAdvancedHumanPlayTheirOwnStarters`, «Event timeout», stessa firma di V2 e V3 |
| Avvio Spring del jar | verde | 10,2 s su database nuovo, profilo locale, nessun errore; l'API risponde (415 atteso su POST vuoto) |
| `python scripts/check-rules.py` | verde | regolamento 2.4, Set Base 1.0.5, catalogo, allegato e copie allineati |
| `verify-match-manifests` | verde | `allChecks: PASS` |
| `git diff --check` | pulito | anche sul commit finale |
| `check-links.py` | 22 link rotti, tutti preesistenti | elenco in [link-rotti.txt](sb-33/link-rotti.txt): percorsi vecchi del prototipo delle carriere in `docs/design/carriere/*` e classi Java di prima di SB-34 in `domain-model.md`, `feature-inventory.md`, `game-rules-audit-2026-10-23.md`, `i11-report.md`, `technical-debt.md`; nessuno nuovo |
| Passo 0 (`ChargeMeasureTest#measure`, d50, braccio B, bozza 1.5, 8.640 partite) | identico | `draft.json` `e38405a2…` e gli altri cinque file byte per byte |
| Banco vivo (`liveBenchOnTheSameHistoricalDraft`, 1.13, 480.000 partite) | identico base–HEAD | vedi [Identità](#identità) |
| client-web `Test`, `Build`, `Size` | verdi | nella serie; in parallelo `Test` rosso su `dist/` vecchio |
| Matrice `VerifyAll -Parallel 4 -Split 'resolution,ffa'` | 10/25 | carico; [riepilogo dei tre giri](sb-33/matrice.json) |
| Serie dei rossi `VerifyAll -ReuseJar` | 14/20 | rossi sotto |
| `aim` e `layout` da soli (`-ReuseJar -Only test,build,size,aim,layout`) | 6/8 | stesso jar, nessun altro giro; `aim` verde a entrambe le misure, `layout` 844 verde, `layout` 1366 e 1920 rossi di sola cadenza (R2) |
| Sonda `sb30a-hub` | verde | 1366×768 e 844×390 |
| Sonda `sb30b-hub` | verde a 1366; 844 verde al secondo giro; 1920 rossa due volte | solo la cattura di «sta pensando» (R30) |
| Stampa: `test_generator.py`, `verify.py` sui due PDF | verdi | 14/14; PDF su Set Base 1.0.5 e regolamento 2.4 |

## Rossi e attribuzione

La macchina ha 8 thread logici; un altro progetto (DrawiNX) ha tenuto circa il 25% della CPU per tutta la giornata.

| Rosso | Dove | Attribuzione |
|---|---|---|
| `Test` client | matrice parallela | `VerifyAll` lancia `Test` prima di `Build`: il test degli atlanti ha letto il `dist/` del 29 novembre. Verde nella serie. Osservazione sullo strumento, non corretta (cambia l'ordine dell'orchestratore, da decidere) |
| 15 parti su 25 | matrice parallela | «server did not start in 90 s», timeout dello strumento e cadenza: carico (R17, note aggiunte a R2, R17, R26). Verdi nella serie salvo i sotto |
| `VerifyAim` 1366, `VerifyLayout` 1366 e 1920 | serie | solo cadenza (94,6–94,9% dei frame entro 20 ms contro 95%), nessun problema di geometria: **R2**. Da soli: `aim` verde a entrambe le misure; `layout` 1366 (0,89–0,93) e 1920 (0,65–0,93, un input di 128 ms) ancora di sola cadenza |
| `VerifyFfa` 1366 e 844, scenario `two` | serie e da solo | «B: no playable card»: devBob, giocato dallo strumento, esce per forfait dal clock di 30 s perché lo strumento rallenta col procedere della partita (da 3–4 s a 13–16 s per turno). **Preesistente**: il client di `3055821` col jar di HEAD è rosso 2 corse su 7, HEAD 3 su 6. Voce nuova **R29** |
| `VerifyResolution` 844, `ffa` | serie | «scene rule c32», 8847 ms contro 8500. **Non attribuita** (carico esterno, famiglia di R7 e R17); voce nuova **R31**, non rilanciata |
| `sb30b-hub` 1920 (e 844 una volta) | sonda | nessun «sta pensando» in 10 partite e 30 turni, ogni controllo precedente verde: vacuità per il Maestro che decide prima della mossa umana, difetto noto di D237 (3). Voce nuova **R30** |
| `VerifyLayout` 844, `chips` | parallelo | «no chip seen in six turns», firma di **R26** a una misura nuova; verde in serie |

Nessun rosso è stato reso verde cambiando un'asserzione, una soglia o un atteso.

## Identità

[identita.json](sb-33/identita.json). La fixture del banco vivo (`%TEMP%/bm-sb16g2b2-live`) era vuota su questa macchina: ricostruita da `d701089` (CRLF), SHA-256 `faf265fa…` uguale a quella registrata.

- **Passo 0:** identico al riferimento in tutti e sei i file.
- **Banco vivo:** HEAD dà `final-live.json` `069817b8…` (266.868 B), non il `ca131721…` registrato (266.869 B). Il rapporto del banco scrive il percorso assoluto della fixture: il riferimento è stato scritto da un percorso più lungo di un carattere, cioè dall'altra macchina; dieci grafie locali provate, nessuna dà `ca131721`. Allora, come chiede la tabella delle aree protette, ho confrontato la base `3055821` (con `git archive`, stessi `.tools` e m2) e HEAD qui: **identici byte per byte** (`069817b8…` e `.md` `966af023…`). Nessuna differenza di gioco.

## Partite reali

Giocatore scritto in Edge (Playwright) nel client di produzione contro il server vero, su database temporaneo con gli account di sviluppo. Non è una persona né un telefono. Script: [partite.mjs](sb-33/partite/partite.mjs), adattato da `verify-modes`, `verify-ffa`, `verify-decks` e `sb30a-hub`; evidenze in [partite-1366x768.json](sb-33/partite/partite-1366x768.json) e [partite-844x390.json](sb-33/partite/partite-844x390.json). Le mosse sono casuali fra le carte giocabili: gli esiti non misurano il bilanciamento.

| Partita | 1366×768 | 844×390 |
|---|---|---|
| Quick 1v1 fra due umani | vince devBob, 12 turni | vince devAlice, 13 turni |
| Quick contro computer, Base: Facile, Normale, Difficile, Maestro | 4/4 fino all'esito (1 vinta) | 4/4 (1 vinta) |
| Quick contro computer, Avanzato: i quattro livelli | 4/4 (0 vinte) | 4/4 (0 vinte) |
| Quick FFA (coda, quattro computer aggiunti, Normale) | vinta, 16 turni | persa al turno 14 dopo l'eliminazione, guardata fino alla fine |
| Editor: mazzo «Prova SB-33», Mara, 20/2 legale, salvato | salvato | salvato |
| Open col mazzo salvato contro computer | 14 turni | 10 turni |

In ogni partita contro il computer la vista riporta il livello scelto e lo starter esce dalla categoria scelta (Spazienzio o Mara in Base; Celestina, Piera o Beppe in Avanzato). Attese della risposta del computer: mediana 260–480 ms, massimo 695 ms nei duelli, 1178 ms nella FFA. «Sta pensando» mai visto (D237 (3)).

Catture scelte (17, 1,8 MB) in [partite/screens](sb-33/partite/screens/): [attesa 1v1](sb-33/partite/screens/q1v1-waiting-A-844x390.jpg), [1v1 turno 4](sb-33/partite/screens/q1v1-turn4-A-1366x768.jpg), [esito 1v1](sb-33/partite/screens/q1v1-outcome-A-844x390.jpg), [hub col Maestro](sb-33/partite/screens/q1vcom-base-maestro-hub-A-844x390.jpg), [Avanzato contro Maestro](sb-33/partite/screens/q1vcom-avanzato-maestro-turn4-A-844x390.jpg), [FFA turno 3](sb-33/partite/screens/qffa-turn3-A-844x390.jpg), [esito FFA](sb-33/partite/screens/qffa-outcome-A-1366x768.jpg), [editor](sb-33/partite/screens/editor-deck-A-844x390.jpg), [mazzo salvato](sb-33/partite/screens/editor-saved-A-1366x768.jpg), [scelta del mazzo](sb-33/partite/screens/open-dialog-A-844x390.jpg), [open](sb-33/partite/screens/open-turn4-A-1366x768.jpg).

**Primo giro della FFA fallito per lo script**, non per il gioco: contava i posti prima che la coda ne avesse uno; editor e open sono caduti a cascata. Script corretto, le tre partite rigiocate a entrambe le misure, tutte verdi (il JSON tiene i due giri).

### Cosa nota un giocatore

1. **Rifiuto in inglese:** «Rifiutata: cant be cast with current resources», in 7 partite su 22. Le carte non pagabili sono attenuate ma si possono ancora scegliere e confermare (O11, voluto): lo script le sceglie a caso. Il testo inglese è noto dal [client C1](../client-c1-report.md) (da decidere in C2 o C4, mai deciso).
2. **Pannello d'esito a 844×390** sopra la sede avversaria e il nome del personaggio ([cattura](sb-33/partite/screens/q1v1-outcome-A-844x390.jpg)); rinviato a C4 dal client C1.
3. **Esito della FFA dopo l'eliminazione**, testo tecnico: «Risolti 7 turni fino al turno 14: valori finali della vista. L'ultimo turno è in «Ultimo turno».»
4. Console: «Permissions policy violation: unload» (già in SB-31) e avvisi di PixiJS «BindGroup … destroyed while still bound»; nessun errore di pagina.

Nient'altro di confuso nelle catture: hub, livelli, coda FFA, editor col conteggio «Regolari 20 / 20 · legate 2 / 2 · ultima risorsa ✓», scelta del mazzo e tavolo leggibili a entrambe le misure.

## Correzioni

Nessuna. I difetti trovati chiedono una scelta (ordine dell'orchestratore, testo dei rifiuti, pannello d'esito) o una diagnosi più lunga (R29, R31): registrati sotto, non corretti.

## Registrato e non corretto

- Registro dei rossi: **R29**, **R30**, **R31** nuove; note a R2, R17, R26 ([rossi-noti.md](../rossi-noti.md)).
- `VerifyAll`: `Test` prima di `Build` legge un `dist/` vecchio.
- Banco vivo: il rapporto scrive il percorso assoluto della fixture, quindi l'impronta dipende dalla macchina.
- Le quattro osservazioni del giocatore sopra.

## Cosa resta aperto

Ogni voce con la fonte e una proposta. Decide il proprietario.

| Voce | Fonte | Stato | Proposta |
|---|---|---|---|
| Q3 Anticipare il bot | [piano](../../set-base-plan.md#decisioni-ancora-aperte) | superata da SB-30a e SB-30b (D211, D237) | **Chiudere** |
| Q4 Deckbuilder O15, O16 | piano; [D196](../../set-base-decisioni.md#decisioni-del-proprietario) (1) | O15 e parte di O16 in SB-31; il resto con O17 | **Chiudere** nel piano; il resto alla [roadmap del client](../../client-roadmap.md) |
| Q5 Numero massimo di giri | piano | applicata in SB-20 e SB-21 | **Chiudere** |
| Q8 Report del server in «Ultimo turno» | piano | mai richiesto da una prova umana | **Chiudere** come «resta com'è» |
| Q10 «×1,5» visibile | piano | il client mostra stato e gettone, non l'impatto amplificato | **Spostare** al client come osservazione |
| Q11 Sergio e Duccio | piano; D105 | risolta in SB-17 e SB-18 | **Chiudere** |
| Q12 Persona fuori dal progetto | piano; D105 (1) | mai fatta | **Spostare** alle partite con gli amici dopo DE-1; oppure farla prima di chiudere, se il proprietario la vuole condizione |
| Difetti dei bot: Normale–Difficile 59,1%, Difficile di Celestina, «Posto Fisso», lista di Celestina a 19, prova alla cieca | D237 (3); D231; D211 (2); D234 (6); D236 (3) | noti | **Tenere** come difetti noti; un blocco nuovo sui bot solo se le partite con gli amici li fanno sentire |
| «Sta pensando» raro | D237 (3), D235 (2); R30 | noto | **Tenere**; se serve, un tempo minimo di comparsa nel client, e la sonda smette di esigerlo |
| Fastidi dell'editor | D202; D199 (21), (25) | rinviati | **Spostare** a O16, O17 del client (già lì) |
| Filtro e campo `set` | D199 (24) | rinviato | **Tenere** fino alla prima espansione |
| `sb31-f4-captures` a 844 | D230 (5) | limite noto | **Chiudere** come accettato |
| Rifiuto in inglese; pannello d'esito a 844; esito FFA tecnico | client C1; SB-33 | presenti | **Spostare** al client in un passo di rifiniture |
| R1, R4, R13, R23, R25 (750×292) | registro | aperti | **Tenere** fino al lavoro sul tavolo in verticale |
| R2, R7, R17, R31 (tempi sotto carico) | registro | aperti | **Tenere**; una corsa a macchina ferma prima di ogni chiusura |
| R3 (CLI nel contesto completo) | registro | aperto | **Tenere** |
| R18 (`controlla-nomi.py`) | registro | non diagnosticato | **Chiudere** dichiarando lo strumento storico, o diagnosticarlo in un passo di strumenti |
| R26, R29, R30 (strumenti) | registro | aperti | un passo di strumenti: `chips` che cerca il chip, `two` più veloce del clock, sonda senza obbligo di «sta pensando» |
| `VerifyAll` `Test` prima di `Build`; percorso nel banco vivo | SB-33 | nuovi | stesso passo di strumenti: `Build` prima di `Test`; percorso relativo nel rapporto del banco, poi riferimento rifatto |

## Non verificato

- Nessuna persona ha giocato: tutte le partite sono scritte, e nessuna su un telefono vero.
- `aim` e `layout` mai a macchina ferma: il carico esterno è rimasto per tutta la giornata.
- R31 non rilanciata.
- Il riferimento `ca131721` del banco vivo non riprodotto su questa macchina: provata solo l'identità fra base e HEAD.
- L'impressione di un giocatore sul ritmo e sulla difficoltà: le mosse casuali non la misurano.

## Domande

1. Le proposte della tabella [Cosa resta aperto](#cosa-resta-aperto) vanno bene così, voce per voce?
2. Q12: la prova con una persona fuori dal progetto è una condizione per chiudere, o va con le partite con gli amici dopo DE-1?
3. Rifiuto in inglese, pannello d'esito a 844×390 ed esito tecnico della FFA: un passo di rifiniture del client, o restano come sono?
4. Un passo di strumenti (R26, R29, R30, ordine di `VerifyAll`, percorso del banco vivo), o si tengono come rossi noti?
5. Il banco vivo: si accetta l'identità fra base e HEAD su questa macchina al posto dell'impronta registrata?
6. **Il Set Base si può chiudere?**
