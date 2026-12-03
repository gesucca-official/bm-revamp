// CA-0g G6: the board of the prototype and of the client side by side, in the same state, and a sheet of frames of the G6 board moving.
// It needs both previews running: the prototype (BM_PROTO, default http://127.0.0.1:4330) and the Careers client (BM_CLIENT, default
// http://127.0.0.1:4336). Pictures go to BM_CAPTURE_OUT (default %TEMP%/bm-career-captures).
// States, each at 1366×768 and 390×844: the first opening, two seconds in (before the loose letter trembles); the board after node A with
// «con Mara», eleven seconds in (notes come off, then the loose letter of this opening, prova:allenta:1:1, trembles and falls).
import {chromium} from '@playwright/test';
import {mkdir, readFile, writeFile} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {join} from 'node:path';

const {carriera: trial} = JSON.parse(await readFile(new URL('../../tools/carriere/pacchetti/prova.json', import.meta.url), 'utf8'));
const proto = process.env.BM_PROTO ?? 'http://127.0.0.1:4330';
const client = process.env.BM_CLIENT ?? 'http://127.0.0.1:4336';
const out = process.env.BM_CAPTURE_OUT ?? join(tmpdir(), 'bm-career-captures');
const SIZES = {1366: {width: 1366, height: 768}, 390: {width: 390, height: 844}};
const button = (page, name) => page.getByRole('button', {name, exact: true}).first();

/** Both sides: open the trial's board and, for «dopo-a», play node A choosing Mara. Returns when the board is on screen again. */
const sides = {
  prototipo: {
    async open(page) {
      await page.goto(proto);
      await page.getByTestId('apri-prova').click();
      await page.getByTestId('mappa-continua').waitFor();
    },
    async nodeA(page) {
      await page.getByTestId('mappa-continua').click();
      const mara = button(page, 'con Mara');
      for (let i = 0; i < 80 && !await mara.isVisible(); i++) {
        const skip = page.getByTestId('salta');
        if (await skip.isVisible()) await skip.click().catch(() => {});
        else await page.getByTestId('scena').click({position: {x: 20, y: 20}}).catch(() => {});
        await page.waitForTimeout(250);
      }
      await mara.click();
      await page.getByTestId('mappa-continua').waitFor();
    },
  },
  g6: {
    async open(page) {
      await page.goto(`${client}/#/carriera/prova`);
      await page.locator('.career-board[data-ready=yes]').waitFor();
    },
    async nodeA(page) {
      await page.locator('[data-board-continue]').click();
      const mara = button(page, 'con Mara');
      for (let i = 0; i < 80 && !await mara.isVisible(); i++) {
        if (await page.locator('.career-next.cut').count()) await page.waitForTimeout(750);
        await button(page, 'Avanti').click({timeout: 1500}).catch(() => {});
        await page.waitForTimeout(120);
      }
      await mara.click();
      await page.locator('.career-board[data-ready=yes]').waitFor();
    },
  },
};

const STATES = {
  'prima-apertura': {after: 2000, play: null},
  'dopo-a': {after: 11000, play: 'nodeA'},
};

const browser = await chromium.launch({channel: 'msedge'});
try {
  await mkdir(out, {recursive: true});
  const saved = [];
  for (const [state, {after, play}] of Object.entries(STATES)) for (const [sizeKey, viewport] of Object.entries(SIZES)) {
    const shots = {};
    for (const [name, side] of Object.entries(sides)) {
      const context = await browser.newContext({viewport, deviceScaleFactor: 1});
      const page = await context.newPage();
      page.setDefaultTimeout(20000);
      await side.open(page);
      if (play) await side[play](page);
      await page.waitForTimeout(after);
      shots[name] = (await page.screenshot({type: 'jpeg', quality: 80})).toString('base64');
      await context.close();
    }
    // Side by side, prototype on the left: one picture laid out in a blank page.
    const page = await browser.newPage({viewport: {width: viewport.width * 2 + 12, height: viewport.height + 28}, deviceScaleFactor: 1});
    await page.setContent(`<body style="margin:0;background:#222;color:#eee;font:13px sans-serif;display:flex;gap:12px">${
      Object.entries(shots).map(([name, data]) => `<figure style="margin:0"><figcaption style="height:28px;line-height:28px;padding-left:6px">${name}</figcaption>`
        + `<img src="data:image/jpeg;base64,${data}" style="display:block"></figure>`).join('')}</body>`);
    await page.waitForLoadState('load');
    const file = join(out, `confronto-${state}-${sizeKey}.jpg`);
    await page.screenshot({path: file, type: 'jpeg', quality: 78});
    await page.close();
    saved.push(file);
    console.log(file);
  }

  // The board in motion, as a sheet of frames (a video needs Playwright's ffmpeg, not installed here): the G6 board after node A (notes
  // coming off, the letter that trembles, falls and is dragged back), then node B and the pin's travel with the highlighter.
  const frames = [];
  const page = await browser.newPage({viewport: {width: 960, height: 540}, deviceScaleFactor: 1});
  page.setDefaultTimeout(30000);
  const shoot = async label => frames.push({label, data: (await page.screenshot({type: 'jpeg', quality: 70})).toString('base64')});
  const at = async (since, seconds, label) => { await page.waitForTimeout(Math.max(0, since + seconds * 1000 - Date.now())); await shoot(label); };
  await sides.g6.open(page);
  await sides.g6.nodeA(page);
  let since = Date.now();
  for (const [seconds, label] of [[0.2, 'dopo A, 0,2 s'], [0.9, '0,9 s: il post-it si piega'], [1.4, '1,4 s: cade'], [7.0, '7 s: la lettera trema'],
    [9.0, '9 s: è caduta']]) await at(since, seconds, label);
  const live = page.locator('.career-board-live');
  await live.and(page.locator('[data-letter=down]')).waitFor();
  // Drag the letter from the ground to its place, as the player does (the offset of [data-loose] is in board units).
  const {from, to} = await page.evaluate(() => {
    const grab = document.querySelector('.career-board-loose').getBoundingClientRect();
    const letter = document.querySelector('[data-loose]');
    const [dx, dy] = /translate\(([-\d.]+) ([-\d.]+)\)/.exec(letter.getAttribute('transform')).slice(1).map(Number);
    const {a: scale} = letter.ownerSVGElement.getScreenCTM();
    const from = {x: grab.x + grab.width / 2, y: grab.y + grab.height / 2};
    return {from, to: {x: from.x - dx * scale, y: from.y - dy * scale}};
  });
  await page.mouse.move(from.x, from.y);
  await page.mouse.down();
  await page.mouse.move((from.x + to.x) / 2, (from.y + to.y) / 2, {steps: 15});
  await shoot('la lettera trascinata');
  await page.mouse.move(to.x, to.y, {steps: 15});
  await page.mouse.up();
  await page.waitForTimeout(800);
  await shoot('al suo posto');
  // Node B, from its card.
  await button(page, trial.nodi[1].titolo).click();
  await button(page, 'Entra').click();
  const win = button(page, 'Vinci');
  for (let i = 0; i < 80 && !await win.isVisible(); i++) {
    await button(page, 'Avanti').click({timeout: 1500}).catch(() => {});
    await page.waitForTimeout(120);
  }
  await win.click();
  await page.locator('.career-board[data-ready=yes]').waitFor();
  since = Date.now();
  for (const [seconds, label] of [[0.3, 'dopo B, 0,3 s'], [1.5, '1,5 s: lo spillo viaggia'], [2.0, '2,0 s'], [2.5, '2,5 s: il cerchio si traccia'],
    [3.5, '3,5 s: fermo']]) await at(since, seconds, label);
  await page.close();
  const sheet = await browser.newPage({viewport: {width: 4 * 480 + 5 * 8, height: Math.ceil(frames.length / 4) * (270 + 24 + 8) + 8}, deviceScaleFactor: 1});
  await sheet.setContent(`<body style="margin:0;padding:8px;background:#222;color:#eee;font:13px sans-serif;display:grid;grid-template-columns:repeat(4,480px);gap:8px">${
    frames.map(f => `<figure style="margin:0"><figcaption style="height:24px;line-height:24px">${f.label}</figcaption><img src="data:image/jpeg;base64,${f.data}" style="display:block;width:480px;height:270px"></figure>`).join('')}</body>`);
  await sheet.waitForLoadState('load');
  const file = join(out, 'bacheca-in-movimento.jpg');
  await sheet.screenshot({path: file, type: 'jpeg', quality: 78, fullPage: true});
  await sheet.close();
  saved.push(file);
  await writeFile(join(out, 'catture.json'), JSON.stringify({proto, client, saved}, null, 1));
  console.log(`Catture in ${out}`);
} finally {
  await browser.close();
}
