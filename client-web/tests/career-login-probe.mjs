// CA-0g G7 (DC35 (1)): the probe of the career's login page and of the way in from the hub, at 390×844 and 844×390 with touch. It runs
// against a running Careers preview (`./client-web/run.ps1 -Task Serve -Careers`): BM_CLIENT (default http://127.0.0.1:4320). The game server
// is the double routed inside Playwright (tests/career-server-double.mjs, as in career-verify.mjs; no Java). Browser: WebKit when Playwright
// has it installed (the closest to Safari on an iPhone), otherwise Edge; BM_BROWSER=edge forces Edge. Captures and JSON go to BM_PROBE_OUT
// (default %TEMP%/bm-career-login/<BM_PROBE_LABEL, default g7>). It exits 0 only when every check holds.
//
// Checks, per viewport:
// 1. layout: the career's login card is the ordinary one (same width, same centre, nothing beside it in the backdrop) and its line
//    «Accedi per giocare la carriera.» is inside the card, after the tagline (the phone showed it beside the card, the card pushed aside);
// 2. a refused login on the career's page keeps what was typed in the form (it used to be remounted while connecting), and while
//    connecting the page stays the career's, with its line;
// 3. signed in at the hub, «Carriera» → «Dov'è Grappino?» opens the career on the same document, with no login form, also after the page
//    goes to the background and comes back, and the career still answers;
// 4. a drop of the link on the career's page shows «Linea caduta», as on the hub, and «Rientra» goes back without typing anything;
// 5. a reload of the career's page (what Safari did on the phone, DC35 (1)) asks for the login on the career's card, then the career opens.
import {chromium, webkit} from '@playwright/test';
import {mkdir, readFile, writeFile} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import {careerServerDouble, routeCareerServer} from './career-server-double.mjs';

const {carriera: trial} = JSON.parse(await readFile(new URL('../../tools/carriere/pacchetti/prova.json', import.meta.url), 'utf8'));
const base = process.env.BM_CLIENT ?? 'http://127.0.0.1:4320';
const label = process.env.BM_PROBE_LABEL ?? 'g7';
const out = process.env.BM_PROBE_OUT ?? join(tmpdir(), 'bm-career-login', label);
const NOTE = 'Accedi per giocare la carriera.';
const VIEWPORTS = [[390, 844], [844, 390]];
await mkdir(out, {recursive: true});

let browser, engine;
if (process.env.BM_BROWSER !== 'edge') {
  try { browser = await webkit.launch(); engine = 'webkit'; } catch (error) { console.log(`WebKit non disponibile: ${String(error?.message ?? error).split('\n')[0]}`); }
}
if (!browser) { browser = await chromium.launch({channel: 'msedge'}); engine = 'msedge'; }

const report = {date: new Date().toISOString(), base, label, engine, viewports: {}};
let failed = false;

/** In the page, from the first byte: every time a login form appears, with the hash it appeared on. */
function watchLogins() {
  window.__logins = [];
  let shown = false;
  new MutationObserver(() => {
    const form = document.querySelector('form[aria-label="Accesso"]');
    if (form && !shown) window.__logins.push(location.hash);
    shown = !!form;
  }).observe(document, {subtree: true, childList: true});
}

/** Card, line and backdrop of the login page in view. */
function loginGeometry(note) {
  const box = el => { const r = el.getBoundingClientRect(); return {left: r.left, right: r.right, top: r.top, bottom: r.bottom, width: r.width}; };
  const form = document.querySelector('form[aria-label="Accesso"]');
  const line = [...document.querySelectorAll('[role=status]')].find(el => el.textContent.trim() === note);
  const tagline = form?.querySelector('.tagline');
  const backdrop = form?.parentElement;
  return {
    vw: innerWidth,
    form: form && box(form),
    tagline: tagline && box(tagline),
    note: line ? {...box(line), inForm: !!form?.contains(line), color: getComputedStyle(line).color, background: getComputedStyle(form).backgroundColor} : null,
    beside: backdrop ? [...backdrop.children].filter(el => el !== form && getComputedStyle(el).display !== 'none').map(el => `${el.tagName}.${el.className}`) : [],
  };
}

async function signIn(page, password = 'prova') {
  await page.getByLabel('Nome').fill('Prova');
  await page.getByLabel('Password').fill(password);
  await page.getByRole('button', {name: 'Siediti al tavolo', exact: true}).click();
}

for (const [width, height] of VIEWPORTS) {
  const tag = `${width}x${height}`;
  const result = {checks: []};
  const check = (ok, message, detail) => { result.checks.push({ok: !!ok, message, ...(detail === undefined ? {} : {detail})}); if (!ok) failed = true; };
  const context = await browser.newContext({viewport: {width, height}, hasTouch: true, deviceScaleFactor: 3});
  await context.addInitScript(watchLogins);
  try {
    // 1. The ordinary login, then the career's, each on a fresh document.
    const plain = await context.newPage();
    await routeCareerServer(plain, careerServerDouble(), {user: 'Prova'});
    await plain.goto(`${base}/#/accedi`);
    await plain.getByLabel('Nome').waitFor();
    const ordinary = await plain.evaluate(loginGeometry, NOTE);
    await plain.screenshot({path: join(out, `accesso-ordinario-${tag}.png`), scale: 'css'});
    await plain.close();

    const page = await context.newPage();
    page.setDefaultTimeout(15000);
    const double = careerServerDouble();
    const server = await routeCareerServer(page, double, {user: 'Prova'});
    await page.goto(`${base}/#/carriera/prova`);
    await page.getByLabel('Nome').waitFor();
    await page.getByText(NOTE, {exact: true}).waitFor({timeout: 5000}).catch(() => {});
    await page.waitForTimeout(300);
    const career = await page.evaluate(loginGeometry, NOTE);
    await page.screenshot({path: join(out, `accesso-carriera-${tag}.png`), scale: 'css'});
    result.layout = {ordinary, career};
    check(career.note, 'the career line is on the page');
    check(career.note?.inForm, 'the career line is inside the login card');
    check(career.note && career.form && career.note.left >= career.form.left - 1 && career.note.right <= career.form.right + 1
      && career.note.top >= career.form.top - 1 && career.note.bottom <= career.form.bottom + 1, 'the career line is drawn inside the card');
    check(career.note && career.tagline && career.note.top >= career.tagline.bottom - 1, 'the career line comes after the tagline');
    check(career.beside.length === 0, 'nothing beside the card in the backdrop', career.beside);
    check(career.form && Math.abs(career.form.width - ordinary.form.width) <= 1, 'the card is as wide as the ordinary login', [career.form?.width, ordinary.form.width]);
    const centre = box => (box.left + box.right) / 2;
    check(career.form && Math.abs(centre(career.form) - centre(ordinary.form)) <= 1 && Math.abs(centre(career.form) - career.vw / 2) <= 2,
      'the card is centred like the ordinary login', [career.form && centre(career.form), centre(ordinary.form), career.vw / 2]);

    // 2. A refused login keeps the form as typed (the double refuses this one, after 1 s), and the career's line stays while connecting.
    const refuse = async route => { await new Promise(resolve => setTimeout(resolve, 1000)); await route.fulfill({contentType: 'application/json', body: 'false'}); };
    await page.route('**/rest/sign-in/validate', refuse);
    await signIn(page, 'sbagliata');
    await page.getByRole('button', {name: 'Mi siedo…', exact: true}).waitFor();
    check(await page.evaluate(note => !!document.querySelector('form[aria-label="Accesso"]')?.textContent.includes(note), NOTE),
      'while connecting the career line stays inside the card');
    await page.getByRole('alert').waitFor();
    check(await page.getByLabel('Nome').inputValue() === 'Prova', 'a refused login keeps the name typed on the career page',
      await page.getByLabel('Nome').inputValue());
    check(await page.evaluate(note => !!document.querySelector('form[aria-label="Accesso"]')?.textContent.includes(note), NOTE),
      'the career line is still inside the card after a refused login');
    await page.unroute('**/rest/sign-in/validate', refuse);
    await signIn(page);
    await page.locator('.career-board[data-ready=yes]').waitFor();
    await page.close();

    // 3. From the hub to the career on the same document, also after the page went to the background.
    const hub = await context.newPage();
    hub.setDefaultTimeout(15000);
    const hubServer = await routeCareerServer(hub, careerServerDouble(), {user: 'Prova'});
    await hub.goto(`${base}/#/accedi`);
    await signIn(hub);
    await hub.getByTestId('tab-career').tap();
    await hub.evaluate(() => { window.__document = 'hub'; });
    await hub.getByRole('link', {name: trial.titolo, exact: true}).tap();
    await hub.locator('.career-board[data-ready=yes]').waitFor();
    const same = () => hub.evaluate(() => ({document: window.__document ?? null, navigations: performance.getEntriesByType('navigation').length,
      logins: window.__logins, hash: location.hash}));
    const opened = await same();
    check(opened.document === 'hub' && opened.navigations === 1, 'the career opens on the same document as the hub', opened);
    check(opened.logins.length === 1 && opened.logins[0] === '#/accedi', 'no login form after the hub', opened.logins);
    await hub.screenshot({path: join(out, `hub-carriera-${tag}.png`), scale: 'css'});
    const other = await context.newPage();
    await other.goto('about:blank');
    await other.bringToFront();
    await hub.evaluate(() => {
      Object.defineProperty(document, 'visibilityState', {configurable: true, get: () => 'hidden'});
      document.dispatchEvent(new Event('visibilitychange'));
    });
    await hub.waitForTimeout(3000);
    await hub.bringToFront();
    await hub.evaluate(() => {
      delete document.visibilityState;
      document.dispatchEvent(new Event('visibilitychange'));
    });
    await other.close();
    const back = await same();
    check(back.document === 'hub' && back.navigations === 1 && back.logins.length === 1, 'back from the background: same document, no login form', back);
    await hub.getByRole('button', {name: `Continua verso ${trial.nodi[0].titolo}`, exact: true}).tap();
    await hub.locator('.career-stage[data-ready=yes]').waitFor();
    check(true, 'back from the background the career still answers');

    // 4. A drop on the career's page: «Linea caduta» as on the hub, «Rientra» without typing.
    hubServer.close();
    const lost = hub.getByRole('alertdialog', {name: 'Connessione interrotta'});
    await lost.waitFor({timeout: 5000}).catch(() => {});
    check(await lost.isVisible(), 'a drop on the career page shows «Linea caduta»');
    await hub.screenshot({path: join(out, `carriera-linea-caduta-${tag}.png`), scale: 'css'});
    if (await lost.isVisible()) {
      await lost.getByRole('button', {name: 'Rientra', exact: true}).tap();
      await hub.locator('.career-board, .career-stage').first().waitFor();
      check(true, '«Rientra» goes back to the career without typing');
    }
    await hub.goto(`${base}/#/carriera`);
    await hub.getByTestId('tab-career').waitFor();
    hubServer.close();
    const hubLost = hub.getByRole('alertdialog', {name: 'Connessione interrotta'});
    await hubLost.waitFor({timeout: 5000}).catch(() => {});
    check(await hubLost.isVisible(), 'the same drop on the hub shows «Linea caduta» (the rest of the client)');
    await hub.close();

    // 5. A reload of the career's page: the career's login card, then the career.
    const reload = await context.newPage();
    reload.setDefaultTimeout(15000);
    await routeCareerServer(reload, double, {user: 'Prova'});
    await reload.goto(`${base}/#/accedi`);
    await signIn(reload);
    await reload.getByTestId('tab-career').waitFor();
    await reload.goto(`${base}/#/carriera/prova`);
    await reload.locator('.career-board[data-ready=yes]').waitFor();
    await reload.reload();
    await reload.getByLabel('Nome').waitFor();
    await reload.getByText(NOTE, {exact: true}).waitFor({timeout: 5000}).catch(() => {});
    const reloaded = await reload.evaluate(loginGeometry, NOTE);
    check(reloaded.note?.inForm, 'after a reload the career page asks for the login on its card');
    await reload.screenshot({path: join(out, `ricarica-carriera-${tag}.png`), scale: 'css'});
    await signIn(reload);
    await reload.locator('.career-board[data-ready=yes]').waitFor();
    check(true, 'after the login the career opens');
    await reload.close();
  } catch (error) {
    failed = true;
    result.error = String(error?.stack ?? error);
  } finally {
    report.viewports[tag] = result;
    await context.close();
  }
  const bad = result.checks.filter(item => !item.ok);
  console.log(`${tag} (${engine}): ${result.checks.length - bad.length}/${result.checks.length} verifiche${result.error ? `, errore: ${result.error.split('\n')[0]}` : ''}`);
  for (const item of bad) console.log(`  ROSSO: ${item.message}${item.detail === undefined ? '' : ` ${JSON.stringify(item.detail)}`}`);
}
await browser.close();
await writeFile(join(out, 'career-login-probe.json'), JSON.stringify(report));
console.log(`Rapporto: ${join(out, 'career-login-probe.json')}`);
process.exit(failed ? 1 : 0);
