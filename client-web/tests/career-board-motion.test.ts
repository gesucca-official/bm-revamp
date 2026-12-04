// CA-0g G6: the living board keeps the prototype's timings and seeds. The prototype's own functions (prototipi/carriere/src/
// movimentiBacheca.ts) are the reference: each ported function must give the same values on a grid of times and on every board of both
// trial traces. Plus the opening rules, the memory and the two DC22 points (continue button, native clicks).
import {test} from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import type {Carriera} from '../../tools/carriere/src/formato.ts';
import type {Stato} from '../../tools/carriere/src/gioco/motore.ts';
import * as proto from '../../prototipi/carriere/src/movimentiBacheca.ts';
import {componi, seiQui} from '../../prototipi/carriere/src/bacheca.ts';
import {composeBoard, hereNode, type Point} from '../src/career/board-model.ts';
import {
  CORNER_DURATION, FLIGHT, FLY_REST, FLY_STEP, HIGHLIGHT_TIMES, STRING_STEP, STRING_TIMES, SWINGING, TEAR_TIMES, TIMES, agitation, closedNow,
  cornerLift, danglingString, discovered, earnsReward, findLetter, flyAt, flyDuration, flyPlan, flyTouched, highlightStart, inPlace,
  letterFall, looseLetter, loosens, movedString, nextCorner, noteDetach, onlyShortest, opening, openingTimes, readMemory, rhythm,
  stringAmplitude, stringTimes, stringsToRetake, swing, tailAngle, travel, tremble, writeMemory, type BoardMemory,
} from '../src/career/board-motion.ts';

const read = (file: string) => JSON.parse(readFileSync(new URL(file, import.meta.url), 'utf8'));
const trial: Carriera = read('../../tools/carriere/pacchetti/prova.json').carriera;
const traces: {casi: {nome: string; mosse: {stato?: Stato}[]}[]} = read('../../tools/carriere/tracce/prova.json');
const heading = `Serraglio — Carriera: ${trial.titolo}`;
const grid = (from: number, to: number, step: number) => Array.from({length: Math.round((to - from) / step) + 1}, (_, i) => from + i * step);
const close = (a: number, b: number, label: string) => assert.ok(Math.abs(a - b) < 1e-9, `${label}: ${a} ≠ ${b}`);
const samePoints = (a: Point[], b: Point[], label: string) => {
  assert.equal(a.length, b.length, label);
  a.forEach((q, i) => { close(q.x, b[i].x, `${label} x${i}`); close(q.y, b[i].y, `${label} y${i}`); });
};
/** Every board of both trial traces, in the client and in the prototype. */
function* boards() {
  for (const trace of traces.casi) {
    let before: Stato | undefined;
    for (const [index, move] of trace.mosse.entries()) {
      const state = move.stato ?? before!;
      before = state;
      yield {label: `${trace.nome}, passo ${index}`, state, board: composeBoard(trial, state, hereNode(trial, state), heading),
        prototype: componi(trial, state, seiQui(trial, state), heading)};
    }
  }
}

test('the timings are the prototype ones', () => {
  assert.deepEqual(TIMES, {note: proto.TEMPI.postit, noteDetach: proto.TEMPI.staccoPostit, travel: proto.TEMPI.viaggio,
    travelDuration: proto.TEMPI.durataViaggio, loosen: proto.TEMPI.allenta, tremble: proto.TEMPI.tremolio, fall: proto.TEMPI.caduta,
    back: proto.TEMPI.rientro});
  assert.deepEqual(STRING_TIMES, {early: proto.TEMPI_FILO.anticipo, slip: proto.TEMPI_FILO.sfila, retake: proto.TEMPI_FILO.ripresa});
  assert.deepEqual(TEAR_TIMES, {start: proto.TEMPO_STRAPPI.inizio, gap: proto.TEMPO_STRAPPI.scarto});
  assert.deepEqual(HIGHLIGHT_TIMES, {trace: proto.TEMPI_RISALTO.traccia, withoutTravel: proto.TEMPI_RISALTO.senzaViaggio});
  assert.deepEqual([STRING_STEP, SWINGING, CORNER_DURATION, FLIGHT, FLY_STEP, FLY_REST],
    [proto.PASSO_CORDICELLE, proto.OSCILLANTI, proto.DURATA_ANGOLO, proto.VOLO, proto.PASSO_MOSCA, proto.SOSTA]);
});

test('strings swing like the prototype: amplitude, rhythm, knock, tail, only the shortest', () => {
  for (const kind of ['tesa', 'lenta', 'arrotolata'] as const) for (const l of [0, 40, 180, 600, 2000]) {
    close(stringAmplitude(kind, l), proto.ampiezzaFilo(kind, l), `${kind} ${l}`);
  }
  assert.equal(stringAmplitude('lenta', 3000), 9, 'the swing is capped');
  for (const seed of ['nodo-a>nodo-b', 'nodo-b>nodo-d', 'x>y:coda']) {
    assert.deepEqual(rhythm(seed), {period: proto.ritmo(seed).periodo, phase: proto.ritmo(seed).fase});
    for (const t of grid(0, 12, 0.37)) {
      close(swing(t, rhythm(seed)), proto.oscillazione(t, seed), `${seed} ${t}`);
      close(tailAngle(t, rhythm(`${seed}:coda`), 2), proto.angoloCoda(t, seed, 2), `tail ${seed} ${t}`);
    }
  }
  for (const since of [null, -1, 0, 0.3, 1, 2.5]) close(agitation(since), proto.agitazione(since), `knock ${since}`);
  const pts = grid(0, 1, 0.25).map(u => ({x: u * 100, y: 20 + u * 10})), lift = [0, 0.6, 1, 0.6, 0];
  samePoints(movedString(pts, lift, 7), proto.filoMosso(pts, lift, 7), 'moved string');
  const strings = Array.from({length: 20}, (_, i) => ({length: 300 - i * 11, amplitude: i % 5 ? 3 : 0}));
  const reference = strings.map(x => ({l: x.length, amp: x.amplitude}));
  onlyShortest(strings, SWINGING, 200);
  proto.soloLePiuCorte(reference, proto.OSCILLANTI, 200);
  assert.deepEqual(strings.map(x => x.amplitude), reference.map(x => x.amp));
  // More hanging strings than SWINGING: exactly the shortest sixteen keep moving, as in the prototype.
  const many = Array.from({length: 25}, (_, i) => ({length: 40 + ((i * 7) % 25) * 9, amplitude: 2}));
  const manyReference = many.map(x => ({l: x.length, amp: x.amplitude}));
  onlyShortest(many);
  proto.soloLePiuCorte(manyReference, proto.OSCILLANTI);
  assert.deepEqual(many.map(x => x.amplitude), manyReference.map(x => x.amp));
  assert.equal(many.filter(x => x.amplitude > 0).length, SWINGING);
});

test('the «sei qui» pin travels, the old pin slips and the strings dangle as in the prototype', () => {
  const from = {x: 120, y: 200}, to = {x: 480, y: 330};
  for (const t of grid(-0.2, 1.2, 0.05)) {
    const a = travel(t, from, to), b = proto.viaggio(t, from, to);
    close(a.x, b.x, `x ${t}`); close(a.y, b.y, `y ${t}`); close(a.lift, b.alza, `lift ${t}`); close(a.scale, b.scala, `scale ${t}`);
  }
  for (const start of [1, 2]) assert.deepEqual(stringTimes(start), {remove: proto.tempiFilo(start).togli, retake: proto.tempiFilo(start).riprendi});
  for (const kind of ['tesa', 'lenta'] as const) for (const t of grid(-0.1, 2.6, 0.13)) {
    const a = danglingString({x: 300, y: 100}, {x: 420, y: 260}, kind, t, 1.6), b = proto.filoPenzolante({x: 300, y: 100}, {x: 420, y: 260}, kind, t, 1.6);
    samePoints(a.points, b.punti, `${kind} ${t}`);
    a.lift.forEach((x, i) => close(x, b.distacco[i], `${kind} lift ${t}`));
  }
  const links = [{from: 'a', to: 'b', kind: 'tesa'}, {from: 'b', to: 'c', kind: 'lenta'}, {from: 'b', to: 'd', kind: 'arrotolata'},
    {from: 'e', to: 'b', kind: 'arrotolata'}, {from: 'x', to: 'y', kind: 'lenta'}] as const;
  const mine = stringsToRetake([...links], 'b', 'a').map(r => [r.link.from, r.link.to, r.fixed]);
  const theirs = proto.filiDaRiprendere(links.map(l => ({da: l.from, a: l.to, tipo: l.kind})), 'b', 'a')
    .map(r => [r.filo.da, r.filo.a, r.fisso === 'da' ? 'from' : r.fisso === 'a' ? 'to' : null]);
  assert.deepEqual(mine, theirs);
  assert.deepEqual(mine, [['b', 'c', 'to'], ['b', 'd', null]], 'the new string comes with the pin; a coil round another pin stays');
});

test('notes come off, torn pieces fall and the highlighter starts when the pin lands', () => {
  for (const t of grid(-0.2, 2, 0.05)) {
    const a = noteDetach(t, 260), b = proto.staccoPostit(t, 260);
    close(a.dy, b.dy, `dy ${t}`); close(a.rotation, b.ruota, `rotation ${t}`); close(a.opacity, b.opacita, `opacity ${t}`);
  }
  assert.deepEqual(closedNow({run: 2, closed: ['a']}, 2, ['a', 'b']), proto.chiusiOra({giro: 2, chiusi: ['a']}, 2, ['a', 'b']));
  assert.deepEqual(closedNow({run: 1, closed: []}, 2, ['a']), [], 'a new run tears nothing');
  assert.deepEqual(closedNow(null, 1, ['a']), []);
  for (const arrival of [null, 2.6]) assert.equal(highlightStart(arrival), proto.inizioRisalto(arrival));
  assert.deepEqual(openingTimes({discovered: [], from: null}), {travelStart: 1, done: 0, highlight: 0.3});
  assert.deepEqual(openingTimes({discovered: ['b'], from: 'a'}), {travelStart: 2, done: 3.1, highlight: 3.1});
  assert.deepEqual(openingTimes({discovered: ['b'], from: null}), {travelStart: 2, done: 2, highlight: 0.3});
});

test('the loose letter: same choice, tremble, fall and place as the prototype on every board of the traces', () => {
  let found = 0;
  for (const {label, state, board, prototype} of boards()) {
    assert.deepEqual(discovered(['nodo-b', 'nodo-c'], board.points), proto.scoperti(['nodo-b', 'nodo-c'], prototype.punti), label);
    for (const putBack of [0, 1, 2]) {
      const seed = `${trial.id}:quale:${putBack}`;
      const mine = looseLetter(board.points, seed), theirs = proto.letteraAllentata(prototype.punti, seed);
      assert.deepEqual(mine, theirs, `${label}, lettera ${putBack}`);
      if (!mine) continue;
      found++;
      const node = board.points.find(point => point.id === mine.id)!;
      const where = findLetter(node.title, mine.k);
      const reference = proto.trovaLettera(prototype.punti.find(point => point.id === mine.id)!.titolo, mine.k);
      assert.deepEqual(where, reference && {row: reference.riga, index: reference.indice}, label);
      assert.ok(where && node.title[where.row][where.index].c.trim() && !node.title[where.row][where.index].missing, `${label}: a real letter`);
    }
    const seed = `${trial.id}:allenta:${state.giro.numero}:${state.giro.visti.length}`;
    assert.equal(loosens(seed, false), proto.siAllenta(seed, false), label);
    assert.equal(loosens(seed, true), false, `${label}: never two at once`);
  }
  assert.ok(found > 20);
  for (const t of grid(-0.1, 2.6, 0.05)) close(tremble(t), proto.tremolio(t), `tremble ${t}`);
  for (const t of grid(-0.1, 1.1, 0.05)) {
    const a = letterFall(t, {x: 100, y: 200}, {x: 400, y: 700}, 95), b = proto.cadutaLettera(t, {x: 100, y: 200}, {x: 400, y: 700}, 95);
    close(a.x, b.x, `fall x ${t}`); close(a.y, b.y, `fall y ${t}`); close(a.rotation, b.ruota, `fall rotation ${t}`);
  }
  for (const q of [{x: 10, y: 10}, {x: 40, y: 10}, {x: 41, y: 10}]) assert.equal(inPlace(q, {x: 10, y: 10}, 30), proto.alPosto(q, {x: 10, y: 10}, 30));
  for (const n of [0, 1, 2]) assert.equal(earnsReward(n), proto.premioLettere(n));
});

test('the corner and the fly follow the prototype seeds and paths', () => {
  for (const k of [0, 1, 2, 5]) close(nextCorner('prova', k), proto.prossimoAngolo('prova', k), `corner ${k}`);
  for (const t of grid(-0.1, 2, 0.05)) close(cornerLift(t), proto.angoloPostit(t), `lift ${t}`);
  let flies = 0;
  for (let run = 1; run <= 3; run++) for (let seen = 0; seen <= 8; seen++) {
    const seed = `prova:${run}:${seen}`, mine = flyPlan(seed), theirs = proto.pianoMosca(seed);
    assert.equal(flyTouched(seed) === 'away', proto.toccataMosca(seed) === 'vola', seed);
    if (!mine || !theirs) { assert.equal(mine, theirs, seed); continue; }
    flies++;
    assert.deepEqual({arrival: mine.arrival, stops: mine.stops, away: mine.away, start: mine.start},
      {arrival: theirs.arrivo, stops: theirs.tappe, away: theirs.via, start: theirs.inizio}, seed);
    close(flyDuration(mine), proto.durataMosca(theirs), seed);
    const names = {prima: 'before', vola: 'flying', cammina: 'walking', ferma: 'resting', via: 'leaving', andata: 'gone'} as const;
    for (const t of grid(-0.5, flyDuration(mine) + 0.5, 0.11)) {
      const a = flyAt(mine, t), b = proto.mosca(theirs, t);
      close(a.x, b.x, `${seed} x ${t}`); close(a.y, b.y, `${seed} y ${t}`); close(a.angle, b.angolo, `${seed} angle ${t}`);
      assert.equal(a.wings, b.ali); assert.equal(a.phase, names[b.fase]);
    }
  }
  assert.ok(flies > 5 && flies < 22, `about one opening in two has a fly (${flies}/27)`);
});

const memory = (over: Partial<BoardMemory> = {}): BoardMemory =>
  ({here: null, notes: [], fallen: null, putBack: 0, closed: [], run: 1, ...over});

test('the opening: travel, discoveries and tears only after a board seen before; reduced motion keeps only final states', () => {
  const moves = traces.casi[1].mosse;
  const stateAt = (i: number) => { for (let j = i; j >= 0; j--) if (moves[j].stato) return moves[j].stato!; throw new Error('no state'); };
  const at = (i: number) => { const state = stateAt(i); return {state, board: composeBoard(trial, state, hereNode(trial, state), heading)}; };
  const first = at(0);
  const firstOpening = opening(null, first.board.points, hereNode(trial, first.state), trial.id, 1, 0, false);
  assert.deepEqual([firstOpening.from, firstOpening.discovered, firstOpening.closed], [null, [], []], 'nothing moves into place the first time');
  // After node A: notes of the newly reachable nodes come off; the pin does not travel without a place seen before.
  const index = moves.findIndex((move, i) => i > 0 && move.stato && !move.stato.giro.nodo && move.stato.giro.visti.length === 1);
  const afterA = at(index);
  const seenBefore = memory({notes: first.board.points.filter(p => p.note).map(p => p.id)});
  const o = opening(seenBefore, afterA.board.points, hereNode(trial, afterA.state), trial.id, 1, 1, false);
  assert.ok(o.discovered.length > 0, 'a note comes off');
  assert.equal(o.from, null);
  const travelled = opening({...seenBefore, here: 'nodo-a'}, afterA.board.points, 'nodo-b', trial.id, 1, 1, false);
  assert.equal(travelled.from, 'nodo-a', 'the pin travels from where it was last seen');
  assert.equal(opening({...seenBefore, here: 'gone'}, afterA.board.points, 'nodo-b', trial.id, 1, 1, false).from, null, 'never from a node not shown');
  const reduced = opening({...seenBefore, here: 'nodo-a'}, afterA.board.points, 'nodo-b', trial.id, 1, 1, true);
  assert.deepEqual([reduced.from, reduced.discovered, reduced.closed], [null, [], []], 'reduced motion: everything already in place');
  // The loose letter is chosen as in the prototype, also with reduced motion (it is then already down: board-live.tsx).
  for (let seen = 0; seen < 8; seen++) {
    const mine = opening(memory(), afterA.board.points, null, trial.id, 1, seen, true).loose;
    const theirs = proto.siAllenta(`${trial.id}:allenta:1:${seen}`, false) ? proto.letteraAllentata(
      componi(trial, afterA.state, seiQui(trial, afterA.state), heading).punti, `${trial.id}:quale:0`) : null;
    assert.deepEqual(mine, theirs, `seen ${seen}`);
  }
  const down = opening(memory({fallen: {id: 'nodo-a', k: 2}}), afterA.board.points, null, trial.id, 1, 3, false);
  assert.deepEqual([down.fallen, down.loose], [{id: 'nodo-a', k: 2}, null], 'a fallen letter stays down and no other loosens');
  assert.equal(opening(memory({fallen: {id: 'nodo-z', k: 2}}), afterA.board.points, null, trial.id, 1, 3, false).fallen, null);
});

test('the board memory survives a reload and rejects what it does not know', () => {
  const store = new Map<string, string>();
  const storage = {getItem: (k: string) => store.get(k) ?? null, setItem: (k: string, v: string) => { store.set(k, v); }};
  const m = memory({here: 'nodo-b', notes: ['nodo-c'], fallen: {id: 'nodo-a', k: 3}, putBack: 1, closed: ['nodo-c'], run: 2});
  writeMemory('k', m, storage);
  assert.deepEqual(readMemory('k', storage), m);
  assert.equal(readMemory('other', storage), null);
  store.set('bm:career-board:k', '{"notes":3}');
  assert.equal(readMemory('k', storage), null);
  store.set('bm:career-board:k', 'not json');
  assert.equal(readMemory('k', storage), null);
});

test('DC22 (1): «Continua verso» goes to the first reachable node, a node opens its card with «Entra»', () => {
  const source = readFileSync(new URL('../src/career/board.tsx', import.meta.url), 'utf8');
  assert.match(source, /board\.points\.find\(point => point\.kind === 'nodo' && point\.state === 'disponibile'\)/);
  assert.match(source, />Continua verso \{nodo\(career, next\.id\)\.titolo\}</);
  assert.match(source, /const openPoint = \(point: BoardPoint\) => setCard\(\{kind: 'node', point\}\);/, 'no direct entry from a node');
  assert.match(source, /card\.point\.state === 'disponibile' &&\s*<button type="button" className="primary" disabled=\{busy\} onClick=\{\(\) => enter\(card\.point\.id\)\}>Entra<\/button>/);
  // The first reachable node in the board order is the one the prototype's button names, on every board of the traces.
  for (const {label, board, prototype} of boards()) {
    assert.equal(board.points.find(point => point.kind === 'nodo' && point.state === 'disponibile')?.id,
      prototype.punti.find(point => point.stato === 'disponibile' && point.tipo === 'nodo')?.id, label);
  }
});

test('DC22 (2): the controls that replace what is under the finger commit on the native click only', () => {
  // PressButton commits a touch on the pointer release with a synthetic click; the browser's own click follows and lands on whatever
  // replaced the button (node D: «Vinci», then the next choice). Scene panels, node buttons, «Continua verso» and «Entra» are native.
  const screens = readFileSync(new URL('../src/career/screens.tsx', import.meta.url), 'utf8');
  const panels = screens.slice(screens.indexOf('function Encounter'), screens.indexOf('function Progress'));
  assert.doesNotMatch(panels, /<PressButton/);
  // CA-0f F4 (DC32): «Gioca» and «Torna al tavolo» replace the simulated «Vinci» and «Perdi».
  assert.doesNotMatch(panels, />(Vinci|Perdi)</);
  for (const label of ['Gioca', 'Torna al tavolo', 'Nuovo giro', 'Ritenta']) assert.match(panels, new RegExp(`<button type="button"[^\n]*>${label}</button>`), label);
  assert.match(panels, /view\.opzioni\.map\(\(\{indice, opzione\}\) => <button type="button"/, 'choices');
  const board = readFileSync(new URL('../src/career/board.tsx', import.meta.url), 'utf8');
  assert.match(board, /<button type="button" className="career-board-node"/);
  assert.match(board, /<button type="button" className="primary" data-board-continue/);
});
