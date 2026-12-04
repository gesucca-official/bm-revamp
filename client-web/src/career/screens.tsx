import React, {useEffect, useMemo, useRef, useState} from 'react';
import {conNome, finali, indizio} from '../../../tools/carriere/src/gioco/motore.ts';
import {CareerBoard} from './board.tsx';
import {builtPackages} from './builtin.ts';
import {careerHash, careerHubHash} from './route.ts';
import {CareerStage} from './scene.tsx';
import {
  encounterStep, serverCareerSource, type CareerAction, type CareerChannel, type CareerSnapshot, type CareerSource,
} from './source.ts';

const messageOf = (error: unknown) => error instanceof Error ? error.message : 'Carriera non disponibile.';
const boardReward = {id: 'al-suo-posto', title: 'Al suo posto', description: 'Hai rimesso al suo posto una lettera caduta dalla bacheca.'};

/** What the careers need of the session (CA-0f F4): its link, present with the careers switch on, and the account. */
export type CareerHost = {user: string; careerChannel?: () => CareerChannel | null};

/** One server source per mounted screen, closed with it: its subscriptions live on the session's link. */
function useServerSource(host: CareerHost): CareerSource {
  const source = useMemo(() => serverCareerSource(host.careerChannel?.() ?? null, builtPackages), [host, host.user]);
  useEffect(() => () => source.close(), [source]);
  return source;
}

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
  if (careers.length === 0) return <p role="status">Nessuna carriera disponibile su questo server.</p>;
  return <ul className="career-list" aria-label="Carriere disponibili">{careers.map(career =>
    <li key={career.id}>{career.playable ? <a href={careerHash(career.id)} onClick={event => {
      if (!event.metaKey && !event.ctrlKey && !event.shiftKey && !event.altKey) {
        history.replaceState(history.state, '', careerHubHash);
      }
    }}>{career.title}</a> : <>{career.title}{career.reason && <> · {career.reason}</>}</>}</li>)}</ul>;
}

export function CareerHub({session}: {session: CareerHost}) {
  return <CareerList source={useServerSource(session)}/>;
}

type Send = (action: CareerAction) => void;

const LOST: Record<string, string> = {
  pareggio: 'Pareggio: per la carriera conta come una sconfitta.',
  forfait: 'Partita lasciata: per la carriera conta come una sconfitta.',
};

/** CA-0f F4: the real match. «Gioca» asks the server for it; while it is in progress the panel only leads back to the table. */
function Encounter({snapshot, send, name, toTable}: {
  snapshot: CareerSnapshot; send: Send; name: (id: string) => string; toTable: (gameId: string) => void;
}) {
  const {view, match} = snapshot;
  const step = encounterStep(snapshot);
  if (view.tipo !== 'partita' && view.tipo !== 'catena') return null;
  const chain = view.tipo === 'catena';
  const player = chain ? view.scelto : view.giocatore;
  const opponents = chain ? [view.avversario] : view.avversari;
  const modifiers = (chain ? view.catena : view.partita).modificatori ?? [];
  const choices = chain ? view.giocatori.filter(item => !item.vinto).map(item => item.chi) : view.aScelta ?? [];
  return <article className="career-encounter" aria-label="Incontro">
    <h2>Incontro</h2>
    <dl>
      <dt>Alleato</dt><dd>{player ? name(player) : 'Da scegliere'}</dd>
      <dt>Avversari</dt><dd>{opponents.map(name).join(', ')}</dd>
      <dt>Modo</dt><dd>{chain ? 'Duelli a catena' : view.partita.modo === 'duello' ? 'Duello' : 'Tutti contro tutti'}</dd>
      <dt>Livello</dt><dd>Normale</dd>
      <dt>Mazzo</dt><dd>Starter del personaggio</dd>
      <dt>Modificatori dichiarati</dt><dd>{modifiers.length ? modifiers.map(id => {
        const modifier = snapshot.package.modificatori[id];
        return <div key={id}>{modifier ? <><strong>{modifier.nome}</strong> · {modifier.testo}</> : id}</div>;
      }) : 'Nessuno'}</dd>
    </dl>
    <p>Modificatori non ancora applicati dal gioco.</p>
    {match?.outcome === 'riavvio' && step === 'play' && <p>La partita precedente è stata chiusa da un riavvio del server: si gioca di nuovo.</p>}
    <div className="career-actions">
      {step === 'playing' && match ? <>
        <p role="status">Partita in corso: l’esito lo registra il server.</p>
        <button type="button" className="primary" onClick={() => toTable(match.gameId)}>Torna al tavolo</button>
      </> : step === 'play' ? <button type="button" className="primary" onClick={() => send({type: 'play'})}>Gioca</button>
        : choices.map(id => <button type="button" key={id}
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
function Panel({snapshot, send, player, toTable}: {snapshot: CareerSnapshot; send: Send; player: string; toTable: (gameId: string) => void}) {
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
      return <Encounter snapshot={snapshot} send={send} name={name} toTable={toTable}/>;
    case 'sconfitta':
      return <>
        <h2>Partita persa</h2>
        {snapshot.match?.outcome && LOST[snapshot.match.outcome] && <p>{LOST[snapshot.match.outcome]}</p>}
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

export function CareerScreen({id, player, source}: {id: string; player: string; source: CareerSource}) {
  const [snapshot, setSnapshot] = useState<CareerSnapshot>();
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [busy, setBusy] = useState(false);
  const working = useRef(false);
  // Only a newer revision replaces what is shown: the pushed outcome may arrive before or after the answer to an open.
  const show = (next: CareerSnapshot) => setSnapshot(previous => !previous || next.revision >= previous.revision ? next : previous);
  useEffect(() => {
    let current = true;
    const unwatch = source.watch(next => { if (current && next.package.id === id) { show(next); setNotice(''); } });
    source.open(id).then(
      value => { if (current) show(value); },
      reason => { if (current) setError(messageOf(reason)); },
    );
    return () => { current = false; unwatch(); };
  }, [id, source]);

  // Back from the table before the server has read the outcome: the pushed state brings it; one reopening after 5 s in case it was missed.
  const playing = snapshot && encounterStep(snapshot) === 'playing' ? snapshot.match?.gameId : undefined;
  useEffect(() => {
    if (!playing) return;
    const timer = setTimeout(() => { source.open(id).then(show, () => {}); }, 5000);
    return () => clearTimeout(timer);
  }, [playing, id, source]);

  const send: Send = action => {
    if (working.current) return;
    working.current = true;
    setBusy(true);
    setError('');
    setNotice('');
    void source.act(id, action).then(next => {
      show(next);
      setNotice(next.notice ?? '');
      // «Gioca» answered with the match in progress: to the table (the session attaches it, like a quick game ready).
      if (action.type === 'play' && !next.notice && next.match?.inProgress) source.table(next.match.gameId);
    }, reason => setError(messageOf(reason))).finally(() => {
      working.current = false;
      setBusy(false);
    });
  };
  const toTable = (gameId: string) => source.table(gameId);

  const exitHref = careerHubHash;
  const message = error || notice;
  if (snapshot && snapshot.view.tipo !== 'mappa') {
    return <main className="career-screen with-stage" aria-label="Carriera">
      <CareerStage snapshot={snapshot} player={player} busy={busy} exitHref={exitHref}
        onAdvance={() => send({type: 'advance'})} onSkip={() => send({type: 'skip'})}>
        {message || PANEL_VIEWS.has(snapshot.view.tipo) ? <>
          {error && <p className="problem" role="alert">{error}</p>}
          {!error && notice && <p role="status">{notice}</p>}
          {PANEL_VIEWS.has(snapshot.view.tipo) && <fieldset className="career-scene" aria-label="Scelte" disabled={busy}>
            <Panel snapshot={snapshot} send={send} player={player} toTable={toTable}/>
          </fieldset>}
        </> : null}
      </CareerStage>
    </main>;
  }
  if (snapshot) {
    // What the board last showed, per player and career version: the board memory of the prototype (G6).
    const memoryKey = JSON.stringify([player, snapshot.package.id, snapshot.package.versione]);
    return <CareerBoard snapshot={snapshot} memoryKey={memoryKey} busy={busy} error={message} exitHref={exitHref}
      progress={<Progress snapshot={snapshot} expanded/>}
      reward={snapshot.package.carriera.id === 'prova' && !snapshot.state.account.achievement.includes(boardReward.id)
        ? () => send({type: 'achievement', id: boardReward.id}) : undefined}
      onEnter={node => send({type: 'enter', id: node})} onRestart={() => {
        // DC33: a new run from the start, also in the middle of one (never during a match: the board is not shown then). The account
        // stays: explored branches, unlocks, achievements, endings. A run not finished asks first.
        if (!snapshot.state.giro.fine && !window.confirm('Ricominciare la carriera dall’inizio? Il giro in corso si perde; i progressi restano.')) return;
        send({type: 'newRun'});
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

/** CA-0f F4: the career page of a signed-in player; main.tsx shows the login form on it otherwise (the server serves no guest). */
export default function CareerRoute({id, session}: {id: string; session: CareerHost}) {
  const source = useServerSource(session);
  return <CareerScreen key={JSON.stringify([id, session.user])} id={id} source={source} player={session.user}/>;
}
