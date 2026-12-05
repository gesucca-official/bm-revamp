# EC-1b2 — Rosso di client-web lasciato da EC-1b

**Esito: accettato il 5 dicembre 2026 ([decisione](#decisione-del-proprietario), E17; blocco di [E16](../../ec-plan.md#decisioni)).** `client-web` `Test` torna verde
(505 su 505) con R06a nell'indice atteso del regolamento, e la tabella delle aree protette chiede quel `Test` quando cambiano
regolamento o documenti di set. Passo diretto.

## Tappe

- **Rosso confermato sul HEAD** (`bb1fa58b`): 505 prove, 504 passate, 1 fallita: `rules: every heading, the version and the revisions of
  docs/game-rules.md` (`tests/public.test.ts:17`), perché il regolamento 2.6 ha R06a e l'elenco atteso no. Nessun altro rosso.
- **Modifica.** `client-web/tests/public.test.ts`: `'R06a'` fra `'R06'` e `'R07'` nell'elenco atteso e commento esteso con «EC-1b, E12:
  regulation 2.6 adds R06a» (come C5-2 per R08a con D2). Nient'altro nel file.
- **`docs/aree-protette.md`**, «Regolamento e set»: riga nuova «`docs/game-rules.md` o un documento di set → `./client-web/run.ps1 -Task Test`
  → verde», con E16.
- **`docs/ec-plan.md`**: riga EC-1b2 e Ripartenza («in attesa: revisione di EC-1b2»).

## Verifiche

| Verifica | Esito |
|---|---|
| `./client-web/run.ps1 -Task Test` | verde, 505 su 505 |
| `-Task Build` | ok |
| `-Task Size` (con `BM_OUT`) | `limitsPass` e `ceilingsPass` veri; non cambia nulla in `src` |
| `git diff --check` | pulito |
| `python scripts/check-links.py` | 580 file, 0 link rotti |
| `python scripts/check-rules.py` | verde (regolamento 2.7, Set Base 1.0.8) |

## Perimetro

Rispettato: `client-web/src`, regolamento e documenti di set non toccati; nessuna altra attesa cambiata; nessun push.

## Revisione della regia

5 dicembre 2026, sul commit `25ac4228`. **Da accettare.** Rosso confermato sulla base `bb1fa58b` (504 su 505, sola prova delle sezioni);
la correzione aggiunge solo `R06a` all'elenco atteso, con la decisione che la autorizza; la riga nuova della tabella è quella di E16.
Perimetro rispettato.

## Decisione del proprietario

5 dicembre 2026: «Sì, accetto» ([E17](../../ec-plan.md#decisioni)). **EC-1b2 accettato.** Nessun push.
