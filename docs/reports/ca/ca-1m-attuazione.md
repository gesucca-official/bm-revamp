# CA-1m — Mazzo corto: attuazione

**Esito: fermo su STOP 4 (budget della misura finito), con la partita 2 dentro le soglie e la partita 1 e la FFA sotto; accettato per quanto consegnato il 5 dicembre 2026 ([decisione](#decisione-del-proprietario), DC44).** Passo
diretto, 5 dicembre 2026, sulla proposta decisa con [DC43](../../ca-plan.md#decisioni) ([proposta](ca-1m.md)), avviato dalla regia col via
del proprietario («Sì, avviala»). Regolamento **2.7** e Set Base **1.0.8**; il server applica `Mazzo` (i soli posti che nomina, dal
pacchetto ai mazzi dei giocatori), il tutorial ha i computer Facili e rifiuta il mazzo salvato, una carriera non giocabile non si apre
né avanza (DC39), la vittoria valida del tutorial dà solo i fatti di prima vittoria (DC43 (6)); catalogo dei modificatori **0.2** e
strumento con `Mazzo`. Misura: 3 giri, 56 configurazioni, 112.000 partite su 144.000. La partita 2 passa ogni soglia con le liste
`grappino-spazienzio` (N 8) e `grappino-piera` (N 12), entrate nel catalogo; nella partita 1 il giocatore ingenuo pareggia il 10–18%
con ogni lista provata; la FFA resta al più al 54% (guidato) su entrambi i percorsi. `Test` verde; `TestServerContext` con il solo R36 noto; manifest PASS; mutazioni 8 su 8; strumento e
`VerifyCareers` verdi col jar nuovo ([verifiche](#verifiche)).

## Tappe

- **Avvio.** Base `6d1392a9` (EC-1b accettato con E15), working tree pulito, main 6 commit avanti a origin (nessun push). Nessun altro
  esecutore sulla macchina: verifiche esclusive e misura a questo blocco.
- **F1, regolamento 2.7 e Set Base 1.0.8** (commit `d2b9799a`). Testi del §1 della proposta, R06a riscritta per DC43 (6), DC39 in R01;
  catena come EC-1b (generatore `--vivo`, copie client, asserzioni, `docs/setup.md`, PDF di stampa e manifest). `check-rules.py` verde,
  `test_generator.py` 14 su 14, `verify.py` OK sui due PDF, `prova-errori.py` OK, prima pagina del PDF guardata.
- **F2, STOP 1.** Dare a ogni posto il mazzo della lista chiedeva `service/factories/`, fuori dal perimetro: domanda alla regia; intanto il
  lavoro nel perimetro (93 su 93 in `Career*Test` ed `Economy*Test`). Perimetro allargato (sotto), poi fabbriche, prove e mutazioni.
- **F4, catalogo 0.2 e strumento**, anticipata mentre si aspettava la risposta: `tools/carriere` `Test` 73 su 73, `Check` verde
  (pacchetti invariati), `prototipi/carriere` `Test` 107 su 107.
- **F3, misura.** Tre giri sul banco nuovo; STOP 4 per la partita 1 e la FFA. Catalogo aggiornato per la sola partita 2.
- **Verifiche** in coda, una alla volta.

## Perimetro

Dentro il prompt, con un allargamento:

- **`service/factories/`: `PlayerFactoryService`, `PlayerFactoryServiceImpl`, `GameFactoryService`, `GameFactoryServiceImpl`.** Senza, il
  mazzo della lista non arriva al posto: la proposta (§3) nominava questo percorso ma il prompt non i file, omissione della regia.
  Autorizzato dal proprietario il 5 dicembre 2026, alla regia: «Va bene come consigli». Condizione: senza lista il percorso resta quello di
  oggi (`set.regularOf`) e quick, open e PvP non passano mai dal ramo nuovo; provata da `CareerMazzoFactoryTest` (sotto).
- `docs/aree-protette.md` e `CONTRIBUTING.md` non cambiano: nessuna riga o comando nuovo.
- Nessun file di `com/gsc/bm/model/**` né del caricatore del set; pacchetto del tutorial invariato; `client-web/` non toccato.

## Cosa cambia

**Regolamento 2.7, Set Base 1.0.8** (F1): R00 sei primitive; R01 alleato con lo starter nel tutorial, computer Facili nel tutorial, DC39;
R02 il `Mazzo` accorcia il mazzo regolare; R03 Facile nel tutorial; R06a eccezione del tutorial (vittoria valida con almeno 3 turni, solo
fatti di prima vittoria; sconfitte e pareggi non validi); R08a sesta primitiva `Mazzo`.

**Server, carriere** (`career/**`):

- `CareerDecks` (nuova): forma di `Mazzo` alla lettura (`chi`, `liste` per starter, N da 6 a 19), conformità (carte regolari dello starter,
  copie, una lista per ogni starter che può sedere in `chi`), mazzi dei posti.
- `CareerPackageReader` legge la forma; `CareerPlayability` non rifiuta più `Mazzo` (le altre primitive sì) e ne controlla la conformità;
  `CareerCast` porta le carte regolari degli starter vivi.
- `CareerService`: `tutorial(id)`; apertura e avanzamento di una carriera non giocabile rifiutati con il motivo (DC39).
- `CareerMatches`: livello Facile nel tutorial (riga, `BotPlayer`, `INITIAL.configuration.computers`); mazzo salvato rifiutato nel tutorial
  e su un posto con `Mazzo`; i mazzi dei posti passano a `craftCareerGame`.
- `CareerOutcome`: `turni` pubblica; `nonValida(turni, livello, tutorial, esito)` con l'eccezione della sola vittoria del tutorial a Facile.
- `CareerFacts`: nessuna ripetizione nel tutorial.

**Fabbriche** (allargamento): `Starter(deck, list)` usa la lista al posto di `set.regularOf`, `Starter(deck)` resta com'era; overload
`craftCareerAlly(…, regular)` (mai con un mazzo salvato), `craftCareerComputer(…, regular)`, `craftCareerGame(…, regular)` (posto 0
l'umano, poi i computer in ordine; mappa vuota = partita di oggi). I metodi di quick, open e PvP non cambiano.

**Economia** (DC43 (6), E15 (3)): `EconomyRewards` legge `C_CAREER`; una riga valida del tutorial ha motivo «tutorial: solo i fatti di prima
vittoria» e non scrive l'operazione `partita`, quindi niente scala, giornaliera, settimanale (che conta le operazioni `partita` vinte) né
ripetizione (che `CareerFacts` non registra); i fatti della partita si applicano come prima. `MatchValidity.turns` chiama
`CareerOutcome.turni`: una sola funzione dei turni. **Neutralità per quick e open:** prima di togliere la copia, una prova temporanea
ha confrontato le due funzioni su 200.000 sequenze casuali di eventi × 2 umani (400.000 casi, 324.912 con turni > 0): tutte uguali
(log `%TEMP%\ca1m-turns-equivalence.log`); poi le prove di quick e open dell'economia restano verdi senza cambiare attesi.

**Documenti:** `docs/api.md` (livello fisso Facile nel tutorial, validità con l'eccezione), `docs/economia/modello.md` §6 (revisione
del 5 dicembre 2026, nessun importo cambia).

**Catalogo 0.2** (`docs/carriere/modificatori.md`): sei primitive, parametri di `Mazzo` in M2, tre righe del tutorial in M3, M4 nuova con le
liste. Partita 2: le liste misurate; partite 1 e 3: quelle della proposta, sotto soglia, in attesa di decisione. **Strumento**
(`tools/carriere`): primitiva `Mazzo`, lettura di M4, controllo delle liste contro i mazzi del set e, nella carriera, una lista per ogni
starter che può sedere in `chi` su ogni percorso. Nessun pacchetto ricostruito (l'impronta copre i soli modificatori usati).

## Misura (F3)

Banco [`TutorialMazzoMeasureTest`](../../../server/src/test/java/com/gsc/bm/sim/TutorialMazzoMeasureTest.java) (`-Dsim.ca1m`, fuori dal giro
ordinario): i posti vengono da `TutorialSeats`, che mette le liste nel pacchetto vero del tutorial, lo legge con `CareerPackageReader`,
lo controlla con `CareerPlayability` e lo taglia con `CareerDecks.mazzi`, lo stesso codice di `CareerMatches.play`; ogni posto con lista
gioca una bozza del suo starter tagliata a quella lista (N diversi per posto, DC43 (2)). Computer Facili; guidato = Normale al posto
dell'umano, ingenuo = Facile. 2.000 partite per configurazione, semi 1–2000, Wilson 95%: vittorie sul limite basso, pareggi (con il tetto
dei turni) sul limite alto. Dati: [misura.json](ca-1m-attuazione/misura.json) (liste e esiti dei tre giri).

| Partita, liste | Rif. | Vittorie (limite basso) | Pareggi (limite alto) | Mediana turni | Esito |
|---|---|---|---|---|---|
| 2, `grappino-spazienzio` 8 + `grappino-piera` 12 | G | 1,000 (0,998) | 0,000 (0,002) | 8 | passa |
| 2, stesse liste | I | 0,956 (0,946) | 0,036 (0,045) | 12 | passa |
| 1, proposta (Spazienzio 10) | G / I | 0,977 / 0,586 (0,564) | 0,013 / 0,098 (0,112) | 8 / 11 | no |
| 1, V5 (Spazienzio 12, senza danni) | G | 0,999 (0,996) | 0,001 (0,004) | 10 | passa |
| 1, V5 | I | 0,820 (0,803) | 0,105 (0,119) | 14 | pareggi |
| FFA da Mara, migliore (ffa-a, 16 + 16) | G / I | 0,540 / 0,279 | 0,134 / 0,125 | 16 / 17 | no |
| FFA da Spazienzio, migliore (ffa-a) | G / I | 0,419 / 0,224 | 0,109 / 0,136 | 16 / 17 | no |

- **Partita 2:** last resort del giocatore entrata nel 90,4% (guidato, limite basso 0,890) e nel 99,8% (ingenuo), mediana turno 7; giocata
  dal guidato nell'88,1% (0,866); ogni carta della lista del giocatore passa in mano almeno nel 99,8%; vittorie con almeno 3 turni:
  tutte. N diversi per posto, come DC43 (2): Spazienzio 8 (variante B della proposta), Piera 12 (nuova: difese, risorse, due Spintone).
- **Partita 1:** i pareggi vengono dalla last resort di Spazienzio («Addosso!!!», Rincara con 5 danni a sé), che entra nel 92% delle partite
  dell'ingenuo al turno 10 mentre la partita dura 14: i due cadono insieme. Più carte allungano il suo mazzo ma solo con carte di danno, che
  abbassano le vittorie (V1, V3); meno carte anticipano la last resort (V7–V9). Otto varianti nel giro 3, nessuna sotto il 10% di pareggi.
  Le liste che passano per il guidato tolgono a Spazienzio ogni carta di danno, quindi anche il GARGANTUESCO «da leggere» della proposta.
- **FFA:** anche con avversari senza carte di danno (ffa-b, ffa-c) il guidato vince al più il 50% da Mara e il 16% da Spazienzio: le last
  resort degli avversari arrivano a metà partita (mazzi brevi) e colpiscono a caso, con pareggi fino al 26%. È il caso che la proposta
  dava come probabile.

**Budget:** 14 + 22 + 20 configurazioni, 112.000 partite, entro i 3 giri da 24 fissati. Scegliere le liste fra 56 configurazioni sugli
stessi semi dà una stima un po' ottimista per le liste scelte: la partita 2 ha margini ampi, quindi regge.

## Proposta a parte (STOP 4, DC43 (3))

1. **FFA:** anticipare `Bersagli` (R08a) per i soli computer del tutorial, «si colpiscono fra loro» (già nel catalogo come primitiva, da
   applicare sul server), con le liste lunghe e innocue di ffa-a; misura di un giro. Alternativa: avversario a copione (R03, R08a (3),
   formato e codice nei bot: identità viva), più cara.
2. **Partita 1:** o accettare V5 col tetto dei pareggi dell'ingenuo da decidere (oggi 5%, misurato 10,5%), o lo stesso copione (Spazienzio
   non gioca la last resort quando lo ucciderebbe), o il mazzo corto anche per Mara (il «ripiego» del piano, che però porta la last resort
   nella partita 1).

## Prove nuove e mutazioni

- `CareerMazzoFactoryTest` (3): senza lista ogni percorso (alleato e computer di carriera, quick, computer di quick e FFA, `craftCareerGame`
  con e senza mappa vuota) gioca `set.regularOf`; la lista è il mazzo del solo suo posto, con basic, bound e last resort dello starter, e la
  last resort arriva dopo le N carte; mai un mazzo salvato con la lista; **con uno spy, quick 1vCom, open 1vCom, PvP 1v1, FFA con computer
  e carriera senza `Mazzo` non chiamano mai gli overload nuovi.**
- `CareerMatchesTest` (+2): tutorial a Facile (riga, `BotPlayer`, `INITIAL`), mazzo salvato rifiutato senza riga, sconfitta del tutorial non
  valida; `gioca` su un pacchetto con `Mazzo` dà a Spazienzio le 10 carte della lista e a Mara lo starter intero.
- `CareerPlayabilityTest`, `CareerPackageReaderTest`, `CareerFactsTest`, `CareerOutcomeTest`, `CareerServiceTest`, `EconomyRewardsTest`:
  conformità e forma di `Mazzo`, prima vittoria senza ripetizione nel tutorial, eccezione di validità, DC39, riga valida del tutorial
  con i soli fatti. Attese di versione 2.7/1.0.8 in `MatchArchiveTest` e negli script di F1.
- **Mutazioni 8 su 8 uccise** (applicate e ripristinate byte per byte): computer a Normale nel tutorial; mazzo salvato accettato nel
  tutorial; carta non regolare accettata in una lista; carriera non giocabile aperta (DC39); scala alla vittoria del tutorial; ripetizione
  scritta nel tutorial; vittoria del tutorial sotto i 3 turni valida; vittoria a Facile valida fuori dal tutorial. Log `%TEMP%\ca1m-mut-M*.log`.

## Verifiche

Una alla volta, nessun altro processo `java` o `node` in corsa; righe «Sempre» comprese.

- `python scripts/check-rules.py`: verde. `python scripts/check-links.py`: 578 file, 0 link rotti. `git diff --check` (PDF esclusi): pulito.
- `./scripts/build.ps1 -Task Test -Offline`: verde; server 1.705 prove, 0 fallite, 25 saltate; client 62 su 62 (log `%TEMP%\ca1m-v-test.log`).
- `./scripts/build.ps1 -Task TestServerContext -Offline`: 1.938 prove, **1 rossa, noto, voce R36** (stessa prova e riga, «array lengths
  differ, expected: <1007> but was: <1019>»), non rilanciata; `CareerContextTest` 3 su 3, `CareerMatchesTest` 7 su 7, `CareerFactsTest`
  11 su 11 e tutte le `Economy*Test` del contesto verdi (36 su 36), nella stessa corsa (log `%TEMP%\ca1m-v-context.log`).
- `python scripts/verify-match-manifests.py`: `allChecks` PASS.
- Mirate: `Career*Test`, `Economy*Test`, `QuickStartersTest`, `ComLevelFactoryTest`, `CareerMazzoFactoryTest`: 111 su 111.
- `./tools/carriere/run.ps1 -Task Test` 73 su 73 e `-Task Check` verde (pacchetti invariati); `./prototipi/carriere/run.ps1 -Task Test`
  107 su 107.
- Jar rifatto (`-Task Server -Offline`), poi `./client-web/run.ps1 -Task VerifyCareers`: verde, sei viste, server 13 controlli. La prima
  corsa, avviata da uno script con `*>`, si era fermata sull'avviso di vite su stderr (insidia nota di PowerShell); rilanciata senza
  reindirizzamento in PowerShell.
- Dopo `Test` e il contesto è cambiato solo un commento javadoc in `CareerMatches` (riga spezzata); il jar e `VerifyCareers` lo comprendono.

## Rossi

- **R36** in `TestServerContext`, firma uguale a quella del [registro](../rossi-noti.md): «noto, voce R36». Nessun rosso nuovo.

## Non verificato

- Il rifiuto del mazzo salvato su un posto con `Mazzo` fuori dal tutorial: nel tutorial scatta prima il rifiuto del tutorial, e nessuna
  carriera vera ha oggi un `Mazzo` sul giocatore fuori dal tutorial; il ramo ha il suo controllo nella fabbrica (provato).
- Uno scenario di `CareerContextTest` con un pacchetto `Mazzo`: il contesto Spring legge i pacchetti del jar, e il tutorial col `Mazzo`
  entra con CA-1b; il percorso è provato da `CareerMatchesTest` con servizi veri.
- `docs/api.md` non dice ancora i rifiuti nuovi (DC39, mazzo salvato nel tutorial): il prompt la limitava a livello e validità.
- `docs/README.md` dice ancora regolamento 2.6 e Set Base 1.0.7: fuori dal perimetro, per la regia.

## Scelte prese

- Liste per starter nel pacchetto (`liste: {starter: {carta: copie}}`), lette dal catalogo M4 per id; controllo con i mazzi del set.
- Pareggi giudicati sul limite alto (prudente); anche sul limite basso la partita 1 dell'ingenuo non passerebbe (0,092 con V5).
- Catalogo: entra solo ciò che ha passato le soglie; le righe delle partite 1 e 3 restano con le liste della proposta.
- Mutazioni sul posto, ripristinate byte per byte, senza rami git (la cartella è condivisa).

## Cosa giudica il proprietario

Se la partita 2 misurata va bene così (Piera senza i colpi grossi); come chiudere partita 1 e FFA (proposta a parte); se perdere il
GARGANTUESCO «da leggere» nella partita 1 è accettabile.

## Domande

1. FFA: `Bersagli` anticipata per i computer del tutorial, o copione?
2. Partita 1: tetto dei pareggi dell'ingenuo, copione, o mazzo corto anche per Mara?
3. Le liste della partita 2 entrano nel pacchetto del tutorial con CA-1b così come sono nel catalogo?

## Revisione della regia

5 dicembre 2026, sui commit da `d2b9799a` a `2594e856`. **Da accettare per quanto consegnato**; lo STOP 4 è legittimo (budget fissato
prima, 112.000 partite su 144.000, misura ferma senza allentare soglie).

- **Perimetro.** Nessun file fuori dal prompt e dall'allargamento alle quattro fabbriche autorizzato dal proprietario; nessun file di
  `model/**` né del caricatore del set: l'identità viva non serve. La condizione dell'allargamento è provata da `CareerMazzoFactoryTest`
  (con uno spy: quick, open, PvP e carriere senza `Mazzo` non chiamano gli overload nuovi).
- **Attesi.** Solo versioni 2.7 e 1.0.8; in `CareerFactsTest` l'elenco dei pacchetti della fixture cresce perché la prova nuova aggiunge
  un pacchetto `tutorial` di prova: nessun atteso allentato.
- **Economia.** La riga valida del tutorial non scrive l'operazione `partita` (niente scala, missioni, settimanale), i fatti restano:
  è DC43 (6). La funzione unica dei turni è provata neutra su 400.000 casi prima di togliere la copia.
- **Misura.** Le liste si scelgono sugli stessi semi su cui si misurano: la stima è un po' ottimista, il rapporto lo dice; la partita 2 ha
  margini ampi. Da tenere presente in CA-1m2 per il tetto della partita 1.
- **Lasciato:** `docs/api.md` non descrive ancora i rifiuti nuovi (DC39, mazzo salvato nel tutorial); entra con CA-1a, che tocca le stesse
  risposte. L'indice è aggiornato dalla regia con questa decisione.

## Decisione del proprietario

5 dicembre 2026, alla regia: «va bene come raccomandi» ([DC44](../../ca-plan.md#decisioni)). **CA-1m accettata** per quanto consegnato,
domande 1–3 come raccomandato: `Bersagli` anticipata per i soli computer del tutorial nella FFA; partita 1 con la lista V5 e il tetto dei
pareggi dell'ingenuo al 12% per la sola partita 1; liste della partita 2 nel pacchetto con CA-1b. Il seguito è CA-1m2. Nessun push.
