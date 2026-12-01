from random import Random
import unittest
from unittest.mock import patch
from time import monotonic

from dati import carica_dati, leggi
from run import PARAMETRI
from run_ec0d import Variante, regole_per
from run_ec0d_a2 import GiocatoreA2, attesa_tappi, griglia_premi, statistiche, verifica_vincoli, misura, minimo
from scelto import prepara_cataloghi


class EconomiaA2Test(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.p = leggi(PARAMETRI)
        cls.cataloghi = prepara_cataloghi(carica_dati(cls.p), cls.p["modello"])
        cls.regole, _ = regole_per(cls.p, Variante("a", n=10))

    def giocatore(self, catalogo=2, ritorno=False, denti=0):
        c = self.cataloghi[catalogo]
        return GiocatoreA2(c, c.dati.obiettivi[0], ritorno, self.regole, Random(2), denti_settimana=denti)

    def test_slot_ordinario_separato_e_senza_p_nellespansione(self):
        for indice in (1, 2):
            g = self.giocatore(indice, True)
            g.inizia()
            pool = g.seleziona_pool()
            self.assertIs(pool, g.catalogo.pool_nuovo)
            self.assertEqual(pool["P"], g.catalogo.pool_nuovo["P"])
            g.nuovo_pacco("ordinarie")

    def test_garantita_non_pesca_nel_set_esaurito(self):
        g = self.giocatore(2, True)
        g.inizia()
        self.assertIs(g.seleziona_pool("personaggio"), g.catalogo.pool_nuovo)
        prima = set(g.possedute)
        g.nuovo_pacco("personaggio")
        nuovi_p = set(g.possedute).difference(prima).intersection(g.dati.personaggi)
        self.assertEqual(len(nuovi_p), 1)
        self.assertTrue(nuovi_p <= set(g.catalogo.pool_nuovo["P"]))
        # Esauriti tutti i P, la busta garantita non è più candidata all'acquisto.
        g.possedute.update({p: 1 for p in g.dati.personaggi})
        self.assertIsNone(g.seleziona_pool("personaggio"))
        g.saldo["denti"] = 300
        g.acquista()
        self.assertEqual(g.flussi["buste_personaggio"], 1)

    def test_garantita_espansione_usa_il_base_se_solo_li_mancano_p(self):
        g = self.giocatore(1)
        g.inizia()
        self.assertIs(g.seleziona_pool("personaggio"), g.catalogo.pool_base)
        g.nuovo_pacco("personaggio")
        self.assertEqual(sum(p in g.possedute for p in g.catalogo.pool_base["P"]), 6)

    def test_denti_comprati_separati_e_solo_a_inizio_settimana(self):
        g = self.giocatore(0, denti=500)
        g.inizia()
        profilo = self.regole.modello["profili"]["normale"]
        for giorno in range(1, 15):
            g.gioca(giorno, 4, 4, profilo)
        self.assertEqual(g.flussi["comprati_denti"], 1000)
        self.assertGreater(g.flussi["spesa_denti"], 0)
        self.assertEqual(g.flussi["carriera_denti"], 20)

    def test_griglia_ordinata_tonda_e_non_oltre_doppio(self):
        entrate = []
        for _, r in griglia_premi(self.p):
            self.assertTrue(verifica_vincoli(r)["ok"])
            entrate.append(attesa_tappi(r.modello))
        self.assertEqual(entrate, sorted(set(entrate)))
        self.assertEqual(entrate[0], attesa_tappi(self.p["modello"]))
        self.assertEqual(entrate[-1], 2*entrate[0])

    def test_percentili_censurati_non_diventano_completamenti(self):
        s = statistiche([0, 14, 28, None])
        self.assertEqual(s["entro_14_giorni"], .5)
        self.assertEqual(s["entro_28_giorni"], .75)
        self.assertEqual(s["mediana_giorni"], 14)
        self.assertIsNone(s["p90_giorni"])

    def test_sonda_rapida_preserva_il_verdetto_e8(self):
        with patch("run_ec0d_a2.NUMERO", 4):
            for denti in (0, 10000):
                piena = misura(self.regole, self.cataloghi, monotonic()+30, denti=denti)
                rapida = misura(self.regole, self.cataloghi, monotonic()+30, denti=denti, rapido=True)
                self.assertEqual(minimo(piena) >= .8, minimo(rapida) >= .8)
                if minimo(piena) >= .8:
                    self.assertEqual(len(rapida), 25)
                    self.assertEqual(minimo(piena), minimo(rapida))
                else:
                    self.assertLess(len(rapida), 25)


if __name__ == "__main__":
    unittest.main()
