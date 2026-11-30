# CA-0g — Client delle carriere: proposta

Proposta del 30 novembre 2026, passo «con proposta», dal [piano CA-0](../../ca-plan.md#ca-0g--client-delle-carriere). Nessun codice in
questo passo. **Esito: proposta consegnata; decisa il 30 novembre 2026 con le raccomandazioni (DC9).**

## In breve

CA-0g porta nella shell React la scena di dialogo e la bacheca della mini-carriera «prova», con il banco della fluidità nel client, in
otto fasi piccole (G0–G7). Prima di CA-0f il client legge i pacchetti di `tools/carriere/pacchetti/` al momento della build, fa avanzare
il giro con il motore del prototipo **estratto una volta sola in `tools/carriere`** (come DC3 fece col convertitore), simula le partite e
salva i progressi solo nel browser, in modo dichiaratamente provvisorio. Tutto sta dietro un **interruttore di build spento di default**:
la build di DE-1 per gli amici non mostra le carriere e non contiene i loro asset, quindi `Size` della build normale non cambia.

Due vincoli trovati leggendo il repository decidono il resto:

1. **Gli asset non entrano nei limiti attuali di `Size`.** `tools/size.mjs` somma ogni file di `dist`: totale 4 MiB gzip e texture
   decodificate di **tutti** i raster, tetto 48 MiB. Oggi `public/art` decodifica 30,4 MiB (misurato sulle intestazioni dei file il 30
   novembre 2026); l'ingresso dei lotti di SB-32 aggiunge un atlante, fino a 16 MiB. La sola «prova» pesa 18,9 MB a piena risoluzione
   (14 ritratti e 14 bocche 12,7 MB, 4 sfondi 1,9 MB, 3 sprite 1,4 MB, bacheca 2,9 MB) e un ritratto 1024×1536 decodifica 6 MiB. Serve
   una regola nuova (domanda 4).
2. **Il client non distribuisce font** (C4-3, controllato da `tests/assets.test.ts`); scena e bacheca ne usano tre, Russo One, League
   Gothic e Caveat Brush, tutti SIL OFL e già nel prototipo (domanda 5).

## 1. Fasi

Ogni fase ha un esecutore, un rapporto in `docs/reports/ca/ca-0g-<fase>.md` e il prefisso di commit «CA-0g: ». Le verifiche vengono dalla
[tabella delle aree](../../aree-protette.md); «client» vuol dire sempre `./client-web/run.ps1 -Task Test`, `-Task Build`, `-Task Size`
con `BM_OUT`, con `BASE_750` invariato (nessuna fase tocca tavolo, `readability.ts` o la disposizione del gioco).

| Fase | Risultato | Perimetro | Protetto | Verifiche | Fatto quando |
|---|---|---|---|---|---|
| **G0** Motore condiviso | `motore.ts` e `mappa.ts` del prototipo in `tools/carriere/src/gioco/`; `idFinale` e `slug` fuori da `converti.ts` (oggi il motore se lo trascina dietro); `cast.json` in `tools/carriere/`; tracce di conformità della «prova» (azioni → stato) come prove dello strumento, riusabili da CA-0f | `tools/carriere/**`, `prototipi/carriere/**`, riga «Carriere» della tabella delle aree (percorso del cast) | storie e formato; numeri del controllo; pacchetti byte per byte | riga [Carriere](../../aree-protette.md#carriere): `tools/carriere` `-Task Check` e `-Task Test`, prototipo `-Task Test` e `-Task Check` | prototipo e strumento verdi con gli stessi numeri; nessun file del prototipo importato da fuori |
| **G1** Ossatura | interruttore di build; voce nell'hub e percorso; `CareerSource` con la fonte locale (pacchetti importati, motore di G0, salvataggio locale); elenco e scena **di solo testo** che gioca la «prova» da cima a fondo, partite simulate | `client-web/src/career/**` (nuova), `main.tsx`, `hub.tsx`, `style.css`, `vite.config.ts`, `tests/`, `run.ps1` (`Serve -Careers`), README | interruttore spento: hub, pagine e partite come prima | client, con interruttore spento e acceso; `VerifyPublic` e `VerifyModes` a 1366×768 e 844×390 a interruttore spento (hub toccato); jar rifatto prima | la «prova» si percorre tutta nel browser, finali e achievement compresi, con le stesse tracce di G0; spento, l'hub non cambia |
| **G2** Scena con le immagini | finestra a due righe con le pagine, stacchi, due in scena, entrate di lato, ritratti fermi, sfondi, varianti, sprite, ripieghi, Russo One; generatore dei derivati ridotti (`sharp` già fissato da C0, come `atlas.mjs`) e inventario | `client-web/src/career/**`, `client-web/tools/career-assets.mjs` (nuovo), cartella degli asset delle carriere, inventario e `assets.test.ts`, `size.mjs` solo come la domanda 4 decide | `Size` della build normale; regole C4-3 fuori dalla parte delle carriere | client; Size delle carriere (domanda 4); `VerifyCareers` (nuovo) a 1366×768, 844×390, 390×844; geometria della scena come prova Node (livello 1 di ST-1) anche a 750×292 | misure della [specifica](../../design/carriere/specifica-asset.md#come-appare-la-scena) rispettate nelle prove; catture giudicate dal proprietario |
| **G3** Banco nel client | il [banco](../../../prototipi/carriere/strumenti/banco.mjs) portato in `client-web/tools/career-bench.mjs`, stessi difetti contati, sulla scena di G2 | `client-web/tools/career-bench.mjs`, `run.ps1` (`CareerBench`), README | gli altri verificatori | il banco **da solo sulla macchina**, CPU 1× e 4×, due orientamenti; prima e dopo sulla stessa build | zero difetti visibili sulla scena di G2; difetto introdotto apposta (ritratto nascosto per un fotogramma) rilevato |
| **G4** Ritratti animati | maglia WebGL, bocche, fattore di tempo (Piera 0,3), movimento ridotto | `client-web/src/career/**` | G2 | client; `VerifyCareers`; banco prima e dopo | zero difetti al banco; giudizio del proprietario sulle catture |
| **G5** Bacheca ferma | composizione, lettere, puntine, cordicelle, post-it, nodi strappati, cerchio a evidenziatore, legenda, League Gothic e Caveat Brush, nei due orientamenti | `client-web/src/career/**`, asset della bacheca | G2–G4 | client; `VerifyCareers`; banco | stati della bacheca uguali a `statiMappa` su ogni passo delle tracce; catture giudicate |
| **G6** Bacheca viva | i movimenti della [bacheca](../../design/carriere/bacheca.md#il-movimento), fermi mentre si legge e con il movimento ridotto | `client-web/src/career/**` | G5 | client; `VerifyCareers`; banco | zero difetti al banco; giudizio del proprietario |
| **G7** Chiusura | prova del proprietario anche su un telefono vero (`Physical` con l'interruttore acceso), righe nella tabella delle aree e in `CONTRIBUTING.md`, README | documenti, correzioni piccole in `client-web/src/career/**` | tutto il resto | client; `VerifyCareers`; banco; le Playwright dell'hub a interruttore spento | il proprietario dice chiusa la parte client di CA-0 per la «prova» |

G1 e G2 sono le fasi che toccano file condivisi; G3–G6 scrivono quasi solo in `client-web/src/career/**`. Il criterio di chiusura di CA-0
(partite contro computer e progressi lato server) resta a CA-0f, che sostituisce la fonte locale.

## 2. Dove entrano nella shell

- **Una quarta scheda «Carriera» nell'hub**, accanto a Gioca, Collezione e Profilo, con l'elenco delle carriere; aprire una carriera porta
  a una vista a schermo intero come il tavolo, con il percorso `#/carriera/<id>` dopo l'accesso (indietro del browser e «Esci» tornano
  all'hub). La vista non dipende da `Session`: riceve una `CareerSource`. Così `VerifyCareers` e il banco la aprono anche da
  `#/carriera/prova` prima dell'accesso, solo nella build con l'interruttore acceso, senza server né porte di gioco.
- **Interruttore di build** (variabile letta da `vite.config.ts`, costante per il compilatore): spento di default, quindi la build di DE-1
  non ha la scheda, il codice delle carriere e i loro asset. Acceso con `Serve -Careers` e nei verificatori delle carriere. Un
  interruttore a runtime (`?carriere`) è scartato: manderebbe agli amici asset e codice non finiti e conterebbe in `Size`.
- Si spegne, cioè si toglie, quando CA-0f collega la fonte del server (domanda 2).

## 3. Da dove arrivano i dati senza server

- **Import alla build, niente copie.** La fonte locale importa i pacchetti committati `tools/carriere/pacchetti/*.json` con un import
  Vite (come le regole da `docs/game-rules.md`, `fs.allow` allargato a quella cartella), li valida con `comeCarriera` di
  `tools/carriere/src/valida.ts` e controlla forma del pacchetto e versione del formato che sa leggere. Il convertitore non entra nel
  bundle: una prova di G1 lo controlla sul `dist`.
- **La parte di scena del cast** (velocità, animazione, bocca, innalzamento, testa) non è nel pacchetto: `castUsato` la esclude apposta
  «perché è della scena di dialogo (CA-0g)». La legge il client dal `cast.json` spostato in G0 in `tools/carriere/`; il pacchetto resta
  com'è e nessuna versione cambia.
- **La cucitura per CA-0f** è `CareerSource`: `list()`, `open(id)` → pacchetto, cast di scena e stato, `act(azione)` → stato nuovo
  (avanti, salta, scelta, scelta del giocatore o della catena, esito della partita, achievement). La scena e la bacheca vedono solo
  pacchetto, stato e la `vista` calcolata dal motore condiviso; CA-0f aggiunge una fonte che parla col server e la scena non si riscrive.
  Le tracce di conformità di G0 sono il contratto: lo stesso giro deve dare lo stesso stato col motore TS e con quello del server.
- **Direzione delle dipendenze:** `client-web` → `tools/carriere`; `prototipi/carriere` → `tools/carriere`; `tools/carriere` → nulla.
  Mai `client-web` ↔ `prototipi/carriere`.

## 4. Progressi e partite prima di CA-0f

- **Salvataggio locale provvisorio** (`localStorage`, una chiave per utente, carriera e versione del pacchetto), dietro la stessa
  `CareerSource`, con «Ricomincia da capo». Non si migra: con CA-0f i progressi locali si buttano. Senza salvataggio la prova degli otto
  nodi si rifarebbe a ogni ricarica.
- **Partite simulate.** Un nodo con partita mostra il cartoncino dell'incontro (alleato, avversario, modo, livello, modificatori dichiarati
  e «non applicati fino a CA-0f») e i pulsanti Vinci, Perdi, Salta del prototipo. Una partita vera oggi non è possibile senza server:
  l'open 1vCom sceglie il mazzo del giocatore ma non l'avversario, e quick 1vCom estrae lo starter a caso; una partita vera con avversario
  sbagliato insegnerebbe il contrario della storia e il suo esito non sarebbe affidabile. Con CA-0f il pulsante diventa «Gioca», con
  Facile o Normale di SB-30a.
- **Modificatori:** nessuno applicato prima di CA-0f; la «prova» non ne ha.

## 5. Asset

- **Carriera del client: solo la «prova»** (criterio di chiusura di CA-0). Tutorial e principale restano giocabili nel prototipo; la fonte
  li sa leggere, ma i loro asset non entrano finché CA-1 e CA-2 non partono.
- **Elenco della «prova»**, calcolato dal generatore da pacchetto e cast, non a mano: 14 ritratti di Mara, Spazienzio e Piera e le 14
  versioni con la bocca; S1, S1 con l'insegna spenta, S2, S2 col disordine; la bici, Grappino seduto e che russa; cornice e sei puntine
  della bacheca; tre font.
- **Formato:** WebP con trasparenza, derivati ridotti generati da `docs/design/carriere/asset/` e committati con l'inventario, come
  l'atlante: ritratti 683×1024 (2,7 MiB decodificati invece di 6), sfondi 1536×1024 come sono, sprite e puntine alla misura con cui si
  disegnano. Le misure finali le fissa G2 confrontando le catture a 1366×768 e 390×844 (il prototipo rimpicciolisce già alla tela: la
  scheda grafica senza mipmap fa scintillare l'inchiostro). Stima del picco di una scena: sfondo 6 + due ritratti con bocca 10,8 + uno
  sprite e la dissolvenza di una variante, circa 24 MiB.
- **Effetto su `Size`, `BASE_750`, tetto:** interruttore spento, nessuno; `BASE_750` non dipende dalla scena. Acceso, la regola della
  domanda 4. Scena e tavolo non sono mai insieme sullo schermo: le texture delle carriere si caricano per nodo e si liberano all'uscita.
- **Ripieghi:** li risolve il motore come nel prototipo (espressione → ripiego del cast; sfondo → variante o ripiego), senza segni sullo
  schermo; un ripiego usato è un avviso in console e una voce del rapporto di `VerifyCareers`, non un difetto. Un'immagine che manca del
  tutto è un errore del generatore, che fallisce.

## 6. Che cosa si porta e che cosa si riscrive

- **Si sposta, non si copia (G0):** motore del giro e mappa, cioè la logica che CA-0f deve riprodurre.
- **Si porta nel client e il client ne diventa il proprietario:** le funzioni pure dell'aspetto, `animazione.ts`, `bacheca.ts`,
  `movimentiBacheca.ts`, il modello del testo di `ui/testo.ts` e il disegno WebGL di `ui/maglia.ts`, con le loro prove. Il prototipo le
  tiene come riferimento congelato: un cambiamento d'aspetto si fa d'ora in poi nel client.
- **Si riscrive nello stack del client:** i componenti React (`Gioco`, `Ritratto`, `Bacheca`, `Pannelli`, `disegno`), con `PressButton`,
  i gruppi da tastiera di `a11y.ts` e le aree sicure; testi dell'interfaccia in italiano, codice in inglese come il resto del client.
- **Restano nel prototipo:** l'elenco delle storie in prova, `?mosca`, `?angolo`, `?allenta`, il livello dei ritratti «✦», il pannello
  dello stato, `-Task Phone`.
- **Banco:** `client-web/tools/career-bench.mjs`, porta d'anteprima propria (4322) e nessun server; è una misura, quindi esclusiva.
  **Con ST-1:** la geometria della scena è livello 1 (prove Node, tutte le viewport e i due orientamenti), `VerifyCareers` è un giro di
  livello 2 scelto quando cambiano i file delle carriere, il banco entra nella matrice di fine tappa. CA-0g non tocca `verify-all.mjs`:
  i suoi verificatori li aggancia ST-1 quando definisce la scelta per file.

## 7. Coordinamento con ST-1, DE-1 e l'atlante di SB-32

| File | Chi altro lo scrive | Regola |
|---|---|---|
| `run.ps1`, `package.json` | ST-1, DE-1 | G1 e G3 non in parallelo a una fase di ST-1 o DE-1 che li scrive |
| `vite.config.ts`, `main.tsx` | DE-1 (build servita, registrazione chiusa) | G1 non in parallelo a DE-1 su questi file |
| `hub.tsx` | DE-1 se nasconde voci agli amici | come sopra |
| inventario degli asset, `assets.test.ts`, `size.mjs`, `size.json` | ingresso di SB-32 nell'atlante | G2 **dopo** l'ingresso dei lotti 1–6, mai insieme; `Size` sempre con `BM_OUT` |
| `client-web/README.md`, `aree-protette.md`, `CONTRIBUTING.md` | tutti | sezioni proprie; al pull si tengono le righe di entrambi |

**Verifiche esclusive:** le Playwright usano 8080 e 4320 (una alla volta per macchina, mai con Maven né con una misura del Set Base); il
banco è una misura e gira da solo. **In parallelo:** G0 a tutto (solo `tools/carriere` e `prototipi/carriere`, Node isolato, niente
porte); G3–G6 a ST-1 e DE-1 per i file, con il turno delle verifiche assegnato dalla regia. **Non in parallelo:** G1 con DE-1 e con le
fasi di ST-1 su `run.ps1`; G2 con l'ingresso di SB-32 nell'atlante.

## 8. Righe proposte (non scritte)

**`docs/aree-protette.md`:**

- *Carriere*, colonna «Se cambia»: il cast si sposta in `tools/carriere/cast.json`; aggiunta: «il motore condiviso
  (`tools/carriere/src/gioco/`) o lo strumento → anche `./client-web/run.ps1 -Task Test` e `-Task Build`».
- *Client web*, riga nuova: «la scena o la bacheca delle carriere (`client-web/src/career/**`, asset e generatore delle carriere) →
  `Test`, `Build`, `Size` a interruttore spento e acceso, `VerifyCareers` a 1366×768, 844×390 e 390×844, il banco prima e dopo, da solo
  sulla macchina | verdi; zero difetti al banco; `Size` della build normale invariato».
- *Client web*, riga nuova: «hub o instradamento (`main.tsx`, `hub.tsx`) → `VerifyPublic` e `VerifyModes` a interruttore spento».
- *Strumenti condivisi*: `career-bench.mjs` fra le misure esclusive.

**`CONTRIBUTING.md`**, nella parte delle carriere: `./client-web/run.ps1 -Task Serve -Careers`, `-Task CareerAssets` (derivati e
inventario), `-Task VerifyCareers`, `-Task CareerBench`; e che dopo una modifica allo strumento o al motore girano anche le prove del
client.

**Osservazione per la regia del client, fuori perimetro:** [verifiche del client](../../verifiche-client.md#punti-di-revisione) dice
ancora «tetto C4 di 32 MiB»; `size.mjs` e il README dicono 48 MiB (D197 (5)).

## 9. Domande per il proprietario

1. **Fasi, ordine e macchina.** G0 subito (non tocca il client), G1 dopo DE-1 su `vite.config.ts` e `main.tsx`, G2 dopo l'ingresso di
   SB-32 nell'atlante, poi G3–G7 in fila. Su quale macchina? **Raccomando:** fasi e ordine come sopra; CA-0g sul portatile, come le
   carriere, con le Playwright e il banco mai insieme alle misure del Set Base; ST-1 e DE-1 sull'altra.
2. **Interruttore.** Le carriere stanno dietro un interruttore di build spento, quindi nella build di DE-1 non ci sono, fino alla
   chiusura di CA-0f? **Raccomando:** sì; nel client solo la «prova»; tutorial e principale con CA-1 e CA-2.
3. **Progressi e partite.** Salvataggio locale provvisorio senza migrazione e partite simulate, con il cartoncino dell'incontro, fino a
   CA-0f? **Raccomando:** sì; le alternative (nulla salvato; partite vere con l'avversario sbagliato) costano prove ripetute o insegnano il
   contrario della storia.
4. **`Size` delle carriere.** Gli asset delle carriere stanno fuori dalla build normale e fuori dai suoi limiti, che non cambiano; per la
   build con l'interruttore acceso una regola a parte: picco di texture decodificate di una scena o della bacheca entro **32 MiB**,
   derivati ridotti (ritratti 683×1024), peso scaricato per carriera solo riportato, da decidere in DE-1 col caricamento mirato.
   **Raccomando:** sì, con le misure finali dei derivati fissate in G2 sulle catture.
5. **Font.** Eccezione a C4-3 per i tre font OFL (Russo One, League Gothic, Caveat Brush), locali, con licenza, solo nella parte delle
   carriere, sottoinsieme di caratteri latini, controllata da `assets.test.ts`? **Raccomando:** sì; senza, scena e bacheca perdono il
   carattere scelto nelle Fasi D e F del prototipo.

## Decisione del proprietario

30 novembre 2026, sulla revisione della regia: «Come raccomandi tu». Le domande 1–5 sono decise come le raccomandazioni del §9
([DC9](../../ca-plan.md#decisioni)). La regia ha verificato sul codice i vincoli citati (`size.mjs` con il tetto di 48 MiB, la prova C4-3
di `assets.test.ts`, l'esclusione della parte di scena del cast in `pacchetto.ts`) e rifatto le verifiche «Sempre» dei documenti, verdi.
L'osservazione sul tetto di 32 MiB in `verifiche-client.md` va alla regia del client. Prossima la fase G0.

**Correzione del 30 novembre 2026 ([DC11](../../ca-plan.md#decisioni)):** le risposte alle domande 4 e 5 cambiano. Asset delle carriere
caricati per carriera con un tetto di 32 MiB di texture decodificate **per schermata** e peso solo riportato; i font OFL originali, non
modificati e nell'inventario diventano una regola del client, non un'eccezione delle carriere.

## Scelte prese

- Cartella `client-web/src/career/`, codice in inglese, testi in italiano; dati e nomi del formato restano quelli del pacchetto.
- Disegno dei ritratti col WebGL del prototipo, non con Pixi: è piccolo, provato dal banco, e tiene la scena nella shell HTML come chiede la
  roadmap.
- Porta 4322 per l'anteprima del banco (4320 client, 4330–4331 prototipo).
- Geometria della scena provata anche a 750×292, come prova Node e non come Playwright.

## Stato del lavoro

- 30 novembre 2026, letture: piano, metodo, chiusura del prototipo, specifica, bacheca, illustrazioni, formato, strumento e pacchetti,
  sorgenti del prototipo e del client, `size.mjs`, tabella delle aree, roadmap, piano del Set Base. Misurati pesi e texture.
- 30 novembre 2026, scrittura: questo rapporto, riga, sezione e Ripartenza del piano. Verifiche «Sempre» dei soli documenti; poi STOP.
