import assert from 'node:assert/strict';
import test from 'node:test';
import traces from '../../tools/carriere/tracce/prova.json' with {type: 'json'};
import type {Azione, Tracce} from '../../tools/carriere/tests/riproduci.ts';
import {careerPackages, readPackage, readPackageText, sceneCast} from '../src/career/packages.ts';
import {careerHash, careerIdOf, careerHubHash} from '../src/career/route.ts';
import {sha256} from '../src/career/sha256.ts';
import {
  CareerError, encounterStep, REOPENED, RESTART_QUESTION, restartAction, serverAction, serverCareerSource, type CareerAction, type CareerChannel, type CareerSnapshot,
  type CareerTimers,
} from '../src/career/source.ts';
// @ts-expect-error: a plain JavaScript double shared with the browser verifications.
import {careerReply, careerServerDouble, trialText} from './career-server-double.mjs';

// CA-0f F4 (DC31, DC32): the career source is the server. These tests drive the server source over a fake link answered by the double of
// the server (tests/career-server-double.mjs, the TS engine behind the contract of docs/api.md); the outcomes of the matches are decided
// here, as the server decides them, and arrive as pushed states.
const built = [readPackageText(trialText, sceneCast, 'prova')];
const trial = careerPackages[0];
const id = trial.id;
const STATE = '/user/queue/career/state';
const flush = () => new Promise(resolve => setImmediate(resolve));

type Double = ReturnType<typeof careerServerDouble>;
function wire(double: Double, {manual = false} = {}) {
  const handlers = new Map<string, (body: string) => void>();
  const sent: {destination: string; body: string}[] = [];
  const held: [string, unknown][] = [];
  const played: string[] = [];
  const deliver = (destination: string, payload: unknown) => handlers.get(destination)?.(JSON.stringify(payload));
  const channel: CareerChannel = {
    subscribe: async (destination, handler) => { handlers.set(destination, handler); return () => { handlers.delete(destination); }; },
    send: (destination, body) => {
      sent.push({destination, body});
      const reply = careerReply(double, destination, body);
      if (!reply) return;
      if (manual) held.push(reply); else queueMicrotask(() => deliver(reply[0], reply[1]));
    },
    play: gameId => { played.push(gameId); },
  };
  return {channel, sent, played, deliver, held, push: (state: unknown) => deliver(STATE, state),
    release: () => { const [destination, payload] = held.shift()!; deliver(destination, payload); }};
}
const manualTimers = (): CareerTimers & {fire(): void} => {
  let n = 0; const pending = new Map<number, () => void>();
  return {set: fn => { pending.set(++n, fn); return n; }, clear: key => { pending.delete(key as number); },
    fire: () => { const all = [...pending.values()]; pending.clear(); all.forEach(fn => fn()); }};
};
const nextPush = (source: ReturnType<typeof serverCareerSource>) => new Promise<CareerSnapshot>(resolve => {
  const stop = source.watch(snapshot => { stop(); resolve(snapshot); });
});

function translate(action: Azione): CareerAction {
  switch (action.tipo) {
    case 'nuovoGiro': return {type: 'newRun'};
    case 'entra': return {type: 'enter', id: action.nodo};
    case 'avanti': return {type: 'advance'};
    case 'salta': return {type: 'skip'};
    case 'scegli': return {type: 'choose', index: action.indice};
    case 'scegliGiocatore': return {type: 'choosePlayer', id: action.chi};
    case 'scegliCatena': return {type: 'chooseChainPlayer', id: action.chi};
    case 'vinci': case 'perdi': return {type: 'play'};
    case 'ritenta': return {type: 'retry'};
    case 'achievement': return {type: 'achievement', id: action.id};
  }
}

function screenOf({view}: CareerSnapshot) {
  switch (view.tipo) {
    case 'scelta': return {tipo: view.tipo, opzioni: view.opzioni.map(option => option.indice)};
    case 'partita': return {tipo: view.tipo, modo: view.partita.modo, giocatore: view.giocatore, avversari: view.avversari, sblocchi: view.sblocchi};
    case 'fine': return {tipo: view.tipo, esito: view.esito, finale: view.finale.id};
    default: return {tipo: view.tipo};
  }
}

for (const trace of (traces as unknown as Tracce).casi) {
  test(`server source · ${trace.nome}`, async () => {
    const double = careerServerDouble();
    const link = wire(double);
    const source = serverCareerSource(link.channel, built);
    for (const [index, move] of trace.mosse.entries()) {
      const label = `mossa ${index + 1}: ${JSON.stringify(move.azione)}`;
      const outcome = move.azione.tipo === 'vinci' || move.azione.tipo === 'perdi';
      if (move.rifiutata) {
        const before = await source.open(traces.carriera);
        await assert.rejects(source.act(traces.carriera, translate(move.azione)), (error: unknown) =>
          error instanceof CareerError && error.code === 'rifiutata', label);
        assert.deepEqual((await source.open(traces.carriera)).state, before.state, label);
        continue;
      }
      let result: CareerSnapshot;
      if (index === 0) result = await source.open(traces.carriera);
      else if (outcome) {
        // «Gioca»: the match opens at revision + 1 with the run unchanged; the outcome comes only from the server, pushed.
        const started = await source.act(traces.carriera, {type: 'play'});
        assert.equal(started.match?.inProgress, true, label);
        assert.equal(encounterStep(started), 'playing', label);
        const pushed = nextPush(source);
        link.push(double.finish(move.azione.tipo === 'vinci' ? 'vittoria' : 'sconfitta'));
        result = await pushed;
        assert.equal(result.revision, started.revision + 1, label);
        assert.equal(result.match?.inProgress, false, label);
      } else result = await source.act(traces.carriera, translate(move.azione));
      assert.equal(result.package.versione, traces.versione);
      assert.deepEqual(result.state, move.stato, label);
      assert.deepEqual(result.events, move.eventi, label);
      assert.deepEqual(screenOf(result), move.schermata, label);
    }
    assert.ok(link.sent.every(({body}) => !/"tipo":"(vinci|perdi)"/.test(body)), 'the client never says the outcome');
    assert.deepEqual(link.played.length, 0, 'the source goes to the table only when the screen asks');
  });
}

test('the client actions are those of docs/api.md: no vinci, no perdi, no restart', () => {
  const actions: CareerAction[] = [{type: 'newRun'}, {type: 'advance'}, {type: 'skip'}, {type: 'retry'}, {type: 'play'},
    {type: 'enter', id: 'nodo-a'}, {type: 'choosePlayer', id: 'mara'}, {type: 'chooseChainPlayer', id: 'mara'},
    {type: 'achievement', id: 'al-suo-posto'}, {type: 'choose', index: 1}];
  assert.deepEqual(actions.map(action => serverAction(action).tipo),
    ['nuovoGiro', 'avanti', 'salta', 'ritenta', 'gioca', 'entra', 'scegliGiocatore', 'scegliCatena', 'achievement', 'scegli']);
});

test('a conflict reopens from the saved state and says so', async () => {
  const double = careerServerDouble();
  const link = wire(double);
  const source = serverCareerSource(link.channel, built);
  const opened = await source.open(id);
  link.push(double.bump());
  await flush();
  // The pushed change is newer: the source knows it, so the next action carries the new revision. A change it never heard of conflicts.
  double.bump();
  const result = await source.act(id, {type: 'enter', id: trial.carriera.inizio});
  assert.equal(result.notice, REOPENED.conflict);
  assert.equal(result.revision, opened.revision + 2);
  assert.deepEqual(result.state, opened.state, 'nothing moved on the server');
  assert.deepEqual(link.sent.map(s => s.destination), ['/app/career/prova/open', '/app/career/prova/act', '/app/career/prova/open']);
  assert.equal(JSON.parse(link.sent[1].body).revision, opened.revision + 1);
  const next = await source.act(id, {type: 'enter', id: trial.carriera.inizio});
  assert.equal(next.notice, undefined);
  assert.equal(next.revision, result.revision + 1);
});

async function toFirstMatch() {
  const double = careerServerDouble();
  const link = wire(double);
  const source = serverCareerSource(link.channel, built);
  // Second trace: node A, skip, choice 1, node C, skip → the match of node C.
  await source.open(id);
  await source.act(id, {type: 'enter', id: 'nodo-a'});
  await source.act(id, {type: 'skip'});
  await source.act(id, {type: 'choose', index: 1});
  await source.act(id, {type: 'enter', id: 'nodo-c'});
  const atMatch = await source.act(id, {type: 'skip'});
  assert.equal(encounterStep(atMatch), 'play');
  return {double, link, source, atMatch};
}

test('during the match every action reopens with the match in progress; the outcome is pushed', async () => {
  const {double, link, source, atMatch} = await toFirstMatch();
  const started = await source.act(id, {type: 'play'});
  assert.equal(started.match?.gameId, 'career-double-1');
  assert.equal(encounterStep(started), 'playing', 'no «Gioca» while the match is in progress');
  const again = await source.act(id, {type: 'play'});
  assert.equal(again.notice, REOPENED.playing);
  assert.equal(encounterStep(again), 'playing');
  const pushed = nextPush(source);
  link.push(double.finish('sconfitta'));
  const ended = await pushed;
  assert.equal(ended.revision, atMatch.revision + 2);
  assert.equal(ended.match?.outcome, 'sconfitta');
  assert.notEqual(encounterStep(ended), 'playing');
});

test('DC33: «Ricomincia la carriera» sends nuovoGiro; in the middle of a run only after the confirmation; the account stays', async () => {
  const double = careerServerDouble();
  const link = wire(double);
  const source = serverCareerSource(link.channel, built);
  await source.open(id);
  await source.act(id, {type: 'enter', id: 'nodo-a'});
  await source.act(id, {type: 'skip'});
  await source.act(id, {type: 'achievement', id: 'al-suo-posto'});
  const midRun = await source.act(id, {type: 'choose', index: 1});
  assert.equal(midRun.state.giro.fine, null, 'the run is not finished');
  const asked: string[] = [];
  assert.equal(restartAction(midRun, question => { asked.push(question); return false; }), null, 'refused: nothing to send');
  assert.deepEqual(asked, [RESTART_QUESTION], 'a run not finished asks first');
  const action = restartAction(midRun, () => true);
  assert.deepEqual(action, {type: 'newRun'});
  assert.deepEqual(serverAction(action!), {tipo: 'nuovoGiro'});
  const before = link.sent.length;
  const restarted = await source.act(id, action!);
  assert.equal(JSON.parse(link.sent.at(-1)!.body).azione.tipo, 'nuovoGiro');
  assert.equal(link.sent.length, before + 1);
  assert.equal(restarted.state.giro.numero, midRun.state.giro.numero + 1, 'a new run');
  assert.equal(restarted.state.giro.nodo, null, 'from the beginning');
  assert.deepEqual(restarted.state.giro.visti, []);
  assert.deepEqual(restarted.state.account, midRun.state.account, 'the account stays');
  assert.ok(restarted.state.account.achievement.includes('al-suo-posto'));
  // A finished run asks nothing; during a match there is nothing to send.
  const finished = {...restarted, state: {...restarted.state, giro: {...restarted.state.giro, fine: 'completata'}}} as CareerSnapshot;
  assert.deepEqual(restartAction(finished, () => assert.fail('no question at the end of a run')), {type: 'newRun'});
  const playing = {...restarted, match: {gameId: 'g', inProgress: true}} as CareerSnapshot;
  assert.equal(restartAction(playing, () => true), null);
});

test('a state not newer than the one shown is stale: the open answered after the pushed outcome keeps the outcome', async () => {
  const {double} = await toFirstMatch();
  double.act(id, JSON.stringify({revision: double.revision, azione: {tipo: 'gioca'}}));
  // A new screen (back from the table) opens while the server settles the match: its answer, still in progress, arrives after the push.
  const link = wire(double, {manual: true});
  const source = serverCareerSource(link.channel, built);
  const opening = source.open(id);
  await flush();
  link.push(double.finish('vittoria'));
  link.release();
  const shown = await opening;
  assert.equal(shown.match?.inProgress, false, 'the outcome is kept');
  assert.equal(shown.revision, double.revision);
});

test('an outcome pushed while an open is pending is not lost', async () => {
  const double = careerServerDouble();
  const link = wire(double, {manual: true});
  const source = serverCareerSource(link.channel, built);
  const opening = source.open(id);
  await flush();
  link.release();
  const first = await opening;
  const pushes: CareerSnapshot[] = [];
  source.watch(snapshot => pushes.push(snapshot));
  link.push(double.bump());
  link.push({...double.open(id), revision: first.revision});
  assert.deepEqual(pushes.map(p => p.revision), [first.revision + 1], 'only the newer state reaches the screen');
});

test('a package of another version or impronta stops the scene', async () => {
  for (const text of [trialText + '\n', trialText.replace('"versione": ', '"versione":  ')]) {
    const link = wire(careerServerDouble({text}));
    const source = serverCareerSource(link.channel, built);
    await assert.rejects(source.open(id), (error: unknown) => error instanceof CareerError && error.code === 'versione');
  }
  assert.equal(built[0].impronta, sha256(trialText));
  assert.match(built[0].impronta, /^[a-f0-9]{64}$/);
});

test('no answer: the request fails, and the next action reopens instead of acting', async () => {
  const double = careerServerDouble();
  const clock = manualTimers();
  const link = wire(double, {manual: true});
  const source = serverCareerSource(link.channel, built, clock);
  const opening = source.open(id);
  await flush();
  link.release();
  await opening;
  const acting = source.act(id, {type: 'enter', id: 'nodo-a'});
  await flush();
  link.held.length = 0;
  clock.fire();
  await assert.rejects(acting, (error: unknown) => error instanceof CareerError && error.code === 'timeout');
  const reopening = source.act(id, {type: 'enter', id: 'nodo-a'});
  await flush();
  assert.equal(link.sent.at(-1)?.destination, '/app/career/prova/open', 'reopened, not acted');
  link.release();
  assert.equal((await reopening).notice, REOPENED.silent);
});

test('server errors keep the state and carry their reason; no link means no career', async () => {
  const {source} = await toFirstMatch();
  await assert.rejects(source.act(id, {type: 'enter', id: 'nodo-b'}), (error: unknown) =>
    error instanceof CareerError && error.code === 'rifiutata');
  await assert.rejects(source.open('altra'), (error: unknown) => error instanceof CareerError && error.code === 'non-disponibile');
  await assert.rejects(serverCareerSource(null, built).open(id), (error: unknown) => error instanceof CareerError && error.code === 'connessione');
  await assert.rejects(serverCareerSource(null, built).act(id, {type: 'advance'}), CareerError);
});

test('the list shows the careers of the server that the build can draw', async () => {
  const double = careerServerDouble();
  const link = wire(double, {manual: true});
  const source = serverCareerSource(link.channel, built);
  const listing = source.list();
  await flush();
  link.held.length = 0;
  link.deliver('/user/queue/career/list', [{id: 'tutorial', titolo: 'Tutorial', versione: 1, giocabile: true},
    {id: 'prova', titolo: 'Prova', versione: 1, giocabile: true}]);
  assert.deepEqual(await listing, [{id: 'prova', title: trial.carriera.titolo, playable: true}]);
});

test('career packages must have a supported envelope and a valid career', async () => {
  assert.deepEqual(built[0].package, trial);
  assert.throws(() => readPackage({...trial, pacchetto: 3}, sceneCast, id), /Pacchetto/);
  assert.throws(() => readPackage({...trial, formato: '0.1'}, sceneCast, id), /Pacchetto/);
  assert.throws(() => readPackage({...trial, versione: 0}, sceneCast, id), /Pacchetto/);
  assert.throws(() => readPackage({...trial, impronte: {}}, sceneCast, id), /Pacchetto/);
  assert.throws(() => readPackage({...trial, carriera: {...trial.carriera, inizio: 'assente'}}, sceneCast, id), /inizio/);
});

test('career hashes identify a scene without intercepting other pages or the hub return', () => {
  assert.equal(careerIdOf(careerHash(id)), id);
  for (const hash of [careerHubHash, '#/regole', '#/accedi', '#/carriera/', '#/carriera/prova/extra']) {
    assert.equal(careerIdOf(hash), undefined);
  }
});

test('the SHA-256 of the client is the one of node:crypto, on every padding boundary', async () => {
  const {createHash} = await import('node:crypto');
  for (const n of [0, 1, 55, 56, 63, 64, 65, 119, 120, 1000]) {
    const text = 'è'.repeat(n) + 'x'.repeat(n);
    assert.equal(sha256(text), createHash('sha256').update(text).digest('hex'), String(n));
  }
  assert.equal(built[0].impronta, createHash('sha256').update(trialText).digest('hex'));
});
