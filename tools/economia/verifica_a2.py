"""Quattro mutazioni in memoria; nessun file del simulatore viene alterato."""

import io
import json
from pathlib import Path
import unittest

import run_ec0d_a2 as a2
import test_a2


def main():
    fonte = Path(a2.__file__).read_text(encoding="utf-8")
    mutazioni = (
        ("M1-pool-P-cumulativo", "return max(reversed(pools), key=utilita)",
         'return {**max(reversed(pools), key=utilita), "P": self.dati.pool["P"]}',
         "test_slot_ordinario_separato_e_senza_p_nellespansione"),
        ("M2-garantita-esaurita", 'if tipo == "personaggio":', "if False:",
         "test_garantita_non_pesca_nel_set_esaurito"),
        ("M3-denti-ogni-giorno", "(giorno - 1) % 7 == 0", "True",
         "test_denti_comprati_separati_e_solo_a_inizio_settimana"),
        ("M4-p90-come-mediana", '"p90_giorni": osservati[ceil(len(tempi)*.9)-1] if len(osservati) >= ceil(len(tempi)*.9)',
         '"p90_giorni": osservati[ceil(len(tempi)*.5)-1] if len(osservati) >= ceil(len(tempi)*.5)',
         "test_percentili_censurati_non_diventano_completamenti"),
    )
    risultati = []
    try:
        for nome, prima, dopo, test in mutazioni:
            if fonte.count(prima) != 1:
                raise AssertionError(f"Mutazione non univoca: {nome}")
            exec(compile(fonte.replace(prima, dopo), a2.__file__, "exec"), a2.__dict__)
            for simbolo in ("GiocatoreA2", "statistiche", "misura", "minimo"):
                setattr(test_a2, simbolo, getattr(a2, simbolo))
            log = io.StringIO()
            esito = unittest.TextTestRunner(stream=log).run(unittest.defaultTestLoader.loadTestsFromName(
                "EconomiaA2Test."+test, test_a2))
            risultati.append({"mutazione": nome, "test_falliti": [str(t) for t, _ in esito.failures],
                              "errori": [str(t) for t, _ in esito.errors]})
            if not esito.failures or esito.errors:
                raise AssertionError(log.getvalue())
    finally:
        exec(compile(fonte, a2.__file__, "exec"), a2.__dict__)
    (a2.USCITE/"mutazioni.json").write_text(json.dumps(risultati, ensure_ascii=False, separators=(",", ":"))+"\n", encoding="utf-8")
    print("4 mutazioni intercettate da asserzioni, nessun errore di esecuzione")


if __name__ == "__main__":
    main()
