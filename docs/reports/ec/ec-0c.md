# EC-0c — Simulatore dell’economia

Il profilo normale raggiunge E1 nel **100%** delle ripetizioni in D e R, sopra la soglia dell’80%. In tutte le varianti, il 90º percentile del primo costruito E1 è già al giorno 0. Primo giro sui parametri della [bozza 0.1](../../economia/modello.md), prima della taratura EC-0d.

## Stato del blocco

- Diagnosi. Base `d770d5b`, fetch riuscito, nessun commit remoto da integrare. Il proprietario ha autorizzato «Sviluppa nei percorsi EC-0c» sul checkout condiviso.
- Diagnosi. La carriera contiene 20 nodi con partita. Il catalogo e i sette costruiti sono leggibili e le rarità coincidono con la bozza.
- Modifica. Il simulatore legge catalogo, starter, mazzi e carriera. Ogni variante usa la stessa scala di ricompense e scrive misure con lo stesso formato.
- Modifica. I parametri riportano la provenienza di ogni gruppo di valori. I numeri della bozza restano quelli misurati.
- Verifica. Quattordici test verdi e quattro mutazioni in memoria intercettate. Controllo del regolamento, del Set Base e delle copie client verde. Il controllo link riporta gli stessi 22 link rotti di `d770d5b`.
- Verifica. Run eseguito nel turno assegnato dal proprietario, 136,09 s sul budget di 600 s. Tutte le 200 ripetizioni per caso sono state conservate. Gli ingressi coincidono con quelli di `d770d5b`. Il controllo delle uscite conferma 11 traguardi e 61 saldi in ogni caso. Entrate e spese quadrano con i saldi finali.

## Come eseguire

Dalla radice del repository, con Python 3.10 o successivo e la sola libreria standard.

```powershell
python -X utf8 -B -m unittest discover -s tools/economia
python -X utf8 -B tools/economia/run.py
```

La misura predefinita usa il seme 20261130, 200 ripetizioni e 60 giorni per ogni coppia profilo–variante. D prova N da 6 a 12,
ciascuno con jolly unico e jolly per rarità. R prova i contatori della bozza. I calendari delle partite e i semi delle estrazioni
sono condivisi fra le varianti. I campi sotto `modello` e `ipotesi EC-0c` identificano la provenienza dei valori in
[parametri.json](../../../tools/economia/parametri.json).

Il conteggio «uno dei cinque E1» considera i costruiti dei personaggi disponibili dagli starter. «Uno dei sette» include anche
i due costruiti misurati a parte per E6. Ogni raggiungimento comprende il personaggio, la basic, le due legate, la last resort
e le 20 regolari. Mediana e p90 usano il campione intero. Una cella vuota indica un percentile oltre il giorno 60,
anche se una parte delle ripetizioni ha già raggiunto il traguardo.

## Ipotesi aggiunte e politiche del giocatore

| Ipotesi numerica | Valore usato |
|---|---|
| Campione | Seme 20261130, 200 ripetizioni, 60 giorni. |
| Calendario leggero | Salta il giorno 6 e il giorno 7 di ogni settimana. |
| Partite ammesse al premio | Tutte contro il computer a Normale e durano 3 turni del giocatore. |
| Missione giornaliera | Una partita ammessa per ciascuna missione pendente, fino a 3 missioni disponibili contando quella del giorno. |
| Nodi con carta | I 20 nodi con una partita nel pacchetto principale danno una scelta. Se il pacchetto è illeggibile, fallback di 20 nodi. |
| Rarità dei nodi | Ciclo C, C, NC, R in ordine di pacchetto. Le tre offerte sono equiprobabili e distinte. |
| Valore equivalente dei jolly D | Uso i cambi di rivendita in tappi come unità di confronto. Un jolly unico vale come il raro, 200 tappi. I jolly per rarità sono estratti con pesi 3 C, 2 NC e 1 R e valgono in media 60 tappi. Il contatore assegna complessivamente 10/(3N) jolly per busta in media, quindi il valore nominale atteso per busta è 200/N in entrambe le varianti. |
| Frammenti R | 20 per C, 50 per NC, 200 per R eccedente, ripresi dai valori di mercato di D. Conversione automatica a 1.000. |

- Il giorno 0 rappresenta una carriera al 100%, superboss compreso. Si sommano le copie dei cinque starter, si scelgono le carte dei nodi e si accreditano tutte le tappe. Si aprono subito le buste gratuite. Il mercato o i frammenti valorizzano anche le eccedenti all’avvio. Si include una volta l’achievement per l’intero set, raggiunto con almeno una copia per carta e personaggio. Le rivincite di carriera, gli altri achievement e i futuri acquisti di valuta restano fuori dal calendario. I jolly delle tappe sono unici in tutte le varianti.
- Nei pacchetti si estrae uniformemente con rimpiazzo dentro ogni rarità C, NC e R. Nello slot alto il personaggio è scelto uniformemente fra i mancanti. Sergio e Duccio portano i rispettivi mazzi `prova-sergio` e `prova-duccio` già presenti nella [fixture del Set Base](../../../server/src/test/resources/set-base/mazzi-prova.json).
- A ogni scelta si considera il costruito incompleto più vicino tra quelli con personaggio posseduto. Si minimizza il numero di copie mancanti, con parità nell’ordine della [fixture SB-22](../../../server/src/test/resources/set-base/sb-22/costruiti.json). A parità di utilità si preferiscono rarità, quantità mancante e identificativo più alti. Se una scelta del nodo è obbligatoria e nessuna carta serve al più vicino, prende la prima offerta sotto il tetto di copie, oppure la prima offerta. I jolly specifici si provano prima degli unici, dal raro al comune. Si conserva il jolly che non può coprire un buco nel mazzo più vicino.
- Si compra dopo aver accreditato in blocco i premi del giorno e dopo ogni nuova vendita. Si preferisce la busta personaggio quando è già pagabile, poi l’ordinaria. Per ciascuna si privilegiano i denti e si spende una valuta per busta. La politica compra l’ordinaria appena possibile anche quando il giocatore potrebbe accumulare per una busta personaggio. Tutte le aperture alimentano i contatori.
- D vende appena possibile le copie oltre la seconda. In ciascun lotto il mercato prova in denti, dalle rare alle comuni, poi vende in tappi le copie che non entrano nel margine residuo. Al giorno 1 inizia la prima settimana post-carriera. In R le stesse eccedenti producono frammenti. Nessun personaggio viene ceduto.
- Ogni giorno si estraggono esiti indipendenti per le partite secondo la probabilità del profilo. La settimanale si attiva alla settima vittoria ammessa e riparte ogni sette giorni. Il rapporto farming/normale usa il guadagno lordo ricorrente in tappi di partite e giornaliere, per giorno e per partita. Il confronto senza tetti prolunga il premio marginale dopo la decima vittoria o sconfitta e conserva la scala decrescente.
- Un jolly è sprecato se riscattato per una copia che il costruito più vicino possiede già in quantità sufficiente. Il saldo dei jolly residui espone separatamente la mancata spendibilità. La rivendita media misura, per valuta, il valore potenziale delle sole eccedenti estratte. Il massimo teorico è calcolato sulle carte nello slot della busta, al cambio di una sola valuta per volta e prima del tetto settimanale.


## Risultati del primo giro

15 varianti, 4 profili e 200 ripetizioni per caso, per 12.000 percorsi. In tutte le 60 combinazioni la quota E1 al giorno 7 è
200/200, con mediana e p90 al giorno 0. Nel profilo normale Piera da sola arriva entro 7 giorni nel 99% delle ripetizioni con
D unico N=8 o R, e nel 100% con D per rarità N=8. Anche Beppe supera il 93% in tutti e tre i casi.

Profilo normale. Ogni cella indica **quota entro 7 giorni · mediana · p90**. I tempi sono giorni dalla fine della carriera.

| Traguardo | D unico N=8 | D per rarità N=8 | R base |
|---|---:|---:|---:|
| Uno dei cinque E1 | 100% · 0 · 0 | 100% · 0 · 0 | 100% · 0 · 0 |
| Uno dei sette | 100% · 0 · 0 | 100% · 0 · 0 | 100% · 0 · 0 |
| Spazienzio | 20% · 10 · 18 | 34% · 9 · 17 | 39,5% · 8 · 14 |
| Mara | 15,5% · 13 · 20 | 31% · 11 · 19 | 45,5% · 8 · 15 |
| Celestina | 8,5% · 19 · 24 | 11,5% · 16 · 25 | 14,5% · 11 · 17 |
| Piera | 99% · 0 · 0 | 100% · 0 · 0 | 99% · 0 · 0 |
| Beppe | 93,5% · 0 · 4 | 96,5% · 0 · 4 | 97% · 0 · 1 |
| Costruito Sergio | 45,5% · 8 · 19 | 51,5% · 7 · 17 | 48% · 8 · 24 |
| Costruito Duccio | 4% · 19 · 25 | 9,5% · 16 · 24 | 6,5% · 15 · 27 |
| Sergio trovato | 50% · 7 · 18 | 52,5% · 6 · 17 | 54% · 6 · 23 |
| Duccio trovato | 50% · 7 · 20 | 52% · 6 · 20 | 55,5% · 6 · 23 |

- **Flussi e saldi.** Il normale apre in media 103,83 buste ordinarie in D unico N=8 e 75,21 in R. Al giorno 60 restano in
  media 681 tappi e 50 denti in D, 489 tappi e 42 denti in R. Le eccedenti generate entro il giorno 60 sono in media 585,88
  in D unico N=8 e 419,97 in R, includendo starter e mazzi di prova.
- **Jolly.** Zero sprechi in tutte le combinazioni, per la politica di riscatto. Al giorno 60 il normale ha in media 8,35
  jolly residui in D unico N=8, 36,53 in D per rarità N=8 e 45,84 in R. I residui includono i jolly arrivati dopo il
  completamento delle liste e quelli di rarità inutilizzabile sul costruito più vicino.
- **Rivendita.** Il massimo della busta ordinaria è 360 tappi su 1.000 (36%) e 17 denti su 100 (17%). Per la busta personaggio è
  160 tappi su 3.000 (5,33%) e 7 denti su 300 (2,33%). Il valore potenziale medio delle eccedenti estratte per busta in D
  unico N=8, profilo normale, è 296,39 tappi o 14,01 denti. I massimi sono strettamente sotto il 40% e tutti gli importi
  verificati rispettano il §8.
- **Farming.** Partite e giornaliere rendono in media 1.036,57 tappi al giorno al normale e 1.499,79 al farming. Il rapporto
  farming/normale scende da 3,18 a 1,45 per giorno con i tetti, e da 0,425 a 0,193 per partita.

Dati del giro: [tempi e quote](ec-0c/esiti.csv), [saldi giornalieri](ec-0c/saldi.csv), [flussi, jolly ed eccedenti](ec-0c/flussi.csv),
[rapporti farming](ec-0c/farming.csv), [vincoli e configurazione del giro](ec-0c/vincoli.json).

## Da discutere in EC-0d

1. **Dotazione della carriera.** Il risultato al giorno 0 indirizza il prossimo confronto verso starter, nodi, jolly di tappa e
   ramo completato. Quale punto di partenza vuole usare il proprietario per la taratura, primo finale o carriera al 100%?
2. **Personaggi e costruiti.** Le buste garantite sono quasi assenti sotto la politica di acquisto immediato. Si può isolare
   l’effetto di risparmiare per la busta personaggio e valutare separatamente il tempo per trovare Duccio e quello per completarne
   la lista. Quale tempo di accesso vogliamo ottenere per il personaggio e per il suo costruito?
3. **Contatori e doppioni.** N tra 6 e 12 ha lo stesso esito E1 in questo campione. Quota e tempi degli altri mazzi, jolly
   residui e valore delle eccedenti permettono di confrontare N, cambio dei frammenti e tetto del mercato. La priorità al
   mazzo più vicino influisce sul valore d’uso dei jolly della stessa rarità. Quale metrica deve guidare questo confronto?

Le verifiche riguardano il simulatore e la coerenza delle fonti. L’accredito effettivo e i tetti lato server restano da verificare in
CA-0f e in EC-1.
