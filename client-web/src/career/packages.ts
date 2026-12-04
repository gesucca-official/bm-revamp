// CA-0f F6 (DC34 (2)): the careers' packages as JSON, for the build plugin (vite.config.ts) and the tests. The browser never imports
// this module, so its chunk carries each package once, as the text that builtin.ts reads.
import trialJson from '../../../tools/carriere/pacchetti/prova.json' with {type: 'json'};
import {readPackage, sceneCast} from './package-reader.ts';

export * from './package-reader.ts';

// DC9 ships only the trial. Add packages here when their careers enter the client. The build of the scene reads them, with their impronta,
// from builtin.ts; this list is what the build plugin validates (vite.config.ts).
export const careerPackages = [readPackage(trialJson, sceneCast, 'prova')];
