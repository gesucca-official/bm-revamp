#!/usr/bin/env bash
# DE-1d: torna alla versione precedente. Uso: sudo torna.sh [--dry-run] [--force] [--ripristina-backup]
#   --ripristina-backup  serve solo se in mezzo è passata una migrazione: rimette il backup fatto al cambio di versione, e
#                        ciò che è venuto dopo (account, mazzi, partite) non c'è più nei dati vivi (resta in accantonati/)
#   --force              procede anche con partite in corso, che si chiudono in pareggio (I24)
set -euo pipefail
. "$(dirname "${BASH_SOURCE[0]}")/lib.sh"

USO='Uso: torna.sh [--dry-run] [--force] [--ripristina-backup]'
FORZA=0 PROVA=0 RIPRISTINA=0
for a in "$@"; do
  case "$a" in
    --force) FORZA=1 ;;
    --dry-run) PROVA=1 ;;
    --ripristina-backup) RIPRISTINA=1 ;;
    *) die "$USO" ;;
  esac
done

FASE=preparazione ORA=''

rimetti() {
  avviso "il ritorno non è riuscito (dettagli in $LOG): rimetto $ORA"
  ferma bm-web
  ferma bm-server
  rimetti_accantonati || { avviso "dati non rimessi: istanza ferma, quelli di prima in $ACCANTONATO"; return; }
  if avvia_server "$ORA" && avvia_web "$ORA"; then avviso "in servizio resta $ORA"; else avviso "$ORA non si avvia: docker logs bm-server, docker logs bm-web"; fi
}

alla_fine() {
  local rc=$?
  trap - EXIT
  trap '' HUP INT TERM PIPE
  set +e
  case "$FASE" in
    web_fermo) docker start bm-web >>"$LOG" 2>&1; avviso "nulla è cambiato: Caddy riavviato"; [ "$rc" != 0 ] || rc=1 ;;
    cambio) rimetti; [ "$rc" != 0 ] || rc=1 ;;
  esac
  exit "$rc"
}

principale() {
  local prima schema_db schema_prima archivio=''
  solo_root
  blocco
  carica_env
  apri_log ritorno
  ORA="$(attuale)"
  [ -n "$ORA" ] || die "nessun rilascio registrato"
  prima="$(campo "$ORA" precedente)"
  [ -n "$prima" ] || die "$ORA non ha una versione precedente"
  schema_prima="$(campo "$prima" schema)"
  [[ $schema_prima =~ ^[0-9]+$ ]] || die "manca lo schema registrato di $prima"
  [ -f "$BM_RILASCI/$prima/compose.yml" ] || die "manca il compose di $prima"
  immagini_presenti "$prima" || die "mancano le immagini di $prima: rilanciare rilascia.sh $prima (se lo schema lo permette)"
  schema_db="$(schema_di "$BM_DB")" || die "non riesco a leggere lo schema del database"

  if [ "$schema_db" -gt "$schema_prima" ]; then
    archivio="$(campo "$ORA" backup-prima)"
    [ "$RIPRISTINA" = 1 ] || die "il database è allo schema $schema_db e $prima si ferma a $schema_prima: il vecchio server lo rifiuta.
Serve --ripristina-backup (${archivio:-nessun backup registrato}): ciò che è successo dopo quel backup si perde."
    [ -n "$archivio" ] || die "nessun backup registrato prima di $ORA"
    archivio="$BM_BACKUP/$archivio"
    controlla_archivio "$archivio"
  elif [ "$RIPRISTINA" = 1 ]; then
    die "--ripristina-backup non serve: nessuna migrazione fra $prima e $ORA, i dati restano"
  fi
  rifiuta_se_si_gioca "$FORZA"
  info "Ritorno: $ORA -> $prima · schema del database: $schema_db · dati: ${archivio:-invariati}"
  if [ "$PROVA" = 1 ]; then info "Prova: controlli superati, nulla è cambiato."; return 0; fi

  trap '' HUP PIPE
  if esiste_container bm-web; then FASE=web_fermo; ferma bm-web; fi
  rifiuta_se_si_gioca "$FORZA"
  FASE=cambio
  ferma bm-server
  fai_backup ritorno
  if [ -n "$archivio" ]; then
    installa_dati "$archivio"
    schema_db="$(schema_di "$BM_DB")"
    [ "$schema_db" -le "$schema_prima" ] || die "anche il backup è allo schema $schema_db"
  fi
  avvia_server "$prima" || die "il server di $prima non risponde"
  avvia_web "$prima" || die "Caddy di $prima non risponde"
  imposta_attuale "$prima"
  FASE=fatto
  prova_https
  info "In servizio: $prima"
}

trap alla_fine EXIT
trap 'exit 130' INT
trap 'exit 143' TERM
principale
