# CA-0f, F5 — Fatti e diritti: proposta

Proposta del 4 dicembre 2026 per la fase F5 di [CA-0f](ca-0f.md#1-fasi) (passo con proposta). **Esito: proposta pronta, STOP in attesa
della decisione.** Avvio confermato dal proprietario con i vincoli del §9 di [EC-1](../ec/ec-1.md#9-che-cosa-serve-da-f3-e-f5): [DC27](../../ca-plan.md#decisioni).
Solo documenti; nessun codice, migrazione, formato o storia cambiato. Codice letto a `512ca9ae`.

**In breve.** Una tabella `CAR003_FACTS` (V007) append-only, unica per account e chiave. Sei tipi di fatto. I fatti nascono dove già si muove
il giro: nella transazione che chiude la partita (`CareerMatches.settle`) e in quella, nuova, che salva un'azione (`CareerService.write`).
Il calendario è una funzione pura in `com.gsc.bm.calendar`. Il formato 0.3 aggiunge `[Carta: …]` e `[Tappa: …]`; le storie non cambiano.

## 1. Schema (V007)

```sql
CREATE TABLE CAR003_FACTS (
    N_ID INTEGER PRIMARY KEY AUTOINCREMENT,
    C_USERNAME TEXT NOT NULL REFERENCES USR001_CREDENTIALS(C_USERNAME),
    C_KEY TEXT NOT NULL,                       -- la chiave del fatto, sotto
    T_KIND TEXT NOT NULL CHECK (C_KEY LIKE T_KIND || ':%'),
    C_CAREER TEXT NOT NULL, N_VERSION INTEGER NOT NULL,  -- la carriera (e versione) che l'ha dato
    C_NODE TEXT,                               -- vittoria, ripetizione; il nodo del passo per gli altri, se c'è
    C_GAME_ID TEXT REFERENCES CAR002_MATCHES(C_GAME_ID),  -- la partita che l'ha prodotto; NULL per un'azione
    T_AT TEXT NOT NULL, T_DAY TEXT NOT NULL, T_WEEK TEXT NOT NULL,  -- istante; giorno e lunedì di Roma (ISO)
    J_DATA TEXT NOT NULL DEFAULT '{}',
    UNIQUE (C_USERNAME, C_KEY)
);;
-- trigger CAR003_APPEND_ONLY: BEFORE UPDATE e BEFORE DELETE → RAISE(ABORT, 'career facts are append-only')
```

Scrittura con `INSERT … ON CONFLICT (C_USERNAME, C_KEY) DO NOTHING`: zero righe vuol dire «già c'era». `T_KIND` è un enum Java senza elenco nel
`CHECK`, come `ECO001`; il `CHECK` lega il tipo al prefisso della chiave. Indice `(C_USERNAME, T_KIND, T_DAY)` per EC-1.

## 2. Tipi di fatto e chiavi

| Tipo | Chiave (per account) | Quando | `J_DATA` |
|---|---|---|---|
| `vittoria` | `vittoria:<carriera>:<nodo>` | prima vittoria **valida** del nodo, anche in un giro successivo | `{rarita?, set, partite}` |
| `ripetizione` | `ripetizione:<gameId>` | vittoria valida di un nodo che ha già `vittoria:` | `{partite}` |
| `tappa` | `tappa:<id>` | passo `[Tappa: id]`; `tappa:pvp` dallo sblocco `pvp` | `{}` |
| `sblocco` | `sblocco:<id>` | evento `sblocco` del motore | `{starter}` per `starter-<personaggio>` |
| `achievement` | `achievement:<carriera>:<id>` | evento `achievement` di un passo o di `[Quando: …]` | `{}` |
| `interfaccia` | `interfaccia:<id>` | azione `achievement` del client (oggi `al-suo-posto`) | `{}`; mai premiato |

- **Rarità e set.** `rarita` è il codice delle carte del set (`COMMON`, `UNCOMMON`, `RARE`, come `ECO003`), tradotto da `[Carta: …]` della
  partita del nodo; assente se il nodo non ha la carta (domanda 4). `set` è `base`, l'unico set vivo; con un secondo set lo dirà la carriera.
- **Sblocchi.** Per account, non per carriera: `starter-piera` preso nel tutorial e poi nella principale è un fatto solo. `starter` è lo
  starter del set dal legame del cast (F0): `sblocco:starter-piera` → `{starter: "starter-pino"}`. Lo sblocco `pvp` scrive anche `tappa:pvp`
  nella stessa transazione (DC27 (3)).
- **Tappe.** Cinque id, chiusi nel formato: `tutorial`, `pvp`, `primo-finale`, `superboss`, `cento-per-cento`. `cento-per-cento` è solo
  riservato: come lo dà la storia lo decide CA-3 (DC27 (5)). Una volta scritte non si revocano né si rinnovano.
- **Validità.** Solo `vittoria` e `ripetizione` la guardano; tappe, sblocchi e achievement no (DC27 (2)): li dà la storia e la chiave basta.
- **Carriere escluse.** La «prova» (`N_REWARDS = 0`) non scrive fatti (domanda 2).

## 3. Quando si scrive: nella transazione del giro

- **Fine della partita** (`settle`, già una transazione IMMEDIATE con chiusura della riga e `vinci`/`perdi`): dopo `advance`, se la carriera dà
  premi: (a) se la mossa ha **completato il nodo** (partita vinta; catena con l'ultimo duello vinto, cioè `catena` torna nulla), si giudica
  la validità e si scrive `vittoria:` se manca, altrimenti `ripetizione:<gameId>`; (b) per ogni evento della mossa (`sblocco`, `tappa`,
  `achievement`), il suo fatto. `C_GAME_ID` è la partita, `T_AT` è `T_ENDED_AT` della riga (l'`OUTCOME`). Un `riavvio` non muove il giro e
  non dà fatti; un `advance` rifiutato nemmeno.
- **Azione** (`act`, `open` con la ripresa): oggi `progress.replace` da solo; diventa una transazione con i fatti degli eventi della mossa,
  `C_GAME_ID` nullo, `T_AT` l'istante del salvataggio. L'azione `achievement` dell'interfaccia scrive `interfaccia:`.
- **Doppioni.** Una richiesta doppia o vecchia muore sulla revisione prima dei fatti; un giro nuovo, un ritento o un incontro ripetuto
  ritrovano la chiave.

**La catena** (DC27 (1)). Il nodo si completa al duello che fa vincere tutti. I duelli di **questo passaggio** sono le ultime N righe vinte di
`CAR002` per account, carriera, giro, nodo e passo, con N i giocatori della catena: una sconfitta chiude il passaggio e i `riavvio` non
contano. Fatto solo se tutte e N sono valide; `gameId` e istante sono dell'ultimo duello. `partite` elenca le N partite. Una catena vinta con
un duello non valido non dà `vittoria:` e il diritto aspetta un passaggio tutto valido.

## 4. Calendario

`com.gsc.bm.calendar.RomeCalendar`, package neutro senza dipendenze: `day(Instant) → LocalDate` e `week(Instant) → LocalDate` (il lunedì),
con `ZoneId.of("Europe/Rome")`. CAR003 la applica a `T_AT`; EC-1 la userà per le sue operazioni. Le prove: mezzanotte di Roma d'inverno
(`23:00Z`) e d'estate (`22:00Z`); i due cambi d'ora del 2026 (29 marzo e 25 ottobre, giorno di 23 e di 25 ore); domenica 23:59:59 e lunedì
00:00 di Roma; una partita iniziata alle 23:50 e finita alle 00:10 appartiene al giorno dopo (si usa `T_ENDED_AT`, non `T_STARTED_AT`).

## 5. Formato 0.3

- **F5, `[Carta: comune|non comune|rara]`** dopo la partita, come `[Sconfitta: …]`; una catena lo scrive dopo la sua riga e vale per il nodo.
  Nel pacchetto: `carta` su `partita` e `catena` (`comune`, `non-comune`, `rara`). È la rarità della carta che il nodo offre alla prima vittoria
  valida; l'offerta è di EC-1.
- **F7, `[Tappa: id]`**, un passo senza condizione. Il motore (TS e Java) lo applica emettendo l'evento `{tipo: "tappa", tappa}` ogni volta che
  lo attraversa, anche saltando le battute, come gli sblocchi; nessuno stato. Il motore resta l'unica fonte degli eventi: il server non rilegge
  i passi.
- **F12, errori nuovi:** rarità sconosciuta; due `[Carta]` sulla stessa partita o una fuori da una partita; id di tappa fuori dall'elenco;
  `[Tappa: pvp]` (viene dallo sblocco); `tutorial` fuori dalla carriera `tutorial` e `primo-finale` fuori da `principale` (DC27 (4)); un nodo
  con due partite (il diritto è per nodo; oggi nessuna storia ne ha). Nessun avviso nuovo: i numeri del controllo sulle storie restano uguali.
- **F2:** «un nodo è una tappa della bacheca» diventa «un punto della bacheca», per non confondere le parole. **F13 e Revisioni:** voce 0.3.

**Chi legge la versione del formato:** lo strumento (`FORMATO` in `formato.ts`), il lettore del server (`CareerPackageReader.FORMATO`,
uguaglianza esatta) e il client (`packages.ts`, che importa `FORMATO` dallo strumento). Il prototipo converte con lo strumento e non ha un
controllo suo. I tre pacchetti si rigenerano col solo `formato: "0.3"`: le versioni delle carriere restano (tutorial 1, prova 1, principale 2),
perché le impronte di storia, cast e modificatori non cambiano. Cambia lo SHA-256 dei file: un giro salvato in una base di sviluppo si ripresenta
una volta come «versione salita» (si riprende dall'inizio del nodo, DC12 q7). Nessuna istanza con carriere giocate esiste.

## 6. Perimetro dell'attuazione

Già nel prompt: `career/**` (fatti, repository, `CareerMatches`, `CareerService`, lettore, motore, `Passo` `tappa` e `carta`),
`com/gsc/bm/calendar/**`, `V007__career_facts.sql`, `ApplicationDatabase.java`, i test di carriera e calendario; `docs/carriere/formato.md`,
`tools/carriere/**` (formato, convertitore, controllo, motore TS, pacchetti, una storia di prova e una traccia per `[Tappa]` e `[Carta]` nei test).
Fuori dal prompt, da approvare (domanda 3): il conteggio delle migrazioni da 6 a 7 in cinque test (`ApplicationSchemaTest`, `MatchArchiveTest`,
`MatchArchiveRecoveryTest`, `SetBaseDecksMigrationTest`, `AccountToolTest` con le versioni inserite 7 e 8), come DC17 (3) e DC24 (1);
`deploy/prove/prova.py` (la migrazione simulata passa a `V008__prova.sql`, lo schema atteso da 6/7 a 7/8); `client-web/src/career/plan.ts`
(`tappa` fra i passi che non si mostrano, una riga). Prototipo: nessun file (ignora gli eventi sconosciuti), solo le sue verifiche.
Non cambiano: `CareerController`, `docs/api.md` (domanda 5), `model/**`, CAR001 e CAR002, V001–V006, le storie.

**Verifiche:** quelle del prompt, più client `Test` e `Build` e, per `prova.py`, `bash -n` e `prova.py` (riga Istanza privata). Ogni tipo ha una
prova che fallisce senza la sua chiave unica. **Mutazioni:** validità ignorata; «tutti validi» → «uno valido» nella catena; ultime N → tutte le
righe del passo; ripetizione senza `vittoria:`; calendario in UTC o dalla domenica; `T_STARTED_AT` al posto di `T_ENDED_AT`; «prova» non esclusa.

## 7. Scelte prese

Chiavi col prefisso del tipo (`vittoria:` invece di `nodo:…:prima-vittoria` del §4 di CA-0f). Rarità col codice del set. `tappa:pvp` scritto
dal server, così le cinque tappe sono tutte `tappa:`. Il client non annuncia le tappe. Achievement della storia per carriera, dell'interfaccia
per account. Ciò che sta in `J_ACCOUNT` prima di V007 (solo basi di sviluppo) non diventa fatto.

## Domande

1. **Storie.** Rarità e tappe nelle storie (tutorial e principale) **in un blocco di contenuti successivo**, non in F5? **Raccomando:** sì. Le
   rarità sono contenuto da decidere con l'autore (consegne di EC-0: «da fissare nei contenuti»), le storie sono del serbatoio fino a CA-1 e
   CA-2, e F5 resta senza versioni di carriera nuove. F5 prova `[Carta]` e `[Tappa]` su una storia dei test.
2. **«Prova».** Nessun fatto dalla «prova», nemmeno gli achievement e quelli dell'interfaccia? **Raccomando:** sì. `CAR003` resta l'elenco di ciò
   che EC-1 può leggere, e la «prova» non entra nella build degli amici (DC12); i suoi achievement restano in `J_ACCOUNT`. Lo scenario di contesto
   sulla «prova» prova allora che non nasce nessun fatto; i fatti si provano con le prove del servizio su una carriera dei test.
3. **Perimetro.** Entrano il conteggio delle migrazioni nei cinque test, `deploy/prove/prova.py` e la riga di `plan.ts` del §6? **Raccomando:**
   sì: è lo stesso cambiamento di DC17 (3) e DC24 (1), e senza `plan.ts` un `[Tappa]` farebbe disegnare al client una scena ereditata sbagliata.
4. **Nodo senza `[Carta]`.** La prima vittoria valida scrive comunque `vittoria:` senza `rarita` (il «primo» si consuma, EC-1 non offre carte)?
   **Raccomando:** sì. Il fatto dice che cosa è successo; aggiungere la carta dopo non dà carte a chi ha già vinto, ma oggi le carriere non
   sono giocate da nessuno. In alternativa niente `vittoria:` senza carta, e niente ripetizioni su quel nodo.
5. **API.** I fatti restano solo nel server in F5, senza comandi né `docs/api.md`? **Raccomando:** sì. Il giocatore li vedrà come movimenti di
   EC-1 (EC-1c); il giro mostra già sblocchi e achievement.

## Decisione del proprietario

Il 4 dicembre 2026, dopo la revisione della regia: «mi sembra tutto buono. Sono d'accordo con te» ([DC28](../../ca-plan.md#decisioni)). Domande 1–5 come raccomandato; alla 4 la nota della regia: CA-1 non toglie l'interruttore finché ogni nodo con partita di una carriera che dà premi non ha la sua `[Carta]`.

## Stato del lavoro

- 4 dicembre 2026: DC27 registrata (`512ca9ae`), letture del prompt e codice di `career/**`, V005–V006, strumento, client e prototipo.
  Proposta scritta. **STOP:** attende la decisione del proprietario.
