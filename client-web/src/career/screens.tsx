import React, {useEffect, useMemo, useRef, useState} from 'react';
import {conNome, finali, indizio} from '../../../tools/carriere/src/gioco/motore.ts';
import {CareerBoard} from './board.tsx';
import {forgetMemory} from './board-motion.ts';
import {careerHash, careerHubHash} from './route.ts';
import {CareerStage} from './scene.tsx';
import {localCareerSource, type CareerAction, type CareerSnapshot, type CareerSource} from './source.ts';

const messageOf = (error: unknown) => error instanceof Error ? error.message : 'Carriera non disponibile.';
const boardReward = {id: 'al-suo-posto', title: 'Al suo posto', description: 'Hai rimesso al suo posto una lettera caduta dalla bacheca.'};

export function CareerList({source}: {source: CareerSource}) {
  const [careers, setCareers] = useState<Awaited<ReturnType<CareerSource['list']>>>();
  const [error, setError] = useState('');
  useEffect(() => {
    let current = true;
    source.list().then(
      list => { if (current) setCareers(list); },
      reason => { if (current) setError(messageOf(reason)); },
    );
    return () => { current = false; };
  }, [source]);

  if (error) return <p className="problem" role="alert">{error}</p>;
  if (!careers) return <p role="status">Caricamento delle carriere…</p>;
  return <ul className="career-list" aria-label="Carriere disponibili">{careers.map(career =>
    <li key={career.id}><a href={careerHash(career.id)} onClick={event => {
      if (!event.metaKey && !event.ctrlKey && !event.shiftKey && !event.altKey) {
        history.replaceState(history.state, '', careerHubHash);
      }
    }}>{career.title}</a></li>)}</ul>;
}

export function CareerHub({user}: {user: string}) {
  const source = useMemo(() => localCareerSource(user), [user]);
  return <CareerList source={source}/>;
}

type Send = (action: CareerAction) => void;

function Encounter({snapshot, send, name}: {snapshot: CareerSnapshot; send: Send; name: (id: string) => string}) {
  const {view} = snapshot;
  if (view.tipo !== 'partita' && view.tipo !== 'catena') return null;
  const chain = view.tipo === 'catena';
  const player = chain ? view.scelto : view.giocatore;
  const opponents = chain ? [view.avversario] : view.avversari;
  const modifiers = (chain ? view.catena : view.partita).modificatori ?? [];
  const choices = chain ? view.giocatori.filter(item => !item.vinto).map(item => item.chi) : view.aScelta ?? [];
  return <article className="career-encounter" aria-label="Incontro simulato">
    <h2>Incontro simulato</h2>
    <dl>
      <dt>Alleato</dt><dd>{player ? name(player) : 'Da scegliere'}</dd>
      <dt>Avversari</dt><dd>{opponents.map(name).join(', ')}</dd>
      <dt>Modo</dt><dd>{chain ? 'Duelli a catena' : view.partita.modo === 'duello' ? 'Duello' : 'Tutti contro tutti'}</dd>
      <dt>Livello</dt><dd>Non previsto nella simulazione</dd>
      <dt>Modificatori dichiarati</dt><dd>{modifiers.length ? modifiers.map(id => {
        const modifier = snapshot.package.modificatori[id];
        return <div key={id}>{modifier ? <><strong>{modifier.nome}</strong> · {modifier.testo}</> : id}</div>;
      }) : 'Nessuno'}</dd>
    </dl>
    <p>Modificatori non applicati fino a CA-0f.</p>
    <div className="career-actions">
      {player ? <>
        <button type="button" className="primary" onClick={() => send({type: 'win'})}>Vinci</button>
        <button type="button" onClick={() => send({type: 'lose'})}>Perdi</button>
      </> : choices.map(id => <button type="button" key={id}
        onClick={() => send({type: chain ? 'chooseChainPlayer' : 'choosePlayer', id})}>{name(id)}</button>)}
    </div>
  </article>;
}

/** The views that show a panel over the scene; the lines, the narration and the messages show only the scene and its window. */
const PANEL_VIEWS = new Set(['fine', 'scelta', 'partita', 'catena', 'sconfitta']);

/**
 * The panels over the scene: choice, encounter, defeat and end (G1 content, now over the images). DC22 (2): native buttons. A button that
 * commits a touch on the pointer release (PressButton) replaces the panel before the browser's own click, which then lands on the next
 * choice under the finger and skips it (node D, «Vinci», 8 taps out of 8 in G5).
 */
function Panel({snapshot, send, player}: {snapshot: CareerSnapshot; send: Send; player: string}) {
  const {view, cast} = snapshot;
  const name = (id: string) => cast.personaggi[id]?.nome ?? id;
  const text = (value: string) => conNome(value, player);
  switch (view.tipo) {
    case 'fine':
      return <>
        <p>{view.esito === 'completata' ? 'Giro completato' : 'Giro fallito'}</p>
        <h2>{view.finale.titolo}</h2>
        <button type="button" className="primary" onClick={() => send({type: 'newRun'})}>Nuovo giro</button>
        <Progress snapshot={snapshot}/>
      </>;
    case 'scelta':
      return <>
        <h2>{view.scelta.domanda ? text(view.scelta.domanda) : 'Scegli come proseguire'}</h2>
        <div className="career-actions">{view.opzioni.map(({indice, opzione}) => <button type="button" key={indice}
          onClick={() => send({type: 'choose', index: indice})}>{text(opzione.etichetta)}</button>)}</div>
      </>;
    case 'partita':
    case 'catena':
      return <Encounter snapshot={snapshot} send={send} name={name}/>;
    case 'sconfitta':
      return <>
        <h2>Partita persa</h2>
        <button type="button" className="primary" onClick={() => send({type: 'retry'})}>Ritenta</button>
      </>;
    default:
      return null;
  }
}

function Progress({snapshot, expanded}: {snapshot: CareerSnapshot; expanded?: boolean}) {
  const {account} = snapshot.state;
  const career = snapshot.package.carriera;
  const endings = finali(career);
  const knownEndings = endings.filter(ending => account.finali.includes(ending.id));
  const earnedBoardReward = account.achievement.includes(boardReward.id);
  return <details className="career-progress" open={expanded}>
    <summary>Progressi · Finali {knownEndings.length}/{endings.length} · Achievement {account.achievement.length}/{career.achievement.length + Number(career.id === 'prova')}</summary>
    {knownEndings.length > 0 && <><h2>Finali raggiunti</h2><ul>{knownEndings.map(ending => <li key={ending.id}>{ending.titolo}</li>)}</ul></>}
    <h2>Achievement</h2>
    <ul>{career.achievement.map(achievement => {
      const earned = account.achievement.includes(achievement.id);
      const title = earned || !achievement.nascosto ? achievement.titolo : '???';
      const detail = earned ? achievement.descrizione : indizio(achievement, snapshot.state);
      return <li key={achievement.id}><strong>{title}</strong>{detail && <> · {detail}</>}</li>;
    })}
    {earnedBoardReward && <li><strong>{boardReward.title}</strong> · {boardReward.description}</li>}</ul>
  </details>;
}

export function CareerScreen({id, player, signedIn, source}: {
  id: string; player: string; signedIn: boolean; source: CareerSource;
}) {
  const [snapshot, setSnapshot] = useState<CareerSnapshot>();
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [boardKey, setBoardKey] = useState(0);
  const working = useRef(false);
  useEffect(() => {
    let current = true;
    source.open(id).then(
      value => { if (current) setSnapshot(value); },
      reason => { if (current) setError(messageOf(reason)); },
    );
    return () => { current = false; };
  }, [id, source]);

  const act = (action: CareerAction, after?: () => void) => {
    if (working.current) return;
    working.current = true;
    setBusy(true);
    setError('');
    void source.act(id, action).then(next => { setSnapshot(next); after?.(); }, reason => setError(messageOf(reason))).finally(() => {
      working.current = false;
      setBusy(false);
    });
  };
  const send: Send = action => act(action);

  const exitHref = signedIn ? careerHubHash : '#/';
  if (snapshot && snapshot.view.tipo !== 'mappa') {
    return <main className="career-screen with-stage" aria-label="Carriera">
      <CareerStage snapshot={snapshot} player={player} busy={busy} exitHref={exitHref}
        onAdvance={() => send({type: 'advance'})} onSkip={() => send({type: 'skip'})}>
        {error || PANEL_VIEWS.has(snapshot.view.tipo) ? <>
          {error && <p className="problem" role="alert">{error}</p>}
          {PANEL_VIEWS.has(snapshot.view.tipo) && <fieldset className="career-scene" aria-label="Scelte" disabled={busy}>
            <Panel snapshot={snapshot} send={send} player={player}/>
          </fieldset>}
        </> : null}
      </CareerStage>
    </main>;
  }
  if (snapshot) {
    // What the board last showed, per player and career version: the board memory of the prototype (G6).
    const memoryKey = JSON.stringify([signedIn ? player : null, snapshot.package.id, snapshot.package.versione]);
    return <CareerBoard key={boardKey} snapshot={snapshot} memoryKey={memoryKey} busy={busy} error={error} exitHref={exitHref}
      progress={<Progress snapshot={snapshot} expanded/>}
      reward={snapshot.package.carriera.id === 'prova' && !snapshot.state.account.achievement.includes(boardReward.id)
        ? () => send({type: 'achievement', id: boardReward.id}) : undefined}
      onEnter={id => send({type: 'enter', id})} onRestart={() => {
        if (!window.confirm('Cancellare tutti i progressi di questa carriera?')) return;
        act({type: 'restart'}, () => { forgetMemory(memoryKey); setBoardKey(key => key + 1); });
      }}/>;
  }
  return <main className="career-screen" aria-label="Carriera">
    <div className="career-content">
      <header className="career-header">
        <h1>Carriera</h1>
        <a href={exitHref}>Esci</a>
      </header>
      {error && <p className="problem" role="alert">{error}</p>}
      {!error && <p role="status">Caricamento della carriera…</p>}
    </div>
  </main>;
}

export default function CareerRoute({id, user}: {id: string; user: string | null}) {
  const source = useMemo(() => localCareerSource(user), [user]);
  return <CareerScreen key={JSON.stringify([id, user])} id={id} source={source} player={user ?? 'Giocatore'} signedIn={user !== null}/>;
}
