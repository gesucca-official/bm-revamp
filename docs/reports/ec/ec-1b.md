# EC-1b — Premi: partite, fatti di carriera, missioni

**Esito: accettato il 5 dicembre 2026 ([decisione](#decisione-del-proprietario), E15).** Passo diretto dalla proposta decisa ([EC-1p](ec-1.md),
[E12](../../ec-plan.md#decisioni)), dopo EC-1a ([E14](../../ec-plan.md#decisioni)). Regolamento **2.6** con R06a senza cifre e Set Base
**1.0.7**; V009 accende i premi; `EconomyRewards` liquida ogni partita valida di quick, open e carriera contro computer, i fatti di
carriera e le missioni con gli importi del [modello 1.0](../../economia/modello.md), una transazione per partita, all'avvio, ogni secondo
e prima di ogni lettura dell'economia. Le partite non valide, il draw da riavvio, la «prova» e il profilo `bozza` non danno nulla.
`Test` verde; `TestServerContext` verde (R36 non incontrato); manifest PASS; contesto dell'economia 36 su 36; mutazioni 8 su 8
uccise (M5 dopo una prova aggiunta); `check-rules` verde; `prova.py` 20 su 20 col lanciatore per git 2.24; jar rifatto.

## Tappe

- **Preliminare (5 dicembre 2026).** Working tree pulito; `git fetch`: main allineato a origin/main (`64865a66`); nessun processo `java`.
  Letture: contratto, Ripartenza, EC-1 del piano, E11–E14, EC-1p, EC-1a, modello §5–§6, consegne EC-1, DC42, F3.
- **Diagnosi.** V009 si installa solo se elencata in `ApplicationDatabase.MIGRATIONS`, fuori dal perimetro del prompt: chiesto alla regia
  prima di toccarla (vedi [Perimetro](#perimetro)).
- **Modifica.** Regolamento 2.6 e Set Base 1.0.7 con generati, copie, PDF e attese di versione; revisione del modello; V009, `economy/`,
  `CardsGuiRecord.rarity`, attesi +1 autorizzati, `prova.py`, prove `Economy*Test`.
- **Allargamento (5 dicembre 2026).** Il proprietario, tramite la regia: «Digli pure di si allora». Aggiunta la sola riga di V009.
- **Base delle verifiche.** Alle 12:41, durante la suite `Test`, un'altra sessione ha committato `132e69cf` (CA-1m, soli documenti:
  `docs/ca-plan.md`, `docs/reports/ca/ca-1m.md` e `ca-1m/liste.json`); le verifiche valgono quindi per `132e69cf` più EC-1b, e quel commit
  non tocca codice né prove.
- **Verifica.** Prove mirate (32 su 32), mutazioni, poi `Test`, `TestServerContext` con i manifest, contesto dell'economia, `prova.py`,
  una verifica esclusiva alla volta; jar rifatto in coda.

## Perimetro

Dentro il prompt, con un allargamento:

- **`ApplicationDatabase.java`: aggiunta la sola voce `db/application/V009__economy_rewards.sql` in `MIGRATIONS`**, nient'altro nel file.
  Omissione di perimetro della regia, come per V008 in EC-1a: senza quella riga V009 non si installa. Autorizzata dal proprietario il
  5 dicembre 2026, alla regia: «Digli pure di si allora».
- `docs/aree-protette.md`: la riga dell'economia si allarga a V009 (stesse verifiche).
- Nessun file di `com/gsc/bm/model/**` né di `career/**` toccato: nessuno STOP.

## Cosa cambia

**Regolamento 2.6** (`docs/game-rules.md` e copia del client):

- **R06:** a fine partita «I premi sono in R06a. Nessun aggiornamento Elo.»; per il draw da riavvio «Nessun premio, nessun effetto su
  scale e missioni di R06a e nessun aggiornamento Elo.»
- **R06a — Premi (2.6)**, nuova, **senza cifre** (E12 (2)): quali modalità premiano, validità (Normale o superiore, una mossa in almeno 3
  turni risolti), scala giornaliera delle vittorie e delle prime dieci sconfitte, pareggio e forfait come sconfitta, riavvio escluso,
  ripetizione dei nodi dentro il tetto, missione giornaliera (al più tre aperte, una partita ne chiude una sola, la più vecchia), premio
  settimanale a sette vittorie, giorno e settimana di Roma dalla fine della partita, tappe, carte dei nodi e set completo una volta per
  account. Gli importi stanno nel modello, che R06a cita. La frase «una partita ne completa una sola, la più vecchia» è E12 (1), non
  scritta in EC-1p: la segnalo (domanda 2).
- **R08:** «La collezione espone l'intero catalogo a tutti; copie, valute e diritti di un account li vede solo lui e non limitano i mazzi.»
  (il limite dei mazzi resta a EC-1d, E12 (3)).
- Voce di revisione 2.6 con E11, E12, E14.

**Set Base 1.0.7** (`tools/set-catalog/set_catalog.py`, rigenerato con `--vivo`): `docs/sets/base.md`, copia del client,
`docs/rules-catalog.json`, `docs/sets/manifest.json`; la voce 1.0.7 richiede il regolamento 2.6, nessuna carta cambia. Come F3 per 2.5 e
1.0.6 ([CA-0f F3](../ca/ca-0f-f3.md)): attese di versione in `MatchArchiveTest`, nei tre `scripts/cli-*-test.cjs`, in
`tools/print-cards/test_generator.py` e in `docs/setup.md`; PDF di stampa (`output/pdf/botte-micidiali-carte.pdf`, `-starter.pdf` e
manifest) rifatti.

**Modello** (`docs/economia/modello.md`): riga di revisione «1.0, revisione del 5 dicembre 2026, EC-1b»; R06a 2.6 lo cita per gli importi;
§5 definisce il set completo (124 identità, vedi scelta 1); §6 elenca le combinazioni decise da EC-1p (ripetizione dentro il tetto di 950,
periodi di Roma, una missione per partita, la più vecchia). Nessun importo cambia.

**V009 (`V009__economy_rewards.sql`):** scrive la riga `premi` di `ECO005_SWITCHES` con l'istante della migrazione e segna in `ECO004`
come `senza-premio`/«prima dell'accensione» ogni partita già chiusa in `LOG004`: nessun premio per il passato (E11 (4)), anche per le
partite recuperate dal journal all'avvio successivo (quelle hanno la fine prima dell'accensione).

**`CardsGuiRecord`:** il campo `rarity` (`C_RARITY`, già nel catalogo), da cui l'economia pesca le carte del nodo (EC-1p §4).

**`com.gsc.bm.economy`:**

- `RewardAmounts`: gli importi del modello 1.0 in un posto, confrontati con `tools/economia/parametri-modello-1.0.json` da una prova.
- `MatchValidity`: la validità di quick e open, **in un posto solo** (livelli dei computer dalla configurazione della partita, turni del
  giocatore dagli eventi `ROUND_COMMITTED` in cui ha mosso, modalità premiate, esito per il giocatore, riavvio).
- `SetCards` (`!bozza`): le 124 identità del set vivo e le carte per rarità senza personaggi.
- `EconomyRewards` (`!bozza`, dopo `matchArchiveService`): `settleAll()` all'avvio (`@PostConstruct`), ogni secondo (`@Scheduled`,
  `app.economy.settle-ms`) e prima di ogni lettura (`EconomyService.holdings`/`balance`). Legge le partite chiuse in `LOG004` con
  l'`OUTCOME` durevole in `LOG003` e senza riga in `ECO004`, in ordine di fine; per ognuna **una transazione IMMEDIATE**: operazione
  `partita:<gameId>` con i tappi della scala (vittorie 300/200/100 poi 50, tetto 950 con le ripetizioni; prime dieci sconfitte 25),
  missione `giornaliera:<giorno>` (la più vecchia aperta fra le ultime tre), `settimanale:<lunedì>` alla settima vittoria, i fatti della
  partita, poi la riga `ECO004`. Un errore annulla tutto e la partita si ritenta al giro seguente; le partite dopo, dello stesso giocatore,
  aspettano, così la scala segue l'ordine di fine.
  - **Carriera:** la riga `CAR002` decide (validità di `N_VALID`, motivo di `T_VALIDITY_REASON`, `N_REWARDS = 0` per la «prova»); una riga
    ancora aperta fa aspettare la partita.
  - **Fatti:** `ripetizione:<gameId>` 10 tappi dentro il tetto, solo dall'accensione; `vittoria:` scrive `fatto:<chiave>` senza movimenti e,
    con una rarità, un'offerta in `ECO003` di 3 identità distinte della rarità, personaggi esclusi; `tappa:` i movimenti della tappa
    (buste ordinarie da aprire, tappi, jolly, denti guadagnati); `sblocco:` diventa `starter:<starter>`, saltato se lo starter c'è già.
    Fatti precedenti all'accensione: solo gli una tantum (E12 (4)).
  - `choose(account, fatto, carta)`: la scelta della carta del nodo (`scelta:<chiave>`, una copia), solo nel dominio; l'API è di EC-1c.
  - **Set completo:** dopo ogni copia, se l'account ha almeno una copia di ognuna delle 124 identità, `set-completo:base` con 50 denti
    guadagnati e il titolo.
- `EconomyService`: gli starter di tutti i mazzi base del set vivo (per gli sblocchi), e la liquidazione prima delle letture.
- `EconomyException`: offerta assente, carta non offerta, scelta diversa.

Nessuna API e nessuna vista nuove (EC-1c); il limite dei mazzi resta spento (EC-1d).

## Attesi cambiati e decisione

| File | Cambio | Decisione |
|---|---|---|
| `ApplicationSchemaTest`, `MatchArchiveRecoveryTest`, `MatchArchiveTest`, `CareerMigrationTest` | versioni installate 8 → 9 | E12, autorizzati dal prompt |
| `SetBaseDecksMigrationTest` | 8 → 9, nei due punti | come sopra |
| `AccountToolTest` | massima 9; versioni inserite 9 «modified» e 10 «future» | come sopra |
| `EconomyLedgerTest` | 8 → 9; `ECO005_SWITCHES` non è più vuota dopo la migrazione (1 riga, «premi»); tolto l'inserimento a mano della riga `premi` | E12 / EC-1p §3: la riga la scrive V009, e un secondo inserimento sarebbe rifiutato dal trigger |
| `deploy/prove/prova.py` | migrazione simulata `V010__prova.sql`, versione inserita 10, schema atteso 9/10 | come sopra |
| `MatchArchiveTest`, `scripts/cli-*-test.cjs`, `test_generator.py`, `docs/setup.md` | regolamento 2.5 → 2.6, Set Base 1.0.6 → 1.0.7 | E12 (3), come F3 |

## Prove nuove (`-Dtest=Economy*Test`: 19 nuove, 32 col resto del package; col contesto 36)

- `EconomyRewardsTest` (10): scala del giorno (vittorie e sconfitte, l'undicesima sconfitta a zero); modalità, livelli e turni (Facile,
  livello mancante, 2 turni, riavvio, 1v1, FFA, account inesistente); righe della carriera e «prova»; riga di carriera aperta che fa
  aspettare; tetto di 950 con le ripetizioni; cambio dell'ora legale; settimanale alla settima vittoria e confine del lunedì; missioni
  arretrate chiuse dalla più vecchia; istante = fine della partita, non della liquidazione; liquidazione ripetuta, secondo servizio sullo
  stesso file, riavvio, errore a metà che non scrive nulla e si ritenta.
- `EconomyFactsTest` (7): tappe; sblocco e starter già posseduto; fatti precedenti all'accensione (solo gli una tantum); offerta e scelta
  della carta del nodo; set completo a 124 e non a 123; i personaggi contano; V009 su un database V008 costruito a mano, partita recuperata
  dal journal, partita interrotta → draw da riavvio senza premio.
- `EconomyRewardAmountsTest` (1): gli importi sono quelli dei parametri del modello 1.0.
- `EconomyRealMatchTest` (1): una quick vera contro computer giocata fino in fondo con servizio di sessione, archivio e fabbriche veri su
  SQLite: a Normale i movimenti del modello (scala e missione), a Facile nulla.
- `EconomyContextTest` (+1, contesto): la riga `premi` c'è e una partita valida finita dopo l'accensione è liquidata dal giro di ogni
  secondo, senza nessuna lettura.
- `EconomyBozzaContextTest` (un'asserzione in più): col profilo `bozza` `EconomyRewards` non è nemmeno un bean.
- `EconomyRewardsTest.theWeeklyMissionAtTheSeventhWinOfTheWeek`: aggiunte sette vittorie tutte di lunedì dopo che la mutazione M5 era
  sopravvissuta (vedi sotto).

## Verifiche

Una verifica esclusiva alla volta, nessun altro esecutore attivo.

| Verifica | Esito |
|---|---|
| `git diff --check` | pulito, salvo `output/pdf/botte-micidiali-carte.pdf`: le righe segnalate sono la tabella `xref` del PDF (voci di 20 byte con lo spazio finale voluto dal formato), 95 righe uguali per forma a quelle già committate; cambiano solo gli offset |
| `python scripts/check-links.py` | 576 file, 0 link rotti |
| `python scripts/check-rules.py` | verde: «Regolamento 2.6 e Set Base 1.0.7 allineati alle copie client; il set richiede il regolamento 2.6 …» |
| `tools/print-cards/test_generator.py`, `verify.py` sui due PDF | 14 verdi; OK |
| `-Dtest=Economy*Test` | **32 su 32**; `%TEMP%\ec1b-economy.log` |
| `-Pcontext-tests -Dtest=Economy*Test` | **36 su 36**; `%TEMP%\ec1b-ctx.log` |
| `./scripts/build.ps1 -Task Test -Offline` | **verde**: 1693 test, 0 falliti, 24 saltati; `%TEMP%\ec1b-test.log` |
| `./scripts/build.ps1 -Task TestServerContext -Offline` | **verde**: 1926 test, 0 falliti, 24 saltati; R36 non incontrato; `%TEMP%\ec1b-context.log` |
| `python scripts/verify-match-manifests.py` | `allChecks: PASS`; `%TEMP%\ec1b-manifests.log` |
| `python deploy/prove/prova.py` | **20 su 20** col lanciatore per git 2.24 di F3 (copiato nello scratchpad della sessione, riscrive solo `git init -b main`); `%TEMP%\ec1b-prova.log` |
| `./scripts/build.ps1 -Task Server -Offline` | BUILD SUCCESS, `server/target/bm-server-0.0.1-SNAPSHOT.jar`; `%TEMP%\ec1b-jar.log` |

Righe di [aree-protette](../../aree-protette.md): «Sempre»; «Regolamento e set» (`check-rules` e la riga «servizi» della partita viva:
`TestServerContext` e manifest); «Partita viva», riga «servizi» (stesse); economia (sopra). L'identità viva non serve: nessun file di
`model/**` né del caricatore del set è toccato. L'obbligo «passo con proposta» dell'area del regolamento è coperto da EC-1p, la proposta
decisa con E12 che conteneva i testi di R06, R06a e R08; il prompt della regia dà il passo diretto.

**Mutazioni** (una alla volta con `Economy*Test`, sorgenti ripristinati dopo ognuna; script
`%TEMP%\claude\s\115168612277\scratchpad\mutate.py`, esito in [`ec-1b/mutazioni.txt`](ec-1b/mutazioni.txt)):

| | Mutazione | Uccisa da |
|---|---|---|
| M1 | turni: soglia 3 → 2 | `EconomyRewardsTest` (`q-2turni`) |
| M2 | livello: Facile ammesso | `EconomyRealMatchTest` (la quick vera a Facile), `EconomyRewardsTest` (2) |
| M3 | draw da riavvio premiato (quick e open) | `EconomyFactsTest` (partita interrotta), `EconomyRewardsTest` (`q-riavvio`) |
| M4 | tetto di 950 alzato di 1000 | `EconomyRewardsTest` (tetto con le ripetizioni) |
| M5 | settimana dal martedì | **sopravvissuta** al primo giro; aggiunte sette vittorie tutte di lunedì alla prova del settimanale; al secondo giro uccisa da `EconomyRewardsTest` |
| M6 | missione più recente invece della più vecchia | `EconomyRewardsTest` (arretrati) |
| M7 | giorno e settimana dalla liquidazione invece che dalla fine | `EconomyRewardsTest` (7) |
| M8 | riga `ECO004` non scritta (idempotenza, riavvio) | `EconomyRewardsTest` (4), `EconomyFactsTest`, `EconomyRealMatchTest` |

## Rossi

- Nessuno. R36 (contesto) non si è presentato in questo giro.
- `prova.py` senza lanciatore: il limite di git 2.24 (`init -b`) già descritto da [F3](../ca/ca-0f-f3.md), non un rosso nuovo.

## Non verificato

- Nessun client: il server non espone ancora saldi, movimenti né la scelta della carta del nodo (EC-1c).
- Un'istanza vera con dati reali: V009 è provata su un database V008 costruito a mano e sui database delle prove, non su una copia
  dell'istanza privata.
- Una carriera vera fino a un fatto `vittoria:` con rarità o a una tappa: i fatti sono scritti sintetici con le chiavi di F5; la partita
  vera della prova è una quick. Le partite di carriera seguono la riga `CAR002`, già provata da F3.
- Il ramo della prova reale dipende dall'esito della partita a Normale (vittoria 300 o sconfitta 25, oppure meno di 3 turni): ogni ramo
  ha le sue asserzioni, ma il seme fissato ne esercita uno solo.
- `docs/README.md` cita ancora regolamento 2.5 e Set Base 1.0.6: fuori perimetro, da aggiornare dalla regia.

## Scelte prese

1. **Set completo: 124 identità**, cioè le 117 carte del set vivo (base e ultime risorse comprese) più i 7 personaggi; nessun token nei
   dati vivi. Motivi: E11 (5) dice «una copia di ogni carta del set, personaggi compresi»; ogni base arriva con lo starter o il mazzo di
   prova del suo personaggio e l'ultima risorsa con ogni starter (E14 (3)), le offerte dei nodi pescano dall'intero set; il modello conta 124
   carte nel Base (42 C, 56 NC, 19 R, 7 P) e lo misura così. Scritto nel modello §5 (domanda 1).
2. **DC42 si innesta in `CareerOutcome.nonValida`** (in `career/**`, CA-1m): per le partite di carriera l'economia legge `N_VALID` e
   `T_VALIDITY_REASON` della riga `CAR002`, che la carriera calcola; le vittorie del tutorial a Facile diventeranno valide lì e i premi le
   seguiranno senza toccare l'economia. `MatchValidity` resta per quick e open, dove DC42 non vale.
3. La funzione che conta i turni del giocatore è duplicata da `CareerOutcome` (di package, in `career/**`, fuori perimetro): stessa regola,
   due copie; la prova reale le confronta solo indirettamente (domanda 3).
4. R06a porta anche E12 (1) («una partita ne completa una sola, la più vecchia»), che EC-1p non aveva scritto (domanda 2).
5. `choose` è nel dominio senza API; EC-1c la espone.
6. Gli sblocchi usano lo starter scritto nel fatto (`J_DATA.starter`); uno sblocco senza starter vivo resta in attesa e si registra una volta.
7. Una tappa con un id sconosciuto al modello aspetta (log una volta), non si accredita a zero.
8. Le missioni si contano dal più tardo fra l'accensione e la prima operazione dell'account: un account nuovo non ha missioni arretrate di
   giorni in cui non esisteva.

## Cosa giudica il proprietario

Nulla da vedere o giocare: i premi si scrivono nel registro ma nessuna vista li mostra (EC-1c). Da giudicare il testo di R06a 2.6 e le
domande sotto.

## Domande

1. **Set completo con base e ultime risorse (124).** **Raccomando:** sì, come sopra; con 116 (senza le 7 basi e `com.last.Struggle`) il premio
   arriverebbe solo un po' prima e il conteggio non sarebbe più quello del modello (§1: «Il Base contiene 124 carte»).
2. **R06a con E12 (1).** **Raccomando:** tenerla: è la decisione del proprietario e senza la frase la regola non dice quale missione si chiude.
3. **Turni contati in due posti.** **Raccomando:** quando CA-1m apre `career/**`, rendere pubblica la funzione della carriera e farla usare
   all'economia.

## Revisione della regia

5 dicembre 2026, sui commit `a512e877`, `68623bdc` e `bfa40a6f`. **Da accettare**, con le domande 1–3 come raccomandato.

- **Perimetro.** Dentro il prompt, più la voce di V009 in `ApplicationDatabase` autorizzata dal proprietario. I file fuori dal glob del
  prompt (`set_catalog.py`, `test_generator.py`, i tre `scripts/cli-*-test.cjs`, `docs/setup.md`, `docs/sets/manifest.json`, i PDF di stampa
  e i loro manifest) sono la catena di versione di F3, che il prompt ammetteva: cambiano solo date e numeri di versione.
- **Attesi.** Solo migrazioni +1 e versioni, autorizzati da E12; in `EconomyLedgerTest` la riga `premi` passa dall'inserimento a mano a
  V009, che la scrive davvero: l'asserzione controlla di più, non di meno.
- **Regolamento.** R06, R06a e R08 come EC-1p §6 corretto da E12 (2): nessuna cifra in R06a. La frase di E12 (1) è una decisione del
  proprietario (domanda 2).
- **Verifiche.** `Test`, `TestServerContext` (R36 non incontrato) e manifest verdi sulla base `132e69cf`, un commit di soli documenti;
  contesto dell'economia 36 su 36; 8 mutazioni su 8, M5 dopo una prova aggiunta, non dopo un atteso allentato.
- **Per CA-1m.** Una riga `CAR002` con `N_REWARDS` diverso da 1 è scartata per intero (`TRIAL`): per [DC43](../../ca-plan.md#decisioni) (6)
  le vittorie del tutorial devono dare i fatti di prima vittoria ma non scala, missioni né ripetizioni, quindi CA-1m tocca anche
  `economy/**`, insieme alla funzione unica dei turni (domanda 3).
- **Indice.** `docs/README.md` porta ora regolamento 2.6 e Set Base 1.0.7 (lo aggiorna la regia con questa decisione).

## Decisione del proprietario

5 dicembre 2026: «Sì, come raccomandi» ([E15](../../ec-plan.md#decisioni)). **EC-1b accettato**, con le domande 1–3 come raccomandato. Nessun push.
