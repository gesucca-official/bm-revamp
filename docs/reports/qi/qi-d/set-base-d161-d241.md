> Evidenza di [QI-D](../qi-d.md): elenco completo del sottoagente in sola lettura per le righe D161-D241 del registro del Set Base. Le citazioni riportate nel rapporto sono state rilette sul file; qui il resto, non tutto ricontrollato.

# Censimento D161–D241 (righe 173–253 di docs/set-base-decisioni.md)

Tutte le 81 righe hanno Stato «in vigore» (D178: «in vigore, la frase (2) sostituita da D179», corretto). Le righe D149, D158, D160 (citate da D161 con «Rivede») sono già marcate; D33/D36 pure (superate da D159). I riferimenti sono `docs/set-base-decisioni.md:RIGA` salvo dove indicato.

## 1. Superate (in tutto o in parte) ma non marcate

| # | Riga superata (Stato attuale) | Riga che sostituisce | Cosa dicono | Confidenza | Pulizia proposta |
|---|---|---|---|---|---|
| 1 | D167 :179, punto 2 («in vigore») | D174 :186, punto 2 | D167: bozza 1.7 congelata con impronta `65bc46cf…`. D174: «quella di D167, `65bc46cf…`, cambia solo per i testi»: impronta finale `a8930ede…` | certa | D167 Stato → «in parte superata da D174 (punto 2: impronta)» |
| 2 | D174 :186, punto 2 e D175 :187, punto 1 («in vigore») | D178 :190 (punto 2), D181 :193 (punto 2); prova: `docs/reports/set-base/sb-27-report.md:27` («Impronta `325926e3…` (era `a8930ede…`)») | D174 e D175: bozza 1.7 con impronta `a8930ede…`. D178 e D181: «la bozza `325926e3…`», testi e numeri invariati | dedotta (D178 non dice «sostituisce», ma è il nuovo riferimento e il rapporto lo conferma) | D174 Stato → «in parte superata da D181 (punto 2: impronta)»; D175 idem (punto 1: impronta) |
| 3 | D184 :196, punto 1 («in vigore») | D185 :197, punto 1 | D184: le fixture passano a `Ruleset.LIVE`, restano a 1.13 solo quelle che provano le partite archiviate. D185: le fixture del catalogo storico 0.1 restano su `Ruleset.LEGACY`, «lo scostamento dalla lettera di D184 (1) è accettato» | certa | D184 Stato → «in parte superata da D185 (punto 1)» |
| 4 | D184 :196, punto 5 («in vigore») | D185 :197, punto 2 | D184: il controllo `poison > 0` di `ToxicBloodDrain` «si spiega e si allinea alla scheda». D185: «resta: scheda e codice concordano» | dedotta (correzione di fatto, senza parola esplicita) | stessa riga di D184: «in parte superata da D185 (punti 1 e 2)» |
| 5 | D182 :194, punti 1 e 2 («in vigore») | D188 :200 (punto 1), D190 :202, D195 :207 | D182: dopo SB-28 la quick assegna a caso uno dei cinque starter; il perimetro di SB-29 «va riletto prima di aprirlo». D188: SB-29 si fa come scritto: nella quick si sceglie la categoria base/avanzata e lo starter è a caso al suo interno; D195: senza scelta uno qualunque dei cinque | dedotta (la quick non è più «uno dei cinque a caso» ma «categoria + caso»; il default senza scelta coincide con D182) | D182 Stato → «in parte superata da D188 (punto 1)» |
| 6 | D189 :201, punto 2 («in vigore») | D196 :208 (nota finale), D202 :214 | D189: i lotti di SB-32 aspettano le carte finali, «dopo che è chiaro il rischio di Q12 e SB-33», e il passaggio di SB-31 su `atlas.mjs`/`art.ts`. D196: «i lotti di SB-32 possono partire dopo F2»; D202: «Si passa ai lotti di SB-32» con SB-33 ancora da fare e Q12 aperta | dedotta (D193 :205 punto 3 ripete ancora l'attesa) | D189 Stato → «in parte superata da D196 (nota) e D202 (il lotto parte dopo SB-31, non dopo SB-33)» |
| 7 | D161 :173, punto 2, criterio dei costruiti («in vigore») | D163 :175, punto 2 (con D162 :174, punto 3) | D161: «nessuno scontro fra costruiti supera il 70%». D162: il criterio «resta non raggiunto», lo giudica il proprietario; D163: «il criterio dei costruiti di D161 (2) non blocca: i mazzi li costruisce ciascun giocatore» | dedotta (declassa il criterio da blocco a non bloccante) | D161 Stato → «in parte superata da D163 (punto 2: criterio dei costruiti non bloccante)» |
| 8 | D231 :243, punto 4 («in vigore») | D236 :248, punto 3 (richiamato da D237 :249, punto 3) | D231: le celle sotto il 50% e il Difficile di Celestina «da rileggere con la prova alla cieca di V4». D236: «non si prova se i livelli si distinguono alla cieca: resta un limite dichiarato» | certa (D236 p3 dice «non si prova»; D237 la elenca come mai fatta) | D231 Stato → «in parte superata da D236 (punto 3: niente prova alla cieca)» |
| 9 | D220 :232, punto 2 («in vigore») | D231 :243, punto 3 | D220: «Posto Fisso» del Normale di Piera si riprende in B6, dove si tara la soglia dello stile. D231: resta com'è nel Normale vivo; la correzione si riprende «solo insieme a un Difficile più forte» | dedotta | D220 Stato → «in parte superata da D231 (punto 3)» |
| 10 | D198 :210, punto 20 («in vigore») | D200 :212, punto 28 | D198: R13 «si indaga in F5 (più corse sulla base e su F3, ricerca del punto in cui compare)». D200: «R13 non si biseca: una corsa su 16 non basta ad attribuirla; resta aperta» | dedotta | D198 Stato → «in parte superata da D200 (punto 28)» |
| 11 | D191 :203, punto 3 («in vigore») | D192 :204, punto 3 | D191: le O9 da conservare si decidono dopo il campione. D192: «nessuna illustrazione O9 si conserva... tutto il set si genera nuovo» (ripreso da D225 :237 punto 1) | certa (risolve la scelta rinviata) | D191 Stato → «in parte superata da D192 (punto 3)» |
| 12 | D105 :117, punto 1 («in vigore»; fuori dal blocco, ma legato a D163/D238) | D238 :250, punto 2 (stato intermedio D163 :175 punto 4) | D105: Q12 (prova con una persona esterna) «Spostala prima di SB-22». D238: «Q12 va con le partite con gli amici dopo DE-1 e non è una condizione» | dedotta | D105 Stato → «in parte superata da D238 (punto 2)» (alla regia valutare; D163 e D174 la lasciavano aperta) |

Nota minore, non una sostituzione: D1 :13 dice «25 con 3 da valutare in seguito (SB-23)»; D165 :177 chiude la valutazione (resta 20/2). D1 resta in vigore; si può aggiungere «valutazione chiusa da D165» nello Stato.

## 2. Duplicati

Nessun duplicato sostanziale (la stessa decisione registrata due volte). Ripetizioni dichiaratamente richiamate, da non toccare:

- D240 :252 punto 6 e D241 :253 punto 4: prova del proprietario su telefono vero prima delle partite con gli amici. D241 la richiama esplicitamente ed estende al pannello d'esito: precisa, non supera.
- D197 :209 punto 6, D225 :237 punto 1, D230 :242 punto 3: cartella delle sorgenti (`docs/design/set-base/sb-32/`) e originali fuori da git. Richiami espliciti («come in D197 (6)»).
- D229 :241 punto 3 e D232 :244 punto 5: Maestro senza le precauzioni fisse del Normale; D232 la porta in R03.
- D190 :202 punto 2 e D203 :215 punto 2 (e D207 :219 punto 2): richiesta senza livello vale Facile, come senza categoria vale uno qualunque. Richiami espliciti.
- D168 :180 (2), D170 :182 (4), D196 :208 (3): flavour e testo completo mostrati dal client in SB-31. Una linea di sviluppo, non un duplicato.
- Con `docs/ca-plan.md`: D217 :229 punto 3 cita l'attuazione di CA-0e dopo SB-34, la stessa decisione già registrata in `docs/ca-plan.md:271` (DC6). Qui è un'applicazione, non una riscrittura: nessuna azione. DC35 (`docs/ca-plan.md:300`, prova su telefono vero di CA-0g) è un'altra prova, non duplica D240/D241. Nessun conflitto con `docs/product-roadmap.md` (PV-1, righe 346–348, richiama le categorie di SB-29 in modo coerente con D188/D190).
- Anomalia di numerazione: D199 :211 e D200 :212 hanno entrambi un punto «(27)» (testo dello stato del gettone; poi `verify-resolution.mjs`). Non è un duplicato; si distinguono per riga. Eventuale «(27b)» in D200 solo se serve per i rimandi.

## 3. Contraddizioni reali (due righe «in vigore» che dicono cose diverse)

Nessuna certa. Una tensione dedotta, confidenza bassa:

- D169 :181 punto 2 («arrotondato per difetto» non si scrive più sulle carte: lo dice una volta la guida) contro D199 :211 punto 27, che approva il testo dello stato del gettone «...ne infliggi una volta e mezza, arrotondando per difetto». D199 riguarda il testo dello stato scritto dal generatore e mostrato dal client, non il testo della carta; D170 :182 punto 2 dice inoltre che il testo completo dice anche gli arrotondamenti. Probabile eccezione per ambito. Proposta: precisare in D199 che vale per i testi di stato, oppure togliere la frase dal generatore se D169 (2) vale anche per gli stati. Da decidere dalla regia (classe 3, dedotta).

## 4. Bozza di «decisioni in vigore» (D161–D241)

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
