// CA-0f F4 (DC32 (3)), VerifyCareers with the real server. tests/career-verify.mjs plays the whole «prova» against the double of the server;
// this part starts the real jar on a temporary database (profile local: the «prova» is visible, DC17 (4); seed accounts) on port 8080 and
// plays, as devAlice, in Edge at 1366x768 through the preview that career-verify.mjs serves (its proxy goes to 8080):
//   list from the server (only the «prova», the career the build draws) → open → node A, choice 0 → node B, its match → «Gioca»: the real
//   table → reload in the middle of the match: login, and the session's resume puts the same table back → «Abbandona» (a forfeit) → back
//   to the scene, which shows the defeat read by the server → «Ritenta» → reload in the scene: the same revision and screen.
// No SEND of the client carries `vinci` or `perdi`. A won ending cannot be forced from the browser: tools/career-ending.mjs tries it apart.
// Runs from career-verify.mjs (verifyWithServer) or alone: `node tests/career-verify-server.mjs` with a preview of a dist built with the
// careers switch on at BM_CLIENT (default http://127.0.0.1:4321). Needs the jar rebuilt first (./scripts/build.ps1 -Task Server -Offline).
import {chromium} from '@playwright/test';
import {spawn, execFileSync} from 'node:child_process';
import {createWriteStream} from 'node:fs';
import {mkdir, mkdtemp, readFile, writeFile} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {join, resolve} from 'node:path';
import {pathToFileURL} from 'node:url';

const repo = resolve(import.meta.dirname, '../..');
const SERVER = 'http://127.0.0.1:8080';
const account = {user: 'devAlice', password: 'local-alice'};

/** The jar on a temporary database, as the other verifications of the client start it (verify-lifecycle.mjs). */
export async function startServer(label = 'career') {
  const toolchain = JSON.parse(await readFile(join(repo, 'scripts/toolchain.json'), 'utf8'));
  const java = process.env.BM_JAVA ?? join(repo, '.tools', toolchain.tools.find(t => t.name === 'java').directory, 'bin', 'java.exe');
  const jar = process.env.BM_JAR ?? 'target/bm-server-0.0.1-SNAPSHOT.jar';
  const validate = () => fetch(`${SERVER}/api/rest/v1/sign-in/validate`, {method: 'POST', headers: {'Content-Type': 'application/json'},
    body: JSON.stringify({username: account.user, password: account.password})});
  if (await validate().then(() => true, () => false)) throw new Error('la porta 8080 è occupata: ferma prima l’altro server');
  const data = await mkdtemp(join(tmpdir(), `bm-${label}-`));
  const log = createWriteStream(join(data, 'server.log'), {flags: 'a'});
  const server = spawn(java, ['-jar', jar, '--spring.profiles.active=local', '--app.dev.seed-accounts=true'],
    {cwd: join(repo, 'server'), env: {...process.env, BM_DATABASE_PATH: join(data, 'bm.sqlite')}, stdio: ['ignore', 'pipe', 'pipe']});
  server.stdout.pipe(log); server.stderr.pipe(log);
  const end = Date.now() + 90000;
  while (Date.now() < end) {
    if (server.exitCode !== null) throw new Error(`server uscito (${server.exitCode}); log in ${data}`);
    try { if ((await validate()).ok) break; } catch {}
    await new Promise(r => setTimeout(r, 500));
  }
  if (Date.now() >= end) throw new Error('server non avviato in 90 s');
  return {data, async stop() {
    if (server.exitCode !== null) return;
    const gone = new Promise(r => server.once('exit', r));
    try { execFileSync('taskkill', ['/PID', String(server.pid), '/T', '/F'], {stdio: 'ignore'}); } catch { server.kill('SIGKILL'); }
    await gone;
  }};
}

// STOMP frames inside SockJS frames: received a["MESSAGE\n..."], sent ["SEND\n..."].
export function stompFrames(payload) {
  let s = String(payload);
  if (s.startsWith('a[')) s = s.slice(1); else if (!s.startsWith('[')) return [];
  try {
    return JSON.parse(s).map(raw => {
      const [head, ...rest] = raw.split('\n\n');
      const lines = head.split('\n');
      return {command: lines[0], headers: Object.fromEntries(lines.slice(1).map(l => [l.slice(0, l.indexOf(':')), l.slice(l.indexOf(':') + 1)])),
        body: rest.join('\n\n').replace(/\u0000$/, '')};
    });
  } catch { return []; }
}

/** A page that records the STOMP frames, signs in on the career page and reads the career states the server sent. */
export async function careerPage(browser, base, viewport = {width: 1366, height: 768}) {
  const page = await browser.newPage({viewport});
  const sent = [], received = [], errors = [];
  page.on('pageerror', error => errors.push(error.message));
  page.on('websocket', ws => {
    ws.on('framesent', f => sent.push(...stompFrames(f.payload)));
    ws.on('framereceived', f => received.push(...stompFrames(f.payload)));
  });
  const states = () => received.filter(f => f.command === 'MESSAGE' && f.headers.destination === '/user/queue/career/state').map(f => JSON.parse(f.body));
  const signIn = async () => {
    await page.getByLabel('Nome').waitFor({timeout: 20000});
    await page.getByLabel('Nome').fill(account.user);
    await page.getByLabel('Password').fill(account.password);
    await page.getByRole('button', {name: 'Siediti al tavolo', exact: true}).click();
  };
  const tableUp = () => page.waitForFunction(() => window.__bm?.state && !document.querySelector('.career-screen'), null, {timeout: 30000});
  const waitState = async (predicate, what, ms = 20000) => {
    const end = Date.now() + ms;
    while (Date.now() < end) { const last = states().filter(s => !s.errore).at(-1); if (last && predicate(last)) return last; await page.waitForTimeout(100); }
    throw new Error(`stato della carriera atteso: ${what}`);
  };
  return {page, sent, received, errors, states, signIn, tableUp, waitState,
    lastState: () => states().filter(s => !s.errore).at(-1),
    careerSends: () => sent.filter(f => f.command === 'SEND' && f.headers.destination.startsWith('/app/career/'))};
}

export async function verifyWithServer({browser, base, out}) {
  const result = {checks: [], ok: false};
  const check = (ok, message) => { result.checks.push(message); if (!ok) throw new Error(`server: ${message}`); };
  const server = await startServer();
  const p = await careerPage(browser, base);
  const {page} = p;
  const button = name => page.getByRole('button', {name, exact: true}).first();
  const board = page.locator('.career-board[data-ready=yes]');
  const stage = page.locator('.career-stage[data-ready=yes]');
  const shot = async name => { const file = `server-${name}.jpg`; await page.screenshot({path: join(out, file), type: 'jpeg', quality: 70}); return file; };
  result.captures = [];
  try {
    // List: the server offers tutorial, principale and, in local, the «prova»; the build draws only the «prova».
    await page.goto(`${base}/#/carriera/prova`);
    await p.signIn();
    await board.waitFor({timeout: 30000});
    const opened = p.lastState();
    check(opened?.carriera === 'prova' && opened.revision >= 1 && /^[a-f0-9]{64}$/.test(opened.impronta), `opened from the server at revision ${opened?.revision}`);
    await page.getByRole('link', {name: 'Esci', exact: true}).first().click();
    const list = page.getByRole('list', {name: 'Carriere disponibili'});
    await list.waitFor();
    const items = await list.getByRole('listitem').allInnerTexts();
    const trialTitle = JSON.parse(await readFile(join(repo, 'tools/carriere/pacchetti/prova.json'), 'utf8')).carriera.titolo;
    check(items.length === 1 && items[0].includes(trialTitle), `the list shows only the career the build draws (${items.join(' | ')})`);
    await list.getByRole('link').first().click();
    await board.waitFor();

    // Node A to its choice, option 0, then node B to its match (first trace of G0).
    const enter = async title => { await button(title).click(); await button('Entra').click(); await stage.waitFor(); };
    const nodes = JSON.parse(await readFile(join(repo, 'tools/carriere/pacchetti/prova.json'), 'utf8')).carriera.nodi;
    await enter(nodes.find(n => n.id === 'nodo-a').titolo);
    await button('Salta').click();
    await page.locator('.career-scene .career-actions button').first().click();
    await board.waitFor();
    await enter(nodes.find(n => n.id === 'nodo-b').titolo);
    await button('Salta').click();
    await button('Gioca').waitFor();
    result.captures.push(await shot('incontro'));
    const before = p.lastState();

    // «Gioca»: the server creates the real match and the table opens on its gameId.
    await button('Gioca').click();
    await p.tableUp();
    const started = await p.waitState(s => s.revision > before.revision, 'Gioca');
    check(started.partita?.inCorso === true && started.revision === before.revision + 1, `«Gioca» opened match ${started.partita?.gameId}`);
    const gameId = started.partita.gameId;
    check(p.sent.some(f => f.command === 'SUBSCRIBE' && f.headers.destination === `/user/queue/game/${gameId}/view`), 'the table is the match of the career');
    await page.getByText('Preparo il tavolo…').waitFor({state: 'hidden', timeout: 30000});
    result.captures.push(await shot('tavolo'));

    // Reload in the middle of the match: the login again, then the session's resume brings back the same table.
    const resumeFrom = p.received.length;
    await page.reload();
    await p.signIn();
    await p.tableUp();
    const resume = p.received.slice(resumeFrom).find(f => f.command === 'MESSAGE' && f.headers.destination === '/user/queue/session/resume');
    check(resume && JSON.parse(resume.body).gameId === gameId, 'after the reload the resume brings back the same match');

    // A forfeit: the table leaves, the scene comes back with the defeat the server read.
    await page.getByLabel('Apri menu').click();
    await button('Abbandona la partita').click();
    await button('Sì, abbandona').click();
    await page.getByRole('heading', {name: 'Partita persa'}).waitFor({timeout: 30000});
    const lost = await p.waitState(s => s.partita?.inCorso === false, 'esito');
    check(lost.partita?.gameId === gameId && lost.partita.inCorso === false && lost.partita.esito === 'forfait', `outcome read by the server: ${lost.partita?.esito}`);
    check(lost.stato.giro.sconfitta === true, 'the run is at the defeat');
    check(await page.getByText('Partita lasciata: per la carriera conta come una sconfitta.').isVisible(), 'the scene says the forfeit is a defeat');
    check(p.received.filter(f => f.command === 'MESSAGE' && /\/user\/queue\/game\/quick\//.test(f.headers.destination)).length === 0, 'no quick queue');
    result.captures.push(await shot('sconfitta'));

    // «Ritenta», then a reload in the scene: the same revision and screen from the server.
    await button('Ritenta').click();
    const retried = await p.waitState(s => s.revision > lost.revision, 'Ritenta');
    check(retried.revision === lost.revision + 1, `«Ritenta» accepted at revision ${retried.revision}`);
    const statesBefore = p.states().length;
    await page.reload();
    await p.signIn();
    await stage.or(board).first().waitFor({timeout: 30000});
    await p.waitState(() => p.states().length > statesBefore, 'riapertura');
    const reopened = p.lastState();
    check(reopened.revision === retried.revision && JSON.stringify(reopened.stato) === JSON.stringify(retried.stato),
      `after the reload the scene reopens at revision ${reopened.revision}`);
    result.captures.push(await shot('dopo-ricarica'));

    check(p.careerSends().length > 0 && p.careerSends().every(f => !/"tipo":"(vinci|perdi)"/.test(f.body)), 'the client never says the outcome');
    check(p.errors.length === 0, `no page errors: ${p.errors.join(' | ')}`);
    result.ok = true;
    result.revisions = {opened: opened.revision, started: started.revision, lost: lost.revision, reopened: reopened.revision};
  } catch (error) {
    result.error = String(error?.stack ?? error);
    await page.screenshot({path: join(out, 'server-errore.png')}).catch(() => {});
  } finally {
    await page.close();
    await server.stop();
    result.serverLog = join(server.data, 'server.log');
  }
  return result;
}

if (import.meta.url === pathToFileURL(process.argv[1]).href) {
  const out = process.env.BM_OUT ?? join(tmpdir(), 'bm-career-verify');
  await mkdir(out, {recursive: true});
  const browser = await chromium.launch({channel: 'msedge', headless: process.env.BM_HEADED !== '1'});
  try {
    const result = await verifyWithServer({browser, base: process.env.BM_CLIENT ?? 'http://127.0.0.1:4321', out});
    await writeFile(join(out, 'career-verify-server.json'), JSON.stringify(result));
    console.log(JSON.stringify({ok: result.ok, checks: result.checks.length, error: result.error?.split('\n')[0]}));
    if (!result.ok) process.exitCode = 1;
  } finally { await browser.close(); }
}
