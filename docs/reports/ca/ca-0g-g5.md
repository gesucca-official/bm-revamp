# CA-0g, fase G5 — Ritmo delle bocche e bacheca ferma

**G5 accettata il 3 dicembre 2026 ([DC22](../../ca-plan.md#decisioni)).** Ritmo in Edge, sei giri di `VerifyCareers`, banco e `Size` verdi. La dist standard del main corrente è identica alla base su 30 file a parità di SB-33m. [Catture](#catture-e-revisione)

## Decisione del proprietario

Il 3 dicembre 2026 il proprietario ha approvato la correzione proposta per [DC21](../../ca-plan.md#decisioni): «Sì, scrivilo». Il rilievo era «le animazioni delle bocche mi sembra che vadano più veloci di come le avevamo fatte nel prototipo».

Durante la scrittura la bocca segue il solo ritmo di 1,75 aperture al secondo, col tempo del cast. Si chiude quando la scrittura si ferma, a fine pagina e agli stacchi. Nel prototipo la pausa sulla punteggiatura quasi mai interveniva perché l’indice del carattere era frazionario. I numeri di riferimento sono nel [rapporto G4](ca-0g-g4.md#decisione-del-proprietario).

Il proprietario ha risolto lo STOP 2 con «Go ahead with your proposed fix». Tutti i colori, comprese le tinte scure e le ricolorazioni, passano in `board.css` con i valori del prototipo. Il modello sceglie i nomi della palette. Il controllo C4-5b e le sue eccezioni restano identici. L’incremento di Mulberry32 si scrive in decimale con lo stesso valore. Il proprietario assegna separatamente il turno esclusivo, dopo le misure di SB-33s se usano il jar o il client compilato.

Per lo STOP sulla cadenza il proprietario autorizza la diagnosi dei quattro intervalli. `boccaAltra` usa il tempo assoluto del prototipo, dunque inizio e fine scrittura possono troncare un semiperiodo. La simulazione della regia in G4 allineava la fase a ciascuna battuta, sovrastimando i minimi del prototipo (949 e 280 ms). Per i troncamenti ai confini si corregge soltanto la sonda e si conservano le soglie. Per un intervallo interno alterato dal disegno o da una reinizializzazione si corregge la causa e si aggiunge una prova che la rilevi.

Il proprietario ha autorizzato il clic nella scena dei giri G5 a condizione di riprodurre sulla base `14bd6e4` il doppio azionamento del nodo D a 390×844, col tocco. La sonda ha riprodotto lo stesso salto in 8 tap su 8 sia sulla base sia su G5. La bacheca resta provata col tocco e il limite della scena resta aperto per la regia.

Il proprietario ha autorizzato «confronta a parità di SB-33m». Il commit `11be0aa` è entrato nel checkout durante G5 e modifica la build standard. Il confronto isola G5 tenendo fermi su entrambi i lati `client-web/src/scene.ts` e `client-web/src/dispose.ts` del main corrente.

**Accettazione.** La regia ha letto il codice e le catture e rifatto client `Test` (473/473), link e regole. Non ha rifatto banco,
`VerifyCareers`, `Size` e il confronto della `dist`. Differenza dal prototipo: manca «Continua verso…» e il cartoncino non ha «Entra»; si entra
toccando il nodo disponibile. Il proprietario: «Sì, in G6». In G6 vanno quel pulsante e il tocco nel nodo D.

## Stato del lavoro

- Base `14bd6e4`. Al fetch iniziale, `main` era avanti di un commit rispetto a `origin/main`. Presenti i cinque file non tracciati già indicati nel prompt.
- Diagnosi e modifica: la scena passava l’ultimo carattere intero al ritratto e il ritmo lo usava per forzare la chiusura. L’atteso sulla punteggiatura è sostituito secondo DC21 con la prova dei semiperiodi interi sui tre tempi del cast e della chiusura quando il testo si ferma o chi parla diventa spalla. Scene e bocche, 19 prove Node verdi e [3 mutazioni su 3 rilevate](ca-0g-g5/mutazioni-bocche.json). La sonda Edge misura gli intervalli completi durante la scrittura.
- Bacheca collegata alla «prova»: sette prove Node verdi su stati e archi di entrambe le tracce, segreti, strappi, cerchio, caratteri dei font e geometria nelle quattro misure. A 390×844, il calcolo riserva spazio al pulsante della lettera e distanzia le righe conservando il corpo dei titoli. TypeScript senza emissione verde. [Sette mutazioni su sette rilevate](ca-0g-g5/mutazioni-bacheca.json).
- Palette spostata in `board.css`. Il modello sceglie i nomi delle tinte, i filtri usano le tinte dal foglio di stile e le ombre dei fili hanno valori propri. C4-5b è verde con `style.test.ts` e `colourExceptions` invariati. L’incremento di Mulberry32 vale 1 831 565 813.
- `CareerAssets` ha generato la cornice 256×256 e sei puntine da 56×56 o 73×73. Sette raster, 13 600 byte da scaricare e 354 952 byte RGBA (0,34 MiB) in `Size`.
- `CareerAssets -Quick` verde, 49 file. Strumento carriere `Check` verde, tre pacchetti e zero errori, con gli avvisi già presenti per la principale e gli starter. `Test` dello strumento carriere 67/67. `Test` client verde a interruttore spento e acceso sulla consegna. Diff, link e regole verdi. Limite per ciascun giro del banco: 15 minuti, come in G4. Limite per ciascuna misura del ritmo: 5 minuti.

## Verifiche nel turno esclusivo

- `CareerBench`, un giro sulla base `14bd6e4` e uno su G5. Otto casi validi e zero difetti visibili in ciascun giro, stessi rilevatori e soglie. Fotogrammi lunghi sopra 50 ms da 14 a 15. Nodo A da 2, 5, 0, 5 a 3, 5, 0, 5. Nodo D 0, 1, 0, 1 in entrambi i giri. Ordine 1366×768 1× e 4×, 390×844 1× e 4×. Un confronto fra sorgenti in ciascun caso D. Bacheca «non coperta (G6)». [Banco base](ca-0g-g5/base-bench.json) · [Banco G5](ca-0g-g5/bench-g5.json)
- `VerifyCareers` 34 mosse per caso. Mouse a 1366×768 e 844×390, tocco sulla bacheca a 390×844, tastiera nelle tre misure con movimento ridotto. Controlli 429/408, 426/408 e 451/430, rispettivamente normale/ridotto. Ricontrollo 390×844 dopo l’allineamento dei titoli dei cartoncini al Caveat Brush, 453/430. Stati, segreti, archi, rilascio, legenda, progressi, riavvio e uscita provati. Picco Edge 24,17 MiB a DPR 1 e 30,30 MiB a DPR 2, entrambi al nodo A. La bacheca registra 0,34 MiB in tutti i casi. Zero ripieghi. [Matrice Edge](ca-0g-g5/verify-g5.json) · [Ricontrollo 390×844](ca-0g-g5/verify-card-390.json)
- Apertura della bacheca misurata dalla navigazione a freddo al secondo fotogramma dopo raster, font e DOM pronti. A 1366×768, 943 ms a 1× e 1250 ms a 4×. A 390×844, 946 ms e 1292 ms (dal ricontrollo dei cartoncini). Un campione per misura e profilo CPU, con contesti Edge nuovi.
- `Build` e `Size` verdi nelle due varianti. A interruttore acceso, massimo statico 30,74 MiB, margine 1 323 224 byte. Per A–H in ordine, 30,74 / 26,35 / 22,33 / 27,65 / 22,09 / 22,60 / 25,31 / 26,91 MiB, più 0,34 MiB per la bacheca. Il browser elabora i filtri SVG fuori dal conteggio delle texture. [Size acceso](ca-0g-g5/size-on.json) · [Size standard](ca-0g-g5/size-off.json)
- Dist standard a interruttore spento. Il confronto con la base originaria era verde prima dell’arrivo di SB-33m. Dopo `11be0aa` sono cambiati `index.html` e quattro chunk JS della build standard. Rigenerata la base con i sorgenti carriere di `14bd6e4` e i sorgenti standard correnti, condivisi con G5. Percorsi, byte e SHA-256 uguali per tutti i 30 file. La dist lasciata sul main è quella standard e le porte sono libere. [Impronte prima di SB-33m](ca-0g-g5/dist-standard.json) · [Differenze introdotte da SB-33m](ca-0g-g5/dist-differenza-sb33m.json) · [Impronte a parità di SB-33m](ca-0g-g5/dist-standard-sb33m.json) · [Size della base riallineata](ca-0g-g5/base-size-off-sb33m.json)

### Ritmo in Edge

Stesso copione in Edge a 1366×768, nodi A, B e D, con pagine lasciate scrivere fino alla pausa naturale. I valori G4 erano una simulazione a parte, senza pagine e stacchi. La cadenza attesa in G5 è 1,05 cambi/s per Piera e 3,50 per Mara e Spazienzio, con semiperiodi di 952,4 e 285,7 ms. [Decisione e simulazione G4](ca-0g-g4.md#decisione-del-proprietario) · [Misura base](ca-0g-g5/base-mouth.json) · [Misura G5 allo STOP](ca-0g-g5/g5-mouth-stop2.json)

| Personaggio | G4 prototipo, cambi/s · minimo | G4 client, cambi/s · minimo | Edge base, cambi/s · minimo | Edge G5, cambi/s · minimo | Intervalli brevi in Edge, base → G5 |
|---|---:|---:|---:|---:|---:|
| Piera | 1,13 · 949 ms | 1,96 · 25 ms | 2,22 · 75 ms | 1,24 · 200,1 ms | 13 → 2 |
| Mara | 3,87 · 280 ms | 5,67 · 16 ms | 7,33 · 25,1 ms | 3,67 · 200 ms | 12 → 1 |
| Spazienzio | 4,01 · 280 ms | 5,03 · 16 ms | 5,57 · 16,7 ms | 3,69 · 150 ms | 8 → 1 |

La prima sonda salvava solo aggregati e non permette di ricostruire i tempi dei quattro casi originali. Nelle quattro riproduzioni strumentate, 17 intervalli brevi dello stesso tipo iniziano col primo disegno dopo l’avvio della scrittura, in una fase già aperta del ritmo. Nessun caricamento della maglia nelle 17 finestre. Quattro esempi sotto, con tempi in ms relativi alla pagina. Il JSON conserva tutte le finestre, il tempo dei disegni e le reinizializzazioni osservate. [Diagnosi](ca-0g-g5/mouth-writing-edges.json)

| Personaggio | Finestra di scrittura | Disegni agli estremi | Primo | Ultimo | Reinizializzazioni |
|---|---:|---:|---|---|---:|
| Piera | 2598–3733,7 | 2603,3–2861,7 | sì | sì | 0 |
| Piera | 6430,9–8145,9 | 6436,7–6669,9 | sì | no | 0 |
| Mara | 17774,9–18702,1 | 17775,2–18001,3 | sì | no | 0 |
| Spazienzio | 15508,3–17127 | 15508,7–15718 | sì | no | 0 |

Con il tempo assoluto di `boccaAltra` questi tratti ai bordi sono previsti. La simulazione G4 allineava la fase a inizio battuta, quindi 949/280 ms non erano minimi universali del prototipo. Cambia solo la definizione della misura: due cambi interni alla stessa finestra di scrittura. Soglia e margine di campionamento per fotogramma invariati. In Edge, Piera 1,05 cambi/s e minimo 949,9 ms, Mara 3,49 e 283,3 ms, Spazienzio 3,50 e 283,2 ms. Zero intervalli interni sotto soglia, con 2/1/1 tratti ai bordi esclusi. [Misura corretta](ca-0g-g5/mouth-g5.json)

### Tocco sul nodo D, voce aperta per la regia

Edge con touch abilitato a 390×844. Seconda traccia, dopo il passo 12 (indice da zero), nodo D, incontro simulato. Fare un tap su «Vinci». Il rilascio genera un clic sintetico su «Vinci». Il clic nativo del tocco colpisce subito «con Mara, che ha una consegna proprio lì fuori» e apre la mappa, saltando la scelta. Riprodotto 8/8 sia in `14bd6e4` sia in G5, 0/3 col clic in entrambe. Il codice della scena resta quello verificato in G4, salvo DC21. Da assegnare a una fase successiva. [Sonda base](ca-0g-g5/tocco-d-base.json) · [Sonda G5](ca-0g-g5/tocco-d-g5.json)

Sulla bacheca G5 lo stesso tipo di clic raggiungeva un nodo quando `PressButton` chiudeva la legenda al rilascio del dito. Ora il cartoncino controlla lo stato del dialogo e «Chiudi» lo chiude con il clic nativo. Il giro a tocco prova che la legenda e la scheda si chiudono prima del tap seguente.

## Catture e revisione

| Stato | Cattura |
|---|---|
| Primo giro, prototipo a sinistra e G5 a destra, stato uguale | [1366×768](ca-0g-g5/confronto-1366.jpg) · [390×844](ca-0g-g5/confronto-390.jpg) |
| Primo giro, orizzontale compatto | [844×390](ca-0g-g5/bacheca-844.jpg) |
| Metà giro, nodo escluso | [1366×768](ca-0g-g5/bacheca-escluso.jpg) |
| Secondo giro, nodi esplorati | [390×844](ca-0g-g5/bacheca-secondo-giro.jpg) |
| Cartoncino e legenda | [Cartoncino](ca-0g-g5/bacheca-cartoncino.jpg) · [Legenda](ca-0g-g5/bacheca-legenda.jpg) |

1. Dal vivo, il ritmo delle bocche nei nodi A e D corrisponde a quello del prototipo?
2. Nelle catture a confronto, feltro, plastica, fili, cerchio e strappi rendono la stessa bacheca? Sul telefono si leggono i titoli e si sceglie agevolmente la tappa?
3. I cartoncini si aprono e chiudono come previsto al tocco?

I movimenti e il banco della bacheca spettano a G6. Il telefono fisico, i cambi d’espressione fuori dal nodo D e il tocco in scena restano fuori dalla prova G5.

Le catture selezionate occupano circa 0,70 MiB. Le altre evidenze sono in `%TEMP%\bm-ca-0g-g5-20261203-123846161`.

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
