// CA-0g G7 (DC36 (3)): how long a tap on a board node takes to show its card, and a tap on «Chiudi» to hide it. Edge at 390×844 and
// 844×390 with touch, density 3, CPU slowed 4× (as CareerBench), against a running Careers preview (`./client-web/run.ps1 -Task Serve
// -Careers`, BM_CLIENT, default http://127.0.0.1:4320) and the double of the server (tests/career-server-double.mjs). Per tap the Event
// Timing API of the browser gives the time from the touch to the next frame drawn (`duration`, in steps of 8 ms, reported from 16 ms up)
// and the main-thread time of the tap's handlers (`processing`: React's render and commit, the style and layout that `showModal` forces);
// a PerformanceObserver on long tasks gives the work around it. Every card is opened once before measuring (its first opening shapes its
// text). BM_TAPS taps per viewport (default 12, each an open and a close). JSON to BM_PROBE_OUT (default %TEMP%/bm-career-tap/<label>.json).
// It exits 1 when the median `processing` of the opens plus that of the closes exceeds BM_TAP_LIMIT ms (default 50 at 4×), or when the
// pauses differ from before G7. The `duration` is reported, not judged: in Edge it is mostly the compositor at density 3, which this
// machine's GPU decides, while the handlers' work is what grows on a phone (CA-0g G7 on this laptop: before 58–69 ms, after 29–46 ms).
import {chromium} from '@playwright/test';
import {mkdir, writeFile} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {dirname, join} from 'node:path';
import {careerServerDouble, routeCareerServer} from './career-server-double.mjs';

const base = process.env.BM_CLIENT ?? 'http://127.0.0.1:4320';
const label = process.env.BM_PROBE_LABEL ?? 'g7';
const out = process.env.BM_PROBE_OUT ?? join(tmpdir(), 'bm-career-tap', `${label}.json`);
const taps = Number(process.env.BM_TAPS ?? 12);
const limit = Number(process.env.BM_TAP_LIMIT ?? 50);
const rate = Number(process.env.BM_CPU ?? 4);
const VIEWPORTS = [[390, 844], [844, 390]];

/** In the page: every event-timing entry of a tap and the long tasks. */
function observe() {
  window.__events = [];
  window.__long = [];
  new PerformanceObserver(list => {
    for (const e of list.getEntries()) window.__events.push({name: e.name, id: e.interactionId, start: e.startTime, duration: e.duration,
      processing: e.processingEnd - e.processingStart, delay: e.processingStart - e.startTime});
  }).observe({type: 'event', durationThreshold: 16, buffered: true});
  new PerformanceObserver(list => { for (const e of list.getEntries()) window.__long.push({start: e.startTime, duration: e.duration}); })
    .observe({type: 'longtask', buffered: true});
}

const median = values => { const s = [...values].sort((a, b) => a - b); return s.length ? s[Math.floor((s.length - 1) / 2)] : null; };
/** The worst entry of the interaction that starts at or after `from`: below 16 ms the browser reports nothing, counted as 16. */
async function measure(page, from) {
  await page.evaluate(() => new Promise(resolve => requestAnimationFrame(() => requestAnimationFrame(() => setTimeout(resolve, 120)))));
  return page.evaluate(from => {
    const events = window.__events.filter(e => e.start >= from && ['pointerdown', 'pointerup', 'click'].includes(e.name));
    const long = window.__long.filter(e => e.start >= from).reduce((sum, e) => sum + e.duration, 0);
    return {duration: Math.max(16, ...events.map(e => e.duration)), processing: events.reduce((sum, e) => sum + e.processing, 0),
      long, names: events.map(e => `${e.name}:${Math.round(e.duration)}`)};
  }, from);
}

const browser = await chromium.launch({channel: 'msedge'});
const report = {date: new Date().toISOString(), base, label, cpu: rate, limit, viewports: {}};
let failed = false;
try {
  for (const [width, height] of VIEWPORTS) {
    const tag = `${width}x${height}`;
    const context = await browser.newContext({viewport: {width, height}, hasTouch: true, deviceScaleFactor: 3});
    await context.addInitScript(observe);
    const page = await context.newPage();
    page.setDefaultTimeout(30000);
    await routeCareerServer(page, careerServerDouble(), {user: 'Prova'});
    await page.goto(`${base}/#/carriera/prova`);
    await page.getByLabel('Nome').fill('Prova');
    await page.getByLabel('Password').fill('prova');
    await page.getByRole('button', {name: 'Siediti al tavolo', exact: true}).click();
    await page.locator('.career-board[data-ready=yes]').waitFor();
    // The opening of the board (pins, strings, notes) runs its course first: the taps measure the board at rest, live.
    await page.waitForTimeout(6000);
    const nodes = await page.locator('[data-board-node]').evaluateAll(list => list.map(el => el.getAttribute('data-board-node')));
    // One round of every card first, not measured: the first opening of each card shapes its text once, before and after alike.
    for (const id of nodes) {
      await page.locator(`[data-board-node="${id}"]`).tap();
      await page.locator('dialog.career-board-card[open]').getByRole('button', {name: 'Chiudi', exact: true}).tap();
      await page.locator('dialog.career-board-card[open]').waitFor({state: 'detached'});
    }
    // Two animated pieces like the highlighter's strokes and the squashed fly (the board has them only at some openings), to see which
    // stops while a card is read.
    await page.evaluate(() => {
      const ns = 'http://www.w3.org/2000/svg', live = document.querySelector('.career-board-live');
      const g = live.appendChild(document.createElementNS(ns, 'g'));
      g.setAttribute('data-board-highlight', 'sonda');
      const path = g.appendChild(document.createElementNS(ns, 'path'));
      path.setAttribute('d', 'M0,0 L1,1');
      path.setAttribute('style', '--length: 2; --delay: 0s; --duration: 600s');
      const fly = live.appendChild(document.createElementNS(ns, 'g'));
      fly.setAttribute('class', 'career-board-squashed');
    });
    const cdp = await context.newCDPSession(page);
    await cdp.send('Emulation.setCPUThrottlingRate', {rate});
    const result = {open: [], close: []};
    // What must not change: while a card is read the squashed fly stands still and the highlighter's strokes go on, as before G7 and in
    // the prototype; once the card is closed both go on.
    const playState = () => page.evaluate(() => [...document.querySelectorAll('[data-board-highlight="sonda"] > path, .career-board-live > .career-board-squashed')]
      .map(piece => getComputedStyle(piece).animationPlayState));
    for (let i = 0; i < taps; i++) {
      const id = nodes[i % nodes.length];
      let from = await page.evaluate(() => performance.now());
      await page.locator(`[data-board-node="${id}"]`).tap();
      await page.locator('dialog.career-board-card[open]').waitFor();
      result.open.push({id, ...await measure(page, from)});
      if (i === 0) result.pausedOpen = await playState();
      from = await page.evaluate(() => performance.now());
      await page.locator('dialog.career-board-card[open]').getByRole('button', {name: 'Chiudi', exact: true}).tap();
      await page.locator('dialog.career-board-card[open]').waitFor({state: 'detached'});
      result.close.push({id, ...await measure(page, from)});
      if (i === 0) result.pausedClosed = await playState();
    }
    const highlightOk = result.pausedOpen.join() === 'running,paused' && result.pausedClosed.join() === 'running,running';
    if (!highlightOk) failed = true;
    await cdp.send('Emulation.setCPUThrottlingRate', {rate: 1});
    for (const kind of ['open', 'close']) {
      result[`${kind}Median`] = {duration: median(result[kind].map(x => x.duration)), processing: +median(result[kind].map(x => x.processing)).toFixed(1),
        long: +median(result[kind].map(x => x.long)).toFixed(1)};
    }
    result.handlers = +(result.openMedian.processing + result.closeMedian.processing).toFixed(1);
    if (result.handlers > limit) failed = true;
    report.viewports[tag] = result;
    console.log(`${tag} CPU ${rate}×: gestori ${result.handlers} ms (limite ${limit}); apertura mediana ${result.openMedian.duration} ms (gestori ${result.openMedian.processing} ms, lunghi ${result.openMedian.long} ms), ` +
      `chiusura ${result.closeMedian.duration} ms (gestori ${result.closeMedian.processing} ms, lunghi ${result.closeMedian.long} ms); ` +
      `pause ${highlightOk ? 'come prima' : 'ROSSO'} (evidenziatore e mosca col cartoncino aperto ${result.pausedOpen.join(',')}, chiuso ${result.pausedClosed.join(',')})`);
    await context.close();
  }
} finally {
  await browser.close();
  await mkdir(dirname(out), {recursive: true});
  await writeFile(out, JSON.stringify(report));
  console.log(`Rapporto: ${out}`);
}
process.exit(failed ? 1 : 0);
