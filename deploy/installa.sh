#!/usr/bin/env bash
# DE-1d: prepara cartelle e timer sulla VM. Si può rilanciare. Uso: sudo installa.sh [--dry-run]
# Non installa pacchetti e non tocca firewall, chiavi o .env (README).
set -euo pipefail
. "$(dirname "${BASH_SOURCE[0]}")/lib.sh"

PROVA=0
case "${1:-}" in '') ;; --dry-run) PROVA=1 ;; *) die 'Uso: installa.sh [--dry-run]' ;; esac
solo_root
[ "$BM_REPO" = /opt/bm/repo ] || die "il clone deve stare in /opt/bm/repo (le unità systemd usano quel percorso): qui è $BM_REPO"
carica_env
for c in git docker sqlite3 setpriv flock curl sha256sum systemctl; do
  command -v "$c" >/dev/null || die "manca il comando $c (README, «Pacchetti»)"
done
docker compose version >/dev/null 2>&1 || die "manca docker compose (pacchetto docker-compose-v2)"
docker buildx version >/dev/null 2>&1 || die "manca docker buildx (pacchetto docker-buildx)"
getent group "$BM_GRUPPO_BACKUP" >/dev/null || die "il gruppo $BM_GRUPPO_BACKUP non esiste"
if getent passwd "$BM_UID" >/dev/null || getent group "$BM_UID" >/dev/null; then die "l'identificativo $BM_UID è già di un utente della VM"; fi
if [ "$PROVA" = 1 ]; then info "Prova: controlli superati, nulla è cambiato."; exit 0; fi

install -d -m 0711 -o root -g root "$BM_BASE" "$BM_LAVORO"
install -d -m 0700 -o "$BM_UID" -g "$BM_UID" "$BM_DATI"
install -d -m 0750 -o root -g "$BM_GRUPPO_BACKUP" "$BM_BACKUP"
install -d -m 0700 -o root -g root "$BM_RILASCI" "$BM_ACCANTONATI" "$BM_LOG_DIR"
install -m 0644 -o root -g root "$BM_QUI/systemd/bm-backup.service" "$BM_QUI/systemd/bm-backup.timer" /etc/systemd/system/
systemctl daemon-reload
systemctl enable --now bm-backup.timer
info "Pronto. Prossimo passo: sudo $BM_QUI/rilascia.sh --dry-run <commit>"
