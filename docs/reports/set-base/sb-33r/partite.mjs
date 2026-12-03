// SB-33: real games in every mode, through the real client (production preview on 4320) against the real server (jar of the
// SB-33 build, temporary database, seeded dev accounts), each one to its outcome, with captures for the owner.
// Adapted from client-web/tools: verify-modes.mjs (two humans, playOut, answerConfirm), verify-ffa.mjs (computers, watching after
// the own elimination), verify-decks.mjs (editor, saved deck, open game), sb30a-hub.mjs (server on a temporary database, level radios).
// The "player" is a script: it tries the cards of the hand in random order and the first target the client admits; the server decides
// what is legal. It is not a human, and does not judge the fun; it records what a player would meet (texts, waits, errors, outcome).
// Run from the repository root: node docs/reports/set-base/sb-33/partite/partite.mjs  (BM_VIEWPORT=1366x768|844x390, BM_OUT, BM_ONLY=a,b)
import {createRequire} from 'node:module';
import {spawn,execFileSync} from 'node:child_process';
import {mkdir,mkdtemp,readFile,writeFile} from 'node:fs/promises';
import {createWriteStream} from 'node:fs';
import {tmpdir} from 'node:os';
import {join,resolve} from 'node:path';
import assert from 'node:assert/strict';
import {createHash} from 'node:crypto';
import {panelCaptures} from './panel-captures.mjs';

const repo=resolve(import.meta.dirname,'../../../..');
const require=createRequire(join(repo,'client-web/package.json'));
const {chromium}=require('@playwright/test');
const url=process.env.BM_CLIENT??'http://127.0.0.1:4320';
const size=process.env.BM_VIEWPORT??'1366x768',[vw,vh]=size.split('x').map(Number);
const out=process.env.BM_OUT??join(tmpdir(),'bm-sb33-partite',size);
const only=process.env.BM_ONLY?process.env.BM_ONLY.split(','):null;
await mkdir(join(out,'screens'),{recursive:true});
const toolchain=JSON.parse(await readFile(join(repo,'scripts/toolchain.json'),'utf8'));
const java=process.env.BM_JAVA??join(repo,'.tools',toolchain.tools.find(t=>t.name==='java').directory,'bin/java.exe');
const data=await mkdtemp(join(tmpdir(),'bm-sb33-games-')),api='http://127.0.0.1:8080/api/rest/v1';
if(await fetch(`${api}/sign-in/validate`,{method:'POST'}).then(()=>true,()=>false))throw new Error('port 8080 is in use');
const log=createWriteStream(join(data,'server.log'));
const server=spawn(java,['-jar','target/bm-server-0.0.1-SNAPSHOT.jar','--spring.profiles.active=local','--app.dev.seed-accounts=true'],{cwd:join(repo,'server'),env:{...process.env,BM_DATABASE_PATH:join(data,'bm.sqlite')},stdio:['ignore','pipe','pipe'],windowsHide:true});
server.stdout.pipe(log);server.stderr.pipe(log);
const evidence={date:new Date().toISOString(),size,database:data,kind:'scripted player in Edge (Playwright) through the production client against the real server; not a physical device, not a human',games:[],errors:[],console:[]};
evidence.sourceHashes=Object.fromEntries(await Promise.all(['session.ts','refusals.ts','resolution.ts','style.css'].map(async name=>[name,createHash('sha256').update(await readFile(join(repo,'client-web/src',name))).digest('hex')])));
evidence.jarSha256=createHash('sha256').update(await readFile(join(repo,'server/target/bm-server-0.0.1-SNAPSHOT.jar'))).digest('hex');
const stompFrames=payload=>{let s=String(payload);if(s.startsWith('a['))s=s.slice(1);else if(!s.startsWith('['))return[];try{return JSON.parse(s).map(raw=>{const [head,...rest]=raw.split('\n\n');const lines=head.split('\n');return{at:Date.now(),command:lines[0],headers:Object.fromEntries(lines.slice(1).map(l=>[l.slice(0,l.indexOf(':')),l.slice(l.indexOf(':')+1)])),body:rest.join('\n\n').replace(/\u0000$/,'')};});}catch{return[];}};
const accounts={A:{user:'devAlice',password:'local-alice'},B:{user:'devBob',password:'local-bob'}};
let browser;

async function login(name){
 const {user,password}=accounts[name];
 const context=await browser.newContext({viewport:{width:vw,height:vh}}),page=await context.newPage();
 const p={name,user,page,sent:[],received:[]};
 page.on('pageerror',e=>evidence.errors.push(`${name}: ${e}`));
 page.on('console',m=>{if(m.type()==='error'||m.type()==='warning')evidence.console.push(`${name} ${m.type()}: ${m.text()}`.slice(0,300));});
 page.on('websocket',ws=>{ws.on('framesent',f=>p.sent.push(...stompFrames(f.payload)));ws.on('framereceived',f=>p.received.push(...stompFrames(f.payload)));});
 p.state=()=>page.evaluate(()=>{if(!window.__bm)return null;const {stats,...s}=window.__bm.state;return s;});
 p.wait=async(pred,ms=20000,what='condition')=>{const end=Date.now()+ms;while(Date.now()<end){const s=await p.state();if(await pred(s))return s;await page.waitForTimeout(100);}throw new Error(`${name}: timeout ${what}`);};
 p.moves=()=>p.sent.filter(f=>f.command==='SEND'&&/\/app\/game\/[^/]+\/move$/.test(f.headers.destination)).length;
 p.views=()=>p.received.filter(f=>f.command==='MESSAGE'&&/\/user\/queue\/game\/[^/]+\/view$/.test(f.headers.destination)).map(f=>JSON.parse(f.body));
 p.joins=()=>p.sent.filter(f=>f.command==='SEND'&&/\/join/.test(f.headers.destination));
 p.text=async sel=>(await page.locator(sel).first().innerText().catch(()=>'')).replace(/\s+/g,' ').trim();
 await page.goto(`${url}#/accedi`);
 await page.getByLabel('Nome').fill(user);await page.getByLabel('Password').fill(password);
 await page.getByRole('button',{name:'Siediti al tavolo'}).click();
 await page.getByTestId('quick').waitFor({timeout:15000});
 return p;
}
const shot=async(p,game,n)=>{const f=`${game}-${n}-${p.name}-${size}.jpg`;await p.page.screenshot({path:join(out,'screens',f),type:'jpeg',quality:60});return f;};
const center=h=>h.kind==='hand'?{x:h.x-h.w*.22,y:h.y}:h.kind==='person'?{x:h.x,y:h.y+h.h*.15}:{x:h.x-h.w*.2,y:h.y};
const shuffle=a=>[...a].sort(()=>Math.random()-.5);
const dialogOpen=p=>p.page.evaluate(()=>!!document.querySelector('dialog[open]'));
async function answerConfirm(p,before){
 const end=Date.now()+5000;
 while(Date.now()<end&&p.moves()===before){
  const discard=p.page.getByRole('button',{name:'Sì, scarta e gioca'}),option=p.page.getByTestId('search-option');
  if(await discard.count())await discard.first().click({timeout:3000});
  else if(await option.count())await option.first().click({timeout:3000});
  else{await p.page.waitForTimeout(100);continue;}
  await p.page.waitForTimeout(100);
 }
}
// One move through the UI: a card of the hand, a target the client admits, the discard if asked, «Conferma», the dialogs.
async function playOne(p){
 const {page}=p,esc=async()=>{await page.keyboard.press('Escape');await page.waitForTimeout(60);};
 const tap=async h=>{const c=center(h);await page.mouse.click(c.x,c.y);await page.waitForTimeout(60);if(await dialogOpen(p)){await esc();}};
 let s=await p.state();const turn=s.turn;
 // Until one refusal is captured, try an unaffordable card first, through the same selectable UI (O11).
 // Afterwards keep the random play of the original script; the server still accepts or rejects every SEND.
 const missing=c=>Object.entries(s.cards.find(x=>x.key===c.key)?.cost??{}).some(([k,v])=>(s.resources[k]??0)<v);
 const candidates=shuffle(s.order);if(!p.refusalShot)candidates.sort((a,b)=>Number(missing(b))-Number(missing(a)));
 for(const card of candidates){
  s=await p.state();if(s.turn!==turn||s.over||s.eliminated)return null;
  const own=s.hits.find(h=>h.id===card.key);if(!own)continue;await tap(own);
  s=await p.state();if(s.selected!==card.key)continue;
  const persons=s.hits.filter(h=>h.kind==='person'),items=s.hits.filter(h=>h.kind==='item');
  let aimed=false;
  for(const t of [...persons.filter(x=>!x.id.endsWith(s.me)),...persons,...items]){
   const h=(await p.state()).hits.find(x=>x.id===t.id);if(!h)continue;
   if((await p.state()).selected!==card.key){const o=(await p.state()).hits.find(x=>x.id===card.key);if(o)await tap(o);}
   await tap(h);if((await p.state()).target){aimed=true;break;}}
  if(!aimed){await esc();continue;}
  s=await p.state();
  if(s.message.includes('scartare')){let ok=false;for(const r of s.hits.filter(h=>h.kind==='hand'&&h.id!==card.key)){await tap(r);if((await p.state()).discard){ok=true;break;}}if(!ok){await esc();continue;}}
  if(!(await page.getByTestId('confirm').isEnabled())){await esc();continue;}
  const before=p.moves();const t0=Date.now();await page.getByTestId('confirm').click();
  await answerConfirm(p,before);
  const r=await p.wait(x=>!x||x.over||x.eliminated||x.turn!==turn||x.phase==='pending'||(x.phase==='choose'&&x.message.startsWith('Rifiutata')),15000,'server answer');
  if(r&&r.phase==='choose'&&r.message.startsWith('Rifiutata')&&r.turn===turn){(p.refused??=[]).push(r.message);if(!p.refusalShot){p.refusalShot=await shot(p,'refusal','italian');}await esc();continue;}
  assert.equal(p.moves()-before,1,`${p.name}: one SEND per confirmation`);
  return {card:card.name,sentAt:t0};
 }
 throw new Error(`${p.name}: no playable card at turn ${turn}`);
}
// Plays to the outcome; after the own elimination it watches (FFA). Records waits, messages and the «sta pensando» line.
async function playToEnd(p,game,{shotTurns=[1,4]}={}){
 const g={moves:[],waitsMs:[],messages:new Set(),thinkingSeen:false,shots:[]};
 const watchThinking=()=>p.page.evaluate(()=>!!document.querySelector('[data-testid=thinking]'));
 for(let guard=0;guard<200;guard++){
  const s=await p.wait(x=>x&&(x.over||x.eliminated||(x.phase==='choose'&&x.hits.some(h=>h.kind==='hand'))),180000,'next turn');
  if(p.views().at(-1)?.forfeits?.[p.user]==='move timeout')throw new Error('own move timeout: scripted player too slow');
  if(s.over)break;
  if(s.eliminated){
   g.eliminatedAt=s.turn;await p.page.locator('.outcome').waitFor({timeout:24000});g.eliminatedPanel=await p.text('.outcome');g.shots.push(await shot(p,game,'eliminated'));
   if(p.name==='A')g.eliminatedPairs=await panelCaptures(p,`${game}-eliminated`,{repo,out,originalSize:size});
   if(await p.page.getByTestId('watch').count()){await p.page.getByTestId('watch').click();await p.wait(x=>x.over,400000,'outcome while watching');}
   break;}
  g.messages.add(s.message);
  if(shotTurns.includes(s.turn))g.shots.push(await shot(p,game,`turn${s.turn}`));
  const m=await playOne(p);if(!m)continue;g.moves.push(m.card);
  let thinking=false;
  const r=await p.wait(async x=>{if(!thinking&&await watchThinking())thinking=true;return !x||x.over||x.eliminated||x.turn!==s.turn;},180000,'turn resolved');
  g.waitsMs.push(Date.now()-m.sentAt);if(thinking)g.thinkingSeen=true;
 }
 const end=await p.state();
 g.over=!!end?.over;g.winner=end?.winner??null;g.turn=end?.turn;
 await p.page.waitForTimeout(1500);
 await p.page.locator('.outcome').waitFor({timeout:24000});g.outcomeText=await p.text('.outcome');g.shots.push(await shot(p,game,'outcome'));
 if(p.name==='A')g.panelPairs=await panelCaptures(p,game,{repo,out,originalSize:size});
 if(game.startsWith('qffa')&&p.name==='A'){await p.page.getByRole('button',{name:'Ultimo turno',exact:true}).click();g.report=await p.text('dialog[open]');g.shots.push(await shot(p,game,'report'));await p.page.getByRole('button',{name:'Chiudi',exact:true}).click();}
 g.messages=[...g.messages].slice(0,40);
 const history=p.views(),last=history.at(-1),views=history.filter(v=>v.gameId===last?.gameId);
 if(last){g.outcomeReason=last.outcomeReason??null;g.characters=Object.fromEntries(Object.entries(last.players).map(([id,pl])=>[id,{character:pl.character?.name,dead:pl.character?.dead,level:pl.level??null}]));g.playerEliminated=!!last.players[p.user]?.character.dead;const first=views.find(v=>v.players[p.user]?.character.dead);g.firstDeadView=first?{turn:first.turn,over:first.over}:null;}
 g.refused=p.refused??[];p.refused=[];
 g.medianWaitMs=g.waitsMs.length?[...g.waitsMs].sort((a,b)=>a-b)[Math.floor(g.waitsMs.length/2)]:null;g.maxWaitMs=g.waitsMs.length?Math.max(...g.waitsMs):null;
 return g;
}
const toHub=async p=>{const b=p.page.getByRole('button',{name:'Torna all’hub'});if(await b.count())await b.click();await p.page.getByTestId('quick').waitFor({timeout:15000});};
const run=async(id,fn)=>{if(only&&!only.includes(id))return;const t0=Date.now();const rec={id};evidence.games.push(rec);
 try{Object.assign(rec,await fn());rec.ok=true;}catch(e){rec.ok=false;rec.failure=String(e.stack??e).slice(0,1500);console.error(id,e);}
 rec.seconds=Math.round((Date.now()-t0)/1000);console.log(new Date().toISOString().slice(11,19),id,rec.ok,JSON.stringify({winner:rec.winner,turn:rec.turn,over:rec.over}));};

try{
 const end=Date.now()+90000;
 while(!await fetch(`${api}/sign-in/validate`,{method:'POST'}).then(()=>true,()=>false)){
  if(server.exitCode!==null||Date.now()>end)throw new Error(`server unavailable: ${data}`);
  await new Promise(r=>setTimeout(r,300));
 }
 browser=await chromium.launch({channel:'msedge',headless:process.env.BM_HEADED!=='1'});
 const A=await login('A');

 // 1. Quick 1v1 between two humans (two browser contexts).
 await run('q1v1',async()=>{
  const B=await login('B');
  for(const p of [A,B])await p.page.getByRole('radio',{name:'Uno contro uno'}).click();
  await A.page.getByTestId('quick').click();await A.page.waitForTimeout(500);
  const waiting=await A.text('[data-testid=waiting]');await shot(A,'q1v1','waiting');
  await B.page.getByTestId('quick').click();
  await Promise.all([A,B].map(p=>p.wait(x=>x&&x.hits.some(h=>h.id.startsWith('person-')),30000,'1v1 table')));
  const [ga,gb]=await Promise.all([playToEnd(A,'q1v1'),playToEnd(B,'q1v1')]);
  await Promise.all([toHub(A),toHub(B)]);
  await B.page.context().close();
  return {waiting,A:ga,B:gb,winner:ga.winner,turn:ga.turn,over:ga.over&&gb.over};
 });

 // 2. Quick against the computer: four levels, Base and Avanzato.
 for(const category of ['base','avanzato'])for(const level of ['FACILE','NORMALE','DIFFICILE','MAESTRO']){
  const id=`q1vcom-${category}-${level.toLowerCase()}`;
  await run(id,async()=>{
   await A.page.getByRole('radio',{name:'Contro il computer',exact:true}).click();
   await A.page.getByTestId(`category-${category}`).click();await A.page.getByTestId(`level-${level}`).click();
   const mark=A.sent.length;await shot(A,id,'hub');
   await A.page.getByTestId('quick').click();
   await A.wait(x=>x&&x.hits.some(h=>h.id.startsWith('person-')),30000,'table');
   const header=A.sent.slice(mark).find(f=>f.command==='SEND'&&f.headers.destination==='/app/game/quick/1vCom/join')?.headers??{};
   const g=await playToEnd(A,id);await toHub(A);
   return {header:{level:header.level,category:header.category},...g};
  });
 }

 // 3. Quick FFA: the human and four computers (Normale, R01).
 await run('qffa',async()=>{
  await A.page.getByRole('radio',{name:'Tutti contro tutti',exact:true}).click();
  await A.page.getByTestId('quick').click();await A.page.getByTestId('ffa-list').waitFor({timeout:10000});
  const seats=k=>A.page.waitForFunction(k=>document.querySelectorAll('[data-testid=ffa-list] li:not(.free)').length===k,k,{timeout:10000});
  try{
   await seats(1);const queue=await A.text('[data-testid=waiting]');
   for(let k=2;k<=5;k++){await A.page.getByTestId('add-computer').click();if(k<5)await seats(k);}
   await A.wait(x=>x&&x.hits.some(h=>h.id.startsWith('person-')),30000,'FFA table');
   const g=await playToEnd(A,'qffa',{shotTurns:[1,3]});await toHub(A);return {queue,...g};
  }catch(e){const leave=A.page.getByTestId('leave-queue');if(await leave.count())await leave.click().catch(()=>{});throw e;}
 });

 // Extra SB-33r case: the outcome also has the winner and a forfeit line; those must fit clear of the seats.
 await run('qffa-leave',async()=>{
  const B=await login('B');
  for(const p of [A,B])await p.page.getByRole('radio',{name:'Tutti contro tutti',exact:true}).click();
  await A.page.getByTestId('quick').click();await A.page.getByTestId('ffa-list').waitFor();
  await B.page.getByTestId('quick').click();
  const seats=k=>A.page.waitForFunction(k=>document.querySelectorAll('[data-testid=ffa-list] li:not(.free)').length===k,k,{timeout:10000});
  await seats(2);for(let k=3;k<=5;k++){await A.page.getByTestId('add-computer').click();if(k<5)await seats(k);}
  await Promise.all([A,B].map(p=>p.wait(x=>x&&x.hits.some(h=>h.kind==='person'),30000,'FFA table')));
  await B.page.getByLabel('Apri menu').click();await B.page.getByRole('button',{name:'Abbandona la partita',exact:true}).click();
  await B.page.getByRole('button',{name:'Sì, abbandona',exact:true}).click();await B.page.getByTestId('quick').waitFor();
  const g=await playToEnd(A,'qffa-leave',{shotTurns:[1,3]});await toHub(A);await B.page.context().close();return g;
 });

 // 4. The editor: build and save a legal 20/2 deck; 5. open game with that deck against the computer.
 let deckName=null;
 await run('editor',async()=>{
  const page=A.page,annex=JSON.parse(await readFile(join(repo,'docs/rules-catalog.json'),'utf8'));
  const slot=async title=>{const s=page.locator('details.slot',{has:page.locator('summary',{hasText:title})});if(!(await s.evaluate(d=>d.open)))await s.locator('summary').click();return s;};
  const openFilters=async()=>{const t=page.getByTestId('filters-toggle');if(await t.isVisible()&&(await t.getAttribute('aria-expanded'))!=='true')await t.click();};
  const closeFilters=async()=>{const t=page.getByTestId('filters-toggle');if(await t.isVisible()&&(await t.getAttribute('aria-expanded'))==='true')await t.click();};
  const searchFor=async v=>{await openFilters();await page.getByTestId('card-search').fill(v);await closeFilters();};
  await page.getByTestId('tab-collection').click();await page.getByTestId('new-deck').click();
  deckName='Prova SB-33r';await page.getByTestId('deck-name').fill(deckName);
  // Mara (base), as a player who starts from a known character; then her two bound cards, the first last resort offered.
  const mara=annex.characters.find(c=>/Mara/.test(c.name));
  await (await slot('Personaggio')).getByRole('button',{name:`Personaggio ${mara.name}`,exact:true}).click();
  const bounds=await (await slot('Azioni legate')).locator('button.pick').evaluateAll(n=>n.map(e=>e.getAttribute('aria-label')));
  for(const b of bounds.slice(0,2))await (await slot('Azioni legate')).getByRole('button',{name:b,exact:true}).click();
  const lasts=await (await slot('Ultima risorsa')).locator('button.pick').evaluateAll(n=>n.map(e=>e.getAttribute('aria-label')));
  await (await slot('Ultima risorsa')).getByRole('button',{name:lasts[0],exact:true}).click();
  await slot('Mazzo regolare');
  // Ten generic regular cards of the Set Base, two copies each, searched by name like a player.
  const generic=annex.cards.filter(c=>c.subtype==='Regolare'&&!c.character).slice(0,30);
  const added=[];
  for(const c of generic){
   if(added.length>=10)break;
   await searchFor(c.name);
   const btn=page.getByRole('button',{name:`Aggiungi una copia di ${c.name}`,exact:true});
   if(!(await btn.count())||!(await btn.first().isEnabled()))continue;
   await btn.first().click();if(await btn.first().isEnabled())await btn.first().click();else continue;
   added.push(c.name);
  }
  await searchFor('');
  const counts=await A.text('[data-testid=deck-counts]'),problems=await page.locator('[data-testid=deck-problems] li').allInnerTexts();
  const shots=[await shot(A,'editor','deck')];
  const mark=A.sent.length;await page.getByTestId('save-deck').click();
  await page.getByTestId('deck-notice').waitFor({timeout:10000});const notice=await A.text('[data-testid=deck-notice]');
  const acc=JSON.parse(A.received.filter(f=>f.command==='MESSAGE'&&f.headers.destination==='/user/queue/account/data').at(-1).body);
  const saved=acc.decks.find(d=>d.deckId===deckName);assert.ok(saved,'deck saved on the server');
  assert.equal(saved.regularCards.length,20);assert.equal(saved.characterBoundCards.length,2);
  const copies={};for(const c of saved.regularCards)copies[c.bindingName]=(copies[c.bindingName]??0)+1;assert.ok(Object.values(copies).every(n=>n<=2),'at most 2 copies');
  shots.push(await shot(A,'editor','saved'));
  return {character:mara.name,bounds:bounds.slice(0,2),lastResort:lasts[0],added,counts,problemsBeforeSave:problems,notice,deckSends:A.sent.slice(mark).filter(f=>f.command==='SEND').map(f=>f.headers.destination),saved:{character:saved.character.bindingName,regular:saved.regularCards.length,bound:saved.characterBoundCards.map(c=>c.bindingName),last:saved.lastResortCard.bindingName},shots,over:true};
 });
 await run('open',async()=>{
  assert.ok(deckName,'a saved deck from the editor game');
  await A.page.getByTestId('tab-play').click();
  await A.page.getByRole('radio',{name:'Con un tuo mazzo',exact:true}).click();await A.page.getByTestId('level-NORMALE').click();
  await A.page.getByTestId('quick').click();await A.page.getByTestId('deck-dialog').waitFor();
  await A.page.getByTestId('deck-dialog').getByRole('radio').filter({hasText:deckName}).click();
  const mark=A.sent.length;await shot(A,'open','dialog');await A.page.getByTestId('start-open').click();
  await A.wait(x=>x&&x.hits.some(h=>h.id.startsWith('person-')),30000,'open table');
  const header=A.sent.slice(mark).find(f=>f.command==='SEND'&&/\/open\//.test(f.headers.destination));
  const g=await playToEnd(A,'open');await toHub(A);
  return {join:header?.headers.destination,level:header?.headers.level,...g};
 });
 evidence.ok=evidence.games.every(g=>g.ok&&g.over);if(!evidence.ok)process.exitCode=1;
}catch(e){evidence.failure=String(e.stack??e);console.error(e);process.exitCode=1;}
finally{
 await browser?.close();
 try{execFileSync('taskkill',['/PID',String(server.pid),'/T','/F'],{stdio:'ignore',windowsHide:true});}catch{}
 await writeFile(join(out,`partite-${size}.json`),JSON.stringify(evidence));
 console.log('evidence',join(out,`partite-${size}.json`),'ok',evidence.ok);
}
