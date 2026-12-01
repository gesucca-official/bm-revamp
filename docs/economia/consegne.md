# Economia 1.0 — Consegne a CA-0f ed EC-1

Versione **1.0 — 1 dicembre 2026**, EC-0d B. Requisiti del [modello 1.0](modello.md), secondo
[E2–E10](../ec-plan.md#decisioni); nessuna scelta di implementazione o regola già attiva.
La [chiusura](../reports/ec/ec-0d.md) documenta misure e limiti.

## CA-0f — Ricompense e protezione dal farming

Il motore lato server riceve questi requisiti; la regia carriere aggiorna il proprio piano. Restano le altre dipendenze
[CA-0f](../ca-plan.md#confini-e-dipendenze), compresa SB-30: chiudere EC-0 non le dichiara soddisfatte.

- **Prima vittoria del nodo:** una carta a scelta fra 3 offerte distinte della rarità fissata nel nodo (E7.6).
  Una catena di partite del medesimo nodo non moltiplica il premio. Assegnazioni di rarità alle storie da fissare nei contenuti;
  il ciclo C/C/NC/R della misura non è un obbligo per ogni carriera.
- **Ripetizione del nodo già vinto:** 10 tappi, senza nuova carta; nessuna fonte illimitata fuori dai limiti giornalieri
  (D16 della roadmap, bozza confermata da E10.1). La proposta CA-0f deve precisare la combinazione col premio partita entro i massimi
  del modello: EC-0d non ha misurato partite ripetute di carriera.
- **Tappe, una volta per account:** tutorial 1 jolly; PvP 1 busta e 1 jolly; primo finale 1 busta, 500 tappi, 1 jolly e 20 denti;
  100% 2 jolly e 50 denti; superboss 50 denti (E4.2, E7.7, E10.1).
- **Sblocchi:** starter base alla registrazione, avanzati dalla carriera (E7.5). Trovare Sergio o Duccio consegna il mazzo di prova
  completo e consente CA-5; non comporta uno sblocco dalla principale.
- **Achievement:** un accredito per account e obiettivo, persistente al riavvio della storia. Per ogni set completato: 50 denti e
  titolo. La misura mantenuta usa almeno una copia di ogni identità, P inclusi; la definizione operativa per il prodotto va
  precisata in EC-1. Indizi gratuiti. Premi degli altri achievement e
  forma dei cosmetici restano aperti; gli intervalli della vecchia bozza non autorizzano premi nuovi.

Il server deve riconoscere prima vittoria, tappa e achievement **già accreditati per account**: nuovo giro, richieste duplicate o
ripetizione di un incontro non rinnovano il diritto. Le decisioni del client non sono prova di un esito valido.

**Validità per i premi:** almeno 3 turni del giocatore; contro computer livello Normale o superiore. Scala giornaliera per account:
300/200/100 tappi alle prime tre vittorie, 50 dalla quarta alla decima; 25 per ciascuna delle prime 10 sconfitte, poi zero.
La giornaliera dà 300 tappi, una nuova al giorno e fino a 3 accumulate; la settimanale a 7 vittorie dà 1 busta e 10 denti.
Massimo partite più giornaliera 1.500 tappi, 2.100 con tre giornaliere accumulate. Tappe e premi una tantum si distinguono da quel tetto.
Gli incontri non validi non devono aggirare requisiti e tetti delle ricompense.

La proposta CA-0f/EC-1 deve specificare il rinnovo dei periodi e il trattamento dei 10 tappi del nodo ripetuto, rispettando questi
limiti. EC-0d non inventa un calendario o una combinazione dei premi. Primo finale, tappe già riscosse e sblocchi restano separati
per poter riprodurre le ipotesi del modello.

## EC-1 — Che cosa deve rappresentare il registro

Fonti: E2, E5, E7, E9.2, E10 e [roadmap EC-1](../product-roadmap.md#ec--economia).
Il registro deve rappresentare movimenti attribuibili a un account, con quantità, motivo e origine, da cui ricostruire saldi e diritti:

- **Tappi e denti**, accrediti e addebiti; per i denti, provenienza **guadagnata o comprata** distinta anche quando la spesa è una busta.
  La 1.0 non fissa priorità di consumo, prezzi in euro o politiche di rimborso/storno.
- **Copie per identità e set**, dotazioni iniziali, starter sbloccati, mazzi consegnati al primo P, carte scelte dai nodi,
  riscatti e vendite delle sole copie oltre la seconda; personaggi mai vendibili.
- **Progresso del contatore jolly per account**, condiviso fra set: un jolly ogni 10 aperture, comprese gratuite e garantite;
  separatamente **saldo jolly**, accrediti da tappe/contatore e consumo di un jolly per copia scelta di una carta non personaggio.
- **Aperture:** set, tipo ordinaria/personaggio, origine gratuita o acquisto e relativa valuta, carte ricevute, conseguenze sul
  contatore, eventuale jolly e dotazione una tantum del P. La stessa apertura non può accreditare più volte i suoi risultati.
- **Mercato:** identità e copie vendute, valuta scelta, prezzo C/NC/R 20/50/200 tappi o 1/2/10 denti,
  denti già maturati nel periodo per il **tetto settimanale comune di 30**. I tappi restano disponibili oltre il tetto in denti.
- **Pool P per set:** personaggi previsti, posseduti e mancanti per quello slot. Ordinaria: 3 C, 2 NC e R oppure 1/10 P mancante
  del proprio set; garantita dello stesso set solo se resta un P mancante. Nessuna selezione cumulativa fra set.
- **Diritti una tantum e periodici:** prime vittorie, tappe, achievement per set, missioni e arretrati, contatori di vittorie/sconfitte
  valide e periodo di riferimento; distinzione fra premi di partita, ripetizioni e una tantum necessaria ai massimi.

Le valute, il contatore, i jolly e i tetti condivisi non si azzerano comprando o aprendo buste di un altro set.
Il registro deve rendere riconoscibili le operazioni ripetute e la provenienza delle dotazioni; qui non si prescrivono tabelle,
endpoint, transazioni o uno schema di database.

## EC-2 e CA-5 — Confine della consegna

EC-2 riceve prezzi 1.000/100 e 3.000/300, contenuti, probabilità dichiarate, scelta del set, esclusione delle garantite esaurite,
mercato, contatore e saldi dal modello. La 1.0 non autorizza vendita diretta di jolly, frammenti o nuovi articoli «altro».
CA-5 riceve l'accesso a Sergio/Duccio con mazzo di prova completo; i tempi del Base sono accettati (E10.3), la politica che
privilegia il risparmio o il Base nei cataloghi futuri resta non verificata. Recupero dei nuovi da riprendere alla prima espansione reale (E9.3).
