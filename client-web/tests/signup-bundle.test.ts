import assert from 'node:assert/strict';
import {mkdtemp, readdir, readFile, rm} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import test from 'node:test';
import {build} from 'vite';

// DE-1c: BM_SIGNUP=0 closes the registration (online build). The closed code must not travel in the bundle, and the normal build
// must still carry it; each variant is built here whatever BM_SIGNUP the test run itself has, so one run proves both sides.
// Markers come from the form (public.tsx), its rules and answers (signup.ts), its endpoint (net/rest.ts) and the two entry points
// (home button, login line, hash). The unit tests of the form (public.test.ts) run without Vite's define and keep the open behaviour.
const markers = {
  endpoint: '/rest/sign-up',
  formField: 'Codice di verifica (sei cifre)',
  formConfirm: 'Conferma la password',
  formButton: 'Invia codice',
  formAnswer: 'Registrazione non disponibile in questo ambiente',
  formLogin: 'Hai già un account?',
  loginLine: 'Non hai un account?',
  homeButton: 'go-signup',
  hash: '#/registrati',
};
// Declared for the home page in both builds (the owner's words, with the typographic apostrophe of the rest of the page).
const aiLine = 'Le illustrazioni di questo gioco sono state create con l’aiuto di strumenti di intelligenza artificiale generativa.';

async function bundleOf(signup: string | undefined): Promise<string> {
  const dist = await mkdtemp(join(tmpdir(), 'bm-signup-dist-'));
  const saved = process.env.BM_SIGNUP;
  if (signup === undefined) delete process.env.BM_SIGNUP; else process.env.BM_SIGNUP = signup;
  try {
    await build({logLevel: 'silent', build: {outDir: dist}});
    const names = await readdir(join(dist, 'assets'));
    const files = await Promise.all(names.filter(n => /\.(js|css)$/.test(n)).map(n => readFile(join(dist, 'assets', n), 'utf8')));
    return [...files, await readFile(join(dist, 'index.html'), 'utf8')].join('\n');
  } finally {
    if (saved === undefined) delete process.env.BM_SIGNUP; else process.env.BM_SIGNUP = saved;
    await rm(dist, {recursive: true, force: true});
  }
}

test('BM_SIGNUP=0: the registration form, its endpoint and its entry points are not in the bundle; the normal build has them', async () => {
  const closed = await bundleOf('0'), open = await bundleOf(undefined);
  for (const [name, text] of Object.entries(markers)) {
    assert.equal(closed.includes(text), false, `closed build: «${name}» must not be shipped`);
    assert.equal(open.includes(text), true, `normal build: «${name}» must be shipped`);
  }
  assert.equal(closed.includes(aiLine), true, 'closed build: the line on the generated illustrations');
  assert.equal(open.includes(aiLine), true, 'normal build: the line on the generated illustrations');
});

test('only exactly BM_SIGNUP=0 closes the registration', async () => {
  for (const value of ['', '1', 'false', ' 0']) {
    assert.equal((await bundleOf(value)).includes(markers.endpoint), true, `BM_SIGNUP="${value}" is the normal build`);
  }
});
