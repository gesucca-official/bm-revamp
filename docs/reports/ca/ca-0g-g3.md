# CA-0g, fase G3 — Banco della fluidità nel client

2 dicembre 2026, passo diretto. **Esito: G3 fatta e accettata il 2 dicembre 2026 ([DC18](../../ca-plan.md#decisioni)).** `CareerBench` registra la scena della «prova» a 1366×768 e
390×844, CPU 1× e 4×: due giri sulla stessa build, **zero difetti visibili**; il ritratto nascosto apposta per un fotogramma è rilevato in
quattro giri su quattro. `src`, `tests`, `public` e `career-assets` intatti.
[Proposta](ca-0g.md), [G2](ca-0g-g2.md), [DC17](../../ca-plan.md#decisioni).

## Cosa cambia

- **[career-bench.mjs](../../../client-web/tools/career-bench.mjs)** (nuovo): porting di
  [banco.mjs](../../../prototipi/carriere/strumenti/banco.mjs). Stessi difetti e stesse soglie: lungo oltre 50 ms; vuoto; lampeggio A-B-A
  (18 e 0,35); salto oltre il 3% dell'altezza (fotogrammi fino a 40 ms); velo oltre 200 celle su 64×96, sagoma allargata di tre celle.
  Anteprima propria su 4322, ospite, nessun server di gioco.
- **`run.ps1`**: compito `CareerBench` (build accesa, banco, build standard in `dist` comunque vada il banco) e il suo nome nella
  riga dell'interruttore. **README**: sezione propria.
- **Adattamenti a G2:** un ritratto è visibile se una sua tela ha misura, opacità e visibilità; immagine da `data-src`, sagoma dal
  derivato; chi esce è `career-portrait-leaving`. `data-moving` vale «yes» anche per gli scorrimenti, che il prototipo guardava:
  si esclude solo l'ingresso (fino al primo «no», o alla sua durata dal cast). Le dissolvenze fra espressioni si leggono dalle tele.
- **Iniettati dallo strumento:** fondo grigio (stile) e difetti di prova (`BM_DEFECT=1`).

## Giri

Build accesa di tutti e tre i giri: 55 file, SHA-256 `4205015a…`. Nessun processo Java, nessun'altra verifica; carico della CPU
prima dei giri 1 e 2: 34% e 30% (Edge del proprietario aperto). Ogni giro pochi minuti su 15 di budget.

| Giro | Formato e CPU | Lunghi (a parte) | Vuoti | Lampeggi | Salti | Veli (peggiore) |
|---|---|---:|---:|---:|---:|---:|
| 1 | 1366×768, 1× | 2 | 0 | 0 | 0 | 0 (14 celle) |
| 1 | 1366×768, 4× | 5 | 0 | 0 | 0 | 0 (14) |
| 1 | 390×844, 1× | 0 | 0 | 0 | 0 | 0 (7) |
| 1 | 390×844, 4× | 4 | 0 | 0 | 0 | 0 (7) |
| 2 | 1366×768, 1× | 2 | 0 | 0 | 0 | 0 (14) |
| 2 | 1366×768, 4× | 4 | 0 | 0 | 0 | 0 (14) |
| 2 | 390×844, 1× | 0 | 0 | 0 | 0 | 0 (7) |
| 2 | 390×844, 4× | 6 | 0 | 0 | 0 | 0 (7) |
| 3, nascosto | 1366×768, 1× e 4× | 2 e 4 | **1 e 1** | 0 | 0 | 0 |
| 3, nascosto | 390×844, 1× e 4× | 0 e 4 | **1 e 1** | 0 | 0 | 0 |
| 3, lungo | 1366×768, 1× | **1** (117 ms) | 0 | 0 | 0 | 0 |
| 3, lampeggio | 1366×768, 1× | 0 | 0 | **1** | 0 | 0 |
| 3, salto | 1366×768, 1× | 0 | 0 | 0 | **2** (andata e ritorno) | 0 |
| 3, velo | 1366×768, 1× | 0 | 0 | 0 | 0 | **2** (365) |

Fra 1.500 e 1.800 fotogrammi per giro (p95 8 ms, schermo a 120 Hz), 350–460 fotogrammi dello schermo guardati su circa 1.000. I lunghi
dei giri 1 e 2 vanno da 50 a 83 ms (il JSON ne elenca al più cinque per formato). Evidenze in [ca-0g-g3/](ca-0g-g3/): JSON dei tre giri,
[il fotogramma col ritratto nascosto](ca-0g-g3/difetto-nascosto-v-1x.jpg), [il caso del velo](ca-0g-g3/caso-velo-o-1x.jpg).

**Il ritratto nascosto lo vede il rilevatore dei vuoti, non quello dei lampeggi:** un campione senza ritratti visibili toglie il fotogramma
dall'analisi dello schermo, come nel prototipo. Lo screencast il fotogramma lo contiene.

## Verifiche

| Verifica | Esito |
|---|---|
| Client `Test`, `Build`, `Size` (`BM_OUT`) | verdi: 447/447; JS gzip 404.263, totale 2.935.546, texture 48.700.568, come in G2 |
| `run.ps1` sulla base e sul nuovo | `Test`, `VerifyCareers` (tre misure, 34 mosse e 171 controlli ciascuna), `Build -Careers`, `CareerAssets -Quick`, `Build`, `Size`: stessi esiti; `dist` accesa (`a58c58f6…`) e standard (`6b0cd818…`) identiche fra le due |
| `CareerBench` | tre giri, sopra; `dist` standard alla fine (30 file, nessun asset delle carriere) |
| `git diff --check`, `check-links.py`, `check-rules.py` | nessuna segnalazione; nessun link rotto nuovo; regole verdi |

Gli altri compiti di `run.ps1` non sono stati lanciati: le loro righe non cambiano nel diff. Mutazioni sostituite dal giro con i
difetti, come chiede il prompt: un caso per ciascuno dei cinque rilevatori.

## Non coperto

- **Bocche (G4) e bacheca (G5, G6):** «non coperte» nel rapporto del banco, mai zero.
- **Il resto della «prova»:** si registra solo la prima scena (nodo A), come `scena-prova` del prototipo. Niente sprite, sfondi e varianti
  (nascosti dal grigio), altri nodi, cambio d'espressione dello stesso ritratto in scena, movimento ridotto, telefono vero.
- **Rilevatori su 4× e in verticale:** solo il vuoto è provato nei quattro formati; gli altri quattro a 1366×768, 1×.
- **Un ritratto che sparisce del tutto dal DOM** per un fotogramma non è un «vuoto», come nel prototipo.

## Scelte prese

- Il banco esce rosso con un difetto visibile, un giro non valido (Spazienzio non raggiunto, nessun fotogramma guardato, sagoma
  mancante, errore di pagina, richiesta al server) o un difetto di prova non rilevato; il prototipo usciva sempre verde. I lunghi non contano.
- Tocchi fino a Spazienzio (al più 40 invece di 14), così la scena arriva sempre in fondo.
- `CareerBench` ricompila da solo la build standard; `VerifyCareers` no, resta come era.
- Opzioni da ambiente (`BM_DEFECT`, `BM_BENCH`, `BM_OUT`, `BM_PORT`): nessun parametro nuovo in `run.ps1`.
- Prima dei tre giri, una prova breve di un solo formato (1366×768, 1×, senza difetto) per lo strumento: zero difetti.

## Per le altre macchine

Serve solo Edge, come `VerifyCareers`; porta 4322 libera, niente jar. I lunghi e la frequenza dipendono dalla macchina (qui 120 Hz):
si confrontano solo fra giri della stessa macchina.

## Riga proposta per la tabella delle aree (non scritta)

In «Carriere» o «Client web»: se cambiano la scena, i movimenti o i derivati delle carriere (`client-web/src/career/**`,
`client-web/career-assets/**`), `./client-web/run.ps1 -Task CareerBench` (misura **esclusiva**, da solo sulla macchina; nell'elenco delle
misure esclusive accanto a `VerifyAim` e `VerifyLayout`) — zero difetti visibili; i lunghi si riportano; bocche e bacheca «non coperte» fino a G4–G6.

## Domande

Nessuna.

## Decisione del proprietario

2 dicembre 2026, sulla revisione della regia: «Sì, accetta così». La regia ha letto strumento, `run.ps1` e JSON dei tre giri, controllato che
`src`, `tests`, `public` e `career-assets` non siano cambiati e che `dist` sia standard (30 file), rifatto client `Test` (447/447), strumento
`Test` (67/67) e `Check`, link e regole. Non ha rifatto `CareerBench`, `VerifyCareers` né `Size`. Correzioni della regia: il carattere di controllo
in `%TEMP%\bm-career-bench` del README del client, che `git diff --check` non vede; la riga della tabella delle aree.

## Stato del lavoro

- Diagnosi e modifica su `5ba723c`; checkout condiviso con CA-0f F2, i cui file non sono stati toccati.
- Turno esclusivo finito il 2 dicembre 2026 verso le 12:53, `dist` standard.
