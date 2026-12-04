import type {Cast} from '../../../tools/carriere/src/formato.ts';
import {vista, type Evento, type Stato, type Vista} from '../../../tools/carriere/src/gioco/motore.ts';
import {isRecord, sceneCast, type BuiltPackage, type CareerPackage} from './package-reader.ts';

/**
 * CA-0f F4 (DC31, DC32): the career source is the server (docs/api.md, «Carriere»). The client sends actions with the revision it last
 * received and draws the screen from the package of its build and the saved state; the outcome of a match is never the client's: the
 * server reads it and pushes the new state. There is no local save and no simulated match.
 */
export type CareerAction =
  | {type: 'newRun' | 'advance' | 'skip' | 'retry' | 'play'}
  | {type: 'enter' | 'choosePlayer' | 'chooseChainPlayer' | 'achievement'; id: string}
  | {type: 'choose'; index: number};

/** The last match of the career (`partita` of the state): in progress, or ended with its outcome. */
export type CareerMatch = {gameId: string; inProgress: boolean; outcome?: string; valid?: boolean};

export type CareerSnapshot = {
  package: CareerPackage;
  cast: Cast;
  state: Stato;
  view: Vista;
  events: Evento[];
  revision: number;
  match: CareerMatch | null;
  /** Why the snapshot comes from a reopening instead of the action asked for (conflict, match in progress, no answer). */
  notice?: string;
};

export type CareerEntry = {id: string; title: string; playable: boolean; reason?: string};

export type CareerSource = {
  list(): Promise<CareerEntry[]>;
  open(id: string): Promise<CareerSnapshot>;
  act(id: string, action: CareerAction): Promise<CareerSnapshot>;
  /** States the server pushes by itself (the end of a match); returns the unsubscribe. */
  watch(listener: (snapshot: CareerSnapshot) => void): () => void;
  /** Back to the table of the career's match. */
  table(gameId: string): void;
  close(): void;
};

/** What the session offers the careers: its STOMP link (one per account) and the way to the table of a match. */
export type CareerChannel = {
  subscribe(destination: string, handler: (body: string) => void): Promise<() => void>;
  send(destination: string, body: string): void;
  play(gameId: string): void;
};

/** An error of the server (`errore.codice`) or of the client: `connessione`, `timeout`, `versione`. */
export class CareerError extends Error {
  readonly code: string;
  constructor(code: string, message: string) { super(message); this.code = code; }
}

export type CareerTimers = {set(fn: () => void, ms: number): unknown; clear(id: unknown): void};
const browserTimers: CareerTimers = {
  set: (fn, ms) => globalThis.setTimeout(fn, ms),
  clear: id => globalThis.clearTimeout(id as ReturnType<typeof setTimeout>),
};

const ANSWER_TIMEOUT = 5000;
export const REOPENED = {
  conflict: 'Ripreso dallo stato salvato sul server.',
  playing: 'La partita di questa carriera è ancora in corso.',
  silent: 'Il server non aveva risposto: ripreso dallo stato salvato.',
} as const;
const UNAVAILABLE = 'Carriera non disponibile su questo server.';

/** The actions of docs/api.md: the client has neither `vinci` nor `perdi`. */
export function serverAction(action: CareerAction): Record<string, unknown> {
  switch (action.type) {
    case 'newRun': return {tipo: 'nuovoGiro'};
    case 'advance': return {tipo: 'avanti'};
    case 'skip': return {tipo: 'salta'};
    case 'retry': return {tipo: 'ritenta'};
    case 'play': return {tipo: 'gioca'};
    case 'enter': return {tipo: 'entra', nodo: action.id};
    case 'choosePlayer': return {tipo: 'scegliGiocatore', chi: action.id};
    case 'chooseChainPlayer': return {tipo: 'scegliCatena', chi: action.id};
    case 'achievement': return {tipo: 'achievement', id: action.id};
    case 'choose': return {tipo: 'scegli', indice: action.index};
  }
}

/** What the encounter panel offers: choose who plays, «Gioca», or the match in progress (never «Gioca» while it is). */
export function encounterStep(snapshot: CareerSnapshot): 'choose' | 'play' | 'playing' | null {
  const {view, match} = snapshot;
  if (view.tipo !== 'partita' && view.tipo !== 'catena') return null;
  if (match?.inProgress) return 'playing';
  return (view.tipo === 'catena' ? view.scelto : view.giocatore) ? 'play' : 'choose';
}

/** DC33: the question «Ricomincia la carriera» asks when the run is not finished. */
export const RESTART_QUESTION = 'Ricominciare la carriera dall’inizio? Il giro in corso si perde; i progressi restano.';

/**
 * DC33, «Ricomincia la carriera» on the board: a new run from the start (`nuovoGiro`, the account stays), also in the middle of a run but
 * only after `confirm` says yes; a finished run asks nothing. Never during a match: the server would answer `in-partita`.
 */
export function restartAction(snapshot: CareerSnapshot, confirm: (question: string) => boolean): CareerAction | null {
  if (snapshot.match?.inProgress) return null;
  if (!snapshot.state.giro.fine && !confirm(RESTART_QUESTION)) return null;
  return {type: 'newRun'};
}

function matchOf(raw: unknown): CareerMatch | null {
  if (!isRecord(raw) || typeof raw.gameId !== 'string') return null;
  return {gameId: raw.gameId, inProgress: raw.inCorso === true,
    ...(typeof raw.esito === 'string' ? {outcome: raw.esito} : {}), ...(typeof raw.valida === 'boolean' ? {valid: raw.valida} : {})};
}

type Pending = {
  kind: 'list' | 'open' | 'act';
  career?: string;
  sent?: number;
  resolve(value: unknown): void;
  reject(error: unknown): void;
  timer: unknown;
};

export function serverCareerSource(channel: CareerChannel | null, packages: readonly BuiltPackage[],
  timers: CareerTimers = browserTimers, timeout = ANSWER_TIMEOUT): CareerSource {
  const latest = new Map<string, CareerSnapshot>();
  const unanswered = new Set<string>();
  const listeners = new Set<(snapshot: CareerSnapshot) => void>();
  let pending: Pending | null = null;
  let queue: Promise<unknown> = Promise.resolve();
  let subscriptions: Promise<(() => void)[]> | null = null;
  let closed = false;

  const built = (id: string) => packages.find(entry => entry.package.id === id);
  const settle = (fn: (p: Pending) => void) => {
    const current = pending;
    if (!current) return;
    pending = null;
    timers.clear(current.timer);
    fn(current);
  };

  function snapshotOf(message: Record<string, unknown>): CareerSnapshot {
    const entry = built(String(message.carriera));
    if (!entry) throw new CareerError('non-disponibile', UNAVAILABLE);
    if (message.versione !== entry.package.versione || message.impronta !== entry.impronta) {
      throw new CareerError('versione', 'Questa pagina ha un’altra versione della carriera: ricaricala.');
    }
    if (!Number.isSafeInteger(message.revision) || !isRecord(message.stato)) throw new CareerError('errore', 'Risposta del server non valida.');
    const state = message.stato as Stato;
    let view: Vista;
    try { view = vista(entry.package.carriera, state); } catch { throw new CareerError('errore', 'Risposta del server non valida.'); }
    return {package: entry.package, cast: sceneCast, state, view, events: Array.isArray(message.eventi) ? message.eventi as Evento[] : [],
      revision: message.revision as number, match: matchOf(message.partita)};
  }

  function onState(body: string) {
    let message: unknown;
    try { message = JSON.parse(body); } catch { return; }
    if (!isRecord(message) || typeof message.carriera !== 'string') return;
    const id = message.carriera;
    const mine = pending && pending.kind !== 'list' && pending.career === id ? pending : null;
    const failure = message.errore;
    if (isRecord(failure)) {
      const code = String(failure.codice ?? 'errore'), reason = String(failure.motivo ?? code);
      if (mine) settle(p => p.reject(new CareerError(code, reason)));
      return;
    }
    let snapshot: CareerSnapshot;
    try { snapshot = snapshotOf(message); } catch (error) { if (mine) settle(p => p.reject(error)); return; }
    const known = latest.get(id);
    // Answers carry no request id: a state not newer than the one shown is stale (an open answered after the pushed outcome).
    if (known && snapshot.revision <= known.revision) {
      if (mine?.kind === 'open') settle(p => p.resolve(known));
      return;
    }
    latest.set(id, snapshot);
    if (mine && (mine.kind === 'open' || snapshot.revision > (mine.sent ?? 0))) settle(p => p.resolve(snapshot));
    else listeners.forEach(listener => listener(snapshot));
  }

  function onList(body: string) {
    let message: unknown;
    try { message = JSON.parse(body); } catch { return; }
    if (!Array.isArray(message) || pending?.kind !== 'list') return;
    const entries = message.filter(isRecord).flatMap(item => {
      const entry = built(String(item.id));
      if (!entry) return [];
      return [{id: entry.package.id, title: entry.package.carriera.titolo, playable: item.giocabile === true,
        ...(typeof item.motivo === 'string' ? {reason: item.motivo} : {})}];
    });
    settle(p => p.resolve(entries));
  }

  function request<T>(kind: Pending['kind'], destination: string, body: string, career?: string, sent?: number): Promise<T> {
    const run = async () => {
      if (closed || !channel) throw new CareerError('connessione', 'Connessione con il server non disponibile.');
      subscriptions ??= Promise.all([channel.subscribe('/user/queue/career/list', onList), channel.subscribe('/user/queue/career/state', onState)]);
      try { await subscriptions; } catch { subscriptions = null; throw new CareerError('connessione', 'Il server non ha confermato le sottoscrizioni.'); }
      return new Promise<T>((resolve, reject) => {
        const timer = timers.set(() => settle(p => {
          if (career) unanswered.add(career);
          p.reject(new CareerError('timeout', 'Il server non ha risposto. Riprova.'));
        }), timeout);
        pending = {kind, career, sent, resolve: resolve as (value: unknown) => void, reject, timer};
        try { channel.send(destination, body); } catch { settle(p => p.reject(new CareerError('connessione', 'Connessione con il server interrotta.'))); }
      });
    };
    const next = queue.then(run, run);
    queue = next.catch(() => undefined);
    return next;
  }

  const open = (id: string) => {
    unanswered.delete(id);
    return request<CareerSnapshot>('open', `/app/career/${id}/open`, '', id);
  };
  const reopen = (id: string, notice: string) => open(id).then(snapshot => ({...snapshot, notice}));

  return {
    list: () => request<CareerEntry[]>('list', '/app/career/list', ''),
    open: id => built(id) ? open(id) : Promise.reject(new CareerError('non-disponibile', UNAVAILABLE)),
    async act(id, action) {
      // After a request with no answer the saved state is unknown: reopen instead of acting on a screen that may be old.
      if (unanswered.has(id)) return reopen(id, REOPENED.silent);
      const known = latest.get(id);
      if (!known) throw new CareerError('non-aperta', 'Apri la carriera prima di continuare.');
      try {
        return await request<CareerSnapshot>('act', `/app/career/${id}/act`, JSON.stringify({revision: known.revision, azione: serverAction(action)}),
          id, known.revision);
      } catch (error) {
        if (error instanceof CareerError && error.code === 'conflitto') return reopen(id, REOPENED.conflict);
        if (error instanceof CareerError && error.code === 'in-partita') return reopen(id, REOPENED.playing);
        throw error;
      }
    },
    watch(listener) { listeners.add(listener); return () => { listeners.delete(listener); }; },
    table(gameId) { channel?.play(gameId); },
    close() {
      closed = true;
      settle(p => p.reject(new CareerError('connessione', 'Carriera chiusa.')));
      listeners.clear();
      void subscriptions?.then(unsubs => unsubs.forEach(unsub => unsub()), () => {});
    },
  };
}
