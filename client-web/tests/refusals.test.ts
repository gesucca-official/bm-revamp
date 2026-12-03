import test from 'node:test';
import assert from 'node:assert/strict';
import {readFileSync, readdirSync} from 'node:fs';
import {refusal} from '../src/refusals.ts';

const root = new URL('../../server/src/main/', import.meta.url);
function javaFiles(dir: URL): URL[] {
  return readdirSync(dir, {withFileTypes: true}).flatMap(e => {
    const url = new URL(e.name + (e.isDirectory() ? '/' : ''), dir);
    return e.isDirectory() ? javaFiles(url) : e.name.endsWith('.java') ? [url] : [];
  });
}
// Read balanced Java invocations, including nested expressions and string literals. Fail closed on new expressions below.
function calls(src: string, name: string): string[][] {
  const found: string[][] = [];
  for (const m of src.matchAll(new RegExp(`\\b${name}\\s*\\(`, 'g'))) {
    let depth = 1, quoted = false, part = '', args: string[] = [];
    for (let i = m.index! + m[0].length; i < src.length; i++) {
      const c = src[i];
      if (c === '"' && src[i - 1] !== '\\') quoted = !quoted;
      if (!quoted) {
        if (c === '(') depth++;
        if (c === ')') { if (--depth === 0) { args.push(part.trim()); found.push(args); break; } }
        if (c === ',' && depth === 1) { args.push(part.trim()); part = ''; continue; }
      }
      part += c;
    }
  }
  return found;
}
function samples(expression: string, source: string): string[] {
  if (expression === '"Missing " + key') {
    const fields = /for \(String key : List\.of\(([^)]+)\)\)/.exec(source);
    assert.ok(fields, 'missing field enumeration');
    return [...fields[1].matchAll(/"([^"]+)"/g)].map(m => `Missing ${m[1]}`);
  }
  assert.match(expression, /^"[^"\n]*"(?:\s*\+\s*searchChoice(?:\s*\+\s*"[^"\n]*")?)?$/, `unrecognised server reason expression: ${expression}`);
  return [expression.split(/\s*\+\s*/).map(s => s === 'searchChoice' ? 'Carta di prova' : JSON.parse(s)).join('')];
}

test('every server refusal has Italian player copy (new wire reasons fail this source guard)', () => {
  const reasons = new Set<string>();
  for (const file of javaFiles(root)) {
    const src = readFileSync(file, 'utf8');
    for (const args of calls(src, 'MoveCheckResult')) if (args[0] === 'false') {
      if (args[1] !== 'e.getWhatHeDid()') samples(args[1], src).forEach(s => reasons.add(s));
    }
    for (const args of calls(src, 'IllegalMoveException')) {
      // Forwarding sites: their producers are covered by the other two scans. A new expression is never silently skipped.
      if (file.pathname.endsWith('/model/game/Game.java') && args[1] === 'moveCheckResult.getComment()') continue;
      if (file.pathname.endsWith('/api/ws/MoveCommandValidator.java') && args[1] === 'reason') continue;
      if (file.pathname.endsWith('/model/game/IllegalMoveException.java') && args[0] === 'String playerId' && args[1] === 'String whatHeDid') continue;
      samples(args[1], src).forEach(s => reasons.add(s));
    }
    if (file.pathname.endsWith('/MoveCommandValidator.java')) {
      for (const args of calls(src, 'require')) {
        if (args[2] !== 'String reason') samples(args[2], src).forEach(s => reasons.add(s));
      }
    }
  }
  assert.ok(reasons.size >= 35, `source scan found only ${reasons.size} reasons`);
  const warnings: unknown[][] = [], saved = console.warn;
  console.warn = (...args) => { warnings.push(args); };
  try {
    for (const reason of reasons) {
      const message = refusal(reason);
      assert.notEqual(message, 'Mossa non accettata dal server', reason);
      assert.ok(message.startsWith('Rifiutata: '), reason);
      assert.ok(!message.includes(reason), `untranslated reason: ${reason}`);
      if (reason.includes('Carta di prova')) assert.ok(message.includes('«Carta di prova»'), 'card name preserved');
    }
    assert.deepEqual(warnings, [], 'a known reason reached the fallback');
  } finally { console.warn = saved; }
});

test('resource refusal and both card-name templates have short Italian text', () => {
  assert.equal(refusal('cant be cast with current resources'), 'Rifiutata: Non hai abbastanza risorse');
  assert.equal(refusal('the card does not announce Caffè + cornetto'), 'Rifiutata: questa carta non annuncia «Caffè + cornetto»');
  assert.equal(refusal('no copy of Caffè + cornetto in the deck'), 'Rifiutata: non hai copie di «Caffè + cornetto» nel mazzo');
});

test('unknown, empty and prototype-key reasons show only the generic line; originals go to the console', () => {
  const warnings: unknown[][] = [], saved = console.warn;
  console.warn = (...args) => { warnings.push(args); };
  try {
    for (const reason of ['new server reason', '', 'toString', 'the card does not announce ', 'no copy of X in the deck EXTRA']) {
      assert.equal(refusal(reason), 'Mossa non accettata dal server');
      assert.deepEqual(warnings.at(-1), ['[illegalMove] Motivo sconosciuto:', reason]);
    }
    assert.equal(warnings.length, 5);
  } finally { console.warn = saved; }
});

test('both card templates resolve wire bindings to the displayed name', () => {
  const seen: string[] = [], name = (binding: string) => { seen.push(binding); return 'Caffè + cornetto'; };
  assert.equal(refusal('the card does not announce base.items.Example', name), 'Rifiutata: questa carta non annuncia «Caffè + cornetto»');
  assert.equal(refusal('no copy of base.items.Example in the deck', name), 'Rifiutata: non hai copie di «Caffè + cornetto» nel mazzo');
  assert.deepEqual(seen, ['base.items.Example', 'base.items.Example']);
});
