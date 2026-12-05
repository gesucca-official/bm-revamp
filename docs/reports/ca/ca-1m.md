# CA-1m — Mazzo corto: proposta

Blocco del [piano CA-1](../../ca-plan.md#ca-1--tutorial), passo con proposta, 5 dicembre 2026. Avviato dalla regia col via del proprietario
(«Sì, falla partire»). Solo documenti: nessun codice, misura o verifica esclusiva (EC-1b le tiene sullo stesso checkout).

## Esito

**Proposta pronta, STOP in attesa della decisione (domande 1–5).** I testi sono scritti sul regolamento **2.6 di EC-1b com'era il 5 dicembre,
non ancora committato**: CA-1m prende la versione successiva, **2.7 col Set Base 1.0.8**, salvo che EC-1b chiuda con altri numeri.

**In breve:** regolamento 2.7 (`Mazzo`, tutorial in R01, DC39, DC42); server che applica solo `Mazzo`, il Facile e la validità del
tutorial; liste delle tre partite scelte da una misura sull'applicazione vera; catalogo 0.2. Il pacchetto resta com'è fino a CA-1b.

## 1. Testi del regolamento (bozza, non applicata)

**R08a (4), primitiva nuova:**
> **Mazzo (2.7):** un posto parte con un mazzo regolare di N carte, elencate dal modificatore. Le carte vengono dalle carte regolari
> (azioni e oggetti, R02) dello starter del suo personaggio, ciascuna al più con le copie che lo starter ne ha. Basic, bound e last resort
> sono quelle dello starter. Il mazzo si mescola e la last resort entra a mazzo vuoto, come sempre (R02). Se il posto può essere di
> personaggi diversi (il giocatore che sceglie, `computer`), il modificatore dà una lista per ciascuno; se ne manca una, la carriera non
> è valida. La lista è pubblica come nome e testo (punto 2): chi immagina il mazzo di quel posto (R03) usa la lista e non lo starter.
> Il posto gioca lo starter, mai un mazzo salvato.

- **R02** («Ogni starter contiene 20 carte regolari») aggiunge «salvo il modificatore Mazzo, R08a»; **R00** e R08a dicono sei primitive.
- **R01, partite di carriera:**
  - dopo «…conforme a R02» si aggiunge «Nel tutorial l'alleato gioca solo lo starter.»;
  - il livello diventa «è Normale in ogni partita di carriera, tranne il tutorial, dove i computer sono Facili (R03)»;
  - DC39: «…non si può giocare: non si apre, non avanza e non avvia partite».
- **R03** (tempo e scelta del livello): «Normale, Facile nel tutorial».
- **R06a (DC42):** dopo «…almeno 3 turni risolti» si aggiunge «Unica eccezione: nel tutorial, dove i computer sono Facili, una vittoria
  è valida con lo stesso minimo di turni e dà i fatti di prima vittoria come nelle altre carriere.»
- **Revisione 2.7:** cita DC39, DC40, DC41 (3), DC42. Versione minore: quick, open, PvP e le carriere fuori dal tutorial non cambiano.
  Supera DC5 (5), come già DC40.

**Dove si innesta DC42.** Per le carriere EC-1b non giudica da sé: legge `N_VALID` della riga CAR002, scritto da
`CareerOutcome.nonValida` (codice non committato di `MatchValidity`, [rapporto EC-1b](../ec/ec-1b.md) scelta 2). L'eccezione va solo lì
e premi e fatti la seguono; si conferma sul codice di EC-1b chiuso. Si allineano il [modello](../../economia/modello.md) §6, come chiede
DC42 (3), e `docs/api.md` (livello fisso e validità).

## 2. Liste delle tre partite

Le liste, con gli identificativi, sono in [ca-1m/liste.json](ca-1m/liste.json) e sono state controllate contro gli starter del set.
La leva è quella di DC41: i computer sono Facili e il mazzo dell'avversario è indebolito. Il mazzo del giocatore è corto solo nella
partita 2, dove serve alla last resort. I nomi dei modificatori sono provvisori, come i testi di CA-0e.

- **Partita 1, Mara contro Spazienzio, «Il kebab prima di tutto».** Mara gioca lo starter intero.
  - Spazienzio con 10 carte: resta un GARGANTUESCO da leggere; fuori NON GIOCARE COL COLTELLO (dimezza i CUT di Mara), FAI BASTA,
    ORMALE GUARIAMOTI, Foratone e Posacenere. La sua last resort arriverebbe verso il turno 8–9, a partita finita.
- **Partita 2, Spazienzio contro Piera, «Grappino s'è mangiato mezzo mazzo».** N = 8 su entrambi i posti.
  - Spazienzio: la lista morbida di CA-1m0. La variante B sposta il Foratone su un secondo FAI BASTA, per vedere più annullamenti.
  - Piera, più debole della morbida: 1 Alla Goccia, 2 Avamposto, 2 Spintone, 1 Fasciatura, 1 Un Altro e Arrivo, 1 Due Dita in Gola.
  - I pareggi (16–21% in CA-1m0) vengono dalle due last resort che si chiudono a vicenda. La variante «Piera 11» porta la sua
    «Ultimo Giro» dopo la fine della partita. Il piano dice «8 su entrambi», quindi va deciso (domanda 2).
- **Partita 3, FFA, «Sono tutti cotti», `chi: computer`.** Una lista da 12 per ciascuno dei tre starter che può sedere fra i computer,
  perché i due avversari dipendono dalla scelta di scena 3.
  Piera senza Scompenso né Rutto, Mara senza Lazo e con una Sgommata, Spazienzio come nella partita 1 più due carte. Il giocatore ha lo
  starter intero; il Facile sceglie a caso anche il bersaglio, quindi i computer si colpiscono fra loro senza Bersagli.

**Dove servirebbe un avversario a copione.** Solo se una partita resta sotto soglia a budget finito; il caso più probabile è la FFA dal
posto di Mara (27% da ingenua contro i Facili in CA-1m0: 65 di salute e due avversari). Un copione non è un modificatore ma un modo di
scegliere del computer: chiede R03, R08a (3) («il livello del computer non cambia»), un formato e codice nei bot, cioè l'identità viva.
Per la FFA c'è un'alternativa più leggera, anticipare Bersagli. Nessuna delle due senza decisione (domanda 3).

**Misura da fare in attuazione**, dopo che il server applica `Mazzo`:
- **Banco e campioni:** `TutorialMeasureTest`, spento nel giro ordinario, coi posti costruiti dal codice vero di `Mazzo`; quattro
  partite (1, 2, FFA da Mara, FFA da Spazienzio) con computer Facili; due riferimenti, **guidato** (il Normale al posto dell'umano, per
  chi segue gli indizi) e **ingenuo** (il Facile, il pavimento); 2.000 partite per configurazione, semi 1–2000, Wilson al 95%.
- **Budget:** al più 3 giri da 24 configurazioni (144.000 partite), da sola sulla macchina.
- **Soglie, sul limite basso dell'intervallo** (domanda 1):
  - guidato: vince almeno il 95% e pareggia al più il 2%, in ogni partita e su entrambi i percorsi della FFA;
  - ingenuo: vince almeno il 70% nei duelli e il 60% nella FFA, e pareggia al più il 5%;
  - almeno il 99% delle vittorie ha 3 turni del giocatore: sotto i 3 turni la vittoria non è valida e non dà la prima vittoria;
  - partita 2: la last resort del giocatore entra in almeno il 75% delle partite, con mediana al turno 6–8, e il guidato la gioca in
    almeno il 60%; le carte da insegnare passano in mano in almeno il 95%;
  - durata mediana: almeno 5 turni nella partita 1 e almeno 7 nella FFA.
- **Esito:** chi passa entra nel catalogo; a budget finito si ferma con STOP 4 e i numeri.

## 3. Server: solo `Mazzo`

- **Lettura:** il pacchetto porta già i modificatori risolti (`Pacchetto.modificatori`). `Mazzo` vi aggiunge `liste` nella forma
  `{starter: {binding: copie}}`. Si controllano alla lettura (`CareerPackageReader`): carte dello starter, copie, limiti di N, una lista
  per ogni starter che può sedere in `chi`.
- **Giocabilità:** `CareerPlayability.motivo` non rifiuta più `Mazzo`; un'altra primitiva rende ancora la carriera non giocabile.
- **Avvio:** il controllo di `CareerMatches.play` (riga 163) rifiuta solo le altre primitive.
  - Il mazzo di ogni posto con `Mazzo` passa a `craftCareerGame`, poi a `craftCareerAlly`/`craftCareerComputer`, dove `Starter` riceve la
    lista al posto di `set.regularOf`. `Player` mescola già una lista qualsiasi: `model/**` non cambia.
  - Nel tutorial il livello diventa FACILE (`LIVELLO` diventa una funzione della carriera) e `mazzo` (un mazzo salvato) si rifiuta.
- **Validità (DC42):** `CareerOutcome.nonValida` riceve carriera ed esito. Una vittoria del tutorial a Facile con almeno 3 turni è valida.
- **DC39:** il rifiuto di apertura e avanzamento (`CareerService`), se la domanda 4 lo porta qui.
- **Test:** mazzo del posto uguale alla lista con basic, bound e last resort dello starter, e last resort in mano dopo le N carte;
  rifiuto di ogni lista non conforme; giocabilità mista; livello e mazzo salvato nel tutorial; validità (vittoria sì, sconfitta no,
  meno di 3 turni no); `configuration.career` nell'archivio; prima vittoria in `CareerFactsTest`; uno scenario di `CareerContextTest`
  con un pacchetto di prova che usa `Mazzo`; mutazioni 3–8 sui rami nuovi.
- **Righe della [tabella delle aree](../../aree-protette.md):** Sempre; Regolamento e set (`check-rules.py`, riga «servizi»);
  `career/**` (`Test`, `TestServerContext` con `CareerContextTest`, `verify-match-manifests.py`, jar); archivio (`MatchArchiveTest`,
  `CareerMatchesTest`); fatti (`CareerFactsTest`); per prudenza `Economy*Test` col contesto, perché i premi leggono `N_VALID`; client
  web (`Test`, `VerifyCareers` col jar nuovo) perché cambia `docs/api.md`, anche se le forme restano; Carriere (`tools/carriere` `Check`
  e `Test`) se la domanda 5 porta qui lo strumento. **Niente identità viva:** né `model/**` né il caricatore del set cambiano.
- **Catena di versione:** come EC-1b: `set_catalog.py`, allegato, copie client, asserzioni di versione e PDF di stampa.

## 4. Catalogo e pacchetto

- **Catalogo 0.2:** sei primitive in M1 e M2; in M2 `Mazzo` (`chi` uno o più posti, `liste` una per starter possibile, N da 6 a 19);
  una sezione nuova delle liste (id, starter, N, carte in `binding: copie`); in M3 tre righe coi nomi provvisori.
- **Lo strumento rifiuta oggi una primitiva sconosciuta** (`tools/carriere/src/modificatori.ts`, `PRIMITIVE`): righe `Mazzo` nel catalogo
  senza lo strumento romperebbero `Check`. Catalogo e strumento vanno insieme (domanda 5).
- **Pacchetto del tutorial (CA-1b):** `[Modificatori: …]` sulle tre partite, pacchetto rifatto con versione e impronta dei modificatori
  nuove. Entra solo dopo che il server applica `Mazzo`, altrimenti il tutorial diventa non giocabile (R01).
- **Da allineare:** la scaletta del serbatoio (partite 1–3, domanda aperta 2) e la riga di CA-1 nella roadmap.

## 5. Coordinamento

1. EC-1b chiude (regolamento 2.6, `server/**`, economia) e la regia la accetta.
2. CA-1m attua a fasi: F1 regolamento 2.7 con la catena; F2 server con test; F3 misura (esclusiva); F4 catalogo e liste.
3. CA-1a dopo CA-1m o con lei: stessi file di `career/**`, un jar alla volta. Il fatto «tutorial chiuso» resta suo. Se EC-1b lega il
   premio al finale, CA-1a lo sposta.
4. Domanda 3 di EC-1b (turni contati in due posti): quando CA-1m apre `career/**` può rendere pubblica la funzione della carriera. Toccare
   `economy/**` resta però una scelta della regia.

## Scelte prese

- **Un solo giudizio:** il tutorial si riconosce dall'id `tutorial`, come la «prova» dall'id `prova`. Nessun campo di formato nuovo
  prima di CA-1b.
- **DC42 alla lettera:** le sconfitte del tutorial a Facile restano non valide (niente tappi né missione); le vittorie valgono anche per
  scala e missione, perché la riga è valida.
- **La lista:** gli oggetti contano in N (sono carte regolari, R02); il mazzo si mescola (la lista è dichiarata, l'ordine no); N va da 6
  a 19.
- **Difficile e Maestro:** la lista è pubblica, ma nelle carriere i livelli sono Facile e Normale. Passare le liste ai loro modelli tocca
  al blocco dei modificatori.

## Verifiche

`git diff --check` sui miei percorsi: pulito. `python scripts/check-links.py`: 577 file, 0 link rotti. Nessuna misura, Maven o `check-rules`: blocco di soli documenti.

## Non verificato

- Le liste sono ragionate, non misurate: i numeri di CA-1m0 valevano per la copia JSON e il Normale.
- Il guidato «Normale al posto dell'umano» è un'ipotesi di riferimento.
- Il punto unico di DC42 è letto sul codice non committato di EC-1b.

## Cosa giudica il proprietario

I nomi provvisori dei tre modificatori e le soglie della misura.

## Domande

1. **Soglie e riferimento.** Valgono le soglie del §2 (guidato almeno 95% di vittorie e al più 2% di pareggi; ingenuo almeno 70% nei
   duelli e 60% nella FFA), col Normale al posto dell'umano come «guidato»? **Raccomando:** sì.
2. **Partita 2.** Si possono usare N diversi per i due posti (Spazienzio 8, Piera fino a 11) se toglie i pareggi da doppia last resort?
   **Raccomando:** sì, scelto dalla misura.
3. **Se le liste non bastano.** STOP e proposta a parte (copione, o Bersagli anticipata per la FFA), oppure il copione dentro CA-1m?
   **Raccomando:** STOP e proposta a parte.
4. **DC39.** Il rifiuto di apertura e avanzamento si attua sul server in CA-1m, nella stessa modifica della frase di R01? Oppure frase e
   server passano a CA-1a? **Raccomando:** in CA-1m, così regola e codice non si separano.
5. **Catalogo e strumento.** Le righe `Mazzo` del catalogo e il suo controllo nello strumento si fanno in CA-1m, o in CA-1b insieme al
   pacchetto? **Raccomando:** in CA-1m, così le liste misurate entrano subito nella fonte unica.

## Decisione del proprietario

5 dicembre 2026, alla regia: «Sì, come raccomandi» ([DC43](../../ca-plan.md#decisioni)). Prevale sul resto del rapporto. Domande 1–5 come
raccomandato. **Domanda 6, aggiunta dalla regia in revisione:** come scritto al §1 e nelle scelte prese, una vittoria valida del tutorial
conterebbe anche per scala, missione e ripetizioni, e il tutorial rigiocato contro Facili e mazzi indeboliti diventerebbe la via più
facile ai tappi di ogni giorno. Deciso: le vittorie del tutorial danno **solo** i fatti di prima vittoria del nodo; il testo di R06a 2.7
e la liquidazione si scrivono così in attuazione. La scelta presa «DC42 alla lettera» è superata per la scala e le missioni.
