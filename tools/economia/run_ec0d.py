"""Misura EC-0d, dalla taratura delle regole alla verifica dei prezzi."""

import argparse
from collections import Counter
from copy import deepcopy
from dataclasses import asdict, dataclass, replace
from hashlib import sha256
import json
from random import Random
from time import monotonic

from dati import IPOTESI, ROOT, carica_dati, leggi
from run import PARAMETRI, rapporti_farming, salva_csv, statistica
from scelto import GiocatoreScelto, PERCORSO, SEME_LISTE, TAPPE, prepara_cataloghi
from simulatore import Regole, calendario_profilo, premi_partite, vincoli

USCITE = ROOT / "docs/reports/ec/ec-0d"
BUDGET_SECONDI = 20 * 60
SEME_TARATURA = 20261201
SEME_CONFERMA = 20261202
GIORNI_E8 = 14
SOGLIA_E8 = 0.8
OBIETTIVO_TARATURA = 0.85
ORIZZONTE = 42


@dataclass(frozen=True)
class Variante:
    nome: str
    famiglia: str = "D"
    tipo: str = "unico"
    n: int = 8
    frequenza_p: int = 10
    tetto_denti: int = 30
    buste_per_set: bool = True
    busta_tappi: int = 1000
    giornaliera_tappi: int = 300
    busta_p_tappi: int = 3000
    busta_p_denti: int = 300


def regole_per(parametri, variante):
    modello = deepcopy(parametri["modello"])
    modello["tappe"] = {t: modello["tappe"][t] for t in TAPPE}
    modello["obiettivo"] = {"giorni": GIORNI_E8, "soglia_percento": int(SOGLIA_E8 * 100)}
    modello["buste"]["probabilita_personaggio"] = [1, variante.frequenza_p]
    modello["buste"]["ordinarie"]["tappi"] = variante.busta_tappi
    modello["buste"]["personaggio"].update(tappi=variante.busta_p_tappi, denti=variante.busta_p_denti)
    modello["missioni"]["giornaliera"]["tappi"] = variante.giornaliera_tappi
    # Aggiorna anche i riepiloghi numerici del modello se cambia la giornaliera.
    aumento = variante.giornaliera_tappi - 300
    modello["partite"]["normale_tappi_indicativi"] += aumento
    modello["partite"]["massimo_tappi"] += aumento
    modello["partite"]["massimo_con_arretrati"] += aumento * modello["missioni"]["giornaliera"]["arretrati_max"]
    scenario = deepcopy(parametri["scenari"][variante.famiglia])
    if variante.famiglia == "D":
        scenario["modello"]["mercato"]["tetto_denti"] = variante.tetto_denti
        contatore = {"tipo": variante.tipo, "N": variante.n}
    else:
        contatore = scenario["varianti"]["base"]["modello"]
    scenario["varianti"] = {variante.nome: {"modello": contatore}}
    vincolo = vincoli({"modello": modello, "scenari": {variante.famiglia: scenario}})
    if not vincolo["ok"]:
        raise ValueError(f"{variante.nome}: importi o rivendita fuori vincolo")
    ipotesi = {**parametri[IPOTESI], "buste_per_set": variante.buste_per_set}
    return Regole(variante.famiglia, variante.nome, modello, ipotesi, scenario["modello"],
                  scenario[IPOTESI], contatore), vincolo


def calendari_per(regole, nome, giorni, numero, seme):
    rng = Random(seme)
    return [(calendario_profilo(regole.modello, regole.ipotesi, nome, giorni, rng.getrandbits(64)),
             rng.getrandbits(64)) for _ in range(numero)]


def misura(regole, cataloghi, nomi_profili, giorni, numero, seme, scadenza, completa=False):
    esiti, farming = [], []
    for nome in nomi_profili:
        profilo = regole.modello["profili"][nome]
        calendari = calendari_per(regole, nome, giorni, numero, seme)
        for catalogo in cataloghi:
            coorti = ("nuovo",) if catalogo.nome == "base" else ("nuovo", "rientro")
            for coorte in coorti:
                ritorno = coorte == "rientro"
                for mazzo in catalogo.dati.obiettivi:
                    if mazzo.personaggio in catalogo.dati.prove and not completa:
                        continue
                    identificativi_p = {p: m.nome for p, m in catalogo.dati.prove.items()}
                    tempi = {"mazzo": []}
                    if completa:
                        tempi.update({f"personaggio_{n}": [] for n in identificativi_p.values()})
                    for calendario, seme_buste in calendari:
                        if monotonic() >= scadenza:
                            raise TimeoutError("Budget di calcolo esaurito")
                        g = GiocatoreScelto(catalogo, mazzo, ritorno, regole, Random(seme_buste))
                        g.inizia()
                        for giorno, (vittorie, sconfitte) in enumerate(calendario, start=1):
                            g.gioca(giorno, vittorie, sconfitte, profilo)
                            if mazzo.nome in g.traguardi and (
                                    not completa or g.dati.prove.keys() <= g.possedute.keys()):
                                break
                        tempi["mazzo"].append(g.traguardi.get(mazzo.nome))
                        if completa:
                            for p, n in identificativi_p.items():
                                chiave = f"personaggio_{n}"
                                tempi[chiave].append(0 if ritorno and p in catalogo.pool_base["P"]
                                                     else g.traguardi.get(chiave))
                    for traguardo, valori in tempi.items():
                        statistica_mazzo = statistica(valori, numero, GIORNI_E8)
                        quota = statistica_mazzo.pop("entro_7_giorni")
                        esiti.append({"variante": regole.variante, "set": catalogo.nome, "coorte": coorte,
                                      "profilo": nome, "mazzo": mazzo.nome, "traguardo": traguardo,
                                      "n": numero, "entro_14_giorni": quota, **statistica_mazzo})
        if completa and nome in {"normale", "farming"}:
            # La metrica di EC-0c riguarda solo le entrate ricorrenti.
            # Usa le stesse partite senza troncare al completamento del mazzo.
            totali = Counter()
            for calendario, _ in calendari:
                for vittorie, sconfitte in calendario:
                    _, con, senza = premi_partite(vittorie, sconfitte, regole.modello["partite"],
                                                  regole.ipotesi["partite_turni"],
                                                  regole.ipotesi["partite_livello"])
                    totali.update(partite_tappi=con, partite_tappi_senza_tetti=senza,
                                  partite_giocate=vittorie + sconfitte,
                                  giornaliera_tappi=regole.modello["missioni"]["giornaliera"]["tappi"])
            farming.append((nome, totali))
    return esiti, dict(farming)


def minimi(righe):
    gruppi = {}
    for riga in righe:
        chiave = (riga["set"], riga["coorte"])
        quota = riga["entro_14_giorni"]
        gruppi[chiave] = min(gruppi.get(chiave, 1), quota)
    return gruppi


def taratura(parametri, cataloghi, numero, scadenza):
    dati = []
    risultati = []
    vincoli_casi = {}

    def prova(variante):
        regole, vincolo = regole_per(parametri, variante)
        dati_variante, _ = misura(regole, cataloghi, ("normale",), GIORNI_E8, numero,
                                  SEME_TARATURA, scadenza)
        dati.extend(dati_variante)
        vincoli_casi[variante.nome] = vincolo
        minimo = min(minimi(dati_variante).values())
        risultati.append({"parametri": asdict(variante), "minimo": minimo})
        print(f"{variante.nome}: minimo {minimo:.1%}", flush=True)
        return minimo

    base = Variante("D-unico-8")
    contatori = [(n, prova(replace(base, nome=f"D-unico-{n}", n=n))) for n in (12, 8, 6, 5, 4, 3, 2, 1)]
    n_sonda = next((n for n, quota in contatori if quota >= OBIETTIVO_TARATURA),
                   max(contatori, key=lambda x: x[1])[0])
    prova(Variante("R-base", famiglia="R"))
    for n in (8, n_sonda) if n_sonda != 8 else (8,):
        prova(replace(base, nome=f"D-rarita-{n}", n=n, tipo="rarita"))
    ancora = replace(base, n=n_sonda)
    prova(replace(ancora, nome="P-1-su-5", frequenza_p=5))
    prova(replace(ancora, nome="mercato-tetto-15", tetto_denti=15))
    prova(replace(ancora, nome="pool-cumulativo", buste_per_set=False))

    # A regole fissate, varia la valuta. Se il contatore è più generoso
    # di N=4, prova anche se i prezzi e le entrate permettono di risalire.
    for n in sorted({n_sonda, max(4, n_sonda)}, reverse=True):
        ancora = replace(base, n=n)
        prova(replace(ancora, nome=f"N{n}-prezzo-950", busta_tappi=950))
        prova(replace(ancora, nome=f"N{n}-giornaliera-450", giornaliera_tappi=450))
        prova(replace(ancora, nome=f"N{n}-giornaliera-600", giornaliera_tappi=600))
        prova(replace(ancora, nome=f"N{n}-busta-P-2500", busta_p_tappi=2500, busta_p_denti=250))
    return dati, risultati, vincoli_casi


def raccomanda(risultati):
    # Prima prova a conservare la valuta della bozza, poi considera la taratura.
    candidati = [r for r in risultati if r["parametri"]["nome"].startswith("D-unico-")]
    base = next((r for r in candidati if r["minimo"] >= OBIETTIVO_TARATURA), None)
    if base is None:
        base = max(risultati, key=lambda r: r["minimo"])
    return Variante(**base["parametri"])


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--ripetizioni-taratura", type=int, default=80)
    parser.add_argument("--ripetizioni-conferma", type=int, default=240)
    parser.add_argument("--budget-secondi", type=int, default=BUDGET_SECONDI)
    args = parser.parse_args()
    if min(args.ripetizioni_taratura, args.ripetizioni_conferma, args.budget_secondi) < 1:
        parser.error("Ripetizioni e budget devono essere positivi")
    if args.budget_secondi > BUDGET_SECONDI:
        parser.error("Il budget massimo è 20 minuti")
    inizio = monotonic()
    scadenza = inizio + args.budget_secondi
    parametri = leggi(PARAMETRI)
    base = carica_dati(parametri)
    cataloghi = prepara_cataloghi(base, parametri["modello"])
    tarati, risultati, vincoli_casi = taratura(parametri, cataloghi, args.ripetizioni_taratura, scadenza)
    scelta = raccomanda(risultati)
    regole, vincolo = regole_per(parametri, scelta)
    print(f"Conferma indipendente: {scelta.nome}", flush=True)
    conferma, flussi = misura(regole, cataloghi, regole.modello["profili"], ORIZZONTE,
                              args.ripetizioni_conferma, SEME_CONFERMA, scadenza, completa=True)
    USCITE.mkdir(parents=True, exist_ok=True)
    salva_csv(USCITE, "taratura.csv", tarati)
    salva_csv(USCITE, "esiti.csv", conferma)
    salva_csv(USCITE, "farming.csv", [rapporti_farming(flussi, args.ripetizioni_conferma, ORIZZONTE)])
    evidenza = {
        "seme_taratura": SEME_TARATURA, "seme_conferma": SEME_CONFERMA,
        "seme_liste": SEME_LISTE, "orizzonte": ORIZZONTE, "secondi": round(monotonic() - inizio, 2),
        "percorso": PERCORSO, "nodi_vinti": cataloghi[0].dati.nodi, "tappe": TAPPE,
        "modello_raccomandato": regole.modello, "taratura": risultati,
        "raccomandato": asdict(scelta), "vincoli_raccomandato": vincolo, "vincoli_taratura": vincoli_casi,
        "cataloghi": {c.nome: {"pool": {r: len(pool) for r, pool in c.dati.pool.items()},
                               "aggiunte": {r: len(pool) for r, pool in c.pool_nuovo.items()},
                               "liste": {m.nome: dict(m.carte) for m in c.dati.obiettivi}}
                      for c in cataloghi},
        "ingressi_sha256": {p: sha256((ROOT / p).read_bytes()).hexdigest() for p in (
            "tools/economia/parametri.json",
            "tools/carriere/pacchetti/principale.json",
            "server/src/main/resources/sets/base.json",
            "server/src/test/resources/set-base/mazzi-prova.json",
            "server/src/test/resources/set-base/sb-22/costruiti.json",
        )},
    }
    (USCITE / "giro.json").write_text(json.dumps(evidenza, ensure_ascii=False, separators=(",", ":")) + "\n",
                                     encoding="utf-8", newline="\n")
    print(f"EC-0d: {evidenza['secondi']:.2f} s")


if __name__ == "__main__":
    main()
