"""Simulazione della collezione e dei flussi. Nessuna dipendenza dal server."""

from collections import Counter
from dataclasses import dataclass, field
from fractions import Fraction
from itertools import cycle
from random import Random

from dati import RARITA

ORDINE_RARITA = {r: posizione for posizione, r in enumerate(RARITA)}


def probabilita(rng, frazione):
    favorevoli, possibili = frazione
    return rng.randrange(possibili) < favorevoli


def apri_busta(rng, pool, possedute, regole, garantita=False):
    disponibili = [p for p in pool["P"] if p not in possedute]
    if garantita and not disponibili:
        raise ValueError("Busta personaggio esaurita")
    estratte = [rng.choice(pool[rarita]) for rarita in ("C", "NC")
                for _ in range(regole["slot"][rarita])]
    for _ in range(regole["slot"]["alto"]):
        esce_personaggio = disponibili and (
            garantita or probabilita(rng, regole["probabilita_personaggio"]))
        if esce_personaggio:
            personaggio = rng.choice(disponibili)
            estratte.append(personaggio)
            disponibili.remove(personaggio)
        else:
            estratte.append(rng.choice(pool["R"]))
    return estratte


def premi_partite(vittorie, sconfitte, regole, turni, livello):
    if turni < regole["min_turni"] or livello not in {
        regole["livello_minimo"], "Difficile", "Maestro"
    }:
        return 0, 0, 0
    scala = regole["vittorie_tappi"]
    vittorie_premiate = min(vittorie, len(scala))
    premi = (sum(scala[:vittorie_premiate])
             + min(sconfitte, regole["tetto_sconfitte"]) * regole["sconfitta_tappi"])
    senza_tetti = (sum(scala[:vittorie_premiate]) + (vittorie - vittorie_premiate) * scala[-1]
                   + sconfitte * regole["sconfitta_tappi"])
    return vittorie, premi, senza_tetti


def vendi(eccedenti, denti_venduti, mercato):
    """Restituisce tappi e denti. Ogni copia si vende per una sola valuta."""
    tappi = denti = 0
    for rarita in reversed(RARITA):
        copie = eccedenti[rarita]
        cambio = mercato["denti"][rarita]
        in_denti = min(copie, (mercato["tetto_denti"] - denti_venduti - denti) // cambio)
        denti += in_denti * cambio
        tappi += (copie - in_denti) * mercato["tappi"][rarita]
    return tappi, denti


def rivendita(modello, mercato):
    esiti = {}
    for tipo in ("ordinarie", "personaggio"):
        esiti[tipo] = {}
        for valuta in ("tappi", "denti"):
            slot = modello["buste"]["slot"]
            massima = sum(slot[r] * mercato[valuta][r] for r in ("C", "NC"))
            if tipo == "ordinarie":
                massima += slot["alto"] * mercato[valuta]["R"]
            prezzo = modello["buste"][tipo][valuta]
            esiti[tipo][valuta] = {
                "massimo": massima,
                "prezzo": prezzo,
                "percento": 100 * massima / prezzo,
                "ok": 100 * massima < prezzo * modello["rivendita_limite_percento"],
            }
    return esiti


def valori_valuta(dati, valuta, campo_valuta=False):
    """Estrae gli importi dai campi tappi/denti e dalle relative tabelle."""
    if type(dati) is int and campo_valuta:
        yield dati
    elif isinstance(dati, list):
        for valore in dati:
            yield from valori_valuta(valore, valuta, campo_valuta)
    elif isinstance(dati, dict):
        for chiave, valore in dati.items():
            if chiave != "numeri_tondi":
                yield from valori_valuta(valore, valuta, campo_valuta or valuta in chiave.split("_"))


def vincoli(parametri):
    modello = parametri["modello"]
    regola = modello["numeri_tondi"]
    mercati = {nome: dati["modello"]["mercato"] for nome, dati in parametri["scenari"].items()
               if "mercato" in dati["modello"]}
    importi = {}
    for valuta in ("tappi", "denti"):
        valori = sorted(set(valori_valuta(parametri, valuta)))
        if valuta == "tappi":
            validi = [v in regola["tappi_sotto_100"] if v < 100
                      else v % regola["tappi_multiplo_da_100"] == 0 for v in valori]
        else:
            validi = [v > 0 and (v in regola["denti_eccezioni"] or v % regola["denti_multiplo"] == 0)
                      for v in valori]
        importi[valuta] = {"valori": valori, "fuori_regola": [v for v, ok in zip(valori, validi) if not ok]}
    buste = {nome: rivendita(modello, mercato) for nome, mercato in mercati.items()}
    return {
        "limite_rivendita_percento": modello["rivendita_limite_percento"],
        "rivendita_massima": buste,
        "numeri_tondi": importi,
        "ok": not any(esito["fuori_regola"] for esito in importi.values())
              and all(esito["ok"] for scenario in buste.values() for tipo in scenario.values()
                      for esito in tipo.values()),
    }


@dataclass
class Regole:
    scenario: str
    variante: str
    modello: dict
    ipotesi: dict
    scenario_modello: dict
    scenario_ipotesi: dict
    variante_modello: dict
    ritmo_jolly: Fraction = Fraction(0)
    rarita_jolly: list = field(default_factory=list)

    def __post_init__(self):
        if self.scenario == "D" and self.variante_modello["tipo"] == "rarita":
            pesi = self.scenario_ipotesi["pesi_jolly_per_rarita"]
            mercato = self.scenario_modello["mercato"]["tappi"]
            riferimento = self.scenario_ipotesi["valore_unico_rarita"]
            valore_pesato = sum(pesi[r] * mercato[r] for r in RARITA)
            self.ritmo_jolly = Fraction(mercato[riferimento] * sum(pesi.values()),
                                        valore_pesato * self.variante_modello["N"])
            self.rarita_jolly = [r for r in RARITA for _ in range(pesi[r])]


class Giocatore:
    def __init__(self, dati, regole, rng):
        self.dati = dati
        self.regole = regole
        self.rng = rng
        self.modello = regole.modello
        self.mercato = regole.scenario_modello.get("mercato")
        self.pool_buste = dati.pool
        self.pool_nodi = dati.pool
        self.possedute = Counter()
        self.rarita = {c: r for r, carte in dati.pool.items() for c in carte}
        self.eccedenti = Counter()
        self.da_convertire = Counter()
        self.jolly = Counter()
        self.jolly_spesi = Counter()
        self.jolly_sprecati = Counter()
        self.saldo = Counter()
        self.flussi = Counter()
        self.buste = 0
        self.frammenti = 0
        self.denti_venduti = 0
        self.arretrati = 0
        self.vittorie_settimana = 0
        self.giorno = 0
        self.traguardi = {}
        self.set_completo = False

    def carte_mancanti(self, mazzo):
        return mazzo.carte - self.possedute

    def ammessi(self):
        return sorted((sum(mancanti.values()), posizione, mancanti)
                      for posizione, mazzo in enumerate(self.dati.obiettivi)
                      if mazzo.personaggio in self.possedute
                      if (mancanti := self.carte_mancanti(mazzo)))

    def aggiungi(self, carta, copie=1, da_busta=False):
        if carta in self.dati.personaggi:
            if carta in self.possedute:
                raise ValueError("Personaggio doppio")
            self.possedute[carta] = 1
            nome = self.dati.prove[carta].nome
            self.traguardi[f"personaggio_{nome}"] = self.giorno
            self.consegna_mazzo(self.dati.prove[carta])
            return
        tetto = self.modello["copie_utili"]
        totale = self.possedute[carta] + copie
        self.possedute[carta] = min(totale, tetto)
        if totale > tetto:
            rarita = self.rarita[carta]
            eccedenza = totale - tetto
            self.eccedenti[rarita] += eccedenza
            self.da_convertire[rarita] += eccedenza
            if da_busta:
                self.flussi[f"eccedenti_buste_{rarita}"] += eccedenza

    def consegna_mazzo(self, mazzo):
        self.possedute[mazzo.personaggio] = 1
        for carta, copie in mazzo.carte.items():
            self.aggiungi(carta, copie)

    def converti_eccedenze(self):
        if self.mercato is not None:
            tappi, denti = vendi(self.da_convertire, self.denti_venduti, self.mercato)
            self.accredita(tappi, denti, "mercato")
            self.denti_venduti += denti
        else:
            cambi = self.regole.scenario_ipotesi["frammenti_per_eccedente"]
            self.frammenti += sum(copie * cambi[r] for r, copie in self.da_convertire.items())
            jolly, self.frammenti = divmod(self.frammenti,
                                         self.regole.scenario_modello["frammenti_per_jolly_R"])
            self.jolly["R"] += jolly
        self.da_convertire.clear()

    def contatore_busta(self):
        regole = self.regole.variante_modello
        if self.regole.scenario == "R":
            self.jolly["NC"] += self.buste % regole["NC_ogni"] == 0
            self.jolly["R"] += self.buste % regole["R_ogni"] == 0
            self.jolly["C"] += probabilita(self.rng, regole["C_probabilita"])
        elif regole["tipo"] == "unico":
            self.jolly["unico"] += self.buste % regole["N"] == 0
        else:
            ritmo = self.regole.ritmo_jolly
            nuovi = (self.buste * ritmo.numerator // ritmo.denominator
                     - (self.buste - 1) * ritmo.numerator // ritmo.denominator)
            for _ in range(nuovi):
                self.jolly[self.rng.choice(self.regole.rarita_jolly)] += 1

    def nuovo_pacco(self, tipo, valuta=None):
        regole = self.modello["buste"]
        carte = apri_busta(self.rng, self.pool_buste, self.possedute, regole, tipo == "personaggio")
        if valuta:
            prezzo = regole[tipo][valuta]
            self.saldo[valuta] -= prezzo
            self.flussi[f"spesa_{valuta}"] += prezzo
        # Le copie della busta precedono il mazzo di prova, per attribuire le eccedenze.
        for carta in carte:
            self.aggiungi(carta, da_busta=True)
        self.buste += 1
        self.flussi[f"buste_{tipo}"] += 1
        self.contatore_busta()
        self.converti_eccedenze()

    def carta_preferita(self, mancanti, offerte):
        return max((c for c in offerte if mancanti[c]),
                   key=lambda c: (ORDINE_RARITA[self.rarita[c]], mancanti[c], c), default=None)

    def soddisfa_scelte(self):
        while self.jolly.total():
            possibili = self.ammessi()
            if not possibili:
                return
            mancanti = possibili[0][2]
            for tipo in (*reversed(RARITA), "unico"):
                if not self.jolly[tipo]:
                    continue
                carta = self.carta_preferita(mancanti, (
                    c for c in mancanti if tipo == "unico" or self.rarita[c] == tipo
                ))
                if carta:
                    if not mancanti[carta] or self.possedute[carta] >= self.modello["copie_utili"]:
                        self.jolly_sprecati[tipo] += 1
                    self.aggiungi(carta)
                    self.jolly[tipo] -= 1
                    self.jolly_spesi[tipo] += 1
                    break
            else:
                return

    def accredita(self, tappi, denti, fonte):
        for valuta, valore in (("tappi", tappi), ("denti", denti)):
            if valore:
                self.saldo[valuta] += valore
                self.flussi[f"{fonte}_{valuta}"] += valore

    def acquista(self):
        regole = self.modello["buste"]
        while True:
            disponibili = ("personaggio", "ordinarie") if any(
                p not in self.possedute for p in self.dati.prove) else ("ordinarie",)
            migliore = next(((tipo, valuta) for tipo in disponibili for valuta in ("denti", "tappi")
                             if self.saldo[valuta] >= regole[tipo][valuta]), None)
            if migliore is None:
                break
            self.nuovo_pacco(*migliore)
            self.soddisfa_scelte()

    def inizia(self):
        for mazzo in self.dati.starter:
            self.consegna_mazzo(mazzo)
        per_nodo = self.modello["nodi"]["scelte"]
        for _, rarita in zip(self.dati.nodi, cycle(self.regole.ipotesi["ciclo_rarita_nodi"])):
            offerte = self.rng.sample(self.pool_nodi[rarita], per_nodo)
            possibili = self.ammessi()
            mancanti = possibili[0][2] if possibili else Counter()
            scelta = self.carta_preferita(mancanti, offerte)
            if scelta is None:
                scelta = next((c for c in offerte
                               if self.possedute[c] < self.modello["copie_utili"]), offerte[0])
            self.aggiungi(scelta)

        self.converti_eccedenze()
        for tappa in self.modello["tappe"].values():
            self.accredita(tappa.get("tappi", 0), tappa.get("denti", 0), "carriera")
            self.jolly["unico"] += tappa.get("jolly", 0)
            for _ in range(tappa.get("buste", 0)):
                self.nuovo_pacco("ordinarie")
        self.soddisfa_scelte()
        self.acquista()
        self.registra()

    def registra(self):
        if not self.set_completo and len(self.possedute) == len(self.dati.carte) + len(self.dati.personaggi):
            self.set_completo = True
            self.accredita(0, self.modello["achievement"]["set_completo_denti"], "achievement")
            self.acquista()
        for mazzo in self.dati.obiettivi:
            if (mazzo.nome not in self.traguardi and mazzo.personaggio in self.possedute
                    and not self.carte_mancanti(mazzo)):
                self.traguardi[mazzo.nome] = self.giorno

    def gioca(self, giorno, vittorie, sconfitte, profilo):
        self.giorno = giorno
        if (giorno - 1) % self.modello["settimana_giorni"] == 0:
            self.denti_venduti = self.vittorie_settimana = 0
        missione = self.modello["missioni"]["giornaliera"]
        self.arretrati = min(self.arretrati + 1, missione["arretrati_max"])
        ipotesi = self.regole.ipotesi
        valide, tappi, senza_tetti = premi_partite(vittorie, sconfitte, self.modello["partite"],
                                                  ipotesi["partite_turni"], ipotesi["partite_livello"])
        self.accredita(tappi, 0, "partite")
        self.flussi["partite_tappi_senza_tetti"] += senza_tetti
        self.flussi["partite_giocate"] += vittorie + sconfitte
        if tappi and profilo["missione"]:
            completate = min(self.arretrati, (vittorie + sconfitte) // ipotesi["partite_per_giornaliera"])
            self.arretrati -= completate
            self.accredita(completate * missione["tappi"], 0, "giornaliera")
        settimanale = self.modello["missioni"]["settimanale"]
        prima = self.vittorie_settimana
        self.vittorie_settimana += valide
        if prima < settimanale["vittorie"] <= self.vittorie_settimana:
            self.accredita(0, settimanale["denti"], "settimanale")
            for _ in range(settimanale["buste"]):
                self.nuovo_pacco("ordinarie")
        self.soddisfa_scelte()
        self.acquista()
        self.registra()


def percorso(dati, regole, profilo, calendario, seme_buste):
    giocatore = Giocatore(dati, regole, Random(seme_buste))
    giocatore.inizia()
    saldi = [(giocatore.saldo["tappi"], giocatore.saldo["denti"])]
    for giorno, (vittorie, sconfitte) in enumerate(calendario, start=1):
        giocatore.gioca(giorno, vittorie, sconfitte, profilo)
        saldi.append((giocatore.saldo["tappi"], giocatore.saldo["denti"]))
    return giocatore, saldi


def calendario_profilo(modello, ipotesi, nome, giorni, seme):
    rng = Random(seme)
    profilo = modello["profili"][nome]
    salti = set(ipotesi["giorni_saltati_leggero"]) if nome == "leggero" else set()
    if len(salti) != profilo["salti"]:
        raise ValueError(f"Calendario incoerente per {nome}")
    calendario = []
    for giorno in range(giorni):
        partite = 0 if giorno % modello["settimana_giorni"] + 1 in salti else profilo["partite"]
        vittorie = sum(rng.randrange(100) < profilo["vittorie_percento"] for _ in range(partite))
        calendario.append((vittorie, partite - vittorie))
    return calendario
