// CA-0g G2: which images a career node draws, computed from the package and the scene cast, never by hand (proposal §5).
// Pure, without Vite or the browser: the asset generator (tools/career-assets.mjs), the scene loader (textures.ts) and the tests
// use the same function, so the derivatives that are generated are exactly the ones the scene asks for.
// The fallbacks are the prototype's (prototipi/carriere/src/ui/dati.ts): an expression without a portrait has already been replaced by
// the converter with the cast fallback; the expression of whoever listens during a cut is the cast «stacco» if its portrait exists,
// otherwise the one written in the story; a background variant without an image shows the base image; a sprite pose without an image
// shows the first pose. `has` says whether an image exists (the sources for the generator, the derivatives for the scene).
import type {Battuta, Carriera, Cast, Passo, ZonaBocca} from '../../../tools/carriere/src/formato.ts';
import {mouthZone} from './mouth.ts';

export type TextureKind = 'portrait' | 'background' | 'sprite' | 'mouth';
/**
 * How many portrait canvases a screen can hold at once, each at most as large as the portrait image: two on stage, one more while an
 * expression fades into another (scene.tsx draws the new one on a second canvas and empties the old one afterwards) and one leaving.
 * The per-screen texture bound of Size (DC11 (4)) counts them.
 */
export const MAX_PORTRAIT_CANVASES = 4;
export type Has = (path: string) => boolean;
/** A resolved image: its path relative to the cast asset root and, when a fallback was used, what was asked for. */
export type Resolved = {path: string; fallback?: string};

type Character = Cast['personaggi'][string];
const portraitOf = (character: Character | undefined, expression?: string): string | null =>
  !character?.ritratto || character.ombra ? null
    : character.ritratto.replace('{espressione}', expression ?? character.espressioni?.[0] ?? '');

/** The portrait of a character with an expression; null for shadow figures and for whoever has no portrait. */
export function portrait(cast: Cast, who: string, expression?: string): string | null {
  return portraitOf(cast.personaggi[who], expression);
}

export type MouthPlan = {path: string; source: string; portrait: string; zone: ZonaBocca};

/** The source alternate and its derived colour crop, in the same cast coordinate space as the portrait. */
export function mouthFor(cast: Cast, who: string, expression?: string): MouthPlan | null {
  const character = cast.personaggi[who];
  const base = portraitOf(character, expression);
  if (!base || !character?.bocca) return null;
  return {path: `bocche/${base.split('/').pop()}`, source: base.replace(/\.webp$/, '-bocca.webp'),
    portrait: base, zone: mouthZone(character.bocca, expression)};
}

/** The expression of whoever listens during a cut: the cast «stacco» (the exasperated one) if its portrait exists, else the written one. */
export function cutExpression(cast: Cast, who: string, written: string, has: Has): {expression: string; fallback?: string} {
  const wanted = cast.personaggi[who]?.stacco;
  if (!wanted) return {expression: written};
  const path = portrait(cast, who, wanted);
  return path && has(path) ? {expression: wanted} : {expression: written, fallback: `${who} ${wanted}`};
}

export function background(cast: Cast, id: string, variant: string | undefined, has: Has): Resolved {
  const entry = cast.sfondi[id];
  if (!entry) throw new Error(`Sfondo sconosciuto: ${id}`);
  const wanted = variant ? entry.varianti?.[variant] : undefined;
  if (variant && !(wanted && has(wanted))) return {path: entry.file, fallback: `${id} ${variant}`};
  return {path: wanted ?? entry.file};
}

export function sprite(cast: Cast, id: string, pose: string | undefined): Resolved {
  const entry = cast.sprite[id];
  if (!entry) throw new Error(`Sprite sconosciuto: ${id}`);
  const first = Object.values(entry.pose)[0];
  if (!pose) return {path: first};
  const wanted = entry.pose[pose];
  return wanted ? {path: wanted} : {path: first, fallback: `${id} ${pose}`};
}

/** The shadow figure that shows on the scene while it speaks (cast «inScena» with its sprite, the prototype's «padrone»). */
export function speakingShadow(cast: Cast, who: string): string | null {
  const character = cast.personaggi[who];
  return character?.ombra && character.inScena && character.sprite && cast.sprite[character.sprite] ? character.sprite : null;
}

function lines(step: Passo): Battuta[] {
  if (step.tipo === 'battuta') return [step];
  if (step.tipo === 'partita') return step.ritento ?? [];
  if (step.tipo === 'catena') return step.giocatori.flatMap(player => player.prima ? [player.prima] : []);
  return [];
}

export type NodeTexture = {path: string; kind: TextureKind; mouth?: MouthPlan};

/**
 * Every image a node can draw, whatever the conditions: all the portraits of its lines (cuts and retry lines included), every background
 * and variant it sets or flickers to, every sprite pose that enters, and the sprites of the shadow figures that speak. A superset of
 * what one run shows, so the per-screen texture count is an upper bound.
 */
export function nodeTextures(career: Carriera, cast: Cast, nodeId: string, has: Has): NodeTexture[] {
  const node = career.nodi.find(item => item.id === nodeId);
  if (!node) throw new Error(`Nodo sconosciuto: ${nodeId}`);
  const out = new Map<string, NodeTexture>();
  const add = (path: string | null, kind: TextureKind) => { if (path) out.set(path, {path, kind}); };
  let current: string | undefined;
  for (const step of node.passi) {
    for (const line of lines(step)) {
      if (!line.fuoriCampo) {
        add(portrait(cast, line.chi, line.espressione), 'portrait');
        const mouth = mouthFor(cast, line.chi, line.espressione);
        if (mouth && has(mouth.path)) out.set(mouth.path, {path: mouth.path, kind: 'mouth', mouth});
      }
      const shadow = speakingShadow(cast, line.chi);
      if (shadow) add(sprite(cast, shadow, undefined).path, 'sprite');
      for (const cut of line.stacchi ?? []) add(portrait(cast, cut.chi, cutExpression(cast, cut.chi, cut.espressione, has).expression), 'portrait');
    }
    if (step.tipo === 'sfondo') { current = step.sfondo; add(background(cast, step.sfondo, step.variante, has).path, 'background'); }
    if (step.tipo === 'effetto' && step.effetto === 'sfarfallio' && current) add(background(cast, current, step.variante, has).path, 'background');
    if (step.tipo === 'sprite' && step.azione !== 'esce') add(sprite(cast, step.sprite, step.posa).path, 'sprite');
  }
  return [...out.values()].sort((a, b) => a.path.localeCompare(b.path));
}

/**
 * Full-size WebGL resources that can coexist in a node. At most two active portraits, never an outgoing one.
 * A single portrait can hold the old and new texture during its expression fade. If the only line with cuts is the
 * first rendered portrait line and each listener keeps its expression, two portraits cannot coexist with a fade.
 */
export function nodeMeshShape(career: Carriera, cast: Cast, nodeId: string, has: Has) {
  const node = career.nodi.find(item => item.id === nodeId);
  if (!node) throw new Error(`Nodo sconosciuto: ${nodeId}`);
  const onStage = node.passi.flatMap(lines).map(line => ({
    speaker: line.fuoriCampo ? null : portrait(cast, line.chi, line.espressione),
    listeners: (line.stacchi ?? []).filter(cut => cut.chi !== line.chi)
      .map(cut => ({who: cut.chi, path: portrait(cast, cut.chi, cutExpression(cast, cut.chi, cut.espressione, has).expression)}))
      .filter(cut => cut.path),
  })).filter(line => line.speaker || line.listeners.length);
  if (!onStage.length) return {contexts: 0, textures: 0};
  if (onStage.every(line => !line.speaker || !line.listeners.length)) return {contexts: 1, textures: 2};
  const onlyFirstHasCuts = onStage.slice(1).every(line => line.listeners.length === 0);
  const first = onStage[0].listeners;
  const fixedListeners = first.every(cut => first.every(other => cut.who !== other.who || cut.path === other.path));
  return {contexts: 2, textures: onlyFirstHasCuts && fixedListeners ? 2 : 4};
}

/** The images of a scene already set (background, variant and sprites): a node that does not set its own keeps the previous one. */
export function sceneTextures(cast: Cast, scene: {sfondo?: string; variante?: string; sprite: Record<string, string>}, has: Has): NodeTexture[] {
  const out: NodeTexture[] = [];
  if (scene.sfondo) out.push({path: background(cast, scene.sfondo, scene.variante, has).path, kind: 'background'});
  for (const [id, pose] of Object.entries(scene.sprite)) out.push({path: sprite(cast, id, pose || undefined).path, kind: 'sprite'});
  return out;
}

/** True when something is shown in the node before it sets a background: then it draws the scene it inherits. */
export function inheritsScene(career: Carriera, nodeId: string): boolean {
  const node = career.nodi.find(item => item.id === nodeId);
  if (!node) throw new Error(`Nodo sconosciuto: ${nodeId}`);
  for (const step of node.passi) {
    if (step.tipo === 'sfondo') return false;
    if (!['regia', 'segno', 'sblocco', 'achievement', 'tappa', 'suono'].includes(step.tipo)) return true;
  }
  return false;
}

/** The images of a whole career, node by node. */
export function careerTextures(career: Carriera, cast: Cast, has: Has): Record<string, NodeTexture[]> {
  return Object.fromEntries(career.nodi.map(node => [node.id, nodeTextures(career, cast, node.id, has)]));
}
