"""SB-30b B5b2: writes the mutants of DifficilePolicy into mutants/<id>/DifficilePolicy.java (source never replaced)."""
import os, sys
src = r'E:\bm\server\src\main\java\com\gsc\bm\model\game\bot\DifficilePolicy.java'
here = os.path.dirname(os.path.abspath(__file__))
s = open(src, encoding='utf-8').read()
M = {
    'M1-search-never-known': (
        'if (side == null || side.searchable.isEmpty()) return false;',
        'if (true) return false;'),
    'M2-known-search-missed': (
        'announcedInDeck(table.sides.get(p.seat), p.card) ? new boolean[]{true} : new boolean[]{false, true}',
        'announcedInDeck(table.sides.get(p.seat), p.card) ? new boolean[]{false} : new boolean[]{false, true}'),
    'M3-known-search-both-variants': (
        'announcedInDeck(table.sides.get(p.seat), p.card) ? new boolean[]{true} : new boolean[]{false, true}',
        'new boolean[]{false, true}'),
    'M4-hand-not-valued': (
        '+ W_PLAYABLE * playable(self) + held(self);',
        '+ W_PLAYABLE * playable(self);'),
    'M5-hit-weight-swapped': (
        'value += damage > 0 ? W_HOLD_DAMAGE * damage : W_HOLD_OTHER;',
        'value += damage > 0 ? W_HOLD_OTHER : W_HOLD_DAMAGE * damage;'),
    'M6-bound-counted': (
        'if (c.isCharacterBound() || c.isBasicAction() || c.isLastResort()) continue;',
        'if (c.isBasicAction() || c.isLastResort()) continue;'),
    'M7-archived-branch-inverted': (
        'private static boolean archivedRules(BotView view) { return !view.getRuleset().playground(); }',
        'private static boolean archivedRules(BotView view) { return view.getRuleset().playground(); }'),
}
for k, (a, b) in M.items():
    assert s.count(a) == 1, k
    d = os.path.join(here, 'mutants', k)
    os.makedirs(d, exist_ok=True)
    open(os.path.join(d, 'DifficilePolicy.java'), 'w', encoding='utf-8', newline='').write(s.replace(a, b))
print('\n'.join(M))
