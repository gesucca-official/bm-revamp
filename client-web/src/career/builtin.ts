// CA-0f F4: the packages the client draws, read from the text of their files so that their impronta is the server's (SHA-256 of the
// file). Only the browser build imports this module: `?raw` is a Vite import.
import trialText from '../../../tools/carriere/pacchetti/prova.json?raw';
import {readPackageText, sceneCast, type BuiltPackage} from './package-reader.ts';

export const builtPackages: readonly BuiltPackage[] = [readPackageText(trialText, sceneCast, 'prova')];
