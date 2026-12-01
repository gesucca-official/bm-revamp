import type {Cast, Carriera} from '../../../tools/carriere/src/formato.ts';
import {
  avanti, entra, nuovoAccount, nuovoGiro, ottieniAchievement, perdi, ritenta, salta, scegli, scegliCatena,
  scegliGiocatore, vinci, vista, type Evento, type Stato, type Vista,
} from '../../../tools/carriere/src/gioco/motore.ts';
import {careerPackages, isRecord, sceneCast, type CareerPackage} from './packages.ts';

export type CareerAction =
  | {type: 'newRun' | 'restart' | 'advance' | 'skip' | 'win' | 'lose' | 'retry'}
  | {type: 'enter' | 'choosePlayer' | 'chooseChainPlayer' | 'achievement'; id: string}
  | {type: 'choose'; index: number};

export type CareerSnapshot = {
  package: CareerPackage;
  cast: Cast;
  state: Stato;
  view: Vista;
  events: Evento[];
};

export type CareerSource = {
  list(): Promise<{id: string; title: string}[]>;
  open(id: string): Promise<CareerSnapshot>;
  act(id: string, action: CareerAction): Promise<CareerSnapshot>;
};

const start = (career: Carriera) => nuovoGiro(career, nuovoAccount());

function apply(career: Carriera, state: Stato, action: CareerAction): {stato: Stato; eventi: Evento[]} {
  switch (action.type) {
    case 'newRun': return {stato: nuovoGiro(career, state.account, state.giro), eventi: []};
    case 'restart': return {stato: start(career), eventi: []};
    case 'enter': return entra(career, state, action.id);
    case 'advance': return avanti(career, state);
    case 'skip': return salta(career, state);
    case 'choose': return scegli(career, state, action.index);
    case 'choosePlayer': return scegliGiocatore(career, state, action.id);
    case 'chooseChainPlayer': return scegliCatena(career, state, action.id);
    case 'win': return vinci(career, state);
    case 'lose': return perdi(career, state);
    case 'retry': return ritenta(career, state);
    case 'achievement': return ottieniAchievement(career, state, action.id);
  }
}

type ProgressStorage = Pick<Storage, 'getItem' | 'setItem'>;
const browserStorage: ProgressStorage = {
  getItem: key => window.localStorage.getItem(key),
  setItem: (key, value) => window.localStorage.setItem(key, value),
};

// Keep the guest distinct even from a login whose name happens to be "ospite".
const keyFor = (user: string | null, pkg: CareerPackage) => `bm:career:${JSON.stringify([user, pkg.id, pkg.versione])}`;
const stringList = (value: unknown): value is string[] =>
  Array.isArray(value) && value.every(item => typeof item === 'string');

function readProgress(raw: string | null, career: Carriera): Stato | null {
  if (raw === null) return null;
  try {
    const saved: unknown = JSON.parse(raw);
    if (!isRecord(saved) || !isRecord(saved.giro) || !isRecord(saved.account)) return null;
    const {giro, account} = saved;
    if (!Number.isSafeInteger(giro.numero) || !Number.isSafeInteger(giro.passo)
        || (giro.nodo !== null && !career.nodi.some(node => node.id === giro.nodo))
        || !isRecord(giro.tentativi) || !isRecord(giro.segni) || !isRecord(giro.scena)
        || !isRecord(giro.nuovi) || !stringList(giro.nuovi.sblocchi) || !stringList(giro.nuovi.achievement)
        || ![giro.visti, giro.vinti, giro.persi, account.esplorati, account.sblocchi, account.achievement, account.finali].every(stringList)
        || !Array.isArray(giro.prossimi) || !giro.prossimi.every(isRecord) || !Number.isSafeInteger(account.giri)) return null;
    const state = saved as Stato;
    vista(career, state);
    return state;
  } catch {
    return null;
  }
}

export function localCareerSource(
  user: string | null, storage: ProgressStorage = browserStorage, packages: readonly CareerPackage[] = careerPackages,
): CareerSource {
  const unsaved = new Map<string, Stato>();
  const find = (id: string) => {
    const pkg = packages.find(entry => entry.id === id);
    if (!pkg) throw new Error('Carriera non disponibile.');
    return pkg;
  };
  const load = (pkg: CareerPackage) => {
    const key = keyFor(user, pkg);
    try {
      return unsaved.get(key) ?? readProgress(storage.getItem(key), pkg.carriera);
    } catch {
      return null;
    }
  };
  const save = (pkg: CareerPackage, state: Stato) => {
    const key = keyFor(user, pkg);
    try {
      storage.setItem(key, JSON.stringify(state));
      unsaved.delete(key);
    } catch {
      unsaved.set(key, state);
    }
  };
  const snapshot = (pkg: CareerPackage, state: Stato, events: Evento[] = []): CareerSnapshot =>
    ({package: pkg, cast: sceneCast, state, view: vista(pkg.carriera, state), events});

  return {
    async list() {
      return packages.map(pkg => ({id: pkg.id, title: pkg.carriera.titolo}));
    },
    async open(id) {
      const pkg = find(id);
      const saved = load(pkg);
      if (saved) return snapshot(pkg, saved);
      const state = start(pkg.carriera);
      save(pkg, state);
      return snapshot(pkg, state);
    },
    async act(id, action) {
      const pkg = find(id);
      const state = load(pkg);
      if (!state) throw new Error('Apri la carriera prima di continuare.');
      const {stato, eventi} = apply(pkg.carriera, state, action);
      const next = snapshot(pkg, stato, eventi);
      save(pkg, stato);
      return next;
    },
  };
}
