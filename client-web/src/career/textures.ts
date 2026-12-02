// CA-0g G2 (DC11 (4)): the career images are loaded per node and released when the node is left; scene and table are never on screen
// together. The store counts decoded images, 2D canvases, WebGL textures, RGBA drawing buffers and mesh buffers for VerifyCareers: the per-screen peak must stay within 32 MiB. A missing image is logged and skipped (the
// generator already fails on it); a fallback used is a console warning and a line of the report, not a defect (proposal §5).
import {assetUrl} from './assets.ts';
import {Mesh} from './mesh.ts';

export type MemoryUse = {images: number; canvases: number; textures: number; drawingBuffers: number; buffers: number; contexts: number; total: number};
export type TextureStats = MemoryUse & {node: string | null; peak: number; peakNode: string | null; peakContexts: number;
  screens: Record<string, MemoryUse>; loads: number; fallbacks: string[]};

export class TextureStore {
  private images = new Map<string, HTMLImageElement>();
  private pending = new Map<string, Promise<HTMLImageElement | null>>();
  private canvases = new Set<HTMLCanvasElement>();
  private meshes = new Set<Mesh>();
  private screens: Record<string, MemoryUse> = {};
  private peakContexts = 0;
  private generation = 0;
  private node: string | null = null;
  private peak = 0;
  private peakNode: string | null = null;
  private loads = 0;
  private fallbacks = new Set<string>();

  /** Leaves the node in view: its images and its canvases go. */
  release() {
    this.generation++;
    for (const mesh of this.meshes) mesh.close();
    this.meshes.clear();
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
    void loading.then(() => { if (this.pending.get(path) === loading) this.pending.delete(path); });
    return loading;
  }

  image(path: string): HTMLImageElement | undefined { return this.images.get(path); }

  /** A canvas of a portrait: its pixels count while it lives. */
  hold(canvas: HTMLCanvasElement) { this.canvases.add(canvas); this.measure(); }
  drop(canvas: HTMLCanvasElement) { this.canvases.delete(canvas); canvas.width = 0; canvas.height = 0; }
  makeMesh(canvas: HTMLCanvasElement): Mesh | null {
    if (this.meshes.size >= 2) throw new Error('più di due contesti WebGL per la scena');
    const mesh = Mesh.create(canvas);
    if (mesh) {
      this.meshes.add(mesh);
      this.measure();
    }
    return mesh;
  }

  dropMesh(mesh: Mesh) {
    this.meshes.delete(mesh);
    mesh.close();
  }

  /** A strip for high-quality downsampling, live only during this upload. */
  withScratch(size: {width: number; height: number}, paint: (canvas: HTMLCanvasElement) => void) {
    const canvas = document.createElement('canvas');
    canvas.width = size.width;
    canvas.height = size.height;
    this.hold(canvas);
    try { paint(canvas); } finally { this.drop(canvas); }
  }

  /** Call after allocating or resizing a held resource. */
  measure() {
    const counts = this.memory();
    if (counts.total > this.peak) { this.peak = counts.total; this.peakNode = this.node; }
    this.peakContexts = Math.max(this.peakContexts, counts.contexts);
    if (this.node && counts.total > (this.screens[this.node]?.total ?? 0)) this.screens[this.node] = counts;
  }

  fallback(what: string) {
    if (this.fallbacks.has(what)) return;
    this.fallbacks.add(what);
    console.warn(`Ripiego della scena: ${what}`);
  }

  private memory(): MemoryUse {
    const images = [...this.images.values()].reduce((sum, image) => sum + image.naturalWidth * image.naturalHeight * 4, 0);
    const canvases = [...this.canvases].reduce((sum, canvas) => sum + canvas.width * canvas.height * 4, 0);
    let textures = 0, drawingBuffers = 0, buffers = 0;
    for (const mesh of this.meshes) {
      const use = mesh.memory();
      textures += use.textures;
      drawingBuffers += use.drawingBuffers;
      buffers += use.buffers;
    }
    return {images, canvases, textures, drawingBuffers, buffers, contexts: this.meshes.size,
      total: images + canvases + textures + drawingBuffers + buffers};
  }

  stats(): TextureStats {
    return {node: this.node, ...this.memory(), peak: this.peak, peakNode: this.peakNode,
      peakContexts: this.peakContexts, screens: {...this.screens}, loads: this.loads, fallbacks: [...this.fallbacks]};
  }
}

/** One store for the career view; VerifyCareers reads its numbers from window.__bmCareerTextures. */
export function createTextureStore(): TextureStore {
  const store = new TextureStore();
  (window as unknown as {__bmCareerTextures?: () => TextureStats}).__bmCareerTextures = () => store.stats();
  return store;
}
