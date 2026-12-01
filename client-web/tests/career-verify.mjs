// CA-0g G2, VerifyCareers: the «prova» with the real scene in Edge, at 1366x768, 844x390 and 390x844 (BM_MEASURES to change them), as a guest
// and with no game server. It serves dist (built with -Careers by run.ps1) with its own `vite preview` on BM_PORT (default 4321), plays the
// second conformity trace of G0 (all eight nodes, both endings) through the visible controls, and checks on the way the scene measures
// (window of two lines, portrait heights, two on stage), the texture peak per screen (32 MiB, DC11 (4)), that leaving a node releases its
// images, that Russo One is loaded, no error, no request to the game server. Fallbacks used are listed, not failed. Report and captures go to
// BM_OUT (default %TEMP%/bm-career-verify). Exclusive: Playwright (one at a time on the machine).
import {chromium} from '@playwright/test';
import assert from 'node:assert/strict';
import {spawn} from 'node:child_process';
import {mkdir, readFile, writeFile} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {join} from 'node:path';

const load = async path => JSON.parse(await readFile(new URL(path, import.meta.url), 'utf8'));
const traces = await load('../../tools/carriere/tracce/prova.json');
const trial = (await load('../../tools/carriere/pacchetti/prova.json')).carriera;
const cast = await load('../../tools/carriere/cast.json');
const port = Number(process.env.BM_PORT ?? 4321);
const base = `http://127.0.0.1:${port}`;
const out = process.env.BM_OUT ?? join(tmpdir(), 'bm-career-verify');
const measures = (process.env.BM_MEASURES ?? '1366x768,844x390,390x844').split(',').map(m => m.split('x').map(Number));
const MiB = 1024 * 1024, CEILING = 32 * MiB;
const PANEL_VIEWS = new Set(['fine', 'scelta', 'partita', 'catena', 'sconfitta']);
// Captures for the owner: the first line of node A (Piera alone), a cut of node A (two on stage), node B with the bike, node F at night.
const CAPTURES = {'nodo-a': 'a-piera', 'nodo-b': 'b-bici', 'nodo-f': 'f-vicolo'};

await mkdir(out, {recursive: true});
const preview = spawn(process.execPath, ['node_modules/vite/bin/vite.js', 'preview', '--port', String(port), '--strictPort'],
  {cwd: new URL('..', import.meta.url), env: {...process.env, BM_PORT: String(port)}, stdio: 'pipe'});
const stopPreview = () => { if (!preview.killed) preview.kill(); };
for (let i = 0; ; i++) {
  try { if ((await fetch(base)).ok) break; } catch {}
  if (i > 100) { stopPreview(); throw new Error(`Anteprima non raggiungibile su ${base}`); }
  await new Promise(resolve => setTimeout(resolve, 200));
}

const browser = await chromium.launch({channel: 'msedge', headless: process.env.BM_HEADED !== '1'});
const report = {date: new Date().toISOString(), base, measures: {}};
let failed = false;
try {
  for (const [width, height] of measures) {
    const label = `${width}x${height}`;
    const page = await browser.newPage({viewport: {width, height}});
    const errors = [], warnings = [], serverRequests = [], browserNotes = [];
    page.on('pageerror', error => errors.push(error.message));
    page.on('console', message => {
      // Edge reports a policy violation when SockJS (the game client, in the main bundle) listens to «unload» at load time: pre-existing, noted, not an error of the careers.
      if (message.type() === 'error' && /^Permissions policy violation: unload/.test(message.text())) browserNotes.push(message.text());
      else if (message.type() === 'error') errors.push(`${message.text()} (${message.location().url})`);
      if (message.type() === 'warning' && /Ripiego/.test(message.text())) warnings.push(message.text());
    });
    page.on('request', request => { if (/^\/(rest|ws)\//.test(new URL(request.url()).pathname)) serverRequests.push(request.url()); });
    const result = {checks: 0, steps: 0, geometry: [], peak: 0, peakNode: null, released: [], fallbacks: [], captures: []};
    const check = (ok, message) => { result.checks++; assert.ok(ok, `${label}: ${message}`); };
    try {
      await page.goto(`${base}/#/carriera/prova`);
      const stage = page.locator('.career-stage');
      const scene = page.getByRole('group', {name: 'Scena'});
      const click = async name => { await page.getByRole('button', {name, exact: true}).first().click(); };
      const settled = async () => {
        await page.waitForFunction(() => {
          const el = document.querySelector('.career-stage');
          return !el || el.getAttribute('data-ready') === 'yes';
        }, null, {timeout: 15000});
      };
      // Measures of the scene in view, compared with the specification (specifica-asset.md, «Come appare la scena»).
      const measure = async tag => {
        const m = await page.evaluate(() => {
          const rect = el => el?.getBoundingClientRect();
          const dialog = rect(document.querySelector('.career-dialog'));
          const text = document.querySelector('.career-text');
          const visible = document.querySelector('.career-visible');
          const lines = visible ? new Set([...visible.getClientRects()].map(r => Math.round(r.top))).size : 0;
          const figures = [...document.querySelectorAll('.career-portrait:not([aria-hidden])')].map(el => {
            const r = el.getBoundingClientRect(), style = getComputedStyle(el);
            return {who: el.dataset.who, place: el.dataset.place, focus: el.dataset.focus, moving: el.dataset.moving, top: r.top, height: r.height,
              width: r.width, left: r.left, filter: style.filter, z: Number(style.zIndex), layoutHeight: el.offsetHeight};
          });
          return {width: innerWidth, height: innerHeight, dialog: dialog && {top: dialog.top, height: dialog.height},
            textPx: text ? parseFloat(getComputedStyle(text).fontSize) : null, textHeight: text?.clientHeight ?? null,
            lineHeight: text ? parseFloat(getComputedStyle(text).lineHeight) : null, visibleLines: lines, figures,
            font: getComputedStyle(text ?? document.body).fontFamily, russo: document.fonts.check('20px "Russo One"'),
            overflow: document.documentElement.scrollWidth > innerWidth, view: document.querySelector('.career-stage')?.dataset.view ?? null,
            panel: document.querySelector('.career-panel')?.textContent.trim().length ?? null};
        });
        check(!m.overflow, `${tag}: no horizontal overflow`);
        // A panel over the scene only for choices, encounters, defeat and end, never empty (the lines show only the scene).
        if (m.view) check(PANEL_VIEWS.has(m.view) ? m.panel > 0 : m.panel === null, `${tag}: panel ${m.panel} in the view ${m.view}`);
        if (m.dialog) {
          check(Math.abs(m.textHeight - 2 * m.lineHeight) < 1.5, `${tag}: the text area is two lines (${m.textHeight} for ${m.lineHeight})`);
          check(m.visibleLines <= 2, `${tag}: at most two lines in view (${m.visibleLines})`);
          check(m.textPx <= (height > width ? 24 : 34), `${tag}: body ${m.textPx}`);
          check(m.russo && /Russo One/.test(m.font), `${tag}: Russo One in the window (${m.font})`);
          const share = m.dialog.height / height;
          check(share < 0.32, `${tag}: window ${share.toFixed(3)} of the height`);
        }
        const portrait = height > width;
        for (const f of m.figures) {
          const wanted = height * (portrait ? 0.75 : 0.85);
          check(Math.abs(f.layoutHeight - wanted) < 1.5, `${tag}: ${f.who} ${f.layoutHeight} px high, wanted ${wanted.toFixed(0)}`);
          if (m.dialog && f.moving === 'no') check(f.top + f.height > m.dialog.top, `${tag}: ${f.who} lower edge behind the window`);
        }
        if (m.figures.length === 2 && m.figures.every(f => f.moving === 'no')) {
          const speaks = m.figures.find(f => f.place === 'speaks'), reacts = m.figures.find(f => f.place === 'reacts');
          check(speaks && reacts, `${tag}: one speaks, one reacts`);
          check(reacts.left + reacts.width / 2 > speaks.left + speaks.width / 2, `${tag}: whoever reacts on the right`);
          check(/brightness\(0\.7/.test(reacts.filter) && speaks.focus === 'yes' && reacts.z < speaks.z, `${tag}: whoever reacts darker and behind`);
          const head = who => cast.personaggi[who].animazione.maglia.testa.raggio;
          const ratio = (reacts.width * head(reacts.who)) / (speaks.width * head(speaks.who));
          check(Math.abs(ratio - 0.8) < 0.02, `${tag}: head of whoever reacts at ${ratio.toFixed(3)} of the speaker`);
        }
        result.geometry.push({tag, ...m});
        return m;
      };
      const stats = () => page.evaluate(() => window.__bmCareerTextures?.() ?? null);
      const capture = async (name) => {
        await page.waitForTimeout(1600);  // entrances (Piera 1.5 s) finished
        const file = `${label}-${name}.jpg`;
        await page.screenshot({path: join(out, file), type: 'jpeg', quality: 72});
        result.captures.push(file);
      };
      const step = () => stage.getAttribute('data-step').catch(() => null);
      const view = () => stage.getAttribute('data-view').catch(() => 'mappa');

      await click('Rimetti la lettera al suo posto');
      const moves = traces.casi[1].mosse;
      let lastNode = null;
      for (const [index, move] of moves.entries()) {
        if (index === 0) continue;
        const action = move.azione;
        const before = await step();
        switch (action.tipo) {
          case 'nuovoGiro': await click('Nuovo giro'); break;
          case 'entra': await click(trial.nodi.find(node => node.id === action.nodo).titolo); break;
          case 'scegli': {
            const previous = moves[index - 1].stato.giro;
            await click(trial.nodi.find(node => node.id === previous.nodo).passi[previous.passo].opzioni[action.indice].etichetta);
            break;
          }
          case 'avanti': {
            await settled();
            // A tap completes the page or the cut, the next one turns it or goes on: tap until the step changes.
            for (let i = 0; i < 60 && (await step()) === before; i++) {
              const cutting = await page.locator('.career-next.cut').count();
              if (cutting) await page.waitForTimeout(750);
              await page.getByRole('button', {name: 'Avanti', exact: true}).click();
              await page.waitForTimeout(60);
            }
            check((await step()) !== before || (await view()) !== 'battuta', `move ${index}: Avanti went on`);
            break;
          }
          case 'salta': await click((await view()) === 'ritento' ? 'Salta il ritento' : 'Salta'); break;
          case 'vinci': await click('Vinci'); break;
          case 'perdi': await click('Perdi'); break;
          default: throw new Error(`Azione inattesa: ${action.tipo}`);
        }
        result.steps++;
        const giro = move.stato.giro;
        const onStage = await stage.count();
        if (onStage) {
          await settled();
          const node = giro.nodo;
          if (node !== lastNode && lastNode !== null) {
            const now = await stats();
            result.released.push({from: lastNode, to: node, node: now.node});
          }
          lastNode = node ?? lastNode;
          const tag = `${node}:${giro.passo}`;
          const m = await measure(tag);
          const first = CAPTURES[node] && (await view()) === 'battuta' && !result.captures.some(c => c.endsWith(`${CAPTURES[node]}.jpg`));
          if (first) await capture(CAPTURES[node]);
          // The two on stage during Piera's first line: wait for the first cut, then capture and measure.
          if (first && node === 'nodo-a') {
            await page.locator('.career-next.cut').waitFor({timeout: 30000});
            await page.waitForTimeout(900);
            const two = await measure('nodo-a:cut');
            check(two.figures.length === 2, `nodo-a:cut: two on stage (${two.figures.map(f => f.who)})`);
            await capture('a-due-in-scena');
          }
          void m;
        } else {
          // On the map: the scene is gone and so are its images and canvases.
          const now = await stats();
          if (now) check(now.images === 0 && now.canvases === 0, `map after ${lastNode}: textures released (${now.images} + ${now.canvases})`);
          await scene.first().waitFor();
        }
        const now = await stats();
        if (now && now.peak > result.peak) { result.peak = now.peak; result.peakNode = now.peakNode; }
      }
      await page.getByRole('heading', {name: 'Grappino scappa di nuovo'}).waitFor();
      await capture('fine');
      check(await page.getByText('Finali 2/2 · Achievement 4/4', {exact: false}).isVisible(), 'both endings and four achievements');
      const final = await stats();
      result.peak = Math.max(result.peak, final?.peak ?? 0);
      result.fallbacks = [...new Set([...(final?.fallbacks ?? []), ...warnings])];
      check(result.peak > 0 && result.peak <= CEILING, `texture peak ${(result.peak / MiB).toFixed(2)} MiB within 32 MiB`);
      check(errors.length === 0, `no errors: ${errors.join(' | ')}`);
      check(serverRequests.length === 0, 'no request to the game server');
      await page.getByRole('link', {name: 'Esci', exact: true}).first().click();
      await page.getByTestId('home').waitFor();
      result.peakMiB = +(result.peak / MiB).toFixed(2);
      console.log(`${label}: ${result.steps} moves, ${result.checks} checks, peak ${result.peakMiB} MiB (${result.peakNode}), fallbacks ${result.fallbacks.length}, captures ${result.captures.length}`);
    } catch (error) {
      failed = true;
      result.error = String(error?.stack ?? error);
      await page.screenshot({path: join(out, `${label}-errore.png`)}).catch(() => {});
      console.error(`${label}: ${error?.message ?? error}`);
    } finally {
      result.errors = errors;
      result.browserNotes = [...new Set(browserNotes)];
      report.measures[label] = result;
      await page.close();
    }
  }
} finally {
  await browser.close();
  stopPreview();
  await writeFile(join(out, 'career-verify.json'), JSON.stringify(report));
  console.log(`Rapporto: ${join(out, 'career-verify.json')}`);
}
if (failed) process.exit(1);
