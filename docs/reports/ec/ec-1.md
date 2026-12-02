# EC-1p — Proposta tecnica di EC-1

**Esito: proposta scritta il 2 dicembre 2026 e decisa lo stesso giorno ([decisione](#decisione-del-proprietario), E12).** Soli documenti, codice letto dopo F2 (`095f06c`). Schema e chiavi:
[schema.sql](ec-1/schema.sql), bozza. Domande al §10.

## In breve

Un package nuovo, `com.gsc.bm.economy`, **legge** gli esiti già durevoli (LOG003/LOG004, CAR002/CAR003) e scrive un registro append-only nello
stesso SQLite. Non tocca `GameSessionServiceImpl` né `MatchArchiveService`: ciò che è concluso e non liquidato si liquida, anche dopo un arresto.

## 1. Diagnosi

- **Esito durevole:** `GameSessionServiceImpl:391` (mossa) e `:304` (forfait) → `MatchArchiveService.record` (`:112`) e `persist` (`:164`) →
  `MatchEventRepository.commit`: OUTCOME e marca LOG004 nella stessa transazione (`:98`). Gli errori si ritentano (`:188`).
- **Riavvio:** `finalizeInterruptedMatches` (`:57`) salva gli esiti del journal, poi chiude in draw con `outcomeReason` «riavvio server»
  (`MatchEventRepository:129`): è il segno che lo distingue da un pareggio di gioco.
- **Giocatore:** `J_HUMANS`, uguale al principal (`DestinationPolicy:52`, `:63`, `:71`). **Modo:** `T_MODE`. **Livello:** `configuration.computers`
  di INITIAL (`MatchArchiveService:106`, `:125`), `null` in bozza. **Forfait, vincitore:** `MatchSnapshot:40`, `:45`. **Fine:** `recordedAt`
  dell'OUTCOME (`MatchArchiveService:130`), che un recupero non cambia.
- **Turni del giocatore:** non salvati ma ricavabili: un suo `MOVE_ACCEPTED` seguito da `ROUND_COMMITTED` (`Game:298`), anche se la mossa è poi
  annullata da una carta. Un turno ripristinato (`GameSessionServiceImpl:377`) non è archiviato.
- **Mancano:** la funzione dei turni, il registro, il contesto di carriera. I tipi di F3 oggi **non sarebbero archiviati**
  (`GameSessionServiceImpl:358`, `GameLoggingServiceImpl:39`, `:50`). Un OUTCOME mai arrivato a SQLite né al journal diventa draw: niente premio.

## 2. Schema

`ECO001_OPERATIONS` (un'operazione, **unica per account e origine**, con giorno e settimana di Roma), `ECO002_MOVEMENTS` (le sue righe),
`ECO003_NODE_OFFERS` (le 3 carte), `ECO004_SETTLED_MATCHES` (partite già guardate e motivo), `ECO005_SWITCHES` (accensione). Chiavi nel file SQL.

Tutte append-only per trigger: niente UPDATE o DELETE, niente righe su un'operazione chiusa, nessun saldo sotto zero. Saldi, scale, tetto del
mercato (somma settimanale dei denti delle `vendita`), contatore del jolly e diritti sono somme o chiavi. Denti guadagnati e comprati sono
due valute. Aperture, jolly spesi, acquisti e vendite sono già rappresentati; li usa EC-2.

## 3. Accredito e recupero

- **Quando:** all'avvio dopo l'archivio (`@DependsOn`), ogni secondo come `retryPending`, e prima di rispondere a una vista dell'economia.
- **Transazione:** una per partita, IMMEDIATE (`ApplicationDatabase:44`), con operazioni, movimenti, missioni e riga ECO004; **dopo** e separata da
  quella dell'esito. Un errore dell'economia non blocca archivio né avvio: un log per partita, poi si ritenta. Account inesistente: senza premio.
- **Doppioni e partite insieme:** servizio sincronizzato e chiave unica; si liquida in ordine di fine.
- **Arresto** fra esito e accredito: la partita manca da ECO004 e si liquida all'avvio. Stesso file, quindi stesso backup di DE-1.
- **Accensione (E11.4):** la migrazione di EC-1b segna le partite concluse; una recuperata dal journal ma finita prima si scarta per
  `recordedAt`. Dei fatti di carriera precedenti si accreditano solo quelli una tantum, non scala, ripetizioni o missioni.
- **Carriera:** si liquida quando LOG004 è chiuso **e** CAR002 ha esito e validità. Un fatto sconosciuto resta in attesa.

## 4. Premi

Modi (E11.3): `quick1vCom`, `open1vCom`, `career1vCom`, `careerFfa`. «Prova» e bozza (`@Profile("!bozza")`): nulla. Partita valida: 3 turni del
giocatore e tutti i computer a NORMALE, DIFFICILE o MAESTRO.

| Esito | Scala | Missioni |
|---|---|---|
| vittoria valida | 300/200/100, 50 fino alla decima | giornaliera e settimanale |
| sconfitta, pareggio di gioco, forfait validi | 25, primi dieci | giornaliera (domanda 1) |
| non valida; draw da riavvio | nulla | nulla |

- **Nodo ripetuto:** 10 tappi per nodo completato. Ogni accredito di vittoria è al più 950 meno quanto le vittorie hanno già dato nel giorno.
- **Giornaliera:** una per giorno, dal più recente fra accensione e dotazione dell'account; aperte le non riscosse degli ultimi 3 giorni, si
  chiude la più vecchia (equivale a 3 accumulate). **Settimanale:** alla settima vittoria valida. **Tappe:** [consegne](../../economia/consegne.md), una volta per account.
- **Set completo (E11.5):** controllato dopo ogni copia sulle 124 identità vive.
- **Carte del nodo:** 3 identità distinte della rarità, senza personaggi, dall'intero set come nella misura; scritte prima di mostrarle, quindi
  riaprire non le cambia. La scelta non scade; ripetuta uguale non fa nulla, diversa è un conflitto.
- **Calendario:** Europe/Rome (DC12), funzione di F5. **Rarità:** `C_RARITY` di `cards.sqlite`, senza toccare `com/gsc/bm/sim`. **Importi:** una classe,
  confrontata in un test con `parametri-modello-1.0.json`.

## 5. Dotazioni

Gli account nascono da `AuthServiceImpl:66`, `DevelopmentAccounts:43`, dallo strumento di DE-1b e da inserimenti diretti: nessuna di queste strade
cambia. `ensure(account)` assegna `starter:starter-spazienzio` e `starter:starter-mara` **all'avvio per tutti e prima di ogni operazione, vista o
controllo**; la chiave garantisce l'una volta, e gli account esistenti sono lo stesso caso. Composizioni da `LiveSet`. Le copie si sommano: la
terza «Tecnica del Carapace Mentale» è già eccedente, come nel simulatore. Avanzati: dal fatto di
sblocco, con la stessa chiave `starter:<starter>`: uno starter si dà **una volta sola per account**, qualunque origine arrivi prima (il tutorial
sblocca di nuovo Spazienzio e Mara). Sergio e Duccio: rappresentati; i loro mazzi sono una risorsa di test fuori dal jar e li porta EC-2, senza una seconda copia del personaggio.

## 6. Limite alle carte possedute (EC-1d)

- **Dove:** una classe nuova dopo `validateDeck` (`UserAccountServiceImpl:70`), dopo il controllo di `craftOpenPlayer`
  (`PlayerFactoryServiceImpl:193`) e sul mazzo salvato dell'alleato di F3. **`DeckRules` non cambia**: serve a starter, bozza e strumenti.
- **Spento:** `app.collection.limit-decks`, falso per default; EC-2 lo accende nel profilo `online`. `local`, `test` e `bozza` restano liberi.
- **Mazzi salvati (E11.4):** si vedono con `missing` (sola lettura) e giocarli dà il motivo. **Alleato:** lo starter è prestato (D14); il mazzo
  salvato segue R02, quindi il possesso.

**Contraddizioni:** R08 («senza economia o proprietà individuale») è falso già da EC-1b, non da EC-1d come dice il piano (domanda 2); R06 nega i premi
due volte; R02 non conosce il possesso, ma «non si salva e non si usa» regge coi mazzi conservati.

**Testi, bozza non applicata.** Regolamento 2.6 e Set Base 1.0.7 in EC-1b, 2.7 e 1.0.8 in EC-1d; numeri da confermare all'avvio (2.5 è di F3).

- **R06 (2.6):** «I premi sono in R06a. Nessun aggiornamento Elo.»; al riavvio «Nessun premio, nessun effetto su scale e missioni di R06a e nessun
  aggiornamento Elo.»
- **R06a — Premi (2.6):** «Danno premi le partite quick e open contro computer e quelle di carriera, salvo le carriere di prova. La partita è valida
  se il computer gioca a livello Normale o superiore e il giocatore ha presentato una mossa in almeno 3 turni risolti. Ogni giorno le vittorie valide
  danno 300, 200 e 100 tappi, poi 50 dalla quarta alla decima; le prime dieci sconfitte valide 25 ciascuna. Pareggio e forfait contano come
  sconfitta; il pareggio da riavvio non conta. Rivincere un nodo già premiato aggiunge 10 tappi; vittorie e ripetizioni non superano 950 tappi al
  giorno. Ogni giorno porta una missione da 300 tappi, completata da una partita valida; al più tre aperte. Sette vittorie valide nella settimana
  danno una volta una busta ordinaria e 10 denti. Giorno e settimana cominciano a mezzanotte e il lunedì, ora di Roma; conta la fine della
  partita. Tappe, carte dei nodi e set completo si riscuotono una volta per account.»
- **R08 (2.6):** «La collezione espone l'intero catalogo a tutti; copie, valute e diritti di un account li vede solo lui e non limitano i mazzi.»
  **(2.7):** «… e limitano i suoi mazzi (R02).»
- **R02 (2.7):** «**Carte possedute.** Un mazzo personalizzato usa solo carte possedute: personaggio, basic, bound, last resort e, di ogni regolare,
  tante copie quante ne contiene. Un mazzo salvato che non lo rispetta resta visibile ma non si usa. Gli starter della quick, dei computer e
  dell'alleato di carriera sono prestati. Strumenti, prove e bozza usano l'intero catalogo.»

## 7. API e client (EC-1c)

SEND `/app/economy/…`, risposte su `/user/queue/economy/…`; account dal principal, destinazioni esatte in `DestinationPolicy`:

- `summary` → saldi, jolly e progresso, buste, scala di oggi, missioni, offerte, titoli, tetto del mercato; `collection` → copie;
- `movements` `{before?}` → 50 movimenti col motivo; `choose` `{offer, card}` → `summary` o `{errore:{codice, motivo}}`.

`account/data` non cambia e non ci sono notifiche: il client chiede `summary` all'ingresso, a fine partita e dopo una scelta. **Hub:** saldi, missioni,
buste «da aprire», «Scegli la carta». **Collezione:** copie possedute. **Profilo:** movimenti.

## 8. Blocchi

Tutti: righe Sempre; server: `Test`, `TestServerContext`, manifest. Protetti motore, bot, carte, starter, archivio.

| | Perimetro | Attesi da autorizzare | Prove · mutazioni |
|---|---|---|---|
| **EC-1a** | migrazione, `ApplicationDatabase`, `economy/**`, repository | migrazioni +1: `ApplicationSchemaTest`, `SetBaseDecksMigrationTest` (2), `MatchArchiveRecoveryTest`, `MatchArchiveTest`, `CareerMigrationTest`, prove di F3/F5 | dati identici, trigger, ogni strada, `ensure` doppio, riavvio, bozza · chiave, riconciliazione, somma, profilo |
| **EC-1b** | migrazione, `economy/**`, `CardsGuiRecord`, regolamento 2.6 con set, copie, PDF, riga nel modello | migrazioni +1, versioni | esiti × modi × livelli × turni, 950, ora legale, arretrati, arresto, journal, fatti vecchi, starter già dotato, offerta, 123/124 · 3 turni, livello, draw, 950, lunedì, più vecchia, istante, riavvio |
| **EC-1c** | `api/ws`, `DestinationPolicy`, `docs/api.md`, client | nessuno | area client col jar: `VerifyPublic`, `VerifyDecks`, `VerifyLifecycle`, `VerifyModes`; `VerifyCareers` se tocca la carriera · identità, doppia scelta, destinazioni |
| **EC-1d** | classe del limite, i due servizi, alleato, regolamento 2.7, client | versioni | spento e acceso, mazzi vecchi, alleato, quick, bozza · copie, personaggio, proprietà |

EC-1b e 1d seguono anche «Regolamento e set». **Ordine:** SB-33 → F3 → F5 → EC-1a → EC-1b. EC-1a e 1b affiancano F4 e G4–G7 col turno delle
verifiche, mai F3, F5 o DE-1b; EC-1c dopo F4, fra due fasi G, non con F6 o DE-1c; EC-1d con EC-2.

**Riga per le aree (EC-1a), «Partita viva»:** «`com/gsc/bm/economy/**` o migrazioni `ECO` → `Test`, `TestServerContext`, manifest,
`-Dtest=Economy*Test`; prosegui se verdi e nessun movimento già scritto cambia».

## 9. Che cosa serve da F3 e F5

**F3:** tipi archiviati nei tre punti del §1, con LOG004 e livelli in INITIAL; riga CAR002 prima del primo evento; `T_ENDED_AT`, `T_OUTCOME`
(vittoria, sconfitta, pareggio, forfait, riavvio), `N_PLAYER_TURNS`, `N_VALID` e motivo scritti una volta e recuperati dopo un arresto; conteggio dei
turni come funzione pura sugli eventi; **se la carriera dà premi, sulla riga** (la «prova» no); carriera, nodo, giro e tentativo stabili.

**F5:** CAR003 append-only con chiave definitiva per account, tipo, carriera, nodo, gameId, istante, giorno, settimana; prima vittoria solo valida, con
rarità e set, una per catena; **un fatto per nodo rivinto** (`…:ripetizione:<gameId>`, uno per catena: oggi non è fra i fatti di F5); id
delle cinque tappe, per account, e definizione di 100%; sblocchi con l'id dello starter; Sergio e Duccio trovati; nessun fatto di premio dalle
carriere escluse; achievement dell'interfaccia distinti; fatto e progresso nella stessa transazione; funzione del calendario condivisa.

**Vincoli per F5, dalla regia Economia** (2 dicembre 2026, alle domande della regia carriere; da confermare dal proprietario all'avvio di F5):

- **Catena:** prima vittoria o ripetizione solo se ogni duello è valido; `gameId` e istante del fatto sono quelli dell'ultimo duello vinto. Un
  duello non valido non dà il fatto, ma i duelli validi contano uno per uno nella scala.
- **Tappe e sblocchi:** li produce la storia, una volta per account, senza guardare la validità della partita: l'unicità basta contro il farming.
  Il fatto PvP nasce dallo sblocco `pvp`. Il primo finale è solo della principale: un finale di tutorial o «prova» non lo consuma.
- **100%:** lo decide la storia (CA-3) e lo dichiara la carriera; F5 prepara l'id. Una volta dato non si revoca né si rinnova.
- **Sergio e Duccio trovati:** richiesta ritirata. Si trovano nelle buste: il fatto è un movimento di EC-2, che CA-5 legge.
- **Calendario:** funzione pura da istante a giorno e lunedì di Roma, in un package neutro fra `career` e `economy`; si applica alla fine della partita.

## 10. Domande

1. **Missione giornaliera:** il modello non dice che cosa chiede. **Raccomando:** una partita valida, vinta o persa, per ogni missione aperta: è
   l'ipotesi misurata in EC-0.
2. **Regolamento:** R06a coi numeri e R08 in EC-1b (2.6), R02 e R08 in EC-1d (2.7)? **Raccomando:** sì; il modello resta la fonte di progetto.

## Decisione del proprietario

2 dicembre 2026, «Sì, approvo» alle raccomandazioni della regia ([E12](../../ec-plan.md#decisioni)). Prevale sul resto del rapporto:

- **Domanda 1:** sì; una partita chiude **una sola** missione, la più vecchia.
- **Domanda 2, corretta:** R06a **senza importi**: dice quando un premio spetta e come si contano giorni e limiti, e rinvia al
  [modello](../../economia/modello.md) per le cifre. Il testo del §6 si riscrive così in EC-1b. R06 e R08 in EC-1b, R02 e R08 in EC-1d: sì.
- **Fatti di carriera precedenti:** solo gli una tantum, come al §3. Le «Scelte prese» restano.
- **Nota della regia:** il registro non ammette cancellazioni; come si elimina un account si decide prima della registrazione aperta.

## Scelte prese

Registro separato dall'archivio; nessuna strada di creazione toccata; buste gratuite col set scelto all'apertura; offerte dall'intero set
(basic, legate e ultima risorsa comprese); arretrati dall'accensione per gli account esistenti; fatti vecchi solo una tantum; limite acceso solo in `online`.

## Rischi e non verificato

- `REPLACE` aggira i trigger: vietato nei repository, con una prova. Una carta che lascia il set resta nel registro e va esclusa dalle viste.
- Tre turni e abbandono rendono al più 250 tappi al giorno, più le missioni con la domanda 1.
- Non verificati: contratti di F3 e F5, strumento di DE-1b, tempi della liquidazione. Lo schema è provato solo in memoria con SQLite 3.45 di
  Python su V001–V005 (chiave, trigger, saldi), non col driver del server (3.32). Nessun Maven, jar o porta.

Verifiche dei documenti: esiti nella chiusura.
