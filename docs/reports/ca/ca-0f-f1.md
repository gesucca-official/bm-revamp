# CA-0f, F1 — Motore delle carriere in Java

**Esito: fatto e accettato il 2 dicembre 2026 ([DC16](../../ca-plan.md#decisioni)).** `com.gsc.bm.career` legge i pacchetti (forma 2, formato 0.2, SHA-256 del file; uno non valido si registra nel log e
non si offre, il server parte comunque) e ha il motore del giro e la mappa come funzioni pure su oggetti Jackson immutabili, con la
stessa forma JSON di `Giro` e `Account` del TS. La prova JUnit ripete tutti gli 8 casi delle tracce (550 mosse) con stato intero,
eventi e schermata uguali dopo ogni mossa; prove proprie coprono catena senza starter, `perso`, `achievement` e `uno`. Sette mutazioni
su sette rilevate. Verifiche verdi, salvo un rosso noto del contesto completo (R3). Nessun atteso cambiato; nessuna traccia, nessun pacchetto e nessun file del motore TS toccati.

## Stato del lavoro

- 1 dicembre 2026, diagnosi: letti contratto, DC12–DC14, proposta (§1–§3), F0 «Non verificato», README delle tracce, `motore.ts`,
  `mappa.ts`. Il server è Java 11: niente `record`, quindi classi immutabili con costruttori Jackson.
- Modifica: `com.gsc.bm.career` (lettore, pacchetti all'avvio), `career.model`, `career.engine` (motore e mappa), quattro classi di
  test, `pom.xml`, CONTRIBUTING. Compilazione controllata con il solo `javac`, poi turno Maven dato dal proprietario.
- Verifica: prove delle carriere verdi al primo giro; mutazioni M1–M7 rilevate e ripristinate; verifiche complete (sotto).

## Cosa cambia

| File | Contenuto |
|---|---|
| `career/CareerPackageReader.java` | lettura di un pacchetto da byte: forma 2, formato 0.2 (anche della carriera), id uguale a quello della carriera, versione intera ≥ 1; tipi noti di passo, condizione, riferimento, destinazione e uscita; `inizio` e ogni destinazione verso nodi esistenti, nodi senza doppioni. Errore con il percorso JSON (`$.carriera.nodi[0].passi[0].tipo: passo sconosciuto: danza`). SHA-256 dei byte del file |
| `career/CareerPackages.java` | `@Component`: all'avvio legge `classpath*:careers/*.json` in ordine di nome; un pacchetto non leggibile, non valido o con un id già letto va nel log come `ERROR` e non si offre; `all()`, `get(id)`. Nessuno lo chiama ancora (F2) |
| `career/model/*` | `Carriera`, `Nodo` (uscite come `usciteDi`), `Passo` (una sottoclasse per tipo), `Condizione`, `Rif`, `Destinazione`, `Pacchetto`. Solo ciò che decide il giro: i testi restano nel pacchetto, che il client legge da sé |
| `career/engine/*` | `Stato`, `Giro`, `Account`, `Evento` (JSON del TS), `Vista`, `Motore`, `Mappa`, `Nomi`; `Lavoro` è la copia mutabile su cui lavora una mossa (il `structuredClone` del TS) |
| `server/pom.xml` | risorsa `../tools/carriere/pacchetti/*.json` → `careers/` nel jar; risorsa di test `../tools/carriere/tracce/*.json` → `career-traces/` (più `src/test/resources`, che una `testResources` esplicita deve ripetere) |
| `CONTRIBUTING.md` | il comando della sola prova di conformità |

### Corrispondenza TS → Java

| TS | Java |
|---|---|
| `formato.ts`: `Carriera`, `Nodo`, `usciteDi`, `Passo`, `Partita`, `Catena`, `Scelta`, `Opzione`, `Rif`, `Condizione`, `Destinazione`, `Achievement` | `career.model.Carriera` (+ `Carriera.Achievement`, `nodo(id)`), `Nodo` (+ `Nodo.Uscita`, `uscite`, `uscitaScelta`), `Passo` e `Passo.Testo`/`Regia`/`Sfondo`/`Sprite`/`Effetto`/`Suono`/`Segno`/`Sblocco`/`Achievement`/`Partita`/`Catena`/`GiocatoreCatena`/`Scelta`/`Opzione`, `Rif`, `Condizione`, `Destinazione` |
| `pacchetto.ts`: `Pacchetto`, `sha256` | `career.model.Pacchetto`, `CareerPackageReader.sha256` (dei byte del file, non del JSON canonico) |
| `nomi.ts`: `slug`, `idFinale` | `engine.Nomi.slug`, `Nomi.idFinale` |
| `motore.ts`: `Giro`, `Account`, `Stato`, `Evento`, `Vista`, `Finale` | `engine.Giro` (+ `Scena`, `Nuovi`, `Catena`), `Account`, `Stato`, `Evento`, `Vista` (+ `Vista.Finale`) |
| `nuovoAccount`, `nuovoGiro`, `completa`, `finali`, `nodo` | `Account.nuovo`, `Motore.nuovoGiro`, `Motore.completa`, `Motore.finali`, `Carriera.nodo` |
| `valuta`, `risolvi`, `daScegliere`, `giocatoriCatena`, `nuovaCatena`, `avversari`, `visibile`, `vista`, `sblocchiDopo` | metodi omonimi di `Motore` (`nuovaCatena` è `Lavoro.CatenaM.nuova`) |
| `copia`, `aggiungi`, `applica`, `sblocca`, `ottieni`, `controllaAchievement`, `assesta`, `esci`, `fatto`, `battutaDiCatena` | `new Lavoro(s)` / `Lavoro.stato()`, `Lavoro.aggiungi`, metodi privati omonimi di `Motore` |
| `ottieniAchievement`, `entra`, `entrabile`, `avanti`, `salta`, `scegli`, `scegliGiocatore`, `scegliCatena`, `vinci`, `perdi`, `ritenta` | metodi pubblici omonimi di `Motore`, che restituiscono `Motore.Risultato` (stato, eventi) o lanciano `Motore.MossaRifiutata` |
| `indizio`, `conNome` | non portati: testo da mostrare, del client |
| `mappa.ts`: `Arco`, `Casella`, `idCasellaFine`, `caselle`, `archi`, `disposizione`, `StatoNodo`/`NodoMappa`, `statiMappa` | `engine.Mappa` con le classi e i metodi omonimi (`Mappa.Posizione`, `Mappa.Disposizione`) |
| `tests/riproduci.ts`: `applica`, `schermata` | `CareerTestSupport.applica`, `CareerTestSupport.schermata` |

## Prove

| Classe | Prove | Che cosa |
|---|---|---|
| `CareerConformanceTest` | 9 | le tre tracce sono della versione dei pacchetti del jar; un test dinamico per caso (8): ogni mossa dà stato intero, eventi in ordine e schermata del file; le rifiutate lanciano `MossaRifiutata`; lo stato di partenza non cambia; lo stato scritto dal TS si rilegge uguale. `scelto` nullo e assente si equivalgono (README delle tracce) |
| `CareerEngineTest` | 6 | carriera finta: catena con chi ha preso lo starter **in questo giro** (B fuori al secondo giro anche se l'account ce l'ha, D mai; di nuovo dentro al terzo senza un secondo evento `sblocco`), battuta prima del duello, sconfitta in catena; `perso` (opzioni e achievement con «quando»), `tutti`, `uno` (vero per il segno, per l'achievement, falso se nessuna), `non`, elenchi vuoti; immutabilità; forma JSON dello stato e `completa` |
| `CareerPackageReaderTest` | 3 | i pacchetti del jar sono quelli di `tools/carriere/pacchetti` con la loro impronta; pacchetti rotti, di forma o formato sconosciuti, con un passo sconosciuto, un nodo che non c'è o un id doppio non si offrono e gli altri sì; i messaggi dicono dove |
| `CareerMapTest` | 2 | la mappa Java è quella del TS: impronta del JSON canonico di caselle, archi e disposizione di ogni carriera e degli stati della mappa dopo ogni mossa accettata delle tracce (1+1 per carriera), più la disposizione della «prova» scritta per esteso |

Conteggi del server (`Test -Offline`): **prima 1570** test, 23 saltati; **dopo 1590**, 23 saltati, 0 falliti (+20, tutti in
`com.gsc.bm.career`; il «prima» è il totale meno le 20 nuove, non toccando altre prove). Client di debug: 62 su 62.

### Mutazioni

Sette mutazioni di `Motore.java`, applicate una alla volta da uno script in `%TEMP%` e ripristinate (file identico, controllato):

| | Mutazione | Fallisce |
|---|---|---|
| M1 | in catena lo starter si guarda sull'account invece che fra i presi nel giro | `CareerEngineTest` (catena) |
| M2 | `perso` letto su `vinti` | `CareerEngineTest`, 3 prove |
| M3 | `uno` valutato come `tutti` | `CareerEngineTest`, 3 prove |
| M4 | ritento a turno spostato di uno (`tentativi` senza −1) | conformità, 3 casi |
| M5 | il ritorno alla scelta non salta le partite | conformità, 7 casi su 8 |
| M6 | `salta` su una schermata non di testo rifiutato invece che senza effetto | conformità («prova», caso 4) e `CareerEngineTest` |
| M7 | uscendo dal nodo la catena in corso resta nello stato | conformità (principale) |

M1–M3 le prendono solo le prove proprie: sono le parti che le tracce non coprono (F0, «Non verificato»).

## Verifiche

| Verifica | Esito |
|---|---|
| `git diff --check` | pulito |
| `python scripts/check-links.py` | 22 link rotti, gli stessi noti; nessuno nuovo |
| `python scripts/check-rules.py` | verde |
| `./scripts/build.ps1 -Task Test -Offline` | verde: server 1590 (23 saltati), client 62 |
| `./scripts/build.ps1 -Task TestServerContext -Offline` | 1799 test, 23 saltati, **1 fallito: noto, voce R3** (`QuickDuelCliTest.aBaseAndAnAdvancedHumanPlayTheirOwnStarters`, «Event timeout» della CLI); il server parte e legge i tre pacchetti a ogni contesto |
| `python scripts/verify-match-manifests.py` | `allChecks: PASS` |
| `./tools/carriere/run.ps1 -Task Check` | verde: 3 pacchetti, 0 errori; restano i 2 avvisi noti degli starter (Sergio, Duccio) |
| sola prova di conformità (comando di CONTRIBUTING) | 9 test, verde |

Turno delle verifiche esclusive dato dal proprietario in sessione («Sì, parti ora»). Log in `%TEMP%\ca0f-f1-*.log`.

## Rossi

Uno, **noto, voce R3** del [registro](../rossi-noti.md): `QuickDuelCliTest` nel contesto completo, «Event timeout» della CLI di
client-debug, stessa verifica e stessa firma; non riprovato, come dice il contratto. Il blocco non tocca partite, CLI né WebSocket.

## Non verificato

- **Impronte della mappa.** Gli attesi di `CareerMapTest` sono SHA-256 calcolati una volta con `mappa.ts` (Node 24 dello strumento) da
  uno script in `%TEMP%`, non nel repository: una versione nuova di un pacchetto o tracce nuove le cambiano, e chi lo fa deve
  ricalcolarle con il TS (lo dice il commento della classe). La conformità del giro non ha questo problema: legge le tracce.
- **Lettore.** Non rifà la validità completa dello strumento (`valida.ts`: cast, espressioni, grafo): controlla solo la forma su cui il
  motore conta. Un pacchetto lo scrive lo strumento, che la controlla prima.
- Una traccia che faccia fallire il motore per una carriera rotta (nodo finito senza uscita) darebbe `IllegalStateException`, non
  `MossaRifiutata`: nessuna traccia lo fa, ed è giusto che non sia una mossa rifiutata.
- Il TS che rilegge uno stato scritto da Java non è provato con il motore TS; lo è l'uguaglianza dei due JSON (a parte `scelto` nullo,
  che Java non scrive e il TS tratta come assente).

## Scelte prese

1. **Classi immutabili, non `record`:** il server è Java 11 (`java.version` nel `pom.xml`); cambiarlo non era di questo blocco. Gli
   elenchi e le mappe dello stato sono copie non modificabili, quindi il motore non può toccare lo stato che riceve.
2. **Nomi del dominio in italiano** come nel TS (`Giro`, `Motore.entra`…) per una corrispondenza uno a uno; in inglese le classi di
   infrastruttura (`CareerPackages`, `CareerPackageReader`) e i commenti, come il resto del server.
3. **Lettore a mano sull'albero Jackson** invece del polimorfismo per deduzione: messaggi con il percorso e un tipo sconosciuto è un
   errore (il TS tratterebbe una condizione sconosciuta come `finale`).
4. **Pacchetti letti all'avvio** da un `@Component`, solo con righe di log: così `TestServerContext` prova che il server parte con i
   pacchetti veri. Nessun servizio, API o tabella.
5. **`scelto` scritto solo se ha un valore** (`catena` solo dentro una catena), come lo stato appena creato dal TS.
6. **La «prova» è nel jar** con gli altri pacchetti: DC12 la esclude dalla build degli amici del client; il server la usa in F2 per lo
   scenario di contesto (vedi domanda 1).
7. **Ho portato anche `mappa.ts`**, come chiede il prompt, con la prova per impronte descritta sopra.
8. Una mossa rifiutata lancia `MossaRifiutata` e la prova di conformità richiede quella, non un errore qualsiasi.

## Cosa giudica il proprietario

Niente da guardare o giocare: il motore non è ancora usato dal server.

## Domande

1. **La «prova» nel jar.** Il server offre anche il pacchetto «prova» (lo vuole lo scenario di F2). **Raccomando:** tenerlo e decidere in
   F2 se il server lo nasconde fuori dal profilo di sviluppo, come il client lo tiene fuori dalla build degli amici.
2. **Impronte della mappa.** Va bene che `CareerMapTest` si aggiorni a mano (con il TS) quando cambia un pacchetto? **Raccomando:** sì
   fino a F4; se pesa, lo strumento può scrivere un file di attesi della mappa accanto alle tracce, in un blocco degli strumenti.
3. **Tabella delle aree.** Il motore Java ora legge `tools/carriere/pacchetti` e `tracce`: un cambio lì dovrebbe far girare anche le
   prove delle carriere del server. **Raccomando:** aggiungerlo alla riga «Carriere» (fuori dal mio perimetro).

## Decisione del proprietario

2 dicembre 2026, sulla revisione della regia: «Sì, accetta». Domande 1, 2 e 3 come raccomandato; la riga della tabella delle aree la
scrive la regia. La regia ha rifatto strumento `Test` (67/67) e `Check`, link e regole, letto `pom.xml` e `CareerPackages` e controllato
che modello, servizi, API, risorse del server, regolamento e set non siano cambiati. Non ha rifatto le verifiche Maven, esclusive.
