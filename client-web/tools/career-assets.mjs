// CA-0g G2 (DC9 (4), DC11 (4) and (5)): the reduced derivatives of the career scenes and the three OFL fonts, in client-web/career-assets/
// (outside public/, so the normal build never sees them), with their inventory. The list comes from the packages and the scene cast through
// src/career/plan.ts, the same function the scene uses: nothing is listed by hand. The sources in docs/design/carriere/asset/ are only read.
// A missing scene image stops the build. An absent, misaligned or unusable alternate mouth is recorded and uses the approved portrait.
// Sizes (to be confirmed on the captures): portraits 1024 px high (683x1024 from 1024x1536, 2.7 MiB decoded instead of 6), backgrounds
// 1024 px high (the 1536x1024 sources are copied unchanged), sprites twice the height they take on a 1024 px background, never enlarged.
// Fonts: the original files of prototipi/carriere/font, unchanged, no subsets (reserved font names), each with its OFL.txt.
// Usage: node tools/career-assets.mjs [--check]   (--check rebuilds in memory and fails if the folder or the inventory differ)
// sharp is the C0 revision's pinned dependency (resize and WebP compression only), as in atlas.mjs.
import {createRequire} from 'node:module';
import {existsSync} from 'node:fs';
import {mkdir, readFile, readdir, rm, writeFile} from 'node:fs/promises';
import {createHash} from 'node:crypto';
import {dirname, join, relative} from 'node:path';
import {fileURLToPath} from 'node:url';
import {careerTextures, inheritsScene, MAX_PORTRAIT_CANVASES, nodeMeshShape} from '../src/career/plan.ts';
import {findMouthZone, mouthAlignment, MOUTH_ALIGNMENT_LIMIT, mouthCrop, mouthDifference} from '../src/career/mouth.ts';
import {MESH_BUFFER_BYTES, UPLOAD_ROWS} from '../src/career/mesh.ts';
import {BOARD_RASTERS} from '../src/career/board-assets.ts';

const sharp = createRequire(import.meta.url)('../../client-c0/revision/node_modules/sharp');
const client = fileURLToPath(new URL('..', import.meta.url));
const repo = join(client, '..');
const OUT = join(client, 'career-assets');
const CHECK = process.argv.includes('--check');
// The careers the client ships (DC9 (2): only the trial); same list as src/career/packages.ts.
const CAREERS = ['prova'];
const PORTRAIT_HEIGHT = 1024, BACKGROUND_HEIGHT = 1024, SPRITE_DENSITY = 2, QUALITY = 90;
const FONTS = [
  {dir: 'russoone', file: 'RussoOne-Regular.ttf', family: 'Russo One', use: 'scena di dialogo (G2): battute, nomi, pulsanti della scena',
   upstream: 'ofl/russoone/RussoOne-Regular.ttf', upstreamSha256: 'bc0abcc660bd8b7ad3000ecb2898a27c58a29a50f7ec81652fa12e75148d09df', report: 'docs/design/carriere/prototipo-fase-e.md'},
  {dir: 'leaguegothic', file: 'LeagueGothic-Variabile.ttf', family: 'League Gothic', use: 'lettere della bacheca (G5)',
   upstream: 'ofl/leaguegothic/LeagueGothic[wdth].ttf', upstreamSha256: '3b0e998c9a0034222394ffecdd383e6948259ad037b95555b139a217629ce1d0', report: 'docs/design/carriere/prototipo-fase-c.md'},
  {dir: 'caveatbrush', file: 'CaveatBrush-Regular.ttf', family: 'Caveat Brush', use: 'cartoncini e post-it della bacheca (G5)',
   upstream: 'ofl/caveatbrush/CaveatBrush-Regular.ttf', upstreamSha256: 'e565bd7bffd895ca64f8d1cb77c816b9b38d9c010246386a07c9648592f6f282', report: 'docs/design/carriere/prototipo-fase-h.md'},
];
const GOOGLE_FONTS = 'https://raw.githubusercontent.com/google/fonts/c30b221beb0c1da59d563feb91ec8656a1fa972a/';

const sha = data => createHash('sha256').update(data).digest('hex');
const slash = path => path.replaceAll('\\', '/');
const json = async path => JSON.parse(await readFile(path, 'utf8'));
const cast = await json(join(repo, 'tools/carriere/cast.json'));
const sourceRoot = join(repo, cast.radiceAsset);
const imageRoot = slash(cast.radiceAsset).split('/').filter(Boolean).at(-1);  // «tutorial»
const has = path => existsSync(join(sourceRoot, path));

const careers = {}, packages = new Map(), wanted = new Map(), candidates = new Map();
for (const id of CAREERS) {
  const pkg = await json(join(repo, `tools/carriere/pacchetti/${id}.json`));
  packages.set(id, pkg);
  // This pass asks the very same plan for candidate crops, including absent sources so they are reported.
  const nodes = careerTextures(pkg.carriera, cast, path => path.startsWith('bocche/') || has(path));
  for (const list of Object.values(nodes)) for (const {path, kind, mouth} of list) {
    if (mouth) candidates.set(path, mouth);
    else wanted.set(path, kind);
  }
}
const missing = [...wanted.keys()].filter(path => !has(path));
if (missing.length) throw new Error(`Immagini senza sorgente in ${cast.radiceAsset}: ${missing.join(', ')}`);

function target(path, kind, width, height) {
  if (kind === 'portrait') return Math.min(height, PORTRAIT_HEIGHT);
  if (kind === 'background') return Math.min(height, BACKGROUND_HEIGHT);
  const id = Object.keys(cast.sprite).find(key => Object.values(cast.sprite[key].pose).includes(path));
  const share = Math.max(cast.sprite[id].altezza, cast.sprite[id].verticale?.altezza ?? 0);
  return Math.min(height, Math.ceil(share * 1024 * SPRITE_DENSITY));
}

const produced = new Map();  // relative path in career-assets -> bytes
const files = [];
for (const [path, kind] of [...wanted].sort(([a], [b]) => a.localeCompare(b))) {
  const source = await readFile(join(sourceRoot, path));
  const meta = await sharp(source).metadata();
  const height = target(path, kind, meta.width, meta.height);
  const copied = height === meta.height;
  const data = copied ? source : await sharp(source).resize({height, kernel: 'lanczos3'})
    .webp({quality: QUALITY, alphaQuality: 100, effort: 6, smartSubsample: true}).toBuffer();
  const out = await sharp(data).metadata();
  const file = `${imageRoot}/${path}`;
  produced.set(file, data);
  files.push({file, kind, source: slash(join(cast.radiceAsset, path)), sourceSha256: sha(source), sourceWidth: meta.width, sourceHeight: meta.height,
    width: out.width, height: out.height, bytes: data.length, decodedBytes: out.width * out.height * 4, sha256: sha(data),
    author: 'imagegen, illustrazioni del tutorial delle carriere approvate dal proprietario (registro in docs/design/carriere/asset/tutorial/registro.md)',
    license: 'Diritti riservati del progetto',
    modifications: copied ? 'nessuna: copia del file consegnato, già alla misura voluta'
      : `ridotto a ${out.width}x${out.height} (lanczos3, alfa premoltiplicato), WebP qualità ${QUALITY}, alfa 100, effort 6, smartSubsample; metadati rimossi`});
}

const mouths = {};
const raw = (data, width, height, kernel) =>
  sharp(data).resize({width, height, fit: 'fill', kernel}).toColourspace('srgb').ensureAlpha().raw().toBuffer();
for (const [path, {source: pathSource, portrait, zone: castZone}] of [...candidates].sort(([a], [b]) => a.localeCompare(b))) {
  const reject = (fallback, alignment = null) => {
    mouths[path] = {fallback, alignment};
    console.warn(`Ripiego della scena: ${portrait} → bocca ferma (${fallback})`);
  };
  if (!has(pathSource)) { reject('sorgente della bocca assente'); continue; }
  const source = await readFile(join(sourceRoot, pathSource));
  const approved = await readFile(join(sourceRoot, portrait));
  const derived = produced.get(`${imageRoot}/${portrait}`);
  const original = await sharp(source).metadata();
  const reference = await sharp(approved).metadata();
  if (original.width !== reference.width || original.height !== reference.height) {
    reject(`misura ${original.width}×${original.height} diversa dal ritratto approvato ${reference.width}×${reference.height}`);
    continue;
  }
  const gridWidth = 128, gridHeight = 192;
  const [closedSmall, openSmall] = await Promise.all([approved, source].map(data => raw(data, gridWidth, gridHeight, 'linear')));
  const diff = mouthDifference(closedSmall, openSmall);
  const alignment = mouthAlignment(diff, gridWidth, gridHeight, castZone);
  if (alignment === null || alignment > MOUTH_ALIGNMENT_LIMIT) {
    reject(alignment === null ? 'griglia di allineamento senza punti' : `allineamento: ${(100 * alignment).toFixed(2)}% fuori zona, massimo 1%`, alignment);
    continue;
  }
  const zone = findMouthZone(diff, gridWidth, gridHeight, castZone);
  if (!zone) { reject('nessuna differenza nella zona del cast', alignment); continue; }
  const {width, height} = await sharp(derived).metadata();
  const [closed, open] = await Promise.all([derived, source].map(data => raw(data, width, height, 'lanczos3')));
  const crop = mouthCrop(closed, open, width, height, zone);
  if (!crop.pixels.some((alpha, i) => i % 4 === 3 && alpha !== 0)) { reject('nessun colore utilizzabile a due pixel dal contorno', alignment); continue; }
  const data = await sharp(Buffer.from(crop.pixels), {raw: {width: crop.width, height: crop.height, channels: 4}}).webp({lossless: true}).toBuffer();
  const file = `${imageRoot}/${path}`;
  produced.set(file, data);
  mouths[path] = {x: crop.x, y: crop.y, zone, alignment};
  files.push({file, kind: 'mouth', portrait: `${imageRoot}/${portrait}`,
    source: slash(join(cast.radiceAsset, pathSource)), sourceSha256: sha(source), sourceWidth: original.width, sourceHeight: original.height,
    width: crop.width, height: crop.height, bytes: data.length, decodedBytes: crop.width * crop.height * 4, sha256: sha(data),
    author: 'imagegen, bocca approvata dal proprietario (registro in docs/design/carriere/asset/tutorial/registro.md)',
    license: 'Diritti riservati del progetto',
    modifications: 'ritaglio del solo colore della bocca, allineamento sulla griglia 128×192, ellisse sfumata e maschera erosa di 2 px; WebP senza perdita'});
}
const hasDerived = path => produced.has(`${imageRoot}/${path}`);
for (const {path: file, size, kind} of BOARD_RASTERS) {
  const sourcePath = `docs/design/carriere/asset/${file}`;
  const source = await readFile(join(repo, sourcePath));
  const original = await sharp(source).metadata();
  const data = await sharp(source).resize(size, size, {kernel: 'lanczos3'})
    .webp({quality: QUALITY, alphaQuality: 100, effort: 6, smartSubsample: true}).toBuffer();
  produced.set(file, data);
  files.push({file, kind, source: sourcePath, sourceSha256: sha(source), sourceWidth: original.width, sourceHeight: original.height,
    width: size, height: size, bytes: data.length, decodedBytes: size * size * 4, sha256: sha(data),
    author: 'imagegen, cornice e puntine approvate dal proprietario (registro in docs/design/carriere/asset/bacheca/registro.md)',
    license: 'Diritti riservati del progetto', modifications: `ridotto a ${size}×${size} alla misura disegnata, WebP qualità ${QUALITY}, alfa 100`});
}
for (const [id, pkg] of packages) {
  const nodes = careerTextures(pkg.carriera, cast, hasDerived);
  careers[id] = {package: `tools/carriere/pacchetti/${id}.json`, version: pkg.versione,
    inheritsScene: pkg.carriera.nodi.filter(node => inheritsScene(pkg.carriera, node.id)).map(node => node.id),
    board: BOARD_RASTERS.map(item => item.path),
    nodes: Object.fromEntries(Object.entries(nodes).map(([node, list]) => [node, list.map(item => `${imageRoot}/${item.path}`)])),
    mesh: Object.fromEntries(pkg.carriera.nodi.map(node => [node.id, nodeMeshShape(pkg.carriera, cast, node.id, hasDerived)]))};
}

const fonts = [];
for (const font of FONTS) {
  const from = `prototipi/carriere/font/${font.dir}`;
  const data = await readFile(join(repo, from, font.file)), licence = await readFile(join(repo, from, 'OFL.txt'));
  if (!/SIL Open Font License, Version 1\.1/.test(licence.toString('utf8'))) throw new Error(`${font.family}: OFL.txt senza la licenza OFL 1.1`);
  // The file must be the one downloaded from the pinned Google Fonts commit (hash in the prototype phase report): unchanged, no subset.
  if (sha(data) !== font.upstreamSha256) throw new Error(`${font.family}: ${font.file} diverso dall'originale (${font.report})`);
  const file = `font/${font.dir}/${font.file}`, licenseFile = `font/${font.dir}/OFL.txt`;
  produced.set(file, data);
  produced.set(licenseFile, licence);
  fonts.push({file, family: font.family, license: 'SIL Open Font License 1.1', licenseFile, licenseSha256: sha(licence),
    source: `${from}/${font.file}`, sourceSha256: sha(data), url: `${GOOGLE_FONTS}${font.upstream}`, upstreamSha256: font.upstreamSha256, provenance: font.report,
    bytes: data.length, sha256: sha(data), modifications: 'nessuna: file originale, senza sottoinsiemi (nomi riservati OFL)', use: font.use});
}

const inventory = {
  version: 3, block: 'CA-0g G5',
  rule: 'DC9 (4) e DC11 (4)-(5) del piano CA-0: asset delle carriere fuori da public/ e dalla build normale, caricati per carriera solo a interruttore acceso; derivati ridotti alla misura con cui si disegnano; font OFL nei file originali con licenza e impronta. Generato da client-web/tools/career-assets.mjs: non si scrive a mano.',
  tool: `client-web/tools/career-assets.mjs, src/career/plan.ts; sharp ${sharp.versions?.sharp ?? '?'}, libvips ${sharp.versions?.vips ?? '?'}, libwebp ${sharp.versions?.webp ?? '?'}`,
  sizes: {portraitHeight: PORTRAIT_HEIGHT, backgroundHeight: BACKGROUND_HEIGHT, spriteDensity: SPRITE_DENSITY, quality: QUALITY, portraitCanvases: MAX_PORTRAIT_CANVASES,
    uploadRows: UPLOAD_ROWS, meshBufferBytes: MESH_BUFFER_BYTES},
  careers, files, fonts, mouths,
};
produced.set('inventory.json', Buffer.from(`${JSON.stringify(inventory, null, 2)}\n`));

const walk = async dir => existsSync(dir) ? (await readdir(dir, {withFileTypes: true, recursive: true}))
  .filter(entry => entry.isFile()).map(entry => slash(relative(OUT, join(entry.parentPath, entry.name)))) : [];
const present = await walk(OUT);
if (CHECK) {
  const problems = [];
  for (const [file, data] of produced) {
    if (!present.includes(file)) problems.push(`${file}: manca`);
    else if (sha(await readFile(join(OUT, file))) !== sha(data)) problems.push(`${file}: diverso da quello che si genererebbe`);
  }
  for (const file of present) if (!produced.has(file)) problems.push(`${file}: in più`);
  if (problems.length) { console.error(problems.join('\n')); process.exit(1); }
  console.log(JSON.stringify({check: 'ok', files: produced.size}));
} else {
  for (const file of present) if (!produced.has(file)) await rm(join(OUT, file));
  for (const [file, data] of produced) { await mkdir(dirname(join(OUT, file)), {recursive: true}); await writeFile(join(OUT, file), data); }
  console.log(JSON.stringify({files: files.map(f => `${f.file} ${f.width}x${f.height} ${f.bytes}`), fonts: fonts.map(f => f.file),
    bytes: files.reduce((sum, f) => sum + f.bytes, 0) + fonts.reduce((sum, f) => sum + f.bytes, 0)}, null, 1));
}
