import React, {useLayoutEffect, useRef, useState} from 'react';
import type {Cast} from '../../../tools/carriere/src/formato.ts';
import {mouthAsset} from './assets.ts';
import type {Mesh} from './mesh.ts';
import {appearance, approach, blendPose, motionTime, movement, ON_STAGE, portraitMode, poseTransform, REACTS, sideOf, SLIDE,
  speakerMouth, STILL, type Place, type Pose} from './motion.ts';
import {mouthFor} from './plan.ts';
import {canvasSize, figureBox, type StageLayout} from './stage.ts';
import type {TextureStore} from './textures.ts';

export type Seen = {who: string; path: string; expression?: string; place: Place; scale: number; lift: number};
export type Speech = {line: string; writing: boolean; last: string | undefined; words: number};
type FigureProps = Seen & {store: TextureStore; cast: Cast; name: string; layout: StageLayout; time: number; reduced: boolean;
  speech?: Speech; leaving?: boolean; testid: string};

export function Portrait({store, cast, path, who, expression, name, layout, place, scale, lift, time, reduced, speech,
  leaving = false, testid}: FigureProps) {
  const box = useRef<HTMLDivElement>(null);
  const surface = useRef<HTMLCanvasElement>(null);
  const fallback = useRef<HTMLImageElement>(null);
  const mesh = useRef<Mesh | null>(null);
  const unavailable = useRef(false);
  const lastPicture = useRef<{path: string; expression?: string; changedAt: number} | null>(null);
  const lastPose = useRef(STILL);
  const transition = useRef<{from: Pose; started: number} | null>(null);
  const word = useRef({line: '', words: 0, at: null as number | null});
  const [shown, setShown] = useState<number | null>(null);
  const {box: frame} = figureBox(layout, {place, scale: 1, lift});
  const focus = place !== 'reacts';
  const character = cast.personaggi[who];
  const mode = portraitMode(character?.animazione, expression, reduced || leaving);
  const controls = mode === 'maglia' ? character?.animazione?.maglia : undefined;
  const mouth = mouthFor(cast, who, expression);
  const patch = mouth && mouthAsset(mouth.path);
  const wanted = {offset: frame.left, light: focus ? 1 : REACTS.light, scale: focus ? 1 : scale};
  const live = useRef(wanted);
  const target = useRef(wanted);
  target.current = wanted;
  const reading = useRef(speech);
  reading.current = speech;

  useLayoutEffect(() => {
    const element = box.current;
    const picture = lastPicture.current;
    if (!speech?.writing && element?.dataset.mouth === 'open' && mesh.current
        && picture?.path === path && picture.expression === expression) {
      const now = performance.now();
      const drawn = mesh.current.draw(motionTime(now, time), false, null, controls, false, now);
      if (drawn) {
        element.dataset.mouth = 'closed';
        element.dataset.fade = drawn.fade.toFixed(3);
      }
    }
    if (!speech) return;
    if (word.current.line !== speech.line) word.current = {line: speech.line, words: 0, at: null};
    if (speech.writing && speech.words > word.current.words) word.current.at = performance.now();
    word.current.words = speech.words;
  }, [speech, time, controls, path, expression]);

  useLayoutEffect(() => {
    const canvas = surface.current, element = box.current;
    if (!canvas || !element) return;
    const showStill = (reason: string) => {
      if (mesh.current) store.dropMesh(mesh.current);
      mesh.current = null;
      unavailable.current = true;
      canvas.style.visibility = 'hidden';
      if (fallback.current) fallback.current.style.visibility = 'visible';
      element.dataset.mode = 'still';
      element.dataset.mouth = 'closed';
      element.dataset.mouthReady = 'no';
      delete element.dataset.fade;
      store.fallback(reason);
    };
    const lost = (event: Event) => {
      event.preventDefault();
      showStill(`contesto WebGL perso (${who}): ritratto fermo`);
    };
    if (reduced) store.hold(canvas);
    else canvas.addEventListener('webglcontextlost', lost);
    return () => {
      canvas.removeEventListener('webglcontextlost', lost);
      if (mesh.current) store.dropMesh(mesh.current);
      mesh.current = null;
      if (reduced) store.drop(canvas);
    };
  }, [store, who, reduced]);

  useLayoutEffect(() => {
    let current = true;
    const show = (image: HTMLImageElement) => {
      const element = box.current, canvas = surface.current, still = fallback.current;
      if (!current || !element) return;
      const changed = () => lastPicture.current !== null
        && (lastPicture.current.path !== path || lastPicture.current.expression !== expression);
      const ready = () => {
        const now = performance.now();
        if (!lastPicture.current || changed()) lastPicture.current = {path, expression, changedAt: now};
        element.dataset.src = path.split('/').pop();
        setShown(value => value ?? now);
      };
      if (reduced && canvas) {
        transition.current = null;
        const size = canvasSize({width: layout.figureWidth, height: layout.figureHeight}, window.devicePixelRatio || 1,
          {width: image.naturalWidth, height: image.naturalHeight});
        canvas.width = size.width;
        canvas.height = size.height;
        const context = canvas.getContext('2d');
        if (context) {
          context.imageSmoothingEnabled = true;
          context.imageSmoothingQuality = 'high';
          context.drawImage(image, 0, 0, size.width, size.height);
          store.measure();
          canvas.style.visibility = 'visible';
          if (still) still.style.visibility = 'hidden';
        } else if (still) {
          still.src = image.src;
          still.style.visibility = 'visible';
        }
        element.dataset.mode = 'still';
        element.dataset.mouth = 'closed';
        element.dataset.mouthReady = 'no';
        delete element.dataset.fade;
        ready();
        return;
      }
      if (!still) return;
      const present = () => {
        if (!current) return;
        const now = performance.now();
        const frozen = () => {
          transition.current = null;
          still.style.visibility = 'visible';
          element.dataset.mode = 'still';
          element.dataset.mouth = 'closed';
          element.dataset.mouthReady = 'no';
          delete element.dataset.fade;
          ready();
        };
        if (leaving || !canvas || unavailable.current || mode === 'still') { frozen(); return; }
        try {
          mesh.current ??= store.makeMesh(canvas);
          if (!mesh.current) {
            unavailable.current = true;
            store.fallback('WebGL non disponibile: ritratti fermi');
            frozen();
            return;
          }
          const crop = mouth && patch && 'x' in patch ? store.image(mouth.path) : null;
          const size = canvasSize({width: layout.figureWidth, height: layout.figureHeight}, window.devicePixelRatio || 1,
            {width: image.naturalWidth, height: image.naturalHeight});
          const changing = changed();
          if (changing) transition.current = {from: lastPose.current, started: now};
          mesh.current.prepare(image, crop && patch && 'x' in patch ? {image: crop, x: patch.x, y: patch.y} : null,
            size, now, changing, (size, paint) => store.withScratch(size, paint));
          const drawn = mesh.current.draw(motionTime(now, time), false, null, controls, false, now);
          if (!drawn) throw new Error('disegno WebGL non riuscito');
          store.measure();
          element.dataset.mode = mode;
          element.dataset.mouthReady = crop ? 'yes' : 'no';
          element.dataset.fade = drawn.fade.toFixed(3);
          element.dataset.mouth = 'closed';
          canvas.style.visibility = 'visible';
          still.style.visibility = 'hidden';
          ready();
        } catch (error) {
          if (mesh.current) store.dropMesh(mesh.current);
          mesh.current = null;
          unavailable.current = true;
          canvas.style.visibility = 'hidden';
          store.fallback(`WebGL (${who}): ritratto fermo (${String(error)})`);
          frozen();
        }
      };
      if (still.src !== image.src) still.src = image.src;
      if (still.complete && still.naturalWidth > 0) present();
      else void still.decode().then(present, () => { if (current) present(); });
    };
    const image = store.image(path);
    if (image) show(image);
    else void store.ensure(path).then(image => { if (image) show(image); });
    return () => { current = false; };
    // Asset metadata is constant for the portrait path; the speech is read by the frame loop.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [store, path, expression, reduced, leaving, layout.figureWidth, layout.figureHeight, time, mode, controls]);

  useLayoutEffect(() => {
    if (!reduced && !leaving && speech && patch && 'fallback' in patch) store.fallback(`${path}: bocca ferma (${patch.fallback})`);
  }, [reduced, leaving, speech, patch, path, store]);

  useLayoutEffect(() => {
    const element = box.current;
    if (!element) return;
    element.style.zIndex = focus ? '3' : '2';
    const apply = (seen: {dx: number; opacity: number}, pose?: Pose) => {
      const state = live.current;
      const base = `translateX(${(state.offset + seen.dx * layout.figureWidth).toFixed(1)}px) scale(${state.scale.toFixed(4)})`;
      element.style.transform = pose ? poseTransform(pose, layout.figureHeight, base) : base;
      lastPose.current = pose ?? STILL;
      element.style.opacity = seen.opacity.toFixed(3);
      element.style.filter = state.light < 0.995 ? `brightness(${state.light.toFixed(3)})` : '';
    };
    if (reduced) {
      live.current = target.current;
      apply(shown === null || leaving ? {dx: 0, opacity: 0} : ON_STAGE);
      element.dataset.moving = 'no';
      return;
    }
    let id = 0, last = performance.now();
    const side = sideOf(place, leaving ? 'leave' : 'enter');
    const start = leaving ? performance.now() : shown;
    const step = () => {
      const now = performance.now(), dt = (now - last) / 1000;
      last = now;
      const tau = SLIDE / time, was = live.current, want = target.current;
      live.current = {offset: approach(was.offset, want.offset, dt, tau), light: approach(was.light, want.light, dt, tau),
        scale: approach(was.scale, want.scale, dt, tau)};
      const seen = start === null ? {dx: 0, opacity: 0} : appearance(leaving ? 'leave' : 'enter', motionTime(now - start, time), side);
      const text = reading.current, writing = !!text?.writing;
      const t = motionTime(now, time);
      const sinceWord = writing && word.current.at !== null ? motionTime(now - word.current.at, time) : null;
      const drawn = mesh.current?.draw(t, writing, sinceWord, controls, speakerMouth(t, focus, writing, text?.last), now);
      let pose: Pose | undefined;
      if (drawn) {
        const changed = lastPicture.current?.changedAt;
        const sinceChange = start !== null && changed !== undefined && changed > start + 50 ? motionTime(now - changed, time) : 1000;
        const wantedPose = mode === 'maglia' ? movement(undefined, 0, null, sinceChange) : movement(focus ? expression : undefined, t, sinceWord, sinceChange);
        const current = transition.current;
        pose = current ? blendPose(current.from, wantedPose, now - current.started) : wantedPose;
        if (pose === wantedPose) transition.current = null;
        element.dataset.mouth = drawn.open ? 'open' : 'closed';
        element.dataset.fade = drawn.fade.toFixed(3);
      }
      const settled = start !== null && (leaving ? seen.opacity <= 0 : seen === ON_STAGE)
        && Math.abs(live.current.offset - want.offset) < 0.3 && Math.abs(live.current.light - want.light) < 0.002
        && Math.abs(live.current.scale - want.scale) < 0.001;
      element.dataset.moving = settled ? 'no' : 'yes';
      if (settled) live.current = want;
      apply(settled ? (leaving ? {dx: 0, opacity: 0} : ON_STAGE) : seen, pose);
      if (!settled || mesh.current) id = requestAnimationFrame(step);
    };
    id = requestAnimationFrame(step);
    return () => cancelAnimationFrame(id);
  }, [reduced, shown, leaving, place, scale, lift, time, layout.figureWidth, layout.figureHeight, layout.centre, layout.height,
    focus, mode, controls, expression]);

  return <div ref={box} className="career-portrait" role={leaving ? undefined : 'img'} aria-label={leaving ? undefined : name}
    aria-hidden={leaving || undefined} data-testid={testid} data-who={who} data-place={place} data-focus={focus ? 'yes' : 'no'}
    data-tempo={time} data-writing={speech?.writing ? 'yes' : 'no'} style={{left: 0, top: frame.top, width: frame.width, height: frame.height, opacity: 0}}>
    <img ref={fallback} alt="" style={{visibility: 'hidden'}}/>
    {!leaving && <canvas key={reduced ? 'still' : 'webgl'} ref={surface} width={0} height={0} style={{visibility: 'hidden'}}/>}
  </div>;
}
