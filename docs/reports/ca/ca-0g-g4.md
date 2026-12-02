# CA-0g, fase G4 — Ritratti animati

2 dicembre 2026, passo diretto. **G4 accettata il 2 dicembre 2026 ([DC21](../../ca-plan.md#decisioni)).** Due giri validi sulla stessa build hanno
zero difetti visibili. Il nuovo rilevatore trova il salto senza raccordo al nodo D e il caso iniettato tra due immagini
diverse. Il picco statico è 30,74 MiB su 32. [DC20](../../ca-plan.md#decisioni) · [Giro 1](ca-0g-g4/bench-valido-1.json) · [Giro 2](ca-0g-g4/bench-valido-2.json)

## Salto che ha fermato G4

Il nodo «Di nuovo al bancone» si raggiunge scegliendo Mara, vincendo la partita simulata di «Sulle tracce in bici» e continuando.
Piera resta sul palco tra la battuta «Mara… che porta sempre…» e «Basta… adesso…». Il primo disegno della dissolvenza mantiene
la posa precedente. Nel fotogramma successivo il rimbalzo si applica all'intero ritratto, mentre è ancora visibile soprattutto
l'espressione precedente. La formula del prototipo parte con una riduzione verticale del 5% e uno spostamento in basso del 2%
dell'altezza. Vale per i cambi d'espressione dei ritratti già in scena. A «brilla» si aggiungono respiro e rotazione.

| Misura a CPU 1× | Intervallo campionato | Spostamento del bordo alto | Salto d'altezza | Soglia del banco |
|---|---:|---:|---:|---:|
| 1366×768 | 8,3 ms | 42,97 px | 21,89 px | 19,58 px |
| 390×844 | 8,3 ms | 41,65 px | 21,19 px | 18,99 px |

La base G2 aveva ritratti fermi. La diagnosi ha campionato i fotogrammi vicino al cambio sulla build del primo giro.
Il rilevatore del prototipo confrontava solo la stessa sorgente a distanza di al più 40 ms. Il salto sfuggiva al rilevatore
se immagine e posa cambiavano nello stesso fotogramma. Il primo giro a 4× senza segnalazioni lasciava aperta la copertura
di quel passaggio. [Campioni](ca-0g-g4/diagnosi-salti.json) · [Fotogramma 1366×768](ca-0g-g4/scena-prova-nodo-d-o-1x-1-jump.jpg) · [Fotogramma 390×844](ca-0g-g4/scena-prova-nodo-d-v-1x-1-jump.jpg)

## Raccordo DC20

Per ogni cambio d'espressione la posa CSS e i vertici della maglia attraversano un raccordo di 180 ms reali. Il punto di
partenza è la posa dell'ultimo disegno, anche quando si interrompe un raccordo. Allo scadere dei 180 ms si applica per intero
la posa del prototipo. Vale in entrata e uscita da «brilla» e per i cambi tra maglia e movimento procedurale. Il tempo del cast
continua a regolare la posa del personaggio. Con movimento ridotto il ritratto resta fermo. [DC20](../../ca-plan.md#decisioni)

Nel nodo D il banco confronta anche i fotogrammi consecutivi dello stesso `data-who` con immagini diverse. Restano la soglia
del 3%, il massimo di 40 ms tra campioni e le esclusioni originali. Il rapporto distingue i confronti utili durante il cambio
da quelli a cavallo delle due sorgenti e dichiara «non coperto» quando il campione manca. La copertura di espressione al banco
riguarda il passaggio da «contenta» a «brilla» di Piera al nodo D.

## Cosa cambia

- La maglia WebGL 14×21 usa i controlli del cast, con i parametri e la cadenza del prototipo. Piera «brilla» conserva il suo
  movimento dell'intero ritratto. Il fattore 0,3 si applica al tempo di Piera per maglia, bocca, scivolamento, ingresso e uscita.
  La dissolvenza tra espressioni dura 180 ms, come nel prototipo. Con movimento ridotto la scena mostra la resa ferma di G2.
  Se WebGL manca o si perde, resta il ritratto decodificato.
- La bocca segue solo chi parla finché scorre il testo e si ferma alle pause. Il generatore confronta i colori sulla griglia
  128×192, applica la zona del cast e lascia un margine di due pixel dalle sagome. I 13 ritagli richiesti hanno superato
  l'allineamento. La differenza massima misurata fuori zona è 0,307% su 1%. I due ritratti esasperati compaiono negli stacchi di chi
  ascolta e restano a bocca ferma. Un ritaglio rifiutato sarebbe elencato nell'inventario e segnalato in scena e in VerifyCareers.
- Il caricamento resta per nodo. Ci sono al massimo due contesti vivi. Chi esce conserva il ritratto fermo e libera il contesto.
  Le tele temporanee di riduzione sono alte al più 128 px. Il disegno WebGL usa RGBA con trasparenza e senza accessori di
  profondità, stencil o multisampling. La trasparenza dell'asset smussa la sagoma. Il rilascio chiude i contesti e libera
  immagini, tele, texture e buffer.
- Il test del piano G2 conserva l'elenco esatto di immagini della base. Una nuova asserzione elenca i tre ritagli aggiunti
  al nodo A. Il test originale è stato riprovato su `770f206` leggendo i suoi moduli da Git. Le soglie dei rilevatori G3 e
  `BASE_750` restano quelle di base.

## Memoria per schermata

Byte RGBA in Size. G2 somma immagini decodificate e quattro tele di ritratto a 683×1024. G4 prende il maggiore tra il vecchio
conteggio delle tele, con i ritagli decodificati, e il conteggio animato. Quest'ultimo somma immagini e ritagli decodificati,
tela di riduzione, texture WebGL dei ritratti e delle bocche, buffer di disegno RGBA e buffer di vertici e indici.
Al nodo A convivono due contesti. Il nodo D usa un contesto con due texture di ritratto per la dissolvenza.

| Nodo | Base | G4, limite superiore | G4, animata |
|---|---:|---:|---:|
| A | 31.469.568 | 32.231.208 | 32.231.208 |
| B | 27.387.332 | 27.630.480 | 25.322.944 |
| C | 23.076.864 | 23.416.352 | 21.183.280 |
| D | 28.672.000 | 28.995.992 | 26.672.908 |
| E | 23.076.864 | 23.165.676 | 20.796.552 |
| F | 23.564.068 | 23.698.724 | 21.375.444 |
| G | 26.361.636 | 26.543.116 | 24.219.836 |
| H | 27.874.536 | 28.219.976 | 25.912.440 |

Il picco G4 al nodo A è **30,74 MiB**, con 1.323.224 byte di margine. Somma 20.506.924 byte di immagini,
349.696 di tela, 5.763.804 di texture WebGL, 5.595.136 di buffer di disegno e 15.648 di buffer della maglia.
Il peso da scaricare della «prova» passa da 5.087.114 a 5.439.680 byte. [Size base](ca-0g-g4/base-size-on.json) · [Size G4](ca-0g-g4/size-on.json)

| Viewport | Picco misurato base | Picco misurato G4 | G4 a DPR 2, due in scena |
|---|---:|---:|---:|
| 1366×768 | 21,85 MiB | 24,17 MiB | 30,30 MiB |
| 844×390 | 20,24 MiB | 20,86 MiB | 24,31 MiB |
| 390×844 | 21,72 MiB | 23,91 MiB | 30,30 MiB |

I picchi misurati sono tutti al nodo A. Al ritorno alla mappa e all'uscita dalla rotta l'uso scende a zero.
[VerifyCareers base](ca-0g-g4/base-verify.json) · [VerifyCareers G4](ca-0g-g4/verify.json)

## Verifiche e limiti

| Verifica | Esito |
|---|---|
| Client Test, Build, Size spento e acceso | 458/458 per variante. Limiti Size verdi. Build standard identica alla base per percorso, byte e SHA-256 dei 30 file. [Size standard base](ca-0g-g4/base-size-off.json) · [Size standard G4](ca-0g-g4/size-off.json) |
| CareerAssets `-Quick` | Verde prima del raccordo, 42 file. DC20 eredita la verifica di generatore e derivati |
| VerifyCareers | 34 mosse per viewport, 193 controlli a 1366×768 e 390×844, 192 a 844×390. Maglia, bocche in battuta, spalla silenziosa, DPR 2, movimento ridotto, assenza e perdita di WebGL, rilascio e catture del cambio. Zero ripieghi nella traccia normale |
| Strumento carriere `Check` | Verde prima del raccordo. Tre pacchetti, zero errori. Avvisi della campagna principale e degli starter già presenti. «Prova» senza avvisi |
| Mutazioni | Sei G4 e tre DC20 rilevate e ripristinate. Le tre DC20 tolgono il raccordo, sostituiscono la posa iniziale o scalano i 180 ms con 0,3. [G4](ca-0g-g4/mutazioni.json) · [DC20](ca-0g-g4/mutazioni-dc20.json) |
| Diff, link e regole | `git diff --check` verde. 545 documenti, zero link rotti. Regolamento 2.4 e Set Base 1.0.5 allineati |
| CareerBench base `770f206` | Quattro casi al nodo A, zero difetti visibili, otto lunghi. [Risultati](ca-0g-g4/base-bench.json) |
| CareerBench G4, prima di DC20 | Nodo A verde nei quattro casi. Nodo D con due salti e dissolvenza presente in tutti i casi. Quattordici lunghi. [Risultati](ca-0g-g4/bench-1.json) |
| Controprova senza raccordo, solo nodo D | Rossa. Il nuovo rilevatore trova un salto in ciascun formato a 1×. Due lunghi. [Risultati](ca-0g-g4/bench-senza-raccordo.json) |
| Due giri finali | Otto casi validi per giro. Zero difetti visibili e 14 lunghi in ciascun giro. Tutte le bocche campionate, zero pixel a rischio sul bordo e fuori zona nei 13 ritagli. La build ha 68 file e impronta `3b06ecc0aa4c…`. [Giro 1](ca-0g-g4/bench-valido-1.json) · [Giro 2](ca-0g-g4/bench-valido-2.json) |
| Giro di iniezioni, stessa build | **12/12**. Dieci casi sui fotogrammi, compreso il salto rilevato a cavallo di due immagini, e due sui ritagli. [Rapporto](ca-0g-g4/bench-iniezioni.json) · [Salto tra sorgenti](ca-0g-g4/nodo-d-iniezione-tra-sorgenti.jpg) · [Bordo](ca-0g-g4/bocca-iniezione-edge.jpg) · [Fuori zona](ca-0g-g4/bocca-iniezione-outside.jpg) |

Confronti utilizzabili al nodo D. Tra parentesi i confronti a cavallo di due file.

| Giro | 1366×768 1× | 1366×768 4× | 390×844 1× | 390×844 4× |
|---|---:|---:|---:|---:|
| Senza raccordo | 24 (1) | 14 (1) | 23 (1) | 16 (1) |
| Finale 1 | 22 (1) | 15 (1) | 23 (1) | 15 (1) |
| Finale 2 | 23 (1) | 15 (1) | 24 (1) | 15 (1) |

Due tentativi DC20 sono stati scartati per copertura incompleta di Mara a 1366×768, 4×. Piera si interrompeva durante
l'attesa del copione e il tocco previsto per lei completava la battuta di Mara dopo 8 caratteri visibili. Con il via del
proprietario il tocco è stato vincolato alla battuta che lo ha programmato e ogni pagina di Mara scorre fino alla pausa
naturale. Le verifiche di copertura hanno richiesto tutte e tre le bocche anche nei giri ripetuti.
[Tentativo 1](ca-0g-g4/bench-invalido-1.json) · [Tentativo 2](ca-0g-g4/bench-invalido-2.json) · [Diagnosi 4×](ca-0g-g4/diagnosi-mara-4x.json)

Il confronto dei due strumenti usa la base `770f206` e i sorgenti della consegna. Il banco conserva i cinque rilevatori G3
e aggiunge il nodo D, il controllo dei ritagli consegnati a WebGL e delle bocche in battuta. La misura del banco copre i nodi
A e D. La bacheca, gli altri cambi d'espressione e il telefono reale restano fuori copertura. VerifyCareers percorre tutti gli otto nodi.

Per ripetere su un'altra macchina serve Edge, porta 4322 libera e un turno esclusivo. `BM_BENCH=nodo-d` filtra il cambio
d'espressione e `BM_DEFECT=1` attiva le iniezioni. Ogni giro ha un limite di 15 minuti.

## Per vedere la prova

```powershell
Set-Location E:\bm
$env:BM_PORT = '4320'
./client-web/run.ps1 -Task Serve -Careers
```

Aprire [la prova locale](http://localhost:4320/#/carriera/prova). Nel primo nodo attendere gli stacchi per vedere i due ritratti.
Per vedere il raccordo, scegliere Mara, vincere la partita simulata del nodo B e al nodo D avanzare alla battuta «Basta…».
Chiusa l'anteprima con Ctrl+C, `$env:BM_CAREERS = $null` e `./client-web/run.ps1 -Task Build` ripristinano la dist standard.

| Catture | 1366×768 | 390×844 |
|---|---|---|
| Piera | [Ferma](ca-0g-g4/1366x768-piera-ferma.jpg) · [Aperta](ca-0g-g4/1366x768-piera-aperta.jpg) | [Ferma](ca-0g-g4/390x844-piera-ferma.jpg) · [Aperta](ca-0g-g4/390x844-piera-aperta.jpg) |
| Mara | [Ferma](ca-0g-g4/1366x768-mara-ferma.jpg) · [Aperta](ca-0g-g4/1366x768-mara-aperta.jpg) | [Ferma](ca-0g-g4/390x844-mara-ferma.jpg) · [Aperta](ca-0g-g4/390x844-mara-aperta.jpg) |
| Spazienzio | [Ferma](ca-0g-g4/1366x768-spazienzio-ferma.jpg) · [Aperta](ca-0g-g4/1366x768-spazienzio-aperta.jpg) | [Ferma](ca-0g-g4/390x844-spazienzio-ferma.jpg) · [Aperta](ca-0g-g4/390x844-spazienzio-aperta.jpg) |
| Due in scena | [Stacco](ca-0g-g4/1366x768-due-in-scena.jpg) | [Stacco](ca-0g-g4/390x844-due-in-scena.jpg) |

| Nodo D | Prima | Durante | Dopo |
|---|---|---|---|
| 1366×768 | [Contenta](ca-0g-g4/1366x768-nodo-d-prima.jpg) | [49%](ca-0g-g4/1366x768-nodo-d-durante.jpg) | [Brilla](ca-0g-g4/1366x768-nodo-d-dopo.jpg) |
| 390×844 | [Contenta](ca-0g-g4/390x844-nodo-d-prima.jpg) | [48%](ca-0g-g4/390x844-nodo-d-durante.jpg) | [Brilla](ca-0g-g4/390x844-nodo-d-dopo.jpg) |

Il proprietario giudica dal vivo il raccordo al nodo D, il ritmo di Piera e la riconoscibilità delle bocche.

## Riga proposta per le aree protette

```markdown
| la scena, i movimenti o i derivati delle carriere (`client-web/src/career/**`, `client-web/career-assets/**`) | `./client-web/run.ps1 -Task VerifyCareers` e `-Task CareerBench` in esclusiva, poi `-Task Build` per la dist standard | VerifyCareers verde, picco per schermata entro 32 MiB e rilascio all'uscita. Banco a zero difetti visibili su ritratti, bocche e cambio d'espressione provato al nodo D. Riportare i fotogrammi lunghi e la copertura tra sorgenti. Bacheca «non coperta» (G5–G6) |
```

## Decisione del proprietario

2 dicembre 2026, dopo la revisione della regia e la prova dal vivo: «la accetterei, ma le animazioni delle bocche mi sembra che vadano più veloci
di come le avevamo fatte nel prototipo. è cmq una piccolezza, la possiamo sistemare anche in seguito».

La regia ha letto il codice, il banco e i JSON, guardato otto catture e rifatto client `Test` (458/458), link e regole. La `dist` standard
coincide con le 30 impronte della base. Non ha rifatto `CareerBench`, `VerifyCareers`, `Build`, `Size`, `CareerAssets` e mutazioni.

**Ritmo delle bocche.** La formula è la stessa (1,75 aperture al secondo, col tempo del cast). Cambia la pausa sulla punteggiatura. Il prototipo
legge l'ultimo carattere con un indice frazionario (`testoPieno[t.scritti - 1]`, con `scritti` = `s.car` non arrotondato), che quasi sempre non
trova niente: la pausa non scatta. Il client arrotonda (`scene.tsx`), la pausa scatta e aggiunge chiusure brevi. In una simulazione della regia
sulle battute della «prova» (fuori dal browser, senza stacchi né pagine):

| Chi | Cambi al secondo, prototipo | Cambi al secondo, client | Stato più breve, prototipo | Stato più breve, client |
|---|---:|---:|---:|---:|
| Piera | 1,13 | 1,96 | 949 ms | 25 ms |
| Mara | 3,87 | 5,67 | 280 ms | 16 ms |
| Spazienzio | 4,01 | 5,03 | 280 ms | 16 ms |

Correzione proposta: mentre il testo scrive la bocca segue solo il ritmo, come nella resa approvata; si chiude quando il testo si ferma.

**Limiti del banco.** A 4× gli zeri al cambio d'espressione non provano il raccordo: anche il giro senza raccordo dà zero salti, con un confronto
fra sorgenti «coperto». La causa probabile è il fotogramma lungo del cambio (67–75 ms), escluso dal limite di 40 ms. La prova vale a 1×.
Dopo i due giri scartati il copione del banco aspetta la fine delle pagine di Mara.

## Stato del lavoro

- Diagnosi e misure sulla base `770f206` nel turno esclusivo rilasciato da DE-1a. La build standard ha 30 file. Size con le carriere attive raggiunge 31.469.568 byte al nodo A.
- VerifyCareers di base verde a 1366×768, 844×390 e 390×844, con picchi di 21,85, 20,24 e 21,72 MiB al nodo A. CareerBench di base verde nei quattro giri, zero difetti visibili e otto fotogrammi lunghi. Evidenze in `%TEMP%/bm-ca-0g-g4-770f206`.
- Modifica G4 nel checkout, matrice e VerifyCareers verdi. Diagnosi conclusa sul primo giro del banco, materiali residui
  in `%TEMP%/bm-ca-0g-g4`. Dist standard ripristinata e verificata contro le 30 impronte della base.
- Turno esclusivo restituito sullo STOP. Durante il turno sono arrivati tre commit di soli documenti (DE-1 ed EC-1), fino a
  `f2306a2`. La modifica G4 resta nel checkout in attesa della decisione.
- Ripresa su `72d1701`, dopo il nuovo turno concesso dal proprietario. Controprova senza raccordo rossa a 1× in entrambi i formati.
  Tre mutazioni DC20 rilevate. Test, Build e Size verdi su entrambe le configurazioni dopo il raccordo.
- Due giri validi e iniezioni verdi sulla stessa build. Materiali completi in `%TEMP%/bm-ca-0g-g4-dc20`. Dist standard ripristinata
  e confrontata con le 30 impronte della base. Turno esclusivo concluso.
