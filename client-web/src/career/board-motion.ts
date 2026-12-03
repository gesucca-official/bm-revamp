// CA-0g G6: the living board, ported from the prototype (prototipi/carriere/src/movimentiBacheca.ts, Phases G–K and the highlighter of
// 14 November 2026). Pure functions of time and data, with the prototype's timings and seeds; the board calls them at every frame and the
// tests call them directly. Little, and never while a card or the legend is open: «non troppo, se no disturba».
import {hangingString, seededRandom, stringSag, type BoardPoint, type Point, type StringLink} from './board-model.ts';

/** Seconds of the board clock, which stops while a card or the legend is read and while the loose letter is held. */
export const TIMES = {
  note: 0.5,           // when the note of a node that has just become reachable starts to come off
  noteDetach: 1.5,     // how long it takes: it bends, falls, vanishes
  travel: 1.0,         // when the «sei qui» pin leaves (after the note, if there is one)
  travelDuration: 1.1,
  loosen: 4,           // how long the board stays still before a letter starts to tremble
  tremble: 2.4,
  fall: 0.9,
  back: 0.3,           // a letter released near its place goes back into it
};

const smooth = (t: number) => t * t * (3 - 2 * t);

// ---------------------------------------------------------------------------------------------------------------------------------
// Strings

/** How far the lowest point of a hanging string moves sideways, in pixels: nothing if tight or coiled, more the more it hangs. */
export function stringAmplitude(kind: StringLink['kind'], length: number): number {
  if (kind !== 'lenta') return 0;
  return Math.min(9, 1.5 + stringSag(length, kind) * 0.12);
}

export type Rhythm = {period: number; phase: number};
/** Each string swings with its own period and phase, from its seed. */
export function rhythm(seed: string): Rhythm {
  const r = seededRandom(seed);
  return {period: 3.2 + r() * 1.8, phase: r() * Math.PI * 2};
}
/** The slow swing of a string, between -1 and 1. */
export const swing = (t: number, {period, phase}: Rhythm) =>
  0.85 * Math.sin((2 * Math.PI * t) / period + phase) + 0.15 * Math.sin((2 * Math.PI * t) / (period * 0.43) + phase * 1.7);

/** After a knock (a touch on the felt, the pin that lands) the strings move three times as much, fading in a couple of seconds. */
export function agitation(sinceKnock: number | null): number {
  if (sinceKnock === null || sinceKnock < 0) return 1;
  return 1 + 2 * Math.exp(-sinceKnock * 1.6);
}

/** A string moved sideways by `dx` at its middle (lift: 0 at the pins, 1 halfway); it rises a little. */
export function movedString(points: Point[], lift: number[], dx: number): Point[] {
  return points.map((q, i) => ({x: q.x + dx * lift[i], y: q.y - Math.abs(dx) * 0.15 * lift[i] * lift[i]}));
}
/** The tail of a coiled string swings around its pin, in degrees. */
export const tailAngle = (t: number, tail: Rhythm, shake = 1) => 4 * shake * swing(t, tail);
/** A slow swing does not need sixty frames a second: the strings are redrawn every 1/30 s. */
export const STRING_STEP = 1 / 30;

/** At most this many strings swing, the shortest ones; on a large board also those longer than `long` px stay still. */
export const SWINGING = 16;
export function onlyShortest<F extends {length: number; amplitude: number}>(strings: F[], count = SWINGING, long = Infinity): F[] {
  const moving = strings.filter(f => f.amplitude > 0).sort((x, y) => x.length - y.length);
  if (moving.length <= count) return strings;
  moving.forEach((f, i) => { if (i >= count || f.length > long) f.amplitude = 0; });
  return strings;
}

// ---------------------------------------------------------------------------------------------------------------------------------
// The «sei qui» pin that travels

/** Where the pin is at moment t (0–1) of its trip: it lifts, passes over the felt on an arc and lands with a small knock. */
export function travel(t: number, from: Point, to: Point): {x: number; y: number; lift: number; scale: number} {
  const u = Math.min(1, Math.max(0, t));
  const s = smooth(u), l = Math.hypot(to.x - from.x, to.y - from.y);
  const arc = Math.sin(Math.PI * s) * Math.min(60, l * 0.18);
  const lift = Math.sin(Math.PI * Math.min(1, u * 1.15));
  const knock = u > 0.85 ? Math.sin(((u - 0.85) / 0.15) * Math.PI) * 0.12 : 0;
  return {x: from.x + (to.x - from.x) * s, y: from.y + (to.y - from.y) * s - arc, lift: u >= 1 ? 0 : lift, scale: 1 + 0.18 * lift - knock};
}

// ---------------------------------------------------------------------------------------------------------------------------------
// The note that comes off

/** The note of a node just discovered, t seconds after it starts coming off: it bends round its pin, falls to the frame and vanishes. */
export function noteDetach(t: number, drop: number): {dy: number; rotation: number; opacity: number} {
  if (t <= 0) return {dy: 0, rotation: 0, opacity: 1};
  const bend = Math.min(t / 0.35, 1);
  const rotation = 14 * smooth(bend) + (t > 0.35 ? (t - 0.35) * 40 : 0);
  const dy = t > 0.35 ? Math.min(drop, 0.5 * 2600 * (t - 0.35) ** 2) : 0;
  const opacity = t < TIMES.noteDetach - 0.35 ? 1 : Math.max(0, (TIMES.noteDetach - t) / 0.35);
  return {dy, rotation, opacity};
}

/** The nodes discovered since the board was last seen: they had a note and now they do not. */
export const discovered = (previousNotes: string[], points: BoardPoint[]) =>
  points.filter(n => !n.note && previousNotes.includes(n.id)).map(n => n.id);

// ---------------------------------------------------------------------------------------------------------------------------------
// The loose letter

/** Which letter: the node and the position among its letters that are not spaces (it does not depend on how the title wraps). */
export type LooseLetter = {id: string; k: number};

/** Whether a letter loosens this time: at most one at a time, one time in two, decided by the data. */
export function loosens(seed: string, alreadyDown: boolean): boolean {
  return !alreadyDown && seededRandom(seed)() < 0.5;
}

/** Which letter loosens: among the titles of the visible nodes that are not closed. null when there is none. */
export function looseLetter(points: BoardPoint[], seed: string): LooseLetter | null {
  const candidates = points.filter(n => n.kind === 'nodo' && !n.note && n.state !== 'escluso')
    .flatMap(n => n.title.flat().filter(l => l.c.trim() && !l.missing).map((_, k) => ({id: n.id, k})));
  if (!candidates.length) return null;
  return candidates[Math.floor(seededRandom(seed)() * candidates.length)];
}

/** Where letter k is among the rows of a title: row and index in the row, counting spaces as the drawing does. */
export function findLetter(title: {c: string}[][], k: number): {row: number; index: number} | null {
  let n = 0;
  for (let row = 0; row < title.length; row++) {
    for (let index = 0; index < title[row].length; index++) {
      if (!title[row][index].c.trim()) continue;
      if (n++ === k) return {row, index};
    }
  }
  return null;
}

/** The trembling before the fall, in degrees: it grows as the letter loosens, faster and faster. */
export function tremble(t: number): number {
  if (t <= 0 || t >= TIMES.tremble) return 0;
  const grows = t / TIMES.tremble;
  return (2 + 7 * grows) * Math.sin(t * (14 + 10 * grows));
}

/** The fall, t seconds after the letter comes off: down by gravity with a small bounce, spinning. */
export function letterFall(t: number, from: Point, to: Point, spin: number): {x: number; y: number; rotation: number} {
  const u = Math.min(1, Math.max(0, t / TIMES.fall));
  const down = u < 0.75 ? (u / 0.75) ** 2 : 1 - Math.sin(((u - 0.75) / 0.25) * Math.PI) * 0.06;
  return {x: from.x + (to.x - from.x) * smooth(u), y: from.y + (to.y - from.y) * down, rotation: spin * smooth(u)};
}

/** A dragged letter is back in place if it is released within one letter body of its place. */
export const inPlace = (q: Point, home: Point, radius: number) => Math.hypot(q.x - home.x, q.y - home.y) <= radius;

/** The board achievement: the first letter put back in its place. */
export const LETTER_REWARD = {count: 1, id: 'al-suo-posto'};
export const earnsReward = (putBack: number) => putBack === LETTER_REWARD.count;

// ---------------------------------------------------------------------------------------------------------------------------------
// Phase H: a note corner that lifts now and then, a fly.

/** When a note corner lifts: the k-th time, in seconds of still board, decided by the data (9 to 16 s apart). */
export function nextCorner(seed: string, k: number): number {
  let t = 0;
  for (let i = 0; i <= k; i++) t += 9 + seededRandom(`${seed}:angolo:${i}`)() * 7;
  return t;
}
export const CORNER_DURATION = 1.8;
/** How far the corner is lifted (0–1), t seconds after it starts: it rises like in a draught, waits a moment, falls back with a bounce. */
export function cornerLift(t: number): number {
  if (t <= 0 || t >= CORNER_DURATION) return 0;
  const u = t / CORNER_DURATION;
  if (u < 0.45) return smooth(u / 0.45);
  if (u < 0.6) return 1;
  const v = (u - 0.6) / 0.4;
  return Math.min(1, Math.max(0, (1 - smooth(v)) + Math.sin(v * Math.PI * 2) * 0.08 * (1 - v)));
}

/** The plan of a fly, in fractions of the felt (0–1) and seconds. */
export type FlyPlan = {arrival: Point; stops: Point[]; away: Point; start: number};
export const FLIGHT = 0.9, FLY_STEP = 0.55, FLY_REST = 0.9;
/** A fly one time in two that the board opens, decided by the data; it comes after a few seconds of still board. */
export function flyPlan(seed: string): FlyPlan | null {
  const r = seededRandom(`${seed}:mosca`);
  if (r() >= 0.5) return null;
  const edge = (): Point => {
    const side = Math.floor(r() * 4), q = r();
    return side === 0 ? {x: q, y: -0.1} : side === 1 ? {x: 1.1, y: q} : side === 2 ? {x: q, y: 1.1} : {x: -0.1, y: q};
  };
  const arrival = edge();
  let q = {x: 0.2 + r() * 0.6, y: 0.25 + r() * 0.5};
  const stops = [q];
  for (let i = 0; i < 5; i++) {
    q = {x: Math.min(0.92, Math.max(0.08, q.x + (r() - 0.5) * 0.12)), y: Math.min(0.9, Math.max(0.15, q.y + (r() - 0.5) * 0.1))};
    stops.push(q);
  }
  const away = edge(), start = 6 + r() * 6;
  return {arrival, stops, away, start};
}
export const flyDuration = (p: FlyPlan) => FLIGHT + (p.stops.length - 1) * (FLY_STEP + FLY_REST) + FLY_REST + FLIGHT;

export type FlyPhase = 'before' | 'flying' | 'walking' | 'resting' | 'leaving' | 'gone';
/** Where the fly is t seconds after its start: it flies in, walks in short stretches (resting to clean its legs), flies away. */
export function flyAt(p: FlyPlan, t: number): {x: number; y: number; angle: number; wings: number; phase: FlyPhase} {
  const heading = (a: Point, b: Point) => (Math.atan2(b.y - a.y, b.x - a.x) * 180) / Math.PI + 90;
  const between = (a: Point, b: Point, u: number) => ({x: a.x + (b.x - a.x) * u, y: a.y + (b.y - a.y) * u});
  if (t < 0) return {...p.arrival, angle: heading(p.arrival, p.stops[0]), wings: 1, phase: 'before'};
  if (t < FLIGHT) {
    const u = smooth(t / FLIGHT), q = between(p.arrival, p.stops[0], u);
    return {x: q.x + Math.sin(t * 19) * 0.006 * (1 - u), y: q.y + Math.cos(t * 23) * 0.006 * (1 - u), angle: heading(p.arrival, p.stops[0]),
      wings: 1, phase: 'flying'};
  }
  let s = t - FLIGHT;
  for (let i = 0; i < p.stops.length - 1; i++) {
    const a = p.stops[i], b = p.stops[i + 1];
    if (s < FLY_REST) return {...a, angle: heading(a, b) + Math.sin(s * 9) * 6, wings: 0, phase: 'resting'};
    s -= FLY_REST;
    if (s < FLY_STEP) return {...between(a, b, s / FLY_STEP), angle: heading(a, b), wings: 0, phase: 'walking'};
    s -= FLY_STEP;
  }
  const last = p.stops[p.stops.length - 1];
  if (s < FLY_REST) return {...last, angle: heading(last, p.away), wings: 0, phase: 'resting'};
  s -= FLY_REST;
  if (s < FLIGHT) return {...between(last, p.away, (s / FLIGHT) ** 2), angle: heading(last, p.away), wings: 1, phase: 'leaving'};
  return {...p.away, angle: 0, wings: 0, phase: 'gone'};
}

/** Touched, the fly flies away (more often) or is squashed: decided by the data, once per fly. */
export const flyTouched = (seed: string): 'away' | 'squash' => seededRandom(`${seed}:toccata`)() < 0.65 ? 'away' : 'squash';

// ---------------------------------------------------------------------------------------------------------------------------------
// Phases I and J: the torn notes of the nodes that close.

/** The nodes closed since the board was last seen, in the same run (a new run tears nothing). */
export const closedNow = (before: {run: number; closed: string[]} | null, run: number, closed: string[]) =>
  before && before.run === run ? closed.filter(id => !before.closed.includes(id)) : [];

/** When the missing pieces of a node just closed start to fall, and the gap between one piece and the next. */
export const TEAR_TIMES = {start: 0.6, gap: 0.18};

// ---------------------------------------------------------------------------------------------------------------------------------
// Phase K: the string that would stay in mid-air. The old pin of the arrival node comes off before the «sei qui» leaves; the free ends
// of its strings fall, dangle from the other end and go back up when the red pin lands.

export const STRING_TIMES = {early: 0.45, slip: 0.25, retake: 0.4};
export const stringTimes = (travelStart: number) =>
  ({remove: Math.max(0, travelStart - STRING_TIMES.early), retake: travelStart + TIMES.travelDuration});

/** The strings that fall when the pin of `last` comes off (`from` is the node the pin leaves): all those tied there except the new one. */
export function stringsToRetake<F extends {from: string; to: string; kind: StringLink['kind']}>(links: F[], last: string, from: string):
  {link: F; fixed: 'from' | 'to' | null}[] {
  return links.filter(f => (f.from === last || f.to === last) && !(f.from === from && f.to === last))
    .filter(f => f.kind !== 'arrotolata' || f.from === last)
    .map(f => ({link: f, fixed: f.kind === 'arrotolata' ? null : f.from === last ? 'to' : 'from'}));
}

const pathLength = (q: Point[]) => q.reduce((s, p, i) => (i ? s + Math.hypot(p.x - q[i - 1].x, p.y - q[i - 1].y) : 0), 0);

/**
 * A string with a free end, t seconds after its pin came off (`retake`: when the «sei qui» landed). Before (t ≤ 0) and after the retake it
 * is the hanging string between `fixed` and `free`; in between the free end falls and swings from the fixed end as a damped pendulum, the
 * string straightens (as long as it was), then the end goes back to `free`. Points from the fixed end to the free end.
 */
export function danglingString(fixed: Point, free: Point, kind: 'tesa' | 'lenta', t: number, retake: number, n = 18):
  {points: Point[]; lift: number[]} {
  const hang = (a: Point) => hangingString(fixed, a, kind, n);
  if (t <= 0) return hang(free);
  const l = pathLength(hang(free).points);
  const d0 = Math.hypot(free.x - fixed.x, free.y - fixed.y) || 1;
  const pendulum = (s: number): {end: Point; shape: number} => {
    const th0 = Math.atan2(free.x - fixed.x, free.y - fixed.y);
    const w = (2 * Math.PI * s) / 1.3, push = (th0 >= 0 ? 1 : -1) * 0.45;
    const th = th0 * Math.exp(-s / 0.7) * Math.cos(w) + push * Math.exp(-s / 0.9) * Math.sin(w);
    const r = d0 + (l - d0) * (1 - Math.exp(-s / 0.12));
    return {end: {x: fixed.x + r * Math.sin(th), y: fixed.y + r * Math.cos(th)}, shape: Math.exp(-s / 0.15)};
  };
  const u = t <= retake ? 0 : Math.min(1, (t - retake) / STRING_TIMES.retake);
  const down = pendulum(Math.min(t, retake));
  const e = smooth(u);
  const end = {x: down.end.x + (free.x - down.end.x) * e, y: down.end.y + (free.y - down.end.y) * e};
  const shape = u >= 1 ? 1 : down.shape + (1 - down.shape) * e;
  const c = hang(end);
  const points = c.points.map((p, i) => {
    const k = i / n, straight = {x: fixed.x + (end.x - fixed.x) * k, y: fixed.y + (end.y - fixed.y) * k};
    return {x: straight.x + (p.x - straight.x) * shape, y: straight.y + (p.y - straight.y) * shape};
  });
  return {points, lift: c.lift.map(x => x * shape)};
}

// ---------------------------------------------------------------------------------------------------------------------------------
// The highlighter circle is traced in 0.4 s when the pin arrives, or 0.3 s after the board opens when it does not travel.

export const HIGHLIGHT_TIMES = {trace: 0.4, withoutTravel: 0.3};
export const highlightStart = (arrival: number | null) => arrival ?? HIGHLIGHT_TIMES.withoutTravel;

// ---------------------------------------------------------------------------------------------------------------------------------
// What changed since the board was last seen, decided once when it opens.

export type BoardMemory = {here: string | null; notes: string[]; fallen: LooseLetter | null; putBack: number; closed: string[]; run: number};
export type Opening = {closed: string[]; discovered: string[]; from: string | null; fallen: LooseLetter | null; putBack: number;
  loose: LooseLetter | null};

/**
 * The opening of the board. With reduced motion nothing is animated (no travel, no note, no tear: they are already done), but a letter
 * that loosens is already down, its final state, so the achievement stays reachable from the keyboard.
 */
export function opening(memory: BoardMemory | null, points: BoardPoint[], here: string | null, seed: string, run: number, seen: number,
  reduced: boolean): Opening {
  const exists = (id: string | null | undefined) => !!id && points.some(n => n.id === id);
  const fallen = memory?.fallen && exists(memory.fallen.id) ? memory.fallen : null;
  const putBack = memory?.putBack ?? 0;
  const loose = !fallen && loosens(`${seed}:allenta:${run}:${seen}`, false) ? looseLetter(points, `${seed}:quale:${putBack}`) : null;
  const closed = points.filter(n => n.note && n.state === 'escluso').map(n => n.id);
  return {
    closed: !reduced && memory ? closedNow({run: memory.run, closed: memory.closed}, run, closed) : [],
    discovered: memory && !reduced ? discovered(memory.notes, points) : [],
    from: memory && !reduced && memory.here !== here && exists(memory.here) && exists(here) ? memory.here : null,
    fallen, putBack, loose,
  };
}

/** When the travel starts and when the opening movements are over, in seconds of board clock. */
export function openingTimes(o: Pick<Opening, 'discovered' | 'from'>): {travelStart: number; done: number; highlight: number} {
  const travelStart = TIMES.travel + (o.discovered.length ? TIMES.noteDetach - TIMES.note : 0);
  const done = o.from ? travelStart + TIMES.travelDuration : o.discovered.length ? TIMES.note + TIMES.noteDetach : 0;
  return {travelStart, done, highlight: highlightStart(o.from ? travelStart + TIMES.travelDuration : null)};
}

const MEMORY = 'bm:career-board:';
export function readMemory(key: string, storage: Pick<Storage, 'getItem'> = window.localStorage): BoardMemory | null {
  try {
    const raw = storage.getItem(MEMORY + key);
    const m: unknown = raw ? JSON.parse(raw) : null;
    if (!m || typeof m !== 'object') return null;
    const v = m as Partial<BoardMemory>;
    const strings = (x: unknown): x is string[] => Array.isArray(x) && x.every(y => typeof y === 'string');
    if (!strings(v.notes) || !strings(v.closed) || typeof v.putBack !== 'number' || typeof v.run !== 'number') return null;
    const fallen = v.fallen && typeof v.fallen.id === 'string' && typeof v.fallen.k === 'number' ? {id: v.fallen.id, k: v.fallen.k} : null;
    return {here: typeof v.here === 'string' ? v.here : null, notes: v.notes, fallen, putBack: v.putBack, closed: v.closed, run: v.run};
  } catch {
    return null;
  }
}
export function writeMemory(key: string, m: BoardMemory, storage: Pick<Storage, 'setItem'> = window.localStorage) {
  try { storage.setItem(MEMORY + key, JSON.stringify(m)); } catch { /* the board only forgets what it last saw */ }
}
export function forgetMemory(key: string, storage: Pick<Storage, 'removeItem'> = window.localStorage) {
  try { storage.removeItem(MEMORY + key); } catch { /* nothing to forget */ }
}
