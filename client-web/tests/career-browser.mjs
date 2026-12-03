// Run against the Careers preview (CA-0g G1, adapted to the G2 scene). BM_CAREER_HUB=1 also checks the signed-in route against the seeded local server.
import {chromium, expect} from '@playwright/test';
import assert from 'node:assert/strict';
import {readFile} from 'node:fs/promises';

const load = async path => JSON.parse(await readFile(new URL(path, import.meta.url), 'utf8'));
const traces = await load('../../tools/carriere/tracce/prova.json');
const {carriera: trial} = await load('../../tools/carriere/pacchetti/prova.json');
const base = process.env.BM_CLIENT ?? 'http://127.0.0.1:4320';
const hash = '#/carriera/prova';
const title = trial.titolo;
const start = trial.nodi.find(node => node.id === trial.inizio).titolo;
const browser = await chromium.launch({channel: 'msedge'});

try {
  for (const [width, height] of [[844, 390], [390, 844]]) {
    const page = await browser.newPage({viewport: {width, height}});
    const errors = [];
    const playRequests = [];
    page.on('pageerror', error => errors.push(error.message));
    page.on('request', request => {
      if (/\/(rest|ws)\//.test(new URL(request.url()).pathname)) playRequests.push(request.url());
    });
    try {
      await page.goto(`${base}/${hash}`);
      const screen = page.getByRole('main', {name: 'Carriera'});
      const scene = screen.getByRole('group', {name: 'Scena'});
      const board = screen.locator('.career-board[data-ready=yes]');
      const button = name => screen.getByRole('button', {name, exact: true});
      const checkBoardProgress = async (label) => {
        await button('Progressi').click();
        const progress = screen.getByRole('dialog', {name: 'Progressi'});
        await expect(progress.getByText(label, {exact: false})).toBeVisible();
        await progress.getByRole('button', {name: 'Chiudi'}).click();
      };
      await expect(screen.getByRole('heading', {name: title})).toBeVisible();
      await expect(board).toBeVisible();
      // G6: the loose letter of the first opening falls after a few seconds; from the keyboard it goes back without dragging.
      const loose = button('Rimetti la lettera al suo posto');
      await loose.waitFor({timeout: 20000});
      await loose.press('Enter');
      await checkBoardProgress('Achievement 1/4');

      // The second G0 trace visits both endings and all eight nodes in two runs.
      for (const [index, move] of traces.casi[1].mosse.entries()) {
        if (index === 0) continue;
        const action = move.azione;
        switch (action.tipo) {
          case 'nuovoGiro': await button('Nuovo giro').click(); break;
          case 'entra': {
            // G6 (DC22): tapping a node opens its card; «Entra» in the card enters.
            await button(trial.nodi.find(node => node.id === action.nodo).titolo).click();
            await button('Entra').click();
            break;
          }
          case 'scegli': {
            const previous = traces.casi[1].mosse[index - 1].stato.giro;
            const step = trial.nodi.find(node => node.id === previous.nodo).passi[previous.passo];
            await button(step.opzioni[action.indice].etichetta).click();
            break;
          }
          case 'avanti': {
            // G2: the line is written letter by letter over pages and cuts; tap the scene's Avanti until the step changes.
            const stage = page.locator('.career-stage');
            const before = await stage.getAttribute('data-step');
            for (let i = 0; i < 60 && (await stage.getAttribute('data-step').catch(() => null)) === before; i++) {
              if (await page.locator('.career-next.cut').count()) await page.waitForTimeout(750);
              await button('Avanti').click();
              await page.waitForTimeout(60);
            }
            break;
          }
          case 'salta': await button('Salta').click(); break;
          case 'vinci': await button('Vinci').click(); break;
          case 'perdi': await button('Perdi').click(); break;
          default: throw new Error(`Unexpected action: ${action.tipo}`);
        }
        if (move.schermata.tipo === 'partita') {
          const encounter = scene.getByRole('article', {name: 'Incontro simulato'});
          await expect(encounter.getByText('Modificatori non applicati fino a CA-0f.')).toBeVisible();
          for (const label of ['Alleato', 'Avversari', 'Modo', 'Livello', 'Modificatori dichiarati']) {
            await expect(encounter.getByText(label, {exact: true})).toBeVisible();
          }
        }
        assert.ok(await screen.evaluate(element => element.scrollWidth === element.clientWidth), 'no horizontal overflow');
      }
      await expect(scene.getByRole('heading', {name: 'Grappino scappa di nuovo'})).toBeVisible();
      await expect(screen.getByText('Finali 2/2 · Achievement 4/4', {exact: false})).toBeVisible();
      await page.reload();
      await expect(screen.getByText('Finali 2/2 · Achievement 4/4', {exact: false})).toBeVisible();
      // G2: «Ricomincia da capo» is on the map page; a new run goes back to it and keeps endings and achievements.
      await button('Nuovo giro').click();
      await checkBoardProgress('Finali 2/2 · Achievement 4/4');
      page.once('dialog', dialog => dialog.accept());
      await screen.getByRole('button', {name: 'Ricomincia da capo'}).click();
      await expect(button(start)).toBeVisible();
      await checkBoardProgress('Finali 0/2 · Achievement 0/4');
      await screen.getByRole('link', {name: 'Esci', exact: true}).click();
      await expect(page.getByTestId('home')).toBeVisible();
      assert.deepEqual(errors, []);
      assert.deepEqual(playRequests, [], 'playing as a guest needs no server');
      console.log(`${width}x${height}: guest route, both endings, 4 achievements, reload and reset`);
    } finally {
      await page.close();
    }
  }

  if (process.env.BM_CAREER_HUB === '1') {
    const page = await browser.newPage({viewport: {width: 390, height: 844}});
    await page.goto(`${base}/#/accedi`);
    await page.getByLabel('Nome', {exact: true}).fill('devAlice');
    await page.getByLabel('Password', {exact: true}).fill('local-alice');
    await page.getByRole('button', {name: 'Siediti al tavolo'}).click();
    const careerTab = page.getByRole('tab', {name: 'Carriera'});
    const careerLink = page.getByRole('link', {name: title});
    await careerTab.click();
    await careerLink.click();
    await expect(page).toHaveURL(new RegExp(`${hash}$`));
    await expect(page.getByRole('heading', {name: title})).toBeVisible();
    await page.goBack();
    await expect(careerTab).toHaveAttribute('aria-selected', 'true');
    await careerLink.click();
    await page.getByRole('link', {name: 'Esci', exact: true}).click();
    await expect(careerTab).toHaveAttribute('aria-selected', 'true');
    console.log('390x844: hub tab, scene link, browser Back and Esci');
  }
} finally {
  await browser.close();
}
