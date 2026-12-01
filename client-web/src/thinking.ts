import type {View} from './contracts.ts';
import type {Timers} from './session.ts';

/**
 * SB-30b V3 (D85 (4), D232 (2)): «sta pensando». R03 2.4: Facile, Normale and Difficile choose without waiting, the Maestro may
 * take up to 2 s. After the own move (`pendingMove`, so the turn has not advanced) and while a live opponent is a Maestro, the
 * computer is thinking until `/topic/game/{id}/update` brings the next view. Derived from the view only: the level comes with
 * the opponent (D234 (5)), so it holds after a resume from another device too. Never for the other levels nor for humans:
 * their wait is someone else's choice, not a computer thinking.
 */
export function maestroThinking(view: View, me: string, phase: string): boolean {
  if (phase !== 'pending' || view.over || view.forfeits[me] || view.players[me]?.character.dead) return false;
  return Object.values(view.players).some(p => p.playerId !== me && p.level === 'MAESTRO' && !p.character.dead && !view.forfeits[p.playerId]);
}

/**
 * The Maestro thinks from the opening of each turn (D234 (2)): when it has already presented, the own move resolves the turn at
 * once and the pending view lasts only until the update. The indicator waits this long before showing, so it does not flash.
 */
export const THINKING_DELAY = 300;

/** Shows the indicator once the thinking state has lasted {@link THINKING_DELAY}; hides it at once when the state ends. */
export class ThinkingDelay {
  shown = false;
  private timer = 0;
  private readonly timers: Timers;
  private readonly changed: () => void;
  constructor(timers: Timers, changed: () => void) { this.timers = timers; this.changed = changed; }
  update(active: boolean) {
    if (!active) {
      if (this.timer) { this.timers.clear(this.timer); this.timer = 0; }
      if (this.shown) { this.shown = false; this.changed(); }
      return;
    }
    if (this.shown || this.timer) return;
    this.timer = this.timers.set(() => { this.timer = 0; this.shown = true; this.changed(); }, THINKING_DELAY);
  }
  dispose() { if (this.timer) this.timers.clear(this.timer); this.timer = 0; }
}
