// CA-0g G5: felt, paper, plastic and twine from the still layers of the prototype board.
import React from 'react';
import {assetUrl} from './assets.ts';
import {pinPath} from './board-assets.ts';
import {PIN_GEOMETRY, PLASTIC_PINS, hangingString, highlighterCircle, seededRandom, tearNote,
  type BoardBox, type BoardLayout, type Letter, type Pin, type PinTone, type Point, type Stain, type StringLink} from './board-model.ts';

const LIGHT = {x: 0.6, y: 0.8};
const tintId = (tone: PinTone) => `career-board-tint-${tone}`;

export function DrawLetters({letters, x, y, fs, anchor = 'start', row, hidden}: {
  letters: Letter[]; x: number; y: number; fs: number; anchor?: 'start' | 'middle';
  /** G6: the row that the loose letter is measured on, and the index of the letter that has left it. */ row?: string; hidden?: number;
}) {
  let previousOffset = 0;
  return <text x={x} y={y} fontSize={fs} textAnchor={anchor} className="career-board-letters" filter="url(#plastica)" data-board-row={row}>
    {letters.map((letter, i) => {
      const dy = (letter.dy - previousOffset) * fs;
      previousOffset = letter.dy;
      return <tspan key={i} dy={dy} rotate={letter.rotation} fill={letter.missing || i === hidden ? 'none' : `var(--board-letter-${letter.tone})`}>
        {letter.c === ' ' ? '\u00a0' : letter.c}
      </tspan>;
    })}
  </text>;
}

const PIN_HEIGHT: Record<Pin['shape'], number> = {tonda: 1.1, cilindro: 1.7, ottone: 0.3, spillo: 0.9, chiodino: 0.6, ombrello: 1.3};

export function DrawPin({id, anchor, size, pin}: {id?: string; anchor: Point; size: number; pin: Pin}) {
  const {x, y} = anchor, geometry = PIN_GEOMETRY[pin.shape];
  const r = size * 0.19, shadow = PIN_HEIGHT[pin.shape] * r;
  const tilt = pin.tilt * Math.PI / 180;
  const dx = (geometry.head.x - geometry.anchor.x) * size, dy = (geometry.head.y - geometry.anchor.y) * size;
  const sx = x + dx * Math.cos(tilt) - dy * Math.sin(tilt) + LIGHT.x * shadow;
  const sy = y + dx * Math.sin(tilt) + dy * Math.cos(tilt) + LIGHT.y * shadow;
  const tint = PLASTIC_PINS.has(pin.shape) && pin.tone !== 'here';
  return <g data-board-pin={id}>
    <ellipse cx={sx} cy={sy} rx={r * (pin.shape === 'ottone' ? 1.25 : 0.95)} ry={r * 0.7}
      fill="var(--board-pin-shadow)" filter="url(#sfoca-poco)" transform={`rotate(${Math.atan2(LIGHT.y, LIGHT.x) * 57.3} ${sx} ${sy})`}/>
    <image href={assetUrl(pinPath(pin.shape))} x={x - geometry.anchor.x * size} y={y - geometry.anchor.y * size}
      width={size} height={size} transform={`rotate(${pin.tilt} ${x} ${y})`} filter={tint ? `url(#${tintId(pin.tone)})` : undefined}/>
  </g>;
}

/**
 * The highlighter: the first turn, then the part that passes again over the start, where the colour builds up. G6: traced in `trace`
 * seconds like a hand gesture, starting `delay` seconds after the board opens (a CSS animation; still with reduced motion).
 */
export function DrawHighlighter({id, box, pitch, delay = 0, trace = 0}: {id: string; box: BoardBox; pitch: number; delay?: number; trace?: number}) {
  const {points, sweep} = highlighterCircle(id, box, pitch * 0.8);
  const joinAt = Math.round(((points.length - 1) * Math.PI * 2) / sweep);
  const passes = [points.slice(0, joinAt + 1), points.slice(joinAt)];
  const lengths = passes.map(pass => pass.reduce((s, q, i) => (i ? s + Math.hypot(q.x - pass[i - 1].x, q.y - pass[i - 1].y) : 0), 0));
  const total = lengths[0] + lengths[1];
  return <g data-board-highlight={id} fill="none" stroke="var(--board-highlighter)" strokeWidth={pitch * 1.35}
    strokeLinecap="round" strokeLinejoin="round" pointerEvents="none">
    {passes.map((pass, index) => <path key={index} d={'M' + pass.map(point => `${point.x},${point.y}`).join(' L')}
      style={trace > 0 ? {strokeDasharray: lengths[index].toFixed(1), '--length': lengths[index].toFixed(1),
        '--delay': `${(delay + (index ? trace * lengths[0] / total : 0)).toFixed(2)}s`,
        '--duration': `${(trace * lengths[index] / total).toFixed(2)}s`} as React.CSSProperties : undefined}/>)}
  </g>;
}

export function DrawArrow({x, y, fs}: {x: number; y: number; fs: number}) {
  const a = fs * 0.62, s = fs * 0.12;
  return <path filter="url(#plastica)" fill="var(--board-letter-ivory)" transform={`translate(${x} ${y - fs * 0.36})`}
    d={`M0,${-s} H${a * 0.62} V${-s * 2.6} L${a},0 L${a * 0.62},${s * 2.6} V${s} H0 Z`} />;
}
export function DrawStar({x, y, r}: {x: number; y: number; r: number}) {
  const points = Array.from({length: 10}, (_, i) => {
    const ang = -Math.PI / 2 + (i * Math.PI) / 5, rr = i % 2 ? r * 0.45 : r;
    return `${(x + Math.cos(ang) * rr).toFixed(1)},${(y + Math.sin(ang) * rr).toFixed(1)}`;
  }).join(' ');
  return <polygon points={points} fill="var(--board-letter-parchment)" filter="url(#plastica)" />;
}

const closedPath = (q: Point[], dx = 0, dy = 0) => 'M' + q.map(p => `${(p.x + dx).toFixed(1)},${(p.y + dy).toFixed(1)}`).join(' L') + ' Z';

export function DrawNote({x, y, w, h, rotation, fs, torn}: {x: number; y: number; w: number; h: number; rotation: number; fs: number;
  torn?: string}) {
  if (torn) {
    const {outline, pieces} = tearNote(torn, w, h);
    return (
      <g transform={`translate(${x} ${y}) rotate(${rotation})`} data-board-tears={pieces.length}>
        <path d={closedPath(outline, 4, 6)} fill="var(--board-note-shadow)" filter="url(#sfoca)" />
        <path d={closedPath(outline)} fill="url(#carta-postit)" />
        <text x={0} y={h * 0.82} fontSize={fs} textAnchor="middle" className="career-board-ink closed">???</text>
      </g>
    );
  }
  return (
    <g transform={`translate(${x} ${y}) rotate(${rotation})`}>
      <path d={`M${-w / 2 + 4},6 H${w / 2 + 5} V${h + 2} Q${w / 2},${h + 8} ${w / 2 - w * 0.15},${h + 6} H${-w / 2 + 4} Z`} fill="var(--board-note-shadow)" filter="url(#sfoca)" />
      <path d={`M${-w / 2},0 H${w / 2} V${h - h * 0.12} Q${w / 2 - w * 0.04},${h} ${w / 2 - w * 0.12},${h} H${-w / 2} Z`} fill="url(#carta-postit)" />
      <path d={`M${w / 2 - w * 0.12},${h} Q${w / 2 - w * 0.06},${h - h * 0.1} ${w / 2},${h - h * 0.12}`} fill="var(--board-note-fold)" />
      <text x={0} y={h * 0.82} fontSize={fs} textAnchor="middle" className="career-board-ink">???</text>
    </g>
  );
}

export function DrawString({a, b, kind, defeat, id, seed = id}: {a: Point; b: Point; kind: StringLink['kind']; defeat: boolean; id: string;
  seed?: string}) {
  const twine = defeat ? 'var(--board-twine-defeat)' : 'var(--board-twine)';
  const edge = defeat ? 'var(--board-twine-defeat-edge)' : 'var(--board-twine-edge)';

  if (kind === 'arrotolata') {
    const r = seededRandom(seed);
    const coils = [0, 1, 2].map(i => `M${a.x - 7 + i},${a.y} a${7 - i},${4 + r() * 2} 0 1 0 ${14 - 2 * i},0 a${7 - i},${4 + r() * 2} 0 1 0 ${-(14 - 2 * i)},0`).join(' ');
    const dx = b.x - a.x, l = Math.hypot(dx, b.y - a.y) || 1;
    const tail = `M${a.x},${a.y} q${(dx / l) * 10},${20} ${(dx / l) * 6 + 2},${42 + r() * 12}`;
    return (
      <g fill="none" data-board-string={id} data-string-kind="arrotolata">
        <path d={coils} stroke={twine} strokeWidth={1.5} />
        <g className="tail">
          <path d={tail} stroke="var(--board-note-shadow)" strokeWidth={2} transform="translate(3 4)" filter="url(#sfoca-poco)" />
          <path d={tail} stroke={twine} strokeWidth={1.5} />
        </g>
      </g>
    );
  }
  const {d, shadow} = stringPaths(hangingString(a, b, kind));
  return (
    <g fill="none" strokeLinecap="round" strokeLinejoin="round" data-board-string={id} data-string-kind={kind}>
      <path className="shadow" d={shadow} stroke="var(--board-twine-shadow)" strokeWidth={2.4} filter="url(#sfoca-poco)" />
      <path className="cord" d={d} stroke={edge} strokeWidth={kind === 'tesa' ? 2.4 : 2.1} />
      <path className="cord" d={d} stroke={twine} strokeWidth={kind === 'tesa' ? 1.6 : 1.3} strokeDasharray="3 1.2" />
    </g>
  );
}

export function stringPaths({points, lift}: {points: Point[]; lift: number[]}): {d: string; shadow: string} {
  const d = 'M' + points.map(q => `${q.x.toFixed(1)},${q.y.toFixed(1)}`).join(' L');
  const shadow = 'M' + points.map((q, i) => {
    const o = 2 + lift[i] * 7;
    return `${(q.x + LIGHT.x * o).toFixed(1)},${(q.y + LIGHT.y * o).toFixed(1)}`;
  }).join(' L');
  return {d, shadow};
}

export function DrawStains({stains, d}: {stains: Stain[]; d: BoardLayout}) {
  const span = Math.min(d.fw, d.fh) * (d.vertical ? 1.6 : 1);
  return (
    <g>
      {stains.map((m, i) => {
        const x = d.fx + m.x * d.fw, y = d.fy + m.y * d.fh, r = m.r * span;
        const g = seededRandom(`macchia:${i}:${m.x}`);
        switch (m.kind) {
          case 'consunto':
            return <ellipse key={i} cx={x} cy={y} rx={r} ry={r * 0.7} transform={`rotate(${m.rotation} ${x} ${y})`} fill="url(#consunto-grad)" filter="url(#consunto)" />;
          case 'alone':
            return (
              <g key={i} filter="url(#irregolare)">
                <circle cx={x} cy={y} r={r} fill="var(--board-wine)" opacity={0.1} />
                <circle cx={x} cy={y} r={r} fill="none" stroke="var(--board-wine)" strokeWidth={2 + g() * 2.4} opacity={0.6} strokeDasharray={`${r * (2 + g() * 3)} ${r * 0.35}`} />
                <circle cx={x + r * 0.08} cy={y - r * 0.05} r={r * 0.94} fill="none" stroke="var(--board-wine)" strokeWidth={1} opacity={0.3} />
              </g>
            );
          case 'schizzo':
            return (
              <g key={i} filter="url(#irregolare)" fill="var(--board-wine)" opacity={0.55}>
                <ellipse cx={x} cy={y} rx={r} ry={r * 0.65} transform={`rotate(${m.rotation} ${x} ${y})`} />
                {Array.from({length: 9}, (_, j) => <circle key={j} cx={x + (g() - 0.5) * r * 5} cy={y + (g() - 0.5) * r * 3} r={0.8 + g() * r * 0.25} />)}
              </g>
            );
          case 'caffe':
            return <circle key={i} cx={x} cy={y} r={r} fill="none" stroke="var(--board-coffee)" strokeWidth={2.4} opacity={0.3} filter="url(#irregolare)" strokeDasharray={`${r * 4} ${r * 0.6}`} />;
          case 'ditata':
            return (
              <g key={i} transform={`rotate(${m.rotation} ${x} ${y})`} fill="none" stroke="var(--board-fingerprint)" strokeWidth={0.9}>
                {Array.from({length: 6}, (_, j) => <ellipse key={j} cx={x} cy={y} rx={r * (0.4 + j * 0.2)} ry={r * (0.6 + j * 0.25)} />)}
              </g>
            );
          default:
            return <path key={i} d={`M${x},${y} q${r * 0.1},${r * 0.5} ${-r * 0.03},${r}`} stroke="var(--board-wine)" strokeWidth={r * 0.12} opacity={0.35}
              strokeLinecap="round" fill="none" filter="url(#irregolare)" />;
        }
      })}
    </g>
  );
}

export function BoardDefs({d, pinTones}: {d: BoardLayout; pinTones: PinTone[]}) {
  const {fs, fw, p, fx, fy} = d;
  return (
    <defs>
      <filter id="pelo" x="0" y="0" width="100%" height="100%">
        <feTurbulence type="fractalNoise" baseFrequency="0.85" numOctaves="3" seed="7" />
        <feComponentTransfer result="grain"><feFuncA type="linear" slope="0.26" intercept="-0.07" /></feComponentTransfer>
        <feFlood floodColor="var(--board-felt-grain)" />
        <feComposite in2="grain" operator="in" />
      </filter>
      <filter id="aloni" x="0" y="0" width="100%" height="100%">
        <feTurbulence type="fractalNoise" baseFrequency="0.006 0.01" numOctaves="3" seed="3" />
        <feComponentTransfer result="grain"><feFuncA type="linear" slope="0.55" intercept="-0.2" /></feComponentTransfer>
        <feFlood floodColor="var(--board-felt-patches)" />
        <feComposite in2="grain" operator="in" />
      </filter>
      {}
      <filter id="consunto" x="-10%" y="-10%" width="120%" height="120%">
        <feTurbulence type="fractalNoise" baseFrequency="0.09" numOctaves="3" seed="9" result="rumore" />
        <feColorMatrix in="rumore" type="matrix" values="0 0 0 0 0  0 0 0 0 0  0 0 0 0 0  0 0 0 -2.4 1.55" result="buchi" />
        <feComposite in="SourceGraphic" in2="buchi" operator="in" />
      </filter>
      <radialGradient id="consunto-grad">
        <stop offset="0" stopColor="var(--board-worn-light)" stopOpacity=".55" />
        <stop offset=".6" stopColor="var(--board-worn-middle)" stopOpacity=".35" />
        <stop offset="1" stopColor="var(--board-worn-edge)" stopOpacity="0" />
      </radialGradient>
      {}
      <filter id="plastica" x="-15%" y="-30%" width="135%" height="180%" colorInterpolationFilters="sRGB">
        <feGaussianBlur in="SourceAlpha" stdDeviation={fs * 0.018} result="sfocata" />
        <feComponentTransfer in="sfocata" result="forma"><feFuncA type="linear" slope="1.9" intercept="-0.3" /></feComponentTransfer>
        <feComposite in="SourceGraphic" in2="forma" operator="in" result="colore" />
        <feGaussianBlur in="forma" stdDeviation={fs * 0.05} result="rilievo" />
        <feDiffuseLighting in="rilievo" surfaceScale={fs * 0.09} diffuseConstant="1.18" lightingColor="var(--board-diffuse-light)" result="diffusa">
          <feDistantLight azimuth="225" elevation="68" />
        </feDiffuseLighting>
        <feComposite in="colore" in2="diffusa" operator="arithmetic" k1="1.08" k2="0" k3="0" k4="0" result="ombreggiata" />
        <feSpecularLighting in="rilievo" surfaceScale={fs * 0.09} specularConstant="1" specularExponent="26" lightingColor="var(--board-specular-light)" result="lucida">
          <feDistantLight azimuth="225" elevation="52" />
        </feSpecularLighting>
        <feComposite in="lucida" in2="forma" operator="in" result="lucidaDentro" />
        <feComposite in="ombreggiata" in2="lucidaDentro" operator="arithmetic" k1="0" k2="1" k3="0.6" k4="0" result="plastica" />
        <feComposite in="plastica" in2="forma" operator="in" result="pezzo" />
        <feOffset in="forma" dx={fs * 0.05} dy={fs * 0.07} result="spostata" />
        <feGaussianBlur in="spostata" stdDeviation={fs * 0.025} result="ombraMorbida" />
        <feFlood floodColor="var(--board-frame-shadow)" /><feComposite in2="ombraMorbida" operator="in" result="ombra" />
        <feMerge><feMergeNode in="ombra" /><feMergeNode in="pezzo" /></feMerge>
      </filter>
      <filter id="irregolare" x="-20%" y="-20%" width="140%" height="140%">
        <feTurbulence type="fractalNoise" baseFrequency="0.05" numOctaves="2" seed="5" result="rumore" />
        <feDisplacementMap in="SourceGraphic" in2="rumore" scale="11" xChannelSelector="R" yChannelSelector="G" />
      </filter>
      <filter id="sfoca"><feGaussianBlur stdDeviation="2.5" /></filter>
      <filter id="sfoca-poco" x="-50%" y="-50%" width="200%" height="200%"><feGaussianBlur stdDeviation="1.4" /></filter>
      {}
      {pinTones.map(tone => <filter key={tone} id={tintId(tone)} colorInterpolationFilters="linearRGB">
        <feColorMatrix type="matrix" values=".3 .59 .11 0 0  .3 .59 .11 0 0  .3 .59 .11 0 0  0 0 0 0 1" result="luminance" />
        <feFlood floodColor={`var(--board-pin-${tone})`} />
        <feComposite in2="luminance" operator="arithmetic" k1="1.9" />
        <feComposite in2="SourceAlpha" operator="in" />
      </filter>)}
      <pattern id="scanalature" width={fw} height={p} x={fx} y={fy} patternUnits="userSpaceOnUse">
        <rect y={p - 3.4} width={fw} height={1.2} fill="var(--board-groove-shadow)" />
        <rect y={p - 2.2} width={fw} height={1.7} fill="var(--board-groove)" />
        <rect y={p - 0.5} width={fw} height={0.8} fill="var(--board-groove-light)" />
      </pattern>
      <linearGradient id="carta-postit" x1="0" y1="0" x2=".3" y2="1">
        <stop offset="0" stopColor="var(--board-paper-light)" />
        <stop offset=".8" stopColor="var(--board-paper-middle)" />
        <stop offset="1" stopColor="var(--board-paper-edge)" />
      </linearGradient>
      <radialGradient id="ombra-bordo" cx=".5" cy=".5" r=".75">
        <stop offset=".7" stopColor="var(--board-pin-shadow)" stopOpacity="0" />
        <stop offset="1" stopColor="var(--board-pin-shadow)" />
      </radialGradient>
    </defs>
  );
}
