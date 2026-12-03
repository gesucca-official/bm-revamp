# SB-33m — memoria del client: chi trattiene i `GraphicsContext`

Blocco del client deciso con [D239](../../set-base-decisioni.md) (2), dopo la [Fase A di SB-33s](sb-33s-report.md#r29-evidenze).
Macchina **GESUCCA_PC_UFF**, riservata alle misure per tutto il blocco: nessun altro `java` o `node` di misura attivo, controllato
prima di ogni lotto. Base `fad182d` (main, 16 commit avanti a origin, nessun push). Commit del codice: `11be0aa`.

## Esito

**Esito della regia:** accettato il 3 dicembre 2026 ([D240](../../set-base-decisioni.md#decisioni-del-proprietario)): `heap-probe` resta manuale e `aree-protette.md` la chiede quando cambia come la scena crea o distrugge i nodi Pixi; il riuso dei nodi non si apre ora; la prova su un telefono vero resta del proprietario, prima delle partite con gli amici. La Fase B di SB-33s non girava su un'altra macchina, come scritto sotto: era finita su questa prima della base `fad182d`.

**Trovato e corretto nel nostro codice, senza toccare Pixi.** La scena distruggeva i nodi con `destroy({children:true})`. In Pixi
8.22 una `Graphics` distrugge il contesto che possiede solo se `destroy` riceve nessuna opzione oppure `context:true`. Il nostro
`{children:true}` lasciava quindi vivo il `GraphicsContext` di ogni `Graphics` ridisegnata. Il contesto restava registrato nella
`GCManagedHash` del `GraphicsContextSystem` del renderer, insieme alla sua geometria `GpuGraphicsContext`. Il collettore di Pixi lo
scarica solo dopo 60 s inutilizzato (controllo ogni 30 s). Una partita della sonda dura 30–45 s, quindi in pratica non lo libera
mai. Ora la scena distrugge con `{children:true,context:true}` (nuovo `client-web/src/dispose.ts`).

L'heap dopo GC resta piatto: **da −0,2 a +0,6 MB per turno dopo il turno 3, con 20–34 MB per tutta la partita, in 6 corse su 6.**
Prima andava da 54 a 175 MB per turno per chi gioca, fino a 3,6 GB. La scena, le animazioni e la disposizione non cambiano: si
distrugge solo ciò che è già fuori dalla scena. I fotogrammi non peggiorano.

Stato per tappe: *diagnosi* chiusa (istantanee T2/T5, percorso sotto); *modifica* in `11be0aa`; *verifiche* sotto.

## Diagnosi

Sonda nuova [`client-web/tools/heap-probe.mjs`](../../../client-web/tools/heap-probe.mjs), derivata da quella di SB-33s. Applica
patch di sola misura a una copia temporanea di `verify-ffa.mjs`, che resta intatto. Gioca lo scenario `two` (A e B umani più tre
computer). Al primo stato letto di ogni turno fa un GC forzato, poi registra l'heap usato e i fotogrammi p50/p95 del turno. Legge
solo attraverso la proiezione senza `stats` della verifica, quindi non tocca mai `stats`.

- **Riproduzione su HEAD**, 1366×768: A passa da 326 MB al turno 3 a 2.205 MB al turno 19 (118 MB/turno). Chi viene eliminato e
  guarda la partita resta quasi piatto (B: 8 MB/turno): cresce chi ridisegna mano e tavolo a ogni turno.
- **Istantanee** dell'heap, prese dalla sonda (`PROBE_SNAP=2,5`) su una build non minificata della stessa base, così i nomi delle
  classi sono leggibili. Sono di B, ancora in gioco, ai turni 2 (234 MB) e 5 (624 MB). L'analizzatore, a flusso perché i file
  arrivano a 1 GB, è in [sb-33m/analyze-heapsnapshot.mjs.txt](sb-33m/analyze-heapsnapshot.mjs.txt). Le istantanee restano in
  `%TEMP%\sb33m\runs\diag-snap2` (0,3–1 GB l'una).

| Istantanea | `GraphicsContext` | trattenuti solo dalla hash di Pixi | con una `Graphics` viva | `BatchableGraphics` |
|---|---|---|---|---|
| B, turno 2 | 12.061 | 11.693 | 368 | 94.222 |
| B, turno 5 | 31.366 | 31.013 | 353 | 263.577 |

**Percorso di ritenzione** (lo stesso per 31.238 contesti su 31.366 al turno 5; dettagli in
[sb-33m/heap-B-T5.retainers.txt](sb-33m/heap-B-T5.retainers.txt) e [T2](sb-33m/heap-B-T2.retainers.txt)):

`(GC roots)` → `Window.__bm` → chiusura `measureEnd` → `TableScene` → `.app` (`Application`) → `.renderer` (`WebGLRenderer`) →
`.graphicsContext` (`GraphicsContextSystem`) → `._managedContexts` (`GCManagedHash`) → `.items[uid]` → `GraphicsContext` →
`._gpuData[renderer]` (`GpuGraphicsContext`: batch e geometria).

Righe di codice:

- **Nostro:** `client-web/src/scene.ts` di `fad182d`, righe 751 (`retired…forEach(c=>c.destroy({children:true}))`: ogni
  ridisegno di `world`, il caso principale), 727 (`fx` a fine sequenza), 499 (fantasma del trascinamento), 693 (misura delle
  facce) e 796 (uscita dalla scena).
- **Pixi 8.22, invariato:** `node_modules/pixi.js/lib/scene/graphics/shared/Graphics.mjs:146–150`. Il contesto posseduto si
  distrugge solo con `!options`, altrimenti solo con `context === true`. Poi `GraphicsContextSystem.mjs:164`
  (`_managedContexts.add(context)` in `_initContext`, chiamato da `updateGpuContext`, dove SB-33s vedeva le allocazioni) e
  `utils/data/GCManagedHash.mjs:19` (`items[uid] = item`). La hash rilascia il contesto solo al suo `unload`, cioè quando il
  contesto viene distrutto o quando il collettore di Pixi (`GCSystem`, `gcMaxUnusedTime` 60 s) lo trova inutilizzato.

**Non è una patch né un aggiornamento della libreria** (nessuno STOP): Pixi documenta l'opzione `context`, e la correzione sta tutta
nel modo in cui la nostra scena la chiama.

## Cosa cambia

- `client-web/src/dispose.ts` (nuovo): `DISPOSE={children:true,context:true}` e `dispose(node)`. Il commento spiega il motivo
  con il riferimento alla riga di Pixi.
- `client-web/src/scene.ts`: i cinque `destroy({children:true})` diventano `dispose`. Ogni `Graphics` della scena possiede il proprio
  contesto (`new Graphics()`, mai un contesto condiviso), quindi distruggerlo insieme è sempre corretto. Le texture non si toccano:
  `context:true` non implica `texture`, come prova un test.
- `client-web/tests/dispose.test.ts` (nuovo, 5 test, Pixi in Node).
- `client-web/tools/heap-probe.mjs` (nuovo), con la sua riga nel README del client.

Nessun atteso, soglia o limite esistente cambiato.

## Misure prima e dopo

Sulla stessa base `fad182d`, entrambe le build fatte fuori dal repository da `git archive`: **prima** = base, **dopo** = base più
`scene.ts` e `dispose.ts` di questo blocco. Ordine alternato (corsa i → misura → arm). Soglia della sonda: crescita media dopo il
turno 3 entro 5 MB/turno, almeno 15 turni visti. **Tutte le 12 corse sono dichiarate**: tutte con la verifica verde e almeno 16
turni. Righe per turno e per giocatore in [sb-33m/corse.json](sb-33m/corse.json).

| Arm, misura (ultimo turno delle 3 corse) | Heap dopo GC al turno 3 | All'ultimo turno | Crescita per turno, A e B | Esito sonda | Fotogrammi p50 / p95 in gioco, ms |
|---|---|---|---|---|---|
| Prima, 1366×768 (T16, T21, T16) | 185–485 MB | 229–3.632 MB | 3,4\*–175 | OVER ×3 | 8,4 / 41,7 (33–42) |
| Prima, 844×390 (T21, T18, T19) | 244–440 MB | 1.180–2.640 MB | 62–138 | OVER ×3 | 8,4 / 43,8 (33–50) |
| **Dopo, 1366×768** (T17, T21, T16) | 20–25 MB | 19–32 MB | **0,0–0,6** | OK ×3 | 8,4 / 33,4 (25–38) |
| **Dopo, 844×390** (T16, T18, T16) | 21–25 MB | 22–30 MB | **−0,2–0,5** | OK ×3 | 8,4 / 27,1 (25–38) |

\* B eliminato al turno 2 della prima corsa: da lì guarda e non ridisegna la mano. A, nella stessa corsa, cresce di 54 MB/turno.

- **(5) Fotogrammi:** p50 uguale (8,4 ms, Edge senza finestra a 120 Hz). Il p95 dei turni giocati scende da 42–44 a 27–33 ms
  (mediana delle mediane per giocatore), perché il GC lavora su un heap 50–100 volte più piccolo. Nessun peggioramento.
- La crescita residua di 0,3–0,6 MB per turno di chi gioca è dentro la soglia. Torna con i dati diagnostici della scena
  (`stats`, circa 11 KB per turno secondo SB-33s) e con le viste ricevute che la verifica conserva. Non l'ho attribuita oltre.

## Controllo di regressione (3)

- **Test unitario** `dispose.test.ts`: `dispose` distrugge i contesti di tutte le `Graphics` del sottoalbero, anche annidate. Lascia
  intatte le texture condivise e i `Text`. In `scene.ts` nessun `destroy` con opzioni fuori da `dispose`, e i cinque punti passano da
  `dispose`. Un test documenta anche il comportamento vecchio di Pixi (con `{children:true}` i contesti restano vivi).
  Mutazioni in copia (`%TEMP%\sb33m\mtree`): **M1** `DISPOSE` senza `context` → rosso (test 1); **M2** fantasma di nuovo con
  `destroy({children:true})` → rosso (test 4); **M3** `retired` di nuovo con `destroy({children:true})` → rosso (test 4). Con il
  codice corretto: 5 verdi.
- **Soglia della sonda:** sulla build con M1, a 1366×768, A va da 395 a 1.931 MB (110 MB/turno) e B da 408 a 2.704 MB (164):
  OVER, uscita 1 ([sb-33m/mutazione-m1.json](sb-33m/mutazione-m1.json)). Sulla base: OVER in 6 corse su 6; dopo: OK in 6 su 6.

## Verifiche

Eseguite su un'esportazione pulita di `11be0aa` (`git archive`). Il working tree contiene modifiche non committate di un altro
filone (`client-web/src/career/board.tsx`, `client-web/tests/career-verify.mjs`), che non ho toccato né incluso.

| Verifica | Esito |
|---|---|
| `git diff --check` | pulito |
| `python scripts/check-rules.py` | verde |
| `Test` (`npm run test`) | 473/473 verdi |
| `Build` | verde |
| `Size` (con `BM_OUT` fuori dal repository; `docs/reports/client-c2/size.json` non toccato) | `limitsPass` e `ceilingsPass` veri; JS gzip 404.344 contro 404.330 byte della base (+14) |
| `VerifyFfa`, `VerifyAim` a 1366×768 e 844×390; `Verify` a 1366×768, 844×390 e 1920×1080 | tutte verdi (uscita 0, nessun errore di pagina; [sb-33m/verifiche-playwright.txt](sb-33m/verifiche-playwright.txt)); `Verify` contro lo stesso jar su un database temporaneo con gli account di prova |
| `heap-probe` sulla base e sul commit nuovo (strumento nuovo, «strumenti condivisi») | base OVER 6/6, nuovo OK 6/6, stessa partita e stessi controlli di `verify-ffa` |

`python scripts/check-links.py`: 552 file, 0 link rotti.

Rossi: nessuno. `VerifyLayout`, `VerifyResolution` e la matrice `VerifyAll` non sono state eseguite. La correzione non tocca disposizione, geometria o risoluzione, ma la matrice resta da eseguire se la regia la chiede per questa tappa.

## Per le altre macchine

`heap-probe.mjs` è nuovo e non cambia nessun verificatore. Si appoggia al testo di `verify-ffa.mjs` (cinque ancore). Se la Fase B
di SB-33s cambia quelle righe, la sonda si ferma con «patch matched N times» e non misura niente di sbagliato: basta riallineare
l'ancora. Le istantanee (`PROBE_SNAP`) bloccano la pagina per 5–15 s e vanno usate solo in corse di diagnosi.

## Non verificato: telefono vero

Non posso usare un telefono. **Il proprietario deve controllare** con `run.ps1 -Task Physical`, su iPhone e/o Android, una partita
FFA o 1v1 lunga, di circa 15 turni, giocata davvero fino all'esito:

1. la partita arriva all'esito senza ricaricarsi, senza schermo bianco o nero e senza perdere il contesto WebGL (prima della
   correzione una partita lunga poteva esaurire la memoria del telefono);
2. animazioni, trascinamento con freccia e fantasma, e pannello d'esito uguali a prima (nessuna differenza visibile attesa);
3. se c'è un Mac con Safari o un Chrome con debug remoto Android: la memoria della scheda resta stabile fra i turni 3 e 15.

## Scelte prese

- La sonda misura a ogni cambio di turno visto da A o da B, anche durante la visione dopo l'eliminazione. Così una partita conta
  fino all'esito anche se l'umano esce presto. Esito INCONCLUSIVE (uscita 3) sotto `PROBE_MIN_TURNS`, come la sonda dei livelli di
  R30.
- Correzione nel solo punto di distruzione e non nel ritmo dei ridisegni: ridisegnare meno avrebbe cambiato il tempo di disegno, e
  serve solo se il proprietario vuole anche il tempo di CPU (domanda 2).
- Nessuna voce nel registro dei rossi noti: non c'è un rosso nuovo che non abbia corretto.

## Domande

1. Basta la sonda manuale (`heap-probe`, circa 40 s a corsa), o va aggiunta a `VerifyAll`? È uno strumento condiviso, e SB-33s
   Fase B sta cambiando `verify-all*.mjs` su un'altra macchina: se sì, serve un passo a parte.
2. Ogni ridisegno crea centinaia di `Graphics`: circa 6.000 contesti per turno a chi gioca, ora liberati subito. Il tempo di CPU
   dei ridisegni non è peggiorato, ma su un telefono lento si può valutare un passo di rifinitura che riusi i nodi invece di
   ricrearli. Lo apriamo?
