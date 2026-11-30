"""Ingressi del simulatore e controllo delle liste secondo R02."""

from collections import Counter
from dataclasses import dataclass
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
RARITA = ("C", "NC", "R")
CODICI = dict(zip(("COMMON", "UNCOMMON", "RARE", "PROTAGONIST"), (*RARITA, "P")))
IPOTESI = "ipotesi EC-0c"
# Il catalogo delega questi sottotipi a classi Java. Riferimento: Set Base, schede LR-PIN, CES-BO1, ROC-BO2.
LEGATE_JAVA = {
    "base.cesira.bound.NeRiparliamoFuori": "base.character.Cesira",
    "base.rocco.bound.MiRialzo": "base.character.Rocco",
}
ULTIMA_JAVA = "base.pino.UltimoGiro"


def leggi(percorso):
    return json.loads(percorso.read_text(encoding="utf-8"))


@dataclass
class Mazzo:
    nome: str
    personaggio: str
    carte: Counter


@dataclass
class Dati:
    carte: dict
    personaggi: dict
    pool: dict
    starter: list
    prove: dict
    obiettivi: list
    nodi: list
    fonte_nodi: str


def mazzo_r02(lista, carte, personaggi, modello):
    personaggio = lista["character"]
    basic = personaggi[personaggio]["basic"]
    legate = lista["bound"]
    ultima = lista["lastResort"]
    regolari = lista["cards"]
    legata_a = lambda carta: carte[carta].get("boundTo", LEGATE_JAVA.get(carta))
    if not lista["id"] or "/" in lista["id"] or not carte[basic].get("basic"):
        raise ValueError(f"R02: identificativo o basic non validi in {lista['id']}")
    if (len(legate) != modello["legate_per_mazzo"] or len(set(legate)) != len(legate)
            or any(legata_a(carta) != personaggio for carta in legate)):
        raise ValueError(f"R02: legate non valide in {lista['id']}")
    if (not (carte[ultima].get("lastResort") or ultima == ULTIMA_JAVA)
            or carte[ultima].get("exclusiveTo", personaggio) != personaggio):
        raise ValueError(f"R02: ultima risorsa non valida in {lista['id']}")
    if (sum(regolari.values()) != modello["regolari_per_mazzo"]
            or any(type(copie) is not int or not 1 <= copie <= modello["copie_utili"]
                   for copie in regolari.values())):
        raise ValueError(f"R02: numero di carte o di copie non valido in {lista['id']}")
    for carta in regolari:
        dati = carte[carta]
        if (dati.get("kind") not in {"ACTION", "ITEM", None}
                or (not dati.get("kind") and not dati.get("java"))
                or dati.get("basic") or dati.get("lastResort") or carta == ULTIMA_JAVA
                or legata_a(carta) or dati.get("exclusiveTo", personaggio) != personaggio):
            raise ValueError(f"R02: {carta} non è una regolare ammessa in {lista['id']}")
    return Mazzo(lista["id"].rsplit("-", 1)[-1], personaggio,
                 Counter(regolari) + Counter([basic, *legate, ultima]))


def nodi_con_partita(percorso, fallback):
    try:
        nodi = leggi(percorso)["carriera"]["nodi"]
        incontri = [nodo["id"] for nodo in nodi
                    if any(passo["tipo"] == "partita" for passo in nodo["passi"])]
    except (OSError, ValueError, KeyError, TypeError):
        return [f"ipotesi-{n + 1}" for n in range(fallback)], IPOTESI
    if not incontri or len(incontri) != len(set(incontri)):
        raise ValueError("La carriera deve contenere nodi combattuti con id distinti")
    return incontri, percorso.relative_to(ROOT).as_posix()


def carica_dati(parametri):
    modello = parametri["modello"]
    base = leggi(ROOT / "server/src/main/resources/sets/base.json")
    sb22 = leggi(ROOT / "server/src/test/resources/set-base/sb-22/costruiti.json")
    prove = leggi(ROOT / "server/src/test/resources/set-base/mazzi-prova.json")
    carte = {carta["binding"]: carta for carta in base["cards"]}
    personaggi = {personaggio["id"]: personaggio for personaggio in base["characters"]}
    pool = {r: [] for r in CODICI.values()}
    for identita, carta in sorted({**carte, **personaggi}.items()):
        pool[CODICI[carta["rarity"]]].append(identita)
    if {r: len(disponibili) for r, disponibili in pool.items()} != modello["rarita"]:
        raise ValueError("Le quantità per rarità del catalogo divergono dal modello")
    starter_per_id = {lista["id"]: lista for lista in base["decks"]}
    converti = lambda lista: mazzo_r02(lista, carte, personaggi, modello)
    starter = [converti(starter_per_id[nome]) for nome in modello["starter"]]
    obiettivi = [converti(lista) for lista in sb22["decks"]]
    if len(obiettivi) != len(personaggi) or {mazzo.personaggio for mazzo in obiettivi} != set(personaggi):
        raise ValueError("Serve un costruito SB-22 per ogni personaggio del Set Base")
    speciali = {mazzo.nome: mazzo.personaggio for mazzo in obiettivi
                if mazzo.nome in modello["personaggi_da_busta"]}
    prove = {lista["character"]: converti(lista) for lista in prove["decks"]
             if lista["id"] in {f"prova-{nome}" for nome in speciali}}
    if set(prove) != set(speciali.values()) or set(prove) & {mazzo.personaggio for mazzo in starter}:
        raise ValueError("Servono i mazzi di prova dei soli personaggi fuori dagli starter")
    nodi, fonte = nodi_con_partita(ROOT / "tools/carriere/pacchetti/principale.json",
                                  parametri[IPOTESI]["fallback_numero_nodi"])
    return Dati(carte, personaggi, pool, starter, prove, obiettivi, nodi, fonte)
