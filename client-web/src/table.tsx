import {browserSounds,ChoiceSounds,OutcomeSounds} from './sound.ts';
import React,{useEffect,useLayoutEffect,useRef,useState} from 'react';
import {browserTimers,type Session} from './session.ts';
import {ThinkingDelay,maestroThinking} from './thinking.ts';
import type {Model} from './model.ts';
import {artCss,artIndex} from './art.ts';
import {TableScene,subtype,type Hit,type Inspection} from './scene.ts';
import {playerName} from './presence.ts';
import {ROLES,roleOf,lastResortPlays,shortfall,damageOf,damageLabel,damageReport,leftV,gainsOf,chipsOf,groupChips,confirmTextBox,shortSummary} from './readability.ts';
import {entryOf,hasFullText,keywordsOf,loadAnnex,rarityOf} from './annex.ts';
import {frameOf} from './frames.ts';
import {InputMode,aimOrder,roundLabel,shouldFocusConfirm,shouldFocusHand} from './a11y.ts';
import {regular} from './model.ts';
import {Cost,DamagePills,EffectText,Gains,Mark,MeasuredFrame,PressButton,RarityMark,RichText,resourceNames,shortText,targetNames} from './ui.tsx';
import {outcome,forfeitLabel,forfeitOwn,secondsLeft,reconnecting,outcomeWait} from './lifecycle.ts';
import {careerMatch} from './career/match.ts';
import {resolve,roundNote,roundReport,briefLine,type ResolutionFacts} from './resolution.ts';

type Modal='inspect'|'menu'|'report'|'tools'|'leave'|'logout'|'discardWarning'|'searchChoice';

/** The bar table for one game: Pixi scene plus HTML shell. All gestures end in Model intents; Session sends. */
export function Table({session,model}:{session:Session;model:Model}){
 const host=useRef<HTMLDivElement>(null),warned=useRef(false),brief=useRef<{text:string;note:boolean}>({text:'',note:false}),scene=useRef<TableScene|null>(null),dialog=useRef<HTMLDialogElement>(null),returnFocus=useRef<HTMLElement|null>(null),openedAt=useRef(0),outcomeOpened=useRef('');
 const [,refresh]=useState(0),[hits,setHits]=useState<Hit[]>([]),[ready,setReady]=useState(false),[error,setError]=useState(''),[modal,setModal]=useState<Modal|null>(null),[inspection,setInspection]=useState<Inspection|null>(null),[clock,setClock]=useState<number|null>(null),[away,setAway]=useState<{id:string;seconds:number}[]>([]),[toast,setToast]=useState<{text:string;note:boolean}>({text:'',note:false}),[watching,setWatching]=useState(false);
 const [sounds]=useState(browserSounds),[volume,setVolume]=useState(sounds.volume),[muted,setMuted]=useState(sounds.muted);
 const [tool,setTool]=useState<{title:string;data:unknown}|null>(null),[hover,setHover]=useState<string|null>(null),[overInfo,setOverInfo]=useState<string|null>(null);
 const outcomeState=()=>({gameId:model.view.gameId,me:model.me,finished:model.view.over||model.eliminated,winner:model.view.winner,generation:model.generation});
 const [audioOutcome]=useState(()=>new OutcomeSounds(sounds,outcomeState()));
 const update=()=>refresh(x=>x+1);
 // SB-31 F3 (D196 (3)): the annex (full text, flavour, rarity, token text) arrives in a chunk loaded on demand; the inspection shows the short text until then.
 // The full text is one swap of the inspection (a second tap goes back) and starts closed for every card opened.
 const [fullText,setFullText]=useState(false);
 useEffect(()=>{let live=true;void loadAnnex().then(a=>{if(live&&a)update();});return()=>{live=false;};},[]);
 useEffect(()=>{setFullText(false);},[inspection,modal]);
 // C4-8a (2a, 2b): the table moves the focus by itself only when the last input was the keyboard.
 const input=useRef(new InputMode());
 useEffect(()=>{const k=(e:KeyboardEvent)=>input.current.key(e.key,e.ctrlKey||e.metaKey),p=()=>input.current.pointer();addEventListener('keydown',k,true);addEventListener('pointerdown',p,true);return()=>{removeEventListener('keydown',k,true);removeEventListener('pointerdown',p,true);};},[]);
 const me=model.me,view=model.view,ids=Object.keys(view.players),name=(id:string)=>playerName(id,ids);
 const close=()=>{setModal(null);setTimeout(()=>{if(returnFocus.current?.isConnected)returnFocus.current.focus();else document.querySelector<HTMLButtonElement>('.menu-button')?.focus();},0);};
 const open=(kind:Modal,inspect?:Inspection)=>{returnFocus.current=document.activeElement as HTMLElement;if(inspect)setInspection(inspect);setModal(kind);};
 useEffect(()=>{const table=new TableScene(model,()=>session.catalog,()=>session.characters,sounds);scene.current=table;let active=true;
  table.onLayout=()=>{if(active){const focused=document.activeElement?.getAttribute('data-hit');setHits([...table.hits]);if(focused&&!table.hits.some(h=>h.id===focused))requestAnimationFrame(()=>{if(!dialog.current?.open)document.querySelector<HTMLButtonElement>('[data-hit]')?.focus();});}};
  table.onState=()=>{if(active)update();};
  // Leaving the canvas for the (i) button must not hide it: clear the hover a moment later.
  let hoverTimer=0;table.onHover=id=>{clearTimeout(hoverTimer);if(id)setHover(id);else hoverTimer=window.setTimeout(()=>{if(active)setHover(null);},150);};table.onInspect=i=>open('inspect',i);table.onError=setError;
  table.init(host.current!).then(()=>{if(active){setReady(true);update();}}).catch(e=>setError(`Il tavolo non è disponibile: ${String(e)}`));
  // A short, non-blocking line per resolved round; the full report stays one tap away.
  // K5: the 6 s of the short summary run only while the tab is visible. D4: after a jump (or a round from an
  // earlier connection) a note replaces it and stays, like the static summary, until the first card choice or the
  // next round.
  let seen=model.round,toastTimer=0,left=0,since=0,note=false;
  const audioChoices=new ChoiceSounds(sounds,model);const unlock=()=>sounds.unlock(),gestures=['pointerdown','touchend','click','keydown'];for(const g of gestures)document.addEventListener(g,unlock,true);
  const hide=()=>{clearTimeout(toastTimer);toastTimer=0;left=0;since=0;note=false;brief.current={text:'',note:false};setToast(brief.current);};
  const arm=()=>{clearTimeout(toastTimer);toastTimer=0;since=0;if(left>0&&!document.hidden){since=Date.now();toastTimer=window.setTimeout(hide,left);}};
  const visibility=()=>{if(document.hidden){audioOutcome.cancel();sounds.stopAll();if(since)left=Math.max(0,left-(Date.now()-since));clearTimeout(toastTimer);toastTimer=0;since=0;}else arm();};
  document.addEventListener('visibilitychange',visibility);
  const unsubscribe=model.subscribe(why=>{update();
   audioChoices.change(why,model);
   audioOutcome.change(why,outcomeState(),!document.hidden&&session.connected);
   if(why==='disconnect'||why==='reset'){audioOutcome.cancel();sounds.stopAll();}
   if((why==='view'||why==='reset')&&model.round!==seen){seen=model.round;const v=model.view,line=roundNote(model.round);
    if(line){clearTimeout(toastTimer);toastTimer=0;left=0;note=true;brief.current={text:line,note:true};setToast(brief.current);}
    else if(why==='view'&&model.round&&v.resolvedMoves.length){note=false;brief.current={text:briefLine(model.round.facts,me,id=>playerName(id,Object.keys(v.players))),note:false};setToast(brief.current);left=6000;arm();}}
   else if(why==='choice'&&note&&model.selected)hide();});
  // C3-1: certain facts of each received view, exposed for the verification only; the scene does not use them yet.
  // Scene counters are read after every listener has run, so they belong to the same view.
  let held=model.view;const resolutions:{why:string;facts:ResolutionFacts;scene?:{sequences:number;cancels:string[];aggregateDeltas:number;flights:number;transfers:number}}[]=[];
  const record=model.subscribe(why=>{if(why!=='view'&&why!=='reset')return;const entry={why,facts:resolve(held,model.view,me,[...session.catalog,...model.hand.map(c=>c.card)])};held=model.view;resolutions.push(entry);if(resolutions.length>400)resolutions.shift();
   queueMicrotask(()=>{const s=table.stats;(entry as typeof resolutions[number]).scene={sequences:s.sequences,cancels:[...s.cancels],aggregateDeltas:s.aggregateDeltas,flights:s.flights,transfers:s.transfers};});});
  const esc=(e:KeyboardEvent)=>{if(e.key==='Escape'&&!dialog.current?.open)table.escape();};window.addEventListener('keydown',esc);
  (window as any).__bm={get state(){return {phase:model.phase,turn:model.view.turn,over:model.view.over,winner:model.view.winner,eliminated:model.eliminated,me,order:model.hand.map(c=>({key:c.key,name:c.card.name})),selected:model.selected,target:model.target,discard:model.discard,commands:model.commandCount,lastCommand:model.lastCommand,message:model.message,drag:table.drag,ghostOver:table.ghostOver,backs:table.backs,stats:table.stats,hits:table.hits.map(({node,...hit})=>({...hit,drawn:{x:node.x,y:node.y,scale:node.scale.x,angle:node.rotation,z:table.world.getChildIndex(node)}})),readout:table.readout,layout:table.layout,preview:table.preview,brief:table.brief,peek:table.peek,statusShown:table.statusShown,resources:model.view.players[me]?.character.resources??{},deckCount:model.view.players[me]?.deck??null,lastMoves:model.view.resolvedMoves.map(m=>m.playedCardName),cards:model.hand.map(c=>({key:c.key,name:c.card.name,cost:c.card.cost,role:c.card.role??null,gains:c.card.gains??null,damage:c.card.damage??null,damageAmount:c.card.damageAmount??null,priority:c.card.priority})),resolution:resolutions.at(-1)?.facts??null,sequence:{running:table.sequenceRunning,ending:table.endingSince!==null,ends:table.stats.sequenceEnds,summaries:table.stats.summaries},summary:table.readout.summary,confirmArrow:table.confirmArrow,arrows:table.arrows.map(({id,owner,kind,itemIndex,from,control,to,head,reached,crosses})=>({id,owner,kind,itemIndex,from,control,to,head,reached,crosses})),aimAlpha:table.aimLayer.alpha,reduced:table.reduced,guide:table.guide,confirmCard:table.confirmCard,shortSummary:{...brief.current},players:Object.keys(model.view.players),round:model.round?{key:model.round.facts.key,relation:model.round.facts.relation,crossed:model.round.crossed}:null};},faces:(small=false)=>table.faceInfos(session.catalog,small),measureStart:()=>table.startMeasure(),guideStill:(on:boolean)=>table.guideStill(on),measureEnd:()=>table.endMeasure(),get resolutions(){return resolutions;}};
  return()=>{active=false;clearTimeout(toastTimer);document.removeEventListener('visibilitychange',visibility);for(const g of gestures)document.removeEventListener(g,unlock,true);sounds.stopAll();clearTimeout(hoverTimer);unsubscribe();record();window.removeEventListener('keydown',esc);table.destroy();delete (window as any).__bm;};
 },[model]);
 // Indicative countdowns from the server epoch: they never decide a forfeit. vsCom has no move clock.
 useEffect(()=>{const timer=setInterval(()=>{const now=Date.now();setClock(secondsLeft(model.view.moveDeadlines?.[me],now));setAway(reconnecting(model.view,me,now));},250);return()=>clearInterval(timer);},[model]);
 useEffect(()=>{const s=scene.current;if(s){s.blocked=!!modal;if(modal)s.interrupt('dialog',true,false);}if(modal){if(!dialog.current?.open){dialog.current?.showModal();openedAt.current=performance.now();}dialog.current?.querySelector<HTMLButtonElement>('button')?.focus();}else dialog.current?.close();},[modal]);
 const table=scene.current,choice=model.selectedCard,briefBox=table?.brief??null;
 const targetLabel=model.target?`${model.target.owner===me?'te':name(model.target.owner)}${model.target.itemIndex!==undefined?` · ${view.players[model.target.owner].character.items[model.target.itemIndex].name}`:''}`:'';
 const finished=view.over||model.eliminated;
 // D11: after the own death (not a forfeit) the FFA goes on and can be watched until the outcome.
 // C4-12: the panel (and its sound) waits for the end of the sequence that shows the end of the game, banner included; skipped, interrupted,
 // absent or with a dialog open it opens at once, and never later than OUTCOME_WAIT_MS. Once open for a stage (out, over) it stays open.
 const stage=`${view.gameId}/${me}/${view.over?'over':'out'}`,wait=outcomeWait({finished,since:table?.endingSince??null,now:performance.now(),dialog:!!modal,opened:outcomeOpened.current===stage}),held=wait>0;
 const dead=!view.over&&!!view.players[me]?.character.dead&&!view.forfeits[me],panel=finished&&!held&&!(dead&&watching);
 useLayoutEffect(()=>{if(finished&&!held)outcomeOpened.current=stage;if(!held)audioOutcome.commit(panel);});
 useEffect(()=>{if(!held)return;const t=window.setTimeout(update,wait+20);return()=>clearTimeout(t);});
 // SB-30b V3 (D85 (4), D232 (2)): «sta pensando» only for a Maestro, after THINKING_DELAY, until the update; no level label otherwise (D203 (6)).
 const [thinkingDelay]=useState(()=>new ThinkingDelay(browserTimers,update)),thinkingNow=maestroThinking(view,me,model.phase);
 useEffect(()=>{thinkingDelay.update(thinkingNow);},[thinkingNow]);
 useEffect(()=>()=>thinkingDelay.dispose(),[]);
 const thinking=thinkingNow&&thinkingDelay.shown;
 // (i) on the hovered card (mouse), else on the selected or focused hand card (touch, keyboard).
 // Top-left corner: in the fan each card covers the right side of the previous one.
 const infoId=table?.drag||modal?null:overInfo??[hover,model.selected,table?.focused].find(x=>x&&!x.startsWith('status-'))??null,infoHit=hits.find(h=>h.id===infoId&&!h.hidden);
 // Status summary on hover, tap or focus: a short card above the chip, inside the viewport.
 const tip=modal||table?.drag?null:table?.statusShown??null;
 // C4-2: ✓ and × are the two halves of the chosen card, wherever the card lies, until the move is sent; its text stays at the foot of the table. They win over a nearby (i).
 // C4-10 O30: with a discard chosen, they lie on that card as it is drawn (raised, centred, turned like it), over a lighter box.
 const chosen=!!choice&&!!model.target&&!finished,place=chosen&&model.phase!=='pending'?table?.confirmCard??null:null,confirmAt=place?{left:place.x-place.w/2,top:place.y-place.h/2,width:place.w,height:place.h,transform:`rotate(${place.angle}rad)`}:null;
 const covers=(x:number,y:number)=>!!confirmAt&&x>confirmAt.left-20&&x<confirmAt.left+confirmAt.width+20&&y>confirmAt.top-20&&y<confirmAt.top+confirmAt.height+20;
 // O12: the round's small cards are too small to read cost and gain: a press on them opens «Ultimo turno».
 const roundBox=table?.layout?.played&&table.readout.played?.length&&!model.selected&&!table.sequenceRunning&&!panel&&!modal?table.layout.played.box:null;
 // C3-L: with a card chosen, an (i) that would lie on a character or object of the table gives way too, so a click there aims.
 const onTarget=(x:number,y:number)=>!!model.selected&&infoHit?.kind==='hand'&&hits.some(h=>h.kind!=='hand'&&Math.abs(x-h.x)<=h.w/2+16&&Math.abs(y-h.y)<=h.h/2+16);
 const info=infoHit&&(()=>{const r=Math.min(16,infoHit.w*.2),lx=-infoHit.w/2+r+2,ly=-infoHit.h/2+r+2,c=Math.cos(infoHit.angle),s=Math.sin(infoHit.angle);const cx=infoHit.x+lx*c-ly*s,cy=infoHit.y+lx*s+ly*c;return covers(cx,cy)||onTarget(cx,cy)?null:{id:infoHit.id,label:infoHit.label,cx,cy};})();
 // C3-4s: a button removed under the pointer gets no pointerleave. `overInfo` wins over everything above, so left behind (the object or card
 // gone with the view) it would hide every (i) until the id came back, then stick to that one. It means something only while its button is there.
 useEffect(()=>{if(overInfo&&info?.id!==overInfo)setOverInfo(null);},[overInfo,info?.id]);
 const end=outcome(view,me,name),summary=shortSummary(toast,panel);
 // D4: on the outcome panel too, the turns resolved without a difference are said, with the way to the last one.
 const jumpNote=roundNote(model.round);
 const inspectedArt=inspection?artIndex(inspection.card?.bindingName||view.players[inspection.owner!]?.character.bindingName||''):{atlas:0,cell:0};
 // SB-16i («Rincara»): the last resorts the character played, from the public counter; null without the counter (archived games, no row then); live games have it.
 const inspectPlays=inspection&&!inspection.card&&view.players[inspection.owner!]?lastResortPlays(view.players[inspection.owner!].character,[...session.catalog,...model.hand.map(c=>c.card)]):null;
 // SB-31 F3: what the annex says of the card (or of the character), the keywords the short text of the card uses, and the rarity (inspection only).
 const entry=inspection?entryOf(inspection.card?.bindingName??view.players[inspection.owner!]?.character.bindingName):null,rarity=rarityOf(entry?.rarity),keywords=inspection?.card?keywordsOf(shortText(inspection.card)):[];
 const inspectRole=inspection?.card?roleOf(inspection.card):null,inspectShort=inspection?.card?shortfall(inspection.card,view.players[me]?.character.resources??{}):[];
 const discardable=model.hand.filter(c=>!c.card.item&&!c.card.basicAction&&!c.card.characterBound&&!c.card.lastResort);
 // C4-5b, owner's B revision: one prompt on the cost row, never one badge per card.
 const needsDiscard=chosen&&model.choosingDiscard&&!error&&session.connected;
 const discardRow=needsDiscard&&table?.layout?table.layout.hand:null;
 // C4-8a (2a, 2b): from the keyboard, ✓ takes the focus when the move can be confirmed (Enter confirms, Esc cancels), and the first hand card does when a new choice opens and the focus was lost with the turn or the cancel.
 useEffect(()=>{if(shouldFocusConfirm({keyboard:input.current.keyboard,confirmShown:!!confirmAt,needsDiscard:!!needsDiscard}))document.querySelector<HTMLButtonElement>('[data-testid=confirm]')?.focus();},[!!confirmAt,!!needsDiscard,model.discard]);
 useEffect(()=>{const a=document.activeElement;if(shouldFocusHand({keyboard:input.current.keyboard,phase:model.phase,finished,dialogOpen:!!modal,focusLost:!a||a===document.body}))document.querySelector<HTMLButtonElement>('[data-hit^=card-]')?.focus();},[model.phase,model.view.turn,chosen]);
 // C4-8a (2c): while a card is played, Tab reaches first what it admits (aimOrder).
 const aimed=aimOrder(hits,{selected:model.selected,targeted:!!model.target,discarding:!!needsDiscard,allowed:h=>!!h.target&&model.allows(h.target),discardable:h=>{const c=model.hand.find(x=>x.key===h.id);return !!c&&h.id!==model.selected&&regular(c.card);}});
 const showTool=(title:string,data:unknown)=>{setTool({title,data});console.info(`[${title}]`,data);};
 return <main aria-label="Tavolo di Botte Micidiali">
  <div ref={host} className="table-host"/>
  <div className="semantic-layer" aria-label="Carte e bersagli">{aimed.order.map(hit=><PressButton key={hit.id} data-hit={hit.id} className="semantic" tabIndex={aimed.skipped.has(hit.id)?-1:undefined} aria-label={hit.label} aria-pressed={hit.kind==='hand'||hit.kind==='preview'?model.selected===hit.key:undefined} style={{left:hit.x-hit.w/2,top:hit.y-hit.h/2,width:hit.w,height:hit.h,transform:`rotate(${hit.angle}rad)`}} onClick={()=>table?.activate(hit.id)} onFocus={()=>table?.focus(hit.id)} onBlur={()=>table?.focus(null)} onKeyDown={e=>table?.key(hit.id,e.nativeEvent)}><span>{hit.label}</span></PressButton>)}</div>
  <div className="brand" aria-hidden="true">BOTTE<br/>MICIDIALI</div>
  <div className="top-actions">{!panel&&away.map(a=><span key={a.id} className="clock away" role="status" aria-label={`${name(a.id)} è fuori linea: rientro entro ${a.seconds} secondi`}>{name(a.id)} fuori linea · {a.seconds} s</span>)}{clock!==null&&!finished&&<span className="clock" aria-label="Tempo indicativo per la mossa">◷ {model.phase==='pending'?'—':`${clock} s`}</span>}<span className="turn" aria-label={`Turno ${view.turn+1}`}>T{view.turn+1}</span><PressButton className="menu-button round" aria-label="Apri menu" onClick={()=>open('menu')}>•••</PressButton></div>
  {!panel&&chosen&&table?.layout&&<p className={`hint confirming ${model.phase}`} role="status" aria-live="polite" style={{maxWidth:confirmTextBox(table.layout,innerHeight).w}}><span><b>{choice!.name}</b> → {targetLabel}</span><span hidden={!!needsDiscard}><em>{choice!.characterBound&&!discardable.length?'Nessuna regolare da scartare':model.message}</em></span></p>}
  {!panel&&!chosen&&!held&&<p className={`hint ${model.phase}${model.phase==='choose'&&!dead&&/^Scegli /.test(model.message)?' ask':''}${thinking?' thinking':''}`} role="status" aria-live="polite" data-testid={thinking?'thinking':undefined}>{dead?'Sei fuori: guardi fino all’esito':thinking?<>Mossa ricevuta · Il computer sta pensando<span className="thinking-dots" aria-hidden="true"><i>.</i><i>.</i><i>.</i></span></>:model.message}</p>}
  {discardRow&&<p className="discard-invitation" data-testid="discard-invitation" role="status" aria-live="polite" style={{left:discardRow.center,top:discardRow.y+discardRow.h*.41-1,maxWidth:Math.min(discardRow.w+6*discardRow.step,innerWidth-20)}}>{discardable.length?'Seleziona una carta regolare da scartare':'Nessuna carta regolare da scartare'}</p>}
  {/* C4-10 O29 (owner, 9 November 2026: «Niente, solo tolto»): the short summary of a round is no longer drawn; its text stays for the screen reader.
     C3-6, D4: the note after a jump (turns resolved without a difference) stays visible, in the place the layout keeps for it; «Ultimo turno» is one tap away. */}
  {summary.hidden&&<p className="sr-only" role="status" data-testid="brief">{summary.hidden}</p>}
  {summary.visible&&briefBox&&<PressButton className="toast" data-testid="toast" style={{left:briefBox.box.x-briefBox.box.w/2,top:briefBox.box.y-briefBox.box.h/2,width:briefBox.box.w,height:briefBox.box.h,fontSize:briefBox.font}} onClick={()=>open('report')}><span style={{WebkitLineClamp:briefBox.lines}}>{summary.visible}</span></PressButton>}
  {tip&&<div className={`status-tip ${tip.kind}`} role="tooltip" data-testid="status-tip" style={{left:Math.max(8,Math.min(tip.x-120,innerWidth-248)),top:tip.y>150?undefined:tip.y+30,bottom:tip.y>150?innerHeight-tip.y+6:undefined}}><strong>{tip.title}</strong><span><RichText text={tip.text}/></span></div>}
  {info&&<PressButton key={info.id} className="info" data-testid="info" aria-label={`Dettagli: ${info.label}`} style={{left:info.cx,top:info.cy}} onPointerEnter={()=>setOverInfo(info.id)} onPointerLeave={()=>setOverInfo(null)} onClick={()=>{setOverInfo(null);table?.inspect(info.id);}}>i</PressButton>}
  {roundBox&&<PressButton className="round-link" data-testid="round-link" aria-label={roundLabel(table!.readout.played??[],!!table!.layout?.played?.pile,name)} style={{left:roundBox.x-roundBox.w/2,top:roundBox.y-roundBox.h/2,width:roundBox.w,height:roundBox.h}} onClick={()=>open('report')}/>}
  {confirmAt&&<div className={`confirmation${place?.onDiscard?' on-discard':''}`} data-testid="confirmation" style={confirmAt}>
   <div><PressButton data-testid="confirm" disabled={!model.ready||!!error||!session.connected} aria-label="Conferma calata" onClick={()=>{warned.current=false;if(model.discardWarning)open('discardWarning');else if(model.searchOptions.length===2)open('searchChoice');else session.submit();}}><Mark kind="check"/><span className="action-label">Conferma</span></PressButton><PressButton aria-label="Annulla calata" disabled={model.phase!=='choose'} onClick={()=>model.cancel()}><Mark kind="cross"/><span className="action-label">Annulla</span></PressButton></div></div>}
  {panel&&<section className="outcome" aria-label="Esito"><h2>{end.title}</h2><p>{end.reason}</p>{end.lines.map(line=><p key={line} className="why">{line}</p>)}{jumpNote&&<p className="why" data-testid="round-note">{jumpNote}</p>}
   {/* CA-0f F6 (DC35 (2)): a career match ends with one «Continua», back to the scene; «Resta a guardare» and «Ultimo turno» stay. With the switch off the condition is false at build time and only the common panel is emitted. */}
   {__BM_CAREERS__&&careerMatch(session)
    ?<div>{dead&&<PressButton data-testid="watch" onClick={()=>setWatching(true)}>Resta a guardare</PressButton>}<PressButton data-testid="continue" onClick={()=>session.leave('hub')}>Continua</PressButton><PressButton onClick={()=>open('report')}>Ultimo turno</PressButton></div>
    :<div>{dead&&<PressButton data-testid="watch" onClick={()=>setWatching(true)}>Resta a guardare</PressButton>}<PressButton data-testid="again" onClick={()=>session.leave('again')}>Nuova partita</PressButton><PressButton onClick={()=>session.leave('hub')}>Torna all’hub</PressButton><PressButton onClick={()=>open('report')}>Ultimo turno</PressButton></div>}</section>}
  {!ready&&!error&&<div className="loading">Preparo il tavolo…</div>}
  {error&&<div className="error" role="alert">{error}</div>}
  <div className="portrait"><strong>Il tavolo va in orizzontale.</strong><p>Ruota lo schermo per distinguere le carte e raggiungere i bersagli.</p><p>La selezione è interrotta; il tempo continua.</p></div>
  {/* A touch that opens a dialog from the table is followed by its compatibility click, which lands on the backdrop: ignore it. */}
  <dialog ref={dialog} onCancel={e=>{e.preventDefault();close();}} onClick={e=>{if(e.target===dialog.current&&performance.now()-openedAt.current>500)close();}}>
   <PressButton className="close round" onClick={close} aria-label="Chiudi"><Mark kind="cross"/></PressButton>
   {modal==='discardWarning'&&<section className="menu"><h2>Scartare l’ultima copia?</h2><p role="alert" data-testid="discard-warning">{model.discardWarning??'La scelta è cambiata. Torna al tavolo.'}</p><PressButton disabled={!model.ready||!model.discardWarning} onClick={()=>{if(model.searchOptions.length===2){warned.current=true;setModal('searchChoice');}else{session.submit(true);close();}}}>Sì, scarta e gioca</PressButton><PressButton onClick={close}>Torna al tavolo</PressButton></section>}
   {/* SB-16i (D97, D102): «Annuncia X o Y» with both names in the deck: the player chooses which one the search looks for. */}
   {modal==='searchChoice'&&(()=>{const options=model.searchOptions,known=[...session.catalog,...model.hand.map(c=>c.card)];
    return <section className="menu"><h2>Quale carta cerchi?</h2>{options.length===2&&model.ready?<><p data-testid="search-choice">«{model.selectedCard!.name}» annuncia due carte e nel tuo mazzo ci sono tutte e due. Scegli quella da cercare al posto della pesca: la vedranno tutti, poi il mazzo si mischia.</p>
     {options.map(b=>{const card=known.find(x=>x.bindingName===b);return <PressButton key={b} data-testid="search-option" onClick={()=>{session.submit(warned.current,b);close();}}>{card?.name??b}{card&&Object.keys(card.cost).length>0&&<> · <Cost card={card}/></>}</PressButton>;})}</>
     :<p role="alert">La scelta è cambiata. Torna al tavolo.</p>}<PressButton onClick={close}>Torna al tavolo</PressButton></section>;})()}
   {modal==='inspect'&&inspection&&<section className="inspection"><div className="large-card" data-frame={inspection.card?frameOf(inspection.card):'character'}><MeasuredFrame kind={inspection.card?frameOf(inspection.card):'character'}/><h2>{inspection.title}</h2><div className="art" style={artCss(inspectedArt)}/>{inspection.card&&<p>{subtype(inspection.card)}<br/>{inspection.card.item?'Si usa tramite un’azione':<><Cost card={inspection.card}/> · Priorità {inspection.card.priority}</>}</p>}</div><div className="receipt"><h2>{inspection.title}</h2>
    {inspection.card?<><p>{subtype(inspection.card).toLocaleLowerCase('it')}{inspection.owner?` · di ${inspection.owner===me?'te':name(inspection.owner)}`:''}{rarity&&<> · <RarityMark rarity={rarity}/></>}</p>{inspection.note&&<p className="revealed-note" data-testid="inspect-revealed">{inspection.note}</p>}{!inspection.card.item&&!inspection.owner&&inspectShort.length>0&&<p className="short">Con le risorse attuali non basta: mancano {inspectShort.map(k=>resourceNames[k].toLowerCase()).join(', ')}. Puoi comunque provarla: decide il server.</p>}{inspection.card.item&&inspectRole&&<p>Ruolo: {ROLES[inspectRole].label.toLowerCase()}{inspection.card.gains&&inspection.card.gains!=='—'&&<> · ti dà <Gains card={inspection.card}/></>}</p>}{inspection.card.item?<p>Si trova sul tavolo. Per consumarlo serve un’azione appropriata: conta la priorità di quell’azione.</p>:<dl><dt>Costo</dt><dd>{Object.entries(inspection.card.cost).map(([k,v])=>`${v} ${resourceNames[k]}`).join(' + ')||'Nessun costo in risorse'}</dd><dt>Priorità</dt><dd>{inspection.card.priority}</dd>{damageOf(inspection.card).length>0&&<><dt>Danno nominale</dt><dd data-testid="inspect-damage"><DamagePills card={inspection.card} resources={inspection.owner?null:view.players[me]?.character.resources}/> {damageLabel(inspection.card,inspection.owner?null:leftV(inspection.card,view.players[me]?.character.resources))}. Quello inflitto può differire: stati e difese.</dd></>}{inspectRole&&<><dt>Ruolo</dt><dd>{ROLES[inspectRole].label.toLowerCase()}: {ROLES[inspectRole].hint}</dd></>}{inspection.card.gains&&inspection.card.gains!=='—'&&<><dt>Ti dà</dt><dd><Gains card={inspection.card}/></dd></>}<dt>Bersaglio</dt><dd>{inspection.card.canTarget.map(t=>targetNames[t]).join(' / ')}</dd></dl>}{hasFullText(entry)&&fullText?<div className="full-text full" data-testid="full-text">{entry!.fullText.map((t,i)=><p key={i}><RichText text={t}/></p>)}</div>
     :<><p className="full-text"><EffectText card={inspection.card}/></p>{entry?.flavour&&<p className="flavour" data-testid="flavour">{entry.flavour}</p>}</>}
     {hasFullText(entry)&&<PressButton className="full-text-toggle" data-testid="full-text-toggle" aria-pressed={fullText} onClick={()=>setFullText(x=>!x)}>{fullText?'Testo breve':'Testo completo'}</PressButton>}
     {keywords.length>0&&<ul className="keywords" data-testid="keywords">{keywords.map(k=><li key={k.id} data-keyword={k.id}><b>{k.label}</b>: <RichText text={k.sentence}/> <span className="reference">({k.reference})</span></li>)}</ul>}{inspection.card.characterBound&&<p>Resta in mano. Richiede lo scarto di un’altra azione regolare.</p>}{inspection.card.basicAction&&<p>Resta in mano e richiede un oggetto vicino.</p>}</>
    :<><p>{inspection.owner===me?'Tu':name(inspection.owner!)}{name(inspection.owner!)!==inspection.owner?<> · <span data-testid="player-id">ID {inspection.owner}</span></>:''}{view.forfeits[inspection.owner!]?` · ${inspection.owner===me?'forfait':forfeitLabel(view.forfeits[inspection.owner!])}`:view.players[inspection.owner!].character.dead?' · eliminato':''}{rarity&&<> · <RarityMark rarity={rarity}/></>}</p><dl>{Object.entries(view.players[inspection.owner!].character.resources).map(([k,v])=><React.Fragment key={k}><dt>{resourceNames[k]}</dt><dd>{v}</dd></React.Fragment>)}<dt>Oggetti</dt><dd>{view.players[inspection.owner!].character.items.length} / {view.players[inspection.owner!].character.itemsSize}</dd><dt>Mazzo</dt><dd>{view.players[inspection.owner!].deck} carte</dd>{inspectPlays!==null&&<><dt>Last resort</dt><dd data-testid="inspect-plays">{inspectPlays}</dd></>}</dl><h3>Stati, immunità e timer</h3>{/* D8: what each chip of the table says, in the same words: the chips stay under 44 px because this card is reached with a tap on the character. */}{/* SB-31 F3 (D171 (3), D196 (5)): statuses of the same name under one name, descriptions in a row; the table keeps one chip per status. */}{groupChips(chipsOf(inspection.owner!,view.players[inspection.owner!].character)).map(g=><div key={g.title} className="status-group" data-testid="inspect-chip" data-count={g.chips.length}><b>{g.title}</b>{g.chips.length>1&&<span className="count"> ×{g.chips.length}</span>}. <span className="status-texts">{g.chips.map(c=><span key={c.id} className="status-text"><RichText text={c.text}/></span>)}</span></div>)}{!chipsOf(inspection.owner!,view.players[inspection.owner!].character).length&&<p>Nessuno.</p>}</>}
    <PressButton onClick={close}>Torna al tavolo</PressButton></div></section>}
   {modal==='menu'&&<section className="menu"><h2>Al tavolo</h2><div><label>Volume suoni: {Math.round(volume*100)}% <input className="volume-slider" type="range" min="0" max="100" value={Math.round(volume*100)} onChange={e=>{const v=Number(e.currentTarget.value)/100;sounds.setVolume(v);setVolume(v);}}/></label><PressButton aria-pressed={muted} onClick={()=>{sounds.setMuted(!muted);setMuted(!muted);}}>{muted?'Muto attivo':'Muto disattivato'}</PressButton></div><p>Scegli una carta e un bersaglio: la carta si posa lì vicino. Tocca <Mark kind="check" className="inline"/> sulla sua metà alta per confermare, <Mark kind="cross" className="inline"/> sulla metà bassa per annullare. Puoi anche trascinare la carta sul bersaglio. Le mosse sono simultanee: il turno si risolve quando tutti hanno scelto.</p><p>Per leggere una carta tocca la (i) sul suo angolo: compare passando il mouse o sulla carta scelta. Da tastiera premi I. La carta posata lascia vuoto il suo posto nella mano: con annullamento vi torna. Per ispezionarla usa I/Invio sulla carta in anteprima oppure il menu, Dettagli carta giocata. Il timbro sotto il titolo dice il ruolo della carta, i bollini col simbolo della risorsa e il numero (+15) quanto ti dà, le monete in basso a sinistra quanto costa (il numero e il simbolo della risorsa), il bollino in basso a destra il tipo di danno (simbolo) e l’importo nominale: quello inflitto può differire per stati e difese. La priorità è nella (i). Una carta più spenta, con «!» sul costo, oggi non te la puoi permettere (puoi provarla comunque, decide il server). Le tue risorse sono nel riquadro accanto al tuo personaggio: la barra piena è il valore iniziale. Per riordinare la mano trascina le carte; da tastiera le frecce passano da una carta all’altra e Maiusc con le frecce sposta la carta con il focus.</p><p>Le carte piccole del round al centro aprono «Ultimo turno», dove trovi costi e guadagni.</p>
    {choice&&model.target&&<PressButton onClick={()=>{setInspection({title:choice.name,card:choice});setModal('inspect');}}>Dettagli carta giocata</PressButton>}
    <PressButton onClick={()=>setModal('report')}>Ultimo turno</PressButton><PressButton onClick={()=>{table?.skip();close();}}>Salta effetti</PressButton><PressButton onClick={()=>{setTool(null);setModal('tools');}}>Strumenti</PressButton>{!finished&&<PressButton onClick={()=>setModal('leave')}>Abbandona la partita</PressButton>}{dead&&watching&&<PressButton onClick={()=>{close();session.leave('hub');}}>Torna all’hub</PressButton>}<PressButton onClick={()=>setModal('logout')}>Esci dall’account</PressButton></section>}
   {modal==='leave'&&<section className="menu"><h2>Abbandonare?</h2><p>Abbandonare è un forfait: la partita è persa e torni all’hub.</p><PressButton onClick={()=>{close();session.leave('hub');}}>Sì, abbandona</PressButton><PressButton onClick={close}>No, resto al tavolo</PressButton></section>}
   {modal==='logout'&&<section className="menu"><h2>Uscire dall’account?</h2><p>{finished?'La partita è conclusa: esci e torni all’accesso.':'Uscire durante la partita è un forfait: la partita è persa e torni all’accesso.'}</p><PressButton onClick={()=>{close();void session.logout();}}>Sì, esci</PressButton><PressButton onClick={close}>No, resto al tavolo</PressButton></section>}
   {modal==='report'&&(()=>{
    // C3-6 (D7): the facts the model gives, in Italian, first; the server's text, unchanged, in a secondary section.
    const catalog=[...session.catalog,...model.hand.map(c=>c.card)],crossed=model.round?.crossed??false,facts=model.round?.facts??resolve(null,view,me,catalog);
    const r=roundReport(facts,crossed,{me,name,forfeit:(id,code)=>id===me?forfeitOwn(code):`${name(id)} ${forfeitLabel(code)}`,costOf:card=>{const c=catalog.find(x=>x.name===card);return c?{...c.cost}:null;},gainsOf:card=>{const c=catalog.find(x=>x.name===card);return c?gainsOf(c):[];},damageOf:card=>{const c=catalog.find(x=>x.name===card);return c?damageReport(c):null;},nameOf:binding=>catalog.find(x=>x.bindingName===binding)?.name??null});
    const server=Object.entries(view.timeBasedEffects).filter(([,l])=>l.length);
    return <section className="report"><h2>Ultimo turno</h2>
     {r.note&&<p className="note" data-testid="report-note">{r.note}</p>}
     <h3>Cosa è successo nel turno {r.turn}</h3>
     {r.moves.length?<ol className="facts" data-testid="report-facts">{r.moves.map((m,i)=><li key={i}><strong>{m.title}</strong>{m.lines.map((l,j)=><span key={j}>{l}</span>)}{/* SB-16f0 (D56): the card a search showed to everyone opens in the same card inspection as any other card. */}{m.revealed&&<PressButton className="reveal" data-testid="report-revealed" onClick={()=>{setInspection({title:m.revealed!.card.name,card:m.revealed!.card,owner:m.revealed!.owner});setModal('inspect');}}>Vedi la carta trovata: «{m.revealed.card.name}»</PressButton>}</li>)}</ol>:<p>Nessuna risoluzione disponibile.</p>}
     {r.costNote&&<p className="small">{r.costNote}</p>}
     {r.changes&&<><h3>Variazioni complessive</h3><p className="small">Costi, effetti e fine turno insieme: non sono attribuite a una singola mossa.</p><ul className="facts" data-testid="report-changes">{r.changes.map((l,i)=><li key={i}>{l}</li>)}</ul></>}
     {r.eliminations.length>0&&<><h3>Eliminazioni</h3><ul className="facts" data-testid="report-eliminations">{r.eliminations.map((l,i)=><li key={i}>{l}</li>)}</ul></>}
     {r.endOfTurn&&<><h3>Fine turno</h3><p data-testid="report-end">{r.endOfTurn}</p></>}
     {r.outcome&&<p data-testid="report-outcome"><b>{r.outcome}</b></p>}
     <details className="server-text" data-testid="server-text"><summary>Testo del server (in inglese, invariato)</summary>
      {view.resolvedMoves.length?view.resolvedMoves.map((m,i)=><div key={i} className="report-move"><h4>{i+1}. {m.playerId===me?'Tu':name(m.playerId)} → {m.targetId==='SELF'?'se stesso':m.targetId===me?'te':name(m.targetId)}: {m.playedCardName}{m.void?' · annullata':''}</h4>{Object.values(m.moveReport).flat().map((line,j)=><p key={j}>{line}</p>)}</div>):<p>Nessuna risoluzione disponibile.</p>}
      {server.length>0&&<><p className="label"><b>Testo di fine turno</b></p>{server.map(([id,lines])=><p key={id}><b>{id===me?'Tu':name(id)}:</b> {lines.join(' ')}</p>)}</>}</details></section>;})()}
   {modal==='tools'&&<section className="tools"><h2>Strumenti</h2><p>Dati già visibili a te, per diagnosi: nessuna mano altrui né ordine dei mazzi.</p><div className="tool-grid">
    <PressButton disabled={!choice} onClick={()=>showTool('Log Card',choice)}>Log Card</PressButton><PressButton onClick={()=>showTool('Log State',view.players[me].character)}>Log State</PressButton><PressButton onClick={()=>showTool('Log Item',Object.fromEntries(Object.entries(view.players).map(([id,p])=>[id,p.character.items])))}>Log Item</PressButton>
    <PressButton onClick={()=>showTool('Log JSON',{gameId:view.gameId,turn:view.turn,resolvedMoves:view.resolvedMoves,timeBasedEffects:view.timeBasedEffects,pendingMove:view.pendingMove,lastCommand:model.lastCommand})}>Log JSON</PressButton><PressButton onClick={()=>showTool('Trasporto',session.trace.slice(-40))}>Messaggi ricevuti</PressButton><PressButton onClick={()=>showTool('Giocatori',Object.fromEntries(ids.map(id=>[id,id===me?'Tu':name(id)])))}>Giocatori</PressButton><PressButton onClick={()=>{close();session.dropConnection();}}>Simula disconnessione</PressButton></div>
    {tool&&<><h3>{tool.title}</h3><pre>{JSON.stringify(tool.data,null,2)??'—'}</pre></>}</section>}
  </dialog>
 </main>;
}
