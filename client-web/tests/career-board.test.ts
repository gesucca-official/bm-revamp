import {test} from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import type {Carriera} from '../../tools/carriere/src/formato.ts';
import {archi, caselle, statiMappa} from '../../tools/carriere/src/gioco/mappa.ts';
import type {Stato} from '../../tools/carriere/src/gioco/motore.ts';
import {BOARD_LEGEND, boardPointBox, boardStains, composeBoard, hangingString, hereNode, highlighterCircle,
  layoutBoard, pinBounds, pinFor, tearNote, wrapTitle} from '../src/career/board-model.ts';

const read = (file: string) => JSON.parse(readFileSync(new URL(file, import.meta.url), 'utf8'));
const trial: Carriera = read('../../tools/carriere/pacchetti/prova.json').carriera;
const traces: {casi: {nome: string; mosse: {stato?: Stato}[]}[]} = read('../../tools/carriere/tracce/prova.json');
const heading = `Serraglio — Carriera: ${trial.titolo}`;

/** Read the Unicode cmap formats used by the original TrueType files. */
function glyphs(file: string): Set<number> {
  const buffer = readFileSync(new URL(`../career-assets/font/${file}`, import.meta.url));
  const view = new DataView(buffer.buffer, buffer.byteOffset, buffer.byteLength);
  const records = Array.from({length: view.getUint16(4)}, (_, index) => 12 + index * 16);
  const record = records.find(offset => buffer.toString('latin1', offset, offset + 4) === 'cmap');
  assert.ok(record !== undefined, `${file}: cmap`);
  const cmap = view.getUint32(record + 8);
  const subtables = Array.from({length: view.getUint16(cmap + 2)}, (_, index) => cmap + 4 + index * 8)
    .filter(offset => {
      const platform = view.getUint16(offset), encoding = view.getUint16(offset + 2);
      return platform === 0 || (platform === 3 && (encoding === 1 || encoding === 10));
    }).map(offset => cmap + view.getUint32(offset + 4));
  const table = subtables.find(offset => view.getUint16(offset) === 12) ?? subtables.find(offset => view.getUint16(offset) === 4);
  assert.ok(table !== undefined, `${file}: Unicode cmap format 4 or 12`);
  const out = new Set<number>();
  if (view.getUint16(table) === 12) {
    for (let i = 0; i < view.getUint32(table + 12); i++) {
      const offset = table + 16 + i * 12;
      const start = view.getUint32(offset), end = view.getUint32(offset + 4);
      const firstHasGlyph = view.getUint32(offset + 8) !== 0;
      for (let c = start + Number(!firstHasGlyph); c <= end; c++) out.add(c);
    }
  } else {
    const segments = view.getUint16(table + 6) / 2;
    const ends = table + 14, starts = ends + segments * 2 + 2, deltas = starts + segments * 2, ranges = deltas + segments * 2;
    for (let i = 0; i < segments * 2; i += 2) {
      const start = view.getUint16(starts + i), end = view.getUint16(ends + i);
      const delta = view.getInt16(deltas + i), range = view.getUint16(ranges + i);
      for (let c = start; c <= end && c !== 65535; c++) {
        const index = range ? view.getUint16(ranges + i + range + (c - start) * 2) : c;
        if ((range === 0 || index !== 0) && ((index + delta) & 65535) !== 0) out.add(c);
      }
    }
  }
  return out;
}

test('every step of the trial trace follows statiMappa, including discoveries, endings and the next run', () => {
  const seen = new Set<string>();
  for (const trace of traces.casi) {
    let before: Stato | undefined;
    for (const [index, move] of trace.mosse.entries()) {
      const state = move.stato ?? before!;  // A rejected move leaves the preceding state on the board.
      before = state;
      const board = composeBoard(trial, state, hereNode(trial, state), heading);
      const expected = statiMappa(trial, state);
      const label = `${trace.nome}, passo ${index}`;
      assert.deepEqual(Object.fromEntries(board.points.map(point => [point.id, point.state])),
        Object.fromEntries(Object.entries(expected).filter(([, point]) => point.stato !== 'nascosto').map(([id, point]) => [id, point.stato])), label);
      for (const square of caselle(trial)) {
        const {stato, noto} = expected[square.id];
        const actual = board.points.find(point => point.id === square.id);
        if (stato === 'nascosto') {
          assert.equal(actual, undefined, label);
          assert.ok(!JSON.stringify(board).includes(square.titolo), label);
          continue;
        }
        const showName = noto || stato === 'disponibile' || stato === 'corrente';
        assert.equal(actual!.name, showName ? square.titolo : null, label);
        assert.equal(actual!.note, !showName, label);
        assert.equal(actual!.title.length > 0, showName, label);
        seen.add(stato);
      }
      const visible = new Set(board.points.map(point => point.id));
      const pockets = new Set(trial.nodi.filter(node => node.tasca).map(node => node.id));
      const arcs = archi(trial).filter(arc => visible.has(arc.da) && visible.has(arc.a) && !pockets.has(arc.da));
      assert.deepEqual(board.links.map(link => [link.from, link.to, link.defeat]),
        arcs.map(arc => [arc.da, arc.a, arc.tipo === 'sconfitta']), label);
      assert.ok(board.points.filter(point => point.fallen).length <= 1, label);
    }
  }
  for (const state of ['corrente', 'disponibile', 'fatto', 'aperto', 'escluso']) assert.ok(seen.has(state), state);
});

test('the trial board fits four viewports, with separate 44 px targets and the endings below the map', () => {
  for (const [w, h] of [[1366, 768], [844, 390], [390, 844], [750, 292]]) {
    for (const trace of traces.casi) for (const {stato} of trace.mosse) for (const reward of [false, true]) {
      if (!stato) continue;
      const board = composeBoard(trial, stato, hereNode(trial, stato), heading, w < 900 ? 11 : 13);
      const d = layoutBoard(board, w, h, h > w ? 55 : 0, h > w && !reward ? 10 : 48);
      const boxes = board.points.map(point => ({point, ...boardPointBox(point, d)}));
      for (const [index, a] of boxes.entries()) {
        const label = `${w}×${h} ${a.point.id}`;
        assert.ok(a.w >= 44 && a.h >= 44, label);
        assert.ok(a.x >= 0 && a.y >= 0 && a.x + a.w <= w && a.y + a.h <= h, label);
        for (const b of boxes.slice(index + 1)) assert.ok(
          a.x + a.w <= b.x || b.x + b.w <= a.x || a.y + a.h <= b.y || b.y + b.h <= a.y,
          `${label} si sovrappone a ${b.point.id}`,
        );
        if (a.point.kind === 'finale') assert.ok(a.y > d.endingsY, label);
      }
      assert.ok(d.fs >= (h > w ? 23 : 13), `${w}×${h}: titoli ${d.fs}px`);
    }
  }
});

test('plastic letters, dirt and pins are stable for the same board and vary by seed', () => {
  const state = traces.casi[1].mosse[0].stato!;
  const board = () => composeBoard(trial, state, hereNode(trial, state), heading);
  assert.deepEqual(board(), board());
  assert.deepEqual(wrapTitle('SULLE TRACCE IN BICI', 13), ['SULLE TRACCE', 'IN BICI']);
  assert.deepEqual(boardStains('prova'), boardStains('prova'));
  assert.notDeepEqual(boardStains('prova'), boardStains('altra'));
  assert.equal(new Set(boardStains('prova').map(stain => stain.kind)).size, 6);
  assert.notDeepEqual(pinFor('nodo-a', false), pinFor('nodo-b', false));
  assert.deepEqual(pinFor('nodo-a', true), {shape: 'tonda', tone: 'here', tilt: 0});
  const base = pinBounds(pinFor('nodo-a', true), {x: 0, y: 0}, 80);
  const moved = pinBounds(pinFor('nodo-a', true), {x: 100, y: 200}, 80);
  assert.deepEqual(moved, {x0: base.x0 + 100, y0: base.y0 + 200, x1: base.x1 + 100, y1: base.y1 + 200});
  assert.equal(BOARD_LEGEND.length, 6);
});

test('a string stays on both anchors and a loose string hangs below the tight one', () => {
  const a = {x: 20, y: 70}, b = {x: 220, y: 35};
  const tight = hangingString(a, b, 'tesa'), slack = hangingString(a, b, 'lenta');
  for (const string of [tight, slack]) {
    assert.deepEqual(string.points[0], a);
    assert.deepEqual(string.points.at(-1), b);
    assert.equal(string.lift[0], 0);
    assert.equal(string.lift.at(-1), 0);
  }
  assert.ok(slack.points[9].y > tight.points[9].y + 8);
});

test('a travelled string tightens and the rejected branch coils', () => {
  const trace = traces.casi[1].mosse;
  const initial = trace[0].stato!;
  const after = trace.find(move => move.stato?.giro.nodo === 'nodo-b')?.stato;
  assert.ok(after, 'the two-run trace reaches the Mara branch first');
  const links = (state: Stato) => composeBoard(trial, state, hereNode(trial, state), heading).links;
  const kind = (state: Stato, to: string) => links(state).find(link => link.from === 'nodo-a' && link.to === to)?.kind;
  assert.equal(kind(initial, 'nodo-b'), 'lenta');
  assert.equal(kind(after, 'nodo-b'), 'tesa');
  assert.equal(kind(after, 'nodo-c'), 'arrotolata');
});

test('the original board typefaces contain the characters they draw', () => {
  const plastic = [], paper = [...BOARD_LEGEND, 'Legenda', 'Progressi', 'Mai visto. Visto in un giro. ???'];
  for (const trace of traces.casi) for (const {stato} of trace.mosse) {
    if (!stato) continue;
    const board = composeBoard(trial, stato, hereNode(trial, stato), heading);
    plastic.push(...board.heading, ...board.subtitle, ...board.endingsHeading, ...board.points.flatMap(point => point.title.flat()));
    paper.push(...board.points.flatMap(point => point.name ? [point.name] : []));
  }
  const missing = (characters: string, file: string) => {
    const mapped = glyphs(file);
    return [...new Set(characters)].filter(character => character.trim() && !mapped.has(character.codePointAt(0)!));
  };
  assert.deepEqual(missing(plastic.map(letter => letter.c).join(''), 'leaguegothic/LeagueGothic-Variabile.ttf'), []);
  assert.deepEqual(missing(paper.join(' ').replaceAll('→', ''), 'caveatbrush/CaveatBrush-Regular.ttf'), []);
});

test('the final tear keeps the pin edge intact and the highlighter completes more than one turn', () => {
  const note = tearNote('nodo-e', 130, 60);
  assert.deepEqual(note, tearNote('nodo-e', 130, 60));
  assert.notDeepEqual(note, tearNote('nodo-f', 130, 60));
  assert.ok(note.pieces.length === 2 || note.pieces.length === 3);
  assert.ok(note.pieces.flat().every(point => point.y > 30));
  assert.deepEqual(note.outline.slice(0, 2).map(point => point.y), [0, 0]);
  const box = {x: 20, y: 30, w: 70, h: 40};
  const circle = highlighterCircle('nodo-e', box, 8);
  assert.ok(circle.sweep > 2 * Math.PI);
  assert.ok(circle.points.every(({x, y}) => x < box.x || x > box.x + box.w || y < box.y || y > box.y + box.h));
  assert.deepEqual(circle, highlighterCircle('nodo-e', box, 8));
  assert.notDeepEqual(circle, highlighterCircle('nodo-f', box, 8));
});
