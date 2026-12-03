// SB-30b V3 (D85 (4), D203 (2), D232 (2), D234): the four levels of the hub from the keyboard, the real `level` headers, and
// «sta pensando» in one short quick game against the Maestro, with captures for the owner. It measures neither strength nor wins.
// Each non-Maestro game plays one move (the indicator must never appear), then is abandoned; the Maestro game plays fast moves
// until the indicator shows and is captured, then is abandoned.
// Alone, the live Maestro decides in about 150-250 ms from the opening of the turn (V2 report), before any human move: the
// indicator shows only when it takes longer, as under load. To reach it, this probe runs its own server with the JVM in
// interpreted mode (BM_JVM_ARGS, default -Xint): the same jar and code, only slower; the Maestro still answers within R03.
// Prerequisites: rebuilt jar, port 8080 free, production preview on 4320. BM_VIEWPORT / BM_OUT select the evidence.
import {chromium} from '@playwright/test';
import assert from 'node:assert/strict';
import {spawn,execFileSync} from 'node:child_process';
import {mkdir,mkdtemp,readFile,writeFile} from 'node:fs/promises';
import {createWriteStream} from 'node:fs';
import {tmpdir} from 'node:os';
import {join,resolve} from 'node:path';

const repo=resolve(import.meta.dirname,'../..'),url=process.env.BM_CLIENT??'http://127.0.0.1:4320';
const size=process.env.BM_VIEWPORT??'1366x768',[width,height]=size.split('x').map(Number);
const out=process.env.BM_OUT??join(tmpdir(),'bm-sb30b-hub');
const MAX_TURNS=Number(process.env.BM_MAESTRO_TURNS??30),MAX_GAMES=Number(process.env.BM_MAESTRO_GAMES??10),GAME_TURNS=3,jvm=(process.env.BM_JVM_ARGS??'-Xint').split(' ').filter(Boolean),T=jvm.includes('-Xint')?6:1;
await mkdir(out,{recursive:true});
const toolchain=JSON.parse(await readFile(join(repo,'scripts/toolchain.json'),'utf8'));
const java=join(repo,'.tools',toolchain.tools.find(t=>t.name==='java').directory,'bin/java.exe');
const data=await mkdtemp(join(tmpdir(),'bm-sb30b-hub-')),api='http://127.0.0.1:8080/api/rest/v1';
if(await fetch(`${api}/sign-in/validate`,{method:'POST'}).then(()=>true,()=>false))throw new Error('port 8080 is in use');
const log=createWriteStream(join(data,'server.log'));
const server=spawn(java,[...jvm,'-jar','target/bm-server-0.0.1-SNAPSHOT.jar','--spring.profiles.active=local','--app.dev.seed-accounts=true'],{cwd:join(repo,'server'),env:{...process.env,BM_DATABASE_PATH:join(data,'bm.sqlite')},stdio:['ignore','pipe','pipe'],windowsHide:true});
server.stdout.pipe(log);server.stderr.pipe(log);
let browser,inconclusive=null;
const LEVELS=['FACILE','NORMALE','DIFFICILE','MAESTRO'],LABELS=['Facile','Normale','Difficile','Maestro'];
const HINT='Facile: casuale. Normale: segue il personaggio. Difficile: prevede due turni. Maestro: immagina le carte nascoste.';
const evidence={size,jvm,database:data,checks:[],screens:[],joins:[],games:[],thinking:null,errors:[],ok:false};
try{
 const end=Date.now()+240000;
 while(!await fetch(`${api}/sign-in/validate`,{method:'POST'}).then(()=>true,()=>false)){
  if(server.exitCode!==null||Date.now()>end)throw new Error(`server unavailable: ${data}`);
  await new Promise(r=>setTimeout(r,300));
 }
 browser=await chromium.launch({channel:'msedge',headless:true});
 const page=await browser.newPage({viewport:{width,height}});
 page.on('pageerror',e=>evidence.errors.push(String(e)));
 // Every appearance of the indicator, with its times, even between two polls of the probe.
 await page.addInitScript(()=>{
  const w=window;w.__thinking=[];let open=null;
  const look=()=>{const el=document.querySelector('[data-testid=thinking]');
   if(el&&!open){const r=el.getBoundingClientRect(),c=getComputedStyle(el),inner=el.clientHeight-parseFloat(c.paddingTop)-parseFloat(c.paddingBottom);
    open={at:performance.now(),until:null,text:el.textContent,role:el.getAttribute('role'),live:el.getAttribute('aria-live'),
     box:{x:r.x,y:r.y,w:r.width,h:r.height,inside:r.left>=0&&r.top>=0&&r.right<=innerWidth&&r.bottom<=innerHeight,clipped:el.scrollWidth>el.clientWidth+1||el.scrollHeight>el.clientHeight+1,lines:Math.round(inner/parseFloat(c.lineHeight))}};
    w.__thinking.push(open);}
   else if(!el&&open){open.until=performance.now();open=null;}};
  new MutationObserver(look).observe(document,{subtree:true,childList:true,attributes:true,characterData:true});
 });
 const joins=evidence.joins;
 const capture=payload=>{
  const raw=String(payload);let frames;
  try{frames=JSON.parse(raw);}catch{frames=[raw];}
  if(!Array.isArray(frames))return;
  for(const frame of frames){
   if(typeof frame!=='string'||!frame.startsWith('SEND\n'))continue;
   const headers=Object.fromEntries(frame.split('\n\n')[0].split('\n').slice(1).map(line=>{const i=line.indexOf(':');return [line.slice(0,i),line.slice(i+1)];}));
   if(headers.destination==='/app/game/quick/1vCom/join')joins.push(headers);
  }
 };
 page.on('websocket',ws=>ws.on('framesent',f=>capture(f.payload)));
 page.on('request',r=>{if(r.url().includes('xhr_send'))capture(r.postData()??'');});
 // A slow JVM is cold: warm the sign-in up before the browser, whose profile wait is 10 s, and sign in again if it gives up.
 for(let i=0;i<3;i++)await fetch(`${api}/sign-in/validate`,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({username:'devAlice',password:'local-alice'})}).catch(()=>{});
 for(let attempt=1;;attempt++){
  await page.goto(`${url}#/accedi`);
  await page.getByLabel('Nome').fill('devAlice');await page.getByLabel('Password').fill('local-alice');
  await page.getByRole('button',{name:'Siediti al tavolo'}).click();
  if(await page.getByTestId('quick').waitFor({timeout:30000*T}).then(()=>true,()=>false))break;
  if(attempt===3)throw new Error('the hub never opened');
  evidence.checks.push(`sign-in retried (${attempt}) on the cold server`);
 }
 const group=page.getByRole('radiogroup',{name:'Livello del computer'}),radio=level=>page.getByTestId(`level-${level}`);
 const focused=async level=>radio(level).evaluate(b=>b===document.activeElement);
 const check=async level=>{
  assert.equal(await group.count(),1);
  assert.deepEqual(await group.getByRole('radio').allTextContents(),LABELS);
  assert.deepEqual(await group.getByRole('radio').evaluateAll(rs=>rs.map(r=>[r.getAttribute('aria-checked'),r.tabIndex,r.dataset.testid])),
   LEVELS.map(l=>l===level?['true',0,`level-${l}`]:['false',-1,`level-${l}`]),`checked ${level}`);
  assert.equal(await page.locator('#level-hint').innerText(),HINT);
  // SB-30b V4: on the owner's PC the four buttons shrank in one row and cut their words; each word whole and inside the group.
  const cut=await group.evaluate(g=>{const G=g.getBoundingClientRect();return [...g.querySelectorAll('[role=radio]')].filter(b=>{const r=b.getBoundingClientRect();
   return b.scrollWidth>b.clientWidth+1||r.left<G.left-1||r.right>G.right+1;}).map(b=>b.textContent);});
  assert.deepEqual(cut,[],'level buttons with a cut word or outside the group');
 };
 const shot=async name=>{const file=`v3-${name}-${size}.jpg`;await page.screenshot({path:join(out,file),type:'jpeg',quality:80});evidence.screens.push(file);return file;};
 const press=async (key,level)=>{await page.keyboard.press(key);await check(level);assert.equal(await focused(level),true,`${key} focuses ${level}`);};

 // Hub: default Normale (D203 (2)), four radios, one Tab stop, arrows that wrap, Home/End, Tab out and back.
 await check('NORMALE');await page.getByTestId('quick').scrollIntoViewIfNeeded();await shot('hub-quick');
 evidence.checks.push('quick: default NORMALE, four radios in order, one Tab stop, help line');
 await radio('NORMALE').focus();
 await press('ArrowRight','DIFFICILE');await press('ArrowRight','MAESTRO');await press('ArrowRight','FACILE');
 await press('ArrowLeft','MAESTRO');await press('ArrowUp','DIFFICILE');await press('ArrowDown','MAESTRO');
 await press('Home','FACILE');await press('End','MAESTRO');
 await page.keyboard.press('Tab');assert.equal(await page.getByTestId('quick').evaluate(b=>b===document.activeElement),true,'Tab leaves the group');
 await page.keyboard.press('Shift+Tab');assert.equal(await focused('MAESTRO'),true,'Shift+Tab comes back on the checked radio');
 evidence.checks.push('arrows (left/right/up/down) wrap, Home/End select, Tab leaves and Shift+Tab returns on the checked radio');
 for(const mode of ['Uno contro uno','Tutti contro tutti']){
  await page.getByRole('radio',{name:mode,exact:true}).click();assert.equal(await group.count(),0,mode);
 }
 evidence.checks.push('no level picker in 1v1 or FFA');
 await page.getByRole('radio',{name:'Con un tuo mazzo',exact:true}).click();await check('MAESTRO');
 assert.equal(await page.getByRole('radiogroup',{name:'Starter',exact:true}).count(),0);
 await page.getByTestId('quick').scrollIntoViewIfNeeded();await shot('hub-open');
 await radio('MAESTRO').focus();await press('ArrowLeft','DIFFICILE');
 await page.getByRole('radio',{name:'Contro il computer',exact:true}).click();await check('DIFFICILE');
 evidence.checks.push('open shares the level with quick and supports the keyboard');

 const state=()=>page.evaluate(()=>window.__bm?.state??null);
 const thinkingLog=()=>page.evaluate(()=>window.__thinking.map(t=>({...t})));
 const dialogOpen=()=>page.evaluate(()=>!!document.querySelector('dialog[open]'));
 const tap=async h=>{const c=h.kind==='hand'?{x:h.x-h.w*.22,y:h.y}:h.kind==='person'?{x:h.x,y:h.y+h.h*.15}:{x:h.x-h.w*.2,y:h.y};
  await page.mouse.click(c.x,c.y);await page.waitForTimeout(30);if(await dialogOpen()){await page.keyboard.press('Escape');await page.waitForTimeout(40);}};
 // One move, as fast as the table allows: the first card that aims and confirms (no strategy, nothing measured).
 const playFast=async()=>{
  const start=await state();
  for(const card of start.order){
   const own=(await state()).hits.find(h=>h.id===card.key);if(!own)continue;await tap(own);if((await state()).selected!==card.key)continue;
   let aimed=false;
   for(const t of (await state()).hits.filter(h=>h.kind==='person'||h.kind==='item')){
    if((await state()).selected!==card.key){const o=(await state()).hits.find(x=>x.id===card.key);if(o)await tap(o);}
    await tap(t);if((await state()).target){aimed=true;break;}}
   if(!aimed){await page.keyboard.press('Escape');continue;}
   const s=await state();
   if(s.message.includes('scartare')){let ok=false;for(const r of s.hits.filter(h=>h.kind==='hand'&&h.id!==card.key)){await tap(r);if((await state()).discard){ok=true;break;}}if(!ok){await page.keyboard.press('Escape');continue;}}
   if(!(await page.getByTestId('confirm').isEnabled())){await page.keyboard.press('Escape');continue;}
   await page.getByTestId('confirm').click();
   const deadline=Date.now()+15000*T;let r;
   while(Date.now()<deadline){r=await state();if(!r||r.phase==='pending'||r.turn!==s.turn||r.over||r.eliminated||(r.phase==='choose'&&r.message.startsWith('Rifiutata')))break;await page.waitForTimeout(15);}
   if(r&&r.phase==='choose'&&r.message.startsWith('Rifiutata')&&r.turn===s.turn){await page.keyboard.press('Escape');continue;}
   return {turn:s.turn,card:card.name};
  }
  throw new Error('no playable card');
 };
 const nextTurn=async turn=>{const deadline=Date.now()+20000*T;while(Date.now()<deadline){const s=await state();if(!s||s.over||s.eliminated||(s.turn>turn&&s.phase==='choose'))return s;await page.waitForTimeout(15);}throw new Error(`turn ${turn} never ended`);};
 const leave=async()=>{
  if(await dialogOpen()){await page.keyboard.press('Escape');await page.waitForTimeout(60);}
  if(await page.getByRole('button',{name:'Torna all’hub'}).count()){await page.getByRole('button',{name:'Torna all’hub'}).click();}
  else{await page.getByLabel('Apri menu').click();await page.getByRole('button',{name:'Abbandona la partita'}).click();await page.getByRole('button',{name:'Sì, abbandona'}).click();}
  await page.getByTestId('quick').waitFor({timeout:15000*T});
 };

 for(const level of LEVELS){
  // Keyboard only: back on the checked radio, Home/End/arrows to the level, Tab to «Gioca», Enter.
  await page.getByTestId('quick').focus();await page.keyboard.press('Shift+Tab');
  const from=LEVELS.indexOf((await group.getByRole('radio').evaluateAll(rs=>rs.find(r=>r.getAttribute('aria-checked')==='true').dataset.testid)).slice(6));
  const to=LEVELS.indexOf(level);
  for(let i=from;i!==to;i=(i+1)%4)await page.keyboard.press('ArrowRight');
  await check(level);await page.keyboard.press('Tab');
  const mark=joins.length;await page.keyboard.press('Enter');
  await page.getByLabel('Apri menu').waitFor({timeout:15000*T});
  assert.equal(joins.length,mark+1);assert.equal(joins.at(-1).level,level,'the exact upper-case name');assert.equal(joins.at(-1).category,'base');
  assert.equal(await group.count(),0,'no level picker at the table');
  assert.equal(await page.getByText(/^(Facile|Normale|Difficile|Maestro)$/).count(),0,'no level label at the table (D203 (6))');
  await page.evaluate(()=>{window.__thinking.length=0;});
  const game={level,moves:[]};evidence.games.push(game);
  await page.waitForFunction(()=>window.__bm?.state?.phase==='choose'&&window.__bm.state.hits.some(h=>h.kind==='hand'),null,{timeout:20000*T});
  if(level!=='MAESTRO'){
   const move=await playFast();game.moves.push(move);await nextTurn(move.turn);
   assert.deepEqual(await thinkingLog(),[],`no «sta pensando» against ${level}`);
   evidence.checks.push(`${level}: keyboard radio sends one quick header level=${level}; one move, no indicator, no level label`);
  }else{
   let seen=null,games=0,turns=0;
   while(!seen&&games<MAX_GAMES&&turns<MAX_TURNS){
    // The first turns are the likeliest: the Maestro starts thinking with the game, and a slow JVM is still cold.
    let inGame=0;
    if(games++){await leave();await check(level);await page.getByTestId('quick').click();await page.getByLabel('Apri menu').waitFor({timeout:15000*T});
     assert.equal(joins.at(-1).level,level);await page.waitForFunction(()=>window.__bm?.state?.phase==='choose'&&window.__bm.state.hits.some(h=>h.kind==='hand'),null,{timeout:20000*T});}
    while(!seen&&turns<MAX_TURNS&&inGame++<GAME_TURNS){
     const s=await state();if(!s||s.over||s.eliminated)break;
     const move=await playFast();game.moves.push({...move,game:games});turns++;
     const appeared=await page.locator('[data-testid=thinking]').waitFor({timeout:2500*T}).then(()=>true,()=>false);
     if(appeared){
      const file=`v3-thinking-${size}.jpg`,t0=await page.evaluate(()=>performance.now());
      await page.screenshot({path:join(out,file),type:'jpeg',quality:85});
      const t1=await page.evaluate(()=>performance.now()),last=(await thinkingLog()).at(-1);
      // The capture counts only if the indicator was on screen for the whole screenshot.
      if(last&&(last.until===null||last.until>=t1)){seen={game:games,turn:move.turn,box:last.box,text:last.text,role:last.role,live:last.live,screenshotMs:Math.round(t1-t0)};evidence.screens.push(file);}
     }
     const after=await nextTurn(move.turn);
     if(seen){assert.equal(await page.locator('[data-testid=thinking]').count(),0,'gone with the update');seen.endedBy=after?.over?'outcome':'next turn';}
    }
   }
   const log=await thinkingLog();game.thinkingAppearances=log.length;game.shownMs=log.filter(t=>t.until!==null).map(t=>Math.round(t.until-t.at));
   if(seen){
    assert.match(seen.text,/Il computer sta pensando/);assert.equal(seen.role,'status');assert.equal(seen.live,'polite');
    assert.equal(seen.box.inside,true,'inside the viewport');assert.equal(seen.box.clipped,false,'not clipped');
    evidence.thinking={captured:true,...seen};
    evidence.checks.push('MAESTRO: keyboard radio sends level=MAESTRO; «sta pensando» shown after the own move, role=status aria-live=polite, inside the viewport, gone with the next turn');
   }else{
    // SB-33s R30 (D239 (4)): no capture within the budget is neither green nor red: INCONCLUSIVE, exit code 3 (the stricter checks stay as they are).
    // Every appearance the page recorded, even one too short for the capture, is still held to the same text, role, live region,
    // window and «gone with the turn after»: a wrong appearance is red (exit 1), never inconclusive.
    log.forEach((a,i)=>{const w=`appearance ${i+1} of ${log.length}`;
     assert.match(a.text,/Il computer sta pensando/,`${w}: text`);assert.equal(a.role,'status',`${w}: role`);assert.equal(a.live,'polite',`${w}: aria-live`);
     assert.equal(a.box.inside,true,`${w}: inside the viewport`);assert.equal(a.box.clipped,false,`${w}: not clipped`);assert.notEqual(a.until,null,`${w}: gone with the turn after`);});
    evidence.thinking={captured:false,games,turns,appearances:log.length};inconclusive={games,turns};
    evidence.checks.push(`MAESTRO: keyboard radio sends level=MAESTRO; «sta pensando» NOT captured in ${games} games / ${turns} turns (INCONCLUSIVE, D235 (2)); ${log.length} appearances recorded and checked`);
   }
  }
  await leave();await check(level);
 }
 assert.deepEqual(evidence.errors,[]);evidence.ok=true;
 // Exit codes: 0 green, 1 red, 3 inconclusive (every severe check green, «sta pensando» not seen): 3 is never green.
 if(inconclusive){console.log(`INCONCLUSIVE: «sta pensando» not seen in ${inconclusive.games} games / ${inconclusive.turns} turns (D235 (2)); other checks green`);process.exitCode=3;}
}catch(e){evidence.failure=String(e.stack??e);console.error(e);process.exitCode=1;}
finally{
 await browser?.close();
 try{execFileSync('taskkill',['/PID',String(server.pid),'/T','/F'],{stdio:'ignore',windowsHide:true});}catch{}
 await writeFile(join(out,`v3-hub-${size}.json`),JSON.stringify(evidence));
 console.log(JSON.stringify(evidence));
}
