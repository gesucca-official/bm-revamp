// CA-0f F4 (DC32 (3)): the ending of the «prova» with the REAL server, tried once and not repeatable. The browser cannot force an outcome,
// so this plays the career matches as a player would, with the random moves of verify-modes.mjs (playOut): node A, its first option, node
// B and its match, retried until it is won, then node D and its match, retried until it is won. A won match in node D is the goal. The
// whole try has a cap fixed beforehand (BM_ENDING_MINUTES, default 45): not winning within it is not a red, the report says so and the
// ending with the real server is left to the owner's own play.
// Starts the jar on a temporary database (profile local, seed accounts, port 8080; tests/career-verify-server.mjs) and plays as devAlice
// through a preview of a dist built with the careers switch on at BM_CLIENT (default http://127.0.0.1:4321). Exclusive: alone on the
// machine. Output in BM_OUT (default %TEMP%/bm-career-ending): career-ending.json and captures.
// CA-0f F6 (DC35 (2)): at the end of every match it checks the career outcome panel, «Continua» and «Ultimo turno» only, and leaves with
// «Continua»; a different panel stops the try with an error (exit 1), unlike not winning within the cap.
import {chromium} from '@playwright/test';
import {mkdir, writeFile} from 'node:fs/promises';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import {careerPage, startServer} from '../tests/career-verify-server.mjs';

const base = process.env.BM_CLIENT ?? 'http://127.0.0.1:4321';
const out = process.env.BM_OUT ?? join(tmpdir(), 'bm-career-ending');
const minutes = Number(process.env.BM_ENDING_MINUTES ?? 45);
const deadline = Date.now() + minutes * 60000;
await mkdir(out, {recursive: true});
const report = {date: new Date().toISOString(), base, minutes, matches: [], captures: [], won: false};

const center = h => h.kind === 'hand' ? {x: h.x - h.w * .22, y: h.y} : {x: h.x, y: h.y};
const shuffle = a => [...a].sort(() => Math.random() - .5);

// One match at the table with random cards and targets: the server decides legality (verify-modes.mjs, playOut, one player).
async function playOut(page, budget) {
  const state = () => page.evaluate(() => window.__bm?.state ?? null);
  const wait = async (predicate, ms, what) => {
    const end = Math.min(Date.now() + ms, budget);
    while (Date.now() < end) { const s = await state(); if (s && predicate(s)) return s; if (!s && await page.locator('.career-screen').count()) return null; await page.waitForTimeout(100); }
    throw new Error(`tavolo: ${what}`);
  };
  const tap = async h => { const c = center(h); await page.mouse.click(c.x, c.y); await page.waitForTimeout(60); };
  const cancel = async () => { await page.keyboard.press('Escape'); await page.waitForTimeout(60); };
  let turns = 0;
  for (let guard = 0; guard < 200; guard++) {
    let s = await wait(x => x.over || x.message.startsWith('Sei fuori') || (x.phase === 'choose' && x.hits.some(h => h.kind === 'hand')), 120000, 'fase di scelta');
    if (!s || s.over || s.message.startsWith('Sei fuori')) return {turns, state: s};
    const turn = s.turn;
    let sent = false;
    for (const card of shuffle(s.order)) {
      s = await state(); if (!s || s.turn !== turn || s.over) break;
      const own = s.hits.find(h => h.id === card.key); if (!own) continue;
      await tap(own);
      s = await state(); if (s?.selected !== card.key) continue;
      const persons = s.hits.filter(h => h.kind === 'person'), items = s.hits.filter(h => h.kind === 'item');
      let aimed = false;
      for (const t of [...persons.filter(x => !x.id.endsWith(s.me)), ...persons, ...items]) {
        const now = await state(); const h = now?.hits.find(x => x.id === t.id); if (!h) continue;
        if (now.selected !== card.key) { const o = now.hits.find(x => x.id === card.key); if (o) await tap(o); }
        await tap(h);
        if ((await state())?.target) { aimed = true; break; }
      }
      if (!aimed) { await cancel(); continue; }
      s = await state();
      if (s.message.includes('scartare')) {
        let ok = false;
        for (const r of s.hits.filter(h => h.kind === 'hand' && h.id !== card.key)) { await tap(r); if ((await state())?.discard) { ok = true; break; } }
        if (!ok) { await cancel(); continue; }
      }
      if (!(await page.getByTestId('confirm').isEnabled())) { await cancel(); continue; }
      const before = s.commands;
      await page.getByTestId('confirm').click();
      // Dialogs the client may open before the move leaves (R8): answer them.
      for (let i = 0; i < 50 && (await state())?.commands === before; i++) {
        const discard = page.getByRole('button', {name: 'Sì, scarta e gioca'}), option = page.getByTestId('search-option');
        if (await discard.count()) await discard.first().click({timeout: 3000}).catch(() => {});
        else if (await option.count()) await option.first().click({timeout: 3000}).catch(() => {});
        await page.waitForTimeout(100);
      }
      s = await wait(x => x.over || x.turn !== turn || x.phase === 'pending' || (x.phase === 'choose' && x.message.startsWith('Rifiutata')), 20000, 'risposta del server');
      if (s && s.phase === 'choose' && s.message.startsWith('Rifiutata') && s.turn === turn) { await cancel(); continue; }
      sent = true; turns++; break;
    }
    if (!sent && !(await state())?.over) throw new Error(`nessuna carta giocabile al turno ${turn}`);
    await wait(x => x.over || x.turn !== turn || x.message.startsWith('Sei fuori'), 120000, 'turno risolto');
  }
  throw new Error('la partita non è finita');
}

const browser = await chromium.launch({channel: 'msedge', headless: process.env.BM_HEADED !== '1'});
const server = await startServer('career-ending');
const p = await careerPage(browser, base);
const {page} = p;
const button = name => page.getByRole('button', {name, exact: true}).first();
const visible = locator => locator.isVisible().catch(() => false);
const shot = async name => { const file = `ending-${name}.jpg`; await page.screenshot({path: join(out, file), type: 'jpeg', quality: 70}); report.captures.push(file); };
try {
  await page.goto(`${base}/#/carriera/prova`);
  await p.signIn();
  await page.locator('.career-board[data-ready=yes]').waitFor({timeout: 30000});
  let idle = 0;
  while (!report.won) {
    if (Date.now() > deadline) { report.stop = `tetto di ${minutes} minuti raggiunto`; break; }
    if (await visible(button('Gioca'))) {
      idle = 0;
      const before = p.lastState();
      const nodo = before.stato.giro.nodo;
      await button('Gioca').click();
      await p.tableUp();
      const started = await p.waitState(s => s.revision > before.revision && s.partita?.inCorso, 'Gioca');
      const begun = Date.now();
      await page.getByText('Preparo il tavolo…').waitFor({state: 'hidden', timeout: 30000});
      const match = {nodo, gameId: started.partita.gameId, alleato: started.partita.alleato, modo: started.partita.modo};
      report.matches.push(match);
      if (report.matches.length === 1) await shot('tavolo');
      const played = await playOut(page, deadline);
      match.turns = played.turns;
      match.winner = played.state?.winner ?? null;
      // The end of the match (CA-0f F6, DC35 (2)): the panel of a career match has one «Continua» beside «Ultimo turno» (and «Resta a
      // guardare» when out), never «Nuova partita» or «Torna all’hub»; «Continua» goes back to the scene. The panel comes after the last
      // resolution is shown; the scene, mounted again, reopens and reads the outcome. No other verification reaches this panel: the
      // forfeit of career-verify-server.mjs leaves the table without it, the double of career-verify.mjs opens no table.
      const panel = page.getByRole('region', {name: 'Esito'});
      await panel.getByTestId('continue').waitFor({timeout: 120000});
      const labels = (await panel.getByRole('button').allInnerTexts()).map(label => label.trim());
      match.panel = labels;
      const expected = ['Continua', 'Ultimo turno'];
      if (labels.filter(label => label !== 'Resta a guardare').join('|') !== expected.join('|'))
        throw new Error(`pannello di fine partita di carriera: ${labels.join(' | ')} (atteso ${expected.join(' | ')})`);
      if (report.matches.length === 1) await shot('esito');
      await panel.getByTestId('continue').click();
      const outcome = await p.waitState(s => s.partita?.gameId === match.gameId && s.partita.inCorso === false, 'esito', 60000);
      Object.assign(match, {esito: outcome.partita.esito, valida: outcome.partita.valida, motivo: outcome.partita.motivo, revision: outcome.revision,
        seconds: Math.round((Date.now() - begun) / 1000)});
      console.log(`partita ${report.matches.length} in ${nodo}: ${match.esito} (${match.turns} turni, ${match.seconds} s)`);
      await page.locator('.career-screen').waitFor({timeout: 30000});
      match.backToScene = true;
      if (match.esito === 'vittoria' && nodo === 'nodo-d') {
        report.won = true;
        await page.locator('.career-stage[data-ready=yes], .career-board[data-ready=yes]').first().waitFor({timeout: 30000});
        await shot('vinta-in-d');
      }
      continue;
    }
    if (await visible(button('Ritenta'))) { idle = 0; const before = p.lastState(); await button('Ritenta').click(); await p.waitState(s => s.revision > before.revision, 'Ritenta'); continue; }
    if (await visible(button('Salta il ritento'))) { idle = 0; const before = p.lastState(); await button('Salta il ritento').click(); await p.waitState(s => s.revision > before.revision, 'Salta il ritento'); continue; }
    if (await visible(button('Salta'))) { idle = 0; const before = p.lastState(); await button('Salta').click(); await p.waitState(s => s.revision > before.revision, 'Salta'); continue; }
    const choice = page.locator('.career-scene .career-actions button').first();
    if (await visible(choice)) { idle = 0; const before = p.lastState(); await choice.click(); await p.waitState(s => s.revision > before.revision, 'scelta'); continue; }
    const next = page.locator('[data-board-continue]');
    if (await visible(next)) {
      idle = 0;
      const id = await next.getAttribute('data-board-continue');
      if (!['nodo-a', 'nodo-b', 'nodo-d'].includes(id)) throw new Error(`la bacheca porta a ${id}, fuori dal percorso A, B, D`);
      const before = p.lastState();
      await next.click();
      await p.waitState(s => s.revision > before.revision, `entra in ${id}`);
      await page.locator('.career-stage[data-ready=yes]').waitFor({timeout: 30000});
      continue;
    }
    // Nothing to tap: a screen this try does not know (an error, a notice). Stop after 30 s with a capture instead of spinning.
    if (++idle > 120) throw new Error(`nessun controllo noto da 30 s: ${(await page.locator('.career-screen').innerText().catch(() => '')).slice(0, 300)}`);
    await page.waitForTimeout(250);
    continue;
  }
  const sends = p.careerSends();
  report.noOutcomeSent = sends.every(f => !/"tipo":"(vinci|perdi)"/.test(f.body));
  report.errors = p.errors;
} catch (error) {
  report.error = String(error?.stack ?? error);
  await page.screenshot({path: join(out, 'ending-errore.png')}).catch(() => {});
} finally {
  report.end = new Date().toISOString();
  report.serverLog = join(server.data, 'server.log');
  await page.close().catch(() => {});
  await server.stop();
  await browser.close();
  await writeFile(join(out, 'career-ending.json'), JSON.stringify(report, null, 1));
  console.log(JSON.stringify({won: report.won, matches: report.matches.length, stop: report.stop, error: report.error?.split('\n')[0], out}));
  if (report.error) process.exitCode = 1;
}
