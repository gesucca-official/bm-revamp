// CA-0g G2: the dialogue scene with the images, from the prototype reader (prototipi/carriere/src/ui/Gioco.tsx and Ritratto.tsx) rewritten
// in the client: background with variants, sprites, at most two on stage (the speaker in focus, whoever reacts smaller, darker and to the
// side), entrances from the side, still portraits (mesh and mouths are G4), the two-line window with pages and cuts, Russo One. The
// geometry is stage.ts; the images are loaded per node by textures.ts and scaled down to the canvas before drawing (no mipmaps: the ink
// lines would shimmer). Choices, encounters, defeat and end stay the G1 panels, over the scene.
import React, {useEffect, useLayoutEffect, useMemo, useRef, useState} from 'react';
import {conNome, nodo, type Evento} from '../../../tools/carriere/src/gioco/motore.ts';
import type {Cast} from '../../../tools/carriere/src/formato.ts';
import {assetUrl, hasAsset} from './assets.ts';
import {appearance, approach, DISSOLVE, ENTRANCE, ON_STAGE, REACTS, reactingScale, sideOf, SLIDE, type Place} from './motion.ts';
import {background, cutExpression, nodeTextures, portrait, sceneTextures, speakingShadow, sprite} from './plan.ts';
import {canvasSize, figureBox, liftOf, spriteBox, stageLayout, type Insets, type StageLayout} from './stage.ts';
import {pages, useText} from './text.ts';
import {createTextureStore, type TextureStore} from './textures.ts';
import type {CareerSnapshot} from './source.ts';

export function useReducedMotion(): boolean {
  const query = '(prefers-reduced-motion: reduce)';
  const [reduced, setReduced] = useState(() => window.matchMedia(query).matches);
  useEffect(() => {
    const media = window.matchMedia(query);
    const on = () => setReduced(media.matches);
    media.addEventListener('change', on);
    return () => media.removeEventListener('change', on);
  }, []);
  return reduced;
}

function readInsets(): Insets {
  const probe = document.createElement('div');
  probe.style.cssText = 'position:fixed;visibility:hidden;pointer-events:none;padding:env(safe-area-inset-top) env(safe-area-inset-right) env(safe-area-inset-bottom) env(safe-area-inset-left)';
  document.body.appendChild(probe);
  const style = getComputedStyle(probe), px = (v: string) => parseFloat(v) || 0;
  const insets = {top: px(style.paddingTop), right: px(style.paddingRight), bottom: px(style.paddingBottom), left: px(style.paddingLeft)};
  probe.remove();
  return insets;
}

const headOf = (cast: Cast, who: string) => cast.personaggi[who]?.animazione?.maglia?.testa.raggio;
const timeOf = (cast: Cast, who: string) => cast.personaggi[who]?.tempoAnimazioni ?? 1;

type FigureProps = {store: TextureStore; path: string; who: string; name: string; layout: StageLayout; place: Place; scale: number;
  lift: number; time: number; reduced: boolean; leaving?: boolean; testid: string};

/**
 * A still portrait on two canvases: the image is drawn scaled down to the canvas with the browser's best filter, and a new expression
 * fades in over the old one (180 ms) instead of blinking. It enters from its side when its image is ready, slides to its place and into
 * the shade without jumps; leaving, it goes out from its side. With reduced motion it just changes.
 */
function Portrait({store, path, who, name, layout, place, scale, lift, time, reduced, leaving = false, testid}: FigureProps) {
  const box = useRef<HTMLDivElement>(null);
  const canvases = [useRef<HTMLCanvasElement>(null), useRef<HTMLCanvasElement>(null)];
  const front = useRef(0);
  const [shown, setShown] = useState<number | null>(null);  // when the first image was drawn
  const {box: frame} = figureBox(layout, {place, scale: 1, lift});
  const focus = place !== 'reacts';
  const wanted = {offset: frame.left, light: focus ? 1 : REACTS.light, scale: focus ? 1 : scale};
  const live = useRef(wanted);
  const target = useRef(wanted);
  target.current = wanted;

  useEffect(() => {
    const drawn = canvases.map(ref => ref.current!);
    for (const canvas of drawn) store.hold(canvas);
    return () => { for (const canvas of drawn) store.drop(canvas); };
  }, [store]);

  // The image, scaled down to the canvas before it is drawn; a change of expression fades in on the other canvas.
  useEffect(() => {
    let current = true;
    void store.ensure(path).then(image => {
      if (!current || !image) return;
      const next = shown === null ? front.current : 1 - front.current;
      const canvas = canvases[next].current!, other = canvases[1 - next].current!;
      const size = canvasSize({width: layout.figureWidth, height: layout.figureHeight}, window.devicePixelRatio || 1,
        {width: image.naturalWidth, height: image.naturalHeight});
      canvas.width = size.width; canvas.height = size.height;
      const g = canvas.getContext('2d')!;
      g.imageSmoothingEnabled = true; g.imageSmoothingQuality = 'high';
      g.drawImage(image, 0, 0, size.width, size.height);
      store.measure();
      canvas.dataset.src = path.split('/').pop();
      if (next !== front.current) {
        canvas.style.transition = reduced ? 'none' : `opacity ${DISSOLVE}ms linear`;
        canvas.style.opacity = '1';
        canvas.style.zIndex = '2'; other.style.zIndex = '1';
        // After the cross-fade the old canvas is emptied: only one canvas per portrait holds pixels outside a change.
        window.setTimeout(() => { if (front.current !== next) return; other.style.opacity = '0'; other.width = 0; other.height = 0; store.measure(); },
          reduced ? 0 : DISSOLVE);
        front.current = next;
      } else {
        canvas.style.opacity = '1';
      }
      box.current!.dataset.src = path.split('/').pop();
      setShown(value => value ?? performance.now());
    });
    return () => { current = false; };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [store, path, layout.figureWidth, layout.figureHeight]);

  // Entrance (or exit), place, light and scale, frame by frame until they settle.
  useEffect(() => {
    const element = box.current;
    if (!element) return;
    element.style.zIndex = focus ? '3' : '2';
    const apply = (seen: {dx: number; opacity: number}) => {
      const now = live.current;
      element.style.transform = `translateX(${(now.offset + seen.dx * layout.figureWidth).toFixed(1)}px) scale(${now.scale.toFixed(4)})`;
      element.style.opacity = seen.opacity.toFixed(3);
      element.style.filter = now.light < 0.995 ? `brightness(${now.light.toFixed(3)})` : '';
    };
    if (reduced) {
      live.current = target.current;
      apply(shown === null || leaving ? {dx: 0, opacity: shown === null ? 0 : leaving ? 0 : 1} : ON_STAGE);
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
      const seen = start === null ? {dx: 0, opacity: 0} : appearance(leaving ? 'leave' : 'enter', ((now - start) / 1000) * time, side);
      apply(seen);
      const settled = start !== null && (leaving ? seen.opacity <= 0 : seen === ON_STAGE)
        && Math.abs(live.current.offset - want.offset) < 0.3 && Math.abs(live.current.light - want.light) < 0.002
        && Math.abs(live.current.scale - want.scale) < 0.001;
      element.dataset.moving = settled ? 'no' : 'yes';
      if (settled) { live.current = want; apply(leaving ? {dx: 0, opacity: 0} : ON_STAGE); return; }
      id = requestAnimationFrame(step);
    };
    id = requestAnimationFrame(step);
    return () => cancelAnimationFrame(id);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [reduced, shown, leaving, place, scale, lift, time, layout.figureWidth, layout.figureHeight, layout.centre, layout.height, focus]);

  return <div ref={box} className="career-portrait" role={leaving ? undefined : 'img'} aria-label={leaving ? undefined : name}
    aria-hidden={leaving || undefined} data-testid={testid} data-who={who} data-place={place} data-focus={focus ? 'yes' : 'no'}
    style={{left: 0, top: frame.top, width: frame.width, height: frame.height, opacity: 0}}>
    <canvas ref={canvases[0]} style={{opacity: 0}}/>
    <canvas ref={canvases[1]} style={{opacity: 0}}/>
  </div>;
}

type Seen = {who: string; path: string; place: Place; scale: number; lift: number};

function parts(text: string) {
  const out: React.ReactNode[] = [];
  for (const match of text.matchAll(/\S+|\s+/g)) out.push(/\s/.test(match[0]) ? match[0] : <span key={match.index} data-at={match.index}>{match[0]}</span>);
  return out;
}

type StageProps = {snapshot: CareerSnapshot; player: string; busy: boolean; exitHref: string; onAdvance: () => void; onSkip: () => void;
  children?: React.ReactNode};

/** The full-screen scene of a node. `children` are the panels over it (choice, encounter, defeat, end). */
export function CareerStage({snapshot, player, busy, exitHref, onAdvance, onSkip, children}: StageProps) {
  const {state, view, cast} = snapshot;
  const career = snapshot.package.carriera;
  const run = state.giro;
  const root = useRef<HTMLDivElement>(null);
  const [size, setSize] = useState({width: window.innerWidth, height: window.innerHeight});
  const [insets, setInsets] = useState<Insets>({top: 0, right: 0, bottom: 0, left: 0});
  const store = useMemo(() => createTextureStore(), []);
  const reduced = useReducedMotion();
  useEffect(() => () => store.release(), [store]);

  useLayoutEffect(() => {
    const element = root.current;
    if (!element) return;
    const measure = () => { setSize({width: element.clientWidth, height: element.clientHeight}); setInsets(readInsets()); };
    measure();
    const observer = new ResizeObserver(measure);
    observer.observe(element);
    return () => observer.disconnect();
  }, []);
  const layout = stageLayout(size.width, size.height, insets);

  // Per node: release the images of the previous node, then decode all those of this one before showing the scene.
  const nodeKey = run.nodo ? `${run.numero}:${run.nodo}` : null;
  const lastNode = useRef<string | null>(null);
  if (nodeKey) lastNode.current = nodeKey;
  const sceneKey = nodeKey ?? lastNode.current ?? 'scena';
  const [ready, setReady] = useState<string | null>(null);
  useEffect(() => {
    if (!run.nodo) { if (ready === null) setReady(sceneKey); return; }
    let current = true;
    const paths = [...nodeTextures(career, cast, run.nodo, hasAsset), ...sceneTextures(cast, run.scena, hasAsset)].map(item => item.path);
    void store.enter(sceneKey, [...new Set(paths)]).then(() => { if (current) setReady(sceneKey); });
    return () => { current = false; };
    // The scene of the node at its entrance; later steps only use images already listed for the node.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [sceneKey]);
  const shown = ready === sceneKey;

  // Direction effects, once per action.
  const [shake, setShake] = useState(false);
  const [flicker, setFlicker] = useState<string | null>(null);
  const [exits, setExits] = useState<{id: number; sprite: string; pose: string}[]>([]);
  const seenEvents = useRef<Evento[] | null>(null);
  useEffect(() => {
    if (seenEvents.current === snapshot.events) return;
    seenEvents.current = snapshot.events;
    for (const event of snapshot.events) {
      if (event.tipo === 'scossa' && !reduced) { setShake(true); window.setTimeout(() => setShake(false), 450); }
      if (event.tipo === 'sfarfallio' && event.variante) {
        const variant = event.variante;
        for (let i = 0; i < 7; i++) window.setTimeout(() => setFlicker(i % 2 === 0 && i < 6 ? variant : null), i * 160);
      }
      if (event.tipo === 'esce' && !reduced) {
        const id = performance.now() + Math.random();
        setExits(list => [...list, {id, sprite: event.sprite, pose: event.posa ?? ''}]);
        window.setTimeout(() => setExits(list => list.filter(item => item.id !== id)), 1100);
      }
    }
  }, [snapshot.events, reduced]);

  // Background (with the variant, or its fallback) and the previous one, fading out under it.
  const bg = run.scena.sfondo ? background(cast, run.scena.sfondo, flicker ?? run.scena.variante, hasAsset) : null;
  if (bg?.fallback) store.fallback(`sfondo ${bg.fallback} → ${bg.path}`);
  const [layers, setLayers] = useState<string[]>([]);
  useEffect(() => {
    if (!bg || !shown) return;
    setLayers(list => list.at(-1) === bg.path ? list : [...list.slice(-1), bg.path]);
    const id = window.setTimeout(() => setLayers(list => list.slice(-1)), DISSOLVE + 60);
    return () => window.clearTimeout(id);
  }, [bg?.path, shown]);
  useEffect(() => { setLayers([]); }, [sceneKey]);

  // The text in the two-line window.
  const line = view.tipo === 'battuta' || view.tipo === 'ritento' ? view.battuta : null;
  const key = `${run.numero}:${run.nodo}:${run.passo}:${run.ritento}:${run.catena?.vinti.length ?? ''}:${run.catena?.fase ?? ''}`;
  const fullText = line ? conNome(line.testo, player) : view.tipo === 'narrazione' ? conNome(view.testo, player) : '';
  const measureKey = `${fullText}|${layout.width}x${layout.height}`;
  const [measured, setMeasured] = useState({key: '', pages: [0]});
  const pageStarts = measured.key === measureKey ? measured.pages : [0];
  const copy = useRef<HTMLDivElement>(null);
  const [, remeasure] = useState(0);
  useLayoutEffect(() => {
    const element = copy.current;
    if (!element) return;
    const words = [...element.querySelectorAll<HTMLElement>('[data-at]')];
    const tops = [...new Set(words.map(word => word.offsetTop))].sort((a, b) => a - b);
    const found = pages(words.map(word => Number(word.dataset.at)), words.map(word => tops.indexOf(word.offsetTop)));
    if (measured.key !== measureKey || found.join() !== measured.pages.join()) setMeasured({key: measureKey, pages: found});
  });
  useEffect(() => { let live = true; void document.fonts?.ready.then(() => { if (live) remeasure(x => x + 1); }); return () => { live = false; }; }, []);
  const text = useText(`${key}:${shown}`, shown ? fullText : '', pageStarts, {
    speed: line ? cast.personaggi[line.chi]?.velocita ?? 1 : 1,
    cuts: line?.stacchi,
    interrupted: line?.interrotta,
    onInterrupted: onAdvance,
  });

  const readable = view.tipo === 'battuta' || view.tipo === 'ritento' || view.tipo === 'narrazione' || view.tipo === 'messaggio';
  const tap = () => {
    if (!readable || busy || !shown) return;
    if (view.tipo !== 'messaggio' && text.tap()) return;
    onAdvance();
  };

  // Who is on stage (at most two): the speaker, if not a shadow nor off screen, and whoever listens from the first cut to the end of the line.
  const speaker = line && !line.fuoriCampo ? {who: line.chi, expression: line.espressione} : null;
  const besideRef = useRef<{key: string; who: string; expression: string} | null>(null);
  if (text.listener) {
    const cut = cutExpression(cast, text.listener.chi, text.listener.espressione, hasAsset);
    if (cut.fallback) store.fallback(`espressione di chi ascolta ${cut.fallback} → ${cut.expression}`);
    besideRef.current = {key, who: text.listener.chi, expression: cut.expression};
  } else if (besideRef.current && besideRef.current.key !== key) besideRef.current = null;
  const beside = besideRef.current && besideRef.current.who !== speaker?.who ? besideRef.current : null;
  const figures: Seen[] = [];
  if (speaker && shown) {
    const path = portrait(cast, speaker.who, speaker.expression);
    if (path && hasAsset(path)) figures.push({who: speaker.who, path, place: beside ? 'speaks' : 'alone', scale: 1,
      lift: liftOf(layout, cast.personaggi[speaker.who]?.verticale?.alza)});
  }
  if (beside && shown) {
    const path = portrait(cast, beside.who, beside.expression);
    if (path && hasAsset(path)) figures.push({who: beside.who, path, place: 'reacts',
      scale: reactingScale(speaker ? headOf(cast, speaker.who) : undefined, headOf(cast, beside.who)),
      lift: liftOf(layout, cast.personaggi[beside.who]?.verticale?.alza)});
  }
  // Whoever leaves the stage goes out from the side, from where it stood; not when the whole scene changes.
  const before = useRef<{scene: string; figures: Seen[]}>({scene: sceneKey, figures: []});
  const [leaving, setLeaving] = useState<(Seen & {id: number})[]>([]);
  const whoNow = figures.map(figure => `${figure.who}:${figure.place}`).join(',');
  useLayoutEffect(() => {
    if (before.current.scene === sceneKey && !reduced) for (const was of before.current.figures) {
      if (figures.some(figure => figure.who === was.who)) continue;
      const id = performance.now() + Math.random();
      setLeaving(list => [...list, {...was, id}]);
      window.setTimeout(() => setLeaving(list => list.filter(item => item.id !== id)), (ENTRANCE / timeOf(cast, was.who)) * 1000 + 100);
    }
    if (before.current.scene !== sceneKey) setLeaving([]);
    before.current = {scene: sceneKey, figures};
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [whoNow, sceneKey]);

  const node = run.nodo ? nodo(career, run.nodo) : null;
  const shadow = line && speakingShadow(cast, line.chi) && !run.scena.sprite[speakingShadow(cast, line.chi)!] ? speakingShadow(cast, line.chi) : null;
  const sprites: [string, string][] = [...Object.entries(run.scena.sprite), ...(shadow ? [[shadow, ''] as [string, string]] : [])];
  const sign = run.scena.sfondo ? cast.sfondi[run.scena.sfondo]?.insegna : undefined;
  const signOff = sign?.spentaIn?.includes(flicker ?? run.scena.variante ?? '');
  const speakerName = line ? line.nome ?? cast.personaggi[line.chi]?.nome ?? line.chi : null;
  const bgBox = layout.background;
  const inWindow = !!line || view.tipo === 'narrazione';
  // The ▼ of the window is also its button: the same as a tap on the scene (complete, turn the page, go on).
  const waiting = text.complete || text.inCut || text.pageEnd || view.tipo === 'messaggio';
  const next = <button type="button" className={`career-next${waiting ? ' waiting' : ''}${text.inCut ? ' cut' : ''}`} aria-label="Avanti"
    disabled={busy || !shown} onClick={event => { event.stopPropagation(); tap(); }}
    style={layout.portrait && inWindow ? {bottom: layout.buttons.height + 10 + insets.bottom} : undefined}>▼</button>;

  return <div ref={root} className={`career-stage${shake ? ' shake' : ''}${layout.portrait ? ' portrait' : ' landscape'}`}
    role="group" aria-label="Scena" aria-busy={!shown || busy} onClick={tap} data-scene={sceneKey} data-step={key} data-view={view.tipo}
    data-ready={shown ? 'yes' : 'no'}>
    {layers.map((path, index) => <img key={path} className={`career-bg${index === layers.length - 1 && layers.length > 1 && !reduced ? ' fade-in' : ''}`}
      src={assetUrl(path)} alt="" data-src={path.split('/').pop()}
      style={{left: bgBox.left, top: bgBox.top, width: bgBox.width, height: bgBox.height}}/>)}
    {shown && sign && <div className={`career-sign${signOff ? ' off' : ''}`} style={{left: bgBox.left + sign.x * bgBox.width, top: bgBox.top + sign.y * bgBox.height,
      width: sign.larghezza * bgBox.width, fontSize: sign.larghezza * bgBox.width / 11}}>{sign.testo}</div>}
    {shown && sprites.map(([id, pose]) => {
      const resolved = sprite(cast, id, pose || undefined);
      if (resolved.fallback) store.fallback(`sprite ${resolved.fallback} → ${resolved.path}`);
      const place = spriteBox(layout, cast.sprite[id]);
      return <img key={id} className="career-sprite" src={assetUrl(resolved.path)} alt="" data-sprite={id}
        style={{left: place.left, top: place.top, width: place.width, height: place.height}}/>;
    })}
    {shown && exits.map(item => {
      const place = spriteBox(layout, cast.sprite[item.sprite]);
      return <img key={item.id} className="career-sprite leaves" src={assetUrl(sprite(cast, item.sprite, item.pose || undefined).path)} alt=""
        style={{left: place.left, top: place.top, width: place.width, height: place.height}}/>;
    })}
    {shown && leaving.map(item => <Portrait key={`leave-${item.id}`} store={store} path={item.path} who={item.who} name="" layout={layout}
      place={item.place} scale={item.scale} lift={item.lift} time={timeOf(cast, item.who)} reduced={reduced} leaving testid="career-portrait-leaving"/>)}
    {figures.map(figure => <Portrait key={`${sceneKey}:${figure.who}`} store={store} path={figure.path} who={figure.who}
      name={cast.personaggi[figure.who]?.nome ?? figure.who} layout={layout} place={figure.place} scale={figure.scale} lift={figure.lift}
      time={timeOf(cast, figure.who)} reduced={reduced} testid={figure.place === 'reacts' ? 'career-portrait-reacts' : 'career-portrait'}/>)}

    <div className="career-where">{career.titolo}{node ? ` · ${node.titolo || node.etichetta}` : ''}</div>
    {!shown && <p className="career-loading" role="status">Caricamento della scena…</p>}

    {(line || view.tipo === 'narrazione') && shown && <div className="career-dialog" data-testid="career-dialog"
      style={{top: layout.dialog.top, height: layout.dialog.height}}>
      {speakerName && <div className="career-name" style={{left: layout.name.left, top: layout.name.top - layout.dialog.top, fontSize: layout.name.px}}>
        {speakerName}{line?.fuoriCampo ? ' (fuori campo)' : ''}</div>}
      <div className={`career-text${view.tipo === 'narrazione' ? ' narration' : ''}`} aria-live="polite" data-testid="career-text"
        style={{left: layout.text.left, top: layout.text.top - layout.dialog.top, width: layout.text.width, height: layout.text.height,
          fontSize: layout.textPx, lineHeight: layout.lineHeight}}>
        <span className="career-visible">{text.visible}</span><span className="career-rest" aria-hidden="true">{text.rest}</span>
        <div ref={copy} className="career-measure" aria-hidden="true">{parts(fullText)}</div>
      </div>
      {next}
    </div>}

    {view.tipo === 'messaggio' && shown && <div className="career-message" data-testid="career-message">
      <div className="career-sender">📱 {view.da ? cast.personaggi[view.da]?.nome ?? view.da : 'Messaggio'}</div>
      <div>{conNome(view.testo, player)}</div>
      <div className="career-hint">Tocca per continuare</div>
      {next}
    </div>}

    <div className="career-bar" style={layout.portrait && inWindow
      ? {left: layout.buttons.left, top: layout.buttons.top, width: layout.buttons.width, height: layout.buttons.height}
      : {right: 8 + insets.right, top: 8 + insets.top}} onClick={event => event.stopPropagation()}>
      <a className="career-button" href={exitHref}>Esci</a>
      {readable && <button type="button" className="career-button" disabled={busy || !shown} onClick={onSkip}>
        {view.tipo === 'ritento' ? 'Salta il ritento' : 'Salta'}</button>}
    </div>

    {children && shown && <div className="career-panel" onClick={event => event.stopPropagation()}>{children}</div>}
  </div>;
}
