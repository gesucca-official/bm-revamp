# CA-0g, fase G1 — Ossatura del client

1 dicembre 2026, passo diretto. **Esito: G1 fatta e accettata il 1 dicembre 2026 ([DC13](../../ca-plan.md#decisioni)).** Con `-Careers`, la «prova» è
giocabile in due giri fino a entrambi i finali e a tutti e quattro gli achievement. La build standard coincide byte per byte
con quella di partenza. [Proposta](ca-0g.md), [G0](ca-0g-g0.md), [DC9 e DC10](../../ca-plan.md#decisioni).

## Cosa cambia

- `Build -Careers` compila la variante. `Serve -Careers` la compila e la serve. Vite sostituisce la costante in compilazione.
  La scheda «Carriera» elenca la «prova» e apre `#/carriera/prova`. «Esci» e Indietro tornano alla scheda dopo l'accesso.
  Lo stesso indirizzo funziona da ospite senza server di gioco.
- [CareerSource](../../../client-web/src/career/source.ts) espone `list`, `open` e `act`. Usa il pacchetto committato, il cast e il
  motore condiviso di G0. La build accesa verifica forma 2, formato 0.2 e dati con `comeCarriera`. La scena riceve pacchetto, cast,
  stato ed esito del motore. Progressi in `localStorage` per utente, carriera e versione del pacchetto. «Nuovo giro» conserva
  finali e achievement. «Ricomincia da capo» azzera solo i progressi della carriera aperta per quell'utente e versione.
- Cartoncino con alleato, avversari, modo, livello e modificatori dichiarati, con l'avviso su CA-0f. «Vinci» e «Perdi» simulano
  l'esito. «Salta» abbrevia battute, narrazione e ritento come nel prototipo. Il motore mantiene la semantica delle tracce,
  compreso il salto senza effetto durante un incontro. Nessun atteso preesistente cambiato.

## Size

Misura con `BM_OUT`, riferita al commit di partenza `549b146`. La variante accesa è introdotta qui, quindi condivide quella base
per il confronto. Valori in byte.

| Build | File in `dist` | JS gzip | Totale gzip | Texture decodificate | Limiti |
|---|---:|---:|---:|---:|---|
| Prima, standard | 30 | 404.263 | 2.935.546 | 48.700.568 | verdi |
| Dopo, spenta | 30 | 404.263 | 2.935.546 | 48.700.568 | verdi |
| Dopo, accesa | 32 | 418.403 | 2.950.261 | 48.700.568 | verdi |
| Differenza accesa rispetto alla base | +2 | +14.140 | +14.715 | 0 | — |

Con l'interruttore spento, confrontati percorso, byte, gzip e SHA-256 per tutti i 30 file. Anche l'inventario delle texture è
identico in tutte e tre le misure. I rapporti sono in `%TEMP%/bm-ca-0g-g1-{baseline,off,on}/size.json`. Dopo la prova di
`Serve -Careers`, `dist` è stato ricostruito con l'interruttore spento.

## Verifiche

| Verifica | Esito |
|---|---|
| Client `Test`, spento e acceso | 433/433 per build, comprese le prove esistenti di `BASE_750` |
| Client `Build`, spento e acceso | verde in entrambi i giri. Avviso Vite preesistente sul chunk principale oltre 500 kB non compressi |
| Client `Size`, spento e acceso | verde in entrambi i giri, confronto sopra |
| Server `-Task Server -Offline` | jar ricostruito prima di Playwright, SHA-256 `493a95e7cd490cd96d1244bfd4eb050e8ed284b95e52dd7ed1aed69ce7bccd03` |
| `VerifyPublic`, spento | verde a 1366×768 e 844×390, 13 controlli per misura, zero errori |
| `VerifyModes`, spento | verde a 1366×768 e 844×390, 11 controlli per misura, zero errori |
| Browser, acceso | 844×390 e 390×844 da ospite, tutti gli otto nodi, 2/2 finali e 4/4 achievement, ricarica e azzeramento. A 390×844 anche accesso, elenco nell'hub, Indietro ed «Esci». Confermato l'avvio con `Serve -Careers` |
| Strumento carriere `Test` e `Check` | 52/52, 3 pacchetti e 0 errori. «prova» 8 nodi, 15 stati, 4 fini completate, 0 avvisi. Principale 27 nodi, 665 stati, 49 avvisi del cast già presenti in G0 |
| `git diff --check`, `check-links.py`, `check-rules.py` | nessuna segnalazione sul diff, 22 link rotti già noti e nessuno nuovo, controllo regole verde |

Le evidenze Playwright sono in `%TEMP%/bm-ca-0g-g1-browser`. Nessun rosso Playwright da attribuire al registro.
Maven e Playwright sono stati eseguiti in serie nel turno confermato dal proprietario.

### Prove aggiunte

- [Fonte locale](../../../client-web/tests/career-source.test.ts): tutte e quattro le tracce G0, con gli stessi stati, schermate,
  eventi e rifiuti. Controlla anche validazione, persistenza, isolamento delle chiavi, azzeramento, ripiego in memoria e percorso.
- [Bundle](../../../client-web/tests/career-bundle.test.ts): produce un `dist` temporaneo di produzione con inventario dei
  sorgenti, verifica presenza di schermate, motore e pacchetto solo a interruttore acceso ed esclude il convertitore in entrambi i giri.
- Browser (`client-web/tests/career-browser.mjs`, tolto in CA-0f F4): percorre due giri della «prova» tramite i controlli visibili, verifica
  il cartoncino, l'assenza di scorrimento orizzontale, i progressi dopo ricarica e il ritorno all'hub.
- Mutazioni rilevate e ripristinate: tolto dalla chiave ciascuno dei tre campi a turno, scambiata vittoria con sconfitta,
  accettato un formato diverso. Log in `%TEMP%/bm-ca-0g-g1-mutations.txt`.

## Scelte prese

- I progressi dell'ospite hanno una chiave separata da quelli degli account. Se il browser blocca il salvataggio, il giro resta
  in memoria fino all'uscita dalla scena.
- La bacheca, prevista in G5, è rappresentata da un elenco delle prossime tappe e dal pulsante «Rimetti la lettera al suo posto».
  Quest'ultimo dà «Al suo posto» una volta sola. Il campo livello indica che la simulazione non prevede una difficoltà.
- La prova di isolamento da conservare è `Test` in entrambe le configurazioni, insieme al confronto `Size` della build standard,
  come proposto al §8. La resa su un telefono reale e le prove di fluidità fanno parte di G2–G7. Al proprietario resta il giudizio
  sul percorso testuale e sulla facilità con cui si passa da un giro al successivo.

## Decisione del proprietario

1 dicembre 2026, sulla revisione della regia: «Sì, accetta». La regia ha rifatto `client-web` `Test` (433/433) e controllato che
server, strumento, prototipo e file del tavolo non siano cambiati, che l'interruttore sia una costante di build e che il salvataggio
passi solo dalla fonte. Corretto nel piano il vincolo di G2: SB-32 è chiuso con l'atlante (D230); G2 aspetta solo F0 di CA-0f, che
tocca il cast. Da sapere per la regia del client: la build normale è a 46,4 MiB di texture decodificate sul tetto di 48.

## Stato del lavoro

- Diagnosi e misura di partenza su `549b146`. Il proprietario ha autorizzato il checkout condiviso con file del Set Base già
  presenti e ha confermato il turno esclusivo.
- Modifica: fonte locale, pacchetto, percorso, scheda e scena collegati. Scelte di gioco delegate al motore G0.
- Verifica: misure e impronte confrontate, prove client, Playwright e strumento concluse. Pronto per la revisione di G1.
