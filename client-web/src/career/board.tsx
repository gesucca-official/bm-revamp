import React, {useEffect, useLayoutEffect, useMemo, useRef, useState} from 'react';
import {avversari, nodo, risolvi} from '../../../tools/carriere/src/gioco/motore.ts';
import {stepInGroup, tabStop} from '../a11y.ts';
import {PressButton} from '../ui.tsx';
import {assetUrl} from './assets.ts';
import {BOARD_RASTERS, FRAME_PATH} from './board-assets.ts';
import {BoardDefs, DrawArrow, DrawHighlighter, DrawLetters, DrawNote, DrawPin, DrawStar, DrawStains, DrawString} from './board-drawing.tsx';
import {BOARD_LEGEND, LETTER_WIDTH_EM, boardPointBox, boardStains, composeBoard, hereNode, seededRandom, layoutBoard, pinSize,
  type BoardComposition, type BoardLayout, type BoardPoint, type Letter} from './board-model.ts';
import type {CareerSnapshot} from './source.ts';
import {createTextureStore} from './textures.ts';
import './board.css';

const STATE_TEXT: Record<BoardPoint['state'], string> = {
  corrente: 'Sei qui', disponibile: 'Puoi entrare', bloccato: 'Le condizioni per entrare non sono soddisfatte',
  fatto: 'Fatto in questo giro', aperto: 'Raggiungibile in questo giro', escluso: 'Chiuso in questo giro', nascosto: '',
};

function BoardArt({board, d, seed, showLegend}: {board: BoardComposition; d: BoardLayout; seed: string; showLegend: boolean}) {
  const {w, h, fx, fy, fw, fh, p, fs} = d;
  const pinTones = [...new Set(board.points.map(point => point.pin.tone).filter(tone => tone !== 'here'))];
  const here = board.points.find(point => point.here);
  const legend = showLegend ? d.legend : null;
  const ledge = seededRandom(`${seed}:cadute`);
  const fallen: Letter[] = [...board.points.flatMap(point => point.fallen ? [point.fallen] : []), {c: 'E', rotation: 96, dy: 0, tone: 'ochre'}];
  return <svg className="career-board-art" viewBox={`0 0 ${w} ${h}`} aria-hidden="true" focusable="false">
    <BoardDefs d={d} pinTones={pinTones}/>
    <rect x={fx} y={fy} width={fw} height={fh} fill="var(--board-felt)"/>
    <rect x={fx} y={fy} width={fw} height={fh} filter="url(#aloni)" opacity={0.5}/>
    <rect x={fx} y={fy} width={fw} height={fh} filter="url(#pelo)"/>
    <DrawStains stains={boardStains(`${seed}:sporco:${d.vertical ? 'v' : 'o'}`)} d={d}/>
    <rect x={fx} y={fy} width={fw} height={fh} fill="url(#scanalature)"/>
    <rect x={fx} y={fy} width={fw} height={fh} fill="url(#ombra-bordo)"/>
    <rect x={fx} y={fy} width={fw} height={fh} fill="none" stroke="var(--board-frame-shadow)" strokeWidth={3}/>
    {d.headingRows.map((row, i) => <DrawLetters key={i} letters={row} x={w / 2} y={d.headingY + i * p * 2} fs={d.headingSize} anchor="middle"/>)}
    <DrawLetters letters={board.subtitle} x={w / 2} y={d.subtitleY} fs={fs * 0.8} anchor="middle"/>
    <DrawLetters letters={board.endingsHeading} x={d.endingsHeadingX} y={d.endingsY} fs={fs * 0.9} anchor={d.vertical ? 'middle' : 'start'}/>
    {fallen.map((letter, i) => <DrawLetters key={i} letters={[letter]} x={fx + fw * (0.62 + i * 0.06 + ledge() * 0.03)} y={d.ledgeY} fs={fs * 0.9}/>)}
    {legend && <g transform={`translate(${legend.x} ${legend.y}) rotate(1.5)`}>
      <rect x={3} y={4} width={legend.w} height={legend.h} fill="var(--board-note-shadow)" filter="url(#sfoca)"/>
      <rect width={legend.w} height={legend.h} fill="var(--board-card-paper)"/>
      {legend.rows.map((row, i) => <text key={row} x={p * 0.6} y={p * (1.7 + i * 1.15)} fontSize={p * 0.82} className="career-board-legend-ink">{row}</text>)}
    </g>}
    {here && <DrawHighlighter id={here.id} box={boardPointBox(here, d, 0)} pitch={p}/>}
    {board.points.map(point => {
      const {x, y, anchor} = d.labels[point.id];
      const firstWidth = (point.title[0]?.length ?? 0) * LETTER_WIDTH_EM * fs;
      return <g key={point.id} data-board-drawing={point.id} data-state={point.state}>
        {point.note ? <DrawNote x={d.pos[point.id].x} y={d.noteY[point.id]} {...d.note} rotation={point.tilt} fs={p * 2}
          torn={point.state === 'escluso' ? point.id : undefined}/> : <>
          {point.kind === 'finale' && <DrawStar x={x - fs * 0.34} y={y - fs * 0.35} r={fs * 0.24}/>}
          {point.arrow && <DrawArrow x={x - (anchor === 'middle' ? firstWidth / 2 : 0) - fs * 0.8} y={y} fs={fs}/>}
          {point.title.map((row, i) => <DrawLetters key={i} letters={row} x={x} y={y + i * p * 2} anchor={anchor}
            fs={point.kind === 'finale' ? fs * 0.9 : fs}/>)}
        </>}
      </g>;
    })}
    {board.links.map(link => <DrawString key={`${link.from}>${link.to}`} id={`${link.from}>${link.to}`}
      a={d.pos[link.from]} b={d.pos[link.to]} kind={link.kind} defeat={link.defeat}/>)}
    {board.points.map(point => <DrawPin key={point.id} id={point.id} anchor={d.pos[point.id]} size={d.pinSide[point.id]} pin={point.pin}/>)}
    {legend && <DrawPin anchor={{x: legend.x + legend.w / 2, y: legend.y + p * 0.5}} size={pinSize(p, false, false)}
      pin={{shape: 'ottone', tone: 'yellow', tilt: 0}}/>}
  </svg>;
}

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

export function CareerBoard({snapshot, busy, error, exitHref, progress, reward, onEnter, onRestart}: {
  snapshot: CareerSnapshot; busy: boolean; error: string; exitHref: string; progress: React.ReactNode;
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
  const d = w > 0 && h > 0 ? layoutBoard(board, w, h, vertical ? 55 : 0, vertical ? (reward ? 48 : 10) : 48) : null;
  const enabled = board.points.map(() => !busy);
  const hasActive = board.points.some(point => point.id === active);
  const tab = tabStop(board.points.map(point => hasActive ? point.id === active : point.arrow), enabled);
  const openPoint = (point: BoardPoint) => {
    if (point.kind === 'nodo' && point.state === 'disponibile') onEnter(point.id);
    else setCard({kind: 'node', point});
  };
  const closeCard = () => setCard(null);
  const pointName = (point: BoardPoint) => point.name ?? `${point.label} — ???`;
  const cardTitle = card?.kind === 'node' ? pointName(card.point) : card?.kind === 'legend' ? 'Legenda' : 'Progressi';
  const legendStyle = card?.kind === 'legend' && d?.legend ? {left: d.legend.x, width: Math.max(245, d.legend.w)} : undefined;

  return <main className="career-screen with-board" aria-label="Carriera">
    <div ref={root} className={`career-board ${vertical ? 'vertical' : 'horizontal'}`} data-ready={ready && d ? 'yes' : 'no'}>
      <h1 className="career-board-heading">{career.titolo}</h1>
      {ready && d && <>
        <BoardArt board={board} d={d} seed={career.id} showLegend={inlineLegend && legendOpen}/>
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
            return <PressButton type="button" className="career-board-node" key={point.id} data-board-node={point.id} data-state={point.state}
              aria-label={pointName(point)} aria-description={STATE_TEXT[point.state]} aria-current={point.here ? 'step' : undefined}
              aria-haspopup={point.arrow ? undefined : 'dialog'} tabIndex={index === tab ? 0 : -1} disabled={busy}
              style={{left: box.x, top: box.y, width: box.w, height: box.h}} onFocus={() => setActive(point.id)} onClick={() => openPoint(point)}/>;
          })}
        </div>
      </>}
      <nav className="career-board-tools" aria-label="Comandi della bacheca">
        <a href={exitHref}>Esci</a>
        <PressButton type="button" aria-haspopup="dialog" onClick={() => setCard({kind: 'progress'})}>Progressi</PressButton>
        <PressButton type="button" aria-haspopup={inlineLegend ? undefined : 'dialog'} aria-expanded={inlineLegend ? legendOpen : undefined}
          aria-controls={inlineLegend ? 'career-board-legend' : undefined}
          onClick={() => inlineLegend ? setLegendOpen(open => !open) : setCard({kind: 'legend'})}>Legenda</PressButton>
        <PressButton type="button" disabled={busy} onClick={onRestart}>Ricomincia da capo</PressButton>
        {!vertical && reward && <PressButton type="button" disabled={busy} onClick={reward}>Rimetti la lettera al suo posto</PressButton>}
      </nav>
      {vertical && reward && <div className="career-board-letter"><PressButton type="button" disabled={busy} onClick={reward}>
        Rimetti la lettera al suo posto
      </PressButton></div>}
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
