// CA-0g G6 (DC22 (2)): the touch probe of node D, as in G5. Edge with touch at 390×844, second trace of the trial played up to step 12
// (zero-based), then «Vinci» in the simulated encounter of node D: 8 taps and 3 mouse clicks, each in a fresh context. A press skips the
// choice that follows when a second click reaches another button (G5: 8/8 by touch, 0/3 by click). It runs against a running Careers
// preview: BM_CLIENT (default http://127.0.0.1:4320). BM_PROBE_LABEL names the run; the JSON goes to BM_PROBE_OUT (default %TEMP%).
// It exits 0 only with 0/8 and 0/3.
import {chromium} from '@playwright/test';
import {mkdir, readFile, writeFile} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {dirname, join} from 'node:path';

const load = async path => JSON.parse(await readFile(new URL(path, import.meta.url), 'utf8'));
const traces = await load('../../tools/carriere/tracce/prova.json');
const {carriera: trial} = await load('../../tools/carriere/pacchetti/prova.json');
const base = process.env.BM_CLIENT ?? 'http://127.0.0.1:4320';
const label = process.env.BM_PROBE_LABEL ?? 'g6';
const out = process.env.BM_PROBE_OUT ?? join(tmpdir(), 'bm-career-touch', `tocco-d-${label}.json`);
const moves = traces.casi[1].mosse;
const UNTIL = 12;
if (moves[UNTIL + 1].azione.tipo !== 'vinci' || moves[UNTIL + 1].stato.giro.nodo !== 'nodo-d') throw new Error('La traccia non porta a «Vinci» nel nodo D');
const next = moves[UNTIL + 1].stato.giro;
const nextStep = trial.nodi.find(node => node.id === next.nodo).passi[next.passo];

/** In the page: every pointerup and click on a button, with the pointer and whether the browser made it. */
function listen() {
  window.__probe = [];
  for (const kind of ['pointerup', 'click']) document.addEventListener(kind, event => {
    const button = event.target instanceof Element ? event.target.closest('button') : null;
    window.__probe.push({kind, target: button?.textContent?.trim() ?? button?.getAttribute('aria-label') ?? null,
      pointer: event.pointerType ?? '', trusted: event.isTrusted});
  }, true);
}

async function reachD(page) {
  const button = name => page.getByRole('button', {name, exact: true}).first();
  await page.goto(`${base}/#/carriera/prova`);
  await page.locator('.career-board[data-ready=yes]').waitFor();
  for (let index = 1; index <= UNTIL; index++) {
    const action = moves[index].azione;
    switch (action.tipo) {
      case 'entra':
        await button(trial.nodi.find(node => node.id === action.nodo).titolo).click();
        // G6 opens the card and enters from «Entra»; the base (G5) enters from the node itself.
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
        const before = await stage.getAttribute('data-step');
        for (let i = 0; i < 60 && (await stage.getAttribute('data-step').catch(() => null)) === before; i++) {
          if (await page.locator('.career-next.cut').count()) await page.waitForTimeout(750);
          await button('Avanti').click();
          await page.waitForTimeout(60);
        }
        break;
      }
      case 'salta': await button('Salta').click(); break;
      case 'perdi': await button('Perdi').click(); break;
      default: throw new Error(`Mossa inattesa: ${action.tipo}`);
    }
  }
  await button('Vinci').waitFor();
}

const browser = await chromium.launch({channel: 'msedge'});
const results = [];
try {
  for (const mode of [...Array(8).fill('tap'), ...Array(3).fill('click')]) {
    const context = await browser.newContext({viewport: {width: 390, height: 844}, hasTouch: true, deviceScaleFactor: 1});
    const page = await context.newPage();
    page.setDefaultTimeout(15000);
    try {
      await reachD(page);
      await page.evaluate(listen);
      const win = page.getByRole('button', {name: 'Vinci', exact: true});
      if (mode === 'tap') await win.tap(); else await win.click();
      await page.waitForTimeout(800);
      const choice = nextStep.opzioni?.[0]?.etichetta;
      const view = await page.locator('.career-board').isVisible() ? 'mappa'
        : choice && await page.getByRole('button', {name: choice, exact: true}).isVisible() ? 'scelta' : 'altro';
      const events = await page.evaluate(() => window.__probe);
      // Skipped: a click reached a button other than «Vinci», or the choice after «Vinci» is no longer on screen.
      const skipped = view !== 'scelta' || events.some(e => e.kind === 'click' && e.target !== 'Vinci');
      results.push({mode, view, skipped, events});
      console.log(`${mode}: ${view}${skipped ? ', scelta saltata' : ''}`);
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
console.log(`Saltata col tocco ${summary.tap}, col clic ${summary.click}: ${out}`);
process.exit(results.some(r => r.skipped) ? 1 : 0);
