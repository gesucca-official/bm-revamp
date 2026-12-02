// CA-0g G2: entrances, exits and the two places on stage, ported from the prototype (prototipi/carriere/src/animazione.ts, Phases H, J and K;
// the client owns them from here on, proposal §6). Pure functions of time, tested in tests/career-scene.test.ts. Nobody appears all at once:
// they enter and leave from the side in 0.45 s (Piera slower, through the cast time factor); the speaker does not leave when someone reacts,
// slides aside and makes room; whoever reacts is darker, behind, smaller (head at 80% of the speaker's, measured on the cast head) and
// towards the edge. No mirroring: the portraits are asymmetric. With reduced motion everything just changes.

import type {AnimazioneCast, Controlli, ModoAnimazione} from '../../../tools/carriere/src/formato.ts';

/** How long an entrance or an exit lasts, in seconds, at normal time. */
export const ENTRANCE = 0.45;
/** How a portrait stands while it enters or leaves: offset in fractions of its width, opacity. */
export type Appearance = {dx: number; opacity: number};
export const ON_STAGE: Appearance = {dx: 0, opacity: 1};

const easeOut = (u: number) => 1 - (1 - u) ** 3;
const easeIn = (u: number) => u ** 3;

/** The portrait t seconds after an entrance or an exit started, from the side `side` (+1 right, −1 left). */
export function appearance(way: 'enter' | 'leave', t: number, side: 1 | -1 = 1): Appearance {
  const u = Math.min(1, Math.max(0, t / ENTRANCE));
  if (way === 'enter' && u >= 1) return ON_STAGE;
  return way === 'enter'
    ? {dx: side * 0.55 * (1 - easeOut(u)), opacity: Math.min(1, u * 2.5)}
    : {dx: side * 0.45 * easeIn(u), opacity: 1 - u};
}

export type Place = 'alone' | 'speaks' | 'reacts';
/** Where a place stands, in portrait widths from the place of someone alone. In portrait orientation the two overlap a little. */
export function offset(place: Place, portrait: boolean): number {
  if (place === 'alone') return 0;
  if (place === 'speaks') return portrait ? -0.2 : -0.28;
  return portrait ? 0.26 : 0.95;
}
/** From which side a place enters and leaves: whoever reacts from the right; whoever speaks enters from the right and leaves to the left. */
export const sideOf = (place: Place, way: 'enter' | 'leave'): 1 | -1 => (place === 'reacts' || way === 'enter' ? 1 : -1);
/** Whoever reacts: the light, and the head size relative to the speaker's. */
export const REACTS = {light: 0.7, head: 0.8};
/** The scale of whoever reacts so that the head is 80% of the speaker's, from the cast head radii; without them, 80% of the image. */
export function reactingScale(speakerHead?: number, reactingHead?: number): number {
  return speakerHead && reactingHead ? (REACTS.head * speakerHead) / reactingHead : REACTS.head;
}
/** A value that moves towards the wanted one without jumps: after `tau` seconds it has done two thirds of the way. */
export const approach = (current: number, wanted: number, dt: number, tau: number) =>
  wanted + (current - wanted) * Math.exp(-Math.max(0, dt) / tau);
/** How long sliding to a place or into the shade takes (tau, seconds, at normal time). */
export const SLIDE = 0.16;
/** The cross-fade of a portrait that changes expression, and of a background that changes variant (ms). */
export const DISSOLVE = 180;

// CA-0g G4: the prototype's procedural motion, mesh deformation and speech cadence.
export function portraitMode(animation: AnimazioneCast | undefined, expression: string | undefined, reduced: boolean): 'still' | ModoAnimazione {
  if (reduced) return 'still';
  const wanted = (expression && animation?.espressioni?.[expression]) || animation?.modo || 'movimento';
  return wanted === 'maglia' && !animation?.maglia ? 'movimento' : wanted;
}

export const motionTime = (milliseconds: number, factor: number) => milliseconds * factor / 1000;

export type Pose = {tx: number; ty: number; rot: number; sx: number; sy: number};
export const STILL: Pose = {tx: 0, ty: 0, rot: 0, sx: 1, sy: 1};

/** Expression changes use the same wall clock as the texture dissolve. */
export const poseBlendProgress = (elapsed: number) => Math.max(0, Math.min(1, elapsed / DISSOLVE));
export const mixPoseValue = (from: number, target: number, progress: number) => from + (target - from) * progress;

export function blendPose(from: Pose, target: Pose, elapsed: number): Pose {
  const progress = poseBlendProgress(elapsed);
  if (progress === 0) return from;
  if (progress === 1) return target;
  return {
    tx: mixPoseValue(from.tx, target.tx, progress), ty: mixPoseValue(from.ty, target.ty, progress),
    rot: mixPoseValue(from.rot, target.rot, progress),
    sx: mixPoseValue(from.sx, target.sx, progress), sy: mixPoseValue(from.sy, target.sy, progress),
  };
}

const hash = (k: number) => { const x = Math.sin(k * 127.1 + 311.7) * 43758.5453; return x - Math.floor(x); };
const wave = (t: number, period: number, phase = 0) => Math.sin((2 * Math.PI * t) / period + phase);

export function movement(expression: string | undefined, t: number, sinceWord: number | null, sinceChange: number): Pose {
  const p: Pose = {...STILL};
  const r = wave(t, 3.4);
  p.sy += 0.008 * r; p.sx -= 0.003 * r;
  if (sinceWord !== null && sinceWord >= 0) {
    const b = Math.exp(-sinceWord * 10);
    p.ty -= 0.002 * b; p.sy += 0.007 * b; p.sx -= 0.004 * b;
  }
  if (sinceChange >= 0) {
    const a = -0.05 * (1 - sinceChange * 8) * Math.exp(-sinceChange * 8);
    p.sy += a; p.sx -= a * 0.6;
    p.ty += 0.02 * Math.exp(-sinceChange * 8);
  }
  switch (expression) {
    case 'furioso':
      p.tx += 0.0018 * wave(t, 1 / 13, 1.3) + 0.001 * wave(t, 1 / 21);
      p.rot += 0.3 * wave(t, 1 / 9);
      break;
    case 'fumante': {
      const g = 0.006 * Math.max(0, wave(t, 0.7));
      p.sx += g; p.sy += g;
      break;
    }
    case 'brilla':
      p.rot += 2.2 * wave(t, 3);
      p.tx += 0.012 * wave(t, 3, 0.5);
      break;
    case 'assonnata':
      p.rot += 1.2 * wave(t, 5);
      p.ty += 0.004 * (1 + wave(t, 5));
      break;
    case 'agitata': {
      const k = Math.floor(t / 0.8), elapsed = t - k * 0.8, direction = hash(k) < 0.5 ? -1 : 1;
      const e = Math.min(1, elapsed * 25) * Math.exp(-elapsed * 7);
      p.tx += direction * 0.005 * e; p.rot += direction * 0.7 * e;
      break;
    }
    case 'sospettosa':
      p.rot += -1.4 * (0.5 + 0.5 * wave(t, 4.5));
      break;
    case 'illuminata': {
      const elapsed = t % 2, e = Math.exp(-elapsed * 9);
      p.ty -= 0.005 * e * Math.abs(Math.cos(elapsed * 6)); p.sy += 0.006 * e;
      break;
    }
    default: break;
  }
  return p;
}

export const poseTransform = (p: Pose, h: number, base = '') =>
  `${base} translate(${(p.tx * h).toFixed(2)}px, ${(p.ty * h).toFixed(2)}px) rotate(${p.rot.toFixed(3)}deg) scale(${p.sx.toFixed(4)}, ${p.sy.toFixed(4)})`.trim();

const smoothstep = (a: number, b: number, x: number) => { const t = Math.min(1, Math.max(0, (x - a) / (b - a))); return t * t * (3 - 2 * t); };

export const HEAD_LIMIT = 3;
export const HEAD_AMPLITUDE = {speaking: 1.4, resting: 0.7, drift: 1.0, nod: 1.6};
export function headDegrees(t: number, speaking: boolean, sinceWord: number | null): number {
  const a = HEAD_AMPLITUDE;
  const nod = sinceWord !== null && sinceWord >= 0 ? a.nod * Math.exp(-sinceWord * 10) : 0;
  const g = (speaking ? a.speaking * wave(t, 1.3) : a.resting * wave(t, 3)) + a.drift * wave(t, 4.1, 0.7) + nod;
  return HEAD_LIMIT * Math.tanh(g / HEAD_LIMIT);
}

export function deform(u: number, v: number, t: number, speaking: boolean, sinceWord: number | null, c: Controlli): {u: number; v: number} {
  const wv = 1 - smoothstep(c.testa.sopra, c.testa.sotto, v);
  const wu = 1 - smoothstep(c.testa.raggio * 0.75, c.testa.raggio * 1.25, Math.abs(u - c.testa.u));
  const headWeight = wv * wu;
  const degrees = headDegrees(t, speaking, sinceWord);
  let x = u, y = v * c.aspetto;
  if (headWeight > 0) {
    const a = (degrees * headWeight * Math.PI) / 180, px = c.perno.u, py = c.perno.v * c.aspetto;
    const dx = x - px, dy = y - py;
    x = px + dx * Math.cos(a) - dy * Math.sin(a);
    y = py + dx * Math.sin(a) + dy * Math.cos(a);
  }
  const bodyWeight = smoothstep(c.busto.da - 0.06, c.busto.da + 0.06, v) * (1 - smoothstep(c.busto.a, 1, v));
  const r = wave(t, 3.4);
  x = 0.5 + (x - 0.5) * (1 + 0.014 * r * bodyWeight);
  y -= 0.008 * r * bodyWeight * c.aspetto;
  return {u: x, v: y / c.aspetto};
}

export const SYLLABLES_PER_SECOND = 1.75;
export function mouthOpen(t: number, writing: boolean, last: string | undefined): boolean {
  if (!writing || (last !== undefined && /[.,;:!?…»—]/.test(last))) return false;
  return Math.floor(t * SYLLABLES_PER_SECOND * 2) % 2 === 0;
}

export const speakerMouth = (time: number, speaker: boolean, writing: boolean, last?: string) =>
  mouthOpen(time, speaker && writing, last);
