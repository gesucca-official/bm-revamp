// CA-0g G2: the dialogue scene as Node tests (level 1 of ST-1): the measures of docs/design/carriere/specifica-asset.md («Come appare la
// scena») on every viewport and both orientations, 750x292 included; the text in pages of two lines with cuts; entrances from the side and
// the two places; the images of each node and the fallbacks, as in the prototype.
import {test} from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import type {Carriera, Cast} from '../../tools/carriere/src/formato.ts';
import {canvasSize, figureBox, liftOf, spriteBox, stageLayout, BUTTON_HEIGHT} from '../src/career/stage.ts';
import {appearance, approach, ENTRANCE, offset, ON_STAGE, REACTS, reactingScale, sideOf, SLIDE, type Place} from '../src/career/motion.ts';
import {advance, begin, inView, MIN_CUT, pages, stops, tap} from '../src/career/text.ts';
import {background, cutExpression, inheritsScene, nodeTextures, portrait, sceneTextures, sprite} from '../src/career/plan.ts';

const json = (path: string) => JSON.parse(readFileSync(new URL(path, import.meta.url), 'utf8'));
const cast = json('../../tools/carriere/cast.json') as Cast;
const trial = json('../../tools/carriere/pacchetti/prova.json').carriera as Carriera;
const VIEWPORTS: [number, number][] = [[1366, 768], [844, 390], [390, 844], [750, 292], [1920, 1080], [1280, 800], [360, 640], [412, 915], [768, 1024], [667, 375]];
const head = (who: string) => cast.personaggi[who].animazione!.maglia!.testa.raggio;
const near = (a: number, b: number, eps = 1e-6) => Math.abs(a - b) < eps;

test('the window: two lines and a margin, body fixed per orientation; at the test sizes about 15% (31 px) and 16% (21 px, buttons 46 px)', () => {
  const wide = stageLayout(1366, 768);
  assert.equal(wide.portrait, false);
  assert.ok(wide.textPx >= 30 && wide.textPx <= 32, `body ${wide.textPx}`);
  assert.ok(wide.dialog.height / 768 > 0.13 && wide.dialog.height / 768 < 0.17, `window ${wide.dialog.height / 768}`);
  const tall = stageLayout(390, 844);
  assert.equal(tall.portrait, true);
  assert.ok(tall.textPx >= 20 && tall.textPx <= 22, `body ${tall.textPx}`);
  assert.ok(tall.dialog.height / 844 > 0.14 && tall.dialog.height / 844 < 0.18, `window ${tall.dialog.height / 844}`);
  assert.ok(BUTTON_HEIGHT >= 44 && tall.buttons.height === BUTTON_HEIGHT);
  for (const [w, h] of VIEWPORTS) {
    const l = stageLayout(w, h);
    assert.ok(l.textPx <= (l.portrait ? 24 : 34), `${w}x${h}: body ${l.textPx}`);
    assert.ok(near(l.text.height, 2 * l.lineHeight * l.textPx), `${w}x${h}: exactly two lines`);
    assert.ok(l.text.top >= l.dialog.top && l.text.top + l.text.height <= l.dialog.top + l.dialog.height, `${w}x${h}: text inside the window`);
    assert.ok(near(l.dialog.top + l.dialog.height, h), `${w}x${h}: window at the bottom`);
    assert.ok(l.text.left >= 0 && l.text.left + l.text.width <= w, `${w}x${h}: text inside the screen`);
    assert.ok(l.text.width >= 16 * l.textPx, `${w}x${h}: a line holds a few words (${l.text.width / l.textPx} em)`);
    assert.ok(l.dialog.height < h * 0.32, `${w}x${h}: the window leaves the scene (${(l.dialog.height / h).toFixed(2)})`);
    if (l.portrait) {
      // The buttons are the last row of the window, under the text.
      assert.ok(l.buttons.top >= l.text.top + l.text.height && l.buttons.top + l.buttons.height <= h, `${w}x${h}: buttons in the window`);
    } else {
      assert.ok(l.buttons.top + l.buttons.height < l.name.top, `${w}x${h}: buttons at the top`);
    }
  }
  // The same body whatever the line: the window does not change with the text (Phase F).
  assert.deepEqual(stageLayout(1366, 768), stageLayout(1366, 768));
});

test('the window does not grow with the safe areas beyond the inset itself', () => {
  const plain = stageLayout(844, 390), inset = stageLayout(844, 390, {left: 44, right: 44, bottom: 21, top: 0});
  assert.equal(inset.dialog.height - plain.dialog.height, 21);
  assert.ok(inset.text.left >= plain.text.left + 44 && inset.text.left + inset.text.width <= 844 - 44);
});

test('the portrait: 85% high left of centre in landscape, 75% centred in portrait, lower part behind the window, eyes above it', () => {
  for (const [w, h] of VIEWPORTS) {
    const l = stageLayout(w, h);
    assert.ok(near(l.figureHeight, h * (l.portrait ? 0.75 : 0.85)), `${w}x${h}: height`);
    assert.ok(near(l.figureWidth, l.figureHeight * 2 / 3), `${w}x${h}: never stretched`);
    assert.ok(l.portrait ? near(l.centre, w / 2) : l.centre < w / 2, `${w}x${h}: place`);
    for (const who of ['mara', 'spazienzio', 'piera']) {
      const lift = liftOf(l, cast.personaggi[who].verticale?.alza);
      const {box} = figureBox(l, {place: 'alone', scale: 1, lift});
      assert.ok(box.top + box.height > l.dialog.top, `${w}x${h} ${who}: the lower edge stays behind the window`);
      // Eyes at a quarter of the canvas height (specifica, «Ritratti»): visible above the window and the name tag, inside the screen.
      const eyes = box.top + box.height / 4;
      assert.ok(eyes > 0 && eyes < l.name.top, `${w}x${h} ${who}: eyes at ${eyes.toFixed(0)}, window at ${l.dialog.top.toFixed(0)}`);
      if (!l.portrait) assert.ok(box.left >= 0 && box.left + box.width <= w, `${w}x${h} ${who}: whole in landscape`);
    }
  }
  // Spazienzio higher in portrait (cast, 8% of the screen), nobody higher in landscape.
  assert.ok(near(liftOf(stageLayout(390, 844), cast.personaggi.spazienzio.verticale?.alza), 0.08 * 844));
  assert.equal(liftOf(stageLayout(1366, 768), cast.personaggi.spazienzio.verticale?.alza), 0);
});

test('two on stage: the speaker in focus on the left, whoever reacts darker, behind, to the side, head at 80% of the speaker', () => {
  for (const [w, h] of VIEWPORTS) {
    const l = stageLayout(w, h);
    for (const speaker of ['mara', 'spazienzio', 'piera']) for (const reacting of ['mara', 'spazienzio', 'piera']) {
      if (speaker === reacting) continue;
      const scale = reactingScale(head(speaker), head(reacting));
      const s = figureBox(l, {place: 'speaks', scale: 1, lift: liftOf(l, cast.personaggi[speaker].verticale?.alza)});
      const r = figureBox(l, {place: 'reacts', scale, lift: liftOf(l, cast.personaggi[reacting].verticale?.alza)});
      const centre = (b: {left: number; width: number}) => b.left + b.width / 2;
      assert.ok(centre(r.drawn) > centre(s.drawn), `${w}x${h}: whoever reacts on the right`);
      assert.ok(near((r.drawn.width * head(reacting)) / (s.drawn.width * head(speaker)), REACTS.head), `${w}x${h} ${reacting} by ${speaker}: head 80%`);
      assert.ok(r.drawn.height < s.drawn.height, `${w}x${h}: smaller`);
      // The face of whoever reacts stays on the screen.
      const face = r.drawn.left + r.drawn.width * cast.personaggi[reacting].animazione!.maglia!.testa.u;
      assert.ok(face > 0 && face < w, `${w}x${h} ${reacting}: face on screen (${face.toFixed(0)} of ${w})`);
      if (l.portrait) assert.ok(centre(r.drawn) - centre(s.drawn) < s.drawn.width, `${w}x${h}: in portrait they overlap`);
      else assert.ok(centre(r.drawn) - centre(s.drawn) > s.drawn.width * 0.9, `${w}x${h}: in landscape side by side`);
    }
  }
  assert.ok(REACTS.light > 0.55 && REACTS.light < 0.85, 'darker, still visible');
});

test('entrances and exits only from the side, without blinking; the speaker enters from the right and leaves left, whoever reacts both right', () => {
  for (const side of [1, -1] as const) {
    assert.deepEqual(appearance('enter', ENTRANCE, side), ON_STAGE);
    assert.equal(appearance('enter', 0, side).opacity, 0);
    assert.equal(appearance('leave', ENTRANCE, side).opacity, 0);
    let previous = -1, distance = Infinity;
    for (let t = 0; t <= ENTRANCE; t += 0.005) {
      const a = appearance('enter', t, side);
      assert.ok(a.opacity >= previous && Math.abs(a.dx) <= distance + 1e-12, 'no step back');
      previous = a.opacity; distance = Math.abs(a.dx);
    }
  }
  assert.ok(appearance('enter', 0.05, 1).dx > 0.3 && appearance('leave', 0.3, -1).dx < -0.1);
  const sides: [Place, 'enter' | 'leave', 1 | -1][] = [['alone', 'enter', 1], ['alone', 'leave', -1], ['speaks', 'leave', -1], ['reacts', 'enter', 1], ['reacts', 'leave', 1]];
  for (const [place, way, side] of sides) assert.equal(sideOf(place, way), side, `${place} ${way}`);
  assert.ok(offset('reacts', false) > 0.85 && offset('reacts', true) > 0.24 && offset('reacts', true) < 0.3, 'to the side');
  assert.equal(offset('alone', true), 0);
  // Sliding: towards the wanted value, never past it, independent of the frame rate.
  let x = 0, y = 0;
  for (let i = 0; i < 30; i++) { const n = approach(x, 1, 1 / 60, SLIDE); assert.ok(n > x && n < 1); x = n; }
  for (let i = 0; i < 15; i++) y = approach(y, 1, 1 / 30, SLIDE);
  assert.ok(near(x, y, 1e-9));
  // Piera is slow (cast time factor): her entrance lasts more than three times.
  assert.ok(ENTRANCE / (cast.personaggi.piera.tempoAnimazioni ?? 1) > 1.4);
});

test('the text: pages of two lines from the wraps, a page waits for a tap and starts empty; cuts after «...» wait at least 700 ms', () => {
  assert.deepEqual(pages([0, 5, 10, 15, 20], [0, 0, 1, 2, 2]), [0, 15]);
  assert.deepEqual(pages([0, 4, 8, 12, 16, 20], [0, 1, 2, 3, 4, 5]), [0, 8, 16]);
  const text = 'Uno due tre quattro cinque sei sette otto.';
  const list = stops(text, false, [0, 20]);
  const run = begin(text);
  advance(run, list, 100, 0);
  assert.equal(run.waiting, true);
  assert.equal(inView(text, run, list).visible, 'Uno due tre quattro ');
  tap(run, list, 0);
  assert.equal(inView(text, run, list).visible, '', 'the next page starts empty');
  advance(run, list, 100, 0);
  assert.equal(run.complete, true);
  const piera = 'Grappino... non c\'è più... era qui.';
  const cuts = stops(piera, true, [0]);
  const slow = begin(piera);
  advance(slow, cuts, 100, 1000);
  assert.equal(slow.cut, 1000);
  assert.deepEqual(tap(slow, cuts, 1000 + MIN_CUT - 100), {used: true, wait: 100});
  assert.deepEqual(tap(slow, cuts, 1000 + MIN_CUT), {used: true});
  assert.equal(slow.cuts, 1);
  // Interrupted lines stop half way through the last piece, once.
  const cut = begin('Prima... poi dopo un poco');
  const list2 = stops('Prima... poi dopo un poco', true, [0]);
  advance(cut, list2, 100, 0); tap(cut, list2, MIN_CUT);
  let interrupted = 0;
  for (let i = 0; i < 40; i++) if (advance(cut, list2, 1, 0, true).interrupt) interrupted++;
  assert.equal(interrupted, 1);
});

test('the background covers the screen; sprites stand on the background, in portrait on the screen when the cast says so', () => {
  for (const [w, h] of VIEWPORTS) {
    const l = stageLayout(w, h), b = l.background;
    assert.ok(b.left <= 0 && b.top <= 0 && b.left + b.width >= w - 1e-6 && b.top + b.height >= h - 1e-6, `${w}x${h}: cover`);
    assert.ok(near(b.width / b.height, 1.5), 'not stretched');
    const bike = spriteBox(l, cast.sprite['bici-mara']);
    assert.ok(near(bike.top + bike.height, b.top + cast.sprite['bici-mara'].piedi * b.height), `${w}x${h}: feet on the background`);
  }
  const crowd = spriteBox(stageLayout(390, 844), cast.sprite.combriccola);
  assert.ok(near(crowd.height, 0.5 * 844));
});

test('canvases: the device ratio capped at 2 and never larger than the image (a scaled-down copy, no mipmaps)', () => {
  const image = {width: 683, height: 1024};
  assert.deepEqual(canvasSize({width: 435, height: 653}, 1, image), {width: 436, height: 653}, 'width from the image aspect');
  assert.deepEqual(canvasSize({width: 422, height: 633}, 3, image), image, 'never enlarged');
  assert.deepEqual(canvasSize({width: 200, height: 300}, 3, image), {width: 400, height: 600});
});

test('the images of each node of the «prova» come from the package and the cast; the fallbacks are the prototype ones', () => {
  const has = () => true;
  const a = nodeTextures(trial, cast, 'nodo-a', has);
  // Piera speaks, Mara and Spazienzio react with the exasperated expressions of the cast.
  assert.deepEqual(a.filter(item => item.kind !== 'mouth').map(item => item.path), ['ritratti/mara-esasperata.webp', 'ritratti/mara-illuminata.webp', 'ritratti/piera-offesa.webp',
    'ritratti/spazienzio-esasperato.webp', 'ritratti/spazienzio-serio.webp', 'sfondi/s2-interno.webp']);
  assert.deepEqual(a.filter(item => item.kind === 'mouth').map(item => item.path),
    ['bocche/mara-illuminata.webp', 'bocche/piera-offesa.webp', 'bocche/spazienzio-serio.webp']);
  const h = nodeTextures(trial, cast, 'nodo-h', has).map(item => item.path);
  assert.ok(h.includes('sprite/bici-mara.webp') && h.includes('sprite/grappino-seduto.webp') && h.includes('sfondi/s1-esterno.webp'));
  assert.ok(nodeTextures(trial, cast, 'nodo-d', has).some(item => item.path === 'ritratti/piera-assonnata.webp'), 'retry lines too');
  for (const node of trial.nodi) assert.equal(inheritsScene(trial, node.id), false, `${node.id} sets its own background`);
  // Grappino is only a sprite in the «prova»: its placeholder portrait (prototipi/carriere/segnaposto) is never asked for.
  const all = trial.nodi.flatMap(node => nodeTextures(trial, cast, node.id, has).map(item => item.path));
  assert.equal(all.some(path => path.startsWith('segnaposto/')), false);
  // Fallbacks: the written expression when the exasperated one has no image; the base background for a missing variant; the first pose.
  assert.deepEqual(cutExpression(cast, 'mara', 'neutra', path => !path.includes('esasperata')), {expression: 'neutra', fallback: 'mara esasperata'});
  assert.deepEqual(cutExpression(cast, 'mara', 'neutra', has), {expression: 'esasperata'});
  assert.deepEqual(cutExpression(cast, 'piera', 'offesa', has), {expression: 'offesa'}, 'no cut expression in the cast');
  assert.deepEqual(background(cast, 'S2', 'disordine', has), {path: 'sfondi/s2-interno-disordine.webp'});
  assert.deepEqual(background(cast, 'S2', 'disordine', () => false), {path: 'sfondi/s2-interno.webp', fallback: 'S2 disordine'});
  assert.deepEqual(background(cast, 'S1', 'nessuna', has), {path: 'sfondi/s1-esterno.webp', fallback: 'S1 nessuna'});
  assert.deepEqual(sprite(cast, 'grappino', 'vola'), {path: 'sprite/grappino-seduto.webp', fallback: 'grappino vola'});
  assert.deepEqual(sprite(cast, 'grappino', undefined), {path: 'sprite/grappino-seduto.webp'});
  assert.equal(portrait(cast, 'padrone', undefined), null, 'shadows have no portrait');
  assert.deepEqual(sceneTextures(cast, {sfondo: 'S1', variante: 'insegna-spenta', sprite: {grappino: 'russa'}}, has).map(item => item.path),
    ['sfondi/s1-esterno-insegna-spenta.webp', 'sprite/grappino-russa.webp']);
});
