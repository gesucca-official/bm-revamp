"""SB-30b B5c: writes the mutants of the Maestro's new logic into <out>/<id>/<Class>.java (sources never replaced)."""
import os, sys
root = r'E:\bm\server\src\main\java\com\gsc\bm\model\game\bot'
out = sys.argv[1]
M = {
    'M1-memory-misses-plays': ('PublicMemory', 'add(played, seat, m.getCardName());', ''),
    'M2-memory-reads-a-turn-twice': ('PublicMemory', 'if (view.getTurn() <= lastTurn) return;', 'if (view.getTurn() < lastTurn) return;'),
    'M3-sampler-keeps-seen-cards': ('WorldSampler', 'removeNames(pool, memory.leftHand(seat));', ''),
    'M4-sampler-ignores-failed-search': ('WorldSampler', 'if (!rest.get(i).isItem() && failed.contains(rest.get(i).getBinding()))',
                                         'if (false)'),
    'M5-no-common-numbers-rollout': ('MaestroPolicy', 'Random rollout = new Random(worldSeed ^ ROLLOUT_SALT);',
                                     'Random rollout = new Random((worldSeed ^ ROLLOUT_SALT) + m);'),
    'M6-no-common-numbers-world': ('MaestroPolicy', 'ViewTable table = base.copy();',
                                   'ViewTable table = sampler.table(view, memory, new Random(worldSeed + m));'),
    'M7-time-limit-ignored': ('MaestroPolicy', 'if (limitNanos > 0 && clock.getAsLong() - started >= limitNanos) break;',
                              'if (limitNanos < 0 && clock.getAsLong() - started >= limitNanos) break;'),
    'M8-time-limit-one-world-late': ('MaestroPolicy', 'if (limitNanos > 0 && clock.getAsLong() - started >= limitNanos) break;',
                                     'if (limitNanos > 0 && clock.getAsLong() - started > limitNanos) break;'),
}
for k, (cls, a, b) in M.items():
    s = open(os.path.join(root, cls + '.java'), encoding='utf-8').read()
    assert s.count(a) == 1, k
    d = os.path.join(out, k)
    os.makedirs(d, exist_ok=True)
    open(os.path.join(d, cls + '.java'), 'w', encoding='utf-8', newline='').write(s.replace(a, b))
print('\n'.join(M))
