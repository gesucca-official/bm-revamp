// Server wire strings stay in English for the debug client. Only this client's player copy is translated.
const REASONS: Record<string, string> = {
  'character bound cards should discard something else': 'Scegli una carta regolare da scartare',
  "can't discard character bound card": 'Non puoi scartare una carta legata',
  "can't discard basic action card": 'Non puoi scartare un’azione base',
  "can't discard last resort card": 'Non puoi scartare un’ultima risorsa',
  'cards that use items should explicit which one is targeted': 'Scegli l’oggetto da colpire',
  'already submitted a move': 'Hai già confermato la mossa',
  'cant be cast with current resources': 'Non hai abbastanza risorse',
  'cant pay health down to zero': 'Il costo in salute deve lasciarti in vita',
  'no search choice with these rules': 'Queste regole non prevedono la ricerca di una carta',
  "don't have that card in hand": 'Non hai quella carta in mano',
  "there's no such player": 'Quel giocatore non è al tavolo',
  "don't have that item": 'Quell’oggetto non è in gioco',
  'Game is over or player eliminated': 'La partita è finita o sei stato eliminato',
  'Round resolution failed; state restored, please retry': 'Il turno non è stato risolto: riprova la mossa',
  'Invalid move command': 'La mossa non è valida',
  'Unexpected move field': 'La mossa contiene una scelta non prevista',
  'Invalid player': 'Non puoi muovere per questo giocatore',
  'Invalid game': 'La mossa riguarda un’altra partita',
  'Game is over': 'La partita è finita',
  'Player eliminated': 'Sei stato eliminato',
  'Invalid target': 'Scegli un bersaglio presente al tavolo',
  'Invalid target category': 'Questa carta non può colpire quel bersaglio',
  'Invalid choices': 'Le scelte della mossa non sono valide',
  'Invalid choice': 'Una scelta della mossa non è valida',
  'Discard required': 'Scegli una carta regolare da scartare',
  'Item required': 'Scegli l’oggetto da colpire',
  'Unexpected discard': 'Questa carta non richiede uno scarto',
  'Unexpected item': 'Questa carta non colpisce oggetti',
  'Invalid search choice': 'Scegli una delle carte annunciate',
  'Missing playedCardName': 'Scegli la carta da giocare',
  'Missing playerId': 'Manca il giocatore della mossa',
  'Missing targetId': 'Scegli un bersaglio',
  'Missing gameId': 'Manca la partita della mossa',
};

/** Unknown wire text is diagnostic only: never put server internals in the player's message. */
export function refusal(reason: string, cardName: (binding: string) => string = binding => binding): string {
  if (Object.hasOwn(REASONS, reason)) return `Rifiutata: ${REASONS[reason]}`;
  let match = /^the card does not announce (.+)$/.exec(reason);
  if (match) return `Rifiutata: questa carta non annuncia «${cardName(match[1])}»`;
  match = /^no copy of (.+) in the deck$/.exec(reason);
  if (match) return `Rifiutata: non hai copie di «${cardName(match[1])}» nel mazzo`;
  console.warn('[illegalMove] Motivo sconosciuto:', reason);
  return 'Mossa non accettata dal server';
}
