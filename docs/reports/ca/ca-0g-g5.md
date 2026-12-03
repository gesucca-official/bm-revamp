# CA-0g, fase G5 — Ritmo delle bocche e bacheca ferma

**Esito al 3 dicembre 2026: STOP 2.** `Test` del client a interruttore spento, 465/466. Il controllo C4-5b ha rilevato colori letterali in `career/board-drawing.tsx`. Il file è nuovo rispetto a `14bd6e4`. Il controllo si ferma al primo file con errori, quindi la diagnosi comprende anche i colori del modello e del componente della bacheca. Il ritmo è committato in `390c851`. La bacheca, i derivati e l’adattamento dei verificatori sono nel checkout in attesa di ripresa.

## Decisione del proprietario

Il 3 dicembre 2026 il proprietario ha approvato la correzione proposta per [DC21](../../ca-plan.md#decisioni): «Sì, scrivilo». Il rilievo era «le animazioni delle bocche mi sembra che vadano più veloci di come le avevamo fatte nel prototipo».

Durante la scrittura la bocca segue il solo ritmo di 1,75 aperture al secondo, col tempo del cast. Si chiude quando la scrittura si ferma, a fine pagina e agli stacchi. Nel prototipo la pausa sulla punteggiatura quasi mai interveniva perché l’indice del carattere era frazionario. I numeri di riferimento sono nel [rapporto G4](ca-0g-g4.md#decisione-del-proprietario).

Il proprietario ha risolto lo STOP 2 con «Go ahead with your proposed fix». Tutti i colori, comprese le tinte scure e le ricolorazioni, passano in `board.css` con i valori del prototipo. Il modello sceglie i nomi della palette. Il controllo C4-5b e le sue eccezioni restano identici. L’incremento di Mulberry32 si scrive in decimale con lo stesso valore. Il proprietario assegna separatamente il turno esclusivo, dopo le misure di SB-33s se usano il jar o il client compilato.

## Stato del lavoro

- Base `14bd6e4`. Dopo il fetch, `main` è avanti di un commit rispetto a `origin/main`. Presenti i cinque file non tracciati già indicati nel prompt.
- Diagnosi e modifica: la scena passava l’ultimo carattere intero al ritratto e il ritmo lo usava per forzare la chiusura. L’atteso sulla punteggiatura è sostituito secondo DC21 con la prova dei semiperiodi interi sui tre tempi del cast e della chiusura quando il testo si ferma o chi parla diventa spalla. Scene e bocche, 19 prove Node verdi e [3 mutazioni su 3 rilevate](ca-0g-g5/mutazioni-bocche.json). La sonda Edge misura gli intervalli completi durante la scrittura.
- Bacheca collegata alla «prova»: cinque prove Node verdi su stati e archi di entrambe le tracce, segreti, strappi, cerchio e geometria nelle quattro misure. A 390×844, il calcolo riserva spazio al pulsante della lettera e distanzia le righe conservando il corpo dei titoli. TypeScript senza emissione verde.
- `CareerAssets` ha generato la cornice 256×256 e sei puntine da 56×56 o 73×73. Sette raster, 13 600 byte da scaricare e 354 952 byte RGBA (0,34 MiB) a inventario. I filtri SVG sono elaborati dal browser e non rientrano nella somma. Il picco statico di 30,74 MiB delle scene viene dal rapporto G4. Il picco di G5 è ancora da verificare in `Size` e in Edge.
- Link e regole erano verdi al preliminare (550 file, zero link rotti, regolamento 2.4 e Set Base 1.0.5). Il primo `Test` completo ha prodotto lo STOP. Il turno esclusivo è ancora da assegnare. Limite per ciascun giro del banco: 15 minuti, come in G4. Limite per ciascuna misura del ritmo: 5 minuti.

## Ripresa

1. Il proprietario dà il via dopo lo STOP. La correzione proposta è spostare la palette della bacheca in `board.css`, mantenere i valori del prototipo e il controllo C4-5b, poi ripetere `Test`. Il controllo riconosce anche le costanti numeriche esadecimali come potenziali colori: il seme del generatore va espresso con lo stesso valore numerico.
2. Nel turno esclusivo vanno misurati ritmo e banco sulla base e su G5, poi build, Size con `BM_OUT` e `VerifyCareers` a 1366×768, 844×390 e 390×844. Restano `Test` a interruttore acceso, `CareerAssets -Quick`, `Check` e `Test` dello strumento carriere e le mutazioni della bacheca. Catture, confronto col prototipo e identità byte per byte della `dist` standard ancora da verificare. La `dist` condivisa non è stata ricostruita in questo passaggio.
3. La revisione del proprietario riguarda il ritmo in battuta, i titoli sul telefono e la corrispondenza col prototipo per tessitura, plastica, fili, strappi e cartoncini. I movimenti e la fluidità della bacheca spettano a G6. La cadenza teorica è 1,05 cambi/s per Piera e 3,50 per Mara e Spazienzio, con semiperiodi rispettivamente di 952,4 e 285,7 ms. Le misure in Edge prima e dopo sono ancora da raccogliere.

## Comandi per la prova dal vivo dopo la ripresa

```powershell
Set-Location E:\bm
$env:BM_PORT = '4320'
./client-web/run.ps1 -Task Serve -Careers
```

Aprire [la prova locale](http://localhost:4320/#/carriera/prova). Per ripristinare la `dist` standard dopo aver fermato l’anteprima con Ctrl+C:

```powershell
$env:BM_CAREERS = $null
./client-web/run.ps1 -Task Build
```

## Riga proposta per le aree protette dopo le verifiche di G5

| Se cambia | Esegui | Prosegui se |
|---|---|---|
| Scena, bacheca, movimenti o derivati delle carriere (`client-web/src/career/**`, `client-web/career-assets/**`) | `VerifyCareers` e `CareerBench` in esclusiva, poi `Build` per la dist standard | Traccia della «prova» in Edge dalla bacheca nelle tre viewport, anche con movimento ridotto. Stati pari a `statiMappa`, rilascio delle risorse e 32 MiB per schermata, bacheca inclusa. Banco delle scene a zero difetti visibili su ritratti, bocche e cambi d’espressione del nodo D. Riportare fotogrammi lunghi e confronti fra sorgenti. A 4× gli zeri al cambio non provano il raccordo. Bacheca «non coperta (G6)» al banco |
