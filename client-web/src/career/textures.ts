// CA-0g G2 (DC11 (4)): the career images are loaded per node and released when the node is left; scene and table are never on screen
// together. The store keeps the decoded images of the node in view and the canvases of the portraits, and counts their decoded bytes
// (RGBA, 4 bytes a pixel) for VerifyCareers: the per-screen peak must stay within 32 MiB. A missing image is logged and skipped (the
// generator already fails on it); a fallback used is a console warning and a line of the report, not a defect (proposal §5).
import {assetUrl} from './assets.ts';

export type TextureStats = {node: string | null; images: number; canvases: number; total: number; peak: number; peakNode: string | null;
  loads: number; fallbacks: string[]};

export class TextureStore {
  private images = new Map<string, HTMLImageElement>();
  private pending = new Map<string, Promise<HTMLImageElement | null>>();
  private canvases = new Set<HTMLCanvasElement>();
  private generation = 0;
  private node: string | null = null;
  private peak = 0;
  private peakNode: string | null = null;
  private loads = 0;
  private fallbacks = new Set<string>();

  /** Leaves the node in view: its images and its canvases go. */
  release() {
    this.generation++;
    for (const image of this.images.values()) image.src = '';
    this.images.clear();
    this.pending.clear();
    for (const canvas of this.canvases) { canvas.width = 0; canvas.height = 0; }
    this.canvases.clear();
    this.node = null;
  }

  /** Enters a node: releases the previous one first, then decodes all its images. */
  async enter(node: string, paths: string[]): Promise<void> {
    this.release();
    this.node = node;
    await Promise.all(paths.map(path => this.ensure(path)));
  }

  /** An image of the node, decoding it if the node did not list it. */
  ensure(path: string): Promise<HTMLImageElement | null> {
    const ready = this.images.get(path);
    if (ready) return Promise.resolve(ready);
    const known = this.pending.get(path);
    if (known) return known;
    const generation = this.generation;
    const image = new Image();
    image.decoding = 'async';
    const loading = (async () => {
      try {
        image.src = assetUrl(path);
        await image.decode();
      } catch (error) {
        console.error(`Immagine della scena non caricata: ${path}`, error);
        return null;
      }
      if (generation !== this.generation) { image.src = ''; return null; }
      this.images.set(path, image);
      this.loads++;
      this.measure();
      return image;
    })();
    this.pending.set(path, loading);
    return loading;
  }

  image(path: string): HTMLImageElement | undefined { return this.images.get(path); }

  /** A canvas of a portrait: its pixels count while it lives. */
  hold(canvas: HTMLCanvasElement) { this.canvases.add(canvas); this.measure(); }
  drop(canvas: HTMLCanvasElement) { this.canvases.delete(canvas); canvas.width = 0; canvas.height = 0; }
  /** Call after resizing a held canvas. */
  measure() {
    const total = this.stats().total;
    if (total > this.peak) { this.peak = total; this.peakNode = this.node; }
  }

  fallback(what: string) {
    if (this.fallbacks.has(what)) return;
    this.fallbacks.add(what);
    console.warn(`Ripiego della scena: ${what}`);
  }

  stats(): TextureStats {
    const images = [...this.images.values()].reduce((sum, image) => sum + image.naturalWidth * image.naturalHeight * 4, 0);
    const canvases = [...this.canvases].reduce((sum, canvas) => sum + canvas.width * canvas.height * 4, 0);
    return {node: this.node, images, canvases, total: images + canvases, peak: this.peak, peakNode: this.peakNode, loads: this.loads,
      fallbacks: [...this.fallbacks]};
  }
}

/** One store for the career view; VerifyCareers reads its numbers from window.__bmCareerTextures. */
export function createTextureStore(): TextureStore {
  const store = new TextureStore();
  (window as unknown as {__bmCareerTextures?: () => TextureStats}).__bmCareerTextures = () => store.stats();
  return store;
}
