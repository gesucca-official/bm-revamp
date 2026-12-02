#!/usr/bin/env bash
# DE-1d: rilascia un commit di main. Uso: sudo rilascia.sh [--dry-run] [--force] <commit>
#   --dry-run  controlli senza costruire né cambiare nulla (fa solo git fetch)
#   --force    procede anche con partite in corso, che si chiudono in pareggio (I24)
# Lo stesso commit si può rilanciare: serve dopo una modifica di .env.
set -euo pipefail
. "$(dirname "${BASH_SOURCE[0]}")/lib.sh"

USO='Uso: rilascia.sh [--dry-run] [--force] <commit>'
FORZA=0 PROVA=0 COMMIT=''
for a in "$@"; do
  case "$a" in
    --force) FORZA=1 ;;
    --dry-run) PROVA=1 ;;
    -*) die "$USO" ;;
    *) [ -z "$COMMIT" ] || die "$USO"; COMMIT="$a" ;;
  esac
done
# Un commit, non un ramo: ciò che si rilascia ha un nome che non si sposta.
[[ $COMMIT =~ ^[0-9a-f]{7,40}$ ]] || die "$USO (da 7 a 40 cifre esadecimali)"

# preparazione: nulla è cambiato · web_fermo: solo Caddy fermo · cambio: il server è stato toccato
FASE=preparazione SORGENTI='' PRIMA='' SCHEMA_PRIMA=0 BACKUP_CAMBIO='' WEB_AVVIATO=0 FATTO=''

rimetti_precedente() {
  local schema rc
  avviso "il rilascio di $SHA non è riuscito (dettagli in $LOG)"
  ferma bm-web
  ferma bm-server
  if [ -z "$PRIMA" ]; then
    avviso "non c'è una versione precedente: istanza ferma"
    return
  fi
  if [ -n "$BACKUP_CAMBIO" ]; then
    schema="$(schema_di "$BM_DB")"
    if [ "$schema" != "$SCHEMA_PRIMA" ]; then
      if [ "$WEB_AVVIATO" = 1 ]; then
        avviso "il database è migrato e il sito è stato raggiungibile: non ripristino da solo. Istanza ferma"
        avviso "per tornare a $PRIMA: ripristina.sh --sui-dati-vivi --immagini $PRIMA $BACKUP_CAMBIO"
        return
      fi
      # Nessuno è entrato dopo il backup: il ripristino non perde nulla.
      (set -e; installa_dati "$BACKUP_CAMBIO")
      rc=$?
      if [ "$rc" != 0 ]; then avviso "ripristino non riuscito: istanza ferma, backup in $BACKUP_CAMBIO"; return; fi
    fi
  fi
  if avvia_server "$PRIMA" && avvia_web "$PRIMA"; then
    avviso "tornato alla versione precedente: $PRIMA"
  else
    avviso "anche la versione precedente $PRIMA non si avvia: docker logs bm-server, docker logs bm-web"
  fi
}

alla_fine() {
  local rc=$?
  trap - EXIT
  trap '' HUP INT TERM PIPE
  set +e
  togli_lavoro "$SORGENTI"
  case "$FASE" in
    web_fermo) docker start bm-web >>"$LOG" 2>&1; avviso "nulla è cambiato: Caddy riavviato"; [ "$rc" != 0 ] || rc=1 ;;
    cambio) rimetti_precedente; [ "$rc" != 0 ] || rc=1 ;;
  esac
  [ "$rc" = 0 ] || [ -n "$FATTO" ] || printf 'Rilascio non eseguito.\n' >&2
  exit "$rc"
}

principale() {
  local spazio
  solo_root
  blocco
  carica_env
  apri_log rilascio

  git -C "$BM_REPO" fetch --quiet origin '+refs/heads/main:refs/remotes/origin/main' || die "git fetch non riuscito"
  SHA="$(git -C "$BM_REPO" rev-parse --verify --quiet "$COMMIT^{commit}")" || die "commit sconosciuto: $COMMIT"
  git -C "$BM_REPO" merge-base --is-ancestor "$SHA" refs/remotes/origin/main || die "$SHA non è su origin/main: va prima pushato"
  git -C "$BM_REPO" cat-file -e "$SHA:deploy/compose.yml" 2>/dev/null || die "$SHA precede DE-1d: non ha deploy/compose.yml"
  SCHEMA="$(git -C "$BM_REPO" ls-tree --name-only "$SHA" -- server/src/main/resources/db/application/ | grep -cE '/V[0-9]{3}__[A-Za-z0-9_]+\.sql$' || true)"
  [[ $SCHEMA =~ ^[1-9][0-9]*$ ]] || die "non trovo le migrazioni di $SHA"

  PRIMA="$(attuale)"
  if [ -f "$BM_DB" ]; then SCHEMA_PRIMA="$(schema_di "$BM_DB")" || die "non riesco a leggere lo schema del database"; fi
  [ "$SCHEMA_PRIMA" -le "$SCHEMA" ] || die "il database ha lo schema $SCHEMA_PRIMA, $SHA arriva a $SCHEMA: per tornare indietro usare torna.sh"
  rifiuta_se_si_gioca "$FORZA"
  [ ! -e "$BM_BACKUP/FALLITO" ] || avviso "l'ultimo backup notturno è fallito: $(cat "$BM_BACKUP/FALLITO")"
  spazio="$(df -Pk "$BM_BASE" | awk 'NR==2 {print $4}')"
  [ "$spazio" -ge 4194304 ] || die "meno di 4 GB liberi in $BM_BASE (README, «Spazio»)"

  info "Rilascio: $SHA · adesso: ${PRIMA:-nessuno} · schema: $SCHEMA_PRIMA -> $SCHEMA · sito: $BM_SITE"
  if [ "$PROVA" = 1 ]; then info "Prova: controlli superati, nulla è cambiato."; FATTO=1; return 0; fi

  if [ -f "$BM_DB" ]; then fai_backup rilascio; fi

  # Fuori dal clone: gli script in esecuzione non cambiano sotto i piedi.
  SORGENTI="$(lavoro sorgenti)"
  git -C "$BM_REPO" archive "$SHA" -- \
    server/pom.xml server/src/main docs/game-rules.md docs/rules-catalog.json docs/sets \
    tools/carriere/cast.json tools/carriere/pacchetti tools/carriere/src \
    client-web/package.json client-web/package-lock.json client-web/index.html client-web/tsconfig.json client-web/vite.config.ts \
    client-web/src client-web/public client-web/career-assets deploy | tar -x -C "$SORGENTI"
  info "Costruzione (dettagli in $LOG)..."
  docker build --pull=false -f "$SORGENTI/deploy/server.Dockerfile" -t "bm-server:$SHA" "$SORGENTI" >>"$LOG" 2>&1 \
    || die "costruzione del server non riuscita: $LOG"
  docker build --pull=false -f "$SORGENTI/deploy/web.Dockerfile" -t "bm-web:$SHA" "$SORGENTI" >>"$LOG" 2>&1 \
    || die "costruzione del client non riuscita: $LOG"
  # Un Caddyfile o un .env sbagliato si vede prima di fermare qualcosa.
  docker run --rm --network none -e BM_SITE -e BM_WS_ORIGIN "bm-web:$SHA" caddy validate --config /etc/caddy/Caddyfile --adapter caddyfile >>"$LOG" 2>&1 \
    || die "Caddyfile rifiutato: $LOG"

  mkdir -p "$BM_RILASCI/$SHA"
  cp -- "$SORGENTI/deploy/compose.yml" "$BM_RILASCI/$SHA/compose.yml"
  printf '%s\n' "$SCHEMA" >"$BM_RILASCI/$SHA/schema"
  dc "$SHA" config --quiet || die "compose.yml rifiutato: $LOG"

  # La costruzione dura minuti: si ricontrolla, poi si chiude la porta e si ricontrolla ancora.
  rifiuta_se_si_gioca "$FORZA"
  trap '' HUP PIPE
  if esiste_container bm-web; then FASE=web_fermo; ferma bm-web; fi
  rifiuta_se_si_gioca "$FORZA"
  FASE=cambio
  ferma bm-server
  if [ -f "$BM_DB" ]; then fai_backup cambio; BACKUP_CAMBIO="$ULTIMO_BACKUP"; fi
  avvia_server "$SHA" || die "il server di $SHA non risponde"
  WEB_AVVIATO=1
  avvia_web "$SHA" || die "Caddy di $SHA non risponde"
  if [ "$SHA" != "$PRIMA" ]; then
    # Rilanciare lo stesso commit non deve perdere il backup di prima della sua migrazione.
    printf '%s\n' "$PRIMA" >"$BM_RILASCI/$SHA/precedente"
    if [ -n "$BACKUP_CAMBIO" ]; then basename "$BACKUP_CAMBIO" >"$BM_RILASCI/$SHA/backup-prima"; else rm -f -- "$BM_RILASCI/$SHA/backup-prima"; fi
  fi
  imposta_attuale "$SHA"
  FASE=fatto FATTO=1
  prova_https
  info "Rilasciato $SHA. Precedente: ${PRIMA:-nessuno}"
}

trap alla_fine EXIT
trap 'exit 130' INT
trap 'exit 143' TERM
principale
