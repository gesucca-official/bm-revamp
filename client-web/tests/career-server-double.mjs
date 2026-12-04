// CA-0f F4 (DC32 (3)): a double of the career server of docs/api.md («Carriere»), for the tests and the career verifications only. The
// real server is the authority; this double replays its contract with the TS engine (the conformity traces bind the two engines, F1):
// list, open (first open creates the run at revision 1), act with the revision (conflitto, in-partita, richiesta, rifiutata), `gioca`
// opening a match in progress, and the outcome, which only the test decides (`finish`) and which comes back as a pushed state.
// It is not in the build: the client has no local source and no simulated match.
import {createHash} from 'node:crypto';
import {readFileSync} from 'node:fs';
import {
  avanti, entra, nuovoAccount, nuovoGiro, ottieniAchievement, perdi, ritenta, salta, scegli, scegliCatena, scegliGiocatore, vinci, vista,
} from '../../tools/carriere/src/gioco/motore.ts';

export const trialText = readFileSync(new URL('../../tools/carriere/pacchetti/prova.json', import.meta.url), 'utf8');
const INTERFACE_ACHIEVEMENTS = ['al-suo-posto'];

export function careerServerDouble({text = trialText} = {}) {
  const pkg = JSON.parse(text);
  const impronta = createHash('sha256').update(text).digest('hex');
  const career = pkg.carriera;
  let record = null;
  let match = null;
  let games = 0;
  const state = (eventi = []) => ({carriera: pkg.id, versione: pkg.versione, impronta, revision: record.revision, stato: record.stato, eventi,
    ...(match ? {partita: {...match}} : {})});
  const error = (codice, motivo = codice) => ({carriera: pkg.id, errore: {codice, motivo}});
  const apply = azione => {
    const s = record.stato;
    switch (azione.tipo) {
      case 'nuovoGiro': return {stato: nuovoGiro(career, s.account, s.giro), eventi: []};
      case 'entra': return entra(career, s, azione.nodo);
      case 'avanti': return avanti(career, s);
      case 'salta': return salta(career, s);
      case 'scegli': return scegli(career, s, azione.indice);
      case 'scegliGiocatore': return scegliGiocatore(career, s, azione.chi);
      case 'scegliCatena': return scegliCatena(career, s, azione.chi);
      case 'ritenta': return ritenta(career, s);
      case 'achievement':
        if (!INTERFACE_ACHIEVEMENTS.includes(azione.id)) throw new Error('achievement non dell’interfaccia');
        return ottieniAchievement(career, s, azione.id);
      default: return null;
    }
  };
  const double = {
    id: pkg.id,
    impronta,
    get revision() { return record?.revision ?? 0; },
    get match() { return match; },
    list: () => [{id: pkg.id, titolo: career.titolo, versione: pkg.versione, giocabile: true}],
    open(id) {
      if (id !== pkg.id) return {carriera: id, errore: {codice: 'non-disponibile', motivo: 'Carriera non disponibile.'}};
      record ??= {revision: 1, stato: nuovoGiro(career, nuovoAccount())};
      return state();
    },
    act(id, body) {
      if (id !== pkg.id) return {carriera: id, errore: {codice: 'non-disponibile', motivo: 'Carriera non disponibile.'}};
      let request;
      try { request = typeof body === 'string' ? JSON.parse(body) : body; } catch { return error('richiesta'); }
      if (!record) return error('non-aperta');
      if (match?.inCorso) return error('in-partita', 'Partita della carriera in corso.');
      if (request?.revision !== record.revision) return error('conflitto', 'Revisione diversa da quella salvata.');
      const azione = request.azione ?? {};
      if (azione.tipo === 'gioca') {
        const view = vista(career, record.stato);
        const player = view.tipo === 'catena' ? view.scelto : view.tipo === 'partita' ? view.giocatore : null;
        if (!player) return error('rifiutata', 'Nessuna partita da giocare qui.');
        const g = record.stato.giro;
        match = {gameId: `career-double-${++games}`, inCorso: true, giro: g.numero, nodo: g.nodo, passo: g.passo, tentativo: 1, alleato: player,
          mazzo: `starter-${player}`, modo: view.tipo === 'partita' && view.partita.modo !== 'duello' ? 'careerFfa' : 'career1vCom', livello: 'NORMALE'};
        record = {revision: record.revision + 1, stato: record.stato};
        return state();
      }
      let result;
      try { result = apply(azione); } catch (e) { return error('rifiutata', String(e?.message ?? e)); }
      if (!result) return error('richiesta', `Azione sconosciuta: ${azione.tipo}`);
      record = {revision: record.revision + 1, stato: result.stato};
      return state(result.eventi);
    },
    /** The end of the match in progress, decided by the test: the state the server pushes on /user/queue/career/state. */
    finish(esito) {
      if (!match?.inCorso) throw new Error('no career match in progress');
      const won = esito === 'vittoria';
      const result = won ? vinci(career, record.stato) : perdi(career, record.stato);
      match = {...match, inCorso: false, esito, turni: 5, valida: true, motivo: 'valida'};
      record = {revision: record.revision + 1, stato: result.stato};
      return state(result.eventi);
    },
    /** A change made elsewhere (another tab): the revision moves, so the client's next action is a conflict. */
    bump() { record = {revision: record.revision + 1, stato: record.stato}; return state(); },
  };
  return double;
}

/** The SEND destinations of the careers and the double's answers, as the session's link would deliver them. */
export function careerReply(double, destination, body) {
  if (destination === '/app/career/list') return ['/user/queue/career/list', double.list()];
  const open = /^\/app\/career\/([a-z0-9-]+)\/open$/.exec(destination);
  if (open) return ['/user/queue/career/state', double.open(open[1])];
  const act = /^\/app\/career\/([a-z0-9-]+)\/act$/.exec(destination);
  if (act) return ['/user/queue/career/state', double.act(act[1], body)];
  return null;
}

/**
 * The double behind a Playwright page, in place of the game server: sign-in, the SockJS info and the STOMP WebSocket are routed to it. The
 * session gets an empty resume and a minimal account; career SENDs are answered by the double. Returns the frames sent and `push(state)`.
 */
export async function routeCareerServer(page, double, {user = 'Ospite di prova'} = {}) {
  const sent = [];
  const counts = {states: 0};
  let socket = null;
  const subscriptions = new Map();
  let messages = 0;
  const frame = (command, headers, body = '') =>
    `${command}\n${Object.entries(headers).map(([key, value]) => `${key}:${value}`).join('\n')}\n\n${body}\u0000`;
  const deliver = (destination, payload) => {
    const id = subscriptions.get(destination);
    if (id === undefined || !socket) return false;
    const body = typeof payload === 'string' ? payload : JSON.stringify(payload);
    socket.send(`a${JSON.stringify([frame('MESSAGE', {destination, subscription: id, 'message-id': String(++messages),
      'content-type': 'application/json', 'content-length': String(Buffer.byteLength(body))}, body)])}`);
    if (destination === '/user/queue/career/state') counts.states++;
    return true;
  };
  await page.route('**/rest/sign-in/validate', route => route.fulfill({contentType: 'application/json', body: 'true'}));
  await page.route('**/ws/info**', route => route.fulfill({contentType: 'application/json',
    body: JSON.stringify({websocket: true, origins: ['*:*'], cookie_needed: false, entropy: 1})}));
  await page.routeWebSocket(/\/ws\/[^/]+\/[^/]+\/websocket/, ws => {
    socket = ws;
    subscriptions.clear();
    ws.send('o');
    ws.onMessage(raw => {
      let frames;
      try { frames = JSON.parse(String(raw)); } catch { return; }
      for (const text of frames) {
        const [head, ...rest] = text.split('\n\n');
        const lines = head.split('\n');
        const command = lines[0].trim();
        const headers = Object.fromEntries(lines.slice(1).map(line => [line.slice(0, line.indexOf(':')), line.slice(line.indexOf(':') + 1)]));
        const body = rest.join('\n\n').replace(/\u0000$/, '');
        if (command === 'CONNECT' || command === 'STOMP') {
          ws.send(`a${JSON.stringify([frame('CONNECTED', {version: '1.2', 'heart-beat': '0,0', 'user-name': user})])}`);
        } else if (command === 'SUBSCRIBE') {
          subscriptions.set(headers.destination, headers.id);
          if (headers.receipt) ws.send(`a${JSON.stringify([frame('RECEIPT', {'receipt-id': headers.receipt})])}`);
        } else if (command === 'UNSUBSCRIBE') {
          for (const [destination, id] of subscriptions) if (id === headers.id) subscriptions.delete(destination);
        } else if (command === 'SEND') {
          sent.push({destination: headers.destination, body});
          if (headers.destination === '/app/session/resume') deliver('/user/queue/session/resume', {status: 'none'});
          else if (headers.destination === `/app/user/${user}/account`) {
            deliver('/user/queue/account/data', {username: user, email: null, role: 'USER', decks: [], collection: {cards: [], characters: []}});
          } else if (headers.destination === '/app/connections/users/tell/me') deliver('/topic/connections/users', []);
          else {
            const reply = careerReply(double, headers.destination, body);
            if (reply) deliver(...reply);
          }
        }
      }
    });
  });
  return {sent, get states() { return counts.states; }, push: state => deliver('/user/queue/career/state', state), close: () => socket?.close()};
}
