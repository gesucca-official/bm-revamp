# CA-0g, fase G6 — Bacheca viva

**G6 fatta il 3 dicembre 2026. Mancano le verifiche esclusive, in attesa del turno del proprietario.** Il codice, i test del client a interruttore spento e acceso, `tsc`, link, regole e 8 mutazioni su 8 sono verdi. Il banco, `VerifyCareers`, `Build`, `Size`, il confronto della `dist`, la sonda del tocco e le catture non sono ancora stati eseguiti: girano uno alla volta, nel turno che dà il proprietario ([comandi](#verifiche-esclusive-da-fare-nel-turno-del-proprietario)).

Base: `main` locale a `48e1ee4`, che contiene `f4057ba`; `origin/main` non ha commit in più (controllato con `git fetch`). Il lavoro è nel checkout `C:\_simone\claude\bm-revamp-on-laptop`, perché `E:\bm` non esiste su questa macchina. Dopo `f4057ba` sono entrati SB-33r (sorgenti standard del client: `session.ts`, `style.css` e altri) e F3 (server). La base del confronto della `dist` è quindi `48e1ee4`: G6 non tocca file standard, quindi il confronto è già alla pari.

## Cosa cambia

### Il movimento della bacheca (punto 1)

`client-web/src/career/board-motion.ts` porta le funzioni di `prototipi/carriere/src/movimentiBacheca.ts` con gli stessi tempi e gli stessi semi. Sono funzioni pure, provate punto per punto contro il prototipo stesso, che il test importa. I tempi sono:

- post-it: si stacca da 0,5 s e ci mette 1,5 s;
- spillo «sei qui»: parte a 1,0 s e viaggia per 1,1 s;
- cerchio dell'evidenziatore: tracciato in 0,4 s;
- lettera: si allenta dopo 4 s di quiete, trema 2,4 s, cade in 0,9 s e torna al suo posto in 0,3 s.

Il generatore è Mulberry32, lo stesso `caso` del prototipo. `board-live.tsx` divide la bacheca in due strati:

- uno strato **fermo**: feltro, macchie, scanalature, titoli, lettere e post-it, cioè il disegno di G5;
- uno strato **vivo**: fili, puntine, evidenziatore e pezzi in movimento.

Lo strato vivo è aggiornato da un solo ciclo `requestAnimationFrame` sull'orologio della bacheca. I fili sono ridisegnati a 30 Hz e oscillano solo i 16 più corti, come nel prototipo.

Elementi portati:

- i fili che oscillano piano; un tocco sul feltro li scuote per un paio di secondi;
- lo spillo «sei qui» che viaggia fra i nodi. La vecchia puntina scivola via e i fili ripresi penzolano;
- il cerchio dell'evidenziatore, tracciato in 0,4 s all'arrivo;
- il post-it che si stacca quando un nodo diventa raggiungibile;
- l'angolo di post-it che ogni tanto si solleva;
- la mosca, che vola, cammina, riposa e se ne va. Al tocco scappa o resta schiacciata;
- gli strappi dei nodi chiusi delle fasi I–K.

**La lettera allentata.** Trema, cade sul bordo della cornice e si trascina indietro, col mouse o col dito. Rimetterla a posto chiama l'achievement esistente `al-suo-posto` con l'azione già presente: niente server, niente nuovi achievement. Il pulsante trasparente «Rimetti la lettera al suo posto» sta sopra la lettera caduta. Dalla tastiera, o da una tecnologia assistiva, Invio la rimette senza trascinarla.

**Cosa ricorda la bacheca.** Per ogni giocatore e versione della carriera, nel `localStorage`, la bacheca ricorda dov'era lo spillo, quali post-it c'erano, la lettera caduta, quante lettere sono state rimesse e quali nodi erano chiusi. È questa memoria che fa muovere la bacheca alla riapertura. «Ricomincia da capo» la cancella.

**Fermo mentre si legge.** L'orologio si ferma mentre un cartoncino o la legenda sono aperti e mentre la lettera è tenuta in mano (`data-motion=still`). Si ferma anche l'animazione CSS del cerchio.

**Movimento ridotto.** Tutto è fermo e già nello stato finale: niente viaggio, niente stacchi, niente strappi in corso, niente mosca né angolo. Vedi [scelta 4](#scelte-prese) per la lettera.

### Continua verso, Entra e tocco nel nodo D (DC22)

**(1)** Il pulsante primario «Continua verso ‹titolo›» porta al primo nodo disponibile, come `disponibili[0]` del prototipo. In orizzontale sta fra i comandi, in verticale sotto la bacheca. Il cartoncino di un nodo disponibile ha «Entra». Toccare un nodo apre sempre il suo cartoncino e non entra più direttamente.

**(2)** Il doppio azionamento al nodo D veniva da `PressButton`, che conferma il tocco al rilascio del dito. Il pannello cambiava prima del clic nativo del browser, e quel clic finiva sul pulsante comparso sotto il dito: «Vinci» seguito da «con Mara…». La correzione minima è usare il pulsante nativo, che conferma solo col clic, nei pannelli della scena che si sostituiscono a quello toccato e sulla bacheca. I pannelli sono «Vinci», «Perdi», «Ritenta», «Nuovo giro», le scelte e i giocatori. Riguarda solo `screens.tsx`: la cadenza delle bocche e la scena di G2–G4 restano invariate. Il test «DC22 (2)» fallisce se un `PressButton` torna su quei comandi (mutazione M8). La sonda del tocco è da rifare nel turno esclusivo (attesi 0/8 col tocco e 0/3 col clic).

### Strumenti e prove

- `tests/career-board-motion.test.ts`, 10 prove sul confronto col prototipo. Coprono:
  - tempi;
  - fili;
  - viaggio e fili penzolanti;
  - post-it, strappi ed evidenziatore;
  - la lettera su ogni bacheca delle due tracce;
  - angolo e mosca;
  - regole d'apertura;
  - memoria;
  - DC22 (1) e (2).
- `tools/career-bench.mjs`: la bacheca è ora coperta. Si entra dal pulsante o dal cartoncino. Si aggiungono quattro giri «bacheca-prova» (1366×768 e 390×844, 1× e 4×), che registrano la bacheca dopo il nodo A e dopo il nodo B, mai le scene in mezzo. Il giro è valido se si vedono la lettera caduta, i post-it che si staccano e lo spillo in viaggio; lo strappo si riporta. Sulla bacheca, come nel prototipo, contano i fotogrammi lunghi: vuoti, lampeggi, salti, veli e bocche riguardano i ritratti, che lì non ci sono. Rilevatori e soglie restano invariati.
- `tests/career-verify.mjs`: si entra da «Continua verso» o da cartoncino ed «Entra». La prima apertura rimette la lettera in posto: trascinandola col mouse o col dito, oppure con Invio se il movimento è ridotto. Il test controlla anche l'achievement e il pulsante verso il primo nodo disponibile di `statiMappa`.
- `tests/career-browser.mjs`: si entra dal cartoncino; la lettera si rimette con Invio.
- `tests/career-touch-probe.mjs`, nuova: la sonda di G5 riscritta nel repository, perché in G5 non era stata salvata. Usa Edge col tocco a 390×844, la seconda traccia fino al passo 12 e il nodo D. Fa 8 tap e 3 clic, ciascuno in un contesto nuovo, ed esce con 0 solo con 0/8 e 0/3.
- `tests/career-board-captures.mjs`, nuova: prototipo e G6 affiancati nello stesso stato (prima apertura e dopo il nodo A) a 1366×768 e 390×844, più una breve registrazione `webm` della bacheca G6.

## Verifiche fatte

- Client `Test` a interruttore spento e acceso: 488/488 in entrambi i casi (45 prove carriere).
- `tsc --noEmit` verde e `git diff --check` pulito.
- `python scripts/check-links.py`: 554 file, 0 link rotti.
- `python scripts/check-rules.py` verde.
- Mutazioni: [8 su 8 rilevate](ca-0g-g6/mutazioni-movimento.json). Riguardano la durata del viaggio, il periodo dei fili, la dissolvenza del post-it, la frequenza della lettera, i post-it col movimento ridotto, l'achievement alla seconda lettera, il diciassettesimo filo e «Vinci» di nuovo su `PressButton`. La M7 sopravviveva alla prima passata, perché la prova dei fili non arrivava oltre 16. Ho rafforzato la prova con 25 fili confrontati col prototipo; nessun atteso è cambiato.
- Dal vivo, nell'anteprima di sviluppo (porta 4336, poi fermata) prima delle ultime modifiche agli strumenti:
  - bacheca in movimento;
  - lettera trascinata e achievement;
  - cartoncino con «Entra»;
  - «Continua verso»;
  - movimento ridotto.

## Verifiche esclusive da fare nel turno del proprietario

Da eseguire una alla volta, senza F3 su Maven, jar o porte:

1. `CareerBench` base (`48e1ee4`) contro G6, a 1× e 4× in entrambe le orientazioni, scene e bacheca. Riferimento: le cifre del prototipo in [bacheca.md](../../design/carriere/bacheca.md#il-movimento).
2. `VerifyCareers` a 1366×768, 844×390 e 390×844, con mouse, tocco, tastiera e movimento ridotto, giocato dalla bacheca. Picco entro 32 MiB per schermata, bacheca inclusa.
3. `Build` e `Size` con e senza carriere, poi il confronto della `dist` standard con la base: percorsi, byte e SHA-256.
4. La sonda del tocco su base e G6. Attesi: base 8/8 e 0/3, G6 0/8 e 0/3.
5. Le catture e la registrazione. Selezione in `docs/reports/ca/ca-0g-g6/`, entro 3 MB.
6. Alla fine, la `dist` standard ripristinata e le porte libere.

## Scelte prese

1. **Toccare un nodo apre il cartoncino.** Il prompt dice «come il prototipo», ma il prototipo entra direttamente toccando un nodo disponibile (`Bacheca.tsx`, `entraIn`). Ho seguito la parte esplicita del prompt e di DC22, cioè niente ingresso diretto: si entra da «Entra» o da «Continua verso».
2. **«Riprendi» e «Giro finito · Nuovo giro» non compaiono.** Nel prototipo la bacheca si apre anche a nodo in corso o a giro finito. Nel client la bacheca appare solo con la vista `mappa`, cioè nessun nodo aperto e giro non finito: in quei due casi si vedono la scena e il pannello di fine, che ha già «Nuovo giro». Il codice non li aggiunge, per non avere pulsanti morti.
3. **Le lampade non sono portate.** Il prototipo ha luce e ombra delle lampade del bar in CSS (Fase H). Non sono nell'elenco del prompt e aggiungono movimento su tutta la superficie.
4. **Movimento ridotto e lettera.** Il prototipo, col movimento ridotto, non allenta mai la lettera, quindi l'achievement non si può ottenere. Nel client la lettera di quell'apertura, scelta con gli stessi semi, è già caduta, cioè nello stato finale, e si rimette con Invio. Così l'achievement resta raggiungibile senza animazioni.
5. **Dove cade la lettera.** Sul bordo della cornice, sopra la fila di pulsanti in basso, perché il pulsante e la lettera non si coprano (`bottom` 48 px in orizzontale o con «Continua verso», altrimenti 10).
6. **La memoria della bacheca** è per giocatore e versione della carriera e si cancella con «Ricomincia da capo». Il prototipo la cancella con «Azzera tutto».
7. «Visto in un giro» sul cartoncino dei nodi disponibili mai visti viene da G5 e non è toccato.

## Domande al proprietario

1. Quanto movimento? Dal vivo i fili, la mosca e l'angolo rispettano «non troppo, se no disturba»? Si può ridurre il numero dei fili che oscillano o la frequenza di mosca e angolo senza cambiare il resto.
2. «Continua verso ‹titolo›»: va bene la posizione (fra i comandi in orizzontale, sotto la bacheca in verticale) e il fatto che il tocco su un nodo apra sempre il cartoncino ([scelta 1](#scelte-prese))?
3. Nodo D col tocco: dopo la sonda, al telefono il tap su «Vinci» lascia sullo schermo la scelta che segue?
4. Le lampade del prototipo vanno portate ([scelta 3](#scelte-prese))?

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
