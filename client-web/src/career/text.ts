// CA-0g G2: the text that runs in the two-line dialogue window, ported from the prototype (prototipi/carriere/src/ui/testo.ts, Phases C and F;
// from here on the client owns it, proposal §6). A line arrives in pieces with the cuts on whoever listens (after «...»), in pages of two
// lines (the wraps measured by the browser), and may be interrupted. The model (stops, run, tap) is pure and tested; useText runs it in time.
import {useEffect, useRef, useState} from 'react';

export const CHARS_PER_SECOND = 45;   // speed 1; the cast multiplies it per character (Piera 0.3)
export const MIN_CUT = 700;           // ms: before this a tap on a cut waits, then goes on
export const LINES_PER_PAGE = 2;
const STEP = 33;

export type Listener = {chi: string; espressione: string};
/** Where the text stops: after a cut, at the start of a page (waiting for a tap) and at the end. `page`: where the next page starts. */
export type Stop = {pos: number; cut: boolean; page: number | null; end: boolean};

export function stops(text: string, withCuts: boolean, pageStarts: number[]): Stop[] {
  const out: Stop[] = [];
  if (withCuts) for (const match of text.matchAll(/\.\.\.(?=\s)/g)) out.push({pos: match.index + 3, cut: true, page: null, end: false});
  for (const page of pageStarts) {
    if (page <= 0 || page >= text.length) continue;
    const together = out.find(stop => stop.cut && stop.pos <= page && text.slice(stop.pos, page).trim() === '');
    if (together) together.page = page;
    else out.push({pos: page, cut: false, page, end: false});
  }
  out.sort((a, b) => a.pos - b.pos);
  out.push({pos: text.length, cut: false, page: null, end: true});
  return out;
}

/** Pages from the lines the browser drew: `lines[i]` is the line (0, 1, 2…) of the word starting at `starts[i]`. */
export function pages(starts: number[], lines: number[], perPage = LINES_PER_PAGE): number[] {
  const out = [0];
  let line = 0, first = 0;
  starts.forEach((pos, i) => {
    if (lines[i] === line) return;
    line = lines[i];
    if (line - first >= perPage) { out.push(pos); first = line; }
  });
  return out;
}

export type Run = {
  chars: number;          // characters written from the start of the line
  stop: number;           // index of the next stop
  start: number;          // where the page in view starts
  cut: number | null;     // when the cut in progress began
  cuts: number;           // cuts already done: they say who listens, in turn
  waiting: boolean;       // end of page: waits for a tap
  complete: boolean;
  interrupted: boolean;
};
export const begin = (text: string): Run =>
  ({chars: 0, stop: 0, start: 0, cut: null, cuts: 0, waiting: false, complete: !text, interrupted: false});

function arrive(run: Run, list: Stop[], now: number) {
  const stop = list[run.stop];
  run.chars = stop.pos;
  if (stop.end) run.complete = true;
  else if (stop.cut) run.cut = now;
  else run.waiting = true;
}
function leave(run: Run, list: Stop[]) {
  const stop = list[run.stop];
  if (stop.cut) run.cuts++;
  if (stop.page !== null) run.start = stop.page;
  run.cut = null; run.waiting = false; run.stop++;
}
const lastPieceStart = (list: Stop[]) => list.filter(stop => stop.cut).at(-1)?.pos ?? 0;

/** Writes up to `n` characters, never past the next stop. Says whether the line must be interrupted now. */
export function advance(run: Run, list: Stop[], n: number, now: number, interruptible = false): {interrupt: boolean} {
  if (run.complete || run.cut !== null || run.waiting) return {interrupt: false};
  const stop = list[run.stop];
  run.chars = Math.min(stop.pos, run.chars + n);
  const end = list.at(-1)!.pos, from = lastPieceStart(list);
  if (interruptible && !run.interrupted && run.stop === list.length - 1 && run.chars >= from + (end - from) * 0.5) {
    run.interrupted = true;
    return {interrupt: true};
  }
  if (run.chars >= stop.pos) arrive(run, list, now);
  return {interrupt: false};
}

/** The tap: while writing, completes to the next stop; on a cut, goes on after the minimum time; at the end of a page, turns it. */
export function tap(run: Run, list: Stop[], now: number): {used: boolean; wait?: number} {
  if (run.complete) return {used: false};
  if (run.cut !== null) {
    const left = MIN_CUT - (now - run.cut);
    if (left > 0) return {used: true, wait: left};
    leave(run, list);
    return {used: true};
  }
  if (run.waiting) { leave(run, list); return {used: true}; }
  arrive(run, list, now);
  return {used: true};
}

/** The text in view (from the page start to where it got) and the rest of the page, invisible, that keeps the wraps still. */
export function inView(text: string, run: Run, list: Stop[]) {
  const pageEnd = list.find(stop => stop.page !== null && stop.page > run.start)?.page ?? text.length;
  const end = run.complete ? pageEnd : run.chars;
  return {visible: text.slice(run.start, end).trimStart(), rest: text.slice(end, pageEnd)};
}

type Options = {speed: number; cuts?: Listener[]; interrupted?: boolean; onInterrupted?: () => void};

/** The model in time: a step every 33 ms, a timer for the minimum time of a cut. `pageStarts` comes from the measure of the drawing. */
export function useText(key: string, text: string, pageStarts: number[], options: Options) {
  const [, redraw] = useState(0);
  const run = useRef<Run>(begin(text));
  const timer = useRef<number | undefined>(undefined);
  const latest = useRef(options);
  latest.current = options;
  const withCuts = !!options.cuts?.length;
  const pagesKey = pageStarts.join(',');
  const list = useRef<Stop[]>(stops(text, withCuts, pageStarts));
  list.current = stops(text, withCuts, pageStarts);
  useEffect(() => {
    const current = run.current;
    if (current.complete || current.cut !== null || current.waiting) return;
    current.stop = Math.max(0, list.current.findIndex(stop => stop.pos >= current.chars));
    current.start = Math.max(0, ...pageStarts.filter(page => page <= current.chars));
    redraw(x => x + 1);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [pagesKey]);

  useEffect(() => {
    run.current = begin(text);
    redraw(x => x + 1);
    const perSecond = CHARS_PER_SECOND * (latest.current.speed || 1);
    const id = window.setInterval(() => {
      const current = run.current;
      if (current.complete || current.cut !== null || current.waiting) return;
      const {interrupt} = advance(current, list.current, perSecond * STEP / 1000, performance.now(), !!latest.current.interrupted);
      if (interrupt) { latest.current.onInterrupted?.(); return; }
      redraw(x => x + 1);
    }, STEP);
    return () => { window.clearInterval(id); window.clearTimeout(timer.current); timer.current = undefined; };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [key]);

  const current = run.current;
  const cuts = options.cuts ?? [];
  const {visible, rest} = inView(text, current, list.current);
  return {
    visible, rest,
    written: current.chars,
    complete: current.complete,
    writing: !current.complete && current.cut === null && !current.waiting,
    listener: current.cut !== null && cuts.length ? cuts[current.cuts % cuts.length] : null,
    inCut: current.cut !== null,
    pageEnd: current.waiting,
    tap: (): boolean => {
      const now = run.current;
      if (now.cut !== null && timer.current !== undefined) return true;
      const result = tap(now, list.current, performance.now());
      if (result.wait !== undefined) {
        timer.current = window.setTimeout(() => {
          timer.current = undefined; tap(run.current, list.current, performance.now()); redraw(n => n + 1);
        }, result.wait);
      }
      redraw(n => n + 1);
      return result.used;
    },
  };
}
