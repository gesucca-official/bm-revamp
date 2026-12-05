# Bozza delle decisioni in vigore del Set Base

> Evidenza di [QI-D](../qi-d.md), 5 dicembre 2026: le tre bozze dei sottoagenti, una per parte del registro, unite senza riscriverle. È materiale di partenza per la pagina «in vigore» del Set Base, non una pagina pronta: va riletta riga per riga contro il registro quando si fa la bonifica.

## Bozza «Decisioni in vigore», D1–D80

**Formato e composizione del set**
- Starter da 20 carte regolari, massimo 2 copie; formato 20/2 confermato in D165. (D1)
- Sette personaggi: 2 base, 3 avanzati, 2 da booster; Junkie fra gli avanzati. (D6, D7)
- Totale carte e rarità: oggi 124 con rarità P (D129/D137/D152/D166), non più 120. (D60, D79 da correggere)
- Rarità: complessità e anche potenza; dato del catalogo, senza effetti sul gioco. (D9)
- Fuori dal piano: buste, sblocchi, acquisti, proprietà delle carte. (D10)
- Due coppie caricamento-colpo per starter: 2 copie NC verso 2 copie NC; 1 caricamento NC verso 1 colpo raro. (D61, D62)
- Ogni caricamento dà risorse per giocare il colpo; colpo NC potente e affidabile, raro con picco. (D63)

**Bound, basic, last resort**
- Bound: se ne scelgono 2 alla costruzione, almeno 3 nel set, gratuite e deboli come fallback. (D2)
- Basic: carta del set, fissa per personaggio, presa di oggetti con tratto personale. (D3)
- Last resort obbligatoria, può essere legata a un personaggio; nessun «passo». (D4, D5)
- Last resort proprie per alcuni, Struggle per gli altri (verificare su base.md). (D29)
- Tetti 4/3 delle bound sostituiti da D159: vale «+10 punti al massimo contro bound nulle». (D33 p.1, D36)
- Nessuna parata pura: ogni difesa dà anche qualcosa che resta (deroga Fare il vago). (D52 p.1)

**Regole di sistema (ora nel regolamento 2.0)**
- Chi è a terra non colpisce; gruppi di velocità; salvataggio in extremis conservato. (D48, D50 p.1)
- Si paga solo con ciò che si ha; pavimento a zero; nessuno spareggio, resta la patta. (D50 p.2–4)
- Corazza dell'alcol: danni HIT ridotti di L/4, non CUT né POISON. (D50 p.5, D28)
- Ricerca al posto della pesca, carta trovata mostrata, mazzo mischiato dopo la ricerca. (D50 p.6, D54, D70 p.2)
- Timer nello stesso turno in ordine di creazione. (D50 p.7)
- Ricerca che non trova: pesca normale, meno risorse, nessun gettone. (D72)
- Gettone di vulnerabilità ×1,5 sul giocatore, legato al nome, a tutti i danni (HIT, CUT, POISON). (D64, D69, D71, D75)
- Più gettoni: una giocata ne toglie uno, il più vecchio; fattori moltiplicati. (D66, D69 c)
- Carta trovata scoperta solo finché in mano; il gettone esce un turno dopo che il nome manca da mano e mazzo. (D71)
- Parole chiave nuove ammesse se accorciano i testi e restano intuitive; «Annuncia» approvata; risorse nuove escluse. (D78, D8)

**Personaggi, flavour, costi in HEALTH**
- Pino non è immune alla L periodica; L è risorsa da spendere subito. (D28)
- Costo in HEALTH come identità di Sant'Incasso/Duccio; non è meccanica nuova. (D27, D47)
- Spazienzio: nomi di carte in maiuscolo nei dati (`gui.name`). (D39)
- Carte attuali riprogettabili; flavour non scartato a prescindere; nomi provvisori fino alla passata finale. (D14, D15)
- Testi per i giocatori senza formule né simboli letterali. (D23)
- Illustrazioni generate a carte testate e finalizzate. (D24)
- Interpretazioni del piano confermate; bozza esterna come serbatoio; Mara, Pino, Gigi al posto dei segnaposto. (D25, D26)

**Bilanciamento e bot**
- Formato 1v1, FFA come controllo; giri espliciti per blocco e sull'intero set. (D13, D21)
- Criteri e patte: D16/D51 in parte superati da D93, D95, D161. (D16, D51)
- Pesi del banco V 0,75, A 0,5, T 0,15, L 0,35, HEALTH 1; unità gratuita 6–8 HIT; costi in L bassi (eccezione Estasi). (D33 p.2–4)
- Griglia: passi `equip`/`consume`, resto in Java coi parametri; bound senza parate superate da D159. (D34, D35)
- Taratura degli starter: numeri delegati alla regia come D38. (D38)
- Il bot gioca bene, con più livelli; evita il colpo letale, sceglie la patta se cade. (D76, D77)
- Lo stesso bot serve al simulatore e all'avversario; simulatore Java diretto, CLI per end-to-end. (D17, D18)

**Prodotto**
- Quick: sceglie base o avanzata, starter a caso, coda mista; matchmaking in futuro. (D19)
- Mazzi salvati provvisori, si possono perdere. (D20)
- Regole generali e documenti di set separati, con predisposizione alle espansioni. (D11)

**Esaurite (procedurali o spente)**
D12 (trasferimento fatto in SB-28), D22, D25 (clausola client), D30, D31, D32, D37, D40, D42, D43 (parte ordine), D44, D45, D46, D49, D53, D55, D56, D57, D67, D68, D74, D80 (blocchi accettati, giri fatti, budget spesi). D15, D21, D23, D24 sono di fatto compiute (SB-24, SB-25, SB-32) ma restano come principio.

## Bozza «decisioni in vigore» (D81–D160)

**Formato, carte e numeri**
- Formato 20 carte e 2 copie; range 20–30 non adottato; conferma in SB-23. D81, D94
- «Annuncia X o Y»: sceglie il giocatore alla giocata; mazzo mischiato dopo ogni ricerca. D97
- Parola chiave «Gioca d'anticipo: E» su Sorpasso, Sgommata, Cinghiata. D97, D99
- Carta annunciata giocata toglie il gettone anche se annullata; «Lo sapevo» e eccezione stampata (R00). D106
- Carte da booster rendono il mazzo piu forte: media 0/+10, mai oltre +15 in un confronto. D131, D132
- Rarita P ai sette personaggi (regolamento 1.14), applicata in SB-24. D137, D144
- Estasi da Coca Etilene generica: 10 T + 10 L, 40 HIT. D152 (1), D156 (2)
- Giro secco (PIN-AR2): 10 + L spesa, 0 HIT a se. D152 (2), D156 (1)
- Effetto «In campo» a fine turno (RP-27/28); oggetti col malus Conto del tavolo sei e Sigaretta accesa. D130, D134
- Sergio: ha un Annuncia; Lo metto in conto basic; Lo rivendo regolare; Fare il vago e Battutina bound. D106, D121, D123
- Duccio: «Ultimo colpo» fuori; costi in HEALTH come leva (valori poi sistemati da D161 (3)). D125 (3), D126, D127
- Tre bound per personaggio: danno+risorsa/pulizia, risorsa+difesa ×0,75, variante nelle buste. D159, D160
- Una bound non sposta la quota oltre +10 punti contro bound nulle. D159 (2)
- Pulizia a dati: «perdi un quarto della tua T e/o L, per difetto». D160 (3)
- Nessuna carta esclusiva fuori da basic, bound e last resort. D147 (1)
- Impatto di Spazienzio 35 HIT; Tra due paraurti ×0,5, Tartaruga ×0,5, Casco da lavoro ×0,75. D139

**Misure e bilanciamento**
- Criteri di quota, patte e durata solo su celle con due stili euristici; `com` vs `com` controllo 35–65%. D93
- Mazzi costruiti 65–70% non erano cancello in SB-17/SB-18. D110 (2)
- Se cambia `bozza.json`: `controlla-numeri.py` e `controlla-testi.py` verdi. D143 (2)
- Testi stampati generati dai dati con segnaposto `[[H]]`, `[[A]]`, `[[V]]`, `[[T]]`, `[[L]]`. D138 (2), D142
- Ricerca dei costruiti un personaggio per volta. D145 (3)
- Estasi: nessun tetto al danno adottato (`maxDamage` inerte a 0). D151 (1)
- Valori fissati dal proprietario non si ritoccano nel blocco (Giro secco, Estasi). D156 (2)
- Stili dei bot valutano solo l'azzeramento della propria TOXICITY. D99 (5)

**Bot e livelli**
- Quattro livelli Facile/Normale/Difficile/Maestro; nessun livello bara; superboss = modificatore d'incontro. D85 (1)(2)
- Facile casuale; Normale colpo letale; Difficile due turni senza mani campionate; Maestro ricerca. D85 (5), D91 (1)
- Livello scelto in quick, fissato in carriera; stile = impronta del personaggio. D85 (6)
- Maestro: mediana < 1 s, tetto 2 s, «sta pensando» nel client; memoria per giocatore. D85 (4), D91 (4)
- Livelli distinti solo per capacita, nessun errore voluto. D85 (9)
- Budget livelli B5 ≤ 1.800 s, B6 ≤ 18.000 s, mai insieme a misure di bilanciamento. D85 (8), D91 (2)
- Nelle misure il Maestro gioca con N fisso e senza tempo massimo. D91 (5)
- Maestro con mazzo personalizzato: solo carte viste e del personaggio. D85 (3)
- I bot leggono gli effetti stampati senza nomi di carte. D91 (3), D160 (4)

**Client, playground, processo**
- Regole nuove restano nel playground (D50) fino a SB-28; `junkie.ToxicBloodDrain` col parametro facoltativo fino a SB-28. D88, D89 (4), D94 (2)
- `MoveCommandValidator` ammette `searchChoice`; con regole vive e rifiutato da `Move.isValidFor`. D102
- Contatore dell'avversario in ispezione e «Ultimo turno»; niente «prossima: ...». D103 (2)(3), D104 (2)
- Rosso R6 (`restOn`) e blocco piccolo del client dopo la prova umana. D103 (1), D104 (4)
- Prova con un estraneo dopo SB-21, prima di SB-22 (Q12). D105 (1)
- Nomi delle carte e flavour in SB-24, illustrazioni in SB-32; pagina SB-20a come strumento. D113 (3), D144, D151 (3)
- In ingresso a SB-21: bot di Fare il vago, `StyleSupport.affordableAfter`, morti di Duccio, bot di Mano lesta e Coccio. D121 (4), D127, D128 (2), D132 (1)
- Il generatore della bozza chiama `prova-sergio`; riserva del profilo `bozza` = i cinque starter. D109 (3)
- Controllo FFA nella prova umana di SB-22. D145 (4)

**Esaurite (procedurali)**
D83, D84 (cancelli), D86, D87, D96, D100, D105 (2), D108, D111, D116, D117, D119, D120, D122, D123, D126, D128, D133, D135, D140, D141, D143 (1), D145, D153, D154, D155, D157, D160.

**Superate o in parte superate (non elencate sopra come vive):** D82, D89, D90 (1), D92, D94 (2), D95 (1)(2)(3), D98, D106 (4), D107 (1), D112 (2), D114, D115 (2), D118, D124, D125, D129 (4), D130 (3), D131 (3), D132 (3), D134 (3), D136, D137 (1), D138, D142 (3), D146, D147 (2), D148, D149, D150, D152 (3), D158, D159 (4), D160.

## Bozza di «decisioni in vigore» (D161–D241)

**Carte e numeri (bozza 1.7, Set Base 1.0.x)**
- Numeri da 10 in su multipli di 5; sotto 10 solo 2, 4, 5, 6, 8; fattori ×0,25/0,5/0,75/1,25/1,5/2 (D161 p3)
- Bound: difesa HIT/CUT/POISON ×0,75 per un turno; Sergio (b) senza risorsa; entro +10 punti (D161 p1)
- Criteri di arrivo: coppie starter 35–65%, durata media ≤10 turni, specchi ≤15, patte ≤6% (D161 p2)
- Bozza z2 congelata; correzioni solo per ciò che il proprietario nota al tavolo (D162, D163)
- Formato 20 carte e 2 copie confermato (D165; D1)
- Nomi, flavour, rarità P (42 C/56 NC/19 R/7 P); OGG-02 «Bionda da 66, Calda»; regola delle maiuscole (D166, D167)
- Ogni numero che cambia torna a SB-21; ogni testo che cambia passa dal generatore (D174 p2)
- Fonte unica: file del set; dati definitivi anche in produzione; 19 carte Java tengono solo la logica (D175, D177)
- Id attuali congelati per sempre; id nuovi `base.<personaggio>.<NomeInglese>`; impronta dei 130 id (D213, D216, D217)
- Classi Java coi nomi inglesi, `@CardId`, registro `SetBaseClasses`; `WarmBlonde66` resta `com.items.RottenBeer` (D213, D215)
- Base: Spazienzio e Mara; avanzati: Celestina, Piera, Beppe; sblocco con carriere ed economia (D182 p2)
- Carte Annuncia: copia mostrata finché in mano e finché non giochi una carta con quel nome (D179)
- Giocata del nome chiude il gettone Vulnerabile più vecchio ancora attivo, solo playground (D180)
- Timer di Mescolone Micidiale toglie anche i gettoni Vulnerabile (D171 p1)
- Più Vulnerabili si applicano uno alla volta con un troncamento per passo (D183 p1)
- «Ultimo colpo» (RP-3) fuori dal regolamento 2.0 finché nessuna carta lo usa (D183 p3)
- Formato del file del set in `docs/formato-file-set.md` (D183 p5)
- «Non Mi Hai Fatto Niente» resta generica: la scheda del set prevale sullo slot (D199 p23)

**Testi e simboli**
- Danni come simboli; veleno = teschio davanti a matraccio, goccia solo alla tossicità (D168, D172)
- Fattori espressi come parte dei danni; niente «arrotondato per difetto» sulle carte (D169; vedi sez. 3)
- Ogni quantità di danno ha «infliggi/subisci»; il testo completo resta l'oracle (D173)
- Ogni carta, personaggio e token ha un testo completo generato dagli stessi dati; prevale sul breve (D170)
- Testi, nomi e descrizioni degli stati approvati; guida stampata con le parole chiave (D170, D174)
- Promemoria approvati; Vulnerabile: «una volta e mezza i danni fino alla fine del turno» (D198 p8)

**Illustrazioni (SB-32)**
- Personaggi in scena dalla testa alle ginocchia; originali fuori da git, backup del proprietario (D191, D197 p6)
- Nessuna O9 conservata; Sergio e Duccio centrati e più grandi; guida di stile con le lezioni dei giri (D192, D193)
- Avventori anonimi senza cappucci; volti e bandiera solo come eccezioni carta per carta (D208 p2, D218, D219, D221)
- Copie omogenee: forza 0,6, fattori 0,8–1,25, Mescolone invariato, Duccio con saturazione ≥1 (D226, D227)
- Tatuaggio di Duccio: nessuna croce completa, dettaglio d'ispezione (D228)
- Atlanti `base-0/1.webp` dalle copie corrette; texture al 96,8% del tetto 48 MiB (D197 p5, D225, D230)
- Espansioni: guida di stile, lotti, passata di omogeneità, solo atlanti dei set della partita (D230 p4)

**Client e client di debug**
- Tasto «Testo completo» e flavour nell'ispezione; rarità a pallini e «P»; stati omonimi raggruppati (D170 p4, D196, D198 p9)
- Catalogo ed editor in opzione minima; vista compatta e pannello affiancato restano in O16/O17 (D196 p4, D199 p21)
- A 844×390 i filtri stanno dietro il tasto «Filtri» (D199 p26)
- Rifiuti del server in italiano (33 motivi); pannello d'esito a 844×390 sopra la mano (D241)
- Scena Pixi: nodi distrutti con `context:true`; `heap-probe` manuale, richiesta se cambia la scena (D240 p4)
- Riuso dei nodi solo se il telefono mostra lentezza (D240 p5)
- Quick: scelta Base/Avanzato (default Base), starter a caso; senza scelta uno dei cinque (D188, D190, D195)
- Hub: quattro livelli, Normale iniziale, header `level` ripetuto da «Nuova partita»; FFA a Normale (D233, D235)
- «Il computer sta pensando» dopo 300 ms solo contro il Maestro, senza tempo minimo (D235 p2)
- Campo additivo `level` nella vista avversaria (D234 p5)

**Bot e livelli**
- Facile casuale puro; Normale consapevole del colpo letale con stile del personaggio (D203, D207)
- Default Normale nel client; richiesta senza livello vale Facile; livello non valido rifiutato (D203 p2, D207)
- Difficile con pesi della mano a zero; Maestro N=50, H=3, miscela uguale (D231 p1)
- Normale–Difficile al 59,1% accettato; «Posto Fisso» invariato finché non c'è un Difficile più forte (D231 p2-3)
- Maestro pensa a ogni apertura di turno; se fallisce, mossa vuota ed errore nel log (D234 p2-3)
- R03: solo tetto di 2 s; Maestro senza precauzioni fisse; mazzi personalizzati con dati pubblici (D232)
- Difetti noti da riprendere solo con blocco nuovo: Celestina-D, lista a 19, indicatore raro (D237 p3)

**Misure, strumenti e rossi noti**
- R3 (`QuickDuelCliTest`, `RestartCliTest crash`) resta nel registro dei rossi noti (D217 p2, D229 p5)
- R29 chiuso, con conferma sul portatile PEDM17; riapre se rosso lì (D240 p3)
- Banco vivo `3fa8fc0c…`/`46cf4c5f…` come riferimento in `aree-protette.md`; controllo del forfait resta (D239 p5, D240 p1-2)
- R13 aperto non attribuito; R17 e R34 tempi sotto carico; R35 aperto (D200, D202, D241)
- `sb31-f4-captures.mjs` non apre «Filtri» a 844×390: limite noto (D225 p4, D230 p5)

**Partite con gli amici, processo e blocchi**
- Set Base chiuso sulla build `5ba723c`; commit successivi si verificano nei loro filoni (D238 p6)
- Q12 va con le partite con gli amici dopo DE-1, non è una condizione (D238 p2)
- Prima degli amici: prova del proprietario su telefono vero, ~15 turni, anche col pannello nuovo (D240 p6, D241 p4)
- Le modalità attuali sono strumenti di prova; quelle definitive si ripensano dopo (D188 p3)
- Mazzi personalizzati con carte dello 0.1 uscite dal set cancellati (D182 p3)
- Un solo esecutore per fase; blocchi di SB-32/SB-34 e misure non girano insieme a fasi di C5 (D196 p7, D219 p4)

**Esaurite (procedurali):** D164, D166 p5, D176, D181, D184, D185, D186, D187, D194, D195, D197 p1-4, D198 p10-20, D199 p22, D200 p27/29-31, D201, D202, D204, D205, D206, D209, D210, D211, D212, D214, D215 p3-4, D216, D220 p1/5, D222, D223, D224, D229 p1/6, D233, D236 p1-2, D237 p1-2, D239 p1-4, D240 (esito), D241 p1-3; blocchi accettati o chiusi: D163, D165, D167 p4, D174 p4, D183 p6, D190 p5, D193, D217 p3.
