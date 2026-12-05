# Botte Micidiali — Regolamento ufficiale

Versione **2.7 — 5 dicembre 2026**. Fonte normativa del gioco, insieme ai documenti di set (R00).

## R00 — Autorità

Questa prima versione deriva da codice server/client, catalogo SQLite e documentazione esistente. Nei conflitti iniziali prevale il codice. Da questa versione prevalgono **questo regolamento e i documenti di set** su codice, test, catalogo e altri documenti. I test devono verificarli, non modificarli implicitamente.

**Regolamento e set (1.13).** Il regolamento governa il sistema: preparazione, tipologie, mazzi, scelta e risoluzione delle mosse, danni, stati, fine turno e informazioni. Ogni set ha un proprio documento in `docs/sets/`, con versione e revisioni proprie, e le sue schede governano le carte del set (R07). Una scheda deroga a una regola di questo regolamento solo se lo dice esplicitamente; in ogni altro caso, e nel dubbio, prevale il regolamento. Il set in vigore è il Set Base, `docs/sets/base.md`.

**Parole chiave (2.0).** Le parole chiave che le carte stampano (Annuncia, Vulnerabile, Gioca d'anticipo, Rincara, In campo, Vendi, immune) sono definite una sola volta, in R07b, e valgono per ogni carta che le usa senza che la scheda le ripeta. Una parola chiave nuova entra solo con una revisione di questo regolamento: deve accorciare davvero i testi e restare intuitiva per chi gioca, e non introduce risorse nuove.

**Modificatori di incontro (2.3, 2.7).** Una partita di carriera può avere modificatori di incontro (R08a). Un modificatore deroga solo alle regole che la sua primitiva nomina, e solo per quella partita; su quel punto prevale su questo regolamento e sulle schede, in ogni altro caso valgono loro come sempre. I modificatori concreti stanno nel catalogo dei modificatori, `docs/carriere/modificatori.md`, subordinato a questo regolamento come un documento di set: il catalogo applica le sei primitive di R08a e non ne crea di nuove.

Per modificare il gioco: aggiornare prima versione e testo del documento interessato, motivando la modifica: questo regolamento per il sistema, il documento del set per le sue carte; poi adeguare test, codice, catalogo e documentazione nella stessa modifica. Non cambiare un atteso soltanto per accettare una regressione. Le copie pubblicate in `client-debug/src/assets/docs/` devono essere identiche: `rules.md` per questo regolamento, `sets/` per i documenti di set; `scripts/check-rules.py` controlla l'allineamento. Gli audit precedenti sono storici subordinati. La roadmap non introduce automaticamente regole attive.

## R01 — Obiettivo e preparazione

Botte Micidiali simula una rissa con carte: vince l'ultimo personaggio vivo; se muoiono tutti si pareggia (R06). Le mosse si scelgono simultaneamente e si risolvono in sequenza.

Modalità: quick contro computer, quick 1v1, quick FFA (tutti contro tutti), open contro computer. Nella quick ogni umano può scegliere una categoria di starter fra quelle del documento del set e riceve a caso, con la stessa probabilità, un personaggio con uno starter di quella categoria; se non sceglie, riceve uno starter a caso fra tutti quelli del set. Il computer della quick contro computer riceve uno starter a caso della categoria dell'umano (fra tutti, se l'umano non ha scelto); i computer aggiunti alla FFA, uno starter a caso fra tutti quelli del set. La coda non tiene conto delle categorie: una partita può opporre starter di categorie diverse. Open usa un mazzo salvato dell'umano, conforme a R02, e un computer. Nella quick contro computer e nell'open l'umano sceglie il livello del computer fra Facile, Normale, Difficile e Maestro (R03); i computer aggiunti alla FFA giocano a livello Normale. Open PvP non è disponibile. La coda 1v1 parte a due iscritti, FFA a cinque; l'avvio anticipato richiede almeno due iscritti. Le code possono includere computer. Le partite di carriera seguono le modalità che la carriera dichiara e possono avere modificatori di incontro (R08a); le quick, open e PvP non ne hanno mai.

**Partite di carriera (2.5, 2.7).** Una partita di carriera oppone l'umano, che gioca col personaggio che la carriera gli assegna o gli fa scegliere (l'alleato), ai computer che la carriera nomina: un duello con un avversario, tutti contro tutti con due o più. L'alleato gioca lo starter del suo personaggio nel documento del set, anche se l'account non lo ha ancora ottenuto, oppure un mazzo salvato dell'account per quel personaggio, conforme a R02. Nel tutorial (la carriera `tutorial`) l'alleato gioca solo lo starter. Ogni computer della carriera gioca lo starter del proprio personaggio. Il livello dei computer non lo sceglie l'umano: lo fissa la carriera, ed è Normale in ogni partita di carriera, tranne il tutorial, dove i computer sono Facili (R03). Una carriera che nomina un personaggio senza starter nel set, o una partita con modificatori di incontro che il gioco non applica ancora, non si può giocare: non si apre, non avanza e non avvia partite.

Ogni giocatore è rappresentato da una carta personaggio. Le schede complete di tutte le carte del set, comprese quelle personaggio, sono raccolte nel documento del set (R07).

HEALTH è la salute; ALERTNESS determina la precedenza a pari priorità; VIOLENCE è una risorsa di costo; TOXICITY e ALCOHOL sono risorse di costo con effetti periodici; ALCOHOL fa anche da corazza (R05). Non esistono tetti: le risorse possono superare i valori iniziali. L'immunità a una risorsa è definita in R07b.

**Pavimento a zero (2.0).** Nessuna risorsa scende sotto zero, HEALTH compresa: chi perde più di quanto ha, per un costo, un danno o una perdita, arriva a 0 e lì si ferma. Un personaggio a HEALTH 0 è **a terra**: durante il turno non colpisce (R04), e se lo è ancora a fine turno è morto (R06).

**Risorse di partenza (1.11).** Ogni personaggio ha tutte e cinque le risorse fin dalla preparazione: quelle che la sua scheda non indica partono da 0. La risorsa speciale della scheda è quella che parte da un valore diverso da zero. Una risorsa a 0 si legge, si paga, si guadagna e si perde come le altre, e gli effetti periodici di R06 non scattano finché non supera 0: per esempio, una carta che aggiunge alla propria TOXICITY il suo valore assoluto, giocata da chi non ha mai ricevuto TOXICITY, aggiunge abs(0) = 0. Gli esempi con le carte del set sono nel documento del set.

## R01a — Tipologie di carte

Il gioco distingue **carte personaggio, carte azione e carte oggetto**. Questa distinzione descrive il ruolo delle carte; le schede di tutte le carte, comprese quelle personaggio, sono nel documento del set (R07).

| Tipologia | Cosa rappresenta | Dove si trova e come si usa |
|---|---|---|
| **Carta personaggio** | Il combattente controllato dal giocatore, con risorse iniziali, capacità di oggetti e immunità | È assegnata o scelta nella preparazione e rappresenta il personaggio per tutta la partita. Non fa parte del mazzo di pesca, non occupa la mano e non si gioca come mossa. Le carte personaggio disponibili sono elencate nel documento del set. |
| **Carta azione** | Una mossa del personaggio, con bersaglio, priorità, eventuali costi ed effetti | Si trova in mano e si sceglie per presentare una mossa secondo R03. Il sottotipo stabilisce come entra in mano e se viene scartata dopo l'uso. |
| **Carta oggetto** | Un oggetto disponibile sul campo, vicino a un personaggio | Fa parte del mazzo regolare. Quando viene pescata va subito sul campo e si pesca ancora; non rimane in mano. Per consumarla o interagire con essa occorre un'azione che bersaglia oggetti, come una presa o un furto. La pesca da sola non ne attiva l'effetto. Un oggetto non fa nulla finché non è consumato, salvo un effetto «In campo» scritto sulla carta (R07b). |

### Sottotipi delle carte azione

| Sottotipo | Come entra in mano | Uso e scarto |
|---|---|---|
| **Azione regolare** | Si pesca dal mazzo regolare | Può avere un costo in risorse oppure essere gratuita. Dopo l'uso viene scartata. |
| **Azione base (basic)** | Entra in mano alla preparazione; ogni mazzo ha la basic del proprio personaggio, una sola e fissa | Non costa risorse e non richiede uno scarto aggiuntivo. Resta in mano dopo l'uso, ma deve comunque soddisfare i requisiti del bersaglio: per esempio, avere un oggetto vicino. |
| **Azione legata al personaggio (character-bound, o bound)** | Entra in mano alla preparazione; ogni mazzo ne ha due, diverse e legate al proprio personaggio | È associata a uno specifico personaggio. Non costa risorse, ma richiede lo scarto di un'altra carta ammessa da R02. La bound resta in mano dopo l'uso. |
| **Azione di ultima risorsa (last resort)** | Sostituisce una pesca quando il mazzo è vuoto, se non è già in mano; ogni mazzo ne ha una, generica o riservata al proprio personaggio | Non costa risorse; si scarta dopo l'uso e può tornare con una nuova pesca a mazzo vuoto. Non può essere lo scarto richiesto da una bound. |

L'espressione **carte regolari del mazzo** comprende azioni regolari e carte oggetto: non indica soltanto le azioni regolari. Carta personaggio, basic, bound e last resort sono predisposte separatamente dal mazzo regolare di ogni mazzo.

### Token oggetto ed equipaggiamenti

Un **token oggetto** è un oggetto creato da un effetto, anziché pescato dal mazzo iniziale. Sul campo segue le stesse regole degli oggetti, compreso il limite di capacità; non costituisce una quarta tipologia principale di carta. I token di un set sono elencati nel suo documento. Il token oggetto non va confuso con il **gettone** di R07b, che è uno stato del giocatore e non sta sul campo.

Un **equipaggiamento (equip)** è invece uno stato del personaggio, regolato da R05. Un oggetto o un token può produrlo quando viene consumato: l'oggetto sul campo e lo stato equipaggiato sono due elementi distinti. Per esempio, consumare un token che equipaggia rimuove il token dal campo e aggiunge il relativo stato.

## R02 — Mazzo, mano e oggetti

Ogni starter contiene 20 carte regolari (azioni e oggetti), oltre a una basic, due character-bound e una last resort; in una partita di carriera il modificatore Mazzo (R08a) può accorciarne il mazzo regolare. Basic, bound e last resort di ogni starter sono indicate nel documento del set; le composizioni esatte sono nel suo allegato, `rules-catalog.json`.

Si mescola il mazzo regolare, si mettono basic e bound in mano e si tentano le pescate mancanti a sei. Un oggetto pescato va automaticamente vicino al personaggio e provoca un'altra pesca. Superata la capacità degli oggetti scompare il più vecchio, anche per furti, scambi e token. A mazzo vuoto si aggiunge la last resort solo se non è già in mano: la mano può restare sotto sei. Non si rimescolano gli scarti; il mazzo si mischia di nuovo solo dopo una ricerca (R02a).

Le azioni regolari possono essere gratuite e vengono scartate dopo l'uso. Basic e bound persistono. Una bound richiede lo scarto di un'altra carta in mano che non sia basic, bound o last resort; lo scarto avviene all'inizio del suo effetto. Una basic non richiede scarto, ma può richiedere un oggetto: non garantisce una mossa sempre giocabile.

Dopo ogni mossa risolta si scarta la carta giocata quando previsto e, se la mano è sotto sei, si effettua **una sola pesca** (salvo i modificatori di incontro, R08a), con eventuale catena di oggetti, oppure la ricerca che la sostituisce (R02a). Non si riempie tutta la mano. La last resort si scarta e può essere ripescata immediatamente.

**Costruzione del mazzo (1.12).** Ogni mazzo, starter o personalizzato, è formato da:

- un personaggio del catalogo;
- la **basic del personaggio**: ogni personaggio ne ha una sola, fissa;
- **due bound diverse legate al proprio personaggio**, scelte fra quelle disponibili;
- **una last resort**, generica o riservata al proprio personaggio;
- **esattamente 20 carte regolari** (azioni regolari e oggetti), con **al massimo 2 copie** della stessa carta.

Basic e bound di ciascun personaggio, e se una last resort è generica o riservata, sono indicati nel documento del set. Il mazzo personalizzato ha inoltre un identificativo non vuoto e senza il carattere «/» (1.8). I riferimenti devono appartenere al catalogo e i sottotipi devono corrispondere ai rispettivi posti. Un mazzo che non rispetta queste regole non si salva e non si usa per giocare.

Le **carte iniziali** sono sempre tre: la basic e le due bound. Personaggio, last resort e mazzo regolare non entrano in questo conteggio. La last resort entra solo con la pesca a mazzo vuoto. Le pescate di preparazione completano la mano fino a sei secondo le regole sopra.

## R02a — Ricerca al posto della pesca (2.0)

Una carta può **sostituire la pesca che segue la sua mossa** con la **ricerca** nel mazzo di una carta indicata per nome. Nelle carte la ricerca si scrive con la parola chiave Annuncia (R07b), che ne dice anche le conseguenze.

1. **Quando.** La ricerca prende il posto dell'unica pesca di R02, dopo lo scarto della carta giocata: avviene solo se quella pesca ci sarebbe, cioè se la mano è sotto sei. Una mossa annullata non cerca e pesca normalmente (R04).
2. **Quali carte.** Può cercare una carta che si gioca e poi pesca: un'azione regolare, una bound o una last resort. Una basic, che resta in mano senza pescare, e un oggetto non cercano.
3. **Cosa si cerca.** Solo carte che vanno in mano, mai oggetti. La carta indica uno o due nomi esatti, distinti; con due nomi il giocatore ne sceglie uno quando gioca la carta (R03).
4. **Esito.** Se nel mazzo c'è una copia del nome cercato, quella copia va in mano e si mostra a tutti; la catena di oggetti di R02 non scatta, perché non si pesca. Se non c'è, si pesca normalmente, con l'eventuale catena di oggetti.
5. **Dopo ogni ricerca il mazzo si mischia**, trovata o no, con uno o due nomi.
6. **Carta di ricerca scartata.** Una carta che cerca, usata come scarto di una bound, non cerca. Una carta trovata e scartata più tardi esce dalla mano come ogni altra.
7. **Nulla cambia il mazzo fra la giocata e la ricerca.** Nessuna carta tocca il mazzo di un altro giocatore e l'autore pesca solo dopo la propria ricerca; se succedesse, la partita si ferma con un errore (R08) invece di cercare in un mazzo diverso da quello visto alla giocata.

Due ricerche nello stesso turno, di giocatori diversi, si eseguono ciascuna nell'ordine della propria mossa (R04). La ricerca di chi è a terra segue la sua mossa: se la mossa si annulla (R04), non cerca.

## R03 — Scelta della mossa

Si sceglie una carta in mano, il bersaglio previsto e le eventuali scelte aggiuntive. SELF indica sé, OPPONENT un avversario, NEAR_ITEM un proprio oggetto, FAR_ITEM un oggetto avversario. Per gli oggetti si indicano separatamente proprietario e nome. Per una bound si indica la carta da scartare. Per una carta con «Annuncia X o Y» (R07b) si può indicare il nome scelto: deve essere uno dei nomi stampati e avere almeno una copia nel mazzo; se la mossa non lo dice vale il primo nome stampato fra quelli con una copia nel mazzo.

Una mossa ordinaria richiede carta in mano, costi disponibili, nessuna mossa già presentata da quel giocatore e scarto/oggetto richiesti presenti. L'invio non paga i costi. Un secondo invio non sostituisce la prima scelta.

**Costi pagati con quello che si ha (2.0).** Ogni costo richiede, all'invio, almeno quella quantità della risorsa. Un costo in HEALTH richiede di più: non si paga se porterebbe a 0 o sotto, quindi serve una HEALTH maggiore del costo.

I morti senza mossa ricevono una mossa vuota. **Un giocatore vivo con un mazzo conforme a R02 ha sempre una mossa (1.12).** Finché il mazzo regolare ha carte, dopo ogni mossa presentata, anche annullata, si ripesca: la mano resta piena e contiene, oltre a basic e bound, tre carte regolari, quindi una bound si gioca scartandone una. A mazzo vuoto entra la last resort, gratuita e sempre giocabile. Per questo ogni set rispetta due vincoli (1.13): nessuna bound e nessuna last resort bersaglia oggetti, e ogni last resort è gratuita. Non esiste il «passo».

**Il computer (2.4).** Un giocatore del computer sceglie fra le mosse valide per questa regola, con le sole informazioni di un giocatore al suo posto (R08; salvo i modificatori di incontro, R08a): la propria mano e le carte che restano nel proprio mazzo, non il loro ordine, e il tavolo pubblico. Non vede la mano coperta degli altri, l'ordine di nessun mazzo né le mosse presentate e non ancora risolte. Non riceve carte, risorse o salute in più, salvo i modificatori di incontro dichiarati (R08a). Il livello, Facile, Normale, Difficile o Maestro, cambia solo il modo di scegliere, mai ciò che il computer riceve.

**Facile** sceglie a caso una carta giocabile, poi a caso un modo valido di giocarla.

**Normale** sceglie secondo lo stile del computer scritto nella scheda del suo personaggio (documento del set). Prevedendo il turno in corso con le sole informazioni pubbliche, si para o si cura se un colpo mostrato e pagabile da un avversario lo porterebbe a terra, colpisce se un suo colpo porta sicuramente a terra un avversario, e fra la sconfitta e la patta sceglie la patta.

**Difficile (2.4)** parte dalle stesse precauzioni del Normale per il turno in corso, poi prevede due turni, il corrente e il successivo, con le sole informazioni pubbliche: non immagina carte coperte né pescate. Si prepara al caso peggiore fra i colpi che gli avversari mostrano e possono pagare, uno alla volta, compresa l'incertezza sull'ordine a parità di velocità (R04) e sull'esito delle ricerche annunciate (R02a); una propria ricerca di una carta che sa di avere nel mazzo la considera riuscita. Fra le mosse che giudica equivalenti sceglie secondo lo stile del suo personaggio.

**Maestro (2.4)** immagina molte volte ciò che non vede, mani coperte e mazzi compatibili con quanto ha visto, e in ciascun caso gioca avanti alcuni turni, supponendo che gli avversari giochino come computer Normali di stili diversi; sceglie la mossa che in media va meglio, e lo stile del suo personaggio decide fra mosse alla pari. Non ha le precauzioni fisse del Normale e del Difficile: decide dal solo confronto. Per immaginare usa solo la propria vista, le liste pubbliche degli starter del documento del set, tolte le carte già viste, e la propria memoria della partita, costruita solo con ciò che ha visto: carte giocate, scartate, mostrate e arrivate in campo, ricerche riuscite e fallite. Contro un mazzo personalizzato usa solo le carte del personaggio avversario e quelle viste. Non vede mai più di un giocatore al suo posto (R08).

**Tempo e scelta del livello (2.7).** Il livello si fissa all'avvio della partita e non cambia: nella quick contro computer e nell'open, se l'avvio non lo indica vale Facile, e un avvio con un livello diverso da questi quattro si rifiuta; nelle partite di carriera lo fissa la carriera, Normale, Facile nel tutorial, e l'avvio non lo indica (R01). Il computer sceglie quando la partita controlla se tutte le mosse sono presentate. Facile, Normale e Difficile scelgono senza attesa. Il Maestro può prendersi tempo: nessuna sua scelta supera i 2 secondi; allo scadere del tempo che si concede gioca la mossa migliore trovata fino a quel momento. Se un computer non trovasse mosse valide passerebbe con mossa vuota: con mazzi conformi il caso non si presenta.

Le lacune del server nel controllo di identità, bersagli ordinari, compatibilità bound o invii dopo la fine non autorizzano mosse fuori dalle categorie descritte. I comandi malformati sono fuori dal regolamento.

## R04 — Risoluzione del turno

1. Si attende una mossa per partecipante, comprese quelle automatiche; una partita già finita non avvia un altro turno.
2. Si eliminano le mosse già vuote; tutte le altre pagano i costi prima di qualsiasi effetto. Si paga con quello che si ha (R03) e nessuna risorsa scende sotto zero (R01).
3. Si ordina per priorità decrescente, poi ALERTNESS decrescente **dopo i costi**. A parità di entrambi vale l'ordine d'inserimento nella partita. Le mosse con la stessa priorità e la stessa ALERTNESS dopo i costi formano un **gruppo di velocità** (2.0); i gruppi si susseguono in quest'ordine.
4. L'ordine resta fissato. All'inizio di ogni gruppo di velocità si annullano le mosse degli autori a terra (sotto). Ogni carta, nell'ordine, applica logica speciale, effetti su sé, effetti sul bersaglio; una bound scarta prima la carta aggiuntiva.
5. Seguono scarto della carta giocata e pesca secondo R02, o la ricerca che la sostituisce (R02a).
6. Esaurite le mosse, ogni personaggio ancora vivo esegue R06; il turno aumenta e si determina l'esito.

**Chi è a terra non colpisce (2.0).** La mossa di un autore a terra (R01) all'inizio del proprio gruppo di velocità si annulla, salvo che bersagli l'autore stesso o un suo oggetto vicino. Dentro un gruppo le mosse restano simultanee: un autore portato a terra da una mossa del suo stesso gruppo risolve comunque la propria, e una mossa continua anche se l'autore cade durante il proprio effetto. Il registro del turno dice il motivo dell'annullamento («a terra»).

Una mossa su di sé già presentata si risolve anche da terra: una cura, per esempio, può riportare l'autore sopra 0 prima della fine del turno, e chi non è più a terra a fine turno resta in partita (salvataggio in extremis). Un bersaglio a terra può ricevere gli effetti già programmati. Il turno non si interrompe alla prima morte.

Una mossa annullata durante la risoluzione non produce effetti, ma ha già pagato e procede con scarto/pesca; non cerca (R02a). Una bound annullata non scarta la carta aggiuntiva. Una mossa già vuota rimossa prima dei costi non pesca.

Una carta che bersaglia un oggetto lo ricontrolla alla risoluzione: se l'oggetto è scomparso non lo consuma, non lo ruba e non lo distrugge, ma applica gli altri suoi effetti; restano costi, scarto e pesca. La vendita (Vendi, R07b) fa eccezione: il ricavato è la condizione stampata della vendita, non un altro effetto, e senza l'oggetto non si ottiene.

## R05 — Danni e stati

Danni: HIT, CUT, POISON. Si applicano stati OUTPUT dell'autore, INPUT del destinatario, poi la corazza dell'alcol (sotto) e infine la variazione HEALTH con i relativi stati di risorsa. Gli autodanni via inflictDamage attraversano entrambi i passaggi; il veleno periodico parte da INPUT.

Gli stati di danno compatibili si applicano cumulativamente nell'ordine di aggiunta. Una conversione di tipo modifica quali stati successivi sono compatibili. Ogni trasformazione numerica tronca verso zero. Per variazioni di risorsa si applica **solo il primo stato compatibile**, senza composizione o controllo INPUT/OUTPUT.

**Corazza dell'alcol (2.0).** Chi ha ALCOHOL (L) maggiore di 0 riduce ogni danno HIT ricevuto di L/4, divisione intera, dopo gli stati e senza scendere sotto zero. Non riduce CUT né POISON. Vale per tutti, anche sui danni a sé. È una regola del sistema, non uno stato: nessuno stato la toglie, e la sola L conta, al momento del danno.

Guadagnare n aggiunge abs(n); perdere n sottrae abs(n), prima degli stati. Svuotare porta a zero senza modificatori. Nessuna variazione porta una risorsa sotto zero (R01). Il filtro inviato al destinatario da inflictDamage include GOOD e BAD per ogni sottoinsieme ordinario, anche vuoto: una carta che limita gli stati dell'autore, per esempio ai soli GOOD, non limita quelli del bersaglio.

Uno stato senza durata persiste. Una durata d diminuisce a fine turno; lo stato scompare solo sotto zero: d=0 copre il turno corrente, d=1 anche il successivo. SingleUse imposta durata zero dopo l'uso: può applicarsi ancora nello stesso turno. Gli equip sono stati che un effetto può rimuovere, se la sua scheda lo prevede. Un gettone (R07b) è uno stato del giocatore e segue queste regole, salvo la durata, che dice la sua parola chiave.

**Isolamento degli stati (1.1):** ogni applicazione di uno stato crea uno stato distinto. Durata e consumo non sono condivisi fra applicazioni, personaggi o partite: ogni stato parte dalla durata della sua scheda, e uno stato singleUse segue la regola precedente.

## R06 — Fine turno e partita

Per ogni personaggio vivo all'inizio della propria fase, nell'ordine:

1. Se TOXICITY > 0 e non immune (R07b): POISON pari a TOXICITY/2, divisione intera. TOXICITY non cala automaticamente.
2. Se ALCOHOL > 0 e non immune: perde ALERTNESS pari ad ALCOHOL/2; poi ALCOHOL pari ad ALCOHOL/2 + 1.
3. Ogni timer diminuisce di uno; a zero o meno esegue l'effetto e scompare. Conta anche il turno di creazione. **I timer che scadono nello stesso turno si eseguono in ordine di creazione (2.0).**
4. Si decrementano e rimuovono gli stati secondo R05; con loro cadono i gettoni Vulnerabile finiti (R07b).
5. **(2.0)** Agiscono gli effetti «In campo» degli oggetti vicini, un oggetto alla volta dal più vecchio (R07b), se il personaggio non è morto nei punti precedenti.

Dopo le fasi di tutti i personaggi si tolgono le carte mostrate che non valgono più (Annuncia, R07b).

La fase iniziata prosegue anche se il veleno uccide. Chi era già morto prima della fase non esegue effetti periodici, timer o scadenze. HEALTH a 0 significa morto: per il pavimento di R01 la HEALTH non scende sotto. Un solo superstite vince; zero superstiti significa patta. **Nessuno spareggio (2.0):** senza superstiti la patta resta, qualunque sia la HEALTH di inizio turno o il modo in cui si è caduti. I premi sono in R06a. Nessun aggiornamento Elo. L'uscita dalla sessione è distinta dall'esito.

A fine partita, e per un giocatore eliminato o in forfait, si tolgono i suoi gettoni e le sue carte mostrate (R07b).

### Clock, forfait e disconnessione (1.5, I14/I23)

Nelle partite iniziate con almeno due umani ogni umano non eliminato ha **30 secondi per presentare la mossa**. Il primo termine decorre dall'avvio della partita, quando la prima mossa è presentabile; i successivi dal completamento del turno precedente, quando la nuova mossa è presentabile. Il termine resta assoluto e continua durante la disconnessione. Una mossa accettata ferma il solo clock mossa del suo autore per quel turno. Contro computer non esiste timeout mossa. Il tempo del server è autoritativo: a tempo **uguale o successivo** al termine la mossa è tardiva.

L'abbandono esplicito (leave o logout) e la scadenza producono **forfait del singolo**, senza alterarne HEALTH: è escluso dai superstiti e dalle nuove mosse, e la sua eventuale mossa pendente è annullata senza costi o pesca. Le mosse già presentate dagli altri restano valide, anche verso chi abbandona, come per un bersaglio morto. In FFA gli altri proseguono. Tutte le scadenze già maturate si applicano in ordine di termine; quelle con lo stesso termine sono applicate insieme prima di contare i superstiti. Un superstite vince, zero producono draw; con almeno due si prosegue. Quindi in 1v1 scadenze simultanee di entrambi producono draw; in FFA non terminano la partita se restano almeno due partecipanti. Eventi duplicati non producono un nuovo forfait o esito.

Una disconnessione di trasporto, distinta da logout/leave, apre una finestra di **30 secondi** per lo stesso account, anche contro computer, nel solo processo vivo. Il termine parte dal primo drop e i tentativi di accesso o i drop prima del rientro effettivo non lo spostano. Il rientro prima del termine ripristina la stessa partita, la vista privata e la mossa già accettata, senza reinviarla. Al termine esatto il rientro è tardivo e scatta forfait; un clock mossa che scade prima prevale. Vale sempre una sola sessione attiva; messaggi di una vecchia connessione non comandano quella nuova. Un rientro tardivo riceve l'esito disponibile o il proprio forfait e lo stato corrente se gli altri stanno ancora giocando. La finalizzazione è unica, conserva i log e chiude i clock; il ritorno all'hub è distinto dall'esito.

### Riavvio del server (1.6, I24; decisione R06/Q14)

Al riavvio tutte le partite ancora attive nel registro persistente terminano in **draw**, sia dopo un arresto pulito sia dopo un crash. L'esito è finalizzato una sola volta con motivo **«riavvio server»**, consultabile dal partecipante autenticato anche senza una partita in memoria. I match già conclusi e tutti i dati precedenti rimangono invariati. Una finalizzazione interrotta viene completata al successivo avvio senza duplicare esiti. Il server completa questa chiusura prima di accettare nuove partite; un errore di persistenza ne impedisce l'avvio operativo.

Non si ripristinano partite giocabili, mosse o clock; gli ultimi dati osservati restano dati di analisi, non uno stato eseguibile. Il draw tecnico non dipende da HEALTH, forfait o mosse pendenti e non modifica quei dati storici. Nessun premio, nessun effetto su scale e missioni di R06a e nessun aggiornamento Elo. Il recupero delle scritture già durevoli precede la chiusura: un esito già registrato nel journal locale viene conservato, non sostituito da un draw.

## R06a — Premi (2.6, 2.7)

Danno premi le partite quick e open contro computer e quelle di carriera, salvo le carriere di prova. La partita è valida se il computer gioca a livello Normale o superiore e il giocatore ha presentato una mossa in almeno 3 turni risolti. Unica eccezione, il tutorial, dove i computer sono Facili (R01): una sua vittoria è valida con lo stesso minimo di turni e dà solo i fatti di prima vittoria del nodo, come nelle altre carriere; non dà tappi, non completa missioni, non conta per il premio settimanale e non vale come ripetizione. Sconfitte e pareggi del tutorial non sono validi. Ogni giorno le vittorie valide danno tappi dalla prima alla decima, a scalare per le prime tre e poi uguali dalla quarta alla decima; le prime dieci sconfitte valide danno tappi ciascuna. Pareggio e forfait contano come sconfitta; il pareggio da riavvio non conta. Rivincere un nodo già premiato aggiunge tappi; vittorie e ripetizioni non superano un tetto di tappi al giorno. Ogni giorno porta una missione, completata da una partita valida, vinta o persa; al più tre aperte, e una partita ne completa una sola, la più vecchia. Sette vittorie valide nella settimana danno una volta il premio settimanale. Giorno e settimana cominciano a mezzanotte e il lunedì, ora di Roma; conta la fine della partita. Tappe, carte dei nodi e set completo si riscuotono una volta per account. Gli importi di ogni premio e il tetto giornaliero sono nel modello dell'economia, `docs/economia/modello.md`, che questa regola cita: un loro ritocco non cambia la regola.

## R07 — Carte e documenti di set

Le carte stanno nei documenti di set (R00), uno per set, in `docs/sets/`; il set in vigore è il Set Base, `docs/sets/base.md`. Un documento di set contiene l'inventario delle sue carte e dei suoi token, gli starter, una **scheda normativa** per ogni carta, compresi i personaggi, e i campi descrittivi di R07a. Ha una versione propria, con revisioni motivate, e un allegato con nomi visualizzati e composizioni degli starter, a cui il catalogo SQLite deve corrispondere. Le carte personaggio appartengono al set a tutti gli effetti; hanno una scheda propria e vengono predisposte alla preparazione secondo R01a.

Convenzioni delle schede: identificatori stabili delle classi; i nomi visualizzati sono nell'allegato. Ogni riga indica tipologia e, dove previsto, sottotipo. V=VIOLENCE, A=ALERTNESS, T=TOXICITY, L=ALCOHOL; —=nessun costo risorse. Effetti prima dei modificatori R05; t è il valore al momento dell'effetto, dopo i costi. Una bound richiede lo scarto R02 anche se la scheda non lo ripete; le durate seguono R05. La scheda di un personaggio indica HEALTH, ALERTNESS, risorsa speciale, capacità di oggetti e immunità iniziale; le altre risorse partono da 0 (R01). Le schede usano le parole chiave di R07b e, quando le citano, rimandano alla regola («regolamento, Rnn»). Il documento del set è generato dal file del set, il cui formato (come il file scrive una carta e che cosa il caricatore accetta) è descritto in `docs/formato-file-set.md`: non è una regola del gioco.

**Rarità (1.14).** Ogni carta può avere una rarità, COMMON, UNCOMMON, RARE o PROTAGONIST, oppure nessuna. È un dato del catalogo indicato dal documento del set: non è un effetto, non cambia costi, bersagli, priorità o risoluzione e non limita la costruzione dei mazzi. PROTAGONIST, in breve P, segue le stesse regole delle altre: nessun effetto sul gioco né sulla costruzione dei mazzi.

## R07a — Ruoli descrittivi delle carte (1.7)

Ogni carta ha un **ruolo** e l'elenco dei **guadagni di risorse a sé**. Sono campi descrittivi del catalogo per aiutare a riconoscere le carte: non sono effetti, non modificano costi, bersagli, priorità o risoluzione e non autorizzano mosse. In caso di dubbio prevale la scheda. I personaggi non si giocano e non hanno ruolo. I valori di ogni carta sono nel documento del suo set.

| Ruolo | Significato |
|---|---|
| DAMAGE | Danno: il suo scopo principale è infliggere danno all'avversario |
| DEFENSE | Difesa: riduce il danno ricevuto |
| RESOURCES | Risorse: fa guadagnare risorse o salute a chi la usa |
| COUNTER | Contrasto: annulla mosse avversarie |
| DISRUPT | Disturbo: toglie risorse all'avversario o gli aggiunge tossicità |
| ITEMS | Oggetti: prende, ruba, scambia o distrugge oggetti |
| OTHER | Altro: ruolo ambiguo, da rivedere con il bilanciamento |

I guadagni elencano solo le risorse aggiunte a chi gioca o consuma la carta, con le lettere di R07 e H=HEALTH; x indica una quantità variabile. Non includono costi, perdite, effetti sul bersaglio o quelli dell'oggetto consumato da una presa.

Le carte azione e oggetto portano ruolo e guadagni nel catalogo SQLite; un token, che non è nel catalogo, li dichiara nella propria classe come il nome visualizzato.

### Danno nominale (1.9)

Ogni carta ha anche un **danno nominale**: i tipi di danno di R05 (HIT, CUT, POISON) che la carta stessa infligge quando si risolve, a chi la gioca o al bersaglio, separati da virgola se sono più di uno; — se nessuno. Come ruolo e guadagni è un campo descrittivo: non è un effetto e non cambia la risoluzione. Il danno effettivo può avere un altro tipo per una conversione R05 o non avvenire, per esempio se la mossa è annullata. In caso di dubbio prevale la scheda. I personaggi non si giocano e non hanno danno nominale.

Non entrano nel danno nominale:

- il veleno di fine turno da TOXICITY (R06), quindi nemmeno le carte che aggiungono TOXICITY;
- i danni dei timer, che arrivano dopo la risoluzione;
- le perdite di HEALTH che non sono danni R05;
- gli stati che modificano il danno inflitto o ricevuto, compreso un equip che converte i colpi di chi lo porta ma di suo non infligge danno;
- gli effetti presi da altre carte: quello di una carta che esegue l'effetto di un'altra e quello dell'oggetto consumato da una presa.

**Importo nominale (1.10).** Ogni carta con danno nominale ha anche l'**importo** che infligge al bersaglio quando si risolve, scritto come tipo e numero, per esempio `HIT 15`; con più tipi, uno per tipo nell'ordine HIT, CUT, POISON, separati da virgola (somma degli importi dello stesso tipo); — se nessun danno. Un importo che dipende da una risorsa di chi gioca usa x per la quantità variabile, come i guadagni, per esempio `HIT 20+x`; la scheda dice quanto vale x. L'importo è quello della carta prima di qualsiasi stato o conversione di R05: il danno effettivo può essere diverso, o non avvenire. Il danno che la carta infligge a sé non entra: si mostra solo l'importo al bersaglio. Le carte con — nel tipo hanno — anche nell'importo. È descrittivo come il tipo: nessun effetto cambia, e in caso di dubbio prevale la scheda.

Il danno nominale e il suo importo stanno nel catalogo SQLite accanto a ruolo e guadagni; un token lo dichiara nella propria classe.

## R07b — Parole chiave (2.0)

Ogni parola chiave è definita qui una volta sola e vale per ogni carta che la stampa (R00). La scheda dice i numeri e le scelte della carta (nomi cercati, guadagni, importi, effetto); la regola dice come funziona. Un effetto stampato su una sola carta che contraddice una parola chiave vale solo se la scheda lo dice esplicitamente (R00).

### Annuncia

> **Annuncia X.** Al posto della pesca che segue la tua mossa cerchi nel mazzo una carta di nome X. Se lo trovi: la mostri, ottieni il premio e diventi Vulnerabile. Se non lo trovi: peschi normalmente e ottieni il ripiego.

1. **La ricerca.** È la ricerca di R02a, per un solo nome esatto X, mai un oggetto. Con **«Annuncia X o Y»** la carta stampa due nomi distinti, nell'ordine; il giocatore ne sceglie uno quando gioca la carta (R03), fra quelli che hanno almeno una copia nel mazzo in quel momento; se ce n'è uno solo la scelta è automatica; se non ce n'è nessuno la ricerca fallisce. La ricerca avviene dopo la mossa, sul nome scelto.
2. **Se lo trovi.** La carta va in mano e quella copia si mostra a tutti; si applicano solo i guadagni «Se lo trovi» della carta, dopo la ricerca; chi ha cercato diventa **Vulnerabile**, con un gettone legato al nome trovato (con due nomi: quello scelto e trovato; l'altro non c'entra).
3. **Se non lo trovi** (con due nomi: se nel mazzo non c'è né X né Y): si pesca normalmente, si applicano solo i guadagni «Se non lo trovi», ridotti e scritti sulla carta, e non si crea alcun gettone né carta mostrata. Il ripiego sostituisce il premio, non si somma, e non toglie gettoni già presenti.
4. **Premio con due nomi.** Una carta con due nomi ha un solo premio «Se lo trovi», pensato per il primo nome stampato, il colpo per cui la carta è fatta.
5. **Carta mostrata.** La copia trovata si mostra a faccia in su finché resta in mano e finché non giochi una carta con quel nome; dopo uno scarto resta soltanto il segnalino col nome. È un promemoria per tutti, non uno stato fisico della carta. Quando il suo gettone finisce per una giocata del nome, la carta mostrata cade con lui a fine turno; se il gettone è tolto da un effetto che toglie gli stati, la carta resta mostrata finché è in mano.
6. **Mossa annullata.** Una carta con Annuncia la cui mossa si annulla non cerca e pesca normalmente (R02a); scartata per giocare una bound non cerca niente.
7. **Registro.** Il registro del turno e la vista pubblica dicono i nomi annunciati, quello scelto e se è stato trovato.

### Vulnerabile e gettone

Un **gettone** è un segno che un effetto lascia sul giocatore, legato a un nome. È uno stato del personaggio (R05) e ne segue le regole, salvo la durata, che dice la parola chiave; non è un oggetto e non sta sul campo (R01a). Nel Set Base l'unico gettone è quello di Vulnerabile.

> **Vulnerabile.** Subisci una volta e mezza i danni HIT, CUT e POISON che subiresti, veleno di fine turno compreso. Finisce dopo gli effetti di fine turno del turno in cui giochi una carta col nome trovato.

1. **Effetto.** Ogni gettone Vulnerabile è uno stato INPUT di chi lo porta che moltiplica per 1,5 i danni HIT, CUT e POISON ricevuti, compreso il POISON periodico di R06, troncando come ogni stato (R05).
2. **Più gettoni** sono indipendenti: ciascuno è uno stato distinto (R05, isolamento), applicato nell'ordine di aggiunta, quindi due gettoni moltiplicano per 1,5 due volte (circa ×2,25, con un troncamento per passo); nessuna fusione e nessun tetto speciale.
3. **Quando si soddisfa.** Una qualsiasi carta col nome trovato, giocata dal portatore, anche parata o annullata, soddisfa il gettone; lo scarto non lo soddisfa. Si soddisfa **un solo gettone** per giocata: il più vecchio ancora attivo fra quelli esistenti prima della mossa. Una ricerca del proprio nome non soddisfa il gettone che crea. I promemoria dello stesso nome rimasti senza gettone cadono a fine turno insieme a lui.
4. **Fine del gettone soddisfatto.** Il gettone resta per tutto il turno della giocata, contro ogni gruppo di velocità e contro il veleno di fine turno, e cade con la scadenza degli stati di quel fine turno (R06, punto 4).
5. **Uscita senza giocare.** Se a fine turno nessuna copia del nome è più né in mano né nel mazzo, il gettone resta per tutto il turno successivo, effetti di fine turno compresi, poi cade. Finché una copia è in mano o nel mazzo non ha scadenza.
6. **Effetti che tolgono tutti gli stati** tolgono anche i gettoni Vulnerabile, che sono stati: se lo fanno prima di un danno nello stesso effetto, quel danno non è moltiplicato. La carta mostrata resta finché è in mano (Annuncia, punto 5).
7. **Fine partita.** A fine partita, a eliminazione e a forfait gettoni e carte mostrate si tolgono (R06).

### Gioca d'anticipo

> **Gioca d'anticipo: E.** Se questa mossa si risolve **prima** della mossa del bersaglio, applica anche E.

1. «Prima» vuol dire in un **gruppo di velocità precedente** (R04): priorità più alta, oppure stessa priorità e ALERTNESS più alta dopo i costi. Nello stesso gruppo le mosse sono simultanee: nessun anticipo, anche se l'ordine d'inserimento le mette in fila.
2. Si decide **quando la mossa si risolve**, guardando l'ordine già fissato (R04, punti 3–4): se il bersaglio ha una mossa in un gruppo successivo, E si applica, dopo gli effetti scritti prima.
3. **Il bersaglio non gioca** (nessuna mossa, mossa vuota tolta prima dei costi, eliminato o forfait): nessun anticipo.
4. **La mossa del bersaglio sarà annullata più tardi**, da una carta o perché a terra all'inizio del suo gruppo: l'anticipo vale.
5. **La propria mossa è annullata:** nessun effetto, quindi nessun anticipo.
6. **Il bersaglio è già a terra** ma la sua mossa è ancora in attesa in un gruppo successivo: l'anticipo vale.
7. Con più avversari conta solo la mossa del giocatore bersagliato.

Il registro del turno scrive «Gioca d'anticipo: sì» o «no» per ogni mossa con la parola chiave, e la mossa pubblica lo dice.

### Rincara

> **Rincara X (Y a sé).** Per ogni volta che hai già giocato questa carta nella partita, +X ai danni al bersaglio e +Y ai danni a sé.

- Si conta **per giocatore e per titolo**: le tue giocate di questa carta; quelle dell'avversario non contano.
- **Conta ogni giocata, anche annullata**: la mossa è stata mostrata e pagata.
- Il contatore è **informazione pubblica** (R08): la mossa pubblica porta il numero delle giocate precedenti per le carte con la parola chiave.

### In campo

> **In campo: E.** Finché l'oggetto è in campo, alla fine di ogni turno chi lo ha vicino subisce E.

1. È una deroga scritta sulla carta alla regola che un oggetto non fa nulla finché non è consumato (R01a), solo per quell'effetto.
2. **Agisce a fine turno su chi ha l'oggetto vicino in quel momento**, dopo gli altri suoi effetti di fine turno (R06, punto 5), un oggetto alla volta dal più vecchio.
3. **Conta dove l'oggetto è, non da dove viene:** rubato, scambiato o copiato, colpisce chi lo ha ora; agisce anche nel turno in cui arriva.
4. **Fuori dal campo non agisce:** consumato, venduto (la vendita non dà nemmeno questo effetto), distrutto o scalzato dalla capacità (R02) prima della fine del turno, niente. Chi è morto non ha effetti di fine turno (R06), nemmeno se lo uccide il veleno dello stesso fine turno.
5. **Non è un danno:** è una perdita o un guadagno di risorsa, che stati, equip e parate non cambiano. Vale il pavimento a zero (R01): su una risorsa a zero non costa nulla.
6. **Non tocca mai HEALTH,** quindi da solo non uccide nessuno. La TOXICITY che dà avvelena dal turno dopo; a chi è immune resta la risorsa senza il veleno.

### Vendi

> **Vendi il tuo oggetto: E.** L'oggetto bersagliato esce dal campo senza il suo effetto e ottieni E.

1. Si gioca su un proprio oggetto (NEAR_ITEM, R03): il giocatore lo sceglie col bersaglio, e senza oggetti la carta non si gioca.
2. **Si decide alla risoluzione:** se l'oggetto bersagliato è ancora fra i propri, esce dal campo **senza il suo effetto** (nessun guadagno, immunità, equip, timer o effetto In campo) e va negli scarti come un oggetto consumato; il registro del turno lo dice; poi si applica E, il ricavato.
3. **Se l'oggetto è sparito prima** (rubato, distrutto, scalzato dalla capacità) non si vende e non si ottiene niente: il ricavato è la condizione della vendita, non un altro effetto nel senso di R04.

### Immune

> **Immune a una risorsa.** Gli effetti periodici di quella risorsa non ti colpiscono.

L'immunità a una risorsa blocca il suo effetto periodico di fine turno (R06): niente veleno da TOXICITY, niente perdita di ALERTNESS e di ALCOHOL da ALCOHOL. Non blocca costi, guadagni, perdite, né alcun danno POISON. La scheda del personaggio dice le immunità iniziali; una carta può darne o toglierne, e la sua scheda dice fino a quando.

## R08 — Informazioni e confini

Le viste di gioco mostrano la mano solo al proprietario, risorse e oggetti a tutti, salvo i modificatori di incontro (R08a); non mostrano l'ordine del mazzo. Sono pubbliche anche le carte mostrate e i gettoni (R07b), l'esito di ogni ricerca (nomi annunciati, nome scelto, trovato o no), l'anticipo e il contatore di Rincara. Questo non certifica sicurezza di API debug e log. La collezione espone l'intero catalogo a tutti; copie, valute e diritti di un account li vede solo lui e non limitano i mazzi. Il computer decide dalla stessa vista (R03).

Nel servizio partite, invio e risoluzione sono una transazione locale in memoria: se una risoluzione fallisce si ripristina lo stato precedente all'ultimo comando, incluse mosse gia in attesa, mani, mazzi, risorse, stati e timer. Non si pubblicano viste o report di turni parziali; il mittente riceve un errore e puo ritentare. La lettura delle viste usa snapshot coerenti. Logging e notifiche dopo commit non annullano il round; un crash non e coperto da questo rollback.

Restano separati: autenticazione, validazione degli input, persistenza e contesto applicativo. Dopo un crash il riavvio applica il draw tecnico R06 agli attivi persistenti; non ricostruisce i turni non registrati. I test di regole non certificano avvio completo o partita end-to-end.

## R08a — Modificatori di incontro (2.3, 2.7)

Un modificatore di incontro cambia una regola per una sola partita di una carriera. È definito nel catalogo dei modificatori (`docs/carriere/modificatori.md`) con un nome, un testo per chi gioca e una delle sei primitive qui sotto, con i suoi parametri. Ogni parametro che indica un **posto** della partita nomina il giocatore, un avversario per nome o tutti i computer.

1. **Dove.** Solo nelle partite di carriera contro il computer. Quick, open e PvP non hanno mai modificatori, nemmeno a richiesta.
2. **Dichiarati e mostrati.** I modificatori di una partita si mostrano a chi gioca, con nome e testo, prima che la partita inizi e per tutta la partita al tavolo; l'archivio della partita li registra. Non esistono modificatori nascosti, casuali senza dirlo, o che cambiano durante la partita.
3. **Il computer non bara da solo.** Senza modificatori il computer usa le sole informazioni di un giocatore e nessun vantaggio (R03). Un vantaggio in più viene solo da un modificatore dichiarato; il livello del computer non cambia.
4. **Primitive.**
   - **Vista:** un posto vede la mano di un altro, oppure non vede le risorse e gli oggetti di un altro; le carte mostrate restano pubbliche (R08).
   - **Pesca:** dopo ogni mossa risolta un posto pesca fino a N volte, una dopo l'altra, finché la mano è sotto sei (R02); una ricerca (R02a) prende il posto della prima pesca soltanto.
   - **Recupero:** ogni K turni (al turno K, 2K, …), dopo gli effetti di fine turno, l'ultima carta regolare che un posto ha scartato, se non è già tornata, torna nella sua mano se la mano è sotto sei, e si mostra a tutti (R02). Senza una carta così, o con la mano a sei, non succede niente.
   - **Bersagli:** in tutti contro tutti, i computer indicati scelgono il bersaglio solo fra i posti indicati quando la carta lo consente, altrimenti come sempre (R03).
   - **Protezione:** gli oggetti di un posto non possono essere bersagliati, rubati, scambiati o distrutti dalle carte degli altri (R03, R04).
   - **Mazzo (2.7):** un posto parte con un mazzo regolare di N carte, elencate dal modificatore. Le carte vengono dalle carte regolari (azioni e oggetti, R02) dello starter del suo personaggio, ciascuna al più con le copie che lo starter ne ha. Basic, bound e last resort sono quelle dello starter. Il mazzo si mescola e la last resort entra a mazzo vuoto, come sempre (R02). Se il posto può essere di personaggi diversi (il giocatore che sceglie, tutti i computer), il modificatore dà una lista per ciascuno; se ne manca una, la carriera non è valida. La lista è pubblica come nome e testo (punto 2): chi immagina il mazzo di quel posto (R03) usa la lista e non lo starter. Il posto gioca lo starter così accorciato, mai un mazzo salvato.
5. **Cosa non toccano.** Le schede delle carte, l'ordine di risoluzione (R04), danni e stati (R05), vittoria, patta e tempi (R06), le scelte dell'umano. Non creano risorse né parole chiave. Una primitiva nuova chiede una revisione di questo regolamento.
6. **Precedenza.** Su ciò che la sua primitiva nomina un modificatore prevale sul regolamento e sulle schede; altrove non vale. Due modificatori della stessa partita non possono derogare allo stesso punto per lo stesso posto: la carriera non è valida.

## R09 — Fonti e verifica

Fonti iniziali: Game, Move, Player, ComPlayer, Character, Status, tutte le classi model/cards, factory, code e viste del server; editor mazzi client; cards.sqlite; documenti locali. La vecchia ricognizione è conservata in `docs/reports/game-rules-audit-2026-10-23.md` come storico. Le regole entrate nella 2.0 vengono dalle regole del playground 1.9 (`docs/design/set-base/regole-playground.md`), storiche dalla 2.0; la corrispondenza è in `docs/design/set-base/sb-28/corrispondenza.md`.

Mappa test e risultati: `docs/rules-conformance.md`. Verifica dal workspace: `./scripts/build.ps1 -Task Test -Offline` e `python scripts/check-rules.py`. La copertura è dichiarata per casi, non come prova esaustiva di tutte le combinazioni.

## Revisioni

- **2.7 — 5 dicembre 2026, CA-1m (mazzo corto e tutorial):** R08a, primitiva nuova **Mazzo**: un posto parte con N carte regolari del suo starter elencate dal modificatore, con basic, bound e last resort dello starter, mai un mazzo salvato; le primitive diventano sei (R00, R08a). R02: il modificatore Mazzo può accorciare il mazzo regolare di uno starter. R01: nel tutorial l'alleato gioca solo lo starter e i computer sono Facili; una carriera non giocabile non si apre, non avanza e non avvia partite. R03: il livello delle partite di carriera è Normale, Facile nel tutorial. R06a: unica eccezione alla validità, una vittoria del tutorial con almeno 3 turni risolti è valida e dà solo i fatti di prima vittoria del nodo, senza tappi, missioni, premio settimanale né ripetizioni; sconfitte e pareggi del tutorial non sono validi. Decisioni del proprietario del piano delle carriere DC39 (4 dicembre 2026, «(a) Rifiuta anche l'apertura»: una carriera non giocabile si rifiuta anche all'apertura e all'avanzamento), DC40 (4 dicembre 2026, piano di CA-1: primitiva `Mazzo` con lista dichiarata, l'alleato del tutorial col solo starter; supera DC5 (5)), DC41 (3) (5 dicembre 2026: computer Facili nel tutorial, Normale per le altre carriere), DC42 (5 dicembre 2026, «Il tutorial é l'unica eccezione»: le vittorie del tutorial sono valide e danno i fatti di prima vittoria) e DC43 (5 dicembre 2026, «Sì, come raccomandi»: attuazione di DC39 in questa revisione; punto 6, le vittorie del tutorial danno solo i fatti di prima vittoria, perché il tutorial si rigioca contro Facili e mazzi indeboliti). Motivazione: il tutorial insegna la last resort con un mazzo corto dichiarato e si costruisce perché il nuovo giocatore non perda né pareggi quasi mai; una vittoria insegna che vincere un nodo la prima volta fa guadagnare qualcosa, senza diventare la via più facile ai premi di ogni giorno. **Nessuna partita quick, open o PvP cambia,** né una carriera fuori dal tutorial: effetti, costi, risoluzione, carte, livelli e mazzi restano come nella 2.6 e le partite archiviate restano valide. Cambiano solo le partite del tutorial, i cui computer passano a Facile; il suo pacchetto non usa ancora `Mazzo` (CA-1b). La versione è minore perché il tutorial è ancora dietro l'interruttore delle carriere (DC12) e nessuna partita quick, open, PvP o di un'altra carriera cambia.

- **2.6 — 5 dicembre 2026, EC-1b (premi):** R06a, nuova: quali partite danno premi (quick e open contro computer e carriera, salvo le carriere di prova), quando una partita è valida (computer a Normale o superiore, almeno 3 turni risolti con una mossa del giocatore), come contano esiti, scala giornaliera, ripetizioni dei nodi, tetto giornaliero, missione giornaliera (al più tre aperte, una partita chiude la più vecchia), premio settimanale, giorno e settimana di Roma, premi una tantum per account; gli importi restano nel modello dell'economia (`docs/economia/modello.md`), che R06a cita. R06: a fine partita i premi sono in R06a; il draw da riavvio non dà premi né conta per scale e missioni. R08: copie, valute e diritti di un account li vede solo lui e non limitano i mazzi. Decisioni del proprietario E11 (2 dicembre 2026, premi per ora solo a quick e open contro computer e carriera; set completo), E12 (2 dicembre 2026, «Sì, approvo» alla proposta EC-1p: una partita valida chiude una sola missione, la più vecchia; R06a senza importi, che restano nel modello perché un ritocco non alzi le versioni di regolamento e set; R06, R06a e R08 in EC-1b; dei fatti di carriera precedenti ai premi solo gli una tantum) ed E14 del piano dell'economia. Motivazione: le partite e le carriere cominciano ad accreditare i premi del modello 1.0 nel registro dell'economia; il regolamento dice quando un premio spetta e come si contano giorni e limiti. **Nessuna partita cambia:** effetti, costi, risoluzione, carte, livelli e mazzi restano come nella 2.5, la collezione e i mazzi non dipendono ancora dalle copie possedute (EC-1d) e le partite archiviate restano valide. La versione è minore perché nessuna partita che oggi si gioca cambia.

- **2.5 — 3 dicembre 2026, CA-0f F3 (partite di carriera):** R01, le partite di carriera: l'alleato gioca il suo starter, anche non ancora ottenuto, oppure un mazzo salvato dell'account per quel personaggio conforme a R02; i computer della carriera giocano lo starter del proprio personaggio; il livello lo fissa la carriera, Normale; una carriera con un personaggio senza starter, o con modificatori non ancora applicati, non si gioca. R03, nella scelta del livello le partite di carriera sono a Normale fisso. Decisione del proprietario DC12 del piano CA-0 (1 dicembre 2026, «Come raccomandi tu»: partite di carriera a Normale fisso col regolamento 2.5, alleato con lo starter o un mazzo salvato conforme a R02). Motivazione: le partite delle carriere diventano partite vere sul server; il regolamento dice chi sceglie livello e mazzi, che la storia scrive e il giocatore non cambia. **Nessuna partita quick, open o PvP cambia:** effetti, costi, risoluzione, carte e livelli delle altre modalità restano come nella 2.4 e le partite archiviate restano valide. La versione è minore perché nessuna partita che oggi si gioca cambia.

- **2.4 — 1 dicembre 2026, SB-30b V1 (Difficile e Maestro):** R01, nella quick contro computer e nell'open l'umano sceglie fra quattro livelli, Facile, Normale, Difficile e Maestro; i computer della FFA restano Normali. R03, Difficile (previsione di due turni dalle sole informazioni pubbliche, con lo stile del personaggio) e Maestro (mani e mazzi immaginati compatibili con quanto visto, alcuni turni avanti), le fonti del Maestro, che non ha le precauzioni fisse degli altri due, e il tetto di 2 secondi alla sua scelta; il livello cambia solo il modo di scegliere, mai ciò che il computer riceve. Decisioni del proprietario D85 (quattro livelli, nessuno bara, fonti e tempi del Maestro), D91 (il campionamento distingue il Maestro, memoria per giocatore), D220 (Difficile e Maestro collegati insieme, FFA a Normale), D229 (il Maestro senza le precauzioni del Normale), D231 (parametri e scala accettati) e D232 (testo di questa revisione). Motivazione: il Difficile e il Maestro, misurati sul set vivo, diventano livelli che una persona può scegliere. **Nessuna partita cambia finché il server non collega i due livelli (SB-30b V2):** fino ad allora un avvio con Difficile o Maestro si rifiuta come prima; Facile e Normale non cambiano, nessun effetto, costo, risoluzione o carta cambia e le partite archiviate restano valide. La versione è minore perché nessuna partita che oggi si gioca cambia.

- **2.3 — 26 novembre 2026, CA-0e (modificatori di incontro):** R08a, nuova: i modificatori di incontro, deroghe dichiarate e mostrate a chi gioca, valide per una sola partita di carriera contro il computer, con cinque primitive (Vista, Pesca, Recupero, Bersagli, Protezione), la precedenza su ciò che la primitiva nomina e il divieto di due modificatori sullo stesso punto per lo stesso posto; i modificatori concreti stanno nel catalogo `docs/carriere/modificatori.md`. R00: la precedenza dei modificatori e il catalogo, subordinato come un documento di set. R01: le partite di carriera possono avere modificatori, quick, open e PvP mai. R02, R03 (il computer) e R08 rimandano a R08a. Decisioni del proprietario DC5 del piano CA-0 (26 novembre 2026, «Come raccomandi tu»: Recupero ogni 3 turni con l'ultima carta regolare scartata, deterministico e mostrato; niente primitiva per accorciare il mazzo finché una storia vera non la usa), DC6 e DC7. Motivazione: le storie delle carriere nominano incontri in cui l'avversario bara; senza un sistema dichiarato il computer barerebbe di nascosto o la storia mentirebbe, ora ogni vantaggio è una regola scritta e mostrata. **Nessuna partita cambia finché non esistono le partite di carriera (CA-0f):** quick, open e PvP non hanno modificatori, il server non cambia comportamento e le partite archiviate restano valide. La versione è minore perché nessuna partita che oggi si gioca cambia.

- **2.2 — 26 novembre 2026, SB-30a (livelli del computer):** R01 e R03, il computer gioca a uno di due livelli, Facile (casuale) e Normale (stile del personaggio e previsione del turno in corso), scelto dall'umano in quick e open contro computer; Normale in FFA; Facile se l'avvio non lo indica; un livello diverso si rifiuta. Lo stile del Normale è nella scheda del personaggio del documento del set. R03 e R08, il computer usa solo le informazioni di un giocatore. Decisioni del proprietario D85, D187 e D203 (Fase A di SB-30a: «Sì, come proponi»). Motivazione: il computer casuale «sembra stupido» col Set Base 1.0; nessun effetto, costo, risoluzione o carta cambia. La versione è minore perché cambia chi sceglie le mosse del computer, non come si risolve un turno. Le partite archiviate restano valide.

- **2.1 — 24 novembre 2026, SB-29 (quick con categorie):** R01, nella quick l'umano sceglie una categoria di starter fra quelle del documento del set e riceve a caso, con la stessa probabilità, uno starter di quella categoria; senza scelta riceve uno starter a caso fra tutti, come prima. Il computer della quick contro computer pesca nella categoria dell'umano, i computer della FFA fra tutti gli starter, la coda resta mista. Decisioni del proprietario D188 («facciamo sb-29 come è scritto: le modalità di gioco attuali sono una cosa da debug, quelle "vere" andranno ripensate tutte in seguito»), D182 (categorie) e D190. Motivazione: dare al giocatore il controllo sulla difficoltà dello starter senza aspettare carriere ed economia; la versione è minore perché cambia solo la preparazione della quick, non carte, risoluzione o mazzi. Il regolamento non nomina le categorie come valori fissi: le prende dal documento del set. Le partite archiviate restano valide.

- **2.0 — 23 novembre 2026, SB-28 (regole del Set Base 1.0):** entrano nel regolamento, come regole di sistema, le regole con cui il Set Base 1.0 è stato progettato, misurato e approvato, finora valide solo nel playground (regole del playground 1.9: RP-1, RP-2, RP-4…RP-21, RP-23…RP-25, RP-27, RP-29). R01: pavimento a zero per tutte le risorse, HEALTH compresa, e definizione di «a terra»; l'immunità passa in R07b. R02a, nuova: la ricerca al posto della pesca, col mazzo che si mischia dopo ogni ricerca. R03: costi pagati solo con quello che si ha (un costo in HEALTH non porta a 0) e scelta del nome per «Annuncia X o Y». R04: gruppi di velocità, chi è a terra all'inizio del proprio gruppo non colpisce (salvo mosse su di sé), salvataggio in extremis conservato; la mossa annullata non cerca; la vendita non dà il ricavato senza l'oggetto. R05: corazza dell'alcol, L/4 sui danni HIT ricevuti. R06: timer simultanei in ordine di creazione (P4), effetti «In campo» dopo gli altri effetti di fine turno, nessuno spareggio, gettoni e carte mostrate tolti a fine partita, eliminazione e forfait. R07b, nuova: le parole chiave Annuncia, Vulnerabile e gettone, Gioca d'anticipo, Rincara, In campo, Vendi e immune, definite una volta sola; «Ultimo colpo» (RP-3) non entra, perché nessuna carta del Set Base 1.0 lo usa (D183). R08: carte mostrate, gettoni, esito delle ricerche, anticipo e contatore di Rincara sono pubblici. Le regole del formato del file del set (RP-22, RP-26, RP-28) non sono regole del gioco e stanno nella descrizione del formato. Decisioni del proprietario del piano Set Base: D50 (12 novembre 2026, regole di sistema, «sì, applichiamola»; punto 8, «A»: nel playground fino al trasferimento, poi nel regolamento con P4), D73 («Si paga quel che c'è»), D78 (14 novembre 2026, parole chiave: «possiamo inventare tutte le keyword ragionevoli che ci consentono di avere testi delle carte piu concisi, purche non diventino un rebus»; le definizioni entrano nel regolamento al trasferimento), D71, D72, D97, D121, D130, D171, D179, D180 per le singole regole, e la proposta di SB-28 con D182 e D183. Motivazione: il Set Base 1.0 sostituisce lo 0.1 nella partita viva e le sue carte non si giocano senza queste regole; la versione è maggiore perché cambiano risoluzione, costi, danni, risorse e fine turno, non solo un dettaglio. Le partite archiviate restano leggibili con la versione registrata. Al passaggio i mazzi personalizzati salvati che contengono carte dello 0.1 uscite dal set si cancellano (D182).

- **1.14 — 22 novembre 2026, SB-24 (rarità P):** R07 ammette una quarta rarità, PROTAGONIST (in breve P), accanto a COMMON, UNCOMMON e RARE; come le altre è un dato descrittivo del catalogo, senza effetti sul gioco né sulla costruzione dei mazzi. Decisioni del proprietario D137 del piano Set Base (18 novembre 2026: «tutti i personaggi vorrei che avessero una rarità loro, P, che funziona un po' come la mythic rarity di mtga»), D144 e D166 (5) (22 novembre 2026: «andiamo con la fase B»). Motivazione: i sette personaggi del Set Base in progettazione hanno una rarità propria; frequenza nelle buste e jolly si progettano con l'economia (EC-0) e non sono regole del gioco. Il codice di catalogo PROTAGONIST è una scelta dell'esecutore, inglese come gli altri tre e con l'iniziale P. Nessuna regola, effetto, costo, priorità, bersaglio, starter o bilanciamento cambia; il Set Base 0.1 della partita viva resta senza rarità.

- **1.13 — 8 novembre 2026, SB-2 (regolamento e set):** il regolamento contiene le regole generali e le carte passano ai documenti di set in `docs/sets/`, con versione propria; il primo è il Set Base 0.1, con le 39 carte e il token di prima. R00: fonte normativa sono regolamento e documenti di set; il regolamento governa il sistema, la scheda governa la carta e deroga solo se lo dice esplicitamente. R07 diventa «Carte e documenti di set», con le convenzioni delle schede e la rarità come dato descrittivo del catalogo (COMMON, UNCOMMON, RARE o nessuna; nel Set Base 0.1 nessuna); R07a conserva le definizioni e lascia al set le tabelle per carta. Le frasi che citavano carte specifiche diventano regole generali con lo stesso esito sulle carte di oggi: R04, una carta che bersaglia un oggetto scomparso non lo consuma, ruba o distrugge ma applica gli altri suoi effetti (prima Grab, Steal, BreakYourToy ed EverythingIsDrug); R05, un filtro sugli stati dell'autore non limita quelli del bersaglio (prima SeagullFly), gli equip si rimuovono con gli effetti che lo prevedono (prima BadEducation), ogni applicazione di uno stato è uno stato distinto (prima MadeOfStone e BrokenBeerBottle; la durata 3 di MadeOfStone passa alla sua scheda); R03, nessuna bound o last resort bersaglia oggetti e ogni last resort è gratuita, ora vincoli per ogni set; R01, R01a e R02 rimandano al documento del set per personaggi, starter, token ed esempi. Decisioni del proprietario D11 e D42 del piano Set Base e raccomandazioni della fase A di SB-2, approvate l'8 novembre 2026 («vanno bene tutte le raccomandazioni»). Motivazione: con 115 carte le tabelle di R07 diventerebbero ingestibili e ogni ritocco di una carta cambierebbe la versione delle regole; ora cambia quella del set. Nessun effetto, costo, priorità, bersaglio, starter o bilanciamento cambia; le descrizioni SQLite citano il set («Riferimento: Set Base 0.1.») invece del regolamento.

- **1.12 — 7 novembre 2026, SB-1 (regole dei mazzi):** R02 sostituisce i requisiti minimi dei mazzi personalizzati (1.4) con una regola unica per starter e mazzi personalizzati: esattamente 20 carte regolari con al massimo 2 copie per carta, oggetti compresi; la basic fissa del personaggio; due bound diverse legate al proprio personaggio; una last resort generica o riservata al proprio personaggio. Le carte iniziali sono sempre tre. R01a dice che cosa ha ogni mazzo anziché ogni starter. R03 chiude la lacuna del giocatore vivo senza mosse: con un mazzo conforme una bound o la last resort è sempre giocabile, e il «passo» non si aggiunge. Decisioni del proprietario D1–D5, D25 e D29 del piano Set Base, anticipate da D40. Motivazione: la dimensione esatta conserva la pressione del mazzo che finisce, perché gli scarti non si rimescolano; basic, bound e last resort obbligatorie danno a ogni personaggio la sua firma e garantiscono una mossa a ogni turno. I due starter erano già conformi: nessuna carta, effetto, starter o partita cambia. I mazzi salvati che non rispettano le nuove regole restano visibili ma non si usano per giocare, finché non vengono corretti o cancellati (D20).

- **1.11 — 6 novembre 2026, risorse assenti:** aggiunta a R01 la regola delle risorse di partenza: ogni personaggio ha tutte e cinque le risorse, a 0 quelle che la scheda R07 non indica; nota corrispondente sotto le carte personaggio. Decisione del proprietario (6 novembre 2026, opzione «tutte a 0»). Motivazione: il regolamento non diceva quanto vale una risorsa che il personaggio non ha, e il motore la lasciava assente. Le carte che leggono la propria TOXICITY senza costo in T (BadTrip, LethalHeroinDose, PervertedMetabolism), giocate da Spazienzio con un mazzo personalizzato prima di aver mai ricevuto T, facevano fallire la risoluzione del round: il servizio ripristinava lo stato (R08) e la carta restava in mano, inutilizzabile. Ora si risolvono con T = 0. Nelle partite che prima non fallivano nessun numero cambia, perché costi, variazioni ed effetti periodici trattavano già l'assenza come 0; cambia ciò che si vede: le viste, il profilo, la collezione e l'archivio mostrano le cinque risorse di ogni personaggio dal primo turno. Nessuna modifica a carte, costi, starter o bilanciamento.

- **1.10 — 2 novembre 2026, A3 (C3-5, O7):** aggiunto a R07a l'importo nominale del danno di ogni carta e del token, accanto al tipo (1.9): `HIT 15`, `HIT 20+x` per ExtremelyViolentBlow (x = metà della V residua di chi gioca), — se nessun danno, conservato nel catalogo SQLite e nell'allegato. Decisione del proprietario (2 novembre 2026): contano solo gli importi inflitti al bersaglio alla risoluzione, prima di stati e conversioni; il danno a sé di Struggle e MethDrivenRage non entra; i casi esclusi dal tipo in 1.9 restano —. Motivazione: mostrare l'importo del danno sul volto della carta nel client web, accanto a costo e variazioni. Campo descrittivo: nessun effetto, costo, bersaglio, priorità, starter o bilanciamento cambia.

- **1.9 — 29 ottobre 2026, A1 (C3/D2, O7):** aggiunto a R07a il danno nominale di ogni carta e del token: i tipi di danno HIT, CUT o POISON che la carta infligge quando si risolve, più tipi o nessuno, conservati nel catalogo SQLite e nell'allegato accanto a ruolo e guadagni. Decisione del proprietario (D2 del piano C3 e casi ambigui confermati il 29 ottobre 2026): contano solo i danni inflitti dalla carta alla risoluzione; hanno — BrokenBeerBottle (conversione), le difese, MarvelousCocktail (veleno del timer), WhatchaDoin (effetto replicato) e LethalHeroinDose (perdita di HEALTH); il veleno di fine turno è R06. Motivazione: rendere riconoscibile il tipo di danno nel client web per gli effetti di C3-5 (osservazione O7), nello stesso posto delle altre informazioni sulle carte, come per O14. Campo descrittivo: nessun effetto, costo, bersaglio, priorità, starter o bilanciamento cambia.

- **1.8 — 28 ottobre 2026, C2b-4:** l'identificativo di un mazzo personalizzato non può contenere «/». Decisione del proprietario. Motivazione: l'avvio open 1vCom porta l'identificativo come segmento della destinazione `/app/game/open/1vCom/join/{username}/{deckId}`; con «/» il mazzo si salvava ma la richiesta di avvio veniva rifiutata dal controllo delle destinazioni, quindi il mazzo non era giocabile. Il server rifiuta ora il salvataggio come gli altri mazzi non validi. Nessuna modifica a carte, effetti, starter, bilanciamento o agli altri requisiti dei mazzi.

- **1.7 — 27 ottobre 2026, C2a/O14:** aggiunta R07a con ruolo descrittivo e guadagni di risorse a sé per ogni carta e per il token, conservati nel catalogo SQLite e nell'allegato. Decisione del proprietario: la classificazione vive nel catalogo, così tutte le informazioni sulle carte restano nello stesso posto; le carte ambigue hanno ruolo OTHER, da rivedere con il bilanciamento. Motivazione: rendere riconoscibili ruolo e guadagni nel client web (osservazioni O13 e O14 della prova umana A). Campo descrittivo: nessun effetto, costo, bersaglio, priorità, starter o bilanciamento cambia.

- **1.6 — 26 ottobre 2026, I24:** applicata la decisione R06/Q14 del proprietario: draw degli attivi al restart anche dopo crash, motivo consultabile «riavvio server», finalizzazione persistente unica e ripetibile dopo interruzione. Motivazione: chiudere in modo durevole le partite che il processo nuovo non può riprendere, conservando esiti conclusi e dati precedenti. Nessun restore giocabile, Elo o modifica a carte/bilanciamento.

- **1.5 — 25 ottobre 2026, I14/I23:** attivate Q06/Q10 e decisioni R02/R04: clock mossa continuo, decorrenza dalla possibilità di invio, nessun timeout mossa vsCom, forfait e reconnect 30 s. Chiarimento del proprietario: primo turno dall’avvio, confine escluso; in FFA forfait simultanei dei soli scaduti e successivo conteggio dei superstiti. Motivazione: rendere deterministici ciclo di vita, esito e coordinamento dei due clock senza cambiare carte o bilanciamento.

- **1.4 — 24 ottobre 2026, I15:** applicate le decisioni R03 del proprietario: basic e last resort obbligatorie, regolare non vuoto e massimo sei carte predisposte (basic più bound). Rimossi i limiti editor 20+2 e il filtro di compatibilità bound; restano catalogo, sottotipi e titolarità. Nessuna modifica agli effetti delle carte o agli starter.

- **1.3 — 23 ottobre 2026:** R07 raccoglie tutte le carte del set, incluse le due carte personaggio prima descritte in R01. Aggiunte tipologia per ogni carta e sottotipo per azioni/token; allegato e verifiche includono l’intero set. Nessuna modifica alle meccaniche.

- **1.2 — 23 ottobre 2026:** aggiunta R01a per esplicitare le tre tipologie di carte, i quattro sottotipi di azione e la distinzione fra oggetti, token ed equipaggiamenti. Chiarimento della terminologia già applicata, senza modifiche alle meccaniche o agli effetti.
- **1.1 — 23 ottobre 2026, I11:** rimossa l'eccezione degli stati condivisi per isolare applicazioni e partite; durate e moltiplicatori invariati. Esplicitato rollback locale del servizio su errore di risoluzione e pubblicazione dopo commit. Corretto l'ordine di parita affinche rispetti R04 (inserimento dei partecipanti), senza modificarne la regola.
