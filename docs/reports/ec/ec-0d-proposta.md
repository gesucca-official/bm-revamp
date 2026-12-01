# EC-0d — Proposta di taratura

**E8 raggiunto con gli stessi parametri sul Set Base e sui due cataloghi sintetici, sia per i nuovi sia per chi rientra.** La quota minima entro 14 giorni è 231 su 240 (96,25%), nel secondo set per chi rientra. Qui rallenta l'accesso ai P da busta.

Propongo **D con un jolly unico ogni tre aperture**, comprese buste gratuite e personaggio. Il jolly vale per ogni carta regolare e ogni set. Buste selezionabili per set, valute e contatore condivisi. La busta ha 3 C, 2 NC e uno slot alto R o, una volta su dieci, un P mancante. La busta personaggio garantisce un P finché ne resta qualcuno.

Mantengo busta ordinaria a **1.000 tappi o 100 denti**, busta personaggio a **3.000 o 300**, giornaliera da **300 tappi**, settimanale a sette vittorie con **1 busta e 10 denti**, e premi partita della bozza. Il mercato compra dalla terza copia in poi, esclusi i P. Per C/NC/R paga **20/50/200 tappi** o **1/2/10 denti**, con tetto di **30 denti a settimana**. Il pieno valore di rivendita dei sei slot resta al **36% in tappi e al 17% in denti**, e per la busta personaggio è al 5,33% e 2,33%. [Modello 0.1](../../economia/modello.md) · [Vincoli del giro](ec-0d/giro.json)

## Stato del blocco

- Diagnosi. Base `d377c29`, checkout condiviso autorizzato nei soli percorsi EC-0d. Fetch riuscito, nessun commit remoto da integrare.
- Diagnosi. Ingressi invariati rispetto alla base. Regole verdi e 22 link rotti al controllo iniziale.
- Modifica. Primo finale, mazzo scelto e cataloghi sintetici riproducibili.
- Modifica. Budget di 1.200 s fissato prima dei giri, incluso il controllo EC-0c.

## Punto di partenza e mazzo scelto

Il giorno 0 del profilo nuovo è il primo finale «Il Serraglio è di tutti», sul percorso Mara → Piera → torneo. Spazienzio e Mara sono disponibili alla registrazione. Il nodo `i4` sblocca Celestina e PvP, `ii2a` sblocca Piera e `ii3` sblocca Beppe grazie al segno «frase». Il giro conta le vittorie di `i1 i2a i3a i4 ii1 ii2a ii3 iii1 iii2a iii3a iii4 iii5`, una ricompensa per nodo anche per la catena finale. `f2` porta al finale in `f1`. Assumo il tutorial concluso con `i1`. Il ciclo C/C/NC/R di EC-0c dà 6 scelte C, 3 NC e 3 R fra tre offerte distinte del Base. Tutorial, PvP e primo finale danno in tutto 3 jolly, 2 buste, 500 tappi e 20 denti. Esclusi 100%, superboss e premi partita della carriera. [Pacchetto principale](../../../tools/carriere/pacchetti/principale.json) · [Modello 0.1](../../economia/modello.md)

Ognuna delle cinque liste conta in una simulazione propria. Le scelte dei nodi favoriscono quella lista e si tengono i jolly finché possono completarla. Quando ci sono buste per set si apre quella con più pescate utili attese, a parità quella nuova. Buste settimanali e di tappa seguono la stessa scelta. Il giocatore compra appena può e dà precedenza alla busta personaggio quando può già pagarla. Le vendite usano i denti in ordine R/NC/C fino al tetto e poi i tappi. Dopo il completamento si continua a misurare l'accesso ai personaggi.

## Prova sui set futuri

L'espansione aggiunge 60 carte generiche, 22 C, 28 NC e 10 R, rispettando per arrotondamento le proporzioni regolari del Set Base. Mantiene i personaggi esistenti per isolare l'effetto delle carte aggiunte. Il secondo set aggiunge 124 identità distinte con le stesse rarità del Base (42 C, 56 NC, 19 R, 7 P). I sette nuovi P, con dotazioni modellate su quelle del Base, servono a misurare la coda di accesso quando cresce il numero di personaggi da trovare. Restano i cinque protagonisti E8 con starter del Base.

Per entrambi i cataloghi ogni lista conserva legate, base, ultima risorsa, rarità e molteplicità SB-21z. Ogni regolare assente da tutti e cinque gli starter è sostituita con una carta generica nuova di pari rarità, estratta a seme fisso senza riuso per identità nella stessa lista. Ricetta fissata prima della taratura e applicata anche a Sergio e Duccio. Il nuovo parte dal primo finale della carriera Base, mentre chi rientra ha un playset Base (due copie per carta, una per P), saldi e contatore a zero, e ha già riscosso il premio collezione Base.

## Taratura

Ho provato prima le regole, con prezzi e ricompense della bozza. A 80 ripetizioni per lista e coorte, il minimo fra le 25 combinazioni E8 è 37,5% con D unico N=8, 63,75% con N=5, 82,5% con N=4, 96,25% con N=3 e 100% con N=2. Il criterio di scelta era il contatore meno generoso sopra l'85% in taratura, per lasciare cinque punti di margine rispetto a E8. R arriva al 52,5% e D per rarità N=3 all'86,25%, a pari valore nominale atteso per apertura. Lo slot P 1/5 dà un minimo del 97,5%, il mercato con tetto di 15 denti del 96,25% e la busta cumulativa del 91,25%, tutti provati con N=3. La busta cumulativa riduce il margine per i set futuri.

A regole fissate, ho provato la busta da 950 tappi, la giornaliera da 450 o 600 tappi e la busta P da 2.500 tappi o 250 denti. Con N=4 i minimi sono rispettivamente 83,75%, 86,25%, 97,5% e 82,5%. Con N=3 la dotazione della bozza basta, quindi propongo di conservarla. Il verdetto E8 usa 240 ripetizioni nuove per lista, profilo e coorte, con seme distinto e osservazione fino al giorno 42. [Taratura per lista](ec-0d/taratura.csv) · [Parametri e ingressi](ec-0d/giro.json)

## Esiti della conferma

Profilo normale. Ogni cella indica **quota entro 14 giorni · mediana · p90**. La soglia dell'80% vale per ogni riga E8. Sergio e Duccio sono misurati a parte per E6. Le percentuali in tabella sono arrotondate a un decimale. [Tutti i profili](ec-0d/esiti.csv)

| Costruito scelto | Base | Espansione, nuovo | Espansione, rientro | Secondo set, nuovo | Secondo set, rientro |
|---|---:|---:|---:|---:|---:|
| Spazienzio | 100% · 3 · 6 | 100% · 6 · 8 | 99,2% · 8 · 11 | 100% · 6 · 10 | 96,2% · 10 · 13 |
| Mara | 100% · 2 · 4 | 100% · 3 · 6 | 100% · 8 · 10 | 100% · 4 · 7 | 97,9% · 10 · 13 |
| Celestina | 100% · 3 · 5 | 100% · 3 · 6 | 100% · 8 · 10 | 100% · 6 · 9 | 99,2% · 10 · 12 |
| Piera | 100% · 0 · 1 | 100% · 0 · 1 | 100% · 5 · 8 | 100% · 1 · 1 | 100% · 5 · 8 |
| Beppe | 100% · 0 · 1 | 100% · 1 · 3 | 100% · 5 · 7 | 100% · 1 · 3 | 100% · 5 · 8 |
| Sergio (E6) | 81,2% · 8 · 21 | 73,8% · 9 · 22 | 100% · 5 · 8 | 21,2% · 34 · >42 | 100% · 5 · 8 |
| Duccio (E6) | 79,2% · 7 · 20 | 77,1% · 9 · 20 | 100% · 8 · 10 | 25,4% · 31 · >42 | 99,2% · 9 · 13 |

**Accesso ai personaggi.** I cinque starter sono già disponibili al giorno 0. Scegliendo uno dei cinque mazzi, l'accesso a Sergio ha mediana/p90 di 8/21 giorni nel Base e 9/22 con l'espansione. Per Duccio sono 7/19–20 e 9/21. Chi rientra li possiede già. Nel secondo set, per il nuovo, Sergio e Duccio hanno mediane di 31 e 31–32 giorni. Per i sette P sintetici le mediane vanno da 28 a 33 giorni per il nuovo e da 26 a 30 per chi rientra. Tutti questi p90 del secondo set superano l'orizzonte di 42 giorni, con lo slot P condiviso e senza risparmio intenzionale per la busta garantita. [Tempi per personaggio e mazzo scelto](ec-0d/esiti.csv)

**Farming.** Partite e giornaliere rendono in media 1.036 tappi/giorno al normale e 1.500 al farming. Il rapporto farming/normale è 1,45 per giorno e 0,193 per partita con i tetti. Senza tetti, prolungando lo stesso premio marginale, è 3,18 per giorno e 0,425 per partita. Si usa la stessa scala di premi in tutti i cataloghi. [Farming](ec-0d/farming.csv)

## Cosa regge con più set

Contatore, prezzi, premi e mercato restano uguali nei tre cataloghi misurati. Per ogni uscita serve definire il suo pool, perché permette al giocatore di concentrare le aperture, e la via di accesso a eventuali nuovi P. Un unico slot P con sorteggio fra tutti quelli mancanti allunga la coda quando il catalogo cresce. E8 misura i cinque costruiti con starter già disponibili. Queste prove usano liste miste e un solo percorso di carriera, quindi lasciano aperti i tempi per un mazzo tutto nuovo, altri finali o ulteriori uscite.

Per consentire ai nuovi di recuperare quando aumenta il catalogo, si possono provare una dotazione una tantum a fine introduzione o un mazzo iniziale a scelta. Si possono lasciare contatore e jolly spendibili in tutti i set, evitando valute e punti vincolati al set come quelli di Pokémon TCG Pocket. Per i P, le alternative da misurare sono la selezione del set nella busta garantita o una politica che risparmia per comprarla. [Confronto EC-0a](ec-0a.md#confronto-sugli-stessi-criteri)

## Decisioni per il proprietario

1. Confermi D con un jolly unico ogni tre buste e gli importi della bozza, oppure preferisci confermare N=4 con giornaliera da 450 o 600 tappi?
2. Quale tempo di accesso vogliamo per Sergio, Duccio e i futuri P? La risposta decide se provare una busta personaggio per set o una via di acquisto mirata.
3. Il recupero dei nuovi giocatori può aspettare una prova su liste interamente nuove e sul catalogo reale di una futura uscita, oppure va incluso già nel modello 1.0?

## Verifiche

- **Test economia.** 20 verdi. Sei mutazioni intercettate su tappe, sostituzioni, premio per collezione, riscatto jolly, separazione delle buste e limite di rivendita.
- **Giro completo EC-0c.** Entrambe le famiglie e tutti i profili, 200 ripetizioni e 60 giorni. Le cinque uscite riprodotte fuori dalla cartella EC-0c coincidono byte per byte con la base. [Uscite EC-0c](ec-0c.md#risultati-del-primo-giro)
- **Giro EC-0d.** 80 ripetizioni di taratura, 240 di conferma. 113,88 s oltre ai 146,30 s di controllo EC-0c, circa 260 s sul budget di 1.200 s. Ripetizioni confermate come previste. Importi conformi al §8. [Evidenza](ec-0d/giro.json)
- **Diff.** `git diff --check` verde.
- **Link.** `check-links.py` elenca gli stessi 22 collegamenti rotti della base, nessun nuovo.
- **Regole.** `check-rules.py` verde sul Regolamento 2.4 e Set Base 1.0.5.

Per riprodurre EC-0d dalla radice, `python -X utf8 -B tools/economia/run_ec0d.py`.
