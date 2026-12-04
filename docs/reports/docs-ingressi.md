# Igiene dei punti d'ingresso della documentazione

**Esito: fatto il 4 dicembre 2026, in attesa della revisione della regia.** Blocco di soli documenti, approvato dal proprietario il 4 dicembre 2026
(«Sì, dopo i due blocchi», dopo EC-1a e R27–R28, entrambi chiusi). Scopo: le pagine da cui una regia riparte dicono lo stato di oggi in poche righe,
coerente con i registri delle decisioni. **Nulla è deciso, tolto dalla storia o spostato**; la revisione completa dei documenti resta al filone della
qualità del codice (QI, D23), che il proprietario ha scelto di non anticipare. Metodo: [orchestrazione-lavoro.md](../orchestrazione-lavoro.md).

## Che cosa cambia

| File | Prima | Dopo |
|---|---|---|
| [ca-plan.md](../ca-plan.md) (riquadro «Ripartenza») | 24 righe, circa 4.200 caratteri; regolamento «2.4 col Set Base 1.0.5» (superato) | 8 righe, circa 2.100 caratteri: «In vigore», «Tenuto fermo», «In attesa», «Prossimo», «Fuori dal piano», «Decisioni da leggere» |
| [ec-plan.md](../ec-plan.md) (riquadro) | 12 righe con «Deciso» e «Accettato» separati | 7 righe: «In vigore», «Accettato», «In attesa», «Prossimo», «Decisioni da leggere» |
| [de-plan.md](../de-plan.md) (riquadro) | 16 righe, datato 2 dicembre ma con fatti del 4; «Host scelto: Oracle» | 6 righe, datato 4 dicembre; host dichiarato **non scelto** |
| [set-base-plan.md](../set-base-plan.md) | nessuna riga di stato in testa | una riga: filone chiuso il 2 dicembre 2026 (D238), stato nella «Ripartenza» sotto, storia nello storico e nel registro. Riquadro e resto del piano non toccati |
| [README.md](../README.md) | «Stato corrente» al 18 novembre; righe lunghe per Set Base, Carriere, Economia, Deploy | righe corte (stato e prossimo passo, con link); «Stato corrente» al 4 dicembre 2026 |
| [rossi-noti.md](rossi-noti.md) | tre righe vuote spezzavano la tabella delle voci aperte, così R32–R37 non si leggevano come aperte | una sola tabella «Aperte» (R1–R37 senza R27, R28), poi «Chiuse»; nessuna voce cambia, solo le tre righe vuote tolte |

Verificato sui registri prima di scrivere: CA-0g chiusa ([DC37](../ca-plan.md#decisioni)); CA-0f F0–F5 accettate, F4 in [DC34](../ca-plan.md#decisioni), prossima F6 col
solo «Continua» ([DC35](../ca-plan.md#decisioni) (2)); R27 e R28 nelle «Chiuse» di [rossi-noti.md](rossi-noti.md); R36 aperta ([DC25](../ca-plan.md#decisioni)) e R37 aperta ma non
riprodotta ([rapporto](ca/r37-vite-build.md)); EC-1a accettato ([E14](../ec-plan.md#decisioni)), prossimo EC-1b; DE-1a–DE-1d accettate ([DP5](../de-plan.md#decisioni)–[DP7](../de-plan.md#decisioni)),
misura e proposta dell'host ([DP8](../de-plan.md#decisioni), [de-host.md](de/de-host.md), [de-misura.md](de/de-misura.md)); Set Base chiuso ([D238](../set-base-decisioni.md#decisioni-del-proprietario)).

## Dove vive ciò che è stato accorciato

### ca-plan.md, «Ripartenza»

| Tolto dal riquadro | Dove sta ancora |
|---|---|
| «I confini di DC1 sono superati: C5, SB-30 ed EC-0 chiusi; `client-web` e `server` si toccano nel perimetro delle fasi» | [DC9](../ca-plan.md#decisioni) (il confine di DC1 su `client-web` cade per CA-0g), [DC12](../ca-plan.md#decisioni); sezioni CA-0f e CA-0g |
| Regolamento 2.4 col Set Base 1.0.5 | **era superato**: oggi 2.5 e 1.0.6 ([DC12](../ca-plan.md#decisioni), [DC26](../ca-plan.md#decisioni)); riscritto nel riquadro |
| Prototipo CA-0a «dove provare le storie»; formato 0.3 con CA-0b, CA-0e, F5 | tabella dei blocchi del piano, [prototipo](../design/carriere/prototipo.md), [formato](../carriere/formato.md) (il riquadro tiene il formato 0.3) |
| G7: cronaca della prova del proprietario, nuovo accesso, pagina d'accesso, correzione del tocco, sonde | [DC35](../ca-plan.md#decisioni), [DC36](../ca-plan.md#decisioni), [DC37](../ca-plan.md#decisioni); sezione CA-0g del piano; [rapporto G7](ca/ca-0g-g7.md) |
| Cronologia di G0–G6 e di F0–F5 (chi ha accettato che cosa e quando) | righe di blocco e sezioni CA-0f e CA-0g del piano; DC10–DC34 |
| Ordine delle fasi F0 → F1 → F2 → F3 → F5 → F4 → F6 | sezione «CA-0f», riga «Stato» |
| Il prompt di F5 porta le richieste del §9 di EC-1 (V006 di F3, V007 di F5, EC-1a da V008) | [DC27](../ca-plan.md#decisioni), [DC28](../ca-plan.md#decisioni), [ec-1.md](ec/ec-1.md) §9 |
| «Sergio e Duccio trovati: richiesta ritirata» | [ec-1.md](ec/ec-1.md) (§9) |
| «Verifiche esclusive una alla volta sul portatile, mai durante una misura del Set Base» | [DC9](../ca-plan.md#decisioni) (1) e contratto dell'esecutore; il Set Base è chiuso, il riquadro tiene «a turno» col rimando al contratto |
| R27 e R28 «in attesa della regia» | [rapporto](ca/r27-r28.md) e voci nelle «Chiuse» del registro: oggi dette chiuse |
| «Fuori dal piano»: dettaglio di dialoghi, illustrazioni, secondo giro delle bocche; prova del prototipo su un telefono vero | [lavori anticipati](../product-roadmap.md#lavori-anticipati), [illustrazioni](../design/carriere/illustrazioni.md#campagna-principale), [prossimi passi](../design/carriere/principale.md#prossimi-passi); la prova del prototipo su un telefono è fra i «non verificato» di [fase B](../design/carriere/prototipo-fase-b.md) e [fase C](../design/carriere/prototipo-fase-c.md) (G7 ha provato il client vero su un telefono, [DC35](../ca-plan.md#decisioni)). Il riquadro tiene una riga con i link e l'idea di rinominare il nodo F1 |
| «DC1–DC37 (DC11 corregge i punti 4 e 5 di DC9; DC12 legge il punto 2 di DC9)» | tenuto, con l'elenco ridotto a quelle che servono a F6 |

Verificato riga per riga: ogni fatto tolto sta in uno dei posti indicati; nulla di ciò che stava **solo** in una riga di Ripartenza è stato perso.

### ec-plan.md, «Ripartenza»

Nessun fatto tolto, solo riordinato: «Deciso» e «Accettato» (E11, E12, E14) confluiscono in «In vigore» e «Accettato»; «EC-0d rivisto dalla regia senza rilievi bloccanti» resta nel riquadro,
perché non è scritto altrove. Il rapporto di EC-1a ha la cronaca ([ec-1a.md](ec/ec-1a.md)); la nota «EC-1b scrive codice del server» resta in «Prossimo».

### de-plan.md, «Ripartenza»

| Tolto dal riquadro | Dove sta ancora |
|---|---|
| «Host scelto: Oracle Cloud Always Free» | [DP1](../de-plan.md#decisioni) ne resta il registro; il riquadro dice ora che l'host **non è scelto** (4 dicembre: VM non creata, «probabilmente cambieremo host») |
| «SB-33 chiuso (D238) e unito in `dc3c244`; verifiche sullo stato comune chieste da DC19» | [de-1b.md](de/de-1b.md#verifiche), [D238](../set-base-decisioni.md#decisioni-del-proprietario) |
| Aggiornamenti di F3 a `deploy/server.Dockerfile` (cast nel jar) e `prova.py` (migrazione simulata 6 → 7) | [DC24](../ca-plan.md#decisioni), [DC26](../ca-plan.md#decisioni), [ca-0f-f3.md](ca/ca-0f-f3.md); `git init -b` in `prova.py` resta nel riquadro con [DC26](../ca-plan.md#decisioni) (6) |
| Esiti della misura (2 GB bastano se non si costruisce sulla VM, 1 GB senza margine, 2 vCPU sostenute); revisione della regia; correzione «Azure gratuito ha 1 GiB» | [de-misura.md](de/de-misura.md), [de-host.md](de/de-host.md) (l'«In breve» e la «Storia»), [DP8](../de-plan.md#decisioni) |
| «Scelte 1–4 rimandate dal proprietario: “Per il deploy vedremo in seguito”» | **solo qui**: tenuta nel riquadro, con le sue parole. Non è una riga di decisione (nessuna decisione presa) |

### set-base-plan.md

Aggiunta una riga, nulla tolto. Il riquadro «Ripartenza» del piano (elenco lungo di D da leggere, SB-33s, SB-33m, SB-33r) non è stato toccato: il piano è fuori dal perimetro salvo la riga di stato.

### README.md

| Cella | Tolto | Dove sta ancora |
|---|---|---|
| «Filoni attivi», Set Base | cronaca di SB-30a, SB-30b, SB-32, SB-33s, SB-33m, SB-33r con le D | [piano](../set-base-plan.md) (riquadro e blocchi), [registro](../set-base-decisioni.md): D211, D230, D231, D237–D241 |
| «Filoni attivi», Carriere | elenco di CA-0b–CA-0e, G0–G6 e F0–F5 con date e rapporti | tabella dei blocchi di [ca-plan.md](../ca-plan.md) |
| «Filoni attivi», Economia | EC-1p, E11, E12 | [ec-plan.md](../ec-plan.md) (blocchi e decisioni) |
| «Filoni attivi», Deploy | DP3, DP5–DP7 per blocco | [de-plan.md](../de-plan.md) |
| «Stato corrente», Regolamento | cronaca da 1.14 a 2.5 con i rapporti | [Revisioni di game-rules.md](../game-rules.md#revisioni), che contiene tutte le versioni 1.6–2.5. **Attenzione:** le Revisioni non linkano i rapporti, che la cella citava: sono nella tabella qui sotto |
| «Stato corrente», Set Base (chiuso) | bozza 1.6b (D101), formato 20/2 (D94), soglia D95, regole `d50`, SB-16b–SB-19 e D135, prova umana del 16 novembre (D104) | [piano](../set-base-plan.md), [storico](../history/set-base-plan-storico.md), [registro](../set-base-decisioni.md) |
| «Stato corrente», Pubblicazione | «previsto dopo C5: filone DE» | riscritta: «DE-1 aspetta la scelta dell'host» |
| «Stato corrente», Dopo C5 e Set Base | elenco D13–D22, dettaglio dei lavori anticipati e dei filoni | [product-roadmap.md](../product-roadmap.md) (decisioni e [tabella dei lavori anticipati](../product-roadmap.md#lavori-anticipati)); la cella era datata (diceva «CA-0 avviato») |
| Paragrafo dopo la tabella | elenco delle versioni da 1.7 a 2.2 e il rimando «il regolamento è alla 1.14» (errato) | [Revisioni](../game-rules.md#revisioni) |

**Versione del regolamento → rapporto o decisione** (tolta dalla cella del README, non presente nelle Revisioni):

| Versione | Rapporto e decisione |
|---|---|
| 2.5 (3 dicembre 2026) | [CA-0f F3](ca/ca-0f-f3.md), [DC12](../ca-plan.md#decisioni) |
| 2.4 (1 dicembre 2026) | SB-30b V1, [D232](../set-base-decisioni.md#decisioni-del-proprietario); nella partita viva D234, D235; SB-30b chiuso in D237 |
| 2.3 (26 novembre 2026) | [CA-0e](ca/ca-0e.md), [DC5](../ca-plan.md#decisioni); Set Base 1.0.5 |
| 2.2 (26 novembre 2026) | [SB-30a](set-base/sb-30a-report.md), [D203](../set-base-decisioni.md#decisioni-del-proprietario); Set Base 1.0.2 |
| 2.1 (24 novembre 2026) | [SB-29](set-base/sb-29-report.md), [D195](../set-base-decisioni.md#decisioni-del-proprietario); Set Base 1.0.1 |
| 2.0 (23 novembre 2026) | [SB-28](set-base/sb-28-report.md), [D183](../set-base-decisioni.md#decisioni-del-proprietario); Set Base 1.0 |
| 1.14 (22 novembre 2026) | [SB-24](set-base/sb-24-report.md) |
| 1.13 (8 novembre 2026) | [SB-2](set-base/sb-2-report.md) |
| 1.12 (7 novembre 2026) | [SB-1](set-base/sb-1-report.md) |
| 1.11 (6 novembre 2026) | [rapporto 1.11](rules-1.11-report.md) |

## Non toccato, da segnalare alla regia

- **README, «Roadmap e attività future»:** la riga «Piano Set Base» dice ancora «In corso (avviato in parallelo a C4)» e la riga «Rapporto C3»/«Piano C3» è lunga; fuori dal perimetro.
- **README, «Stato corrente»:** le righe C0–C5 restano com'erano (chiuse, storiche); la loro riduzione è del QI.
- **set-base-plan.md, riquadro «Ripartenza»:** il lungo elenco «Decisioni da leggere» (D1–D241) contraddice la regola «solo quelle che servono al prossimo passo»; fuori dal perimetro.
- **client-roadmap e piano C5:** non verificati; la riga «Client web» del README è invariata.
- **Righe di decisione e rapporti:** nessuna modificata, nessun file spostato o rinominato, nessun link tolto.

## Verifiche

- `python scripts/check-links.py`: 563 file e 0 link rotti prima; 564 file e 0 dopo.
- `git diff --check`: nessuna segnalazione.
- `check-rules.py` e `Test` non servono: solo documenti, fuori da `game-rules.md`, `docs/sets/` e `rules-catalog.json` (righe «Sempre» di [aree-protette.md](../aree-protette.md#sempre)).

## Scelte prese

1. Nei riquadri ho aggiunto «Tenuto fermo» (CA) e «Accettato» (EC) accanto alle quattro voci richieste, per non mescolare ciò che vale in modo continuativo (interruttore di build, modificatori) con lo stato dei blocchi.
2. La data di «Stato corrente» è il 4 dicembre 2026, giorno del blocco.
3. «Host non scelto» nel riquadro di DE è una lettura dei fatti scritti (la VM non creata, le scelte rimandate), non una decisione nuova.
