import {test} from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import type {Connector, Link} from '../src/net/link.ts';
import type {View} from '../src/contracts.ts';
import {clone} from '../src/model.ts';

// CA-0f F4 (DC32 (1)-(2)): the careers block of session.ts, present only with the careers switch on. This file turns the switch on before
// loading the session (each test file runs in its own process); session.test.ts checks the block is absent with the switch off.
(globalThis as {__BM_CAREERS__?: boolean}).__BM_CAREERS__ = true;
const {Session} = await import('../src/session.ts');

const fixtures = JSON.parse(readFileSync(new URL('./fixtures.json', import.meta.url), 'utf8'));
const flush = () => new Promise(resolve => setImmediate(resolve));

function duel(gameId = 'career-1', turn = 1): View {
  const v = clone(fixtures.before) as View;
  v.gameId = gameId; v.turn = turn; v.players = {Tu: v.players.Tu, ComPlayer_7: v.players.Bice};
  v.players.ComPlayer_7.playerId = 'ComPlayer_7'; v.moveDeadlines = {}; v.reconnectDeadlines = {}; v.forfeits = {};
  return v;
}

class FakeServer implements Connector {
  sent: {destination: string; body: string}[] = [];
  handlers = new Map<string, (body: string) => void>();
  drops: (() => void)[] = [];
  async validate() { return true; }
  async connect(_user: string, _password: string, onDrop: () => void): Promise<Link> {
    this.drops.push(onDrop);
    const handlers = new Map<string, (body: string) => void>();
    this.handlers = handlers;
    return {
      subscribe: async (destination, handler) => { handlers.set(destination, handler); return () => { handlers.delete(destination); }; },
      send: (destination, body = '') => { this.sent.push({destination, body}); },
      close: () => {}, drop: () => this.drops.at(-1)!(),
    };
  }
  deliver(destination: string, body: unknown) {
    const handler = this.handlers.get(destination);
    assert.ok(handler, `no subscription for ${destination}`);
    handler(typeof body === 'string' ? body : JSON.stringify(body));
  }
  joins() { return this.sent.filter(s => /\/join/.test(s.destination)).length; }
}
const timers = () => {
  let n = 0; const pending = new Map<number, () => void>();
  return {set: (fn: () => void) => { pending.set(++n, fn); return n; }, clear: (id: number) => { pending.delete(id); }};
};
const account = {username: 'Tu', email: null, role: 'USER', collection: {cards: Object.values(fixtures.cards)}};

async function inHub(resume: unknown = {status: 'none'}) {
  const server = new FakeServer(), session = new Session(server, timers());
  assert.equal(session.careerChannel?.(), null, 'no link before the login');
  await session.login('Tu', 'secret'); await flush();
  server.deliver('/user/queue/session/resume', resume);
  server.deliver('/user/queue/account/data', account);
  return {server, session};
}
const over = (gameId = 'career-1') => ({...duel(gameId, 4), over: true, winner: 'Tu', outcomeReason: 'combat'});

test('the career channel is the session link while it lives', async () => {
  const {server, session} = await inHub();
  assert.equal(session.phase, 'hub');
  const channel = session.careerChannel!()!;
  const got: string[] = [];
  await channel.subscribe('/user/queue/career/state', body => got.push(body));
  channel.send('/app/career/prova/open', '');
  assert.deepEqual(server.sent.at(-1), {destination: '/app/career/prova/open', body: ''});
  server.deliver('/user/queue/career/state', '{"carriera":"prova"}');
  assert.deepEqual(got, ['{"carriera":"prova"}']);
  session.dropConnection();
  assert.equal(session.phase, 'lost');
  assert.throws(() => channel.send('/app/career/prova/open', ''), /link closed/);
  assert.equal(session.careerChannel!(), null);
});

test('«Gioca» attaches the career match; leaving it, even with «Nuova partita», goes back to the scene and joins no queue', async () => {
  const {server, session} = await inHub();
  session.careerChannel!()!.play('career-1');
  await flush();
  assert.equal(session.phase, 'hub', 'the scene stays until the first view');
  assert.deepEqual(server.sent.at(-1), {destination: '/app/game/career-1/Tu/view', body: ''});
  server.deliver('/user/queue/game/career-1/view', duel());
  assert.equal(session.phase, 'game');
  server.deliver('/user/queue/game/career-1/view', over());
  session.leave('again'); await flush();
  assert.deepEqual(server.sent.at(-1), {destination: '/app/game/career-1/Tu/leave', body: ''});
  server.deliver('/user/queue/game/career-1/leave', 'true'); await flush();
  assert.equal(session.phase, 'hub');
  assert.equal(session.model, null);
  assert.equal(server.joins(), 0, 'no quick queue after a career match');
});

test('a career match resumed after a reload on the career page also goes back to the scene', async () => {
  const {server, session} = await inHub({status: 'resumed', gameId: 'career-2', view: duel('career-2')});
  session.careerReturn = () => true;
  assert.equal(session.phase, 'game');
  server.deliver('/user/queue/game/career-2/view', over('career-2'));
  session.leave('again'); await flush();
  server.deliver('/user/queue/game/career-2/leave', 'true'); await flush();
  assert.equal(session.phase, 'hub');
  assert.equal(server.joins(), 0);
});

test('outside a career page «Nuova partita» still starts the quick game again', async () => {
  const {server, session} = await inHub({status: 'resumed', gameId: 'g9', view: duel('g9')});
  session.careerReturn = () => false;
  server.deliver('/user/queue/game/g9/view', over('g9'));
  session.leave('again'); await flush();
  server.deliver('/user/queue/game/g9/leave', 'true'); await flush();
  assert.equal(session.phase, 'queue');
  assert.equal(server.joins(), 1);
});

test('«Gioca» is ignored outside the hub or with a game already held', async () => {
  const {server, session} = await inHub({status: 'resumed', gameId: 'g9', view: duel('g9')});
  await flush();
  const before = server.sent.length;
  session.playCareer!('career-3');
  await flush();
  assert.equal(server.sent.length, before);
  assert.equal(session.gameId, 'g9');
});
