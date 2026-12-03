import {pinSize, PIN_SCALE, type Pin} from './board-model.ts';

export const FRAME_PATH = 'bacheca/cornice.webp';
export const FRAME_SIZE = 256; // The frame uses its outer 9.5% for a 24 px border.
export const PIN_NAMES: Record<Pin['shape'], string> = {
  tonda: 'tonda-rossa', cilindro: 'cilindro', ottone: 'ottone', spillo: 'spillo', chiodino: 'chiodino', ombrello: 'ombrello',
};
export const pinPath = (shape: Pin['shape']) => `bacheca/puntine/${PIN_NAMES[shape]}.webp`;

export const BOARD_RASTERS = [
  {path: FRAME_PATH, size: FRAME_SIZE, kind: 'boardFrame'},
  ...(Object.keys(PIN_NAMES) as Pin['shape'][]).map(shape => {
    const here = shape === 'tonda';
    const side = Math.max(pinSize(18, false, here), pinSize(16, true, here));
    return {path: pinPath(shape), size: Math.ceil(side * PIN_SCALE[shape]), kind: 'boardPin'};
  }),
];
