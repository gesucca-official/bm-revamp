import type {Container} from 'pixi.js';

/** SB-33m: how the scene destroys what it no longer draws. In Pixi 8.22 `Graphics.destroy(options)` destroys the context it
 * owns only when called without options or with `context: true` (pixi.js/lib/scene/graphics/shared/Graphics.mjs, `destroy`);
 * with `{children: true}` alone the `GraphicsContext` stays registered in the renderer's `GraphicsContextSystem`
 * (`_managedContexts`) with its geometry until Pixi's own collector unloads it after 60–90 s unused. Every Graphics of the scene
 * owns its context (`new Graphics()`, never a shared one), so destroying the context with it is always right. */
export const DISPOSE={children:true,context:true} as const;

export function dispose(node:Container){node.destroy(DISPOSE);}
