# QI-D — Censimento delle decisioni

Ricognizione in sola lettura, 5 dicembre 2026. Esecutore: Opus (sessione avviata dalla regia), con tre sottoagenti in sola lettura
per il registro del Set Base; le citazioni riportate qui sono state rilette sul file, gli elenchi completi dei sottoagenti stanno in
[qi-d/](qi-d/) come evidenza. File scritti: questo rapporto e quella cartella. Nessuna modifica a registri, piani, regole, documenti di
set, codice o altri documenti.

## Stato del lavoro

- **Fatto:** tutti i registri (D della roadmap, DC, E, DP, client, Set Base D1–D241), i documenti del punto 4 per le parti toccate dalle
  decisioni, la bozza delle pagine «in vigore», il piano di bonifica e le domande.
- **Non fatto:** confronto riga per riga di `game-rules.md` e `sets/base.md` con tutto il registro del Set Base (si è guardato solo dove
  una decisione nomina la regola); `client-c3-plan.md` letto solo nelle intestazioni (tappa chiusa).
- **In attesa:** revisione della regia, domande 1–5.

## In breve

- **Nessuna contraddizione certa fra decisioni in vigore.** Quasi tutto è «superata ma non segnata»: correzioni dette da una riga
  successiva (certe) o deducibili dai numeri cambiati (dedotte). Due punti aperti chiedono il proprietario (domande 1 e 2).
- **Registri D, DC, E, DP:** nessuno ha la colonna «Stato» che il metodo prescrive (QI-D-T1); una ventina di righe da segnare, quasi tutte
  certe (fra le altre D13, D23–D24, DC5, DC9, DC17, DC32, DC40, E1). D25 (3) dice ancora aperta la domanda che DC39 ha deciso.
- **Set Base:** stati curati fino a D161; dopo, 12 righe superate senza Stato; in tutto il registro circa 50 righe da segnare (una venticinquina
  certe), più la convenzione «punto n» da fissare. L'elenco «in vigore» di `set-base-plan.md` è fermo a D150 e cita D36, superata.
- **Documenti:** 11 contrasti nuovi oltre a quelli di QI-1; il più visibile è la roadmap che descrive il tutorial con «computer Normali
  senza copione», contro DC41.
- **Prefisso «D»** in cinque registri: nel testo va sempre detto quale (QI-D-T2).
- **Da decidere subito (domanda 1):** il tutorial a Facile rende non valide le sue partite per il modello 1.0; serve prima di CA-1m.

## Copertura

| Registro | Percorso | Righe | Colonna «Stato» | Letto |
|---|---|---|---|---|
| D, roadmap del prodotto | `docs/product-roadmap.md:378-405` | D1–D26 | no | per intero |
| DC, carriere | `docs/ca-plan.md:104-148` | DC1–DC41 | no | per intero |
| E, economia | `docs/ec-plan.md:185-202` | E1–E14 | no | per intero |
| DP, deploy | `docs/de-plan.md:47-58` | DP1–DP8 | no | per intero |
| D, piano C5 | `docs/client-c5-plan.md:85-92` | D1–D4 | no | per intero |
| D, piano C4 | `docs/client-c4-plan.md:698-730` | D1–D16 | in colonna «Se si rimanda» | per intero |
| D e K, piano C3 | `docs/client-c3-plan.md:524` | D2–D13, K1–K6 | — | solo intestazioni: tappa chiusa, nessun rimando vivo trovato |
| Roadmap del client | `docs/client-roadmap.md:757-788` | nessun registro numerato; «Decisioni ancora aperte» in prosa, O1–O34 sono osservazioni | — | sezione delle decisioni |
| Q/R, base | `docs/open-questions.md` | Q01–Q18, R01–R08 | in prosa | intestazioni: storico della base I22, l'indice lo cita ancora come «Decisioni del proprietario» |
| Q, Set Base | `docs/set-base-plan.md:921-935` | Q1–Q12 | sì | per intero |
| D, Set Base | `docs/set-base-decisioni.md:13-253` | D1–D241 | sì | in corso |

Tabelle che citano decisioni senza esserne registri (non censite come registri): `docs/design/set-base/griglia.md` (B1–B5),
`regole-playground.md`, `sb-16g-proposta.md` (decisioni del Set Base applicate).

## Rilievi trasversali

**QI-D-T1 — Quattro registri su cinque non hanno la colonna «Stato» che il metodo prescrive.** Certo.
- `docs/orchestrazione-lavoro.md:217-218`: «Una decisione che ne supera un'altra aggiorna la colonna «Stato» del registro nello stesso
  commit». Solo `set-base-decisioni.md` ha la colonna; D, DC, E, DP no, quindi le correzioni (DC11 su DC9, DC33 su DC32, DC41 su DC40,
  E8 su E1, D17 su D13…) si leggono solo dalla riga successiva.
- Bonifica: aggiungere la colonna «Stato» ai quattro registri, valorizzata con i rilievi sotto; nessuna riga cancellata.

**QI-D-T2 — Il prefisso «D» è usato da cinque registri diversi.** Certo.
- Roadmap del prodotto D1–D26, Set Base D1–D241, piani C3, C4 e C5. Nei link l'ancora distingue, nel testo no: «D9 rivista»
  (`product-roadmap.md:112`, è D9 del piano C4, non della roadmap), «D16» (`CONTRIBUTING.md:85,103`, D16 del piano C4), «D30, D40, D42»
  (`docs/README.md:75`, Set Base), «(D4)» (`docs/README.md:16`, piano C5).
- Bonifica: non rinumerare (le righe sono citate ovunque); nelle pagine «in vigore» e nei documenti comuni scrivere sempre il registro
  («D9 di C4», «D137 del Set Base»), come già fanno `ec-plan.md:47` e `product-roadmap.md:185`.

**QI-D-T3 — Decisioni prese ma non ancora attuate nei documenti normativi.** Non sono contraddizioni (il regolamento prevale finché
non è rivisto, AGENTS.md), ma vanno elencate perché chi legge il regolamento non le trova:
- DC39 (rifiuto dell'apertura di una carriera non giocabile): R01 2.5 da precisare nel prossimo blocco carriere sul server.
- DC40 (primitiva `Mazzo`, alleato con lo starter nel tutorial) e DC41 (3) (computer Facili nel tutorial): oggi `game-rules.md` 2.5,
  `docs/README.md:28` e `docs/api.md:194` dicono «Normale, fisso» per tutte le partite di carriera; `docs/carriere/modificatori.md:7`
  «cinque primitive». Si allineano in CA-1m.
- E11 (1), E12 (3): R02, R06, R06a, R08 cambiano in EC-1b ed EC-1d.

## Roadmap del prodotto (D1–D26)

| Id | Rilievo | Tipo | Confidenza | Bonifica |
|---|---|---|---|---|
| D13 | `product-roadmap.md:392` «una carriera secondaria sbloccabile con un obiettivo secondario della principale»; D17 (`:396`) «Supera, per le secondarie, lo sblocco con un obiettivo secondario della principale detto in D13» | 1 | certa | Stato di D13: «in parte superata da D17 (sblocco delle secondarie)» |
| D8 | `:387` «Jolly sì; da decidere come e dove si ottengono»; deciso da E5 (4) ed E10 (1) (jolly unico ogni 10 buste, dalle tappe, mai personaggi; `economia/modello.md:16`) | 1 (compiuta) | certa | Stato: «precisata da E5, E10 (modello 1.0 §2)» |
| D9 | `:388` valuta forte per «buste e forse jolly»; E11 (2) «Starter avanzati e jolly non si vendono: vale il modello 1.0, la roadmap si allinea» | 1 | certa | Stato: «in parte superata da E11 (2): i jolly non si comprano» |
| D10 | `:389` nomi d'esempio; E2 li decide (tappi e denti) | 1 (compiuta) | certa | Stato: «precisata da E2» |
| D20 | `:399` buste speciali per Sergio e Duccio, «da dettagliare in EC-0»; dettagliata in E7 (4), E9 (2), E10 (modello 1.0 §3: 3.000 tappi o 300 denti) | 1 (compiuta) | certa | Stato: «precisata da E7, E9, E10» |
| D14 | `:393` l'alleato gioca «un suo mazzo salvato»; DC40 (scelta 5, `ca-plan.md:78`): nel tutorial l'alleato gioca solo il suo starter; DC12 e R01 2.5: starter o mazzo salvato | precisazione | dedotta | nessuna sullo stato; la pagina «in vigore» riporta l'eccezione del tutorial |
| D23, D24 (2) | D23 (1) e D24 (2) «QI-2 e QI-3 restano dopo la chiusura dei filoni»; D25 (2) anticipa QI-3a «rispetto a D23» | 1 | certa | Stato di D23 e D24: «in parte superata da D25 (2) (QI-3a anticipato)» |
| D25 (3) | `:404` «La domanda 1 (QI-R40, lettura di R01 2.5) resta aperta»; DC39 (`ca-plan.md:146`) la decide: «(a) Rifiuta anche l'apertura», come registra anche `reports/qi/qi-1.md:972` | 1, fra registri | dedotta (nessuna riga lo dice; il rapporto QI-1 lo prova) | Stato di D25: «punto 3 superato da DC39» |
| D1 | `:380` la roadmap parte dopo C5; D22 (`:401`) è un'eccezione esplicita; C5 è chiusa | esaurita | certa | Stato: «esaurita (C5 chiusa il 30 novembre 2026); eccezione D22» |
| D3 | `:382` «Costo zero se possibile»; DP8 (`de-plan.md`) «il proprietario sceglie host e spesa», e il proprietario: «soluzioni più economiche» | possibile 3 | dedotta | **Domanda 2** |

Nessun duplicato interno. D2, D4–D7, D11, D12, D15–D19, D21, D22, D26 in vigore senza rilievi.

## Carriere (DC1–DC41)

| Id | Rilievo | Tipo | Confidenza | Bonifica |
|---|---|---|---|---|
| DC5 (5) | `ca-plan.md:112` «niente primitiva Mazzo… le primitive sono cinque»; DC40 (`:147`) «primitiva nuova `Mazzo`… (supera DC5 (5))» | 1 | certa | Stato di DC5: «punto 5 superato da DC40» |
| DC9 (4), (5) | `:116`; DC11 (`:118`) «Correzione dei punti 4 e 5 di DC9» | 1 | certa | Stato di DC9: «punti 4 e 5 superati da DC11» |
| DC17 (6) | `:124` «SB-33 dopo F2»; DC19 (`:126`) «Corregge DC17 (6)» | 1 | certa | Stato di DC17: «punto 6 superato da DC19» |
| DC32 (4) | `:139` «"Ricomincia da capo" si toglie»; DC33 (`:140`) «Corregge il punto 4 di DC32» | 1 | certa | Stato di DC32: «punto 4 superato da DC33» |
| DC40 | `:147` approva il piano di CA-1, la cui scelta 4 voleva computer Normali senza copione; DC41 (`:148`) «Corregge la scelta 4 di DC40 (nessuna mossa a copione) per il solo tutorial» | 1 | certa | Stato di DC40: «scelta 4 corretta da DC41 (2), (3)» |
| DC12 | `:119` «partite di carriera a Normale fisso col regolamento 2.5»; DC41 (3) «nel tutorial i computer sono Facili… il Normale resta per le altre carriere» | 1 | certa nel contenuto, dedotta nel legame (DC41 non nomina DC12) | Stato di DC12: «Normale fisso: eccezione del tutorial in DC41 (3), da attuare in CA-1m» |
| DC12 | stesso punto: «modificatori in un blocco a sé dopo CA-0»; DC40 anticipa la sola `Mazzo` in CA-1m, il resto «prima di CA-2» (`ca-plan.md:81,13`) | 1 (parziale) | certa | Stato: «modificatori: `Mazzo` anticipata da DC40» |
| DC1 | confini di CA-0 (niente `client-web`, `server`, regolamento prima di SB-28, SB-30, EC-0, C5); eccezioni DC7, DC9, DC12; CA-0 chiusa (DC38) | esaurita | certa | Stato: «esaurita con CA-0 (DC38)» |
| DC4 | storie senza valore normativo «fino all'avvio di CA-1 e CA-2»; CA-1 è avviata (DC40) ma il piano dice che la scaletta resta nel serbatoio senza valore normativo (`ca-plan.md:21`), come `carriere/formato.md:10` | precisazione | dedotta | Stato: «per CA-1 vale il piano (DC40): normativo il pacchetto, non la scaletta» |
| DC41 (3) e DC27 (1) | DC41: tutorial a Facile; DC27 (1): prima vittoria solo se ogni duello è valido; `economia/modello.md:122` e `api.md:201`: valida solo a «Normale o superiore» | possibile 3 | dedotta | **Domanda 1** |

Decisioni di altri filoni registrate nel registro DC (ammesso dal metodo, una volta sola): DC25 (2) e DC38 (1) (diagnosi di R36 al Set
Base), DC41 (4) (equilibrio della FFA a tre, lavoro futuro del Set Base), DC11 (5) (regola dei font OFL per tutto il client). Non sono
duplicati, ma la Ripartenza del Set Base (`set-base-plan.md:13`) non cita DC41 (4) né QI-R41 (D25 (1)), che l'indice
(`docs/README.md:15`) invece porta: vedi QI-D-C9.

DC2, DC3, DC6–DC8, DC10, DC13–DC16, DC18, DC20–DC24, DC26, DC28–DC31, DC34–DC38: accettazioni e scelte di fase, esaurite con CA-0;
nessun rilievo.

## Economia (E1–E14)

| Id | Rilievo | Tipo | Confidenza | Bonifica |
|---|---|---|---|---|
| E1 (1) | obiettivo free to play «un tier 2 in una settimana»; E8 (2) «l'obiettivo di E1 diventa… entro 14 giorni»; E10 (2) lo precisa | 1 | certa | Stato di E1: «punto 1 superato da E8 (2), precisato da E10 (2)» |
| E8 (2) | precisato da E10 (2) (giocatore nuovo 14 giorni, chi rientra 4 settimane) | precisazione | certa | Stato: «precisata da E10 (2)» |
| E4, E5 (4), E9 (1) | variante D, jolly unico «da studiare», misura di N=10: decisi da E10 (1) (strada a, jolly ogni 10 buste) | 1 (compiute) | certa | Stato: «decisa da E10 (1)» |
| E11 (5) e E14 (3) | E11: set completo = una copia di ogni carta, personaggi compresi, token escluso; E14 (3): «se il "set completo" [base e ultima risorsa] le conti lo decide EC-1b» | aperta, non contraddizione | certa | segnare in E11: «punto 5: base e ultima risorsa da decidere in EC-1b (E14 (3))» |

Nessun duplicato con D: E cita D8–D10, D16–D20 come «ingressi già decisi» (`ec-plan.md:43-47`) senza riscriverli. La cifra della
ripetizione (10 tappi, tetto di 950 al giorno) è decisa in DC12 e riportata nel modello (`economia/modello.md:125`): una sola decisione,
nessun duplicato. E2, E3, E6, E7, E12, E13 in vigore o esaurite senza rilievi.

## Deploy (DP1–DP8)

| Id | Rilievo | Tipo | Confidenza | Bonifica |
|---|---|---|---|---|
| DP1 (1) | «Host: account Oracle Cloud… livello sempre gratuito»; DP8 «Prima di scegliere l'host si misura… poi… il proprietario sceglie host e spesa»; Ripartenza: «Host non scelto… "probabilmente cambieremo host"» (`de-plan.md:9`) | 1 | dedotta (DP8 non dice di superare DP1; la frase del proprietario è solo nella Ripartenza, non in un registro) | Stato di DP1: «punto 1 sospeso da DP8: host da scegliere»; registrare la frase del proprietario se la regia la ritrova |
| DP2 (2) | regione Italy North: dipende da DP1 (1) | 1 | dedotta | come DP1 |
| DP1 (2), DP3 (2) | deroga al limite di due filoni attivi «della roadmap» (`product-roadmap.md:44`) per DE-1 | — | certa | vedi QI-D-C4 e **Domanda 3** |

DP4–DP7: accettazioni, esaurite.

## Set Base (D1–D241)

Il registro ha la colonna «Stato» e la sua regola (`set-base-decisioni.md:5`): superata solo se una decisione successiva lo dice
(«rivede», «sostituisce») o è incompatibile in modo evidente. Gli stati sono curati fino a D161 circa; dopo, l'unico stato diverso da
«in vigore» è D178. Righe come `set-base-decisioni.md:RIGA`; «p.» è il punto numerato della riga.

### D1–D80

| Riga superata | Riga che la supera | Le due posizioni | Confidenza | Stato proposto |
|---|---|---|---|---|
| D59 `:71`, D65 `:77` | D69 `:81`, D72 `:84` | durata minima di due turni; legame alla precisa copia. D69: «**Rivede** D58…, D59 (nessun minimo per il gettone legato) e D65 (legame al nome e non alla copia…)»; D72: «il gettone anonimo di due turni non c'è più» | certa | da «in parte superata da D69 (punto a)» a «superata da D69 e D72» |
| D69 `:81` | D71 K1 `:83` | punto d (carta trovata scoperta finché c'è il gettone); D71 K1: scoperta solo finché quella copia è in mano | dedotta | aggiungere K1 allo Stato («D71 (M1, G5, K1)») |
| D66 `:78` | D69 p.c | il gettone segue la propria copia per due turni; D69: con più gettoni ne cade uno, il più vecchio; il cumulo moltiplicativo resta | dedotta | «in parte superata da D69 (punto c)» |
| D60 `:72`, D61 `:73`, D79 p.3 `:91` | D129, D152, D166 | 120 carte, 45/55/20 (vedi D81–D160) | certa | come sopra; D61: nota sulla cifra |
| D34 `:46` | catena D60/D79 → D129/D152/D166 | lo Stato rimanda a D60 e D79, a loro volta superate | certa | completare la catena |
| D16 `:28`, D51 `:63` | D161 p.2 `:173` | patte al massimo 10% in ogni incontro; D161: patte al più 6% in totale e 12% negli specchi, coppie fra 35 e 65% | dedotta (D161 cita D149, non D16 né D51) | aggiungere «e D161 (punto 2)» |
| D61 `:73` | D95 p.1 `:107`, D97 p.2 `:109` | un caricamento cerca «un solo binding esatto»; D97: «Annuncia X o Y», a due nomi, sceglie il giocatore (D63 è già segnata per la stessa ragione) | dedotta | «in parte superata da D97 (punto 2)» |
| D35 p.2–3 `:47`, D38 p.3–5 `:50` | D41 `:53`, D159, D158 | bound +8 A di Mara, tetto 3/4, Mara a 95; D41: «MAR-BO2 da +8 a +6 A», D159 toglie il tetto | dedotta | «in parte superata» con i punti |
| D73 `:85`, D50 p.2 `:62` | D183 p.3 `:195` | «Ultimo colpo»; D183: «non entra nel regolamento 2.0, perché nessuna carta del Set Base 1.0 lo usa» | certa | D73: «fuori dal regolamento 2.0 (D183 (3)); resta regola del playground» |
| D29 `:41` | D199 p.23 `:211` | last resort proprie per «Pino, Tossico e Sant'Incasso»; la scheda del set dà a Duccio la generica e «prevale sullo slot» | dedotta | «in parte superata da D199 (punto 23)» |
| D39 `:51` | scheda del set `sets/base.md:19-25` | lo starter di Spazienzio «si chiama **«Pazienza finita»**»; il set chiama gli starter col nome del personaggio; nessuna riga li rinomina | dedotta | «da verificare» (Stato previsto dal registro) |
| D22 `:34`, D25 `:37` | D30 `:42` | lavoro sulle carte «a client web completato»; D30 lo anticipa («Precisa D22») | dedotta | «esaurita» (la clausola è spenta) |
| D33 p.4 `:45` | D152 p.1 `:164` | costi in L di 5 o meno; D152: «un'eccezione voluta a D33 (4)» | certa | nota «eccezione: D152 (1)» |
| D52 p.1 `:64` | D118 p.4, D161 p.1 | «nessuna parata pura»; Fare il vago di Sergio è una parata senza guadagno, dichiarata deroga | dedotta | nota «deroga: Fare il vago (D118 (4), D161 (1))» |

Duplicati e contraddizioni: nessuno fra righe in vigore. D22 e D25 ripetono la stessa clausola; D1 è riconfermata da D81, D94, D165.
Già corretti: D8, D10, D36, D52, D54, D58, D63, D68, D70. Elenco completo in [qi-d/set-base-d1-d80.md](qi-d/set-base-d1-d80.md).

### D81–D160

Superate in modo esplicito ma con Stato «in vigore» (certe):

| Riga superata | Riga che la supera | Le due posizioni | Stato proposto |
|---|---|---|---|
| D103 p.4 `:115` | D104 `:116` | prova umana «sull'altra macchina»; D104: «su questa macchina invece che sull'altra (rivede D103 (4))» | «in parte superata da D104 (punto 4)» |
| D115 p.2 `:127` | D118 p.6 `:130` | il passo del client viene dopo; D118: «il passo del client di D115 (2) si chiude» | «in parte superata da D118 (punto 6)» |
| D114 `:126`, D116 `:128` | D118 p.1 `:130`, poi D121 | Lo rivendo bound NC, +7 (D116: +5); D118: «**Lo rivendo** diventa la basic di Sergio» | «in parte superata da D118 (punto 1) e D121» |
| D112 p.2 `:124` | D114 p.1 `:126` | Frecciatina al volo resta fino a SB-21; D114: Lo rivendo «al posto di Frecciatina al volo, che esce dalla bozza» | «in parte superata da D114 (punto 1)» |
| D106 p.1 `:118` | D110 p.1 `:122` | Oh, guarda là annuncia «Conto salato o Malelingue», resta Fare il vago +5 A; D110: Lo sanno tutti «al posto di Fare il vago» | aggiungere «e da D110 (punto 1)» allo Stato già presente (D107) |
| D107 p.1 `:119` | D110 p.1 `:122` | mazzo di prova di Sergio; D110: «Spintone ×1 al posto di Scatto Repentino (deviazione da D107)» | «in parte superata da D110 (punto 1)» |
| D134 p.3 `:146` | D145 p.1 `:157` | la ricerca «si rifà intera in SB-20»; D145: «si fanno nel primo giro di SB-21» | «in parte superata da D145 (punto 1)» |
| D60 `:72`, D79 p.3 `:91` | D129 p.1 `:141`, D130, D152 p.1 `:164` | 120 carte, 45 C / 55 NC / 20 R; D129: «il tetto di 120 carte si può superare di poco»; D152: «il set passa a **124** carte (44 C / 59 NC / 21 R)» (poi 42/56/19 più 7 P, D166) | «in parte superata da D129 (punto 1) e D152 (punto 1): 124 carte»; lo Stato di D34 (`:46`) va completato allo stesso modo |
| D155 p.1 `:167` | D156 `:168`, D157 p.1 `:169` | Giro secco 10 + 2 × L, Estasi 30 HIT; D156: «Giro secco a 10 + L, Estasi… 40 HIT» | «in parte superata da D156 (punti 1–3) e D157 (punto 1)» |

Superate per incompatibilità evidente (dedotte), di priorità più bassa perché la fonte dei numeri oggi è il file del set:
D82 p.4 e D97 p.4 (Bancone, poi D158 p.2); D89 (ordine dei lavori, D92 p.1 e D95 p.1); D116 e D118 (ricavato di Lo rivendo, D121; la deroga
di D118 p.4 resa inutile da D159 p.2); D124 p.1 (Duccio salute 115, D127 p.2); D125 p.1 (costi di Duccio, D127 p.2); D129 p.4, D131 p.3,
D132 p.3 (correzioni rinviate da SB-20 al primo giro di SB-21, D136 p.3 e D145 p.2); D139 p.4 (valori tenuti, tolti da D161 p.3);
D142 p.3 (tempi, D144); D148 p.2 e D149 p.2 (Estasi 10 + 2 × L, passata a PIN-AR2 da D152 p.2); D152 (valori cambiati da D156 p.1–2);
D157 p.1 e p.3 (D158 p.3–4, D162 p.1); D158 p.4 e D159 p.4 (D159 p.3, D161 p.3); D159 p.1b e D160 p.2, p.4 (D161 p.1–2); D79 p.1
(definizione unica senza altre parole chiave: D78 p.2 e D97 p.1–2 ne aggiungono). Elenco completo con le posizioni in
[qi-d/set-base-d81-d160.md](qi-d/set-base-d81-d160.md).

Stati presenti ma da precisare (certi, formali): la convenzione «punto n» è mista. Lo Stato di D92 dice «D95 (punto 1)», che è il punto 3
di D92; quello di D94 dice «D95 (punto 1)», che è il punto 2 di D94; quello di D90 dice «D139 (punto 1)», che in D139 è il punto 3. La
testata del registro dovrebbe dire che «punto n» è quello della riga superata. D33 (`:45`) può segnare l'«eccezione voluta a D33 (4)» di
D152 p.1; D95 p.2 (soglia «fino a SB-18») è esaurita per scadenza.

Duplicati e contraddizioni: nessuno. Le ripetizioni (D90 p.5 e D92 p.2; D122 p.1 e D123 p.1; il giudizio del proprietario giocando in
D155, D157, D162) sono richiami di bozze successive.

### D161–D241

| Riga superata | Riga che la supera | Le due posizioni | Confidenza | Stato proposto |
|---|---|---|---|---|
| D167 p.2 `:179` | D174 p.2 `:186` | impronta della bozza 1.7 `65bc46cf…`; D174: nuova impronta `a8930ede…` («quella di D167… cambia solo per i testi») | certa | «in parte superata da D174 (punto 2: impronta)» |
| D174 p.2 `:186`, D175 p.1 `:187` | D178 `:190`, D181 p.2 `:193` | impronta `a8930ede…`; D181: «valgono le correzioni di D178, D179 e D180 e la bozza `325926e3…`» | dedotta | «impronta superata da D178–D181 (`325926e3…`)» |
| D184 p.1 e p.5 `:196` | D185 p.1, p.2 `:197` | le fixture a `Ruleset.LIVE`, `poison > 0` allineato alla scheda; D185: «restano su `Ruleset.LEGACY`… lo scostamento dalla lettera di D184 (1) è accettato», il controllo «resta» | certa (p.1), dedotta (p.5) | «in parte superata da D185 (punti 1 e 2)» |
| D182 p.1 `:194` | D188 p.1 `:200` (poi D190, D195) | quick «a caso fra i cinque starter»; D188: si sceglie la categoria, base o avanzata, poi lo starter a caso al suo interno | dedotta | «in parte superata da D188 (punto 1)» |
| D189 p.2 `:201` | D196 nota `:208`, D202 `:214` | i lotti di SB-32 aspettano «Q12 e SB-33»; D196: «possono partire dopo F2»; D202: «Si passa ai lotti di SB-32» | dedotta | «in parte superata da D196 e D202 (lotti)» |
| D161 p.2 `:173` | D163 p.2 `:175` | nessuno scontro fra costruiti sopra il 70%; D163: «il criterio dei costruiti di D161 (2) non blocca» | certa | «in parte superata da D163 (punto 2)» |
| D231 p.4 `:243` | D236 p.3 `:248` | da rileggere «con la prova alla cieca di V4»; D236: «non si prova se i livelli si distinguono alla cieca» | certa | «in parte superata da D236 (punto 3)» |
| D220 p.2 `:232` | D231 p.3 `:243` | «Posto Fisso» si riprende in B6; D231: resta com'è, si riprende solo con un blocco nuovo (D237 `:249`) | dedotta | «in parte superata da D231 (punto 3)» |
| D198 p.20 `:210` | D200 p.28 `:212` | «R13 resta aperto e si indaga in F5»; D200: «R13 non si biseca» | certa | «in parte superata da D200 (punto 28)» |
| D191 p.3 `:203` | D192 `:204` | le O9 da conservare si decidono dopo il campione; D192: «nessuna O9 conservata» | certa | «in parte superata da D192» |
| D105 p.1 `:117` | D238 p.2 `:250` | Q12 «prima di SB-22»; D238: «Q12 va con le partite con gli amici dopo DE-1 e non è una condizione» | certa | «in parte superata da D238 (punto 2)» |
| D1 `:13` | D165 `:177` | «25 con 3 da valutare in seguito (SB-23)»; D165 chiude la valutazione (formato definitivo, Q7) | certa | «in vigore; valutazione chiusa da D165» |

Duplicati: nessuno. Le ripetizioni sono richiami espliciti (D240 p.6 e D241 p.4, prova su un telefono vero; D190, D203, D207 sul
livello Facile predefinito; D229 p.3 e D232 p.5 sul Maestro). Anomalia: D199 e D200 hanno entrambe un punto «(27)», da lasciare. Elenco completo in [qi-d/set-base-d161-d241.md](qi-d/set-base-d161-d241.md).

Contraddizioni: nessuna certa. D169 p.2 (`:181`, «arrotondato per difetto» non si scrive più sulle carte) e D199 p.27 (`:211`, testo
dello stato del gettone che dice «arrotondando per difetto») riguardano ambiti diversi (carte e stati del generatore): non è una
contraddizione, ma lo Stato di D199 può dirlo.

## Client (C5, C4, C3, roadmap del client)

| Id | Rilievo | Tipo | Confidenza | Bonifica |
|---|---|---|---|---|
| D9 di C4 | tetto delle texture 32 MiB per il tavolo; DC11 (4) aggiunge per le carriere «tetto di 32 MiB di texture decodificate per schermata» e chiede alla regia del client di sostituire la somma di `size.mjs` «quando servirà» | precisazione fra registri | certa | nessuna; la pagina «in vigore» del client cita DC11 (4) |
| D4 di C4 | font di sistema (Impact e Arial) per il tavolo; DC11 (5) rende regola del client i font OFL distribuiti e lascia alla regia del client se usarne uno per il tavolo | precisazione fra registri | certa | Stato di D4 di C4: «regola dei font distribuiti in DC11 (5)» |
| D1 di C5 (2), (3) | la prova umana C esce: la sostituiscono le partite con gli amici dopo DE-1, con O19 | supera testi del client | certa | vedi QI-D-C6 |

C3 è chiusa e le sue decisioni non hanno rimandi vivi trovati; C4 D7 e D10 sono già segnate «non serve più», D9 e D13 «rivista».

## Documenti in contrasto con decisioni in vigore

Riusati da QI-1 senza rifarli: **QI-R35** (`api.md`, `data-model.md` contro il codice), **QI-R72** (`domain-model.md`), **QI-R81**
(indice e README di radice superati: «Set Base 0.1», piano del Set Base «In corso», «C0–C4 chiuse», «decisioni D1–D22»), **QI-R93**
(`client-web/README.md`), **QI-R162** (intestazioni «correnti» dei documenti tecnici). Sotto, solo ciò che QI-1 non copre.

| Id | Dove | Contrasto | Decisione in vigore | Confidenza | Bonifica |
|---|---|---|---|---|---|
| QI-D-C1 | `product-roadmap.md:267` | CA-1: «computer Normali senza copione» | DC41 (2), (3): Facili, partite costruite, avversario a copione dove la lista non basta | certa | riscrivere la frase citando DC41 (il piano CA la elenca già fra le cose «da allineare», `ca-plan.md:101`) |
| QI-D-C2 | `product-roadmap.md:174-175` | «buste e forse jolly (D9)»; «Jolly sì, fonti da decidere (D8)» | E11 (2), E10 (1), modello 1.0 §2 | certa | allineare alle E, come chiede E11 (2) |
| QI-D-C3 | `product-roadmap.md:291` | CA-5: «Da decidere in EC-0: che cosa si ottiene col personaggio…» | domanda aperta 8 della stessa pagina (`:417`): deciso, mazzo di prova completo (E7, E9, E10) | certa | sostituire con il rimando al modello 1.0 §3 |
| QI-D-C4 | `product-roadmap.md:44` | «Al massimo due filoni attivi insieme» | DP1 (2), DP3 (2) derogano per DE-1; l'indice ne mostra quattro aperti (CA, EC, DE, QI) | dedotta | **Domanda 3** |
| QI-D-C5 | `product-roadmap.md:409-410,416`; `:118` | domanda aperta 1 (buste prima di SB-24) ancora aperta; domanda 7 e strada principale «Oracle Cloud» | SB-24 fatto, modello 1.0 §3; DP8 (host da scegliere) | dedotta | chiudere la domanda 1 con i rimandi; domanda 7: «host da scegliere (DP8)» |
| QI-D-C6 | `docs/README.md:34`; `client-roadmap.md:779-785` | C3: «la prova umana del ritmo resta nella sessione finale C5»; «Decisioni ancora aperte» elenca suoni e volume (deciso, D2 di C4) e l'organizzazione della prova umana | D1 di C5 (prova umana C tolta, alle partite con gli amici); D2 di C4 | certa | aggiornare le due righe; rinominare la sezione o segnare le voci decise |
| QI-D-C7 | `product-roadmap.md:3`, `:256` | versione 9 «del 4 dicembre» senza D26; CA-0 descritta come in corso («client avviato… in fasi G0–G7») | DC38 (CA-0 chiusa), D26 | certa | aggiungere chiusura di CA-0 e versione 10 |
| QI-D-C8 | `set-base-plan.md:909-919` | «Decisioni in vigore per tema» ferme a D1–D150 e con D36 fra le vigenti | D36 «superata da D159» (`set-base-decisioni.md`); D8, D92, D95 in parte superate | certa | rifare l'elenco dalla pagina «in vigore» del Set Base (punto 5) |
| QI-D-C9 | `set-base-plan.md:13,18` | la Ripartenza non cita i due lavori da fare (FFA a tre, DC41 (4); carta dei riflessi, D25 (1)) che l'indice porta; «Decisioni da leggere» elenca quasi tutto il registro | metodo, `orchestrazione-lavoro.md:205-206` («solo quelle che servono al prossimo passo») | certa | Ripartenza: due righe «da fare» e al più cinque decisioni da leggere |
| QI-D-C10 | `ca-plan.md:8,11` | Ripartenza «aggiornata il 4 dicembre» ma con contenuti del 5; «modificatori… non applicati… fino al blocco dei modificatori, dopo CA-0 (DC12)» | DC40: `Mazzo` applicata in CA-1m | certa | data e frase dei modificatori |
| QI-D-C11 | `docs/README.md:59` | `open-questions.md` presentato come «Decisioni del proprietario»; è lo storico Q/R della base (I22) | registri per filone (metodo) | certa | etichetta «Decisioni della base (storiche)» |

## Decisioni in vigore, per filone (bozza)

Bozza delle pagine «in vigore» che la bonifica aggiungerebbe: una riga per punto, con l'id. Le decisioni esaurite (accettazioni di fasi,
turni, budget spesi) non compaiono.

### Prodotto (roadmap, D)

- Pubblico: il proprietario e amici su invito; apertura al pubblico più avanti, su sua decisione (D2).
- Costo zero se possibile, anche con un indirizzo provvisorio (D3; vedi domanda 2).
- Classifica solo per il duello; la FFA per divertimento e molto usata nella carriera (D4).
- PvP sbloccato a circa un terzo della campagna principale, non per forza con gli starter avanzati (D5).
- Carriera avvincente, giocabile senza PvP, 100% con grind o valuta forte (D6); più storie e carriere nel tempo (D7, D17).
- Jolly sì, con le regole del modello 1.0 (D8, E5, E10); soldi veri fuori dall'implementazione, cosmetici molto più avanti (D9).
- Due valute, tappi e denti (D10, E2); la valuta forte compra buste, non jolly né starter avanzati (D9, E11 (2)).
- Superboss finale che può barare; varianti narrative nella FFA (D11). FFA in verticale con gli avversari che scorrono (D12).
- Storia comica come filo, carriere: tutorial, principale, due secondarie di Sergio e Duccio, sbloccate trovandoli nelle buste (D13, D17).
- Il giocatore è sé stesso e non parla; un frequentatore del bar prende le sue parti col suo mazzo (D14; nel tutorial solo lo starter, DC40).
- Stile visual novel, dialoghi sempre saltabili (D15); mappa a rami, ricompense piene alla prima vittoria, ridotte dopo (D16, DC33).
- Starter avanzato come ricompensa la prima volta che il personaggio prende le parti del giocatore (D18); achievement come guida (D19).
- Buste personaggio per Sergio e Duccio con le regole del modello 1.0 §3 (D20, E7, E9, E10); battute neutre sul genere (D21).
- Lavoro anticipato sulle carriere ammesso se non tocca i piani in corso (D22).
- QI dopo la chiusura dei filoni (D23); QI-1 e QI-3a anticipati e chiusi (D24, D25, D26); QI-R41 da fare nel Set Base (D25 (1)).

### Carriere (DC)

- Formato delle carriere normativo (1.0); storie e dialoghi nel serbatoio senza valore normativo, scaletta del tutorial compresa (DC4, DC40).
- Strumento in TypeScript, prototipo come suo utilizzatore (DC2, DC3).
- Modificatori: catalogo condiviso `docs/carriere/modificatori.md`, limiti dei parametri nel catalogo (DC5 (4), DC8 (2)); cinque
  primitive più `Mazzo` (DC40, da attuare in CA-1m); applicati solo dal blocco dei modificatori, `Mazzo` in CA-1m, il resto prima di CA-2.
- Motore in Java, server come autorità; partite di carriera a Normale fisso, tranne il tutorial a Facile (DC12, DC41 (3)).
- Economia della carriera: 10 tappi a ripetizione vinta entro 950 di vittorie al giorno, pareggio come sconfitta, giorno di Roma (DC12).
- Ripetere una carriera: «Ricomincia la carriera» fa un giro nuovo, l'account resta; niente azzeramento totale (DC33).
- Fatti: prima vittoria solo con duelli validi, tappe e sblocchi una volta per account, nessun fatto dalla «prova» (DC27, DC28 (2)).
- La «prova» non entra mai nella build degli amici; interruttore di build tolto con CA-1 (DC12).
- Asset delle carriere caricati per carriera, tetto di 32 MiB di texture decodificate per schermata (DC11 (4)).
- Font distribuiti ammessi se OFL e non modificati, regola del client (DC11 (5)).
- Carriera non giocabile: il server rifiuta anche apertura e avanzamento, regolamento prima (DC39).
- CA-1: tutorial come cancello, tre stati per account, premio una volta, indizi detti dall'alleato su eventi, last resort nella partita 2
  col mazzo corto (DC40); partite costruite perché il giocatore non perda né pareggi quasi mai, Facile in tutte e tre (DC41).
- Equilibrio della FFA a tre: lavoro futuro del Set Base, forse con una lista di carte vietate (DC41 (4)).
- Tocco lento della bacheca in Safari: si riprende con l'app per iOS (DC37).

### Economia (E)

- Obiettivo free to play: un giocatore nuovo completa il costruito scelto del set in corso entro 14 giorni (80% del profilo normale); chi
  rientra per un set nuovo entro 4 settimane senza spendere (E8, E10 (2)).
- Regole che valgono per ogni set prima dei numeri tarati sul Set Base (E8 (3)).
- Strada a: jolly unico ogni 10 buste, dalle tappe, mai personaggi né P; mercato nero di Sergio con le regole di E5; premi e prezzi del
  modello 1.0 (E4, E5, E10 (1)).
- Busta da 3 comuni, 2 non comuni, 1 rara; personaggi nello slot alto solo se non posseduti, per set (E7, E9 (2)).
- Cifre tonde (E7 (8)); una busta al giorno al profilo normale (E7 (3)).
- Limite dei mazzi alle carte possedute: pronto in EC-1, acceso con EC-2 quando gli avanzati si ottengono dalla carriera (E11 (1)).
- Premi per ora solo a quick e open contro computer e carriera (E11 (3)); account esistenti con la dotazione dei nuovi (E11 (4)).
- Set completo: una copia di ogni carta, personaggi compresi, token escluso; base e ultima risorsa da decidere in EC-1b (E11 (5), E14 (3)).
- Missione giornaliera: una partita valida chiude la più vecchia; importi nel modello, non nel regolamento (E12).
- Registro append-only, nessuna riscrittura; dotazione anche nel profilo `bozza` (E14).

### Deploy (DP)

- DE-1: istanza privata, Spring Boot 2.7.18 (DP3, DP5); freno degli accessi solo in `online` (DP6).
- Host: da scegliere dopo la misura del server; proposta in `reports/de/de-host.md` (DP8; DP1 (1) sospeso, domanda 2).
- Repository pubblico per ora, da rendere privato; la VM usa una chiave di sola lettura (DP2 (3)).
- Testo sulle immagini generate provvisorio, da rivedere con l'app (DP2 (5), DP7).
- Deroga al limite di due filoni attivi per DE-1 (DP1 (2), DP3 (2)).

### Client (C4, C5)

- Misure garantite 1366×768 e 844×390; 750×292 non deve peggiorare (D6 di C4).
- Font di sistema Impact e Arial per il tavolo (D4 di C4); font OFL ammessi (DC11 (5)).
- Tetto di 32 MiB di texture decodificate; limiti rigidi di C2 (D9 di C4, rivista).
- WCAG 2.2 AA come obiettivo, lettore di schermo dichiarato non provato (D12 di C4); audio con 4–6 suoni (D2 di C4).
- Evidenze: circa 3 MB per fase (D13 di C4, rivista, e metodo).
- Prova umana del client e O19 con le prime partite degli amici dopo DE-1 (D1 di C5); `client-debug` resta finché un blocco non decide (D4 di C5).

### Set Base (D)

Bozza completa per tema, dalle tre parti del registro: [qi-d/in-vigore-set-base.md](qi-d/in-vigore-set-base.md). In sintesi, i punti che
più spesso si citano sbagliati:
- Formato 20 carte e 2 copie (D1, D94, D165); 124 carte, 42 C / 56 NC / 19 R / 7 P (D152, D166), non più 120 (D60, D79).
- Bound: il criterio è «+10 punti al massimo contro bound nulle» (D159), non il tetto di D33/D36.
- Criteri di arrivo: coppie di starter fra 35 e 65%, durata media al più 10 turni, specchi al più 15, patte al più 6% e 12% negli specchi
  (D161), non più il 10% di D51.
- Numeri «belli» (multipli di 5 da 10 in su; sotto 10 solo 2, 4, 5, 6, 8) e nessun valore tenuto per eccezione (D161 (3)).
- Fonte unica il file del set; id congelati; testi generati dai dati (D175, D177, D213, D216, D217).
- Quick: si sceglie la categoria, lo starter esce a caso al suo interno (D188, D190, D195).
- Quattro livelli del computer, Facile predefinito nelle richieste senza livello, Normale iniziale nel client (D85, D203, D207, D233).
- Set chiuso sulla build `5ba723c` (D238); prova su un telefono vero prima degli amici (D240 (6), D241 (4)); Q12 con gli amici (D238 (2)).

## Piano di bonifica proposto

Solo documenti; nessuna riga di registro cancellata. Ogni blocco è diretto, Sonnet o Terra a sforzo medio basta (lavoro meccanico su
documenti); verifiche: `git diff --check`, `python scripts/check-links.py` (SEM della tabella delle aree).

| Blocco | Cosa | Tocca | Regia che lo condivide |
|---|---|---|---|
| B1 | Domande 1–5 al proprietario | nessun file | regia QI |
| B2 | Colonna «Stato» nei registri D, DC, E, DP, valorizzata coi rilievi certi; i dedotti solo dopo la domanda 4 | `product-roadmap.md`, `ca-plan.md`, `ec-plan.md`, `de-plan.md` (sole tabelle delle decisioni) | carriere, economia, deploy: un commit per registro, in un momento concordato |
| B3 | Stati del Set Base: i certi di questo rapporto; testata con la convenzione «punto n» | `set-base-decisioni.md` | nessuna (Set Base chiuso), avviso alla regia QI |
| B4 | Pagine «in vigore»: una sezione corta in testa a ciascun registro (o `docs/<sigla>-in-vigore.md` per il Set Base), da questa bozza; sostituisce l'elenco superato di `set-base-plan.md:909-919` | registri, `set-base-plan.md` | come B2 |
| B5 | Documenti in contrasto: QI-D-C1…C11 | `product-roadmap.md`, `docs/README.md`, `client-roadmap.md`, Ripartenze di CA e Set Base | indice e roadmap li toccano tutte le regie: un solo commit breve, a macchina ferma, dopo `git pull` |
| B6 | Il resto dei documenti già in QI-3e (QI-R35, R72, R81, R93, R162) | come QI-3e | si fonde con QI-3e se il proprietario lo preferisce |

Ordine: B1, poi B3 (nessun conflitto), B2 e B4 insieme per registro, B5 per ultimo perché tocca i documenti comuni. Con B5 l'indice
cita «D1–D26» con il registro e la regola «scrivere sempre il registro» (QI-D-T2) entra nel metodo (`orchestrazione-lavoro.md`, sezione
«Decisioni e deviazioni»), che è un documento di tutte le regie: serve il via del proprietario.

## Domande

In ordine di importanza.

1. **Tutorial a Facile e validità delle partite.** DC41 (3) mette i computer del tutorial a Facile; il modello 1.0
   (`economia/modello.md:122`) e il contratto (`api.md:201`) dicono che contro computer una partita è valida solo a Normale o superiore,
   e DC27 (1) vuole ogni duello valido per la prima vittoria. Le vittorie del tutorial devono produrre i fatti di prima vittoria (e la
   carta del nodo, se il tutorial ne ha), oppure il tutorial paga solo col fatto unico «tutorial chiuso» (`ca-plan.md:49`)? Va deciso
   prima di CA-1m e CA-1a.
2. **D3, costo zero.** Dopo DP8 («il proprietario sceglie host e spesa») il costo zero di D3 vale ancora come vincolo? E l'host Oracle
   di DP1 (1) è da considerare superato («probabilmente cambieremo host», detto nella sessione della regia DE e oggi solo in Ripartenza)?
3. **Limite di due filoni attivi** (`product-roadmap.md:44`). Vale ancora, con deroghe caso per caso come DP3 (2), o si toglie?
4. **Chi segna «superata».** Il metodo lo chiede a chi registra la decisione nuova. Per la bonifica: la regia può segnare da sola gli
   stati **certi** di questo rapporto (la riga successiva dice che corregge) e portare al proprietario solo i **dedotti**, o vuole vederli tutti?
5. **Nomi degli starter.** D39 dà allo starter di Spazienzio il nome «Pazienza finita»; la scheda del set
   li chiama col nome del personaggio e nessuna riga li rinomina. Vale la scheda (e D39 si segna superata), o i nomi di D39 sono da
   riprendere?

## Revisione della regia

Letta il 5 dicembre 2026 sui commit `cf65525e`…`82fbead7`. **Consegna accettata.** Il perimetro è rispettato (solo il rapporto e
`qi-d/`). Ho ricontrollato a campione DC5/DC40, DC32/DC33, E1/E8, D25 (3)/DC39 e `set-base-plan.md:909-919`: reggono. La distinzione fra
correzioni e contrasti è fatta bene: nessuna contraddizione certa fra decisioni in vigore.

**Via del proprietario alla pulizia:** «Quando ha fatto lancia direttamente anche la pulizia vera, così chiudiamo»
([D27](../../product-roadmap.md#decisioni-del-proprietario)). Nella delega, la regia decide così:

- **Domanda 4:** la pulizia segna da sola gli stati **certi**. I **dedotti** si segnano «dedotta, da confermare» solo dove il rapporto
  porta la prova (per esempio D25 (3) con DC39); gli altri restano nel rapporto per il proprietario.
- **Blocchi B2–B5 in un solo blocco di pulizia** (QI-Dp), nell'ordine del rapporto: Set Base, registri D, DC, E, DP con le pagine «in
  vigore», poi i documenti comuni. Si aggiunge la regola «scrivere sempre il registro» (QI-D-T2) nel metodo, coperta dal via.
- **B6 in parte:** la pulizia segna come storici i documenti tecnici di ottobre (QI-R162) e corregge l'indice e il README di radice
  (QI-R81). QI-R35, R72 e R93 chiedono un confronto col codice e restano a QI-3e.
- **Le domande 1, 2, 3 e 5** non si toccano: restano al proprietario. Sulla domanda 1 la regia raccomanda che il tutorial paghi solo col
  fatto unico «tutorial chiuso» e non produca fatti di prima vittoria; va deciso prima di CA-1m.
