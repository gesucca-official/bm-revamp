"""Ingressi sintetici e politica del mazzo scelto per EC-0d."""

from collections import Counter
from dataclasses import dataclass, replace
from random import Random

from dati import CODICI, Dati, LEGATE_JAVA, RARITA, ROOT, ULTIMA_JAVA, leggi, mazzo_r02
from simulatore import Giocatore

PERCORSO = (
    "i1", "i2a", "i3a", "i4", "ii1", "ii2a", "ii3", "iii1",
    "iii2a", "iii3a", "iii4", "iii5", "f2", "f1",
)
TAPPE = ("tutorial", "pvp", "primo_finale")
SEME_LISTE = 20261201


def nodi_primo_finale():
    carriera = leggi(ROOT / "tools/carriere/pacchetti/principale.json")["carriera"]
    nodi = {n["id"]: n for n in carriera["nodi"]}
    if carriera["inizio"] != PERCORSO[0]:
        raise ValueError("È cambiato l’inizio della carriera")
    for origine, arrivo in zip(PERCORSO, PERCORSO[1:]):
        nodo = nodi[origine]
        uscite = [nodo["uscita"].get("verso", {})]
        uscite.extend(u["verso"] for u in nodo["uscita"].get("condizionate", []))
        for passo in nodo["passi"]:
            if passo["tipo"] == "scelta":
                uscite.extend(o.get("verso", {}) for o in passo["opzioni"])
        if not any(u.get("nodo") == arrivo for u in uscite):
            raise ValueError(f"Il percorso EC-0d non collega {origine} a {arrivo}")
    if not any(u["verso"].get("finale") == "Il Serraglio è di tutti"
               for u in nodi[PERCORSO[-1]]["uscita"]["condizionate"]):
        raise ValueError("È cambiato il finale del percorso EC-0d")
    sblocchi = {passo["sblocco"] for id_nodo in PERCORSO for passo in nodi[id_nodo]["passi"]
                if passo["tipo"] == "sblocco"}
    if not set(carriera["obbligatori"]) <= sblocchi:
        raise ValueError("Il percorso EC-0d non contiene tutti gli sblocchi obbligatori")
    return [n for n in PERCORSO if any(p["tipo"] in {"partita", "catena"}
                                      for p in nodi[n]["passi"])]


@dataclass
class Catalogo:
    nome: str
    dati: Dati
    pool_base: dict
    pool_nuovo: dict
    set_carte: tuple


def pool_di(carte, personaggi):
    pool = {r: [] for r in CODICI.values()}
    for identita, dati in sorted({**carte, **personaggi}.items()):
        pool[CODICI[dati["rarity"]]].append(identita)
    return pool


def nuove_carte(base, catalogo):
    if catalogo == "espansione":
        quantita = {"COMMON": 22, "UNCOMMON": 28, "RARE": 10}
        carte = {f"esp.{rarita}.{n:02d}": {"kind": "ACTION", "rarity": rarita}
                 for rarita, copie in quantita.items() for n in range(1, copie + 1)}
        return carte, {}, {}

    def traduci(carta):
        return "set2." + carta

    carte = {}
    for id_carta, carta in base.carte.items():
        copia = carta.copy()
        for chiave in ("boundTo", "exclusiveTo"):
            if chiave in copia:
                copia[chiave] = traduci(copia[chiave])
        # Questi tipi sono definiti dalle classi Java del Set Base.
        if id_carta == ULTIMA_JAVA:
            copia["lastResort"] = True
        if id_carta in LEGATE_JAVA:
            copia["boundTo"] = traduci(LEGATE_JAVA[id_carta])
        carte[traduci(id_carta)] = copia
    personaggi = {traduci(p): {**dati, "basic": traduci(dati["basic"])}
                  for p, dati in base.personaggi.items()}
    return carte, personaggi, traduci


def liste_future(base, carte, personaggi, nuove, modello, seme=SEME_LISTE):
    rng = Random(seme)
    negli_starter = set().union(*(m.carte.keys() for m in base.starter))
    liste = leggi(ROOT / "server/src/test/resources/set-base/sb-22/costruiti.json")["decks"]
    generiche = {r: sorted(c for c, scheda in nuove.items() if CODICI[scheda["rarity"]] == r
                          and not any(scheda.get(k) for k in ("basic", "lastResort", "boundTo",
                                                             "exclusiveTo"))) for r in RARITA}
    # Una sostituzione per identità e per lista, conservando rarità e molteplicità.
    obiettivi = []
    for lista in liste:
        usate = set()
        regolari = {}
        for carta, copie in sorted(lista["cards"].items()):
            scelta = carta
            if carta not in negli_starter:
                pool = generiche[CODICI[carte[carta]["rarity"]]]
                scelta = rng.choice([c for c in pool if c not in usate])
                usate.add(scelta)
            regolari[scelta] = copie
        obiettivi.append(mazzo_r02({**lista, "cards": regolari}, carte, personaggi, modello))
    return obiettivi


def prepara_cataloghi(base, modello):
    base = replace(base, nodi=nodi_primo_finale())
    base_ids = frozenset(base.carte) | base.personaggi.keys()
    cataloghi = [Catalogo("base", base, base.pool, {}, (base_ids,))]
    for nome in ("espansione", "secondo_set"):
        nuove, nuovi_p, traduci = nuove_carte(base, nome)
        carte = {**base.carte, **nuove}
        personaggi = {**base.personaggi, **nuovi_p}
        prove = base.prove.copy()
        if nuovi_p:
            dotazioni = {m.personaggio: m for m in (*base.starter, *base.prove.values())}
            prove.update({traduci(p): replace(mazzo, nome=f"set2-{mazzo.nome}",
                                             personaggio=traduci(p),
                                             carte=Counter({traduci(c): n for c, n in mazzo.carte.items()}))
                          for p, mazzo in dotazioni.items()})
        dati = replace(base, carte=carte, personaggi=personaggi, pool=pool_di(carte, personaggi),
                       prove=prove, obiettivi=liste_future(base, carte, personaggi, nuove, modello))
        cataloghi.append(Catalogo(nome, dati, base.pool, pool_di(nuove, nuovi_p),
                                  (base_ids, frozenset(nuove) | nuovi_p.keys())))
    return cataloghi


class GiocatoreScelto(Giocatore):
    def __init__(self, catalogo, mazzo, ritorno, regole, rng):
        super().__init__(replace(catalogo.dati, obiettivi=[mazzo]), regole, rng)
        self.catalogo = catalogo
        self.mazzo = mazzo
        self.ritorno = ritorno
        self.set_incompleti = list(catalogo.set_carte)
        self.pool_nodi = catalogo.pool_base

    def inizia(self):
        if not self.ritorno:
            super().inizia()
            return
        self.possedute.update({c: self.modello["copie_utili"]
                               for r in RARITA for c in self.catalogo.pool_base[r]})
        for personaggio in self.catalogo.pool_base["P"]:
            self.possedute[personaggio] = 1
        self.set_incompleti.pop(0)
        self.registra()

    def soddisfa_scelte(self):
        # Si conservano i jolly fino a quando chiudono la lista. Evita riscatti
        # di carte che potrebbero ancora uscire dalle buste.
        if self.mazzo.personaggio not in self.possedute or not self.jolly.total():
            return
        mancanti = Counter()
        for carta, copie in self.carte_mancanti(self.mazzo).items():
            mancanti[self.rarita[carta]] += copie
        rimaste = sum(max(0, mancanti[r] - self.jolly[r]) for r in RARITA)
        if rimaste <= self.jolly["unico"]:
            super().soddisfa_scelte()

    def seleziona_pool(self):
        if not self.catalogo.pool_nuovo or not self.regole.ipotesi["buste_per_set"]:
            return self.dati.pool
        utili_base = Counter()
        utili_nuove = Counter()
        for carta in self.carte_mancanti(self.mazzo):
            rarita = self.rarita[carta]
            (utili_nuove if carta in self.catalogo.set_carte[1] else utili_base)[rarita] += 1
        slot = self.modello["buste"]["slot"]
        pesi = {"C": slot["C"], "NC": slot["NC"], "R": slot["alto"]}
        candidati = [(self.catalogo.pool_base, utili_base), (self.catalogo.pool_nuovo, utili_nuove)]
        # A parità si apre il set nuovo, anche a mazzo completato.
        pool, _ = max(reversed(candidati),
                      key=lambda x: sum(pesi[r] * x[1][r] / len(x[0][r]) for r in RARITA))
        return {**pool, "P": self.dati.pool["P"]}

    def nuovo_pacco(self, tipo, valuta=None):
        self.pool_buste = self.seleziona_pool()
        super().nuovo_pacco(tipo, valuta)

    def registra(self):
        for carte in tuple(self.set_incompleti):
            if carte <= self.possedute.keys():
                self.set_incompleti.remove(carte)
                self.accredita(0, self.modello["achievement"]["set_completo_denti"], "achievement")
                self.acquista()
        if self.mazzo.nome not in self.traguardi and self.mazzo.personaggio in self.possedute:
            if not self.carte_mancanti(self.mazzo):
                self.traguardi[self.mazzo.nome] = self.giorno
