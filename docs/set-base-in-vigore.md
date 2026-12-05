# Decisioni in vigore del Set Base

> Una riga per punto, per tema, con l'id della riga del [registro](set-base-decisioni.md#decisioni-del-proprietario) («D» qui è
> sempre il registro del Set Base; gli altri registri sono detti per nome). Il registro prevale: questa pagina riassume, non decide.
> Scritta dalla pulizia [QI-Dp](reports/qi/qi-dp.md) il 5 dicembre 2026 dalla bozza del [censimento QI-D](reports/qi/qi-d/in-vigore-set-base.md),
> sul registro D1–D241. Non elenca le decisioni esaurite (blocchi chiusi, giri fatti, budget spesi, ordini dei lavori) né quelle
> superate: per queste vale lo Stato del registro. I numeri delle carte stanno nel file del set ([base.md](sets/base.md)), non qui.
> Chi aggiunge una decisione che cambia una riga di questa pagina la aggiorna nello stesso commit.

## Stato del set

- Set Base 1.0 chiuso sulla build `5ba723c`; i commit successivi si verificano nei loro filoni (D238 (1), (6)).
- Q12, la prova con una persona esterna, va con le partite con gli amici dopo DE-1 e non è una condizione (D238 (2)).
- Prima delle partite con gli amici, prova del proprietario su un telefono vero, circa 15 turni, anche col pannello d'esito (D240 (6),
  D241 (4)).
- Lavori da fare senza blocco: equilibrio della FFA a tre, forse con una lista di carte vietate (DC41 (4) del piano carriere); carta
  dei riflessi, QI-R41 (D25 (1) della roadmap del prodotto); se gli starter debbano avere un nome (D28 (3) della roadmap del prodotto).

## Formato e composizione

- Starter da 20 carte regolari, al massimo 2 copie; formato definitivo dopo la misura (D1, D94 (1), D165 (1)).
- Sette personaggi: base Spazienzio e Mara, avanzati Celestina, Piera e Beppe, da busta Sergio e Duccio (D6, D7, D182 (2)).
- Lo sblocco degli avanzati arriva con carriere ed economia; fino ad allora si scelgono liberamente (D182 (2), D188 (2)).
- 124 carte: 42 C / 56 NC / 19 R / 7 P, la P ai sette personaggi (D152 (1), D137, D166 (1)); non più 120 (D60, D79).
- Rarità: complessità e anche potenza; dato del catalogo, senza effetti sul gioco (D9).
- Due coppie caricamento-colpo per starter: 2 copie dello stesso caricamento NC verso 2 copie dello stesso colpo NC, 1 caricamento
  verso 1 colpo raro (D61, D62); ogni caricamento dà le risorse per giocare il suo colpo (D63).
- Nessuna carta esclusiva fuori da basic, bound e last resort (D147 (1)).
- Carte da busta che rendono il mazzo più forte, senza strapotere: media fra 0 e +10, mai oltre +15 in un confronto (D131, D132).
- Fuori dal piano del set: buste, sblocchi, acquisti, proprietà delle carte (D10).

## Bound, basic, last resort

- Bound: se ne scelgono 2 alla costruzione, almeno 3 nel set, gratuite e deboli, come ripiego (D2); tre per personaggio, danno con
  risorsa o pulizia, risorsa con difesa ×0,75, una variante nelle buste (D159, D160, D161 (1)).
- Una bound non sposta la quota oltre +10 punti contro bound nulle; il tetto in unità di D33 e D36 non vale più (D159 (2)).
- Basic: carta del set, fissa per personaggio, una presa di oggetti con un tratto personale (D3).
- Last resort obbligatoria, può essere legata a un personaggio; nessun giocatore senza mosse (D4, D5). Quali sono riservate lo dice la
  scheda del set, che prevale sullo slot: «Non Mi Hai Fatto Niente» di Duccio è generica (D199 (23); D29 va letta con la scheda).
- Nessuna parata pura: ogni difesa lascia anche qualcosa (D52 (1)); deroga dichiarata per Fare il vago di Sergio (D118 (4), D161 (1)).

## Regole di sistema (oggi nel regolamento 2.x)

- Chi è a terra non colpisce; gruppi di velocità; salvataggio in extremis conservato (D48, D50 (1)).
- Si paga solo con ciò che si ha; pavimento a zero; nessuno spareggio, resta la patta (D50 (2)–(4)).
- Corazza dell'alcol: i danni HIT ricevuti calano di L/4, non CUT né POISON (D50 (5), D28).
- Ricerca al posto della pesca, carta trovata mostrata, mazzo mischiato dopo ogni ricerca (D50 (6), D54, D70 (2), D97 (2)).
- Timer dello stesso turno in ordine di creazione; effetti «In campo» a fine turno (D50 (7), D130, D134).
- «Annuncia X o Y»: il giocatore sceglie il nome quando gioca il caricamento (D94 (2), D97 (2)).
- Ricerca che non trova: pesca normale, meno risorse, nessun gettone (D72).
- Gettone Vulnerabile ×1,5 sul giocatore, legato al nome della carta cercata, su tutti i danni; si chiude giocando una carta con quel
  nome, anche se annullata (D64, D69, D71, D75, D106).
- Più gettoni: una giocata chiude il più vecchio ancora attivo; si applicano uno alla volta con un troncamento per passo (D66, D69 (c),
  D180, D183 (1)).
- Carta trovata mostrata finché quella copia è in mano e finché non giochi una carta con quel nome (D71, D179).
- Il timer di Mescolone Micidiale toglie anche i gettoni Vulnerabile (D171 (1)).
- Parole chiave nuove ammesse se accorciano i testi e restano intuitive, nessuna risorsa nuova (D78); «Gioca d'anticipo: E» (D97 (1)).
- «Ultimo colpo» (RP-3) fuori dal regolamento 2.0 finché nessuna carta lo usa; resta regola del playground (D73, D183 (3)).
- Pino non è immune alla L periodica; L è una risorsa da spendere subito (D28).
- Il costo in HEALTH è l'identità di Duccio, non una meccanica nuova (D27, D47, D127).

## Dati, testi e numeri

- Fonte unica il file del set; dati definitivi anche in produzione; le carte Java tengono solo la logica (D175, D177).
- Id attuali congelati per sempre; id nuovi `base.<personaggio>.<NomeInglese>`; impronta degli id (D213, D216, D217).
- Classi Java coi nomi inglesi, `@CardId`, registro `SetBaseClasses` (D213, D215).
- Formato del file del set in [formato-file-set.md](formato-file-set.md) (D183 (5)).
- Numeri «belli»: da 10 in su multipli di 5, sotto 10 solo 2, 4, 5, 6, 8; fattori ×0,25, 0,5, 0,75, 1,25, 1,5, 2; nessun valore tenuto
  per eccezione (D161 (3)).
- Ogni numero che cambia torna a una misura (SB-21); ogni testo che cambia passa dal generatore (D174 (2)); con `bozza.json` cambiato,
  `controlla-numeri.py` e `controlla-testi.py` verdi (D143 (2)).
- Testi stampati generati dai dati, con i segnaposto delle risorse (D138 (2), D142).
- Testi per i giocatori senza formule né simboli letterali (D23); danni come simboli, veleno col teschio davanti al matraccio, goccia
  solo alla tossicità (D168, D172).
- Niente «arrotondato per difetto» sulle carte: lo dice la guida (D169 (2)); ogni quantità di danno ha «infliggi» o «subisci» (D173).
- Ogni carta, personaggio e token ha un testo completo generato dagli stessi dati, che prevale sul breve (D170).
- Nomi delle carte di Spazienzio in maiuscolo nel nome visualizzato (`gui.name`); lo starter si chiama «Pazienza finita» se gli starter
  hanno un nome (D39, D28 (3) della roadmap del prodotto).
- Regole generali e documenti di set separati, pronti per le espansioni (D11).

## Misure e bilanciamento

- Formato 1v1, FFA come controllo (D13, D21).
- Criteri di arrivo: coppie di starter fra 35 e 65%, durata media al più 10 turni, specchi al più 15, patte al più 6% in totale e al
  più 12% in ogni specchio (D161 (2)); non più il 10% di D51; i criteri contano sulle celle con due stili euristici (D93).
- Il criterio dei costruiti di D161 (2) non blocca: i mazzi li costruisce ciascun giocatore (D163 (2)).
- Pesi del banco V 0,75, A 0,5, T 0,15, L 0,35, HEALTH 1; costi in L bassi, con l'eccezione voluta di Estasi (D33 (2)–(4), D152 (1)).
- Valori fissati dal proprietario non si ritoccano nel blocco (D156 (2)).
- Ricerca dei costruiti un personaggio per volta (D145 (3)).

## Bot e livelli

- Lo stesso bot serve al simulatore e all'avversario; simulatore Java diretto, CLI per il controllo end-to-end (D17, D18).
- Il bot gioca bene, evita il colpo letale, sceglie la patta se cade (D76, D77).
- Quattro livelli: Facile, Normale, Difficile, Maestro; nessuno bara; il superboss è un modificatore d'incontro (D85 (1), (2)).
- Livelli distinti solo per capacità, nessun errore voluto (D85 (9)).
- Facile casuale puro; Normale consapevole del colpo letale con lo stile del personaggio (D203 (3), (4), D207).
- Difficile con i pesi della mano a zero; Maestro N=50, H=3 (D231 (1)); Maestro senza le precauzioni fisse del Normale, solo il tetto
  di 2 s in R03, mazzi personalizzati con dati pubblici (D232).
- Il Maestro pensa a ogni apertura di turno; se fallisce, mossa vuota ed errore nel log (D234 (2), (3)).
- Livello scelto in quick e open contro computer, fissato in carriera; FFA a Normale (D85 (6), D203 (1)).
- Nel client il livello iniziale è Normale; una richiesta senza livello vale Facile; un livello non valido si rifiuta (D203 (2), D207,
  D233).
- I bot leggono gli effetti stampati, non i nomi delle carte (D91 (3)).
- Normale–Difficile al 59,1% accettato; «Posto Fisso» resta com'è finché non c'è un Difficile più forte (D231 (2), (3)).
- Difetti noti da riprendere solo con un blocco nuovo: Difficile di Celestina, lista a 19, indicatore raro (D237 (3)); niente prova
  alla cieca dei livelli, limite dichiarato (D236 (3)).

## Modalità e client

- Le modalità attuali sono strumenti di prova; quelle definitive si ripensano più avanti (D188 (3)).
- Quick: si sceglie la categoria, base o avanzata (predefinita base), lo starter esce a caso al suo interno, coda mista; senza scelta
  uno qualunque dei cinque; il computer della quick pesca nella categoria dell'umano (D19, D188 (1), D190, D195).
- Mazzi salvati provvisori; quelli con carte dello 0.1 uscite dal set cancellati al passaggio (D20, D182 (3)).
- Tasto «Testo completo» e flavour nell'ispezione; rarità a pallini e «P»; stati omonimi raggruppati (D170 (4), D196, D198 (9)).
- Catalogo ed editor in opzione minima; vista compatta e pannello affiancato restano in O16 e O17 (D196 (4), D199 (21)).
- A 844×390 i filtri stanno dietro il tasto «Filtri»; il pannello d'esito sta sopra la mano (D199 (26), D241).
- Rifiuti del server in italiano (D241).
- «Il computer sta pensando» dopo 300 ms solo contro il Maestro (D235 (2)); campo `level` nella vista avversaria (D234 (5)).
- Scena Pixi: nodi distrutti con `context:true`, `heap-probe` manuale; riuso dei nodi solo se il telefono mostra lentezza (D240 (4), (5)).

## Illustrazioni

- Generate a carte testate e finalizzate; originali fuori da git, copia di sicurezza del proprietario (D24, D197 (6)).
- Personaggi in scena dalla testa alle ginocchia; nessuna O9 conservata, tutto il set generato nuovo (D191, D192 (3)).
- Avventori anonimi senza cappucci; volti e bandiera solo come eccezioni carta per carta (D208 (2), D218, D219, D221).
- Copie omogenee secondo D226 e D227; tatuaggio di Duccio senza croce completa (D228).
- Atlanti dalle copie corrette, dentro il tetto delle texture (D197 (5), D225, D230).
- Espansioni: guida di stile, lotti, passata di omogeneità, solo gli atlanti dei set della partita (D230 (4)).

## Rossi noti e strumenti

- R3 resta nel [registro dei rossi noti](reports/rossi-noti.md) (D217 (2), D229 (5)); R13 aperto non attribuito (D200 (28)).
- R29 chiuso, con la conferma sul portatile; riapre se torna rosso lì (D240 (3)).
- Banco vivo di riferimento nella [tabella delle aree](aree-protette.md); il controllo del forfait resta (D239 (5), D240 (1), (2)).
