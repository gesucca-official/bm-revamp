# Istanza privata: installazione e uso

Per il proprietario. Scritto con DE-1d ([piano](../docs/de-plan.md), [rapporto](../docs/reports/de/de-1d.md)); **nulla di questo è ancora girato su
una VM**: le prove sono in [fondo](#prove-di-de-1e). I valori fra `<>` sono segnaposto: nomi veri, indirizzi e chiavi non entrano nel repository.

## Cosa c'è

| File | A cosa serve |
|---|---|
| `server.Dockerfile`, `web.Dockerfile` (e `.dockerignore`) | le due immagini, costruite sulla VM da un commit di `main` |
| `compose.yml`, `Caddyfile`, `.env.example` | i due container, HTTPS e inoltro, la configurazione |
| `installa.sh` | cartelle e timer del backup, una volta |
| `rilascia.sh`, `torna.sh` | mettere in servizio un commit; tornare alla versione precedente |
| `backup.sh`, `ripristina.sh`, `copia-backup.ps1` | copie, prova di ripristino, copia sul PC |
| `account.sh` | creare un account o cambiarne la password |
| `lib.sh`, `systemd/`, `prove/prova.py` | funzioni comuni; timer; prova della logica (`python deploy/prove/prova.py`, senza Docker) |

Sulla VM: il clone in `/opt/bm/repo` (di root), tutto il resto in `/var/lib/bm`:

| Cartella | Contenuto |
|---|---|
| `dati/` | `bm.sqlite` e `bm.sqlite.match-recovery`, dell'utente 10001 (quello del server nel container) |
| `backup/` | archivi `bm-<tipo>-<data>.tar.gz` con la loro impronta; `FALLITO` se l'ultimo backup non è riuscito |
| `rilasci/` | commit in servizio e, per ogni commit, compose, schema, precedente e backup di prima |
| `accantonati/` | i dati sostituiti da un ripristino: **non si cancellano da soli** |
| `lavoro/`, `log/` | cartelle temporanee; log degli script (mai password) |

Un solo script alla volta (blocco). Tutti si lanciano con `sudo`; `--dry-run` controlla senza cambiare (`installa`, `rilascia`, `torna`);
`ripristina.sh` senza opzioni lavora solo su una copia.

## Prima installazione

**Sistema: Ubuntu 24.04 (arm64).** Docker, Compose, Buildx, `sqlite3` e gli aggiornamenti di sicurezza sono nei suoi archivi; Oracle Linux
propone Podman, non Docker, e SELinux chiederebbe etichette sul volume dei dati.

### 1. Chiave SSH (sul PC)

```powershell
ssh-keygen -t ed25519 -f "$env:USERPROFILE\.ssh\bm_vm"
```

Con una passphrase. Serve la parte pubblica (`bm_vm.pub`) al passo 2.

### 2. VM (console Oracle)

1. Creare un'istanza: immagine **Canonical Ubuntu 24.04**, forma **VM.Standard.A1.Flex**, **2 OCPU e 6 GB**, chiave pubblica del passo 1. Se non c'è
   posto, riprovare più tardi: non scegliere una forma a pagamento.
2. Assegnarle un **IP pubblico riservato** (resta anche se la VM si ricrea).
3. Regole di rete (Security List o Network Security Group) in ingresso: **solo TCP 22**, se possibile dal proprio indirizzo. 80 e 443 si aprono al
   [passo 8](#8-aprire-al-pubblico).

### 3. Accesso e pacchetti (sulla VM)

```powershell
ssh -i "$env:USERPROFILE\.ssh\bm_vm" ubuntu@<IP>
```

```sh
sudo apt update && sudo apt full-upgrade -y
sudo apt install -y docker.io docker-compose-v2 docker-buildx sqlite3 git curl
echo '{"live-restore": true}' | sudo tee /etc/docker/daemon.json && sudo systemctl restart docker
sudo reboot
```

`live-restore` tiene vivi i container quando un aggiornamento riavvia Docker. Il file non deve già esistere (`cat /etc/docker/daemon.json`): se
c'è, aggiungere la voce a mano. Controllare che SSH rifiuti le password: `sudo sshd -T | grep -i passwordauthentication` deve dire `no`.

**Firewall della VM.** Le immagini Ubuntu di Oracle hanno regole iptables che ammettono solo la 22. **Non serve aprirvi 80 e 443, e quelle regole
non le chiudono:** Docker inserisce le proprie per le porte che pubblica. Ciò che tiene chiuso il sito prima delle prove sono `BM_BIND=127.0.0.1` e le
regole di Oracle. Non salvare le regole con `netfilter-persistent save` a Docker acceso.

### 4. Chiave di sola lettura per il repository (sulla VM)

```sh
sudo ssh-keygen -t ed25519 -N '' -C bm-vm -f /root/.ssh/bm_deploy
sudo cat /root/.ssh/bm_deploy.pub
```

Su GitHub: Settings → Deploy keys → Add deploy key, incollare la riga, **senza** «Allow write access». Vale già col repository pubblico, così renderlo
privato non cambia nulla. Poi:

```sh
sudo mkdir -p /opt/bm
sudo env GIT_SSH_COMMAND='ssh -i /root/.ssh/bm_deploy -o IdentitiesOnly=yes' git clone --no-checkout git@github.com:<proprietario>/<repository>.git /opt/bm/repo
sudo git -C /opt/bm/repo config core.sshCommand 'ssh -i /root/.ssh/bm_deploy -o IdentitiesOnly=yes'
sudo git -C /opt/bm/repo sparse-checkout set deploy
sudo git -C /opt/bm/repo checkout main
```

Al primo collegamento confrontare l'impronta con quella pubblicata da GitHub. Sul disco restano solo `deploy/` e i file della radice; la storia occupa
circa 700 MB.

**Aggiornare gli script** (quando cambia `deploy/`; un rilascio non lo fa da sé): `sudo git -C /opt/bm/repo pull --ff-only`.

### 5. DuckDNS

Creare il nome su duckdns.org e scrivervi l'IP riservato. L'IP non cambia: niente aggiornamento automatico e **nessun token sulla VM**.

### 6. Configurazione e primo rilascio

```sh
sudo cp /opt/bm/repo/deploy/.env.example /opt/bm/repo/deploy/.env      # già pronto per la prova dal tunnel
sudo /opt/bm/repo/deploy/installa.sh
sudo /opt/bm/repo/deploy/rilascia.sh --dry-run <commit>
sudo /opt/bm/repo/deploy/rilascia.sh <commit>
```

`<commit>` deve essere su `origin/main`, quindi **pushato**. La prima costruzione scarica tutto: diversi minuti. Meglio dentro `tmux`.

### 7. Prova dal tunnel, a porte chiuse

Dal PC, lasciando aperta la finestra:

```powershell
ssh -i "$env:USERPROFILE\.ssh\bm_vm" -N -L 8081:127.0.0.1:80 ubuntu@<IP>
```

Aprire `http://localhost:8081`. Con un account creato [così](#account) si prova tutto tranne HTTPS.

**`BM_PUBLIC_ORIGIN`** è l'unico indirizzo da cui il server accetta il WebSocket, ed è quello **scritto nella barra del browser**. Nel tunnel il browser sta
su `http://localhost:8081`, quindi vale quello; con un'altra porta locale va cambiata anche lì (poi rilanciare `rilascia.sh` con lo stesso commit).
Se non coincide, l'accesso passa ma il tavolo non si collega.

### 8. Aprire al pubblico

Dopo le prove 1–3 [sotto](#prove-di-de-1e):

1. in `.env`: `BM_SITE=<nome>.duckdns.org`, `BM_PUBLIC_ORIGIN=https://<nome>.duckdns.org`, `BM_BIND=0.0.0.0`;
2. regole di Oracle: ingresso TCP 80 e 443 da ovunque (la 80 serve al certificato e al rinvio a HTTPS);
3. `sudo /opt/bm/repo/deploy/rilascia.sh <stesso commit>`: i container si ricreano con la nuova configurazione, i dati restano.

Se dice che HTTPS non risponde ancora: `sudo docker logs --tail 50 bm-web`.

## Rilascio

```sh
sudo /opt/bm/repo/deploy/rilascia.sh <commit>
```

Dal PC: `ssh -i … ubuntu@<IP> sudo /opt/bm/repo/deploy/rilascia.sh <commit>`. Controlla il commit, rifiuta se si gioca, fa un backup, costruisce **col sito acceso**,
ricontrolla le partite, ferma, fa un secondo backup a server fermo (è quello a cui si torna), avvia, controlla. Se la versione nuova non risponde
rimette la precedente e **lo dice** («tornato alla versione precedente»). Il sito è fermo circa per il tempo di avvio del server.

- **Partite in corso:** rifiuta. `--force` le chiude in pareggio. La lettura è quella del server (`LOG004_MATCH_REGISTRY` senza esito).
- **Il solo caso in cui non torna da solo:** il database è migrato, il server nuovo risponde ma Caddy no. L'istanza resta ferma e lo script scrive il comando.
- Il dettaglio è in `/var/lib/bm/log/`.

## Ritorno

```sh
sudo /opt/bm/repo/deploy/torna.sh --dry-run
sudo /opt/bm/repo/deploy/torna.sh
```

I dati restano. **Se in mezzo c'è stata una migrazione** il vecchio server rifiuta il database e lo script si ferma: con `--ripristina-backup` rimette il backup
fatto al cambio di versione, e **account, mazzi e partite venuti dopo si perdono** (restano in `accantonati/`). Un commit più vecchio di quello
precedente si rimette con `rilascia.sh`, se lo schema lo permette.

## Backup

Ogni notte alle 03:30 UTC: prima la cartella di recupero, poi SQLite, con l'utente del server; controllo di integrità; 14 copie notturne. Le altre (prima di
un rilascio, di un cambio, di un ritorno, di un ripristino, manuali) non si cancellano da sole.

```sh
sudo /opt/bm/repo/deploy/backup.sh manuale
systemctl list-timers bm-backup.timer ; systemctl --failed ; sudo journalctl -u bm-backup -n 30
```

**Copia sul PC** (dalla radice del repository, anche come attività pianificata; con una passphrase serve `ssh-agent`):

```powershell
./deploy/copia-backup.ps1 -Server ubuntu@<IP> -Destinazione D:\bm-backup -Chiave "$env:USERPROFILE\.ssh\bm_vm"
```

Controlla le impronte, non cancella nulla, esce con errore se il backup notturno è fallito o è vecchio di oltre 36 ore. Gli archivi contengono le impronte
delle password e le partite: tenerli in una cartella privata, fuori dal repository.

## Ripristino

```sh
ls /var/lib/bm/backup
sudo /opt/bm/repo/deploy/ripristina.sh /var/lib/bm/backup/<archivio>                   # solo su una copia
sudo /opt/bm/repo/deploy/ripristina.sh --sui-dati-vivi /var/lib/bm/backup/<archivio>   # dopo la stessa prova, sul vero
```

La prova controlla l'impronta, i nomi, l'integrità e lo schema, e avvia il server su quella copia, senza rete. Sui dati vivi fa prima un backup; quelli sostituiti
finiscono in `accantonati/`. Se il server non parte rimette tutto com'era. Se i dati vivi sono illeggibili serve `--force`.

## Account

```powershell
ssh -t -i "$env:USERPROFILE\.ssh\bm_vm" ubuntu@<IP> sudo /opt/bm/repo/deploy/account.sh crea <nome>
```

`password <nome>` al posto di `crea <nome>` ne cambia la password. La password compare **una sola volta**, sul terminale: senza `-t` lo script rifiuta, così non
finisce in un file. Consegnarla per un canale privato e chiudere la finestra. Si può fare a partite in corso. [Dettagli](../docs/setup.md).

## Spazio

Ogni rilascio lascia due immagini. Le versioni in servizio e precedente servono: `sudo cat /var/lib/bm/rilasci/attuale` e `/var/lib/bm/rilasci/<commit>/precedente`.

```sh
df -h / ; sudo docker image ls ; sudo docker system df
sudo docker image rm bm-server:<commit vecchio> bm-web:<commit vecchio>
sudo docker builder prune
```

Mai `docker system prune -a` né `docker volume prune`: il primo toglie la versione precedente, il secondo può togliere i certificati. `accantonati/` e i backup non
notturni si tolgono a mano, uno per uno, dopo averli copiati sul PC.

## Se Oracle riprende la VM

Oracle può fermare le VM gratuite inattive (sotto il 20% di CPU, rete e memoria per 7 giorni).

- **Solo fermata:** riavviarla dalla console. I container ripartono da soli, i dati sono sul disco, le partite interrotte diventano pareggi.
- **Persa:** nuova VM con lo stesso IP riservato, [passi 3–6](#prima-installazione) con una nuova chiave di sola lettura, `.env` pubblico, `rilascia.sh` dello stesso commit, poi dal PC

  ```powershell
  scp -i "$env:USERPROFILE\.ssh\bm_vm" D:\bm-backup\<archivio> D:\bm-backup\<archivio>.sha256 ubuntu@<IP>:/tmp/
  ```

  e sulla VM `sudo mv /tmp/<archivio>* /var/lib/bm/backup/`, `ripristina.sh`, `ripristina.sh --sui-dati-vivi`. Si perde ciò che è venuto dopo l'ultima copia sul PC:
  **la difesa vera è lanciare spesso `copia-backup.ps1`**.

## Prove di DE-1e

Ogni prova lascia l'evidenza indicata, senza indirizzi, nomi o password.

| # | Prova | Come | Evidenza |
|---|---|---|---|
| 1 | Immagini su ARM64 | primo `rilascia.sh`; `docker image inspect -f '{{.Architecture}} {{.Config.User}}'` | log del rilascio, `arm64`, `10001:10001`, tempo di costruzione |
| 2 | Avvio, memoria, strumenti | `docker ps` (healthy), `docker stats --no-stream`, tempo di avvio; `account.sh` | righe dei comandi; SQLite nativa e `/tmp` provati dall'account creato |
| 3 | Gioco dal tunnel | accesso, quick contro Maestro, riavvio a partita in corso (pareggio), export; console del browser | catture, nessuna violazione della CSP, WebSocket e non ripiego |
| 4 | Caddy | [comandi](#comandi-della-prova-4), da fuori | codici di risposta e intestazioni |
| 5 | Porte | da fuori: solo 22, 80, 443; 8080 e 2019 chiuse; `sudo ss -ltnp`. Prima del passo 8 anche 80 e 443 chiuse | elenco delle porte |
| 6 | Accessi ripetuti e registrazione | password sbagliate (attesa crescente), origine estranea, `POST /rest/sign-up/...` | tempi e codici |
| 7 | Utente dei file | `sudo ls -ln /var/lib/bm/dati` dopo backup e account, a server acceso e spento | proprietario 10001 anche su `-wal` e `-shm` |
| 8 | Backup | `sudo systemctl start bm-backup`; poi uno fatto fallire (nome di `.env` sbagliato) | `FALLITO`, `systemctl --failed`, errore di `copia-backup.ps1`; poi riuscita |
| 9 | Copia sul PC e ripristino | `copia-backup.ps1`; `ripristina.sh` sulla copia; `--sui-dati-vivi` prima degli inviti | uscita degli script, conteggi di account e partite |
| 10 | Rilascio e ritorno | un secondo commit, `torna.sh`, di nuovo avanti | uscita degli script, `rilasci/attuale` |
| 11 | Rilascio rifiutato e fallito | con una partita in corso; con un commit non pushato; con `.env` che non valida | messaggi, versione in servizio invariata |
| 12 | Riavvio della VM | `sudo reboot` | container healthy da soli, timer attivo, `live-restore` |
| 13 | Maestro e telefono | prove 2 e 5 della [proposta](../docs/reports/de/de-1.md#4-prove-prima-di-aprire-agli-amici) | misure |

### Comandi della prova 4

```sh
S=https://<nome>.duckdns.org
for p in / /rest/logs/back/games /rest/logs/client/web/qty /rest/sign-up/x /rest/sign-in/validate /api/ws/v1/info /rest/../api/ws/v1/info /ws/info; do
  curl -s -o /dev/null -w "%{http_code} $p\n" --path-as-is "$S$p"; done                       # 200 404 404 404 404 404 404 200
curl -sI "$S/" | grep -iE 'strict|content-sec|x-content|cache|server'                          # senza Server
curl -s -o /dev/null -w '%{http_code}\n' -H 'Origin: https://estranea.invalid' "$S/ws/info"    # 403
curl -s -o /dev/null -w '%{http_code}\n' -H "Origin: https://estranea.invalid" -H 'X-Forwarded-Host: estranea.invalid' "$S/ws/info"   # 403
head -c 9000 /dev/zero | curl -s -o /dev/null -w '%{http_code}\n' -H 'Content-Type: application/json' --data-binary @- "$S/rest/sign-in/validate"   # 413
curl -sI --compressed "$S/assets/<file con impronta>" | grep -iE 'cache-control|content-encoding'   # immutable, zstd o gzip
curl -sI "$S/assets/non-esiste.js" | grep -iE '404|cache-control'                              # 404, no-cache
```
