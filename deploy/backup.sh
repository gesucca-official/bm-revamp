#!/usr/bin/env bash
# DE-1d: backup a server acceso. Uso: sudo backup.sh notte|manuale
# notte è il timer: tiene le ultime 14 copie. Se fallisce esce con errore (systemctl --failed) e lascia backup/FALLITO,
# che copia-backup.ps1 e rilascia.sh segnalano.
set -euo pipefail
. "$(dirname "${BASH_SOURCE[0]}")/lib.sh"

case "${1:-}" in notte|manuale) ;; *) die 'Uso: backup.sh notte|manuale' ;; esac
[ $# = 1 ] || die 'Uso: backup.sh notte|manuale'

alla_fine() {
  local rc=$?
  trap - EXIT
  if [ "$rc" != 0 ] && [ -d "$BM_BACKUP" ]; then
    printf '%s backup %s fallito (codice %s)\n' "$(date -u +%Y-%m-%dT%H:%M:%SZ)" "$1" "$rc" >"$BM_BACKUP/FALLITO" || true
    chgrp "${BM_GRUPPO_BACKUP:-root}" "$BM_BACKUP/FALLITO" 2>/dev/null || true
  fi
  exit "$rc"
}

solo_root
trap 'alla_fine "$1"' EXIT
trap 'exit 130' INT
trap 'exit 143' TERM
carica_env
# Un rilascio in corso può durare: si aspetta fino a mezz'ora.
blocco 1800
fai_backup "$1"
[ "$1" != notte ] || sfoltisci_notti
rm -f -- "$BM_BACKUP/FALLITO"
