# CA-0g, fase G6 — Bacheca viva

**G6 fatta il 3 dicembre 2026; STOP 2 sul banco chiuso dal proprietario: «Accept G6 as is».** `CareerBench` è rosso su questo portatile sia per la base sia per G6. L'indagine chiesta dal proprietario («Investigate here») non trova cause in G6. Resta la revisione della regia. Il turno esclusivo è stato dato dal proprietario il 3 dicembre 2026 («Yes, run them», poi «Yes, install it» per `sharp`). Esiti:

- `VerifyCareers` verde nei sei giri;
- `Build` e `Size` verdi con e senza carriere;
- `dist` standard identica alla base su 30 file;
- sonda del tocco nel nodo D: base 8/8, G6 0/8; col clic 0/3 in entrambe;
- catture affiancate fatte;
- banco: la bacheca è senza difetti visibili; la prima scena a CPU 4× dà veli in circa un giro su tre sia sulla base sia su G6 ([STOP 2](#stop-2-il-banco-su-questo-portatile)).
Base: `main` locale a `48e1ee4`, che contiene `f4057ba`; `origin/main` senza commit in più. Lavoro nel checkout `C:\_simone\claude\bm-revamp-on-laptop`, perché `E:\bm` qui non esiste. SB-33r ha cambiato sorgenti standard dopo `f4057ba`, quindi la `dist` si confronta con `48e1ee4`.

## Cosa cambia

### Il movimento della bacheca (punto 1)

`client-web/src/career/board-motion.ts` porta le funzioni di `prototipi/carriere/src/movimentiBacheca.ts` con gli stessi tempi e gli stessi semi. Sono funzioni pure, provate punto per punto contro il prototipo stesso, che il test importa. I tempi sono:

- post-it: si stacca da 0,5 s e ci mette 1,5 s;
- spillo «sei qui»: parte a 1,0 s e viaggia per 1,1 s;
- cerchio dell'evidenziatore: tracciato in 0,4 s;
- lettera: si allenta dopo 4 s di quiete, trema 2,4 s, cade in 0,9 s e torna al suo posto in 0,3 s.

Generatore Mulberry32, lo stesso `caso` del prototipo. `board-live.tsx` tiene fermo il disegno di G5 e mette su uno strato vivo fili, puntine, evidenziatore e pezzi in movimento, con un solo ciclo `requestAnimationFrame`; i fili si ridisegnano a 30 Hz e oscillano solo i 16 più corti. Portati: fili che oscillano (un tocco sul feltro li scuote), spillo in viaggio con la vecchia puntina che scivola e i fili ripresi che penzolano, cerchio, post-it che si stacca, angolo che si solleva, mosca (al tocco scappa o resta schiacciata), strappi delle fasi I–K.

**La lettera allentata.** Trema, cade sul bordo della cornice e si trascina indietro, col mouse o col dito. Rimetterla a posto chiama l'achievement esistente `al-suo-posto` con l'azione già presente: niente server, niente nuovi achievement. Il pulsante trasparente «Rimetti la lettera al suo posto» sta sopra la lettera caduta. Dalla tastiera, o da una tecnologia assistiva, Invio la rimette senza trascinarla.

**Cosa ricorda la bacheca.** Per ogni giocatore e versione della carriera, nel `localStorage`, la bacheca ricorda dov'era lo spillo, quali post-it c'erano, la lettera caduta, quante lettere sono state rimesse e quali nodi erano chiusi. È questa memoria che fa muovere la bacheca alla riapertura. «Ricomincia da capo» la cancella.

**Fermo mentre si legge.** L'orologio si ferma mentre un cartoncino o la legenda sono aperti e mentre la lettera è tenuta in mano (`data-motion=still`). Si ferma anche l'animazione CSS del cerchio.

**Movimento ridotto.** Tutto è fermo e già nello stato finale: niente viaggio, niente stacchi, niente strappi in corso, niente mosca né angolo. Vedi [scelta 4](#scelte-prese) per la lettera.

### Continua verso, Entra e tocco nel nodo D (DC22)

**(1)** Il pulsante primario «Continua verso ‹titolo›» porta al primo nodo disponibile, come `disponibili[0]` del prototipo. In orizzontale sta fra i comandi, in verticale sotto la bacheca. Il cartoncino di un nodo disponibile ha «Entra». Toccare un nodo apre sempre il suo cartoncino e non entra più direttamente.

**(2)** Il doppio azionamento al nodo D veniva da `PressButton`, che conferma il tocco al rilascio del dito. Il pannello cambiava prima del clic nativo del browser, e quel clic finiva sul pulsante comparso sotto il dito: «Vinci» seguito da «con Mara…». La correzione minima è usare il pulsante nativo, che conferma solo col clic, nei pannelli della scena che si sostituiscono a quello toccato e sulla bacheca. I pannelli sono «Vinci», «Perdi», «Ritenta», «Nuovo giro», le scelte e i giocatori. Riguarda solo `screens.tsx`: la cadenza delle bocche e la scena di G2–G4 restano invariate. Il test «DC22 (2)» fallisce se un `PressButton` torna su quei comandi (mutazione M8).

### Strumenti e prove

- `tests/career-board-motion.test.ts`: 10 prove contro il prototipo (tempi, fili, viaggio, post-it, strappi, evidenziatore, lettera su ogni bacheca delle due tracce, angolo, mosca, apertura, memoria, DC22 (1) e (2)).
- `tools/career-bench.mjs`: la bacheca è ora coperta. Si entra dal pulsante o dal cartoncino. Si aggiungono quattro giri «bacheca-prova» (1366×768 e 390×844, 1× e 4×), che registrano la bacheca dopo il nodo A e dopo il nodo B, mai le scene in mezzo. Valido se si vedono lettera caduta, post-it che si staccano e spillo in viaggio. Sulla bacheca, come nel prototipo, contano i fotogrammi lunghi (gli altri rilevatori guardano i ritratti).
- `tests/career-verify.mjs`: si entra da «Continua verso» o da cartoncino ed «Entra». La prima apertura rimette la lettera in posto: trascinandola col mouse o col dito, oppure con Invio se il movimento è ridotto. Il test controlla anche l'achievement e il pulsante verso il primo nodo disponibile di `statiMappa`.
- `tests/career-browser.mjs`: si entra dal cartoncino; la lettera si rimette con Invio.
- `tests/career-touch-probe.mjs`, nuova: la sonda di G5 riscritta nel repository, perché in G5 non era stata salvata. Usa Edge col tocco a 390×844, la seconda traccia fino al passo 12 e il nodo D. Fa 8 tap e 3 clic, ciascuno in un contesto nuovo, ed esce con 0 solo con 0/8 e 0/3.
- `tests/career-board-captures.mjs`, nuova: prototipo e G6 affiancati nello stesso stato (prima apertura e dopo il nodo A) a 1366×768 e 390×844, più un foglio di fotogrammi della bacheca G6 in movimento (il video richiederebbe `ffmpeg` di Playwright).

## Verifiche fatte

- Client `Test` a interruttore spento e acceso: 488/488 in entrambi i casi (45 prove carriere).
- `tsc --noEmit` verde e `git diff --check` pulito.
- `python scripts/check-links.py`: 554 file, 0 link rotti.
- `python scripts/check-rules.py` verde.
- Mutazioni: [8 su 8 rilevate](ca-0g-g6/mutazioni-movimento.json). Riguardano la durata del viaggio, il periodo dei fili, la dissolvenza del post-it, la frequenza della lettera, i post-it col movimento ridotto, l'achievement alla seconda lettera, il diciassettesimo filo e «Vinci» di nuovo su `PressButton`. La M7 sopravviveva alla prima passata, perché la prova dei fili non arrivava oltre 16. Ho rafforzato la prova con 25 fili confrontati col prototipo; nessun atteso è cambiato.
- Dal vivo nell'anteprima di sviluppo: movimento, lettera trascinata con achievement, cartoncino con «Entra», «Continua verso» e movimento ridotto.
- Dopo il turno esclusivo, client `Test` di nuovo 488/488 a interruttore spento e acceso, `git diff --check` e regole verdi.

## Verifiche esclusive

Eseguite una alla volta il 3 dicembre 2026, senza processi di F3 attivi. Ho controllato porte e processi prima di iniziare. La base è un'estrazione di `48e1ee4` (`git archive`) in una cartella temporanea, con le dipendenze del client collegate.

1. **`Build` e `Size`.** Verdi con e senza carriere. A interruttore spento: JS 405 841 B gzip, totale 2 937 235 B, texture 48 700 568 B, uguali alla base. A interruttore acceso il picco carriere è 32 231 208 B (30,74 MiB su 32) al nodo A, come in G4–G5. [Size spento](ca-0g-g6/size-off.json) · [Size acceso](ca-0g-g6/size-on.json)
2. **`dist` standard.** Percorsi, byte e SHA-256 uguali alla base su tutti i 30 file, rifatta anche dopo la correzione del CSS. La `dist` lasciata nel checkout è quella standard. [Impronte](ca-0g-g6/dist-standard.json) · [Confronto](ca-0g-g6/dist-confronto.json)
3. **`VerifyCareers`.** Verde a 1366×768, 844×390 e 390×844, con mouse, tocco e tastiera, anche col movimento ridotto: 34 mosse per giro, controlli 446/426, 443/426 e 470/448 (normale/ridotto).
   - Picco a DPR 1 24,17 MiB, a DPR 2 30,30 MiB, al nodo A.
   - La bacheca pesa 0,34 MiB in tutti i giri. Zero ripieghi.
   - Lettera rimessa a posto col mouse, col dito e con Invio; `al-suo-posto` assegnato.
   - [Matrice](ca-0g-g6/verify-g6.json)

   Il primo giro a 390×844 col tocco era fallito: dopo il trascinamento della lettera, il tap su «Continua verso» non entrava. Il verificatore mandava i movimenti del dito tutti insieme; Chrome li legge come un lancio (fling), e il tap che ferma un lancio non fa clic, anche su un qualsiasi `div` con `touch-action: none`. A passo di dito (25 ms fra i movimenti, fermo 150 ms) il tap entra. Ho corretto solo il verificatore; codice della bacheca e attesi invariati.
4. **Sonda del tocco nel nodo D** (`tests/career-touch-probe.mjs`). Base `48e1ee4`: 8/8 tap saltano la scelta, come in G5. G6: 0/8. Col clic 0/3 in entrambe. [Base](ca-0g-g6/tocco-d-base.json) · [G6](ca-0g-g6/tocco-d-g6.json)
5. **Catture.** Prototipo e G6 affiancati nella [prima apertura](ca-0g-g6/confronto-prima-apertura-1366.jpg) e [dopo il nodo A](ca-0g-g6/confronto-dopo-a-1366.jpg), anche a 390×844 ([prima](ca-0g-g6/confronto-prima-apertura-390.jpg), [dopo A](ca-0g-g6/confronto-dopo-a-390.jpg)). Dopo il nodo A le due bacheche lasciano cadere la stessa lettera, la «C» di «tracce»; coincidono anche il cerchio e la nota strappata.

   Niente video: Playwright registra con un suo `ffmpeg`, non installato. Al suo posto un [foglio di 14 fotogrammi](ca-0g-g6/bacheca-in-movimento.jpg): post-it che cade, lettera che trema, cade e torna, spillo in viaggio, cerchio all'arrivo.

   Il foglio ha mostrato un cerchio chiaro sotto il dito durante il trascinamento, dal `button:hover` e dall'ombra condivisi: corretto in `board.css` come per i nodi, poi rifatti `VerifyCareers` e la `dist`. Mostra anche due puntini verdi all'inizio delle passate dell'evidenziatore, prima del tratto (estremi tondi a lunghezza zero): il prototipo li disegna allo stesso modo (`Bacheca.tsx`, `risalto`), quindi restano (domanda 5).
6. **`CareerBench`.** Le dipendenze di `client-c0/revision` sono state installate dal registro npm col permesso del proprietario (`npm ci`, 44 pacchetti del `package-lock.json`, nessun file tracciato toccato). Esito completo e ripetizioni nello [STOP 2](#stop-2-il-banco-su-questo-portatile).
7. **Pulizia.** Anteprime fermate, porte 4320–4336 libere, `dist` standard ripristinata. Le evidenze complete sono in `%TEMP%\bm-ca-0g-g6-evidenze`; quelle selezionate occupano circa 1,5 MB.

## STOP 2: il banco su questo portatile

Rilevatori e soglie sono invariati. Ordine dei giri: 1366×768 a 1× e 4×, 390×844 a 1× e 4×.

| Giro completo | Scene: fotogrammi lunghi | Nodo D: lunghi | Difetti visibili |
|---|---|---|---|
| Base `48e1ee4` | 2, 13, 8, 44 | 0, 1, 0, 1 | 1 lampeggio (nodo D, 1366×768 a 4×) |
| G6 | 9, 28, 3, 19 | 1, 2, 1, 2 | 2 veli (prima scena, 1366×768 a 4×) |

**Bacheca G6.** Zero difetti visibili nei quattro giri; si vedono lettera che cade, post-it che si staccano, spillo in viaggio e nota strappata. Fotogrammi lunghi e p95 nella tabella dell'indagine, accanto al prototipo misurato qui. [Base](ca-0g-g6/bench-base.json) · [G6](ca-0g-g6/bench-g6.json)

**Indagine** ([dati](ca-0g-g6/bench-indagine.json)).

- Nella prima scena a 1366×768 con CPU 4×, la base è rossa in 4 giri su 11 e G6 in 4 su 10. Nei 5 giri alternati finali G6 è 0 su 5 e la base 2 su 5. Il lampeggio della base nel nodo D non si ripete (0 su 2). [Ripetizioni](ca-0g-g6/bench-ripetizioni.json)
- **Il meccanismo è lo stesso sui due lati**: la prima battuta di Piera con Mara che scivola in scena ([base](ca-0g-g6/velo-base-o-4x.jpg), [G6](ca-0g-g6/velo-g6-o-4x.jpg)). Una copia strumentata del banco, temporanea e poi cancellata, mostra che fotogramma e campione cadono allo stesso istante. Mara però si sposta di circa 12 px per fotogramma, quasi il margine di 3 celle della sagoma: se lo schermo catturato resta indietro di un fotogramma, il velo arriva a 115–230 celle e a volte supera la soglia di 200.
- **G6 non aggiunge carico in scena**: circa 100 `requestAnimationFrame` al secondo e 90–125 ms al secondo di task lunghi su entrambi i lati, nessun elemento della bacheca rimasto nella pagina.
- **Bacheca contro il prototipo, sulla stessa macchina.** Il banco del prototipo (`-Task Banco`) dà, in fotogrammi lunghi e p95:

  | Giro | Prototipo | G6 |
  |---|---|---|
  | 1366×768 1× | 18, 34 ms | 37, 50 ms |
  | 1366×768 4× | 44, 67 ms | 25, 50 ms |
  | 390×844 1× | 11, 17 ms | 7, 33 ms |
  | 390×844 4× | 22, 33 ms | 6, 33 ms |

  In totale 95 contro 75: stesso ordine di grandezza. Sulla macchina di riferimento il prototipo dava 12–14 e 6–7 fotogrammi lunghi ([bacheca.md](../../design/carriere/bacheca.md#il-movimento)).

Conclusione: il rosso è un effetto di questo portatile a CPU 4× sul raccordo di Mara, presente anche sulla base; non c'è nulla da correggere in G6. Non ho cambiato soglie, rilevatori o attesi. Il proprietario ha chiuso lo STOP 2 accettando G6 così («Accept G6 as is»), senza rifare il banco su `E:\bm`.

## Scelte prese

1. **Toccare un nodo apre il cartoncino.** Il prototipo entra direttamente (`Bacheca.tsx`, `entraIn`); ho seguito la parte esplicita del prompt e di DC22: niente ingresso diretto, si entra da «Entra» o «Continua verso».
2. **«Riprendi» e «Giro finito · Nuovo giro» non compaiono.** Nel client la bacheca appare solo senza nodo aperto e a giro non finito; negli altri casi si vedono la scena o il pannello di fine, che ha già «Nuovo giro».
3. **Le lampade non sono portate.** Il prototipo ha luce e ombra delle lampade del bar in CSS (Fase H). Non sono nell'elenco del prompt e aggiungono movimento su tutta la superficie.
4. **Movimento ridotto e lettera.** Il prototipo col movimento ridotto non allenta mai la lettera e l'achievement diventa irraggiungibile. Nel client la lettera, scelta con gli stessi semi, è già caduta (stato finale) e si rimette con Invio.
5. **Dove cade la lettera.** Sul bordo della cornice, sopra la fila di pulsanti in basso, perché il pulsante e la lettera non si coprano (`bottom` 48 px in orizzontale o con «Continua verso», altrimenti 10).
6. **La memoria della bacheca** è per giocatore e versione della carriera e si cancella con «Ricomincia da capo». Il prototipo la cancella con «Azzera tutto».
7. «Visto in un giro» sul cartoncino dei nodi disponibili mai visti viene da G5 e non è toccato.

## Domande al proprietario

1. Quanto movimento? Dal vivo i fili, la mosca e l'angolo rispettano «non troppo, se no disturba»? Si può ridurre il numero dei fili che oscillano o la frequenza di mosca e angolo senza cambiare il resto.
2. «Continua verso ‹titolo›»: va bene la posizione (fra i comandi in orizzontale, sotto la bacheca in verticale) e il fatto che il tocco su un nodo apra sempre il cartoncino ([scelta 1](#scelte-prese))?
3. Nodo D col tocco: la sonda in Edge dà 0/8. Al telefono, il tap su «Vinci» lascia sullo schermo la scelta che segue?
4. Le lampade del prototipo vanno portate ([scelta 3](#scelte-prese))?
5. I due puntini dell'evidenziatore prima del tratto, presenti anche nel prototipo, vanno tolti?

## Comandi per la prova dal vivo

```powershell
Set-Location C:\_simone\claude\bm-revamp-on-laptop
$env:BM_PORT = '4320'
./client-web/run.ps1 -Task Serve -Careers
```

Aprire [la prova locale](http://localhost:4320/#/carriera/prova). La lettera allentata compare in alcune aperture: la prima della «prova» ne ha una dopo circa sette secondi di quiete. Per ripristinare la `dist` standard dopo aver fermato l'anteprima con Ctrl+C:

```powershell
$env:BM_CAREERS = $null
./client-web/run.ps1 -Task Build
```

Per le catture servono entrambe le anteprime: il prototipo con `./prototipi/carriere/run.ps1 -Task Dev` (porta 4330) e il client con le carriere su `BM_CLIENT`. Poi:

```powershell
node client-web/tests/career-board-captures.mjs
```

## Aree protette

Nella riga carriere di [aree-protette.md](../../aree-protette.md) la bacheca è ora coperta al banco: due aperture vive per orientazione e CPU, in cui contano i fotogrammi lunghi. Si aggiunge la sonda del tocco al nodo D.

## Decisione del proprietario

Il 4 dicembre 2026, dopo la revisione della regia e la prova dal vivo: «va bene così, accetta G6» ([DC23](../../ca-plan.md#decisioni)). Le domande 1, 2, 4 e 5 si chiudono come consegnato; la 3, il tap su «Vinci» al telefono, passa alla prova su un telefono vero di G7.
