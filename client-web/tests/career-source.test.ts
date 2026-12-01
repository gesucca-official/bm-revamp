import assert from 'node:assert/strict';
import test from 'node:test';
import traces from '../../tools/carriere/tracce/prova.json' with {type: 'json'};
import type {Azione, Tracce} from '../../tools/carriere/tests/riproduci.ts';
import {careerPackages, readPackage, sceneCast} from '../src/career/packages.ts';
import {careerHash, careerIdOf, careerHubHash} from '../src/career/route.ts';
import {localCareerSource, type CareerAction, type CareerSnapshot} from '../src/career/source.ts';

const storage = () => {
  const values = new Map<string, string>();
  return {values, getItem: (key: string) => values.get(key) ?? null, setItem: (key: string, value: string) => values.set(key, value)};
};
const trial = careerPackages[0];
const id = trial.id;

function translate(action: Azione): CareerAction {
  switch (action.tipo) {
    case 'nuovoGiro': return {type: 'newRun'};
    case 'entra': return {type: 'enter', id: action.nodo};
    case 'avanti': return {type: 'advance'};
    case 'salta': return {type: 'skip'};
    case 'scegli': return {type: 'choose', index: action.indice};
    case 'scegliGiocatore': return {type: 'choosePlayer', id: action.chi};
    case 'scegliCatena': return {type: 'chooseChainPlayer', id: action.chi};
    case 'vinci': return {type: 'win'};
    case 'perdi': return {type: 'lose'};
    case 'ritenta': return {type: 'retry'};
    case 'achievement': return {type: 'achievement', id: action.id};
  }
}

function screenOf({view}: CareerSnapshot) {
  switch (view.tipo) {
    case 'scelta': return {tipo: view.tipo, opzioni: view.opzioni.map(option => option.indice)};
    case 'partita': return {tipo: view.tipo, modo: view.partita.modo, giocatore: view.giocatore, avversari: view.avversari, sblocchi: view.sblocchi};
    case 'fine': return {tipo: view.tipo, esito: view.esito, finale: view.finale.id};
    default: return {tipo: view.tipo};
  }
}

for (const trace of (traces as unknown as Tracce).casi) {
  test(`CareerSource · ${trace.nome}`, async () => {
    const source = localCareerSource(null, storage());
    for (const [index, move] of trace.mosse.entries()) {
      const label = `mossa ${index + 1}: ${JSON.stringify(move.azione)}`;
      if (move.rifiutata) {
        const before = await source.open(traces.carriera);
        await assert.rejects(source.act(traces.carriera, translate(move.azione)), label);
        assert.deepEqual(await source.open(traces.carriera), before, label);
      } else {
        const result = await (index === 0 ? source.open(traces.carriera) : source.act(traces.carriera, translate(move.azione)));
        assert.equal(result.package.versione, traces.versione);
        assert.deepEqual(result.state, move.stato, label);
        assert.deepEqual(result.events, move.eventi, label);
        assert.deepEqual(screenOf(result), move.schermata, label);
      }
    }
  });
}

test('career packages must have a supported envelope and a valid career', async () => {
  const source = localCareerSource(null, storage());
  assert.deepEqual(await source.list(), [{id: 'prova', title: trial.carriera.titolo}]);
  await assert.rejects(source.open('tutorial'), /non disponibile/);
  await assert.rejects(source.act(id, {type: 'advance'}), /Apri la carriera/);
  assert.throws(() => readPackage({...trial, pacchetto: 3}, sceneCast, id), /Pacchetto/);
  assert.throws(() => readPackage({...trial, formato: '0.1'}, sceneCast, id), /Pacchetto/);
  assert.throws(() => readPackage({...trial, versione: 0}, sceneCast, id), /Pacchetto/);
  assert.throws(() => readPackage({...trial, impronte: {}}, sceneCast, id), /Pacchetto/);
  assert.throws(() => readPackage({...trial, carriera: {...trial.carriera, inizio: 'assente'}}, sceneCast, id), /inizio/);
});

test('progress survives reopening and is scoped to the user, career and package version', async () => {
  const disk = storage();
  const alice = localCareerSource('alice', disk);
  const initial = await alice.open(id);
  const progressed = await alice.act(id, {type: 'enter', id: trial.carriera.inizio});
  assert.notDeepEqual(initial.state, progressed.state);
  assert.deepEqual((await localCareerSource('alice', disk).open(id)).state, progressed.state);
  assert.deepEqual((await localCareerSource('bob', disk).open(id)).state, initial.state);
  const otherCareer = {...trial, id: 'altra', carriera: {...trial.carriera, id: 'altra'}};
  assert.deepEqual((await localCareerSource('alice', disk, [otherCareer]).open('altra')).state, initial.state);
  assert.deepEqual((await localCareerSource('alice', disk, [{...trial, versione: trial.versione + 1}]).open(id)).state, initial.state);

  const guest = localCareerSource(null, disk);
  await guest.open(id);
  await guest.act(id, {type: 'achievement', id: 'al-suo-posto'});
  assert.deepEqual((await localCareerSource('ospite', disk).open(id)).state, initial.state);

  const restarted = await alice.act(id, {type: 'restart'});
  assert.deepEqual(restarted.state, initial.state);
  assert.deepEqual((await localCareerSource('alice', disk).open(id)).state, initial.state);
  assert.deepEqual((await guest.open(id)).state.account.achievement, ['al-suo-posto']);
});

test('unreadable storage and invalid saved data let a new run start', async () => {
  const disk = storage();
  const source = localCareerSource(null, disk);
  const initial = await source.open(id);
  const [key] = disk.values.keys();
  for (const raw of ['{', '{}', JSON.stringify({giro: {}, account: {}})]) {
    disk.values.set(key, raw);
    assert.deepEqual((await source.open(id)).state, initial.state);
  }
  const unavailable = () => { throw new Error('Storage disabled'); };
  const inMemory = localCareerSource(null, {getItem: unavailable, setItem: unavailable});
  await inMemory.open(id);
  const next = await inMemory.act(id, {type: 'enter', id: trial.carriera.inizio});
  assert.deepEqual((await inMemory.open(id)).state, next.state);
});

test('career hashes identify a scene without intercepting other pages or the hub return', () => {
  assert.equal(careerIdOf(careerHash(id)), id);
  for (const hash of [careerHubHash, '#/regole', '#/accedi', '#/carriera/', '#/carriera/prova/extra']) {
    assert.equal(careerIdOf(hash), undefined);
  }
});
