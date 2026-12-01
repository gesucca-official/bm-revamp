// CA-0g G2: entrances, exits and the two places on stage, ported from the prototype (prototipi/carriere/src/animazione.ts, Phases H, J and K;
// the client owns them from here on, proposal §6). Pure functions of time, tested in tests/career-scene.test.ts. Nobody appears all at once:
// they enter and leave from the side in 0.45 s (Piera slower, through the cast time factor); the speaker does not leave when someone reacts,
// slides aside and makes room; whoever reacts is darker, behind, smaller (head at 80% of the speaker's, measured on the cast head) and
// towards the edge. No mirroring: the portraits are asymmetric. With reduced motion everything just changes.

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
