# Documentazione — indice e stato corrente

Questa pagina è la **fonte principale dello stato del progetto** e classifica
i documenti. Le altre pagine rimandano qui invece di ripetere lo stato.
Il [regolamento](game-rules.md), con i documenti di set ([Set Base](sets/base.md)), resta la fonte normativa del gioco e prevale
su codice, test, catalogo e documentazione storica ([istruzioni](../AGENTS.md)).

## Filoni attivi

Una riga corta per filone: chi apre una regia parte da qui e dalla «Ripartenza» in testa al piano
([metodo](orchestrazione-lavoro.md#avvio-di-un-filone)). Ogni filone aggiorna solo la propria riga.

| Filone | Piano e stato | Macchina | Prossimo passo |
|---|---|---|---|
| Set Base | [piano](set-base-plan.md) | portatile | Regolamento 2.5, Set Base 1.0.6 (CA-0f F3, nessuna carta cambiata); computer Facile, Normale, Difficile o Maestro nella partita viva (SB-30a, D211; SB-30b, D237); SB-32 chiuso (D230): tutto il set illustrato e omogeneo nel client; SB-30b chiuso (D237): quattro livelli, scala accettata (B6, D231), Maestro che pensa fino a 2 s; **Set Base chiuso** il 2 dicembre 2026 (D238, [rapporto di SB-33](reports/set-base/sb-33-report.md)); strumenti (SB-33s) e memoria del client (SB-33m) accettati in D240; confermati sul portatile; rifiniture del client (SB-33r) accettate in D241; resta la prova su un telefono prima delle partite con gli amici |
| Client web | [roadmap](client-roadmap.md); [piano C5](client-c5-plan.md), chiusa | l'altra | C5 chiusa il 30 novembre 2026 (D4): tappe C0–C5 chiuse; il seguito è la [roadmap del prodotto](product-roadmap.md), subito ST-1 e DE-1 |
| Carriere | [piano CA-0](ca-plan.md); contenuti nella [tabella dei lavori anticipati](product-roadmap.md#lavori-anticipati) | portatile | CA-0b–CA-0d chiusi (21 novembre 2026); CA-0e chiuso il 26 novembre 2026 (regolamento 2.3, [catalogo dei modificatori](carriere/modificatori.md), formato 0.2); CA-0g, il client: G0–G5 accettate (2–3 dicembre 2026), G6 accettata il 4 dicembre 2026 ([rapporto](reports/ca/ca-0g-g6.md)), G7 accettata il 4 dicembre 2026 (DC37, [rapporto](reports/ca/ca-0g-g7.md)): **CA-0g chiusa**, con il tocco della bacheca ancora lento in Safari, rimandato all'app per iOS; CA-0f, il motore lato server: proposta decisa il 1 dicembre 2026 (DC12), F0, F1 e F2 accettate (DC14, DC16, DC19), F3 accettata il 4 dicembre 2026 (DC26, [rapporto](reports/ca/ca-0f-f3.md)); F5 accettata il 4 dicembre 2026 (DC30, [rapporto](reports/ca/ca-0f-f5.md)); F4 accettata lo stesso giorno (DC34, [rapporto](reports/ca/ca-0f-f4.md)), prossima F6 |
| Economia | [piano EC-0](ec-plan.md) | portatile | EC-0 chiuso il 1 dicembre 2026: [modello 1.0](economia/modello.md), [rapporto](reports/ec/ec-0d.md) e [consegne](economia/consegne.md) (E10); EC-1 (collezione e registro): piano approvato il 2 dicembre 2026 (E11), proposta tecnica [EC-1p](reports/ec/ec-1.md) decisa (E12), EC-1a (registro, collezione, dotazioni, V008) accettato il 4 dicembre 2026 (E14, [rapporto](reports/ec/ec-1a.md)); prossimo EC-1b, poi EC-1c ed EC-2 |
| Deploy | [piano DE-1](de-plan.md) | portatile | Piano e [proposta tecnica](reports/de/de-1.md) approvati il 2 dicembre 2026 (DP3); DE-1a (Spring Boot 2.7.18) accettata (DP5); DE-1b accettata (DP6); DE-1c e DE-1d accettate (DP7); prossima DE-1e, in attesa del proprietario |

## Stato corrente

Aggiornato al **18 novembre 2026**.

| Ambito | Stato | Fonte |
|---|---|---|
| Regolamento | Versione **2.5** (3 dicembre 2026, CA-0f F3, DC12): le partite di carriera, alleato con lo starter o un mazzo salvato conforme a R02, computer col proprio starter, Normale fisso (R01, R03), col [Set Base 1.0.6](sets/base.md); nessuna partita quick, open o PvP cambia ([rapporto](reports/ca/ca-0f-f3.md)). Prima, la 2.4 (1 dicembre 2026, SB-30b V1, D232): Difficile e Maestro fra i livelli del computer (R01, R03), nella partita viva e nel client da SB-30b V2–V3 (D234, D235; SB-30b chiuso, D237). Dalla 2.3 (26 novembre 2026, CA-0e): i modificatori di incontro delle partite di carriera (R08a, cinque primitive), coi modificatori concreti nel [catalogo](carriere/modificatori.md), col [Set Base 1.0.5](sets/base.md); nessuna partita cambia finché non esistono le partite di carriera, con CA-0f ([DC5](ca-plan.md#decisioni), [rapporto](reports/ca/ca-0e.md)). Prima, la 2.2 (26 novembre 2026, SB-30a): il computer gioca a livello Facile o Normale (R01, R03; la partita viva li applica da B2), col [Set Base 1.0.2](sets/base.md) ([D203](set-base-decisioni.md#decisioni-del-proprietario), [rapporto](reports/set-base/sb-30a-report.md)). Prima, la 2.1 (24 novembre 2026, SB-29): nella quick si sceglie la categoria dello starter (R01), col Set Base 1.0.1 ([D195](set-base-decisioni.md#decisioni-del-proprietario), [rapporto](reports/set-base/sb-29-report.md)). Prima, la 2.0 (23 novembre 2026, SB-28): porta nel sistema le regole del playground con cui il Set Base è stato bilanciato (pavimento a zero, ricerca al posto della pesca in R02a, parole chiave definite una volta in R07b) e vale col [Set Base 1.0](sets/base.md) ([D183](set-base-decisioni.md#decisioni-del-proprietario), [rapporto](reports/set-base/sb-28-report.md)). Prima, la 1.14 (22 novembre 2026): rispetto alla base I22 (1.6) aggiunge R07a, ruolo descrittivo e guadagni a sé di ogni carta nel catalogo (O14, 1.7), vieta «/» nell'identificativo dei mazzi personalizzati (R02, 1.8), aggiunge a R07a il danno nominale di ogni carta (A1 del piano C3, 1.9) e il suo importo (A3, 1.10) e stabilisce che ogni personaggio ha tutte e cinque le risorse, a 0 quelle che la scheda non indica (R01, 1.11: corregge il crash di BadTrip, LethalHeroinDose e PervertedMetabolism giocate da Spazienzio; [rapporto](reports/rules-1.11-report.md)); con la **1.12** (7 novembre 2026, SB-1) R02 impone le regole dei mazzi (20 carte, 2 copie, basic e due bound proprie, last resort) e R03 non ha più giocatori vivi senza mosse ([rapporto](reports/set-base/sb-1-report.md)); con la **1.13** (8 novembre 2026, SB-2) le carte passano al documento del set [Set Base 0.1](sets/base.md), con versione propria, e R04 e R05 non citano più carte ([rapporto](reports/set-base/sb-2-report.md)); con la **1.14** (22 novembre 2026, SB-24) R07 ammette la rarità PROTAGONIST (P), solo descrittiva ([rapporto](reports/set-base/sb-24-report.md)); nessun effetto di carta cambiato | [game-rules.md](game-rules.md#r07a--ruoli-descrittivi-delle-carte-17), [sets/base.md](sets/base.md) |
| Versione base | Candidato `I22-3e71300e057687ba` **approvato** dal proprietario il 26 ottobre 2026; roadmap della base conclusa e archiviata | [report I22](reports/i22-report.md#approvazione), [roadmap archiviata](history/roadmap-base-i22.md) |
| Client giocabili | `client-debug/` Angular, completo; `client-web/` animato (PixiJS/TypeScript, React/HTML, Vite) collegato al server, con la parità del debug; CLI per gli scenari automatici | [client-web](../client-web/README.md), [client-debug](../client-debug/README.md), [CLI](cli.md) |
| C0 | **Chiusa** il 27 ottobre 2026, con deroga sulla risposta al tocco (116 ms contro 100) e landscape obbligatorio; scena sintetica congelata in `client-c0/revision/` | [esiti C0-R5](reports/client-c0-r5-procedure.md#esiti) |
| C1 | **Chiusa** il 27 ottobre 2026: login → quick 1vCom → partita → esito → nuova partita sul server reale; iPhone e prova umana A superati | [rapporto C1](reports/client-c1-report.md) |
| C2 | **Chiusa** dal proprietario il 29 ottobre 2026. C2a (leggibilità di base) e O9 (40 illustrazioni provvisorie: 39 carte e il token) chiuse il 27 ottobre dopo una prova del proprietario su iPhone e desktop; C2b-1…C2b-7 fatti, checklist P01–P44 con evidenze o limiti; prova umana B del 29 ottobre senza blocchi | [rapporto C2](reports/client-c2-report.md), [piano C2b (storico)](history/client-c2b-plan.md) |
| C3 | **Chiusa** dal proprietario il 3 novembre 2026, dopo la prova su desktop e iPhone (la prova umana del ritmo resta nella sessione finale C5). Blocchi C3-1…C3-7 più C3-L e C3-4s, con le attività A1 e A3 (tipo e importo del danno nel catalogo, regolamento 1.9 e 1.10) e le decisioni D1–D14. Il round si legge dal tavolo: frecce verso i bersagli ammessi, una carta per volta con tocco che passa alla successiva, costo, primi piani di chi gioca e del bersaglio, impatti per tipo di danno (stella con onda d'urto per il colpo, coltello per il taglio, goccia per il veleno), bersaglio che vibra e si scurisce, volto della carta con tipo e importo del danno, riepilogo per posto e «Ultimo turno». Sequenze fino a 19,7 s (tetto di 20 s), clock tra umani almeno 11 s a fine sequenza: nessun segnale per A2, il clock resta 30 s | [rapporto C3](reports/client-c3-report.md), [piano C3](client-c3-plan.md), [scheda di prova](reports/client-c3/c3-7/prova-scheda.md) |
| C4 | **Chiusa** dal proprietario l'11 novembre 2026 («Approvo, chiudi C4»). Rifinitura di grafica, audio, layout e prestazioni: blocchi C4-1…C4-12 (C4-6* saltato); matrice completa di fine C4 24/25 sull'ultimo codice, con il solo rosso R5 dello script di `VerifyAim` (correzione a parte, prima di C5). Rimandati a quando il client sarà servito fuori dal locale: compressione e caricamento mirato (C4-8b) e dichiarazione dell'IA; O31 (risorse sui sottobicchieri) dopo C5. Prossimo: C5 (playtest finali). O20 chiusa il 10 novembre 2026 ([rapporto](reports/o20-report.md)) | [piano C4](client-c4-plan.md), [rapporto](reports/client-c4-report.md), [roadmap client](client-roadmap.md#c4-rifinire-grafica-e-uso-su-schermi-diversi) |
| C5 | **Chiusa** dal proprietario il 30 novembre 2026 («Sì, chiudi C5»), ridotta per D1 del piano: senza la prova umana C, che passa alle partite con gli amici dopo DE-1 insieme a O19. C5-1: matrice completa sul codice corrente (21/25, ogni rosso attribuito) e guida di avvio provata da clone pulito; C5-2: strumenti corretti per R21, R22, R24. Limiti di 750×292: R1, R4, R23, R25 e `statusLimit` di `Verify` | [piano C5](client-c5-plan.md), [C5-1](reports/client-c5/c5-1.md), [C5-2](reports/client-c5/c5-2.md) |
| Set Base (chiuso) | **Primo set di carte, progettato e bilanciato coi bot nei soli sorgenti di test** ([piano](set-base-plan.md), che è lo stato). Fondamenta, strumenti, progetto e i cinque starter (SB-1–SB-15) chiusi e approvati; revisione delle regole, coppie caricamento-colpo e correzione 1.5, prova sulla dimensione del mazzo (SB-16b–SB-16h) fatte fra il 12 e il 14 novembre 2026. In vigore: **bozza di riferimento 1.6b** (D101, sulle Fasi B e B2 di SB-16i), **formato 20/2** (D94), regole `d50` solo nel playground fino a SB-28; dalla Fase B di SB-28 (23 novembre 2026) la partita viva gioca regolamento 2.0 e Set Base 1.0; criteri completi non raggiunti, da D95 soglia minima per gli starter. Prova umana breve della 1.6b superata il 16 novembre 2026, SB-16i chiuso (D104); SB-17–SB-19 chiusi il 17 e il 18 novembre 2026 (set a 123 carte, D135). Tutti i blocchi di lavoro chiusi (ultimi SB-30b, D237, e SB-32, D230); **Set Base chiuso** il 2 dicembre 2026 con SB-33 ([rapporto](reports/set-base/sb-33-report.md), D238). **Prossimo e blocchi in corso: nella «Ripartenza» del [piano](set-base-plan.md).** Consegne al client: [allineamento fra le macchine](orchestrazione-lavoro.md#allineamento-fra-le-macchine) | [piano](set-base-plan.md), [registro delle decisioni](set-base-decisioni.md), [regole del playground](design/set-base/regole-playground.md), [bozza di riferimento](design/set-base/bozza-di-riferimento.md), [Set Base 0.1](sets/base.md), [schede dei personaggi](design/set-base/schede-personaggi.md), [griglia](design/set-base/griglia.md), [listino](design/set-base/listino.md), [rapporti](#rapporti-decisioni-ed-evidenze-storiche) |
| Pubblicazione | Sorgenti preparati per GitHub; nessun deploy o hosting (previsto dopo C5: filone DE della roadmap del prodotto) | [pubblicazione](publishing.md) |
| Dopo C5 e Set Base | **Roadmap**, scritta il 10 novembre 2026 dalle idee del proprietario; parte dopo C5 (D1) e non tocca i piani in corso. **Lavori anticipati sulle carriere (D22), stato nella [tabella](product-roadmap.md#lavori-anticipati):** tutorial con dialoghi e materiale visivo approvati, identikit dei sette personaggi del Set Base, bar «Il Serraglio»; prototipo CA-0a chiuso il 12 novembre 2026 e tenuto nel repository; campagna principale con dialoghi completi e illustrazioni approvate (21 novembre 2026), provata nel prototipo; CA-0 avviato ([piano](ca-plan.md)). Filoni: strumenti di verifica, deploy per amici su invito a costo zero, app e desktop, tavolo in verticale, economia a due valute con jolly, carriera single player, PvP e classifica del solo duello, apertura al pubblico. Decisioni D1–D22 (D13–D22: storia della carriera, giocatore muto che gioca il personaggio che prende le sue parti, visual novel, rami da rigiocare, quattro carriere, achievement, buste che garantiscono un personaggio, battute neutre sul giocatore, lavori anticipati sulle carriere), domande aperte nella pagina | [roadmap del prodotto](product-roadmap.md) |

Gli effetti delle carte non sono cambiati dal lavoro C0–C3; il regolamento è alla
1.14: la 1.7 aggiunge ruolo e guadagni, la 1.9 il danno nominale (A1 del piano C3) e la 1.10 il suo importo (A3),
tutti campi descrittivi del catalogo esposti dal server e copiati nelle regole del
debug; la 1.8 vieta «/» nell'identificativo dei mazzi personalizzati (R02); la 1.11 fa partire da 0 le risorse
che la scheda di un personaggio non indica (R01), così le viste mostrano le cinque risorse dal primo turno; la 1.12 porta le regole dei mazzi
(R02: 20 carte regolari, al massimo 2 copie, basic e due bound del personaggio, last resort) e la 1.13 sposta le carte nel documento del
set (Set Base 0.1), lasciando nel regolamento le sole regole generali; la 1.14 ammette la rarità PROTAGONIST (P), solo descrittiva; la 2.0 porta nel sistema le regole del playground e vale col Set Base 1.0 (SB-28); la 2.1 fa scegliere la categoria dello starter nella quick, col Set Base 1.0.1 (SB-29); la 2.2 definisce i livelli del computer, col Set Base 1.0.2 (SB-30a). I conteggi dei test sono nei rapporti
della relativa consegna. Le numerazioni I01–I26 e F01–F39 appartengono alla
base e non vengono riaperte dalle tappe C0–C5.

## Istruzioni operative

Documenti da seguire per lavorare sul progetto nello stato attuale.

| Documento | Contenuto |
|---|---|
| [README del monorepo](../README.md) | Struttura, avvio rapido, conservazione delle cronologie |
| [AGENTS.md](../AGENTS.md), [CONTRIBUTING.md](../CONTRIBUTING.md) | Regole di modifica e **comandi di verifica** (fonte unica dei comandi; quali eseguire lo dice la tabella delle aree) |
| [Orchestrazione del lavoro](orchestrazione-lavoro.md) | Metodo, non stato, per ogni filone e macchina: ruoli, le quattro righe del prompt, STOP, contratto dell'esecutore, decisioni e deviazioni, revisione, parallelo, avvio di un filone, allineamento fra le macchine |
| [Aree protette e verifiche](aree-protette.md) | Fonte unica per **scegliere** le verifiche: per ogni area, quali modifiche fanno scattare quale verifica e con quale esito si prosegue |
| [Verifiche del client](verifiche-client.md) | Insidie degli strumenti di `client-web` e punti di revisione propri del client; si legge solo quando servono |
| [Guida locale](setup.md) | Installazione, avvio, dati locali, verifiche e candidato I22 |
| [CLI](cli.md) | Client testuale per scenari applicativi |
| [Regolamento 2.5](game-rules.md) e [Set Base 1.0.6](sets/base.md) (lo 0.1 è [archiviato](history/set-base-0.1.md)) | Fonte normativa: sistema e carte del set; le copie client, l'allegato e il catalogo sono controllati da `scripts/check-rules.py` |
| [Decisioni del proprietario](open-questions.md) | Decisioni Q/R recepite; le note datate sono storiche |
| [Archivio partite](match-archive.md) | Contratto corrente di journal, export e chiusura al riavvio |
| [Pubblicazione](publishing.md) | Identità Git, contenuti esclusi, verifiche GitHub |
| [Scena C0](../client-c0/revision/README.md) | Avvio e verifiche della scena Pixi/React del tavolo del bar |
| [Server](../server/README.md), [client-debug](../client-debug/README.md), [stampa carte](../tools/print-cards/README.md) | Note dei singoli componenti |

## Roadmap e attività future

| Documento | Contenuto |
|---|---|
| [Indice delle roadmap](roadmap.md) | Roadmap attiva e archiviata |
| [Roadmap del prodotto](product-roadmap.md) | Dopo C5 e il Set Base: filoni ST, DE, AP, VE, EC, CA, PV, PU in ordine di dipendenza, punti critici, decisioni D1–D22 e domande aperte |
| [Roadmap del client web animato](client-roadmap.md) | Tappe C0–C5 (C0–C4 chiuse), criteri di C4–C5, osservazioni O1–O32, decisioni aperte; [revisioni](history/client-roadmap-revisions.md) |
| [Rapporto C3](reports/client-c3-report.md) | C3-1: modello della risoluzione, viste reali registrate, K1–K6 misurati; C3-2: sequenza affidabile e riepilogo statico; revisione di C3-2 (una carta per volta, D12); C3-3: frecce verso i bersagli ammessi; C3-4 e revisione D13; C3-L: scala e spazio del tavolo; C3-4s: rifinitura delle animazioni e difetto delle (i); C3-6: riepilogo e «Ultimo turno» leggibili; C3-5: volto della carta ed effetti per tipo di danno; C3-7: consolidamento; evidenze [C3-1](reports/client-c3/c3-1/), [C3-2](reports/client-c3/c3-2/), [revisione](reports/client-c3/c3-2r/), [C3-3](reports/client-c3/c3-3/), [C3-4](reports/client-c3/c3-4/), [C3-4r](reports/client-c3/c3-4r/), [C3-L](reports/client-c3/c3-l/), [C3-4s](reports/client-c3/c3-4s/), [C3-6](reports/client-c3/c3-6/), [C3-5](reports/client-c3/c3-5/), [C3-7](reports/client-c3/c3-7/) |
| [Piano C3](client-c3-plan.md) | Risoluzione osservabile (C3 chiusa): dati del server verificati, difetti K1–K6, blocchi C3-1…C3-7, regole di non-regressione, decisioni D1–D14 (D1 riaperta dopo la prova di C3-2), blocchi C3-L e C3-4s, attività A1 e A3; [evidenze dell'osservazione](reports/client-c3/c3-plan/) |
| [Piano C4](client-c4-plan.md) | Grafica e uso su schermi diversi: chiusa dal proprietario l'11 novembre 2026, blocchi C4-1…C4-12 (C4-6* saltato), regole di non regressione 1–18, decisioni D1–D16 tutte prese, matrice completa di fine C4 |
| [Piano Set Base](set-base-plan.md) | Dal set provvisorio a 120 carte bilanciate: regole dei mazzi, separazione fra regolamento e set, runner, bot e playground, testi per i giocatori, illustrazioni, blocchi SB-1…SB-33, criteri di bilanciamento; decisioni nel [registro](set-base-decisioni.md); [bozza esterna di carte](design/set-base/bozza-esterna-proposta-70-carte.md) come serbatoio di idee. In corso (avviato in parallelo a C4: D30, D40, D42) |
| [Checklist di parità P01–P44](client-c0-parity.md) | Funzioni del debug da portare nel nuovo client (C1–C2) |
| [Contratto delle interazioni](design/client-c0/interaction-contract.md), [revisione del tavolo del bar](design/client-c0/bar-table-revision.md) | Composizione dei comandi e criteri UX accettati per C1 |
| [Riferimento visivo R1](design/client-c0/r1/approval.md), [tecnologia](design/client-c0/r1/technology.md) | Mockup approvati e motivazione dello stack |
| [IDEAS.md](../IDEAS.md) | Idee non pianificate, non requisiti |

## Riferimenti tecnici con parti storiche

Questi documenti hanno in testa una sintesi corrente; le sezioni datate sotto
sono ricognizioni o diagnosi del loro momento e **non** descrivono lacune aperte.

[API](api.md) · [architettura](architecture.md) · [modello dati](data-model.md) ·
[modello di dominio](domain-model.md) · [conformità alle regole](rules-conformance.md) ·
[inventario feature](feature-inventory.md) · [debito tecnico](technical-debt.md) ·
[stato implementazione](implementation-status.md) · [ricognizione iniziale](overview.md)

## Rapporti, decisioni ed evidenze storiche

I rapporti documentano ciò che era vero alla loro data; i numeri dei test e gli
stati «aperto/prossimo» in essi non sono attività correnti. Non vanno riscritti
per adeguarli a modifiche successive. Manifest e PDF I22 sono una base storica.

| Gruppo | Documenti |
|---|---|
| Base I01–I26 | [rapporti in reports/](reports/), dal [rapporto I01](reports/i01-report.md) al [rapporto I22](reports/i22-report.md); [verifiche iniziali](reports/verification-report.md); [audit del regolamento](reports/game-rules-audit-2026-10-23.md) |
| Client C0 | [primo rapporto, grafica Angular respinta](reports/client-c0-report.md) e [laboratorio Angular](../client-c0/README.md); [rapporto R2–R5](reports/client-c0-r2-report.md); [procedura ed esiti R5](reports/client-c0-r5-procedure.md); [prima proposta visiva](design/client-c0/README.md) |
| Set Base | [SB-3](reports/set-base/sb-3-report.md), [SB-4](reports/set-base/sb-4-report.md), [SB-5](reports/set-base/sb-5-report.md), [SB-9](reports/set-base/sb-9-report.md), [SB-6A](reports/set-base/sb-6a-report.md), [SB-7](reports/set-base/sb-7-report.md), [SB-7B](reports/set-base/sb-7b-report.md), [SB-10A](reports/set-base/sb-10a-report.md), [SB-10B](reports/set-base/sb-10b-report.md), [SB-11A](reports/set-base/sb-11a-report.md), [SB-11B](reports/set-base/sb-11b-report.md), [SB-1](reports/set-base/sb-1-report.md), [SB-12A](reports/set-base/sb-12a-report.md), [SB-13](reports/set-base/sb-13-report.md), [SB-2](reports/set-base/sb-2-report.md), [SB-6B](reports/set-base/sb-6b-report.md), [SB-14](reports/set-base/sb-14-report.md), [SB-15](reports/set-base/sb-15-report.md), [SB-8](reports/set-base/sb-8-report.md); evidenze nelle cartelle omonime di [reports/set-base/](reports/set-base/) |
| Stampa carte | [verifica del generatore, 25 ottobre 2026](../tools/print-cards/VERIFICATION.md) |
| Archivio in history/ | [roadmap della base I22](history/roadmap-base-i22.md), [setup precedente a I22](history/setup-pre-i22.md), [ricognizione preparatoria della roadmap client](history/client-roadmap-preparation.md), [punto di ripresa C0-R2–R5](history/client-c0-resume.md), [piano C2b](history/client-c2b-plan.md), [revisioni 1–20 della roadmap client](history/client-roadmap-revisions.md) |

Nei rapporti i collegamenti ai sorgenti puntano ai percorsi correnti `server/`
e `client-debug/` (prima `bm-server/` e `bm-web-client/`); i file rimossi in
seguito, come il prototipo Phaser, sono citati senza collegamento. Le evidenze
JSON conservano i percorsi del momento in cui sono state prodotte.
