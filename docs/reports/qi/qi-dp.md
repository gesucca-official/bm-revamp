# QI-Dp — Pulizia delle decisioni

Pulizia dei soli documenti, 5 dicembre 2026, sul perimetro della [revisione della regia di QI-D](qi-d.md#revisione-della-regia)
(via del proprietario: D27 della roadmap), con le risposte del proprietario [DC42](../../ca-plan.md#decisioni) (domanda 1) e
[D28](../../product-roadmap.md#decisioni-del-proprietario) (domande 2, 3 e 5). Esecutore: Opus, sessione avviata dalla regia.
Nessuna riga di registro cancellata, rinumerata o riscritta: cambiano solo le celle «Stato» (e, nel piano C4, la colonna che ne fa le
veci). Non toccati: regolamento, documenti di set, `docs/carriere/*.md`, `docs/economia/modello.md`, `docs/api.md`, codice. DC42 e
le decisioni di QI-D-T3 restano da attuare in CA-1m.

## Stato del lavoro

- **Fatto:** B3, B2 + B4 per i registri D, DC, E, DP (più la nota su D4 di C4), B5 (QI-D-C1…C11, regola QI-D-T2 nel metodo), B6 in
  parte (QI-R81, QI-R162). Ogni passo committato dopo `git diff --check` e `python scripts/check-links.py` verdi (575 file, 0 link
  rotti a ogni commit). Nessun push, nessun processo java o node.
- **Non fatto, per perimetro:** QI-R35, QI-R72, QI-R93 (restano a QI-3e); i dedotti senza prova (sotto).
- **In attesa:** revisione della regia.

## Commit

| Commit | Passo | File |
|---|---|---|
| `6b51c659` | B3 Set Base | `set-base-decisioni.md`, `set-base-in-vigore.md` (nuovo), `set-base-plan.md`, questo rapporto (bozza) |
| `82e4531a` | B2 + B4 registro D | `product-roadmap.md` |
| `14847f44` | B2 + B4 registro DC | `ca-plan.md` |
| `ed7273d1` | B2 + B4 registro E | `ec-plan.md` |
| `ea4a0a5b` | B2 + B4 registro DP | `de-plan.md` |
| `0d9b273b` | nota su D4 di C4 | `client-c4-plan.md` |
| `7aec971b` | B5 roadmap (C1–C5, C7, D28) | `product-roadmap.md` |
| `7a5e6483` | B5 resto (C6, C9–C11, DC42, QI-D-T2) | `client-roadmap.md`, `docs/README.md`, `set-base-plan.md`, `ca-plan.md`, `orchestrazione-lavoro.md` |
| `efa0fbb3` | B6, QI-R81 | `README.md`, `docs/README.md`, `aree-protette.md` |
| `2d3480d9` | B6, QI-R162 | `architecture.md`, `data-model.md`, `technical-debt.md`, `implementation-status.md`, `feature-inventory.md`, `overview.md`, `rules-conformance.md` |
| `c1863643` | QI-D-T2, citazioni ambigue | `product-roadmap.md` (D9 di C4), `CONTRIBUTING.md` (D16 di C4) |
| (questo) | rapporto | `docs/reports/qi/qi-dp.md` |

## Stati scritti

| Registro | Certi (da QI-D) | Da decisione del proprietario | Dedotti, «da confermare» | Righe |
|---|---|---|---|---|
| Set Base | 26: D1, D33, D34, D50, D59, D60, D61, D65, D73, D79, D103, D105, D106, D107, D112, D114, D115, D116, D134, D155, D161, D167, D184 (punto 1), D191, D198, D231 | D39 (D28 (3) della roadmap) | — | più D90, correzione formale della convenzione |
| D, roadmap | 8: D1, D8, D9, D10, D13, D20, D23, D24 | D3 (D28 (1)) | D25 (punto 3, da DC39) | 28, colonna nuova |
| DC, carriere | 6: DC1, DC5, DC9, DC17, DC32, DC40; DC12 per la parte `Mazzo` | DC12 e DC27 (eccezione del tutorial, DC42) | DC4 (prova: `ca-plan.md:179`, piano di CA-1 approvato con DC40) | 42, colonna nuova |
| E, economia | 6: E1, E4, E5, E8, E9, E11 | — | — | 14, colonna nuova |
| DP, deploy | — | DP1, DP2, DP3 (D28 (1), (2)) | — | 8, colonna nuova |
| D di C4 | D4 (regola dei font in DC11 (5)) | — | — | colonna «Se si rimanda» |

In tutto: **47 stati certi** (26 + 8 + 7 + 6) contando DC12 una volta, **6 righe** da decisioni del proprietario (D39, D3, DC27,
DP1, DP2, DP3; DC12 ha anche la parte DC42), **2 dedotti** con la prova nel rapporto (D25, DC4), 1 correzione formale (D90), 1 nota nel
piano C4. Le righe senza rilievo hanno «in vigore», come nel registro del Set Base.

## Pagine «in vigore» e convenzioni

- **Set Base:** pagina nuova [set-base-in-vigore.md](../../set-base-in-vigore.md) (troppo lunga per la testa di un registro da 254 KB),
  per tema, dalla bozza di QI-D; puntata dalla testata del registro, dal piano (al posto dell'elenco fermo a D150) e dall'indice.
- **Roadmap, DC, E, DP:** sezione «Decisioni in vigore» subito sopra ciascun registro, dalla bozza di QI-D aggiornata con DC42 e
  D28; ogni registro ha ora un paragrafo che spiega la colonna «Stato».
- **Metodo:** in «Decisioni e deviazioni» la regola «il registro si dice sempre» (QI-D-T2) e quella delle «Decisioni in vigore» in testa
  a ogni registro, aggiornate nello stesso commit (D27 (2)).

## Documenti corretti

| Rilievo | Dove | Correzione |
|---|---|---|
| QI-D-C1 | roadmap, CA-1 | DC41 e DC42 al posto di «computer Normali senza copione» |
| QI-D-C2 | roadmap, EC | jolly e valuta forte come E10 (1), E11 (2) e modello 1.0, §2 |
| QI-D-C3 | roadmap, CA-5 | mazzo di prova completo, modello 1.0, §3 |
| QI-D-C4 | roadmap, «Ordine proposto» | tolto il limite dei due filoni (D28 (2)); la regia tiene «Filoni attivi» e le Ripartenze. Il metodo non conteneva la regola |
| QI-D-C5 | roadmap, hosting e domande 1 e 7 | host da scegliere e costo da rivedere (D28 (1), DP8); domanda 1 chiusa col modello 1.0, §3 |
| QI-D-C6 | indice (C3), roadmap del client | prova umana del ritmo alle partite con gli amici (D1 di C5); voci «Lingua e audio» e «Organizzazione» segnate decise |
| QI-D-C7 | roadmap, testa, CA-0, revisioni | versione 10 (QI-3a e CA-0 chiuse, D26–D28), CA-0 chiusa (DC38) |
| QI-D-C8 | `set-base-plan.md` | elenco sostituito dal rimando alla pagina «in vigore»; «D1–D150» → «D1–D241» |
| QI-D-C9 | Ripartenza del Set Base | riga «Da fare» (FFA a tre, QI-R41, nomi degli starter), cinque decisioni da leggere; «soglia minima (D95)» → criteri di D161 (2) |
| QI-D-C10 | Ripartenza CA | data, frase dei modificatori (`Mazzo` in CA-1m), DC42, registro DC1–DC42 |
| QI-D-C11 | indice | `open-questions.md` come «Decisioni della base (storiche)» |
| QI-R81 | `docs/README.md`, `README.md`, `aree-protette.md:15` | Set Base 1.0.6, piano del Set Base chiuso, C0–C5 chiuse, D1–D28 della roadmap; README con le cartelle mancanti, il client web per giocare, C5 chiusa, decisioni nei registri; esempio dell'area non classificata |
| QI-R162 | sette documenti tecnici | riquadro «Documento storico» in testa; l'indice non dice più che hanno «una sintesi corrente» |

## Non applicato, e perché

1. **La convenzione «punto n» di QI-D** («è quello della riga superata») contraddice il registro: quasi tutti gli stati esistenti
   (D8, D54, D63, D92, D94, D101, D149…) e tutti gli stati proposti da QI-D stesso («D104 (punto 4)», «D118 (punto 6)», «D145 (punto 1)»,
   «D236 (punto 3)») citano il punto della riga **che supera**. Ho fissato in testata questa convenzione, con la regola di scrivere per
   esteso il punto della riga superata quando serve, e corretto l'unico stato fuori regola, D90. **D92 e D94 non cambiano**: con la
   convenzione del registro sono già giusti. Se la regia preferisce la proposta di QI-D, vanno riscritti molti stati, non tre.
2. **Dedotti senza prova** restano nel rapporto QI-D per il proprietario: Set Base D16, D22, D25, D29, D35, D38, D51, D52, D61
   (binding), D66, D69, D184 (punto 5) e quelli di D81–D241 segnati «dedotta»; D14 della roadmap (QI-D non propone uno stato).
3. **QI-D dice «DC2, DC3… esaurite con CA-0»**, ma la sua bozza «in vigore» le elenca vive (strumento in TypeScript, prototipo
   utilizzatore): ho seguito la bozza, Stato «in vigore».
4. **Stato di D73**: QI-D propone «resta regola del playground»; verificato in `regole-playground.md:37` (RP-3) prima di scriverlo.
5. **`rules-conformance.md`** si ferma all'8 novembre (regolamento 1.13), non a ottobre: il suo riquadro dice questo.
6. **Pagina «in vigore» del Set Base:** costruita dalla bozza di QI-D, che chiede di rileggerla «riga per riga» contro il registro.
   Ho tolto le righe di processo, quelle superate e quelle con numeri di taratura (la fonte è il file del set), e controllato sul registro
   le righe toccate da uno stato; non ho riletto per intero le 241 righe. Una rilettura completa resta utile alla regia del Set Base.
7. **QI-D-C6:** la sezione «Decisioni ancora aperte» della roadmap del client non è rinominata (l'ancora è citata); una riga in testa
   dice che le voci decise lo dicono.
8. **QI-D-T2** è applicato solo alle citazioni ambigue che QI-D elenca (roadmap «D9 rivista», `CONTRIBUTING.md` «D16», indice «D4» e
   «D30, D40, D42»); non ho fatto una ricerca su tutti i documenti.

## Note per la regia

- La testata della roadmap dice versione 10; l'indice («Stato corrente», aggiornato al 4 dicembre) non è stato toccato oltre le righe
  di QI-R81 e QI-D-C6, C11.
- `aree-protette.md` cambia solo nel testo di esempio della regola 4, nessuna protezione.

## Revisione della regia

Letta il 5 dicembre 2026 sui commit `6b51c659`…`c36be15a`. **Consegna accettata.**

- **Perimetro:** solo documenti; fuori da `docs/`, il solo `CONTRIBUTING.md` per nominare il registro di D16 del piano C4 (QI-D-T2).
- **Nessuna riga persa:** le righe dei registri sono le stesse prima e dopo (roadmap 28, DC 42, E 14, DP 8, Set Base 241). Ho controllato
  a campione che cambi solo la cella «Stato» (DC32: «punto 4 superato da DC33»).
- **Controlli:** `git diff --check` pulito, 575 file e 0 link rotti.
- **Convenzione «punto n»:** la scelta dell'esecutore è giusta. Il punto citato è quello della riga che supera, come già fanno gli stati
  esistenti; QI-D aveva proposto il contrario per una svista.
- **Resta fuori, come previsto:** QI-R35, R72 e R93 vanno a QI-3e; i dedotti senza prova restano nel rapporto di QI-D.
