# DE — Scelta di un nuovo host

**Esito: proposta scritta il 4 dicembre 2026 e rivista lo stesso giorno, STOP: si attende il proprietario.** Solo lettura delle pagine dei fornitori e del repository; nessun account,
prova gratuita o acquisto. Piano: [de-plan.md](../../de-plan.md). Contesto: il 4 dicembre 2026 il proprietario non riesce a creare la VM su Oracle («probabilmente
cambieremo host»). Pagine lette il **4 dicembre 2026**, salvo dove è scritto altro.

**Correzione della revisione.** La prima stesura raccomandava Azure sulla base di «B2pts v2 = 4 GB», dato non letto e **sbagliato**: la pagina Microsoft della
[serie Bpsv2](https://learn.microsoft.com/en-us/azure/virtual-machines/sizes/general-purpose/bpsv2-series) dà Standard_B2pts_v2 = 2 vCPU e **1 GiB**, CPU di base 20% a credito.

## In breve

- **Nessun host gratuito soddisfa DE-1, tranne Oracle «Always Free»**, che il proprietario non riesce a ottenere. Le VM gratuite di Azure (tutte e tre da 1 GiB) e di Google
  (1 GB) non bastano; AWS finisce in sei mesi; le piattaforme di container gratuite perdono i dati o si spengono.
- **Raccomando un VPS a pagamento: Hetzner CAX11** (ARM, 2 vCPU, 4 GB, 40 GB), da circa **6,5 € al mese più IVA**; alternativa x86 CX23 (circa 6 €); seconda scelta OVHcloud VPS-1.
  Su Hetzner si paga a ore con tetto mensile e si cancella quando si vuole: nessun periodo gratuito che scade.
- **Oracle resta l'opzione a costo zero da riprovare** se il proprietario vuole restare a zero ([D3](../../product-roadmap.md#decisioni-del-proprietario)): il README e i test sono già scritti per Oracle.
- Il disegno di DE-1 regge. Cambiano le azioni del proprietario in DE-1e e alcune righe del [README di deploy](../../../deploy/README.md), non script né container.

## 1. Cosa chiede DE-1 alla macchina

| Requisito | Valore in DE-1 | Conseguenza |
|---|---|---|
| Memoria | `-Xmx1g`, container del server a 2 GB, Caddy 256 MB; consumo reale **non misurato** (prova 3); la costruzione avviene **sulla VM** (Maven e Node) | **almeno 4 GB** |
| CPU | 2; il Maestro decide a tempo, nessun tetto | 2 vCPU, meglio senza crediti |
| Disco | SQLite WAL, 14 backup, due immagini per rilascio, clone da circa 700 MB | persistente, almeno 40 GB |
| Programmi | Docker, Compose, Buildx, `sqlite3`, systemd, SSH, Ubuntu 24.04 | VM vera, non piattaforma di container |
| Rete | 80 e 443, WebSocket (STOMP su SockJS) di lunga durata, nome stabile (DuckDNS) | IP fisso |
| Architettura | immagini verificate per **arm64**; riferimenti multi-architettura; `package-lock.json` ha anche i binari `linux-x64-gnu` | x86-64 va bene, ma è da provare (prova 1) |

Oracle: «Out of host capacity» è una mancanza temporanea nella **regione di casa**, che non si cambia ([Always Free](https://docs.oracle.com/iaas/Content/FreeTier/resourceref.htm)).

## 2. Confronto

IVA esclusa. «Scartata» = non soddisfa un requisito.

| Host | Costo e fine del gratuito | Risorse | Esito |
|---|---|---|---|
| **Hetzner CAX11 / CX23** ([pagina](https://www.hetzner.com/cloud/cost-optimized)) | CAX11 da 6,49 €, CX23 da 5,99 €; a ore con tetto mensile, 20 TB di traffico in UE; prezzi saliti più volte nel 2026. Niente periodo gratuito | 2 vCPU, 4 GB, 40 GB NVMe; VM completa. Norimberga, Falkenstein, Helsinki. Carta o PayPal, a volte controllo del documento (non verificato) | **Raccomandata.** La pagina mostrava «currently unavailable» sui piani: scorta esaurita o testo di modello, non lo so; un'altra fonte parla di pulsante disattivato in settembre-ottobre 2026 |
| **OVHcloud VPS-1** ([pagina](https://www.ovhcloud.com/en/vps/)) | da 4,54 $ (la pagina mostrava dollari); traffico illimitato, backup delle 24 ore precedenti | 2 vCore, 4 GB, 40 GB NVMe. **Milano** citata da un confronto italiano, **non confermata** | **Seconda scelta** |
| Netcup VPS 500 ([pagina](https://www.netcup.com/en/server/vps)) | da 8,26 € con **contratto di 12 mesi** | 2 vCore, 4 GB, 64 GB | più cara e legata a un anno |
| Aruba Cloud ([pagina](https://www.arubacloud.com/vps/)) | da 1,99 € o 6,29 € al mese; promozioni di 3 mesi, poi listino | specifiche **non lette**; data center in Italia | da leggere, se serve l'Italia |
| Scaleway ([blog](https://www.scaleway.com/en/blog/a-transparent-update-on-scaleway-pricing/)) | DEV1-M circa 14–15 €; rialzi dal 1° giugno 2026 e dal 1° gennaio 2027 | Milano (una zona), istanze lì **non verificate** | cara per ciò che dà |
| Contabo | prezzo del piano piccolo **non letto** | — | non valutata |
| **Azure free account** ([FAQ](https://azure.microsoft.com/en-us/free/free-account-faq/), [Bpsv2](https://learn.microsoft.com/en-us/azure/virtual-machines/sizes/general-purpose/bpsv2-series)) | 12 mesi gratis, poi i servizi **continuano e si addebitano** | B1s, B2pts v2, B2ats v2: **1 GiB**, CPU di base 20% a credito | **Scartata**: 1 GiB |
| **Google e2-micro** ([pagina](https://cloud.google.com/free/docs/free-cloud-features)) | gratis senza scadenza | 1 GB, **solo USA**, 1 GB di traffico in uscita al mese | **Scartata** |
| **AWS Free plan** ([documentazione](https://docs.aws.amazon.com/awsaccountbilling/latest/aboutv2/free-tier-plans.html)) | 100–200 $ di credito per **sei mesi**, poi **l'account si chiude** (dati cancellati dopo 90 giorni) | — | **Scartata** |
| **Fly.io** ([prezzi](https://fly.io/docs/about/pricing/)) | nessun gratuito; 2 vCPU condivise e 2 GB: **13,39 $ al mese** più volume | container, non VM | **Scartata**: più cara di un VPS, riscrive `deploy/` |
| **Railway** ([prezzi](https://railway.com/pricing)) | gratuito: 0,5 GB di RAM; Hobby 5 $ più consumo | stima mia: con 1 GB di RAM il consumo supera il credito | **Scartata** |
| **Render** ([documentazione](https://render.com/docs/free)) | gratuito: **si spegne dopo 15 minuti**, **disco effimero** | 512 MB | **Scartata** |
| **Koyeb** ([prezzi](https://www.koyeb.com/pricing)) | gratuito: **senza volumi**, scala a zero (dettagli da pagine del 2025); volumi dal piano Pro, 29 $ | 512 MB | **Scartata** |
| **Casa (PC o Raspberry Pi) con tunnel** | Raspberry Pi circa 80–120 € una tantum (stima mia). Cloudflare Tunnel: gratis, WebSocket sì ([FAQ, 16 settembre 2026](https://developers.cloudflare.com/cloudflare-one/faq/cloudflare-tunnels-faq/)), ma il nome stabile vuole **un dominio** sulla zona Cloudflare. Tailscale Funnel: nome `*.ts.net`, beta, **banda limitata senza cifra** ([pagina, validata il 20 gennaio 2026](https://tailscale.com/docs/features/tailscale-funnel)) | server Linux sempre acceso | **Ultima riserva**: si spegne con la casa, backup da portare fuori casa, il client da 1,5 MB su banda ignota rischia il tetto di 10 secondi della prova 5 |

## 3. Raccomandazione

**Hetzner CAX11.** Perché: 4 GB e 2 vCPU senza crediti letti; ARM64, come le immagini che DE-1d ha già controllato (prova 1 invariata); costo piccolo e prevedibile
(circa 7,9 € al mese con IVA al 22%, aliquota non letta sulle pagine, quindi circa 95 € l'anno); cancellabile senza penali; nessuna scadenza da gestire. **CX23 (x86) è
equivalente** e costa 0,50 € in meno: cambia solo che le immagini `amd64` non sono mai state ispezionate (prova 1 attesa `amd64`; rischio basso: indici
multi-architettura, binari x64 nel lockfile, SQLite nativa nel jar) e che la prima esecuzione su x86 sarebbe la prova stessa. **Se le CAX non si ordinano, CX23; se nessuna, OVHcloud VPS-1.**

**Oracle da riprovare, a costo zero.** Con un tetto di tempo (una settimana): orari diversi, o una forma A1.Flex più piccola (ad esempio 1 OCPU e 4–6 GB). Che le forme più piccole trovino posto più facilmente è un'impressione dei forum, **non verificata**.
Se Oracle risponde, il README è già pronto. Attenzione: superare il limite A1 spegne le VM e le cancella dopo 30 giorni (documento Oracle sopra).

## 4. Cosa cambia con Hetzner CAX11

**Disegno.** «VM» → server Hetzner Cloud, 2 vCPU Ampere e 4 GB; «IP riservato» → IP del server (fisso finché esiste; per tenerlo se si ricrea serve un «Primary IP» separato, **a pagamento, non letto**);
Security List di Oracle → **Cloud Firewall** di Hetzner; la regola di ripresa a 7 giorni non c'è (resta il backup fuori dalla VM). Invariati: container, Caddy, DuckDNS, SQLite, backup, rilascio, ritorno, client.
Nessun file di `deploy/` va riscritto.

| Dove | Oggi (Oracle) | Con Hetzner |
|---|---|---|
| README, passo 2 | console Oracle, A1.Flex 2 OCPU 6 GB | console Hetzner: progetto, server CAX11, Ubuntu 24.04, chiave SSH, località UE |
| Utente e `.env` | `ubuntu@`, `BM_GRUPPO_BACKUP=ubuntu` | l'immagine dà `root`: si crea `ubuntu` con sudo e la stessa chiave al primo avvio (cloud-config nella console, da scrivere nel blocco di documenti) e si chiude `root` via SSH. Così **non cambia nessun comando** |
| «Firewall della VM» | regole `iptables` di Oracle che ammettono solo la 22 | l'immagine Ubuntu di Hetzner non le ha (da verificare): contano `BM_BIND=127.0.0.1` e il Cloud Firewall, che Docker non scavalca |
| Passi 2 e 8 | Security List: solo 22, poi 80 e 443 | Cloud Firewall: 22 dal proprio indirizzo, poi 80 e 443 da ovunque |
| «Se Oracle riprende la VM» | VM fermata o persa | «VM persa o spostata»: stessa procedura di ripristino |
| Memoria | 6 GB | 4 GB, nessuno swap di serie: file da 2 GB prima del primo rilascio (`installa.sh` o a mano) |
| Backup di Hetzner | — | opzionali a pagamento: non servono, c'è `backup.sh` più la copia sul PC |

**Azioni del proprietario in DE-1e:** (1) aprire l'account Hetzner (carta o PayPal, possibile controllo del documento); (2) creare il progetto e il server con chiave SSH e cloud-config; (3) configurare il Cloud Firewall;
(4) il resto come ora (DuckDNS, rilascio, account degli amici). **Prove 1–13 di [deploy/README.md](../../../deploy/README.md#prove-di-de-1e):** invariate; nella 1 l'architettura resta `arm64` (`amd64` con CX23);
nella 5 l'elenco delle porte controlla **anche il Cloud Firewall**; nella 13 il Maestro si misura anche sulla CPU condivisa (Hetzner: nessun sistema a crediti letto).
**Documenti da aggiornare** nel blocco DE successivo: riga di decisione per [DP1](../../de-plan.md#decisioni), de-1.md §2 e §6, README, correzione di `git init -b` in `prova.py` ([DC26](../../ca-plan.md#decisioni) (6)).

## 5. Domande

1. **Accetti circa 6,5 € al mese più IVA (circa 95 € l'anno con IVA)** per un VPS Hetzner? D3 dice «zero se possibile», e con 4 GB l'unica via a zero è Oracle. **Raccomando sì.**
2. **Riprovi Oracle per una settimana, in parallelo?** Il README è già pronto per Oracle; se funziona risparmi il costo. **Raccomando sì, con il tetto di una settimana**, senza aspettarla per decidere il resto.
3. **ARM (CAX11, circa 6,5 €) o x86 (CX23, circa 6 €)?** **Raccomando CAX11**, per le immagini già controllate.
4. **Un blocco DE di soli documenti prima di DE-1e** (README, de-1.md, decisione, `prova.py`, swap)? **Raccomando sì**, per l'host che scegli.

## Non verificato

- Se i piani CAX/CX di Hetzner siano davvero esauriti; prezzo di un Primary IP; se serva il controllo del documento; se l'immagine Ubuntu abbia già regole `iptables`.
- Prezzi in euro e presenza di Milano per OVHcloud; prezzo e specifiche di Contabo e Aruba; istanze di Scaleway a Milano; aliquota IVA.
- Termini di servizio dei fornitori su giochi e processi sempre accesi: **non letti per intero**; nei testi letti non ho trovato divieti.
- Il consumo reale del server (prova 3) e il tempo di costruzione su 2 vCPU e 4 GB: «4 GB» è una stima dal disegno.
- Tailscale Funnel e WebSocket (non citati dalla pagina); pagine Koyeb in parte del 2025; forme A1 più piccole di Oracle.

## Revisione della regia e decisione

4 dicembre 2026. La prima stesura (`43cb279b`) raccomandava Azure gratuito con un dato non letto: B2pts v2 ha 1 GiB, non 4
([pagina Bpsv2](https://learn.microsoft.com/en-us/azure/virtual-machines/sizes/general-purpose/bpsv2-series)). Il rapporto è stato
corretto in `c3e19206`. Il proprietario ha poi proposto di costruire l'immagine fuori dalla VM, per poter usare host più economici;
la regia ha raccomandato di misurare prima il server. Decisione ([DP8](../../de-plan.md#decisioni)): misura dopo CA-0f F4, poi
questa proposta si aggiorna e le domande 1–4 tornano al proprietario.
