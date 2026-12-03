import {join} from 'node:path';
import {writeFile} from 'node:fs/promises';
import assert from 'node:assert/strict';

export async function panelCaptures(p,game,{repo,out,originalSize}) {
 // The product diff only adds this media rule. Disabling it restores the exact base panel CSS,
 // in the same game and viewport; no fixtures, scene coordinates or player view are altered.
 const rule=await p.page.evaluate(()=>{
  const found=[];
  for(const [sheet,s] of [...document.styleSheets].entries())for(const [index,r] of [...s.cssRules].entries())
   if(r instanceof CSSMediaRule&&r.conditionText.includes('landscape')&&r.cssText.includes('.outcome'))found.push({sheet,index,media:r.media.mediaText});
  return found;
 });
 assert.equal(rule.length,1,'only the new panel media rule');
 const enable=on=>p.page.evaluate(({rule,on})=>{document.styleSheets[rule.sheet].cssRules[rule.index].media.mediaText=on?rule.media:'not all';},{rule:rule[0],on});
 const metrics=()=>p.page.evaluate(()=>{
  const {stats,...s}=window.__bm.state,el=document.querySelector('.outcome'),r=el.getBoundingClientRect();
  return {panel:{x:r.x+r.width/2,y:r.y+r.height/2,w:r.width,h:r.height},seats:s.layout.seats,
   buttons:[...el.querySelectorAll('button')].map(b=>{const r=b.getBoundingClientRect();return {text:b.textContent,x:r.x,y:r.y,w:r.width,h:r.height};}),
   shell:[...document.querySelectorAll('.top-actions,.brand')].map(e=>{const r=e.getBoundingClientRect();return {x:r.x,y:r.y,w:r.width,h:r.height};}),
   portrait:getComputedStyle(document.querySelector('.portrait')).display!=='none',text:el.innerText};
 });
 const overlap=(a,b)=>Math.max(0,Math.min(a.x+a.w/2,b.x+b.w/2)-Math.max(a.x-a.w/2,b.x-b.w/2))*Math.max(0,Math.min(a.y+a.h/2,b.y+b.h/2)-Math.max(a.y-a.h/2,b.y-b.h/2));
 const evidence=[];
 for(const size of ['844x390','1366x768','375x812','1920x1080']){
  const [width,height]=size.split('x').map(Number);
  await p.page.setViewportSize({width,height});await p.page.waitForTimeout(600);
  await enable(false);const before=await metrics();
  const filename=stage=>`${game}-${stage}-${size}.jpg`;
  await p.page.screenshot({path:join(out,'screens',filename('before')),type:'jpeg',quality:60});
  await enable(true);await p.page.waitForTimeout(100);
  const after=await metrics();
  await p.page.screenshot({path:join(out,'screens',filename('after')),type:'jpeg',quality:60});
  assert.deepEqual(after.seats,before.seats,'the scene did not move');
  assert.deepEqual(after.shell,before.shell,'the shell did not move');
  if(height>550)assert.deepEqual(after,before,'desktop and portrait keep the original panel too');
  const covered=stage=>stage.seats.filter(s=>!s.me).flatMap(s=>[s.person,s.board,...s.items].filter(b=>overlap(stage.panel,b)>0).map(b=>({id:s.id,box:b,area:overlap(stage.panel,b)})));
  const overlaps={before:covered(before),after:covered(after)};
  evidence.push({size,before,after,overlaps,shots:[filename('before'),filename('after')]});
  await writeFile(join(out,`panel-${game}.json`),JSON.stringify(evidence));
  if(size==='844x390'){
   assert.deepEqual(overlaps.after,[],'outcome clear of every opponent seat block');
   for(const b of after.buttons){assert.ok(b.w>=44&&b.h>=44,`button below 44px: ${b.text}`);
    assert.ok(b.x>=after.panel.x-after.panel.w/2&&b.x+b.w<=after.panel.x+after.panel.w/2&&b.y>=after.panel.y-after.panel.h/2&&b.y+b.h<=after.panel.y+after.panel.h/2,`button clipped by the panel: ${b.text}`);}
   assert.ok(after.panel.x-after.panel.w/2>=0&&after.panel.x+after.panel.w/2<=width&&after.panel.y-after.panel.h/2>=0&&after.panel.y+after.panel.h/2<=height,'panel on screen');
  }
 }
 const [width,height]=originalSize.split('x').map(Number);await p.page.setViewportSize({width,height});
 return evidence;
}
