#!/usr/bin/env bash
# DE-1d: account degli amici (docs/setup.md, «Istanza privata»). Uso: ssh -t ... sudo account.sh crea|password <nome>
# La password compare una volta sola, sul terminale: senza un terminale lo script si ferma, così non finisce in un file.
set -euo pipefail
. "$(dirname "${BASH_SOURCE[0]}")/lib.sh"

USO='Uso: account.sh crea|password <nome> (nome: 1-32 lettere latine e cifre)'
[ $# = 2 ] || die "$USO"
case "$1" in crea|password) ;; *) die "$USO" ;; esac
[[ $2 =~ ^[A-Za-z0-9]{1,32}$ ]] || die "$USO"
solo_root
[ -t 1 ] || die "serve un terminale (ssh -t): la password non si scrive in un file"
blocco
server_acceso || die "il server non è acceso"
# Con l'utente del server. L'uscita di docker exec non entra nei log del container; qui non si scrive alcun log.
docker exec -u "$BM_UID:$BM_UID" bm-server java -Xmx96m -cp /app/bm-server-0.0.1-SNAPSHOT.jar \
  -Dloader.main=com.gsc.bm.account.AccountTool org.springframework.boot.loader.PropertiesLauncher "$1" "$2"
