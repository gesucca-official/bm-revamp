import React, {useEffect, useMemo, useRef, useState} from 'react';
import {conNome, finali, indizio} from '../../../tools/carriere/src/gioco/motore.ts';
import {statiMappa} from '../../../tools/carriere/src/gioco/mappa.ts';
import {PressButton} from '../ui.tsx';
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
        <PressButton className="primary" onClick={() => send({type: 'win'})}>Vinci</PressButton>
        <PressButton onClick={() => send({type: 'lose'})}>Perdi</PressButton>
      </> : choices.map(id => <PressButton key={id}
        onClick={() => send({type: chain ? 'chooseChainPlayer' : 'choosePlayer', id})}>{name(id)}</PressButton>)}
    </div>
  </article>;
}

function MapPanel({snapshot, send}: {snapshot: CareerSnapshot; send: Send}) {
  const {state} = snapshot;
  const career = snapshot.package.carriera;
  const map = statiMappa(career, state);
  const next = career.nodi.filter(node => map[node.id].stato === 'disponibile');
  return <>
    <h2>Prossima tappa</h2>
    <div className="career-actions">{next.map(node => <PressButton className="primary" key={node.id}
      onClick={() => send({type: 'enter', id: node.id})}>{node.titolo}</PressButton>)}</div>
    {career.id === 'prova' && !state.account.achievement.includes(boardReward.id) &&
      <PressButton onClick={() => send({type: 'achievement', id: boardReward.id})}>Rimetti la lettera al suo posto</PressButton>}
  </>;
}

/** The views that show a panel over the scene; the lines, the narration and the messages show only the scene and its window. */
const PANEL_VIEWS = new Set(['fine', 'scelta', 'partita', 'catena', 'sconfitta']);

/** The panels over the scene: choice, encounter, defeat and end (G1 content, now over the images). */
function Panel({snapshot, send, player}: {snapshot: CareerSnapshot; send: Send; player: string}) {
  const {view, cast} = snapshot;
  const name = (id: string) => cast.personaggi[id]?.nome ?? id;
  const text = (value: string) => conNome(value, player);
  switch (view.tipo) {
    case 'fine':
      return <>
        <p>{view.esito === 'completata' ? 'Giro completato' : 'Giro fallito'}</p>
        <h2>{view.finale.titolo}</h2>
        <PressButton className="primary" onClick={() => send({type: 'newRun'})}>Nuovo giro</PressButton>
        <Progress snapshot={snapshot}/>
      </>;
    case 'scelta':
      return <>
        <h2>{view.scelta.domanda ? text(view.scelta.domanda) : 'Scegli come proseguire'}</h2>
        <div className="career-actions">{view.opzioni.map(({indice, opzione}) => <PressButton key={indice}
          onClick={() => send({type: 'choose', index: indice})}>{text(opzione.etichetta)}</PressButton>)}</div>
      </>;
    case 'partita':
    case 'catena':
      return <Encounter snapshot={snapshot} send={send} name={name}/>;
    case 'sconfitta':
      return <>
        <h2>Partita persa</h2>
        <PressButton className="primary" onClick={() => send({type: 'retry'})}>Ritenta</PressButton>
      </>;
    default:
      return null;
  }
}

function Progress({snapshot}: {snapshot: CareerSnapshot}) {
  const {account} = snapshot.state;
  const career = snapshot.package.carriera;
  const endings = finali(career);
  const knownEndings = endings.filter(ending => account.finali.includes(ending.id));
  const earnedBoardReward = account.achievement.includes(boardReward.id);
  return <details className="career-progress">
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
  const working = useRef(false);
  useEffect(() => {
    let current = true;
    source.open(id).then(
      value => { if (current) setSnapshot(value); },
      reason => { if (current) setError(messageOf(reason)); },
    );
    return () => { current = false; };
  }, [id, source]);

  const send: Send = action => {
    if (working.current) return;
    working.current = true;
    setBusy(true);
    setError('');
    void source.act(id, action).then(setSnapshot, reason => setError(messageOf(reason))).finally(() => {
      working.current = false;
      setBusy(false);
    });
  };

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
  return <main className="career-screen" aria-label="Carriera">
    <div className="career-content">
      <header className="career-header">
        <h1>{snapshot?.package.carriera.titolo ?? 'Carriera'}</h1>
        <a href={exitHref}>Esci</a>
      </header>
      {error && <p className="problem" role="alert">{error}</p>}
      {snapshot ? <>
        <fieldset className="career-scene" aria-label="Scena" disabled={busy}>
          <MapPanel snapshot={snapshot} send={send}/>
        </fieldset>
        <Progress snapshot={snapshot}/>
        <PressButton disabled={busy} onClick={() => {
          if (window.confirm('Cancellare tutti i progressi di questa carriera?')) send({type: 'restart'});
        }}>Ricomincia da capo</PressButton>
      </> : !error && <p role="status">Caricamento della carriera…</p>}
    </div>
  </main>;
}

export default function CareerRoute({id, user}: {id: string; user: string | null}) {
  const source = useMemo(() => localCareerSource(user), [user]);
  return <CareerScreen key={JSON.stringify([id, user])} id={id} source={source} player={user ?? 'Giocatore'} signedIn={user !== null}/>;
}
