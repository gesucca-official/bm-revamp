# CA-1m2 — FFA e partite 1 e 2 del tutorial

> **Chiusa secondo [DC46](../../ca-plan.md#decisioni)** ([sotto](#chiusura-secondo-dc46)): la V5S non regge la conferma, resta la V5;
> FFA del tutorial come eccezione dichiarata, con `Bersagli` fra i computer e liste ffa-a nel catalogo 0.4. Il resto del rapporto è lo
> STOP 4 che DC46 ha deciso.

**Esito: fermo su STOP 4 per la FFA e per il colpo annunciato di DC45 (1); partita 1 con la V5 dentro le soglie e nel catalogo.** Passo
diretto, 5 dicembre 2026, avviato dalla regia col via del proprietario («Sì, avvialo»), su [DC44](../../ca-plan.md#decisioni), corretto
in corsa da [DC45](../../ca-plan.md#decisioni). Il server applica `Bersagli` per i soli computer del tutorial, solo in tutti contro tutti,
anche con `verso` per computer, con un decoratore della politica del computer lato carriera (nessun file di `model/**`); il regolamento
non cambia. Due giri di misura, 42 configurazioni, 84.000 partite su 96.000:

- **giro DC44:** la partita 1 con la V5 passa ogni soglia, anche su semi nuovi, ed entra nel catalogo (0.3); la FFA coi computer che si
  colpiscono fra loro resta sotto la soglia del guidato (al più 0,900 da Mara, 0,717 da Spazienzio, contro 0,95);
- **giro DC45:** nulla passa. Con SPEDIAMOTI DUNQUE IN O-AHIO i pareggi dell'ingenuo nella partita 1 salgono sopra il tetto del 12%
  (limite alto 0,130), e la V5 senza gli Annuncia a vuoto fa peggio (vittorie 0,634 sul limite basso); con Alla Goccia i pareggi
  dell'ingenuo nella partita 2 superano il 5% (0,0675); la FFA con `verso` per computer crolla (guidato al più 0,532, ingenuo al più
  0,192), perché Piera non la colpisce nessuno.

Nessuna lista cambia per DC45; il catalogo 0.3 dice in M2 la regola nuova per gli avversari nominati da `Bersagli`, e lo strumento la
controlla.
Verifiche verdi tranne un rosso noto: `TestServerContext` con la sola R36 («noto, voce R36»), `CareerContextTest` verde.

## Chiusura secondo DC46

Il proprietario ha deciso le domande dello STOP 4 ([DC46](../../ca-plan.md#decisioni), «Come raccomandi»).

- **Conferma della V5S** (DC46 (3)): stesso banco, semi 2001–4000, 2 configurazioni (4.000 partite; blocco 88.000 su 96.000). Il tetto
  dei pareggi dell'ingenuo nella partita 1 è al 13%; nel banco il tetto passa da 0,12 a 0,13 (solo il test).

  | Partita 1, V5S, semi 2001–4000 | Vittorie (limite basso) | Pareggi (limite alto) | Mediana turni | Esito |
  |---|---|---|---|---|
  | G | 0,9935 (0,989) | 0,0045 (0,0085) | 10 | passa |
  | I | 0,730 (0,710) | 0,117 (0,132) | 14 | pareggi sopra il 13% |

  I pareggi dell'ingenuo restano all'11,7%, ma il limite alto è 13,2%, sopra il 13%: **resta la V5**, che passa su entrambi i gruppi di
  semi. Vittorie e vittorie con almeno 3 turni della V5S tengono.
- **FFA** (DC46 (1), (2)): nel catalogo **0.4** entra `se-le-danno-fra-loro` (Bersagli, `chi: computer; verso: computer`, nome e testo
  provvisori), e le liste `cotti-piera`, `cotti-spazienzio` e `cotti-mara` diventano le liste ffa-a (N 16 ciascuna). M3 la dice
  eccezione dichiarata, coi numeri del giro DC44 (guidato 0,900 da Mara e 0,717 da Spazienzio, ingenuo 0,797 e 0,658). La prova dello
  strumento conta il modificatore nuovo e controlla la sua forma.
- **Partita 2** invariata; **`formato.md`** non toccato (CA-1b). Nessun codice del server cambia.
- **Verifiche:**
  - strumento: `Check` uscita 0 (catalogo 0.4, 10 modificatori, 0 errori; 3 pacchetti, 0 errori), `Test` 74 su 74;
  - prototipo: `Check` 0 errori, `Test` 107 su 107;
  - `client-web`: `Build` uscita 0 (`tsc` e `vite build`), `Test` 504 su 505.
  - `check-links` 0 link rotti, `check-rules` verde, `git diff --check` pulito.

  Il client importa lo strumento (`career/package-reader.ts`), quindi la tabella delle aree protette chiede anche `client-web` e il
  prototipo. Li avevo saltati per la modifica dello strumento di DC45 e li ho fatti qui.
- **Rosso già presente, non di CA-1m2:** `client-web` `Test`, `tests/public.test.ts:20` («rules: every heading…»). L'indice atteso delle
  sezioni del regolamento non ha `R06a`, entrata col regolamento 2.6 di EC-1b. La prova non cambia da C5-2, e CA-1m2 non tocca né il
  regolamento né `client-web/`. Non è in [rossi-noti](../rossi-noti.md): è un seguito per la regia (domanda 5).

## Tappe

- **Avvio.** Base `ebd66b4a`, working tree pulito, main 12 commit avanti a origin (nessun push); `git fetch`: origin non è avanti.
  Nessun altro esecutore sulla macchina: verifiche esclusive e misura a questo blocco.
- **Dove si aggancia `Bersagli` (punto 1).** Il computer sceglie in `BotPlayer.chooseMove` fra le `LegalMove` di `BotView`, tramite la
  sua `BotPolicy` (interfaccia pubblica, fissata alla costruzione): un decoratore lato carriera (`career/CareerBersagli`) che toglie le mosse
  verso posti fuori da `verso` prima di passarle alla politica del livello vincola il bersaglio senza toccare `model/**` né i bot.
  Entra dove nasce il computer della carriera, cioè dagli overload di carriera di CA-1m in `service/factories/`; niente STOP 1.
- **Regolamento (punto 2).** Nessun testo cambia: R08a (4) definisce già la primitiva («Bersagli: in tutti contro tutti, i computer indicati
  scelgono il bersaglio solo fra i posti indicati quando la carta lo consente, altrimenti come sempre (R03)»), e R01 lega la giocabilità a
  ciò «che il gioco non applica ancora», senza elencare le primitive applicate: quali lo siano è stato del server, non regola.
- **Server (punto 3).** `CareerBersagli`, `CareerPlayability` e `CareerMatches.play` l'accettano solo nel tutorial e solo in FFA; overload
  di carriera nelle fabbriche. Prove mirate verdi.
- **Piano della misura (punto 4), fissato prima di ogni numero.** Banco di CA-1m (`TutorialMazzoMeasureTest`, 2.000 partite per
  configurazione, Wilson 95%, guidato = Normale, ingenuo = Facile), computer della FFA con `Bersagli` `chi: computer; verso: computer`
  avvolti da `TutorialSeats.bersagli` con lo stesso codice del server. Budget: un giro, al più 24 configurazioni (48.000 partite).
  **Selezione** sui semi 1–2000 (18): partita 1 con V5 (2); FFA da Mara e da Spazienzio con le liste ffa-a, della proposta, ffa-b e
  ffa-c (16). **Conferma** sui semi 2001–4000, nuovi, per le sole liste scelte (al più 6: FFA 4, V5 2), contro la stima ottimista della
  scelta sugli stessi semi. Una lista entra nel catalogo se passa la selezione; se la conferma la porta sotto soglia, STOP 4 coi numeri.
  Prima del giro, una prova di funzionamento da 10 partite per configurazione (fuori budget, non usata per scegliere).
- **Misura, giro DC44.** Selezione 18 configurazioni; conferma della sola V5 (2): nessuna lista FFA da confermare. STOP 4 per la FFA.
- **Catalogo (punto 5)** 0.3 con V5; strumento: `Check` e `Test` verdi, solo l'asserzione della versione del catalogo cambia.
- **Mutazioni** del server 9 su 9 uccise (sotto). La regia ha chiesto di non misurare oltre prima della sua decisione, che è DC45.
- **Correzione DC45 (5 dicembre 2026), stesso blocco.** Dopo il giro DC44 il proprietario accoglie il [parere di Fable](ca-1-parere-fable.md)
  ([DC45](../../ca-plan.md#decisioni)): un colpo annunciato per avversario nelle partite 1 e 2, `Bersagli` con `verso` per computer nella
  FFA, budget del blocco 96.000 partite (le 40.000 del giro DC44 contano: restano 56.000, al più 28 configurazioni, un solo giro nuovo),
  soglie invariate. Riparto dal punto 4: strumento (`tools/carriere/**`, l'avversario nominato da `Bersagli` che non siede su ogni
  percorso), banco con più `Bersagli` per insieme di liste, prova del server coi due `Bersagli` per computer.
- **Piano del giro DC45, fissato prima di ogni numero.** Stesso banco, stesse soglie. Nella FFA due `Bersagli`: «chi: mara, spazienzio;
  verso: giocatore» (il computer lasciato in scena 3, che dipende dal percorso) e «chi: piera; verso: mara, spazienzio» (l'altro computer).
  **Selezione** sui semi 1–2000 (22 configurazioni):
  - partita 1, G e I: **V5S**, la V5 con SPEDIAMOTI DUNQUE IN O-AHIO al posto di una PAZIENZA: FINITA (N 12, DC45 (1)); **V5-0**, la V5
    senza i tre Annuncia a vuoto (PAZIENZA: FINITA ×2, SGOMBERIAMOVI; N 9), il ripiego di DC45 (1), misurato qui perché non entri senza
    numeri (4);
  - partita 2, G e I: `grappino-spazienzio` com'è e `grappino-piera` con un Alla Goccia in più (N 13) (2);
  - FFA da Mara e da Spazienzio, G e I, con le liste ffa-a, della proposta, ffa-b e ffa-c del giro DC44 (16).

  **Conferma** sui semi 2001–4000, nuovi (al più 6): le liste FFA scelte (4) e la lista scelta della partita 1 (2); se nessuna lista FFA
  passa, le 4 configurazioni libere confermano la partita 2 (2). **Regole di scelta:** partita 1, V5S se passa, altrimenti V5-0 se passa,
  altrimenti resta la V5 (già confermata); partita 2, la lista con Alla Goccia se passa, altrimenti restano quelle del catalogo; FFA,
  l'insieme che passa ogni soglia su entrambi i percorsi col limite basso del guidato più alto. Una lista entra nel catalogo se passa la
  selezione e la conferma; altrimenti STOP 4 coi numeri. Prima, la prova di funzionamento da 10 partite per configurazione (fuori
  budget, non usata per scegliere): i due decoratori siedono ai posti 1 e 2 su entrambi i percorsi.
- **Misura, giro DC45.** Selezione 22 configurazioni, 44.000 partite: nessuna lista passa, quindi per le regole di scelta non c'è niente
  da confermare e le 6 configurazioni di conferma non si spendono. STOP 4. Catalogo: solo il testo di M2 e la revisione 0.3; strumento:
  `Check` e `Test` verdi, con la prova nuova; mutazioni dello strumento 2 su 2 uccise; poi le verifiche.

## Perimetro

Dentro il prompt. Letture da dire:

- **`service/factories/`:** «gli overload di carriera di CA-1m, solo se `Bersagli` deve passarci». Ci deve passare (la politica di un
  `BotPlayer` è fissata alla costruzione e la costruisce `PlayerFactoryServiceImpl`), e non bastava cambiare la firma degli overload di
  CA-1m senza rompere i chiamanti: accanto a ciascuno c'è un overload fratello con il decoratore (`craftCareerGame` a 7 argomenti,
  `craftCareerComputer` a 4); quelli di CA-1m delegano o restano com'erano. Quick, open e PvP non cambiano (prova con uno spy, sotto).
- **`tools/carriere/**`:** nel giro DC44 cambiava solo l'asserzione della versione del catalogo vero (`'0.2'` → `'0.3'`) nella prova
  dello strumento. Con DC45 la regia l'ha messo nel perimetro proprio per l'avversario nominato da `Bersagli` che non siede su ogni
  percorso: cambiano `src/modificatori.ts` (`assentiDalTavolo`) e la sua prova.
- **`docs/carriere/formato.md`** (F12) elenca fra gli errori «un avversario nominato da un modificatore che non siede al tavolo come
  avversario su qualche percorso», senza l'eccezione di `Bersagli` che ora dice il catalogo (M2). È fuori dal perimetro e non l'ho
  toccato: CA-1b porta il formato a 1.1 e può allinearlo (domanda 4).
- `server/src/test/**`: oltre ai test nuovi e al banco (`TutorialMazzoMeasureTest`, `TutorialSeats`), il motore del banco
  `TutorialMeasureTest.play` riceve il decoratore per posto (3 righe; senza decoratore la sequenza dei generatori è quella di prima, e V5
  riproduce i numeri di CA-1m alla cifra).
- Nessun file di `com/gsc/bm/model/**` né del caricatore del set; pacchetti di `tools/carriere/pacchetti/` invariati; `client-web/` non
  toccato; `docs/api.md` non cambia (il server manda le stesse risposte; cambia solo come gioca un computer del tutorial).

## Cosa cambia

**Server, carriere** (`career/**`):

- `CareerBersagli` (nuova). `forma`: `chi` e `verso` elenchi non vuoti di posti, `chi` mai `giocatore`, solo in tutti contro tutti.
  `politiche`: per ogni computer che `chi` nomina (tutti con `computer`, o per nome), il decoratore con i posti di `verso` (il giocatore
  con `giocatore`, ogni computer con `computer`, o per nome); due `Bersagli` sullo stesso posto (R08a (6)) o uno in un duello sono
  rifiutati all'avvio. `BersagliPolicy`: decoratore di `BotPolicy`, senza stato e serializzabile come ogni politica; rifiuta di avvolgere
  un Difficile o un Maestro (`LivePolicy`, che la partita riattacca per tipo) e un secondo decoratore.
- **Ripiego (scelta):** carta per carta. Se una carta ha almeno una mossa verso un posto di `verso` vivo, le sue mosse verso gli altri
  avversari si tolgono; se non ne ha (posti di `verso` a terra, nessun oggetto da prendere lì), la carta tiene tutte le sue mosse. Le
  mosse su di sé o sui propri oggetti non si toccano mai. Poi sceglie la politica del livello, con la stessa vista e lo stesso
  generatore. È la lettura letterale di R08a, «quando la carta lo consente, altrimenti come sempre»: un ripiego per partita intera
  (finché un posto di `verso` è vivo, mai il giocatore) lascerebbe senza mossa le carte che non possono colpirlo.
- I posti di `verso` si risolvono sulla vista: gli avversari di `BotView` sono gli altri posti nell'ordine della partita (lo stesso ordine
  che `CareerMatches.play` già usa per gli `playerId` degli avversari); se il numero dei posti non torna, il decoratore lancia invece di
  indovinare.
- `CareerPlayability`: `Bersagli` nel tutorial non rende la carriera non giocabile, se ha la forma giusta e sta in una partita `ffa`;
  altrimenti «Bersagli non conforme a R08a, …». Fuori dal tutorial, e per Vista, Pesca, Recupero e Protezione ovunque, come prima.
- `CareerMatches.play`: stessa condizione al momento di giocare; i decoratori vanno alla fabbrica con i mazzi di `Mazzo`.

**Fabbriche:** `craftCareerGame(…, regular, bersagli)` (posto 1 il primo computer; posto 0 o oltre i computer rifiutati) e
`craftCareerComputer(deck, level, regular|null, bersagli)`; senza decoratore i percorsi di CA-0f e CA-1m sono quelli di prima.

**Archivio:** per i computer avvolti `configuration.computers[].policy` vale `BersagliPolicy` (il livello resta `FACILE`); i modificatori
della partita sono già nel contesto di carriera dell'archivio (R08a (2)). Oggi nessun pacchetto ha `Bersagli` nel tutorial: nessuna partita
archiviata cambia finché CA-1b non lo mette.

**Catalogo 0.3** (`docs/carriere/modificatori.md`): `kebab-spazienzio` diventa la V5 (N 12, senza carte di danno), M3 e revisione lo dicono
con DC44 (2). Le liste della FFA restano quelle della proposta; la riga `Bersagli` della FFA non entra (scelta, sotto). Con DC45 (2), in
M2: per `Bersagli` un avversario nominato può non sedere al tavolo su qualche percorso, se su ogni percorso siedono almeno un posto di
`chi` e uno di `verso` (il computer lasciato in scena 3 dipende dal percorso). M3 dice che il colpo annunciato di DC45 (1) non entra.
Una sola versione per il blocco: la 0.3 non era ancora stata consegnata.

**Strumento** (`tools/carriere/src/modificatori.ts`): `assentiDalTavolo` tratta `Bersagli` a parte. Su ogni tavolo del percorso servono
almeno un posto di `chi` fra gli avversari (o `computer` con un avversario) e uno di `verso` (anche `giocatore`); un nominato che lì non
siede non conta. Se un parametro resta vuoto, l'errore di prima nomina i suoi avversari. Per le altre primitive non cambia niente. Il
server già si comporta così: un nome che non siede non avvolge nessuno (`chi`) e non aggiunge bersagli (`verso`).

**Banco:** un insieme di liste può portare una lista di coppie `chi`, `verso` (DC45: una per computer); `TutorialSeats.bersagli` mette i
`Bersagli` b0, b1, … sulla partita 3 del pacchetto e li risolve come il server.

## Misura

### Giro DC44

Banco [`TutorialMazzoMeasureTest`](../../../server/src/test/java/com/gsc/bm/sim/TutorialMazzoMeasureTest.java) (`-Dsim.ca1m`), un insieme di
liste può portare `"bersagli": {"chi", "verso"}`: nella FFA i computer giocano col decoratore che `TutorialSeats.bersagli` costruisce dal
pacchetto vero del tutorial (tre `Mazzo` più un `Bersagli` sulla partita 3), letto, controllato da `CareerPlayability` e risolto da
`CareerBersagli.politiche`, come in `CareerMatches.play`. Soglie di DC43 (1) sul limite basso delle vittorie e alto dei pareggi; nella
partita 1 il tetto dei pareggi dell'ingenuo è 12% (DC44 (2)). Dati: [misura.json](ca-1m2/misura.json).

| Partita, liste | Rif. | Vittorie (limite basso) | Pareggi (limite alto) | Prima morte (mediana) | Esito |
|---|---|---|---|---|---|
| 1, V5, semi 1–2000 | G | 0,999 (0,996) | 0,001 (0,004) | — | passa |
| 1, V5, semi 1–2000 | I | 0,820 (0,803) | 0,105 (0,119) | — | passa (tetto 12%) |
| 1, V5, semi 2001–4000 | G | 0,9995 (0,997) | 0,0005 (0,003) | — | passa |
| 1, V5, semi 2001–4000 | I | 0,834 (0,817) | 0,091 (0,104) | — | passa (tetto 12%) |
| FFA da Mara, ffa-a | G / I | 0,900 (0,886) / 0,797 (0,779) | 0,054 (0,064) / 0,082 (0,094) | turno 7 / 11 | no |
| FFA da Mara, proposta | G / I | 0,873 (0,857) / 0,744 (0,724) | 0,073 (0,085) / 0,103 (0,117) | 7 / 11 | no |
| FFA da Mara, ffa-b | G / I | 0,801 (0,783) / 0,646 (0,624) | 0,113 (0,127) / 0,132 (0,147) | 11 / 13 | no |
| FFA da Mara, ffa-c | G / I | 0,677 (0,656) / 0,698 (0,678) | 0,188 (0,206) / 0,128 (0,143) | 11 / 12 | no |
| FFA da Spazienzio, ffa-a | G / I | 0,717 (0,697) / 0,658 (0,637) | 0,092 (0,106) / 0,117 (0,132) | 5 / 11 | no |
| FFA da Spazienzio, proposta | G / I | 0,558 (0,536) / 0,675 (0,654) | 0,139 (0,154) / 0,116 (0,131) | 5 / 11 | no |
| FFA da Spazienzio, ffa-b | G / I | 0,265 (0,246) / 0,629 (0,607) | 0,151 (0,167) / 0,136 (0,152) | 7 / 13 | no |
| FFA da Spazienzio, ffa-c | G / I | 0,296 (0,276) / 0,684 (0,663) | 0,159 (0,176) / 0,124 (0,139) | 6 / 12 | no |

- **Partita 1:** la V5 sui semi 1–2000 riproduce alla cifra la misura di CA-1m (stessi semi, stesso codice senza decoratore) e passa col
  tetto del 12%; sui semi nuovi 2001–4000 passa con più margine (pareggi dell'ingenuo 9,1%, limite alto 10,4%). Vittorie con almeno 3
  turni: tutte; mediana 10 (G) e 14 (I) turni.
- **FFA, cosa cambia con `Bersagli`:** rispetto a CA-1m il guidato sale da 0,54 a 0,90 da Mara e da 0,42 a 0,72 da Spazienzio, l'ingenuo da
  0,28 a 0,80 e da 0,22 a 0,66. L'ingenuo da Mara con ffa-a passa le vittorie (0,779 ≥ 0,60) ma non i pareggi (0,094 > 0,05).
- **Perché non basta:** il decoratore fa il suo lavoro finché i due computer sono vivi; il guidato però ne abbatte uno presto (prima
  morte mediana al turno 5–7, l'ingenuo all'11–13), e da lì il superstite non ha più bersagli in `verso` e, come R08a vuole, torna sul
  giocatore quasi intero. Il caso peggiore è da Spazienzio: il guidato fa cadere Mara, fragile, e resta in duello con Piera, che vince il
  18–58% delle partite (con ffa-b e ffa-c Piera ha liste innocue ma Spazienzio pure, senza danni). I pareggi (5–19%) sono i due che
  cadono insieme nel duello finale. Le liste innocue (ffa-b, ffa-c, che toccano i soli computer) non aiutano: i computer si fanno meno
  male fra loro, e il superstite arriva al duello finale più intero.
- **Scelta sugli stessi semi:** la V5 è stata scelta da CA-1m sui semi 1–2000 e qui riconfermata sugli stessi; la conferma su 2001–4000
  toglie il dubbio (numeri migliori, non peggiori). Per la FFA non c'è scelta da correggere: nessuna lista passa.

**Budget del giro:** 18 + 2 configurazioni, 40.000 partite su 48.000; le 4 configurazioni di conferma della FFA non sono servite.

### Giro DC45

Stesso banco, semi 1–2000, piano sopra (Tappe). Nella FFA due `Bersagli`: «chi: mara, spazienzio; verso: giocatore» e «chi: piera;
verso: mara, spazienzio». Da Mara il computer lasciato è Spazienzio, da Spazienzio è Mara.

| Partita, liste | Rif. | Vittorie (limite basso) | Pareggi (limite alto) | Mediana turni | Esito |
|---|---|---|---|---|---|
| 1, V5S (SPEDIAMOTI al posto di una PAZIENZA: FINITA, N 12) | G | 0,995 (0,991) | 0,0045 (0,0085) | 10 | passa |
| 1, V5S | I | 0,729 (0,709) | 0,115 (0,130) | 14 | pareggi sopra il 12% |
| 1, V5-0 (senza i tre Annuncia, N 9) | G | 0,989 (0,983) | 0,0095 (0,015) | 10 | passa |
| 1, V5-0 | I | 0,655 (0,634) | 0,142 (0,158) | 12 | vittorie e pareggi |
| 2, `grappino-spazienzio` 8 + `grappino-piera` con Alla Goccia (N 13) | G | 0,9975 (0,994) | 0,0025 (0,006) | 8 | passa |
| 2, stesse liste | I | 0,9225 (0,910) | 0,0565 (0,0675) | 11 | pareggi sopra il 5% |

Nella partita 2 col guidato anche le soglie della last resort passano: entrata 0,781 (0,762), turno mediano 7, giocata 0,741 (0,721),
lista del giocatore vista 0,958 sul limite basso. Vittorie con almeno 3 turni: tutte sopra 0,99 sul limite basso.

| FFA, liste | Vittorie G / I (limite basso) | Pareggi G / I (limite alto) | Prima morte G / I | Vittorie di Piera G / I |
|---|---|---|---|---|
| da Mara, ffa-a | 0,493 (0,471) / 0,134 (0,120) | 0,151 (0,167) / 0,085 (0,098) | 9 / 12 | 0,26 / 0,74 |
| da Mara, proposta | 0,274 (0,255) / 0,051 (0,042) | 0,162 (0,179) / 0,075 (0,087) | 9 / 11,5 | 0,45 / 0,82 |
| da Mara, ffa-b | 0,492 (0,470) / 0,112 (0,098) | 0,214 (0,233) / 0,094 (0,108) | 12 / 14 | 0,26 / 0,78 |
| da Mara, ffa-c | 0,362 (0,341) / 0,116 (0,102) | 0,251 (0,270) / 0,105 (0,119) | 12 / 13 | 0,32 / 0,77 |
| da Spazienzio, ffa-a | 0,532 (0,510) / 0,192 (0,175) | 0,108 (0,122) / 0,090 (0,103) | 5 / 12 | 0,35 / 0,66 |
| da Spazienzio, proposta | 0,291 (0,272) / 0,117 (0,104) | 0,100 (0,114) / 0,077 (0,089) | 5 / 12 | 0,59 / 0,77 |
| da Spazienzio, ffa-b | 0,161 (0,145) / 0,073 (0,062) | 0,114 (0,129) / 0,090 (0,103) | 7 / 13 | 0,73 / 0,80 |
| da Spazienzio, ffa-c | 0,100 (0,087) / 0,101 (0,088) | 0,072 (0,084) / 0,102 (0,116) | 6 / 12 | 0,83 / 0,77 |

Nessuna configurazione FFA passa: sotto la soglia nelle vittorie e sopra nei pareggi sempre; per l'ingenuo spesso anche le vittorie con
almeno 3 turni.

- **Partita 1:** SPEDIAMOTI rende Spazienzio più pericoloso. L'ingenuo scende da 0,820 a 0,729 e passa ancora le vittorie (0,709 ≥ 0,70),
  ma i pareggi vanno all'11,5% con limite alto 13,0%, sopra il tetto del 12%. Contro l'attesa, togliere i tre Annuncia a vuoto peggiora:
  con 9 carte l'ingenuo vince il 65,5% e pareggia il 14,2%. Il guidato passa con entrambe. Resta la V5 del giro DC44.
- **Partita 2:** Alla Goccia fa scendere l'ingenuo da 0,956 a 0,923 e porta i pareggi dal 3,6% (CA-1m) al 5,65%, sopra il 5% anche come
  stima, non solo come limite. Il guidato passa ogni soglia, last resort compresa. Restano le liste del catalogo.
- **FFA, perché crolla:** il computer lasciato colpisce solo il giocatore, Piera solo il computer lasciato, e Piera la colpisce solo il
  giocatore. Il computer lasciato lo colpiscono in due, e la prima morte arriva presto (mediana al turno 5–9 col guidato, con ffa-a e la
  proposta); il banco non registra chi cade per primo, ma le vittorie di Piera, molto più alte di quelle dell'altro, dicono che è lui. Il
  guidato ne esce consumato e resta in duello con una Piera quasi intera, che lì torna su di lui (R08a: «altrimenti come sempre»).
  L'ingenuo, che sparge i colpi, perde l'80–95% delle partite, e Piera ne vince il 66–82%. Rispetto al giro DC44 (computer contro
  computer) il guidato perde fra 0,10 e 0,60 di vittorie. «Una sola minaccia vera» c'è finché il computer lasciato è vivo, poi la seconda
  arriva intera.
- **Scelta sugli stessi semi:** qui non si è scelto niente. Tutto quel che non passa, non passa sui semi 1–2000; una conferma su semi
  nuovi non lo farebbe entrare per le regole fissate prima. Le due liste vicine al tetto sono V5S (pareggi 11,5%, limite alto 13,0%) e,
  meno, la partita 2 con Alla Goccia (5,65%, già sopra come stima): con altri semi la V5S potrebbe stare sotto il 12% di poco o no. La V5
  resta l'unica lista scelta sugli stessi semi, ed è stata confermata su semi nuovi nel giro DC44.

**Budget del giro:** 22 configurazioni, 44.000 partite su 56.000; le 6 di conferma non sono servite. **Blocco:** 42 configurazioni,
84.000 partite su 96.000. Dati di entrambi i giri: [misura.json](ca-1m2/misura.json).

## Proposta (STOP 4)

Due giri hanno esaurito le leve sulla mira dei computer. Con «fra loro» il superstite arriva intero sul giocatore dopo la prima morte;
con `verso` per computer Piera non la colpisce nessuno. Restano leve che non sono liste né mira. In ordine di costo:

1. **FFA come eccezione dichiarata, con le sue soglie.** È il seguito di DC45 (5), che in CA-1b dichiara già la FFA un'eccezione. La
   configurazione migliore misurata è quella del giro DC44, ffa-a coi computer che si colpiscono fra loro: guidato 0,900 da Mara e
   0,717 da Spazienzio, ingenuo 0,797 e 0,658, pareggi 5–12%. Serve una soglia della FFA decisa dal proprietario, come per la partita 1
   in DC44 (2). Nessun giro nuovo.
2. **Avversario a copione** (R03, R08a (3)): per esempio, il computer superstite passa per qualche turno o non usa la last resort.
   Tocca i bot e la partita viva (`model/**`, STOP 1 in questo blocco). È un blocco a sé, il più caro.
3. **Scena 3 non in FFA:** due duelli in fila contro i due computer, già coperti dalle primitive e dalle soglie dei duelli. Cambia la
   storia (CA-1b e dialoghi), non il server.

**Partite 1 e 2 (DC45 (1)):** restano V5 e le liste del catalogo, che passano. Se il proprietario vuole comunque il colpo annunciato,
la V5S passa tutto tranne il tetto dei pareggi dell'ingenuo, che dovrebbe salire al 13% (stima 11,5%). Per la partita 2 con Alla Goccia
servirebbe un tetto del 7% (stima 5,65%). L'indizio «l'avversario mostra una carta annunciata» di DC45 (3) si può ancora scrivere in
CA-1b: Spazienzio della V5 annuncia, a vuoto, e lo mostra.

## Prove nuove e mutazioni

- `CareerBersagliTest` (6): giocabilità (FFA del tutorial sì; duello, `chi` col giocatore, `verso` vuoto no; altra carriera e le altre
  quattro primitive nel tutorial «non ancora applicati»); decoratori ai soli computer di `chi`, mai al giocatore; duello e due `Bersagli`
  sullo stesso posto rifiutati; un Difficile o un secondo decoratore rifiutati; su una FFA vera i computer non colpiscono mai il
  giocatore in 300 scelte e si colpiscono fra loro, e con Piera a terra Spazienzio torna sul giocatore (ripiego); `filtra` carta per
  carta; `verso: giocatore` mira solo al giocatore; tavolo con meno posti rifiutato. Con DC45 (+1): i due `Bersagli` per computer
  («chi: mara, spazienzio; verso: giocatore», «chi: piera; verso: mara, spazienzio») sono giocabili (punti diversi, R08a (6)) e, su
  entrambi i percorsi della scena 3, il computer lasciato mira al giocatore e mai a Piera, Piera al computer lasciato e mai al giocatore.
- `CareerBersagliFactoryTest` (2): con uno spy, quick 1vCom e open (Facile e Normale), PvP 1v1, FFA quick, carriera senza `Mazzo`, con
  `Mazzo` e con mappa vuota non chiamano mai l'overload nuovo e nessun computer è avvolto; il decoratore va al solo suo posto, insieme a
  `Mazzo`; posto 0 e oltre i computer rifiutati.
- `CareerMatchesTest` (+1): «gioca» su una FFA del tutorial con `Bersagli` dà ai due computer `BersagliPolicy` a Facile, anche
  nell'archivio (`INITIAL.configuration.computers`).
- **Atteso cambiato:** in `CareerPlayabilityTest.mazzoIsAppliedAndChecked` l'esempio di primitiva non applicata nel tutorial era
  `Bersagli`; ora lo è `Vista` (stesso messaggio, stesso punto). Decisione: DC44 (1), che applica `Bersagli` nel tutorial.
- **Mutazioni 9 su 9 uccise** (script che applica, prova `CareerBersagli*Test`, `CareerPlayabilityTest`, `CareerMatchesTest` e ripristina
  byte per byte, controllato con md5): `Bersagli` accettata fuori dal tutorial; ogni primitiva accettata nel tutorial; giocatore ammesso in
  `chi`; `Bersagli` in un duello; nessun ripiego; `verso` ignorato; posti di `verso` risolti male; `chi` letto come il posto del
  giocatore; fabbrica che ignora il decoratore. Log `%TEMP%\ca1m2-mut-M*.log`, riepilogo `%TEMP%\ca1m2-mut.txt`. Il codice del server
  non cambia con DC45: le mutazioni valgono anche per i due `Bersagli`.
- **Strumento** (`tests/modificatori.test.ts`, +1, 74 prove): sulla FFA del tutorial i due `Bersagli` per computer passano il grafo e i
  controlli statici; un `Bersagli` con `chi: mara` o `verso: mara` soltanto è un errore (vuoto quando Mara gioca); Protezione su Mara
  come prima. **Mutazioni 2 su 2 uccise:** `Bersagli` controllato come le altre primitive; parametro vuoto su un percorso accettato.

## Verifiche

Scelte dalla tabella delle [aree protette](../../aree-protette.md) (server, carriere, strumento, catalogo dei modificatori), una alla
volta, sulla macchina libera, dopo l'ultima modifica a codice e prove:

- `./scripts/build.ps1 -Task Test -Offline`: verde, server 1714 prove, 0 fallite, 25 saltate (le misure senza proprietà); client 62 su 62.
  Comprende `CareerMatchesTest`, `MatchArchiveTest` e `CareerFactsTest`. Il primo `Test` completo, prima di DC45, era verde con 1713.
- `./scripts/build.ps1 -Task TestServerContext -Offline`: 1947 prove, 1 fallita, 25 saltate; `CareerContextTest` 3 su 3 verde. La sola
  fallita è R36 (sotto).
- `python scripts/verify-match-manifests.py`: `allChecks: PASS`.
- Economia, prove di contesto (`-Pcontext-tests -Dtest=Economy*Test`): 37, verdi.
- `./tools/carriere/run.ps1 -Task Check`: uscita 0, 0 errori (tutorial, prova, principale; 3 pacchetti nel manifest, 0 errori);
  `-Task Test`: 74 su 74.
- `python scripts/check-rules.py`: verde. `python scripts/check-links.py`: 0 link rotti. `git diff --check`: pulito.
- Prove mirate durante il lavoro: `CareerBersagliTest` 6, `CareerBersagliFactoryTest` 2, `CareerMatchesTest` 8, `CareerPlayabilityTest`
  4; il banco compila e salta senza proprietà.
- Non rilanciati: jar (`-Task Server`) e `VerifyCareers`, perché `docs/api.md` e ciò che il server manda non cambiano.

## Rossi

- **`TestServerContext`:** `LiveNoHiddenInformationTest.maestroOnTheLivePathWithItsMemoryAcrossCopies`, riga 250, «la memoria resta la
  stessa, punto 0 ==> array lengths differ, expected: <1022> but was: <1054>». È la firma di R36 in
  [rossi-noti](../rossi-noti.md) (stessa prova, riga e messaggio; le lunghezze cambiano a ogni corsa): **noto, voce R36**, nessun
  rilancio. Il blocco non tocca il percorso del Maestro.
- Nessun altro rosso.

## Non verificato

- Una FFA del tutorial con `Bersagli` giocata dal client: il pacchetto non ha ancora i modificatori (CA-1b); `VerifyCareers` non si
  rilancia perché né `docs/api.md` né ciò che il server manda cambiano.
- Il contesto Spring con un pacchetto che ha `Bersagli`: come per `Mazzo` in CA-1m, il contesto legge i pacchetti del jar; il percorso è
  provato da `CareerMatchesTest` con servizi veri.

## Scelte prese

- Ripiego carta per carta (sopra), non per partita intera.
- Decoratore che rifiuta Difficile e Maestro invece di riattaccarli: il tutorial è a Facile (R01 2.7), e un `Bersagli` fuori dal
  tutorial non si gioca.
- Nome della politica nell'archivio `BersagliPolicy`, senza quello della politica interna (`RandomPolicy`): `BotPlayer.policyName` è in
  `model/**`; il livello resta nel campo `level`.
- Catalogo: entra solo la V5. La riga `Bersagli` della FFA (nome provvisorio) non entra finché la FFA non passa: dipende dalla proposta
  scelta (con l'opzione 1 cambierebbe `chi` e `verso`).
- Conferma su semi nuovi dentro il budget, per la stima ottimista della scelta sugli stessi semi.
- Giro DC45: misurata anche la V5-0, il ripiego di DC45 (1), perché non entrasse nel catalogo senza numeri; ha fatto peggio della V5.
- Giro DC45: le 6 configurazioni di conferma non spese, perché nessuna lista ha passato la selezione (regola fissata prima).
- Catalogo: la regola nuova di M2 entra anche se nessuna riga la usa ancora, perché lo strumento la controlla e la FFA del tutorial
  la userà con qualunque `Bersagli` per nome.

## Cosa giudica il proprietario

Come chiudere la FFA del tutorial (proposta sopra); se il colpo annunciato di DC45 (1) vale un tetto dei pareggi più alto; se
`BersagliPolicy` nell'archivio va bene così.

## Domande

1. FFA: eccezione con le sue soglie (con quali numeri), copione, o scena 3 senza FFA?
2. La riga `Bersagli` della FFA entra nel catalogo ora (con `chi: computer; verso: computer`, la migliore misurata) o con la decisione 1?
3. Partite 1 e 2: restano V5 e le liste del catalogo (raccomandato), o il colpo annunciato con i tetti al 13% e al 7%?
4. `docs/carriere/formato.md` (F12) si allinea all'eccezione di `Bersagli` in CA-1b, col formato 1.1?
5. Dopo DC46: il rosso di `client-web` `Test` su `R06a` (sopra), già presente da EC-1b, va a un blocco breve o in `rossi-noti`?

## Revisione della regia

5 dicembre 2026, sui commit `63057f48` e `19fe8a32`. **Da accettare.** `Bersagli` entra da una `BotPolicy` decorata lato carriera e dagli
overload di carriera delle fabbriche, nel perimetro; `model/**` non cambia, quindi l'identità viva non serve. Le soglie del banco cambiano
solo con le decisioni che le autorizzano (DC44 (2) per il 12%, DC46 (3) per il 13%); la V5S, vicina al tetto, è stata confermata su semi
nuovi e non è entrata. Le due misure di DC45 sono un esito negativo utile, non un lavoro perso: dicono che la mira dei computer da sola non
chiude la FFA. Il rosso di `client-web` è di EC-1b e nasce da un buco della [tabella delle aree](../../aree-protette.md) (il regolamento
non chiamava `client-web` `Test`, che legge `docs/game-rules.md`): lo chiude EC-1b2. Rapporto lungo il doppio dell'indicazione, ma ordinato.

## Decisione del proprietario

5 dicembre 2026, alla regia: «Sì, entrambi» ([DC47](../../ca-plan.md#decisioni)). **CA-1m2 accettato**; il rosso di `client-web` passa a
EC-1b2 ([E16](../../ec-plan.md#decisioni)), con la riga nuova nella tabella delle aree. Nessun push.
