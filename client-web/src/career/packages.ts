import castJson from '../../../tools/carriere/cast.json' with {type: 'json'};
import trialJson from '../../../tools/carriere/pacchetti/prova.json' with {type: 'json'};
import {FORMATO, type Carriera, type Cast} from '../../../tools/carriere/src/formato.ts';
import {PRIMITIVE, type Modificatore} from '../../../tools/carriere/src/modificatori.ts';
import {comeCarriera} from '../../../tools/carriere/src/valida.ts';
import {sha256} from './sha256.ts';

type Fields = Record<string, unknown>;
export const isRecord = (value: unknown): value is Fields =>
  typeof value === 'object' && value !== null && !Array.isArray(value);
const hash = (value: unknown) => typeof value === 'string' && /^[a-f0-9]{64}$/.test(value);

export type CareerPackage = {
  pacchetto: 2;
  formato: typeof FORMATO;
  id: string;
  versione: number;
  impronte: {storia: string; cast: string; modificatori: string};
  modificatori: Record<string, Modificatore>;
  carriera: Carriera;
};

export function readPackage(raw: unknown, cast: Cast, id: string): CareerPackage {
  // Shape 2 is the envelope this client reads. The packager itself requires Node crypto.
  if (!isRecord(raw) || raw.pacchetto !== 2 || raw.formato !== FORMATO || raw.id !== id
      || typeof raw.versione !== 'number' || !Number.isSafeInteger(raw.versione) || raw.versione < 1
      || !isRecord(raw.impronte) || !hash(raw.impronte.storia) || !hash(raw.impronte.cast) || !hash(raw.impronte.modificatori)
      || !isRecord(raw.modificatori)) {
    throw new Error(`Pacchetto di carriera non valido: ${id}`);
  }
  for (const [key, modifier] of Object.entries(raw.modificatori)) {
    if (!isRecord(modifier) || modifier.id !== key || typeof modifier.nome !== 'string'
        || typeof modifier.testo !== 'string' || !PRIMITIVE.some(primitive => primitive === modifier.primitiva)
        || !isRecord(modifier.parametri)
        || !Object.values(modifier.parametri).every(v => Array.isArray(v) && v.every(x => typeof x === 'string'))) {
      throw new Error(`Modificatore non valido in ${id}: ${key}`);
    }
  }
  const career = comeCarriera(raw.carriera, cast);
  if (career.id !== id) throw new Error(`Identificativo della carriera diverso dal pacchetto: ${id}`);
  return {...raw, carriera: career} as CareerPackage;
}

/** CA-0f F4: a package of the build with the SHA-256 of its file, the `impronta` the server compares (docs/api.md, «Carriere»). */
export type BuiltPackage = {package: CareerPackage; impronta: string};

/** Reads a package from the text of its file, as the server does: the impronta is the SHA-256 of the file's bytes. */
export function readPackageText(text: string, cast: Cast, id: string): BuiltPackage {
  return {package: readPackage(JSON.parse(text), cast, id), impronta: sha256(text)};
}

export const sceneCast = castJson as Cast;
// DC9 ships only the trial. Add packages here when their careers enter the client. The build of the scene reads them, with their impronta,
// from builtin.ts; this list is what the build plugin validates (vite.config.ts).
export const careerPackages = [readPackage(trialJson, sceneCast, 'prova')];
