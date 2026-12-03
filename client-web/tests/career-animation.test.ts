import test from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import type {Cast} from '../../tools/carriere/src/formato.ts';
import {appearance, blendPose, deform, DISSOLVE, ENTRANCE, HEAD_LIMIT, headDegrees, mixPoseValue, motionTime, movement, ON_STAGE,
  portraitMode, poseBlendProgress, speakerMouth} from '../src/career/motion.ts';
import {ellipseWeight, findMouthZone, MOUTH_ALIGNMENT_LIMIT, mouthAlignment, mouthCrop, mouthDifference, mouthZone} from '../src/career/mouth.ts';

const cast = JSON.parse(readFileSync(new URL('../../tools/carriere/cast.json', import.meta.url), 'utf8')) as Cast;
const {mara, piera, spazienzio} = cast.personaggi;
const times = Array.from({length: 201}, (_, i) => i / 100);

test('the cast chooses the deformation and reduced motion overrides it', () => {
  assert.equal(portraitMode(piera.animazione, 'offesa', false), 'maglia');
  assert.equal(portraitMode(piera.animazione, 'brilla', false), 'movimento');
  assert.equal(portraitMode(piera.animazione, 'offesa', true), 'still');
  assert.equal(portraitMode({modo: 'maglia'}, 'offesa', false), 'movimento');
  assert.equal(portraitMode(undefined, undefined, false), 'movimento');
  assert.ok(times.some(t => Math.abs(movement('brilla', t, null, 1000).rot) > 2));
});

for (const person of [piera, mara, spazienzio]) test(`the mesh of ${person.nome} keeps the lower edge and turns the head as a unit`, () => {
  const mesh = person.animazione!.maglia!;
  const top = {u: mesh.testa.u, v: 0.15};
  const forehead = {u: top.u + 0.05, v: 0.2};
  const distance = (a: typeof top, b: typeof top) => Math.hypot(a.u - b.u, (a.v - b.v) * mesh.aspetto);
  const displaced = times.map(t => deform(top.u, top.v, t, true, null, mesh).u - top.u);
  assert.ok(Math.max(...displaced) > 0.01 && Math.min(...displaced) < -0.005);
  for (const t of [0, 0.3, 1.9]) {
    const bottom = deform(0.7, 1, t, true, 0, mesh);
    assert.ok(distance(bottom, {u: 0.7, v: 1}) < 1e-9);
    const a = deform(top.u, top.v, t, true, null, mesh);
    const b = deform(forehead.u, forehead.v, t, true, null, mesh);
    assert.ok(Math.abs(distance(a, b) - distance(top, forehead)) < 1e-6);
  }
  assert.ok(Math.max(...times.map(t => Math.abs(headDegrees(t, true, 0)))) < HEAD_LIMIT);
  assert.ok(Math.abs(headDegrees(2.2, true, 0) - headDegrees(2.2, true, null)) > 1);
});

test('DC21: the mouth stays in phase throughout writing and closes as soon as writing stops', () => {
  for (const character of [piera, mara, spazienzio]) {
    const tempo = character.tempoAnimazioni ?? 1;
    const halfPeriod = 1000 / (3.5 * tempo);
    for (let half = 0; half < 12; half++) {
      const open = half % 2 === 0;
      for (const ms of [half * halfPeriod + 0.1, (half + 1) * halfPeriod - 0.1]) {
        const time = motionTime(ms, tempo);
        assert.equal(speakerMouth(time, true, true), open);
        assert.equal(speakerMouth(time, false, true), false);
        assert.equal(speakerMouth(time, true, false), false);
      }
    }
  }
});

test('one cast clock scales the mouth, mesh, entrance and exit', () => {
  const factor = piera.tempoAnimazioni!;
  assert.equal(factor, 0.3);
  assert.equal(motionTime(1000, factor), 0.3);
  assert.ok(motionTime(1000, factor) < ENTRANCE);
  assert.notDeepEqual(appearance('enter', motionTime(1000, factor)), ON_STAGE);
  assert.deepEqual(appearance('enter', motionTime(1500, factor)), ON_STAGE);
  assert.equal(appearance('leave', motionTime(1500, factor)).opacity, 0);
  assert.notEqual(speakerMouth(motionTime(500, factor), true, true), speakerMouth(motionTime(500, 1), true, true));
  const mesh = piera.animazione!.maglia!;
  assert.notDeepEqual(deform(0.5, 0.2, motionTime(1000, factor), true, null, mesh), deform(0.5, 0.2, 1, true, null, mesh));
});

test('the pose blends over 180 real milliseconds in both directions between mesh and movement', () => {
  const mesh = {tx: 0, ty: 0, rot: 0, sx: 1, sy: 1};
  const moving = {tx: 2, ty: 4, rot: -2, sx: 1.5, sy: 0.5};
  const midpoint = {tx: 1, ty: 2, rot: -1, sx: 1.25, sy: 0.75};
  for (const [from, target] of [[mesh, moving], [moving, mesh]]) {
    assert.equal(blendPose(from, target, -1), from);
    assert.equal(blendPose(from, target, 0), from);
    assert.deepEqual(blendPose(from, target, DISSOLVE / 2), midpoint);
    assert.equal(blendPose(from, target, 180), target);
    assert.equal(blendPose(from, target, 500), target);
  }
  assert.equal(poseBlendProgress(90), 0.5, 'Piera uses the dissolve clock for both the pose and the vertices');
  assert.equal(mixPoseValue(0.25, 0.5, poseBlendProgress(90)), 0.375);
});

test('another expression starts from the pose on screen during an interrupted blend', () => {
  const before = {tx: 0, ty: 0, rot: 0, sx: 1, sy: 1};
  const previous = {tx: 4, ty: 8, rot: -4, sx: 1.5, sy: 0.5};
  const next = {tx: 2, ty: 6, rot: 2, sx: 2, sy: 1};
  const onScreen = blendPose(before, previous, 90);
  assert.equal(blendPose(onScreen, next, 0), onScreen);
  assert.deepEqual(blendPose(onScreen, next, 90), {tx: 2, ty: 5, rot: 0, sx: 1.625, sy: 0.875});
  assert.equal(blendPose(onScreen, next, 180), next);
});

test('the expression can move the cast mouth zone and misaligned variants are detected', () => {
  assert.deepEqual(mouthZone(spazienzio.bocca!, 'furioso'), {u: 0.457, v: 0.395, ru: 0.1, rv: 0.075});
  assert.equal(mouthZone(spazienzio.bocca!, 'serio'), spazienzio.bocca);
  const width = 40, height = 60, zone = {u: 0.5, v: 0.3, ru: 0.1, rv: 0.05};
  const differences = new Uint8Array(width * height);
  assert.equal(findMouthZone(differences, width, height, zone), null);
  differences.fill(200, 17 * width + 18, 17 * width + 22);
  assert.ok(findMouthZone(differences, width, height, zone));
  assert.equal(mouthAlignment(differences, width, height, zone), 0);
  differences.fill(200, 45 * width, 46 * width);
  assert.ok(mouthAlignment(differences, width, height, zone)! > MOUTH_ALIGNMENT_LIMIT);
  const base = [50, 20, 10, 249, 50, 20, 10, 255];
  assert.deepEqual([...mouthDifference(base, [100, 40, 35, 255, 100, 40, 35, 255])], [0, 50]);
});

test('a crop changes colour only inside the ellipse and two pixels inside both silhouettes', () => {
  const width = 40, height = 40, pixels = width * height;
  const base = new Uint8ClampedArray(pixels * 4), alternate = new Uint8ClampedArray(pixels * 4);
  for (let y = 0; y < height; y++) for (let x = 0; x < width; x++) {
    const i = (y * width + x) * 4;
    base.set([100, 100, 100, x >= 12 && x <= 29 ? 255 : 220], i);
    alternate.set([200, 50, 25, x >= 13 && x <= 28 ? 255 : 200], i);
  }
  const zone = {u: 0.5, v: 0.5, ru: 0.26, rv: 0.15};
  const crop = mouthCrop(base, alternate, width, height, zone);
  assert.ok(crop.width < width && crop.height < height);
  const pixel = (x: number, y: number) => {
    const i = ((y - crop.y) * crop.width + (x - crop.x)) * 4;
    return [...crop.pixels.slice(i, i + 4)];
  };
  assert.deepEqual(pixel(20, 20), [200, 50, 25, 255]);
  assert.equal(pixel(13, 20)[3], 0);
  assert.equal(pixel(14, 20)[3], 0);
  assert.equal(pixel(15, 20)[3], 255);
  assert.equal(pixel(15, 14)[3], 0);
  assert.ok(Math.abs(ellipseWeight(0.5 + 0.85 * zone.ru, 0.5, zone) - 0.5) < 1e-9);
});
