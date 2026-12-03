// CA-0g G2–G4, VerifyCareers: the «prova» with the real scene in Edge, at 1366x768, 844x390 and 390x844 (BM_MEASURES to change them), as a guest
// and with no game server. It serves dist (built with -Careers by run.ps1) with its own `vite preview` on BM_PORT (default 4321), plays the
// second conformity trace of G0 (all eight nodes, both endings) through the visible controls, and checks on the way the scene measures
// (window of two lines, portrait heights, two on stage), the texture peak per screen (32 MiB, DC11 (4)), that leaving a node releases its
// images, that Russo One is loaded, no error, no request to the game server. Fallbacks used are listed, not failed. Report and captures go to
// BM_OUT (default %TEMP%/bm-career-verify). Exclusive: Playwright (one at a time on the machine).
import {chromium} from '@playwright/test';
import assert from 'node:assert/strict';
import {spawn} from 'node:child_process';
import {createRequire} from 'node:module';
import {mkdir, readFile, writeFile} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import {archi, caselle, statiMappa} from '../../tools/carriere/src/gioco/mappa.ts';

const load = async path => JSON.parse(await readFile(new URL(path, import.meta.url), 'utf8'));
const traces = await load('../../tools/carriere/tracce/prova.json');
const trial = (await load('../../tools/carriere/pacchetti/prova.json')).carriera;
const cast = await load('../../tools/carriere/cast.json');
const inventory = await load('../career-assets/inventory.json');
const boardImages = new Set(inventory.careers.prova.board ?? []);
const boardBytes = inventory.files.filter(file => boardImages.has(file.file)).reduce((sum, file) => sum + file.decodedBytes, 0);
const port = Number(process.env.BM_PORT ?? 4321);
const base = `http://127.0.0.1:${port}`;
const out = process.env.BM_OUT ?? join(tmpdir(), 'bm-career-verify');
const measures = (process.env.BM_MEASURES ?? '1366x768,844x390,390x844').split(',').map(m => m.split('x').map(Number));
const mouthMode = process.env.BM_CAREER_MOUTH;
const mouthOnly = ['1', 'g5', 'trace'].includes(mouthMode);
const prototypeUrl = process.env.BM_CAREER_PROTOTYPE;
const MiB = 1024 * 1024, CEILING = 32 * MiB;
const PANEL_VIEWS = new Set(['fine', 'scelta', 'partita', 'catena', 'sconfitta']);
// Captures for the owner: the first line of node A (Piera alone), a cut of node A (two on stage), node B with the bike, node F at night.
const CAPTURES = {'nodo-a': 'a-piera', 'nodo-b': 'b-bici', 'nodo-f': 'f-vicolo'};

const stillVisible = el => [...el.querySelectorAll('canvas, img')].some(child =>
  getComputedStyle(child).visibility === 'visible' && (child.tagName === 'CANVAS' ? child.width > 0 : child.naturalWidth > 0));

// G6 (DC22 (1)): a node opens its card, whose «Entra» goes in; «Continua verso» goes to the first reachable node.
const continueTo = (page, title) => page.getByRole('button', {name: `Continua verso ${title}`, exact: true});
async function openTrial(page) {
  await page.goto(`${base}/#/carriera/prova`);
  await continueTo(page, trial.nodi[0].titolo).click();
  await page.locator('.career-stage[data-ready=yes]').waitFor();
}

/** G6: the loose letter, once it is down, dragged back to its place with the mouse or a finger. Returns where it was dropped. */
async function dragLetterBack(page, touch) {
  const {from, to} = await page.evaluate(() => {
    const grab = document.querySelector('.career-board-loose').getBoundingClientRect();
    const letter = document.querySelector('[data-loose]');
    const [dx, dy] = /translate\(([-\d.]+) ([-\d.]+)\)/.exec(letter.getAttribute('transform')).slice(1).map(Number);
    // The offset is in board units: the screen scale of the live layer turns it into pixels.
    const {a: scale} = letter.ownerSVGElement.getScreenCTM();
    const from = {x: grab.x + grab.width / 2, y: grab.y + grab.height / 2};
    return {from, to: {x: from.x - dx * scale, y: from.y - dy * scale}};
  });
  const steps = 20, at = k => ({x: from.x + (to.x - from.x) * k / steps, y: from.y + (to.y - from.y) * k / steps});
  if (touch) {
    // At a finger's pace, held still before lifting: moves sent all at once look like a fling to Chrome, and the tap that stops a fling
    // makes no click, so the next tap (on «Continua verso») would be lost. Any touch-action: none surface does the same.
    const cdp = await page.context().newCDPSession(page);
    const point = q => [{x: q.x, y: q.y, id: 1}];
    await cdp.send('Input.dispatchTouchEvent', {type: 'touchStart', touchPoints: point(from)});
    for (let k = 1; k <= steps; k++) {
      await cdp.send('Input.dispatchTouchEvent', {type: 'touchMove', touchPoints: point(at(k))});
      await page.waitForTimeout(25);
    }
    await page.waitForTimeout(150);
    await cdp.send('Input.dispatchTouchEvent', {type: 'touchEnd', touchPoints: []});
    await cdp.detach();
  } else {
    await page.mouse.move(from.x, from.y);
    await page.mouse.down();
    await page.mouse.move(to.x, to.y, {steps});
    await page.mouse.up();
  }
  return {from, to};
}

async function keyboardPress(page, locator) {
  await locator.waitFor();
  for (let attempt = 0; attempt < 30; attempt++) {
    if (await locator.evaluate(element => element === document.activeElement)) {
      assert.equal(await locator.evaluate(element => element.matches(':focus-visible')), true, 'keyboard focus is visible');
      await page.keyboard.press('Enter');
      return;
    }
    const inBoardGroup = await page.evaluate(() => document.activeElement?.hasAttribute('data-board-node'));
    const targetInBoard = await locator.getAttribute('data-board-node');
    await page.keyboard.press(inBoardGroup && targetInBoard ? 'ArrowRight' : 'Tab');
  }
  throw new Error(`Tastiera: bersaglio irraggiungibile ${locator}`);
}

async function verifyBoard(page, state, check, tag) {
  const expected = statiMappa(trial, state);
  const visible = Object.fromEntries(Object.entries(expected).filter(([, point]) => point.stato !== 'nascosto').map(([id, point]) => [id, point.stato]));
  const arcs = archi(trial).filter(link => link.da in visible && link.a in visible && !trial.nodi.find(node => node.id === link.da)?.tasca);
  const current = await page.locator('.career-board[data-ready=yes]').evaluate(board => {
    const attrs = (selector, property) => [...board.querySelectorAll(selector)].map(element => element.getAttribute(property));
    const states = (attribute) => Object.fromEntries([...board.querySelectorAll(`[${attribute}]`)]
      .map(element => [element.getAttribute(attribute), element.getAttribute('data-state')]));
    const buttons = [...board.querySelectorAll('[data-board-node]')].map(element => {
      const {x, y, width, height} = element.getBoundingClientRect();
      return {id: element.dataset.boardNode, name: element.getAttribute('aria-label'), x, y, width, height,
        hit: document.elementFromPoint(x + width / 2, y + height / 2) === element};
    });
    return {buttons, states: states('data-board-node'), drawings: states('data-board-drawing'),
      pins: attrs('[data-board-pin]', 'data-board-pin'), links: attrs('[data-board-string]', 'data-board-string'), text: board.textContent,
      markup: board.innerHTML,
      scroll: document.documentElement.scrollWidth > innerWidth,
      fonts: [...document.fonts].filter(font => font.status === 'loaded').map(font => font.family.replaceAll('"', ''))};
  });
  assert.deepEqual(current.states, visible, `${tag}: button states`);
  assert.deepEqual(current.drawings, visible, `${tag}: drawing states`);
  assert.deepEqual(current.pins.sort(), Object.keys(visible).sort(), `${tag}: pin per visible node`);
  assert.deepEqual(current.links.sort(), arcs.map(arc => `${arc.da}>${arc.a}`).sort(), `${tag}: strings follow the arcs`);
  for (const square of caselle(trial)) {
    const point = expected[square.id];
    const target = current.buttons.find(button => button.id === square.id);
    if (point.stato === 'nascosto') {
      check(!target && !current.text.toUpperCase().includes(square.titolo.toUpperCase()) &&
        !current.markup.includes(`"${square.id}"`) && !current.markup.toUpperCase().includes(square.titolo.toUpperCase()),
      `${tag}: undiscovered secret ${square.id} is absent`);
      continue;
    }
    const known = point.noto || point.stato === 'disponibile' || point.stato === 'corrente';
    check(target.name === (known ? square.titolo : `${square.etichetta} — ???`), `${tag}: accessible name of ${square.id}`);
    check(target.hit && target.width >= 44 && target.height >= 44, `${tag}: reachable touch target ${square.id}`);
  }
  check(!current.scroll, `${tag}: no horizontal overflow`);
  check(['League Gothic', 'Caveat Brush'].every(font => current.fonts.includes(font)), `${tag}: both board fonts loaded`);
}

async function comparePrototype(browser, viewport, state, clientPicture, destination) {
  const page = await browser.newPage({viewport, reducedMotion: 'reduce'});
  try {
    await page.goto(prototypeUrl);
    await page.getByTestId('apri-prova').click();
    const board = page.getByTestId('mappa');
    await board.waitFor();
    const states = await board.locator('[data-stato]').evaluateAll(points => Object.fromEntries(points.map(point =>
      [point.dataset.testid.slice('nodo-'.length), point.dataset.stato])));
    assert.deepEqual(states, Object.fromEntries(Object.entries(statiMappa(trial, state))
      .filter(([, point]) => point.stato !== 'nascosto').map(([id, point]) => [id, point.stato])), 'prototype state matches the G5 capture');
    await page.evaluate(() => document.fonts.ready);
    const prototypePicture = await page.screenshot({type: 'jpeg', quality: 78});
    const sharp = createRequire(import.meta.url)('../../client-c0/revision/node_modules/sharp');
    await sharp({create: {width: viewport.width * 2, height: viewport.height, channels: 3, background: '#211d1a'}})
      .composite([{input: prototypePicture, left: 0, top: 0}, {input: clientPicture, left: viewport.width, top: 0}])
      .jpeg({quality: 75, mozjpeg: true}).toFile(destination);
  } finally { await page.close(); }
}

async function boardOpeningTimes(browser, viewport) {
  const result = {};
  for (const rate of [1, 4]) {
    const page = await browser.newPage({viewport});
    try {
      const cdp = await page.context().newCDPSession(page);
      await cdp.send('Emulation.setCPUThrottlingRate', {rate});
      await page.goto(`${base}/#/carriera/prova`);
      await page.locator('.career-board[data-ready=yes]').waitFor();
      // Include the first paint after fonts, decoded rasters and the board are in the DOM.
      result[`${rate}x`] = await page.evaluate(() => new Promise(resolve =>
        requestAnimationFrame(() => requestAnimationFrame(() => resolve(Math.round(performance.now()))))));
    } finally { await page.close(); }
  }
  return result;
}

async function captureExpression(page, advance, label, result, check) {
  const button = name => page.getByRole('button', {name, exact: true}).first();
  const gotoNode = async index => {
    await button(trial.nodi[index].titolo).click();
    await button('Entra').click();
    await page.locator('.career-stage[data-ready=yes]').waitFor();
  };
  const until = async wanted => {
    for (let attempt = 0; attempt < 40 && !await wanted.isVisible(); attempt++) await advance();
    await wanted.waitFor();
  };
  const mara = button('con Mara');
  await until(mara);
  await mara.click();
  await gotoNode(1);
  const win = button('Vinci');
  await until(win);
  await win.click();
  await gotoNode(3);

  const portrait = page.locator('[data-testid=career-portrait][data-who=piera]');
  const before = portrait.and(page.locator('[data-src="piera-contenta.webp"][data-moving=no]'));
  await before.waitFor();
  const photo = async (moment, data) => {
    const file = `${label}-nodo-d-${moment}.jpg`;
    if (data) await writeFile(join(out, file), Buffer.from(data, 'base64'));
    else await page.screenshot({path: join(out, file), type: 'jpeg', quality: 68});
    result.captures.push(file);
  };
  await photo('prima');

  const session = await page.context().newCDPSession(page);
  const frames = [];
  session.on('Page.screencastFrame', frame => {
    frames.push({data: frame.data, time: frame.metadata.timestamp * 1000});
    session.send('Page.screencastFrameAck', {sessionId: frame.sessionId}).catch(() => {});
  });
  let samples;
  try {
    await session.send('Page.startScreencast', {format: 'jpeg', quality: 68, everyNthFrame: 1});
    await page.evaluate(() => {
      window.__careerExpressionFrames = [];
      const sample = now => {
        const portrait = document.querySelector('[data-testid=career-portrait][data-who=piera]');
        if (portrait?.dataset.src === 'piera-brilla.webp') {
          const fade = Number(portrait.dataset.fade);
          window.__careerExpressionFrames.push({fade, time: performance.timeOrigin + now});
          if (fade === 1) return;
        }
        requestAnimationFrame(sample);
      };
      requestAnimationFrame(sample);
    });
    const after = portrait.and(page.locator('[data-src="piera-brilla.webp"]'));
    await until(after);
    await after.and(page.locator('[data-fade="1.000"]')).waitFor();
    samples = await page.evaluate(() => window.__careerExpressionFrames);
    await session.send('Page.stopScreencast');
  } finally { await session.detach(); }

  const candidates = samples.filter(sample => sample.fade >= 0.3 && sample.fade <= 0.7)
    .map(sample => {
      const closest = frames.reduce((best, frame) => !best || Math.abs(frame.time - sample.time) < Math.abs(best.time - sample.time) ? frame : best, null);
      return {sample, closest, distance: closest ? Math.abs(closest.time - sample.time) : Infinity};
    }).filter(item => item.distance <= 25);
  candidates.sort((a, b) => Math.abs(a.sample.fade - 0.5) - Math.abs(b.sample.fade - 0.5) || a.distance - b.distance);
  const middle = candidates[0];
  check(middle, 'node D: captured a frame during the dissolve');
  await photo('durante', middle.closest.data);
  await photo('dopo');
  result.expressionCapture = {fade: middle.sample.fade, distanceMs: middle.distance};
}

async function motionChecks(browser, width, height, result, check) {
  const viewport = {width, height};
  const label = `${width}x${height}`;
  const capture = width === 1366 || width === 390;
  const page = await browser.newPage({viewport});
  const first = who => page.locator(`[data-testid=career-portrait][data-who=${who}]`);
  const waitMouth = (who, mouth, timeout = 10000) => page.waitForFunction(({who, mouth}) => {
    const portrait = document.querySelector(`[data-testid=career-portrait][data-who=${who}]`);
    return portrait?.dataset.mouth === mouth && Number(getComputedStyle(portrait).opacity) > 0.94;
  }, {who, mouth}, {timeout});
  const frame = async name => {
    if (!capture) return;
    const file = `${label}-${name}.jpg`;
    await page.screenshot({path: join(out, file), type: 'jpeg', quality: 68});
    result.captures.push(file);
  };
  const advance = async () => {
    if (await page.locator('.career-next.cut').count()) await page.waitForTimeout(750);
    await page.getByRole('button', {name: 'Avanti', exact: true}).click();
  };
  try {
    await openTrial(page);
    await page.locator('.career-next.cut').waitFor();
    await waitMouth('piera', 'closed');
    const listener = page.getByTestId('career-portrait-reacts');
    await listener.waitFor();
    check(await first('piera').getAttribute('data-mode') === 'maglia', 'Piera uses the mesh');
    check(await first('piera').getAttribute('data-tempo') === '0.3', 'Piera uses her cast clock');
    check(await listener.getAttribute('data-mouth') === 'closed', 'the listener is silent at the cut');
    await frame('piera-ferma');
    await page.waitForTimeout(500);
    await frame('due-in-scena');
    let opens = false;
    for (let i = 0; i < 4 && !opens; i++) {
      await advance();
      opens = await waitMouth('piera', 'open', 1350).then(() => true, () => false);
    }
    check(opens, 'Piera opens her mouth while reading');

    check(await listener.getAttribute('data-mouth') === 'closed', 'Piera speaks while the other portrait is silent');
    await frame('piera-aperta');
    for (const who of ['mara', 'spazienzio']) {
      for (let i = 0; i < 40 && !await first(who).count(); i++) await advance();
      await waitMouth(who, 'open');
      check(await first(who).getAttribute('data-mode') === 'maglia', `${who} uses the mesh while speaking`);
      await frame(`${who}-aperta`);
      await waitMouth(who, 'closed');
      await frame(`${who}-ferma`);
    }
    const triggered = await first('spazienzio').locator('canvas').evaluate(canvas => {
      const ext = canvas.getContext('webgl')?.getExtension('WEBGL_lose_context');
      ext?.loseContext();
      return !!ext;
    });
    check(triggered, 'WebGL context loss can be induced');
    await page.waitForFunction(() => document.querySelector('[data-testid=career-portrait]')?.dataset.mode === 'still');
    check(await first('spazienzio').evaluate(stillVisible), 'a decoded portrait remains visible on context loss');
    check((await page.evaluate(() => window.__bmCareerTextures())).contexts === 0, 'context loss releases the mesh');
    if (capture) await captureExpression(page, advance, label, result, check);
  } finally { await page.close(); }

  const highDpr = await browser.newPage({viewport, deviceScaleFactor: 2});
  try {
    await openTrial(highDpr);
    await highDpr.getByTestId('career-portrait-reacts').waitFor();
    await highDpr.waitForFunction(() => window.__bmCareerTextures().contexts === 2);
    result.dpr2 = await highDpr.evaluate(() => window.__bmCareerTextures());
    check(result.dpr2.peak > 0 && result.dpr2.peak <= CEILING, 'DPR 2: two portraits stay within 32 MiB');
  } finally { await highDpr.close(); }

  for (const mode of ['reduced', 'no-webgl']) {
    const isolated = await browser.newPage({viewport, reducedMotion: mode === 'reduced' ? 'reduce' : 'no-preference'});
    try {
      if (mode === 'no-webgl') await isolated.addInitScript(() => {
        const getContext = HTMLCanvasElement.prototype.getContext;
        HTMLCanvasElement.prototype.getContext = function(type, ...args) {
          return /^webgl/.test(type) ? null : getContext.call(this, type, ...args);
        };
      });
      else await isolated.addInitScript(() => {
        window.__careerDraws = 0;
        const drawElements = WebGLRenderingContext.prototype.drawElements;
        WebGLRenderingContext.prototype.drawElements = function(...args) {
          window.__careerDraws++;
          return drawElements.apply(this, args);
        };
      });
      await openTrial(isolated);
      const frozen = isolated.locator('[data-testid=career-portrait][data-mode=still]');
      await frozen.waitFor();
      check(await frozen.evaluate(stillVisible), `${mode}: the still portrait is visible`);
      check(await frozen.getAttribute('data-mouth') === 'closed', `${mode}: the mouth stays still`);
      const number = await isolated.evaluate(() => window.__bmCareerTextures().contexts);
      check(number === 0, `${mode}: no live WebGL contexts`);
      if (mode === 'reduced') {
        const transform = await frozen.evaluate(el => el.style.transform);
        await isolated.waitForTimeout(200);
        check(await frozen.evaluate((el, before) => el.dataset.moving === 'no' && el.style.transform === before, transform),
          'reduced motion: no geometry animation');
        check(await isolated.evaluate(() => window.__careerDraws) === 0, 'reduced motion: no WebGL draw loop');
      }
    } finally { await isolated.close(); }
  }
}

// Compare the same uninterrupted writing windows on the base build and on G5.
async function measureMouthCadence(browser) {
  const page = await browser.newPage({viewport: {width: 1366, height: 768}});
  try {
    await page.addInitScript(trace => {
      const windows = window.__careerMouthWindows = [];
      const debug = window.__careerMouthTrace = {writing: [], initializations: []};
      const lastDraw = new WeakMap(), portraitIds = new WeakMap();
      let written = null, frameStart = null, portraitCount = 0;
      const idOf = portrait => {
        if (!portraitIds.has(portrait)) portraitIds.set(portrait, ++portraitCount);
        return portraitIds.get(portrait);
      };
      const writingWindow = () => {
        const stage = document.querySelector('.career-stage');
        const portrait = stage?.querySelector('[data-testid=career-portrait][data-writing=yes]');
        const id = portrait ? idOf(portrait) : null;
        const now = performance.now();
        if (written && (written.portrait !== id || written.step !== stage?.dataset.step)) {
          written.end = now;
          written = null;
        }
        if (portrait && !written) {
          written = {index: debug.writing.length, start: now, end: null, portrait: id, who: portrait.dataset.who, step: stage.dataset.step};
          debug.writing.push(written);
        }
      };
      {
        const request = window.requestAnimationFrame;
        window.requestAnimationFrame = callback => request.call(window, now => {
          frameStart = performance.now();
          try { callback(now); } finally { frameStart = null; }
        });
        const gl = WebGLRenderingContext.prototype;
        const draw = gl.drawElements, upload = gl.texImage2D;
        if (trace) gl.texImage2D = function (...args) {
          const portrait = this.canvas.closest('.career-portrait');
          if (portrait && args[0] === this.TEXTURE_2D) {
            debug.initializations.push({at: performance.now(), portrait: idOf(portrait), who: portrait.dataset.who, src: portrait.dataset.src,
              step: portrait.closest('.career-stage')?.dataset.step, writing: portrait.dataset.writing});
          }
          return upload.apply(this, args);
        };
        gl.drawElements = function (...args) {
          const portrait = this.canvas.closest('.career-portrait');
          const started = performance.now();
          const result = draw.apply(this, args);
          if (portrait) lastDraw.set(portrait, {at: performance.now(), started, frameStart});
          return result;
        };
        new MutationObserver(writingWindow).observe(document, {subtree: true, childList: true, attributes: true,
          attributeFilter: ['data-writing', 'data-step', 'data-testid']});
      }
      let active = null, previousFrame = 0;
      const frame = now => {
        writingWindow();
        const stage = document.querySelector('.career-stage');
        const p = stage?.querySelector('[data-testid=career-portrait][data-writing=yes][data-mouth-ready=yes]');
        const key = p && stage.dataset.step + ':' + p.dataset.src;
        if (!key || !['open', 'closed'].includes(p.dataset.mouth)) active = null;
        else if (!active || active.key !== key) {
          active = {who: p.dataset.who, key, mouth: p.dataset.mouth, changes: []};
          Object.assign(active, {writing: written?.index, portrait: idOf(p), firstSample: performance.now()});
          windows.push(active);
        } else if (p.dataset.mouth !== active.mouth) {
          active.mouth = p.dataset.mouth;
          const change = {observed: now, earliest: previousFrame};
          Object.assign(change, {mouth: p.dataset.mouth, writing: written?.index, draw: lastDraw.get(p), sample: performance.now()});
          active.changes.push(change);
        }
        previousFrame = now;
        requestAnimationFrame(frame);
      };
      requestAnimationFrame(frame);
    }, mouthMode === 'trace');
    const stage = page.locator('.career-stage');
    const naturalWriting = async untilView => {
      for (let attempt = 0; attempt < 50; attempt++) {
        const step = await stage.getAttribute('data-step');
        if (await stage.getAttribute('data-view') === untilView) return;
        const stepSelector = `[data-step=${JSON.stringify(step)}]`;
        const advance = stage.and(page.locator(stepSelector));
        const interrupted = stage.and(page.locator(`:not(${stepSelector})`));
        await advance.locator('.career-next.waiting:not(:disabled)').or(interrupted).first().waitFor({timeout: 20000});
        if (await advance.locator('.career-next.cut').count()) await page.waitForTimeout(750);
        if (await advance.locator('.career-next.waiting:not(:disabled)').count()) {
          try { await advance.getByRole('button', {name: 'Avanti', exact: true}).click({timeout: 2000}); }
          catch (error) { if (await advance.count()) throw error; }
          await page.waitForTimeout(60);
        }
      }
      throw new Error(`La misura del ritmo non ha raggiunto ${untilView}`);
    };
    const click = name => page.getByRole('button', {name, exact: true}).first().click();
    const enter = async id => {
      await click(trial.nodi.find(node => node.id === id).titolo);
      await click('Entra');
      await stage.and(page.locator('[data-ready=yes]')).waitFor();
    };
    // The first line has many short cuts. Include node D to sample complete cycles of Piera's slow clock.
    await openTrial(page);
    await naturalWriting('scelta');
    await click('con Mara');
    await enter('nodo-b');
    await naturalWriting('partita');
    await click('Vinci');
    await enter('nodo-d');
    await naturalWriting('partita');
    const windows = await page.evaluate(() => window.__careerMouthWindows);
    const trace = await page.evaluate(() => window.__careerMouthTrace);
    const report = {};
    for (const who of ['piera', 'mara', 'spazienzio']) {
      const windowsWithChanges = windows.filter(window => window.who === who && window.changes.length >= 2);
      const halfPeriod = 1000 / (3.5 * (cast.personaggi[who].tempoAnimazioni ?? 1));
      const allIntervals = windowsWithChanges.flatMap(window => window.changes.slice(1).map((end, i) => {
        const start = window.changes[i];
        const writing = trace.writing[start.writing];
        const endingWindow = trace.writing[end.writing];
        const firstInterval = i === 0, lastInterval = i === window.changes.length - 2;
        const phaseEdge = change => Math.floor((change.draw?.frameStart ?? change.draw?.started ?? change.sample) / halfPeriod) * halfPeriod;
        const startPhase = phaseEdge(start), endPhase = phaseEdge(end);
        // An opening within the already open half-period when writing started is a writing edge, not a rhythm change.
        const startCut = firstInterval && start.mouth === 'open' && writing && startPhase < writing.start && start.draw?.at >= writing.start;
        const endCut = lastInterval && end.mouth === 'closed' && writing?.end != null && end.draw?.at >= writing.end && endPhase === startPhase;
        return {window, start, end, writing, endingWindow, firstInterval, lastInterval, startPhase, endPhase, startCut: !!startCut, endCut,
          duration: end.observed - start.observed, upper: end.observed - start.earliest};
      }));
      const bounded = allIntervals.filter(item => item.writing && item.writing === item.endingWindow && !item.startCut && !item.endCut);
      const intervals = mouthMode === 'trace' ? allIntervals : bounded;
      assert.ok(intervals.length > 0, `Manca un intervallo completo di ${who}`);
      const duration = intervals.reduce((total, item) => total + item.duration, 0);
      report[who] = {
        windows: windowsWithChanges.length, intervals: intervals.length,
        changesPerSecond: +(1000 * intervals.length / duration).toFixed(2),
        shortestMs: +Math.min(...intervals.map(item => item.duration)).toFixed(1),
        halfPeriodMs: +halfPeriod.toFixed(1),
        belowHalfPeriod: intervals.filter(item => item.upper + 1 < halfPeriod).length,
        clippedAtWritingEdges: allIntervals.length - bounded.length,
      };
      if (mouthMode === 'trace') report[who].shortIntervals = allIntervals.filter(item => item.upper + 1 < halfPeriod).map(({window, ...item}) => ({
        step: window.key, ...item,
        uploads: trace.initializations.filter(initialization => initialization.portrait === window.portrait &&
          initialization.at >= (item.writing?.start ?? window.firstSample) && initialization.at <= (item.writing?.end ?? item.end.sample)),
      }));
    }
    return report;
  } finally { await page.close(); }
}

await mkdir(out, {recursive: true});
const preview = spawn(process.execPath, ['node_modules/vite/bin/vite.js', 'preview', '--port', String(port), '--strictPort'],
  {cwd: new URL('..', import.meta.url), env: {...process.env, BM_PORT: String(port)}, stdio: 'pipe'});
const stopPreview = () => { if (!preview.killed) preview.kill(); };
for (let i = 0; ; i++) {
  try { if ((await fetch(base)).ok) break; } catch {}
  if (i > 100) { stopPreview(); throw new Error(`Anteprima non raggiungibile su ${base}`); }
  await new Promise(resolve => setTimeout(resolve, 200));
}

const report = {date: new Date().toISOString(), base, measures: {}};
let browser;
const mouthDeadline = mouthOnly ? setTimeout(async () => {
  console.error('Misura del ritmo interrotta dopo 5 minuti');
  stopPreview();
  await Promise.race([browser?.close(), new Promise(resolve => setTimeout(resolve, 2000))]).catch(() => {});
  process.exit(1);
}, 300_000) : null;
let failed = false;
try {
  browser = await chromium.launch({channel: 'msedge', headless: process.env.BM_HEADED !== '1'});
  if (mouthOnly) {
    if (mouthMode === 'trace') {
      report.traces = [];
      for (let i = 0; i < 3; i++) {
        const cadence = await measureMouthCadence(browser);
        report.traces.push(cadence);
        console.log(`Traccia ${i + 1}: ${JSON.stringify(Object.fromEntries(Object.entries(cadence).map(([who, result]) =>
          [who, {brevi: result.belowHalfPeriod, troncatiAllInizio: result.shortIntervals.filter(interval => interval.startCut).length}])) )}`);
      }
    } else {
      report.mouthCadence = await measureMouthCadence(browser);
      console.log(JSON.stringify(report.mouthCadence));
    }
    if (mouthMode === 'g5') for (const [who, cadence] of Object.entries(report.mouthCadence)) {
      assert.equal(cadence.belowHalfPeriod, 0, `${who}: un cambio ha accorciato un semiperiodo durante la scrittura`);
    }
  }
  for (const [width, height] of mouthOnly ? [] : measures) for (const reduced of [false, true]) {
    const label = `${width}x${height}${reduced ? '-ridotto' : ''}`;
    const viewport = {width, height};
    const touch = !reduced && height > width;
    const page = await browser.newPage({viewport, hasTouch: touch, reducedMotion: reduced ? 'reduce' : 'no-preference'});
    const errors = [], warnings = [], serverRequests = [], browserNotes = [];
    page.on('pageerror', error => errors.push(error.message));
    page.on('console', message => {
      // Edge reports a policy violation when SockJS (the game client, in the main bundle) listens to «unload» at load time: pre-existing, noted, not an error of the careers.
      if (message.type() === 'error' && /^Permissions policy violation: unload/.test(message.text())) browserNotes.push(message.text());
      else if (message.type() === 'error') errors.push(`${message.text()} (${message.location().url})`);
      if (message.type() === 'warning' && /Ripiego/.test(message.text())) warnings.push(message.text());
    });
    page.on('request', request => { if (/^\/(rest|ws)\//.test(new URL(request.url()).pathname)) serverRequests.push(request.url()); });
    const result = {checks: 0, steps: 0, geometry: [], peak: 0, peakNode: null, peakContexts: 0, screens: {}, released: [], fallbacks: [], captures: []};
    const check = (ok, message) => { result.checks++; assert.ok(ok, `${label}: ${message}`); };
    try {
      await page.goto(`${base}/#/carriera/prova`);
      const stage = page.locator('.career-stage');
      const board = page.locator('.career-board[data-ready=yes]');
      const activation = async locator => {
        if (reduced) return keyboardPress(page, locator);
        // The touch pass covers the board. The protected G2–G4 scene keeps its click path.
        if (touch && await locator.evaluate(element => !!element.closest('.career-board'))) return locator.tap();
        return locator.click();
      };
      const click = name => activation(page.getByRole('button', {name, exact: true}).first());
      const closeBoardCard = async () => {
        await click('Chiudi');
        await board.locator('dialog[open]').waitFor({state: 'hidden', timeout: 5000});
      };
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
      const capture = async (name, delay = 1600) => {
        if (reduced) return;
        if (delay) await page.waitForTimeout(delay);  // entrances (Piera 1.5 s) finished
        const file = `${label}-${name}.jpg`;
        await page.screenshot({path: join(out, file), type: 'jpeg', quality: 72});
        result.captures.push(file);
      };
      const stageAttribute = name => page.evaluate(name => document.querySelector('.career-stage')?.getAttribute(name) ?? null, name);
      const step = () => stageAttribute('data-step');
      const view = async () => (await stageAttribute('data-view')) ?? 'mappa';
      const observeMemory = now => {
        if (!now) return;
        result.peakContexts = Math.max(result.peakContexts, now.peakContexts);
        for (const [node, memory] of Object.entries(now.screens)) {
          if (memory.total > (result.screens[node]?.total ?? 0)) result.screens[node] = memory;
        }
        if (now.peak > result.peak) { result.peak = now.peak; result.peakNode = now.peakNode; }
      };

      const moves = traces.casi[1].mosse;
      await board.waitFor();
      await verifyBoard(page, moves[0].stato, check, 'prima apertura');
      check((await stats()).total === boardBytes && boardBytes > 0, 'board loads exactly the inventoried rasters');
      observeMemory(await stats());
      await capture('bacheca-prima', 0);
      if (prototypeUrl && !reduced && (width === 1366 || width === 390)) {
        const file = `${label}-confronto-prototipo.jpg`;
        await comparePrototype(browser, viewport, moves[0].stato, join(out, `${label}-bacheca-prima.jpg`), join(out, file));
        result.captures.push(file);
      }
      if (!reduced && width === 1366) {
        const legend = page.getByRole('button', {name: 'Legenda', exact: true});
        await click('Legenda');
        check(await legend.getAttribute('aria-expanded') === 'false', 'the inline legend closes');
        await click('Legenda');
        check(await legend.getAttribute('aria-expanded') === 'true', 'the inline legend reopens');
      }
      if (!reduced && width === 390) {
        await click('Legenda');
        const legend = page.getByRole('dialog', {name: 'Legenda'});
        check(await legend.isVisible(), 'legend opens');
        check((await legend.locator('h2').evaluate(title => getComputedStyle(title).fontFamily)).includes('Caveat Brush'), 'legend title uses Caveat Brush');
        await capture('bacheca-legenda', 0);
        await closeBoardCard();
        await activation(board.locator('[data-board-node][data-state=aperto]').first());
        const info = page.getByRole('dialog');
        check((await info.textContent()).includes('???'), 'undiscovered node card preserves its unknown title');
        check((await info.locator('h2').evaluate(title => getComputedStyle(title).fontFamily)).includes('Caveat Brush'), 'node card title uses Caveat Brush');
        await capture('bacheca-cartoncino', 0);
        await closeBoardCard();
      }
      // G6: the first opening of the trace loosens a letter (seed prova:allenta:1:0). It trembles and falls after the opening; with
      // reduced motion it is already down. Mouse and touch drag it back, the keyboard puts it back with Enter: the achievement comes once.
      const live = page.locator('.career-board-live');
      if (reduced) check(await live.getAttribute('data-letter') === 'down', 'reduced motion: the loose letter is already down');
      await page.locator('.career-board-live[data-letter=down]').waitFor({timeout: 20000});
      const looseButton = page.getByRole('button', {name: 'Rimetti la lettera al suo posto', exact: true});
      if (reduced) await keyboardPress(page, looseButton);
      else result.letterDrag = await dragLetterBack(page, touch);
      await page.locator('.career-board-live[data-letter=done]').waitFor({timeout: 5000});
      check(await looseButton.count() === 0, 'the letter is back in its place');
      check(await page.evaluate(() => Object.keys(localStorage).some(key => key.startsWith('bm:career:')
        && JSON.parse(localStorage.getItem(key)).account.achievement.includes('al-suo-posto'))), 'al-suo-posto earned by putting the letter back');
      let entries = 0, shown = moves[0].stato;
      let lastNode = null;
      let midpoint = false, secondRun = false;
      for (const [index, move] of moves.entries()) {
        if (index === 0) continue;
        const action = move.azione;
        const before = await step();
        if (action.tipo === 'entra' || move.schermata.tipo === 'mappa') {
          await page.evaluate(() => { window.__previousCareerTextures = window.__bmCareerTextures; });
        }
        switch (action.tipo) {
          case 'nuovoGiro': await click('Nuovo giro'); break;
          case 'entra': {
            const title = trial.nodi.find(node => node.id === action.nodo).titolo;
            const next = await board.locator('[data-board-continue]').getAttribute('data-board-continue');
            const first = Object.entries(statiMappa(trial, shown)).find(([id, point]) => !id.startsWith('fine:') && point.stato === 'disponibile')?.[0];
            check(next === first, `move ${index}: «Continua verso» names the first reachable node (${next})`);
            if (entries++ % 2 === 0 && next === action.nodo) { await activation(continueTo(page, title)); break; }
            await activation(board.locator(`[data-board-node="${action.nodo}"]`));
            const card = page.getByRole('dialog', {name: title});
            check(await card.isVisible(), `move ${index}: the node opens its card, no direct entry`);
            await activation(card.getByRole('button', {name: 'Entra', exact: true}));
            break;
          }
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
              await click('Avanti');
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
        if (move.stato) shown = move.stato;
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
          if (first && node === 'nodo-a' && !reduced) {
            await page.locator('.career-next.cut').waitFor({timeout: 30000});
            await page.waitForTimeout(900);
            const two = await measure('nodo-a:cut');
            check(two.figures.length === 2, `nodo-a:cut: two on stage (${two.figures.map(f => f.who)})`);
            await capture('a-due-in-scena');
          }
          if (action.tipo === 'entra') {
            const previous = await page.evaluate(() => window.__previousCareerTextures());
            check(previous.node === null && previous.total === 0 && previous.contexts === 0, `enter ${node}: board released`);
            result.released.push({from: 'bacheca', to: node, bytes: previous.total, contexts: previous.contexts});
          }
          void m;
        } else {
          await board.waitFor();
          await verifyBoard(page, move.stato, check, `mappa ${index}`);
          const now = await stats();
          check(now.node === 'bacheca' && now.total === boardBytes && now.contexts === 0, `map after ${lastNode}: board alone (${now.total}, ${now.contexts} contexts)`);
          if (before !== null) {
            const previous = await page.evaluate(() => window.__previousCareerTextures());
            check(previous.node === null && previous.total === 0 && previous.contexts === 0, `map after ${lastNode}: scene released`);
            result.released.push({from: lastNode, to: 'bacheca', bytes: previous.total, contexts: previous.contexts});
          }
          if (!reduced && !midpoint && await board.locator('[data-board-node][data-state=escluso]').count()) {
            midpoint = true;
            await capture('bacheca-escluso', 0);
          }
          if (!reduced && !secondRun && giro.numero > 1) {
            secondRun = true;
            await capture('bacheca-secondo-giro', 0);
          }
        }
        observeMemory(await stats());
      }
      await page.getByRole('heading', {name: 'Grappino scappa di nuovo'}).waitFor();
      await capture('fine');
      check(await page.getByText('Finali 2/2 · Achievement 4/4', {exact: false}).isVisible(), 'both endings and four achievements');
      const final = await stats();
      observeMemory(final);
      result.fallbacks = [...new Set([...(final?.fallbacks ?? []), ...warnings])];
      check(result.peak > 0 && result.peak <= CEILING, `texture peak ${(result.peak / MiB).toFixed(2)} MiB within 32 MiB`);
      check(result.peakContexts === (reduced ? 0 : 2), `expected live WebGL contexts (${result.peakContexts})`);
      check(errors.length === 0, `no errors: ${errors.join(' | ')}`);
      check(serverRequests.length === 0, 'no request to the game server');
      await activation(page.getByRole('link', {name: 'Esci', exact: true}).first());
      await page.getByTestId('home').waitFor();
      const afterExit = await stats();
      check(afterExit?.total === 0 && afterExit.contexts === 0, 'route exit also releases the images and WebGL objects');
      if (width === 390) {
        await page.goto(`${base}/#/carriera/prova`);
        await page.getByText('Finali 2/2 · Achievement 4/4', {exact: false}).waitFor();
        await click('Nuovo giro');
        await board.waitFor();
        await click('Progressi');
        check(await page.getByRole('dialog', {name: 'Progressi'}).getByText('Finali 2/2 · Achievement 4/4', {exact: false}).isVisible(),
          'board progress is reachable and survives a new run');
        await closeBoardCard();
        page.once('dialog', dialog => dialog.accept());
        await click('Ricomincia da capo');
        await board.waitFor();
        await verifyBoard(page, moves[0].stato, check, 'dopo il riavvio');
        await activation(page.getByRole('link', {name: 'Esci', exact: true}).first());
        await page.getByTestId('home').waitFor();
        check((await stats()).total === 0, 'route exit releases the board images');
      }
      if (!reduced) {
        await motionChecks(browser, width, height, result, check);
        if (width === 1366 || width === 390) result.boardOpeningMs = await boardOpeningTimes(browser, viewport);
      }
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
  stopPreview();
  await browser?.close();
  if (mouthDeadline !== null) clearTimeout(mouthDeadline);
  const file = join(out, mouthOnly ? 'mouth-cadence.json' : 'career-verify.json');
  await writeFile(file, JSON.stringify(report));
  console.log(`Rapporto: ${file}`);
}
if (failed) process.exit(1);
