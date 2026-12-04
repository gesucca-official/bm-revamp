# DE — Scelta di un nuovo host

**Esito: proposta scritta il 4 dicembre 2026, STOP: si attende il proprietario.** Solo ricerca sulle pagine dei fornitori e lettura del repository; nessun account,
prova gratuita, acquisto o file di `deploy/`, `server/`, `client-web/`. Piano: [de-plan.md](../../de-plan.md). Contesto: il 4 dicembre 2026 il proprietario non
riesce a creare la VM su Oracle («probabilmente cambieremo host»). Tutte le pagine citate sono state lette il **4 dicembre 2026**, salvo dove è scritto altro.

## In breve

- **Non esiste oggi un host davvero gratuito e senza scadenza** con 2 CPU e 4 GB, a parte Oracle. Gli altri «gratis» o hanno RAM troppo poca (Google: 1 GB, solo USA),
  o finiscono (Azure dopo 12 mesi; AWS dopo 6 e l'account si chiude), o perdono i dati (Render, Koyeb), o non sono gratis (Fly.io, Railway).
- **Raccomando: Azure «free account»**, VM **B2pts v2** (ARM, 750 ore al mese gratis per 12 mesi): zero costo per un anno, stesse immagini ARM64 già pensate da
  DE-1d, Ubuntu 24.04. **Dopo 12 mesi i servizi continuano e si pagano**: la fine del periodo si trasforma in una migrazione programmata, che è il «ripristino su
  una nuova VM» che DE-1d ha già disegnato.
- **Riserva: VPS a pagamento da circa 5–7 € al mese**, prima scelta Hetzner CX23 (2 vCPU, 4 GB, 40 GB, Germania o Finlandia), seconda OVHcloud VPS-1. Si passa
  alla riserva solo se Azure non si apre o non dà la VM.
- Il disegno di DE-1 regge: cambiano le azioni del proprietario in DE-1e e alcune righe di [deploy/README.md](../../../deploy/README.md), non gli script né i container.

## 1. Cosa chiede DE-1 alla macchina

Dal disegno ([de-1.md](de-1.md) §2) e da `deploy/compose.yml`, `deploy/server.Dockerfile`:

| Requisito | Valore in DE-1 | Conseguenza per la scelta |
|---|---|---|
| Memoria | `-Xmx1g`, container del server limitato a 2 GB, Caddy 256 MB; **il consumo reale non è ancora misurato** (prova 3) | almeno **4 GB** sulla macchina, perché la **costruzione avviene sulla VM** (Maven e Node nello stesso momento) |
| CPU | 2 CPU; il Maestro decide a tempo, nessun tetto di CPU | 2 vCPU; attenzione alle CPU «a credito» (prova 2) |
| Disco | SQLite con WAL, 14 backup notturni, due immagini per rilascio, clone con circa 700 MB di storia | persistente, almeno 40 GB |
| Programmi | Docker, Compose, Buildx, `sqlite3`, systemd, SSH, Ubuntu 24.04 | VM vera, non una piattaforma di container |
| Rete | 80 e 443 pubblici, WebSocket (STOMP su SockJS) di lunga durata, nome stabile (DuckDNS) | IP fisso o raggiungibile con un nome stabile |
| Architettura | immagini verificate per **arm64**; i riferimenti sono indici multi-architettura, e `package-lock.json` ha anche i binari `linux-x64-gnu` | anche **x86-64** va bene, ma andrebbe provato (prova 1) |
| Costo | zero se possibile ([D3](../../product-roadmap.md#decisioni-del-proprietario)) | |

Oracle «Always Free» (4 OCPU e 24 GB come limite del livello gratuito) restava ideale, ma il proprietario non riesce a creare la VM. Oracle spiega che «Out of host capacity»
indica una mancanza temporanea nella **regione di casa**, che non si cambia ([FAQ e riferimento Always Free](https://docs.oracle.com/iaas/Content/FreeTier/resourceref.htm)).
Non conta come alternativa: si può riprovare a orari diversi, senza contarci.

## 2. Confronto

«IVA esclusa» salvo dove detto. Dove non ho potuto leggere la pagina ufficiale lo scrivo.

| Host | Costo e fine del periodo gratuito | Risorse | Persistenza, Docker, WebSocket | Regione | Carta o identità | Esito |
|---|---|---|---|---|---|---|
| **Azure free account** ([FAQ](https://azure.microsoft.com/en-us/free/free-account-faq/), [servizi inclusi](https://learn.microsoft.com/en-us/azure/cost-management-billing/manage/create-free-services)) | 12 mesi gratis, fino a 750 ore al mese di B1s, **B2pts v2 (ARM)** o B2ats v2 (AMD); 200 $ di credito per 30 giorni. Dopo i 12 mesi «i servizi continuano e si addebitano»; per tenere i 12 mesi oltre i 30 giorni serve passare al pay-as-you-go | B2pts v2: 2 vCPU, 4 GB (dato non letto qui). B1s e B2ats v2: 1 GB, **troppo poco** | VM completa, Docker libero, nessun limite sui WebSocket letto. «Non blocca la produzione» | Italia Nord (Milano) esiste; **disponibilità di B2pts v2 non verificata** | **Carta** (non prepagata) e telefono | **Consigliato**, con avvisi sotto |
| **Hetzner Cloud** ([CX/CAX](https://www.hetzner.com/cloud/cost-optimized)) | A pagamento, a ore con tetto mensile, si cancella quando si vuole. CX23 (2 vCPU, 4 GB, 40 GB): da **5,99 €**; CAX11 (ARM): da 6,49 €; 20 TB di traffico in UE. Prezzi saliti più volte nel 2026 | come sopra | VM completa; WebSocket e Docker liberi | Norimberga, Falkenstein, Helsinki | carta o PayPal; a volte controllo del documento (non verificato) | **Riserva 1.** La pagina mostrava «currently unavailable» sui piani CX/CAX: non so se sia scorta esaurita o testo di modello; un'altra fonte parla di pulsante disattivato in settembre-ottobre 2026 |
| **OVHcloud VPS-1** ([pagina](https://www.ovhcloud.com/en/vps/)) | A pagamento, da 4,54 $ al mese (la pagina mostrava dollari); traffico illimitato, backup giornaliero delle 24 ore precedenti incluso | 2 vCore, 4 GB, 40 GB NVMe | VM completa | **Milano**: citato da un confronto italiano, **non confermato** sulla pagina | carta; controllo del documento possibile | **Riserva 2** |
| Netcup VPS 500 G12.5 ([pagina](https://www.netcup.com/en/server/vps)) | da 8,26 € al mese con **contratto di 12 mesi** (listino con IVA al 19% tedesca: 9,50 €); esiste la durata di 1 mese, più cara | 2 vCore, 4 GB, 64 GB (anche ARM) | VM completa | Vienna, Norimberga, Amsterdam | carta o SEPA | più cara di Hetzner e legata a un anno: scartata |
| Contabo | prezzo del piano piccolo **non letto** (la pagina non l'ha reso); piani da 4 vCPU e 8 GB visibili | — | VM completa | UE (Germania) | — | non valutata: nessun vantaggio provato sul prezzo; fama di macchine molto condivise (non verificata) |
| Aruba Cloud ([pagina](https://www.arubacloud.com/vps/)) | da 1,99 € (fascia Starter) o 6,29 € (standard) più IVA al mese; promozioni di 3 mesi, poi listino. **Configurazione dei piani non letta** | — | VM | **Italia** (Arezzo, Bergamo, Roma) | carta | possibile, dopo aver letto le specifiche; come riserva 3 |
| Scaleway ([blog dei prezzi](https://www.scaleway.com/en/blog/a-transparent-update-on-scaleway-pricing/)) | DEV1-M circa 14–15 € al mese; rialzi dal 1° giugno 2026 e dal 1° gennaio 2027 | DEV1-S e Stardust troppo piccoli | VM | Milano (una zona); **prezzi e istanze a Milano non verificati** | carta | cara per quanto dà |
| **Google Cloud e2-micro** ([pagina](https://cloud.google.com/free/docs/free-cloud-features)) | gratis senza scadenza, ma **1 GB**, **solo USA** (Oregon, Iowa, Carolina del Sud), **1 GB di traffico in uscita al mese** | 0,25 vCPU condivisa circa | VM | USA | carta | **Scartata**: la RAM non regge il server né la costruzione, il traffico è sotto il peso di pochi caricamenti del client |
| **AWS Free plan** ([documentazione](https://docs.aws.amazon.com/awsaccountbilling/latest/aboutv2/free-tier-plans.html)) | 100 $ di credito, fino a 200, **sei mesi**; poi **l'account si chiude** e i dati si cancellano dopo 90 giorni, salvo il passaggio al piano a pagamento | — | VM | Milano è una regione da attivare (non verificato) | le FAQ si contraddicono sulla carta | **Scartata**: semestre breve e chiusura automatica |
| **Fly.io** ([prezzi](https://fly.io/docs/about/pricing/)) | nessun livello gratuito. Macchina shared-cpu-2x da 2 GB: **13,39 $ al mese**, più volume a 0,15 $ al GB; serve la carta | — | niente VM: container; WebSocket sì; Caddy non servirebbe | Francoforte, Parigi, Amsterdam (Milano non verificata) | carta sempre | **Scartata**: più cara di un VPS e riscrive deploy/ |
| **Railway** ([prezzi](https://railway.com/pricing)) | piano gratuito: 0,5 GB di RAM, volume 0,5 GB; Hobby: 5 $ minimi più consumo | con 1 GB e un CPU il consumo supera il credito (calcolo mio dai prezzi per GB al secondo) | container | — | nessuna carta per il gratuito | **Scartata**: RAM del gratuito troppo bassa, a pagamento più cara di un VPS |
| **Render** ([documentazione](https://render.com/docs/free)) | gratuito: **si spegne dopo 15 minuti senza traffico**, **disco effimero** (SQLite perso a ogni riavvio), riavvii casuali | 512 MB | container | — | — | **Scartata** (già nel disegno di DE-1) |
| **Koyeb** ([prezzi](https://www.koyeb.com/pricing)) | istanza gratuita: 512 MB, **senza volumi**, scala a zero; i volumi stanno nel piano Pro da 29 $ al mese. Dettagli del gratuito da pagine del 2025 | 512 MB | container | Francoforte | — | **Scartata** |
| **PC di casa o Raspberry Pi** con tunnel | macchina già pagata o circa 80–120 € una tantum (stima mia); corrente poca. **Cloudflare Tunnel**: gratis, WebSocket sì ([FAQ aggiornata il 16 settembre 2026](https://developers.cloudflare.com/cloudflare-one/faq/cloudflare-tunnels-faq/)), ma il nome stabile richiede **un dominio sulla zona Cloudflare** (circa 10 € l'anno, non zero) e il tunnel «rapido» è solo per prove, con nome che cambia. **Tailscale Funnel**: nome `*.ts.net` stabile e senza dominio, ma in beta e con **limite di banda non configurabile** ([pagina, validata il 20 gennaio 2026](https://tailscale.com/docs/features/tailscale-funnel)); un utente misurò circa 1 Mbps (aneddoto, forum) | quanto si ha | sì, ma server Linux sempre acceso: il PC Windows del proprietario non è adatto | Italia | nessuna | — | **Solo come ultima riserva**: il server si spegne con la casa, i backup andrebbero fuori casa, e 1,5 MB di client a 1 Mbps sfiorano il tetto di 10 secondi della prova 5 |

## 3. Raccomandazione

**Azure free account con B2pts v2, in Italia Nord se disponibile** (altrimenti la regione europea più vicina, ad esempio Francia Centro o Germania Ovest-Centro).
Perché: l'unica via a costo zero per un anno con risorse sufficienti; le immagini restano ARM64 come già disegnato e provato per Oracle; nessuna regola di ripresa per
inattività come quella di Oracle; il fornitore dichiara che l'offerta si può usare in produzione.

**Avvisi, tutti da dire al proprietario prima di aprire il conto:**

1. **Scadenza a 12 mesi: i servizi continuano e si pagano.** Il piano è migrare prima, con backup e ripristino di DE-1d, su un VPS da circa 5–7 € (la riserva), o restare e pagare. Promemoria al mese 11.
2. **Per tenere i 12 mesi oltre i primi 30 giorni si passa al pay-as-you-go**, e da lì un errore di configurazione costa davvero. Si crea la VM **solo dalla pagina «servizi gratuiti»**, si imposta un **avviso di budget a 1 €**, e si controlla l'elenco delle risorse dopo la creazione. La protezione contro la spesa («la carta non verrà addebitata») vale nel primo mese.
3. **CPU «a credito» (serie B):** sotto carico continuo del Maestro la CPU può essere ridotta. La prova 2 e la 13 la misurano; se fallisce, passare alla riserva.
4. **La VM può non essere disponibile** nella regione (come per Oracle, ma qui è un rischio che non ho potuto verificare). Si prova una o due regioni europee, poi si passa alla riserva.
5. **Carta e telefono obbligatori** al conto (identità), come con Oracle.

**Riserva: Hetzner CX23** (x86-64) o, se le CX non si ordinano, CAX11 (ARM64, uguale a Azure): circa 6 € al mese più IVA, cancellabile in qualsiasi momento, nessuna scadenza.
Se la riserva è x86, DE-1e aggiunge la verifica dell'architettura (`amd64`) nella prova 1. Seconda riserva OVHcloud VPS-1.

## 4. Cosa cambia in DE-1 e in DE-1e (host raccomandato: Azure)

**Disegno ([de-1.md](de-1.md) §2).** Cambiano: «VM» (2 CPU ARM e 6 GB → 2 vCPU ARM e 4 GB); la regola di ripresa a 7 giorni (non si applica; resta il backup fuori dalla VM
come difesa); «IP riservato» → IP pubblico **statico** di Azure; regole di Oracle → **gruppo di sicurezza di rete** (NSG). Invariati: i due container, Caddy, DuckDNS,
SQLite e backup, rilascio e ritorno, il profilo `online`, il client. **Nessun file di `deploy/` va riscritto**; vanno ritoccati documenti e un paio di prove:

| Dove | Oggi (Oracle) | Con Azure |
|---|---|---|
| README, passo 2 «VM» | console Oracle, forma A1.Flex 2 OCPU 6 GB | portale Azure, pagina dei servizi gratuiti, **B2pts v2**, Ubuntu 24.04 arm64, disco Standard SSD, IP statico |
| README, utente e `.env` | `ubuntu@`, `BM_GRUPPO_BACKUP=ubuntu` | l'utente scelto alla creazione (`azureuser` di norma): cambiano tutti i comandi `ssh`, `scp`, `copia-backup.ps1 -Server` e `BM_GRUPPO_BACKUP`. Se Azure accetta `ubuntu` come nome, non cambia nulla (da provare) |
| README, «Firewall della VM» | le immagini Oracle hanno regole `iptables` che ammettono solo la 22 | le immagini Ubuntu di Azure **non** le hanno: a tenere chiuso il sito sono `BM_BIND=127.0.0.1` e l'NSG; Docker scavalca comunque ufw |
| README, passi 2 e 8 | Security List: solo 22, poi 80 e 443 | NSG: solo 22 dal proprio indirizzo, poi 80 e 443 da ovunque (la procedura creata dal portale può aprire la 22 a tutti: da stringere) |
| README, «Se Oracle riprende la VM» | VM fermata o persa | sostituire con «Fine dei 12 mesi» e «VM persa o spostata»: stessa procedura di ripristino |
| Memoria della costruzione | 6 GB | 4 GB: aggiungere un file di swap da 2 GB prima del primo rilascio (da decidere se in `installa.sh` o a mano) |
| `prova.py` | `git init -b` da correggere ([DC26](../../ca-plan.md#decisioni) (6)) | invariato: si corregge nel blocco DE che segue la scelta |

**Azioni del proprietario in DE-1e** (nuove, al posto di Oracle): (1) aprire l'Azure free account (carta, telefono); (2) impostare l'avviso di budget a 1 € e il promemoria del mese 11;
(3) creare la VM B2pts v2 dalla pagina dei servizi gratuiti, nella regione scelta, con chiave SSH e IP statico; (4) stringere l'NSG; (5) il resto come ora (DuckDNS, rilascio, account degli amici).
**Prove 1–13 di [deploy/README.md](../../../deploy/README.md#prove-di-de-1e):** invariate, con tre aggiunte: nella 1 l'architettura attesa resta `arm64` (con la riserva x86, `amd64`);
nella 13 la misura dei **crediti CPU rimasti** (metrica di Azure) durante il Maestro con più partite; nella 5 l'elenco delle porte controlla **anche l'NSG**, non solo `ss`.

**Documenti da aggiornare** (blocco DE successivo, non questo): [DP1](../../de-plan.md#decisioni) (nuova riga di decisione con le parole del proprietario), de-1.md §2 e §6, README di `deploy/`.
Se si sceglie la riserva Hetzner: stessi punti, con in più l'utente (`root` all'inizio: creare `ubuntu` con cloud-init) e il firewall del fornitore al posto dell'NSG.

## 5. Domande

1. **Provo Azure per primo?** Costo zero per 12 mesi, ma carta, telefono, pay-as-you-go dopo 30 giorni e scadenza da gestire. **Raccomando sì**, con avviso di budget a 1 € e promemoria al mese 11.
2. **Accetti la riserva a pagamento** (circa 6 € al mese più IVA, circa 85 € l'anno) se Azure non si apre o la B2pts v2 non c'è? **Raccomando sì**, solo in quel caso: D3 dice «zero se possibile», e un VPS fisso è più prevedibile di un periodo gratuito che scade.
3. **Un blocco DE di documenti prima di DE-1e** (README, de-1.md, riga di decisione, `prova.py`, swap) per l'host scelto? **Raccomando sì**: oggi il README parla di Oracle a ogni passo e il proprietario lo usa alla lettera.
4. **L'account Oracle**: lo lasci aperto per riprovare più avanti? **Raccomando sì**, senza costi; ma nessun lavoro lo aspetta.

## Non verificato

- Se la B2pts v2 sia ordinabile con un conto gratuito nuovo, in quale regione europea, con quanta memoria (4 GB è dato mio, non letto) e se `ubuntu` sia un nome utente ammesso.
- Cosa costi la B2pts v2 dopo i 12 mesi, e se IP statico e disco siano compresi nell'offerta gratuita.
- Se i piani CX/CAX di Hetzner siano davvero esauriti; prezzi in euro di OVHcloud (la pagina mostrava dollari); presenza di Milano per i VPS OVHcloud; prezzo e specifiche di Contabo e di Aruba; istanze di Scaleway a Milano.
- I termini di servizio dei fornitori sui giochi o sui processi sempre accesi **non sono stati letti per intero**: nei testi letti non ho trovato divieti, ma non è una lettura esaustiva.
- Il consumo reale del server (prova 3) e il tempo di costruzione su 2 vCPU e 4 GB: finché mancano, «4 GB» è una stima dal disegno, non una misura.
- Tailscale Funnel e i WebSocket: la pagina non ne parla; il limite di banda è senza cifra (1 Mbps è un aneddoto).
- Le pagine di Koyeb sul livello gratuito sono in parte del 2025; la ricerca non ha dato nulla del 2026.
