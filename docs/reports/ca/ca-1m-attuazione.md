# CA-1m — Mazzo corto: attuazione

Blocco del [piano CA-1](../../ca-plan.md#ca-1--tutorial), passo diretto, 5 dicembre 2026, sulla proposta decisa con
[DC43](../../ca-plan.md#decisioni) ([proposta](ca-1m.md)). Avviato dalla regia col via del proprietario («Sì, avviala»).

## Tappe

- **Avvio.** Base `6d1392a9` (EC-1b accettato con E15), working tree pulito, main 6 commit avanti a origin (nessun push). Nessun altro
  esecutore sulla macchina: verifiche esclusive e misura a questo blocco.
- **F1, regolamento 2.7 e Set Base 1.0.8.** Testi del §1 della proposta, con R06a riscritta per DC43 (6) (solo i fatti di prima
  vittoria) e DC39 in R01; catena come EC-1b (generatore `--vivo`, copie client, asserzioni, `docs/setup.md`, PDF di stampa e manifest:
  cambiano solo i numeri di versione). `check-rules.py` verde, `test_generator.py` 14 su 14, `verify.py` OK sui due PDF,
  `prova-errori.py` OK, prima pagina del PDF guardata.
