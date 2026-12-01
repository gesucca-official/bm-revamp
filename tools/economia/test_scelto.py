from collections import Counter
from random import Random
import unittest

from dati import LEGATE_JAVA, RARITA, ULTIMA_JAVA, carica_dati, leggi
from run import PARAMETRI
from run_ec0d import TAPPE, Variante, regole_per
from scelto import GiocatoreScelto, prepara_cataloghi


class EconomiaSceltaTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.parametri = leggi(PARAMETRI)
        cls.base = carica_dati(cls.parametri)
        cls.cataloghi = prepara_cataloghi(cls.base, cls.parametri["modello"])
        cls.regole, _ = regole_per(cls.parametri, Variante("test"))

    def test_primo_finale_conta_solo_tappe_e_nodi_del_percorso(self):
        dati = self.cataloghi[0].dati
        self.assertEqual(dati.nodi, ["i1", "i2a", "i3a", "i4", "ii1", "ii2a",
                                    "ii3", "iii1", "iii2a", "iii3a", "iii4", "iii5"])
        self.assertEqual(tuple(self.regole.modello["tappe"]), TAPPE)
        self.assertEqual(sum(t.get("jolly", 0) for t in self.regole.modello["tappe"].values()), 3)
        g = GiocatoreScelto(self.cataloghi[0], dati.obiettivi[0], False, self.regole, Random(1))
        g.inizia()
        self.assertEqual(g.flussi["carriera_denti"], 20)
        self.assertEqual(g.flussi["carriera_tappi"], 500)
        self.assertEqual(g.flussi["buste_ordinarie"] - sum(
            g.flussi[f"spesa_{v}"] // self.regole.modello["buste"]["ordinarie"][v]
            for v in ("tappi", "denti")), 2)

    def test_cataloghi_e_liste_non_dipendono_dalla_taratura(self):
        base, espansione, secondo = self.cataloghi
        self.assertEqual([len(espansione.pool_nuovo[r]) for r in (*RARITA, "P")], [22, 28, 10, 0])
        self.assertEqual([len(secondo.pool_nuovo[r]) for r in (*RARITA, "P")], [42, 56, 19, 7])
        presenti = set().union(*(m.carte.keys() for m in base.dati.starter))
        esclusi = set(LEGATE_JAVA) | {ULTIMA_JAVA}
        for originale, espanso, set2 in zip(*(c.dati.obiettivi for c in self.cataloghi)):
            assenze = Counter()
            for carta, quantita in originale.carte.items():
                scheda = self.base.carte[carta]
                if (carta not in presenti | esclusi
                        and not any(scheda.get(k) for k in ("basic", "boundTo", "lastResort"))):
                    assenze[scheda["rarity"]] += quantita
            for catalogo, mazzo in ((espansione, espanso), (secondo, set2)):
                introdotte = Counter()
                for carta, copie in mazzo.carte.items():
                    if carta in catalogo.set_carte[1]:
                        introdotte[catalogo.dati.carte[carta]["rarity"]] += copie
                self.assertEqual(introdotte, assenze)
                self.assertEqual(sum(mazzo.carte.values()), 24)
                self.assertEqual(mazzo.personaggio, originale.personaggio)

    def test_rientro_non_riceve_la_carriera_ne_il_premio_del_base(self):
        catalogo = self.cataloghi[2]
        g = GiocatoreScelto(catalogo, catalogo.dati.obiettivi[0], True, self.regole, Random(1))
        g.inizia()
        self.assertEqual(set(g.possedute), set(catalogo.set_carte[0]))
        self.assertFalse(g.saldo or g.traguardi or g.jolly)
        self.assertEqual(g.set_incompleti, [catalogo.set_carte[1]])

    def test_jolly_attendono_il_mazzo_scelto(self):
        catalogo = self.cataloghi[0]
        mazzo = catalogo.dati.obiettivi[2]
        g = GiocatoreScelto(catalogo, mazzo, False, self.regole, Random(1))
        for starter in g.dati.starter:
            g.consegna_mazzo(starter)
        mancanti = g.carte_mancanti(mazzo)
        g.jolly["unico"] = mancanti.total() - 1
        g.soddisfa_scelte()
        self.assertEqual(g.carte_mancanti(mazzo), mancanti)
        self.assertEqual(g.dati.obiettivi, [mazzo])
        g.jolly["unico"] += 1
        g.soddisfa_scelte()
        g.registra()
        self.assertEqual(g.traguardi, {mazzo.nome: 0})
        self.assertEqual(g.jolly_spesi["unico"], mancanti.total())

    def test_buste_mirate_o_cumulative(self):
        catalogo = self.cataloghi[1]
        mazzo = catalogo.dati.obiettivi[0]
        per_set = GiocatoreScelto(catalogo, mazzo, True, self.regole, Random(1))
        per_set.inizia()
        self.assertEqual(per_set.seleziona_pool()["R"], catalogo.pool_nuovo["R"])
        self.assertEqual(per_set.seleziona_pool()["P"], catalogo.pool_base["P"])
        cumulative, _ = regole_per(self.parametri, Variante("test", buste_per_set=False))
        g = GiocatoreScelto(catalogo, mazzo, True, cumulative, Random(1))
        self.assertIs(g.seleziona_pool(), catalogo.dati.pool)

    def test_taratura_rifiuta_la_rivendita_al_40_percento(self):
        with self.assertRaisesRegex(ValueError, "rivendita"):
            regole_per(self.parametri, Variante("test", busta_tappi=900))
