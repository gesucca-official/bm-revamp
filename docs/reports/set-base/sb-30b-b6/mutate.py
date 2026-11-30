"""SB-30b B6: writes the mutants of the new parameter logic into <out>/<id>/<Class>.java (sources never replaced)."""
import os
import sys

root = r'E:\bm\server\src\main\java\com\gsc\bm\model\game\bot'
out = sys.argv[1]
M = {
    'M1-hand-ignores-weights': ('DifficilePolicy', '+ w.playable * playable(self) + held(self, w);',
                                '+ w.playable * playable(self) + held(self);'),
    'M2-choice-uses-the-constant-tie': ('DifficilePolicy', 'kept(values(view, legalMoves), weights.tie)',
                                        'kept(values(view, legalMoves), TIE)'),
    'M3-search-ignores-weights': ('DifficilePolicy', ': evaluate(next, me, weights);', ': evaluate(next, me);'),
    'M4-maestro-ignores-weights': ('MaestroPolicy', 'DifficilePolicy.evaluate(table, me, weights);',
                                   'DifficilePolicy.evaluate(table, me);'),
    'M5-mix-counts-ignored': ('MaestroPolicy', 'for (int c = 0; c < mix[i]; c++) {', 'for (int c = 0; c < 1; c++) {'),
    'M6-empty-mix-accepted': ('MaestroPolicy', 'if (mix.length != 3 || models.isEmpty())', 'if (mix.length != 3)'),
    'M7-weights-keep-the-constant-tie': ('DifficilePolicy', '            this.tie = tie;', '            this.tie = TIE;'),
}
for k, (cls, a, b) in M.items():
    s = open(os.path.join(root, cls + '.java'), encoding='utf-8').read()
    assert s.count(a) == 1, k
    d = os.path.join(out, k)
    os.makedirs(d, exist_ok=True)
    open(os.path.join(d, cls + '.java'), 'w', encoding='utf-8', newline='').write(s.replace(a, b))
print('\n'.join(M))
