# Botte Micidiali — Catalogo dei modificatori di incontro

Versione **0.4 — 5 dicembre 2026**. Documento normativo dei modificatori di incontro concreti che le carriere nominano: per ciascuno il
nome, il testo che si mostra a chi gioca, la primitiva e i parametri.

Il catalogo è subordinato al [regolamento](../game-rules.md) come un documento di set (R00): il regolamento definisce il sistema dei
modificatori e le sue sei primitive (R08a), il catalogo le applica e non ne crea di nuove. Una riga del catalogo che contraddice R08a
non vale. È condiviso fra le carriere (decisione DC5 (4) del [piano CA-0](../ca-plan.md#decisioni)): una storia nomina un modificatore con
`[Modificatori: …]` (formato delle carriere, [F5](formato.md#f5--partite)) e lo strumento lo risolve qui ([F11](formato.md#f11--il-cast-e-il-catalogo)).
La tabella di [M3](#m3--modificatori) è la fonte unica che lo strumento legge, con le liste di [M4](#m4--liste-di-mazzo) per la primitiva
Mazzo.

## M1 — Come si legge

Una riga della tabella di M3 per modificatore, con cinque colonne:

- **Id:** l'identificativo, in `codice`. È il nome ridotto come ogni identificativo del formato ([F1](formato.md#f1--il-file)): minuscole
  senza accenti, trattini al posto di spazi e apostrofi («la cantina è buia» → `la-cantina-e-buia`). La storia scrive il nome, lo
  strumento lo riduce e cerca l'id.
- **Nome:** il nome che si mostra a chi gioca (R08a (2)).
- **Testo:** la frase che si mostra a chi gioca prima della partita e al tavolo (R08a (2)). Dice che cosa cambia, senza nominare regole.
- **Primitiva:** una delle sei di R08a: Vista, Pesca, Recupero, Bersagli, Protezione, Mazzo.
- **Parametri:** in `codice`, `nome: valore` separati da `;`; un valore con più posti li separa con `,`.

Un **posto** è `giocatore` (chi gioca la carriera), `computer` (tutti i computer della partita) oppure l'identificativo di un
avversario nel cast (`tools/carriere/cast.json`), per esempio `sergio`.

## M2 — Parametri

| Primitiva | Parametri | Limiti |
|---|---|---|
| Vista | `chi`: il posto che vede o non vede; `di`: il posto guardato, diverso da `chi`; `cosa`: `mano` (`chi` vede la mano di `di`) o `tavolo` (`chi` non vede risorse e oggetti di `di`) | un posto per parametro |
| Pesca | `chi`: un posto; `volte`: N, quante pescate al più dopo ogni mossa | N da 2 a 3 |
| Recupero | `chi`: un posto; `ogni`: K, ogni quanti turni | K da 2 a 5 |
| Bersagli | `chi`: uno o più computer (avversari per nome, o `computer`); `verso`: uno o più posti fra cui scelgono | solo in tutti contro tutti; `chi` non è mai `giocatore` |
| Protezione | `chi`: il posto i cui oggetti sono protetti | un posto |
| Mazzo | `chi`: uno o più posti; `liste`: gli id delle liste di M4, una per ogni starter che può sedere in `chi` | N da 6 a 19, carte regolari dello starter con al più le sue copie (R08a, 2.7) |

Ogni avversario nominato deve sedere al tavolo come avversario della partita su ogni percorso che ci arriva; `giocatore` e `computer`
ci sono sempre. Per Bersagli basta che su ogni percorso siedano almeno un posto di `chi` e uno di `verso` (0.3, DC45 (2)): un avversario
nominato che su quel percorso non siede come avversario, perché prende le parti del giocatore o non c'è, non conta. Il **punto** a cui un modificatore deroga, per R08a (6), è la sua primitiva per il posto `chi` (per Vista, per la coppia
`chi` e `di`); `computer` comprende ogni avversario. Due modificatori della stessa partita sullo stesso punto rendono la carriera non
valida. Per Mazzo, su ogni percorso, ogni starter che può sedere in `chi` (il personaggio che prende le parti del giocatore, ogni
avversario possibile con `computer`, l'avversario nominato) ha la sua lista; se ne manca una la carriera non è valida (R08a).

## M3 — Modificatori

I sei della campagna principale (`docs/design/carriere/principale-dialoghi.md`), letture decise in DC5: S1 con la lettura (a), Recupero
ogni 3 turni con l'ultima carta regolare scartata.

I quattro del tutorial (CA-1m, [DC40](../ca-plan.md#decisioni), [DC41](../ca-plan.md#decisioni), [DC43](../ca-plan.md#decisioni);
CA-1m2, [DC46](../ca-plan.md#decisioni)), con nomi e testi provvisori come quelli di CA-0e: il mazzo dell'avversario indebolito nelle tre
partite, quello del giocatore corto nella partita 2 per la last resort, e nella FFA i due computer che si colpiscono fra loro. Le liste
della partita 2 sono quelle misurate da CA-1m, che passano le soglie di DC43 (1); quella della partita 1 è la V5 misurata da CA-1m e
confermata da CA-1m2, dentro le soglie col tetto dei pareggi dell'ingenuo al 12% ([DC44](../ca-plan.md#decisioni) (2),
[rapporto](../reports/ca/ca-1m2.md)). Il colpo annunciato per avversario di [DC45](../ca-plan.md#decisioni) (1) non entra: con
SPEDIAMOTI DUNQUE IN O-AHIO la partita 1 supera anche il tetto del 13% di DC46 (3) sui semi di conferma, e nella partita 2 Alla Goccia
porta i pareggi dell'ingenuo sopra il 5%. La FFA (partita 3) è un'**eccezione dichiarata** (DC45 (5), DC46 (1)): liste ffa-a e
`Bersagli` fra i computer, accettate coi numeri misurati da CA-1m2 (guidato 0,900 da Mara e 0,717 da Spazienzio, ingenuo 0,797 e
0,658), sotto le soglie di DC43 (1), che qui non si applicano. Il pacchetto del tutorial le nominerà con CA-1b.

| Id | Nome | Testo | Primitiva | Parametri |
|---|---|---|---|---|
| `ce-l-hanno-tutti-con-te` | Ce l'hanno tutti con te | Sergio e Duccio se la prendono solo con te, quando la carta lo permette. | Bersagli | `chi: sergio, duccio; verso: giocatore` |
| `il-cane-difende-le-sue-cose` | Il cane difende le sue cose | Gli oggetti di Piera non si toccano: le tue carte non possono bersagliarli, rubarli, scambiarli o distruggerli. | Protezione | `chi: piera` |
| `la-cantina-e-buia` | La cantina è buia | Al buio non vedi le risorse e gli oggetti di Piera: solo i tuoi e le carte mostrate. | Vista | `chi: giocatore; di: piera; cosa: tavolo` |
| `ha-letto-i-tuoi-messaggi` | Ha letto i tuoi messaggi | Sergio vede le carte che hai in mano. | Vista | `chi: sergio; di: giocatore; cosa: mano` |
| `ha-comprato-il-mazzo` | Ha comprato il mazzo | Dopo ogni mossa Sergio pesca fino a due carte invece di una. | Pesca | `chi: sergio; volte: 2` |
| `societa-apri-e-chiudi` | Società apri e chiudi | Ogni 3 turni l'ultima carta che Sergio ha scartato gli torna in mano, e la vedi. | Recupero | `chi: sergio; ogni: 3` |
| `il-kebab-prima-di-tutto` | Il kebab prima di tutto | Spazienzio ha la testa al kebab: gioca con un mazzo corto, senza le sue carte migliori. | Mazzo | `chi: spazienzio; liste: kebab-spazienzio` |
| `grappino-s-e-mangiato-mezzo-mazzo` | Grappino s'è mangiato mezzo mazzo | Grappino ha masticato le carte: tu e Piera giocate con mezzo mazzo, e l'ultima risorsa arriva presto. | Mazzo | `chi: giocatore, piera; liste: grappino-spazienzio, grappino-piera` |
| `sono-tutti-cotti` | Sono tutti cotti | A fine serata gli altri due sono cotti: giocano con un mazzo corto. | Mazzo | `chi: computer; liste: cotti-piera, cotti-spazienzio, cotti-mara` |
| `se-le-danno-fra-loro` | Se le danno fra loro | Gli altri due ce l'hanno fra loro: si colpiscono a vicenda, quando la carta lo permette. | Bersagli | `chi: computer; verso: computer` |

## M4 — Liste di Mazzo

Una riga per lista: l'id (nome ridotto), lo starter del set (`server/src/main/resources/sets/base.json`), N e le carte, in `codice`, come
`carta: copie` separate da `,`. Le carte sono carte regolari (azioni e oggetti, R02) dello starter, ciascuna al più con le copie che lo
starter ne ha; N è la somma delle copie. Basic, bound e last resort restano quelle dello starter e non si elencano.

| Lista | Starter | N | Carte |
|---|---|---|---|
| `kebab-spazienzio` | `starter-spazienzio` | 12 | `bruiser.Glare: 2, base.bruiser.TiFaccioSpazio: 1, bruiser.YouStop: 2, base.com.TartarugaSulMarciapiede: 2, base.com.DentiStretti: 1, bruiser.MadeOfStone: 2, com.items.CocktailOnTheGround: 2` |
| `grappino-spazienzio` | `starter-spazienzio` | 8 | `bruiser.SuperImpact: 2, bruiser.SeagullFly: 2, bruiser.YouStop: 2, bruiser.Glare: 1, base.com.DentiStretti: 1` |
| `grappino-piera` | `starter-pino` | 12 | `base.pino.IlBanconeRegge: 2, base.pino.OffroIo: 2, base.com.FasciaturaColFazzolettaccio: 1, base.pino.PrimaIlBrindisi: 1, base.com.DueDitaInGola: 1, com.Grab: 1, base.com.Spintone: 2, com.items.RottenBeer: 2` |
| `cotti-piera` | `starter-pino` | 16 | `base.pino.IlBanconeRegge: 2, base.pino.OffroIo: 2, base.com.FasciaturaColFazzolettaccio: 1, base.pino.PrimaIlBrindisi: 1, base.com.DueDitaInGola: 1, com.Grab: 1, base.com.Spintone: 2, base.pino.GoingBerserk: 2, base.pino.RuttoADistanzaSociale: 1, com.items.RottenBeer: 2, base.items.AmaroNelBicchiereDiPlastica: 1` |
| `cotti-spazienzio` | `starter-spazienzio` | 16 | `bruiser.SuperImpact: 1, bruiser.SeagullFly: 2, bruiser.Glare: 2, base.bruiser.TiFaccioSpazio: 1, bruiser.YouStop: 2, base.com.TartarugaSulMarciapiede: 2, base.com.DentiStretti: 1, bruiser.MadeOfStone: 2, com.items.CocktailOnTheGround: 2, base.items.PosacenereDiVetro: 1` |
| `cotti-mara` | `starter-mara` | 16 | `base.mara.SorpassoInCurva: 2, base.mara.TraDueParaurti: 2, base.mara.Slalom: 2, base.com.TartarugaSulMarciapiede: 1, base.items.EspressoDelDistributore: 2, base.items.PaninoDelKebab: 2, base.items.GiubbottoDiFintaPelle: 1, base.mara.TiStringoLaCurva: 1, base.items.GhiaccioNelTovagliolo: 1, base.com.Spintone: 1, base.com.SputoDaPosacenere: 1` |

## Versioni

La versione del catalogo cambia con ogni riga aggiunta, tolta o cambiata e con ogni cambio di M1 e M2; si aggiorna prima questo
documento, con la motivazione, poi lo strumento e i pacchetti nella stessa modifica. Un modificatore cambiato cambia l'impronta dei
modificatori nei pacchetti delle carriere che lo usano, e la loro versione si alza ([F13](formato.md#f13--versioni)). Una primitiva
nuova non entra qui: chiede una revisione del regolamento.

## Revisioni

- **0.4 — 5 dicembre 2026, CA-1m2:** in M3 la riga `se-le-danno-fra-loro` (Bersagli, `chi: computer; verso: computer`, nome e testo
  provvisori) per la FFA del tutorial; in M4 le liste `cotti-piera`, `cotti-spazienzio` e `cotti-mara` diventano le liste ffa-a di CA-1m
  (N 16 ciascuna); M3 dice che la FFA è un'eccezione dichiarata e che il colpo annunciato non entra. Decisione del proprietario DC46 del
  [piano delle carriere](../ca-plan.md#decisioni) («Come raccomandi»): FFA coi computer che si colpiscono fra loro, liste ffa-a,
  eccezione accettata coi numeri misurati, senza soglie su misura; partita 1 con SPEDIAMOTI DUNQUE IN O-AHIO solo se sui semi 2001–4000
  i pareggi dell'ingenuo restano entro il 13%. Motivazione: due giri di misura non hanno portato la FFA alle soglie di DC43 (1), e la
  configurazione migliore è questa; la prova del proprietario sul telefono (CA-1d) dirà se basta. La V5S sui semi 2001–4000 ha i
  pareggi dell'ingenuo all'11,7% con limite alto 13,2%: resta la V5. Nessun pacchetto cambia: il tutorial nominerà questi modificatori
  con CA-1b.

- **0.3 — 5 dicembre 2026, CA-1m2:** in M4 la lista `kebab-spazienzio` della partita 1 del tutorial diventa la V5 di CA-1m (N 12, senza
  carte di danno: esce anche il GARGANTUESCO), confermata da CA-1m2 su semi nuovi; M3 lo dice. Decisione del proprietario DC44 (2) del
  [piano delle carriere](../ca-plan.md#decisioni) («va bene come raccomandi»: partita 1 con la lista V5, tetto dei pareggi dell'ingenuo
  al 12% per la sola partita 1). Motivazione: con la lista della proposta il giocatore ingenuo vinceva il 59% e il guidato non arrivava
  al 95%; con V5 entrambi passano. Le liste della FFA non cambiano: con `Bersagli` sui computer restano sotto soglia (STOP 4), e la riga
  `Bersagli` della FFA entra con le liste che la passeranno. Nessun pacchetto cambia: nessuna carriera usa ancora questi modificatori.
  In M2, per Bersagli, un avversario nominato può non sedere al tavolo su qualche percorso, se su ogni percorso siedono almeno un posto di
  `chi` e uno di `verso`; lo strumento lo controlla così. Decisione DC45 (2) («Come raccomandi»: in FFA `verso` per computer, chi è stato
  lasciato in scena 3 ce l'ha col giocatore, Piera con l'altro computer). Motivazione: nella FFA del tutorial il computer lasciato
  dipende dal percorso, e la regola di prima obbligava a nominare chi su quel percorso prende le parti del giocatore. Il colpo annunciato
  per avversario di DC45 (1) e la FFA con `verso` per computer sono stati misurati e non passano (rapporto di CA-1m2): nessuna lista
  cambia per DC45.

- **0.2 — 5 dicembre 2026, CA-1m:** col regolamento 2.7, la sesta primitiva Mazzo (R08a): M1 e M2 dicono sei primitive, M2 i parametri
  di Mazzo (`chi`, `liste`) e i limiti di N (da 6 a 19), una lista per ogni starter che può sedere in `chi`; M4, nuova, le liste; in M3
  i tre modificatori del tutorial, «il kebab prima di tutto», «grappino s'è mangiato mezzo mazzo» e «sono tutti cotti», con nomi e testi
  provvisori; le liste della partita 2 misurate da CA-1m, quelle delle partite 1 e 3 della proposta, sotto soglia (STOP 4). Decisioni del proprietario DC40, DC41 e DC43 (5) del [piano delle carriere](../ca-plan.md#decisioni)
  (righe Mazzo e loro controllo nello strumento in CA-1m). Motivazione: le partite del tutorial si costruiscono col mazzo dell'avversario
  composto, e la partita 2 insegna la last resort col mazzo corto. Nessun pacchetto cambia: nessuna carriera usa ancora questi
  modificatori (il tutorial con CA-1b).

- **0.1 — 26 novembre 2026, CA-0e:** prima versione, col regolamento 2.3 (R08a). I sei modificatori della campagna principale:
  «ce l'hanno tutti con te» (III3b), «il cane difende le sue cose» e «la cantina è buia» (S1, lettura (a)), «ha letto i tuoi
  messaggi», «ha comprato il mazzo» e «società apri e chiudi» (S2, Recupero ogni 3 turni). Limiti dei parametri (Pesca da 2 a 3,
  Recupero da 2 a 5) e testi per chi gioca scelti dall'esecutore, da rivedere col proprietario. Decisione del proprietario DC5 del
  [piano CA-0](../ca-plan.md#decisioni) («Come raccomandi tu»). Motivazione: le storie nominano i modificatori, il regolamento ne dà il
  sistema; il catalogo li rende concreti e controllabili. Nessuna partita cambia finché non esistono le partite di carriera (CA-0f).
