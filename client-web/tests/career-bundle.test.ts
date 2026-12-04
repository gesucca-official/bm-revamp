import assert from 'node:assert/strict';
import {mkdtemp, readdir, readFile, rm} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import test from 'node:test';
import {build} from 'vite';
import {createHash} from 'node:crypto';
import {fileURLToPath} from 'node:url';

test('production dist only contains career code, styles and assets with the switch on, and never contains the converter', async () => {
  const active = process.env.BM_CAREERS === '1';
  const dist = await mkdtemp(join(tmpdir(), 'bm-career-dist-'));
  try {
    await build({logLevel: 'silent', build: {outDir: dist, sourcemap: 'hidden'}});
    const assets = join(dist, 'assets');
    const names = await readdir(assets);
    const maps = await Promise.all(names.filter(name => name.endsWith('.js.map')).map(async name =>
      (JSON.parse(await readFile(join(assets, name), 'utf8')).sources as string[])));
    const sources = maps.flat().map(source => source.replaceAll('\\', '/'));
    assert.ok(sources.length > 0, 'production chunks provide a source inventory');
    assert.equal(sources.some(source => /\/tools\/carriere\/src\/converti\.ts$/.test(source)), false);
    assert.equal(sources.some(source => /\/src\/career\/source\.ts$/.test(source)), active);
    assert.equal(sources.some(source => /\/src\/career\/board\.tsx$/.test(source)), active);
    assert.equal(sources.some(source => /\/tools\/carriere\/src\/gioco\/motore\.ts$/.test(source)), active);
    assert.equal(names.some(name => /^career-.+\.css$/.test(name)), active);
    const scripts = await Promise.all(names.filter(name => name.endsWith('.js')).map(name => readFile(join(assets, name), 'utf8')));
    assert.equal(scripts.some(script => script.includes('Modificatori non ancora applicati dal gioco.')), active);
    // CA-0f F4 (DC32): the career source is the server; no local save, no simulated match, no «Ricomincia da capo» in any build.
    assert.equal(scripts.some(script => script.includes('/app/career/')), active);
    for (const gone of ['bm:career:', 'Incontro simulato', 'Ricomincia da capo', 'Modificatori non applicati fino a CA-0f.']) {
      assert.equal(scripts.some(script => script.includes(gone)), false, gone);
    }
    assert.equal(sources.some(source => /\/src\/career\/builtin\.ts$/.test(source)), active);
    assert.equal(scripts.some(script => script.includes('prototipi/carriere/storie/prova.md')), active);
    // DC9 (4), DC11 (4)-(5): only the enabled build ships the trial images, board and three original fonts.
    // Recognised by SHA-256 against their inventory.
    const inventory = JSON.parse(await readFile(fileURLToPath(new URL('../career-assets/inventory.json', import.meta.url)), 'utf8'));
    const known = new Map<string, string>([...inventory.files, ...inventory.fonts].map((entry: {sha256: string; file: string}) => [entry.sha256, entry.file]));
    const shipped: string[] = [];
    for (const name of names) {
      const hash = createHash('sha256').update(await readFile(join(assets, name))).digest('hex');
      if (known.has(hash)) shipped.push(known.get(hash)!);
    }
    const trial = [...new Set(Object.values(inventory.careers.prova.nodes as Record<string, string[]>).flat())];
    const fonts = ['font/russoone/RussoOne-Regular.ttf', 'font/leaguegothic/LeagueGothic-Variabile.ttf', 'font/caveatbrush/CaveatBrush-Regular.ttf'];
    assert.deepEqual(shipped.sort(), active ? [...trial, ...inventory.careers.prova.board, ...fonts].sort() : []);
    assert.equal(names.some(name => /\.(ttf|otf|woff2?|eot)$/i.test(name)), active, 'a font file only with the switch on');
  } finally {
    await rm(dist, {recursive: true, force: true});
  }
});
