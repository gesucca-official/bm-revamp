# C5-2: probe copies of the NEW tools, outside the repository. Imports point back to E:/bm/client-web.
import pathlib
here = pathlib.Path(__file__).parent
web = 'file:///E:/bm/client-web'
probes = here / 'probes'
probes.mkdir(exist_ok=True)

def rewire(s):
    for a, b in [("from './controls-checks.mjs'", f"from '{web}/tools/controls-checks.mjs'"),
                 ("from './discard-checks.mjs'", f"from '{web}/tools/discard-checks.mjs'"),
                 ("from '@playwright/test'", f"from '{web}/node_modules/@playwright/test/index.mjs'"),
                 ("from '../src/", f"from '{web}/src/"),
                 ("resolvePath(import.meta.dirname,'../..')", "'E:/bm'"),
                 ("new URL('../../docs/rules-catalog.json',import.meta.url)", "new URL('file:///E:/bm/docs/rules-catalog.json')")]:
        s = s.replace(a, b)
    return s

def write(name, s, edits):
    for a, b in edits:
        assert s.count(a) == 1, (name, a)
        s = s.replace(a, b)
    (probes / name).write_text(s, encoding='utf-8', newline='')

lay = rewire((here / 'verify-layout.mjs').read_text(encoding='utf-8'))
ver = rewire((here / 'verify.mjs').read_text(encoding='utf-8'))
assert "'../" not in lay.replace("'../docs", '') and "from './" not in lay, 'layout imports left'
assert "from '../" not in ver and "from './" not in ver, 'verify imports left'

FORCE_A = "if(!(s.over||s.eliminated))break;"
FORCE_B = "if(!(s.over||s.eliminated||match<=Number(process.env.PROBE_FORCE??0)))break;"
# Probe R22: PROBE_FORCE=n treats the first n matches as if the own seat were out.
write('layout-probe.mjs', lay, [(FORCE_A, FORCE_B)])
# M1: no restart (always go on).
write('layout-m1.mjs', lay, [(FORCE_A, "if(true||!(s.over||s.eliminated||match<=Number(process.env.PROBE_FORCE??0)))break;")])
# M2: no problem after the last match.
write('layout-m2.mjs', lay, [(FORCE_A, FORCE_B),
      ("{bad(scope,`own seat out after the first move in ${RESIZE_MATCHES} matches: resizing not exercised`);return;}", "{return;}")])

UNR_A = "const chipIndex=chips.findIndex(c=>hitAt(drawnOrder,c.x,c.y)?.id===c.id)"
UNR_B = "const chipIndex=process.env.PROBE_UNREACHABLE==='1'?-1:chips.findIndex(c=>hitAt(drawnOrder,c.x,c.y)?.id===c.id)"
# Probe R24: PROBE_UNREACHABLE=1 treats every chip as covered.
write('verify-probe.mjs', ver, [(UNR_A, UNR_B)])
# M3: no reachability error outside 750x292.
write('verify-m3.mjs', ver, [(UNR_A, UNR_B), ("assert.ok(vw===750&&vh===292,`status chip: none reachable among ${chips.length}`);", "")])
print('ok', sorted(p.name for p in probes.iterdir()))
