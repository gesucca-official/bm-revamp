// Gli identificativi che si ricavano dai nomi: li usano il convertitore, la validità, il grafo, i modificatori e il motore del giro.
// Stanno fuori da converti.ts (CA-0g, G0) perché chi legge un pacchetto (motore, mappa, validità) non si porti dietro il convertitore.
import type {Esito} from './formato.ts';

export const slug = (s: string): string => s.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase()
  .replace(/['’]/g, ' ').replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '');

/** L'id di un finale: il titolo in minuscolo con trattini, o l'esito se non ha titolo. */
export const idFinale = (d: {fine: Esito; finale?: string}) => d.finale ? slug(d.finale) : d.fine;
