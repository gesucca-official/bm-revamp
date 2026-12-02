// The 14 × 21 grid and the blend are those of the approved prototype.
import type {Controlli} from '../../../tools/carriere/src/formato.ts';
import {deform, DISSOLVE, mixPoseValue, poseBlendProgress} from './motion.ts';

export const MESH_COLUMNS = 14;
export const MESH_ROWS = 21;
export const UPLOAD_ROWS = 128;
export const MESH_BUFFER_BYTES = MESH_COLUMNS * MESH_ROWS * 2 * 4 * 2 + (MESH_COLUMNS - 1) * (MESH_ROWS - 1) * 6 * 2;
const VERTEX = `attribute vec2 position; attribute vec2 imageUV; varying vec2 uv;
void main() { uv = imageUV; gl_Position = vec4(position.x * 2.0 - 1.0, 1.0 - position.y * 2.0, 0.0, 1.0); }`;
const FRAGMENT = `precision mediump float;
varying vec2 uv;
uniform sampler2D portrait;
uniform sampler2D mouth;
uniform vec4 mouthBox;
uniform bool open;
uniform float opacity;
void main() {
  vec4 pixel = texture2D(portrait, uv);
  if (open) {
    vec2 inset = (uv - mouthBox.xy) / mouthBox.zw;
    if (all(greaterThanEqual(inset, vec2(0.0))) && all(lessThanEqual(inset, vec2(1.0)))) {
      vec4 patch = texture2D(mouth, inset);
      pixel.rgb = pixel.rgb * (1.0 - patch.a) + patch.rgb * pixel.a;
    }
  }
  gl_FragColor = pixel * opacity;
}`;

type ImageSize = {width: number; height: number};
export type Mouth = {image: HTMLImageElement; x: number; y: number};
type Picture = {base: WebGLTexture; baseBytes: number; mouth: WebGLTexture | null; mouthBytes: number;
  mouthBox: [number, number, number, number]};
export type MeshMemory = {textures: number; drawingBuffers: number; buffers: number};
type Scratch = (size: ImageSize, paint: (canvas: HTMLCanvasElement) => void) => void;

function shader(gl: WebGLRenderingContext, type: number, source: string) {
  const part = gl.createShader(type);
  if (!part) throw new Error('shader WebGL non disponibile');
  gl.shaderSource(part, source);
  gl.compileShader(part);
  if (!gl.getShaderParameter(part, gl.COMPILE_STATUS)) {
    const message = gl.getShaderInfoLog(part);
    gl.deleteShader(part);
    throw new Error(message ?? 'shader WebGL non compilato');
  }
  return part;
}

export class Mesh {
  private positions = new Float32Array(MESH_COLUMNS * MESH_ROWS * 2);
  private poseBlend: {from: Float32Array; started: number} | null = null;
  private buffers: WebGLBuffer[] = [];
  private program: WebGLProgram;
  private position: WebGLBuffer;
  private count: number;
  private opacity: WebGLUniformLocation | null;
  private open: WebGLUniformLocation | null;
  private origin: WebGLUniformLocation | null;
  private current: Picture | null = null;
  private previous: Picture | null = null;
  private changedAt = -Infinity;
  private closed = false;
  private gl: WebGLRenderingContext;
  private canvas: HTMLCanvasElement;

  static create(canvas: HTMLCanvasElement) {
    // All silhouette antialiasing comes from the portrait alpha. There is no depth, stencil or multisample attachment.
    const gl = canvas.getContext('webgl', {alpha: true, premultipliedAlpha: true, depth: false, stencil: false, antialias: false});
    if (!gl) return null;
    try {
      return new Mesh(gl, canvas);
    } catch (error) {
      gl.getExtension('WEBGL_lose_context')?.loseContext();
      throw error;
    }
  }

  private constructor(gl: WebGLRenderingContext, canvas: HTMLCanvasElement) {
    this.gl = gl;
    this.canvas = canvas;
    const program = gl.createProgram();
    if (!program) throw new Error('programma WebGL non disponibile');
    this.program = program;
    const vertex = shader(gl, gl.VERTEX_SHADER, VERTEX);
    const fragment = shader(gl, gl.FRAGMENT_SHADER, FRAGMENT);
    gl.attachShader(program, vertex);
    gl.attachShader(program, fragment);
    gl.linkProgram(program);
    gl.deleteShader(vertex);
    gl.deleteShader(fragment);
    if (!gl.getProgramParameter(program, gl.LINK_STATUS)) throw new Error(gl.getProgramInfoLog(program) ?? 'programma WebGL non collegato');
    gl.useProgram(program);
    this.opacity = gl.getUniformLocation(program, 'opacity');
    this.open = gl.getUniformLocation(program, 'open');
    this.origin = gl.getUniformLocation(program, 'mouthBox');
    gl.uniform1i(gl.getUniformLocation(program, 'portrait'), 0);
    gl.uniform1i(gl.getUniformLocation(program, 'mouth'), 1);

    const uv = new Float32Array(this.positions.length);
    const indices = [];
    for (let row = 0; row < MESH_ROWS; row++) for (let column = 0; column < MESH_COLUMNS; column++) {
      const i = row * MESH_COLUMNS + column;
      uv[2 * i] = column / (MESH_COLUMNS - 1);
      uv[2 * i + 1] = row / (MESH_ROWS - 1);
      if (row + 1 < MESH_ROWS && column + 1 < MESH_COLUMNS) {
        const below = i + MESH_COLUMNS;
        indices.push(i, i + 1, below, i + 1, below + 1, below);
      }
    }
    const attribute = (name: string, values: Float32Array<ArrayBuffer>, usage: number) => {
      const buffer = this.buffer(gl.ARRAY_BUFFER, values, usage);
      const slot = gl.getAttribLocation(program, name);
      gl.enableVertexAttribArray(slot);
      gl.vertexAttribPointer(slot, 2, gl.FLOAT, false, 0, 0);
      return buffer;
    };
    attribute('imageUV', uv, gl.STATIC_DRAW);
    this.position = attribute('position', this.positions, gl.DYNAMIC_DRAW);
    this.count = indices.length;
    this.buffer(gl.ELEMENT_ARRAY_BUFFER, Uint16Array.from(indices), gl.STATIC_DRAW);
    gl.pixelStorei(gl.UNPACK_PREMULTIPLY_ALPHA_WEBGL, true);
    gl.enable(gl.BLEND);
    gl.blendFunc(gl.ONE, gl.ONE_MINUS_SRC_ALPHA);
  }

  private buffer(target: number, data: BufferSource, usage: number) {
    const buffer = this.gl.createBuffer();
    if (!buffer) throw new Error('buffer WebGL non disponibile');
    this.buffers.push(buffer);
    this.gl.bindBuffer(target, buffer);
    this.gl.bufferData(target, data, usage);
    return buffer;
  }

  private texture() {
    const gl = this.gl;
    const texture = gl.createTexture();
    if (!texture) throw new Error('texture WebGL non disponibile');
    gl.bindTexture(gl.TEXTURE_2D, texture);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, gl.LINEAR);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, gl.LINEAR);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE);
    gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE);
    return texture;
  }

  get lost() { return this.closed || this.gl.isContextLost(); }

  memory(): MeshMemory {
    return {drawingBuffers: this.gl.drawingBufferWidth * this.gl.drawingBufferHeight * 4,
      textures: (this.current?.baseBytes ?? 0) + (this.current?.mouthBytes ?? 0) + (this.previous?.baseBytes ?? 0),
      buffers: MESH_BUFFER_BYTES};
  }

  /** Downsample before upload as in the prototype, processing a strip at a time to bound staging memory. */
  prepare(image: HTMLImageElement, mouth: Mouth | null, size: ImageSize, now: number, expressionChanged: boolean, scratch: Scratch) {
    const gl = this.gl, {width, height} = size;
    if (expressionChanged && this.current) this.poseBlend = {from: this.positions.slice(), started: now};
    const sameSize = this.canvas.width === width && this.canvas.height === height;
    if (!sameSize) {
      this.canvas.width = width;
      this.canvas.height = height;
    }
    this.retirePrevious();
    this.previous = this.current;
    this.current = null;
    this.changedAt = this.previous && sameSize ? now : -Infinity;
    if (this.previous?.mouth) {
      gl.deleteTexture(this.previous.mouth);
      this.previous.mouth = null;
      this.previous.mouthBytes = 0;
    }
    if (!sameSize) this.retirePrevious();
    const base = this.texture();
    this.current = {base, baseBytes: width * height * 4, mouth: null, mouthBytes: 0, mouthBox: [0, 0, 0, 0]};
    if (image.naturalWidth === width && image.naturalHeight === height) {
      gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, gl.RGBA, gl.UNSIGNED_BYTE, image);
    } else {
      gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, width, height, 0, gl.RGBA, gl.UNSIGNED_BYTE, null);
      for (let top = 0; top < height; top += UPLOAD_ROWS) {
        scratch({width, height: Math.min(UPLOAD_ROWS, height - top)}, canvas => {
          const context = canvas.getContext('2d');
          if (!context) throw new Error('tela di riduzione non disponibile');
          context.imageSmoothingEnabled = true;
          context.imageSmoothingQuality = 'high';
          context.drawImage(image, 0, -top, width, height);
          gl.texSubImage2D(gl.TEXTURE_2D, 0, 0, top, gl.RGBA, gl.UNSIGNED_BYTE, canvas);
        });
      }
    }
    if (mouth) {
      const patchWidth = mouth.image.naturalWidth, patchHeight = mouth.image.naturalHeight;
      this.current.mouth = this.texture();
      this.current.mouthBytes = patchWidth * patchHeight * 4;
      this.current.mouthBox = [mouth.x / image.naturalWidth, mouth.y / image.naturalHeight,
        patchWidth / image.naturalWidth, patchHeight / image.naturalHeight];
      gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, gl.RGBA, gl.UNSIGNED_BYTE, mouth.image);
    }
    if (gl.getError() !== gl.NO_ERROR) throw new Error('caricamento delle texture WebGL fallito');
  }

  draw(t: number, speaking: boolean, sinceWord: number | null, controls: Controlli | undefined, open: boolean, now: number) {
    if (this.lost || !this.current) return false;
    const gl = this.gl;
    const fade = Math.max(0, Math.min(1, (now - this.changedAt) / DISSOLVE));
    if (fade === 1) this.retirePrevious();
    const progress = this.poseBlend ? poseBlendProgress(now - this.poseBlend.started) : 1;
    if (progress === 1) this.poseBlend = null;
    const from = this.poseBlend?.from;
    for (let row = 0; row < MESH_ROWS; row++) for (let column = 0; column < MESH_COLUMNS; column++) {
      const u = column / (MESH_COLUMNS - 1), v = row / (MESH_ROWS - 1);
      const point = controls ? deform(u, v, t, speaking, sinceWord, controls) : {u, v};
      const index = (row * MESH_COLUMNS + column) * 2;
      this.positions[index] = from ? mixPoseValue(from[index], point.u, progress) : point.u;
      this.positions[index + 1] = from ? mixPoseValue(from[index + 1], point.v, progress) : point.v;
    }
    gl.viewport(0, 0, gl.drawingBufferWidth, gl.drawingBufferHeight);
    gl.clearColor(0, 0, 0, 0);
    gl.clear(gl.COLOR_BUFFER_BIT);
    gl.bindBuffer(gl.ARRAY_BUFFER, this.position);
    gl.bufferSubData(gl.ARRAY_BUFFER, 0, this.positions);
    if (this.previous) this.drawPicture(this.previous, 1, false);
    this.drawPicture(this.current, fade, open);
    return {fade, open: open && !!this.current.mouth};
  }

  private drawPicture(picture: Picture, opacity: number, open: boolean) {
    const gl = this.gl;
    gl.uniform1f(this.opacity, opacity);
    gl.uniform1i(this.open, Number(open && !!picture.mouth));
    gl.activeTexture(gl.TEXTURE0);
    gl.bindTexture(gl.TEXTURE_2D, picture.base);
    // Keep unit 1 complete even when the mouth branch is off.
    gl.activeTexture(gl.TEXTURE1);
    gl.bindTexture(gl.TEXTURE_2D, picture.mouth ?? picture.base);
    gl.uniform4f(this.origin, ...picture.mouthBox);
    gl.drawElements(gl.TRIANGLES, this.count, gl.UNSIGNED_SHORT, 0);
    gl.activeTexture(gl.TEXTURE0);
  }

  private retirePrevious() {
    if (!this.previous) return;
    this.gl.deleteTexture(this.previous.base);
    this.previous = null;
  }

  close() {
    if (this.closed) return;
    this.closed = true;
    this.poseBlend = null;
    this.retirePrevious();
    if (this.current) {
      this.gl.deleteTexture(this.current.base);
      this.gl.deleteTexture(this.current.mouth);
      this.current = null;
    }
    for (const buffer of this.buffers) this.gl.deleteBuffer(buffer);
    this.gl.deleteProgram(this.program);
    this.gl.getExtension('WEBGL_lose_context')?.loseContext();
    this.canvas.width = 0;
    this.canvas.height = 0;
  }
}
