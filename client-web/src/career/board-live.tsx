// CA-0g G6: the living board. Two layers, as in the prototype (prototipi/carriere/src/ui/Bacheca.tsx, Phases G–K): below, the still felt
// with letters and notes and their filters; above, in a layer of its own, the strings, the pins, the highlighter and the pieces that move,
// so the movement never repaints the felt. One clock, which stops while a card or the legend is read and while the loose letter is held;
// with reduced motion nothing moves and everything is already in its final state. The motion itself is in board-motion.ts.
import React, {useEffect, useLayoutEffect, useMemo, useRef, useState} from 'react';
import {BoardDefs, DrawArrow, DrawHighlighter, DrawLetters, DrawNote, DrawPin, DrawStains, DrawStar, DrawString, stringPaths} from './board-drawing.tsx';
import {LETTER_WIDTH_EM, PIN_SCALE, boardPointBox, boardStains, hangingString, pinFor, pinSize, seededRandom, tearNote,
  type BoardComposition, type BoardLayout, type Letter, type PinTone, type Point} from './board-model.ts';
import {
  CORNER_DURATION, HIGHLIGHT_TIMES, STRING_STEP, STRING_TIMES, TEAR_TIMES, TIMES, FLIGHT, agitation, cornerLift, danglingString, findLetter,
  flyAt, flyDuration, flyPlan, flyTouched, inPlace, letterFall, movedString, nextCorner, noteDetach, onlyShortest, opening, openingTimes,
  readMemory, rhythm, stringAmplitude, stringTimes, stringsToRetake, swing, tailAngle, travel, tremble, writeMemory, type LooseLetter,
} from './board-motion.ts';

/** What the loose letter is doing. */
export type LetterPhase = 'wait' | 'tremble' | 'fall' | 'down' | 'drag' | 'refall' | 'back' | 'done';
type Home = {x: number; y: number; c: string; tone: Letter['tone']; rotation: number; fs: number; row: number; index: number};

// CA-0g G7 (DC36 (3)): the felt is drawn again only when what it shows changes, not when a card opens or closes.
const StillArt = React.memo(function StillArt({board, d, seed, showLegend, hidden, extraTones}: {board: BoardComposition; d: BoardLayout; seed: string; showLegend: boolean;
  hidden: {id: string; row: number; index: number} | null; extraTones: PinTone[]}) {
  const {w, h, fx, fy, fw, fh, p, fs} = d;
  const pinTones = [...new Set([...board.points.map(point => point.pin.tone), ...extraTones].filter(tone => tone !== 'here'))];
  const legend = showLegend ? d.legend : null;
  const ledge = seededRandom(`${seed}:cadute`);
  const fallen: Letter[] = [...board.points.flatMap(point => point.fallen ? [point.fallen] : []), {c: 'E', rotation: 96, dy: 0, tone: 'ochre'}];
  return <svg className="career-board-art" viewBox={`0 0 ${w} ${h}`} aria-hidden="true" focusable="false">
    <BoardDefs d={d} pinTones={pinTones}/>
    <rect x={fx} y={fy} width={fw} height={fh} fill="var(--board-felt)"/>
    <rect x={fx} y={fy} width={fw} height={fh} filter="url(#aloni)" opacity={0.5}/>
    <rect x={fx} y={fy} width={fw} height={fh} filter="url(#pelo)"/>
    <DrawStains stains={boardStains(`${seed}:sporco:${d.vertical ? 'v' : 'o'}`)} d={d}/>
    <rect x={fx} y={fy} width={fw} height={fh} fill="url(#scanalature)"/>
    <rect x={fx} y={fy} width={fw} height={fh} fill="url(#ombra-bordo)"/>
    <rect x={fx} y={fy} width={fw} height={fh} fill="none" stroke="var(--board-frame-shadow)" strokeWidth={3}/>
    {d.headingRows.map((row, i) => <DrawLetters key={i} letters={row} x={w / 2} y={d.headingY + i * p * 2} fs={d.headingSize} anchor="middle"/>)}
    <DrawLetters letters={board.subtitle} x={w / 2} y={d.subtitleY} fs={fs * 0.8} anchor="middle"/>
    <DrawLetters letters={board.endingsHeading} x={d.endingsHeadingX} y={d.endingsY} fs={fs * 0.9} anchor={d.vertical ? 'middle' : 'start'}/>
    {fallen.map((letter, i) => <DrawLetters key={i} letters={[letter]} x={fx + fw * (0.62 + i * 0.06 + ledge() * 0.03)} y={d.ledgeY} fs={fs * 0.9}/>)}
    {legend && <g transform={`translate(${legend.x} ${legend.y}) rotate(1.5)`}>
      <rect x={3} y={4} width={legend.w} height={legend.h} fill="var(--board-note-shadow)" filter="url(#sfoca)"/>
      <rect width={legend.w} height={legend.h} fill="var(--board-card-paper)"/>
      {legend.rows.map((row, i) => <text key={row} x={p * 0.6} y={p * (1.7 + i * 1.15)} fontSize={p * 0.82} className="career-board-legend-ink">{row}</text>)}
    </g>}
    {board.points.map(point => {
      const {x, y, anchor} = d.labels[point.id];
      const firstWidth = (point.title[0]?.length ?? 0) * LETTER_WIDTH_EM * fs;
      return <g key={point.id} data-board-drawing={point.id} data-state={point.state}>
        {point.note ? <DrawNote x={d.pos[point.id].x} y={d.noteY[point.id]} {...d.note} rotation={point.tilt} fs={p * 2}
          torn={point.state === 'escluso' ? point.id : undefined}/> : <>
          {point.kind === 'finale' && <DrawStar x={x - fs * 0.34} y={y - fs * 0.35} r={fs * 0.24}/>}
          {point.arrow && <DrawArrow x={x - (anchor === 'middle' ? firstWidth / 2 : 0) - fs * 0.8} y={y} fs={fs}/>}
          {point.title.map((row, i) => <DrawLetters key={i} letters={row} x={x} y={y + i * p * 2} anchor={anchor} row={`${point.id}:${i}`}
            hidden={hidden && hidden.id === point.id && hidden.row === i ? hidden.index : undefined}
            fs={point.kind === 'finale' ? fs * 0.9 : fs}/>)}
        </>}
      </g>;
    })}
  </svg>;
});

export type LiveBoardProps = {
  board: BoardComposition; d: BoardLayout; seed: string; memoryKey: string; run: number; seen: number; here: string | null;
  reduced: boolean; still: boolean; showLegend: boolean; bottom: number;
  /** Called with the number of letters put back so far, when one goes back in its place. */
  onPutBack: (count: number) => void;
};

/** The two layers of the board and the loose letter; the node buttons stay in board.tsx, above the moving layer. */
export function LiveBoard({board, d, seed, memoryKey, run, seen, here, reduced, still, showLegend, bottom, onPutBack}: LiveBoardProps) {
  const {p, fs, fx, fy, fw, fh} = d;
  const [start] = useState(() => opening(readMemory(memoryKey), board.points, here, seed, run, seen, reduced));
  const [letter] = useState<LooseLetter | null>(start.fallen ?? start.loose);
  const [phase, setPhase] = useState<LetterPhase>(start.fallen ? 'down' : start.loose ? (reduced ? 'down' : 'wait') : 'done');
  const [putBack, setPutBack] = useState(start.putBack);
  const [travelDone, setTravelDone] = useState(!start.from);
  const [notesDone, setNotesDone] = useState(!start.discovered.length);
  const [tearsDone, setTearsDone] = useState(!start.closed.length);
  const [plan] = useState(() => reduced ? null : flyPlan(`${seed}:${run}:${seen}`));
  const [squashed, setSquashed] = useState<Point | null>(null);
  const escape = useRef<{from: Point; t0: number} | null>(null);
  const flyHere = useRef<Point>({x: -1, y: -1});
  const times = openingTimes(start);

  // The memory changes at every passage: «sei qui», notes, fallen letter, letters put back.
  const down = letter && ['fall', 'down', 'drag', 'refall'].includes(phase) ? letter : null;
  const notes = board.points.filter(n => n.note).map(n => n.id).join(',');
  const closed = board.points.filter(n => n.note && n.state === 'escluso').map(n => n.id).join(',');
  useEffect(() => {
    writeMemory(memoryKey, {here, notes: notes ? notes.split(',') : [], fallen: down ? {id: down.id, k: down.k} : null, putBack,
      closed: closed ? closed.split(',') : [], run});
  }, [memoryKey, here, notes, down?.id, down?.k, putBack, closed, run]);

  // The place of the loose letter, measured on the still drawing of its row.
  const layer = useRef<SVGSVGElement>(null);
  const [home, setHome] = useState<Home | null>(null);
  const letterNode = letter ? board.points.find(n => n.id === letter.id) ?? null : null;
  const where = letterNode && letter ? findLetter(letterNode.title, letter.k) : null;
  useLayoutEffect(() => {
    if (!letterNode || !where) { setHome(null); return; }
    const text = layer.current?.parentElement?.querySelector<SVGTextElement>(`text[data-board-row="${letterNode.id}:${where.row}"]`);
    if (!text) return;
    const q = text.getStartPositionOfChar(where.index), l = letterNode.title[where.row][where.index];
    const next = {x: q.x, y: q.y, c: l.c, tone: l.tone, rotation: l.rotation, fs: Number(text.getAttribute('font-size')), row: where.row, index: where.index};
    setHome(x => x && x.x === next.x && x.y === next.y && x.fs === next.fs ? x : next);
  }, [letterNode?.id, where?.row, where?.index, d]);
  const ground: Point = useMemo(() => {
    const r = seededRandom(`${seed}:giu:${putBack}`);
    // Just above the row of buttons, where it can be picked up again (the bottom edge of the frame is under the buttons).
    const y = Math.min(d.ledgeY, fy + fh - bottom - p * 0.4);
    return d.vertical ? {x: fx + fw * (0.42 + r() * 0.12), y} : {x: fx + fw * (0.3 + r() * 0.2), y};
  }, [seed, putBack, fx, fy, fw, fh, d.vertical, d.ledgeY, bottom, p]);
  const spin = useMemo(() => 70 + seededRandom(`${seed}:gira:${putBack}`)() * 50, [seed, putBack]);

  const clock = useRef(0), knock = useRef<number | null>(null);
  const stopped = still || phase === 'drag';
  const stoppedRef = useRef(stopped);
  stoppedRef.current = stopped;
  const phaseRef = useRef({phase, start: 0});
  if (phaseRef.current.phase !== phase) phaseRef.current = {phase, start: clock.current};
  const dragged = useRef<Point | null>(null);
  const strings = useMemo(() => onlyShortest(board.links.filter(f => d.pos[f.from] && d.pos[f.to]).map(f => {
    const a = d.pos[f.from], b = d.pos[f.to], id = `${f.from}>${f.to}`, length = Math.hypot(b.x - a.x, b.y - a.y);
    return {id, kind: f.kind, a, length, hang: hangingString(a, b, f.kind), amplitude: stringAmplitude(f.kind, length), rhythm: rhythm(id),
      tail: rhythm(id + ':coda')};
  }), undefined, fw * 0.18), [board.links, d.pos, fw]);
  const retaken = useMemo(() => !travelDone && start.from && here && d.pos[here]
    ? stringsToRetake(board.links, here, start.from).filter(r => d.pos[r.link.from] && d.pos[r.link.to]) : [],
  [travelDone, start.from, here, board.links, d.pos]);
  const corners = useMemo(() => board.points.filter(n => n.note && d.noteY[n.id] !== undefined).map(n => ({
    transform: `translate(${d.pos[n.id].x} ${d.noteY[n.id]}) rotate(${n.tilt})`, w: d.note.w, h: d.note.h,
  })), [board.points, d.pos, d.noteY, d.note]);
  const touchFly = (event: React.PointerEvent) => {
    event.stopPropagation();
    if (!plan || escape.current || squashed) return;
    if (flyTouched(`${seed}:${run}:${seen}`) === 'away') {
      escape.current = {from: {x: (flyHere.current.x - fx) / fw, y: (flyHere.current.y - fy) / fh}, t0: clock.current};
      knock.current = clock.current;
    } else setSquashed({...flyHere.current});
  };

  useEffect(() => {
    if (reduced) return;
    const svg = layer.current;
    if (!svg) return;
    const cords = strings.map(f => {
      const e = svg.querySelector(`[data-board-string="${f.id}"]:not([data-dangling])`);
      return {f, cord: e ? [...e.querySelectorAll('.cord')] : [], shadow: e?.querySelector('.shadow') ?? null, tail: e?.querySelector('.tail') ?? null};
    }).filter(x => x.f.kind === 'arrotolata' ? x.tail : x.f.amplitude && x.cord.length);
    let frame = 0, before: number | null = null, lastStrings = -1, cornerK = 0;
    const corner = svg.querySelector('[data-corner]'), fly = svg.querySelector<SVGGElement>('[data-fly]');
    let notesTold = notesDone, travelTold = travelDone, tearsTold = tearsDone || !start.closed.length;
    const tick = (now: number) => {
      const dt = before === null ? 0 : Math.min(0.1, (now - before) / 1000);
      before = now;
      if (!stoppedRef.current) clock.current += dt;
      const t = clock.current;
      if (t - lastStrings >= STRING_STEP) {
        lastStrings = t;
        const shake = agitation(knock.current === null ? null : t - knock.current);
        for (const {f, cord, shadow, tail} of cords) {
          if (tail) { tail.setAttribute('transform', `rotate(${tailAngle(t, f.tail, shake).toFixed(2)} ${f.a.x} ${f.a.y})`); continue; }
          const q = stringPaths({points: movedString(f.hang.points, f.hang.lift, f.amplitude * shake * swing(t, f.rhythm)), lift: f.hang.lift});
          for (const x of cord) x.setAttribute('d', q.d);
          shadow?.setAttribute('d', q.shadow);
        }
      }
      if (!notesTold) for (const id of start.discovered) {
        const q = noteDetach(t - TIMES.note, d.ledgeY - d.noteY[id]);
        const e = svg.querySelector(`[data-detach="${id}"]`);
        e?.setAttribute('transform', `translate(0 ${q.dy.toFixed(1)}) rotate(${q.rotation.toFixed(1)} ${d.pos[id].x} ${d.pos[id].y})`);
        e?.setAttribute('opacity', q.opacity.toFixed(2));
      }
      if (!notesTold && t > TIMES.note + TIMES.noteDetach) { notesTold = true; setNotesDone(true); }
      if (!travelTold && start.from && here) {
        const tv = (t - times.travelStart) / TIMES.travelDuration, from = d.pos[start.from], to = d.pos[here];
        if (tv >= 0 && knock.current === null) knock.current = t;
        const q = tv < 0 ? {x: from.x, y: from.y, lift: 0, scale: 1} : travel(tv, from, to);
        svg.querySelector('[data-travel]')?.setAttribute('transform',
          `translate(${(q.x - to.x).toFixed(1)} ${(q.y - to.y).toFixed(1)}) translate(${to.x} ${to.y}) scale(${q.scale.toFixed(3)}) translate(${-to.x} ${-to.y})`);
        const shade = svg.querySelector('[data-travel-shadow]');
        shade?.setAttribute('transform', `translate(${(q.x - to.x + q.lift * 10).toFixed(1)} ${(q.y - to.y + q.lift * 14).toFixed(1)})`);
        shade?.setAttribute('opacity', (q.lift * 0.5).toFixed(2));
        const line = svg.querySelector('[data-travel-string]');
        line?.setAttribute('x2', q.x.toFixed(1)); line?.setAttribute('y2', q.y.toFixed(1));
        line?.setAttribute('opacity', tv < 0 ? '0' : '1');
        const st = stringTimes(times.travelStart), slip = Math.min(1, Math.max(0, (t - st.remove) / STRING_TIMES.slip));
        const old = svg.querySelector('[data-old-pin]');
        old?.setAttribute('transform', `translate(0 ${(-10 * slip).toFixed(1)})`);
        old?.setAttribute('opacity', (1 - slip).toFixed(2));
        const back = Math.min(1, Math.max(0, (t - st.retake) / STRING_TIMES.retake));
        for (const r of retaken) {
          const e = svg.querySelector(`[data-dangling="${r.link.from}>${r.link.to}"]`);
          if (!e) continue;
          if (!r.fixed) {
            e.setAttribute('transform', `translate(0 ${(40 * slip * (1 - back)).toFixed(1)})`);
            e.setAttribute('opacity', (back > 0 ? back : 1 - slip).toFixed(2));
            continue;
          }
          const fixed = d.pos[r.link[r.fixed]];
          const q2 = danglingString(fixed, d.pos[here], r.link.kind === 'tesa' ? 'tesa' : 'lenta', t - st.remove, st.retake - st.remove);
          const ordered = r.fixed === 'from' ? q2 : {points: [...q2.points].reverse(), lift: [...q2.lift].reverse()};
          const pc = stringPaths(ordered);
          e.querySelectorAll('.cord').forEach(x => x.setAttribute('d', pc.d));
          e.querySelector('.shadow')?.setAttribute('d', pc.shadow);
        }
        if (tv >= 1 && t >= st.retake + STRING_TIMES.retake) { travelTold = true; setTravelDone(true); }
      }
      if (!tearsTold) {
        for (const id of start.closed) {
          svg.querySelector(`[data-tearing="${id}"]`)?.querySelectorAll<SVGPathElement>('.piece').forEach((el, i) => {
            const q = noteDetach(t - TEAR_TIMES.start - i * TEAR_TIMES.gap, d.ledgeY - d.noteY[id]);
            const turn = (i % 2 ? -1 : 1) * q.rotation * 1.5;
            el.setAttribute('transform', `translate(0 ${q.dy.toFixed(1)}) rotate(${turn.toFixed(1)} ${el.dataset.cx} ${el.dataset.cy})`);
            el.setAttribute('opacity', q.opacity.toFixed(2));
          });
        }
        if (t > TEAR_TIMES.start + 2 * TEAR_TIMES.gap + TIMES.noteDetach) { tearsTold = true; setTearsDone(true); }
      }
      if (corners.length && corner) {
        while (t > nextCorner(seed, cornerK) + CORNER_DURATION) cornerK++;
        const up = cornerLift(t - nextCorner(seed, cornerK));
        const a = corners[Math.floor(seededRandom(`${seed}:quale-angolo:${cornerK}`)() * corners.length)];
        corner.setAttribute('display', up > 0.01 ? 'inline' : 'none');
        if (up > 0.01) {
          const s = up * p * 1.4, X = a.w / 2, Y = a.h;
          corner.setAttribute('transform', a.transform);
          corner.querySelector('.hole')?.setAttribute('d', `M${X - s},${Y} L${X},${Y - s} L${X},${Y} Z`);
          corner.querySelector('.flap')?.setAttribute('d', `M${X - s},${Y} L${X},${Y - s} L${X - s * 0.95},${Y - s * 0.95} Z`);
          corner.querySelector('.flap-shadow')?.setAttribute('d', `M${X - s},${Y} L${X},${Y - s} L${X - s * 0.8 + 3},${Y - s * 0.8 + 4} Z`);
        }
      }
      if (plan && fly) {
        const tm = t - plan.start;
        let q = flyAt(plan, tm);
        if (escape.current) {
          const u = Math.min(1, (t - escape.current.t0) / (FLIGHT * 0.5)), from = escape.current.from;
          q = {x: from.x + (plan.away.x - from.x) * u * u, y: from.y + (plan.away.y - from.y) * u * u, angle: q.angle, wings: 1, phase: u >= 1 ? 'gone' : 'leaving'};
        }
        const visible = q.phase !== 'before' && q.phase !== 'gone' && tm < flyDuration(plan) + 0.1;
        fly.setAttribute('display', visible ? 'inline' : 'none');
        if (visible) {
          const x = fx + q.x * fw, y = fy + q.y * fh;
          flyHere.current = {x, y};
          fly.setAttribute('transform', `translate(${x.toFixed(1)} ${y.toFixed(1)}) rotate(${q.angle.toFixed(1)})`);
          const wings = q.wings ? 0.35 + 0.65 * Math.abs(Math.sin(t * 90)) : 1;
          fly.querySelector('.wings')?.setAttribute('transform', `scale(${wings.toFixed(2)} 1)`);
          fly.dataset.phase = q.phase;
        }
      }
      const fl = phaseRef.current, e = svg.querySelector('[data-loose]');
      if (fl.phase === 'wait' && t > times.done + TIMES.loosen) setPhase('tremble');
      if (home && e) {
        const tf = t - fl.start, cx = home.x + home.fs * 0.2, cy = home.y - home.fs * 0.7;
        let transform = '';
        if (fl.phase === 'tremble') {
          transform = `rotate(${tremble(tf).toFixed(2)} ${cx} ${cy})`;
          if (tf >= TIMES.tremble) setPhase('fall');
        } else if (fl.phase === 'fall' || fl.phase === 'refall') {
          const from = fl.phase === 'fall' ? {x: home.x, y: home.y} : dragged.current ?? ground;
          const q = letterFall(tf, from, ground, spin);
          transform = `translate(${(q.x - home.x).toFixed(1)} ${(q.y - home.y).toFixed(1)}) rotate(${q.rotation.toFixed(1)} ${cx} ${cy})`;
          if (tf >= TIMES.fall) setPhase('down');
        } else if (fl.phase === 'back') {
          const from = dragged.current ?? ground, u = Math.min(1, tf / TIMES.back);
          transform = `translate(${((from.x - home.x) * (1 - u)).toFixed(1)} ${((from.y - home.y) * (1 - u)).toFixed(1)})`;
          if (u >= 1) setPhase('done');
        }
        if (transform) e.setAttribute('transform', transform);
      }
      frame = requestAnimationFrame(tick);
    };
    frame = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(frame);
  }, [reduced, strings, start, d, here, home, ground, spin, times.travelStart, times.done, corners, plan, squashed, tearsDone, retaken, seed]);

  // The loose letter on the ground: dragged back near its place it stays; elsewhere it falls again. From the keyboard, Enter puts it back.
  const pointAt = (event: React.PointerEvent) => {
    const r = layer.current!.getBoundingClientRect();
    return {x: event.clientX - r.left, y: event.clientY - r.top};
  };
  const grip = useRef<Point>({x: 0, y: 0});
  const groundTransform = home ? `translate(${(ground.x - home.x).toFixed(1)} ${(ground.y - home.y).toFixed(1)}) rotate(${spin.toFixed(1)} ${home.x + home.fs * 0.2} ${home.y - home.fs * 0.7})` : '';
  const putInPlace = () => {
    const n = putBack + 1;
    setPutBack(n);
    onPutBack(n);
    setPhase(reduced ? 'done' : 'back');
  };
  const take = (event: React.PointerEvent<HTMLButtonElement>) => {
    if (phase !== 'down' || !home || !event.isPrimary) return;
    event.preventDefault();
    event.currentTarget.setPointerCapture(event.pointerId);
    const q = pointAt(event);
    grip.current = {x: q.x - ground.x, y: q.y - ground.y};
    dragged.current = {...ground};
    setPhase('drag');
  };
  const move = (event: React.PointerEvent<HTMLButtonElement>) => {
    if (phase !== 'drag' || !home) return;
    const q = pointAt(event), l = {x: q.x - grip.current.x, y: q.y - grip.current.y};
    dragged.current = l;
    layer.current?.querySelector('[data-loose]')?.setAttribute('transform', `translate(${(l.x - home.x).toFixed(1)} ${(l.y - home.y).toFixed(1)})`);
  };
  const release = () => {
    if (phase !== 'drag' || !home || !dragged.current) return;
    if (inPlace(dragged.current, home, home.fs * 0.9)) putInPlace();
    else setPhase(reduced ? 'down' : 'refall');
  };

  const hiding = !!(letter && home && phase !== 'wait' && phase !== 'done');
  const hidden = useMemo(() => hiding && letter && home ? {id: letter.id, row: home.row, index: home.index} : null,
    [hiding, letter?.id, home?.row, home?.index]);
  const moving = home && letter && phase !== 'wait' && phase !== 'done';
  const inTravel = !travelDone && !!start.from && !!here;
  const newString = inTravel ? board.links.find(f => f.from === start.from && f.to === here) : undefined;
  const herePoint = here ? board.points.find(n => n.id === here) : undefined;
  const oldPin = inTravel && here ? pinFor(here, false) : null;
  const oldTone = oldPin?.tone;
  const extraTones = useMemo(() => oldTone ? [oldTone] : [], [oldTone]);
  const legend = showLegend ? d.legend : null;
  const grab = Math.max(22, (home?.fs ?? fs) * 0.7);

  return <>
    <StillArt board={board} d={d} seed={seed} showLegend={showLegend} hidden={hidden} extraTones={extraTones}/>
    <svg ref={layer} className="career-board-live" viewBox={`0 0 ${d.w} ${d.h}`} aria-hidden="true" focusable="false" data-letter={letter ? phase : 'none'}>
      {/* A touch on the felt shakes the strings a little. */}
      <rect x={fx} y={fy} width={fw} height={fh} fill="transparent" pointerEvents="all" onPointerDown={() => { knock.current = clock.current; }}/>
      {!notesDone && start.discovered.map(id => {
        const n = board.points.find(x => x.id === id)!;
        return <g key={`detach-${id}`} data-detach={id}><DrawNote x={d.pos[id].x} y={d.noteY[id]} {...d.note} rotation={n.tilt} fs={p * 2}/></g>;
      })}
      {!tearsDone && start.closed.map(id => {
        const n = board.points.find(x => x.id === id);
        if (!n) return null;
        return <g key={`tear-${id}`} data-tearing={id} transform={`translate(${d.pos[id].x} ${d.noteY[id]}) rotate(${n.tilt})`}>
          {tearNote(id, d.note.w, d.note.h).pieces.map((piece, i) => {
            const cx = piece.reduce((a, q) => a + q.x, 0) / piece.length, cy = piece.reduce((a, q) => a + q.y, 0) / piece.length;
            return <path key={i} className="piece" data-cx={cx.toFixed(1)} data-cy={cy.toFixed(1)} fill="url(#carta-postit)"
              stroke="var(--board-note-fold)" strokeWidth={0.6} d={'M' + piece.map(q => `${q.x.toFixed(1)},${q.y.toFixed(1)}`).join(' L') + ' Z'}/>;
          })}
        </g>;
      })}
      {corners.length > 0 && <g data-corner display="none">
        <path className="hole" fill="var(--board-felt)"/>
        <path className="flap-shadow" fill="var(--board-corner-shadow)" filter="url(#sfoca-poco)"/>
        <path className="flap" fill="var(--board-note-back)" stroke="var(--board-note-edge)" strokeWidth={0.6}/>
      </g>}
      {moving && <text data-loose x={home.x} y={home.y} fontSize={home.fs} className="career-board-letters" filter="url(#plastica)"
        fill={`var(--board-letter-${home.tone})`} transform={phase === 'down' ? groundTransform : undefined}>
        <tspan rotate={home.rotation.toFixed(2)}>{home.c}</tspan>
      </text>}
      {herePoint && <DrawHighlighter id={herePoint.id} box={boardPointBox(herePoint, d, 0)} pitch={p}
        delay={times.highlight} trace={reduced ? 0 : HIGHLIGHT_TIMES.trace}/>}
      {board.links.filter(f => f !== newString && !retaken.some(r => r.link === f)).map(f =>
        <DrawString key={`${f.from}>${f.to}`} id={`${f.from}>${f.to}`} a={d.pos[f.from]} b={d.pos[f.to]} kind={f.kind} defeat={f.defeat}/>)}
      {retaken.map(({link: f}) => <g key={`dangling-${f.from}>${f.to}`} data-dangling={`${f.from}>${f.to}`}>
        <DrawString id={`${f.from}>${f.to}`} seed={f.kind === 'arrotolata' ? `coda:${f.from}>${f.to}` : undefined} a={d.pos[f.from]} b={d.pos[f.to]}
          kind={f.kind} defeat={f.defeat}/>
      </g>)}
      {board.points.filter(n => !(inTravel && n.id === here)).map(point =>
        <DrawPin key={point.id} id={point.id} anchor={d.pos[point.id]} size={d.pinSide[point.id]} pin={point.pin}/>)}
      {oldPin && here && <g data-old-pin><DrawPin anchor={d.pos[here]} size={pinSize(p, d.vertical, false) * PIN_SCALE[oldPin.shape]} pin={oldPin}/></g>}
      {inTravel && herePoint && start.from && <g>
        {newString && <line data-travel-string data-board-string={`${newString.from}>${newString.to}`} x1={d.pos[start.from].x} y1={d.pos[start.from].y}
          x2={d.pos[start.from].x} y2={d.pos[start.from].y} stroke={newString.defeat ? 'var(--board-twine-defeat)' : 'var(--board-twine)'}
          strokeWidth={1.8} strokeDasharray="3 1.2" opacity={0}/>}
        <ellipse data-travel-shadow cx={d.pos[herePoint.id].x} cy={d.pos[herePoint.id].y} rx={d.pinSide[herePoint.id] * 0.2}
          ry={d.pinSide[herePoint.id] * 0.14} fill="var(--board-travel-shadow)" filter="url(#sfoca-poco)" opacity={0}/>
        <g data-travel><DrawPin id={herePoint.id} anchor={d.pos[herePoint.id]} size={d.pinSide[herePoint.id]} pin={herePoint.pin}/></g>
      </g>}
      {legend && <DrawPin anchor={{x: legend.x + legend.w / 2, y: legend.y + p * 0.5}} size={pinSize(p, false, false)}
        pin={{shape: 'ottone', tone: 'yellow', tilt: 0}}/>}
      {plan && !squashed && <g data-fly display="none">
        <g transform="scale(1.4)">
          <ellipse cx={1.5} cy={2.5} rx={p * 0.22} ry={p * 0.32} fill="var(--board-fly-shadow)" filter="url(#sfoca-poco)"/>
          <g className="wings" opacity={0.55}>
            <ellipse cx={-p * 0.22} cy={p * 0.05} rx={p * 0.2} ry={p * 0.34} fill="var(--board-fly-wing)" transform={`rotate(-25 ${-p * 0.22} ${p * 0.05})`}/>
            <ellipse cx={p * 0.22} cy={p * 0.05} rx={p * 0.2} ry={p * 0.34} fill="var(--board-fly-wing)" transform={`rotate(25 ${p * 0.22} ${p * 0.05})`}/>
          </g>
          <ellipse cx={0} cy={p * 0.08} rx={p * 0.13} ry={p * 0.27} fill="var(--board-fly-body)"/>
          <circle cx={0} cy={-p * 0.22} r={p * 0.11} fill="var(--board-fly-head)"/>
          <circle cx={-p * 0.06} cy={-p * 0.25} r={p * 0.05} fill="var(--board-fly-eye)"/>
          <circle cx={p * 0.06} cy={-p * 0.25} r={p * 0.05} fill="var(--board-fly-eye)"/>
        </g>
        <circle cx={0} cy={0} r={Math.max(22, p * 1.2)} fill="transparent" pointerEvents="all" onPointerDown={touchFly}/>
      </g>}
      {squashed && <g className="career-board-squashed" transform={`translate(${squashed.x} ${squashed.y})`}>
        <ellipse rx={p * 0.28} ry={p * 0.2} fill="var(--board-fly-body)" opacity={0.8}/>
        <ellipse cx={p * 0.2} cy={p * 0.1} rx={p * 0.12} ry={p * 0.06} fill="var(--board-fly-squash)" opacity={0.6}/>
      </g>}
    </svg>
    {moving && (phase === 'down' || phase === 'drag') && <button type="button" className="career-board-loose" data-phase={phase}
      aria-label="Rimetti la lettera al suo posto" style={{left: ground.x + home.fs * 0.2 - grab, top: ground.y - home.fs * 0.35 - grab, width: grab * 2, height: grab * 2}}
      onPointerDown={take} onPointerMove={move} onPointerUp={release} onPointerCancel={release}
      // A click from the keyboard (or an assistive technology) has no pointer: it puts the letter back without dragging.
      onClick={event => { if (event.detail === 0 && phase === 'down') putInPlace(); }}/>}
  </>;
}
