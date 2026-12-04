import type {Account, Card, ComLevel, ResumeState, View, CharacterCard, Presence, FfaEntry, UserGuiDeck} from './contracts.ts';
import type {Connector, Link} from './net/link.ts';
import {Model} from './model.ts';
import {serverMessage} from './deck.ts';
import {refusal} from './refusals.ts';
import {entryOf} from './annex.ts';
import type {CareerChannel} from './career/source.ts';

export type Phase = 'login' | 'connecting' | 'hub' | 'queue' | 'game' | 'lost';
export type Mode = 'quick/1vCom' | 'quick/1v1' | 'quick/ffa' | 'open/1vCom';
/** SB-29 (R01 2.1, D190): the starter categories of the set document, with the label shown; the quick joins send the id in the STOMP header `category`. */
export const CATEGORIES: {id: string; label: string}[] = [{id: 'base', label: 'Base'}, {id: 'avanzato', label: 'Avanzato'}];
export const DEFAULT_CATEGORY = 'base';
export const isQuick = (mode: Mode) => mode.startsWith('quick/');
/** SB-30a (D203), SB-30b V3 (R01 and R03 2.4, D234): the level is a session choice, sent only by the two duels against the computer. */
export type {ComLevel};
export const LEVELS: {id: ComLevel; label: string}[] = [{id: 'FACILE', label: 'Facile'}, {id: 'NORMALE', label: 'Normale'},
  {id: 'DIFFICILE', label: 'Difficile'}, {id: 'MAESTRO', label: 'Maestro'}];
export const isVsComputer = (mode: Mode) => mode === 'quick/1vCom' || mode === 'open/1vCom';
const FFA_SEATS = 5;
export type Trace = {at: number; channel: string; body: string};
export type Timers = {set(fn: () => void, ms: number): number; clear(id: number): void};
export const browserTimers: Timers = {set: (fn, ms) => globalThis.setTimeout(fn, ms) as unknown as number, clear: id => globalThis.clearTimeout(id)};
const PROFILE_TIMEOUT = 10000, VIEW_TIMEOUT = 5000, ACK_TIMEOUT = 5000;

/**
 * Application flow over the server protocol: login, hub, quick queues (1vCom, 1v1, FFA), open 1vCom with a saved
 * deck, deck save/delete, game, outcome, rejoin.
 * Authoritative state comes only from private views; the topics update/move are just a signal
 * to request the private view again. Nothing is ever resent automatically after a drop.
 */
export class Session {
  phase: Phase = 'login';
  user = '';
  account: Account | null = null;
  model: Model | null = null;
  gameId: string | null = null;
  error = '';
  notice = '';
  receipt: ResumeState | null = null;
  /** Queue being waited on, or null; `mode` is the last one joined ("new game" repeats it, D11). */
  queued: Mode | null = null;
  mode: Mode | null = null;
  /** Saved deck of the last open join ("new game" repeats it). */
  openDeck: string | null = null;
  /** A deck save or delete waiting for the new account/data (or account/error). */
  deckBusy = false;
  leavingQueue = false;
  /** Public FFA queue list in join order (humans and computers); `starting` once "start now" is sent. */
  ffaQueue: FfaEntry[] = [];
  starting = false;
  presence: Presence[] = [];
  readonly trace: Trace[] = [];
  private password = '';
  /** Not private only for the careers block at the end of this file (CA-0f F4). */
  link: Link | null = null;
  generation = 0;
  private gameSubs: (() => void)[] = [];
  private queueSubs: (() => void)[] = [];
  private queueToken = 0;
  private joined = false;
  private viewInFlight = 0;
  private viewAgain = false;
  private leaving = false;
  private deckReply: ((error: string | null) => void) | null = null;
  private listeners = new Set<() => void>();
  private readonly connector: Connector;
  private readonly timers: Timers;
  // CA-0f F4 (DC32 (1)): the careers' members, present only with the careers switch on (block at the end of the file); `declare` emits nothing.
  /** The session's link for the career source, or null without a connection. */
  declare careerChannel?: () => CareerChannel | null;
  /** The table of the career match `gameId`, from the career scene. */
  declare playCareer?: (gameId: string) => void;
  /** Set by main.tsx: the page is a career's, so a game resumed there is that career's (a reload in the middle of a match). */
  declare careerReturn?: () => boolean;
  declare careerGame?: string | null;
  constructor(connector: Connector, timers: Timers = browserTimers) { this.connector = connector; this.timers = timers; }

  subscribe(fn: () => void) { this.listeners.add(fn); return () => { this.listeners.delete(fn); }; }
  private emit() { this.listeners.forEach(fn => fn()); }
  private log(channel: string, body: string) { this.trace.push({at: Date.now(), channel, body}); if (this.trace.length > 200) this.trace.shift(); }
  get catalog(): Card[] { return this.account?.collection?.cards ?? []; }
  // Starting resources per character binding: the reference of the resource indicators (O4).
  get characters(): CharacterCard[] { return this.account?.collection?.characters ?? []; }
  get connected() { return !!this.link; }
  /** Values an error report must never carry (D14): the account name and its password. */
  secrets() { return [this.user, this.password]; }

  async login(user: string, password: string) {
    if (this.phase !== 'login' && this.phase !== 'lost') return;
    this.error = ''; this.notice = ''; this.phase = 'connecting'; this.emit();
    let valid = false;
    try { valid = await this.connector.validate(user, password); }
    catch { return this.fail('Server non raggiungibile. Riprova tra poco.'); }
    if (!valid) return this.fail('Credenziali errate, oppure l’account è già collegato altrove.');
    this.user = user; this.password = password;
    await this.open();
  }

  /** Explicit rejoin after a drop: same account, subscribe then resume; the old choice is never resent. */
  async rejoin() {
    if (this.phase !== 'lost' || !this.user) return;
    this.error = ''; this.phase = 'connecting'; this.emit();
    let valid = false;
    try { valid = await this.connector.validate(this.user, this.password); } catch { valid = false; }
    if (!valid) { this.phase = 'lost'; this.error = 'Rientro non riuscito. Riprova: il termine di 30 secondi non si sposta.'; this.emit(); return; }
    await this.open();
  }

  private fail(message: string) { this.phase = this.user && this.model ? 'lost' : 'login'; this.error = message; this.emit(); }

  private async open() {
    const generation = ++this.generation;
    let link: Link;
    try { link = await this.connector.connect(this.user, this.password, () => this.dropped(generation)); }
    catch { if (generation === this.generation) this.fail('Connessione non riuscita.'); return; }
    if (generation !== this.generation) { link.close(); return; }
    this.link = link;
    const guard = (fn: (body: string) => void, channel: string) => (body: string) => { if (generation === this.generation) { this.log(channel, body); fn(body); } };
    // The login resume is applied once: a later account/data (deck save, refresh) only updates the profile.
    let resume: ResumeState | undefined, profile = false, applied = false;
    const settle = () => { if (applied || resume === undefined || !profile) return; applied = true; this.timers.clear(timer); this.applyResume(resume); };
    const timer = this.timers.set(() => { if (generation === this.generation && !(profile && resume)) this.close('Profilo non disponibile: accesso annullato.'); }, PROFILE_TIMEOUT);
    try {
      await Promise.all([
        link.subscribe('/user/queue/session/resume', guard(body => { resume = JSON.parse(body); settle(); }, 'resume')),
        link.subscribe('/user/queue/game/error', guard(body => this.queueFailed(body), 'game/error')),
        link.subscribe('/user/queue/account/error', guard(body => { if (!profile) this.close('Profilo non disponibile. Riprova.'); else if (this.deckReply) this.deckDone(serverMessage(body)); else { this.error = serverMessage(body); this.emit(); } }, 'account/error')),
        link.subscribe('/user/queue/account/data', guard(body => { this.account = JSON.parse(body); profile = true; settle(); if (this.deckReply) this.deckDone(null); else if (applied) this.emit(); }, 'account/data')),
        link.subscribe('/topic/connections/users', guard(body => { this.presence = JSON.parse(body); this.emit(); }, 'users'))
      ]);
    } catch { if (generation === this.generation) this.close('Il server non ha confermato le sottoscrizioni.'); return; }
    if (generation !== this.generation) return;
    link.send('/app/session/resume');
    link.send(`/app/user/${this.user}/account`);
    link.send('/app/connections/users/tell/me');
  }

  private applyResume(state: ResumeState) {
    if (state.status !== 'none' && state.archived && state.outcome && !state.view) {
      // Restart receipt: no view, no subscription or command on the old gameId.
      this.dropGame(); this.receipt = state; this.phase = 'hub'; this.emit(); return;
    }
    if (state.status === 'none' || !state.gameId || !state.view) {
      if (this.model) this.notice = 'La partita precedente non è più attiva sul server.';
      this.dropGame(); this.phase = 'hub'; this.emit(); return;
    }
    if (this.model && this.model.view.gameId === state.gameId) {
      this.model.receive(state.view, this.model.generation, false, true);
      this.notice = state.view.pendingMove ? 'Rientro riuscito. La mossa già inviata resta in attesa.' : 'Rientro riuscito.';
    } else { this.model = new Model(state.view, this.user); this.notice = 'Rientro nella partita in corso.'; }
    this.gameId = state.gameId; this.phase = 'game'; this.emit();
    if (state.status === 'resumed' && !state.view.over) void this.attach(state.gameId, false);
  }

  get decks(): UserGuiDeck[] { return this.account?.decks ?? []; }
  /** Hub messages belong to the tab that produced them: switching tab clears them (not the restart receipt). */
  clearMessages() { if (!this.error && !this.notice) return; this.error = ''; this.notice = ''; this.emit(); }

  /** Save (or overwrite, same deckId) and wait for the refreshed profile: null on success, else the reason. */
  saveDeck(deck: UserGuiDeck) { return this.deckRequest(`/app/user/${this.user}/deck`, deck); }
  /** Delete by deckId; the profile without the deck confirms it. */
  deleteDeck(deck: UserGuiDeck) { return this.deckRequest(`/app/user/${this.user}/deck/delete`, deck); }

  private deckRequest(destination: string, deck: UserGuiDeck): Promise<string | null> {
    if (!this.link || this.phase !== 'hub' || this.deckBusy) return Promise.resolve('Operazione non disponibile adesso.');
    const generation = this.generation;
    this.deckBusy = true; this.error = ''; this.emit();
    return new Promise(resolve => {
      const timer = this.timers.set(() => { if (generation === this.generation) this.deckDone('Il server non ha risposto. Ricarica il profilo prima di riprovare.'); }, ACK_TIMEOUT);
      this.deckReply = error => { this.timers.clear(timer); resolve(error); };
      this.link!.send(destination, JSON.stringify(deck));
    });
  }
  private deckDone(error: string | null) { const reply = this.deckReply; this.deckReply = null; this.deckBusy = false; reply?.(error); this.emit(); }

  /** The starter category of the quick modes, kept for the whole session ("new game" repeats it); the client always sends it. */
  category = DEFAULT_CATEGORY;
  setCategory(category: string) { if (CATEGORIES.some(c => c.id === category) && category !== this.category) { this.category = category; this.emit(); } }

  level: ComLevel = 'NORMALE';
  setLevel(level: string) { if (LEVELS.some(l => l.id === level) && level !== this.level) { this.level = level as ComLevel; this.emit(); } }

  join(mode: Mode, deckId: string | null = this.openDeck, category: string = this.category) {
    if (this.phase !== 'hub' || !this.link || (mode === 'open/1vCom' && !deckId)) return;
    if (isQuick(mode)) this.category = category;
    const link = this.link, generation = this.generation, token = ++this.queueToken, level = this.level;
    const stale = () => generation !== this.generation || token !== this.queueToken;
    if (mode === 'open/1vCom') this.openDeck = deckId;
    this.error = ''; this.notice = ''; this.receipt = null; this.phase = 'queue'; this.queued = mode; this.mode = mode; this.joined = false; this.leavingQueue = false; this.ffaQueue = []; this.starting = false; this.emit();
    const subscriptions = [link.subscribe(`/user/queue/game/${mode}/ready`, body => {
      if (stale() || this.phase !== 'queue') return;
      this.log(`${mode}/ready`, body); this.clearQueue(); this.queued = null; this.leavingQueue = false; void this.attach(body, true);
    })];
    // The FFA list is public: every join, computer, leave or start republishes it to everyone listening.
    // Open: missing decks (or a game still to resume) use this channel; level refusals use the shared game/error (D207).
    if (mode === 'open/1vCom') subscriptions.push(link.subscribe('/user/queue/game/open/1vCom/error', body => {
      if (stale() || this.phase !== 'queue') return;
      this.log('open/1vCom/error', body); this.queueFailed(serverMessage(body));
    }));
    if (mode === 'quick/ffa') subscriptions.push(link.subscribe('/topic/game/quick/ffa/joined', body => {
      if (stale() || this.queued !== mode) return;
      this.log('ffa/joined', body); this.ffaQueue = JSON.parse(body); this.emit();
    }));
    Promise.all(subscriptions).then(unsubs => {
      if (stale()) { unsubs.forEach(unsub => unsub()); return; }
      this.queueSubs.push(...unsubs); this.joined = true;
      // SB-29 / SB-30a: category only in quick; level only in duels against the computer (FFA is server-selected).
      if (mode === 'open/1vCom') link.send(`/app/game/open/1vCom/join/${this.user}/${deckId}`, this.user, {level});
      else link.send(`/app/game/${mode}/join`, this.user, {category, ...(isVsComputer(mode) ? {level} : {})});
    }, () => { if (!stale()) this.close('Il server non ha confermato la coda.'); });
  }

  get canAddComputer() { return this.queued === 'quick/ffa' && this.joined && !this.leavingQueue && !this.starting && this.ffaQueue.length < FFA_SEATS; }
  /** Start now needs two entries: with fewer the server ignores the request without answering. */
  get canStart() { return this.queued === 'quick/ffa' && this.joined && !this.leavingQueue && !this.starting && this.ffaQueue.length >= 2; }

  /** Adds a computer to the FFA queue; the list comes back on the public topic (five entries start the game). */
  addComputer() { if (this.canAddComputer) this.link!.send('/app/game/quick/ffa/join/com', this.user); }
  startNow() { if (!this.canStart) return; this.starting = true; this.link!.send('/app/game/quick/ffa/start', this.user); this.emit(); }

  /** Leave the queue: acknowledged by the server, then subscriptions close. Without ACK the user stays in the queue. */
  leaveQueue() {
    const link = this.link;
    if (this.phase !== 'queue' || !this.queued || !link || this.leavingQueue) return;
    const generation = this.generation, token = this.queueToken;
    // The join was never sent (subscription not confirmed yet): cancelling is local.
    if (!this.joined) { this.queueToken++; this.endQueue(); this.emit(); return; }
    this.leavingQueue = true; this.error = ''; this.emit();
    let done = false;
    const finish = (acknowledged: boolean) => {
      if (done || generation !== this.generation || token !== this.queueToken) return; done = true; this.timers.clear(timer); unsubscribe.then(unsub => unsub(), () => {});
      this.leavingQueue = false;
      if (!this.queued) return; // the game was ready first: the leave no longer applies
      if (acknowledged) { this.queueToken++; this.endQueue(); }
      else this.error = 'Il server non ha confermato l’uscita dalla coda. Riprova.';
      this.emit();
    };
    const timer = this.timers.set(() => finish(false), ACK_TIMEOUT);
    const unsubscribe = link.subscribe('/user/queue/session/queue/leave', body => { this.log('queue/leave', body); finish(true); });
    unsubscribe.then(() => { if (!done) link.send('/app/session/queue/leave'); }, () => finish(false));
  }

  private endQueue() { this.clearQueue(); this.queued = null; this.joined = false; this.leavingQueue = false; this.phase = 'hub'; }
  private clearQueue() { this.queueSubs.splice(0).forEach(unsub => unsub()); this.ffaQueue = []; this.starting = false; }
  private queueFailed(body: string) { if (this.phase !== 'queue') return; this.queueToken++; this.endQueue(); this.error = body; this.emit(); }

  /** Not private only for the careers block at the end of this file (CA-0f F4). */
  async attach(gameId: string, fresh: boolean) {
    const link = this.link!, generation = this.generation;
    this.gameId = gameId; this.unsubscribeGame();
    if (fresh) { this.model = null; this.phase = 'queue'; }
    // Transport diagnostics are visible in the table's tools too: keep refusal originals in the console only.
    const guard = (fn: (body: string) => void, channel: string) => (body: string) => { if (generation === this.generation && this.gameId === gameId) { const text = channel === 'illegalMove' ? refusal(body, binding => this.catalog.find(c => c.bindingName === binding)?.name ?? entryOf(binding)?.name ?? binding) : body; this.log(channel, text); fn(text); } };
    try {
      this.gameSubs = await Promise.all([
        link.subscribe(`/user/queue/game/${gameId}/view`, guard(body => this.onView(JSON.parse(body)), 'view')),
        link.subscribe('/user/queue/illegalMove', guard(body => { this.model?.reject(body); this.requestView(); }, 'illegalMove')),
        // Participant topics carry only gameId/text: a signal to reread the private view.
        link.subscribe(`/topic/game/${gameId}/update`, guard(() => this.requestView(), 'update')),
        link.subscribe(`/topic/game/${gameId}/move`, guard(() => this.requestView(), 'move'))
      ]);
    } catch { if (generation === this.generation) this.close('Il server non ha confermato le sottoscrizioni della partita.'); return; }
    if (generation !== this.generation || this.gameId !== gameId) return;
    this.requestView();
  }

  private onView(view: View) {
    this.timers.clear(this.viewInFlight); this.viewInFlight = 0;
    if (view.gameId !== this.gameId) return;
    if (!this.model) { this.model = new Model(view, this.user); this.phase = 'game'; this.emit(); }
    else this.model.receive(view);
    if (this.viewAgain) { this.viewAgain = false; this.requestView(); }
    this.emit();
  }

  /** At most one view request in flight; notifications during it collapse into one more request. */
  requestView() {
    if (!this.link || !this.gameId || this.leaving) return;
    if (this.viewInFlight) { this.viewAgain = true; return; }
    this.viewInFlight = this.timers.set(() => { this.viewInFlight = 0; if (this.viewAgain) { this.viewAgain = false; this.requestView(); } }, VIEW_TIMEOUT);
    this.link.send(`/app/game/${this.gameId}/${this.user}/view`);
  }

  submit(acceptWarning=false, searchChoice?: string) {
    const model = this.model;
    if (!model || !this.link || !this.gameId) return;
    const command = model.confirm(acceptWarning, searchChoice);
    if (!command) return;
    this.link.send(`/app/game/${this.gameId}/move`, JSON.stringify(command));
    this.emit();
  }

  /** Leave after the outcome (acknowledgement) or as an explicit forfeit; then back to the hub. */
  leave(then: 'hub' | 'again' = 'hub') {
    const link = this.link, gameId = this.gameId, generation = this.generation;
    if (this.leaving) return;
    const again = this.mode ?? this.modeOf(this.model?.view);
    if (!link || !gameId) { this.dropGame(); this.phase = this.link ? 'hub' : 'login'; this.emit(); return; }
    // The leave itself publishes an update; a view request after it would hit a closed game, which the
    // server denies by closing the connection. Stop listening to the game before leaving it.
    this.leaving = true; this.unsubscribeGame(); this.timers.clear(this.viewInFlight); this.viewInFlight = 0; this.viewAgain = false;
    let done = false;
    const finish = (acknowledged: boolean) => {
      if (done || generation !== this.generation) return; done = true; this.timers.clear(timer); unsubscribe.then(unsub => unsub(), () => {});
      // A rejoin notice belongs to the game just left, not to the hub.
      this.dropGame(); this.phase = 'hub';
      this.notice = acknowledged ? '' : 'Il server non ha confermato l’uscita: se rientri nella stessa partita, lasciala di nuovo.';
      this.emit();
      if (acknowledged && then === 'again') this.join(again, this.openDeck);
    };
    const timer = this.timers.set(() => finish(false), ACK_TIMEOUT);
    const unsubscribe = link.subscribe(`/user/queue/game/${gameId}/leave`, body => { this.log('leave', body); finish(true); });
    unsubscribe.then(() => { if (!done) link.send(`/app/game/${gameId}/${this.user}/leave`); }, () => finish(false));
  }

  // After a rejoin the queue is unknown: more than two players mean FFA, a computer opponent 1vCom, otherwise 1v1.
  // A two-player FFA started early is taken for a duel; an open game rejoined after a new login for a quick 1vCom.
  private modeOf(view?: View): Mode {
    const ids = Object.keys(view?.players ?? {});
    return ids.length > 2 ? 'quick/ffa' : !view || ids.some(id => id.startsWith('ComPlayer_')) ? 'quick/1vCom' : 'quick/1v1';
  }

  private dropGame() { this.leaving = false; this.unsubscribeGame(); this.model = null; this.gameId = null; this.timers.clear(this.viewInFlight); this.viewInFlight = 0; this.viewAgain = false; }
  private unsubscribeGame() { this.gameSubs.splice(0).forEach(unsub => unsub()); }

  private dropped(generation: number) {
    if (generation !== this.generation) return;
    this.generation++; this.link = null; this.gameSubs = []; this.queueSubs = []; this.queued = null; this.leavingQueue = false; this.ffaQueue = []; this.starting = false; this.presence = [];
    this.timers.clear(this.viewInFlight); this.viewInFlight = 0; this.viewAgain = false;
    this.model?.disconnect();
    if (this.deckReply) this.deckDone('Connessione interrotta: controlla l’elenco dei mazzi dopo il rientro.');
    this.phase = 'lost';
    this.error = this.model ? 'Connessione interrotta. Rientra entro 30 secondi: la partita e il clock proseguono sul server.' : 'Connessione interrotta.';
    this.emit();
  }

  private close(message: string) {
    this.generation++; this.link?.close(); this.link = null; this.dropGame(); this.clearQueue(); this.queued = null; this.leavingQueue = false; this.presence = [];
    if (this.deckReply) this.deckDone(message);
    this.phase = 'login'; this.error = message; this.password = ''; this.emit();
  }

  /** Explicit logout, also during a game: the server counts it as a forfeit (K6). */
  async logout() {
    const link = this.link;
    this.generation++;
    if (this.deckReply) this.deckDone('Uscita in corso.');
    // Like the leave: stop listening to the game first, so no view request reaches a closed game.
    this.unsubscribeGame(); this.timers.clear(this.viewInFlight); this.viewInFlight = 0; this.viewAgain = false;
    if (link) {
      await new Promise<void>(resolve => {
        const timer = this.timers.set(resolve, 1500);
        link.subscribe('/user/queue/session/logout', () => { this.timers.clear(timer); resolve(); })
          .then(() => link.send('/app/session/logout'), () => resolve());
      });
      link.close();
    }
    this.link = null; this.dropGame(); this.clearQueue(); this.queued = null; this.mode = null; this.openDeck = null; this.leavingQueue = false; this.presence = []; this.account = null; this.receipt = null;
    this.user = ''; this.password = ''; this.error = ''; this.notice = ''; this.phase = 'login'; this.emit();
  }

  /** Diagnostic only, like the debug dropConnection(): closes the socket without notifying the server. */
  dropConnection() { this.link?.drop(); }
}

// CA-0f F4 (DC32 (1)): the careers, only in the build with the switch on, so the build with the switch off stays the base's. The career
// source speaks over the session's link (the server accepts one per account); «Gioca» attaches the career match like a quick game ready;
// leaving a career match never enters a queue, so «Nuova partita» and «Torna all'hub» both go back to the scene (DC32 (2)).
if (typeof __BM_CAREERS__ !== 'undefined' && __BM_CAREERS__) {
  const leave = Session.prototype.leave;
  Object.assign(Session.prototype, {
    careerChannel(this: Session): CareerChannel | null {
      const link = this.link, generation = this.generation;
      if (!link) return null;
      const live = () => generation === this.generation && this.link === link;
      return {
        subscribe: (destination, handler) => link.subscribe(destination, body => { if (live()) handler(body); }),
        send: (destination, body) => { if (!live()) throw new Error('link closed'); link.send(destination, body); },
        play: gameId => this.playCareer?.(gameId),
      };
    },
    playCareer(this: Session, gameId: string) {
      if (!this.link || this.phase !== 'hub' || this.model) return;
      this.careerGame = gameId; this.error = ''; this.notice = ''; this.receipt = null;
      void this.attach(gameId, false);
    },
    leave(this: Session, then: 'hub' | 'again' = 'hub') {
      const career = this.gameId !== null && (this.careerGame === this.gameId || this.careerReturn?.() === true);
      return leave.call(this, career ? 'hub' : then);
    },
  } satisfies Partial<Session>);
}
