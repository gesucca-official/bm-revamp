// CA-0g G2: the career images reach the browser only from here, and this module is only imported by the career chunk, which exists only in
// the build with the switch on (DC9 (2) and (4), DC11 (4)): with the switch off neither the code nor the files are in dist. Vite hashes and
// emits the derivatives of client-web/career-assets/ (tools/career-assets.mjs) at their URL.
import type {Has} from './plan.ts';
import type {ZonaBocca} from '../../../tools/carriere/src/formato.ts';
import {mouths} from '../../career-assets/inventory.json';

const urls = import.meta.glob('../../career-assets/tutorial/**/*.webp', {eager: true, query: '?url', import: 'default'}) as Record<string, string>;
const PREFIX = '../../career-assets/tutorial/';
const boardUrls = import.meta.glob('../../career-assets/bacheca/**/*.webp', {eager: true, query: '?url&no-inline', import: 'default'}) as Record<string, string>;

/** The URL of an image, by its path relative to the cast asset root («ritratti/mara-neutra.webp»). */
export function assetUrl(path: string): string {
  const url = urls[PREFIX + path] ?? boardUrls[`../../career-assets/${path}`];
  if (!url) throw new Error(`Immagine delle carriere mancante: ${path}`);
  return url;
}
export const hasAsset: Has = path => PREFIX + path in urls;

type MouthMetadata = {x: number; y: number; zone: ZonaBocca; alignment: number} | {fallback: string; alignment: number | null};
const mouthInventory: Record<string, MouthMetadata> = mouths;
export const mouthAsset = (path: string): MouthMetadata | undefined => mouthInventory[path];
