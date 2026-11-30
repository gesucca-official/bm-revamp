import copy
from collections import Counter
from fractions import Fraction
from random import Random
from time import monotonic
import unittest

from dati import IPOTESI, ROOT, carica_dati, leggi, mazzo_r02, nodi_con_partita
from run import PARAMETRI, misura, statistica
from simulatore import Giocatore, Regole, apri_busta, premi_partite, vendi, vincoli


class EconomiaTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.parametri = leggi(PARAMETRI)
        cls.modello = cls.parametri["modello"]
        cls.dati = carica_dati(cls.parametri)

    def regole(self, scenario="D", variante="unico-8"):
        dati = self.parametri["scenari"][scenario]
        return Regole(scenario, variante, self.modello, self.parametri[IPOTESI],
                      dati["modello"], dati[IPOTESI], dati["varianti"][variante]["modello"])

    def test_catalogo_e_mazzi(self):
        self.assertEqual({r: len(c) for r, c in self.dati.pool.items()},
                         {"C": 42, "NC": 56, "R": 19, "P": 7})
        self.assertEqual(len(self.dati.starter), 5)
        self.assertEqual(len(self.dati.obiettivi), 7)
        self.assertEqual({m.nome for m in self.dati.prove.values()}, {"sergio", "duccio"})
        for mazzo in (*self.dati.starter, *self.dati.prove.values(), *self.dati.obiettivi):
            self.assertEqual(sum(mazzo.carte.values()), 24)
            self.assertLessEqual(max(mazzo.carte.values()), 2)
        giocatore = Giocatore(self.dati, self.regole(), Random(1))
        for mazzo in self.dati.starter:
            giocatore.consegna_mazzo(mazzo)
        spazienzio = self.dati.obiettivi[0]
        self.assertEqual(giocatore.carte_mancanti(spazienzio)["base.spazienzio.bound.TestaAlMuro"], 1)
        self.assertEqual(len(giocatore.ammessi()), 5)

    def test_r02_rifiuta_mazzi_non_validi(self):
        lista = leggi(ROOT / "server/src/main/resources/sets/base.json")["decks"][0]
        input_non_validi = [copy.deepcopy(lista) for _ in range(5)]
        carta = next(iter(lista["cards"]))
        input_non_validi[0]["cards"].pop(carta)
        input_non_validi[1]["cards"][carta] = 3
        input_non_validi[2]["bound"][0] = input_non_validi[2]["bound"][1]
        input_non_validi[3]["lastResort"] = "junkie.LethalHeroinDose"
        input_non_validi[4]["bound"][0] = "base.mara.bound.PassoStretto"
        for numero, non_valido in enumerate(input_non_validi):
            with self.subTest(caso=numero), self.assertRaisesRegex(ValueError, "R02:"):
                mazzo_r02(non_valido, self.dati.carte, self.dati.personaggi, self.modello)

    def test_nodi_contati_e_fallback(self):
        self.assertEqual(len(self.dati.nodi), 20)
        self.assertIn("i1", self.dati.nodi)
        self.assertNotIn("f1", self.dati.nodi)
        nodi, fonte = nodi_con_partita(ROOT / "tools/economia/assente.json", 20)
        self.assertEqual((len(nodi), fonte), (20, IPOTESI))

    def test_composizione_buste(self):
        rng = Random(5)
        pool = self.dati.pool
        regole = self.modello["buste"]
        for _ in range(50):
            busta = apri_busta(rng, pool, set(pool["P"]), regole)
            self.assertEqual(len(busta), 6)
            self.assertTrue(all(c in pool["C"] for c in busta[:3]))
            self.assertTrue(all(c in pool["NC"] for c in busta[3:5]))
            self.assertIn(busta[5], pool["R"])

    def test_personaggio_solo_se_non_posseduto(self):
        rng = Random(5)
        pool = self.dati.pool
        regole = {**self.modello["buste"], "probabilita_personaggio": [1, 1]}
        ultimo = pool["P"][-1]
        for garantita in (False, True):
            busta = apri_busta(rng, pool, set(pool["P"][:-1]), regole, garantita)
            self.assertEqual(busta[-1], ultimo)
        with self.assertRaisesRegex(ValueError, "esaurita"):
            apri_busta(rng, pool, set(pool["P"]), regole, True)

    def test_personaggio_con_mazzo_di_prova(self):
        giocatore = Giocatore(self.dati, self.regole(), Random(3))
        for mazzo in self.dati.starter:
            giocatore.consegna_mazzo(mazzo)
        giocatore.nuovo_pacco("personaggio")
        self.assertEqual(len(set(self.dati.prove) & giocatore.possedute.keys()), 1)
        personaggio = next(iter(set(self.dati.prove) & giocatore.possedute.keys()))
        self.assertFalse(giocatore.carte_mancanti(self.dati.prove[personaggio]))
        self.assertEqual(giocatore.traguardi[f"personaggio_{self.dati.prove[personaggio].nome}"], 0)

    def test_scala_premi_e_ammissibilita(self):
        regole = self.modello["partite"]
        for vittorie, cumulato in enumerate((0, 300, 500, 600, 650, 700, 750, 800, 850, 900, 950)):
            self.assertEqual(premi_partite(vittorie, 0, regole, 3, "Normale"),
                             (vittorie, cumulato, cumulato))
        self.assertEqual(premi_partite(12, 11, regole, 3, "Normale"), (12, 1200, 1325))
        self.assertEqual(premi_partite(2, 2, regole, 2, "Normale"), (0, 0, 0))
        self.assertEqual(premi_partite(2, 2, regole, 3, "Facile"), (0, 0, 0))

    def test_tetti_giornalieri_e_settimanali(self):
        giocatore = Giocatore(self.dati, self.regole(), Random(7))
        profilo = self.modello["profili"]["normale"]
        for giorno in (1, 2, 3, 4):
            giocatore.gioca(giorno, 0, 0, profilo)
        giocatore.gioca(5, 50, 50, profilo)
        self.assertEqual(giocatore.flussi["partite_tappi"] + giocatore.flussi["giornaliera_tappi"], 2100)
        giocatore.gioca(6, 50, 50, profilo)
        self.assertEqual(giocatore.flussi["partite_tappi"] + giocatore.flussi["giornaliera_tappi"], 3600)
        self.assertEqual(giocatore.flussi["settimanale_denti"], 10)
        giocatore.gioca(8, 7, 0, profilo)
        self.assertEqual(giocatore.flussi["settimanale_denti"], 20)

    def test_tetto_del_mercato_e_reset(self):
        regole = self.regole()
        mercato = regole.scenario_modello["mercato"]
        self.assertEqual(vendi(Counter(R=4, NC=1, C=1), 0, mercato), (270, 30))
        self.assertEqual(vendi(Counter(R=1, C=1), 29, mercato), (200, 1))
        giocatore = Giocatore(self.dati, regole, Random(2))
        giocatore.da_convertire.update(R=4)
        giocatore.converti_eccedenze()
        self.assertEqual(giocatore.denti_venduti, 30)
        giocatore.gioca(8, 0, 0, self.modello["profili"]["leggero"])
        giocatore.da_convertire.update(R=1)
        giocatore.converti_eccedenze()
        self.assertEqual(giocatore.denti_venduti, 10)
        self.assertEqual(giocatore.flussi["mercato_denti"], 40)

    def test_rivendita_strettamente_sotto_40_e_importi(self):
        esito = vincoli(self.parametri)
        ordinaria = esito["rivendita_massima"]["D"]["ordinarie"]
        self.assertTrue(esito["ok"])
        self.assertEqual((ordinaria["tappi"]["massimo"], ordinaria["denti"]["massimo"]), (360, 17))
        copia = copy.deepcopy(self.parametri)
        copia["scenari"]["D"]["modello"]["mercato"]["tappi"].update(C=50, NC=25, R=200)
        copia["modello"]["tappe"]["primo_finale"]["denti"] = 13
        esito = vincoli(copia)
        self.assertEqual(esito["rivendita_massima"]["D"]["ordinarie"]["tappi"]["percento"], 40)
        self.assertFalse(esito["rivendita_massima"]["D"]["ordinarie"]["tappi"]["ok"])
        self.assertEqual(esito["numeri_tondi"]["denti"]["fuori_regola"], [13])

    def test_jolly_d_pari_valore_atteso_e_contatore(self):
        for n in range(6, 13):
            variante = self.regole(variante=f"rarita-{n}")
            mercato = variante.scenario_modello["mercato"]["tappi"]
            media = Fraction(sum(mercato[r] for r in variante.rarita_jolly), len(variante.rarita_jolly))
            self.assertEqual(variante.ritmo_jolly * media, Fraction(mercato["R"], n))
        giocatore = Giocatore(self.dati, self.regole(), Random(4))
        for giocatore.buste in range(1, 8):
            giocatore.contatore_busta()
        self.assertEqual(giocatore.jolly["unico"], 0)
        giocatore.buste = 8
        giocatore.contatore_busta()
        self.assertEqual(giocatore.jolly["unico"], 1)

    def test_r_frammenti_e_jolly_per_rarita(self):
        giocatore = Giocatore(self.dati, self.regole("R", "base"), Random(6))
        for giocatore.buste in range(1, 13):
            giocatore.contatore_busta()
        self.assertEqual((giocatore.jolly["NC"], giocatore.jolly["R"]), (3, 1))
        giocatore.da_convertire.update(R=4, NC=5)
        giocatore.converti_eccedenze()
        self.assertEqual((giocatore.jolly["R"], giocatore.frammenti), (2, 50))
        self.assertEqual(giocatore.saldo.total(), 0)

    def test_statistiche_contano_chi_non_arriva(self):
        esito = statistica([0, 7, 8, None, None], 5, 7)
        self.assertEqual(esito, {"entro_7_giorni": 0.4, "osservati": 3,
                                 "mediana_giorni": 8, "p90_giorni": None})

    def test_determinismo_su_tutti_i_casi(self):
        copia = copy.deepcopy(self.parametri)
        copia[IPOTESI]["orizzonte_giorni"] = 10
        deadline = monotonic() + 15
        primo = misura(copia, self.dati, 10, 2, deadline)
        self.assertEqual(len(primo["esiti.csv"]), 15 * 4 * 11)
        self.assertEqual(primo, misura(copia, self.dati, 10, 2, deadline))
        self.assertNotEqual(primo, misura(copia, self.dati, 20, 2, deadline))
