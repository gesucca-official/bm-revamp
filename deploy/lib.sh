# shellcheck shell=bash
# DE-1d: funzioni comuni degli script della VM. Si include, non si esegue.
set -euo pipefail
umask 027

# Percorsi della VM. sudo non passa l'ambiente: le variabili servono solo alle prove fuori dalla VM.
BM_QUI="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BM_REPO="${BM_REPO:-$(dirname "$BM_QUI")}"
BM_BASE="${BM_BASE:-/var/lib/bm}"
BM_ENV_FILE="${BM_ENV_FILE:-$BM_QUI/.env}"
BM_DATI="$BM_BASE/dati"
BM_BACKUP="$BM_BASE/backup"
BM_LAVORO="$BM_BASE/lavoro"
BM_RILASCI="$BM_BASE/rilasci"
BM_ACCANTONATI="$BM_BASE/accantonati"
BM_LOG_DIR="$BM_BASE/log"
BM_DB="$BM_DATI/bm.sqlite"
# Come nel Dockerfile del server.
BM_UID=10001
BM_NOTTI=14
BM_ATTESA_SERVER="${BM_ATTESA_SERVER:-240}"
BM_ATTESA_WEB="${BM_ATTESA_WEB:-90}"
LOG=/dev/null

# Un terminale caduto non deve fermare un cambio a metà.
info() { printf '%s\n' "$*" 2>/dev/null || true; printf '%s\n' "$*" >>"$LOG" 2>/dev/null || true; }
avviso() { printf 'ATTENZIONE: %s\n' "$*" >&2 2>/dev/null || true; printf 'ATTENZIONE: %s\n' "$*" >>"$LOG" 2>/dev/null || true; }
die() { printf 'ERRORE: %s\n' "$*" >&2 2>/dev/null || true; printf 'ERRORE: %s\n' "$*" >>"$LOG" 2>/dev/null || true; exit 1; }

solo_root() { [ "$(id -u)" = 0 ] || die "va eseguito con sudo"; }

apri_log() {
  mkdir -p "$BM_LOG_DIR"
  LOG="$BM_LOG_DIR/$1-$(date -u +%Y%m%dT%H%M%SZ).log"
  : >"$LOG"
}

# blocco [secondi]: un solo rilascio, ritorno, ripristino o backup alla volta. Si libera alla fine del processo.
blocco() {
  [ -d "$BM_BASE" ] || die "manca $BM_BASE: eseguire prima installa.sh"
  exec 9>"$BM_BASE/blocco"
  flock -w "${1:-0}" 9 || die "un altro script di deploy è in corso (blocco $BM_BASE/blocco)"
}

# Legge .env senza eseguirlo e rifiuta le combinazioni incoerenti.
carica_env() {
  local riga nome valore
  BM_SITE='' BM_PUBLIC_ORIGIN='' BM_BIND='' BM_GRUPPO_BACKUP=''
  [ -f "$BM_ENV_FILE" ] || die "manca $BM_ENV_FILE (copiare .env.example)"
  while IFS= read -r riga || [ -n "$riga" ]; do
    riga="${riga%$'\r'}"
    case "$riga" in ''|'#'*) continue ;; esac
    nome="${riga%%=*}"; valore="${riga#*=}"
    [[ $riga == *=* && $valore =~ ^[A-Za-z0-9.:/_-]+$ ]] || die "riga non valida in .env: $nome"
    case "$nome" in
      BM_SITE) BM_SITE="$valore" ;;
      BM_PUBLIC_ORIGIN) BM_PUBLIC_ORIGIN="$valore" ;;
      BM_BIND) BM_BIND="$valore" ;;
      BM_GRUPPO_BACKUP) BM_GRUPPO_BACKUP="$valore" ;;
      *) die "nome sconosciuto in .env: $nome" ;;
    esac
  done <"$BM_ENV_FILE"
  [ -n "$BM_SITE" ] && [ -n "$BM_PUBLIC_ORIGIN" ] && [ -n "$BM_BIND" ] && [ -n "$BM_GRUPPO_BACKUP" ] \
    || die "in .env servono BM_SITE, BM_PUBLIC_ORIGIN, BM_BIND e BM_GRUPPO_BACKUP"
  [[ $BM_BIND =~ ^[0-9]{1,3}(\.[0-9]{1,3}){3}$ ]] || die "BM_BIND deve essere un indirizzo IPv4"
  if [ "$BM_SITE" = http://localhost ]; then
    [[ $BM_PUBLIC_ORIGIN =~ ^http://localhost:[0-9]{2,5}$ ]] || die "nella prova BM_PUBLIC_ORIGIN è http://localhost:<porta del tunnel>"
    [ "$BM_BIND" = 127.0.0.1 ] || die "nella prova BM_BIND è 127.0.0.1: senza HTTPS non si ascolta fuori"
  else
    [[ $BM_SITE =~ ^[a-z0-9-]+(\.[a-z0-9-]+)+$ ]] || die "BM_SITE è http://localhost oppure un nome di dominio minuscolo, senza schema né barra"
    [ "$BM_PUBLIC_ORIGIN" = "https://$BM_SITE" ] || die "BM_PUBLIC_ORIGIN deve essere https://$BM_SITE"
  fi
  # Origine del WebSocket per la Content-Security-Policy: http -> ws, https -> wss.
  BM_WS_ORIGIN="ws${BM_PUBLIC_ORIGIN#http}"
  export BM_SITE BM_PUBLIC_ORIGIN BM_BIND BM_WS_ORIGIN BM_DATI
}

# --- Database: sempre con l'utente del server, così -wal e -shm non restano di un altro proprietario. ---
come_server() { env -i PATH="$PATH" HOME=/nonexistent setpriv --reuid="$BM_UID" --regid="$BM_UID" --clear-groups -- "$@"; }
sql() { come_server sqlite3 -batch -bail -cmd '.timeout 10000' "$1" "$2"; }

schema_di() {
  local n
  n="$(sql "$1" 'SELECT count(*) FROM BM_SCHEMA_VERSION;')" || return 1
  [[ $n =~ ^[0-9]+$ ]] || return 1
  printf '%s' "$n"
}

server_acceso() { [ "$(docker inspect -f '{{.State.Running}}' bm-server 2>/dev/null || true)" = true ]; }

# La stessa condizione di MatchEventRepository.activeMatchIds(): registrata all'INITIAL, chiusa dall'OUTCOME. A server spento
# non c'è una partita viva: gli attivi rimasti nel registro li chiude in pareggio l'avvio (I24).
partite_attive() {
  local n
  if [ ! -f "$BM_DB" ] || ! server_acceso; then printf 0; return 0; fi
  n="$(sql "$BM_DB" 'SELECT count(*) FROM LOG004_MATCH_REGISTRY WHERE N_OUTCOME_SEQUENCE IS NULL;')" || return 1
  [[ $n =~ ^[0-9]+$ ]] || return 1
  printf '%s' "$n"
}

# rifiuta_se_si_gioca <forza 0|1>
rifiuta_se_si_gioca() {
  local n
  if ! n="$(partite_attive)"; then
    [ "$1" = 1 ] || die "non riesco a leggere il registro delle partite: non proseguo"
    avviso "registro delle partite illeggibile: con --force si procede"
    return 0
  fi
  [ "$n" = 0 ] && return 0
  [ "$1" = 1 ] || die "partite in corso: $n. Riprovare più tardi, oppure --force (si chiudono in pareggio)"
  avviso "partite in corso: $n. Con --force si chiudono in pareggio"
}

# --- Cartelle di lavoro ---
lavoro() { mkdir -p "$BM_LAVORO"; mktemp -d "$BM_LAVORO/$1-XXXXXXXX"; }
togli_lavoro() {
  [ -n "${1:-}" ] || return 0
  local nome="${1#"$BM_LAVORO"/}"
  [[ $1 == "$BM_LAVORO"/* && $nome =~ ^[a-z]+-[A-Za-z0-9]{8}$ && -d $1 && ! -L $1 ]] || { avviso "non tolgo $1"; return 0; }
  rm -rf -- "$1"
}

# --- Backup ---
NOME_BACKUP='^bm-(notte|manuale|rilascio|cambio|ritorno|ripristino)-[0-9]{8}T[0-9]{6}Z\.tar\.gz$'
ULTIMO_BACKUP=''

# fai_backup <tipo>: prima la cartella di recupero, poi SQLite (docs/match-archive.md). Imposta ULTIMO_BACKUP.
fai_backup() {
  local tipo="$1" nome dir copia esito fk schema account partite
  [ -f "$BM_DB" ] || die "database assente: $BM_DB"
  nome="bm-$tipo-$(date -u +%Y%m%dT%H%M%SZ).tar.gz"
  [[ $nome =~ $NOME_BACKUP ]] || die "tipo di backup non valido: $tipo"
  [ ! -e "$BM_BACKUP/$nome" ] || die "esiste già $nome"
  dir="$(lavoro backup)"; copia="$dir/bm.sqlite"
  mkdir "$dir/bm.sqlite.match-recovery"
  chown -R "$BM_UID:$BM_UID" "$dir"
  # I file pubblicati (.json) sono immutabili; i .tmp non sono batch pubblicati.
  if [ -d "$BM_DB.match-recovery" ]; then
    come_server find "$BM_DB.match-recovery" -maxdepth 1 -type f -name '*.json' -exec cp -p -t "$dir/bm.sqlite.match-recovery" -- {} +
  fi
  sql "$BM_DB" ".backup '$copia'"
  esito="$(sql "$copia" 'PRAGMA integrity_check;')"
  fk="$(sql "$copia" 'PRAGMA foreign_key_check;')"
  if [ "$esito" != ok ] || [ -n "$fk" ]; then togli_lavoro "$dir"; die "backup non integro: $esito $fk"; fi
  schema="$(schema_di "$copia")"
  account="$(sql "$copia" 'SELECT count(*) FROM USR001_CREDENTIALS;')"
  partite="$(sql "$copia" 'SELECT count(*) FROM LOG004_MATCH_REGISTRY;')"
  [ ! -e "$copia-wal" ] || die "il backup ha lasciato un file -wal in $dir"
  {
    printf 'nome=%s\n' "$nome"
    printf 'commit=%s\n' "$(attuale)"
    printf 'schema=%s\n' "$schema"
    printf 'account=%s\n' "$account"
    printf 'partite=%s\n' "$partite"
    printf 'file_di_recupero=%s\n' "$(find "$dir/bm.sqlite.match-recovery" -type f | wc -l | tr -d ' ')"
  } >"$dir/info.txt"
  tar -C "$dir" -czf "$dir/$nome" info.txt bm.sqlite bm.sqlite.match-recovery
  (cd "$dir" && sha256sum -- "$nome" >"$nome.sha256")
  chown "root:$BM_GRUPPO_BACKUP" "$dir/$nome" "$dir/$nome.sha256"
  chmod 0640 "$dir/$nome" "$dir/$nome.sha256"
  # L'impronta arriva per ultima: senza, l'archivio non è completo.
  mv -- "$dir/$nome" "$BM_BACKUP/$nome"
  mv -- "$dir/$nome.sha256" "$BM_BACKUP/$nome.sha256"
  togli_lavoro "$dir"
  ULTIMO_BACKUP="$BM_BACKUP/$nome"
  info "Backup: $ULTIMO_BACKUP (schema $schema)"
}

# Tiene le ultime BM_NOTTI copie notturne; le altre specie non si cancellano da sole.
sfoltisci_notti() {
  local -a notti=()
  local f i
  for f in "$BM_BACKUP"/bm-notte-*.tar.gz; do
    [[ -f $f && $(basename "$f") =~ ^bm-notte-[0-9]{8}T[0-9]{6}Z\.tar\.gz$ ]] && notti+=("$f")
  done
  # I nomi portano la data: l'ordine del glob è quello del tempo.
  for ((i = 0; i < ${#notti[@]} - BM_NOTTI; i++)); do
    info "Tolgo la copia più vecchia: $(basename "${notti[$i]}")"
    rm -f -- "${notti[$i]}" "${notti[$i]}.sha256"
  done
}

controlla_archivio() {
  local f="$1" nome
  nome="$(basename "$f")"
  [[ $nome =~ $NOME_BACKUP ]] || die "non è il nome di un backup: $nome"
  [ -f "$f" ] && [ -f "$f.sha256" ] || die "manca l'archivio o la sua impronta: $f"
  (cd "$(dirname "$f")" && sha256sum --status -c -- "$nome.sha256") || die "impronta diversa: $nome"
}

# estrai <archivio> <cartella>: solo i nomi attesi, poi integrità e schema.
estrai() {
  local f="$1" dir="$2" elenco estranei esito
  controlla_archivio "$f"
  elenco="$(tar -tzf "$f")" || die "archivio illeggibile: $f"
  estranei="$(printf '%s\n' "$elenco" | grep -Ev '^(info\.txt|bm\.sqlite|bm\.sqlite\.match-recovery/([0-9a-f]{64}\.json)?)$' || true)"
  [ -z "$estranei" ] || die "l'archivio contiene nomi inattesi"
  [ "$(tar -tvzf "$f" | grep -cE '^[^d-]' || true)" = 0 ] || die "l'archivio contiene collegamenti o file speciali"
  tar -C "$dir" -xzf "$f" --no-same-owner --no-same-permissions
  chown -R "$BM_UID:$BM_UID" "$dir"
  chmod 0700 "$dir"
  esito="$(sql "$dir/bm.sqlite" 'PRAGMA integrity_check;')"
  [ "$esito" = ok ] || die "la copia non è integra: $esito"
}

# sposta_dati <cartella>: i file del database presenti
sposta_dati() {
  local x
  for x in "$BM_DB" "$BM_DB-wal" "$BM_DB-shm" "$BM_DB-journal" "$BM_DB.match-recovery"; do
    if [ -e "$x" ]; then mv -- "$x" "$1/"; fi
  done
}

# installa_dati <archivio>: a server spento. I dati presenti si spostano in accantonati/, non si cancellano.
ACCANTONATO=''
installa_dati() {
  local f="$1" dir via
  if server_acceso; then die "il server è acceso: non tocco i dati"; fi
  dir="$(lavoro dati)"
  estrai "$f" "$dir"
  via="$BM_ACCANTONATI/$(date -u +%Y%m%dT%H%M%SZ)-$$"
  while [ -e "$via" ]; do via="$via-bis"; done
  mkdir -p "$via"
  ACCANTONATO="$via"
  sposta_dati "$via"
  mv -- "$dir/bm.sqlite.match-recovery" "$BM_DB.match-recovery"
  mv -- "$dir/bm.sqlite" "$BM_DB"
  togli_lavoro "$dir"
  info "Dati ripristinati da $(basename "$f"); quelli di prima sono in $via"
}

# rimetti_accantonati: disfa l'ultimo installa_dati, anche se interrotto a metà. Nulla si cancella.
rimetti_accantonati() {
  [ -n "$ACCANTONATO" ] && [ -f "$ACCANTONATO/bm.sqlite" ] || return 0
  if server_acceso; then avviso "il server è acceso: non tocco i dati"; return 1; fi
  mkdir -p "$ACCANTONATO-scartati" && sposta_dati "$ACCANTONATO-scartati" && mv -- "$ACCANTONATO"/bm.sqlite* "$BM_DATI/"
}

# --- Rilasci ---
attuale() { [ -f "$BM_RILASCI/attuale" ] && cat "$BM_RILASCI/attuale" || true; }
imposta_attuale() { printf '%s\n' "$1" >"$BM_RILASCI/.attuale.nuovo" && mv -- "$BM_RILASCI/.attuale.nuovo" "$BM_RILASCI/attuale"; }
# campo <commit> <nome>: schema, precedente, backup-prima
campo() { [ -f "$BM_RILASCI/$1/$2" ] && cat "$BM_RILASCI/$1/$2" || true; }
immagini_presenti() { docker image inspect "bm-server:$1" "bm-web:$1" >/dev/null 2>&1; }

dc() {
  local commit="$1"; shift
  BM_COMMIT="$commit" docker compose --env-file /dev/null -p bm -f "$BM_RILASCI/$commit/compose.yml" "$@" >>"$LOG" 2>&1
}

# attendi_salute <container> <secondi>
attendi_salute() {
  local fino=$((SECONDS + $2)) stato
  while [ "$SECONDS" -lt "$fino" ]; do
    stato="$(docker inspect -f '{{.State.Health.Status}}' "$1" 2>/dev/null || true)"
    case "$stato" in
      healthy) return 0 ;;
      unhealthy) break ;;
    esac
    sleep 3
  done
  docker logs --tail 60 "$1" >>"$LOG" 2>&1 || true
  return 1
}

avvia_server() { dc "$1" up -d --no-deps --force-recreate server && attendi_salute bm-server "$BM_ATTESA_SERVER"; }
avvia_web() { dc "$1" up -d --no-deps --force-recreate web && attendi_salute bm-web "$BM_ATTESA_WEB"; }
esiste_container() { docker inspect "$1" >/dev/null 2>&1; }
ferma() { if esiste_container "$1"; then docker stop -t 30 "$1" >>"$LOG" 2>&1; fi; }

# Certificato e nome si vedono solo da fuori: qui è un avviso, non un motivo per tornare indietro.
prova_https() {
  [ "$BM_SITE" != http://localhost ] || return 0
  if curl -fsS -o /dev/null --max-time 20 --resolve "$BM_SITE:443:127.0.0.1" "https://$BM_SITE/ws/info" 2>>"$LOG"; then
    info "HTTPS: https://$BM_SITE risponde col suo certificato"
  else
    avviso "https://$BM_SITE non risponde ancora (certificato, porte o nome): vedere docker logs bm-web"
  fi
}
