# DE — Scelta di un nuovo host

**Esito: proposta aggiornata il 4 dicembre 2026 dopo la [misura del server](de-misura.md) ([DP8](../../de-plan.md#decisioni)), STOP: si attende il proprietario.** Solo lettura delle pagine dei
fornitori e del repository; nessun account, prova gratuita o acquisto. Piano: [de-plan.md](../../de-plan.md). Contesto: il 4 dicembre 2026 il proprietario non riesce a creare la VM su Oracle («probabilmente
cambieremo host»). Pagine lette il **4 dicembre 2026**, salvo dove è scritto altro. Storia: la prima stesura raccomandava Azure per un «4 GB» sbagliato (B2pts v2 ha 1 GiB, [Bpsv2](https://learn.microsoft.com/en-us/azure/virtual-machines/sizes/general-purpose/bpsv2-series)); la seconda Hetzner sul «4 GB» di DE-1, che la misura ha ridimensionato.

## In breve

- **Il «4 GB» veniva dalla costruzione sulla VM, non dal server.** Con l'immagine costruita fuori, **2 GB bastano con margine**; contano più **2 vCPU sostenute**. Macchine a crediti e da 1 GB restano fuori.
- **Un 2 GB credibile non costa meno di un 4 GB:** il più economico che ho trovato (IONOS, 1 vCore) costa circa 6 € al mese con IVA, e Hetzner dà **2 vCPU e 4 GB a 7,3 € con IVA**. Il risparmio sperato dalla misura **non c'è** sui VPS a pagamento; c'è solo su Oracle, se il proprietario riesce a ottenere una VM più piccola.
- **Costruire fuori dalla VM conviene comunque** (rilasci più veloci, VM piccola, niente Maven e Node sulla macchina di gioco), meglio con **GitHub Actions e GHCR** a costo zero.
- **Raccomando: Hetzner CX23 (x86, 2 vCPU, 4 GB) con immagine costruita da GitHub Actions**, circa **7,3 € al mese con IVA (circa 88 € l'anno)**; alternativa CAX11 (ARM, 7,9 €). **Oracle resta da riprovare a costo zero**, con una forma più piccola.

## 1. Requisiti dalla misura, non dal «almeno 4 GB»

Da [de-misura.md](de-misura.md) §5 e §7 (portatile Windows, senza Docker, tre partite al massimo: limiti dichiarati lì):

| Risorsa | Misura | Requisito |
|---|---|---|
| Memoria | server a riposo circa 400 MB, al massimo 552 MB con `-Xmx1g`; con `-Xms64m -Xmx256m` e GC seriale 256 MB a riposo, 403 MB al massimo | **2 GB: ampio margine** (`-Xmx384m`, `mem_limit` 768 MB). **1 GB: solo con impostazioni piccole e swap, senza margine** |
| CPU | avvio circa 40 s di CPU; una partita col Maestro circa 2–3% di un core (stima); regge su **2 vCPU**, a fatica su 1; con 0,55 core la mediana delle decisioni supera il tetto di 800 ms | **2 vCPU sostenute**; macchine a crediti (serie B, e2-micro) **escluse** |
| Uscita | prima visita 2,9 MB gzip; dopo un rilascio circa 0,4 MB | tetti di traffico non un problema (cento primi caricamenti circa 294 MB) |
| Disco, rete, programmi | come in [DE-1](de-1.md) §2: SQLite WAL, backup, Docker, 80 e 443, WebSocket | invariati |

**1 GB ha ancora senso?** No sui VPS a pagamento: margine zero e di solito 1 vCPU, per un risparmio di pochi euro. Solo su Oracle, dove è gratis, ha senso provare una forma piccola.

## 2. Dove si costruisce l'immagine

Oggi `rilascia.sh` fa `docker build` sulla VM da un commit di `main` ([deploy/README.md](../../../deploy/README.md#rilascio)); è il passo che chiede 4 GB e diversi minuti. Alternative:

| Dove | Cosa serve al proprietario | Costo | Rischi |
|---|---|---|---|
| **GitHub Actions + GHCR** | il commit pushato (già nel metodo); un file di workflow nel repository (lo scrive un blocco DE); sulla VM `docker pull`. **Repository pubblico: nessun segreto sulla VM.** Privato: pacchetto privato e un **token «classic» con `read:packages`** sulla VM ([docs GHCR](https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-container-registry): solo token classic, non limitabile a un repository) | **zero**: Actions standard gratis e illimitate nei repository pubblici; nei privati attinge ai 12 $ di calcolo mensili del piano Free ([docs](https://docs.github.com/en/billing/concepts/product-billing/github-actions)); GHCR: «storage e banda sono al momento gratis», con preavviso di un mese per cambiarlo ([docs](https://docs.github.com/en/billing/concepts/product-billing/github-packages)) | se GHCR diventasse a quota: il piano Free ha 500 MB e 1 GB di traffico al mese, e le due immagini (stima mia: circa 350 MB) ne riempiono una; il token vive a lungo sulla VM; se GitHub è giù non si rilascia |
| **PC del proprietario + `docker save` / `docker load` via SSH** | Docker sul PC (oggi **non c'è**); a ogni rilascio un comando che costruisce e carica (stima mia: 150–250 MB compressi in upload da casa) | zero | passi a mano a ogni rilascio; il PC deve essere acceso e con buona linea; nessun segreto nuovo sulla VM; non cambia col repository privato |
| **Sulla VM** (come oggi) | niente di nuovo | zero | VM da **4 GB**, più lenta, picco di memoria e CPU sulla macchina di gioco |

**Cosa cambia in DE-1d** (rilascio e ritorno): solo il passo di costruzione. `rilascia.sh` sostituisce `docker build` con `docker pull` (o `load`) e ricolloca l'etichetta `bm-server:<commit>` e `bm-web:<commit>` in locale; il resto
(backup prima e a server fermo, controllo delle partite, nomi col commit, `pull_policy: never`, ritorno con `torna.sh` sulle immagini già presenti, `--ripristina-backup`) **non cambia**. Si aggiunge un controllo «l'immagine di quel commit esiste ed è del workflow riuscito». Il ritorno a una versione ancora in locale è un riavvio come oggi; più indietro serve di nuovo `pull`.

**ARM o x86.** I runner di GitHub hanno **ARM nativo** (`ubuntu-24.04-arm`) sia per i repository pubblici (4 CPU, gratis) sia per i privati (2 CPU, dal credito del piano) ([docs](https://docs.github.com/en/actions/reference/runners/github-hosted-runners)): per un host ARM (CAX11, Oracle A1) nessuna costruzione incrociata. Dal PC Windows, invece, un host ARM chiede `buildx` con QEMU; il jar non dipende dall'architettura, ma gli stadi di costruzione dei due Dockerfile oggi non hanno `FROM --platform=$BUILDPLATFORM`, quindi Maven e Node girerebbero emulati (lentissimi): un ritocco da fare solo se si sceglie quella via con un host ARM. Host x86 e runner x86: nessuna differenza, e le immagini `amd64` non sono mai state ispezionate da DE-1d (la costruzione in Actions è la prima prova; binari `linux-x64-gnu` già nel `package-lock.json`).

## 3. Confronto degli host

IVA al 22%, aliquota italiana **non letta sulle pagine** (la prima cifra è quella delle pagine, IVA esclusa salvo dove detto). «Sostenute» = non a crediti; dichiarazione del fornitore non verificata.

| Host | Risorse | Costo al mese | Traffico, regione, accesso | Esito |
|---|---|---|---|---|
| **Hetzner CX23** ([pagina](https://www.hetzner.com/cloud/cost-optimized)) | x86, 2 vCPU, 4 GB, 40 GB NVMe | da 5,99 € → **7,31 € con IVA** | 20 TB; Norimberga, Falkenstein, Helsinki; carta o PayPal; a ore, cancellabile | **Raccomandata.** La pagina mostrava «currently unavailable»: scorta esaurita o testo di modello, non so |
| Hetzner CAX11 (stessa pagina) | ARM, 2 vCPU, 4 GB, 40 GB | da 6,49 € → 7,92 € | come sopra | alternativa; stesso dubbio di disponibilità |
| OVHcloud VPS-1 ([pagina](https://www.ovhcloud.com/en/vps/)) | 2 vCore, 4 GB, 40 GB NVMe | da 4,54 $ (pagina in dollari; da convertire al carrello) | traffico illimitato a 500 Mbps; Milano citata da un confronto, **non confermata**; possibile controllo del documento | **seconda scelta** |
| IONOS VPS S ([pagina](https://www.ionos.it/server/vps)) | **1 vCore**, 2 GB, 60 GB NVMe | 2 € per 3 mesi, poi 5 € → 6,10 € con IVA; attivazione 10 € | rimborso entro 30 giorni; traffico e sede non letti | il 2 GB più economico, ma **1 vCore** e non meno caro di Hetzner |
| IONOS VPS M | 2 vCore, 4 GB, 120 GB | 4 € per 3 mesi, poi 12 € | come sopra | più cara di Hetzner |
| Scaleway DEV1-S ([blog](https://www.scaleway.com/en/blog/a-transparent-update-on-scaleway-pricing/)) | specifiche non lette (2 GB, a memoria) | 0,00898 €/h → circa 6,6 € → 8 € con IVA; rialzo dal 1° gennaio 2027 | Milano (una zona), istanze lì **non verificate** | nessun vantaggio |
| Contabo Cloud VPS 4 ([pagina](https://contabo.com/en/vps/)) | 4 vCPU, 8 GB, 100 GB | 4,40 € per i primi 24 mesi, 5,50 € a listino (lettura della pagina incerta) | Germania; traffico non letto; **CPU condivisa, qualità non verificata** | la più RAM per euro, ma contratto lungo e CPU incerta |
| Netcup VPS 500 ([pagina](https://www.netcup.com/en/server/vps)), Aruba ([pagina](https://www.arubacloud.com/vps/)) | 2 vCore, 4 GB / specifiche non lette | 8,26 € con 12 mesi di contratto / da 1,99 e 6,29 € | Aruba in Italia | non più convenienti di Hetzner |
| Oracle Always Free ([docs](https://docs.oracle.com/iaas/Content/FreeTier/resourceref.htm)) | A1.Flex fino a 4 OCPU e 24 GB | **zero** | 10 TB; Italy North | **da riprovare**, vedi §4 |
| Azure free, Google e2-micro, AWS free, Fly.io, Railway, Render, Koyeb, casa con tunnel | come nelle stesure precedenti (1 GiB o crediti, sei mesi, dischi effimeri, 13 $ al mese, ecc.) | — | — | scartate: la misura non le salva (la RAM non è più il problema, la CPU e la durata sì) |

## 4. Raccomandazione

**Un solo host: Hetzner CX23, con l'immagine costruita da GitHub Actions.** Perché: 2 vCPU senza crediti dichiarati, 4 GB che lasciano margine anche col solo server, prezzo piccolo e prevedibile, cancellazione senza penali, nessuna scadenza.
x86 e non ARM perché con Actions l'architettura è indifferente e CX23 costa 0,50 € in meno; **se la CX23 non si ordina, CAX11** (ARM, immagini costruite col runner ARM). Seconda riserva OVHcloud VPS-1.
I 4 GB non si sfruttano per la costruzione: restano margine; i valori di DE-1d (`-Xmx1g`, `mem_limit: 2g`) vanno bene o si abbassano (`-Xmx512m`) senza urgenza.

**Costo per il proprietario:** circa 7,3 € al mese con IVA (circa 88 € l'anno). Se si vuole restare a zero **non** c'è alternativa a pagamento più economica dei 6 € e un ritocco: l'unica via è Oracle.

**Oracle, a costo zero e in parallelo.** Provare per una settimana una forma A1.Flex **più piccola**, che con la misura basta: 1 OCPU e 2–6 GB per cominciare (1 vCPU sostenuta regge per pochi amici, con l'avvertenza della misura), o 2 OCPU e 2–4 GB. Che le forme piccole trovino posto più facilmente è un'impressione dei forum, **non verificata**; Oracle dice che «Out of host capacity» è temporaneo e legato alla regione di casa. Non conviene la forma AMD Micro (1 GB, un ottavo di OCPU). Se Oracle risponde, il README è già pronto; attenzione: superare il limite A1 spegne le VM e le cancella dopo 30 giorni (docs Oracle).

## 5. Cosa cambia con Hetzner CX23 e la costruzione in GitHub

**Disegno.** «VM Oracle» → server Hetzner Cloud; «IP riservato» → IP del server (fisso finché esiste; **Primary IP** separato per tenerlo se si ricrea: a pagamento, non letto); Security List → **Cloud Firewall**; regola di ripresa a 7 giorni: non c'è. **Costruzione:** workflow di GitHub (stadio di costruzione già in `deploy/`) e `docker pull` sulla VM.

| Dove | Oggi (Oracle, costruzione sulla VM) | Con Hetzner e GitHub |
|---|---|---|
| README, passo 2 | console Oracle, A1.Flex 2 OCPU 6 GB | console Hetzner: server CX23, Ubuntu 24.04, chiave SSH, località UE |
| Utente | `ubuntu@`, `BM_GRUPPO_BACKUP=ubuntu` | l'immagine dà `root`: `ubuntu` con sudo e la stessa chiave si crea con **cloud-config** nella console (testo da scrivere nel blocco di documenti); si chiude `root`. Nessun comando cambia |
| «Firewall della VM» | regole `iptables` di Oracle (22) | l'immagine Ubuntu di Hetzner non le ha (da verificare): `BM_BIND=127.0.0.1` e il Cloud Firewall, che Docker non scavalca |
| Passi 2 e 8 | Security List: 22, poi 80 e 443 | Cloud Firewall: 22 dal proprio indirizzo, poi 80 e 443 |
| Rilascio (§ «Rilascio») | `docker build` da `git archive` | `docker pull ghcr.io/<proprietario>/bm-…:<commit>` e ricollocazione dell'etichetta; resto uguale |
| Segreti sulla VM | chiave di sola lettura per git | invariata; con repository privato in più il token `read:packages` |
| Memoria | 6 GB, swap non prevista | 4 GB: niente costruzione sulla VM, swap da 1–2 GB facoltativa |
| `-Xmx` e `mem_limit` | fissi (`1g`, `2g`) | invariati su 4 GB; **parametri** solo se si scende a 2 GB (blocco DE, [de-misura.md](de-misura.md) §7) |

**Azioni del proprietario in DE-1e:** (1) aprire l'account Hetzner (carta o PayPal, possibile controllo del documento); (2) creare il server con chiave SSH e cloud-config, e il Cloud Firewall; (3) pushare `main` e verificare il workflow; (4) DuckDNS e il resto come ora.
**Prove 1–13 di [deploy/README.md](../../../deploy/README.md#prove-di-de-1e):** la 1 attende `amd64` (con CAX11 `arm64`); la 3 ripete la misura con `docker stats` e il carico di de-misura; la 5 controlla anche il Cloud Firewall; nella 10 il rilascio usa l'immagine di Actions.
**Documenti da aggiornare** nel blocco DE successivo: riga di decisione per [DP1](../../de-plan.md#decisioni), de-1.md §2 e §6, README, `git init -b` in `prova.py` ([DC26](../../ca-plan.md#decisioni) (6)), il workflow e il passo `pull` in `rilascia.sh`.

## 6. Scelte per il proprietario

1. **Host e spesa.** (a) **Hetzner CX23, circa 7,3 € al mese con IVA** (circa 88 € l'anno); (b) CAX11 ARM, 7,9 €; (c) restare a zero e provare solo Oracle. **Raccomando (a).**
2. **Oracle in parallelo?** (a) sì, per una settimana, con una forma più piccola (1 OCPU e 2–6 GB), e se risponde si rinuncia al VPS; (b) no. **Raccomando (a)**: non costa niente e il README è già pronto, ma non aspettare Oracle per preparare il resto.
3. **Dove si costruisce l'immagine.** (a) **GitHub Actions e GHCR**, gratis; (b) sul PC con `docker save`, serve Docker; (c) sulla VM come oggi (4 GB). **Raccomando (a).**
4. **Quando il repository diventa privato** ([DP2](../../de-plan.md#decisioni) (3)). (a) **dopo le prove di DE-1e e prima degli inviti**: fino ad allora immagini pubbliche, poi pacchetto privato e un token `read:packages` sulla VM, passo documentato dal blocco DE; (b) già prima del primo rilascio, token da subito. **Raccomando (a)**, e si vede lo stesso se GHCR diventa a quota.

## Non verificato

- Se i piani CX/CAX di Hetzner siano davvero esauriti; prezzo di un Primary IP; se serva il controllo del documento; se l'immagine Ubuntu abbia già regole `iptables`.
- Prezzi in euro e presenza di Milano per OVHcloud; traffico e sede di IONOS e Contabo; specifiche di Scaleway e Aruba; l'aliquota IVA; se «CPU sostenuta» valga davvero per CX23 e CAX11.
- Il peso delle immagini (stima 350 MB per le due) e il tempo di costruzione in Actions: non misurati, Docker non c'è sulla macchina della regia.
- Se GHCR resterà gratuito (la pagina dice «al momento», con preavviso di un mese); la durata di un rilascio con `pull` su una linea reale.
- I termini di servizio dei fornitori su giochi e processi sempre accesi **non sono stati letti per intero**; nei testi letti non ho trovato divieti.
- Forme A1 piccole di Oracle e capacità per Italy North; forum, non fonti.
- Tutti i limiti della misura ([de-misura.md](de-misura.md) «Non verificato»): niente Docker, tre partite al massimo, un core del portatile più veloce di un vCPU economico.

## Revisione della regia e decisione

4 dicembre 2026. La prima stesura (`43cb279b`) raccomandava Azure gratuito con un dato non letto: B2pts v2 ha 1 GiB, non 4
([pagina Bpsv2](https://learn.microsoft.com/en-us/azure/virtual-machines/sizes/general-purpose/bpsv2-series)). Il rapporto è stato
corretto in `c3e19206`. Il proprietario ha poi proposto di costruire l'immagine fuori dalla VM, per poter usare host più economici;
la regia ha raccomandato di misurare prima il server. Decisione ([DP8](../../de-plan.md#decisioni)): misura dopo CA-0f F4, poi
questa proposta si aggiorna e le domande 1–4 tornano al proprietario.

## Revisione della regia dopo la misura

4 dicembre 2026, sul commit `93e8e3b1`. La proposta usa i numeri di [de-misura.md](de-misura.md) senza forzarli, e dice chiaro il punto
che conta: **sui VPS a pagamento la misura non fa risparmiare**, perché un 2 GB credibile non costa meno di un 4 GB con 2 vCPU; il
risparmio vero c'è solo se Oracle dà una forma piccola. La sezione precedente di revisione, tolta nella riscrittura, è ripristinata sopra.

- **Scelta 3, dove si costruisce.** Con un 4 GB la costruzione sulla VM (c) è già scritta e provata in DE-1d e non chiede un blocco
  nuovo, ma non è mai stata provata su 2 vCPU con il server acceso accanto. GitHub Actions (a) chiede un blocco DE breve (il workflow, il
  `pull` in `rilascia.sh`, il controllo dell'immagine), che può girare mentre il proprietario apre l'account; in cambio libera la VM e
  rende usabile anche una forma Oracle da 2 GB. La regia concorda con (a); (c) resta la riserva se il blocco tardasse.
- **Disponibilità di CX23.** La pagina diceva «currently unavailable»: si vede solo al momento dell'ordine. La riserva CAX11 funziona solo
  con (a) o (c), perché dal PC Windows un'immagine ARM richiederebbe l'emulazione.
- **Prezzi con IVA** calcolati dall'esecutore al 22 %: per un privato in Italia è l'aliquota che si paga, ma conta la cifra del carrello.
