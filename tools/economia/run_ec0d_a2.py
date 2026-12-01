"""EC-0d A2: confronto N=10, senza riscrivere EC-0c o la fase A."""

import argparse
from collections import Counter
from copy import deepcopy
import csv
from fractions import Fraction
from hashlib import sha256
from itertools import chain, count
import json
from math import ceil, comb
from random import Random
from time import monotonic

from dati import ROOT, carica_dati, leggi
import run
import run_ec0d as fase_a
from scelto import GiocatoreScelto, prepara_cataloghi
from simulatore import premi_partite, vincoli

USCITE = ROOT / "docs/reports/ec/ec-0d-a2"
BUDGET = 1200
SEME = 20261211
NUMERO = 240
ORIZZONTE = 42


class GiocatoreA2(GiocatoreScelto):
    """E9.2: ogni busta ha il proprio pool P, anche quella garantita."""

    def __init__(self, *args, denti_settimana=0, **kwargs):
        super().__init__(*args, **kwargs)
        self.denti_settimana = denti_settimana

    def seleziona_pool(self, tipo="ordinarie"):
        pools = [self.catalogo.pool_base]
        if self.catalogo.pool_nuovo:
            pools.append(self.catalogo.pool_nuovo)
        if tipo == "personaggio":
            pools = [p for p in pools if any(c not in self.possedute for c in p["P"])]
        if not pools:
            return None
        mancanti = self.carte_mancanti(self.mazzo)
        if not mancanti:
            return pools[-1]
        slot = self.modello["buste"]["slot"]
        pesi = {"C": slot["C"], "NC": slot["NC"], "R": slot["alto"]}
        def utilita(pool):
            return sum(pesi[r] * sum(c in mancanti for c in pool[r]) / len(pool[r])
                       for r in pesi)
        return max(reversed(pools), key=utilita)

    def nuovo_pacco(self, tipo, valuta=None):
        self.pool_buste = self.seleziona_pool(tipo)
        # Salta soltanto l'override storico che cumulava i P di tutti i set.
        super(GiocatoreScelto, self).nuovo_pacco(tipo, valuta)

    def gioca(self, giorno, vittorie, sconfitte, profilo):
        if self.denti_settimana and (giorno - 1) % 7 == 0:
            self.accredita(0, self.denti_settimana, "comprati")
        super().gioca(giorno, vittorie, sconfitte, profilo)


def attesa_tappi(modello):
    """Entrata normale esatta: otto partite al 50%, più giornaliera."""
    partite = modello["partite"]
    return sum(Fraction(comb(8, v), 256) * premi_partite(
        v, 8-v, partite, 3, "Normale")[1] for v in range(9)) + modello["missioni"]["giornaliera"]["tappi"]


def griglia_premi(parametri):
    """Tutti i vettori distinti della scala 1..2, arrotondamento più vicino."""
    originali = [300, 200, 100, 50, 25]
    leciti = [10, 20, 25, 50] + list(range(100, 651, 50))
    punti = {Fraction(1), Fraction(2)}
    for valore in originali:
        punti.update(Fraction(a+b, 2*valore) for a, b in zip(leciti, leciti[1:])
                     if 1 < Fraction(a+b, 2*valore) <= 2)
    visti = set()
    for scala in sorted(punti):
        arrotondati = {v: min(leciti, key=lambda x: (abs(x-v*scala), -x)) for v in originali}
        chiave = tuple(arrotondati.values())
        if chiave in visti:
            continue
        visti.add(chiave)
        regole, _ = fase_a.regole_per(parametri, fase_a.Variante("b", n=10))
        p = regole.modello["partite"]
        p["vittorie_tappi"] = [arrotondati[v] for v in p["vittorie_tappi"]]
        p["sconfitta_tappi"] = arrotondati[25]
        diaria = arrotondati[300]
        regole.modello["missioni"]["giornaliera"]["tappi"] = diaria
        p["normale_tappi_indicativi"] = 1000  # riepilogo storico, non una ricompensa
        p["massimo_tappi"] = sum(p["vittorie_tappi"]) + 10*p["sconfitta_tappi"] + diaria
        p["massimo_con_arretrati"] = p["massimo_tappi"] + 2*diaria
        yield str(scala), regole


def statistiche(tempi):
    osservati = sorted(t for t in tempi if t is not None)
    return {**{f"entro_{g}_giorni": sum(t <= g for t in osservati)/len(tempi) for g in (14,28,42)},
            "mediana_giorni": osservati[ceil(len(tempi)*.5)-1] if len(osservati) >= ceil(len(tempi)*.5) else None,
            "p90_giorni": osservati[ceil(len(tempi)*.9)-1] if len(osservati) >= ceil(len(tempi)*.9) else None}


def misura(regole, cataloghi, scadenza, profili=("normale",), giorni=14, denti=0, completa=False, rapido=False):
    righe = []
    for nome in profili:
        calendari = fase_a.calendari_per(regole, nome, ORIZZONTE, NUMERO, SEME)
        for catalogo in (list(reversed(cataloghi)) if rapido else cataloghi):
            coorti = ("nuovo",) if catalogo.nome == "base" else ("nuovo", "rientro")
            for coorte in (tuple(reversed(coorti)) if rapido else coorti):
                for mazzo in catalogo.dati.obiettivi:
                    if not completa and mazzo.personaggio in catalogo.dati.prove:
                        continue
                    tempi = {"mazzo": []}
                    if completa:
                        tempi.update({"personaggio_"+p: [] for p in ("sergio", "duccio")})
                    for calendario, seme in calendari:
                        if monotonic() >= scadenza:
                            raise TimeoutError("Budget A2 di 20 minuti esaurito")
                        g = GiocatoreA2(catalogo, mazzo, coorte == "rientro", regole, Random(seme),
                                        denti_settimana=denti)
                        g.inizia()
                        for giorno, (v, s) in enumerate(calendario[:giorni], 1):
                            g.gioca(giorno, v, s, regole.modello["profili"][nome])
                            if not completa and mazzo.nome in g.traguardi:
                                break
                        tempi["mazzo"].append(g.traguardi.get(mazzo.nome))
                        if completa:
                            for p in ("sergio", "duccio"):
                                tempi["personaggio_"+p].append(0 if coorte == "rientro" else g.traguardi.get("personaggio_"+p))
                    for traguardo, valori in tempi.items():
                        righe.append({"percorso": regole.variante, "catalogo": catalogo.nome, "coorte": coorte,
                                      "profilo": "payer" if denti else nome, "mazzo": mazzo.nome,
                                      "E8": mazzo.personaggio not in catalogo.dati.prove,
                                      "traguardo": traguardo, "n": NUMERO, **statistiche(valori)})
                    if rapido and minimo(righe) < .8:
                        return righe
    return righe


def minimo(righe):
    return min(r["entro_14_giorni"] for r in righe if r["E8"] and r["traguardo"] == "mazzo")


def verifica_vincoli(regole):
    esito = vincoli({"modello": regole.modello, "scenari": {"D": {"modello": regole.scenario_modello}}})
    if not esito["ok"]:
        raise ValueError("Importi o rivendita fuori vincolo")
    return esito


def riproduci(parametri, base, cataloghi, scadenza):
    """Giri completi storici: output confinati alla cartella A2."""
    inizio = monotonic()
    uscite = run.misura(parametri, base, parametri["ipotesi EC-0c"]["seme"], 200, scadenza)
    confronti = {}
    for nome, righe in uscite.items():
        run.salva_csv(USCITE, "compat-ec0c-"+nome, righe)
        confronti["ec0c/"+nome] = (USCITE/("compat-ec0c-"+nome)).read_bytes() == (run.USCITE/nome).read_bytes()
    tarati, risultati, vincoli_casi = fase_a.taratura(parametri, cataloghi, 80, scadenza)
    scelta = fase_a.raccomanda(risultati)
    regole, _ = fase_a.regole_per(parametri, scelta)
    esiti, flussi = fase_a.misura(regole, cataloghi, regole.modello["profili"], 42, 240,
                                fase_a.SEME_CONFERMA, scadenza, completa=True)
    for nome, righe in {"taratura.csv": tarati, "esiti.csv": esiti,
                        "farming.csv": [run.rapporti_farming(flussi, 240, 42)]}.items():
        run.salva_csv(USCITE, "compat-ec0d-"+nome, righe)
        confronti["ec0d/"+nome] = (USCITE/("compat-ec0d-"+nome)).read_bytes() == (fase_a.USCITE/nome).read_bytes()
    if not all(confronti.values()):
        raise AssertionError(confronti)
    return {"confronti_byte": confronti, "secondi": round(monotonic()-inizio, 2)}


def farming(regole):
    totali = {}
    for nome in ("normale", "farming"):
        totale = Counter()
        for calendario, _ in fase_a.calendari_per(regole, nome, 42, NUMERO, SEME):
            for v, s in calendario:
                _, con, senza = premi_partite(v, s, regole.modello["partite"], 3, "Normale")
                totale.update(partite_tappi=con, partite_tappi_senza_tetti=senza,
                              partite_giocate=v+s, giornaliera_tappi=regole.modello["missioni"]["giornaliera"]["tappi"])
        totali[nome] = totale
    return run.rapporti_farming(totali, NUMERO, 42)


def leggi_csv(nome):
    with (USCITE/nome).open(encoding="utf-8", newline="") as file:
        righe = list(csv.DictReader(file))
    for r in righe:
        for k, v in r.items():
            if k == "E8":
                r[k] = v == "True"
            elif k in {"n", "mediana_giorni", "p90_giorni", "denti_settimana", "celle"}:
                r[k] = int(v) if v else None
            elif k.startswith("entro_") or k in {"tappi_giorno_attesi", "minimo"}:
                r[k] = float(v)
    return righe


def compat_checkpoint():
    confronti = {}
    for nome in USCITE.glob("compat-*.csv"):
        blocco, file = nome.name.removeprefix("compat-").split("-", 1)
        directory = run.USCITE if blocco == "ec0c" else fase_a.USCITE
        confronti[blocco+"/"+file] = nome.read_bytes() == (directory/file).read_bytes()
    if len(confronti) != 7 or not all(confronti.values()):
        raise AssertionError(confronti)
    return {"confronti_byte": confronti, "ripresa_da_checkpoint": True}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--riprendi", action="store_true", help="Riprende A e B completi, sottraendo il tempo già consumato")
    args = parser.parse_args()
    if args.riprendi and (USCITE/"giro.json").exists():
        parser.error("Misura già conclusa: per riprodurla usare il comando senza --riprendi")
    inizio = monotonic()
    consumato = json.loads((USCITE/"ripresa.json").read_text(encoding="utf-8-sig"))["secondi_precedenti"] if args.riprendi else 0
    scadenza = inizio+BUDGET-consumato
    USCITE.mkdir(parents=True, exist_ok=True)
    p = leggi(run.PARAMETRI)
    base = carica_dati(p)
    cataloghi = prepara_cataloghi(base, p["modello"])
    evidenza = {"budget_secondi": BUDGET, "seme": SEME, "ripetizioni": NUMERO,
                "orizzonte": ORIZZONTE, "compatibilita": compat_checkpoint() if args.riprendi else riproduci(p, base, cataloghi, scadenza)}
    regole_a, _ = fase_a.regole_per(p, fase_a.Variante("a", n=10))
    righe = leggi_csv("esiti.csv") if args.riprendi else misura(regole_a, cataloghi, scadenza, ("leggero", "normale", "intenso"), 42, completa=True)
    evidenza["a"] = {"minimo": minimo([r for r in righe if r["profilo"] == "normale"]),
                     "vincoli": verifica_vincoli(regole_a)}
    run.salva_csv(USCITE, "esiti.csv", righe)
    print("a", evidenza["a"]["minimo"], flush=True)
    taratura = leggi_csv("ricerca.csv") if args.riprendi else []
    for r in taratura:
        r["celle"] = 25
    scelto_b = None
    for scala, regole in griglia_premi(p):
        if args.riprendi:
            if scala == [r for r in taratura if r["percorso"] == "b"][-1]["valore"]:
                scelto_b = regole
                break
            continue
        misurati = misura(regole, cataloghi, scadenza, rapido=True)
        quota = minimo(misurati)
        entrata = attesa_tappi(regole.modello)
        taratura.append({"percorso": "b", "valore": scala, "tappi_giorno_attesi": float(entrata),
                         "denti_settimana": 0, "minimo": quota, "celle": len(misurati)})
        print("b", scala, float(entrata), quota, flush=True)
        if entrata > 2*attesa_tappi(p["modello"]):
            raise AssertionError("Oltre il doppio della bozza")
        verifica_vincoli(regole)
        if quota >= .8:
            scelto_b = regole
            break
    if scelto_b is None:
        scelto_b = regole  # mostra anche il miglior limite provato
    righe_b = [r for r in righe if r["percorso"] == "b"] if args.riprendi else misura(scelto_b, cataloghi, scadenza, ("leggero", "normale", "intenso"), 42, completa=True)
    if not args.riprendi:
        righe += righe_b
    evidenza["a"]["minimo"] = minimo([r for r in righe if r["percorso"] == "a" and r["profilo"] == "normale"])
    evidenza["b"] = {"raggiunto": minimo([r for r in righe_b if r["profilo"] == "normale"]) >= .8, "minimo": minimo([r for r in righe_b if r["profilo"] == "normale"]),
                     "modello": scelto_b.modello, "vincoli": verifica_vincoli(scelto_b)}
    run.salva_csv(USCITE, "esiti.csv", righe)
    regole_c = deepcopy(regole_a)
    regole_c.variante = "c"
    gia_provati = {int(r["valore"]) for r in taratura if r["percorso"] == "c"}
    # Anche 1 e 2 sono leciti per i denti secondo il §8.
    candidati = chain((1, 2), count(5, 5))
    for denti in candidati:
        if denti in gia_provati:
            continue
        misurati = misura(regole_c, cataloghi, scadenza, denti=denti, rapido=True)
        quota = minimo(misurati)
        taratura.append({"percorso": "c", "valore": denti, "tappi_giorno_attesi": float(attesa_tappi(p["modello"])),
                         "denti_settimana": denti, "minimo": quota, "celle": len(misurati)})
        if denti % 100 == 0 or quota >= .8:
            print("c", denti, quota, flush=True)
        run.salva_csv(USCITE, "ricerca.csv", taratura)
        if quota >= .8:
            break
    righe_c = misura(regole_c, cataloghi, scadenza, giorni=42, denti=denti, completa=True)
    righe += righe_c
    run.salva_csv(USCITE, "esiti.csv", righe)
    evidenza["c"] = {"denti_settimana": denti, "minimo": minimo(righe_c), "vincoli": verifica_vincoli(regole_c)}
    gratuiti = {(r["catalogo"], r["coorte"], r["mazzo"]): r for r in righe
                if r["percorso"] == "a" and r["profilo"] == "normale" and r["traguardo"] == "mazzo"}
    divari = []
    for r in righe_c:
        if r["traguardo"] != "mazzo":
            continue
        gratis = gratuiti[r["catalogo"], r["coorte"], r["mazzo"]]
        divari.append({"catalogo": r["catalogo"], "coorte": r["coorte"], "mazzo": r["mazzo"],
                       **{f"{s}_gratis": gratis[s+"_giorni"] for s in ("mediana", "p90")},
                       **{f"{s}_payer": r[s+"_giorni"] for s in ("mediana", "p90")},
                       **{f"divario_{s}": gratis[s+"_giorni"]-r[s+"_giorni"]
                          if gratis[s+"_giorni"] is not None and r[s+"_giorni"] is not None else None
                          for s in ("mediana", "p90")}})
    run.salva_csv(USCITE, "divari.csv", divari)
    run.salva_csv(USCITE, "farming.csv", [{"percorso": r.variante, **farming(r)} for r in (regole_a, scelto_b)])
    evidenza["secondi"] = round(consumato+monotonic()-inizio, 2)
    evidenza["ingressi_sha256"] = {str(f.relative_to(ROOT)).replace("\\", "/"): sha256(f.read_bytes()).hexdigest()
                                  for f in [run.PARAMETRI, ROOT/"tools/economia/scelto.py", ROOT/"tools/economia/simulatore.py",
                                            ROOT/"tools/economia/run_ec0d.py", ROOT/"tools/carriere/pacchetti/principale.json",
                                            ROOT/"server/src/main/resources/sets/base.json",
                                            ROOT/"docs/economia/modello.md",
                                            ROOT/"server/src/test/resources/set-base/mazzi-prova.json",
                                            ROOT/"server/src/test/resources/set-base/sb-22/costruiti.json"]}
    (USCITE/"giro.json").write_text(json.dumps(evidenza, ensure_ascii=False, separators=(",", ":"))+"\n", encoding="utf-8")
    print("Fine A2", evidenza["secondi"], flush=True)


if __name__ == "__main__":
    main()
