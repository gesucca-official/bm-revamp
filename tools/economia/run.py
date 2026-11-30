"""Esegue EC-0c su tutte le varianti e tutti i profili."""

import argparse
from collections import Counter
import csv
import json
from math import ceil
from pathlib import Path
from random import Random
from time import monotonic

from dati import IPOTESI, RARITA, ROOT, carica_dati, leggi
from simulatore import Regole, calendario_profilo, percorso, vincoli

PARAMETRI = Path(__file__).with_name("parametri.json")
USCITE = ROOT / "docs/reports/ec/ec-0c"
BUDGET_SECONDI = 10 * 60


def salva_csv(directory, nome, righe):
    with (directory / nome).open("w", newline="", encoding="utf-8") as file:
        writer = csv.DictWriter(file, fieldnames=list(righe[0]), lineterminator="\n")
        writer.writeheader()
        writer.writerows(righe)


def statistica(tempi, ripetizioni, settimana):
    osservati = sorted(t for t in tempi if t is not None)

    def percentile(quota):
        rango = ceil(quota * ripetizioni)
        return osservati[rango - 1] if len(osservati) >= rango else None

    return {
        "entro_7_giorni": round(sum(t <= settimana for t in osservati) / ripetizioni, 4),
        "osservati": len(osservati),
        "mediana_giorni": percentile(0.5),
        "p90_giorni": percentile(0.9),
    }


def quantifica(giocatore, modello):
    tempi = giocatore.traguardi.copy()
    principali = [tempo for nome, tempo in tempi.items()
                  if not nome.startswith("personaggio_") and nome not in modello["personaggi_da_busta"]]
    tutti = [tempo for nome, tempo in tempi.items() if not nome.startswith("personaggio_")]
    tempi["uno_dei_cinque_E1"] = min(principali, default=None)
    tempi["uno_dei_sette"] = min(tutti, default=None)

    flussi = giocatore.flussi.copy()
    for tipo in (*RARITA, "unico"):
        flussi[f"jolly_spesi_{tipo}"] = giocatore.jolly_spesi[tipo]
        flussi[f"jolly_sprecati_{tipo}"] = giocatore.jolly_sprecati[tipo]
        flussi[f"jolly_residui_{tipo}"] = giocatore.jolly[tipo]
    for rarita in RARITA:
        flussi[f"eccedenti_{rarita}"] = giocatore.eccedenti[rarita]
        flussi[f"eccedenti_buste_{rarita}"] = giocatore.flussi[f"eccedenti_buste_{rarita}"]
    return tempi, flussi


def ripeti(dati, regole, profilo, calendari, giorni, numero, scadenza):
    esiti = {mazzo.nome: [] for mazzo in dati.obiettivi}
    esiti.update({f"personaggio_{nome}": [] for nome in regole.modello["personaggi_da_busta"]})
    esiti.update({"uno_dei_cinque_E1": [], "uno_dei_sette": []})
    tappi = [0] * (giorni + 1)
    denti = [0] * (giorni + 1)
    flussi = Counter()
    for calendario, seme_buste in calendari:
        if monotonic() >= scadenza:
            raise TimeoutError("Budget di 10 minuti esaurito. Ridurre le ripetizioni.")
        giocatore, saldi = percorso(dati, regole, profilo, calendario, seme_buste)
        tempi, valori = quantifica(giocatore, regole.modello)
        for nome in esiti:
            esiti[nome].append(tempi.get(nome))
        for giorno, (saldo_tappi, saldo_denti) in enumerate(saldi):
            tappi[giorno] += saldo_tappi
            denti[giorno] += saldo_denti
        flussi.update(valori)

    prefisso = {"scenario": regole.scenario, "variante": regole.variante, "profilo": profilo["nome"]}
    esiti_righe = [{**prefisso, "traguardo": nome, **statistica(tempi, numero, regole.modello["obiettivo"]["giorni"])}
                   for nome, tempi in esiti.items()]
    saldi_righe = [{**prefisso, "giorno": giorno,
                    "tappi_medi": round(v_tappi / numero, 2), "denti_medi": round(v_denti / numero, 2)}
                   for giorno, (v_tappi, v_denti) in enumerate(zip(tappi, denti))]
    return esiti_righe, saldi_righe, flussi


def flussi_riga(prefisso, flussi, numero, mercato):
    voci = ("partite_tappi", "partite_tappi_senza_tetti", "partite_giocate", "giornaliera_tappi",
            "settimanale_denti", "carriera_tappi", "carriera_denti", "achievement_denti", "mercato_tappi",
            "mercato_denti", "spesa_tappi", "spesa_denti", "buste_ordinarie", "buste_personaggio")
    voci += tuple(f"jolly_{misura}_{r}" for misura in ("spesi", "sprecati", "residui")
                  for r in (*RARITA, "unico"))
    voci += tuple(f"{misura}_{r}" for misura in ("eccedenti", "eccedenti_buste") for r in RARITA)
    buste = flussi["buste_ordinarie"] + flussi["buste_personaggio"]
    riga = {**prefisso, **{voce: round(flussi[voce] / numero, 3) for voce in voci}}
    for valuta in ("tappi", "denti"):
        riga[f"rivendita_potenziale_media_per_busta_{valuta}"] = (
            round(sum(flussi[f"eccedenti_buste_{r}"] * mercato[valuta][r] for r in RARITA) / buste, 3)
            if mercato else 0)
    return riga


def rapporti_farming(totali, numero, giorni):
    riga = {}
    normale, farming = (totali[n] for n in ("normale", "farming"))
    for modo, colonna in (("con_tetti", "partite_tappi"), ("senza_tetti", "partite_tappi_senza_tetti")):
        def entrate(valori):
            return valori[colonna] + valori["giornaliera_tappi"]

        for profilo, valori in (("normale", normale), ("farming", farming)):
            riga[f"{profilo}_tappi_giorno_{modo}"] = round(entrate(valori) / (numero * giorni), 3)
        riga[f"rapporto_farming_normale_{modo}"] = round(entrate(farming) / entrate(normale), 4)
        riga[f"rapporto_farming_normale_per_partita_{modo}"] = round(
            (entrate(farming) / farming["partite_giocate"])
            / (entrate(normale) / normale["partite_giocate"]), 4)
    return riga


def misura(parametri, dati, seme, numero, scadenza):
    modello, ipotesi = parametri["modello"], parametri[IPOTESI]
    giorni = ipotesi["orizzonte_giorni"]
    rng = Random(seme)
    semi_buste = [rng.getrandbits(64) for _ in range(numero)]
    calendari = {
        nome: [(calendario_profilo(modello, ipotesi, nome, giorni, rng.getrandbits(64)), seme_buste)
               for seme_buste in semi_buste]
        for nome in modello["profili"]
    }
    esiti, saldi, flussi, farming = [], [], [], []
    for scenario, configurazione in parametri["scenari"].items():
        for variante, regole_variante in configurazione["varianti"].items():
            regole = Regole(scenario, variante, modello, ipotesi, configurazione["modello"],
                            configurazione[IPOTESI], regole_variante["modello"])
            prefisso = {"scenario": scenario, "variante": variante}
            totali = {}
            for nome, profilo in modello["profili"].items():
                r_esiti, r_saldi, profilo_flussi = ripeti(
                    dati, regole, {**profilo, "nome": nome}, calendari[nome], giorni, numero, scadenza)
                esiti.extend(r_esiti)
                saldi.extend(r_saldi)
                flussi.append(flussi_riga({**prefisso, "profilo": nome}, profilo_flussi, numero,
                                         regole.scenario_modello.get("mercato")))
                totali[nome] = profilo_flussi
            farming.append({**prefisso, **rapporti_farming(totali, numero, giorni)})
    return {"esiti.csv": esiti, "saldi.csv": saldi, "flussi.csv": flussi, "farming.csv": farming}


def main():
    inizio = monotonic()
    parametri = leggi(PARAMETRI)
    ipotesi = parametri[IPOTESI]
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--seme", type=int, default=ipotesi["seme"])
    parser.add_argument("--ripetizioni", type=int, default=ipotesi["ripetizioni"])
    args = parser.parse_args()
    if args.ripetizioni < 1:
        parser.error("Le ripetizioni devono essere positive")
    esito = vincoli(parametri)
    if not esito["ok"]:
        print(json.dumps(esito, ensure_ascii=False, indent=2))
        parser.exit(1, "Vincoli del modello violati.\n")
    dati = carica_dati(parametri)
    try:
        uscite = misura(parametri, dati, args.seme, args.ripetizioni, inizio + BUDGET_SECONDI)
    except TimeoutError as errore:
        parser.exit(1, f"{errore}\n")
    USCITE.mkdir(parents=True, exist_ok=True)
    for nome, righe in uscite.items():
        salva_csv(USCITE, nome, righe)
    riassunto = {
        "seme": args.seme,
        "ripetizioni_per_profilo_e_variante": args.ripetizioni,
        "orizzonte_giorni": ipotesi["orizzonte_giorni"],
        "budget_secondi": BUDGET_SECONDI,
        "nodi": {"fonte": dati.fonte_nodi, "numero": len(dati.nodi), "id": dati.nodi},
        "conteggi_rarita": {r: len(carte) for r, carte in dati.pool.items()},
        "ritmo_jolly_D_per_rarita": {
            variante: str(Regole("D", variante, parametri["modello"], ipotesi,
                                 parametri["scenari"]["D"]["modello"],
                                 parametri["scenari"]["D"][IPOTESI], v["modello"]).ritmo_jolly)
            for variante, v in parametri["scenari"]["D"]["varianti"].items() if v["modello"]["tipo"] == "rarita"
        },
        "vincoli": esito,
    }
    (USCITE / "vincoli.json").write_text(json.dumps(riassunto, ensure_ascii=False, indent=2) + "\n",
                                        encoding="utf-8", newline="\n")
    print(f"EC-0c: {args.ripetizioni} ripetizioni per caso, {monotonic() - inizio:.2f} s, {USCITE}")


if __name__ == "__main__":
    main()
