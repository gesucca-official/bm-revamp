# SB-30b — V2: Difficile e Maestro nella partita viva

Blocco del 1 dicembre 2026, su R01 e R03 del regolamento 2.4 e su [D85](../../set-base-decisioni.md#decisioni-del-proprietario),
D229, D231, D232, D233; piano nel §4 della [ripresa](../../design/set-base/sb-30b-ripresa.md#4-piano-aggiornato-sostituisce-56-del-progetto)
(riga V2). Modello: [SB-30a B2](sb-30a-report.md#b2--server).

## Stato per tappe

- Base `10ef544` (main, un commit di documenti EC-0 sopra `0728056`); `git fetch` fatto, nessun file del server cambiato da altri.
- Progetto (passo 1): scritto qui sotto prima di ogni riga di codice. Nessuno dei tre STOP scatta: si prosegue.
- Modifica (passo 2): codice e test scritti, suite completa verde (1.567 test, client 54/54). Trovato che la lista delle misure
  di B6 per Celestina ha 19 regolari invece di 20 («Liste delle misure»).
- Mutazioni e verifiche: 8 mutanti su 8 rilevati; passo 0 e banco vivo identici; contesto Spring col solo rosso noto R3; tetto
  dei 2 s rispettato con 8 e 16 partite (massimo 914 ms). **Consegnata; accettata il 1 dicembre 2026 ([D234](../../set-base-decisioni.md#decisioni-del-proprietario)), domande 1–7 come raccomandato dalla regia.**

## Progetto (passo 1)

### (a) Serializzazione

La partita viva si copia per serializzazione a ogni comando (`GameSessionServiceImpl.copy`; `restoreFrom` dopo un guasto); il
catalogo del testo delle carte non è serializzabile. Come D229 (4):

- Il computer Difficile o Maestro resta un `BotPlayer` col livello; la sua politica è un **`LivePolicy`** (nuovo, `Serializable`)
  con livello, personaggio, nome d'archivio e, per il Maestro, la sua **`PublicMemory`**. La politica vera è `transient`: dopo
  una copia manca, e `choose` senza aggancio è un errore esplicito, mai una scelta diversa.
- `ComPolicies` riceve all'avvio dal set vivo il catalogo di **tutte** le carte (serve per i mazzi personalizzati) e le liste
  pubbliche; `ComPolicies.attach` ricrea la politica coi parametri di B6 (D231 (1)): Difficile
  `DifficilePolicy(SoughtHitPolicy(<stile>, ALWAYS), catalogo, Weights.LIVE)`, Maestro con *N* = 50, *H* = 3, `Weights.LIVE`,
  miscela 1,1,1 e la memoria del `LivePolicy`. Stesso involucro dello stile delle misure (`sim/Levels`).
- Il servizio chiama `PlayerFactoryService.attachComputers(game, limite)` (default vuoto: il profilo `bozza` non cambia) alla
  creazione, dopo ogni `restoreFrom` e sulla copia su cui il Maestro pensa.
- Facile e Normale come oggi: politica serializzabile, nessun aggancio.

### (b) Il Maestro pensa fuori dal lock

Oggi i computer scelgono in `Game.isReadyToResolveMoves`, dentro `submitMoveToGame`, `synchronized`.

- **In linea restano** Facile e Normale (identici byte per byte: stesso punto, generatore, eventi) e Difficile (circa 1 ms per
  decisione, B5b2; R03: «senza attesa»).
- **Il Maestro vivo no:** `ComPlayer.choosesInline()` vero per tutti, falso in `BotPlayer` solo col livello `MAESTRO`; le
  misure creano il Maestro senza livello e non cambiano.
- **Avvio:** a ogni stato confermato (fine di `newGame`, di ogni invio, di un forfait, dopo un ripristino), sotto lock, per ogni
  Maestro non eliminato, senza mossa e senza pensiero in corso: **un seme** dal generatore del giocatore vivo, **una copia**
  della partita, un biglietto (partita, giocatore, turno, seme, istante), lavoro all'esecutore. L'invio dell'umano ritorna subito.
- **Pensiero (senza lock):** sulla copia, politica agganciata, scelta con `Random(seme)` dalla sola vista.
- **Invio (sotto lock, stesso percorso validato):** il biglietto deve essere quello in corso; la partita deve esistere, non
  finita, giocatore non eliminato, stesso turno, nessuna sua mossa. Altrimenti si scarta (finita, scaduta, rimossa, vecchia).
  Se valido, la memoria della copia sostituisce quella viva e la mossa passa per lo stesso corpo di `submitMoveToGame`:
  `expireDue`, `Game.submitMove` (con `Move.isValidFor`), risoluzione, ripristino in caso di guasto, registro, archivio,
  `/topic/game/{id}/update`.
- **Mai due volte:** un biglietto per posto, controllo di biglietto, turno e mossa presentata; il motore rifiuta comunque un
  secondo invio (R03).
- **Archivio:** niente `MOVE_ACCEPTED` (riservato alla «scelta umana»); la mossa compare fra le automatiche di `ROUND_READY`;
  `COMMAND_COMMITTED` come ogni comando; riga «auto submit Move» nel registro del turno.
- **Turno 1:** il Maestro pensa all'apertura di ogni turno, turno 1 compreso, anche prima dell'invio umano (domanda 2).
- **Guasto della decisione:** errore nel log e mossa vuota, perché la partita non resti ferma (domanda 3).

### (c) Tempo

- **Limite acceso** di 800 ms (`MaestroPolicy.LIVE_LIMIT_NANOS`, B5c), controllato prima di ogni mondo e **contato
  dall'apertura del biglietto**: coda e copia si tolgono (`thinkingLimit`, almeno 1 ns). Scaduto prima del primo mondo, gioca la
  scelta del Normale (D229). Un mondo costa circa 2 ms: lo sforamento è un mondo più l'invio.
- **Esecutore:** `max(1, min(8, processori / 2))` thread demoni, coda illimitata, chiuso alla fermata del contesto. Con più
  decisioni che thread, quelle in coda giocano con meno mondi: il tetto regge, la forza cala sotto carico.

### (d) Liste pubbliche per posto

- `WorldSampler` riceve una mappa **per posto**, con la precedenza sulla lista per personaggio; senza, tutto come prima (misure
  e test di B5c e B6 non la passano). Nell'open il computer ha la lista del suo starter e l'umano quella del mazzo personalizzato,
  anche con lo stesso personaggio. Quale posto è personalizzato si legge dalla modalità (pubblica): nell'`open1vCom` il posto
  umano.
- **Mazzo personalizzato, solo dati pubblici (D232 (6)):** la basic; le bound solo se il personaggio ne ha esattamente due (nel
  Set Base nessuno: tutti ne hanno almeno tre); nessuna last resort. Entrano poi solo carte viste da quel posto: bound giocate
  (restano in mano), last resort giocata, regolari viste come in B5c.

### (e) Archivio

`INITIAL.configuration.computers` ha già `level` e `policy` (SB-30a): `DifficilePolicy(SoughtHitPolicy(ALWAYS,<stile>))` e
`MaestroPolicy(SoughtHitPolicy(ALWAYS,<stile>), N=50, H=3)`, nomi presi senza agganciare la politica.

### (f) «Sta pensando»

Nulla di nuovo dal server: dopo il proprio invio la vista ha `pendingMove` e il turno non avanza finché non arriva
`/topic/game/{id}/update`. Se il Maestro ha già presentato, l'invio umano risolve subito. Unico vuoto: dopo `resume` la vista
non dice il livello (domanda 5).

### STOP

Nessuno scatta: Facile e Normale non cambiano (prova d'identità); protocollo solo additivo (due valori in più per `level`);
nessuna regola da cambiare (R01 e R03 2.4 bastano; l'istante del turno 1 è la domanda 2).

## Cosa è cambiato

- `ComLevel`: quattro livelli offerti, solo il nome esatto; `LivePolicy` nuovo; `ComPolicies`: Difficile e Maestro, `attach`,
  `seatLists`, `customList`.
- `MaestroPolicy`: costruttore vivo (liste per posto, memoria data, limite); quelli di B5c e B6 delegano con mappa vuota e
  memoria nuova. `WorldSampler`: mappa per posto; bound e last resort viste solo per le liste personalizzate. Decisione e
  parametri invariati.
- `ComPlayer`/`BotPlayer.choosesInline()` e il salto in `Game`; `PlayerFactoryService.attachComputers` e, nella fabbrica viva,
  catalogo e liste dal set vivo; `GameSessionServiceImpl`: aggancio, pensiero del Maestro (biglietti, `commitThinking`,
  `thinkingLimit`, `DisposableBean`), `MOVE_ACCEPTED` solo per l'umano.
- `docs/api.md`: valori dell'header `level` e attesa del Maestro.
- Test nuovi: `MaestroThinkingTest` (10), `MaestroLoadTest`, `LiveSeatListsTest` (4), `LiveLevelInputsTest`; estesi
  `LiveNoHiddenInformationTest`, `MatchArchiveTest`, `ComLevelContextTest`, `ComLevelFactoryTest`.

## Attesi cambiati

Tutti deliberati, da R01 e R03 2.4 e D233 (3): `DIFFICILE` e `MAESTRO` non sono più riservati.

| Test | Prima | Ora |
|---|---|---|
| `ComLevelFactoryTest` | `DIFFICILE`, `MAESTRO` rifiutati da `parse`, `policyFor`, `craftComPlayer`; messaggio «FACILE, NORMALE» | quattro livelli costruiti (nomi, `LivePolicy`, *N* = 50, *H* = 3, 800 ms); rifiutati solo nomi non esatti; messaggio coi quattro nomi |
| `ComLevelContextTest` | join `DIFFICILE` o `MAESTRO` rifiutati | join quick e open ai quattro livelli; rifiutati `difficile`, `Maestro`, ` MAESTRO` e i valori di prima; Maestro che presenta entro 2 s |
| `MaestroSourceTest`, `DifficilePolicyTest` | tipi permessi nel pacchetto `bot` | più `LivePolicy` |

Nessun atteso di Facile, Normale, misure, banco o archivio è cambiato.

## Tempo sotto carico

`MaestroLoadTest`: partite contro il Maestro sullo stesso servizio, metà quick e metà open, esecutore vero (8 thread, 32
processori), limite acceso, umani che rispondono subito. Tempo dall'apertura del biglietto all'invio confermato.

| Corsa | Decisioni | P50 | P90 | Massimo | > 800 ms | > 1 s |
|---|---|---|---|---|---|---|
| 8 partite ([carico-8.json](sb-30b-v2/carico-8.json)) | 58 | 255 ms | 637 ms | 855 ms | 3 | 0 |
| 16 partite ([carico-16.json](sb-30b-v2/carico-16.json)) | 126 | 453 ms | 833 ms | 914 ms | 17 | 0 |
| 8 partite, nella suite | 60 | 156 ms | 223 ms | 285 ms | 0 | 0 |

Tutte le decisioni inviate. Oltre gli 800 ms si va solo dell'ultimo mondo e dell'invio; R03 chiede 2 s, il test fallisce oltre.

## Mutazioni

Otto mutanti ([mutate.py](sb-30b-v2/mutate.py), [mutazioni.json](sb-30b-v2/mutazioni.json)), ciascuno compilato in
`target/classes` dopo gli originali, poi `surefire:test` dei cinque test di V2; originali ricompilati alla fine e verdi.
**Tutti rilevati** (259 s).

| Mutante | Rilevato da |
|---|---|
| M1 il Maestro sceglie in linea | `ComLevelFactoryTest`, `LiveNoHiddenInformationTest`, sei di `MaestroThinkingTest` |
| M2 nessun controllo del biglietto | `noMoveIsSubmittedTwice` |
| M3 due pensieri insieme per un posto | `noMoveIsSubmittedTwice`, test dei livelli |
| M4 memoria della copia non adottata | `LiveNoHiddenInformationTest`, test della memoria |
| M5 limite che ignora la coda | `theTimeLimitCountsFromTheMomentTheMatchAsks` |
| M6 liste che ignorano il posto personalizzato | test dello specchio dell'open |
| M7 mazzo personalizzato con tre bound | tre di `LiveSeatListsTest`, due di `MaestroThinkingTest` |
| M8 bound viste ignorate | `aCustomDeckGainsOnlyWhatIsSeen` |

Due correzioni dei test prima della corsa finale: M2 sopravviveva (senza biglietto un pensiero vecchio cancellava quello in
corso e ne apriva un secondo), ora `noMoveIsSubmittedTwice` prova quel caso; con M1 la raccolta delle posizioni del Maestro
giocava senza fine, ora si ferma con un errore dopo 40 partite (ne servono circa 6).

## Identità

[identita.json](sb-30b-v2/identita.json), codice nuovo contro le impronte accettate in B6 e V1: passo 0 (bozza 1.5, braccio B,
8.640 partite) **identico per impronta**, `draft.json` `e38405a2…`, `matrix.json` `dc388578…`, `observations.json`
`0d6b9e4e…`, `deck-observations.json` `95ec1457…`; banco vivo (480.000 partite) **byte per byte**, `final-live.json`
`ca131721…`, `final-live.md` `16d3bde4…`.

## Verifiche

| Verifica | Esito |
|---|---|
| `build.ps1 -Task Test -Offline` | verde: 1.567 test, 0 falliti, 23 saltati; client-debug 54/54 |
| `build.ps1 -Task TestServerContext -Offline` | 1.776 test, **1 fallito**: `QuickDuelCliTest.aBaseAndAnAdvancedHumanPlayTheirOwnStarters`, «Event timeout»: **noto, voce R3** del [registro](../rossi-noti.md), non rieseguito. `RestartCliTest` 3/3, `ComLevelContextTest` 4/4, `MatchArchiveTest` 11/11 |
| `verify-match-manifests.py` | `allChecks: PASS` |
| Nessuna informazione nascosta | verde. Difficile vivo: 40 posizioni, mano coperta cambiata 40, cinque personaggi. Maestro vivo: 24 posizioni da partite giocate attraverso il servizio, mano cambiata 24, mossa umana inviata in una copia sola 24, memoria dei turni prima 24, open 12 (specchio 4), memorie uguali byte per byte dopo la decisione. Duelli 60/60 e FFA 20 come prima |
| `check-rules.py`, `git diff --check` | verdi |
| `check-links.py` | 22 link rotti, tutti preesistenti |

Corse esclusive una alla volta, senza altri processi Java.

## Liste delle misure

`LiveLevelInputsTest`: le 74 carte note alle misure hanno lo stesso testo nel catalogo vivo (118 carte); le cinque liste starter
hanno stessa fissa e last resort. Ma la lista delle misure di Celestina ha **19** regolari invece di 20: `sim/PublicLists` la
legge da un giocatore nuovo con `Random(0)`, e alla preparazione un terzo oggetto pescato spinge fuori il primo dai due posti
oggetto. La lista viva ha le 20 giuste. Le misure di B6 (D231) hanno quindi campionato Celestina con un oggetto in meno; effetto
atteso piccolo. Il test documenta la differenza invece di nasconderla (domanda 6).

## Non verificato

- Nessuna prova nel client o nel browser (V3); le verifiche di client-web della riga «ciò che il server espone al client» di
  [aree protette](../../aree-protette.md) sono rimandate (domanda 4).
- Il Maestro della prova anti-barare decide col limite spento, perché la scelta dipenda solo dal seme. Le partite che danno le
  posizioni girano col limite acceso, quindi le posizioni variano un poco fra corse (open 12 e specchio 4 qui, 13 e 6 prima).
- Posizioni del Maestro da tre personaggi (Spazienzio, Pino, Beppe); last resort vista nel mazzo personalizzato provata su viste
  scritte a mano; carico senza STOMP (lo STOMP del Maestro solo in `ComLevelContextTest`).

## Per V3 dal server

Nulla di nuovo: header `level` coi quattro valori, «sta pensando» = `pendingMove` e turno fermo fino a
`/topic/game/{id}/update` (`docs/api.md`). Dopo `resume` il livello non è nella vista (domanda 5).

## Domande per il proprietario

1. Accetti V2?
2. Il Maestro comincia a pensare all'apertura di ogni turno, turno 1 compreso, prima dell'invio umano (stesse informazioni, cambia
   solo l'istante). Va bene?
3. Se la decisione del Maestro fallisce, mossa vuota ed errore nel log. Va bene, o preferisci la scelta del Normale?
4. Le verifiche di client-web per «ciò che il server espone al client» passano a V3. D'accordo?
5. Per V3: il livello dopo un rientro lo tiene il client, o vuoi un campo additivo nella vista?
6. Lista di Celestina nelle misure a 19 regolari (`sim/PublicLists`): la lasciamo annotata o apriamo una correzione con una nuova
   corsa della scala?
7. Mossa del Maestro senza `MOVE_ACCEPTED` nell'archivio, fra le automatiche di `ROUND_READY`; `docs/match-archive.md` non
   toccato. Va bene?
