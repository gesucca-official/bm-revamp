# CA-0f, F2 — Giro salvato sul server

**Esito: fatto e accettato il 2 dicembre 2026 ([DC19](../../ca-plan.md#decisioni)).** Il server salva il giro delle carriere per account (V005), lo espone con tre comandi STOMP e
decide ogni mossa col motore di F1; una richiesta vecchia o doppia è un conflitto e non cambia nulla. Lo scenario di contesto gioca la
«prova» sugli endpoint veri fino al finale, con gli esiti iniettati dal servizio, e la ritrova identica dopo due riavvii del server sullo
stesso database. Otto mutazioni su otto rilevate. **Due rossi, nessuno del blocco:** uno nel contesto completo e uno in
`VerifyLifecycle` 1366×768, entrambi **preesistenti e nuovi per il registro** (riprodotti sulla base). Le due righe del registro sono proposte sotto: `rossi-noti.md` è fuori dal perimetro.

## Stato del lavoro

- 2 dicembre 2026, diagnosi: letti contratto, DC12–DC17, proposta (§1–§4, §7, §8), rapporto di F1, modelli esistenti.
- Modifica: V005, repository, `CareerService`, `Ripresa`, `CareerController`, `DestinationPolicy`, proprietà della «prova», test, documenti.
  Compilazione col solo `javac` in attesa del turno.
- Verifica: turno dato dal proprietario («Sì, il turno è tuo»); verifiche, mutazioni e diagnosi dei due rossi sulla base `6188081`.

## Cosa cambia

| File | Contenuto |
|---|---|
| `db/application/V005__careers.sql`, `ApplicationDatabase` | `CAR001_PROGRESS` e `CAR002_MATCHES` come §4 (la seconda vuota fino a F3); un database gestito a V005 senza le tabelle è rifiutato |
| `CareerProgressRecord`, `CareerProgressRepository` | una riga per account e carriera; creazione senza sovrascrittura; sostituzione in una sola istruzione `UPDATE … WHERE N_REVISION=?` |
| `career/CareerService` | elenco, apertura, azione con revisione, `esito` (solo dal server). Le azioni malformate, `vinci` e `perdi` sono `richiesta`; gli achievement dell'interfaccia solo da un elenco (`al-suo-posto`) |
| `career/engine/Ripresa` | versione salita (§3). In `Motore` `assesta` e `Modo` diventano visibili nel package: nessun'altra riga del motore cambia |
| `api/ws/CareerController`, `DestinationPolicy` | `/app/career/list`, `/app/career/{id}/open`, `/app/career/{id}/act`; risposte su `/user/queue/career/list` e `/user/queue/career/state`; tutto il resto rifiutato, niente `/play` |
| `application-local.yml`, `application-test.yml` | `app.careers.prova-visible: true`; senza la proprietà la «prova» non c'è nell'elenco e `open` e `act` rispondono come per una carriera che non esiste |
| `docs/api.md`, `CONTRIBUTING.md` | sezione «Carriere»; comando dello scenario |

## Attesi cambiati

Solo il conteggio delle migrazioni, **da 4 a 5**, per [DC17](../../ca-plan.md#decisioni) (3): `ApplicationSchemaTest`, `SetBaseDecksMigrationTest`
(due volte), `MatchArchiveRecoveryTest`, `MatchArchiveTest`. Nessun altro atteso, soglia o limite.

## Prove

| Classe | Prove | Che cosa |
|---|---|---|
| `CareerMigrationTest` | 1 | da un database V004 con righe in ogni tabella: contenuti e impronte delle migrazioni invariati, tabelle nuove vuote, chiave esterna sull'account, riapertura senza effetti |
| `CareerServiceTest` | 13 | elenco e visibilità nei due stati e nei profili; una riga per account e carriera; revisione vecchia, doppia, futura e sei richieste insieme; 17 azioni malformate e gli esiti rifiutati su una partita vera; achievement; versione salita: nodo, schermata di sconfitta, nodo sparito, giro nuovo, destinazione non più entrabile, mappa, giro finito |
| `DestinationPolicyTest` | +2 | le cinque destinazioni aperte; 20 comandi e 7 sottoscrizioni rifiutati; utente non autenticato |
| `CareerContextTest` | 2 | la prima traccia della «prova» (43 mosse) via STOMP con stato ed eventi uguali, ogni azione ripetuta è un conflitto, `vinci`/`perdi` dal client rifiutati, riavvio a metà e alla fine, account separati; proprietà spenta e richieste malformate |

Mutazioni (evidenza in [mutazioni.json](ca-0f-f2/mutazioni.json), file ripristinati byte per byte): confronto della revisione (M1),
revisione nella scrittura (M2), azione su una versione vecchia (M3), visibilità (M4), `vinci` accettato (M5), achievement liberi (M6),
ripresa dal passo salvato (M7), destinazione non entrabile (M8). **8 su 8 rilevate.**

## Verifiche

| Verifica | Esito |
|---|---|
| `git diff --check`, `check-links.py`, `check-rules.py` | puliti e verdi |
| `./scripts/build.ps1 -Task Test -Offline` | verde: server 1606, 23 saltati (1590 + 16); client di debug 62 |
| `-Dtest=Career*Test` (con contesto, destinazioni e migrazioni) | verde, 66 |
| `./scripts/build.ps1 -Task TestServerContext -Offline` | 1817, 23 saltati, **1 fallito: rosso A** (sotto) |
| `python scripts/verify-match-manifests.py` | `allChecks: PASS` |
| jar rifatto; client `Test`, `Build`, `Size` (`BM_OUT`) | verdi: 447 test; `limitsPass` e `ceilingsPass` veri, 2.935.546 byte gzip |
| `VerifyDecks` 1366×768 e 844×390, `VerifyLifecycle` 844×390 | verdi |
| `VerifyLifecycle` 1366×768 | **primo giro rosso (rosso B)**; dopo la diagnosi, un solo giro dichiarato: verde |

Log in `%TEMP%\ca0f-f2-*.log` e `%TEMP%\ca0f-f2-client`.

## Rossi

- **A, nuovo e preesistente.** `QuickDuelCliTest.aBaseAndAnAdvancedHumanPlayTheirOwnStarters`, «every human has a move to play»: la firma non è
  quella di R3. **Base** `6188081` in una copia esportata, prova ripetuta 30 volte con la mano stampata: stesso messaggio 1 volta su 30. Causa:
  `cli-quick-duel-test.cjs` manda sempre `choices: null`, quindi con una mano in cui ogni carta ammessa chiede uno scarto il server rifiuta
  tutto («Discard required»); gli starter e le mani sono casuali. Altre 25 ripetizioni cadono con «Event timeout», la firma di R3 (ripetere la
  prova sugli stessi account ne altera la frequenza: non è una misura).
- **B, nuovo e preesistente.** `VerifyLifecycle` 1366×768, `TimeoutError` su `.clock:not(.away)` (`verify-lifecycle.mjs:127`): `clockText` conta
  l'orologio e poi ne legge il testo, ma dopo la propria mossa il client lo toglie entro 250 ms (`table.tsx`). **Base** (jar di `6188081`): giro
  normale verde; con 400 ms fra conteggio e lettura, iniettati da fuori, **stessa firma alla stessa riga**. Il client non è cambiato in questo blocco.

Righe proposte per il [registro](../rossi-noti.md):

| Verifica | Firma | Attribuzione |
|---|---|---|
| `TestServerContext` | `QuickDuelCliTest.aBaseAndAnAdvancedHumanPlayTheirOwnStarters`: «every human has a move to play» | Strumento: lo script non propone lo scarto; dipende dalla mano estratta |
| `VerifyLifecycle` 1366×768 | `TimeoutError` su `.clock:not(.away)` in `clockText`, riga 127 | Strumento: corsa fra conteggio e lettura dell'orologio che sparisce |

## Non verificato

- Due **server insieme** sullo stesso database non sono uno scenario del progetto; la concorrenza è provata fra richieste dello stesso processo.
- **Versione salita** provata con pacchetti della «prova» modificati, non con una storia vera che perda un nodo.
- `CAR002_MATCHES`: solo la tabella; i valori ammessi di esito e validità li fissa F3.

## Scelte prese

1. **`state` non manda il pacchetto** ma id, versione e impronta: il client lo ha dalla build (§7 ammette entrambe).
2. **Conta anche l'impronta**, non solo la versione: un pacchetto cambiato a parità di versione segue la stessa strada, perché lo stato
   potrebbe non valere più. Un'azione su un giro di un'altra versione è un conflitto; lo porta avanti solo `open`.
3. **Versione salita:** lo sfondo salvato resta e gli sprite si tolgono (il primo passo del nodo rimette la scena); nessun nodo si aggiunge a visti o
   esplorati; un giro finito resta finito; «valida» è una destinazione che esiste, e almeno una dev'essere entrabile.
4. **Nodo sparito:** dentro un nodo il motore svuota le destinazioni salvate, quindi la regola di §3 porta quasi sempre a un giro nuovo. Attuata alla
   lettera, senza ricostruire destinazioni.
5. **Un achievement dell'interfaccia** non passa dal controllo dei «quando», come nel TS.
6. **Ogni azione accettata alza la revisione**, anche una lecita senza effetto (`salta` su una partita).
7. «Ultima partita» di §7 non è in `state`: nasce con CAR002 in F3.
8. Lo scenario di contesto avvia da sé i server (non `@SpringBootTest`), per riavviarli sullo stesso file.
9. La proprietà non è nei metadati di configurazione (`META-INF`): fuori dal perimetro, serve solo all'editor.

## Cosa serve a F3

- **Personaggio → starter.** `cast.json` ha il legame (F0) ma il jar non lo contiene: il pacchetto non lo porta. Via più semplice: aggiungere
  `tools/carriere/cast.json` alle risorse in `pom.xml` e leggerlo all'avvio come i pacchetti, solo `id` e `starter`, con un errore nel log
  se uno starter non è fra quelli vivi. L'alternativa, scriverlo nei pacchetti, ne cambia forma, versioni e impronte. `pom.xml` va nel perimetro di F3.
- **`CareerService.esito`** è il punto da chiamare alla fine della partita; chiede la revisione: F3 decide se la partita la ricorda in CAR002 o se il
  giro si blocca durante la partita (oggi `nuovoGiro` è lecito anche su una schermata di partita).
- «Giocabile o motivo» nell'elenco (DC17 (5)), `/play` in `DestinationPolicy`, `ultima partita` in `state`, i valori di CAR002.
- **EC-1 può avviare la sua proposta dopo l'accettazione di F2.**

## Cosa giudica il proprietario

Niente da guardare: il client non usa ancora questi comandi.

## Domande

1. **Righe A e B nel registro dei rossi.** Le scrive la regia? **Raccomando:** sì, e la correzione dei due strumenti in un blocco breve.
2. **Profilo dell'istanza degli amici.** Il profilo predefinito del server è `local`: un'istanza avviata senza sceglierne un altro mostra la
   «prova». Il profilo `online` già previsto da [DE-1b](../../de-plan.md) la nasconde da sé. **Raccomando:** che DE-1b lo provi.

## Decisione del proprietario

2 dicembre 2026, sulla revisione della regia: «Sì, accetta così». Domande 1 e 2 come raccomandato, con la correzione dei due strumenti dopo la
chiusura di SB-33. La regia ha letto il codice di `server/src/main`, i diff degli attesi e della configurazione, e rifatto le prove delle carriere
(contesto compreso), delle destinazioni, dello schema e della migrazione dei mazzi (47/47), link e regole. Non ha rifatto `Test` e
`TestServerContext` interi (`MatchArchiveTest` e `MatchArchiveRecoveryTest` letti solo nel diff), manifest, jar, Playwright, mutazioni né i due rossi sulla base.
