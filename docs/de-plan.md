# Piano DE-1 — Istanza privata per gli amici

Scritto il 2 dicembre 2026 dalla regia e approvato dal proprietario lo stesso giorno («Sì, approvo», [DP3](#decisioni)). È il piano di [DE-1](product-roadmap.md#de--deploy-per-giocare-con-gli-amici)
della roadmap del prodotto. **Solo piano:** non introduce regole attive (R00 del [regolamento](game-rules.md)). Il metodo è quello di
[orchestrazione-lavoro.md](orchestrazione-lavoro.md); le verifiche si scelgono dalla [tabella delle aree](aree-protette.md).

> **Ripartenza** (aggiornata il 4 dicembre 2026). La aggiorna chi chiude un blocco e la regia a ogni decisione.
>
> - **In vigore:** piano e [proposta tecnica](reports/de/de-1.md) approvati ([DP3](#decisioni)); nessun servizio esposto. DE-1a–DE-1d accettate ([DP5](#decisioni), [DP6](#decisioni), [DP7](#decisioni)). **Host non scelto**: il 4 dicembre il proprietario non è riuscito a creare la VM su Oracle ([DP1](#decisioni)) e ha detto «probabilmente cambieremo host». La [proposta dell'host](reports/de/de-host.md) è aggiornata dopo la [misura del server](reports/de/de-misura.md) ([DP8](#decisioni)); scelte 1–4 rimandate dal proprietario: «Per il deploy vedremo in seguito».
> - **In attesa:** il proprietario, per la scelta dell'host e poi per DE-1e (VM, chiave SSH, nome DuckDNS, push di `main`; prompt consegnato il 2 dicembre). Il push resta solo su comando.
> - **Prossimo:** DE-1e, con le [prove sulla VM](../deploy/README.md#prove-di-de-1e) (nella prova 4 anche percorsi anomali su `/ws`). Con l'host scelto, un blocco DE corregge `git init -b` in `deploy/prove/prova.py` ([DC26](ca-plan.md#decisioni) (6)). Al push i due commit di DE-1a vanno insieme; le altre macchine fanno poi una build Maven online ([rapporto](reports/de/de-1a.md#per-le-altre-macchine)).
> - **Decisioni da leggere:** DP1, DP3, DP7, DP8.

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

## Decisioni in vigore

Una riga per punto, dal registro DP qui sotto; il registro prevale. Non compaiono le accettazioni esaurite.

- DE-1: istanza privata per gli amici, Spring Boot 2.7.18 (DP3, DP5); freno degli accessi solo in `online` (DP6).
- Host: da scegliere dopo la misura del server, proposta in [de-host.md](reports/de/de-host.md); costo e host, Oracle e regione
  compresi, da rivedere con quella scelta (DP8, D28 (1) della roadmap; DP1 (1), DP2 (2)).
- Repository pubblico per ora, da rendere privato; la VM usa una chiave di sola lettura (DP2 (3)).
- Testo sulle immagini generate provvisorio, da rivedere con l'app (DP2 (5), DP7).
- Nessun limite al numero di filoni attivi: la deroga di DP1 (2) e DP3 (2) non serve più (D28 (2) della roadmap).

## Decisioni

Colonna «Stato» aggiunta dalla pulizia [QI-Dp](reports/qi/qi-dp.md) del 5 dicembre 2026, con i rilievi del
[censimento QI-D](reports/qi/qi-d.md#deploy-dp1dp8) e D28 della roadmap; stati e «punto n» come nel
[registro della roadmap](product-roadmap.md#decisioni-del-proprietario). Chi supera una decisione ne aggiorna lo Stato nello stesso commit.

| # | Data | Decisione | Fonte | Stato |
|---|---|---|---|---|
| DP1 | 2 dicembre 2026 | Si apre DE-1 con la sola proposta tecnica. (1) Host: account Oracle Cloud già creato dal proprietario, uso del solo livello sempre gratuito. (2) Lettura della regia, da confermare con l'approvazione del piano: la proposta procede in deroga al limite di due filoni attivi insieme della roadmap, come la regia aveva chiesto; il codice non è ancora autorizzato | Proprietario: «ok, apri DE-1 con la proposta tecnica»; «ho fatto account us Oracle Cloud per usare il tier sempre gratis» | punto 1 da rivedere con la scelta dell'host (D28 (1) della roadmap); punto 2: limite tolto da D28 (2) della roadmap |
| DP2 | 2 dicembre 2026 | Risposte alle domande 2–5 della [proposta](reports/de/de-1.md#7-domande); la 1 e l'approvazione restano aperte. (2) Regione di casa Oracle: **Italy North**; «us» era un refuso. (3) Repository pubblico per ora, da rendere privato: conseguenza tratta dalla regia, la VM usa dall'inizio una chiave di sola lettura, così il cambio non tocca il rilascio. (4) SB-33 prima degli inviti, già in corso su un'altra macchina. (5) Testo sulle immagini approvato come provvisorio, da rivedere con l'app e il client definitivo | Proprietario: «è un tipo, l'account l'ho fatto su italy north»; «repo pubblico per ora, ma lo vorrei rendere privato»; «sì, lo sto guà facendo su un'altra macchina»; «sì, intanto mettiamoci questo poi lo sistemerò quando si uscirà per davvero con app e client definitivo» | in vigore; punto 2 da rivedere con la scelta dell'host (D28 (1) della roadmap) |
| DP3 | 2 dicembre 2026 | Piano DE-1 e [proposta tecnica](reports/de/de-1.md) approvati, scelte prese comprese. (1) Domanda 1: Spring Boot 2.7.18 nel blocco a sé DE-1a, prima di esporre. (2) Confermata la deroga al limite dei due filoni attivi (DP1, punto 2). (3) Il codice parte solo dopo l'accettazione di CA-0f F2 | Proprietario: «Sì, approvo», alla domanda «Approvi piano e proposta, con Spring Boot 2.7.18?» e alla nota che con l'approvazione confermava la deroga | in vigore; punto 2: limite tolto da D28 (2) della roadmap |
| DP4 | 2 dicembre 2026 | Domanda 1 di DE-1a: `client-web/tools/verify-profile.mjs` entra nel perimetro, solo la regex dei jar in `bcrypt()` e il suo commento, perché nella 2.7 BCrypt sta in `spring-security-crypto`. Il commit dello strumento precede l'aggiornamento e si pushano insieme | Proprietario: «Sì, autorizzo» | in vigore |
| DP5 | 2 dicembre 2026 | DE-1a accettata dopo la revisione della regia ([rapporto](reports/de/de-1a.md#decisione-del-proprietario)): Spring Boot 2.7.18, OAuth tolta, `"message":""` conservato. ARM64 e `-Xmx1g` si provano in DE-1e. Nessun push | Proprietario: «Sì, accetto DE-1a», alla domanda «Accetti DE-1a?» | in vigore |
| DP6 | 2 dicembre 2026 | DE-1b accettata dopo la revisione della regia ([rapporto](reports/de/de-1b.md#decisione-del-proprietario)). Domanda 1: il freno resta spento fuori da `online`. Provata anche la «prova» nascosta in `online` (DC19, punto 2) | Proprietario: «Sì, accetto DE-1b», alla domanda «Accetti DE-1b, col freno spento in `local`?» | in vigore |
| DP7 | 2 dicembre 2026 | DE-1c e DE-1d accettate dopo la revisione della regia ([DE-1c](reports/de/de-1c.md#decisione-del-proprietario), [DE-1d](reports/de/de-1d.md#decisione-del-proprietario)). DE-1c: apostrofo tipografico; la riga sulle immagini resta in fondo alla home, vicino ai diritti. DE-1d: riga «Istanza privata» nella [tabella delle aree](aree-protette.md#istanza-privata) | Proprietario: «Sì, accetto entrambe», alla domanda «Accetti DE-1c e DE-1d, con le due risposte raccomandate?» | in vigore |
| DP8 | 4 dicembre 2026 | Prima di scegliere l'host si **misura il server** sul portatile: memoria e CPU del jar col profilo `online`, con qualche partita e il Maestro (la prova 3 di DE-1, mai fatta). La costruzione dell'immagine fuori dalla VM, sul PC o su GitHub, che [DE-1](reports/de/de-1.md) dava già come scelta ribaltabile, si valuta con la misura: se il server sta in poca memoria, si aprono VM da 1–2 GB più economiche o gratuite. La misura è un blocco breve dopo CA-0f F4, che occupa Java e la porta del server; poi la [proposta dell'host](reports/de/de-host.md) si aggiorna e il proprietario sceglie host e spesa | Proprietario: «possiamo anche buildare in un altro modo senza tutto l'overhead che ha pianificato il filone DE, se questo ci fa andare bene soluzioni più economiche» e, alla proposta della regia di misurare prima, «Yes, measure first» | in vigore |
