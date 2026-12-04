// CA-0g G6 (DC22 (2)): the touch probe of node D, as in G5. Edge with touch at 390×844, second trace of the trial played up to step 12
// (zero-based), then the encounter of node D: 8 taps and 3 mouse clicks, each in a fresh context. A press skips the panel that follows
// when a second click reaches another button (G5: 8/8 by touch, 0/3 by click). It runs against a running Careers preview: BM_CLIENT
// (default http://127.0.0.1:4320). BM_PROBE_LABEL names the run; the JSON goes to BM_PROBE_OUT (default %TEMP%). It exits 0 only with
// 0/8 and 0/3.
// CA-0f F4 (DC32, DC34): the source is the server, here its double routed inside Playwright (tests/career-server-double.mjs, as in
// career-verify.mjs; no game server, no Java). The page signs in first. The pressed button is «Gioca», which used to be «Vinci»: the panel
// it replaces shows «Torna al tavolo» under the finger, so a second click there is the skip. Then the double pushes the won outcome and
// the choice of node D must be on screen.
import {chromium} from '@playwright/test';
import {mkdir, readFile, writeFile} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {dirname, join} from 'node:path';
import {careerServerDouble, routeCareerServer} from './career-server-double.mjs';

const load = async path => JSON.parse(await readFile(new URL(path, import.meta.url), 'utf8'));
const traces = await load('../../tools/carriere/tracce/prova.json');
const {carriera: trial} = await load('../../tools/carriere/pacchetti/prova.json');
const base = process.env.BM_CLIENT ?? 'http://127.0.0.1:4320';
const label = process.env.BM_PROBE_LABEL ?? 'f4';
const out = process.env.BM_PROBE_OUT ?? join(tmpdir(), 'bm-career-touch', `tocco-d-${label}.json`);
const moves = traces.casi[1].mosse;
const UNTIL = 12;
if (moves[UNTIL + 1].azione.tipo !== 'vinci' || moves[UNTIL + 1].stato.giro.nodo !== 'nodo-d') throw new Error('La traccia non porta alla partita del nodo D');
const next = moves[UNTIL + 1].stato.giro;
const nextStep = trial.nodi.find(node => node.id === next.nodo).passi[next.passo];
const PRESSED = 'Gioca';

/** In the page: every pointerup and click on a button, with the pointer and whether the browser made it. */
function listen() {
  window.__probe = [];
  for (const kind of ['pointerup', 'click']) document.addEventListener(kind, event => {
    const button = event.target instanceof Element ? event.target.closest('button') : null;
    window.__probe.push({kind, target: button?.textContent?.trim() ?? button?.getAttribute('aria-label') ?? null,
      pointer: event.pointerType ?? '', trusted: event.isTrusted});
  }, true);
}

/** Waits until the double has delivered `more` career states after `before` (an action is answered, not applied at once). */
async function answered(page, server, before, more = 1) {
  for (let i = 0; server.states < before + more; i++) {
    if (i > 200) throw new Error('il doppio del server non ha risposto');
    await page.waitForTimeout(25);
  }
  await page.evaluate(() => new Promise(resolve => requestAnimationFrame(() => requestAnimationFrame(resolve))));
}

async function reachD(page, double, server) {
  const button = name => page.getByRole('button', {name, exact: true}).first();
  await page.goto(`${base}/#/carriera/prova`);
  // The server serves no guest: the login form first (the double accepts any password).
  await page.getByLabel('Nome').fill('Prova');
  await page.getByLabel('Password').fill('prova');
  await button('Siediti al tavolo').click();
  await page.locator('.career-board[data-ready=yes]').waitFor();
  for (let index = 1; index <= UNTIL; index++) {
    const action = moves[index].azione;
    const before = server.states;
    let more = 1;
    switch (action.tipo) {
      case 'entra':
        await button(trial.nodi.find(node => node.id === action.nodo).titolo).click();
        await page.locator('.career-stage').or(button('Entra')).first().waitFor();
        if (await button('Entra').isVisible()) await button('Entra').click();
        break;
      case 'scegli': {
        const previous = moves[index - 1].stato.giro;
        await button(trial.nodi.find(node => node.id === previous.nodo).passi[previous.passo].opzioni[action.indice].etichetta).click();
        break;
      }
      case 'avanti': {
        const stage = page.locator('.career-stage');
        const step = await stage.getAttribute('data-step');
        for (let i = 0; i < 60 && (await stage.getAttribute('data-step').catch(() => null)) === step; i++) {
          if (await page.locator('.career-next.cut').count()) await page.waitForTimeout(750);
          await button('Avanti').click();
          await page.waitForTimeout(60);
        }
        more = server.states > before ? server.states - before : 1;
        break;
      }
      case 'salta': await button('Salta').click(); break;
      case 'perdi':
        // A match: «Gioca», then the outcome the trace wants, decided by the double and pushed as the server does.
        await button('Gioca').click();
        await button('Torna al tavolo').waitFor();
        server.push(double.finish('sconfitta'));
        more = 2;
        break;
      default: throw new Error(`Mossa inattesa: ${action.tipo}`);
    }
    await answered(page, server, before, more);
  }
  await button(PRESSED).waitFor();
}

const browser = await chromium.launch({channel: 'msedge'});
const results = [];
try {
  for (const mode of [...Array(8).fill('tap'), ...Array(3).fill('click')]) {
    const context = await browser.newContext({viewport: {width: 390, height: 844}, hasTouch: true, deviceScaleFactor: 1});
    const page = await context.newPage();
    page.setDefaultTimeout(15000);
    const double = careerServerDouble();
    const server = await routeCareerServer(page, double, {user: 'Prova'});
    try {
      await reachD(page, double, server);
      await page.evaluate(listen);
      const play = page.getByRole('button', {name: PRESSED, exact: true});
      const before = server.states;
      if (mode === 'tap') await play.tap(); else await play.click();
      await answered(page, server, before);
      await page.waitForTimeout(800);
      const events = await page.evaluate(() => window.__probe);
      const playing = await page.getByRole('button', {name: 'Torna al tavolo', exact: true}).isVisible();
      // The match ends as the trace wants (won), pushed by the double: the choice of node D must come.
      if (double.match?.inCorso) server.push(double.finish('vittoria'));
      const choice = nextStep.opzioni?.[0]?.etichetta;
      await page.getByRole('button', {name: choice, exact: true}).waitFor({timeout: 5000}).catch(() => {});
      const view = await page.locator('.career-board').isVisible() ? 'mappa'
        : choice && await page.getByRole('button', {name: choice, exact: true}).isVisible() ? 'scelta' : 'altro';
      // Skipped: a click reached a button other than «Gioca» («Torna al tavolo» under the finger), the panel of the match in progress was
      // not on screen after the press, or the choice after the match is not.
      const skipped = !playing || view !== 'scelta' || events.some(e => e.kind === 'click' && e.target !== PRESSED);
      results.push({mode, playing, view, skipped, events});
      console.log(`${mode}: ${playing ? 'partita in corso' : 'pannello sparito'}, poi ${view}${skipped ? ', saltato' : ''}`);
    } finally {
      await context.close();
    }
  }
} finally {
  await browser.close();
}
const count = mode => `${results.filter(r => r.mode === mode && r.skipped).length}/${results.filter(r => r.mode === mode).length}`;
const summary = {tap: count('tap'), click: count('click')};
await mkdir(dirname(out), {recursive: true});
await writeFile(out, JSON.stringify({giro: label, base, summary, results}));
console.log(`Saltato col tocco ${summary.tap}, col clic ${summary.click}: ${out}`);
process.exit(results.some(r => r.skipped) ? 1 : 0);
