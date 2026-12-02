import type {BoccaCast, ZonaBocca} from '../../../tools/carriere/src/formato.ts';

// Colour and alignment rules from the approved prototype (phases G–I).
export const MOUTH_ALIGNMENT_LIMIT = 0.01;

export function mouthZone(b: BoccaCast, expression?: string): ZonaBocca {
  return (expression !== undefined ? b.espressioni?.[expression] : undefined) ?? b;
}

export function findMouthZone(diff: ArrayLike<number>, w: number, h: number, z: ZonaBocca, threshold = 40): ZonaBocca | null {
  let u0 = Infinity, u1 = -Infinity, v0 = Infinity, v1 = -Infinity;
  const ru = z.ru * 1.5, rv = z.rv * 1.5;
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
    const u = (x + 0.5) / w, v = (y + 0.5) / h;
    if (((u - z.u) / ru) ** 2 + ((v - z.v) / rv) ** 2 > 1 || diff[y * w + x] < threshold) continue;
    u0 = Math.min(u0, u); u1 = Math.max(u1, u); v0 = Math.min(v0, v); v1 = Math.max(v1, v);
  }
  if (u0 > u1) return null;
  return {u: (u0 + u1) / 2, v: (v0 + v1) / 2, ru: ((u1 - u0) / 2) * Math.SQRT2 + 1 / w, rv: ((v1 - v0) / 2) * Math.SQRT2 + 1 / h};
}

export function mouthAlignment(diff: ArrayLike<number>, w: number, h: number, z: ZonaBocca, threshold = 40): number | null {
  let outside = 0, changed = 0;
  const ru = z.ru * 1.5, rv = z.rv * 1.5;
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
    const u = (x + 0.5) / w, v = (y + 0.5) / h;
    if (((u - z.u) / ru) ** 2 + ((v - z.v) / rv) ** 2 <= 1) continue;
    outside++;
    if (diff[y * w + x] >= threshold) changed++;
  }
  return outside > 0 ? changed / outside : null;
}


// The replacement contains only RGB from the alternate mouth over the approved portrait.
// Alpha in this crop is a write mask. The portrait's alpha stays in the base texture.
export function mouthCrop(base: ArrayLike<number>, alternate: ArrayLike<number>, width: number, height: number, zone: ZonaBocca) {
  const x = Math.max(0, Math.floor((zone.u - zone.ru) * width));
  const y = Math.max(0, Math.floor((zone.v - zone.rv) * height));
  const right = Math.min(width, Math.ceil((zone.u + zone.ru) * width) + 1);
  const bottom = Math.min(height, Math.ceil((zone.v + zone.rv) * height) + 1);
  const cropWidth = right - x, cropHeight = bottom - y;
  const pixels = new Uint8ClampedArray(cropWidth * cropHeight * 4);
  for (let py = Math.max(2, y); py < Math.min(height - 2, bottom); py++) {
    for (let px = Math.max(2, x); px < Math.min(width - 2, right); px++) {
      const weight = ellipseWeight(px / width, py / height, zone);
      if (weight <= 0 || !insideSilhouette(base, width, px, py) || !insideSilhouette(alternate, width, px, py)) continue;
      const offset = (py * width + px) * 4;
      const target = ((py - y) * cropWidth + px - x) * 4;
      for (let channel = 0; channel < 3; channel++) {
        const previous = base[offset + channel];
        pixels[target + channel] = previous + (alternate[offset + channel] - previous) * weight;
      }
      if ([0, 1, 2].some(channel => pixels[target + channel] !== base[offset + channel])) pixels[target + 3] = 255;
    }
  }
  return {x, y, width: cropWidth, height: cropHeight, pixels};
}

function insideSilhouette(image: ArrayLike<number>, width: number, x: number, y: number) {
  for (let dy = -2; dy <= 2; dy++) for (let dx = -2; dx <= 2; dx++) {
    if (image[((y + dy) * width + x + dx) * 4 + 3] < 250) return false;
  }
  return true;
}

export function ellipseWeight(u: number, v: number, zone: ZonaBocca) {
  const radius = Math.hypot((u - zone.u) / zone.ru, (v - zone.v) / zone.rv);
  return radius <= 0.7 ? 1 : radius >= 1 ? 0 : (1 - radius) / 0.3;
}

/** Colour difference on the alignment grid, within the approved portrait's opaque silhouette. */
export function mouthDifference(base: ArrayLike<number>, alternate: ArrayLike<number>) {
  const out = new Uint8Array(base.length / 4);
  for (let pixel = 0; pixel < out.length; pixel++) {
    const i = pixel * 4;
    if (base[i + 3] < 250) continue;
    out[pixel] = Math.max(Math.abs(base[i] - alternate[i]), Math.abs(base[i + 1] - alternate[i + 1]), Math.abs(base[i + 2] - alternate[i + 2]));
  }
  return out;
}
