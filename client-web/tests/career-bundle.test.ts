import assert from 'node:assert/strict';
import {mkdtemp, readdir, readFile, rm} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import test from 'node:test';
import {build} from 'vite';

test('production dist only contains career code and styles with the switch on, and never contains the converter', async () => {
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
    assert.equal(sources.some(source => /\/tools\/carriere\/src\/gioco\/motore\.ts$/.test(source)), active);
    assert.equal(names.some(name => /^career-.+\.css$/.test(name)), active);
    const scripts = await Promise.all(names.filter(name => name.endsWith('.js')).map(name => readFile(join(assets, name), 'utf8')));
    assert.equal(scripts.some(script => script.includes('Modificatori non applicati fino a CA-0f.')), active);
    assert.equal(scripts.some(script => script.includes('prototipi/carriere/storie/prova.md')), active);
  } finally {
    await rm(dist, {recursive: true, force: true});
  }
});
