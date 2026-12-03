# CA-0g, fase G5 — Ritmo delle bocche e bacheca ferma

**Esito al 3 dicembre 2026: STOP 2 sulla misura del ritmo in Edge.** Il banco di base e `Size` con G5 sono verdi. Il giro G5 rileva quattro stati della bocca più brevi di un semiperiodo nelle finestre che la sonda considera scrittura continua. La `dist` standard è ripristinata e identica alla base su tutti i 30 file. `Test` aveva passato 468/468 prove in entrambe le varianti dopo la risoluzione dello STOP sulla palette.

## Decisione del proprietario

Il 3 dicembre 2026 il proprietario ha approvato la correzione proposta per [DC21](../../ca-plan.md#decisioni): «Sì, scrivilo». Il rilievo era «le animazioni delle bocche mi sembra che vadano più veloci di come le avevamo fatte nel prototipo».

Durante la scrittura la bocca segue il solo ritmo di 1,75 aperture al secondo, col tempo del cast. Si chiude quando la scrittura si ferma, a fine pagina e agli stacchi. Nel prototipo la pausa sulla punteggiatura quasi mai interveniva perché l’indice del carattere era frazionario. I numeri di riferimento sono nel [rapporto G4](ca-0g-g4.md#decisione-del-proprietario).

Il proprietario ha risolto lo STOP 2 con «Go ahead with your proposed fix». Tutti i colori, comprese le tinte scure e le ricolorazioni, passano in `board.css` con i valori del prototipo. Il modello sceglie i nomi della palette. Il controllo C4-5b e le sue eccezioni restano identici. L’incremento di Mulberry32 si scrive in decimale con lo stesso valore. Il proprietario assegna separatamente il turno esclusivo, dopo le misure di SB-33s se usano il jar o il client compilato.

Per lo STOP sulla cadenza il proprietario autorizza la diagnosi dei quattro intervalli. `boccaAltra` usa il tempo assoluto del prototipo, dunque inizio e fine scrittura possono troncare un semiperiodo. La simulazione della regia in G4 allineava la fase a ciascuna battuta, sovrastimando i minimi del prototipo (949 e 280 ms). Per i troncamenti ai confini si corregge soltanto la sonda e si conservano le soglie. Per un intervallo interno alterato dal disegno o da una reinizializzazione si corregge la causa e si aggiunge una prova che la rilevi.

Il proprietario ha autorizzato il clic nella scena dei giri G5 a condizione di riprodurre sulla base `14bd6e4` il doppio azionamento del nodo D a 390×844, col tocco. La sonda ha riprodotto lo stesso salto in 8 tap su 8 sia sulla base sia su G5. La bacheca resta provata col tocco e il limite della scena resta aperto per la regia.

Il proprietario ha autorizzato «confronta a parità di SB-33m». Il commit `11be0aa` è entrato nel checkout durante G5 e modifica la build standard. Il confronto isola G5 tenendo fermi su entrambi i lati `client-web/src/scene.ts` e `client-web/src/dispose.ts` del main corrente.

## Stato del lavoro

- Base `14bd6e4`. Dopo il fetch, `main` è avanti di un commit rispetto a `origin/main`. Presenti i cinque file non tracciati già indicati nel prompt.
- Diagnosi e modifica: la scena passava l’ultimo carattere intero al ritratto e il ritmo lo usava per forzare la chiusura. L’atteso sulla punteggiatura è sostituito secondo DC21 con la prova dei semiperiodi interi sui tre tempi del cast e della chiusura quando il testo si ferma o chi parla diventa spalla. Scene e bocche, 19 prove Node verdi e [3 mutazioni su 3 rilevate](ca-0g-g5/mutazioni-bocche.json). La sonda Edge misura gli intervalli completi durante la scrittura.
- Bacheca collegata alla «prova»: sette prove Node verdi su stati e archi di entrambe le tracce, segreti, strappi, cerchio, caratteri dei font e geometria nelle quattro misure. A 390×844, il calcolo riserva spazio al pulsante della lettera e distanzia le righe conservando il corpo dei titoli. TypeScript senza emissione verde. [Sette mutazioni su sette rilevate](ca-0g-g5/mutazioni-bacheca.json).
- Palette spostata in `board.css`. Il modello sceglie i nomi delle tinte, i filtri usano le tinte dal foglio di stile e le ombre dei fili hanno valori propri. C4-5b è verde con `style.test.ts` e `colourExceptions` invariati. L’incremento di Mulberry32 vale 1 831 565 813.
- `CareerAssets` ha generato la cornice 256×256 e sei puntine da 56×56 o 73×73. Sette raster, 13 600 byte da scaricare e 354 952 byte RGBA (0,34 MiB) in `Size`. Il browser elabora i filtri SVG fuori dal conteggio delle texture. Misura dinamica del picco ancora in attesa.
- `CareerAssets -Quick` verde, 49 file. Strumento carriere `Check` verde, tre pacchetti e zero errori, con gli avvisi già presenti per la principale e gli starter. `Test` dello strumento carriere 67/67. Diff, link e regole verdi (550 file, zero link rotti, regolamento 2.4 e Set Base 1.0.5). Limite per ciascun giro del banco: 15 minuti, come in G4. Limite per ciascuna misura del ritmo: 5 minuti.

## Verifiche nel turno esclusivo

- `CareerBench` su `14bd6e4`, un giro, otto casi validi. Zero difetti visibili, 14 fotogrammi lunghi (2, 5, 0, 5 nel nodo A e 0, 1, 0, 1 nel nodo D, in ordine 1366×768 1× e 4×, 390×844 1× e 4×). Un confronto fra sorgenti in ciascun caso D. [Banco di base](ca-0g-g5/base-bench.json)
- `Build` e `Size` standard sulla base e `Build` e `Size` con interruttore acceso su G5, verdi. `Size` acceso, picco statico 30,74 MiB, margine 1 323 224 byte. `Size` calcola per A–H, in ordine, 30,74; 26,35; 22,33; 27,65; 22,09; 22,60; 25,31; 26,91 MiB, più 0,34 MiB per la bacheca. [Size base spento](ca-0g-g5/base-size-off.json) · [Size G5 acceso](ca-0g-g5/size-on.json)
- Dopo lo STOP, `Build` spento e confronto di percorsi, byte e SHA-256, 30/30 file identici. Le porte erano libere a fine turno. [Impronte della dist standard](ca-0g-g5/dist-standard.json)

### Ritmo in Edge

Stesso copione in Edge a 1366×768, nodi A, B e D, con pagine lasciate scrivere fino alla pausa naturale. I valori G4 erano una simulazione a parte, senza pagine e stacchi. La cadenza attesa in G5 è 1,05 cambi/s per Piera e 3,50 per Mara e Spazienzio, con semiperiodi di 952,4 e 285,7 ms. [Decisione e simulazione G4](ca-0g-g4.md#decisione-del-proprietario) · [Misura base](ca-0g-g5/base-mouth.json) · [Misura G5 allo STOP](ca-0g-g5/g5-mouth-stop2.json)

| Personaggio | G4 prototipo, cambi/s · minimo | G4 client, cambi/s · minimo | Edge base, cambi/s · minimo | Edge G5, cambi/s · minimo | Intervalli brevi in Edge, base → G5 |
|---|---:|---:|---:|---:|---:|
| Piera | 1,13 · 949 ms | 1,96 · 25 ms | 2,22 · 75 ms | 1,24 · 200,1 ms | 13 → 2 |
| Mara | 3,87 · 280 ms | 5,67 · 16 ms | 7,33 · 25,1 ms | 3,67 · 200 ms | 12 → 1 |
| Spazienzio | 4,01 · 280 ms | 5,03 · 16 ms | 5,57 · 16,7 ms | 3,69 · 150 ms | 8 → 1 |

Il ritmo nel fotogramma usa il tempo assoluto del cast e non riceve più il carattere scritto. L’inizializzazione della maglia disegna però una bocca chiusa, e la sonda raggruppa i campioni per passo e file, senza registrare la singola inizializzazione né il tempo effettivo del disegno. La misura aggregata non permette di attribuire i quattro intervalli a un evento del testo, a una reinizializzazione o al ritardo di disegno. La firma nuova è l’asserzione `piera: un cambio ha accorciato un semiperiodo durante la scrittura` (2 invece di 0). Restano ferme le soglie.

## Ripresa

1. Con il via del proprietario, registrare per ogni intervallo breve i limiti di scrittura, il tempo effettivo del disegno e l’eventuale reinizializzazione del ritratto, poi correggere la causa attribuita. La sonda e il banco di base sono già acquisiti in `%TEMP%\bm-ca-0g-g5-20261203-123846161`.
2. Restano `VerifyCareers` completo a 1366×768, 844×390 e 390×844, il banco G5, apertura della bacheca a 1× e 4×, catture, confronto col prototipo e `Size` standard su G5. La revisione del proprietario riguarda il ritmo in battuta, la lettura dei titoli sul telefono e la resa di feltro, plastica, fili, strappi e cartoncini rispetto al prototipo. I movimenti e la fluidità della bacheca spettano a G6.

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
