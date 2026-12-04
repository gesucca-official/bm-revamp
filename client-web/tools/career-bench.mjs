// CA-0g G3, CareerBench: the fluidity bench of the prototype (prototipi/carriere/strumenti/banco.mjs) on the client scene. It records the
// first scene of the «prova» (Piera with the cuts on whoever listens, then Mara and Spazienzio) at full rate, at 1366x768 and 390x844, with
// the CPU at 1x and 4x, and counts the defects by itself, with the prototype's definitions and thresholds. With no game server: since CA-0f
// F4 (DC32 (3)) each round signs in on the career page and talks to the double of the server (tests/career-server-double.mjs, inside
// Playwright, so no Java process loads the machine during the measure); a match is «Gioca» and the outcome is pushed by the double. On its
// own `vite preview` (BM_PORT, default 4322) of a dist built with the careers switch on (run.ps1 does it). Output in BM_OUT (default
// %TEMP%/bm-career-bench): bench.md, bench.json and the frames of the defects. BM_BENCH=v-4x runs only the rounds whose name contains it.
// Exclusive: it is a measure and runs alone on the machine.
//
// Where it looks:
// - in the page, at every frame: how long the frame lasted and how each portrait is (canvas visible, rectangle, opacity, which image);
// - in the CDP screencast of Edge, the frames of the screen, analysed afterwards in a page apart.
// The uniform grey background is a style injected by the tool; nothing in src knows about the bench.
// Defects:
// - long: more than 50 ms between a frame and the next (reported apart: it depends on the machine, it is not a visible defect by itself);
// - empty: a portrait on stage with no visible canvas;
// - flicker: in the portrait box, a frame very different from the one before and the one after, which are alike (A-B-A);
// - jump: the same portrait moving or changing size in one frame by more than 3% of its height;
// - veil: pixels that are not grey around the figure, outside its enlarged silhouette (with two on stage, outside both).
// G4 adds the mouth crop and its use on stage, plus Piera's change of expression in node D. G6 adds the living board, as the prototype
// bench did: after node A (notes coming off, a torn note, the highlighter, the loose letter that trembles and falls) and after node B (the
// «sei qui» pin travelling, the strings it takes back). The board has no portraits: there, as in the prototype, only long frames count, and
// empty, flicker, jump, veil and mouth do not apply.
//
// BM_DEFECT=1 is the proof of the detectors: a portrait hidden for one frame on purpose in all four rounds, then one round per detector
// with its own injected case. It exits 0 only if every injected case is found. Without it, it exits 0 only with zero visible defects.
import {chromium} from '@playwright/test';
import {spawn} from 'node:child_process';
import {createHash} from 'node:crypto';
import {createRequire} from 'node:module';
import {mkdir, readFile, readdir, rm, writeFile} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import {fileURLToPath} from 'node:url';
import {ENTRANCE} from '../src/career/motion.ts';
import {careerServerDouble, routeCareerServer} from '../tests/career-server-double.mjs';

const web = fileURLToPath(new URL('..', import.meta.url));
const out = process.env.BM_OUT ?? join(tmpdir(), 'bm-career-bench');
const port = Number(process.env.BM_PORT ?? 4322);
const base = `http://127.0.0.1:${port}`;
const only = process.env.BM_BENCH;
const defectRun = process.env.BM_DEFECT === '1';
const BUDGET = 900_000;
const SIZES = {o: {width: 1366, height: 768}, v: {width: 390, height: 844}};
const VISIBLE = ['empty', 'flicker', 'jump', 'veil', 'mouth', 'expression'];
const NAMES = {long: 'lunghi', empty: 'vuoti', flicker: 'lampeggi', jump: 'salti', veil: 'veli', mouth: 'bocche fuori battuta', expression: 'cambio espressione'};
const NOT_COVERED = {bacheca: 'solo fotogrammi lunghi: senza ritratti, vuoti, lampeggi, salti, veli e bocche non si applicano'};

const load = async path => JSON.parse(await readFile(new URL(path, import.meta.url), 'utf8'));
const cast = await load('../../tools/carriere/cast.json');
const trial = (await load('../../tools/carriere/pacchetti/prova.json')).carriera;
const inventory = await load('../career-assets/inventory.json');
const sharp = createRequire(import.meta.url)('../../client-c0/revision/node_modules/sharp');
const times = Object.fromEntries(Object.entries(cast.personaggi).map(([who, c]) => [who, c.tempoAnimazioni ?? 1]));
const lastSpeaker = cast.personaggi.spazienzio.nome;

let browser, preview;
async function finish(code) {
  clearTimeout(deadline);
  try { await browser?.close(); } catch { /* nothing left to close */ }
  preview?.kill();
  process.exit(code);
}
const deadline = setTimeout(() => { console.error(`career-bench: oltre ${BUDGET / 60000} minuti, interrotto`); void finish(1); }, BUDGET);

/** The sampler, in the page: a frame loop that notes the duration and the state of every portrait; with `defect`, it injects it. */
function sampler({times, entrance, defect}) {
  const bench = window.__bench = {samples: [], injected: [], active: false};
  const first = new WeakMap();  // when a portrait first showed its image, and whether its entrance is over
  let before = null, settledSince = null, undo = null;
  // Inject before the first sample of the new source, so only a cross-source comparison can detect this case.
  if (defect === 'expression-jump') new MutationObserver(records => {
    if (!bench.active || bench.injected.length) return;
    for (const {target, oldValue} of records) {
      if (target.dataset.who !== 'piera' || oldValue !== 'piera-contenta.webp' || target.dataset.src !== 'piera-brilla.webp') continue;
      target.style.translate = '0 10%';
      undo = {frames: 1, undo: () => { target.style.translate = ''; }};
      bench.injected.push({kind: defect, t: performance.timeOrigin + performance.now(), src: target.dataset.src});
      break;
    }
  }).observe(document, {subtree: true, attributes: true, attributeFilter: ['data-src'], attributeOldValue: true});
  const visible = surface => {
    const style = getComputedStyle(surface);
    const hasPixels = surface.tagName === 'CANVAS' ? surface.width > 0 && surface.height > 0 : surface.naturalWidth > 0;
    return hasPixels && style.visibility !== 'hidden' && style.display !== 'none' && Number(style.opacity) > 0.05;
  };
  const read = (e, now) => {
    const r = e.getBoundingClientRect(), canvases = [...e.querySelectorAll('canvas, img')];
    const src = e.dataset.src ?? '';
    const seen = first.get(e) ?? {at: null, over: false};
    if (src && seen.at === null) seen.at = now;
    // data-moving is also «yes» while sliding to a place, which the prototype looked at: only the entrance is left out.
    if (seen.at !== null && (e.dataset.moving === 'no' || now - seen.at > entrance / (times[e.dataset.who] ?? 1) * 1000 + 50)) seen.over = true;
    first.set(e, seen);
    const fade = e.dataset.fade === undefined ? 1 : Number(e.dataset.fade);
    const alpha = canvases.map(c => Number(getComputedStyle(c).opacity));
    return {x: r.x, y: r.y, w: r.width, h: r.height, opacity: Number(getComputedStyle(e).opacity), canvas: r.width > 0 && canvases.some(visible), src,
      leaving: e.dataset.testid === 'career-portrait-leaving', entering: !seen.over, dissolving: fade < 1 || alpha.some(a => a > 0.01 && a < 0.99),
      moving: e.dataset.moving, fade, who: e.dataset.who, speaking: e.dataset.testid === 'career-portrait',
      mouth: e.dataset.mouth, writing: e.dataset.writing, mouthReady: e.dataset.mouthReady};
  };
  const inject = (element, kind) => {
    const canvases = [...element.querySelectorAll('canvas')];
    if (kind === 'hidden' || kind === 'expression') {
      const surfaces = [...element.querySelectorAll('canvas, img')].filter(visible);
      const values = surfaces.map(surface => surface.style.visibility);
      for (const surface of surfaces) surface.style.visibility = 'hidden';
      return {frames: 1, undo: () => { surfaces.forEach((surface, i) => { surface.style.visibility = values[i]; }); }};
    }
    if (kind === 'flicker') { for (const c of canvases) c.style.filter = 'invert(1)'; return {frames: 1, undo: () => { for (const c of canvases) c.style.filter = ''; }}; }
    if (kind === 'jump') { element.style.translate = '0 10%'; return {frames: 1, undo: () => { element.style.translate = ''; }}; }
    if (kind === 'veil') {
      const stain = document.createElement('div');
      stain.style.cssText = 'position:absolute;left:0;top:0;width:45%;height:25%;background:#222;z-index:-1';
      element.appendChild(stain);
      return {frames: 12, undo: () => stain.remove()};
    }
    const until = performance.now() + 120;
    while (performance.now() < until) { /* a frame held on purpose */ }
    return {frames: 1, undo: () => {}};
  };
  const step = now => {
    if (bench.active) {
      const elements = [...document.querySelectorAll('[data-testid=career-portrait], [data-testid=career-portrait-reacts], [data-testid=career-portrait-leaving]')];
      const portraits = elements.map(e => read(e, now));
      bench.samples.push({t: performance.timeOrigin + now, dt: before === null ? 0 : now - before, portraits});
      // After sampling, so that the injected state lives exactly one painted frame and the sample of the next one sees it.
      if (undo) { if (--undo.frames === 0) { undo.undo(); undo = null; } }
      else if (defect && defect !== 'expression-jump' && bench.injected.length < 1) {
        const still = portraits.length > 0 && portraits.every(p => !p.leaving && !p.entering && !p.dissolving && p.moving === 'no' && p.canvas && p.opacity >= 0.99);
        settledSince = still ? settledSince ?? now : null;
        const target = defect === 'expression' ?
          portraits.findIndex(p => p.src === 'piera-brilla.webp' && p.dissolving && p.canvas) :
          still && now - settledSince > 300 ? 0 : -1;
        if (target >= 0) {
          undo = inject(elements[target], defect);
          bench.injected.push({kind: defect, t: performance.timeOrigin + now, src: portraits[target].src});
          settledSince = null;
        }
      }
    }
    before = now;
    requestAnimationFrame(step);
  };
  requestAnimationFrame(step);
}

async function play(page, size) {
  const stage = page.locator('.career-stage');
  await page.getByRole('button', {name: `Continua verso ${trial.nodi[0].titolo}`, exact: true}).click();
  await page.locator('.career-stage[data-ready=yes]').waitFor();
  let reached = false;
  for (let i = 0; i < 40 && !reached; i++) {
    const {who, step} = await stage.evaluate(el => ({who: el.querySelector('.career-name')?.textContent, step: el.dataset.step}));
    reached = who === lastSpeaker;
    if (reached) break;
    // Let each of Mara's pages write to completion before tapping. At 4× a fixed tap can skip the part that opens her mouth.
    if (who === cast.personaggi.mara.nome) await page.locator('.career-next.waiting').waitFor({timeout: 8000});
    else await page.waitForTimeout(900);
    // Piera can be interrupted while this tap is waiting. The tap belongs to her line, not to the next speaker.
    await stage.and(page.locator(`[data-step=${JSON.stringify(step)}]`))
      .click({position: {x: size.width / 2, y: size.height * 0.3}, timeout: 750}).catch(() => {});
  }
  await page.waitForTimeout(2500);
  return reached;
}

// CA-0f F4: the double of each page, and the match: «Gioca», then the outcome the double pushes, as the server does at the end of a match.
const doubles = new WeakMap();
async function win(page) {
  await page.getByRole('button', {name: 'Gioca', exact: true}).first().click();
  await page.getByRole('button', {name: 'Torna al tavolo', exact: true}).waitFor();
  const {double, server} = doubles.get(page);
  server.push(double.finish('vittoria'));
}

async function advanceUntil(page, wanted) {
  for (let attempt = 0; attempt < 50; attempt++) {
    if (await wanted.isVisible()) return;
    if (await page.locator('.career-next.cut').count()) await page.waitForTimeout(750);
    // CA-0f F4: a tap that sent an action waits for the server's answer (here the double's) before the next one.
    const {server} = doubles.get(page);
    const before = server.states;
    const sent = await page.getByRole('button', {name: 'Avanti', exact: true}).click({timeout: 1500}).then(() => true, () => false);
    for (let wait = 0; sent && wait < 20 && server.states === before; wait++) await page.waitForTimeout(50);
  }
  throw new Error('Il banco non ha raggiunto il passo atteso della prova');
}

async function prepareExpression(page) {
  const button = name => page.getByRole('button', {name, exact: true}).first();
  const open = async index => {
    await button(trial.nodi[index].titolo).click();
    await button('Entra').click();
    await page.locator('.career-stage[data-ready=yes]').waitFor();
  };
  await open(0);
  const mara = button('con Mara');
  await advanceUntil(page, mara);
  await mara.click();
  await open(1);
  await advanceUntil(page, button('Gioca'));
  await win(page);
  await open(3);
  await page.locator('[data-testid=career-portrait][data-src="piera-contenta.webp"]').waitFor();
}

/** G6: the board after node A and after node B, recorded while it moves; the scenes in between are not recorded. */
async function boardRounds(page, recording) {
  const button = name => page.getByRole('button', {name, exact: true}).first();
  const board = page.locator('.career-board[data-ready=yes]');
  const seen = {letter: false, notes: false, travel: false, tears: false};
  await button(`Continua verso ${trial.nodi[0].titolo}`).click();
  await advanceUntil(page, button('con Mara'));
  await button('con Mara').click();
  await board.waitFor();
  await recording(true);
  seen.notes = await page.locator('[data-detach]').count() > 0;
  seen.tears = await page.locator('[data-tearing]').count() > 0;
  // The loose letter of this opening (prova:allenta:1:1) trembles after four still seconds and falls.
  seen.letter = await page.locator('.career-board-live[data-letter=down]').waitFor({timeout: 30000}).then(() => true, () => false);
  await page.waitForTimeout(1000);
  await recording(false);
  await button(trial.nodi[1].titolo).click();
  await button('Entra').click();
  await advanceUntil(page, button('Gioca'));
  await win(page);
  await board.waitFor();
  await recording(true);
  seen.travel = await page.locator('[data-travel]').count() > 0;
  await page.locator('[data-travel]').waitFor({state: 'detached', timeout: 20000}).catch(() => { seen.travel = false; });
  await page.waitForTimeout(1500);
  await recording(false);
  return seen;
}

const BOARD_SEEN = {letter: 'lettera caduta', notes: 'note che si staccano', travel: 'spillo in viaggio', tears: 'nota strappata'};
const boardSeen = board => Object.entries(BOARD_SEEN).map(([k, label]) => `${label} ${board[k] ? 'sì' : k === 'tears' ? 'no' : 'NO'}`).join(', ');

async function record(name, sizeKey, cpu, defect, scenario) {
  const size = SIZES[sizeKey];
  const context = await browser.newContext({viewport: size, deviceScaleFactor: 1});
  const page = await context.newPage();
  page.setDefaultTimeout(15000);
  await page.addInitScript(sampler, {times, entrance: ENTRANCE, defect});
  const errors = [];
  page.on('pageerror', error => errors.push(String(error)));
  page.on('request', request => {
    const path = new URL(request.url()).pathname;
    if (/^\/(rest|ws)\//.test(path) && path !== '/rest/sign-in/validate' && path !== '/ws/info') errors.push(`richiesta al server di gioco: ${request.url()}`);
  });
  const double = careerServerDouble();
  doubles.set(page, {double, server: await routeCareerServer(page, double, {user: 'Prova'})});
  const cdp = await context.newCDPSession(page);
  await page.goto(`${base}/#/carriera/prova`);
  await page.getByLabel('Nome').fill('Prova');
  await page.getByLabel('Password').fill('prova');
  await page.getByRole('button', {name: 'Siediti al tavolo', exact: true}).click();
  await page.locator('.career-board[data-ready=yes]').waitFor();
  await page.addStyleTag({content: '.career-stage{background:#808080!important}.career-bg,.career-sprite,.career-sign{visibility:hidden!important}'});
  if (scenario === 'expression') await prepareExpression(page);
  if (cpu > 1) await cdp.send('Emulation.setCPUThrottlingRate', {rate: cpu});
  const frames = [];
  cdp.on('Page.screencastFrame', f => {
    frames.push({data: f.data, t: f.metadata.timestamp * 1000});
    cdp.send('Page.screencastFrameAck', {sessionId: f.sessionId}).catch(() => {});
  });
  const recording = async on => {
    await page.evaluate(on => { window.__bench.active = on; }, on);
    if (on) await cdp.send('Page.startScreencast', {format: 'jpeg', quality: 80, everyNthFrame: 1});
    else await cdp.send('Page.stopScreencast');
  };
  let reached, board = null;
  if (scenario === 'board') {
    board = await boardRounds(page, recording);
    // A torn note is counted when this path tears one; it is not required (it depends on the trial's choices).
    reached = board.letter && board.notes && board.travel;
  } else {
    await recording(true);
    if (scenario === 'expression') {
      await page.waitForTimeout(1700);
      const newExpression = page.locator('[data-testid=career-portrait][data-src="piera-brilla.webp"]');
      await advanceUntil(page, newExpression);
      await page.waitForTimeout(650);
      reached = await newExpression.isVisible();
    } else reached = await play(page, size);
    await cdp.send('Page.stopScreencast');
  }
  const {samples, injected} = await page.evaluate(() => window.__bench);
  await context.close();
  return {name, sizeKey, cpu, defect, scenario, samples, injected, frames, errors, reached, board, vw: size.width, vh: size.height};
}

/** The portrait images, by file name, for the silhouettes of the analysis page. */
const portraits = {};
const portraitDir = new URL('../career-assets/tutorial/ritratti/', import.meta.url);
for (const file of await readdir(portraitDir)) if (file.endsWith('.webp')) portraits[file] = `data:image/webp;base64,${(await readFile(new URL(file, portraitDir))).toString('base64')}`;

/** The analysis of the screen frames: box of each portrait, flicker, veil around the figure. */
async function analyse(page, g) {
  const portraitsAt = t => {
    let best = null, distance = Infinity;
    for (const s of g.samples) { const d = Math.abs(s.t - t); if (d < distance) { distance = d; best = s; } }
    // During an entrance, an exit or a cross-fade the figure is transparent on purpose: veil and flicker are not looked at.
    if (!best || best.portraits.some(p => p.leaving || p.entering || p.dissolving || p.opacity < 0.99)) return null;
    const seen = best.portraits.filter(p => p.canvas).sort((a, b) => a.src.localeCompare(b.src));
    return seen.length ? seen : null;
  };
  const all = g.frames.map(f => ({t: f.t, r: portraitsAt(f.t)}));
  const results = [];
  let state = null;
  for (let i = 0; i < all.length; i += 40) {
    const block = all.slice(i, i + 40).map((f, j) => ({...f, data: f.r ? g.frames[i + j].data : null, vw: g.vw, vh: g.vh}));
    const r = await analyseBlock(page, block, state);
    results.push(...r.results);
    state = r.state;
  }
  return results;
}
async function analyseBlock(page, block, state) {
  return page.evaluate(async ([block, state]) => {
    const silhouettes = (window.__silhouettes ??= new Map());
    const silhouette = src => {
      if (!window.__portraits[src]) return null;
      if (!silhouettes.has(src)) {
        const img = new Image(); img.src = window.__portraits[src];
        silhouettes.set(src, img.decode().then(() => {
          const c = new OffscreenCanvas(64, 96), x = c.getContext('2d'); x.drawImage(img, 0, 0, 64, 96);
          const a = x.getImageData(0, 0, 64, 96).data, m = new Uint8Array(64 * 96);
          for (let k = 0; k < m.length; k++) m[k] = a[k * 4 + 3] > 245 ? 1 : 0;  // only the full pixels: a dirty background is not the figure
          // Enlarged by three cells (about 5% of the width), as in the prototype, where the mesh bends the head by a few pixels.
          const wide = new Uint8Array(m.length);
          for (let y = 0; y < 96; y++) for (let x2 = 0; x2 < 64; x2++) {
            let s = 0;
            for (let dy = -3; dy <= 3 && !s; dy++) for (let dx = -3; dx <= 3 && !s; dx++) { const yy = y + dy, xx = x2 + dx; if (yy >= 0 && yy < 96 && xx >= 0 && xx < 64 && m[yy * 64 + xx]) s = 1; }
            wide[y * 64 + x2] = s;
          }
          return wide;
        }));
      }
      return silhouettes.get(src);
    };
    const results = [];
    const back = s => s ? {crop: s.crop && Float32Array.from(s.crop), src: s.src} : null;
    let prev = back(state?.prev), prev2 = back(state?.prev2);
    for (const f of block) {
      if (!f.data) { results.push({t: f.t, looked: false, veil: 0, flicker: false}); prev2 = prev; prev = {crop: null, src: null}; continue; }
      const bmp = await createImageBitmap(await (await fetch('data:image/jpeg;base64,' + f.data)).blob());
      const scale = bmp.width / f.vw;
      const masks = await Promise.all(f.r.map(r => silhouette(r.src)));
      // Where the two overlap, the one behind is not a veil of the one in front.
      const insideOther = (sx, sy, i) => f.r.some((r, j) => {
        if (j === i || !masks[j]) return false;
        const cx = Math.floor(((sx - r.x) / r.w) * 64), cy = Math.floor(((sy - r.y) / r.h) * 96);
        return cx >= 0 && cy >= 0 && cx < 64 && cy < 96 && masks[j][cy * 64 + cx] === 1;
      });
      const crop = new Float32Array(64 * 96 * f.r.length);
      let veil = 0;
      for (let i = 0; i < f.r.length; i++) {
        const q = f.r[i];
        const c = new OffscreenCanvas(64, 96), x = c.getContext('2d');
        x.drawImage(bmp, q.x * scale, q.y * scale, q.w * scale, q.h * scale, 0, 0, 64, 96);
        const px = x.getImageData(0, 0, 64, 96).data;
        for (let k = 0; k < 64 * 96; k++) crop[i * 64 * 96 + k] = (px[k * 4] + px[k * 4 + 1] + px[k * 4 + 2]) / 3;
        const s = masks[i];
        let own = 0;
        if (s) for (let k = 0; k < s.length; k++) {
          if (s[k]) continue;
          const cy = Math.floor(k / 64), cx = k % 64;
          const sx = q.x + (cx + 0.5) * q.w / 64, sy = q.y + (cy + 0.5) * q.h / 96;
          if (sx < 0 || sy < 0 || sx > f.vw || sy > f.vh * 0.78) continue;  // under the dialogue window nobody looks
          if (insideOther(sx, sy, i)) continue;
          if (Math.abs(px[k * 4] - 128) > 14 || Math.abs(px[k * 4 + 1] - 128) > 14 || Math.abs(px[k * 4 + 2] - 128) > 14) own++;
        }
        veil = Math.max(veil, own);  // the worse of the two
      }
      const mean = (a, b) => { let d = 0; for (let k = 0; k < a.length; k++) d += Math.abs(a[k] - b[k]); return d / a.length; };
      const src = f.r.map(r => r.src).join(',');
      let flicker = false;
      if (prev2?.crop && prev?.crop && prev.src === prev2.src && crop.length === prev.crop.length && prev.crop.length === prev2.crop.length) {
        const d1 = mean(prev2.crop, prev.crop), d2 = mean(prev.crop, crop), d3 = mean(prev2.crop, crop);
        flicker = d1 > 18 && d2 > 18 && d3 < Math.min(d1, d2) * 0.35;
      }
      results.push({t: f.t, looked: true, masked: masks.every(Boolean), veil, flicker});
      prev2 = prev; prev = {crop, src};
      bmp.close();
    }
    const serial = s => s ? {crop: s.crop ? Array.from(s.crop) : null, src: s.src} : null;
    return {results, state: {prev: serial(prev), prev2: serial(prev2)}};
  }, [block, state]);
}

const comparable = (a, b, dt) => dt <= 40 && !a.entering && !b.entering && !a.leaving && !b.leaving
  && a.opacity >= 0.99 && b.opacity >= 0.99;

function displacement(a, b) {
  const limit = 0.03 * Math.max(a.h, b.h);
  const centre = Math.abs(a.x + a.w / 2 - b.x - b.w / 2);
  const top = Math.abs(a.y - b.y), height = Math.abs(a.h - b.h);
  return {limit, centre, top, height, jumped: centre > limit || top > limit || height > limit};
}

/** The defects of a round, from the samples and the analysis of the screen. Same thresholds as the prototype. */
function defects(g, screen) {
  const dt = g.samples.map(s => s.dt).filter(x => x > 0);
  const sorted = [...dt].sort((a, b) => a - b);
  const long = g.samples.filter(s => s.dt > 50);
  const empty = g.samples.filter(s => s.portraits.some(p => !p.leaving && !p.canvas && p.opacity > 0.05));
  const jump = [];
  for (let i = 1; i < g.samples.length; i++) {
    const a = g.samples[i - 1], b = g.samples[i];
    for (const pb of b.portraits) {
      const pa = a.portraits.find(p => p.src === pb.src && p.leaving === pb.leaving);
      if (pa && comparable(pa, pb, b.dt) && displacement(pa, pb).jumped) jump.push({t: b.t, src: pb.src});
    }
  }
  // Veil: more than 200 cells (of 64x96) not grey outside the enlarged silhouette (prototype, Phase H: a real veil gives hundreds).
  const veil = screen.filter(f => f.veil > 200), flicker = screen.filter(f => f.flicker);
  const mouth = g.samples.filter(sample => sample.portraits.some(p => p.mouth === 'open' && (!p.speaking || p.writing === 'no')));
  const mouths = new Set(g.samples.flatMap(sample => sample.portraits.filter(p => p.mouth === 'open' && p.canvas).map(p => p.who)));
  const expression = [];
  let change = null;
  if (g.scenario === 'expression') {
    const pictures = g.samples.flatMap(s => s.portraits.filter(p => p.who === 'piera' && !p.leaving).map(p => ({t: s.t, ...p})));
    const old = pictures.find(p => p.src === 'piera-contenta.webp' && p.canvas && p.opacity >= 0.99);
    const next = pictures.filter(p => p.src === 'piera-brilla.webp');
    const settled = next.find(p => p.fade === 1 && p.canvas);
    const fading = next.filter(p => p.dissolving);
    let usable = 0, acrossSource = 0, geometricJumps = 0, acrossSourceJumps = 0;
    if (old && next.length && settled) {
      if (!fading.length) expression.push({t: next[0].t, src: next[0].src});
      expression.push(...next.filter(p => p.t <= settled.t && !p.canvas).map(p => ({t: p.t, src: p.src})));
      const observed = g.samples.findIndex(sample => sample.t === next[0].t);
      for (let i = Math.max(1, observed); i < g.samples.length && g.samples[i].t <= settled.t; i++) {
        const a = g.samples[i - 1], b = g.samples[i];
        const pb = b.portraits.find(p => p.who === 'piera' && p.src === 'piera-brilla.webp' && !p.leaving);
        const pa = pb && a.portraits.find(p => p.who === pb.who && !p.leaving);
        if (!pa?.src || !comparable(pa, pb, b.dt)) continue;
        const crossSource = pa.src !== pb.src;
        usable++;
        if (crossSource) acrossSource++;
        const delta = displacement(pa, pb);
        if (delta.jumped) {
          geometricJumps++;
          if (crossSource) acrossSourceJumps++;
          expression.push({t: b.t, src: pb.src, from: pa.src, who: pb.who, dt: b.dt, crossSource, reason: 'geometry', ...delta});
        }
      }
    }
    change = {before: !!old, after: !!settled, fadeFrames: fading.length, usable, acrossSource,
      geometricJumps: usable ? geometricJumps : null, acrossSourceJumps: acrossSource ? acrossSourceJumps : null,
      coverage: usable ? 'coperto' : 'non coperto', acrossSourceCoverage: acrossSource ? 'coperto' : 'non coperto',
      geometry: expression.filter(item => item.reason === 'geometry')};
  }
  const found = {long, empty, flicker, jump, veil, mouth, expression};
  const looked = screen.filter(f => f.looked);
  return {
    found,
    frames: dt.length, p95: Math.round(sorted[Math.floor(sorted.length * 0.95)] ?? 0),
    ...Object.fromEntries(Object.entries(found).map(([k, list]) => [k, list.length])),
    details: {long: long.slice(0, 5).map(s => Math.round(s.dt)), jump: jump.slice(0, 5).map(j => j.src), veil: veil.slice(0, 5).map(f => f.veil),
      worstVeil: Math.max(0, ...looked.map(f => f.veil)), screen: screen.length, looked: looked.length, mouths: [...mouths], change},
    board: g.board,
    valid: g.scenario === 'board' ? g.reached && dt.length > 0 && g.errors.length === 0 && g.samples.every(s => s.portraits.length === 0)
      : g.reached && looked.length > 0 && looked.every(f => f.masked) && g.errors.length === 0
      && (g.scenario === 'expression' ? change.before && change.after : mouths.has('piera') && mouths.has('mara') && mouths.has('spazienzio')),
  };
}

async function fingerprint(dir) {
  const hash = createHash('sha256');
  const files = (await readdir(dir, {recursive: true, withFileTypes: true})).filter(f => f.isFile()).map(f => join(f.parentPath, f.name)).sort();
  for (const file of files) hash.update(file.slice(dir.length)).update(await readFile(file));
  return {files: files.length, sha256: hash.digest('hex')};
}

// Check the actual lossless replacement samples sent to WebGL in portrait coordinates. Inspecting the colour
// mask before deformation avoids mistaking the mesh's continuous movement for a colour change at the silhouette.
function auditMouth(base, width, height, crop, area, zone) {
  const result = {edge: 0, outside: 0, pixels: 0};
  for (let y = 0; y < area.height; y++) for (let x = 0; x < area.width; x++) {
    if (!crop[(y * area.width + x) * 4 + 3]) continue;
    const px = x + area.x, py = y + area.y;
    result.pixels++;
    if (!insideEdge(base, width, height, px, py)) result.edge++;
    if (beyondZone(px, py, width, height, zone)) result.outside++;
  }
  return result;
}

function insideEdge(base, width, height, x, y) {
  if (x < 2 || y < 2 || x >= width - 2 || y >= height - 2) return false;
  for (let py = y - 2; py <= y + 2; py++) for (let px = x - 2; px <= x + 2; px++) {
    if (base[(py * width + px) * 4 + 3] < 250) return false;
  }
  return true;
}
const beyondZone = (x, y, width, height, z) => ((x / width - z.u) / z.ru) ** 2 + ((y / height - z.v) / z.rv) ** 2 > 1.01;

async function checkMouths(dist, injectDefects) {
  const hashes = new Map();
  for (const name of await readdir(join(dist, 'assets'))) {
    if (!name.endsWith('.webp')) continue;
    const data = await readFile(join(dist, 'assets', name));
    hashes.set(createHash('sha256').update(data).digest('hex'), data);
  }
  const files = new Map(inventory.files.map(file => [file.file, file]));
  const images = [];
  const injected = [];
  for (const file of inventory.files.filter(file => file.kind === 'mouth')) {
    const portrait = files.get(file.portrait);
    const [closed, open] = await Promise.all([portrait, file].map(item => sharp(hashes.get(item.sha256)).ensureAlpha().raw().toBuffer()));
    const {x, y, zone} = inventory.mouths[file.file.replace(/^tutorial\//, '')];
    const area = {x, y, width: file.width, height: file.height};
    const {width, height} = portrait;
    images.push({file: file.file, ...auditMouth(closed, width, height, open, area, zone)});
    if (!injectDefects || injected.length) continue;
    for (const kind of ['edge', 'outside']) {
      let point = null;
      for (let py = 2; py < height - 2 && !point; py++) for (let px = 2; px < width - 2 && !point; px++) {
        const opaque = closed[(py * width + px) * 4 + 3] >= 250;
        const outside = beyondZone(px, py, width, height, zone);
        const interior = insideEdge(closed, width, height, px, py);
        if (opaque && (kind === 'edge' ? !interior : interior && outside)) point = {x: px, y: py, width: 1, height: 1};
      }
      if (!point) throw new Error(`Nessun punto per il difetto di prova della bocca: ${kind}`);
      const replacement = Buffer.from([255, 0, 0, 255]);
      const counts = auditMouth(closed, width, height, replacement, point, zone);
      injected.push({kind, file: file.file, point, detected: counts[kind] === 1});
      const marked = Buffer.from(closed);
      marked.set(replacement.subarray(0, 3), (point.y * width + point.x) * 4);
      const left = Math.max(0, Math.min(width - 48, point.x - 24));
      const top = Math.max(0, Math.min(height - 48, point.y - 24));
      await sharp(marked, {raw: {width, height, channels: 4}}).extract({left, top, width: 48, height: 48})
        .flatten({background: '#808080'}).resize({width: 192, kernel: 'nearest'}).jpeg({quality: 86})
        .toFile(join(out, 'frames', `bocca-${kind}.jpg`));
    }
  }
  return {images, injected, ok: images.length > 0 && images.every(m => m.pixels > 0 && !m.edge && !m.outside)
    && (!injectDefects || injected.length === 2 && injected.every(test => test.detected))};
}

try {
  if (await fetch(base).then(() => true, () => false)) throw new Error(`Porta ${port} già occupata`);
  await rm(join(out, 'frames'), {recursive: true, force: true});
  await mkdir(join(out, 'frames'), {recursive: true});
  const dist = join(web, 'dist');
  const build = await fingerprint(dist);
  const mouthTextures = await checkMouths(dist, defectRun);
  preview = spawn(process.execPath, ['node_modules/vite/bin/vite.js', 'preview', '--port', String(port), '--strictPort'],
    {cwd: web, env: {...process.env, BM_PORT: String(port)}, stdio: 'ignore'});
  for (let i = 0; ; i++) {
    if (await fetch(base).then(r => r.ok, () => false)) break;
    if (i > 100 || preview.exitCode !== null) throw new Error(`Anteprima non raggiungibile su ${base}`);
    await new Promise(resolve => setTimeout(resolve, 200));
  }
  browser = await chromium.launch({channel: 'msedge'});
  const analysis = await browser.newPage();
  await analysis.goto('about:blank');
  await analysis.evaluate(images => { window.__portraits = images; }, portraits);

  const combos = ['o', 'v'].flatMap(size => [1, 4].map(cpu => ({size, cpu})));
  const rounds = defectRun
    ? [...combos.map(c => ({...c, defect: 'hidden'})), ...['long', 'flicker', 'jump', 'veil'].map(defect => ({size: 'o', cpu: 1, defect})),
      ...['expression', 'expression-jump'].map(defect => ({size: 'o', cpu: 1, defect, scenario: 'expression'}))]
    : [...combos, ...combos.map(combo => ({...combo, scenario: 'expression'})), ...combos.map(combo => ({...combo, scenario: 'board'}))];
  const rows = [];
  for (const {size, cpu, defect = null, scenario = 'intro'} of rounds) {
    const name = scenario === 'board' ? `bacheca-prova-${size}-${cpu}x` : `scena-prova${scenario === 'expression' ? '-nodo-d' : ''}-${size}-${cpu}x${defect ? `-${defect}` : ''}`;
    if (only && !name.includes(only)) continue;
    const g = await record(name, size, cpu, defect, scenario);
    const {found, ...d} = defects(g, await analyse(analysis, g));
    let k = 0;
    for (const kind of VISIBLE) for (const x of found[kind].slice(0, 3)) {
      const f = g.frames.length && g.frames.reduce((m, y) => Math.abs(y.t - x.t) < Math.abs(m.t - x.t) ? y : m);
      if (f) await writeFile(join(out, 'frames', `${name}-${++k}-${kind}.jpg`), Buffer.from(f.data, 'base64'));
    }
    // An injected case is found when its detector fires within 150 ms of it.
    const expected = defect === 'hidden' ? 'empty' : defect === 'expression-jump' ? 'expression' : defect;
    const detected = defect ? g.injected.length === 1 && found[expected].some(x =>
      (defect !== 'expression-jump' || x.reason === 'geometry' && x.crossSource)
      && Math.abs(x.t - g.injected[0].t) < 150 + (defect === 'veil' ? 250 : 0)) : null;
    rows.push({name, ...d, injected: g.injected, detected, reached: g.reached, errors: g.errors});
    console.log(`${name}: ${d.frames} fotogrammi, p95 ${d.p95} ms; ${Object.entries(NAMES).map(([id, n]) => `${n} ${d[id]}`).join(', ')}`
      + (d.details.change ? `; confronti utili ${d.details.change.usable} (${d.details.change.coverage}), fra sorgenti ${d.details.change.acrossSource} (${d.details.change.acrossSourceCoverage})` : '')
      + (d.board ? `; bacheca: ${boardSeen(d.board)}` : '')
      + (defect ? `; difetto «${defect}» ${detected ? 'rilevato' : 'NON rilevato'}` : '') + (d.valid ? '' : `; GIRO NON VALIDO ${g.errors.join(' | ')}`));
  }
  const sum = k => rows.reduce((s, r) => s + r[k], 0);
  const boards = rows.filter(r => r.board);
  const visible = VISIBLE.reduce((s, k) => s + sum(k), 0);
  const ok = mouthTextures.ok && rows.length > 0 && rows.every(r => r.valid) && (defectRun ? rows.every(r => r.detected) : visible === 0);
  const md = [
    `# Banco della fluidità (CareerBench) — ${new Date().toISOString().slice(0, 16).replace('T', ' ')}`, '',
    `${defectRun ? 'Giro con i difetti introdotti apposta. ' : ''}Difetti visibili: ${VISIBLE.map(k => `${NAMES[k]} ${sum(k)}`).join(', ')}. A parte, fotogrammi lunghi (oltre 50 ms): ${sum('long')}.`,
    `Bocche: ${mouthTextures.images.length} ritagli, ${mouthTextures.images.reduce((n, m) => n + m.edge, 0)} pixel sul bordo, ${mouthTextures.images.reduce((n, m) => n + m.outside, 0)} fuori zona. Bacheca: ${NOT_COVERED.bacheca}. Build: ${build.files} file, ${build.sha256}.`,
    ...boards.map(r => `- ${r.name}: ${boardSeen(r.board)}.`), '',
    '| Giro | Fotogrammi | p95 (ms) | Lunghi | Vuoti | Lampeggi | Salti | Veli | Bocche fuori battuta | Espressione | Confronti utili (fra sorgenti) | Salti d’espressione (fra sorgenti) | Schermo (guardati) | Difetto di prova |',
    '|---|---|---|---|---|---|---|---|---|---|---|---|---|---|',
    ...rows.map(r => {
      const change = r.details.change;
      const comparisons = change ? `${change.usable} (${change.acrossSource})` : '—';
      const geometry = change ? `${change.geometricJumps ?? 'non coperto'} (${change.acrossSourceJumps ?? 'non coperto'})` : '—';
      return `| ${r.name} | ${r.frames} | ${r.p95} | ${r.long} | ${r.empty} | ${r.flicker} | ${r.jump} | ${r.veil} | ${r.mouth} | ${r.expression} | ${comparisons} | ${geometry} | ${r.details.screen} (${r.details.looked}) | ${r.detected === null ? '—' : r.detected ? 'rilevato' : 'NON rilevato'} |`;
    }),
  ].join('\n');
  await writeFile(join(out, 'bench.md'), md + '\n');
  await writeFile(join(out, 'bench.json'), JSON.stringify({date: new Date().toISOString(), defectRun, only: only ?? null, build, notCovered: NOT_COVERED, mouthTextures, ok, rows}));
  console.log(`${ok ? 'Verde' : 'ROSSO'}: rapporto in ${out}`);
  await finish(ok ? 0 : 1);
} catch (error) {
  console.error(error);
  await finish(1);
}
