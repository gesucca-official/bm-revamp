"""SB-30b V2: writes the mutants of the new live logic into <out>/<id>/<path>.java (sources never replaced)."""
import os
import sys

root = r'E:\bm\server\src\main\java\com\gsc\bm'
out = sys.argv[1]
SESSION = r'service\session\GameSessionServiceImpl'
M = {
    'M1-maestro-chooses-in-line': (r'model\game\bot\BotPlayer', 'return level != ComLevel.MAESTRO;', 'return true;'),
    'M2-no-ticket-check': (SESSION, 'if (thinkingNow.get(key) != t) { outcome = "stale"; return; }',
                           'if (false) { outcome = "stale"; return; }'),
    'M3-two-decisions-at-once': (SESSION, ' || thinkingNow.containsKey(key)) { continue; }', ') { continue; }'),
    'M4-memory-not-adopted': (SESSION, '{ live.livePolicy().adoptMemory(memory); attach(game); }', '{ attach(game); }'),
    'M5-limit-ignores-the-queue': (SESSION, 'return Math.max(1, MaestroPolicy.LIVE_LIMIT_NANOS - (nowNanos - openedNanos));',
                                   'return MaestroPolicy.LIVE_LIMIT_NANOS;'),
    'M6-seat-lists-ignore-custom-seats': (r'model\game\bot\ComPolicies', 'customSeats.contains(e.getKey()) ? custom.get',
                                          'false ? custom.get'),
    'M7-custom-keeps-three-bounds': (r'model\game\bot\ComPolicies', 'if (availableBound.size() == 2)',
                                     'if (availableBound.size() >= 2)'),
    'M8-custom-ignores-bounds-seen': (r'model\game\bot\WorldSampler', 'if (c != null && fixed.stream()',
                                      'if (false && fixed.stream()'),
}
for k, (cls, a, b) in M.items():
    s = open(os.path.join(root, cls + '.java'), encoding='utf-8').read()
    assert s.count(a) == 1, k
    d = os.path.join(out, k, os.path.dirname(cls))
    os.makedirs(d, exist_ok=True)
    open(os.path.join(out, k, cls + '.java'), 'w', encoding='utf-8', newline='').write(s.replace(a, b))
print('\n'.join(M))
