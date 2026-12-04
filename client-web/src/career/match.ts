import type {Session} from '../session.ts';

/**
 * CA-0f F6 (DC35 (2), DC32 (2)): the table is a career match, as the careers' `leave` in session.ts decides it (the match «Gioca»
 * attached, or a match resumed on a career's page). Its end panel has one «Continua», which goes back to the scene like `leave` does.
 * Only the build with the careers switch on calls it (table.tsx).
 */
export const careerMatch = (session: Session): boolean =>
  session.gameId !== null && (session.careerGame === session.gameId || session.careerReturn?.() === true);
