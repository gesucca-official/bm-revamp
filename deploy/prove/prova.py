"""DE-1d: prova la logica degli script di deploy/ senza Docker, VM o rete: rifiuti, rilascio, ritorno, backup, ripristino.

Uso: python deploy/prove/prova.py  (Linux, oppure Windows con Git Bash). Docker, setpriv, flock, sqlite3 e curl sono controfigure in una
cartella temporanea; git, tar, sha256sum e bash sono veri. Il database è sintetico, con le migrazioni vere del server.
Non prova immagini, Caddy, permessi o systemd: quelli sono di DE-1e.
"""
import contextlib
import os
import pathlib
import re
import shutil
import sqlite3
import subprocess
import sys
import tarfile
import tempfile
import hashlib

QUI = pathlib.Path(__file__).resolve().parent.parent
RADICE = QUI.parent
MIGRAZIONI = sorted((RADICE / 'server/src/main/resources/db/application').glob('V*.sql'))
PERCORSI = ['server/pom.xml', 'server/src/main/x', 'docs/game-rules.md', 'docs/rules-catalog.json', 'docs/sets/base.md', 'tools/carriere/cast.json',
            'tools/carriere/pacchetti/x', 'tools/carriere/src/x', 'client-web/package.json', 'client-web/package-lock.json', 'client-web/index.html',
            'client-web/tsconfig.json', 'client-web/vite.config.ts', 'client-web/src/x', 'client-web/public/x', 'client-web/career-assets/x',
            'deploy/compose.yml', 'deploy/server.Dockerfile', 'deploy/web.Dockerfile']
ENV = 'BM_SITE=http://localhost\nBM_PUBLIC_ORIGIN=http://localhost:8081\nBM_BIND=127.0.0.1\nBM_GRUPPO_BACKUP=ubuntu\n'


def bash():
    if os.name != 'nt':
        return shutil.which('bash')
    radice = pathlib.Path(subprocess.check_output(['git', '--exec-path'], text=True).strip()).parents[2]
    return str(radice / 'bin/bash.exe')


def unix(p):
    p = str(p).replace('\\', '/')
    return '/' + p[0].lower() + p[2:] if re.match(r'^[A-Za-z]:/', p) else p


BASH = bash()
DOCKER = r'''#!/usr/bin/env bash
S="@STUB@"
echo "$*" >>"$S/chiamate"
stato() { cat "$S/c-$1" 2>/dev/null; }
case "$1" in
  inspect)
    if [ "$2" = -f ]; then
      [ -f "$S/c-$4" ] || exit 1
      case "$3" in *Running*) [ "$(stato "$4")" = fermo ] && echo false || echo true ;; *) stato "$4" ;; esac
    else [ -f "$S/c-$2" ]; fi ;;
  stop) n="${@: -1}"; [ -f "$S/c-$n" ] && echo fermo >"$S/c-$n" ;;
  start) echo healthy >"$S/c-$2" ;;
  rm) rm -f "$S/c-$3" ;;
  logs) ;;
  image) [ ! -f "$S/senza-immagini" ] ;;
  build) [ ! -f "$S/build-rotta" ] ;;
  run) if [ "$2" = --rm ]; then [ ! -f "$S/caddy-rotto" ]; else if [ -f "$S/prova-rotta" ]; then echo unhealthy; else echo healthy; fi >"$S/c-bm-prova"; fi ;;
  compose)
    n="${@: -1}"
    if [[ $* == *" up "* ]]; then
      if [ "$n" = server ] && [ -f "$S/migra-$BM_COMMIT" ]; then "@SQLITE@" "@DB@" "INSERT INTO BM_SCHEMA_VERSION(version,checksum,applied_at) VALUES (10,'x','x');" || true; fi
      if [ -f "$S/rotto-$n-$BM_COMMIT" ]; then echo unhealthy; else echo healthy; fi >"$S/c-bm-$n"
      echo "$BM_COMMIT" >"$S/versione-$n"
    fi ;;
  exec) echo eseguito ;;
esac
'''
SQLITE = r'''#!/usr/bin/env bash
export SYSTEMROOT="${SYSTEMROOT:-C:\\Windows}"
exec "@PYTHON@" "@SHIM@" "$@"
'''
SHIM = r'''
import sqlite3, sys, re, os, subprocess
a = sys.argv[1:]
while a and a[0].startswith('-'):
    a = a[2:] if a[0] == '-cmd' else a[1:]
def vero(p):
    m = re.match(r'^/([a-z])/(.*)', p) if os.name == 'nt' else None
    return f'{m[1]}:/{m[2]}' if m else p
db, q = sqlite3.connect(vero(a[0])), a[1]
m = re.match(r"^\.backup '(.*)'$", q)
if m:
    d = sqlite3.connect(vero(m[1])); db.backup(d); d.close()
else:
    for r in db.execute(q): print('|'.join(str(x) for x in r))
    db.commit()
db.close()
'''


class Banco:
    def __init__(self, t):
        self.t = t
        self.stub, self.base, self.repo, self.env = t / 'stub', t / 'base', t / 'repo', t / '.env'
        self.db = self.base / 'dati/bm.sqlite'
        for d in ('stub', 'base/dati', 'base/backup', 'base/rilasci', 'base/accantonati', 'base/lavoro'):
            (t / d).mkdir(parents=True)
        self.scrivi_env(ENV)
        shim = t / 'shim.py'
        shim.write_text(SHIM, encoding='utf8')
        sost = {'@STUB@': unix(self.stub), '@SQLITE@': unix(self.stub / 'sqlite3'), '@DB@': unix(self.db),
                '@PYTHON@': unix(sys.executable), '@SHIM@': str(shim).replace('\\', '/')}
        finte = {'docker': DOCKER, 'sqlite3': SQLITE, 'id': '#!/usr/bin/env bash\necho 0\n', 'chown': '#!/usr/bin/env bash\n', 'chgrp': '#!/usr/bin/env bash\n',
                 'setpriv': '#!/usr/bin/env bash\nwhile [ "$1" != -- ]; do shift; done\nshift\nexec "$@"\n',
                 'flock': '#!/usr/bin/env bash\n[ ! -f "@STUB@/occupato" ]\n', 'curl': '#!/usr/bin/env bash\nexit 0\n'}
        for nome, testo in finte.items():
            for k, v in sost.items():
                testo = testo.replace(k, v)
            f = self.stub / nome
            f.write_text(testo, encoding='utf8', newline='\n')
            f.chmod(0o755)
        self.commit = self.crea_repo()

    def git(self, *a, dove=None):
        return subprocess.run(['git', '-c', 'user.name=prova', '-c', 'user.email=prova@example.invalid', '-c', 'commit.gpgsign=false', *a],
                              cwd=dove or self.t / 'origine', check=True, capture_output=True, text=True).stdout.strip()

    def crea_repo(self):
        o = self.t / 'origine'
        o.mkdir()
        self.git('init', '-q', '-b', 'main')
        self.git('commit', '-q', '--allow-empty', '-m', 'prima di DE-1d')
        c = {'vecchio': self.git('rev-parse', 'HEAD')}
        for p in PERCORSI + [f'server/src/main/resources/db/application/{m.name}' for m in MIGRAZIONI]:
            (o / p).parent.mkdir(parents=True, exist_ok=True)
            (o / p).write_text('x\n')
        for nome in 'ABC':
            (o / 'server/src/main/x').write_text(nome)
            if nome == 'C':
                (o / 'server/src/main/resources/db/application/V010__prova.sql').write_text('x')
            self.git('add', '-A')
            self.git('commit', '-q', '-m', nome)
            c[nome] = self.git('rev-parse', 'HEAD')
        self.git('checkout', '-q', '-b', 'altro')
        self.git('commit', '-q', '--allow-empty', '-m', 'fuori da main')
        c['fuori'] = self.git('rev-parse', 'HEAD')
        self.git('checkout', '-q', 'main')
        self.git('clone', '-q', str(o), str(self.repo), dove=self.t)
        self.git('fetch', '-q', 'origin', 'altro', dove=self.repo)
        return c

    def scrivi_env(self, testo):
        self.env.write_text(testo, encoding='utf8', newline='\n')

    def crea_db(self):
        db = sqlite3.connect(self.db)
        for i, m in enumerate(MIGRAZIONI, 1):
            db.executescript(m.read_text(encoding='utf8').replace(';;', ';'))
            db.execute("INSERT INTO BM_SCHEMA_VERSION(version,checksum,applied_at) VALUES (?,'x','x')", (i,))
        db.commit()
        db.close()
        r = pathlib.Path(str(self.db) + '.match-recovery')
        r.mkdir()
        (r / ('a' * 64 + '.json')).write_text('{}')
        (r / 'batch-1.tmp').write_text('a metà')

    def partita(self, chiusa=False):
        db = sqlite3.connect(self.db)
        n = db.execute('SELECT count(*) FROM LOG004_MATCH_REGISTRY').fetchone()[0]
        if chiusa:
            evento(db, f'g{n}')
        db.execute('INSERT INTO LOG004_MATCH_REGISTRY VALUES (?,?,?,?,?,?)', (f'g{n}', 'quick1v1', '[]', 'h', *((1, 'h') if chiusa else (None, None))))
        db.commit()
        db.close()

    def schema(self):
        return self.sql('SELECT count(*) FROM BM_SCHEMA_VERSION')

    def sql(self, q):
        with contextlib.closing(sqlite3.connect(self.db)) as db:
            return db.execute(q).fetchone()[0]

    def scrivi(self, q):
        with contextlib.closing(sqlite3.connect(self.db)) as db:
            db.execute(q)
            db.commit()

    def corri(self, script, *a):
        (self.stub / 'chiamate').write_text('')
        variabili = {'BM_REPO': unix(self.repo), 'BM_BASE': unix(self.base), 'BM_ENV_FILE': unix(self.env), 'BM_ATTESA_SERVER': '6', 'BM_ATTESA_WEB': '6'}
        r = subprocess.run([BASH, '-c', 'export PATH="$0:$PATH"; exec bash "$@"', unix(self.stub), unix(QUI / script), *a], env={**os.environ, **variabili},
                           capture_output=True, text=True, encoding='utf8', errors='replace', stdin=subprocess.DEVNULL)
        self.uscita = r.stdout + r.stderr
        return r.returncode

    def chiamate(self):
        return (self.stub / 'chiamate').read_text()

    def attuale(self):
        f = self.base / 'rilasci/attuale'
        return f.read_text().strip() if f.exists() else None

    def backup(self, tipo='*'):
        return sorted((self.base / 'backup').glob(f'bm-{tipo}-*.tar.gz'))

    def segna(self, nome, si=True):
        f = self.stub / nome
        f.write_text('') if si else f.unlink(missing_ok=True)

    def versione(self, s):
        return (self.stub / f'versione-{s}').read_text().strip()

    def stato(self, s):
        return (self.stub / f'c-bm-{s}').read_text().strip()


def evento(db, partita):
    """Una riga qualsiasi di LOG003 (sequenza 1) per la chiave esterna di una partita chiusa."""
    colonne = [(r[1], r[2].upper()) for r in db.execute('PRAGMA table_info(LOG003_MATCH_EVENTS)')]
    valori = [partita if c == 'C_GAME_ID' else 1 if 'INT' in t else 'h' for c, t in colonne]
    db.execute(f"INSERT INTO LOG003_MATCH_EVENTS VALUES ({','.join('?' * len(valori))})", valori)


CASI = []


def caso(f):
    CASI.append(f)
    return f


def vero(b, cond, cosa):
    if not cond:
        raise AssertionError(f'{cosa}\n--- uscita ---\n{b.uscita}')


def rifiuta(b, frase, script, *a):
    rc = b.corri(script, *a)
    vero(b, rc != 0 and frase in b.uscita, f'atteso rifiuto «{frase}» da {script} {a}, codice {rc}')


def riesce(b, script, *a):
    rc = b.corri(script, *a)
    vero(b, rc == 0, f'{script} {a}: codice {rc}')


def pronto(b, *commit):
    """Database presente e i commit dati rilasciati in ordine."""
    b.crea_db()
    for c in commit:
        riesce(b, 'rilascia.sh', b.commit[c])


@caso
def argomenti(b):
    for script, a in [('rilascia.sh', []), ('rilascia.sh', ['main']), ('rilascia.sh', ['abc']), ('rilascia.sh', ['--boh', 'a' * 40]), ('rilascia.sh', ['a' * 40, 'b' * 40]),
                      ('torna.sh', ['x']), ('backup.sh', []), ('backup.sh', ['ieri']), ('backup.sh', ['notte', 'x']), ('ripristina.sh', []),
                      ('ripristina.sh', ['--immagini', 'abc', 'x']), ('account.sh', ['crea']), ('account.sh', ['togli', 'anna']),
                      ('account.sh', ['crea', 'an na']), ('account.sh', ['crea', '-x']), ('installa.sh', ['x'])]:
        rifiuta(b, 'Uso:', script, *a)
    rifiuta(b, 'solo con --sui-dati-vivi', 'ripristina.sh', '--force', 'x')
    vero(b, b.chiamate() == '', 'docker chiamato durante un rifiuto')


@caso
def ambiente(b):
    for testo, frase in [('', 'servono'), (ENV.replace('127.0.0.1', '0.0.0.0'), 'nella prova BM_BIND'), (ENV.replace(':8081', ''), 'porta del tunnel'),
                         (ENV + 'X=1\n', 'nome sconosciuto'), (ENV.replace('ubuntu', '$(touch x)'), 'riga non valida'), (ENV.replace('BM_BIND=127.0.0.1', 'BM_BIND=qui'), 'IPv4'),
                         ('BM_SITE=https://a.duckdns.org\nBM_PUBLIC_ORIGIN=https://a.duckdns.org\nBM_BIND=0.0.0.0\nBM_GRUPPO_BACKUP=ubuntu\n', 'nome di dominio'),
                         ('BM_SITE=a.duckdns.org\nBM_PUBLIC_ORIGIN=https://b.duckdns.org\nBM_BIND=0.0.0.0\nBM_GRUPPO_BACKUP=ubuntu\n', 'deve essere https://a.duckdns.org'),
                         ('BM_SITE=a.duckdns.org\nBM_PUBLIC_ORIGIN=https://a.duckdns.org/\nBM_BIND=0.0.0.0\nBM_GRUPPO_BACKUP=ubuntu\n', 'deve essere https://a.duckdns.org')]:
        b.scrivi_env(testo)
        rifiuta(b, frase, 'rilascia.sh', b.commit['A'])
    b.scrivi_env('# commento\r\nBM_SITE=a.duckdns.org\r\nBM_PUBLIC_ORIGIN=https://a.duckdns.org\r\nBM_BIND=0.0.0.0\r\nBM_GRUPPO_BACKUP=ubuntu')
    riesce(b, 'rilascia.sh', '--dry-run', b.commit['A'])


@caso
def commit_ammessi(b):
    rifiuta(b, 'non è su origin/main', 'rilascia.sh', b.commit['fuori'])
    rifiuta(b, 'commit sconosciuto', 'rilascia.sh', 'f' * 40)
    rifiuta(b, 'precede DE-1d', 'rilascia.sh', b.commit['vecchio'])
    b.segna('occupato')
    rifiuta(b, 'in corso (blocco', 'rilascia.sh', b.commit['A'])


@caso
def prova_a_vuoto(b):
    b.crea_db()
    riesce(b, 'rilascia.sh', '--dry-run', b.commit['A'])
    vero(b, 'build' not in b.chiamate() and not b.backup() and b.attuale() is None, 'la prova ha cambiato qualcosa')


@caso
def primo_rilascio(b):
    riesce(b, 'rilascia.sh', b.commit['A'][:10])
    vero(b, b.attuale() == b.commit['A'] and not b.backup(), 'primo rilascio senza database')
    vero(b, not list((b.base / 'lavoro').iterdir()), 'resta una cartella di lavoro')
    rifiuta(b, 'non ha una versione precedente', 'torna.sh')


@caso
def rilascio_e_ritorno(b):
    pronto(b, 'A', 'B')
    vero(b, b.attuale() == b.commit['B'] and b.versione('server') == b.versione('web') == b.commit['B'], 'B in servizio')
    vero(b, len(b.backup('rilascio')) >= 1 and len(b.backup('cambio')) >= 1, 'backup prima e al cambio')
    with tarfile.open(b.backup('cambio')[0]) as t:
        vero(b, sorted(t.getnames()) == sorted(['info.txt', 'bm.sqlite', 'bm.sqlite.match-recovery', f'bm.sqlite.match-recovery/{"a" * 64}.json']), 'contenuto del backup')
    rifiuta(b, 'non serve', 'torna.sh', '--ripristina-backup')
    riesce(b, 'torna.sh', '--dry-run')
    vero(b, b.attuale() == b.commit['B'], 'la prova del ritorno ha cambiato versione')
    b.partita(chiusa=True)
    riesce(b, 'torna.sh')
    vero(b, b.sql('SELECT count(*) FROM LOG004_MATCH_REGISTRY') == 1 and b.attuale() == b.versione('server') == b.commit['A'] and not list((b.base / 'accantonati').iterdir()), 'ritorno ad A con i dati invariati')
    rifiuta(b, 'non ha una versione precedente', 'torna.sh')
    riesce(b, 'rilascia.sh', b.commit['B'])
    b.segna('senza-immagini')
    rifiuta(b, 'mancano le immagini', 'torna.sh')


@caso
def partite_vive(b):
    pronto(b, 'A')
    b.partita(chiusa=True)
    riesce(b, 'rilascia.sh', '--dry-run', b.commit['B'])
    b.partita()
    for script, a in [('rilascia.sh', [b.commit['B']]), ('ripristina.sh', ['--sui-dati-vivi', unix(b.backup('cambio')[0])])]:
        rifiuta(b, 'partite in corso: 1', script, *a)
    vero(b, b.attuale() == b.commit['A'] and b.stato('server') == 'healthy' and b.stato('web') == 'healthy', 'il rifiuto ha toccato il servizio')
    riesce(b, 'rilascia.sh', '--force', b.commit['B'])
    vero(b, b.attuale() == b.commit['B'], '--force')
    rifiuta(b, 'partite in corso: 1', 'torna.sh')
    (b.stub / 'c-bm-server').write_text('fermo')
    riesce(b, 'torna.sh', '--dry-run')


@caso
def registro_illeggibile(b):
    pronto(b, 'A')
    b.scrivi('ALTER TABLE LOG004_MATCH_REGISTRY RENAME TO ALTRO')
    rifiuta(b, 'non riesco a leggere il registro', 'rilascia.sh', b.commit['B'])


@caso
def partita_durante_la_costruzione(b):
    pronto(b, 'A')
    # La controfigura di docker apre una partita mentre «ferma» Caddy: la terza lettura deve vederla.
    f = b.stub / 'docker'
    f.write_text(f.read_text(encoding='utf8').replace('  stop) ', '''  stop) if [ "${@: -1}" = bm-web ]; then "%s" "%s" "INSERT INTO LOG004_MATCH_REGISTRY VALUES ('tardi','quick1v1','[]','h',NULL,NULL);"; fi; '''
                                                   % (unix(b.stub / 'sqlite3'), unix(b.db)), 1), encoding='utf8', newline='\n')
    rifiuta(b, 'partite in corso: 1', 'rilascia.sh', b.commit['B'])
    vero(b, 'Caddy riavviato' in b.uscita and b.stato('web') == 'healthy' and b.stato('server') == 'healthy' and b.attuale() == b.commit['A'], 'Caddy non riavviato')
    vero(b, 'stop -t 30 bm-server' not in b.chiamate(), 'il server è stato fermato con una partita viva')


@caso
def costruzione_rotta(b):
    pronto(b, 'A')
    for segno, frase in [('build-rotta', 'costruzione del server'), ('caddy-rotto', 'Caddyfile rifiutato')]:
        b.segna(segno)
        rifiuta(b, frase, 'rilascia.sh', b.commit['B'])
        b.segna(segno, False)
        vero(b, b.attuale() == b.commit['A'] and 'stop' not in b.chiamate(), 'servizio toccato prima del cambio')


@caso
def server_nuovo_rotto(b):
    pronto(b, 'A')
    b.segna(f'rotto-server-{b.commit["B"]}')
    rifiuta(b, 'tornato alla versione precedente', 'rilascia.sh', b.commit['B'])
    vero(b, b.attuale() == b.versione('server') == b.versione('web') == b.commit['A'] and not list((b.base / 'accantonati').iterdir()), 'ritorno automatico senza toccare i dati')


@caso
def server_nuovo_rotto_dopo_la_migrazione(b):
    pronto(b, 'A')
    b.segna(f'rotto-server-{b.commit["C"]}')
    b.segna(f'migra-{b.commit["C"]}')
    rifiuta(b, 'tornato alla versione precedente', 'rilascia.sh', b.commit['C'])
    vero(b, b.schema() == 9 and b.versione('server') == b.commit['A'] and len(list((b.base / 'accantonati').iterdir())) == 1, 'dati di prima della migrazione')


@caso
def caddy_nuovo_rotto_dopo_la_migrazione(b):
    pronto(b, 'A')
    b.segna(f'rotto-web-{b.commit["C"]}')
    b.segna(f'migra-{b.commit["C"]}')
    rifiuta(b, 'non ripristino da solo', 'rilascia.sh', b.commit['C'])
    vero(b, b.schema() == 10 and b.stato('server') == b.stato('web') == 'fermo' and b.attuale() == b.commit['A'], 'istanza ferma, dati intatti')
    comando = re.search(r'ripristina\.sh (--sui-dati-vivi --immagini \S+) (\S+)', b.uscita)
    riesce(b, 'ripristina.sh', *comando[1].split(), comando[2])
    vero(b, b.schema() == 9 and b.versione('web') == b.commit['A'] and b.stato('web') == 'healthy', 'il comando suggerito rimette A')


@caso
def primo_rilascio_rotto(b):
    b.segna(f'rotto-server-{b.commit["A"]}')
    rifiuta(b, 'non c\'è una versione precedente', 'rilascia.sh', b.commit['A'])
    vero(b, b.attuale() is None and b.stato('server') == 'fermo', 'istanza ferma')


@caso
def ritorno_con_migrazione(b):
    pronto(b, 'A')
    b.segna(f'migra-{b.commit["C"]}')
    riesce(b, 'rilascia.sh', b.commit['C'])
    b.segna(f'migra-{b.commit["C"]}', False)
    vero(b, b.schema() == 10, 'migrato')
    prima = (b.base / 'rilasci' / b.commit['C'] / 'backup-prima').read_text()
    riesce(b, 'rilascia.sh', b.commit['C'])
    vero(b, (b.base / 'rilasci' / b.commit['C'] / 'backup-prima').read_text() == prima, 'rilanciare lo stesso commit ha perso il backup di prima')
    vero(b, (b.base / 'rilasci' / b.commit['C'] / 'precedente').read_text().strip() == b.commit['A'], 'precedente conservato')
    rifiuta(b, 'per tornare indietro usare torna.sh', 'rilascia.sh', b.commit['B'])
    rifiuta(b, 'Serve --ripristina-backup', 'torna.sh')
    vero(b, b.attuale() == b.commit['C'], 'nulla è cambiato')
    b.segna(f'rotto-server-{b.commit["A"]}')
    rifiuta(b, 'in servizio resta', 'torna.sh', '--ripristina-backup')
    vero(b, b.schema() == 10 and b.attuale() == b.versione('server') == b.commit['C'], 'ritorno fallito: rimessi versione e dati')
    b.segna(f'rotto-server-{b.commit["A"]}', False)
    riesce(b, 'torna.sh', '--ripristina-backup')
    vero(b, b.schema() == 9 and b.attuale() == b.commit['A'] and len(b.backup('ritorno')) >= 1, 'ritorno con i dati di prima')


@caso
def copie_notturne(b):
    rifiuta(b, 'database assente', 'backup.sh', 'notte')
    vero(b, (b.base / 'backup/FALLITO').exists(), 'il fallimento si vede')
    b.crea_db()
    for i in range(1, 21):
        for n in (f'bm-notte-202601{i:02}T033000Z.tar.gz', f'bm-manuale-202601{i:02}T033000Z.tar.gz'):
            (b.base / 'backup' / n).write_text('x')
            (b.base / 'backup' / (n + '.sha256')).write_text('x')
    (b.base / 'backup/bm-notte-strano.tar.gz').write_text('x')
    riesce(b, 'backup.sh', 'notte')
    notti = [f for f in b.backup('notte') if 'strano' not in f.name]
    vero(b, len(notti) == 14 and '20260108' in notti[0].name and len(list((b.base / 'backup').glob('bm-notte-*.sha256'))) == 14, f'14 notti, trovate {len(notti)}')
    vero(b, len(b.backup('manuale')) == 20 and (b.base / 'backup/bm-notte-strano.tar.gz').exists(), 'tolto altro')
    vero(b, not (b.base / 'backup/FALLITO').exists(), 'FALLITO resta dopo una riuscita')
    vero(b, not [p for p in (b.base / 'dati').iterdir() if p.name.endswith(('-wal', '-shm'))], 'resta un -wal o un -shm')
    b.segna('occupato')
    rifiuta(b, 'in corso (blocco', 'backup.sh', 'notte')


@caso
def ripristino(b):
    pronto(b, 'A')
    riesce(b, 'backup.sh', 'manuale')
    f = b.backup('manuale')[0]
    b.partita(chiusa=True)
    riesce(b, 'ripristina.sh', unix(f))
    vero(b, 'I dati vivi non sono stati toccati' in b.uscita and b.sql('SELECT count(*) FROM LOG004_MATCH_REGISTRY') == 1, 'prova sulla copia')
    vero(b, not list((b.base / 'lavoro').iterdir()) and not (b.stub / 'c-bm-prova').exists(), 'resta qualcosa della prova')
    b.segna('prova-rotta')
    rifiuta(b, 'non accetta questa copia', 'ripristina.sh', '--sui-dati-vivi', unix(f))
    vero(b, b.sql('SELECT count(*) FROM LOG004_MATCH_REGISTRY') == 1 and 'stop -t 30 bm-server' not in b.chiamate(), 'la prova rotta ha toccato i dati vivi')
    b.segna('prova-rotta', False)
    riesce(b, 'ripristina.sh', '--sui-dati-vivi', unix(f))
    vero(b, b.sql('SELECT count(*) FROM LOG004_MATCH_REGISTRY') == 0 and len(b.backup('ripristino')) == 1, 'dati rimessi')
    vero(b, (next((b.base / 'accantonati').iterdir()) / 'bm.sqlite').exists(), 'quelli di prima accantonati')
    # Dati vivi rotti: il ripristino deve riuscire lo stesso e conservarli.
    b.db.write_bytes(b'rotto' * 2000)
    rifiuta(b, 'non riesco a leggere il registro', 'ripristina.sh', '--sui-dati-vivi', unix(f))
    riesce(b, 'ripristina.sh', '--sui-dati-vivi', '--force', unix(f))
    vero(b, 'li accantono come sono' in b.uscita and b.schema() == 9, 'dati rotti sostituiti')
    vero(b, any((d / 'bm.sqlite').read_bytes().startswith(b'rotto') for d in (b.base / 'accantonati').iterdir()), 'dati rotti conservati')
    # Server che non parte dopo il cambio dei dati: si rimettono quelli di prima.
    b.partita(chiusa=True)
    b.segna(f'rotto-web-{b.commit["A"]}')
    rifiuta(b, 'il ripristino non è riuscito', 'ripristina.sh', '--sui-dati-vivi', unix(f))
    vero(b, b.sql('SELECT count(*) FROM LOG004_MATCH_REGISTRY') == 1, 'dati di prima rimessi')


@caso
def archivi_sospetti(b):
    pronto(b, 'A')
    riesce(b, 'backup.sh', 'manuale')
    f = b.backup('manuale')[0]
    rifiuta(b, 'non è il nome di un backup', 'ripristina.sh', unix(b.db))
    rifiuta(b, 'manca l\'archivio', 'ripristina.sh', unix(b.base / 'backup/bm-manuale-20200101T000000Z.tar.gz'))
    intatto = f.read_bytes()
    f.write_bytes(intatto[:-1] + b'x')
    rifiuta(b, 'impronta diversa', 'ripristina.sh', unix(f))
    for nome, tipo in [('../fuori', tarfile.REGTYPE), ('bm.sqlite.match-recovery/../../x', tarfile.REGTYPE), ('bm.sqlite', tarfile.SYMTYPE)]:
        with tarfile.open(f, 'w:gz') as t:
            m = tarfile.TarInfo(nome)
            m.type, m.linkname = tipo, '/etc/passwd' if tipo == tarfile.SYMTYPE else ''
            t.addfile(m)
        f.with_name(f.name + '.sha256').write_text(f'{hashlib.sha256(f.read_bytes()).hexdigest()}  {f.name}\n', newline='\n')
        rifiuta(b, 'collegamenti' if tipo == tarfile.SYMTYPE else 'nomi inattesi', 'ripristina.sh', unix(f))
    vero(b, not (b.base / 'fuori').exists(), 'estratto fuori')


@caso
def account(b):
    pronto(b, 'A')
    rifiuta(b, 'serve un terminale', 'account.sh', 'crea', 'anna')
    vero(b, 'exec' not in b.chiamate(), 'lo strumento è partito senza terminale')
    (b.stub / 'id').write_text('#!/usr/bin/env bash\necho 1000\n', newline='\n')
    for s, a in [('rilascia.sh', [b.commit['A']]), ('torna.sh', []), ('backup.sh', ['notte']), ('ripristina.sh', ['x']), ('account.sh', ['crea', 'anna']), ('installa.sh', [])]:
        rifiuta(b, 'sudo', s, *a)


@caso
def cartelle_di_lavoro(b):
    f = b.t / 'prova.sh'
    f.write_text('. "%s/lib.sh"\nmkdir -p "$BM_LAVORO/a/b-12345678"\nx=$(lavoro prova)\n'
                 'for d in "" "$BM_BASE" "$BM_LAVORO" "$BM_LAVORO/" / "$BM_LAVORO/../dati" "$BM_LAVORO/a/b-12345678" "$BM_DATI"; do togli_lavoro "$d"; done\n'
                 '[ -d "$BM_DATI" ] && [ -d "$BM_LAVORO/a/b-12345678" ] && [ -d "$x" ]\ntogli_lavoro "$x"\n[ ! -e "$x" ]\n' % unix(QUI), newline='\n')
    riesce(b, f)


def main():
    scelti = [c for c in CASI if len(sys.argv) < 2 or c.__name__ in sys.argv[1:]]
    rossi = 0
    for c in scelti:
        with tempfile.TemporaryDirectory(prefix='bm-deploy-', ignore_cleanup_errors=True) as t:
            try:
                c(Banco(pathlib.Path(t).resolve()))
                print('verde', c.__name__, flush=True)
            except Exception as e:  # noqa: BLE001 - ogni rosso va elencato
                rossi += 1
                print('ROSSO', c.__name__, e, flush=True)
    print(f'{len(scelti) - rossi} verdi, {rossi} rossi')
    return 1 if rossi else 0


if __name__ == '__main__':
    sys.exit(main())
