// CA-0g G3, CareerBench: the fluidity bench of the prototype (prototipi/carriere/strumenti/banco.mjs) on the client scene. It records the
// first scene of the «prova» (Piera with the cuts on whoever listens, then Mara and Spazienzio) at full rate, at 1366x768 and 390x844, with
// the CPU at 1x and 4x, and counts the defects by itself, with the prototype's definitions and thresholds. As a guest, with no game server,
// on its own `vite preview` (BM_PORT, default 4322) of a dist built with the careers switch on (run.ps1 does it). Output in BM_OUT (default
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
// Not covered: mouths (G4) and the board (G5, G6), reported as «non coperte», never as zero.
//
// BM_DEFECT=1 is the proof of the detectors: a portrait hidden for one frame on purpose in all four rounds, then one round per detector
// with its own injected case. It exits 0 only if every injected case is found. Without it, it exits 0 only with zero visible defects.
import {chromium} from '@playwright/test';
import {spawn} from 'node:child_process';
import {createHash} from 'node:crypto';
import {mkdir, readFile, readdir, rm, writeFile} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import {fileURLToPath} from 'node:url';
import {ENTRANCE} from '../src/career/motion.ts';

const web = fileURLToPath(new URL('..', import.meta.url));
const out = process.env.BM_OUT ?? join(tmpdir(), 'bm-career-bench');
const port = Number(process.env.BM_PORT ?? 4322);
const base = `http://127.0.0.1:${port}`;
const only = process.env.BM_BENCH;
const defectRun = process.env.BM_DEFECT === '1';
const BUDGET = 900_000;
const SIZES = {o: {width: 1366, height: 768}, v: {width: 390, height: 844}};
const VISIBLE = ['empty', 'flicker', 'jump', 'veil'];
const NAMES = {long: 'lunghi', empty: 'vuoti', flicker: 'lampeggi', jump: 'salti', veil: 'veli'};
const NOT_COVERED = {bocche: 'non coperte (G4)', bacheca: 'non coperta (G5, G6)'};

const load = async path => JSON.parse(await readFile(new URL(path, import.meta.url), 'utf8'));
const cast = await load('../../tools/carriere/cast.json');
const trial = (await load('../../tools/carriere/pacchetti/prova.json')).carriera;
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
  const visible = canvas => {
    const style = getComputedStyle(canvas);
    return canvas.width > 0 && style.visibility !== 'hidden' && style.display !== 'none' && Number(style.opacity) > 0.05;
  };
  const read = (e, now) => {
    const r = e.getBoundingClientRect(), canvases = [...e.querySelectorAll('canvas')];
    const src = e.dataset.src ?? '';
    const seen = first.get(e) ?? {at: null, over: false};
    if (src && seen.at === null) seen.at = now;
    // data-moving is also «yes» while sliding to a place, which the prototype looked at: only the entrance is left out.
    if (seen.at !== null && (e.dataset.moving === 'no' || now - seen.at > entrance / (times[e.dataset.who] ?? 1) * 1000 + 50)) seen.over = true;
    first.set(e, seen);
    const alpha = canvases.map(c => Number(getComputedStyle(c).opacity));
    return {x: r.x, y: r.y, w: r.width, h: r.height, opacity: Number(getComputedStyle(e).opacity), canvas: r.width > 0 && canvases.some(visible), src,
      leaving: e.dataset.testid === 'career-portrait-leaving', entering: !seen.over, dissolving: alpha.some(a => a > 0.01 && a < 0.99), moving: e.dataset.moving};
  };
  const inject = (element, kind) => {
    const canvases = [...element.querySelectorAll('canvas')];
    if (kind === 'hidden') { element.style.visibility = 'hidden'; return {frames: 1, undo: () => { element.style.visibility = ''; }}; }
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
      else if (defect && bench.injected.length < 1) {
        const still = portraits.length > 0 && portraits.every(p => !p.leaving && !p.entering && !p.dissolving && p.moving === 'no' && p.canvas && p.opacity >= 0.99);
        settledSince = still ? settledSince ?? now : null;
        if (still && now - settledSince > 300) {
          undo = inject(elements[0], defect);
          bench.injected.push({kind: defect, t: performance.timeOrigin + now, src: portraits[0].src});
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
  const speaker = () => page.locator('.career-name').textContent({timeout: 1000}).catch(() => '');
  await page.getByRole('button', {name: trial.nodi[0].titolo, exact: true}).first().click();
  await page.locator('.career-stage[data-ready=yes]').waitFor();
  let reached = false;
  for (let i = 0; i < 40 && !reached; i++) {
    reached = (await speaker()) === lastSpeaker;
    if (reached) break;
    await page.waitForTimeout(900);
    await stage.click({position: {x: size.width / 2, y: size.height * 0.3}}).catch(() => {});
  }
  await page.waitForTimeout(2500);
  return reached;
}

async function record(name, sizeKey, cpu, defect) {
  const size = SIZES[sizeKey];
  const context = await browser.newContext({viewport: size, deviceScaleFactor: 1});
  const page = await context.newPage();
  page.setDefaultTimeout(15000);
  await page.addInitScript(sampler, {times, entrance: ENTRANCE, defect});
  const errors = [];
  page.on('pageerror', error => errors.push(String(error)));
  page.on('request', request => { if (/^\/(rest|ws)\//.test(new URL(request.url()).pathname)) errors.push(`richiesta al server di gioco: ${request.url()}`); });
  const cdp = await context.newCDPSession(page);
  await page.goto(`${base}/#/carriera/prova`);
  await page.getByRole('heading', {name: 'Prossima tappa'}).waitFor();
  await page.addStyleTag({content: '.career-stage{background:#808080!important}.career-bg,.career-sprite,.career-sign{visibility:hidden!important}'});
  if (cpu > 1) await cdp.send('Emulation.setCPUThrottlingRate', {rate: cpu});
  const frames = [];
  cdp.on('Page.screencastFrame', f => {
    frames.push({data: f.data, t: f.metadata.timestamp * 1000});
    cdp.send('Page.screencastFrameAck', {sessionId: f.sessionId}).catch(() => {});
  });
  await page.evaluate(() => { window.__bench.active = true; });
  await cdp.send('Page.startScreencast', {format: 'jpeg', quality: 80, everyNthFrame: 1});
  const reached = await play(page, size);
  await cdp.send('Page.stopScreencast');
  const {samples, injected} = await page.evaluate(() => window.__bench);
  await context.close();
  return {name, sizeKey, cpu, defect, samples, injected, frames, errors, reached, vw: size.width, vh: size.height};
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

/** The defects of a round, from the samples and the analysis of the screen. Same thresholds as the prototype. */
function defects(g, screen) {
  const dt = g.samples.map(s => s.dt).filter(x => x > 0);
  const sorted = [...dt].sort((a, b) => a - b);
  const long = g.samples.filter(s => s.dt > 50);
  const empty = g.samples.filter(s => s.portraits.some(p => !p.leaving && !p.canvas && p.opacity > 0.05));
  const jump = [];
  for (let i = 1; i < g.samples.length; i++) {
    const a = g.samples[i - 1], b = g.samples[i];
    if (b.dt > 40) continue;
    for (const pb of b.portraits) {
      const pa = a.portraits.find(p => p.src === pb.src && p.leaving === pb.leaving);
      if (!pa || pb.entering || pa.entering || pb.leaving || pa.opacity < 0.99 || pb.opacity < 0.99) continue;
      const limit = 0.03 * Math.max(pa.h, pb.h);
      if (Math.abs(pa.x + pa.w / 2 - pb.x - pb.w / 2) > limit || Math.abs(pa.y - pb.y) > limit || Math.abs(pa.h - pb.h) > limit) jump.push({t: b.t, src: pb.src});
    }
  }
  // Veil: more than 200 cells (of 64x96) not grey outside the enlarged silhouette (prototype, Phase H: a real veil gives hundreds).
  const veil = screen.filter(f => f.veil > 200), flicker = screen.filter(f => f.flicker);
  const found = {long, empty, flicker, jump, veil};
  const looked = screen.filter(f => f.looked);
  return {
    found,
    frames: dt.length, p95: Math.round(sorted[Math.floor(sorted.length * 0.95)] ?? 0),
    ...Object.fromEntries(Object.entries(found).map(([k, list]) => [k, list.length])),
    details: {long: long.slice(0, 5).map(s => Math.round(s.dt)), jump: jump.slice(0, 5).map(j => j.src), veil: veil.slice(0, 5).map(f => f.veil),
      worstVeil: Math.max(0, ...looked.map(f => f.veil)), screen: screen.length, looked: looked.length},
    valid: g.reached && looked.length > 0 && looked.every(f => f.masked) && g.errors.length === 0,
  };
}

async function fingerprint(dir) {
  const hash = createHash('sha256');
  const files = (await readdir(dir, {recursive: true, withFileTypes: true})).filter(f => f.isFile()).map(f => join(f.parentPath, f.name)).sort();
  for (const file of files) hash.update(file.slice(dir.length)).update(await readFile(file));
  return {files: files.length, sha256: hash.digest('hex')};
}

try {
  if (await fetch(base).then(() => true, () => false)) throw new Error(`Porta ${port} già occupata`);
  await rm(join(out, 'frames'), {recursive: true, force: true});
  await mkdir(join(out, 'frames'), {recursive: true});
  const build = await fingerprint(join(web, 'dist'));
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
    ? [...combos.map(c => ({...c, defect: 'hidden'})), ...['long', 'flicker', 'jump', 'veil'].map(defect => ({size: 'o', cpu: 1, defect}))]
    : combos;
  const rows = [];
  for (const {size, cpu, defect = null} of rounds) {
    const name = `scena-prova-${size}-${cpu}x${defect ? `-${defect}` : ''}`;
    if (only && !name.includes(only)) continue;
    const g = await record(name, size, cpu, defect);
    const {found, ...d} = defects(g, await analyse(analysis, g));
    let k = 0;
    for (const kind of VISIBLE) for (const x of found[kind].slice(0, 3)) {
      const f = g.frames.length && g.frames.reduce((m, y) => Math.abs(y.t - x.t) < Math.abs(m.t - x.t) ? y : m);
      if (f) await writeFile(join(out, 'frames', `${name}-${++k}-${kind}.jpg`), Buffer.from(f.data, 'base64'));
    }
    // An injected case is found when its detector fires within 150 ms of it.
    const expected = defect === 'hidden' ? 'empty' : defect;
    const detected = defect ? g.injected.length === 1 && found[expected].some(x => Math.abs(x.t - g.injected[0].t) < 150 + (defect === 'veil' ? 250 : 0)) : null;
    rows.push({name, ...d, injected: g.injected, detected, reached: g.reached, errors: g.errors});
    console.log(`${name}: ${d.frames} fotogrammi, p95 ${d.p95} ms; ${Object.entries(NAMES).map(([id, n]) => `${n} ${d[id]}`).join(', ')}`
      + (defect ? `; difetto «${defect}» ${detected ? 'rilevato' : 'NON rilevato'}` : '') + (d.valid ? '' : `; GIRO NON VALIDO ${g.errors.join(' | ')}`));
  }
  const sum = k => rows.reduce((s, r) => s + r[k], 0);
  const visible = VISIBLE.reduce((s, k) => s + sum(k), 0);
  const ok = rows.length > 0 && rows.every(r => r.valid) && (defectRun ? rows.every(r => r.detected) : visible === 0);
  const md = [
    `# Banco della fluidità (CareerBench) — ${new Date().toISOString().slice(0, 16).replace('T', ' ')}`, '',
    `${defectRun ? 'Giro con i difetti introdotti apposta. ' : ''}Difetti visibili: ${VISIBLE.map(k => `${NAMES[k]} ${sum(k)}`).join(', ')}. A parte, fotogrammi lunghi (oltre 50 ms): ${sum('long')}.`,
    `Bocche: ${NOT_COVERED.bocche}. Bacheca: ${NOT_COVERED.bacheca}. Build: ${build.files} file, ${build.sha256}.`, '',
    '| Giro | Fotogrammi | p95 (ms) | Lunghi | Vuoti | Lampeggi | Salti | Veli | Bocche | Schermo (guardati) | Difetto di prova |', '|---|---|---|---|---|---|---|---|---|---|---|',
    ...rows.map(r => `| ${r.name} | ${r.frames} | ${r.p95} | ${r.long} | ${r.empty} | ${r.flicker} | ${r.jump} | ${r.veil} | non coperte | ${r.details.screen} (${r.details.looked}) | ${r.detected === null ? '—' : r.detected ? 'rilevato' : 'NON rilevato'} |`),
  ].join('\n');
  await writeFile(join(out, 'bench.md'), md + '\n');
  await writeFile(join(out, 'bench.json'), JSON.stringify({date: new Date().toISOString(), defectRun, only: only ?? null, build, notCovered: NOT_COVERED, ok, rows}));
  console.log(`${ok ? 'Verde' : 'ROSSO'}: rapporto in ${out}`);
  await finish(ok ? 0 : 1);
} catch (error) {
  console.error(error);
  await finish(1);
}
