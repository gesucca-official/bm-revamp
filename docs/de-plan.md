# Piano DE-1 — Istanza privata per gli amici

Scritto il 2 dicembre 2026 dalla regia e approvato dal proprietario lo stesso giorno («Sì, approvo», [DP3](#decisioni)). È il piano di [DE-1](product-roadmap.md#de--deploy-per-giocare-con-gli-amici)
della roadmap del prodotto. **Solo piano:** non introduce regole attive (R00 del [regolamento](game-rules.md)). Il metodo è quello di
[orchestrazione-lavoro.md](orchestrazione-lavoro.md); le verifiche si scelgono dalla [tabella delle aree](aree-protette.md).

> **Ripartenza** (aggiornata il 2 dicembre 2026). La aggiorna chi chiude un blocco e la regia a ogni decisione.
>
> - **In vigore:** piano e [proposta tecnica](reports/de/de-1.md) approvati ([DP3](#decisioni)). Nessun servizio esposto. DE-1a ([DP5](#decisioni)), DE-1b ([DP6](#decisioni)), DE-1c e DE-1d ([DP7](#decisioni)) accettate. Host scelto: Oracle Cloud «Always Free»
>   ([DP1](#decisioni)).
> - **In attesa:** il proprietario per DE-1e (VM, chiave SSH, nome DuckDNS, push di `main`), prompt consegnato il 2 dicembre 2026. SB-33 è chiuso (D238) e unito in `dc3c244`; le verifiche sullo stato comune
>   chieste da DC19 sono in [DE-1b](reports/de/de-1b.md#verifiche). Il push resta solo su comando del proprietario.
>   Il 4 dicembre 2026 il proprietario non riesce a creare la VM su Oracle: «probabilmente cambieremo host», non ancora deciso. CA-0f F3 ha
>   aggiornato `deploy/server.Dockerfile` (il cast nel jar) e `prova.py` (migrazione simulata 6 → 7); `git init -b` in `prova.py` si corregge in
>   un blocco DE quando l'host è scelto ([DC26](ca-plan.md#decisioni) (6)).
>   Proposta del nuovo host pronta (4 dicembre 2026): [de-host.md](reports/de/de-host.md), corretta dopo la revisione della regia (Azure gratuito ha 1 GiB).
>   **Misura del server fatta il 4 dicembre 2026** ([de-misura.md](reports/de/de-misura.md), [DP8](#decisioni)) e rivista dalla regia: senza costruzione sulla VM bastano 2 GB, 1 GB senza margine,
  servono 2 vCPU sostenute. La [proposta dell'host](reports/de/de-host.md) è aggiornata dopo la misura, con la costruzione fuori dalla VM, e rivista dalla regia. Scelte 1–4 rimandate dal
  proprietario il 4 dicembre 2026: «Per il deploy vedremo in seguito».
> - **Prossimo:** DE-1e, con le [prove sulla VM](../deploy/README.md#prove-di-de-1e); nella prova 4 anche percorsi anomali su `/ws`.
>   I due commit di DE-1a si pushano insieme; le altre macchine fanno poi una build Maven online ([rapporto](reports/de/de-1a.md#per-le-altre-macchine)).
> - **Decisioni da leggere:** DP1–DP8.

## Obiettivo e chiusura

Il proprietario e gli amici su invito giocano da browser, in HTTPS, a un indirizzo che resta, a costo zero (D2, D3 della
[roadmap](product-roadmap.md#decisioni-del-proprietario)).

**Criterio di chiusura di DE-1:** due persone da reti diverse finiscono una partita sull'istanza; i controlli di sicurezza di DE-1b
hanno un'evidenza ciascuno; un backup è stato ripristinato su una copia; un rilascio e un ritorno alla versione precedente sono
stati provati. La prova umana del client e O19 seguono le prime partite con gli amici.

## Confini e dipendenze

- **Dipende da:** C5 (chiusa) e CA-0f F2 (accettata). Inviti da preferire dopo SB-33: gli amici provano il set consolidato.
- **Non dipende da** ST-1, DE-2, DE-3.
- **Carriere:** build senza `BM_CAREERS`; la «prova» resta nascosta sul server (DC12, DC17 del [piano CA-0](ca-plan.md#decisioni)).
- **Con CA-0f:** nessun blocco di codice DE-1 insieme a una fase di CA-0f che tocca gli stessi file. **Con CA-0g:** `main.tsx`,
  `vite.config.ts` e `package.json` non in parallelo a una fase che li scrive.
- **Con EC-1:** la creazione degli account deve passare dal punto in cui EC-1 assegnerà la dotazione iniziale.
- **Verifiche esclusive** a turno, come per gli altri filoni.

## Blocchi

| Blocco | Contenuto | Perimetro indicativo | Stato |
|---|---|---|---|
| **DE-1p** | Questo piano e la [proposta tecnica](reports/de/de-1.md) | documenti | **Approvato** (DP3) |
| **DE-1a** | Aggiornamento di Spring Boot a 2.7.18 | `server/pom.xml` e adattamenti | **Accettato** (DP5, [rapporto](reports/de/de-1a.md)) |
| **DE-1b** | Server: profilo `online`, registrazione chiusa, tentativi di accesso, log del client, strumento degli account | `server/` | **Accettato** (DP6, [rapporto](reports/de/de-1b.md)) |
| **DE-1c** | Client: registrazione nascosta nella build online, dichiarazione sulle immagini generate | `client-web/` | **Accettato** (DP7, [rapporto](reports/de/de-1c.md)) |
| **DE-1d** | Immagini, Caddy, rilascio, ritorno, backup | `deploy/`, documenti | **Accettato** (DP7, [rapporto](reports/de/de-1d.md)) |
| **DE-1e** | VM, prima installazione, prove in rete, amici | fuori dal repository: azioni del proprietario | Pronto, prompt consegnato |

DE-1a è separato da DE-1b perché un rosso dell'aggiornamento si attribuisca da solo. DE-1c e DE-1d possono andare in parallelo fra
loro. DE-1e viene per ultimo e apre le porte al pubblico solo dopo le prove attraverso un tunnel SSH.

## Decisioni

| # | Data | Decisione | Fonte |
|---|---|---|---|
| DP1 | 2 dicembre 2026 | Si apre DE-1 con la sola proposta tecnica. (1) Host: account Oracle Cloud già creato dal proprietario, uso del solo livello sempre gratuito. (2) Lettura della regia, da confermare con l'approvazione del piano: la proposta procede in deroga al limite di due filoni attivi insieme della roadmap, come la regia aveva chiesto; il codice non è ancora autorizzato | Proprietario: «ok, apri DE-1 con la proposta tecnica»; «ho fatto account us Oracle Cloud per usare il tier sempre gratis» |
| DP2 | 2 dicembre 2026 | Risposte alle domande 2–5 della [proposta](reports/de/de-1.md#7-domande); la 1 e l'approvazione restano aperte. (2) Regione di casa Oracle: **Italy North**; «us» era un refuso. (3) Repository pubblico per ora, da rendere privato: conseguenza tratta dalla regia, la VM usa dall'inizio una chiave di sola lettura, così il cambio non tocca il rilascio. (4) SB-33 prima degli inviti, già in corso su un'altra macchina. (5) Testo sulle immagini approvato come provvisorio, da rivedere con l'app e il client definitivo | Proprietario: «è un tipo, l'account l'ho fatto su italy north»; «repo pubblico per ora, ma lo vorrei rendere privato»; «sì, lo sto guà facendo su un'altra macchina»; «sì, intanto mettiamoci questo poi lo sistemerò quando si uscirà per davvero con app e client definitivo» |
| DP3 | 2 dicembre 2026 | Piano DE-1 e [proposta tecnica](reports/de/de-1.md) approvati, scelte prese comprese. (1) Domanda 1: Spring Boot 2.7.18 nel blocco a sé DE-1a, prima di esporre. (2) Confermata la deroga al limite dei due filoni attivi (DP1, punto 2). (3) Il codice parte solo dopo l'accettazione di CA-0f F2 | Proprietario: «Sì, approvo», alla domanda «Approvi piano e proposta, con Spring Boot 2.7.18?» e alla nota che con l'approvazione confermava la deroga |
| DP4 | 2 dicembre 2026 | Domanda 1 di DE-1a: `client-web/tools/verify-profile.mjs` entra nel perimetro, solo la regex dei jar in `bcrypt()` e il suo commento, perché nella 2.7 BCrypt sta in `spring-security-crypto`. Il commit dello strumento precede l'aggiornamento e si pushano insieme | Proprietario: «Sì, autorizzo» |
| DP5 | 2 dicembre 2026 | DE-1a accettata dopo la revisione della regia ([rapporto](reports/de/de-1a.md#decisione-del-proprietario)): Spring Boot 2.7.18, OAuth tolta, `"message":""` conservato. ARM64 e `-Xmx1g` si provano in DE-1e. Nessun push | Proprietario: «Sì, accetto DE-1a», alla domanda «Accetti DE-1a?» |
| DP6 | 2 dicembre 2026 | DE-1b accettata dopo la revisione della regia ([rapporto](reports/de/de-1b.md#decisione-del-proprietario)). Domanda 1: il freno resta spento fuori da `online`. Provata anche la «prova» nascosta in `online` (DC19, punto 2) | Proprietario: «Sì, accetto DE-1b», alla domanda «Accetti DE-1b, col freno spento in `local`?» |
| DP7 | 2 dicembre 2026 | DE-1c e DE-1d accettate dopo la revisione della regia ([DE-1c](reports/de/de-1c.md#decisione-del-proprietario), [DE-1d](reports/de/de-1d.md#decisione-del-proprietario)). DE-1c: apostrofo tipografico; la riga sulle immagini resta in fondo alla home, vicino ai diritti. DE-1d: riga «Istanza privata» nella [tabella delle aree](aree-protette.md#istanza-privata) | Proprietario: «Sì, accetto entrambe», alla domanda «Accetti DE-1c e DE-1d, con le due risposte raccomandate?» |
| DP8 | 4 dicembre 2026 | Prima di scegliere l'host si **misura il server** sul portatile: memoria e CPU del jar col profilo `online`, con qualche partita e il Maestro (la prova 3 di DE-1, mai fatta). La costruzione dell'immagine fuori dalla VM, sul PC o su GitHub, che [DE-1](reports/de/de-1.md) dava già come scelta ribaltabile, si valuta con la misura: se il server sta in poca memoria, si aprono VM da 1–2 GB più economiche o gratuite. La misura è un blocco breve dopo CA-0f F4, che occupa Java e la porta del server; poi la [proposta dell'host](reports/de/de-host.md) si aggiorna e il proprietario sceglie host e spesa | Proprietario: «possiamo anche buildare in un altro modo senza tutto l'overhead che ha pianificato il filone DE, se questo ci fa andare bene soluzioni più economiche» e, alla proposta della regia di misurare prima, «Yes, measure first» |
