"""Controllo EC-0d B: modello 1.0 contro A2-a, senza riscrivere uscite storiche.

Dalla radice: python -X utf8 -B tools/economia/run_modello_10.py
Budget complessivo dei due run: 600 s; nessuna ricerca o taratura nuova.
"""

import csv
from hashlib import sha256
import json
from time import monotonic

from dati import ROOT, carica_dati, leggi
import run
import run_ec0d as fase_a
import run_ec0d_a2 as a2
from scelto import prepara_cataloghi
from simulatore import vincoli

CONFIG = ROOT / "tools/economia/parametri-modello-1.0.json"
USCITE = ROOT / "tools/economia/modello-1.0"


def main():
    inizio = monotonic()
    p = leggi(CONFIG)
    controllo = p["modello 1.0"]
    scadenza = inizio + controllo["budget_secondi"]
    USCITE.mkdir(exist_ok=True)
    protetti = [f for directory in ("ec-0c", "ec-0d", "ec-0d-a2")
                for f in (ROOT / "docs/reports/ec" / directory).rglob("*") if f.is_file()]
    protetti += [run.PARAMETRI]
    impronte = {str(f.relative_to(ROOT)).replace("\\", "/"): sha256(f.read_bytes()).hexdigest()
                for f in protetti}
    storico = leggi(run.PARAMETRI)
    esito_vincoli = vincoli({"modello": p["modello"], "scenari": p["scenari"]})
    assert esito_vincoli["ok"], esito_vincoli
    # Stesse API del run completo di CONTRIBUTING, destinazione separata.
    uscite = run.misura(storico, carica_dati(storico), storico["ipotesi EC-0c"]["seme"],
                        storico["ipotesi EC-0c"]["ripetizioni"], scadenza)
    compat = {}
    for nome, righe in uscite.items():
        run.salva_csv(USCITE, "compat-ec0c-" + nome, righe)
        compat[nome] = (USCITE / ("compat-ec0c-" + nome)).read_bytes() == (run.USCITE / nome).read_bytes()
    assert all(compat.values()), compat
    print("Run completo EC-0c: quattro CSV identici, D/R e tutti i profili", flush=True)
    variante = p["scenari"]["D"]["varianti"]["a"]["modello"]
    regole, _ = fase_a.regole_per(p, fase_a.Variante("a", n=variante["N"], tipo=variante["tipo"]))
    # Questa configurazione usa esplicitamente le ipotesi e il percorso A2.
    assert (controllo["seme"], controllo["ripetizioni"], controllo["orizzonte_giorni"]) == (a2.SEME, a2.NUMERO, a2.ORIZZONTE)
    assert controllo["personaggi_per_set"] and controllo["valute_contatore_jolly_condivisi"]
    assert not controllo["acquisti_euro"]
    base = carica_dati(p)
    cataloghi = prepara_cataloghi(base, p["modello"])
    righe = a2.misura(regole, cataloghi, scadenza, tuple(controllo["profili"]),
                      controllo["orizzonte_giorni"], completa=True)
    run.salva_csv(USCITE, "esiti.csv", righe)
    with (a2.USCITE / "esiti.csv").open(encoding="utf-8", newline="") as f:
        attesi = [r for r in csv.DictReader(f) if r["percorso"] == "a"]
    with (USCITE / "esiti.csv").open(encoding="utf-8", newline="") as f:
        ottenuti = list(csv.DictReader(f))
    assert ottenuti == attesi, "Esiti diversi dalla strada a di A2"
    normali = [r for r in righe if r["E8"] and r["traguardo"] == "mazzo" and r["profilo"] == "normale"]
    minimi = {catalogo + "/" + coorte: min(r["entro_14_giorni"] for r in normali
              if r["catalogo"] == catalogo and r["coorte"] == coorte)
              for catalogo, coorte in dict.fromkeys((r["catalogo"], r["coorte"]) for r in normali)}
    rientro = min(r["entro_28_giorni"] for r in normali if r["coorte"] == "rientro")
    assert minimi["base/nuovo"] >= p["modello"]["obiettivo"]["soglia_percento"] / 100
    assert rientro >= p["modello"]["obiettivo"]["soglia_percento"] / 100
    run.salva_csv(USCITE, "farming.csv", [{"percorso": "a", **a2.farming(regole)}])
    with (a2.USCITE / "farming.csv").open(encoding="utf-8", newline="") as f:
        farming_atteso = [r for r in csv.DictReader(f) if r["percorso"] == "a"]
    with (USCITE / "farming.csv").open(encoding="utf-8", newline="") as f:
        assert list(csv.DictReader(f)) == farming_atteso
    assert impronte == {str(f.relative_to(ROOT)).replace("\\", "/"): sha256(f.read_bytes()).hexdigest()
                        for f in protetti}, "Modificati ingressi o uscite protetti"
    ingressi = [CONFIG, run.PARAMETRI, ROOT / "docs/economia/modello.md",
                ROOT / "tools/carriere/pacchetti/principale.json",
                ROOT / "server/src/main/resources/sets/base.json",
                ROOT / "server/src/test/resources/set-base/mazzi-prova.json",
                ROOT / "server/src/test/resources/set-base/sb-22/costruiti.json"]
    ingressi += sorted((ROOT / "tools/economia").glob("*.py"))
    evidenza = {"configurazione": "modello 1.0", "budget_secondi": controllo["budget_secondi"],
                "secondi": round(monotonic() - inizio, 2), "seme": controllo["seme"],
                "ripetizioni": controllo["ripetizioni"], "orizzonte_giorni": controllo["orizzonte_giorni"],
                "righe_A2_a_identiche": len(righe), "farming_A2_a_identico": True,
                "compat_ec0c_byte": compat, "protetti_invariati": True,
                "minimi_14_giorni": minimi, "minimo_rientro_28_giorni": rientro,
                "vincoli": esito_vincoli,
                "ingressi_sha256": {str(f.relative_to(ROOT)).replace("\\", "/"): sha256(f.read_bytes()).hexdigest()
                                    for f in ingressi}}
    assert evidenza["secondi"] <= controllo["budget_secondi"], "Budget esaurito"
    (USCITE / "giro.json").write_text(json.dumps(evidenza, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8")
    print(json.dumps({k: evidenza[k] for k in ("secondi", "righe_A2_a_identiche", "minimi_14_giorni", "minimo_rientro_28_giorni")}, ensure_ascii=False), flush=True)


if __name__ == "__main__":
    main()
