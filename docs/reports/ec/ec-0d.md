# EC-0d — Chiusura del modello economia 1.0

**EC-0 chiuso: modello 1.0, consegne e riproduzione A2-a completati.**
Fase B diretta, secondo [E10](../../ec-plan.md#decisioni). Nessuna regola attiva di gioco modificata.

## Stato del blocco

- Diagnosi: base `b0e9bcf9a1496deacb14faab34be0530d1ef903a`, main avanti di tre commit dopo fetch riuscito; checkout condiviso
  autorizzato dal proprietario: «Procedi sul checkout condiviso, toccando solo i file del perimetro EC-0d e preservando tutte le modifiche altrui.»
- Diagnosi: Maven/Surefire e mutazioni altrui in corso. Il proprietario chiede «Attendi un mio via prima delle misure»;
  budget preventivo complessivo dei due run **600 s**. Link iniziali: 22 rotti, da confrontare con la base.
  Successiva deroga del proprietario: «in questo caso sono importanti i tempi di esecuzione? in caso contrario, fallo lo stesso se non confligge niente».
  Run avviati con ingressi invariati rispetto ad A2, senza porte né file scritti condivisi con Maven. Tempi usati solo per il budget,
  non come metrica di prestazione; nessuna conclusione sui tempi macchina.
- Modifica: [modello 1.0](../../economia/modello.md), [consegne](../../economia/consegne.md) e configurazione separata;
  parametri e uscite storiche EC-0c/A/A2 preservati. Decisioni E1–E10 citate, non riscritte.
- Modifica: nessun atteso, limite o verificatore preesistente cambiato. Piano, roadmap e sola riga Economia dell’indice chiusi su E10; il criterio di chiusura rinvia esplicitamente il recupero dei nuovi a E9.3.

## Che cosa decide EC-0

E2 dà i nomi tappi e denti; E4–E5 definiscono D, mercato delle eccedenti, niente frammenti o P dai jolly;
E6 dà le liste-obiettivo; E7 fissa busta e forme delle ricompense; E8 il primo finale e la prova sintetica;
E9 separa i P per set e rinvia il recupero dei nuovi; E10 sceglie **a**, jolly unico ogni **10** aperture, con prezzi,
premi e mercato della bozza, e precisa l'obiettivo in due parti. Il modello cita la fonte in ogni sezione.
R e gli altri percorsi restano nei rapporti storici; non si riscrivono i loro esiti.

## Verifiche e misure

### Configurazione e controllo statico

Sintassi del nuovo comando valida; importi tondi e rivendita conformi: ordinaria 36%/17%, personaggio 5,33%/2,33%
(tappi/denti), tutti sotto il 40%. Configurazione [modello 1.0](../../../tools/economia/parametri-modello-1.0.json).
Comando di riproduzione: `python -X utf8 -B tools/economia/run_modello_10.py`.
Esegue il run completo storico tramite le medesime API di `run.py` in una destinazione separata e poi riproduce A2-a;
non riscrive le uscite protette.

### Link

Controllo iniziale `python -X utf8 -B scripts/check-links.py`: 22 link rotti. Confronto con i documenti del commit di base in memoria,
con gli stessi artefatti generati disponibili: 22 sulla base e 22 sullo stato corrente, nessun nuovo.
[Confronto finale](../../../tools/economia/modello-1.0/link.json): ancora 22 rotti e nessun nuovo sullo stato di chiusura.

### Test economia

`python -X utf8 -B -m unittest discover -s tools/economia`: **27 test verdi**.
[Log](../../../tools/economia/modello-1.0/test.txt) · [ingressi A2 e deroga](../../../tools/economia/modello-1.0/preliminare.json).
Nessuna nuova logica di gioco e nessuna mutazione nuova: solo configurazione e comando di riproduzione, con confronti sugli esiti storici.

### Regole

`python -X utf8 -B scripts/check-rules.py`: verde su Regolamento 2.4 e Set Base 1.0.5.

### Riproduzione e obiettivo E10

`python -X utf8 -B tools/economia/run_modello_10.py`: **verde**, due run in **263,47 s** sul budget preventivo di **600 s**.
Run completo storico con 200 ripetizioni, 60 giorni e tutte le varianti D/R per i quattro profili: quattro CSV identici byte per byte.
Poi 1.0 con seme 20261211, 240 prove per caso, 42 giorni, profili leggero/normale/intenso: **315 righe identiche ad A2-a**, oltre
al farming identico. Uscite e parametri EC-0c/A/A2 invariati. [Impronte e vincoli](../../../tools/economia/modello-1.0/giro.json) ·
[Esiti](../../../tools/economia/modello-1.0/esiti.csv) · [Farming](../../../tools/economia/modello-1.0/farming.csv).

Ogni quota minima è il peggiore fra i cinque costruiti E8, scelti separatamente dal giorno 0; normale gratuito:

| Catalogo e coorte | Minimo a 14 giorni | Minimo a 28 giorni | Minimo a 42 giorni |
|---|---:|---:|---:|
| Base / nuovo | 98,75% | 100,00% | 100,00% |
| Espansione sintetica / nuovo | 84,58% | 100,00% | 100,00% |
| Espansione sintetica / rientro | 39,17% | 100,00% | 100,00% |
| Secondo set sintetico / nuovo | 58,75% | 100,00% | 100,00% |
| Secondo set sintetico / rientro | 11,67% | 97,08% | 100,00% |

**E10 verificato nelle ipotesi dichiarate:** Base nuovo minimo **237/240 (98,75%)** entro 14 giorni; rientri sintetici minimo
**233/240 (97,08%)** entro quattro settimane, sopra l'80% per ciascuna lista. Il vecchio obiettivo E8 uniforme a 14 giorni sui 25 casi
resta all'**11,67%** minimo; non è stato fatto passare cambiando gli attesi. E10 precisa il criterio, E9.3 rinvia il recupero dei nuovi
alla prima espansione reale. I nuovi del secondo set sintetico non raggiungono tutti l'80% a 14 giorni: limite esplicito, non corretto
con nuovi premi. Nessun prezzo in euro o acquisto di denti nella 1.0.

**Sergio/Duccio:** mentre si cerca uno dei cinque costruiti, Base nuovo: mediana/p90 Sergio **8–9/20 giorni**, Duccio **7/19**;
nei cataloghi sintetici entrambi oltre 42 giorni con la politica di acquisto immediato. Rientranti: già posseduti al giorno 0.
E10.3 accetta il Base e attribuisce la coda futura alla politica che non risparmia per la garantita; nessuna misura nuova di risparmio.
Farming/normale: **1,4480 per giorno**, **0,1931 per partita** con tetti; senza tetti **3,1864/0,4248**.

### Diff, perimetro e controlli finali

`git diff --check`: verde sull'intero checkout. `python -X utf8 -B scripts/check-links.py`: 22 link rotti, gli stessi della base,
nessuno nuovo; uscita 1 attribuita ai link già presenti, non a EC-0d. `check-rules.py`: verde. Decisioni E1–E10 identiche alla base,
ingressi A2 invariati anche al termine dei run. [Esiti finali](../../../tools/economia/modello-1.0/verifiche.json) ·
[Diff](../../../tools/economia/modello-1.0/diff.txt) · [Link](../../../tools/economia/modello-1.0/link.txt) ·
[Regole](../../../tools/economia/modello-1.0/regole.txt).

Nessuna verifica rimandata richiesta dal perimetro. Nessun rosso nuovo. Nessuna verifica server o client richiesta dalla riga economia:
il codice di gioco non viene modificato da EC-0d; le modifiche altrui del checkout condiviso restano escluse dalla consegna.
Evidenze del giro circa 213 kB, entro il limite indicativo di 3 MB. Nessun push né azione su servizi esterni.


## Consegne e limiti

- **CA-0f:** premi dei nodi, tappe, achievement, validità, contatori e tetti per account, nei [requisiti](../../economia/consegne.md).
  La regia carriere aggiorna la propria Ripartenza; restano le dipendenze SB-30. Non è stato modificato il suo piano.
- **EC-1:** registro di entrambe le valute, denti comprati distinti, copie, aperture, contatore e saldo jolly condivisi,
  mercato con tetto, P per set, diritti una tantum e periodici.
- **EC-2:** negozio e probabilità secondo il modello, con disponibilità per set; niente nuovi articoli o vendita diretta dei jolly.
- **CA-5:** prima copia di Sergio/Duccio con mazzo di prova per giocare subito; tempi Base accettati secondo E10.3.

**Non verificati:** cataloghi futuri reali e liste interamente nuove, altri finali, prezzi in euro, una politica che risparmi
per la garantita o privilegi esplicitamente il Base, combinazione del premio di nodo ripetuto con quello partita.
La riproduzione A2 è un controllo deterministico dello stesso campione, non una conferma statistica indipendente.

## Numeri senza decisione e punti aperti

Nessun nuovo prezzo o premio di prodotto introdotto: gli importi della bozza sono confermati da E10.1; il 40% resta il vincolo
operativo della bozza. Numeri di misura **non decisi come requisiti di prodotto**: profili leggero 4 partite/45%/2 salti,
normale 8/50%/0, intenso 20/55%/0, farming 60/70%/0; ciclo nodi C/C/NC/R e 12 premi (6 C, 3 NC, 3 R);
240 prove, seme 20261211, orizzonte 42 giorni, seme liste 20261201; espansione di 60 carte (22 C, 28 NC, 10 R),
secondo set di 124 identità (42 C, 56 NC, 19 R, 7 P), pool e sostituzioni della ricetta A; budget di verifica 600 s.
Sono ipotesi ereditate dai giri precedenti, dichiarate nel modello, nella configurazione o nella ricetta; non decisioni su set futuri.
Altre ipotesi tecniche ereditate: salti del leggero ai giorni 6 e 7 e una partita per completare la giornaliera; nella configurazione
restano i metadati storici seme 20261130/200 prove/60 giorni, fallback di 20 nodi e pesi 3/2/1 del confronto per rarità, non usati
come configurazione attiva del giro 1.0. Il controllo storico usa quei 200/60 e quel seme; la 1.0 usa esplicitamente 240/42 e 20261211.
Il vincolo del 40% e le suddivisioni numeriche del §8 (tappi 10/20/25/50 sotto 100, multipli di 50 da 100; denti 1/2/5 e multipli di 5)
sono criteri operativi della bozza mantenuti, senza una riga di decisione autonoma sui singoli valori: E5.3 decide la perdita di valore,
E7.8 i numeri tondi, E10.1 conferma mercato, prezzi e premi della bozza.
Conteggi Base e mazzi (124, 42/56/19/7, 20 regolari, 2 copie/legate) provengono da S1/R02, non da E2–E10.
Medie, percentuali di rivendita e massimi 1.500/2.100 sono risultati aritmetici dei numeri confermati.

Restano aperti: recupero dei nuovi alla prima espansione reale (E9.3); premi degli achievement oltre al completamento del set;
«altro» al mercato; cosmetici e forma del titolo; dotazioni dei P futuri; prezzi euro, priorità di spesa dei denti comprati/guadagnati
e politiche di rimborso/storno; calendario di rinnovo e combinazione dei 10 tappi di ripetizione entro i tetti; politica di risparmio.
La definizione di completamento come una copia per identità è l'ipotesi di misura mantenuta, non una nuova soglia decisa in E5.

**Scelte prese:** configurazione separata per preservare i giri storici; riuso del percorso A2 senza ritoccare logica o attesi;
requisiti separati dall'implementazione; punti non decisi lasciati espliciti. Nessuna nuova area di prodotto aperta.
**Giudizio del proprietario:** revisione della fedeltà a E10 e delle consegne. Nessuna nuova domanda economica per chiudere EC-0.
