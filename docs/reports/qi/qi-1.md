# QI-1 — Ricognizione della qualità della codebase

**Esito: in corso.** Ricognizione senza correzioni ([D24](../../product-roadmap.md#decisioni-del-proprietario)): questo rapporto è la
proposta, nulla è stato corretto. Il solo percorso scritto è `docs/reports/qi/**`.

- **HEAD censito:** `0f45383115f8f7086c12956ac7e02a9db0ae9780` (main, 4 dicembre 2026). Tutti i `percorso:riga` del rapporto valgono
  su questo commit.
- **Mezzi:** sola lettura (`git`, ricerca, lettura dei file, `scripts/check-links.py`). Nessun Maven, nessuna build, nessun server,
  nessuna Playwright: ciò che richiederebbe di eseguire qualcosa è dichiarato in «Non verificato».
- **Identificativi:** i rilievi si chiamano `QI-Rnn` per non confonderli con le tappe QI-1, QI-2 e QI-3.

## Stato del lavoro

Aggiornato a ogni commit del rapporto: dice da dove ripartire se la sessione si interrompe.

| Area | Stato |
|---|---|
| Server: motore e regole | in lettura |
| Server: bot e simulazioni | in lettura |
| Server: partita viva, API, configurazione, persistenza, account, archivio | in lettura |
| Server: carriere, calendario; economia (parziale) | in lettura |
| `client-web` (C0–C5) | da fare |
| `client-web` carriere e `tools/carriere` | da fare |
| Strumenti di verifica di `client-web` (`tools`, `tests`, `run.ps1`) | da fare |
| `client-debug` | da fare |
| `scripts/` | da fare |
| `tools/` (economia, stampa, catalogo del set) | da fare |
| `deploy/` (parziale) | da fare |
| Documentazione contro il codice | da fare |
| `prototipi/`, `client-c0/` | da fare |
| Elenco per QI-2, piano di QI-2 e QI-3, domande | da fare |
