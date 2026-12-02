# CA-0g, fase G2 — Scena con le immagini

1 dicembre 2026, passo diretto. **Esito: G2 fatta e accettata il 2 dicembre 2026 ([DC15](../../ca-plan.md#decisioni)).** Con `-Careers` la «prova»
si gioca nella scena vera: finestra di due righe a pagine, stacchi, al massimo due in scena, sfondi con varianti, sprite, ripieghi
come nel prototipo, Russo One. La build standard coincide byte per byte con quella di partenza e non contiene nessun asset delle
carriere. [Proposta](ca-0g.md), [G1](ca-0g-g1.md), [DC9–DC14](../../ca-plan.md#decisioni), [specifica](../../design/carriere/specifica-asset.md).

## Cosa cambia

- **Scena** ([scene.tsx](../../../client-web/src/career/scene.tsx)): sfondo a copertura con dissolvenza tra varianti, insegna, sprite,
  chi parla in primo piano e chi reagisce più piccolo (testa all'80%), più scuro (luce 0,7), dietro e di lato, ingressi dal lato,
  uscite, scossa e sfarfallio. Ritratti fermi: niente maglia né bocche (G4). Finestra di due righe con nome, testo scritto lettera
  per lettera a pagine e stacchi ([text.ts](../../../client-web/src/career/text.ts), porting di `testo.ts` del prototipo); il ▼ e il
  tocco sulla scena completano, voltano pagina o vanno avanti. «Esci», «Salta» e «Salta il ritento» in alto. Scelte, cartoncino
  dell'incontro, fine e sconfitta in un pannello sopra la scena (in verticale, un foglio in basso). La mappa resta la pagina di
  testo di G1 fino alla bacheca (G5).
- **Misure** ([stage.ts](../../../client-web/src/career/stage.ts), [motion.ts](../../../client-web/src/career/motion.ts)) dalla specifica,
  «Come appare la scena»: corpo 18–22 px in verticale e 20–32 in orizzontale, interlinea 1,3, ritratti all'85% (orizzontale) e al
  75% (verticale) dell'altezza, margini di sicurezza, pulsanti dentro la finestra in verticale. Controllate dai test per dieci
  viste, 750×292 compresa.
- **Piano delle immagini** ([plan.ts](../../../client-web/src/career/plan.ts)): una sola funzione pura dice quali immagini usa ogni
  nodo, con i ripieghi del prototipo (espressione mancante già sostituita dal convertitore; stacco del cast se il ritratto esiste;
  variante di sfondo mancante → base; posa di sprite mancante → prima posa). La usano il generatore, la scena e i test: l'elenco non
  si scrive a mano.
- **Derivati** ([career-assets.mjs](../../../client-web/tools/career-assets.mjs), `-Task CareerAssets`): da
  `docs/design/carriere/asset/` (solo lette) a `client-web/career-assets/`, **fuori da `public/`**, con
  [inventario](../../../client-web/career-assets/inventory.json) (sorgente e sua impronta, misure, byte, byte decodificati, impronta,
  autore, licenza, modifiche, nodi che le usano). sharp 0.35.5 della revisione C0, già fissato. `-Quick` controlla senza scrivere.
- **Caricamento** ([textures.ts](../../../client-web/src/career/textures.ts)): le immagini di un nodo si decodificano all'ingresso,
  dopo aver rilasciato quelle del nodo precedente; il ritratto si ridisegna su una tela alla misura in cui appare (DPR fino a 2,
  mai più grande dell'immagine), senza mipmap. Uscendo dalla scena immagini e tele vanno a zero. Ogni ripiego usato è un avviso
  in console («Ripiego della scena: …»).
- **Font** (DC11 (5)): Russo One, League Gothic e Caveat Brush copiati da `prototipi/carriere/font`, file originali, senza
  sottoinsiemi, ciascuno con `OFL.txt`; il generatore controlla l'impronta contro quella scaricata nel prototipo dal commit fissato
  di Google Fonts. La scena usa solo Russo One, l'unico che finisce nella build accesa. Regola nel
  [README dell'inventario](../../design/client-c4/assets/README.md#font-delle-carriere-dc11-ca-0g-g2) e in
  [assets.test.ts](../../../client-web/tests/assets.test.ts).
- **Size** ([size.mjs](../../../client-web/tools/size.mjs)): i file delle carriere (riconosciuti dall'impronta dell'inventario) escono
  dalle somme della build normale; con la build accesa il rapporto `careers` dà picco per schermata, margine e peso per carriera, e
  fallisce sopra i 32 MiB (DC11 (4)).
- `run.ps1`: `CareerAssets` e `VerifyCareers`. [career-browser.mjs](../../../client-web/tests/career-browser.mjs) di G1 adattata alla
  scena (Avanti ripetuto fino al passo successivo; «Ricomincia da capo» dalla mappa dopo «Nuovo giro»).

## Size

Misura con `BM_OUT`, riferita al commit di partenza `df08c10` (G1). Valori in byte.

| Build | File in `dist` | JS gzip | Totale gzip | Texture decodificate | Limiti |
|---|---:|---:|---:|---:|---|
| Prima, standard | 30 | 404.263 | 2.935.546 | 48.700.568 | verdi |
| Dopo, spenta | 30 | 404.263 | 2.935.546 | 48.700.568 | verdi |
| G1, accesa (dal rapporto G1) | 32 | 418.403 | 2.950.261 | 48.700.568 | verdi |
| Dopo, accesa | 55 | 426.611 | 2.959.817 | 48.700.568 | verdi |

Con l'interruttore spento, confrontati percorso, byte e SHA-256 dei 30 file (`diff -r` e liste di impronte identiche); `size.json`
uguale salvo la data. Nella `dist` spenta nessun file contiene `career-assets`, `RussoOne`, `Russo One` o nomi di immagini delle
carriere. La build accesa aggiunge 22 WebP della «prova» e il file di Russo One (23 file, esclusi dalle somme della tabella).
Rapporti in `%TEMP%/bm-ca-0g-g2-{baseline,off,on}/size.json`.

**Texture delle carriere per schermata** (DC11 (4)): immagini del nodo decodificate (RGBA) più 4 tele di ritratto alla misura del
ritratto più grande (due in scena, una per la dissolvenza tra espressioni, una che esce); limite superiore, non la media.

| Nodo | Immagini | Tele | Totale | MiB |
|---|---:|---:|---:|---:|
| nodo-a | 20.279.296 | 11.190.272 | 31.469.568 | 30,01 |
| nodo-b | 16.197.060 | 11.190.272 | 27.387.332 | 26,12 |
| nodo-c | 11.886.592 | 11.190.272 | 23.076.864 | 22,01 |
| nodo-d | 17.481.728 | 11.190.272 | 28.672.000 | 27,34 |
| nodo-e | 11.886.592 | 11.190.272 | 23.076.864 | 22,01 |
| nodo-f | 12.373.796 | 11.190.272 | 23.564.068 | 22,47 |
| nodo-g | 15.171.364 | 11.190.272 | 26.361.636 | 25,14 |
| nodo-h | 16.684.264 | 11.190.272 | 27.874.536 | 26,58 |

Picco nodo-a, 30,01 MiB su 32: margine 2.084.864 byte. **Peso da scaricare della «prova»** (solo riportato): 5.087.114 byte
(gzip 5.068.817), 23 file.

## Verifiche

| Verifica | Esito |
|---|---|
| Client `Test`, spento e acceso | 447/447 per build |
| Client `Build`, spento e acceso | verde; avviso Vite preesistente sul chunk principale oltre 500 kB |
| Client `Size`, spento e acceso | verde, tabelle sopra |
| `CareerAssets -Quick` | cartella e inventario uguali alla generazione, 29 file |
| `VerifyCareers` 1366×768, 844×390, 390×844 | verde: 34 mosse e 171 controlli per misura, 0 errori, 0 ripieghi, 0 richieste al server di gioco; picco misurato 21,85, 20,24 e 21,72 MiB (nodo-a); immagini e tele a zero a ogni ritorno sulla mappa (11 passaggi di nodo); corpo 31, 20 e 21 px; finestra al più 14,7%, 21,5% e 16,4% dell'altezza |
| `career-browser.mjs` (G1, adattata), 844×390 e 390×844 | verde: da ospite, tutti gli otto nodi, 2/2 finali e 4/4 achievement, ricarica, «Nuovo giro» e azzeramento |
| Strumento carriere `Test` e `Check` | 67/67; 3 pacchetti, 0 errori; 2 avvisi di starter (Sergio, Duccio) di CA-0f, non di G2 |
| `git diff --check`, `check-links.py`, `check-rules.py` | nessuna segnalazione, 22 link rotti già noti e nessuno nuovo, regole verdi |

Evidenze di `VerifyCareers` in [ca-0g-g2/](ca-0g-g2/): cinque catture per misura (Piera da sola, i due in scena durante uno
stacco, Mara con la bici, Spazienzio nel vicolo con l'insegna spenta, la fine) e `career-verify.json` con misure, picchi e
rilasci. In console Edge segnala a ogni misura «Permissions policy violation: unload…»: viene da SockJS, il client WebSocket del
gioco nel bundle principale, che si registra su `unload` al caricamento. È preesistente e non riguarda le carriere: la prova lo
annota a parte (`browserNotes`) e conta come errore ogni altro messaggio d'errore. Il picco misurato resta sotto il limite statico di
Size (30,01 MiB), che conta tutte le immagini possibili del nodo e quattro tele piene.

**Difetto trovato e corretto dalla prova**: la prima corsa a 1366×768 mostrava nelle battute un pannello «Scelte» vuoto al centro
della scena. Ora il pannello compare solo per scelte, incontri, sconfitta e fine, e `VerifyCareers` lo controlla a ogni passo.

`VerifyPublic` e `VerifyModes` non servono: nessun file condiviso cambia (`main.tsx`, `hub.tsx`, `style.css`, `vite.config.ts`,
`package.json` intatti). Nessun jar e nessun Maven: CA-0f F1 lavora su `server/` nello stesso checkout.

### Prove aggiunte

- [Scena](../../../client-web/tests/career-scene.test.ts): geometria per 1366×768, 844×390, 390×844, 750×292, 1920×1080, 1280×800,
  360×640, 412×915, 768×1024, 667×375 (finestra, corpo, margini, ritratti, occhi sopra il nome, bordo dietro la finestra, due in
  scena, ingressi, sfondo, sprite, tele), modello del testo, piano per nodo e ripieghi.
- [Asset](../../../client-web/tests/assets.test.ts): ogni file di `career-assets/` è nell'inventario con impronta, le sorgenti non
  sono cambiate, i nodi coincidono col piano, misure dei derivati, limite per schermata; regola dei font DC11 (5) con prova di
  mutazione; nessun `@font-face` fuori dall'inventario.
- [Bundle](../../../client-web/tests/career-bundle.test.ts): con l'interruttore acceso escono solo le immagini della «prova» e Russo
  One; spento, nessun asset delle carriere.
- [VerifyCareers](../../../client-web/tests/career-verify.mjs): la seconda traccia di G0 nei controlli visibili, misure della scena,
  picco delle texture, rilascio sulla mappa, Russo One caricato, nessun errore, nessuna richiesta al server di gioco, catture.
- Mutazioni rilevate e ripristinate (9): stacco che ignora l'esistenza del ritratto; variante di sfondo che la ignora; sprite che
  escono al posto di quelli che entrano; ritratto all'80% invece dell'85%; testa di chi reagisce al 90%; tre righe per pagina;
  tele dichiarate nel codice diverse dall'inventario; un derivato toccato a mano (anche `--check` lo trova); tetto di Size a 16 MiB.

## Scelte prese

- **Ritratti 683×1024** (da 1024×1536): 2,7 MiB decodificati invece di 6, nitidi fino a 512 px di altezza a DPR 2.
  **Sfondi 1536×1024** copiati senza modifiche (già alla misura). **Sprite** al doppio dell'altezza che occupano su uno sfondo di
  1024 px, mai ingranditi (bici 615×615, Grappino 349×349). WebP qualità 90, alfa 100. Misure da confermare sulle catture.
- **Bocche non generate**: la scena di G2 non le disegna (G4).
- **Segnaposto di Grappino** (decisione 1 di G0): **non serve** alla «prova», dove Grappino è solo uno sprite; un test controlla
  che nessun percorso del segnaposto entri nel piano.
- **Font**: tutti e tre nella cartella con la licenza, come chiede DC11; solo Russo One è dichiarato negli stili e quindi distribuito.
  League Gothic e Caveat Brush entreranno con la bacheca (G5).
- **Tele**: limite di 4 per schermata, contato da Size. La tela vecchia di una dissolvenza si svuota (0×0) appena finita.
- **Pannelli**: solo per scelte, cartoncino, sconfitta e fine, senza ritratti; battute, narrazione e messaggi mostrano solo la
  scena. La mappa resta testo (G5).
- `OFL.txt` di Caveat Brush ha un'impronta diversa da quella scritta in `prototipo-fase-h.md` (`07d9c4…` contro `21b54e…`):
  probabilmente il fine riga normalizzato da `.gitattributes` al commit del prototipo. I file dei font coincidono con quelli
  scaricati; il testo della licenza è OFL 1.1, controllato dal generatore.

## Domande

1. Le misure dei derivati (ritratti 683×1024, sprite al doppio) vanno bene sulle [catture](ca-0g-g2/)?

## Decisione del proprietario

2 dicembre 2026, sulla revisione della regia: «Sì, accetta». Domanda 1: misure dei derivati come consegnate. La regia ha rifatto client
`Test` (447/447), `CareerAssets -Quick`, strumento `Test` (67/67) e `Check`, link e regole, e controllato che `main.tsx`, `hub.tsx`,
`vite.config.ts` e `public/` non siano cambiati e che la `dist` spenta (30 file) non contenga asset delle carriere. Non ha rifatto
`VerifyCareers` né il confronto byte per byte della build. Correzione: `git diff --check` sul commit segnalava gli spazi a fine riga dei
tre `OFL.txt` originali, che la tabella delle verifiche dava puliti; l'eccezione è ora in `.gitattributes` (`34d8ebe`).

## Stato del lavoro

- Diagnosi e misura di partenza su `df08c10`, con i file di CA-0f F1 presenti nel checkout e non toccati.
- Modifica: scena, piano, derivati, caricamento, font, Size, test e documentazione nel perimetro.
- Verifica: prove client, strumento, link e regole verdi; build spenta identica; `VerifyCareers` verde alle tre misure nel turno
  esclusivo confermato dal proprietario, senza jar né Maven. `dist` ricostruito spento alla fine. Pronto per la revisione di G2.
