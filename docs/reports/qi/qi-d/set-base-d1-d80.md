> Evidenza di [QI-D](../qi-d.md): elenco completo del sottoagente in sola lettura per le righe D1–D80 del registro del Set Base. Le citazioni riportate nel rapporto sono state rilette sul file; qui il resto, non tutto ricontrollato.

# Censimento registro Set Base, chunk D1–D80 (righe 13–92)

Nota sulle righe: per D1–D80 la riga del file è `n + 12` (D1 = riga 13, D80 = riga 92). Righe citate dei successivi: D94 L106, D95 L107, D97 L109, D118 L130, D129 L141, D130 L142, D135 L147, D137 L149, D152 L164, D159 L171, D161 L173, D166 L178, D182 L194, D183 L195, D188 L200, D199 L211. Fonte: `docs/set-base-decisioni.md` (le righe del tipo `:72` sono `docs/set-base-decisioni.md:72`).

Esito in breve: nessun duplicato vero, nessuna contraddizione vera fra righe «in vigore». Diversi stati «in vigore» o incompleti vanno corretti: certi (testo esplicito del successivo) i punti 1, 2, 3, 7, 8 e 15; gli altri dedotti.

## 1. Superate ma non marcate, o stato incompleto

| # | Righe | Cosa dice la riga del chunk | Cosa dice il successivo | Class. | Conf. | Pulizia proposta |
|---|---|---|---|---|---|---|
| 1 | D60 (`:72`), stato «in vigore»; D61 (`:73`) clausola «120 carte» | D60: «Approvato il totale di 120 carte»; D61: «20 regolari per starter e 120 carte nel set (D60)» | D129 (`:141`): «le 120 si possono sforare di un po'», «il tetto di 120 carte si può superare di poco»; D130 (`:142`) «set a 123, 44 C / 59 NC / 20 R»; D137 (`:149`) 42 C / 56 NC / 18 R / 7 P; D152 (`:164`) «il set passa a 124 carte (44 C / 59 NC / 21 R)»; D166 (`:178`) 42 C / 56 NC / 19 R / 7 P | 1 | certa (D129 rivede il tetto) | D60 → «in parte superata da D129 (punto 1) e D152 (punto 1): totale ora 124». D61 → «in vigore (la cifra 120 superata da D129/D152)» |
| 2 | D79 (`:91`) punto 3, stato «in vigore» | «cinque liste da 20, 120 slot e rarità 45 C / 55 NC / 20 R» | stessi D129, D130 (44/59/20 = 123), D135 (`:147`), D137, D152, D166; `docs/sets/base.md` dice 124 carte | 1 | certa per il totale, dedotta per le rarità | D79 → «in parte superata da D130 (punto 3) e D152 (punto 1) (punto 3: totale e rarità)» |
| 3 | D34 (`:46`), stato «punti 1 e 6 da D60 e D79 (120 carte, 45 C / 55 NC / 20 R)» | punto 1 budget 115 con 37+23 azioni; punto 6 rarità 54/41/20 | la catena D60/D79 è essa stessa superata (righe 1–2) | 1 | certa (conseguenza di 1–2) | «punti 1 e 6 da D60 e D79, a loro volta da D129/D130/D152 e D137/D166 (124 carte, 42 C / 56 NC / 19 R / 7 P)» |
| 4 | D16 (`:28`) e D51 (`:63`), stato «in parte superata da D93 (punto 1) e D95 (punto 2)» | D51: «Patte al massimo al 10% in ogni incontro fra starter, specchi compresi»; D16: criteri di quota, patte e durata sugli starter | D161 (`:173`) punto 2: «criteri assoluti di arrivo … patte al più 6% in totale e al più 12% in ogni specchio», ogni coppia fra 35 e 65%, durata ≤ 10, specchi ≤ 15; D161 li pone «al posto del controllo relativo di D149 (4)». D95 (5) diceva che i criteri completi tornano in SB-20/21 | 1 | dedotta (D161 non cita D16/D51 ma fissa criteri incompatibili: 12% contro 10% di patte negli specchi) | D51 → «in parte superata da D93 (punto 1), D95 (punto 2) e D161 (punto 2)»; D16 → aggiungere «e D161 (punto 2)» |
| 5 | D50 (`:62`) punto 2 (eccezione «Ultimo colpo») e D73 (`:85`), stato «in vigore» | D50: eccezione scritta sulla carta, si paga «fino a 0 o sotto»; D73: «Ultimo colpo» giocabile con HEALTH sotto il costo | D126 (`:138`): «"Ultimo colpo" fuori (D125 (3))»; D183 (`:195`) punto 3: «"Ultimo colpo" (RP-3) non entra nel regolamento 2.0, perché nessuna carta del Set Base 1.0 lo usa; entrerà con una revisione quando una carta lo userà»; `docs/game-rules.md` non lo contiene | 1 | dedotta (non dice «supera»: la regola è uscita dal sistema vivo) | D50 → «in vigore (punto 2: l'eccezione «Ultimo colpo» non è nel regolamento 2.0, D183 punto 3)»; D73 → «in parte superata da D183 (punto 3)» o nota equivalente |
| 6 | D69 (`:81`), stato «in parte superata da D71 (M1, G5) e D72 (punto b di D69)» | punto (d): carta trovata «a faccia in su nella mano finché c'è il suo gettone … sparisce col gettone anche se il giocatore ha giocato un'altra copia» | D71 (`:83`) K1: «la carta trovata si mostra a faccia in su solo finché quella copia è in mano»; D179 (`:191`): «finché resta in mano e finché non giochi una carta con quel nome» | 1 | dedotta (K1 non è nel «Rivede D69» ma contraddice il punto d) | D69 → «… da D71 (M1, G5, K1)» |
| 7 | D59 (`:71`), stato «in parte superata da D69 (punto a)» | durata minima di due turni di vulnerabilità, scelta F; resta finché la copia è in mano | D69: «Rivede … D59 (nessun minimo per il gettone legato)»; D71 G5 «un turno dopo» a copie esaurite, M1 «fine turno»; D72 (`:84`): niente gettone se la ricerca fallisce (D70 p.1 teneva due turni) | 1 | certa per D69, dedotta per D71/D72 | D59 → «superata da D69 (punto a), D71 (M1, G5) e D72» |
| 8 | D65 (`:77`), stato «in parte superata da D69 (punto a)» | vulnerabilità legata alla precisa copia; scarto per bound conta; ricerca fallita lascia due turni minimi; cumulo «da decidere» | D69: «Rivede … D65 (legame al nome e non alla copia; giocare un'omonima lo soddisfa; lo scarto non conta)»; D72: nessun gettone se non trova; cumulo deciso da D66 | 1 | certa per il legame, dedotta per la ricerca fallita | D65 → «superata da D69 (punto a) e D72» |
| 9 | D66 (`:78`), stato «in vigore» | «Ogni vulnerabilità segue la propria copia cercata … rispettando per ciascuna i due turni minimi di D59»; fattori moltiplicati | D69 (c): con più gettoni dello stesso nome ne cade uno solo, il più vecchio; la moltiplicazione resta («i fattori si moltiplicano (D66)») | 1 | dedotta | D66 → «in parte superata da D69 (punto c) (legame alla copia e due turni minimi); cumulo moltiplicativo in vigore» |
| 10 | D61 (`:73`) clausola «un solo binding»; D50 (`:62`) punto 6 «una carta indicata»; D60 (`:72`) idem; D55 (`:67`) «la ricerca esatta» | D61: «Ogni caricamento cerca un solo binding esatto, con due destinazioni distinte per personaggio» | D95 (1) (`:107`): «Annuncia» con al massimo due nomi; D97 (2) (`:109`): «Annuncia X o Y: sceglie il giocatore quando gioca il caricamento»; D94 (2) (`:106`). Precedente nel registro: D63 è già «in parte superata da D97 (punto 3)» per la stessa ragione | 1 | dedotta | D61 → «in parte superata da D97 (punto 2) (clausola del binding unico)»; per D50/D55/D60 nota o stato analogo, a scelta della regia |
| 11 | D79 (`:91`) punto 1, stato «in vigore» | «forma breve … e definizione unica, senza altre parole chiave» | D97 (1): nuova parola chiave «Gioca d'anticipo: E»; D95 (1) modificatore; D78 (2) già ammette altre parole | 1 | dedotta, bassa (la clausola valeva per la proposta 1.3; la forma «Annuncia X. Se lo trovi…» resta) | D79 → nello stato «(punto 1: «senza altre parole chiave» non più, D78 (2)/D97 (1))» |
| 12 | D35 (`:47`) punti 2 e 3, stato «in vigore» | punto 2: «bound +8 A nello starter di Mara»; punto 3: «rarità dell'archetipo 20, 10, 7» | D41 (`:53`): «MAR-BO2 da +8 a +6 A»; D159 (`:171`) ripensa tutte le bound; D61/D79/D129/D130 cambiano composizioni e rarità | 1 | dedotta | D35 → «in parte superata: punto 2 da D41 e D159, punto 3 da D61 e D79 (poi D130/D152)» |
| 13 | D38 (`:50`) punti 3–5, stato «in vigore» | (3) tetto bound di danno 3, salute equivalente max 4; (4) «la bound +8 A resta»; (5) Mara «HEALTH 95» | D41: Mara salute 80, MAR-BO2 +6 A; D159 (2): «il tetto in unità di D33 (1)/D36 non vale più per le bound»; D158 (`:170`) mostra Mara 69 «oggi» | 1 | dedotta (D38 fissa punti di partenza con delega ai numeri, D41 li corregge) | D38 → «in parte superata: punto 3 da D159, punti 4–5 da D41 (valori storici)» |
| 14 | D41, D43, D44, D45 (`:53`, `:55`, `:56`, `:57`) valori numerici (salute, T/L/V iniziali, costi, danni) | valori adottati in SB-12/13/14/15 | D158/D161/D162: la bozza `z2` diventa `bozza.json` con numeri ritarati; D158 elenca Mara 69, Piera 79 | 1 | dedotta (singoli valori non verificati uno per uno) | nota comune «valori numerici storici, superati dalla bozza vigente (D162)»; la parte di metodo/ordine resta |
| 15 | D33 (`:45`) punto 4 e D34 (`:46`) punto 7 | «L come costo: costi bassi, 5 o meno»; «Pino con costi di 5 L o meno» | D152 (`:164`): Estasi a «10 T + 10 L», «un'eccezione voluta a D33 (4)» | 1 (deroga, non superamento) | certa che D152 la dichiari | D33 → «(punto 4: eccezione di Estasi in D152)»; D34 punto 7 idem |
| 16 | D22 (`:34`) e D25 (`:37`) clausola «a client web completato» | «Inizio: a client web completato» | D30 (`:42`): «per arrivare a progettare le carte il prima possibile senza aspettare la fine del lavoro sul client» (SB-6a anticipato); D40 anticipa SB-1, D42 SB-2/SB-13. Le righe dicono «Precisa D22», che per l'intestazione non supera | 1 | dedotta (clausola comunque spenta: il client web è fatto) | D22 e D25 → «in parte superata da D30 (ordine dei blocchi)», oppure fra le esaurite (decide la regia) |
| 17 | D55 (`:67`) «le esposizioni per due turni» | stato già «D61 (composizioni…)» | D69/D71: gettone senza timer, cade a fine turno | 1 | dedotta, bassa | aggiungere «e D69/D71 (esposizione)» |

Verificati corretti e completi: D8 (D78 p.2), D10 (D24), D36 (D159), D52 (D61 p.3), D54 (D70; «punto 2» è il punto 2 di D70, che rivede D54 p.1), D58 (D69 d, D71 K1), D63 (D97 p.3), D68 (D74), D70 (D72 p.1). D33: la catena D36 poi D159 è già nello stato.

## 2. Duplicati

Nessun duplicato vero. Ridondanze lievi, da non toccare (classe 2, dedotta):
- D22 («a client web completato») e D25 («lavori a client web completato») ripetono lo stesso punto; D25 dice «Confermate».
- D5 («Risolto con bound e last resort obbligatorie») è conseguenza di D2 + D4.
- D1 è riconfermata, non duplicata, da D81, D94 punto 1 e D165 punto 1 (fuori chunk).

## 3. Contraddizioni vere fra righe «in vigore»

Nessuna. Due tensioni dichiarate come deroghe (classe 3, dedotta, solo da annotare):
- D52 (`:64`) punto 1 «Nessuna parata pura» contro Fare il vago di Sergio: D118 (`:130`) punto 4 «senza guadagni; deroga al principio «bound senza parate»»; D161 (`:173`) punto 1 «Sergio (b) «Fare il vago» senza risorsa». Proposta: nota su D52 «(punto 1: deroga per Fare il vago, D118 (4)/D161 (1))».
- D33 punto 4 contro D152: vedi riga 15.

## Osservazioni fuori classificazione (da verificare con la regia)

- Nomi degli starter. D39 («Pazienza finita»), D43 («Tutto è droga»), D44 («Chiude quando dico io»), D45 («Intervento sul posto») fissano nomi dello starter. `docs/sets/base.md` (S1, tabella alle righe 19–25) chiama gli starter col solo nome del personaggio. Nessuna riga del registro li rinomina (D15: nomi provvisori). Possibile stato «da verificare».
- D29 (`:41`): last resort proprie «Pino, Tossico e Sant'Incasso». In `base.md` le «Ultima risorsa» riservate sono solo Celestina e Piera; quella di Duccio («Non Mi Hai Fatto Niente») è «generica» (righe 948–952). D199 (`:211`) punto 23: «resta generica come dice la sua scheda: la scheda del set prevale sullo slot `LR-ROC`». Valutare nota su D29.
- D19 (`:31`) e D182 (`:194`, fuori chunk): D182 punto 1 «la quick assegna a caso uno dei cinque starter» è poi ribaltata da D188 (`:200`) punto 1 e D195: nella quick si sceglie la categoria. D19 resta vera; D182 punto 1 andrebbe marcata superata da D188 (segnalare al chunk competente).
- D66 e D183 (`:195`) punto 1: «più Vulnerabili si applicano uno alla volta con un troncamento per passo»: precisa il cumulo moltiplicativo, non lo supera.
- D12 (playground trasferito nel regolamento a fine bilanciamento) è stata eseguita in SB-28 (D183, regolamento 2.0).

## 4. Bozza «Decisioni in vigore», D1–D80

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
