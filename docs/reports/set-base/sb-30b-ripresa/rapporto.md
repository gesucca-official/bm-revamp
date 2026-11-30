# SB-30b — Ripresa: ordine delle chiavi e proposta per Difficile e Maestro

30 novembre 2026. Base `7655550`, working tree pulito salvo file non tracciati di altre sessioni (`output/pdf/**`, anteprime
di SB-32), non toccati. Prompt della regia: passo 1 diretto (D217 (1)), poi proposta. Nessun push.

## Stato

- **Passo 1 fatto:** `BozzeStoriche` con mappe a ordine fisso; passo 0 identico byte per byte alla base, due corse uguali.
- Proposta: in corso.

## Passo 1 — ordine delle chiavi in `BozzeStoriche`

**Cosa cambia.** Solo `server/src/test/java/com/gsc/bm/sim/BozzeStoriche.java`: `TOLTI` e `TACIUTI` (e gli insiemi dentro
`TOLTI`) passano da `Map.of`/`Set.of`, il cui ordine di iterazione dipende da un sale scelto all'avvio della JVM, a
`LinkedHashMap`/`LinkedHashSet` immutabili, con le stesse chiavi e gli stessi valori. Per «Ultimo Giro» l'ordine scritto è
`perPlaySelf`, poi `perPlay`: è quello del `draft.json` di riferimento (`e38405a2…`, partenza di SB-34) e della base di oggi,
così il file resta identico e non serve un riferimento nuovo. L'ordine di `TOLTI` non arriva nei file (toglie soltanto), è
fissato per coerenza. Nessun atteso cambiato.

**Passo 0** (bozza storica 1.5, braccio B, 4 semi per cella, `deckObserve`, `sb16iCounters`, 8.640 partite; stesso comando
di SB-34), processi Java controllati prima di ogni corsa. Impronte in [passo0.json](passo0.json).

| Corsa | Orologio | `draft.json` | Altri file |
|---|---:|---|---|
| Base `7655550` | 32,2 s | `e38405a279a26f2b…` | — |
| Codice nuovo, prima corsa | 22,6 s | `e38405a279a26f2b…` | identici alla base |
| Codice nuovo, seconda corsa | 10,4 s | `e38405a279a26f2b…` | identici alla base |

Impronte di riferimento (SHA-256, da oggi senza confronto per contenuto): `draft.json` `e38405a279a26f2b…`,
`matrix.json` `dc388578b9ad60d1…`, `matrix.md` `8a7c04d5d343ed4c…`, `observations.json` `0d6b9e4ed6472a0f…`,
`deck-observations.json` `95ec14572734083b…`, `sb16i-observations.json` `c43a95008cd0f493…`. Escluso `seconds.txt` (tempo).

Limite: la base di oggi ha estratto per caso lo stesso ordine del riferimento, quindi le tre corse non mostrano la
variazione; la mostrano SB-30a B1 e SB-34 B1 (stesso file, ordine opposto). Col codice nuovo l'ordine non dipende più dal sale.

**Verifiche del passo 1.** `./scripts/build.ps1 -Task Test -Offline`: verde, 1.529 test server, 0 falliti, 23 saltati;
client di debug 54/54 (185 s). `git diff --check` pulito, `check-rules.py` verde, `check-links.py` 514 file e 22 link rotti, i preesistenti.
