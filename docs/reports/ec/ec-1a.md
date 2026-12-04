# EC-1a — Registro, collezione, dotazioni

**Esito: accettato il 4 dicembre 2026 ([E14](../../ec-plan.md#decisioni)).** Passo diretto dalla proposta decisa ([EC-1p](ec-1.md), [E12](../../ec-plan.md#decisioni)),
avviato con [E13](../../ec-plan.md#decisioni). V008 aggiunge le cinque tabelle dell'economia, append-only per trigger (UPDATE, DELETE e
REPLACE rifiutati); ogni account, esistente o creato da qualunque strada, riceve Spazienzio e Mara una volta sola; saldi e copie sono somme
di movimenti. Nessun premio, nessuna strada di creazione degli account toccata, collezione visibile e mazzi invariati. `Test` verde;
`TestServerContext` rosso solo su R36 (noto); manifest PASS; `prova.py` 20 su 20; mutazioni 8 su 8 uccise.

## Tappe

- **Preliminare.** Working tree pulito; `main` avanti di 6 su `origin/main` (commit locali, nessun rebase); nessun processo `java`/`node`.
  Approvazione del proprietario registrata per prima come E13 (`209a7b67`, soli documenti).
- **Modifica.** V008, `ApplicationDatabase`, package `com.gsc.bm.economy`, attesi delle migrazioni 7 → 8, `prova.py`, prove `Economy*Test`.
- **Base delle verifiche.** Alle 13:24, prima della suite `Test`, un'altra sessione ha committato `100fdc18` e `861a106a` (CA-0f R27–R28:
  `scripts/cli-quick-duel-test.cjs`, `client-web/tools/verify-lifecycle.mjs`); le verifiche qui sotto girano quindi su `861a106a` più EC-1a.
- **Verifica.** Prima le prove mirate, poi `Test`, `TestServerContext`, manifest, mutazioni e `prova.py`, una verifica esclusiva alla volta.

## Cosa cambia

**V008 (`V008__economy_ledger.sql`).** La parte «EC-1a» della [bozza dello schema](ec-1/schema.sql), con tre differenze:

- `ECO001` a `ECO005` come nella bozza, compresi i trigger di sola aggiunta, `ECO002_ONLY_LAST` (righe solo sull'ultima operazione) e
  `ECO002_NO_DEBT` (nessun saldo sotto zero). `ECO003`, `ECO004` ed `ECO005` restano vuote: le usa EC-1b, che porta anche la riga «premi».
- **REPLACE rifiutato.** In SQLite un `REPLACE` cancella la riga in conflitto senza far scattare i trigger di cancellazione (salvo
  `recursive_triggers`, che non ho acceso: cambierebbe ogni connessione). Ogni tabella ha quindi un trigger `…_NO_REPLACE` che rifiuta un
  inserimento la cui chiave c'è già. Conseguenza: l'`INSERT … ON CONFLICT DO NOTHING` della bozza ora è rifiutato anch'esso; il registro
  controlla l'origine e poi inserisce, nella stessa transazione IMMEDIATE (domanda 1).
- `CHECK (C_ORIGIN LIKE T_KIND || ':_%')`, come in `CAR003_FACTS`: il tipo è il prefisso dell'origine.

**`ApplicationDatabase`.** V008 in coda alle migrazioni; un database a V008 senza `ECO001`/`ECO002` è rifiutato all'avvio.
`openCurrent` (strumento degli account di DE-1b) chiede ora la versione 8, per costruzione.

**`com.gsc.bm.economy`** (nuovo):

- `Asset` e `OperationKind`: gli enum di `T_ASSET` e `T_KIND` della proposta (`set-completo`, `mazzo-prova` col trattino). EC-1a scrive
  solo `STARTER` e `COPIA`; gli altri sono rappresentati per EC-1b ed EC-2.
- `EconomyLedger` (`applicationJdbc`): scrive un'operazione con i suoi movimenti se l'origine è nuova per l'account, altrimenti nulla e
  senza errore; movimenti uguali nella stessa operazione si sommano in una riga. Legge possessi, saldi, operazioni e movimenti come somme
  (`SUM(N_QTY)`, mai totali salvati); i possessi a somma zero non compaiono.
- `EconomyService`: `ensure(account)` scrive `starter:starter-spazienzio` e `starter:starter-mara`, una transazione per starter, con
  `J_DATA` `{"origine":"dotazione"}` e giorno e settimana di Roma (`RomeCalendar`). Movimenti: lo starter (`STARTER`, set `base`) e una
  copia per carta della composizione S1 dal file del set vivo (`LiveSet`): personaggio, base, due legate, ultima risorsa, 20 regolari, cioè
  25 copie per starter, 50 in tutto; le copie uguali si sommano (`com.last.Struggle` 2, `base.com.TartarugaSulMarciapiede` 3). `ensure` è sincronizzato e
  gira **all'avvio** per ogni account (`ApplicationReadyEvent`, quindi dopo `DevelopmentAccounts`, che è un `ApplicationRunner`) e **prima
  di ogni lettura** (`holdings`, `copies`, `starters`, `balance`). Un account inesistente non riceve nulla. Un errore all'avvio non blocca
  il server: un log per account, si ritenta alla prima lettura o all'avvio seguente (§3 della proposta).

Nessuna API e nessuna vista leggono ancora il registro (EC-1c); `UserAccountServiceImpl` continua a dare tutto il catalogo (EC-1d).

## Attesi cambiati e decisione

Solo quelli autorizzati dal prompt (E13, conteggio delle migrazioni 7 → 8, come nella rilettura di EC-1 dopo F3, F5 e DE-1b):

| File | Cambio |
|---|---|
| `ApplicationSchemaTest`, `MatchArchiveRecoveryTest`, `MatchArchiveTest`, `CareerMigrationTest` | versioni installate 7 → 8 |
| `SetBaseDecksMigrationTest` | versioni installate 7 → 8, nei due punti |
| `AccountToolTest` | massima 8; versioni inserite 8 «modified» e 9 «future» |
| `deploy/prove/prova.py` | migrazione simulata `V009__prova.sql`, versione inserita dal server finto 9, schema atteso 8/9 |

`CareerFactsTest` non conta le migrazioni (rifiuta un database senza `CAR003`, e continua a farlo): invariato.

## Prove nuove (`-Dtest=Economy*Test`, 16)

- `EconomyLedgerTest` (5): un database V007 con una riga in ogni tabella migra a V008 con le tabelle dell'economia vuote e tutto il resto
  identico, anche dopo la dotazione e un nuovo avvio; integrità e chiavi esterne; V008 senza registro rifiutato; UPDATE, DELETE,
  `INSERT OR REPLACE`, `REPLACE` e `ON CONFLICT DO NOTHING` rifiutati su `ECO001`/`ECO002`, con le righe invariate; UPDATE, DELETE e
  REPLACE rifiutati su `ECO003`–`ECO005`; origine di un altro tipo, quantità zero, operazione di un altro account, account inesistente;
  righe solo sull'ultima operazione; nessun saldo sotto zero, con l'intera operazione annullata.
- `EconomyServiceTest` (7): composizione riconciliata con il file del set letto con Jackson, indipendente dal caricatore del server; 50
  copie, 2 starter, valute a zero; giorno e settimana di Roma (domenica 23:30 UTC = lunedì a Roma); saldi = somme delle righe, anche dopo
  vendite simulate; `ensure` doppio, `ensureAll`, sei chiamate concorrenti da due servizi sullo stesso file: una scrittura per starter;
  riavvio con un orologio che avanza: righe identiche; ogni strada (inserimento diretto, `DevelopmentAccounts`, `save` della
  registrazione, `createIfAbsent` a server acceso, di nuovo `DevelopmentAccounts` al riavvio): 16 operazioni per 8 account; account
  inesistente; chiavi delle origini.
- `EconomyAccountToolTest` (1, nel package dello strumento): lo strumento di DE-1b non scrive nulla dell'economia; un suo account riceve la
  dotazione al primo avvio o, a server acceso, alla prima lettura, una volta.
- `EconomyContextTest` (2, contesto, profilo `test`): un account già nel database ha la dotazione all'avvio, prima di qualsiasi lettura;
  uno creato a server acceso la riceve alla prima lettura.
- `EconomyBozzaContextTest` (1, contesto, profili `test` e `bozza`): l'economia gira e la dotazione è quella del set vivo; nessuna carta
  fuori dal set vivo, nessun mazzo della bozza (i `prova-*`) fra gli starter.

## Verifiche

| Verifica | Esito |
|---|---|
| `git diff --check` | pulito |
| `python scripts/check-links.py` | 561 file, 0 link rotti |
| `python scripts/check-rules.py` | verde |
| `./scripts/build.ps1 -Task Test -Offline` | **verde**: 1667 test, 0 falliti, 23 saltati; log `%TEMP%\ec1a-test.log` |
| `-Pcontext-tests -Dtest=Economy*Test` | **16 su 16**, anche dopo le mutazioni sui sorgenti ripristinati; `%TEMP%\ec1a-ctx-final.log` |
| `./scripts/build.ps1 -Task TestServerContext -Offline` | 1892 test, **1 rosso: noto, voce R36** (`LiveNoHiddenInformationTest.maestroOnTheLivePathWithItsMemoryAcrossCopies:250`, «la memoria resta la stessa, punto 0 ==> array lengths differ, expected: <1130> but was: <1142>»), non rilanciato; contesti dell'economia, delle carriere, `ApplicationPersistenceTest` e `RestartCliTest` verdi; `%TEMP%\ec1a-context.log` |
| `python scripts/verify-match-manifests.py` | `allChecks: PASS`; `%TEMP%\ec1a-manifests.log` |
| `python deploy/prove/prova.py` | **20 su 20** con il lanciatore per git 2.24 di F3 (`%TEMP%\claude\s\315733049964\scratchpad\prova-git224.py`, riscrive solo `git init -b main`); senza, 0 su 20 per `init -b` (exit 129), come già descritto in [F3](../ca/ca-0f-f3.md); `%TEMP%\ec1a-prova.log` |

**Mutazioni** (8 su 8 uccise, una alla volta con `Economy*Test`, il contesto per M7 e M8; script
`%TEMP%\claude\s\315733049964\scratchpad\mutate.py`, esito `%TEMP%\ec1a-mutations.json`):

| | Mutazione | Uccisa da |
|---|---|---|
| M1 | chiave: nessun controllo dell'origine prima di scrivere | `EconomyServiceTest` (4 errori: il trigger rifiuta il doppione) |
| M2 | chiave: origine con l'istante | `EconomyServiceTest` (5), `EconomyAccountToolTest` |
| M3 | riconciliazione: composizione senza ultima risorsa | `EconomyServiceTest` (5) |
| M4 | riconciliazione: composizione senza la base | `EconomyServiceTest` (5) |
| M5 | somma: `MAX` invece di `SUM` nei possessi | `EconomyServiceTest` (5) |
| M6 | somma: l'operazione tiene l'ultimo movimento uguale invece della somma | `EconomyServiceTest` (1) |
| M7 | profilo: economia spenta nel profilo `bozza` | `EconomyBozzaContextTest` |
| M8 | avvio: nessuna dotazione all'avvio | `EconomyContextTest`, `EconomyBozzaContextTest` |

## Rossi

- **R36**, noto: stessa prova, riga e messaggio della voce; il blocco non tocca motore, bot né Maestro.
- R27, R28, R37: non incontrati (R28 e R37 sono del client, che EC-1a non tocca).
- `prova.py` senza lanciatore: non è un rosso nuovo, è il limite di git 2.24 già descritto da F3 (domanda 6 di quel rapporto).

## Non verificato

- Nessun client: il server non espone ancora nulla dell'economia (EC-1c). Il jar non è stato rifatto: nessuna verifica del client lo
  richiedeva.
- Un'istanza vera con dati reali: la migrazione è provata su un database V007 sintetico con una riga per tabella, non su una copia
  dell'istanza privata.
- I tempi di `ensureAll` con molti account: un'operazione e al più 26 righe per starter, una transazione ciascuna; con pochi account è irrilevante.
- Concorrenza fra processi diversi (server e strumento degli account): lo strumento non scrive nel registro, quindi non c'è conflitto.

## Scelte prese

1. REPLACE rifiutato con un trigger d'inserimento per tabella invece di `recursive_triggers` (domanda 1).
2. Dotazione dal set vivo (`LiveSet`) in ogni profilo, `bozza` compreso, che ha un suo database; in `bozza` le composizioni dei due starter
   coincidono oggi con quelle vive (domanda 2).
3. La base e l'ultima risorsa sono copie possedute, come dice il modello 1.0 §1 («personaggio, base, due legate, ultima risorsa e 20
   regolari») (domanda 3).
4. Set dei movimenti: l'id del file del set vivo (`base`), che deve contenere un solo set; per più set si decide con EC-2.
5. `ensure` su un account inesistente non scrive nulla; un errore all'avvio si registra e si ritenta, non ferma il server.
6. Ordine delle letture: per id (alfabetico), non per ordine di assegnazione.
7. Le prove di contesto hanno un proprio contesto Spring (proprietà `ec1a.context`), così l'evento d'avvio gira sui loro account.

## Cosa giudica il proprietario

Nulla da vedere o giocare: il registro non ha ancora interfaccia. Le domande sotto cambiano solo dettagli dello schema o di EC-1b.

## Domande

1. **REPLACE e «non fare nulla».** Per rifiutare il REPLACE, anche `INSERT … ON CONFLICT DO NOTHING` sulla stessa chiave ora è un errore;
   il codice controlla prima, nella transazione IMMEDIATE. **Raccomando:** tenerlo così (il database rifiuta ogni riscrittura, chiunque
   scriva); EC-1b usa lo stesso `EconomyLedger.write`.
2. **Profilo `bozza`.** La dotazione gira anche lì, dal set vivo. **Raccomando:** sì: il database della bozza è di sviluppo e la bozza
   non dà premi; spegnere l'economia in `bozza` impedirebbe di provarla col set in lavorazione.
3. **Base e ultima risorsa nella collezione.** Ogni starter dà anche la base del personaggio e l'ultima risorsa `com.last.Struggle`, che non stanno
   nelle buste. **Raccomando:** tenerle come copie, come dice il modello; il «set completo» di EC-1b (E11.5) dovrà decidere se le conta.

## Revisione della regia

4 dicembre 2026, sui commit `209a7b67`, `a03336a2` e `8a3eadc0`. **Da accettare**, con le domande 1–3 come raccomandato.

- **Perimetro.** Dentro il prompt: `economy/**` nuovo, V008, `ApplicationDatabase`, i soli attesi autorizzati da E13 (`CareerFactsTest`
  non contava le migrazioni ed è rimasto com'era), `prova.py`, la riga della tabella delle aree. Nessuna strada di creazione degli account,
  nessuna vista e nessun mazzo toccati. `EconomyAccountToolTest` sta nel package dello strumento per leggerne le parti di package: è una
  prova nuova, non un atteso cambiato.
- **Schema.** È quello della bozza di EC-1p, più il rifiuto del `REPLACE`, che la bozza non copriva: in SQLite un `REPLACE` cancella senza
  far scattare i trigger di cancellazione, quindi il trigger d'inserimento per tabella chiude un buco vero. Il prezzo (domanda 1) è che anche
  `ON CONFLICT DO NOTHING` diventa un errore; il controllo prima dell'inserimento è sicuro perché il database applicativo apre le
  transazioni `IMMEDIATE` (`ApplicationDatabase`), e la prova con sei chiamate concorrenti da due servizi lo conferma.
- **Dotazione.** Una chiave per account e starter, scritta all'avvio dopo gli account di sviluppo e prima di ogni lettura: account vecchi e
  nuovi sono lo stesso caso, come voleva E11 (4). La composizione viene dal set vivo ed è riconciliata nella prova con una lettura
  indipendente del file; base e ultima risorsa come copie seguono il modello 1.0 §1 (domanda 3).
- **Verifiche.** `Test` verde, contesto rosso solo su R36 con la firma della voce, manifest PASS, 8 mutazioni su 8 sulle quattro aree
  chieste. `prova.py` passa solo col lanciatore per git 2.24: è il limite di `git init -b` già assegnato a un blocco DE
  ([DC26](../../ca-plan.md#decisioni) (6)), non un rosso nuovo.
- **Da sistemare nel piano:** la riga «Prossimo» della Ripartenza parla ancora di EC-1a come di un blocco da avviare; la aggiorna la regia
  con la decisione.

## Decisione del proprietario

4 dicembre 2026: «Sì, accetto EC-1a» ([E14](../../ec-plan.md#decisioni)). **EC-1a accettato**, con le domande 1–3 come raccomandato. Nessun push.
