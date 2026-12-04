import React, {useEffect, useLayoutEffect, useMemo, useRef, useState} from 'react';
import {avversari, nodo, risolvi} from '../../../tools/carriere/src/gioco/motore.ts';
import {stepInGroup, tabStop} from '../a11y.ts';
import {PressButton} from '../ui.tsx';
import {assetUrl} from './assets.ts';
import {BOARD_RASTERS, FRAME_PATH} from './board-assets.ts';
import {LiveBoard} from './board-live.tsx';
import {BOARD_LEGEND, boardPointBox, composeBoard, hereNode, layoutBoard, type BoardPoint} from './board-model.ts';
import {earnsReward} from './board-motion.ts';
import {useReducedMotion} from './scene.tsx';
import type {CareerSnapshot} from './source.ts';
import {createTextureStore} from './textures.ts';
import './board.css';

const STATE_TEXT: Record<BoardPoint['state'], string> = {
  corrente: 'Sei qui', disponibile: 'Puoi entrare', bloccato: 'Le condizioni per entrare non sono soddisfatte',
  fatto: 'Fatto in questo giro', aperto: 'Raggiungibile in questo giro', escluso: 'Chiuso in questo giro', nascosto: '',
};

type Card = {kind: 'node'; point: BoardPoint} | {kind: 'legend' | 'progress'};

function KnownNodeDetails({snapshot, point}: {snapshot: CareerSnapshot; point: BoardPoint}) {
  if (point.kind !== 'nodo' || !point.name) return null;
  const {cast, state, package: {carriera}} = snapshot;
  const name = (id: string) => cast.personaggi[id]?.nome ?? id;
  const details = nodo(carriera, point.id).passi.flatMap(step => {
    switch (step.tipo) {
      case 'partita': {
        const mode = step.modo === 'duello' ? 'Duello' : 'Tutti contro tutti';
        return [`${mode}: ${name(risolvi(step.giocatore, state))} contro ${avversari(step, state).map(name).join(', ')}`];
      }
      case 'catena': return [`Catena di duelli contro ${name(risolvi(step.avversario, state))}`];
      case 'sblocco': {
        const starter = /^starter-(.+)$/.exec(step.sblocco);
        const unlock = starter ? `Starter di ${name(starter[1])}` : step.sblocco.replaceAll('-', ' ');
        return [`Sblocca: ${unlock}`];
      }
      default: return [];
    }
  });
  return details.length > 0 ? <ul>{[...new Set(details)].map(detail => <li key={detail}>{detail}</li>)}</ul> : null;
}

// CA-0f F4 (DC33): «Ricomincia la carriera» starts a new run on the server (`nuovoGiro`); the account stays. No local reset any more.
export function CareerBoard({snapshot, memoryKey, busy, error, exitHref, progress, reward, onEnter, onRestart}: {
  snapshot: CareerSnapshot; memoryKey: string; busy: boolean; error: string; exitHref: string; progress: React.ReactNode;
  reward?: () => void; onEnter: (id: string) => void; onRestart: () => void;
}) {
  const root = useRef<HTMLDivElement>(null);
  const dialog = useRef<HTMLDialogElement>(null);
  const store = useMemo(() => createTextureStore(), []);
  const [dimensions, setDimensions] = useState({width: 0, height: 0});
  const [ready, setReady] = useState(false);
  const [loadError, setLoadError] = useState(false);
  const [card, setCard] = useState<Card | null>(null);
  const [legendOpen, setLegendOpen] = useState(true);
  const [active, setActive] = useState<string>();
  const reduced = useReducedMotion();
  useLayoutEffect(() => {
    const element = root.current!;
    const measure = () => setDimensions({width: element.clientWidth, height: element.clientHeight});
    measure();
    const resize = new ResizeObserver(measure);
    resize.observe(element);
    return () => resize.disconnect();
  }, []);
  useEffect(() => {
    let active = true;
    const paths = BOARD_RASTERS.map(item => item.path);
    void Promise.all([store.enter('bacheca', paths), document.fonts.load('20px "League Gothic"'),
      document.fonts.load('20px "Caveat Brush"')]).then(([, letters, paper]) => {
      if (!active) return;
      if (letters.length && paper.length && paths.every(path => store.image(path))) setReady(true);
      else setLoadError(true);
    }, () => { if (active) setLoadError(true); });
    return () => { active = false; store.release(); };
  }, [store]);
  useLayoutEffect(() => {
    const element = dialog.current;
    if (!element) return;
    if (card && !element.open) element.showModal();
    else if (!card && element.open) element.close();
  }, [card]);

  const career = snapshot.package.carriera, {state} = snapshot;
  const {width: w, height: h} = dimensions;
  const vertical = h > w;
  const inlineLegend = !vertical && w >= 1100;
  const board = useMemo(() => composeBoard(career, state, hereNode(career, state), `Serraglio — Carriera: ${career.titolo}`, w < 900 ? 11 : 13), [career, state, w]);
  // DC22 (1): the prototype's primary action leads to the first reachable node; a node opens its card, which has «Entra».
  const next = board.points.find(point => point.kind === 'nodo' && point.state === 'disponibile');
  const bottom = vertical ? (next ? 48 : 10) : 48;
  // CA-0g G7 (DC36 (3)): one layout per size and state. A new one at every render (a card opened or closed) restarted the frame loop of the
  // living board and redrew the felt, the lag felt on a phone between the tap and the card.
  const d = useMemo(() => w > 0 && h > 0 ? layoutBoard(board, w, h, vertical ? 55 : 0, bottom) : null, [board, w, h, vertical, bottom]);
  const enabled = board.points.map(() => !busy);
  const hasActive = board.points.some(point => point.id === active);
  const tab = tabStop(board.points.map(point => hasActive ? point.id === active : point.arrow), enabled);
  const openPoint = (point: BoardPoint) => setCard({kind: 'node', point});
  const closeCard = () => setCard(null);
  const enter = (id: string) => { setCard(null); onEnter(id); };
  const continueTo = next && <button type="button" className="primary" data-board-continue={next.id} disabled={busy}
    onClick={() => enter(next.id)}>Continua verso {nodo(career, next.id).titolo}</button>;
  const pointName = (point: BoardPoint) => point.name ?? `${point.label} — ???`;
  const cardTitle = card?.kind === 'node' ? pointName(card.point) : card?.kind === 'legend' ? 'Legenda' : 'Progressi';
  const legendStyle = card?.kind === 'legend' && d?.legend ? {left: d.legend.x, width: Math.max(245, d.legend.w)} : undefined;

  return <main className="career-screen with-board" aria-label="Carriera">
    <div ref={root} className={`career-board ${vertical ? 'vertical' : 'horizontal'}`} data-ready={ready && d ? 'yes' : 'no'}
      data-motion={reduced ? 'reduced' : card ? 'still' : 'live'}>
      <h1 className="career-board-heading">{career.titolo}</h1>
      {ready && d && <>
        <LiveBoard board={board} d={d} seed={career.id} memoryKey={memoryKey} run={state.giro.numero} seen={state.giro.visti.length}
          here={hereNode(career, state)} reduced={reduced} still={card !== null} showLegend={inlineLegend && legendOpen} bottom={bottom}
          onPutBack={count => { if (reward && earnsReward(count)) reward(); }}/>
        <div className="career-board-frame" aria-hidden="true" style={{borderWidth: d.T, borderImage: `url(${assetUrl(FRAME_PATH)}) 9.5% round`}}/>
        <div className="career-board-nodes" role="group" aria-label="Tappe e finali" onKeyDown={event => {
          if (event.altKey || event.ctrlKey || event.metaKey) return;
          const buttons = [...event.currentTarget.querySelectorAll('button')];
          const index = stepInGroup(enabled, buttons.indexOf(document.activeElement as HTMLButtonElement), event.key);
          if (index === null) return;
          event.preventDefault();
          buttons[index].focus();
        }}>
          {board.points.map((point, index) => {
            const box = boardPointBox(point, d);
            // A native button: the touch commits on the one native click, so it cannot fall through onto the card it opens (DC22 (2)).
            return <button type="button" className="career-board-node" key={point.id} data-board-node={point.id} data-state={point.state}
              aria-label={pointName(point)} aria-description={STATE_TEXT[point.state]} aria-current={point.here ? 'step' : undefined}
              aria-haspopup="dialog" tabIndex={index === tab ? 0 : -1} disabled={busy}
              style={{left: box.x, top: box.y, width: box.w, height: box.h}} onFocus={() => setActive(point.id)} onClick={() => openPoint(point)}/>;
          })}
        </div>
      </>}
      <nav className="career-board-tools" aria-label="Comandi della bacheca">
        {!vertical && continueTo}
        <a href={exitHref}>Esci</a>
        <PressButton type="button" aria-haspopup="dialog" onClick={() => setCard({kind: 'progress'})}>Progressi</PressButton>
        <PressButton type="button" aria-haspopup={inlineLegend ? undefined : 'dialog'} aria-expanded={inlineLegend ? legendOpen : undefined}
          aria-controls={inlineLegend ? 'career-board-legend' : undefined}
          onClick={() => inlineLegend ? setLegendOpen(open => !open) : setCard({kind: 'legend'})}>Legenda</PressButton>
        <PressButton type="button" disabled={busy} onClick={onRestart}>Ricomincia la carriera</PressButton>
      </nav>
      {vertical && continueTo && <div className="career-board-action">{continueTo}</div>}
      {inlineLegend && <ul id="career-board-legend" className="career-board-heading" aria-label="Legenda" hidden={!legendOpen}>
        {BOARD_LEGEND.map(line => <li key={line}>{line}</li>)}
      </ul>}
      {!ready && !loadError && <p className="career-board-status" role="status">Caricamento della bacheca…</p>}
      {loadError && <p className="career-board-status problem" role="alert">Impossibile caricare le immagini o i caratteri della bacheca.</p>}
      {error && <p className="career-board-status problem" role="alert">{error}</p>}
      <dialog ref={dialog} className="career-board-card" data-card={card?.kind} style={legendStyle}
        aria-labelledby="career-board-card-title" onCancel={event => {
          event.preventDefault();
          closeCard();
        }}>
        {card && <>
          <h2 id="career-board-card-title">{cardTitle}</h2>
          {card.kind === 'node' && <>
            <p>{STATE_TEXT[card.point.state]}. {card.point.note ? 'Mai visto.' : 'Visto in un giro.'}</p>
            <KnownNodeDetails snapshot={snapshot} point={card.point}/>
            {card.point.kind === 'nodo' && card.point.state === 'disponibile' &&
              <button type="button" className="primary" disabled={busy} onClick={() => enter(card.point.id)}>Entra</button>}
          </>}
          {card.kind === 'legend' && <ul>{BOARD_LEGEND.map(line => <li key={line}>{line}</li>)}</ul>}
          {card.kind === 'progress' && progress}
          {/* Dismiss after the native click so the touch cannot land on the board behind the dialog. */}
          <button type="button" onClick={closeCard}>Chiudi</button>
        </>}
      </dialog>
    </div>
  </main>;
}
