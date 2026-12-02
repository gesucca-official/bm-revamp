#!/usr/bin/env bash
# DE-1d: prova un backup su una copia e, solo con --sui-dati-vivi, lo rimette in servizio.
# Uso: sudo ripristina.sh [--sui-dati-vivi [--force]] [--immagini <commit>] <archivio>
#   senza opzioni     estrae in una cartella temporanea, controlla e avvia il server su quella copia, senza rete; i dati vivi non si toccano
#   --sui-dati-vivi   dopo la stessa prova, sostituisce i dati vivi (quelli di prima vanno in accantonati/)
#   --immagini        immagini diverse da quelle in servizio (completo, 40 cifre): dopo, quel commit è in servizio
set -euo pipefail
. "$(dirname "${BASH_SOURCE[0]}")/lib.sh"

USO='Uso: ripristina.sh [--sui-dati-vivi [--force]] [--immagini <commit>] <archivio>'
VIVI=0 FORZA=0 IMMAGINI='' ARCHIVIO=''
while [ $# -gt 0 ]; do
  case "$1" in
    --sui-dati-vivi) VIVI=1 ;;
    --force) FORZA=1 ;;
    --immagini) [[ ${2:-} =~ ^[0-9a-f]{40}$ ]] || die "$USO"; IMMAGINI="$2"; shift ;;
    -*) die "$USO" ;;
    *) [ -z "$ARCHIVIO" ] || die "$USO"; ARCHIVIO="$1" ;;
  esac
  shift
done
[ -n "$ARCHIVIO" ] || die "$USO"
[ "$FORZA" = 0 ] || [ "$VIVI" = 1 ] || die "--force vale solo con --sui-dati-vivi"

FASE=preparazione COPIA='' ORA=''

rimetti() {
  avviso "il ripristino non è riuscito (dettagli in $LOG)"
  ferma bm-web
  ferma bm-server
  rimetti_accantonati || { avviso "dati non rimessi: istanza ferma, quelli di prima in $ACCANTONATO"; return; }
  if [ -z "$ORA" ]; then return; fi
  if avvia_server "$ORA" && avvia_web "$ORA"; then avviso "rimessi i dati di prima, in servizio $ORA"; else avviso "$ORA non si avvia"; fi
}

alla_fine() {
  local rc=$?
  trap - EXIT
  trap '' HUP INT TERM PIPE
  set +e
  docker rm -f bm-prova >/dev/null 2>&1
  togli_lavoro "$COPIA"
  case "$FASE" in
    web_fermo) docker start bm-web >>"$LOG" 2>&1; avviso "nulla è cambiato: Caddy riavviato"; [ "$rc" != 0 ] || rc=1 ;;
    cambio) rimetti; [ "$rc" != 0 ] || rc=1 ;;
  esac
  exit "$rc"
}

principale() {
  local commit schema rc
  solo_root
  blocco
  carica_env
  apri_log ripristino
  ORA="$(attuale)"
  commit="${IMMAGINI:-$ORA}"
  [ -n "$commit" ] || die "nessun rilascio: prima rilascia.sh, poi il ripristino"
  [ -f "$BM_RILASCI/$commit/compose.yml" ] && immagini_presenti "$commit" || die "mancano le immagini di $commit"

  # 1. Sulla copia.
  COPIA="$(lavoro prova)"
  estrai "$ARCHIVIO" "$COPIA"
  info "Archivio: $(basename "$ARCHIVIO")"
  info "$(cat "$COPIA/info.txt")"
  schema="$(schema_di "$COPIA/bm.sqlite")"
  [ "$schema" -le "$(campo "$commit" schema)" ] || die "la copia ha lo schema $schema, $commit arriva a $(campo "$commit" schema)"
  # Nessuna rete: il server si controlla da sé. Può migrare la copia e chiudere le partite attive, come farebbe coi dati vivi.
  docker run -d --name bm-prova --network none --memory 2g -e BM_PUBLIC_ORIGIN=https://prova.invalid -e BM_DATABASE_PATH=/dati/bm.sqlite \
    -v "$COPIA:/dati" "bm-server:$commit" >>"$LOG" 2>&1 || die "non riesco ad avviare la prova: $LOG"
  attendi_salute bm-prova "$BM_ATTESA_SERVER" || die "il server non accetta questa copia: $LOG"
  docker stop -t 30 bm-prova >>"$LOG" 2>&1
  [ "$(sql "$COPIA/bm.sqlite" 'PRAGMA integrity_check;')" = ok ] || die "la copia non è integra dopo l'avvio"
  info "Copia provata: il server di $commit si avvia su questi dati (schema $schema -> $(schema_di "$COPIA/bm.sqlite"))."
  if [ "$VIVI" = 0 ]; then info "I dati vivi non sono stati toccati."; return 0; fi

  # 2. Sui dati vivi, estraendo di nuovo l'archivio.
  rifiuta_se_si_gioca "$FORZA"
  trap '' HUP PIPE
  if esiste_container bm-web; then FASE=web_fermo; ferma bm-web; fi
  rifiuta_se_si_gioca "$FORZA"
  FASE=cambio
  ferma bm-server
  # Si ripristina anche perché i dati vivi sono rotti: se non danno un backup integro, restano interi in accantonati/.
  if [ -f "$BM_DB" ]; then
    set +e; (set -e; fai_backup ripristino); rc=$?; set -e
    [ "$rc" = 0 ] || avviso "dai dati vivi non esce un backup integro: li accantono come sono"
  fi
  installa_dati "$ARCHIVIO"
  avvia_server "$commit" || die "il server di $commit non risponde"
  avvia_web "$commit" || die "Caddy di $commit non risponde"
  imposta_attuale "$commit"
  FASE=fatto
  prova_https
  info "Ripristinato $(basename "$ARCHIVIO"), in servizio $commit."
}

trap alla_fine EXIT
trap 'exit 130' INT
trap 'exit 143' TERM
principale
