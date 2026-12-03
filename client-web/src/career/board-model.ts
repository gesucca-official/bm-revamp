// CA-0g G5: the prototype's still letter board, ported from bacheca.ts and the still geometry in movimentiBacheca.ts.
// The career engine owns the map states and arcs. This module owns how those states appear on the board.
import type {Carriera} from '../../../tools/carriere/src/formato.ts';
import {caselle, archi, disposizione, statiMappa, idCasellaFine, type StatoNodo} from '../../../tools/carriere/src/gioco/mappa.ts';
import {finali, type Stato} from '../../../tools/carriere/src/gioco/motore.ts';

const WHITE = ['ivory', 'chalk'] as const;
const YELLOWED = ['eggshell', 'parchment', 'cream', 'wheat'] as const;
const AGED = ['amber', 'ochre', 'sand', 'tan'] as const;
type LetterTone = typeof WHITE[number] | typeof YELLOWED[number] | typeof AGED[number];

export type Letter = {c: string; rotation: number; dy: number; tone: LetterTone; missing?: true};
export type BoardPoint = {
  id: string;
  kind: 'nodo' | 'finale';
  state: StatoNodo;
  column: number;
  row: number;
  label: string;
  name: string | null;
  title: Letter[][];
  note: boolean;
  arrow: boolean;
  here: boolean;
  fallen?: Letter;
  tilt: number;
  pin: Pin;
};

const PIN_TONES = ['blue', 'green', 'yellow', 'white', 'purple', 'orange', 'charcoal'] as const;
export type PinTone = typeof PIN_TONES[number] | 'here';
export type Pin = {shape: 'tonda' | 'cilindro' | 'ottone' | 'spillo' | 'chiodino' | 'ombrello'; tone: PinTone; tilt: number};
export const PIN_SHAPES: Pin['shape'][] = ['tonda', 'cilindro', 'ottone', 'spillo', 'chiodino', 'ombrello', 'tonda', 'ottone'];

export const PLASTIC_PINS = new Set<Pin['shape']>(['tonda', 'cilindro', 'ombrello']);

export function pinFor(id: string, here: boolean): Pin {
  const r = seededRandom(`spillo:${id}`);
  const shape = PIN_SHAPES[Math.floor(r() * PIN_SHAPES.length)];
  const tone = PIN_TONES[Math.floor(r() * PIN_TONES.length)];
  const tilt = (r() * 2 - 1) * (shape === 'chiodino' ? 25 : 12);
  return here ? {shape: 'tonda', tone: 'here', tilt: 0} : {shape, tone, tilt};
}

export type StringLink = {from: string; to: string; kind: 'tesa' | 'lenta' | 'arrotolata'; defeat: boolean};
export type BoardComposition = {heading: Letter[]; subtitle: Letter[]; endingsHeading: Letter[]; points: BoardPoint[]; links: StringLink[]; columns: number; rows: number};

/** Mulberry32 seeded from a hash of the text, so wear is identical every time the board opens. */
export function seededRandom(seed: string): () => number {
  let h = 2166136261;
  for (const ch of seed) h = Math.imul(h ^ ch.codePointAt(0)!, 16777619);
  let a = h >>> 0;
  return () => {
    a = (a + 1831565813) >>> 0;
    let t = a;
    t = Math.imul(t ^ (t >>> 15), t | 1);
    t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

const SUBSTITUTIONS: Record<string, string> = {O: '0', B: '8', I: '1'};

export type LetterStyle = {tones: readonly LetterTone[]; rotation: number; dy: number; substitute: boolean; missing: boolean};
export const LETTER_STYLES: Record<'heading' | 'disponibile' | 'fatto' | 'esplorato' | 'escluso', LetterStyle> = {
  heading: {tones: YELLOWED, rotation: 0.6, dy: 0.02, substitute: false, missing: false},
  disponibile: {tones: WHITE, rotation: 0.4, dy: 0.015, substitute: false, missing: false},
  fatto: {tones: YELLOWED, rotation: 1.4, dy: 0.03, substitute: true, missing: false},
  esplorato: {tones: AGED, rotation: 3, dy: 0.05, substitute: true, missing: false},
  escluso: {tones: AGED, rotation: 8, dy: 0.1, substitute: true, missing: true},
};

export function letters(text: string, style: LetterStyle, seed: string): {letters: Letter[]; fallen?: Letter} {
  const r = seededRandom(seed);
  const out: Letter[] = [...text].map(c => ({
    c, rotation: c === ' ' ? 0 : (r() * 2 - 1) * style.rotation, dy: c === ' ' ? 0 : (r() * 2 - 1) * style.dy,
    tone: style.tones[Math.floor(r() * style.tones.length)],
  }));
  const indices = (f: (c: string) => boolean) => out.map((l, i) => f(l.c) ? i : -1).filter(i => i >= 0);
  if (style.substitute && r() < 0.55) {
    const p = indices(c => c in SUBSTITUTIONS);
    if (p.length) { const i = p[Math.floor(r() * p.length)]; out[i] = {...out[i], c: SUBSTITUTIONS[out[i].c]}; }
  }
  let fallen: Letter | undefined;
  if (style.missing) {
    const isLetter = (c: string | undefined) => !!c && /[A-ZÀ-Ý0-9]/.test(c);
    const p = indices(c => /[A-ZÀ-Ý]/.test(c)).filter(i => isLetter(out[i - 1]?.c) && isLetter(out[i + 1]?.c));
    if (p.length) {
      const i = p[Math.floor(r() * p.length)];
      fallen = {...out[i], rotation: 70 + r() * 40};
      out[i] = {...out[i], missing: true};
    }
  }
  return {letters: out, ...(fallen ? {fallen} : {})};
}

/** Split at the space closest to the middle when the title needs a second row. */
export function wrapTitle(title: string, limit: number): string[] {
  if (title.length <= limit) return [title];
  const words = title.split(' ');
  let best = [title], distance = Infinity;
  for (let i = 1; i < words.length; i++) {
    const a = words.slice(0, i).join(' '), b = words.slice(i).join(' ');
    const s = Math.max(a.length, b.length);
    if (s < distance) { distance = s; best = [a, b]; }
  }
  return best;
}

const pointStyle = (state: StatoNodo): keyof typeof LETTER_STYLES =>
  state === 'disponibile' ? 'disponibile' : state === 'escluso' ? 'escluso' : state === 'fatto' || state === 'corrente' ? 'fatto' : 'esplorato';

export function composeBoard(c: Carriera, s: Stato, lastNode: string | null, heading: string, limit = 13): BoardComposition {
  const states = statiMappa(c, s);
  const {posizione: position, colonne: columns, righe: rows} = disposizione(c);
  const squares = caselle(c);
  const visible = new Set(squares.filter(x => states[x.id].stato !== 'nascosto').map(x => x.id));
  const points: BoardPoint[] = [];
  let droppedCount = 0;
  const endingOrder = new Map(finali(c).map((f, i) => [idCasellaFine(f.id), i]));
  for (const x of squares) {
    if (!visible.has(x.id)) continue;
    const {stato: state, noto: known} = states[x.id];
    // Phase K: only a visit or immediate availability reveals the title.
    const note = !known && state !== 'corrente' && state !== 'disponibile';
    const name = note ? null : x.titolo;
    let fallen: Letter | undefined;
    const canDrop = known && droppedCount === 0;
    const title = name === null ? [] : wrapTitle(name.toUpperCase(), limit).map((t, i) => {
      const r = letters(t, LETTER_STYLES[pointStyle(state)], `${c.id}:${x.id}:${i}`);
      if (r.fallen && !fallen && canDrop) { fallen = r.fallen; return r.letters; }
      return r.fallen ? r.letters.map(l => l.missing ? {c: l.c, rotation: l.rotation, dy: l.dy, tone: l.tone} : l) : r.letters;
    });
    if (fallen) droppedCount++;
    const fine = endingOrder.get(x.id);
    points.push({
      id: x.id, kind: x.fine ? 'finale' : 'nodo', state,
      column: fine ?? position[x.id].colonna, row: fine === undefined ? position[x.id].riga : 0,
      label: x.etichetta, name, title, note, arrow: state === 'disponibile', here: x.id === lastNode,
      ...(fallen && known ? {fallen} : {}), tilt: (seededRandom(`postit:${x.id}`)() * 2 - 1) * 5, pin: pinFor(x.id, x.id === lastNode),
    });
  }
  const g = s.giro;
  // A defeat detour has an incoming string, then the main route picks up at the lost node.
  const pockets = new Set(c.nodi.filter(n => n.tasca).map(n => n.id));
  const route = g.visti.filter(x => !pockets.has(x));
  const traversed = new Set(route.slice(1).map((x, i) => `${route[i]}>${x}`));
  g.visti.forEach((x, i) => { if (pockets.has(x) && i > 0) traversed.add(`${g.visti[i - 1]}>${x}`); });
  if (g.fine && route.length) traversed.add(`${route.at(-1)}>${idCasellaFine(g.finale ?? g.fine)}`);
  const reachable = (id: string) => ['aperto', 'disponibile', 'bloccato'].includes(states[id].stato);
  const links: StringLink[] = archi(c).filter(a => visible.has(a.da) && visible.has(a.a) && !pockets.has(a.da)).map(a => ({
    from: a.da, to: a.a, defeat: a.tipo === 'sconfitta',
    kind: traversed.has(`${a.da}>${a.a}`) ? 'tesa' : reachable(a.a) && states[a.da].stato !== 'escluso' ? 'lenta' : 'arrotolata',
  }));
  const counts = `GIRO ${g.numero} · SBLOCCHI ${s.account.sblocchi.length} · FINALI ${s.account.finali.length}/${finali(c).length}`;
  return {
    heading: letters(heading.toUpperCase(), LETTER_STYLES.heading, `${c.id}:testata`).letters,
    subtitle: letters(counts, LETTER_STYLES.fatto, `${c.id}:conti`).letters,
    endingsHeading: letters('PIATTI DEL GIORNO', LETTER_STYLES.fatto, `${c.id}:finali`).letters,
    points, links, columns, rows,
  };
}

export type Point = {x: number; y: number};

export function stringSag(l: number, kind: StringLink['kind']): number {
  if (kind === 'tesa') return Math.min(2, l * 0.004);
  return l * (0.05 + l / 12000);
}

export function hangingString(a: Point, b: Point, kind: StringLink['kind'], n = 18): {points: Point[]; lift: number[]} {
  const l = Math.hypot(b.x - a.x, b.y - a.y);
  const f = stringSag(l, kind), k = 2.2, ck = Math.cosh(k) - 1;
  const points: Point[] = [], lift: number[] = [];
  for (let i = 0; i <= n; i++) {
    const t = i / n;
    const fallen = f * (1 - (Math.cosh(k * (2 * t - 1)) - 1) / ck);
    points.push({x: a.x + (b.x - a.x) * t, y: a.y + (b.y - a.y) * t + fallen});
    lift.push(f > 0 ? fallen / f : 0);
  }
  return {points, lift};
}

export type Stain = {kind: 'alone' | 'schizzo' | 'caffe' | 'ditata' | 'colatura' | 'consunto'; x: number; y: number; r: number; rotation: number};
export function boardStains(seed: string): Stain[] {
  const r = seededRandom(seed);
  const makeStain = (kind: Stain['kind'], min: number, max: number): Stain =>
    ({kind, x: 0.05 + r() * 0.9, y: 0.1 + r() * 0.82, r: min + r() * (max - min), rotation: r() * 360});
  return [
    ...Array.from({length: 3}, () => makeStain('consunto', 0.08, 0.16)),
    ...Array.from({length: 3}, () => makeStain('alone', 0.035, 0.06)),
    makeStain('alone', 0.07, 0.09),
    ...Array.from({length: 2}, () => makeStain('schizzo', 0.03, 0.05)),
    makeStain('caffe', 0.03, 0.045),
    ...Array.from({length: 2}, () => makeStain('ditata', 0.012, 0.018)),
    makeStain('colatura', 0.05, 0.09),
  ];
}

export const LETTER_WIDTH_EM = 0.42;

export type BoardLabel = {x: number; y: number; anchor: 'start' | 'middle'};
export type BoardLayout = {
  vertical: boolean; w: number; h: number;
  T: number; p: number; fx: number; fy: number; fw: number; fh: number; fs: number;
  headingRows: Letter[][]; headingSize: number; headingY: number; subtitleY: number;
  endingsY: number; endingsHeadingX: number;
  pos: Record<string, Point>;
  labels: Record<string, BoardLabel>;
  note: {w: number; h: number};
  pinSide: Record<string, number>;
  noteY: Record<string, number>;
  legend: {x: number; y: number; w: number; h: number; rows: string[]} | null;
  ledgeY: number;
};

export const BOARD_LEGEND = ['puntina rossa: sei qui', '→ lettere bianche: si va di qui', 'post-it: mai visto', 'lettere storte: chiuso in questo giro',
  'cordicella tesa: fatto · lenta: da fare', 'arrotolata: chiusa · rossa: se perdi'];

export function splitHeading(l: Letter[]): Letter[][] {
  const i = l.findIndex(x => x.c === '—');
  return i < 0 ? [l] : [l.slice(0, i).filter((x, j, a) => !(j === a.length - 1 && x.c === ' ')), l.slice(i + 1).filter((x, j) => !(j === 0 && x.c === ' '))];
}

/** Position the letter rows on the grooves and reserve room for the controls before laying out the map. */
export function layoutBoard(comp: BoardComposition, w: number, h: number, topSpace: number, bottomSpace: number): BoardLayout {
  const vertical = h > w;
  const compact = !vertical && h < 500;
  const T = vertical || compact ? 14 : 24;
  const fx = T, fy = T, fw = w - 2 * T, fh = h - 2 * T;
  const nodes = comp.points.filter(x => x.kind === 'nodo');
  const endings = comp.points.filter(x => x.kind === 'finale');
  const columns = Math.max(...nodes.map(x => x.column)) + 1;
  const rows = Math.max(...nodes.map(x => x.row)) + 1;
  const interior = fh - topSpace - bottomSpace;
  const p = vertical ? Math.max(columns > 9 ? 8 : 11, Math.min(w < 420 ? 12 : 16, Math.floor(interior / (18 + columns * 6))))
    : Math.max(7, Math.min(18, Math.floor(fw / (columns * 9.2 + 4)), compact ? Math.floor(interior / 30) : 18));
  const scan = (y: number) => fy + Math.round((y - fy) / p) * p;
  const fs = p * 1.95;
  const titleWidth = (n: BoardPoint) => Math.max(0, ...n.title.map(t => t.length)) * LETTER_WIDTH_EM * (n.kind === 'finale' ? fs * 0.9 : fs);
  const headingRows = vertical ? splitHeading(comp.heading) : [comp.heading];
  const longest = Math.max(...headingRows.map(t => t.length));
  const headingSize = Math.min(fs * 1.35, (fw * 0.86) / (longest * 0.5));
  const headingY = scan(fy + topSpace + p * 3);
  const subtitleY = headingY + p * 2 * headingRows.length;
  const lh = p * (BOARD_LEGEND.length * 1.15 + 1.2);
  const endingsHeight = vertical ? p * 7 : p * 6;
  const endingsY = scan(fy + fh - bottomSpace - endingsHeight - p * (vertical ? 0 : 1));
  const yA = subtitleY + (compact || vertical ? p * 2 : p * 3);
  const yB = endingsY - p * (compact || vertical ? 1 : 2);
  const pos: Record<string, Point> = {};
  if (!vertical) {
    const colW = (fw - p * 2) / columns;
    for (const n of nodes) pos[n.id] = {x: fx + p + (n.column + 0.5) * colW, y: scan(yA + ((n.row + 0.5) * (yB - yA)) / Math.max(rows, 1) - p * 2)};
  } else {
    for (let d = 0; d < columns; d++) {
      const rowPoints = nodes.filter(n => n.column === d).sort((a, b) => a.row - b.row);
      rowPoints.forEach((n, i) => {
        const center = fx + (fw * (i + 0.5)) / rowPoints.length;
        const blockWidth = titleWidth(n) + p * 1.1 + (n.arrow ? fs * 0.8 : 0);
        const x = n.note ? center + (n.arrow ? fs * 0.4 : 0) : Math.max(fx + p, center - blockWidth / 2);
        pos[n.id] = {x, y: scan(yA + ((d + 0.15) * (yB - yA)) / columns)};
      });
    }
  }
  if (!vertical) {
    const desired = endings.map(f => {
      const da = comp.links.filter(x => x.to === f.id).map(x => pos[x.from]).filter((x): x is Point => !!x);
      return {f, x: (da.length ? da.reduce((t, q) => t + q.x, 0) / da.length : fx + fw / 2) - p * 4};
    }).sort((a, b) => a.x - b.x);
    let maxX = fx + fw - p * 10;
    for (let i = desired.length - 1; i >= 0; i--) {
      const x = Math.max(fx + p * 20, Math.min(desired[i].x, maxX));
      pos[desired[i].f.id] = {x, y: scan(endingsY + p * 2) + p};
      const clearance = desired[i].f.note ? 7 : 5;
      maxX = x - Math.max(p * 14, i > 0 ? titleWidth(desired[i - 1].f) + fs * 0.55 + p * clearance : 0);
    }
  } else {
    endings.forEach((f, i) => {
      const center = fx + (fw * (i + 0.5)) / endings.length;
      const blockWidth = titleWidth(f) + p * 2.4;
      pos[f.id] = {x: f.note ? center : Math.max(fx + p, center - blockWidth / 2), y: scan(endingsY + p * 2) + p};
    });
  }
  const labels: Record<string, BoardLabel> = {};
  const noteY: Record<string, number> = {};
  const pinSide = Object.fromEntries(comp.points.map(x => [x.id, pinSize(p, vertical, x.here) * PIN_SCALE[x.pin.shape]]));
  const ph = p * 3.8;
  for (const n of comp.points) {
    const s = pos[n.id];
    const b = pinBounds(n.pin, s, pinSide[n.id]);
    const right = Math.max(s.x + p * 1.1, b.x1 + p * 0.4);
    labels[n.id] = n.kind === 'finale' ? {x: right + fs * 0.55, y: s.y + p * 0.65, anchor: 'start'}
      : vertical ? {x: right + (n.arrow ? fs * 0.8 : 0), y: s.y + p * 0.65, anchor: 'start'}
      : {x: Math.min(fx + fw - titleWidth(n) / 2 - p * 0.5, Math.max(fx + titleWidth(n) / 2 + p * 0.5, s.x)),
        y: Math.max(s.y + p * 2.6, b.y1 + fs * CAP_HEIGHT_EM + p * 0.3), anchor: 'middle'};
    noteY[n.id] = Math.max(s.y - p * 0.5, b.y1 + p * 0.3 - ph * 0.82 + p * 2 * 0.72);
  }
  const legend = vertical ? null : {x: fx + p * 1.2, y: fy + fh - bottomSpace - lh - p * 0.6, w: p * 17, h: lh, rows: BOARD_LEGEND};
  const endingsHeadingX = vertical ? fx + fw / 2 : Math.min(fx + fw, ...endings.map(f => pos[f.id].x)) - p;
  return {vertical, w, h, T, p, fx, fy, fw, fh, fs, headingRows, headingSize, headingY, subtitleY, endingsY, endingsHeadingX, pos, labels,
    note: {w: vertical ? p * 7 : p * 8, h: ph}, legend, ledgeY: fy + fh - p * 1.1, pinSide, noteY};
}

/** Locations in the square originals measured at the anchor, head and alpha bounds. */
export type PinGeometry = {anchor: Point; head: Point; box: [number, number, number, number]};
export const PIN_GEOMETRY: Record<Pin['shape'], PinGeometry> = {
  tonda: {anchor: {x: 0.496, y: 0.42}, head: {x: 0.496, y: 0.387}, box: [0.261, 0.143, 0.731, 0.632]},
  cilindro: {anchor: {x: 0.493, y: 0.59}, head: {x: 0.493, y: 0.33}, box: [0.262, 0.096, 0.725, 0.72]},
  ottone: {anchor: {x: 0.49, y: 0.425}, head: {x: 0.49, y: 0.425}, box: [0.207, 0.141, 0.773, 0.709]},
  spillo: {anchor: {x: 0.465, y: 0.523}, head: {x: 0.598, y: 0.223}, box: [0.456, 0.143, 0.685, 0.526]},
  chiodino: {anchor: {x: 0.635, y: 0.262}, head: {x: 0.47, y: 0.686}, box: [0.308, 0.253, 0.672, 0.806]},
  ombrello: {anchor: {x: 0.5, y: 0.555}, head: {x: 0.5, y: 0.45}, box: [0.168, 0.26, 0.831, 0.611]},
};

export const CAP_HEIGHT_EM = 0.74;

export const PIN_SCALE: Record<Pin['shape'], number> = {tonda: 1, cilindro: 1, ottone: 1, spillo: 1.3, chiodino: 1, ombrello: 1};

export function pinSize(p: number, vertical: boolean, here: boolean): number {
  return p * (vertical ? 3.3 : 3.1) * (here ? 1.3 : 1);
}

export function pinBounds(s: Pin, anchor: Point, pinSide: number): {x0: number; y0: number; x1: number; y1: number} {
  const g = PIN_GEOMETRY[s.shape];
  const ang = (s.tilt * Math.PI) / 180, cos = Math.cos(ang), sin = Math.sin(ang);
  const corners = [[g.box[0], g.box[1]], [g.box[2], g.box[1]], [g.box[0], g.box[3]], [g.box[2], g.box[3]]].map(([fx, fy]) => {
    const dx = (fx - g.anchor.x) * pinSide, dy = (fy - g.anchor.y) * pinSide;
    return {x: anchor.x + dx * cos - dy * sin, y: anchor.y + dx * sin + dy * cos};
  });
  return {x0: Math.min(...corners.map(q => q.x)), y0: Math.min(...corners.map(q => q.y)), x1: Math.max(...corners.map(q => q.x)), y1: Math.max(...corners.map(q => q.y))};
}

export function hereNode(c: Carriera, s: Stato): string | null {
  const g = s.giro;
  if (g.nodo) return g.nodo;
  const pockets = new Set(c.nodi.filter(n => n.tasca).map(n => n.id));
  return [...g.visti].reverse().find(x => !pockets.has(x)) ?? null;
}

/** Enclose the drawing and provide the same 44 px minimum for every node, including an unknown one. */
export function boardPointBox(n: BoardPoint, d: BoardLayout, minimum = 44): BoardBox {
  const pin = d.pos[n.id], label = d.labels[n.id], p = d.p;
  const pinRect = pinBounds(n.pin, pin, d.pinSide[n.id]);
  const fs = n.kind === 'finale' ? d.fs * 0.9 : d.fs;
  const width = Math.max(0, ...n.title.map(row => row.length)) * LETTER_WIDTH_EM * fs;
  const left = label.anchor === 'middle' ? label.x - width / 2 : label.x;
  const x0 = Math.min(pinRect.x0, n.note ? pin.x - d.note.w / 2 - p * 0.2
    : left - (n.arrow ? d.fs * 0.85 : n.kind === 'finale' ? d.fs * 0.55 : 0));
  const x1 = Math.max(pinRect.x1, n.note ? pin.x + d.note.w / 2 + p * 0.2 : left + width);
  const y0 = Math.min(pinRect.y0, n.note ? d.noteY[n.id] - p * 0.2 : label.y - fs * CAP_HEIGHT_EM);
  const y1 = Math.max(pinRect.y1, n.note ? d.noteY[n.id] + d.note.h + p * 0.2 : label.y + (n.title.length - 1) * p * 2 + p * 0.4);
  const w = Math.max(minimum, x1 - x0 + p * 0.5), h = Math.max(minimum, y1 - y0 + p * 0.5);
  return {x: (x0 + x1 - w) / 2, y: (y0 + y1 - h) / 2, w, h};
}

function raggedEdge(r: () => number, a: Point, b: Point, n: number): Point[] {
  const l = Math.hypot(b.x - a.x, b.y - a.y), q: Point[] = [];
  for (let i = 1; i < n; i++) {
    const u = i / n, j = (r() - 0.5) * l * 0.16;
    q.push({x: a.x + (b.x - a.x) * u + j * 0.7, y: a.y + (b.y - a.y) * u + j});
  }
  return q;
}

const notch = (r: () => number, da: Point, tip: Point, a: Point): Point[] => [da, ...raggedEdge(r, da, tip, 3), tip, ...raggedEdge(r, tip, a, 3), a];

/** Two or three ragged bites, below the pin and clear of the writing. */
export function tearNote(seed: string, w: number, h: number): {outline: Point[]; pieces: Point[][]} {
  const r = seededRandom(`${seed}:strappi`);
  const count = r() < 0.5 ? 2 : 3;
  const right = r() < 0.6;
  const cornerWidth = (0.17 + r() * 0.1) * w, cornerHeight = (0.24 + r() * 0.14) * h;
  const a = {x: w / 2 - cornerWidth, y: h}, b = {x: w / 2, y: h - cornerHeight};
  const cut = raggedEdge(r, a, b, 7);
  const corner: Point[] = [a, ...cut, b, {x: w / 2, y: h}];
  const y0 = (0.5 + r() * 0.14) * h, biteHeight = (0.16 + r() * 0.08) * h, biteDepth = (0.08 + r() * 0.05) * w;
  const side = notch(r, {x: -w / 2, y: y0 + biteHeight}, {x: -w / 2 + biteDepth, y: y0 + biteHeight * (0.35 + r() * 0.3)}, {x: -w / 2, y: y0});
  const withSide = count === 3 || r() < 0.5, withBottom = count === 3 || !withSide;
  const cx = (-0.12 + r() * 0.14) * w, width = (0.1 + r() * 0.05) * w, depth = (0.1 + r() * 0.05) * h;
  const bottomBite = withBottom ? notch(r, {x: cx + width / 2, y: h}, {x: cx + (r() - 0.5) * width * 0.4, y: h - depth}, {x: cx - width / 2, y: h}) : [];
  const pieces = [corner, withSide ? side : [], bottomBite].filter(p => p.length);
  const outline: Point[] = [{x: -w / 2, y: 0}, {x: w / 2, y: 0}, b, ...[...cut].reverse(), a, ...bottomBite, {x: -w / 2, y: h},
    ...(withSide ? side : [])];
  const mirror = (q: Point[]) => (right ? q : q.map(p => ({x: -p.x, y: p.y})));
  return {outline: mirror(outline), pieces: pieces.map(mirror)};
}

export type BoardBox = {x: number; y: number; w: number; h: number};

/** A slightly irregular ellipse that widens as it goes past its starting point. */
export function highlighterCircle(seed: string, r: BoardBox, margin: number): {points: Point[]; length: number; sweep: number} {
  const c = seededRandom(`${seed}:evidenziatore`);
  const cx = r.x + r.w / 2, cy = r.y + r.h / 2;
  const rx = (r.w / 2) * 1.36 + margin * 0.6, ry = (r.h / 2) * 1.36 + margin * 0.6;
  const start = -2.5 + c() * 0.6, sweep = Math.PI * 2 + 0.45 + c() * 0.35, lean = (c() - 0.5) * 0.12;
  const phase = c() * Math.PI * 2, n = 56;
  const points: Point[] = [];
  for (let i = 0; i <= n; i++) {
    const u = i / n, a = start + sweep * u;
    const k = 1 + 0.045 * Math.sin(a * 2 + phase) + 0.07 * u;
    const x = Math.cos(a) * rx * k, y = Math.sin(a) * ry * k;
    points.push({x: cx + x * Math.cos(lean) - y * Math.sin(lean), y: cy + x * Math.sin(lean) + y * Math.cos(lean)});
  }
  const length = points.reduce((s, p, i) => (i ? s + Math.hypot(p.x - points[i - 1].x, p.y - points[i - 1].y) : 0), 0);
  return {points, length, sweep};
}
