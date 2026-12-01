import {test} from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import {Model,clone} from '../src/model.ts';
import {THINKING_DELAY,ThinkingDelay,maestroThinking} from '../src/thinking.ts';
import type {ComLevel,View} from '../src/contracts.ts';

// SB-30b V3 (D85 (4), D232 (2), D234 (5)): «sta pensando» from pendingMove, the turn that does not advance and the level in the view.
const fixtures = JSON.parse(readFileSync(new URL('./fixtures.json', import.meta.url), 'utf8'));
function duel(level: ComLevel | null, turn = 7): View {
  const v = clone(fixtures.before) as View;
  v.turn = turn; v.players = {Tu: v.players.Tu, ComPlayer_7: v.players.Bice}; v.players.ComPlayer_7.playerId = 'ComPlayer_7';
  v.forfeits = {}; v.moveDeadlines = {}; v.reconnectDeadlines = {};
  if (level) v.players.ComPlayer_7.level = level;
  return v;
}
const accepted = (m: Model) => { const v = clone(m.view); v.pendingMove = {...clone(m.lastCommand!), void: false, moveReport: {}}; return v; };
function submitted(level: ComLevel | null) {
  const m = new Model(duel(level), 'Tu');
  m.select(m.hand[2].key); m.aim({owner: 'ComPlayer_7'}); assert.ok(m.confirm());
  return m;
}
const timers = () => {
  let n = 0; const pending = new Map<number, {fn: () => void; ms: number}>();
  return {pending, set: (fn: () => void, ms: number) => { pending.set(++n, {fn, ms}); return n; }, clear: (id: number) => { pending.delete(id); },
    fire: () => { const all = [...pending.values()]; pending.clear(); all.forEach(t => t.fn()); }};
};

test('SB-30b V3: a Maestro is thinking after the own move until the next turn arrives', () => {
  const m = submitted('MAESTRO');
  assert.equal(maestroThinking(m.view, 'Tu', m.phase), false, 'sending: not yet accepted');
  m.receive(accepted(m));
  assert.equal(m.phase, 'pending');
  assert.equal(maestroThinking(m.view, 'Tu', m.phase), true);
  const same = clone(m.view); same.moveDeadlines = {ComPlayer_7: 1}; m.receive(same);
  assert.equal(maestroThinking(m.view, 'Tu', m.phase), true, 'a same-turn view does not end it');
  m.receive(duel('MAESTRO', 8));
  assert.equal(m.phase, 'choose');
  assert.equal(maestroThinking(m.view, 'Tu', m.phase), false, 'the update ends it');
});

for (const level of ['FACILE', 'NORMALE', 'DIFFICILE', null] as const) {
  test(`SB-30b V3: never for ${level ?? 'a human'}, who answers at once`, () => {
    const m = submitted(level); m.receive(accepted(m));
    assert.equal(m.phase, 'pending');
    assert.equal(maestroThinking(m.view, 'Tu', m.phase), false);
  });
}

test('SB-30b V3: not before the own move, nor at the end, nor against an eliminated Maestro or when out', () => {
  const view = duel('MAESTRO');
  for (const phase of ['choose', 'sending', 'uncertain']) assert.equal(maestroThinking(view, 'Tu', phase), false, phase);
  const over = clone(view); over.over = true; assert.equal(maestroThinking(over, 'Tu', 'pending'), false);
  const left = clone(view); left.forfeits = {ComPlayer_7: 'leave'}; assert.equal(maestroThinking(left, 'Tu', 'pending'), false);
  const down = clone(view); down.players.ComPlayer_7.character.dead = true; assert.equal(maestroThinking(down, 'Tu', 'pending'), false);
  const out = clone(view); out.forfeits = {Tu: 'timeout'}; assert.equal(maestroThinking(out, 'Tu', 'pending'), false);
  const me = clone(view); me.players.Tu.character.dead = true; assert.equal(maestroThinking(me, 'Tu', 'pending'), false);
  assert.equal(maestroThinking(view, 'Tu', 'pending'), true);
});

test('SB-30b V3: after a resume from another device the level comes with the view', () => {
  const v = duel('MAESTRO'); v.pendingMove = {playedCardName: 'FAI BASTA', playerId: 'Tu', targetId: 'ComPlayer_7', gameId: v.gameId, choices: null, void: false, moveReport: {}};
  const m = new Model(v, 'Tu');
  assert.equal(m.phase, 'pending');
  assert.equal(maestroThinking(m.view, 'Tu', m.phase), true);
});

test('SB-30b V3: the indicator waits THINKING_DELAY, then shows; it hides at once and never flashes', () => {
  const clock = timers(); let changes = 0;
  const delay = new ThinkingDelay(clock, () => changes++);
  delay.update(false);
  assert.equal(clock.pending.size, 0); assert.equal(changes, 0);
  delay.update(true); delay.update(true);
  assert.equal(clock.pending.size, 1, 'one timer only');
  assert.equal([...clock.pending.values()][0].ms, THINKING_DELAY);
  assert.equal(delay.shown, false, 'not before the delay');
  clock.fire();
  assert.equal(delay.shown, true); assert.equal(changes, 1);
  delay.update(true); assert.equal(clock.pending.size, 0); assert.equal(changes, 1);
  delay.update(false);
  assert.equal(delay.shown, false); assert.equal(changes, 2);
  // An update that arrives within the delay (the Maestro had already presented): nothing is ever shown.
  delay.update(true); delay.update(false);
  assert.equal(clock.pending.size, 0); assert.equal(delay.shown, false); assert.equal(changes, 2);
  delay.update(true); delay.dispose();
  assert.equal(clock.pending.size, 0); assert.equal(delay.shown, false);
});
