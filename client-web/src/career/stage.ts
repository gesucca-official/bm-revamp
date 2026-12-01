// CA-0g G2: the geometry of the dialogue scene, pure, from the measures of docs/design/carriere/specifica-asset.md («Come appare la scena»)
// as the prototype closed them (Phases C, E, F, J, K). The scene applies these numbers as inline styles and tests/career-scene.test.ts
// checks them on every viewport, both orientations and 750x292 included (level 1 of ST-1).
// - Dialogue window at the bottom, always two lines high plus a margin; landscape body min(32, max(20, 4% of the height)) px, portrait body
//   min(22, max(18, 5.4% of the width)) px; in portrait the scene buttons are the last row of the window, 46 px high.
// - Portrait 85% of the screen height in landscape, left of centre; 75% in portrait, centred; the cast may lift it per character in portrait
//   (Spazienzio 8% of the screen); its lower part stays behind the window.
// - Background as «cover» on 1536x1024; sprites are placed on the background coordinates, not the screen's.
import {offset, type Place} from './motion.ts';

export const BACKGROUND = {width: 1536, height: 1024};
/** Width over height of the portraits (1024x1536 sources, 683x1024 derivatives). */
export const PORTRAIT_ASPECT = 2 / 3;
export const LINE_HEIGHT = 1.3;
export const BUTTON_HEIGHT = 46;
const LANDSCAPE = {padTop: 18, padBottom: 12, padX: 0.08, nameLeft: 0.07, namePx: 22, figure: 0.85, centre: 0.38};
const PORTRAIT = {padTop: 20, padRight: 28, padLeft: 16, buttonsGap: 8, nameLeft: 16, namePx: 19, figure: 0.75, centre: 0.5};
const BORDER = 2;

export type Insets = {left: number; right: number; bottom: number; top: number};
export type Box = {left: number; top: number; width: number; height: number};
export type StageLayout = {
  width: number; height: number; portrait: boolean;
  textPx: number; lineHeight: number;
  /** The window, its text area (exactly two lines) and the name tag above it. */
  dialog: Box; text: Box; name: {left: number; top: number; px: number};
  /** The row of scene buttons: inside the window in portrait, at the top right in landscape. */
  buttons: Box;
  figureHeight: number; figureWidth: number;
  /** The x of the centre of someone alone on stage. */
  centre: number;
  background: Box;
};

const NO_INSETS: Insets = {left: 0, right: 0, bottom: 0, top: 0};

export function stageLayout(width: number, height: number, insets: Insets = NO_INSETS): StageLayout {
  const portrait = height > width;
  const textPx = Math.round(portrait ? Math.min(22, Math.max(18, width * 0.054)) : Math.min(32, Math.max(20, height * 0.04)));
  const lines = 2 * LINE_HEIGHT * textPx;
  const scale = Math.max(width / BACKGROUND.width, height / BACKGROUND.height);
  const bw = BACKGROUND.width * scale, bh = BACKGROUND.height * scale;
  const background = {left: (width - bw) / 2, top: (height - bh) / 2, width: bw, height: bh};
  const figureHeight = height * (portrait ? PORTRAIT.figure : LANDSCAPE.figure);
  const common = {width, height, portrait, textPx, lineHeight: LINE_HEIGHT, figureHeight, figureWidth: figureHeight * PORTRAIT_ASPECT, background};
  if (portrait) {
    const padBottom = BUTTON_HEIGHT + 2 * PORTRAIT.buttonsGap + insets.bottom;
    const dialogHeight = BORDER + PORTRAIT.padTop + lines + padBottom;
    const dialog = {left: 0, top: height - dialogHeight, width, height: dialogHeight};
    const textLeft = PORTRAIT.padLeft + insets.left;
    return {...common, dialog, centre: width * PORTRAIT.centre,
      text: {left: textLeft, top: dialog.top + BORDER + PORTRAIT.padTop, width: width - textLeft - PORTRAIT.padRight - insets.right, height: lines},
      name: {left: PORTRAIT.nameLeft + insets.left, top: dialog.top - 22, px: PORTRAIT.namePx},
      buttons: {left: 8 + insets.left, top: height - insets.bottom - PORTRAIT.buttonsGap - BUTTON_HEIGHT, width: width - 16 - insets.left - insets.right,
        height: BUTTON_HEIGHT}};
  }
  const dialogHeight = BORDER + LANDSCAPE.padTop + lines + LANDSCAPE.padBottom + insets.bottom;
  const dialog = {left: 0, top: height - dialogHeight, width, height: dialogHeight};
  const textLeft = width * LANDSCAPE.padX + insets.left;
  return {...common, dialog, centre: width * LANDSCAPE.centre,
    text: {left: textLeft, top: dialog.top + BORDER + LANDSCAPE.padTop, width: Math.min(width - 2 * width * LANDSCAPE.padX - insets.left - insets.right, 70 * textPx),
      height: lines},
    name: {left: width * LANDSCAPE.nameLeft + insets.left, top: dialog.top - 22, px: LANDSCAPE.namePx},
    buttons: {left: width - insets.right - 8 - 220, top: 8 + insets.top, width: 220, height: 44}};
}

export type Figure = {place: Place; scale: number; lift: number};
/**
 * Where a portrait stands: its box before the scale, the scale about the bottom centre, and the box as drawn. `lift` is in pixels (the cast
 * «verticale.alza» times the screen height, portrait orientation only).
 */
export function figureBox(layout: StageLayout, figure: Figure): {box: Box; drawn: Box} {
  const {figureWidth: w, figureHeight: h} = layout;
  const centre = layout.centre + offset(figure.place, layout.portrait) * w;
  const box = {left: centre - w / 2, top: layout.height - figure.lift - h, width: w, height: h};
  const drawn = {left: centre - (w * figure.scale) / 2, top: layout.height - figure.lift - h * figure.scale, width: w * figure.scale, height: h * figure.scale};
  return {box, drawn};
}

/** The lift of a character in portrait orientation, in pixels (cast «verticale.alza», a fraction of the screen height). */
export const liftOf = (layout: StageLayout, share: number | undefined) => layout.portrait ? (share ?? 0) * layout.height : 0;

type SpriteEntry = {x: number; piedi: number; altezza: number; verticale?: {piedi: number; altezza: number}};
/** A sprite on the background (its x is the centre, its feet on `piedi`), or on the screen in portrait when the cast says so. */
export function spriteBox(layout: StageLayout, entry: SpriteEntry): Box {
  const {background: bg} = layout;
  if (layout.portrait && entry.verticale) {
    const height = entry.verticale.altezza * layout.height;
    return {left: bg.left + entry.x * bg.width - height / 2, top: entry.verticale.piedi * layout.height - height, width: height, height};
  }
  const height = entry.altezza * bg.height;
  return {left: bg.left + entry.x * bg.width - height / 2, top: bg.top + entry.piedi * bg.height - height, width: height, height};
}

/** The device pixels a canvas needs for a box: the device pixel ratio capped at 2, never more than the image itself. */
export function canvasSize(box: {width: number; height: number}, ratio: number, image: {width: number; height: number}) {
  const scale = Math.min(Math.min(Math.max(ratio, 1), 2) * box.height / image.height, 1);
  return {width: Math.max(1, Math.round(image.width * scale)), height: Math.max(1, Math.round(image.height * scale))};
}
